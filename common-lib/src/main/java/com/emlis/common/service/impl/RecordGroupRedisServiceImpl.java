package com.emlis.common.service.impl;


import com.emlis.common.service.RecordGroupRedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecordGroupRedisServiceImpl implements RecordGroupRedisService {

    private final RedisTemplate<String, Object> redisTemplate;

    private String getKey(String groupName, String functionName, String userId, String currentDate) {
        return "LIS" +"_"+ functionName +"_"+ userId +"_"+ currentDate +"_"+ groupName;
    }

    public boolean groupExists(String groupName, String functionName, String userId, String currentDate) {
        log.debug("Checking if Record Group exists:");
        return Boolean.TRUE.equals(redisTemplate.hasKey(getKey(groupName, functionName, userId, currentDate)));
    }

    public void createRecordGroup(String groupName, String functionName, String userId, String currentDate) {
        String key = getKey(groupName, functionName, userId, currentDate);
        log.debug("Creating Record Group: {}", key);
        List<Map<String, Object>> initialList = new ArrayList<>();
        redisTemplate.opsForValue().set(key, initialList);
    }

    public void addRowToRecordGroup(String groupName, String functionName, String userId, String currentDate, Map<String, Object> data) {
        String key = getKey(groupName, functionName, userId, currentDate);
        log.debug("Adding Row to Record Group: {}", key);
        List<Map<String, Object>> existingList = getGroupList(key);
        existingList.add(data);
        log.debug("existingList: {}", existingList.size());
        redisTemplate.opsForValue().set(key, existingList);
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> getGroupList(String key) {
        Object data = redisTemplate.opsForValue().get(key);
        if (data instanceof List) {
            log.debug("getGroupList: {}", ((List<Map<String, Object>>) data).size());
            return (List<Map<String, Object>>) data;
        }
        return new ArrayList<>();
    }

    public List<Map<String, Object>> fetchAllRecordRow(String groupName, String functionName, String userId, String currentDate) {
        String key = getKey(groupName, functionName, userId, currentDate);
        log.debug("Fetching All Record Row: {}", key);
        return getGroupList(key);
    }

    public boolean deleteAllRecordRow(String groupName, String functionName, String userId, String currentDate) {
        boolean deleted = false;
        if(groupName != null && !groupName.isEmpty() && functionName != null && !functionName.isEmpty() && userId != null && !userId.isEmpty() && currentDate != null && !currentDate.isEmpty()) {
            deleted = redisTemplate.delete(getKey(groupName, functionName, userId, currentDate));
            log.debug("Deleted Record Group: {}", groupName);
        }
        return deleted;
    }

    public void updateRowByIndex(String groupName, String functionName, String userId, String currentDate, int index, Map<String, Object> newData) {
        String key = getKey(groupName, functionName, userId, currentDate);
        List<Map<String, Object>> existingList = getGroupList(key);
        if (index < 0 || index >= existingList.size()) {
            throw new IndexOutOfBoundsException("Index " + index + " is out of bounds for group " + groupName);
        }
        Map<String, Object> currentData = existingList.get(index);
        currentData.putAll(newData); // merge fields
        existingList.set(index, currentData);
        redisTemplate.opsForValue().set(key, existingList);
    }

    public Map<String, Object> fetchRecordRow(String groupName, String functionName, String userId, String currentDate, int index) {
        String key = getKey(groupName, functionName, userId, currentDate);
        log.debug("Fetching Record Row: {}", key);
        List<Map<String, Object>> existingList = getGroupList(key);
        if (index < 0 || index >= existingList.size()) {
            log.debug("Index " + index + " is out of bounds for group " + groupName);
            throw new IndexOutOfBoundsException("Index " + index + " is out of bounds for group " + groupName);
        }
        return existingList.get(index);
    }

    public void addMultipleRowsToRecordGroup(String groupName, String functionName, String userId, String currentDate, List<Map<String,Object>> datas) {
        String key = getKey(groupName, functionName, userId, currentDate);
        log.debug("Adding Multiple Rows to Record Group: {}", key);
        List<Map<String,Object>> existingList = getGroupList(key);
        existingList.addAll(datas);
        log.debug("existingList size: {}", existingList.size());
        redisTemplate.opsForValue().set(key, existingList);
    }

    public int countRecordGroup(String groupName, String functionName, String userId, String currentDate) {
        String key = getKey(groupName, functionName, userId, currentDate);
        List<Map<String, Object>> existingList = getGroupList(key);
        return existingList.size();
    }

}