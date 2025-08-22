package com.order.service;

import com.order.dto.RecordRow;

import java.util.List;

public interface GroupService {
    boolean recordGroupExists(String groupName);
    void createRecordGroup(String groupName, RecordRow row);
    void addRowToRecordGroup(String groupName, RecordRow row);
    int getTotalRowCount(String groupName);
    RecordRow fetchRecordRow(String groupName, int index);
    List<RecordRow> fetchAllRecordRow(String groupName);
	void deleteRecGroupRow(String groupName, int index);
    void deleteAllRecordRow(String groupName);
}
