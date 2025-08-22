package com.result.service;

import com.emlis.common.dto.RecordRow;

public interface DeriveRecGroupManager {

    public boolean recordGroupExists(String groupName);

    public void createRecordGroup(String groupName, RecordRow row);

    public void addRowToRecordGroup(String groupName, RecordRow row);

    public int getTotalRowCount(String groupName);

    public RecordRow fetchRecordRow(String groupName, int index);
}
