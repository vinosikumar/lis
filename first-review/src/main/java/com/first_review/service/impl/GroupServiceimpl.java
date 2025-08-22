package com.first_review.service.impl;

import com.emlis.common.dto.RecordRow;
import com.first_review.dto.RecordGroup;
import com.first_review.service.GroupService;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;
import org.springframework.web.context.WebApplicationContext;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Scope(value = WebApplicationContext.SCOPE_SESSION, proxyMode = ScopedProxyMode.TARGET_CLASS)
public class GroupServiceimpl implements GroupService {

    private final Map<String, RecordGroup> recordGroups = new ConcurrentHashMap<>();
    @Override
    public boolean recordGroupExists(String groupName) {
        return recordGroups.containsKey(groupName);
    }

    @Override
    public void createRecordGroup(String groupName, RecordRow row) {
        if (recordGroupExists(groupName)) {
            recordGroups.remove(groupName);
        }
        RecordGroup newGroup = new RecordGroup(groupName);
        newGroup.addRow(row);
        recordGroups.put(groupName, newGroup);
    }

    @Override
    public void addRowToRecordGroup(String groupName, RecordRow row) {
        Optional.ofNullable(recordGroups.get(groupName))
                .ifPresent(recordGroup -> recordGroup.addRow(row));
    }

    @Override
    public int getTotalRowCount(String groupName) {
        return Optional.ofNullable(recordGroups.get(groupName))
                .map(RecordGroup::getRowCount)
                .orElse(0);
    }

    @Override
    public RecordRow fetchRecordRow(String groupName, int index) {
        return recordGroups.getOrDefault(groupName, new RecordGroup(groupName)).getRow(index);
    }

    @Override
    public void deleteRecGroupRow(String groupName, int index) {
        recordGroups.getOrDefault(groupName, new RecordGroup(groupName)).deleteRow(fetchRecordRow(groupName, index));
    }

    @Override
    public List<RecordRow> fetchAllRecordRow(String groupName) {
        List<RecordRow> allRows = recordGroups.getOrDefault(groupName, new RecordGroup(groupName)).getAllRows();
        return allRows.size() > 1 ? allRows.subList(1, allRows.size()) : Collections.emptyList();
    }


    public void deleteGroup(String groupName) {
        recordGroups.remove(groupName);
    }
    @Override
    public void deleteAllRecordRow(String groupName) {
        recordGroups.get(groupName).deleteAllRows();
    }


}
