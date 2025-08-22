package com.first_review.service.impl;

import com.emlis.common.dto.RecordRow;
import com.first_review.dto.RecordGroup;
import com.order.repository.SmMessageRepository;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;
import org.springframework.web.context.WebApplicationContext;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages derived record groups in the system.
 * This class is specifically designed to handle record groups that are derived from other records
 * and maintains them in a session-scoped storage.
 */
@Component
@Scope(value = WebApplicationContext.SCOPE_SESSION, proxyMode = ScopedProxyMode.TARGET_CLASS)
public class DeriveRecGroupManager {
    private final Map<String, RecordGroup> recordGroups = new ConcurrentHashMap<>();
    private final SmMessageRepository smMessageRepository;

    public DeriveRecGroupManager(SmMessageRepository smMessageRepository) {
        this.smMessageRepository = smMessageRepository;
    }

    /**
     * Checks if a derived record group exists.
     *
     * @param groupName the name of the group
     * @return true if the group exists, false otherwise
     */
    public boolean recordGroupExists(String groupName) {
        return recordGroups.containsKey(groupName);
    }

    /**
     * Creates a new derived record group and adds a row to it.
     * If the group already exists, it is removed before creating a new one.
     *
     * @param groupName the name of the group
     * @param row       the row to add to the group
     */
    public void createRecordGroup(String groupName, RecordRow row) {
        if (recordGroupExists(groupName)) {
            recordGroups.remove(groupName);
        }
        RecordGroup newGroup = new RecordGroup(groupName);
        newGroup.addRow(row);
        recordGroups.put(groupName, newGroup);
    }

    /**
     * Adds a row to an existing derived record group.
     * If the group does not exist, no action is performed.
     *
     * @param groupName the name of the group
     * @param row       the row to add
     */
    public void addRowToRecordGroup(String groupName, RecordRow row) {
        Optional.ofNullable(recordGroups.get(groupName))
                .ifPresent(recordGroup -> recordGroup.addRow(row));
    }

    /**
     * Retrieves the total number of rows in a derived record group.
     *
     * @param groupName the name of the group
     * @return the total row count, or 0 if the group does not exist
     */
    public int getTotalRowCount(String groupName) {
        return Optional.ofNullable(recordGroups.get(groupName))
                .map(RecordGroup::getRowCount)
                .orElse(0);
    }
    /**
     * Fetches a specific row from a derived record group based on the index.
     * If the group does not exist, a new empty group is created.
     *
     * @param groupName the name of the group
     * @param index the index of the row
     * @return the fetched row
     */
    public RecordRow fetchRecordRow(String groupName, int index) {
        return recordGroups.getOrDefault(groupName, new RecordGroup(groupName)).getRow(index);
    }

    /**
     * Gets the screen donor ID based on the operational modules parameter.
     * If 'BD|' is present in the operational modules, retrieves the screen donor ID from BD_PARAM.
     * Otherwise, returns '~'.
     *
     * @param operationalModules the operational modules string
     * @return the screen donor ID
     */
    public String getScreenDonorId(String operationalModules) {
        if (operationalModules != null && operationalModules.contains("BD|")) {
            return Optional.ofNullable(smMessageRepository.findScreenDonorId())
                    .orElse("~");
        }
        return "~";
    }

}