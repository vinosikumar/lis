package com.registration.service.impl;

import com.registration.dto.RecordRow;
import com.registration.constant.ColumnType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class GroupServiceImplTest {

    @InjectMocks
    private GroupServiceImpl groupService;

    private static final String TEST_GROUP_NAME = "testGroup";
    private RecordRow testRow;

    @BeforeEach
    void setUp() {
        testRow = new RecordRow();
        testRow.addColumn("GTest", ColumnType.CHAR, 10);
        testRow.addColumn("Test", ColumnType.CHAR, 10);
        testRow.setColumnValue("GTest", "TEST1");
        testRow.setColumnValue("Test", "TEST_VALUE1");
    }

    @Test
    void recordGroupExists_WhenGroupDoesNotExist_ReturnsFalse() {
        assertFalse(groupService.recordGroupExists(TEST_GROUP_NAME));
    }

    @Test
    void recordGroupExists_WhenGroupExists_ReturnsTrue() {
        groupService.createRecordGroup(TEST_GROUP_NAME, testRow);
        assertTrue(groupService.recordGroupExists(TEST_GROUP_NAME));
    }

    @Test
    void createRecordGroup_CreatesNewGroup() {
        groupService.createRecordGroup(TEST_GROUP_NAME, testRow);
        assertTrue(groupService.recordGroupExists(TEST_GROUP_NAME));
        assertEquals(0, groupService.getTotalRowCount(TEST_GROUP_NAME));
    }

    @Test
    void createRecordGroup_WhenGroupExists_ReplacesExistingGroup() {
        // Create initial group
        groupService.createRecordGroup(TEST_GROUP_NAME, testRow);

        // Create new row and group with same name
        RecordRow newRow = new RecordRow();
        newRow.addColumn("GTest", ColumnType.CHAR, 10);
        newRow.addColumn("Test", ColumnType.CHAR, 10);
        newRow.setColumnValue("GTest", "TEST2");
        newRow.setColumnValue("Test", "TEST_VALUE2");

        groupService.createRecordGroup(TEST_GROUP_NAME, newRow);

        assertEquals(0, groupService.getTotalRowCount(TEST_GROUP_NAME));
        assertEquals("TEST2", groupService.fetchRecordRow(TEST_GROUP_NAME, 0).getColumnValue("GTest"));
    }

    @Test
    void addRowToRecordGroup_WhenGroupExists_AddsRow() {
        groupService.createRecordGroup(TEST_GROUP_NAME, testRow);

        RecordRow newRow = new RecordRow();
        newRow.addColumn("GTest", ColumnType.CHAR, 10);
        newRow.addColumn("Test", ColumnType.CHAR, 10);
        newRow.setColumnValue("GTest", "TEST2");
        newRow.setColumnValue("Test", "TEST_VALUE2");

        groupService.addRowToRecordGroup(TEST_GROUP_NAME, newRow);
        assertEquals(1, groupService.getTotalRowCount(TEST_GROUP_NAME));
    }

    @Test
    void addRowToRecordGroup_WhenGroupDoesNotExist_DoesNothing() {
        groupService.addRowToRecordGroup("nonExistentGroup", testRow);
        assertEquals(0, groupService.getTotalRowCount("nonExistentGroup"));
    }

    @Test
    void getTotalRowCount_WhenGroupExists_ReturnsCorrectCount() {
        groupService.createRecordGroup(TEST_GROUP_NAME, testRow);
        assertEquals(0, groupService.getTotalRowCount(TEST_GROUP_NAME));
    }

    @Test
    void getTotalRowCount_WhenGroupDoesNotExist_ReturnsZero() {
        assertEquals(0, groupService.getTotalRowCount("nonExistentGroup"));
    }

    @Test
    void fetchRecordRow_WhenGroupAndRowExist_ReturnsCorrectRow() {
        groupService.createRecordGroup(TEST_GROUP_NAME, testRow);
        RecordRow fetchedRow = groupService.fetchRecordRow(TEST_GROUP_NAME, 0);
        assertEquals(testRow.getColumnValue("GTest"), fetchedRow.getColumnValue("GTest"));
        assertEquals(testRow.getColumnValue("Test"), fetchedRow.getColumnValue("Test"));
    }

    @Test
    void fetchRecordRow_WhenGroupDoesNotExist_ReturnsNull() {
        RecordRow fetchedRow = groupService.fetchRecordRow("nonExistentGroup", 0);
        assertNull(fetchedRow);
    }

    @Test
    void deleteRecGroupRow_WhenGroupAndRowExist_DeletesRow() {
        groupService.createRecordGroup(TEST_GROUP_NAME, testRow);
        assertNotNull(groupService.fetchRecordRow(TEST_GROUP_NAME, 0)); // verify row exists

        groupService.deleteRecGroupRow(TEST_GROUP_NAME, 0);
        assertNull(groupService.fetchRecordRow(TEST_GROUP_NAME, 0)); // verify row is deleted
    }

    @Test
    void deleteRecGroupRow_WhenGroupDoesNotExist_DoesNothing() {
        groupService.deleteRecGroupRow("nonExistentGroup", 0);
        assertEquals(0, groupService.getTotalRowCount("nonExistentGroup"));
    }

    @Test
    void fetchAllRecordRow_WhenGroupHasMultipleRows_ReturnsAllExceptFirst() {
        // Create group with first row
        groupService.createRecordGroup(TEST_GROUP_NAME, testRow);

        // Add second row
        RecordRow secondRow = new RecordRow();
        secondRow.addColumn("GTest", ColumnType.CHAR, 10);
        secondRow.addColumn("Test", ColumnType.CHAR, 10);
        secondRow.setColumnValue("GTest", "TEST2");
        secondRow.setColumnValue("Test", "TEST_VALUE2");
        groupService.addRowToRecordGroup(TEST_GROUP_NAME, secondRow);

        List<RecordRow> rows = groupService.fetchAllRecordRow(TEST_GROUP_NAME);
        assertEquals(1, rows.size());
        assertEquals("TEST2", rows.get(0).getColumnValue("GTest"));
    }

    @Test
    void fetchAllRecordRow_WhenGroupHasOneRow_ReturnsEmptyList() {
        groupService.createRecordGroup(TEST_GROUP_NAME, testRow);
        List<RecordRow> rows = groupService.fetchAllRecordRow(TEST_GROUP_NAME);
        assertTrue(rows.isEmpty());
    }

    @Test
    void fetchAllRecordRow_WhenGroupDoesNotExist_ReturnsEmptyList() {
        List<RecordRow> rows = groupService.fetchAllRecordRow("nonExistentGroup");
        assertTrue(rows.isEmpty());
    }

    @Test
    void deleteAllRecordRow_WhenGroupExists_DeletesAllRows() {
        groupService.createRecordGroup(TEST_GROUP_NAME, testRow);
        RecordRow secondRow = new RecordRow();
        secondRow.addColumn("GTest", ColumnType.CHAR, 10);
        secondRow.addColumn("Test", ColumnType.CHAR, 10);
        secondRow.setColumnValue("GTest", "TEST2");
        secondRow.setColumnValue("Test", "TEST_VALUE2");
        groupService.addRowToRecordGroup(TEST_GROUP_NAME, secondRow);

        assertTrue(groupService.getTotalRowCount(TEST_GROUP_NAME) > 0); // verify we have rows
        groupService.deleteAllRecordRow(TEST_GROUP_NAME);
        assertTrue(groupService.fetchAllRecordRow(TEST_GROUP_NAME).isEmpty()); // verify all rows are deleted
    }
} 