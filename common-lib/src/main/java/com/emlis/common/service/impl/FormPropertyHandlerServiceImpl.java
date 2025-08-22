package com.emlis.common.service.impl;

import com.emlis.common.service.FormPropertyHandlerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * Implementation of the {@link FormPropertyHandlerService} interface.
 * Handles storing and retrieving form item/block properties using Redis.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FormPropertyHandlerServiceImpl implements FormPropertyHandlerService {

    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * Generates a unique Redis key for storing/retrieving form item or block properties.
     *
     * @param formName  the name of the form
     * @param blockName the name of the block
     * @param itemName  the name of the item (optional for block)
     * @param userId    the user identifier
     * @return a Redis key in the format form:block:item:user
     */
    private String getPropertyKey(String formName, String blockName, String itemName, String userId) {
        return formName + ":" + blockName + ":" + itemName + ":" + userId;
    }

    /**
     * Stores a property value associated with a specific form item for a user.
     *
     * @param formName  the name of the form
     * @param blockName the name of the block
     * @param itemName  the name of the item
     * @param userId    the user's ID
     * @param value     the value to be stored
     */
    @Override
    public void setItemProperty(String formName, String blockName, String itemName, String userId, Object value) {
        String key = getPropertyKey(formName, blockName, itemName, userId);
        try {
            log.info("Storing item property: key={}, value={}", key, value);
            redisTemplate.opsForValue().set(key, value);
            log.debug("Item property stored successfully for key: {}", key);
        } catch (Exception e) {
            log.error("Failed to store item property for key: {}. Error: {}", key, e.getMessage(), e);
        }
    }

    /**
     * Retrieves a property value associated with a specific form item for a user.
     *
     * @param formName  the name of the form
     * @param blockName the name of the block
     * @param itemName  the name of the item
     * @param userId    the user's ID
     * @return the stored value, or null if not found
     */
    @Override
    public Object getItemProperty(String formName, String blockName, String itemName, String userId) {
        String key = getPropertyKey(formName, blockName, itemName, userId);
        try {
            log.info("Retrieving item property for key: {}", key);
            Object value = redisTemplate.opsForValue().get(key);
            log.debug("Item property retrieved: key={}, value={}", key, value);
            return value;
        } catch (Exception e) {
            log.error("Failed to retrieve item property for key: {}. Error: {}", key, e.getMessage(), e);
            return null;
        }
    }

    /**
     * Stores a property value associated with a specific block for a user.
     *
     * @param formName  the name of the form
     * @param blockName the name of the block
     * @param userId    the user's ID
     * @param itemName  the name to use as a sub-key within the block
     * @param value     the value to be stored
     */
    @Override
    public void setBlockProperty(String formName, String blockName, String userId, String itemName, Object value) {
        String key = getPropertyKey(formName, blockName, itemName, userId);
        try {
            log.info("Storing block property: key={}, value={}", key, value);
            redisTemplate.opsForValue().set(key, value);
            log.debug("Block property stored successfully for key: {}", key);
        } catch (Exception e) {
            log.error("Failed to store block property for key: {}. Error: {}", key, e.getMessage(), e);
        }
    }

    /**
     * Retrieves a property value associated with a specific block for a user.
     *
     * @param formName  the name of the form
     * @param blockName the name of the block
     * @param itemName  the name to use as a sub-key within the block
     * @param userId    the user's ID
     * @return the stored value, or null if not found
     */
    @Override
    public Object getBlockProperty(String formName, String blockName, String itemName, String userId) {
        String key = getPropertyKey(formName, blockName, itemName, userId);
        try {
            log.info("Retrieving block property for key: {}", key);
            Object value = redisTemplate.opsForValue().get(key);
            log.debug("Block property retrieved: key={}, value={}", key, value);
            return value;
        } catch (Exception e) {
            log.error("Failed to retrieve block property for key: {}. Error: {}", key, e.getMessage(), e);
            return null;
        }
    }
}