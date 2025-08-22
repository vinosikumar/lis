package com.registration.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;

import com.registration.constant.Variables;
import com.registration.exception.DocumentNumberException;
import com.registration.model.SyAccEntityDocType;
import com.registration.repository.*;

@ExtendWith(MockitoExtension.class)
class PreInsertHeaderServiceImplTest {

    @Mock
    private RlRequestHeaderRepository rlRequestHeaderRepository;

    @Mock
    private RlSampleTaskHdrRepository rlSampleTaskHdrRepository;

    @Mock
    private PostFormsCommitServiceImpl postFormsCommitService;

    @Mock
    private ReferredTestCodeAndDescriptionRepository referredTestCodeAndDescriptionRepository;

    @Mock
    private OrOrderCatalogRepository orOrderCatalogRepository;

    @Mock
    private RlParamForFacilityRepository rlParamForFacilityRepository;

    @Mock
    private SyAccEntityDocTypeRepository syAccEntityDocTypeRepository;

    @Mock
    private SectionDetailRepository sectionDetailRepository;

    @Mock
    private RlSectionCtlRepository rlSectionCtlRepository;

    @Mock
    private OrOrderLineRepository orOrderLineRepository;

    @InjectMocks
    private PreInsertHeaderServiceImpl preInsertHeaderService;

    private static final String TEST_SPECIMEN_NO = "SPEC123";
    private static final String TEST_FACILITY_ID = "FAC123";
    private static final String TEST_SAMPLE_ID = "SAMP123";
    private static final String TEST_TEST_CODE = "TEST123";
    private static final String TEST_ORDER_ID = "ORD123";
    private static final String TEST_SECTION_CODE = "SEC123";

    @BeforeEach
    void setUp() {
    }

    @Test
    @DisplayName("genTaskSequence returns correct map when repository and service return valid values")
    void testGenTaskSequence_NormalCase() {
        int mockSeq = 5;
        String expectedAlpha = "AABCDE";
        Map<String, Object> alphaMap = new HashMap<>();
        alphaMap.put("vAlphaSeq", expectedAlpha);

        when(rlSampleTaskHdrRepository.getNextGroupTaskSeqNo(TEST_SPECIMEN_NO, TEST_FACILITY_ID, TEST_SAMPLE_ID)).thenReturn(mockSeq);
        when(postFormsCommitService.generateAlphaSequence(mockSeq)).thenReturn(alphaMap);

        Map<String, Object> result = preInsertHeaderService.genTaskSequence(TEST_SPECIMEN_NO, TEST_FACILITY_ID, TEST_SAMPLE_ID);

        assertEquals(mockSeq, result.get("vGrpTaskSeq"));
        assertEquals(expectedAlpha, result.get("vGrpAlphaSeq"));
        verify(rlSampleTaskHdrRepository).getNextGroupTaskSeqNo(TEST_SPECIMEN_NO, TEST_FACILITY_ID, TEST_SAMPLE_ID);
        verify(postFormsCommitService).generateAlphaSequence(mockSeq);
    }

    @Test
    @DisplayName("genTaskSequence sets grpTaskSeq to 1 if repository returns 0")
    void testGenTaskSequence_ZeroCase() {
        int mockSeq = 0;
        int expectedSeq = 1;
        String expectedAlpha = "A";
        Map<String, Object> alphaMap = new HashMap<>();
        alphaMap.put("vAlphaSeq", expectedAlpha);

        when(rlSampleTaskHdrRepository.getNextGroupTaskSeqNo(TEST_SPECIMEN_NO, TEST_FACILITY_ID, TEST_SAMPLE_ID)).thenReturn(mockSeq);
        when(postFormsCommitService.generateAlphaSequence(expectedSeq)).thenReturn(alphaMap);

        Map<String, Object> result = preInsertHeaderService.genTaskSequence(TEST_SPECIMEN_NO, TEST_FACILITY_ID, TEST_SAMPLE_ID);

        assertEquals(expectedSeq, result.get("vGrpTaskSeq"));
        assertEquals(expectedAlpha, result.get("vGrpAlphaSeq"));
        verify(rlSampleTaskHdrRepository).getNextGroupTaskSeqNo(TEST_SPECIMEN_NO, TEST_FACILITY_ID, TEST_SAMPLE_ID);
        verify(postFormsCommitService).generateAlphaSequence(expectedSeq);
    }

    @Test
    @DisplayName("genTaskSequence handles exception and returns empty map")
    void testGenTaskSequence_ExceptionCase() {
        when(rlSampleTaskHdrRepository.getNextGroupTaskSeqNo(anyString(), anyString(), anyString())).thenThrow(new RuntimeException("DB error"));

        Map<String, Object> result = preInsertHeaderService.genTaskSequence(TEST_SPECIMEN_NO, TEST_FACILITY_ID, TEST_SAMPLE_ID);

        assertTrue(result.isEmpty());
        verify(rlSampleTaskHdrRepository).getNextGroupTaskSeqNo(TEST_SPECIMEN_NO, TEST_FACILITY_ID, TEST_SAMPLE_ID);
        verify(postFormsCommitService, never()).generateAlphaSequence(anyInt());
    }

    @Test
    @DisplayName("updateNextTransSeq calls repository with incremented sequence number")
    void testUpdateNextTransSeq_NormalCase() {
        long currentSeqNo = 10L;
        long expectedNextSeqNo = 11L;

        preInsertHeaderService.updateNextTransSeq(currentSeqNo, TEST_SPECIMEN_NO, TEST_FACILITY_ID);

        verify(rlRequestHeaderRepository).updateNextTransSeq(TEST_SPECIMEN_NO, expectedNextSeqNo, TEST_FACILITY_ID);
    }

    @Test
    @DisplayName("updateNextTransSeq handles DataAccessException gracefully")
    void testUpdateNextTransSeq_DataAccessException() {
        long currentSeqNo = 20L;
        doThrow(new DataAccessException("DB error") {}).when(rlRequestHeaderRepository)
                .updateNextTransSeq(anyString(), anyLong(), anyString());
        assertDoesNotThrow(() ->
                preInsertHeaderService.updateNextTransSeq(currentSeqNo, TEST_SPECIMEN_NO, TEST_FACILITY_ID)
        );
        verify(rlRequestHeaderRepository).updateNextTransSeq(TEST_SPECIMEN_NO, 21L, TEST_FACILITY_ID);
    }

    @Test
    @DisplayName("referredTestYn returns VAR_Y when repository returns non-empty list")
    void testReferredTestYn_ReturnsY() {
        List<String> mockList = List.of("Y");
        when(referredTestCodeAndDescriptionRepository.getReferredTestYnDirect(TEST_FACILITY_ID, TEST_TEST_CODE)).thenReturn(mockList);

        String result = preInsertHeaderService.referredTestYn(TEST_FACILITY_ID, TEST_TEST_CODE);
        assertEquals(Variables.VAR_Y, result);
        verify(referredTestCodeAndDescriptionRepository).getReferredTestYnDirect(TEST_FACILITY_ID, TEST_TEST_CODE);
    }

    @Test
    @DisplayName("referredTestYn returns VAR_N when repository returns empty list")
    void testReferredTestYn_ReturnsN_EmptyList() {
        when(referredTestCodeAndDescriptionRepository.getReferredTestYnDirect(TEST_FACILITY_ID, TEST_TEST_CODE)).thenReturn(List.of());

        String result = preInsertHeaderService.referredTestYn(TEST_FACILITY_ID, TEST_TEST_CODE);
        assertEquals(Variables.VAR_N, result);
        verify(referredTestCodeAndDescriptionRepository).getReferredTestYnDirect(TEST_FACILITY_ID, TEST_TEST_CODE);
    }

    @Test
    @DisplayName("referredTestYn returns VAR_N when repository throws exception")
    void testReferredTestYn_ReturnsN_Exception() {
        when(referredTestCodeAndDescriptionRepository.getReferredTestYnDirect(TEST_FACILITY_ID, TEST_TEST_CODE)).thenThrow(new RuntimeException("DB error"));

        String result = preInsertHeaderService.referredTestYn(TEST_FACILITY_ID, TEST_TEST_CODE);
        assertEquals(Variables.VAR_N, result);
        verify(referredTestCodeAndDescriptionRepository).getReferredTestYnDirect(TEST_FACILITY_ID, TEST_TEST_CODE);
    }

    @Test
    @DisplayName("openCatalogType returns list from repository when no exception")
    void testOpenCatalogType_ReturnsList() {
        String orderStatus1 = "STATUS1";
        String orderStatus2 = "STATUS2";
        String orderStatus3 = "STATUS3";
        String vStat = Variables.VAR_Y;
        boolean sortBySeqFirst = true;
        List<Object[]> expectedList = List.of(new Object[]{"row1"}, new Object[]{"row2"});

        when(orOrderCatalogRepository.findOrderDetails(TEST_ORDER_ID, orderStatus1, orderStatus2, orderStatus3, sortBySeqFirst)).thenReturn(expectedList);

        List<Object[]> result = preInsertHeaderService.openCatalogType(TEST_ORDER_ID, orderStatus1, orderStatus2, orderStatus3, vStat);
        assertEquals(expectedList, result);
        verify(orOrderCatalogRepository).findOrderDetails(TEST_ORDER_ID, orderStatus1, orderStatus2, orderStatus3, sortBySeqFirst);
    }

    @Test
    @DisplayName("openCatalogType throws IllegalStateException when repository throws exception")
    void testOpenCatalogType_ThrowsException() {
        String orderStatus1 = "STATUS1";
        String orderStatus2 = "STATUS2";
        String orderStatus3 = "STATUS3";
        String vStat = Variables.VAR_N;
        boolean sortBySeqFirst = false;

        when(orOrderCatalogRepository.findOrderDetails(TEST_ORDER_ID, orderStatus1, orderStatus2, orderStatus3, sortBySeqFirst)).thenThrow(new RuntimeException("DB error"));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                preInsertHeaderService.openCatalogType(TEST_ORDER_ID, orderStatus1, orderStatus2, orderStatus3, vStat)
        );
        assertTrue(ex.getMessage().contains("Failed to fetch order catalog details for orderId: " + TEST_ORDER_ID));
        verify(orOrderCatalogRepository).findOrderDetails(TEST_ORDER_ID, orderStatus1, orderStatus2, orderStatus3, sortBySeqFirst);
    }

    @Test
    @DisplayName("selUpdDocNum returns correct map when all repository calls succeed")
    void testSelUpdDocNum_ReturnsMap() {
        String docTypeCode = "DOC_TYPE";
        Long currentDocNum = 123L;
        SyAccEntityDocType docType = new SyAccEntityDocType();
        docType.setNextDocNo(currentDocNum);

        when(rlParamForFacilityRepository.findDocTypeCodeByFacilityId(TEST_FACILITY_ID)).thenReturn(docTypeCode);
        when(syAccEntityDocTypeRepository.findByDocTypeCodeWithLock(docTypeCode)).thenReturn(docType);

        Map<String, Object> result = preInsertHeaderService.selUpdDocNum(TEST_FACILITY_ID);
        assertEquals(docTypeCode, result.get("docTypeCode"));
        assertEquals(currentDocNum, result.get("docNum"));
        verify(syAccEntityDocTypeRepository).updateNextDocNo(docTypeCode, currentDocNum + 1);
    }

    @Test
    @DisplayName("selUpdDocNum throws DocumentNumberException with code RD3252 on DataAccessException")
    void testSelUpdDocNum_DataAccessException() {
        when(rlParamForFacilityRepository.findDocTypeCodeByFacilityId(TEST_FACILITY_ID)).thenThrow(new DataAccessException("DB error") {});

        DocumentNumberException ex = assertThrows(DocumentNumberException.class, () ->
                preInsertHeaderService.selUpdDocNum(TEST_FACILITY_ID)
        );
        assertEquals("RD3252", ex.getErrorCode());
    }

    @Test
    @DisplayName("selUpdDocNum throws DocumentNumberException with code SQLERRM on generic Exception")
    void testSelUpdDocNum_GenericException() {
        when(rlParamForFacilityRepository.findDocTypeCodeByFacilityId(TEST_FACILITY_ID)).thenThrow(new RuntimeException("Other error"));

        DocumentNumberException ex = assertThrows(DocumentNumberException.class, () ->
                preInsertHeaderService.selUpdDocNum(TEST_FACILITY_ID)
        );
        assertEquals("SQLERRM", ex.getErrorCode());
    }

    @Test
    @DisplayName("updateSectionRequestCount updates request count with value from getRequestsCount")
    void testUpdateSectionRequestCount_UpdatesWithValue() {
        Long requestCount = 7L;
        PreInsertHeaderServiceImpl spyService = spy(preInsertHeaderService);
        doReturn(requestCount).when(spyService).getRequestsCount(TEST_FACILITY_ID, TEST_SECTION_CODE);

        spyService.updateSectionRequestCount(TEST_FACILITY_ID, TEST_SECTION_CODE);
        verify(spyService).getRequestsCount(TEST_FACILITY_ID, TEST_SECTION_CODE);
        verify(rlSectionCtlRepository).updateRequestCount(TEST_FACILITY_ID, TEST_SECTION_CODE, requestCount);
    }

    @Test
    @DisplayName("updateSectionRequestCount updates request count with 0 if getRequestsCount returns null")
    void testUpdateSectionRequestCount_UpdatesWithZeroIfNull() {
        PreInsertHeaderServiceImpl spyService = spy(preInsertHeaderService);
        doReturn(0L).when(spyService).getRequestsCount(TEST_FACILITY_ID, TEST_SECTION_CODE);

        spyService.updateSectionRequestCount(TEST_FACILITY_ID, TEST_SECTION_CODE);
        verify(spyService).getRequestsCount(TEST_FACILITY_ID, TEST_SECTION_CODE);
        verify(rlSectionCtlRepository).updateRequestCount(TEST_FACILITY_ID, TEST_SECTION_CODE, 0L);
    }

    @Test
    @DisplayName("getRequestsCount returns value from repository if not null")
    void testGetRequestsCount_ReturnsValue() {
        Long expected = 15L;
        when(sectionDetailRepository.getRequestCount(TEST_FACILITY_ID, TEST_SECTION_CODE)).thenReturn(expected);

        Long result = preInsertHeaderService.getRequestsCount(TEST_FACILITY_ID, TEST_SECTION_CODE);
        assertEquals(expected, result);
        verify(sectionDetailRepository).getRequestCount(TEST_FACILITY_ID, TEST_SECTION_CODE);
    }

    @Test
    @DisplayName("getRequestsCount returns 0 if repository returns null")
    void testGetRequestsCount_ReturnsZeroIfNull() {
        when(sectionDetailRepository.getRequestCount(TEST_FACILITY_ID, TEST_SECTION_CODE)).thenReturn(null);

        Long result = preInsertHeaderService.getRequestsCount(TEST_FACILITY_ID, TEST_SECTION_CODE);
        assertEquals(0L, result);
        verify(sectionDetailRepository).getRequestCount(TEST_FACILITY_ID, TEST_SECTION_CODE);
    }
}