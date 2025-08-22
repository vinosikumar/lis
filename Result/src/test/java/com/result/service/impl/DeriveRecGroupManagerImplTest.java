package com.result.service.impl;

import com.emlis.common.dto.RecordRow;
import com.result.dto.DeriveRecordGroup;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DeriveRecGroupManagerImplTest {

    private DeriveRecGroupManagerImpl deriveRecGroupManager;

    @BeforeEach
    void setUp() {
        deriveRecGroupManager = new DeriveRecGroupManagerImpl();
    }

    @Test
    void testRecordGroupExists_shouldReturnFalseInitially() {
        assertFalse(deriveRecGroupManager.recordGroupExists("group1"));
    }

    @Test
    void testCreateRecordGroup_shouldCreateNewGroup() {
        RecordRow row = new RecordRow();
        deriveRecGroupManager.createRecordGroup("group1", row);

        assertTrue(deriveRecGroupManager.recordGroupExists("group1"));
        assertEquals(0, deriveRecGroupManager.getTotalRowCount("group1")); // 1 row added, but size-1 = 0
    }

    @Test
    void testCreateRecordGroup_shouldOverwriteExistingGroup() {
        RecordRow row1 = new RecordRow();
        deriveRecGroupManager.createRecordGroup("group1", row1);
        assertEquals(0, deriveRecGroupManager.getTotalRowCount("group1")); // 1 row added, but size-1 = 0

        RecordRow row2 = new RecordRow();
        deriveRecGroupManager.createRecordGroup("group1", row2);
        assertEquals(0, deriveRecGroupManager.getTotalRowCount("group1")); // Overwritten with new 1 row, again size-1 = 0
    }

    @Test
    void testAddRowToRecordGroup_shouldAddToExistingGroup() {
        RecordRow row1 = new RecordRow();
        deriveRecGroupManager.createRecordGroup("group1", row1); // 1st row

        RecordRow row2 = new RecordRow();
        deriveRecGroupManager.addRowToRecordGroup("group1", row2); // 2nd row

        assertEquals(1, deriveRecGroupManager.getTotalRowCount("group1")); // 2 rows → size - 1 = 1
    }

    @Test
    void testAddRowToRecordGroup_shouldDoNothingIfGroupDoesNotExist() {
        RecordRow row = new RecordRow();
        deriveRecGroupManager.addRowToRecordGroup("nonExistingGroup", row);

        assertFalse(deriveRecGroupManager.recordGroupExists("nonExistingGroup"));
    }

    @Test
    void testGetTotalRowCount_shouldReturnZeroForNonExistingGroup() {
        assertEquals(0, deriveRecGroupManager.getTotalRowCount("nonExistingGroup"));
    }

    @Test
    void testFetchRecordRow_shouldReturnRowIfExists() {
        RecordRow row = new RecordRow();
        deriveRecGroupManager.createRecordGroup("group1", row);

        RecordRow fetched = deriveRecGroupManager.fetchRecordRow("group1", 0);
        assertNotNull(fetched);
    }

    @Test
    void testFetchRecordRow_shouldReturnNullIfGroupDoesNotExist() {
        RecordRow result = deriveRecGroupManager.fetchRecordRow("nonExistingGroup", 0);
        assertNull(result); // assuming DeriveRecordGroup#getRow returns null if out-of-bounds
    }
}
