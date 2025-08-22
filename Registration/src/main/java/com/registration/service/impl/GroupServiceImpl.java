package com.registration.service.impl;

import com.registration.dto.RecordGroup;
import com.registration.dto.RecordRow;
import com.registration.service.GroupService;
import com.registration.constant.Variables;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.annotation.SessionScope;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.HashMap;

/**
 * Implementation of the {@link GroupService} interface.
 * This service manages record groups and their associated rows.
 * It maintains data in a session-scoped storage using {@link ConcurrentHashMap}.
 */
@Component
@SessionScope
//@Scope(value = WebApplicationContext.SCOPE_SESSION, proxyMode = ScopedProxyMode.TARGET_CLASS)
public class GroupServiceImpl implements GroupService {
	private final Map<String, RecordGroup> recordGroups = new ConcurrentHashMap<>();

	/**
	 * Checks if a record group exists.
	 *
	 * @param groupName the name of the group
	 * @return true if the group exists, false otherwise
	 */
	@Override
	public boolean recordGroupExists(String groupName) {
		return recordGroups.containsKey(groupName);
	}

	/**
	 * Creates a new record group and adds a row to it.
	 * If the group already exists, it is removed before creating a new one.
	 *
	 * @param groupName the name of the group
	 * @param row       the row to add to the group
	 */
	@Override
	public void createRecordGroup(String groupName, RecordRow row) {
		if (recordGroupExists(groupName)) {
			recordGroups.remove(groupName);
		}
		RecordGroup newGroup = new RecordGroup(groupName);
		newGroup.addRow(row);
		recordGroups.put(groupName, newGroup);
	}

	/**
	 * Adds a row to an existing record group.
	 * If the group does not exist, no action is performed.
	 *
	 * @param groupName the name of the group
	 * @param row       the row to add
	 */
	@Override
    public void addRowToRecordGroup(String groupName, RecordRow row) {
        Optional.ofNullable(recordGroups.get(groupName))
                .ifPresent(recordGroup -> recordGroup.addRow(row));
    }

	/**
	 * Retrieves the total number of rows in a record group.
	 *
	 * @param groupName the name of the group
	 * @return the total row count, or 0 if the group does not exist
	 */
	@Override
    public int getTotalRowCount(String groupName) {
        return Optional.ofNullable(recordGroups.get(groupName))
                .map(RecordGroup::getRowCount)
                .orElse(0);
    }

	/**
	 * Fetches a specific row from a record group based on the index.
	 * If the group does not exist, a new empty group is created.
	 *
	 * @param groupName the name of the group
	 * @param index     the index of the row
	 * @return the fetched row
	 */
	@Override
	public RecordRow fetchRecordRow(String groupName, int index) {
		return recordGroups.getOrDefault(groupName, new RecordGroup(groupName)).getRow(index);
	}

	/**
	 * Deletes a row from a record group based on the index.
	 * If the group does not exist, no action is performed.
	 *
	 * @param groupName the name of the group
	 * @param index     the index of the row to be deleted
	 */
	@Override
	public void deleteRecGroupRow(String groupName, int index) {
		recordGroups.getOrDefault(groupName, new RecordGroup(groupName)).deleteRow(fetchRecordRow(groupName, index));
	}

	/**
	 * Fetches all rows from a record group, excluding the first row.
	 *
	 * @param groupName the name of the group
	 * @return a list of all rows excluding the first one, or an empty list if the group is empty
	 */
	@Override
	public List<RecordRow> fetchAllRecordRow(String groupName) {
		List<RecordRow> allRows = recordGroups.getOrDefault(groupName, new RecordGroup(groupName)).getAllRows();
		return allRows.size() > 1 ? allRows.subList(1, allRows.size()) : Collections.emptyList();
	}

	/**
	 * Deletes all rows in a record group.
	 * If the group does not exist, no action is performed.
	 *
	 * @param groupName the name of the group
	 */
	@Override
	public void deleteAllRecordRow(String groupName) {
		recordGroups.get(groupName).deleteAllRows();
	}

	
}

	