package com.result.service.impl;

import com.emlis.common.service.FormPropertyHandlerService;
import com.result.dto.SectionResult;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientMarkersServiceImplTest {

    @Spy
    @InjectMocks
    private PatientMarkersServiceImpl service;

    @Mock
    private UserDepartmentRepository userDepartmentRepository;
    @Mock
    private RlPatientMarkersRepository rlPatientMarkersRepository;
    @Mock
    private RlTestCodeRepository rlTestCodeRepository;
    @Mock
    private RlParamRepository rlParamRepository;
    @Mock
    private SmMessageViewRepository smMessageViewRepository;
    @Mock
    private RlSectionCtlRepository rlSectionCtlRepository;
    @Mock
    private ResultEntryRepository resultEntryRepository;
    @Mock
    private FormPropertyHandlerService formPropertyHandlerService;
    @Mock
    private OleResultTextRepository oleResultTextRepository;

    @Test
    void GIVEN_existingPatient_WHEN_checkPatientExists_THEN_returnY() {
        when(rlPatientMarkersRepository.countByPatientId("PID")).thenReturn(1L);
        assertEquals("Y", service.checkPatientExists("PID", "EN"));
    }

    @Test
    void GIVEN_nonExistingPatient_WHEN_checkPatientExists_THEN_returnN() {
        when(rlPatientMarkersRepository.countByPatientId("PID")).thenReturn(0L);
        assertEquals("N", service.checkPatientExists("PID", "EN"));
    }

    @Test
    void GIVEN_data_WHEN_getAllSectionCodes_THEN_returnMappedResult() {
        List<Object[]> mockList = new ArrayList<>();
        mockList.add(new Object[]{"SC", "Y"});
        when(userDepartmentRepository.getSectionCodeAndStatus("FAC", "USER"))
                .thenReturn(mockList);

        List<Map<String, Object>> result = service.getAllSectionCodes("FAC", "USER", "EN");

        assertEquals("SC", result.get(0).get("sectionCode"));
        assertEquals("Y", result.get(0).get("status"));
    }


    @Test
    void GIVEN_param_WHEN_getLbPatMasterYn_THEN_returnValue() {
        when(rlParamRepository.getUseLbPatMasterYn()).thenReturn("Y");
        assertEquals("Y", service.getLbPatMasterYn());
    }

    @Test
    void GIVEN_validTestCode_WHEN_getTestCodeDescription_THEN_returnMappedValues() {
        Object[] result = new Object[]{"Short", "Y", "A"};
        when(rlTestCodeRepository.getTestCodeDescription("T1", "EN"))
                .thenReturn(new Object[]{result});
        Map<String, Object> map = service.getTestCodeDescription("T1", "EN");
        assertEquals("Short", map.get("shortName"));
    }

    @Test
    void GIVEN_validSection_WHEN_getSectionDescription_THEN_returnDescription() {
        Object[] section = new Object[]{"Short", "Y", "P", "I"};
        Object[] control = new Object[]{"Y", "N"};
        when(resultEntryRepository.getSectionBasicDetails("SC")).thenReturn(new Object[]{section});
        when(rlSectionCtlRepository.getSectionCtlDetails("FAC", "SC")).thenReturn(new Object[]{control});
        when(rlParamRepository.getBtSectionCode()).thenReturn("SC");

        Map<String, Object> map = service.getSectionDescription("SC", "FAC", "EN");
        assertEquals("Short", map.get("shortName"));
        assertTrue((Boolean) map.get("isBTSectionMatch"));
    }

    @Test
    void GIVEN_validPatient_WHEN_getRefPatientDetails_THEN_returnAgeAndStatusY() {
        Date dob = Date.from(LocalDate.of(2000, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant());
        Object[] row = new Object[]{"John", "M", "IN", "REF", dob};
        when(resultEntryRepository.getRefPatientDetails("PID", "EN")).thenReturn(new Object[]{row});

        Map<String, Object> map = service.getRefPatientDetails("PID", "EN");
        assertEquals("Y", map.get("status"));
        assertEquals("John", map.get("shortName"));
    }

    @Test
    void GIVEN_validPatient_WHEN_getPatientDetails_THEN_returnDetails() {
        Date dob = Date.from(LocalDate.of(2000, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant());
        Object[] row = new Object[]{"Jane", "F", "US", dob};
        when(resultEntryRepository.getPatientDetails("PID", "EN")).thenReturn(new Object[]{row});

        Map<String, Object> map = service.getPatientDetails("PID", "EN");
        assertEquals("Jane", map.get("shortName"));
        assertEquals("Y", map.get("status"));
    }


    @Test
    void GIVEN_validCode_WHEN_getNationalityDescription_THEN_returnMappedResult() {
        Object[] result = new Object[]{"Indian", "Y"};
        when(resultEntryRepository.getNationalityDesc("IN", "EN")).thenReturn(new Object[]{result});
        Map<String, Object> map = service.getNationalityDescription("IN", "EN");
        assertEquals("Indian", map.get("nationalityDesc"));
    }


    @Test
    void GIVEN_user_WHEN_setGridTitle_THEN_returnFormattedString() {
        when(formPropertyHandlerService.getItemProperty(any(), any(), any(), any()))
                .thenReturn("Label");
        String result = service.setGridTitle("USER");
        assertTrue(result.contains("Label|"));
    }


    @Test
    void GIVEN_validPatient_WHEN_validatePatient_THEN_returnTrue() {
        when(resultEntryRepository.getPatientDetails(any(), any())).thenReturn(new Object[]{
                new Object[]{"Name", "M", "IN", new Date()}
        });
        when(rlPatientMarkersRepository.countByPatientId(any())).thenReturn(1L);
        assertTrue(service.validatePatient("PID", "EN"));
    }


    @Test
    void GIVEN_validId_WHEN_preQueryPatientId_THEN_returnSameId() {
        assertEquals("123", service.preQueryPatientId("123", "EN"));
    }

    @Test
    void GIVEN_blankId_WHEN_preQueryPatientId_THEN_throwException() {
        when(smMessageViewRepository.getErrorMessage(any(), any())).thenReturn("Error");
        assertThrows(BusinessException.class,
                () -> service.preQueryPatientId(" ", "EN"));
    }


    @Test
    void GIVEN_validTestCode_WHEN_postQueryHeaderBlock_THEN_returnResult() {
        Map<String, Object> inner = Map.of("shortName", "A", "groupTestYn", "Y", "status", "A");
        when(rlTestCodeRepository.getTestCodeDescription(any(), any()))
                .thenReturn(new Object[]{new Object[]{"A", "Y", "A"}});
        Map<String, Object> result = service.postQueryHeaderBlock("T1", "EN");
        assertEquals("A", result.get("shortName"));
    }

    @Test
    void GIVEN_validData_WHEN_populateListItems_THEN_returnMap() {
        Object[] row = new Object[]{null, "Label", "Value", null, "Block", "Item"};
        List<Object[]> mockRows = new ArrayList<>();
        mockRows.add(row);

        when(oleResultTextRepository.findListItemsNative("FID", "EN")).thenReturn(mockRows);

        Map<String, List<Map.Entry<String, String>>> map = service.populateListItems("FID", "EN");

        assertTrue(map.containsKey("Block.Item"));
        assertEquals("Label", map.get("Block.Item").get(0).getKey());
        assertEquals("Value", map.get("Block.Item").get(0).getValue());
    }



    @Test
    void GIVEN_linkedUser_WHEN_setUserSection_THEN_returnSectionY() {
        when(userDepartmentRepository.countUserSections("U", "F")).thenReturn(1);
        when(userDepartmentRepository.findDefaultSection("U", "F")).thenReturn(Optional.of("SEC"));
        SectionResult result = service.setUserSection("U", "F");
        assertEquals("Y", result.getStatus());
        assertEquals("SEC", result.getSectionCode());
    }


    @Test
    void GIVEN_validInputs_WHEN_formInit_THEN_returnMap() {
        when(userDepartmentRepository.countUserSections(any(), any())).thenReturn(1);
        when(userDepartmentRepository.findDefaultSection(any(), any())).thenReturn(Optional.of("SEC"));
        when(resultEntryRepository.findByFunctionId(any())).thenReturn("XX");
        when(rlTestCodeRepository.getTestCodeDescription(any(), any()))
                .thenReturn(new Object[]{new Object[]{"S", "Y", "A"}});
        doNothing().when(formPropertyHandlerService).setItemProperty(any(), any(), any(), any(), any());

        Map<String, Object> result = service.formInit("PID", "U", "F", "EN", "T1");
        assertNotNull(result.get("postQueryHeaderBlkMap"));
    }

    @Test
    void GIVEN_databaseErrorORA_WHEN_checkPatientExists_THEN_throwBusinessException() {

        RuntimeException oraException = mock(RuntimeException.class);
        when(oraException.getMessage()).thenReturn("ORA-00942: simulated error");

        when(rlPatientMarkersRepository.countByPatientId("PID"))
                .thenThrow(oraException);
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_SY0127, "EN"))
                .thenReturn("Database error");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.checkPatientExists("PID", "EN"));

        assertNotNull(ex);
    }



    @Test
    void GIVEN_noSectionData_WHEN_getAllSectionCodes_THEN_returnDefaultEntry() {
        when(userDepartmentRepository.getSectionCodeAndStatus("F1", "U1")).thenReturn(Collections.emptyList());

        List<Map<String, Object>> result = service.getAllSectionCodes("F1", "U1", "EN");

        assertEquals(1, result.size());
        assertNull(result.get(0).get("sectionCode"));
        assertEquals("N", result.get(0).get("status"));
    }

    @Test
    void GIVEN_emptyResult_WHEN_getTestCodeDescription_THEN_returnStatusN() {
        when(rlTestCodeRepository.getTestCodeDescription("T1", "EN")).thenReturn(new Object[0]);

        Map<String, Object> result = service.getTestCodeDescription("T1", "EN");

        assertEquals("N", result.get("status"));
        assertNull(result.get("shortName"));
        assertNull(result.get("groupTestYn"));
    }

    @Test
    void GIVEN_nullInnerResult_WHEN_getPatientDetails_THEN_fallbackToRefPatientDetails() {
        when(resultEntryRepository.getPatientDetails("PID", "EN")).thenReturn(new Object[]{null});
        Map<String, Object> fallbackMap = Map.of("shortName", "Fallback", "status", "Y");

        when(resultEntryRepository.getRefPatientDetails("PID", "EN"))
                .thenReturn(new Object[]{new Object[]{"Fallback", "M", "IN", "SRC", new Date()}});

        Map<String, Object> result = service.getPatientDetails("PID", "EN");

        assertEquals("Fallback", result.get("shortName"));
        assertEquals("Y", result.get("status"));
    }

    @Test
    void GIVEN_blankUserId_WHEN_formInit_THEN_throwBusinessException() {
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.formInit("PID", " ", "F1", "EN", "T1"));
        assertNotNull(ex);
    }

    @Test
    void GIVEN_blankFacilityId_WHEN_formInit_THEN_throwBusinessException() {
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.formInit("PID", "U1", "", "EN", "T1"));
        assertNotNull(ex);
    }

    @Test
    void GIVEN_blankLanguageId_WHEN_formInit_THEN_throwBusinessException() {
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.formInit("PID", "U1", "F1", " ", "T1"));
        assertNotNull(ex);
    }

    @Test
    void GIVEN_statusN_WHEN_formInit_THEN_throwRL0000() {
        when(userDepartmentRepository.countUserSections("U1", "F1")).thenReturn(0);
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL0000, "EN")).thenReturn("No department");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.formInit("PID", "U1", "F1", "EN", "T1"));

        assertEquals("500", ex.getErrorCode());
    }

    @Test
    void GIVEN_statusX_WHEN_formInit_THEN_throwRL3028() {
        when(userDepartmentRepository.countUserSections("U1", "F1")).thenThrow(new RuntimeException("Test"));
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3028, "EN")).thenReturn("Bad section");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.formInit("PID", "U1", "F1", "EN", "T1"));

        assertEquals("500", ex.getErrorCode());
    }

    @Test
    void GIVEN_insufficientSectionDetails_WHEN_getSectionDescription_THEN_statusN() {
        Object[] sectionDetails = new Object[] { new Object[]{"short"} }; // less than 4 fields
        when(resultEntryRepository.getSectionBasicDetails("SC")).thenReturn(sectionDetails);

        Map<String, Object> result = service.getSectionDescription("SC", "F1", "EN");

        assertEquals("N", result.get("status"));
        assertNull(result.get("shortName"));
        assertNull(result.get("reviewResultYn"));
    }

    @Test
    void GIVEN_nullDOB_WHEN_getRefPatientDetails_THEN_patientAgeIsNull() {
        Object[] result = new Object[]{"Jane", "F", "IN", "SRC", null};
        when(resultEntryRepository.getRefPatientDetails("P1", "EN")).thenReturn(new Object[]{result});

        Map<String, Object> map = service.getRefPatientDetails("P1", "EN");

        assertEquals("Jane", map.get("shortName"));
        assertNull(map.get("patientAge"));
        assertEquals("Y", map.get("status"));
    }

    @Test
    void GIVEN_testCodeWithoutRequiredFields_WHEN_postQueryHeaderBlock_THEN_nullDefaults() {
        Map<String, Object> mockMap = new HashMap<>();
        when(rlTestCodeRepository.getTestCodeDescription("T1", "EN")).thenReturn(new Object[]{new Object[]{null}});
        Map<String, Object> result = service.postQueryHeaderBlock("T1", "EN");

        assertEquals("N", result.get("status"));
        assertNull(result.get("shortName"));
    }

    @Test
    void GIVEN_linkedUserWithNoDefaultSection_WHEN_setUserSection_THEN_sectionCodeNull() {
        when(userDepartmentRepository.countUserSections("U1", "F1")).thenReturn(1);
        when(userDepartmentRepository.findDefaultSection("U1", "F1")).thenReturn(Optional.empty());

        SectionResult result = service.setUserSection("U1", "F1");

        assertEquals("Y", result.getStatus());
        assertNull(result.getSectionCode());
    }

    @Test
    void GIVEN_invalidRow_WHEN_populateListItems_THEN_skipRow() {
        List<Object[]> mockRows = new ArrayList<>();
        mockRows.add(null);  // null row
        mockRows.add(new Object[]{"OnlyOneField"}); // short row
        mockRows.add(new Object[]{null, "Label", "Value", null, null, null}); // missing block/item

        when(oleResultTextRepository.findListItemsNative("FID", "EN")).thenReturn(mockRows);

        Map<String, List<Map.Entry<String, String>>> result = service.populateListItems("FID", "EN");

        assertTrue(result.isEmpty());
    }

    @Test
    void GIVEN_incompleteInnerResult_WHEN_getTestCodeDescription_THEN_statusN() {
        Object[] incomplete = new Object[]{"short"}; // less than 3 items
        when(rlTestCodeRepository.getTestCodeDescription("T1", "EN"))
                .thenReturn(new Object[]{incomplete});

        Map<String, Object> result = service.getTestCodeDescription("T1", "EN");

        assertEquals("N", result.get("status"));
        assertNull(result.get("groupTestYn"));
    }

    @Test
    void GIVEN_nullNationalityResult_WHEN_getNationalityDescription_THEN_statusN() {
        when(resultEntryRepository.getNationalityDesc("IN", "EN")).thenReturn(null);

        Map<String, Object> result = service.getNationalityDescription("IN", "EN");

        assertEquals("N", result.get("status"));
        assertNull(result.get("nationalityDesc"));
    }

    @Test
    void GIVEN_nullDOB_WHEN_getPatientDetails_THEN_patientAgeIsNull() {
        Object[] row = new Object[]{"John", "M", "IN", null}; // DOB is null
        when(resultEntryRepository.getPatientDetails("PID", "EN")).thenReturn(new Object[]{row});

        Map<String, Object> result = service.getPatientDetails("PID", "EN");

        assertEquals("Y", result.get("status"));
        assertNull(result.get("patientAge"));
    }

    @Test
    void GIVEN_blankTestCode_WHEN_postQueryHeaderBlock_THEN_returnEmptyMap() {
        Map<String, Object> result = service.postQueryHeaderBlock("  ", "EN");
        assertTrue(result.isEmpty());
    }

    @Test
    void GIVEN_rowMissingBlockOrItem_WHEN_populateListItems_THEN_skipRow() {
        Object[] row = new Object[]{null, "Label", "Value", null, "", ""}; // blank block and item
        List<Object[]> mockRows = new ArrayList<>();
        mockRows.add(row);

        when(oleResultTextRepository.findListItemsNative("FID", "EN")).thenReturn(mockRows);

        Map<String, List<Map.Entry<String, String>>> result = service.populateListItems("FID", "EN");

        assertTrue(result.isEmpty());
    }

    @Test
    void GIVEN_patientStatusN_WHEN_validatePatient_THEN_returnFalse() {

        doReturn(Map.of("status", "N")).when(service).getPatientDetails("P123", "EN");

        boolean isValid = service.validatePatient("P123", "EN");

        assertFalse(isValid);
    }

    @Test
    void GIVEN_userId_WHEN_setGridTitle_THEN_returnConcatenatedPromptText() {
        when(formPropertyHandlerService.getItemProperty(anyString(), anyString(), anyString(), eq("U1")))
                .thenReturn("Prompt1", "Prompt2", "Prompt3", "Prompt4");

        String result = service.setGridTitle("U1");

        assertEquals("Prompt1|l_test_Code|Prompt2|L_ND_SHORT_DESC|Prompt3|l_TEST_RESULT|Prompt4|L_RESULT_COMMENT_DESC1", result);
    }

    @Test
    void GIVEN_incompleteNationalityData_WHEN_getNationalityDescription_THEN_statusN() {
        when(resultEntryRepository.getNationalityDesc("IN", "EN")).thenReturn(new Object[]{new Object[]{"Indian"}});

        Map<String, Object> result = service.getNationalityDescription("IN", "EN");

        assertEquals("N", result.get("status"));
        assertNull(result.get("nationalityDesc"));
    }

    @Test
    void GIVEN_exceptionThrown_WHEN_getPatientDetails_THEN_throwBusinessException() {
        when(resultEntryRepository.getPatientDetails("P1", "EN"))
                .thenThrow(new RuntimeException("DB error"));
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_SY0127, "EN"))
                .thenReturn("Unexpected error");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.getPatientDetails("P1", "EN"));

        assertEquals("SY0127", ex.getErrorCode());
    }

    @Test
    void GIVEN_resultWithoutKeys_WHEN_postQueryHeaderBlock_THEN_defaultsToNull() {
        Map<String, Object> partialMap = new HashMap<>();
        partialMap.put("shortName", "S1");

        doReturn(partialMap).when(service).getTestCodeDescription("TC1", "EN");


        Map<String, Object> result = service.postQueryHeaderBlock("TC1", "EN");

        assertEquals("N", result.get("status"));
        assertNull(result.get("groupTestYn"));
    }

    @Test
    void GIVEN_nullInnerResult_WHEN_getRefPatientDetails_THEN_statusIsN_andAllFieldsAreNull() {
        // GIVEN
        when(resultEntryRepository.getRefPatientDetails("PID123", "EN")).thenReturn(null);

        // WHEN
        Map<String, Object> result = service.getRefPatientDetails("PID123", "EN");

        // THEN
        assertEquals("N", result.get("status"));
        assertNull(result.get("shortName"));
        assertNull(result.get("sex"));
        assertNull(result.get("nationalityCode"));
        assertNull(result.get("refSourceCode"));
        assertNull(result.get("patientAge"));
    }

    @Test
    void GIVEN_repositoryThrowsException_WHEN_getRefPatientDetails_THEN_BusinessExceptionIsThrown() {
        // GIVEN
        when(resultEntryRepository.getRefPatientDetails("PID456", "EN")).thenThrow(new RuntimeException("DB error"));
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_SY0127, "EN")).thenReturn("DB issue");

        // WHEN + THEN
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.getRefPatientDetails("PID456", "EN"));

        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_SY0127));
        assertTrue(ex.getExceptionMessage().contains("DB issue"));
    }

    @Test
    void GIVEN_exceptionThrown_WHEN_getNationalityDescription_THEN_BusinessExceptionThrown() {
        // GIVEN
        String nationalityCode = "IND";
        String languageId = "EN";

        when(resultEntryRepository.getNationalityDesc(nationalityCode, languageId))
                .thenThrow(new RuntimeException("DB error"));
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_MP0105, languageId))
                .thenReturn("Failed to fetch nationality description");

        // WHEN + THEN
        BusinessException exception = assertThrows(BusinessException.class, () ->
                service.getNationalityDescription(nationalityCode, languageId));

        assertTrue(exception.getExceptionMessage().contains(ErrorCodes.ERROR_MP0105));
        assertTrue(exception.getExceptionMessage().contains("Failed to fetch nationality description"));
    }

    @Test
    void GIVEN_noControlDetails_WHEN_getSectionDescription_THEN_reviewAndSectionWordAreNull() {
        // GIVEN
        String sectionCode = "HEM";
        String facilityId = "FAC01";
        String languageId = "EN";

        Object[] sectionDetails = new Object[] { "ShortName", "Y", "SMP", "IND" };
        when(resultEntryRepository.getSectionBasicDetails(sectionCode)).thenReturn(new Object[] { sectionDetails });

        when(rlSectionCtlRepository.getSectionCtlDetails(facilityId, sectionCode)).thenReturn(null); // triggers ELSE

        when(rlParamRepository.getBtSectionCode()).thenReturn("XYZ");

        // WHEN
        Map<String, Object> result = service.getSectionDescription(sectionCode, facilityId, languageId);

        // THEN
        assertNull(result.get("reviewResultYn"));
        assertNull(result.get("sectionWordYn"));
        assertEquals(false, result.get("isBTSectionMatch"));
    }

    @Test
    void GIVEN_repositoryThrowsException_WHEN_getSectionDescription_THEN_BusinessExceptionThrown() {
        // GIVEN
        String sectionCode = "ERR";
        String facilityId = "F1";
        String languageId = "EN";

        when(resultEntryRepository.getSectionBasicDetails(sectionCode)).thenThrow(new RuntimeException("DB failure"));
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_SY0127, languageId))
                .thenReturn("Unable to fetch section");

        // WHEN + THEN
        BusinessException exception = assertThrows(BusinessException.class, () ->
                service.getSectionDescription(sectionCode, facilityId, languageId));

        assertTrue(exception.getExceptionMessage().contains(ErrorCodes.ERROR_SY0127));
        assertTrue(exception.getExceptionMessage().contains("Unable to fetch section"));
    }

    @Test
    void GIVEN_repositoryThrowsException_WHEN_getTestCodeDescription_THEN_BusinessExceptionThrown() {
        // GIVEN
        String testCode = "TCODE";
        String languageId = "EN";

        when(rlTestCodeRepository.getTestCodeDescription(testCode, languageId))
                .thenThrow(new RuntimeException("DB connection error"));
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_SY0127, languageId))
                .thenReturn("Unable to fetch test code details");

        // WHEN + THEN
        BusinessException ex = assertThrows(BusinessException.class, () ->
                service.getTestCodeDescription(testCode, languageId));

        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_SY0127));
        assertTrue(ex.getExceptionMessage().contains("Unable to fetch test code details"));
    }

}
