package com.redis.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.Set;

@Service
public class RedisService {

    @Autowired
    RedisTemplate<String, Object> redisTemplate;

    @Value("${redis.flag.enable}")
    private String redisFlagEnable;

    Logger logger = LoggerFactory.getLogger(RedisService.class);

    public boolean isRedisAvailable() {
        if ((!Boolean.parseBoolean(redisFlagEnable))) {
            logger.warn("Redis is not reachable");
            return false;
        }
        try {
            RedisConnection redisConnection = redisTemplate.getConnectionFactory().getConnection();
            String res = redisConnection.ping();
            logger.info("Redis connection established successfully");
            return "PONG".equals(res);
        } catch (Exception e) {
            logger.error("Failed to establish Redis connection ",e);
            return false;
        }
    }

    public void setValue(String key, Object value) {
        try {
            logger.info("Storing in redis cache");
            redisTemplate.opsForValue().set(key, value);
        } catch (Exception e) {
            logger.error("Failed to set value for Key {}  Error ::: {}", key,e.getMessage());
        }
    }

    public Object getValue(String key) {
        try {
            logger.info("Getting from redis cache");
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            logger.error("Failed to get value for Key {} ", key);
            return null;
        }
    }

    public boolean hasKey(String key) {
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            logger.error("Failed to check if redis has Key {} ", key);
            return false;
        }
    }

    public Set<String> getKeysByPattern(String pattern) {
        try {
            return redisTemplate.keys(pattern);
        } catch (Exception e) {
            logger.error("Failed to get Keys with pattern {} ", pattern);
            return null;
        }
    }

    public boolean setExpire(String key, Duration timeoutDuration) {
        try {
            return Boolean.TRUE.equals(redisTemplate.expire(key, timeoutDuration));
        } catch (Exception e) {
            logger.info("Failed to set Expiration for key {} ", key);
            return false;
        }

    }

    public boolean deleteKey(String key) {
        try {
            logger.info("Removing {} from Redis cache",key);
            return Boolean.TRUE.equals(redisTemplate.delete(key));
        } catch (Exception e) {
            logger.info("Failed to delete the key {}", key);
            return false;
        }
    }

    public String createRedisKey(String apiName, Map<String, String> params) {
        StringBuilder redisKey = new StringBuilder();
        if (apiName == null || params == null || params.isEmpty()) {
            logger.warn("Can not create a Redis key with insufficient info");
            return "";
        }
        redisKey.append(apiName).append(":");
        params.forEach((key, value) -> redisKey.append(key).append("=").append(value).append(":"));
        return redisKey.toString().trim().substring(0,redisKey.toString().trim().length()-1);
    }
}
