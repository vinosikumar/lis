package com.emlis.common.service;

import java.util.List;
import java.util.Map;

public interface RecordGroupRedisService {

    boolean groupExists(String groupName, String functionName, String userId, String currentDate);

    void createRecordGroup(String groupName, String functionName, String userId, String currentDate);

    void addRowToRecordGroup(String groupName, String functionName, String userId, String currentDate, Map<String, Object> data);

    List<Map<String, Object>> fetchAllRecordRow(String groupName, String functionName, String userId, String currentDate);

    boolean deleteAllRecordRow(String groupName, String functionName, String userId, String currentDate);

    void updateRowByIndex(String groupName, String functionName, String userId, String currentDate, int index, Map<String, Object> newData);

    Map<String, Object> fetchRecordRow(String groupName, String functionName, String userId, String currentDate, int index);

    void addMultipleRowsToRecordGroup(String groupName, String functionName, String userId, String currentDate,  List<Map<String, Object>> data);

    int countRecordGroup(String groupName, String functionName, String userId, String currentDate);
}
