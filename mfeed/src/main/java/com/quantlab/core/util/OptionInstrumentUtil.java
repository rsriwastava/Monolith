package com.quantlab.core.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sf.xts.api.sdk.marketdata.master.MasterResponseFO;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class OptionInstrumentUtil {

    private static final Logger log = LogManager.getLogger(OptionInstrumentUtil.class);

    @Autowired
    private RedisTemplate<String, String> redisTemplateList;

    @Autowired
    private ObjectMapper objectMapper;

    public static final String EXPIRY_KEY_PREFIX = "EXP_";
    public static final String SERIES = "OPTIDX";

    private static final Map<String, String> INDEX_TO_SERIES = Map.of(
            "NIFTY", "OPTIDX",
            "BANKNIFTY", "OPTIDX",
            "FINNIFTY", "OPTIDX",
            "SENSEX", "IO",
            "BANKEX", "IO"
    );


    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    // ----------------------------------------------------------
    // COMMON: Load all future expiries for index
    // ----------------------------------------------------------
    private List<LocalDateTime> loadFutureExpiries(String indexName) {
        String series = INDEX_TO_SERIES.get(indexName);
        if (series == null) {
            log.error("No series mapping found for index {}", indexName);
            return Collections.emptyList();
        }

        String expiryKey = EXPIRY_KEY_PREFIX + indexName + "_" + series;
        List<String> expiryDates = redisTemplateList.opsForList().range(expiryKey, 0, -1);

        if (expiryDates == null || expiryDates.isEmpty())
            return Collections.emptyList();

        LocalDateTime now = LocalDateTime.now();

        return expiryDates.stream()
                .map(dateStr -> {
                    try { return LocalDateTime.parse(dateStr, FMT); }
                    catch (Exception e) {
                        log.warn("Invalid expiry format: {}", dateStr);
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .filter(dt -> !dt.isBefore(now))
                .sorted()
                .collect(Collectors.toList());
    }

    // ----------------------------------------------------------
    // COMMON: Load instruments for given expiry
    // ----------------------------------------------------------
    private List<MasterResponseFO> loadInstruments(String indexName, LocalDateTime expiry) {
        String key = indexName + "_" + expiry.format(FMT);
        List<String> jsonList = redisTemplateList.opsForList().range(key, 0, -1);

        if (jsonList == null || jsonList.isEmpty())
            return Collections.emptyList();

        return jsonList.stream()
                .map(json -> {
                    try { return objectMapper.readValue(json, MasterResponseFO.class); }
                    catch (Exception e) {
                        log.error("Error parsing instrument JSON", e);
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .filter(instr -> instr.getStrikePrice() != 0)
                .sorted(Comparator.comparingDouble(MasterResponseFO::getStrikePrice))
                .collect(Collectors.toList());
    }

    // ----------------------------------------------------------
    // COMMON: Filter strike IDs within ATM ± range
    // ----------------------------------------------------------
    private Set<Integer> filterByATM(List<MasterResponseFO> instruments, double spotPrice, int range) {

        List<Double> strikes = instruments.stream()
                .map(MasterResponseFO::getStrikePrice)
                .distinct()
                .sorted()
                .toList();

        int atm = findClosestStrike(
                strikes.stream().map(Double::intValue).toList(),
                spotPrice
        );

        List<Double> filteredStrikes = strikes.stream()
                .filter(s -> Math.abs(s - atm) <= range * 100)
                .toList();

        return instruments.stream()
                .filter(instr -> filteredStrikes.contains(instr.getStrikePrice()))
                .map(MasterResponseFO::getExchangeInstrumentID)
                .collect(Collectors.toSet());
    }

    // ----------------------------------------------------------
    // MONTHLY EXPIRY (Last Tuesday of each month)
    // ----------------------------------------------------------
    public Set<Integer> getMonthlyExpiryInstrumentIds(String indexName, double spotPrice, int range) {

        List<LocalDateTime> expiries = loadFutureExpiries(indexName);
        if (expiries.isEmpty()) return Collections.emptySet();

        // group by month → take max (last expiry of month)
        Map<YearMonth, LocalDateTime> monthly = expiries.stream()
                .collect(Collectors.toMap(
                        YearMonth::from,
                        dt -> dt,
                        (oldVal, newVal) -> newVal
                ));

        LocalDateTime nextMonthlyExpiry = monthly.values().stream()
                .filter(e -> !e.isBefore(LocalDateTime.now()))
                .min(Comparator.naturalOrder())
                .orElse(null);

        if (nextMonthlyExpiry == null) return Collections.emptySet();

        log.info("Monthly expiry selected: {}", nextMonthlyExpiry);

        return filterByATM(loadInstruments(indexName, nextMonthlyExpiry), spotPrice, range);
    }

    // ----------------------------------------------------------
    //  CURRENT WEEK EXPIRY
    // ----------------------------------------------------------
    public Set<Integer> getWeeklyExpiryInstrumentIds(String indexName, double spotPrice, int range) {

        List<LocalDateTime> expiries = loadFutureExpiries(indexName);
        if (expiries.isEmpty()) return Collections.emptySet();

        List<LocalDateTime> tuesdays = expiries.stream()
                .filter(dt -> dt.getDayOfWeek() == DayOfWeek.TUESDAY)
                .sorted()
                .toList();

        if (tuesdays.isEmpty()) return Collections.emptySet();

        LocalDateTime currentWeekExpiry = tuesdays.get(0);

        log.info("Current week expiry selected: {}", currentWeekExpiry);

        return filterByATM(loadInstruments(indexName, currentWeekExpiry), spotPrice, range);
    }

    // ----------------------------------------------------------
    //  NEXT WEEK EXPIRY
    // ----------------------------------------------------------
    public Set<Integer> getNextWeekExpiryInstrumentIds(String indexName, double spotPrice, int range) {

        List<LocalDateTime> expiries = loadFutureExpiries(indexName);
        if (expiries.isEmpty()) return Collections.emptySet();

        // Sorted future expiries
        List<LocalDateTime> sorted = expiries.stream()
                .sorted()
                .toList();

        // current expiry = first expiry >= now
        LocalDateTime now = LocalDateTime.now();

        Optional<LocalDateTime> currentOpt = sorted.stream()
                .filter(dt -> !dt.isBefore(now))
                .findFirst();

        if (currentOpt.isEmpty()) return Collections.emptySet();

        LocalDateTime currentExpiry = currentOpt.get();
        int idx = sorted.indexOf(currentExpiry);

        // next expiry = next element in sorted list
        if (idx + 1 >= sorted.size()) {
            log.warn("No next expiry exists");
            return Collections.emptySet();
        }

        LocalDateTime nextExpiry = sorted.get(idx + 1);

        log.info("Current expiry = {}", currentExpiry);
        log.info("Next expiry (next week) = {}", nextExpiry);

        return filterByATM(loadInstruments(indexName, nextExpiry), spotPrice, range);
    }


    // ----------------------------------------------------------
    // Binary Search ATM Finder
    // ----------------------------------------------------------
    public int findClosestStrike(List<Integer> strikeList, double ltp) {
        if (strikeList.isEmpty()) return 0;

        int left = 0, right = strikeList.size() - 1;

        if (ltp <= strikeList.get(0)) return strikeList.get(0);
        if (ltp >= strikeList.get(right)) return strikeList.get(right);

        while (left <= right) {
            int mid = left + (right - left) / 2;
            if (strikeList.get(mid) == ltp) return strikeList.get(mid);
            if (strikeList.get(mid) < ltp) left = mid + 1;
            else right = mid - 1;
        }

        int lower = strikeList.get(right);
        int higher = strikeList.get(left);

        return (ltp - lower <= higher - ltp) ? lower : higher;
    }
}


