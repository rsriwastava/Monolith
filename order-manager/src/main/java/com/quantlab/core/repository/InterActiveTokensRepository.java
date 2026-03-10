package com.quantlab.core.repository;


import com.quantlab.core.model.InterActiveTokensDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class InterActiveTokensRepository {



    @Autowired
    @Qualifier("redisTemplateInteractiveTokens")
    private final RedisTemplate<String, InterActiveTokensDTO> redisTemplate;

    public InterActiveTokensRepository(RedisTemplate<String, InterActiveTokensDTO> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void save(String key, InterActiveTokensDTO interActiveTokensDTO) {
        redisTemplate.opsForValue().set("INTERACTIVE_"+key, interActiveTokensDTO);
    }



    public List<InterActiveTokensDTO> findAll(String key) {
        ListOperations<String, InterActiveTokensDTO> listOps = redisTemplate.opsForList();
        return listOps.range(key, 0, -1);
    }

    public void clearList(String key) {
        redisTemplate.delete(key);
    }


    public InterActiveTokensDTO find(String key) {
        return redisTemplate.opsForValue().get("INTERACTIVE_"+key);
    }


}
