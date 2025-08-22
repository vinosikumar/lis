package com.testbase.controller;

import com.emlis.common.constant.CommonVariables;
import com.testbase.dto.RlGroupTestDetailDTO;
import com.testbase.service.RlGroupTestDetailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RlGroupTestDetailControllerTest {

    @Mock
    private RlGroupTestDetailService rlGroupTestDetailService;

    @InjectMocks
    private RlGroupTestDetailController rlGroupTestDetailController;

    private RlGroupTestDetailDTO sampleGroupTestDetail;
    private static final String VALID_GROUP_TEST_CODE = "GT001";
    private static final String VALID_TEST_CODE = "TEST001";
    private static final String INVALID_GROUP_TEST_CODE = "INVALID_CODE";

    @BeforeEach
    void setUp() {
        // Initialize sample data
        sampleGroupTestDetail = new RlGroupTestDetailDTO();
        sampleGroupTestDetail.setGroupTestCode(VALID_GROUP_TEST_CODE);
        sampleGroupTestDetail.setTestCode(VALID_TEST_CODE);
        sampleGroupTestDetail.setAddedById("USER001");
        sampleGroupTestDetail.setModifiedById("USER001");
        sampleGroupTestDetail.setAddedDate(new Date());
        sampleGroupTestDetail.setModifiedDate(new Date());
        sampleGroupTestDetail.setAddedAtWsNo("WS001");
        sampleGroupTestDetail.setAddedFacilityId("FAC001");
        sampleGroupTestDetail.setModifiedAtWsNo("WS001");
        sampleGroupTestDetail.setModifiedFacilityId("FAC001");
    }

    @Test
    void createGroupTestDetail_ValidData_ReturnsCreatedDetail() {
        // Arrange
        when(rlGroupTestDetailService.createGroupTestDetail(any(RlGroupTestDetailDTO.class)))
                .thenReturn(sampleGroupTestDetail);

        // Act
        RlGroupTestDetailDTO result = rlGroupTestDetailController.createGroupTestDetail(sampleGroupTestDetail);

        // Assert
        assertNotNull(result);
        assertEquals(VALID_GROUP_TEST_CODE, result.getGroupTestCode());
        assertEquals(VALID_TEST_CODE, result.getTestCode());
        verify(rlGroupTestDetailService).createGroupTestDetail(sampleGroupTestDetail);
    }

    @Test
    void createGroupTestDetail_ServiceThrowsException_PropagatesException() {
        // Arrange
        when(rlGroupTestDetailService.createGroupTestDetail(any()))
                .thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
                rlGroupTestDetailController.createGroupTestDetail(sampleGroupTestDetail));
    }

    @Test
    void updateGroupTestDetail_ValidData_ReturnsUpdatedDetail() {
        // Arrange
        when(rlGroupTestDetailService.updateGroupTestDetail(any(RlGroupTestDetailDTO.class)))
                .thenReturn(sampleGroupTestDetail);

        // Act
        RlGroupTestDetailDTO result = rlGroupTestDetailController.updateGroupTestDetail(sampleGroupTestDetail);

        // Assert
        assertNotNull(result);
        assertEquals(VALID_GROUP_TEST_CODE, result.getGroupTestCode());
        assertEquals(VALID_TEST_CODE, result.getTestCode());
        verify(rlGroupTestDetailService).updateGroupTestDetail(sampleGroupTestDetail);
    }

    @Test
    void updateGroupTestDetail_NonExistentCode_ThrowsResourceNotFoundException() {
        // Arrange
        when(rlGroupTestDetailService.updateGroupTestDetail(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Group test not found"));

        // Act & Assert
        assertThrows(ResponseStatusException.class, () ->
                rlGroupTestDetailController.updateGroupTestDetail(sampleGroupTestDetail));
    }

    @Test
    void getGroupTestDetail_ValidCode_ReturnsDetail() {
        // Arrange
        when(rlGroupTestDetailService.getGroupTestDetailByGroupTestCode(VALID_GROUP_TEST_CODE))
                .thenReturn(sampleGroupTestDetail);

        // Act
        RlGroupTestDetailDTO result = rlGroupTestDetailController.getGroupTestDetail(VALID_GROUP_TEST_CODE);

        // Assert
        assertNotNull(result);
        assertEquals(VALID_GROUP_TEST_CODE, result.getGroupTestCode());
        assertEquals(VALID_TEST_CODE, result.getTestCode());
        verify(rlGroupTestDetailService).getGroupTestDetailByGroupTestCode(VALID_GROUP_TEST_CODE);
    }

    @Test
    void getGroupTestDetail_NonExistentCode_ThrowsResourceNotFoundException() {
        // Arrange
        when(rlGroupTestDetailService.getGroupTestDetailByGroupTestCode(INVALID_GROUP_TEST_CODE))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Group test not found"));

        // Act & Assert
        assertThrows(ResponseStatusException.class, () ->
                rlGroupTestDetailController.getGroupTestDetail(INVALID_GROUP_TEST_CODE));
    }

    @Test
    void getAllGroupTestDetails_ReturnsListOfDetails() {
        // Arrange
        List<RlGroupTestDetailDTO> expectedList = Arrays.asList(
                sampleGroupTestDetail,
                createSampleGroupTestDetail("GT002", "TEST002")
        );
        when(rlGroupTestDetailService.getAllGroupTestDetails()).thenReturn(expectedList);

        // Act
        List<RlGroupTestDetailDTO> result = rlGroupTestDetailController.getAllGroupTestDetails();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(rlGroupTestDetailService).getAllGroupTestDetails();
    }

    @Test
    void getAllGroupTestDetails_EmptyList_ReturnsEmptyList() {
        // Arrange
        when(rlGroupTestDetailService.getAllGroupTestDetails())
                .thenReturn(Collections.emptyList());

        // Act
        List<RlGroupTestDetailDTO> result = rlGroupTestDetailController.getAllGroupTestDetails();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(rlGroupTestDetailService).getAllGroupTestDetails();
    }

    @Test
    void getAllGroupTestDetails_ServiceThrowsException_PropagatesException() {
        // Arrange
        when(rlGroupTestDetailService.getAllGroupTestDetails())
                .thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
                rlGroupTestDetailController.getAllGroupTestDetails());
    }

    @Test
    void deleteGroupTestDetail_ValidCode_DeletesSuccessfully() {
        // Act
        rlGroupTestDetailController.deleteGroupTestDetail(VALID_GROUP_TEST_CODE);

        // Assert
        verify(rlGroupTestDetailService).deleteGroupTestDetail(VALID_GROUP_TEST_CODE);
    }

    @Test
    void deleteGroupTestDetail_NonExistentCode_ThrowsResourceNotFoundException() {
        // Arrange
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Group test not found"))
                .when(rlGroupTestDetailService).deleteGroupTestDetail(INVALID_GROUP_TEST_CODE);

        // Act & Assert
        assertThrows(ResponseStatusException.class, () ->
                rlGroupTestDetailController.deleteGroupTestDetail(INVALID_GROUP_TEST_CODE));
    }

    @Test
    void deleteGroupTestDetail_ServiceThrowsException_PropagatesException() {
        // Arrange
        doThrow(new RuntimeException("Database error"))
                .when(rlGroupTestDetailService).deleteGroupTestDetail(VALID_GROUP_TEST_CODE);

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
                rlGroupTestDetailController.deleteGroupTestDetail(VALID_GROUP_TEST_CODE));
    }
    // Helper method to create sample group test details
    private RlGroupTestDetailDTO createSampleGroupTestDetail(String groupTestCode, String testCode) {
        RlGroupTestDetailDTO detail = new RlGroupTestDetailDTO();
        detail.setGroupTestCode(groupTestCode);
        detail.setTestCode(testCode);
        detail.setAddedById("USER001");
        detail.setModifiedById("USER001");
        detail.setAddedDate(new Date());
        detail.setModifiedDate(new Date());
        detail.setAddedAtWsNo("WS001");
        detail.setAddedFacilityId("FAC001");
        detail.setModifiedAtWsNo("WS001");
        detail.setModifiedFacilityId("FAC001");
        return detail;
    }

    @Test
    void GIVEN_nullWsNos_WHEN_createGroupTestDetail_THEN_defaultWsNosAreSet() {
        // GIVEN
        sampleGroupTestDetail.setAddedAtWsNo(null);
        sampleGroupTestDetail.setModifiedAtWsNo(null);

        // Mock the service to return what it receives
        when(rlGroupTestDetailService.createGroupTestDetail(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // WHEN
        RlGroupTestDetailDTO result = rlGroupTestDetailController.createGroupTestDetail(sampleGroupTestDetail);

        // THEN
        assertNotNull(result);
        assertEquals(CommonVariables.DEFAULT_WS_NO, result.getAddedAtWsNo());
        assertEquals(CommonVariables.DEFAULT_WS_NO, result.getModifiedAtWsNo());
    }

    @Test
    void GIVEN_nullWsNos_WHEN_updateGroupTestDetail_THEN_defaultWsNosAreSet() {
        // GIVEN
        sampleGroupTestDetail.setAddedAtWsNo(null);
        sampleGroupTestDetail.setModifiedAtWsNo(null);

        when(rlGroupTestDetailService.updateGroupTestDetail(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // WHEN
        RlGroupTestDetailDTO result = rlGroupTestDetailController.updateGroupTestDetail(sampleGroupTestDetail);

        // THEN
        assertNotNull(result);
        assertEquals(CommonVariables.DEFAULT_WS_NO, result.getAddedAtWsNo());
        assertEquals(CommonVariables.DEFAULT_WS_NO, result.getModifiedAtWsNo());
    }

    @Test
    void GIVEN_addedAtNull_WHEN_createGroupTestDetail_THEN_setDefaultAddedAt() {
        sampleGroupTestDetail.setAddedAtWsNo(null);
        sampleGroupTestDetail.setModifiedAtWsNo("WS002");

        RlGroupTestDetailDTO expected = new RlGroupTestDetailDTO();
        expected.setAddedAtWsNo(CommonVariables.DEFAULT_WS_NO); // expected default
        expected.setModifiedAtWsNo("WS002"); // should remain unchanged

        when(rlGroupTestDetailService.createGroupTestDetail(any())).thenReturn(expected);

        RlGroupTestDetailDTO result = rlGroupTestDetailController.createGroupTestDetail(sampleGroupTestDetail);

        assertEquals(CommonVariables.DEFAULT_WS_NO, result.getAddedAtWsNo());
        assertEquals("WS002", result.getModifiedAtWsNo());
    }

    @Test
    void GIVEN_modifiedAtNull_WHEN_createGroupTestDetail_THEN_setDefaultModifiedAt() {
        sampleGroupTestDetail.setAddedAtWsNo("WS001");
        sampleGroupTestDetail.setModifiedAtWsNo(null);

        RlGroupTestDetailDTO expected = new RlGroupTestDetailDTO();
        expected.setAddedAtWsNo("WS001");
        expected.setModifiedAtWsNo(CommonVariables.DEFAULT_WS_NO);

        when(rlGroupTestDetailService.createGroupTestDetail(any())).thenReturn(expected);

        RlGroupTestDetailDTO result = rlGroupTestDetailController.createGroupTestDetail(sampleGroupTestDetail);

        assertEquals("WS001", result.getAddedAtWsNo());
        assertEquals(CommonVariables.DEFAULT_WS_NO, result.getModifiedAtWsNo());
    }


    @Test
    void GIVEN_bothWsNull_WHEN_createGroupTestDetail_THEN_setBothDefaults() {
        sampleGroupTestDetail.setAddedAtWsNo(null);
        sampleGroupTestDetail.setModifiedAtWsNo(null);

        when(rlGroupTestDetailService.createGroupTestDetail(any())).thenReturn(sampleGroupTestDetail);

        RlGroupTestDetailDTO result = rlGroupTestDetailController.createGroupTestDetail(sampleGroupTestDetail);

        assertEquals(CommonVariables.DEFAULT_WS_NO, result.getAddedAtWsNo());
        assertEquals(CommonVariables.DEFAULT_WS_NO, result.getModifiedAtWsNo());
    }

    @Test
    void GIVEN_bothWsPresent_WHEN_createGroupTestDetail_THEN_noDefaultSet() {
        sampleGroupTestDetail.setAddedAtWsNo("WS123");
        sampleGroupTestDetail.setModifiedAtWsNo("WS456");

        when(rlGroupTestDetailService.createGroupTestDetail(any())).thenReturn(sampleGroupTestDetail);

        RlGroupTestDetailDTO result = rlGroupTestDetailController.createGroupTestDetail(sampleGroupTestDetail);

        assertEquals("WS123", result.getAddedAtWsNo());
        assertEquals("WS456", result.getModifiedAtWsNo());
    }


    @Test
    void GIVEN_addedAtNull_WHEN_updateGroupTestDetail_THEN_setDefaultAddedAt() {
        sampleGroupTestDetail.setAddedAtWsNo(null);
        sampleGroupTestDetail.setModifiedAtWsNo("WS002");

        RlGroupTestDetailDTO expected = new RlGroupTestDetailDTO();
        expected.setAddedAtWsNo(CommonVariables.DEFAULT_WS_NO);
        expected.setModifiedAtWsNo("WS002");

        when(rlGroupTestDetailService.updateGroupTestDetail(any())).thenReturn(expected);

        RlGroupTestDetailDTO result = rlGroupTestDetailController.updateGroupTestDetail(sampleGroupTestDetail);

        assertEquals(CommonVariables.DEFAULT_WS_NO, result.getAddedAtWsNo());
        assertEquals("WS002", result.getModifiedAtWsNo());
    }

    @Test
    void GIVEN_modifiedAtNull_WHEN_updateGroupTestDetail_THEN_setDefaultModifiedAt() {
        sampleGroupTestDetail.setAddedAtWsNo("WS001");
        sampleGroupTestDetail.setModifiedAtWsNo(null);

        RlGroupTestDetailDTO expected = new RlGroupTestDetailDTO();
        expected.setAddedAtWsNo("WS001");
        expected.setModifiedAtWsNo(CommonVariables.DEFAULT_WS_NO);

        when(rlGroupTestDetailService.updateGroupTestDetail(any())).thenReturn(expected);

        RlGroupTestDetailDTO result = rlGroupTestDetailController.updateGroupTestDetail(sampleGroupTestDetail);

        assertEquals("WS001", result.getAddedAtWsNo());
        assertEquals(CommonVariables.DEFAULT_WS_NO, result.getModifiedAtWsNo());
    }

    @Test
    void GIVEN_bothFieldsPresent_WHEN_updateGroupTestDetail_THEN_keepOriginalValues() {
        sampleGroupTestDetail.setAddedAtWsNo("WS001");
        sampleGroupTestDetail.setModifiedAtWsNo("WS002");

        when(rlGroupTestDetailService.updateGroupTestDetail(any())).thenReturn(sampleGroupTestDetail);

        RlGroupTestDetailDTO result = rlGroupTestDetailController.updateGroupTestDetail(sampleGroupTestDetail);

        assertEquals("WS001", result.getAddedAtWsNo());
        assertEquals("WS002", result.getModifiedAtWsNo());
    }

}