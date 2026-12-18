package com.jlg.machine.config;

import java.time.Duration;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    @Bean
    RedisCacheConfiguration cacheConfiguration() {
	    return RedisCacheConfiguration.defaultCacheConfig()
	      .entryTtl(Duration.ofDays(14));	      
	}
    
    @Bean
    RedisTemplate<String, Map<String, String>> redisTemplateJLGModels(RedisConnectionFactory connectionFactory) {
		RedisTemplate<String, Map<String, String>> redisTemplateJLGModels = new RedisTemplate<>();
		redisTemplateJLGModels.setConnectionFactory(connectionFactory);
		redisTemplateJLGModels.setKeySerializer(new StringRedisSerializer());
		redisTemplateJLGModels.setHashKeySerializer(new StringRedisSerializer());
		redisTemplateJLGModels.afterPropertiesSet();
	    return redisTemplateJLGModels;
	}      
}
