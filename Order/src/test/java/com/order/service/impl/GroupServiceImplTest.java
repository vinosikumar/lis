package com.order.service.impl;

import com.order.dto.RecordRow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for {@link GroupServiceImpl}
 * This class contains unit tests for all the methods in GroupServiceImpl
 * including both success and failure scenarios.
 */
class GroupServiceImplTest {

    private GroupServiceImpl groupService;
    private static final String TEST_GROUP_NAME = "testGroup";
    private static final String NON_EXISTENT_GROUP = "nonExistentGroup";
    private static final String EMPTY_GROUP_NAME = "";

    @BeforeEach
    void setUp() {
        groupService = new GroupServiceImpl();
    }

    @Test
    @DisplayName("Should return false for non-existent group")
    void shouldReturnFalseForNonExistentGroup() {
        assertFalse(groupService.recordGroupExists(NON_EXISTENT_GROUP));
    }

    @Test
    @DisplayName("Should return true for existing group")
    void shouldReturnTrueForExistingGroup() {
        RecordRow row = new RecordRow();
        groupService.createRecordGroup(TEST_GROUP_NAME, row);
        assertTrue(groupService.recordGroupExists(TEST_GROUP_NAME));
    }

    @Test
    @DisplayName("Should handle empty group name")
    void shouldHandleEmptyGroupName() {
        assertFalse(groupService.recordGroupExists(EMPTY_GROUP_NAME));
    }

    @Test
    @DisplayName("Should create new record group successfully")
    void shouldCreateNewRecordGroup() {
        RecordRow row = new RecordRow();
        groupService.createRecordGroup(TEST_GROUP_NAME, row);
        assertTrue(groupService.recordGroupExists(TEST_GROUP_NAME));
        assertEquals(0, groupService.getTotalRowCount(TEST_GROUP_NAME));
    }

    @Test
    @DisplayName("Should overwrite existing record group")
    void shouldOverwriteExistingRecordGroup() {
        RecordRow row1 = new RecordRow();
        RecordRow row2 = new RecordRow();
        
        groupService.createRecordGroup(TEST_GROUP_NAME, row1);
        groupService.createRecordGroup(TEST_GROUP_NAME, row2);
        
        assertEquals(0, groupService.getTotalRowCount(TEST_GROUP_NAME));
    }

    @Test
    @DisplayName("Should add row to existing group")
    void shouldAddRowToExistingGroup() {
        RecordRow row1 = new RecordRow();
        RecordRow row2 = new RecordRow();
        
        groupService.createRecordGroup(TEST_GROUP_NAME, row1);
        groupService.addRowToRecordGroup(TEST_GROUP_NAME, row2);
        
        assertEquals(1, groupService.getTotalRowCount(TEST_GROUP_NAME));
    }

    @Test
    @DisplayName("Should handle adding row to non-existent group")
    void shouldHandleAddingRowToNonExistentGroup() {
        RecordRow row = new RecordRow();
        groupService.addRowToRecordGroup(NON_EXISTENT_GROUP, row);
        assertEquals(0, groupService.getTotalRowCount(NON_EXISTENT_GROUP));
    }

    @Test
    @DisplayName("Should handle null row addition")
    void shouldHandleNullRowAddition() {
        groupService.createRecordGroup(TEST_GROUP_NAME, null);
        assertEquals(0, groupService.getTotalRowCount(TEST_GROUP_NAME));
    }

    @Test
    @DisplayName("Should fetch record row successfully")
    void shouldFetchRecordRow() {
        RecordRow row = new RecordRow();
        groupService.createRecordGroup(TEST_GROUP_NAME, row);
        
        RecordRow fetchedRow = groupService.fetchRecordRow(TEST_GROUP_NAME, 0);
        assertNotNull(fetchedRow);
    }

    @Test
    @DisplayName("Should return null for non-existent row index")
    void shouldReturnNullForNonExistentRowIndex() {
        RecordRow row = new RecordRow();
        groupService.createRecordGroup(TEST_GROUP_NAME, row);
        
        RecordRow fetchedRow = groupService.fetchRecordRow(TEST_GROUP_NAME, 999);
        assertNull(fetchedRow);
    }

    @Test
    @DisplayName("Should delete record row successfully")
    void shouldDeleteRecordRow() {
        RecordRow row = new RecordRow();
        groupService.createRecordGroup(TEST_GROUP_NAME, row);
        
        groupService.deleteRecGroupRow(TEST_GROUP_NAME, 0);
        assertEquals(-1, groupService.getTotalRowCount(TEST_GROUP_NAME));
    }

    @Test
    @DisplayName("Should fetch all record rows successfully")
    void shouldFetchAllRecordRows() {
        RecordRow row1 = new RecordRow();
        RecordRow row2 = new RecordRow();
        
        groupService.createRecordGroup(TEST_GROUP_NAME, row1);
        groupService.addRowToRecordGroup(TEST_GROUP_NAME, row2);
        
        List<RecordRow> rows = groupService.fetchAllRecordRow(TEST_GROUP_NAME);
        assertEquals(1, rows.size());
    }

    @Test
    @DisplayName("Should delete all record rows successfully")
    void shouldDeleteAllRecordRows() {
        RecordRow row1 = new RecordRow();
        RecordRow row2 = new RecordRow();
        
        groupService.createRecordGroup(TEST_GROUP_NAME, row1);
        groupService.addRowToRecordGroup(TEST_GROUP_NAME, row2);
        
        groupService.deleteAllRecordRow(TEST_GROUP_NAME);
        assertEquals(-1, groupService.getTotalRowCount(TEST_GROUP_NAME));
    }

    @Test
    @DisplayName("Should handle deleting row from non-existent group")
    void shouldHandleDeletingRowFromNonExistentGroup() {
        groupService.deleteRecGroupRow(NON_EXISTENT_GROUP, 0);
        assertEquals(0, groupService.getTotalRowCount(NON_EXISTENT_GROUP));
    }

    @Test
    @DisplayName("Should handle non-existent group operations gracefully")
    void shouldHandleNonExistentGroupOperations() {
        assertFalse(groupService.recordGroupExists(NON_EXISTENT_GROUP));
        assertEquals(0, groupService.getTotalRowCount(NON_EXISTENT_GROUP));
        assertTrue(groupService.fetchAllRecordRow(NON_EXISTENT_GROUP).isEmpty());
    }

    @Test
    @DisplayName("Should handle empty group name operations")
    void shouldHandleEmptyGroupNameOperations() {
        assertFalse(groupService.recordGroupExists(EMPTY_GROUP_NAME));
        assertEquals(0, groupService.getTotalRowCount(EMPTY_GROUP_NAME));
        assertTrue(groupService.fetchAllRecordRow(EMPTY_GROUP_NAME).isEmpty());
    }

    @Test
    @DisplayName("Should handle multiple operations on same group")
    void shouldHandleMultipleOperationsOnSameGroup() {
        RecordRow row1 = new RecordRow();
        RecordRow row2 = new RecordRow();
        RecordRow row3 = new RecordRow();
        
        groupService.createRecordGroup(TEST_GROUP_NAME, row1);
        groupService.addRowToRecordGroup(TEST_GROUP_NAME, row2);
        groupService.addRowToRecordGroup(TEST_GROUP_NAME, row3);
        
        assertEquals(2, groupService.getTotalRowCount(TEST_GROUP_NAME));
        
        groupService.deleteRecGroupRow(TEST_GROUP_NAME, 1);
        assertEquals(1, groupService.getTotalRowCount(TEST_GROUP_NAME));
        
        List<RecordRow> rows = groupService.fetchAllRecordRow(TEST_GROUP_NAME);
        assertEquals(1, rows.size());
    }
} 