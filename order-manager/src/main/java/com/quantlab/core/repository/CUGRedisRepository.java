package com.quantlab.core.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.util.List;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CUGRedisRepository {



    private final RedisTemplate<String, Object> redisTemplateForKeys;
    private final ObjectMapper objectMapper;

    public CUGRedisRepository(RedisTemplate<String, Object> redisTemplateForKeys, ObjectMapper objectMapper) {
        this.redisTemplateForKeys = redisTemplateForKeys;
        this.objectMapper = objectMapper;
    }


    public List<String> getCUGUsers(String key) {
        Object value = redisTemplateForKeys.opsForValue().get(key);
        if (value == null) {
            return null;
        }

        try {
            return objectMapper.readValue(value.toString(), List.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize getCUGUsers key into CUGRedisService", e);
        }
    }

    public boolean saveCUGUsers(String key, List<String> cugUsers) {
        try {
            String serializedValue = objectMapper.writeValueAsString(cugUsers);
            redisTemplateForKeys.opsForValue().set(key, serializedValue);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize CUGUsers in CUGRedisService", e);
        }
    }


}
