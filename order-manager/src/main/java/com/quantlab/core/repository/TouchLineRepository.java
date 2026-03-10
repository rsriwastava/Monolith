package com.quantlab.core.repository;

import com.quantlab.core.model.TouchlineBinaryResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class TouchLineRepository {

    @Autowired
    @Qualifier("redisTemplateForTouchlineBinaryResposne")
    private final RedisTemplate<String, TouchlineBinaryResponse> redisTemplate;

    public TouchLineRepository(RedisTemplate<String, TouchlineBinaryResponse> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void save(String key, TouchlineBinaryResponse touchLine) {
        try {
            redisTemplate.opsForValue().set(key, touchLine);
        } catch (Exception e) {
            // Log the exception details
            System.err.println("Error setting value in Redis: " + e.getMessage());
            e.printStackTrace();
        }

    }

    public TouchlineBinaryResponse find(String key) {
        TouchlineBinaryResponse touchlineBinaryResposne = null;
        try {
            touchlineBinaryResposne = redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            // Log the exception details
            System.err.println("Error getting value in Redis: " + e.getMessage());
            e.printStackTrace();
        }finally {
            if (touchlineBinaryResposne == null) {
                System.out.println("No data found for key: " + key);
            }
        }
        return touchlineBinaryResposne;
    }

    public void delete(String key) {
        try {
            redisTemplate.delete(key);
        } catch (Exception e) {
            // Log the exception details
            System.err.println("Error deleting value in Redis: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
