package com.quantlab.core.service;

import com.quantlab.core.constants.MarketConstants;
import com.quantlab.core.model.MarketData;
import com.quantlab.core.util.Delta;
import com.quantlab.core.util.MarketFormData;
import com.quantlab.core.util.NewImpliedVolatility;
import com.sf.xts.api.sdk.marketdata.master.MasterResponseFO;
import com.sf.xts.api.sdk.marketdata.response.TouchlineBinaryResposne;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiConsumer;

/**
 * Async service for calculating option Greeks (IV, Delta).
 * Offloads heavy calculations from the WebSocket thread to dedicated thread pool.
 */
@Service
public class GreeksCalculatorService {

    private static final Logger logger = LoggerFactory.getLogger(GreeksCalculatorService.class);

    private static final int THREAD_POOL_SIZE = 4;
    private static final int QUEUE_CAPACITY = 10000;
    private static final int SHUTDOWN_TIMEOUT_SECONDS = 10;
    
    // Market timing constants
    private static final int MARKET_CLOSE_HOUR = 15;
    private static final int MARKET_CLOSE_MINUTE = 30;
    private static final double DEFAULT_RISK_FREE_RATE = 0.0675;
    
    // Static DateTimeFormatter - thread-safe, reusable
    private static final DateTimeFormatter EXPIRY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    
    // Cache for time-to-expiry - refreshes once per minute
    private static final Map<String, CachedTimeToExpiry> timeToExpiryCache = new ConcurrentHashMap<>();
    private static volatile long lastCacheRefreshMinute = 0;

    private ExecutorService executor;
    private final BlockingQueue<GreeksTask> taskQueue = new LinkedBlockingQueue<>(QUEUE_CAPACITY);
    private volatile boolean running = true;

    // Metrics
    private final AtomicLong totalSubmitted = new AtomicLong(0);
    private final AtomicLong totalProcessed = new AtomicLong(0);
    private final AtomicLong totalDropped = new AtomicLong(0);

    @Autowired
    private NewImpliedVolatility impliedVolatility;

    @Autowired
    private Delta delta;

    @Autowired
    private MarketFormData marketFormData;

    @PostConstruct
    public void init() {
        logger.info("Initializing GreeksCalculatorService with {} threads", THREAD_POOL_SIZE);
        
        executor = Executors.newFixedThreadPool(THREAD_POOL_SIZE, r -> {
            Thread t = new Thread(r, "greeks-calc-" + System.nanoTime());
            t.setDaemon(true);
            return t;
        });

        // Start worker threads
        for (int i = 0; i < THREAD_POOL_SIZE; i++) {
            executor.submit(this::processQueue);
        }

        // Metrics logging
        ScheduledExecutorService metricsScheduler = Executors.newSingleThreadScheduledExecutor();
        metricsScheduler.scheduleAtFixedRate(this::logMetrics, 60, 60, TimeUnit.SECONDS);
    }

    /**
     * Submit Greeks calculation task asynchronously.
     * Returns immediately - calculation happens in background.
     *
     * @param touchline       The touchline data
     * @param marketData      The market data object to update
     * @param masterResponse  The master response with option details
     * @param spotPriceMap    Map containing underlying spot prices
     * @param callback        Optional callback when calculation completes (can be null)
     * @return true if task was submitted, false if queue is full
     */
    public boolean calculateGreeksAsync(
            TouchlineBinaryResposne touchline,
            MarketData marketData,
            MasterResponseFO masterResponse,
            Map<String, Double> spotPriceMap,
            BiConsumer<MarketData, Boolean> callback) {

        if (masterResponse == null) {
            marketData.setIV(0.0);
            marketData.setDelta(0.0);
            if (callback != null) {
                callback.accept(marketData, true);
            }
            return true;
        }

        GreeksTask task = new GreeksTask(touchline, marketData, masterResponse, spotPriceMap, callback);
        
        boolean offered = taskQueue.offer(task);
        if (offered) {
            totalSubmitted.incrementAndGet();
        } else {
            totalDropped.incrementAndGet();
            // Set default values when queue is full
            marketData.setIV(0.0);
            marketData.setDelta(0.0);
            if (callback != null) {
                callback.accept(marketData, false);
            }
            if (totalDropped.get() % 1000 == 0) {
                logger.warn("Greeks calculation queue full. Total dropped: {}", totalDropped.get());
            }
        }
        
        return offered;
    }

    /**
     * Calculate Greeks synchronously (for cases where you need immediate result).
     */
    public void calculateGreeksSync(
            TouchlineBinaryResposne touchline,
            MarketData marketData,
            MasterResponseFO masterResponse,
            Map<String, Double> spotPriceMap) {

        if (masterResponse == null) {
            marketData.setIV(0.0);
            marketData.setDelta(0.0);
            return;
        }

        try {
            computeGreeks(touchline, marketData, masterResponse, spotPriceMap);
        } catch (Exception e) {
            logger.debug("Error calculating Greeks: {}", e.getMessage());
            marketData.setIV(0.0);
            marketData.setDelta(0.0);
        }
    }

    private void processQueue() {
        logger.info("Greeks calculator thread started: {}", Thread.currentThread().getName());
        
        while (running) {
            try {
                GreeksTask task = taskQueue.poll(100, TimeUnit.MILLISECONDS);
                
                if (task != null) {
                    processTask(task);
                    totalProcessed.incrementAndGet();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                logger.error("Error processing Greeks task", e);
            }
        }
        
        logger.info("Greeks calculator thread stopped: {}", Thread.currentThread().getName());
    }

    private void processTask(GreeksTask task) {
        try {
            computeGreeks(task.touchline, task.marketData, task.masterResponse, task.spotPriceMap);
            
            if (task.callback != null) {
                task.callback.accept(task.marketData, true);
            }
        } catch (Exception e) {
            logger.debug("Error in Greeks calculation: {}", e.getMessage());
            task.marketData.setIV(0.0);
            task.marketData.setDelta(0.0);
            
            if (task.callback != null) {
                task.callback.accept(task.marketData, false);
            }
        }
    }

    private void computeGreeks(
            TouchlineBinaryResposne touchline,
            MarketData marketData,
            MasterResponseFO masterResponse,
            Map<String, Double> spotPriceMap) {

        double marketPrice = touchline.getLTP();
        double strikePrice = masterResponse.getStrikePrice();
        
        Double spotPrice = spotPriceMap.get(masterResponse.getInstrumentType());
        if (spotPrice == null || spotPrice <= 0) {
            marketData.setIV(0.0);
            marketData.setDelta(0.0);
            return;
        }

        // Get synthetic ATM price
        spotPrice = marketFormData.getSynthaticAtm(masterResponse, spotPrice);

        // Calculate time to expiry
        double timeToExpiry = calculateTimeToExpiry(masterResponse.getContractExpiration());
        if (timeToExpiry <= 0) {
            timeToExpiry = 1 / (Math.expm1(6) + 1); // Small positive value for near-expiry
        }

        // Determine option type
        String name = masterResponse.getName();
        String optionType = name.substring(name.length() - 2);

        double iv = 0;
        double deltaValue = 0;

        if (MarketConstants.CALL_OPTION.equals(optionType)) {
            iv = impliedVolatility.calculateImpliedVolatility(
                    marketPrice, spotPrice, strikePrice, timeToExpiry, DEFAULT_RISK_FREE_RATE, true);
            deltaValue = delta.calculateDelta(
                    spotPrice, strikePrice, timeToExpiry, iv, DEFAULT_RISK_FREE_RATE, 'c');
        } else if (MarketConstants.PUT_OPTION.equals(optionType)) {
            iv = impliedVolatility.calculateImpliedVolatility(
                    marketPrice, spotPrice, strikePrice, timeToExpiry, DEFAULT_RISK_FREE_RATE, false);
            deltaValue = delta.calculateDelta(
                    spotPrice, strikePrice, timeToExpiry, iv, DEFAULT_RISK_FREE_RATE, 'p');
        }

        marketData.setIV(iv);
        marketData.setDelta(deltaValue);
    }

    /**
     * Calculate time-to-expiry with caching.
     * Cache refreshes once per minute since time-to-expiry doesn't change within a minute.
     */
    private double calculateTimeToExpiry(String contractExpiration) {
        if (contractExpiration == null || contractExpiration.isEmpty()) {
            return 0.0;
        }
        
        // Check if cache needs refresh (once per minute)
        long currentMinute = System.currentTimeMillis() / 60000;
        if (currentMinute != lastCacheRefreshMinute) {
            timeToExpiryCache.clear();
            lastCacheRefreshMinute = currentMinute;
        }
        
        // Check cache first
        CachedTimeToExpiry cached = timeToExpiryCache.get(contractExpiration);
        if (cached != null) {
            return cached.timeToExpiry;
        }
        
        // Calculate and cache
        try {
            LocalDateTime expirationDate = LocalDateTime.parse(contractExpiration, EXPIRY_FORMATTER);
            LocalDateTime expiryTime = expirationDate
                    .withHour(MARKET_CLOSE_HOUR)
                    .withMinute(MARKET_CLOSE_MINUTE)
                    .withSecond(0);

            LocalDateTime now = LocalDateTime.now();
            double totalHours = ChronoUnit.HOURS.between(now, expiryTime);
            double noOfDaysToExpiry = totalHours / 24.0;
            double timeToExpiry = noOfDaysToExpiry / 365.0;
            
            // Cache the result
            timeToExpiryCache.put(contractExpiration, new CachedTimeToExpiry(timeToExpiry));
            
            return timeToExpiry;
        } catch (Exception e) {
            logger.debug("Error parsing contract expiration: {}", contractExpiration);
            return 0.0;
        }
    }
    
    // Inner class for cached time-to-expiry
    private static class CachedTimeToExpiry {
        final double timeToExpiry;
        
        CachedTimeToExpiry(double timeToExpiry) {
            this.timeToExpiry = timeToExpiry;
        }
    }

    private void logMetrics() {
        logger.info("GreeksCalculator Metrics - Submitted: {}, Processed: {}, Dropped: {}, QueueSize: {}",
                totalSubmitted.get(), totalProcessed.get(), totalDropped.get(), taskQueue.size());
    }

    public int getQueueSize() {
        return taskQueue.size();
    }

    public long getTotalDropped() {
        return totalDropped.get();
    }

    @PreDestroy
    public void shutdown() {
        logger.info("Shutting down GreeksCalculatorService...");
        running = false;
        
        if (executor != null) {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        
        logger.info("GreeksCalculatorService shutdown complete. Processed: {}, Dropped: {}",
                totalProcessed.get(), totalDropped.get());
    }

    // Task holder class
    private static class GreeksTask {
        final TouchlineBinaryResposne touchline;
        final MarketData marketData;
        final MasterResponseFO masterResponse;
        final Map<String, Double> spotPriceMap;
        final BiConsumer<MarketData, Boolean> callback;

        GreeksTask(TouchlineBinaryResposne touchline, MarketData marketData,
                   MasterResponseFO masterResponse, Map<String, Double> spotPriceMap,
                   BiConsumer<MarketData, Boolean> callback) {
            this.touchline = touchline;
            this.marketData = marketData;
            this.masterResponse = masterResponse;
            this.spotPriceMap = spotPriceMap;
            this.callback = callback;
        }
    }
}
