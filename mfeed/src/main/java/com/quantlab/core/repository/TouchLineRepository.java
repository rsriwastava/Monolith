package com.quantlab.core.repository;

import com.sf.xts.api.sdk.marketdata.response.TouchlineBinaryResposne;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TouchLineRepository {

    private static final Logger logger = LoggerFactory.getLogger(TouchLineRepository.class);

    @Autowired
    @Qualifier("redisTemplate1")
    private final RedisTemplate<String, TouchlineBinaryResposne> redisTemplate;

    @Autowired
    @Qualifier("redisTemplateList2")
    private final RedisTemplate<String, String> redisTemplateList2;

    public TouchLineRepository(RedisTemplate<String, TouchlineBinaryResposne> redisTemplate,
                               @Qualifier("redisTemplateList2") RedisTemplate<String, String> redisExpiryDatesTemplate) {
        this.redisTemplate = redisTemplate;
        this.redisTemplateList2 = redisExpiryDatesTemplate;
    }

    public void save(String key, TouchlineBinaryResposne touchLine) {
        try {
            redisTemplate.opsForValue().set(key, touchLine);
        } catch (Exception e) {
            logger.error("Error saving touchline to Redis with key {}: {}", key, e.getMessage(), e);
        }
    }

    public List<String> fetchExpiryDates(String listKey) {
        List<String> redisData = null;
        try {
            redisData = redisTemplateList2.opsForList().range(listKey, 0, -1);
        } catch (Exception e) {
            logger.error("Error fetching expiry dates from Redis with key {}: {}", listKey, e.getMessage(), e);
        }
        return redisData;
    }

    public TouchlineBinaryResposne find(String key) {
        TouchlineBinaryResposne touchlineBinaryResposne = null;
        try {
            touchlineBinaryResposne = redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            logger.error("Error getting touchline from Redis with key {}: {}", key, e.getMessage(), e);
        }
        return touchlineBinaryResposne;
    }

    public void delete(String key) {
        try {
            redisTemplate.delete(key);
        } catch (Exception e) {
            logger.error("Error deleting touchline from Redis with key {}: {}", key, e.getMessage(), e);
        }
    }
}



//}
//public void saveList(String key, TouchlineBinaryResposne touchLine) {
//            redisTemplate.opsForValue().set(key, touchLine);
//
//        }
//
//        public List<TouchlineBinaryResposne> findAll(String key) {
//            ListOperations<String, TouchlineBinaryResposne> listOps = redisTemplate.opsForList();
//            return listOps.range(key, 0, -1);
//        }
//
//        public void clearList(String key) {
//            redisTemplate.delete(key);
//        }
//    }
