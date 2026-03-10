package com.quantlab.core.config;

import com.sf.xts.api.sdk.marketdata.master.MasterResponseFO;
import com.quantlab.core.model.*;
import com.sf.xts.api.sdk.marketdata.response.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    @Bean({ "redisTemplate", "redisTemplate5" })
    public RedisTemplate<String, MasterResponseFO> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, MasterResponseFO> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        return template;
    }

    @Bean({ "redisTemplateString", "redisTemplateList", "redisTemplateList2", "redisTemplateForKeys" })
    public RedisTemplate<String, String> redisTemplateString(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, String> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new StringRedisSerializer());
        return template;
    }

    @Bean({ "redisTemplateObject", "redisTemplateForKeysObject" })
    public RedisTemplate<String, Object> redisTemplateObject(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        return template;
    }

    @Bean("redisTemplateMarketData")
    public RedisTemplate<String, MarketData> redisTemplateMarketData(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, MarketData> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        return template;
    }

    @Bean("redisTemplateForOrderDetails")
    public RedisTemplate<String, OrderDetails> redisTemplateOrderDetails(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, OrderDetails> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        return template;
    }

    @Bean("redisTemplateInteractiveTokens")
    public RedisTemplate<String, InterActiveTokensDTO> redisTemplateInterActiveTokensDTO(
            RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, InterActiveTokensDTO> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        return template;
    }

    @Bean("redisTemplateForTouchlineBinaryResposne")
    public RedisTemplate<String, TouchlineBinaryResponse> redisTemplateTouchLineBinaryResponse(
            RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, TouchlineBinaryResponse> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        return template;
    }

    @Bean("redisTemplate1")
    public RedisTemplate<String, TouchlineBinaryResposne> redisTemplateTouchLineBinaryResposneTypo(
            RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, TouchlineBinaryResposne> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        return template;
    }

    @Bean("redisTemplateSyntheticList")
    public RedisTemplate<String, SyntheticForList> redisTemplateSyntheticForList(
            RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, SyntheticForList> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        return template;
    }

    @Bean("redisTemplate3")
    public RedisTemplate<String, OpenInterestBinaryResponse> redisTemplateOpenInterestBinaryResponse(
            RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, OpenInterestBinaryResponse> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        return template;
    }

    @Bean("redisTemplateSynthetic")
    public RedisTemplate<String, SyntheticPrice> redisTemplateSyntheticPrice(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, SyntheticPrice> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        return template;
    }

    @Bean("redisTemplate2")
    public RedisTemplate<String, MarketDepthBinaryResponse> redisTemplateMarketDepthBinaryResponse(
            RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, MarketDepthBinaryResponse> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        return template;
    }
}
