package com.redis.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.redis.dto.UserDTO;
import com.redis.entity.User;
import com.redis.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class UserService {


    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RedisService redisService;

    Logger logger = LoggerFactory.getLogger(UserService.class);

    public User saveUser(UserDTO userDTO) {
        try {
            User user = objectMapper.convertValue(userDTO, User.class);
            user.setOnBoardDateTime(LocalDateTime.now());
            User savedUser = userRepository.save(user);
            setInRedisCache(savedUser);
            return savedUser;
        } catch (Exception e) {
            logger.error("Failed to save user with name {} and email {}", userDTO.getName(), userDTO.getEmail());
            return null;
        }
    }

    public UserDTO getUser(long id) {
        try {
            if (redisService.isRedisAvailable()) {
                Map<String, String> params = new HashMap<>();
                params.put("userId", String.valueOf(id));
                String redisKey = redisService.createRedisKey("users", params);
                if (!redisKey.isEmpty() && redisService.hasKey(redisKey)) {
                    String cachedUser = redisService.getValue(redisKey).toString();
                    return objectMapper.readValue(cachedUser, UserDTO.class);
                }
            }
            logger.info("Querying Db");
            Optional<User> optionalUser = userRepository.findById(id);
            if (optionalUser.isPresent()) {
                User user = optionalUser.get();
                setInRedisCache(user);
                return objectMapper.convertValue(user, UserDTO.class);
            }
            return null;
        } catch (Exception e) {
            logger.error("Failed to get user with Id {}. Error {}", id, e.getMessage());
            return null;
        }
    }

    public List<UserDTO> getAllUsers() {
        try {
            logger.info("Fetching all users");
            if (redisService.isRedisAvailable()) {
                String redisKey = "users:all";
                if (redisService.hasKey(redisKey)) {
                    String cachedUsers = redisService.getValue(redisKey).toString();
                    return objectMapper.readValue(cachedUsers, List.class);
                }
            }
            List<User> savedUsers = userRepository.findAll();
            List<UserDTO> users = objectMapper.convertValue(savedUsers, List.class);
            if (redisService.isRedisAvailable()) {
                String redisKey = "users:all";
                redisService.setValue(redisKey, objectMapper.writeValueAsString(users));
                redisService.setExpire(redisKey, Duration.ofMinutes(30));
            }
            return users;
        } catch (Exception e) {
            logger.error("Failed to get all users. Error {} ", e.getMessage());
            return null;
        }
    }

    public void deleteUser(long id) {
        try {
            logger.info("deleting user with Id {}", id);
            if (redisService.isRedisAvailable()) {
                String redisKey = "users:" + id;
//                if (redisService.hasKey(redisKey)) {
                redisService.deleteKey("users*");
//                }
            }
            userRepository.deleteById(id);
            redisService.deleteKey("users:all");   // make sure we not return the deleted user by fetching the users from db
        } catch (Exception e) {
            logger.error("Failed to delete the user with Id {}. Error {}", id, e.getMessage());
            String redisKey = "users:" + id;
            if (redisService.isRedisAvailable() && !redisService.hasKey(redisKey)) {
                try {
                    Optional<User> user = userRepository.findById(id);
                    if (user.isPresent()) {
                        redisService.setValue(redisKey, objectMapper.writeValueAsString(user.get()));
                    }
                } catch (Exception redisException) {
                    logger.error("Failed to reset the Redis key for user Id {}. Error {}", id, redisException.getMessage());
                }
            }
        }
    }

    private void setInRedisCache(User user) throws JsonProcessingException {
        if (redisService.isRedisAvailable()) {
            Map<String, String> params = new HashMap<>();
            params.put("userId", String.valueOf(user.getId()));
            String redisKey = redisService.createRedisKey("users", params);
            if (!redisKey.isEmpty()) {
                redisService.setValue(redisKey, objectMapper.writeValueAsString(user));
            }
        }
    }


    public void deleteAll() {
        try {
            if (redisService.isRedisAvailable()) {
                Set<String> keys = redisService.getKeysByPattern("users*");
                if (keys != null && !keys.isEmpty()) {
                    redisService.redisTemplate.delete(keys);
                    logger.info("Deleted all keys under 'users*' from Redis cache");
                } else {
                    logger.info("No keys found under 'users*' in Redis cache");
                }
            }
        } catch (Exception e) {
            logger.error("Failed to delete all keys under 'users*'. Error: {}", e.getMessage());
        }
    }


}