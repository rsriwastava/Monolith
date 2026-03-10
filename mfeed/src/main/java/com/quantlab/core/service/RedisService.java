package com.quantlab.core.service;

import com.quantlab.core.model.MarketData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RedisService {

	private static final Logger logger = LoggerFactory.getLogger(RedisService.class);

	@Autowired
	@Qualifier("redisTemplateList")
	private RedisTemplate<String, String> redisTemplate;

	@Autowired
	@Qualifier("redisTemplateObject")
	private RedisTemplate<String, Object> redisTemplateObject;

	@Autowired
	@Qualifier("redisTemplateMarketData")
	private RedisTemplate<String, MarketData> redisTemplateMarketData;

	public void flushAll() {
		redisTemplate.getConnectionFactory().getConnection().flushAll();
		logger.info("Redis cache flushed");
	}

	public void saveStringToRedis(String key, String value) {
		redisTemplate.opsForValue().set(key, value);
	}

	public String getStringFromRedis(String key) {
		return redisTemplate.opsForValue().get(key);
	}

	public void saveListToRedis(String key, List<String> result) {
		redisTemplate.delete(key);
		redisTemplate.opsForList().rightPushAll(key, result);
	}

	public List<String> getListFromRedis(String key) {
		return redisTemplate.opsForList().range(key, 0, -1);
	}

	public void saveObjectToRedis(String key, Object object) {
		redisTemplateObject.opsForValue().set(key, object);
	}

	public Object getObjectFromRedis(String key) {
		return redisTemplateObject.opsForValue().get(key);
	}

	public void saveMarketData(String key, MarketData marketData) {
		try {
			redisTemplateMarketData.opsForValue().set(key, marketData);
		} catch (Exception e) {
			logger.error("Error saving market data to Redis with key {}: {}", key, e.getMessage(), e);
		}
	}

	public MarketData findMarketData(String key) {
		MarketData marketData = null;
		try {
			marketData = redisTemplateMarketData.opsForValue().get(key);
		} catch (Exception e) {
			logger.error("Error getting market data from Redis with key {}: {}", key, e.getMessage(), e);
		}
		return marketData;
	}
}
