package com.quantlab.core.queue;

import com.quantlab.core.model.MarketData;
import com.sf.xts.api.sdk.marketdata.response.TouchlineBinaryResposne;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SessionCallback;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Async Redis writer with PIPELINING for high throughput.
 * Batches multiple writes into single network round-trip.
 */
@Service
public class AsyncRedisWriter {

    private static final Logger logger = LoggerFactory.getLogger(AsyncRedisWriter.class);

    // Configuration
    private static final int QUEUE_CAPACITY = 100000;
    private static final int BATCH_SIZE = 500;              // Flush after N items
    private static final long BATCH_TIMEOUT_MS = 10;        // Flush after N milliseconds
    private static final int PIPELINE_THREADS = 2;          // Threads for pipeline execution
    private static final int SHUTDOWN_TIMEOUT_SECONDS = 30;

    private final BlockingQueue<WriteTask> writeQueue = new LinkedBlockingQueue<>(QUEUE_CAPACITY);
    private ScheduledExecutorService batchScheduler;
    private ExecutorService pipelineExecutor;
    private volatile boolean running = true;

    // Metrics
    private final AtomicLong totalEnqueued = new AtomicLong(0);
    private final AtomicLong totalProcessed = new AtomicLong(0);
    private final AtomicLong totalDropped = new AtomicLong(0);
    private final AtomicLong totalErrors = new AtomicLong(0);
    private final AtomicLong totalBatches = new AtomicLong(0);
    private final AtomicLong totalPipelinedOps = new AtomicLong(0);

    @Autowired
    @Qualifier("redisTemplateMarketData")
    private RedisTemplate<String, MarketData> redisTemplateMarketData;

    @Autowired
    @Qualifier("redisTemplate1")
    private RedisTemplate<String, TouchlineBinaryResposne> redisTemplateTouchLine;

    @PostConstruct
    public void init() {
        logger.info("Initializing AsyncRedisWriter with PIPELINING - BatchSize: {}, BatchTimeout: {}ms", 
                    BATCH_SIZE, BATCH_TIMEOUT_MS);
        
        // Executor for pipeline operations
        pipelineExecutor = Executors.newFixedThreadPool(PIPELINE_THREADS, r -> {
            Thread t = new Thread(r, "redis-pipeline-" + System.nanoTime());
            t.setDaemon(true);
            return t;
        });

        // Scheduler for batch flushing
        batchScheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "redis-batch-scheduler");
            t.setDaemon(true);
            return t;
        });

        // Schedule periodic batch flush
        batchScheduler.scheduleAtFixedRate(
            this::flushBatch, 
            BATCH_TIMEOUT_MS, 
            BATCH_TIMEOUT_MS, 
            TimeUnit.MILLISECONDS
        );

        // Metrics logging
        batchScheduler.scheduleAtFixedRate(this::logMetrics, 60, 60, TimeUnit.SECONDS);
        
        logger.info("AsyncRedisWriter initialized with pipelining support");
    }

    /**
     * Enqueue market data write.
     */
    public boolean enqueueMarketData(String key, MarketData marketData) {
        return enqueue(new WriteTask(WriteTaskType.MARKET_DATA, key, marketData, null));
    }

    /**
     * Enqueue touchline write.
     */
    public boolean enqueueTouchLine(String key, TouchlineBinaryResposne touchLine) {
        return enqueue(new WriteTask(WriteTaskType.TOUCH_LINE, key, null, touchLine));
    }

    /**
     * Enqueue both market data and touchline.
     */
    public boolean enqueueBoth(String marketDataKey, MarketData marketData, 
                                String touchLineKey, TouchlineBinaryResposne touchLine) {
        boolean success = enqueueMarketData(marketDataKey, marketData);
        success &= enqueueTouchLine(touchLineKey, touchLine);
        return success;
    }

    private boolean enqueue(WriteTask task) {
        boolean offered = writeQueue.offer(task);
        
        if (offered) {
            totalEnqueued.incrementAndGet();
            
            // Trigger batch if queue reaches threshold
            if (writeQueue.size() >= BATCH_SIZE) {
                pipelineExecutor.submit(this::flushBatch);
            }
        } else {
            totalDropped.incrementAndGet();
            if (totalDropped.get() % 1000 == 0) {
                logger.warn("Redis write queue full. Dropped: {}", totalDropped.get());
            }
        }
        
        return offered;
    }

    /**
     * Flush queued writes using Redis pipelining.
     * This is the key optimization - batches N writes into 1 network call.
     */
    private void flushBatch() {
        if (!running || writeQueue.isEmpty()) {
            return;
        }

        // Drain up to BATCH_SIZE items
        List<WriteTask> batch = new ArrayList<>(BATCH_SIZE);
        writeQueue.drainTo(batch, BATCH_SIZE);
        
        if (batch.isEmpty()) {
            return;
        }

        totalBatches.incrementAndGet();
        int batchSize = batch.size();

        // Separate by type for type-safe pipelining
        List<WriteTask> marketDataTasks = new ArrayList<>();
        List<WriteTask> touchLineTasks = new ArrayList<>();
        
        for (WriteTask task : batch) {
            if (task.type == WriteTaskType.MARKET_DATA && task.marketData != null) {
                marketDataTasks.add(task);
            } else if (task.type == WriteTaskType.TOUCH_LINE && task.touchLine != null) {
                touchLineTasks.add(task);
            }
        }

        // Execute MarketData pipeline
        if (!marketDataTasks.isEmpty()) {
            executePipelineMarketData(marketDataTasks);
        }

        // Execute TouchLine pipeline  
        if (!touchLineTasks.isEmpty()) {
            executePipelineTouchLine(touchLineTasks);
        }

        totalProcessed.addAndGet(batchSize);
        totalPipelinedOps.addAndGet(batchSize);
    }

    /**
     * Execute pipelined writes for MarketData.
     */
    private void executePipelineMarketData(List<WriteTask> tasks) {
        try {
            redisTemplateMarketData.executePipelined(new SessionCallback<Object>() {
                @Override
                @SuppressWarnings("unchecked")
                public Object execute(RedisOperations operations) throws DataAccessException {
                    for (WriteTask task : tasks) {
                        operations.opsForValue().set(task.key, task.marketData);
                    }
                    return null;
                }
            });
        } catch (Exception e) {
            totalErrors.addAndGet(tasks.size());
            logger.error("Pipeline error for MarketData batch of {}: {}", tasks.size(), e.getMessage());
        }
    }

    /**
     * Execute pipelined writes for TouchLine.
     */
    private void executePipelineTouchLine(List<WriteTask> tasks) {
        try {
            redisTemplateTouchLine.executePipelined(new SessionCallback<Object>() {
                @Override
                @SuppressWarnings("unchecked")
                public Object execute(RedisOperations operations) throws DataAccessException {
                    for (WriteTask task : tasks) {
                        operations.opsForValue().set(task.key, task.touchLine);
                    }
                    return null;
                }
            });
        } catch (Exception e) {
            totalErrors.addAndGet(tasks.size());
            logger.error("Pipeline error for TouchLine batch of {}: {}", tasks.size(), e.getMessage());
        }
    }

    private void logMetrics() {
        double avgBatchSize = totalBatches.get() > 0 
            ? (double) totalPipelinedOps.get() / totalBatches.get() 
            : 0;
            
        logger.info("AsyncRedisWriter Metrics - Enqueued: {}, Processed: {}, Dropped: {}, " +
                   "Errors: {}, Batches: {}, AvgBatchSize: {:.1f}, QueueSize: {}",
                   totalEnqueued.get(), totalProcessed.get(), totalDropped.get(), 
                   totalErrors.get(), totalBatches.get(), avgBatchSize, writeQueue.size());
    }

    public int getQueueSize() {
        return writeQueue.size();
    }

    public long getTotalDropped() {
        return totalDropped.get();
    }

    public long getTotalBatches() {
        return totalBatches.get();
    }

    public boolean isHealthy() {
        return writeQueue.size() < QUEUE_CAPACITY * 0.9;
    }

    @PreDestroy
    public void shutdown() {
        logger.info("Shutting down AsyncRedisWriter...");
        running = false;
        
        // Stop schedulers
        if (batchScheduler != null) {
            batchScheduler.shutdown();
        }
        
        // Final flush
        logger.info("Final flush of {} remaining items", writeQueue.size());
        while (!writeQueue.isEmpty()) {
            flushBatch();
        }
        
        // Shutdown executor
        if (pipelineExecutor != null) {
            pipelineExecutor.shutdown();
            try {
                if (!pipelineExecutor.awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                    pipelineExecutor.shutdownNow();
                }
            } catch (InterruptedException e) {
                pipelineExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        
        logger.info("AsyncRedisWriter shutdown complete. Processed: {}, Dropped: {}, Batches: {}",
                   totalProcessed.get(), totalDropped.get(), totalBatches.get());
    }

    // Task types and holder
    private enum WriteTaskType {
        MARKET_DATA,
        TOUCH_LINE
    }

    private static class WriteTask {
        final WriteTaskType type;
        final String key;
        final MarketData marketData;
        final TouchlineBinaryResposne touchLine;

        WriteTask(WriteTaskType type, String key, MarketData marketData, TouchlineBinaryResposne touchLine) {
            this.type = type;
            this.key = key;
            this.marketData = marketData;
            this.touchLine = touchLine;
        }
    }
}
