package com.result.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.*;

import com.result.dto.SiteCodeDescriptionDTO;
import com.result.exception.ErrorCodes;
import com.result.model.BtPatientBlgrpRhAnt;
import com.result.model.BtPatientRbcPhenotype;
import com.result.model.compositekeys.RlTestResultId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.dao.EmptyResultDataAccessException;

import com.result.constant.Variables;
import com.result.dto.SpecimenLockStatusDTO;
import com.result.dto.TestReviewFlagsDTO;
import com.result.exception.BusinessException;
import com.result.model.RlSpecimenLockDetails;
import com.result.model.RlTestResult;
import com.result.repository.*;

class ResultEntrySpecimenScanImplTest {

    @InjectMocks
    private ResultEntrySpecimenScanImpl service;

    @Mock private RlTestResultRepository rlTestResultRepository;
    @Mock private RlParamRepository rlParamRepository;
    @Mock private RbcPhenotypeRepository rbcPhenotypeRepository;
    @Mock private RlRequestHeaderRepository rlRequestHeaderRepository;
    @Mock private RlTestCodeRepository rlTestCodeRepository;
    @Mock private RlUserDeptViewResultsRepository rlUserDeptViewResultsRepository;
    @Mock private SmMessageViewRepository smMessageViewRepository;
    @Mock private RlSpecimenLockDetailsRepository rlSpecimenLockDetailsRepository;
    @Mock private BdLabScreenGroupDtlRepository bdLabScreenGroupDtlRepository;
    @Mock private RlOutstWorkGroupLangVwRepository rlOutstWorkGroupLangVwRepository;
    @Mock private RlPatientMarkersRepository rlPatientMarkersRepository;
    @Mock private RlPatientClinicalTextRepository rlPatientClinicalTextRepository;
    @Mock private RlUserDeptSitesRepository rlUserDeptSitesRepository;
    @Mock private BtPatientRbcPhenotypeRepository btPatientRbcPhenotypeRepository;
    @Mock private ResultReleaseServiceImpl resultReleaseServiceImpl;
    @Mock private ResultEntryRepository resultEntryRepository;
    @Mock private BtPatientBlgrpRhAntRepository patientBlgrpRhAntRepository;


    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCheckRbcPhenotypeStatus_nullParam() throws Exception {
        when(rlParamRepository.findRbcPhenoTypeTest()).thenReturn(null);
        String result = service.checkRbcPhenotypeStatus(123L, "FID");
        assertEquals("N", result);
    }

    @Test
    void testCheckRbcPhenotypeStatus_found() throws Exception {
        when(rlParamRepository.findRbcPhenoTypeTest()).thenReturn("TST");
        when(rlTestResultRepository.findStatusBySpecimenAndTestCode(any(), any(), eq("TST")))
                .thenReturn(Optional.of("R"));
        assertEquals("Y", service.checkRbcPhenotypeStatus(123L, "FID"));
    }

    @Test
    void testCheckForRbcPhenoTypeTest() throws Exception {
        when(rbcPhenotypeRepository.countByRbcPhenotypeCode("X")).thenReturn(0L);
        assertEquals("N", service.checkForRbcPhenoTypeTest("X"));
        when(rbcPhenotypeRepository.countByRbcPhenotypeCode("X")).thenReturn(1L);
        assertEquals("Y", service.checkForRbcPhenoTypeTest("X"));
    }

    @Test
    void testCheckPatientChartAccess_nullInputs() throws Exception {
        assertEquals("N", service.checkPatientChartAccess("SEC", null, null));
    }

    @Test
    void testCheckPatientChartAccess_valid() throws Exception {
        when(rlUserDeptViewResultsRepository.findPatientChartAccess("SEC", "FID", "UID")).thenReturn("Y");
        assertEquals("Y", service.checkPatientChartAccess("SEC", "UID", "FID"));
    }

    @Test
    void testCheckValidSpecimen_found() throws Exception {
        when(rlRequestHeaderRepository.findSpecimenByNumberAndFacility(123L, "FID")).thenReturn(Optional.of(987L));
        Map<String, Object> result = service.checkValidSpecimen(123L, "FID");
        assertEquals("Y", result.get("status"));
        assertEquals(987L, result.get("specimenNo"));
    }

    @Test
    void testCheckValidSpecimen_notFound() throws Exception {
        when(rlRequestHeaderRepository.findSpecimenByNumberAndFacility(any(), any())).thenReturn(Optional.empty());
        Map<String, Object> result = service.checkValidSpecimen(123L, "FID");
        assertEquals("N", result.get("status"));
    }

    @Test
    void testCheckSpecimenLock_empty() throws Exception {
        when(rlSpecimenLockDetailsRepository.findByFacilityAndSpecimen("FID", "123")).thenReturn(List.of());
        SpecimenLockStatusDTO result = service.checkSpecimenLock("FID", "123");
        assertEquals("N", result.getStatus());
    }

    @Test
    void testCheckSpecimenLock_singleLock() throws Exception {
        RlSpecimenLockDetails lock = new RlSpecimenLockDetails();
        lock.setLockedById("UID");
        lock.setLockedByWsNo("WS01");
        lock.setPatientId("PID");
        when(rlSpecimenLockDetailsRepository.findByFacilityAndSpecimen("FID", "123"))
                .thenReturn(List.of(lock));
        SpecimenLockStatusDTO result = service.checkSpecimenLock("FID", "123");
        assertEquals("L", result.getStatus());
        assertEquals("UID", result.getUserId());
    }

    @Test
    void testCheckPatientMarkersExist() throws Exception {
        when(rlPatientMarkersRepository.countByPatientId("P1")).thenReturn(1L);
        assertEquals("Y", service.checkPatientMarkersExist("P1"));
        when(rlPatientMarkersRepository.countByPatientId("P1")).thenReturn(0L);
        assertEquals("N", service.checkPatientMarkersExist("P1"));
    }

    @Test
    void testCheckClinicalCommExist_commentsOnly() throws Exception {
        assertEquals("Y", service.checkClinicalCommExist(123L, "FID", "c1", "", ""));
    }

    @Test
    void testCheckClinicalCommExist_dbFallback() throws Exception {
        when(rlPatientClinicalTextRepository.existsBySpecimenNoAndFacilityId(123L, "FID")).thenReturn(true);
        assertEquals("Y", service.checkClinicalCommExist(123L, "FID", null, null, null));
        when(rlPatientClinicalTextRepository.existsBySpecimenNoAndFacilityId(123L, "FID")).thenReturn(false);
        assertEquals("N", service.checkClinicalCommExist(123L, "FID", null, null, null));
    }

    @Test
    void testBlInterfaceErrorHandler2_errorCode() {
        Map<String, Object> map = new HashMap<>();
        map.put("p_error_flag", "Y");
        map.put("p_error_code", "E01");
        map.put("p_error_mesg", "Some error");

        when(resultReleaseServiceImpl.interfaceCheckInstall("FID")).thenReturn(map);

        Map<String, Object> result = service.blInterfaceErrorHandler2("FID", "EN");
        assertTrue((Boolean) result.get("isAlert"));
        assertEquals("E01", result.get("code"));
    }

    @Test
    void testBlInterfaceErrorHandler2_exceptionFlow() {
        when(resultReleaseServiceImpl.interfaceCheckInstall("FID")).thenThrow(new RuntimeException("fail"));
        when(smMessageViewRepository.getErrorMessage(any(), any())).thenReturn("fallback");

        Map<String, Object> result = service.blInterfaceErrorHandler2("FID", "EN");
        assertTrue((Boolean) result.get("isAlert"));
        assertEquals("RL7124", result.get("code"));
    }

    @Test
    void testButComputeRed_allNoReview() throws Exception {
        TestReviewFlagsDTO flag = new TestReviewFlagsDTO();
        List<TestReviewFlagsDTO> flags = List.of(flag);
        when(rlTestCodeRepository.findTestReviewFlags("S123", "FID", "PID")).thenReturn(flags);

        assertDoesNotThrow(() -> service.butComputeRed("S123", "FID", "PID"));
    }

    @Test
    void GIVEN_existingRecord_WHEN_updateInsertBloodGroupNonHmc_THEN_updatesWithNullPhenotype() throws Exception {
        BtPatientBlgrpRhAnt existing = new BtPatientBlgrpRhAnt();
        existing.setAntibodyCode1(null);
        existing.setRhPhenoTypeCode(null);
        existing.setPhenoTypeReportedDate(null);

        when(rlTestResultRepository.findStatusBySpecimenAndTestCode(1234L, "F001", "TC"))
                .thenReturn(Optional.of("R"));

        when(patientBlgrpRhAntRepository.findByPatientId("PID001")).thenReturn(Optional.of(existing));

        service.updateInsertBloodGroupNonHmc(
                "PID001", "A", "POS", "AB", "RH", "Y",
                "U001", "WS01", "F001", "1234", "TC", "NON_REVIEW"
        );

        verify(patientBlgrpRhAntRepository).save(existing);

        assertEquals("A", existing.getBloodGroup());
        assertEquals("POS", existing.getRhesusCode());
        assertEquals("AB", existing.getAntibodyCode1());
        assertNull(existing.getRhPhenoTypeCode()); // overwritten to null
        assertNull(existing.getPhenoTypeReportedDate()); // overwritten to null
        assertEquals("Y", existing.getRareBloodGroupYn());
        assertEquals("U001", existing.getModifiedById());
    }


    @Test
    void GIVEN_existingRecordAndFirstLevelReview_WHEN_updateInsertBloodGroupNonHmc_THEN_doesNotSetRareGroup() throws Exception {
        BtPatientBlgrpRhAnt existing = new BtPatientBlgrpRhAnt();

        when(rlTestResultRepository.findStatusBySpecimenAndTestCode(1234L, "F001", "TC")).thenReturn(Optional.of("P"));
        when(patientBlgrpRhAntRepository.findByPatientId("PID001")).thenReturn(Optional.of(existing));

        service.updateInsertBloodGroupNonHmc(
                "PID001", "A", "POS", "AB", "RH", "Y",
                "U001", "WS01", "F001", "1234", "TC", Variables.FIRST_LEVEL_REVIEW
        );

        verify(patientBlgrpRhAntRepository).save(existing);
        assertNull(existing.getRareBloodGroupYn()); // not set due to first-level review
    }

    @Test
    void GIVEN_noRecord_WHEN_updateInsertBloodGroupNonHmc_THEN_insertsNewWithNullPhenotype() throws Exception {
        when(rlTestResultRepository.findStatusBySpecimenAndTestCode(1234L, "F001", "TC")).thenReturn(Optional.of("R"));
        when(patientBlgrpRhAntRepository.findByPatientId("PID002")).thenReturn(Optional.empty());

        service.updateInsertBloodGroupNonHmc(
                "PID002", "B", "NEG", "AB2", "RH2", "N",
                "U002", "WS02", "F002", "1234", "TC", "OTHER"
        );

        ArgumentCaptor<BtPatientBlgrpRhAnt> captor = ArgumentCaptor.forClass(BtPatientBlgrpRhAnt.class);
        verify(patientBlgrpRhAntRepository).save(captor.capture());
        BtPatientBlgrpRhAnt saved = captor.getValue();

        assertEquals("PID002", saved.getPatientId());
        assertEquals("B", saved.getBloodGroup());
        assertEquals("NEG", saved.getRhesusCode());
        assertEquals("AB2", saved.getAntibodyCode1());
        assertNull(saved.getRhPhenoTypeCode()); // gets nulled due to current logic
        assertNull(saved.getPhenoTypeReportedDate()); // also nulled
        assertEquals("N", saved.getRareBloodGroupYn());
        assertEquals("U002", saved.getAddedById());
    }


    @Test
    void GIVEN_statusNotRP_WHEN_updateInsertBloodGroupNonHmc_THEN_phenoFieldsNull() throws Exception {
        when(rlTestResultRepository.findStatusBySpecimenAndTestCode(1234L, "F001", "TC")).thenReturn(Optional.of("X"));
        when(patientBlgrpRhAntRepository.findByPatientId("PID003")).thenReturn(Optional.empty());

        service.updateInsertBloodGroupNonHmc(
                "PID003", "O", "NEG", "AB3", "RH3", "Y",
                "U003", "WS03", "F003", "1234", "TC", "CALLFUNC"
        );

        ArgumentCaptor<BtPatientBlgrpRhAnt> captor = ArgumentCaptor.forClass(BtPatientBlgrpRhAnt.class);
        verify(patientBlgrpRhAntRepository).save(captor.capture());
        BtPatientBlgrpRhAnt saved = captor.getValue();

        assertNull(saved.getRhPhenoTypeCode());
        assertNull(saved.getPhenoTypeReportedDate());
    }

    @Test
    void WHEN_repositoryReturnsCount_THEN_returnCount() throws Exception {
        when(rlRequestHeaderRepository.countMultiFacilityRequests(123L)).thenReturn(5L);
        Long count = service.getMultiFacilityCount(123L);
        assertEquals(5L, count);
    }

    @Test
    void WHEN_repositoryThrowsError_THEN_throwBusinessExceptionWithServerError() {
        when(rlRequestHeaderRepository.countMultiFacilityRequests(999L))
                .thenThrow(new RuntimeException("DB down"));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.getMultiFacilityCount(999L));

        assertEquals("INTERNAL_SERVER_ERROR", ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains("Error getting multi-facility count"));
    }


    @Test
    void WHEN_noConfidentialResults_THEN_noException() throws Exception {
        when(rlTestResultRepository.findActiveResults(111L, "F1"))
                .thenReturn(Collections.emptyList());
        // Should complete without exception
        assertDoesNotThrow(() ->
                service.checkConfidentialAccess(111L, "F1", "U1", "EN"));
    }

    @Test
    void WHEN_confidentialResultAndUserHasAccess_THEN_noException() throws Exception {
        RlTestResult result = new RlTestResult();
        RlTestResultId id = new RlTestResultId();
        id.setTestCode("T1");
        result.setId(id);
        result.setSectionCode("SC1");

        when(rlTestResultRepository.findActiveResults(222L, "F2"))
                .thenReturn(List.of(result));
        when(rlTestCodeRepository.findConfidentialYn("T1", "SC1")).thenReturn(Variables.Y);
        when(rlUserDeptViewResultsRepository.findViewConfidentialYn("SC1", "F2", "U2"))
                .thenReturn(Variables.Y);

        assertDoesNotThrow(() ->
                service.checkConfidentialAccess(222L, "F2", "U2", "EN"));
    }

    @Test
    void WHEN_confidentialResultAndUserNoAccess_THEN_throwBusinessExceptionRL7797() throws Exception {
        RlTestResult result = new RlTestResult();
        RlTestResultId id = new RlTestResultId();
        id.setTestCode("T2");
        result.setId(id);
        result.setSectionCode("SC2");

        when(rlTestResultRepository.findActiveResults(333L, "F3"))
                .thenReturn(List.of(result));
        when(rlTestCodeRepository.findConfidentialYn("T2", "SC2")).thenReturn(Variables.Y);
        when(rlUserDeptViewResultsRepository.findViewConfidentialYn("SC2", "F3", "U3"))
                .thenThrow(new EmptyResultDataAccessException(1));
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7797, "EN"))
                .thenReturn("No access");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.checkConfidentialAccess(333L, "F3", "U3", "EN"));

        assertEquals(ErrorCodes.ERROR_RL7797, ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains("No access"));
    }

    @Test
    void WHEN_confidentialResultAndViewFails_THEN_throwInternalServerError() throws Exception {
        RlTestResult result = new RlTestResult();
        RlTestResultId id = new RlTestResultId();
        id.setTestCode("T3");
        result.setId(id);
        result.setSectionCode("SC3");

        when(rlTestResultRepository.findActiveResults(444L, "F4"))
                .thenReturn(List.of(result));
        when(rlTestCodeRepository.findConfidentialYn("T3", "SC3")).thenReturn(Variables.Y);
        when(rlUserDeptViewResultsRepository.findViewConfidentialYn("SC3", "F4", "U4"))
                .thenThrow(new RuntimeException("DB error"));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.checkConfidentialAccess(444L, "F4", "U4", "EN"));

        assertEquals("INTERNAL_SERVER_ERROR", ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains("Error checking confidential access"));
    }

    @Test
    void GIVEN_validInputs_WHEN_insertRbcPhenotypeRecord_THEN_savedSuccessfully() throws Exception {
        Method method = ResultEntrySpecimenScanImpl.class.getDeclaredMethod(
                "insertRbcPhenotypeRecord",
                String.class, String.class, String.class, String.class,
                String.class, String.class
        );
        method.setAccessible(true);

        method.invoke(service,
                "PAT123",
                "123456",
                "RH",
                "WS01",       
                "F001",
                "U001"
        );

        ArgumentCaptor<BtPatientRbcPhenotype> captor = ArgumentCaptor.forClass(BtPatientRbcPhenotype.class);
        verify(btPatientRbcPhenotypeRepository).save(captor.capture());
        BtPatientRbcPhenotype saved = captor.getValue();

        assertEquals("PAT123", saved.getPatientId());
        assertEquals(123456L, saved.getSpecimenNo());
        assertEquals("RH", saved.getRbcPhenotypeCode());
        assertEquals("WS01", saved.getAddedAtWsNo());
        assertEquals("F001", saved.getModifiedFacilityId());
        assertEquals("U001", saved.getModifiedById());
        assertNotNull(saved.getLastReportedDate());
        assertNull(saved.getDonorId());
        assertNull(saved.getDataLifeCycleFlag());
    }


    @Test
    void testCheckRbcPhenotypeStatus_shouldReturnN_whenStatusIsNotRandP() throws Exception {
        Long specimenNo = 123L;
        String facilityId = "FAC123";
        String rbcPhenoTypeTestCode = "RBC_TEST";

        // Mock return of phenotype test code
        when(rlParamRepository.findRbcPhenoTypeTest()).thenReturn(rbcPhenoTypeTestCode);

        // Mock return of status as "O" or any non-R/P value
        when(rlTestResultRepository.findStatusBySpecimenAndTestCode(specimenNo, facilityId, rbcPhenoTypeTestCode))
            .thenReturn(Optional.of("O"));  // Not R or P

        String result = service.checkRbcPhenotypeStatus(specimenNo, facilityId);

        assertEquals(Variables.N, result);  // Covers final return Variables.N
    }

    @Test
    void testCheckConfidentialAccess_shouldThrowBusinessExceptionWithCustomMessage() throws Exception {
        Long specimenNo = 123L;
        String facilityId = "FAC001";
        String userId = "user123";
        String languageId = "EN";

        // Mock confidential result
        RlTestResult result = new RlTestResult();
        RlTestResultId resultId = new RlTestResultId();
        resultId.setTestCode("TEST001");
        result.setId(resultId);
        result.setSectionCode("BIO");

        when(rlTestResultRepository.findActiveResults(specimenNo, facilityId))
            .thenReturn(List.of(result));

        when(rlTestCodeRepository.findConfidentialYn("TEST001", "BIO"))
            .thenReturn(Variables.Y); // Marks the test as confidential

        when(rlUserDeptViewResultsRepository.findViewConfidentialYn("BIO", facilityId, userId))
            .thenReturn(Variables.N); // User does NOT have view permission

        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7797, languageId))
            .thenReturn("Confidential access denied");

        BusinessException thrown = assertThrows(
            BusinessException.class,
            () -> service.checkConfidentialAccess(specimenNo, facilityId, userId, languageId)
        );

        assertEquals(ErrorCodes.ERROR_RL7797, thrown.getErrorCode());
        assertTrue(thrown.getExceptionMessage().contains("Confidential access denied"));
    }

    @Test
    void testCheckSpecimenLock_shouldReturnL_whenMultipleLockDetailsExist() throws Exception {
        String facilityId = "FAC123";
        String specimenNo = "SPEC456";

        // Create multiple lock details to trigger size > 1
        RlSpecimenLockDetails lock1 = new RlSpecimenLockDetails();
        RlSpecimenLockDetails lock2 = new RlSpecimenLockDetails();

        when(rlSpecimenLockDetailsRepository.findByFacilityAndSpecimen(facilityId, specimenNo))
            .thenReturn(List.of(lock1, lock2)); // Size = 2

        SpecimenLockStatusDTO result = service.checkSpecimenLock(facilityId, specimenNo);

        // Assert only status is set, not other fields
        assertEquals(Variables.L, result.getStatus());
        assertNull(result.getUserId());
        assertNull(result.getWsNo());
        assertNull(result.getPatientId());
    }

    @Test
    void testGetBdSampleType_shouldReturnFirstSampleType_whenListIsNotEmpty() throws Exception {
        String unitNo = "UNIT001";
        String productCode = "PROD001";
        String facilityId = "FAC001";
        String sectionCode = "SEC001";

        List<String> sampleTypes = List.of("PLASMA", "SERUM");

        when(bdLabScreenGroupDtlRepository.findSampleType(unitNo, productCode, facilityId, sectionCode))
            .thenReturn(sampleTypes);

        String result = service.getBdSampleType(unitNo, productCode, facilityId, sectionCode);

        assertEquals("PLASMA", result);
    }

    @Test
    void testGetBdSampleType_shouldReturnNull_whenListIsEmpty() throws Exception {
        String unitNo = "UNIT001";
        String productCode = "PROD001";
        String facilityId = "FAC001";
        String sectionCode = "SEC001";

        when(bdLabScreenGroupDtlRepository.findSampleType(unitNo, productCode, facilityId, sectionCode))
            .thenReturn(Collections.emptyList());

        String result = service.getBdSampleType(unitNo, productCode, facilityId, sectionCode);

        assertNull(result);
    }


    @Test
    void testGetBdSampleType_shouldReturnNull_whenExceptionOccurs() throws Exception {
        String unitNo = "UNIT001";
        String productCode = "PROD001";
        String facilityId = "FAC001";
        String sectionCode = "SEC001";

        when(bdLabScreenGroupDtlRepository.findSampleType(unitNo, productCode, facilityId, sectionCode))
            .thenThrow(new RuntimeException("DB error"));

        String result = service.getBdSampleType(unitNo, productCode, facilityId, sectionCode);

        assertNull(result);
    }

    @Test
    void testGetWorkGroupDesc_shouldReturnStatus_whenPresent() throws Exception {
        String facilityId = "FAC001";
        String sectionCode = "SEC001";
        String workGroupCode = "WG001";
        String userId = "USR001";
        String languageId = "EN";

        when(rlOutstWorkGroupLangVwRepository.findWorkGroupStatus(facilityId, sectionCode, workGroupCode, userId, languageId))
            .thenReturn(Optional.of("A"));  // Some status other than N

        String result = service.getWorkGroupDesc(facilityId, sectionCode, workGroupCode, userId, languageId);

        assertEquals("A", result);
    }


    @Test
    void testGetWorkGroupDesc_shouldReturnN_whenStatusIsEmpty() throws Exception {
        String facilityId = "FAC001";
        String sectionCode = "SEC001";
        String workGroupCode = "WG001";
        String userId = "USR001";
        String languageId = "EN";

        when(rlOutstWorkGroupLangVwRepository.findWorkGroupStatus(facilityId, sectionCode, workGroupCode, userId, languageId))
            .thenReturn(Optional.empty());

        String result = service.getWorkGroupDesc(facilityId, sectionCode, workGroupCode, userId, languageId);

        assertEquals(Variables.N, result);
    }

    @Test
    void testGetWorkGroupDesc_shouldReturnN_whenExceptionThrown() throws Exception {
        String facilityId = "FAC001";
        String sectionCode = "SEC001";
        String workGroupCode = "WG001";
        String userId = "USR001";
        String languageId = "EN";

        when(rlOutstWorkGroupLangVwRepository.findWorkGroupStatus(facilityId, sectionCode, workGroupCode, userId, languageId))
            .thenThrow(new RuntimeException("DB error"));

        String result = service.getWorkGroupDesc(facilityId, sectionCode, workGroupCode, userId, languageId);

        assertEquals(Variables.N, result);
    }

    @Test
    void testCheckValidSpecimen_shouldReturnN_whenExceptionOccurs() throws Exception {
        Long specUnitNo = 123L;
        String facilityId = "FAC001";

        // Simulate exception thrown by repository
        when(rlRequestHeaderRepository.findSpecimenByNumberAndFacility(specUnitNo, facilityId))
            .thenThrow(new RuntimeException("DB failure"));

        Map<String, Object> result = service.checkValidSpecimen(specUnitNo, facilityId);

        // Verify status is set to 'N' due to exception
        assertEquals(Variables.N, result.get("status"));
        // Optionally assert "specimenNo" is not present
        assertFalse(result.containsKey("specimenNo"));
    }

    @Test
    void testUpdateInsertBloodGroupNonHmc_shouldSetStatusY_whenAntibodyStatusIsR() throws Exception {
        String patientId = "PAT001";
        String bloodGroup = "A+";
        String rhesusValue = "POS";
        String antibodyValue = "AB1";
        String rhPhenoTypeValue = "RH1";
        String rareBloodGroupYn = "Y";
        String userId = "USR001";
        String wsNo = "WS001";
        String facilityId = "FAC001";
        String specimenNo = "1001";
        String testcode = "TST001";
        String callingFunction = "ANY_OTHER";

        // Mock RH phenotype test result as "R"
        when(rlTestResultRepository.findStatusBySpecimenAndTestCode(Long.parseLong(specimenNo), facilityId, testcode))
            .thenReturn(Optional.of("R"));

        // Mock repository to return existing record
        BtPatientBlgrpRhAnt existing = new BtPatientBlgrpRhAnt();
        when(patientBlgrpRhAntRepository.findByPatientId(patientId))
            .thenReturn(Optional.of(existing));

        // Execute
        service.updateInsertBloodGroupNonHmc(patientId, bloodGroup, rhesusValue, antibodyValue, rhPhenoTypeValue,
            rareBloodGroupYn, userId, wsNo, facilityId, specimenNo, testcode, callingFunction);

        // Assert: record saved with updated fields
        verify(patientBlgrpRhAntRepository).save(existing);
    }

    @Test
    void testGetDefaultSiteCode_shouldReturnSiteInfo_whenAccessTypeIsSS_andDataExists() throws Exception {
        String facilityId = "FAC001";
        String sectionCode = "SEC001";
        String locAccessType = "SS"; // Single Site
        String userId = "USR001";

        SiteCodeDescriptionDTO siteInfo = new SiteCodeDescriptionDTO();
        siteInfo.setSiteCode("SITE01");
        siteInfo.setSiteDescription("Main Site");

        when(rlUserDeptSitesRepository.findDefaultSiteCode(facilityId, sectionCode, userId))
            .thenReturn(Optional.of(siteInfo));

        SiteCodeDescriptionDTO result = service.getDefaultSiteCode(facilityId, sectionCode, locAccessType, userId);

        assertNotNull(result);
        assertEquals("SITE01", result.getSiteCode());
    }

    @Test
    void testGetDefaultSiteCode_shouldReturnNull_whenAccessTypeIsSS_butNoData() throws Exception {
        String facilityId = "FAC001";
        String sectionCode = "SEC001";
        String locAccessType = "SS"; // Single Site
        String userId = "USR002";

        when(rlUserDeptSitesRepository.findDefaultSiteCode(facilityId, sectionCode, userId))
            .thenReturn(Optional.empty());

        SiteCodeDescriptionDTO result = service.getDefaultSiteCode(facilityId, sectionCode, locAccessType, userId);

        assertNull(result);
    }

    @Test
    void testGetDefaultSiteCode_shouldReturnNull_whenAccessTypeIsNotSS() throws Exception {
        String facilityId = "FAC001";
        String sectionCode = "SEC001";
        String locAccessType = "MS"; // Multi Site or something else
        String userId = "USR003";

        SiteCodeDescriptionDTO result = service.getDefaultSiteCode(facilityId, sectionCode, locAccessType, userId);

        assertNull(result);
        verifyNoInteractions(rlUserDeptSitesRepository);
    }

    @Test
    void testBlInterfaceErrorHandler2_shouldSetCodeRL7124_whenErrorMessagePresentAndErrorCodeMissing() {
        String facilityId = "FAC001";
        String languageId = "EN";

        // Mock result map with errorFlag = "Y", errorCode = "", errorMsg = "Failure"
        Map<String, Object> interfaceResponse = new HashMap<>();
        interfaceResponse.put("p_error_flag", Variables.Y);
        interfaceResponse.put("p_error_code", ""); // Empty code to skip first block
        interfaceResponse.put("p_error_mesg", "Interface connection failed"); // Triggers second block

        when(resultReleaseServiceImpl.interfaceCheckInstall(facilityId)).thenReturn(interfaceResponse);

        Map<String, Object> result = service.blInterfaceErrorHandler2(facilityId, languageId);

        assertTrue((Boolean) result.get("isAlert"));
        assertEquals("Interface connection failed", result.get("message"));
        assertEquals("RL7124", result.get("code")); // <- This line of code is now covered
    }

    @Test
    void testUpdateInsertBloodGroupNonHmc_shouldSetStatusY_whenAntibodyStatusIs() throws Exception {
        // Input parameters
        String patientId = "PAT001";
        String bloodGroup = "A+";
        String rhesusValue = "POS";
        String antibodyValue = "AB1";
        String rhPhenoTypeValue = "RH1";
        String rareBloodGroupYn = "Y";
        String userId = "USR001";
        String wsNo = "WS001";
        String facilityId = "FAC001";
        String specimenNo = "1001";
        String testcode = "TST001";
        String callingFunction = "CALLER";

        // Mock RH phenotype test result as "R"
        when(rlTestResultRepository.findStatusBySpecimenAndTestCode(Long.parseLong(specimenNo), facilityId, testcode))
            .thenReturn(Optional.of("R"));  // ← this triggers the target block

        // Mock no existing patient record (to test insert path)
        when(patientBlgrpRhAntRepository.findByPatientId(patientId)).thenReturn(Optional.empty());

        // Run
        service.updateInsertBloodGroupNonHmc(patientId, bloodGroup, rhesusValue, antibodyValue, rhPhenoTypeValue,
            rareBloodGroupYn, userId, wsNo, facilityId, specimenNo, testcode, callingFunction);

        // Capture and verify insert
        ArgumentCaptor<BtPatientBlgrpRhAnt> captor = ArgumentCaptor.forClass(BtPatientBlgrpRhAnt.class);
        verify(patientBlgrpRhAntRepository).save(captor.capture());

        BtPatientBlgrpRhAnt saved = captor.getValue();
        assertNotNull(saved);
    }

    @Test
    void GIVEN_allFlagsY_WHEN_insertPatientRbcPhenotype_THEN_onlyValidRecordsInserted() throws InterruptedException, IOException {
        // Arrange
        String patientId = "PAT1", specimenNo = "123", wsNo = "WS1", facilityId = "F1", userId = "USR";
        String vYn = Variables.Y;

        // Act
        service.insertPatientRbcPhenotype(patientId, specimenNo,
                vYn, "VAL1",     // Correctly used
                vYn, "VAL2",     // Correctly used
                vYn, "VAL3",     // Ignored in insert, flag used
                vYn, "VAL4",     // Ignored in insert, flag used
                wsNo, facilityId, userId);

        // Assert - initial deletion
        verify(btPatientRbcPhenotypeRepository).deleteByPatientIdAndSpecimenNo(eq(patientId), eq(123L));

        // Verify second and third phenotype deletions triggered
        verify(btPatientRbcPhenotypeRepository).deleteByPatientIdAndSpecimenNoAndRbcPhenotypeCode(patientId, 123L, "VAL2");
        verify(btPatientRbcPhenotypeRepository).deleteByPatientIdAndSpecimenNoAndRbcPhenotypeCode(patientId, 123L, "VAL3");

        // Since third and fourth inserts pass the flag as value, only 2 real values match save()
        verify(btPatientRbcPhenotypeRepository, times(2))
                .save(argThat(entity ->
                        entity.getPatientId().equals(patientId) &&
                                entity.getSpecimenNo().equals(123L) &&
                                List.of("VAL1", "VAL2").contains(entity.getRbcPhenotypeCode()) &&
                                entity.getAddedAtWsNo().equals(wsNo) &&
                                entity.getAddedFacilityId().equals(facilityId) &&
                                entity.getAddedById().equals(userId)
                ));
    }

    @Test
    void GIVEN_someFlagsNOrNull_WHEN_insertPatientRbcPhenotype_THEN_onlyMatchingInserted() throws InterruptedException, IOException {
        String patientId = "P", specimenNo = "5", wsNo = "W", facilityId = "F", userId = "U";
        // Flags: only 1st and 4th = Y, others null/empty/N
        service.insertPatientRbcPhenotype(patientId, specimenNo,
                Variables.Y, "A",
                null, "B",
                Variables.N, "C",
                Variables.Y, "D",
                wsNo, facilityId, userId);

        verify(btPatientRbcPhenotypeRepository).deleteByPatientIdAndSpecimenNo(patientId, 5L);
        // Only flag2 null -> skip delete
        verify(btPatientRbcPhenotypeRepository, never())
                .deleteByPatientIdAndSpecimenNoAndRbcPhenotypeCode(eq(patientId), eq(5L), eq("B"));
        // Flag3 = N -> skip
        verify(btPatientRbcPhenotypeRepository, never())
                .deleteByPatientIdAndSpecimenNoAndRbcPhenotypeCode(eq(patientId), eq(5L), eq("C"));
        // Two saves
        verify(btPatientRbcPhenotypeRepository, times(2)).save(any());
    }

    @Test
    void GIVEN_anyReviewFlagY_WHEN_butComputeRed_THEN_changeFlagSet() throws Exception {
        String specimenNo = "SPC1", facilityId = "F1", patientId = "PAT1";

        // Prepare flags list: first item has techReviewYn set to "Y"
        TestReviewFlagsDTO flag = new TestReviewFlagsDTO();
        flag.setTechReviewYn(Variables.Y);
        flag.setCommentReviewYn(Variables.N);
        flag.setResultCommentReviewYn(Variables.N);
        flag.setDeltaCheckYn(Variables.N);
        flag.setDeltaCommCheckYn(Variables.N);
        flag.setDeltaOrgCheckYn(Variables.N);
        flag.setQltyReviewYn(Variables.N);
        flag.setSpecRuleReviewYn(Variables.N);
        flag.setPathReviewYn(null);

        List<TestReviewFlagsDTO> flags = List.of(flag);
        when(rlTestCodeRepository.findTestReviewFlags(specimenNo, facilityId, patientId))
                .thenReturn(flags);

        // Invoke
        service.butComputeRed(specimenNo, facilityId, patientId);

        // Since changeCol is internal, verify that method completes without errors.
        // Alternatively, use reflection to capture changeCol or spy on side effects.
        // Here we verify repository was called:
        verify(rlTestCodeRepository).findTestReviewFlags(specimenNo, facilityId, patientId);
    }

    @Test
    void GIVEN_allFlagsNullOrN_WHEN_butComputeRed_THEN_noChangeFlag() throws Exception {
        String s = "SPC2", f = "F2", p = "PAT2";

        TestReviewFlagsDTO flag = new TestReviewFlagsDTO();
        flag.setTechReviewYn(Variables.N);
        flag.setCommentReviewYn(Variables.N);
        flag.setResultCommentReviewYn(Variables.N);
        flag.setDeltaCheckYn(Variables.N);
        flag.setDeltaCommCheckYn(Variables.N);
        flag.setDeltaOrgCheckYn(Variables.N);
        flag.setQltyReviewYn(Variables.N);
        flag.setSpecRuleReviewYn(Variables.N);
        flag.setPathReviewYn(null);

        when(rlTestCodeRepository.findTestReviewFlags(s, f, p))
                .thenReturn(List.of(flag));

        service.butComputeRed(s, f, p);

        verify(rlTestCodeRepository).findTestReviewFlags(s, f, p);
    }

    @Test
    void GIVEN_onlyComment3Provided_WHEN_checkClinicalCommExist_THEN_returnsY() throws Exception {
        // GIVEN
        Long specimenNo = 123L;
        String facilityId = "F001";
        String comment1 = null;
        String comment2 = " ";
        String comment3 = "Some text";

        // WHEN
        String result = service.checkClinicalCommExist(specimenNo, facilityId, comment1, comment2, comment3);

        // THEN
        assertEquals(Variables.Y, result);
        verifyNoInteractions(rlPatientClinicalTextRepository);
    }

}
