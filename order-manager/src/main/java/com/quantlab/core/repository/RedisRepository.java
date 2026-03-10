package com.quantlab.core.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class RedisRepository{

    @Autowired
    @Qualifier("redisTemplateList")
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    @Qualifier("redisTemplateObject")
    private RedisTemplate<String, Object> redisTemplateObject;



    public void saveStringToRedis(String key, String value) {
        redisTemplate.opsForValue().set(key, value); // Save the string value to Redis at the given key
    }

    public String getStringFromRedis(String key) {
        return redisTemplate.opsForValue().get(key); // Retrieve the string value from Redis at the given key
    }
    // Save List<String> to Redis
    public void saveListToRedis(String key, List<String> result) {
        redisTemplate.opsForList().rightPushAll(key, result); // Saves the entire list at once
    }

    // Retrieve List<String> from Redis
    public List<String> getListFromRedis(String key) {
        return redisTemplate.opsForList().range(key, 0, -1); // Get all elements from the list
    }

    // Save an Object to Redis
    public void saveObjectToRedis(String key, Object object) {
        redisTemplateObject.opsForValue().set(key, object); // Save object as a value
    }

    // Retrieve an Object from Redis
    public Object getObjectFromRedis(String key) {
        return redisTemplateObject.opsForValue().get(key); // Get object by key
    }



}

