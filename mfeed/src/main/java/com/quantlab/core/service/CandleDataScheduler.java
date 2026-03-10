package com.quantlab.core.service;

import com.quantlab.core.queue.MDScheduler;
import com.quantlab.core.model.CandleData;
import com.quantlab.core.util.CompressionUtils;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class CandleDataScheduler {

    private final ScheduledExecutorService executor =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r);
                t.setName("precise-5m-scheduler");
                t.setDaemon(true);
                return t;
            });

    @Autowired
    private CandleDataFetchService candleDataFetchService;
    @Autowired
    private CandleRedisService candleRedisService;
    @Autowired
    private HolidayService holidayService;
    @Autowired
    private MDScheduler mdScheduler;

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    private static final LocalTime MARKET_START = LocalTime.of(9, 15);
    private static final LocalTime MARKET_END = LocalTime.of(15, 30);

    private static final Map<String, String> SYMBOL_TO_EXCHANGE = Map.of(
            "NIFTY", "NSEFO",
            "BANKNIFTY", "NSEFO",
            "FINNIFTY", "NSEFO",
            "SENSEX", "BSEFO",
            "BANKEX", "BSEFO"
    );


    @PostConstruct
    public void start() {
        long initialDelay = computeDelayUntilNextBoundary(Duration.ofMinutes(5));
        log.info("[5m] Starting precise scheduler in {} ms", initialDelay);

        executor.scheduleAtFixedRate(
                this::runFiveMinuteJob,
                initialDelay,
                Duration.ofMinutes(5).toMillis(),
                TimeUnit.MILLISECONDS
        );
    }

    @PreDestroy
    public void stop() {
        executor.shutdownNow();
    }

    private void runFiveMinuteJob() {
        try {
            ZonedDateTime now = ZonedDateTime.now(IST).withSecond(0).withNano(0);
            LocalTime time = now.toLocalTime();

            // Skip outside market hours
            if (time.isBefore(MARKET_START) || time.isAfter(MARKET_END)) return;

            log.info("[5m] Executing candle fetch at {}", now);

            fetchCandlesForTimeframe(300, "5m", now);

        } catch (Exception e) {
            log.error("[5m] Scheduler error", e);
        }
    }

    private long computeDelayUntilNextBoundary(Duration interval) {
        Instant now = Instant.now();
        long millis = interval.toMillis();
        long next = ((now.toEpochMilli() / millis) + 1) * millis;
        return next - now.toEpochMilli();
    }

    private void fetchCandlesForTimeframe(int compressionType, String tfLabel, ZonedDateTime now) {
        log.info("────────────────────────────────────────────────────");
        log.info("[{}] Triggered at {}", tfLabel, now.toLocalTime());

        try {
            Map<String, Set<Integer>> trackedMap = mdScheduler.getTrackedInstrumentIdsMap();
            if (trackedMap == null || trackedMap.isEmpty()) {
                log.warn("[{}] No tracked instruments found — skipping.", tfLabel);
                return;
            }

            ZonedDateTime[] window = getAlignedWindow(now, compressionType);
            ZonedDateTime start = window[0];
            ZonedDateTime end = window[1];
            boolean isFirstCandle = isFirstCandleOfDay(end);

            log.info("[{}] Aligned window {} → {} | compression={}s | firstOfDay={}",
                    tfLabel, start.toLocalTime(), end.toLocalTime(), compressionType, isFirstCandle);

            for (Map.Entry<String, Set<Integer>> entry : trackedMap.entrySet()) {
                String symbol = entry.getKey();
                if ("BANKNIFTY".equalsIgnoreCase(symbol)) continue;
                String exchange = SYMBOL_TO_EXCHANGE.getOrDefault(symbol.toUpperCase(), "NSEFO");
                for (int instrumentId : entry.getValue()) {
                    List<CandleData> candles = candleDataFetchService.fetchCandles(
                            exchange, instrumentId, start, end, compressionType);

                    if (isFirstCandle) {
                        ZonedDateTime[] prev = getPreviousDayLastCandleWindow(compressionType);
                        List<CandleData> prevDay = candleDataFetchService.fetchCandles(
                                exchange, instrumentId, prev[0], prev[1], compressionType);
                        if (!prevDay.isEmpty()) candles.addAll(0, prevDay);
                    }

                    if (candles.isEmpty()) {
                        log.info("[{}] No candles for {}:{} | {}→{}", tfLabel, symbol, instrumentId,
                                start.toLocalTime(), end.toLocalTime());
                        continue;
                    }

                    Map<Long, CandleData> merged = new LinkedHashMap<>();
                    for (CandleData c : candles) {
                        merged.merge(c.getEpochTime(), c, (a, b) -> {
                            a.setHigh(Math.max(a.getHigh(), b.getHigh()));
                            a.setLow(Math.min(a.getLow(), b.getLow()));
                            a.setClose(b.getClose());
                            a.setVolume(a.getVolume() + b.getVolume());
                            return a;
                        });
                    }

                    List<CandleData> deduped = new ArrayList<>(merged.values());
                    for (CandleData candle : deduped) {
                        candleRedisService.pushCandle(symbol + ":" + instrumentId, tfLabel, candle);
                    }

                    log.info("[{}] Saved {} candles for {}:{} | {}→{}",
                            tfLabel, deduped.size(), symbol, instrumentId,
                            start.toLocalTime(), end.toLocalTime());
                }
            }

        } catch (Exception e) {
            log.error("[{}] Error fetching candles", tfLabel, e);
        }
        log.info("[{}] Completed at {}", tfLabel, ZonedDateTime.now(IST).toLocalTime());
        log.info("────────────────────────────────────────────────────");
    }

    /** Aligns to the last completed interval (handles up to ±30s drift). */
    private ZonedDateTime[] getAlignedWindow(ZonedDateTime now, int compressionType) {
        ZonedDateTime marketStart = ZonedDateTime.of(now.toLocalDate(), MARKET_START, IST);
        ZonedDateTime effectiveNow = now.plusSeconds(10); // small look-ahead
        long secondsSinceStart = Duration.between(marketStart, effectiveNow).getSeconds();

        if (secondsSinceStart < compressionType) {
            return new ZonedDateTime[]{marketStart.minusSeconds(compressionType), marketStart};
        }

        long completed = secondsSinceStart / compressionType;
        ZonedDateTime alignedEnd = marketStart.plusSeconds(completed * compressionType);
        ZonedDateTime start = alignedEnd.minusSeconds(compressionType);

        long driftMs = Duration.between(now, alignedEnd).abs().toMillis();
        if (driftMs > 30000) log.warn("Scheduler drift detected: {} ms", driftMs);

        return new ZonedDateTime[]{start, alignedEnd};
    }

    private boolean isFirstCandleOfDay(ZonedDateTime end) {
        LocalTime t = end.toLocalTime();
        return !t.isBefore(LocalTime.of(9, 15)) && t.isBefore(LocalTime.of(9, 20));
    }


    private ZonedDateTime[] getPreviousDayLastCandleWindow(int compressionType) {
        LocalDate prev = CompressionUtils.getPreviousTradingDay(LocalDate.now(), holidayService);
        ZonedDateTime end = ZonedDateTime.of(prev, LocalTime.of(15, 30), IST);
        return new ZonedDateTime[]{end.minusSeconds(compressionType), end};
    }

    private ZonedDateTime[] getPreviousDayFullWindow() {
        LocalDate prev = CompressionUtils.getPreviousTradingDay(LocalDate.now(), holidayService);

        ZonedDateTime start = ZonedDateTime.of(prev, LocalTime.of(9, 15), IST);
        ZonedDateTime end   = ZonedDateTime.of(prev, LocalTime.of(15, 30), IST);

        return new ZonedDateTime[]{start, end};
    }

}
