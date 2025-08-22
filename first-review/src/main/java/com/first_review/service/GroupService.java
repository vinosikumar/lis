package com.first_review.service;
import com.emlis.common.dto.RecordRow;

import java.util.List;
import java.util.Map;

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
