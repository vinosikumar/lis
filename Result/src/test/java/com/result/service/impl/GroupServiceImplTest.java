package com.result.service.impl;

import com.result.dto.RecordRow;
import com.result.service.GroupService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GroupServiceImplTest {

    private GroupService groupService;

    @BeforeEach
    void setUp() {
        groupService = new GroupServiceimpl();
    }

    @Test
    void testCreateRecordGroup_shouldCreateNewGroup() {
        RecordRow row = new RecordRow();
        row.setColumnValue("col1", "value1");

        groupService.createRecordGroup("group1", row);

        assertTrue(groupService.recordGroupExists("group1"));
        assertEquals(0, groupService.getTotalRowCount("group1")); // rows.size() - 1 = 0
    }

    @Test
    void testCreateRecordGroup_shouldOverwriteExistingGroup() {
        RecordRow row1 = new RecordRow();
        row1.setColumnValue("col1", "val1");
        groupService.createRecordGroup("group1", row1);

        RecordRow row2 = new RecordRow();
        row2.setColumnValue("col2", "val2");
        groupService.createRecordGroup("group1", row2); // Overwrites previous

        assertEquals(0, groupService.getTotalRowCount("group1")); // only 1 row - 1
        assertEquals("val2", groupService.fetchRecordRow("group1", 0).getColumnValue("col2"));
    }

    @Test
    void testAddRowToRecordGroup_shouldAddSuccessfully() {
        RecordRow row1 = new RecordRow();
        row1.setColumnValue("id", 1);
        groupService.createRecordGroup("group1", row1); // initial row

        RecordRow row2 = new RecordRow();
        row2.setColumnValue("id", 2);
        groupService.addRowToRecordGroup("group1", row2);

        assertEquals(1, groupService.getTotalRowCount("group1")); // 2 rows total - 1 = 1
    }

    @Test
    void testFetchRecordRow_shouldReturnCorrectRow() {
        RecordRow row = new RecordRow();
        row.setColumnValue("id", 100);
        groupService.createRecordGroup("group1", row);

        RecordRow result = groupService.fetchRecordRow("group1", 0);
        assertNotNull(result);
        assertEquals(100, result.getColumnValue("id"));
    }

    @Test
    void testFetchAllRecordRow_shouldReturnAllRowsExceptFirst() {
        RecordRow row1 = new RecordRow();
        row1.setColumnValue("header", "H");

        RecordRow row2 = new RecordRow();
        row2.setColumnValue("data", "D");

        groupService.createRecordGroup("group1", row1);
        groupService.addRowToRecordGroup("group1", row2);

        List<RecordRow> actualRows = groupService.fetchAllRecordRow("group1");
        assertEquals(1, actualRows.size());
        assertEquals("D", actualRows.get(0).getColumnValue("data"));
    }

    @Test
    void testDeleteRecGroupRow_shouldRemoveRow() {
        RecordRow row1 = new RecordRow();
        row1.setColumnValue("a", "A");
        RecordRow row2 = new RecordRow();
        row2.setColumnValue("b", "B");

        groupService.createRecordGroup("group1", row1);
        groupService.addRowToRecordGroup("group1", row2);

        assertEquals(1, groupService.getTotalRowCount("group1")); // 2 - 1

        groupService.deleteRecGroupRow("group1", 1); // remove second row
        assertEquals(0, groupService.getTotalRowCount("group1")); // now only header remains
    }

    @Test
    void testDeleteAllRecordRow_shouldClearGroup() {
        RecordRow row = new RecordRow();
        row.setColumnValue("x", "X");

        groupService.createRecordGroup("group1", row);

        assertEquals(0, groupService.getTotalRowCount("group1")); // 1 row - 1 = 0

        groupService.deleteAllRecordRow("group1");

        assertEquals(-1, groupService.getTotalRowCount("group1"));
        assertNull(groupService.fetchRecordRow("group1", 0));
    }
}
