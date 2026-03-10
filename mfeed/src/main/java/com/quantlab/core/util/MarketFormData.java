package com.quantlab.core.util;

import com.quantlab.core.model.ExpiryDatesDTO;
import com.quantlab.core.model.SyntheticForList;
import com.quantlab.core.repository.MasterRepository;
import com.quantlab.core.repository.SyntheticPriceListRepository;
import com.quantlab.core.service.TouchLineService;
import com.sf.xts.api.sdk.marketdata.master.MasterResponseFO;
import com.sf.xts.api.sdk.marketdata.response.TouchlineBinaryResposne;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Component
public class MarketFormData {
    private static final Logger logger = LoggerFactory.getLogger(MarketFormData.class);
    
    // Static DateTimeFormatter - thread-safe, reusable (avoid creating per call)
    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    public static final ArrayList<String> EXPIRYVALUE = new ArrayList<>(List.of("EXP_SENSEX_IO", "EXP_NIFTY_FUTIDX", "EXP_NIFTY_OPTIDX", "EXP_BANKEX_IF", "EXP_BANKNIFTY_FUTIDX", "EXP_FINNIFTY_OPTIDX", "EXP_BANKNIFTY_OPTIDX", "EXP_FINNIFTY_FUTIDX", "EXP_BANKEX_IO", "EXP_SENSEX_IF"));

    // Thread-safe maps for concurrent access
    public static final Map<String, MasterResponseFO> redisMasterResponseFOData = new ConcurrentHashMap<>();
    public static final Map<String, ArrayList<LocalDateTime>> redisFetchedData = new ConcurrentHashMap<>();
    public static volatile Map<String, List<String>> redisFetchedIndexExpiry = new ConcurrentHashMap<>();
    public static final Map<String, ExpiryDatesDTO> indexExpiryDates = new ConcurrentHashMap<>();
    public static final Map<String, List<Integer>> redisIndexStrikePrices = new ConcurrentHashMap<>();
    
    // Cache for TouchLine data to reduce Redis reads
    private static final Map<String, CachedTouchLine> touchLineCache = new ConcurrentHashMap<>();
    private static final long CACHE_TTL_MS = 100; // Cache for 100ms - enough to batch reads within same tick cycle
    
    // Cache for synthetic ATM calculations
    private static final Map<String, CachedSyntheticAtm> syntheticAtmCache = new ConcurrentHashMap<>();
    private static final double ATM_CACHE_THRESHOLD = 50.0; // Recalculate if spot moves more than 50 points
    
    // Thread-safe initialization flag
    private static volatile boolean expiryDataInitialized = false;
    private static final Object INIT_LOCK = new Object();

    @Autowired
    TouchLineService touchLineService;

    @Autowired
    MasterRepository masterRepository;

    @Autowired
    SyntheticPriceListRepository syntheticPriceListRepository;
    
    /**
     * Get TouchLine data with caching to reduce Redis reads.
     */
    private TouchlineBinaryResposne getCachedTouchLine(String instrumentId) {
        String key = instrumentId;
        CachedTouchLine cached = touchLineCache.get(key);
        long now = System.currentTimeMillis();
        
        if (cached != null && (now - cached.timestamp) < CACHE_TTL_MS) {
            return cached.data;
        }
        
        // Fetch from Redis and cache
        TouchlineBinaryResposne data = touchLineService.getTouchLine(instrumentId);
        if (data != null) {
            touchLineCache.put(key, new CachedTouchLine(data, now));
        }
        return data;
    }
    
    /**
     * Clear TouchLine cache - call this periodically or when needed.
     */
    public void clearTouchLineCache() {
        touchLineCache.clear();
    }
    
    // Inner class for cached TouchLine data
    private static class CachedTouchLine {
        final TouchlineBinaryResposne data;
        final long timestamp;
        
        CachedTouchLine(TouchlineBinaryResposne data, long timestamp) {
            this.data = data;
            this.timestamp = timestamp;
        }
    }
    
    // Inner class for cached synthetic ATM
    private static class CachedSyntheticAtm {
        final double syntheticPrice;
        final double spotPriceAtCalculation;
        final long timestamp;
        
        CachedSyntheticAtm(double syntheticPrice, double spotPriceAtCalculation, long timestamp) {
            this.syntheticPrice = syntheticPrice;
            this.spotPriceAtCalculation = spotPriceAtCalculation;
            this.timestamp = timestamp;
        }
    }


    public Map<String, List<String>> getInstrumentExpiryDates(ArrayList<String> expiryInstrumentIds) {
        Map<String, List<String>> redisData = new HashMap<>();
        for (String instrumentId : expiryInstrumentIds) {
            List<String> dates = touchLineService.getExpiryDates(instrumentId);
            redisData.put(instrumentId,dates);
        }
        return redisData;
    }
    void getRedisDates() {
        redisFetchedIndexExpiry = getInstrumentExpiryDates(EXPIRYVALUE);
    }
    
    /**
     * Thread-safe initialization of expiry data.
     * Uses double-checked locking pattern.
     */
    private void ensureExpiryDataInitialized() {
        if (!expiryDataInitialized) {
            synchronized (INIT_LOCK) {
                if (!expiryDataInitialized) {
                    getRedisDates();
                    Map<String, ArrayList<LocalDateTime>> processed = processRedisData();
                    redisFetchedData.clear();
                    redisFetchedData.putAll(processed);
                    getRedisMasterResponseFO();
                    expiryDataInitialized = true;
                    logger.info("Expiry data initialized successfully");
                }
            }
        }
    }

    public double getSynthaticAtm(MasterResponseFO master, double spotprice) {
        ensureExpiryDataInitialized();
        
        try {
            // Check cache first - if spot hasn't moved much, return cached value
            String cacheKey = master.getInstrumentType() + "_" + master.getContractExpiration();
            CachedSyntheticAtm cached = syntheticAtmCache.get(cacheKey);
            if (cached != null && Math.abs(spotprice - cached.spotPriceAtCalculation) < ATM_CACHE_THRESHOLD) {
                return cached.syntheticPrice;
            }
            
            List<Integer> strikeList = redisIndexStrikePrices.get(master.getInstrumentType());
            String strikeType = "CE";
            if (master.getOptionType().equals("3"))
                strikeType = "CE";
            else if (master.getOptionType().equals("4"))
                strikeType = "PE";
            else return spotprice;
            
            Integer atmStrike = findClosestStrike(strikeList, spotprice);
            if (atmStrike == 0) {
                return spotprice; // No valid strike found
            }
            
            String callKey = master.getInstrumentType().toUpperCase(Locale.ROOT) +
                    getExpiryShotDateByIndex(master.getContractExpiration()) +
                    "-" + atmStrike + "CE";
            String putKey = master.getInstrumentType().toUpperCase(Locale.ROOT) +
                    getExpiryShotDateByIndex(master.getContractExpiration()) +
                    "-" + atmStrike + "PE";
            
            // Use cached TouchLine reads
            MasterResponseFO callMaster = getMasterResponse(callKey);
            MasterResponseFO putMaster = getMasterResponse(putKey);
            
            if (callMaster == null || putMaster == null) {
                return spotprice;
            }
            
            TouchlineBinaryResposne callData = getCachedTouchLine(String.valueOf(callMaster.getExchangeInstrumentID()));
            TouchlineBinaryResposne putData = getCachedTouchLine(String.valueOf(putMaster.getExchangeInstrumentID()));
            
            if (callData == null || putData == null) {
                return spotprice;
            }

            double adjustment = callData.getLTP() - putData.getLTP();
            double syntheticPrice = atmStrike + adjustment;
            
            // Cache the result
            syntheticAtmCache.put(cacheKey, new CachedSyntheticAtm(syntheticPrice, spotprice, System.currentTimeMillis()));
            
            // Calculate synthetic spot (Mahir changed the spotprice to atmStrike as Rajesh sir asked)
            return syntheticPrice;
        } catch (Exception e) {
            logger.debug("Error calculating synthetic ATM: {}", e.getMessage());
            return spotprice;
        }
    }

    public double getSyntheticPrice(String underling, TouchlineBinaryResposne marketData) {
        ensureExpiryDataInitialized();
        
        try {
            ExpiryDatesDTO master = indexExpiryDates.get(getIndexName(underling));
            if (master == null || master.getCurrentWeek() == null) {
                logger.debug("No expiry data for {}", underling);
                return marketData.getLTP();
            }
            List<Integer> strikeList = redisIndexStrikePrices.get(underling);
            Integer atmStrike = findClosestStrike(strikeList, marketData.getOpen());
            logger.debug("Synthetic {}, atmStrike = {}", underling, atmStrike);
            
            String callKey = underling.toUpperCase(Locale.ROOT) +
                    getExpiryShotDateByIndex(master.getCurrentWeek().toString()) +
                    "-" + atmStrike + "CE";
            String putKey = underling.toUpperCase(Locale.ROOT) +
                    getExpiryShotDateByIndex(master.getCurrentWeek().toString()) +
                    "-" + atmStrike + "PE";
            
            MasterResponseFO callMaster = getMasterResponse(callKey);
            MasterResponseFO putMaster = getMasterResponse(putKey);
            
            if (callMaster == null || putMaster == null) {
                return marketData.getLTP();
            }
            
            // Use cached TouchLine reads
            TouchlineBinaryResposne callData = getCachedTouchLine(String.valueOf(callMaster.getExchangeInstrumentID()));
            TouchlineBinaryResposne putData = getCachedTouchLine(String.valueOf(putMaster.getExchangeInstrumentID()));
            
            if (callData == null || putData == null) {
                return marketData.getLTP();
            }

            double adjustment = callData.getLTP() - putData.getLTP();

            // Calculate synthetic spot
            return atmStrike + adjustment;
        } catch (Exception e) {
            logger.debug("Error calculating synthetic price: {}", e.getMessage());
            return marketData.getLTP();
        }
    }



    public void getSyntheticList(String underling, TouchlineBinaryResposne marketData) {
        ensureExpiryDataInitialized();
        
        try {
            SyntheticForList syntheticForList = new SyntheticForList();

            ExpiryDatesDTO master = indexExpiryDates.get(getIndexName(underling));
            if (master == null || master.getCurrentWeek() == null) {
                logger.debug("No expiry dates found for {}", underling);
                return;
            }

            List<Integer> strikeList = redisIndexStrikePrices.get(underling);
            if (strikeList == null || strikeList.isEmpty()) {
                logger.debug("No strike list found for {}", underling);
                return;
            }
            
            Integer aatmStrike = findClosestStrike(strikeList, marketData.getOpen());
            String acallKey = underling.toUpperCase(Locale.ROOT) +
                    getExpiryShotDateByIndex(master.getCurrentWeek().toString()) +
                    "-" + aatmStrike + "CE";
            String aputKey = underling.toUpperCase(Locale.ROOT) +
                    getExpiryShotDateByIndex(master.getCurrentWeek().toString()) +
                    "-" + aatmStrike + "PE";
            
            MasterResponseFO acallMaster = getMasterResponse(acallKey);
            MasterResponseFO aputMaster = getMasterResponse(aputKey);
            
            if (acallMaster == null || aputMaster == null) {
                return;
            }
            
            // Use cached TouchLine reads - reduces 6 Redis reads to potentially 0 if cached
            TouchlineBinaryResposne acallData = getCachedTouchLine(String.valueOf(acallMaster.getExchangeInstrumentID()));
            TouchlineBinaryResposne aputData = getCachedTouchLine(String.valueOf(aputMaster.getExchangeInstrumentID()));
            
            if (acallData == null || aputData == null) {
                return;
            }

            Integer atmStrike = findClosestStrike(strikeList, marketData.getLTP());
            String callKey = underling.toUpperCase(Locale.ROOT) +
                    getExpiryShotDateByIndex(master.getCurrentWeek().toString()) +
                    "-" + atmStrike + "CE";
            String putKey = underling.toUpperCase(Locale.ROOT) +
                    getExpiryShotDateByIndex(master.getCurrentWeek().toString()) +
                    "-" + atmStrike + "PE";
            
            MasterResponseFO callMaster = getMasterResponse(callKey);
            MasterResponseFO putMaster = getMasterResponse(putKey);
            
            if (callMaster == null || putMaster == null) {
                return;
            }
            
            TouchlineBinaryResposne callData = getCachedTouchLine(String.valueOf(callMaster.getExchangeInstrumentID()));
            TouchlineBinaryResposne putData = getCachedTouchLine(String.valueOf(putMaster.getExchangeInstrumentID()));
            
            if (callData == null || putData == null) {
                return;
            }

            String futureKey = underling.toUpperCase(Locale.ROOT) +
                    getExpiryShotDateByIndex(master.getCurrentMonth().toString()) + "FUTURE";
            
            MasterResponseFO futureMaster = getMasterResponse(futureKey);
            if (futureMaster == null) {
                return;
            }
            
            TouchlineBinaryResposne futureData = getCachedTouchLine(String.valueOf(futureMaster.getExchangeInstrumentID()));
            if (futureData == null) {
                return;
            }

            syntheticForList.setLut(marketData.getLut());
            syntheticForList.setPrice(marketData.getLTP());
            syntheticForList.setSPrice(marketData.getLTP() + (acallData.getLTP() - aputData.getLTP()));
            syntheticForList.setSpotPE(putData.getLTP());
            syntheticForList.setSpotCE(callData.getLTP());
            syntheticForList.setAncherCE(acallData.getLTP());
            syntheticForList.setAncherPE(aputData.getLTP());
            syntheticForList.setFuture(futureData.getLTP());
            syntheticForList.setTimestamp(LocalDateTime.now().toString());
            syntheticForList.setAncherParity(acallData.getLTP() - aputData.getLTP());
            syntheticForList.setAncherATM(aatmStrike);
            syntheticForList.setSpotATM(atmStrike);

            syntheticPriceListRepository.save(underling, syntheticForList);

        } catch (Exception e) {
            logger.debug("Error calculating synthetic list for {}: {}", underling, e.getMessage());
        }
    }


    public int findClosestStrike(List<Integer> strikeList, double ltp) throws Exception {
        if (strikeList == null || strikeList.isEmpty()) {
            return 0;
        }
        int left = 0, right = strikeList.size() - 1;

        if (ltp <= strikeList.get(0)) return strikeList.get(0);
        if (ltp >= strikeList.get(right)) return strikeList.get(right);

        // Binary Search to find closest strikes
        while (left <= right) {
            int mid = left + (right - left) / 2;
            if (strikeList.get(mid) == ltp) {
                return strikeList.get(mid);
            } else if (strikeList.get(mid) < ltp) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }

        // left is now the index of the closest higher value
        // right is the index of the closest lower value
        int lower = strikeList.get(right);
        int higher = strikeList.get(left);

        // Return the nearest value
        return (ltp - lower <= higher - ltp) ? lower : higher;
    }


    public Map<String, ArrayList<LocalDateTime>> processRedisData(){

        Map<String,ArrayList<LocalDateTime>> finalData = new HashMap<>();
        try {
            for (Map.Entry<String, List<String>> indexEntry : redisFetchedIndexExpiry.entrySet()) {
                List<String> stringArray = indexEntry.getValue();
                ArrayList<LocalDateTime> dateTimeList = new ArrayList<>();
                for (String dateTimeStr : stringArray) {
                    dateTimeList.add(LocalDateTime.parse(dateTimeStr));
                }
                dateTimeList.sort((d1, d2) -> d1.compareTo(d2));
                finalData.put(indexEntry.getKey(), dateTimeList);
            }

            for (Map.Entry<String, ArrayList<LocalDateTime>> indexData : finalData.entrySet()) {
                ArrayList<LocalDateTime> dates = indexData.getValue();
                ExpiryDatesDTO expiryDatesDTO = new ExpiryDatesDTO();
                expiryDatesDTO.setCurrentWeek(indexData.getValue().get(0));
                expiryDatesDTO.setNextWeek(indexData.getValue().get(1));

                LocalDateTime lastDateInCurrentMonth = dates.stream()
                        .filter(date -> date.getYear() == expiryDatesDTO.getCurrentWeek().getYear() && date.getMonth() == expiryDatesDTO.getCurrentWeek().getMonth())
                        .max(Comparator.naturalOrder())
                        .orElse(null);

                LocalDateTime lastDateInNextMonth = dates.stream()
                        .filter(date -> date.isAfter(expiryDatesDTO.getCurrentWeek()) && (date.getMonthValue() != expiryDatesDTO.getCurrentWeek().getMonthValue() || date.getYear() != expiryDatesDTO.getCurrentWeek().getYear()))
                        .map(date -> LocalDateTime.of(date.getYear(), date.getMonth(), 1, 0, 0))
                        .distinct()
                        .sorted()
                        .findFirst()
                        .flatMap(nextMonth -> dates.stream()
                                .filter(date -> date.getYear() == nextMonth.getYear() && date.getMonth() == nextMonth.getMonth())
                                .max(Comparator.naturalOrder()))
                        .orElse(null);
                String indexName = getIndexName(indexData.getKey());
                expiryDatesDTO.setCurrentMonth(lastDateInCurrentMonth);
                expiryDatesDTO.setNextMonth(lastDateInNextMonth);
             //   logger.info("the current index = " + indexData.getKey());
              //  logger.info("the expiryDatedDTO = " + expiryDatesDTO.toString());
                indexExpiryDates.put(indexName, expiryDatesDTO);
            }
            return finalData;
        }catch (Exception e){
           // logger.error("Error while processing Redis data: " + e.getMessage());
            return Collections.emptyMap();
        }
    }

    void getRedisMasterResponseFO() {
        try {
            List<MasterResponseFO> redisMasterResponse = new ArrayList<>();
            indexExpiryDates.forEach((key, value) -> {
                List<MasterResponseFO> masterResponseFOS = fetchAllMasterResponses(key, value);
                redisMasterResponse.addAll(masterResponseFOS);
                Set<Integer> strikeList = new HashSet<>();
                for (MasterResponseFO master : masterResponseFOS) {
                    String suffix = "";
                    if (master.getOptionType() == null)
                        suffix = "FU";
                    else if (master.getOptionType().equals("3"))
                        suffix = "CE";
                    else if (master.getOptionType().equals("4"))
                        suffix = "PE";
                    else
                        suffix = "OTHERS";
                    strikeList.add((int) master.getStrikePrice());
                    String masterKey = master.getInstrumentType() + master.getContractExpiration() + master.getStrikePrice() + suffix;
                    redisMasterResponseFOData.put(masterKey, master);
                }
                ArrayList<Integer> sortedStrikesList = new ArrayList<>(strikeList);
                Collections.sort(sortedStrikesList);
                redisIndexStrikePrices.put(key, sortedStrikesList);
            });
        } catch (Exception e) {
          //  logger.error("error in the getRedisMasterResponseFO ,"+e.getMessage());
        }
    }


    public List<MasterResponseFO> fetchAllMasterResponses(String key, ExpiryDatesDTO value) {
        List<MasterResponseFO> redisMasterResponse = new ArrayList<>();
        if (value == null) {
            logger.warn("ExpiryDatesDTO is null for key: {}", key);
            return redisMasterResponse;
        }
        
        try {
            // Fetch for current week (null-safe)
            if (value.getCurrentWeek() != null) {
                String timeStamp = value.getCurrentWeek().format(ISO_FORMATTER);
                List<MasterResponseFO> limited = masterRepository.fetchMasterResponseFO(key + "_" + timeStamp);
                if (limited != null)
                    redisMasterResponse.addAll(limited);
            }

            // Fetch for next week (null-safe)
            if (value.getNextWeek() != null) {
                String timeStamp = value.getNextWeek().format(ISO_FORMATTER);
                List<MasterResponseFO> limited = masterRepository.fetchMasterResponseFO(key + "_" + timeStamp);
                if (limited != null)
                    redisMasterResponse.addAll(limited);
            }

            // Fetch for current month (null-safe)
            if (value.getCurrentMonth() != null) {
                String timeStamp = value.getCurrentMonth().format(ISO_FORMATTER);
                List<MasterResponseFO> limited = masterRepository.fetchMasterResponseFO(key + "_" + timeStamp);
                if (limited != null)
                    redisMasterResponse.addAll(limited);
            }

            // Fetch for next month (null-safe)
            if (value.getNextMonth() != null) {
                String timeStamp = value.getNextMonth().format(ISO_FORMATTER);
                List<MasterResponseFO> limited = masterRepository.fetchMasterResponseFO(key + "_" + timeStamp);
                if (limited != null)
                    redisMasterResponse.addAll(limited);
            }
        } catch (Exception e) {
            logger.error("Error fetching Redis master data for {}: {}", key, e.getMessage());
        }
        return redisMasterResponse;
    }

    private String getIndexName(String indexName) {
        String finalName = indexName;
        String[] parts = indexName.split("_");
        if (parts.length > 2) {
            if (parts[2].equalsIgnoreCase("FUTIDX") || parts[2].equalsIgnoreCase("IF"))
                finalName = parts[1] + "_FUTURE";
            else
                finalName = parts[1];
        }
        return finalName;
    }


    public String getExpiryShotDateByIndex(String date) {

        return LocalDateTime.parse(date).toLocalDate().toString();
    }

    public MasterResponseFO getMasterResponse(String key) {
        try {
            MasterResponseFO responseFO = masterRepository.find(key);
            if (responseFO != null)
                return responseFO;
//            throw new RuntimeException("no Master data found for key = "+key);
        } catch (Exception e) {
       //     e.printStackTrace();
//            logger.error("Error fetching master data for key: " +key );
//            logger.error(e.getMessage());

        }
//        return null;
        return null;
    }

}
