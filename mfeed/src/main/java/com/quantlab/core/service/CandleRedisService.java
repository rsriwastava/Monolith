package com.quantlab.core.service;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.quantlab.core.model.CandleData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;

@Service
@Slf4j
public class CandleRedisService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate; // perfect for list ops (string keys + string values)

    private final ObjectMapper mapper = new ObjectMapper();

    public void pushCandle(String symbol, String timeframe, CandleData candle) {
        try {
            String key = String.format("candle:%s:%s", symbol, timeframe);
            String json = mapper.writeValueAsString(candle);

            List<String> existing = stringRedisTemplate.opsForList().range(key, 0, -1);
            if (existing != null && existing.stream().anyMatch(e -> e.contains("\"epochTime\":" + candle.getEpochTime()))) {
                log.info("Skipping duplicate candle for {}:{}", key, candle.getEpochTime());
                return;
            }

            stringRedisTemplate.opsForList().rightPush(key, json);

            log.info("[{}] Pushed candle to Redis list | time={} | listSize={}",
                    key, candle.getEpochTime(), stringRedisTemplate.opsForList().size(key));

        } catch (Exception e) {
            log.error("Error pushing candle for {} {}", symbol, timeframe, e);
        }
    }

    public List<CandleData> getCandles(String symbol, String timeframe, int lastN) {
        try {
            String key = String.format("candle:%s:%s", symbol, timeframe);
            long listSize = Optional.ofNullable(stringRedisTemplate.opsForList().size(key)).orElse(0L);
            if (listSize == 0) return Collections.emptyList();

            long start = Math.max(0, listSize - lastN);
            long end = listSize - 1;

            List<String> jsonList = stringRedisTemplate.opsForList().range(key, start, end);
            if (jsonList == null) return Collections.emptyList();

            List<CandleData> candles = new ArrayList<>();
            for (String json : jsonList) {
                try {
                    candles.add(mapper.readValue(json, CandleData.class));
                } catch (Exception ex) {
                    log.error("Error deserializing candle JSON for {} {}", symbol, timeframe, ex);
                }
            }

            return candles.stream()
                    .sorted(Comparator.comparingLong(CandleData::getEpochTime))
                    .toList();

        } catch (Exception e) {
            log.error("Error fetching candles from Redis for {} {}", symbol, timeframe, e);
            return Collections.emptyList();
        }
    }
}


