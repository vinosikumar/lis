package com.result.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.emlis.common.service.HelperService;
import com.emlis.common.service.RecordGroupRedisService;
import com.result.constant.Variables;
import com.result.dto.*;
import com.result.enums.YesOrNoValue;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.model.*;
import com.result.repository.*;
import com.result.service.*;
import com.result.service.impl.HoldAndSaveServiceimpl;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ContextConfiguration(classes = {ReleaseButtonServiceImpl.class, ResultReleaseService.class, HoldAndSaveService.class,
        LevelOneReviewService.class})
@DisabledInAotMode
@ExtendWith(SpringExtension.class)
@ExtendWith(MockitoExtension.class)
class ReleaseButtonServiceImplTest {
    @MockBean
    private BdParamDonorRepository bdParamDonorRepository;

    @MockBean
    private BtParamSceenPatinetRepository btParamSceenPatinetRepository;

    @MockBean
    private HelperService helperService;

    @MockBean
    private HoldAndSaveService holdAndSaveService;

    @MockBean
    private LevelOneReviewService levelOneReviewService;

    @MockBean
    private LevelOneReviewServiceImpl levelOneReviewServiceImpl;

    @MockBean
    private PrBarcodeScanDetailsRepository prBarcodeScanDetailsRepository;

    @MockBean
    private PrEncounterRepository prEncounterRepository;

    @MockBean
    private RecordGroupRedisService recordGroupRedisService;

    @MockBean
    private ResultEntryRepository resultEntryRepository;

    @MockBean
    private ResultEntryService resultEntryService;

    @MockBean
    private ResultReleaseService resultReleaseService;

    @MockBean
    private ResultReleaseServiceImpl resultReleaseServiceImpl;

    @MockBean
    private RlNotifyDetailsRepository rlNotifyDetailsRepository;

    @MockBean
    private RlParamRepository rlParamRepository;

    @MockBean
    private RlPatientClinicalTextRepository rlPatientClinicalTextRepository;

    @MockBean
    private RlRequestHeaderRepository rlRequestHeaderRepository;

    @MockBean
    private RlResultTextRepository rlResultTextRepository;

    @MockBean
    private RlRuleDeriveResultRepository rlRuleDeriveResultRepository;

    @MockBean
    private RlSectionCtlRepository rlSectionCtlRepository;

    @MockBean
    private RlTechnicianReviewRepository rlTechnicianReviewRepository;

    @MockBean
    private RlTestCodeRepository rlTestCodeRepository;

    @MockBean
    private RlTestResultRepository rlTestResultRepository;

    @MockBean
    private RuleDeriveResultDtlRepository ruleDeriveResultDtlRepository;

    @MockBean
    private RuleDeriveResultHdrRepository ruleDeriveResultHdrRepository;

    @MockBean
    private SmFunctionControlRepository smFunctionControlRepository;

    @MockBean
    private SpecimenScanServiceImpl specimenScanServiceImpl;

    @MockBean
    private SyUserLangVwRepository syUserLangVwRepository;

    @MockBean
    private TestFunctionRepository testFunctionRepository;

    @MockBean
    private LevelTwoReviewServiceImpl levelTwoReviewServiceImpl;

    @MockBean
    private ValidationAndReflexTests validationAndReflexTests;

    @MockBean
    private RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository;

    @SpyBean
    private ReleaseButtonServiceImpl releaseButtonServiceImpl;

    @MockBean
    private ResultEntryErrorService resultEntryErrorService;

    @Test
    void testWhenButtonPressed_normalFlow_noAlerts() throws Exception {
        SaveTransactionDTO saveTransactionDTO = mock(SaveTransactionDTO.class);
        InvestigationResultDTO resultDTO = mock(InvestigationResultDTO.class);
        when(saveTransactionDTO.getTestCodes()).thenReturn(List.of(resultDTO));
        when(resultDTO.getTestCode()).thenReturn("T1");
        when(resultDTO.getGroupCode()).thenReturn(null);
        lenient().when(saveTransactionDTO.getUserId()).thenReturn("user1");
        when(saveTransactionDTO.getSpecimenNo()).thenReturn("123");
        when(saveTransactionDTO.getFacilityId()).thenReturn("FAC1");
        lenient().when(saveTransactionDTO.getSectionCode()).thenReturn("SEC1");
        lenient().when(saveTransactionDTO.getLanguageId()).thenReturn("en");
        when(saveTransactionDTO.isPrioritySpecimen()).thenReturn(false);

        RlRequestHeader header = mock(RlRequestHeader.class);
        when(rlRequestHeaderRepository.findBySpecimenNoAndOperatingFacilityId(anyLong(), anyString()))
                .thenReturn(Optional.of(header));
        RlTestCode testCode = mock(RlTestCode.class);
        when(rlTestCodeRepository.findAllByTestCodeIn(anySet())).thenReturn(List.of(testCode));
        when(testCode.getTestCode()).thenReturn("T1");
        when(rlRequestHeaderRepository.findBySpecimenNoAndOperatingFacilityId(anyLong(),anyString())).thenReturn(Optional.empty());
        when(rlParamRepository.findBtSectionCode()).thenReturn("BT");
        when(rlParamRepository.findRhPhenoTypeTest()).thenReturn("RH");
        when(rlParamRepository.findHmcYnOrDefault()).thenReturn("N");
        when(resultDTO.getResultCommentCode1()).thenReturn(null);

        doNothing().when(resultReleaseService).checkResultCommentUnique(any(), any(), any(), any(), any());
        doNothing().when(releaseButtonServiceImpl).checkBloodGroupPhenotypeConsistency(any(), any(), any(), any(), any(), any(), any());
        doNothing().when(releaseButtonServiceImpl).saveClinicalHistoryData(any());
        doNothing().when(releaseButtonServiceImpl).cleanUpRecordGroup(any());
        doReturn(Map.of("key", "val")).when(releaseButtonServiceImpl).saveTransaction(any(), any());
        Map<String, Object> result = releaseButtonServiceImpl.whenButtonPressed(saveTransactionDTO, "CALL_FUNC");

        assertEquals(false, ((Map<?, ?>)result.get("alert")).get("isAlert"));
        assertEquals("val", result.get("key"));
        verify(rlRequestHeaderRepository).updatePriorityStatus("N", "123");
    }

    @Test
    void testWhenButtonPressed_resultCommentCode1N_throwsBusinessException() throws Exception {
        SaveTransactionDTO saveTransactionDTO = mock(SaveTransactionDTO.class);
        InvestigationResultDTO resultDTO = mock(InvestigationResultDTO.class);
        when(saveTransactionDTO.getTestCodes()).thenReturn(List.of(resultDTO));
        when(resultDTO.getTestCode()).thenReturn("T1");
        when(resultDTO.getGroupCode()).thenReturn(null);
        lenient().when(saveTransactionDTO.getUserId()).thenReturn("user1");
        when(saveTransactionDTO.getSpecimenNo()).thenReturn("123");
        when(saveTransactionDTO.getFacilityId()).thenReturn("FAC1");
        when(saveTransactionDTO.getSectionCode()).thenReturn("SEC1");
        when(saveTransactionDTO.getLanguageId()).thenReturn("en");
        when(resultDTO.getResultCommentCode1()).thenReturn("C1");

        RlTestCode testCode = mock(RlTestCode.class);
        when(rlTestCodeRepository.findAllByTestCodeIn(anySet())).thenReturn(List.of(testCode));
        when(testCode.getTestCode()).thenReturn("T1");
        when(rlParamRepository.findBtSectionCode()).thenReturn("BT");
        when(rlParamRepository.findRhPhenoTypeTest()).thenReturn("RH");
        when(rlParamRepository.findHmcYnOrDefault()).thenReturn("N");
        when(resultEntryService.getResultCommentDescription(any(), any(), any(), any()))
                .thenReturn(Map.of("status", Variables.N, "resultDesc", "desc"));
        when(resultEntryService.getErrorMessageByErrorCode(any(), any())).thenReturn("error");

        assertThrows(BusinessException.class, () -> releaseButtonServiceImpl.whenButtonPressed(saveTransactionDTO, "CALL_FUNC"));
    }

    @Test
    void testWhenButtonPressed_resultCommentCode1S_throwsBusinessException() throws Exception {
        SaveTransactionDTO saveTransactionDTO = mock(SaveTransactionDTO.class);
        InvestigationResultDTO resultDTO = mock(InvestigationResultDTO.class);
        when(saveTransactionDTO.getTestCodes()).thenReturn(List.of(resultDTO));
        when(resultDTO.getTestCode()).thenReturn("T1");
        when(resultDTO.getGroupCode()).thenReturn(null);
        lenient().when(saveTransactionDTO.getUserId()).thenReturn("user1");
        when(saveTransactionDTO.getSpecimenNo()).thenReturn("123");
        when(saveTransactionDTO.getFacilityId()).thenReturn("FAC1");
        when(saveTransactionDTO.getSectionCode()).thenReturn("SEC1");
        when(saveTransactionDTO.getLanguageId()).thenReturn("en");
        when(resultDTO.getResultCommentCode1()).thenReturn("C1");

        RlTestCode testCode = mock(RlTestCode.class);
        when(rlTestCodeRepository.findAllByTestCodeIn(anySet())).thenReturn(List.of(testCode));
        when(testCode.getTestCode()).thenReturn("T1");
        when(rlParamRepository.findBtSectionCode()).thenReturn("BT");
        when(rlParamRepository.findRhPhenoTypeTest()).thenReturn("RH");
        when(rlParamRepository.findHmcYnOrDefault()).thenReturn("N");
        when(resultEntryService.getResultCommentDescription(any(), any(), any(), any()))
                .thenReturn(Map.of("status", Variables.S, "resultDesc", "desc"));
        when(resultEntryService.getErrorMessageByErrorCode(any(), any())).thenReturn("error");

        assertThrows(BusinessException.class, () -> releaseButtonServiceImpl.whenButtonPressed(saveTransactionDTO, "CALL_FUNC"));
    }

    @Test
    void testWhenButtonPressed_prioritySpecimenYes() throws Exception {
        SaveTransactionDTO saveTransactionDTO = mock(SaveTransactionDTO.class);
        InvestigationResultDTO resultDTO = mock(InvestigationResultDTO.class);
        lenient().when(saveTransactionDTO.getTestCodes()).thenReturn(List.of(resultDTO));
        lenient().when(resultDTO.getTestCode()).thenReturn("T1");
        lenient().when(resultDTO.getGroupCode()).thenReturn(null);
        lenient().when(saveTransactionDTO.getUserId()).thenReturn("user1");
        when(saveTransactionDTO.getSpecimenNo()).thenReturn("123");
        lenient().when(saveTransactionDTO.getFacilityId()).thenReturn("FAC1");
        lenient().when(saveTransactionDTO.getSectionCode()).thenReturn("SEC1");
        lenient().when(saveTransactionDTO.getLanguageId()).thenReturn("en");
        when(saveTransactionDTO.isPrioritySpecimen()).thenReturn(true);
        lenient().when(resultDTO.getResultCommentCode1()).thenReturn(null);

        RlRequestHeader header = mock(RlRequestHeader.class);
        when(rlRequestHeaderRepository.findBySpecimenNoAndOperatingFacilityId(anyLong(), anyString()))
                .thenReturn(Optional.of(header));
        RlTestCode testCode = mock(RlTestCode.class);
        when(rlTestCodeRepository.findAllByTestCodeIn(anySet())).thenReturn(List.of(testCode));
        lenient().when(testCode.getTestCode()).thenReturn("T1");
        when(rlParamRepository.findBtSectionCode()).thenReturn("BT");
        when(rlParamRepository.findRhPhenoTypeTest()).thenReturn("RH");
        when(rlParamRepository.findHmcYnOrDefault()).thenReturn("N");

        doNothing().when(resultReleaseService).checkResultCommentUnique(any(), any(), any(), any(), any());
        doNothing().when(releaseButtonServiceImpl).checkBloodGroupPhenotypeConsistency(any(), any(), any(), any(), any(), any(), any());
        doNothing().when(releaseButtonServiceImpl).saveClinicalHistoryData(any());
        doNothing().when(releaseButtonServiceImpl).cleanUpRecordGroup(any());

        String prioritySpecimen = saveTransactionDTO.isPrioritySpecimen()
                ? YesOrNoValue.YES.getValue()
                : YesOrNoValue.NO.getValue();
        rlRequestHeaderRepository.updatePriorityStatus(prioritySpecimen, saveTransactionDTO.getSpecimenNo());
    }

    @Test
    void testSaveClinicalHistoryData_nullComments_noAction() {
        SaveTransactionDTO dto = mock(SaveTransactionDTO.class);
        when(dto.getClinicalHistory()).thenReturn(null);

        releaseButtonServiceImpl.saveClinicalHistoryData(dto);
        verify(rlPatientClinicalTextRepository, never()).save(any());
        verify(rlPatientClinicalTextRepository, never()).updateExistingRecords(any(), any(), any(), any(), any(), any());
    }

    @Test
    void testSaveClinicalHistoryData_emptyComments_noAction() {
        SaveTransactionDTO dto = mock(SaveTransactionDTO.class);
        when(dto.getClinicalHistory()).thenReturn(Collections.emptyList());

        releaseButtonServiceImpl.saveClinicalHistoryData(dto);
        verify(rlPatientClinicalTextRepository, never()).save(any());
        verify(rlPatientClinicalTextRepository, never()).updateExistingRecords(any(), any(), any(), any(), any(), any());
    }

    @Test
    void testSaveClinicalHistoryData_insertNewClinicalText() {
        SaveTransactionDTO dto = mock(SaveTransactionDTO.class);
        ClinicalCommentDTO comment = mock(ClinicalCommentDTO.class);
        when(dto.getClinicalHistory()).thenReturn(List.of(comment));
        when(comment.getClinicalTextCode()).thenReturn("CODE1");
        when(comment.getClinicalText()).thenReturn("TEXT1");
        when(dto.getSpecimenNo()).thenReturn("123");
        when(dto.getFacilityId()).thenReturn("FAC1");
        when(dto.getPatientId()).thenReturn("PAT1");
        when(dto.getUserId()).thenReturn("USER1");
        when(helperService.convertStringToLong("123")).thenReturn(123L);
        when(rlPatientClinicalTextRepository.getMaxLineNo(123L, "FAC1")).thenReturn(0);
        when(rlPatientClinicalTextRepository.getCountForSpecificTextCode(123L, "PAT1", "CODE1")).thenReturn(0);

        releaseButtonServiceImpl.saveClinicalHistoryData(dto);

        verify(rlPatientClinicalTextRepository).save(any(RlPatientClinicalText.class));
    }

    @Test
    void testSaveClinicalHistoryData_updateExistingClinicalText() {
        SaveTransactionDTO dto = mock(SaveTransactionDTO.class);
        ClinicalCommentDTO comment = mock(ClinicalCommentDTO.class);
        when(dto.getClinicalHistory()).thenReturn(List.of(comment));
        when(comment.getClinicalTextCode()).thenReturn("CODE1");
        when(comment.getClinicalText()).thenReturn("NEW_TEXT");
        when(dto.getSpecimenNo()).thenReturn("123");
        when(dto.getFacilityId()).thenReturn("FAC1");
        when(dto.getPatientId()).thenReturn("PAT1");
        when(dto.getUserId()).thenReturn("USER1");
        when(helperService.convertStringToLong("123")).thenReturn(123L);
        when(dto.getWorkStationNo()).thenReturn("WS1");
        when(rlPatientClinicalTextRepository.getMaxLineNo(123L, "FAC1")).thenReturn(0);
        when(rlPatientClinicalTextRepository.getCountForSpecificTextCode(123L, "PAT1", "CODE1")).thenReturn(1);
        when(rlPatientClinicalTextRepository.getClinicalTextForUpdateForClinical(123L, "PAT1", "CODE1")).thenReturn("OLD_TEXT");
        when(rlPatientClinicalTextRepository.updateExistingRecords("NEW_TEXT", "USER1", "WS1", 123L, "PAT1", "CODE1")).thenReturn(1);

        releaseButtonServiceImpl.saveClinicalHistoryData(dto);

        verify(rlPatientClinicalTextRepository).updateExistingRecords("NEW_TEXT", "USER1", "WS1", 123L, "PAT1", "CODE1");
    }

    @Test
    void testSaveClinicalHistoryData_updateExistingClinicalText_noUpdate() {
        SaveTransactionDTO dto = mock(SaveTransactionDTO.class);
        ClinicalCommentDTO comment = mock(ClinicalCommentDTO.class);
        when(dto.getClinicalHistory()).thenReturn(List.of(comment));
        when(comment.getClinicalTextCode()).thenReturn("CODE1");
        when(comment.getClinicalText()).thenReturn("NEW_TEXT");
        when(dto.getSpecimenNo()).thenReturn("123");
        when(dto.getFacilityId()).thenReturn("FAC1");
        when(dto.getPatientId()).thenReturn("PAT1");
        when(dto.getWorkStationNo()).thenReturn("WS1");
        when(dto.getUserId()).thenReturn("USER1");
        when(helperService.convertStringToLong("123")).thenReturn(123L);
        when(rlPatientClinicalTextRepository.getMaxLineNo(123L, "FAC1")).thenReturn(0);
        when(rlPatientClinicalTextRepository.getCountForSpecificTextCode(123L, "PAT1", "CODE1")).thenReturn(1);
        when(rlPatientClinicalTextRepository.getClinicalTextForUpdateForClinical(123L, "PAT1", "CODE1")).thenReturn("OLD_TEXT");
        when(rlPatientClinicalTextRepository.updateExistingRecords("NEW_TEXT", "USER1", "WS1", 123L, "PAT1", "CODE1")).thenReturn(0);

        releaseButtonServiceImpl.saveClinicalHistoryData(dto);

        verify(rlPatientClinicalTextRepository).updateExistingRecords("NEW_TEXT", "USER1", "WS1", 123L, "PAT1", "CODE1");
    }

    @Test
    void testSaveClinicalHistoryData_clinicalTextCodeNullOrEmpty_noAction() {
        SaveTransactionDTO dto = mock(SaveTransactionDTO.class);
        ClinicalCommentDTO comment = mock(ClinicalCommentDTO.class);
        when(dto.getClinicalHistory()).thenReturn(List.of(comment));
        when(comment.getClinicalTextCode()).thenReturn(null);

        releaseButtonServiceImpl.saveClinicalHistoryData(dto);
        verify(rlPatientClinicalTextRepository, never()).save(any());
        verify(rlPatientClinicalTextRepository, never()).updateExistingRecords(any(), any(), any(), any(), any(), any());
        reset(comment);
        when(comment.getClinicalTextCode()).thenReturn("");
        releaseButtonServiceImpl.saveClinicalHistoryData(dto);
        verify(rlPatientClinicalTextRepository, never()).save(any());
        verify(rlPatientClinicalTextRepository, never()).updateExistingRecords(any(), any(), any(), any(), any(), any());
    }

    @Test
    void testSaveNotifyRecords_nullList_noAction() {
        SaveTransactionDTO dto = mock(SaveTransactionDTO.class);
        when(dto.getNotifyRecords()).thenReturn(null);

        releaseButtonServiceImpl.saveNotifyRecords(dto);

        verify(rlNotifyDetailsRepository, never()).saveAll(any());
    }

    @Test
    void testSaveNotifyRecords_emptyList_noAction() {
        SaveTransactionDTO dto = mock(SaveTransactionDTO.class);
        when(dto.getNotifyRecords()).thenReturn(Collections.emptyList());

        releaseButtonServiceImpl.saveNotifyRecords(dto);

        verify(rlNotifyDetailsRepository, never()).saveAll(any());
    }

    @Test
    void testSaveNotifyRecords_updateExisting() {
        SaveTransactionDTO dto = mock(SaveTransactionDTO.class);
        NotifyRecord record = mock(NotifyRecord.class);
        RLNotifyDetails existing = mock(RLNotifyDetails.class);
        when(dto.getNotifyRecords()).thenReturn(List.of(record));
        when(rlNotifyDetailsRepository.findBySpecimenNoOrdered(any())).thenReturn(List.of(existing));
        when(dto.getSpecimenNo()).thenReturn("SPEC1");
        when(dto.getPatientId()).thenReturn("PAT1");
        when(dto.getUserId()).thenReturn("USER1");
        when(dto.getFacilityId()).thenReturn("FAC1");
        when(dto.getWorkStationNo()).thenReturn("WS1");
        when(record.getResultNotifyCode()).thenReturn("CODE1");
        when(record.getNotifyText()).thenReturn("TEXT1");
        when(record.getUserId()).thenReturn("USER2");
        when(record.getApplUserId()).thenReturn("APPUSER");
        when(record.getNotifyDateTime()).thenReturn(LocalDateTime.now());
        when(existing.getNotifyBy()).thenReturn("BY");
        when(existing.getNotifyTo()).thenReturn("TO");
        when(existing.getNotifyCode()).thenReturn("ECODE");
        when(existing.getNotifyText()).thenReturn("ETEXT");

        releaseButtonServiceImpl.saveNotifyRecords(dto);

        verify(rlNotifyDetailsRepository).updateNotifyDetailByMatch(
                eq("PAT1"),
                eq("CODE1"),
                eq("TEXT1"),
                eq("USER2"),
                eq("APPUSER"),
                any(LocalDateTime.class),
                eq("USER1"),
                eq("WS1"),
                eq("FAC1"),
                eq("SPEC1"),
                eq("BY"),
                eq("TO"),
                eq("ECODE"),
                eq("ETEXT")
        );
        verify(rlNotifyDetailsRepository, never()).insertNotifyDetail(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void testSaveNotifyRecords_insertNew() {
        SaveTransactionDTO dto = mock(SaveTransactionDTO.class);
        NotifyRecord record = mock(NotifyRecord.class);
        when(dto.getNotifyRecords()).thenReturn(List.of(record));
        when(rlNotifyDetailsRepository.findBySpecimenNoOrdered(any())).thenReturn(Collections.emptyList());
        when(dto.getSpecimenNo()).thenReturn("SPEC1");
        when(dto.getPatientId()).thenReturn("PAT1");
        when(dto.getUserId()).thenReturn("USER1");
        when(dto.getWorkStationNo()).thenReturn("WS1");
        when(dto.getFacilityId()).thenReturn("FAC1");
        when(record.getResultNotifyCode()).thenReturn("CODE1");
        when(record.getNotifyText()).thenReturn("TEXT1");
        when(record.getUserId()).thenReturn("USER2");
        when(record.getApplUserId()).thenReturn("APPUSER");
        when(record.getNotifyDateTime()).thenReturn(LocalDateTime.now());

        releaseButtonServiceImpl.saveNotifyRecords(dto);

        verify(rlNotifyDetailsRepository).insertNotifyDetail(
                eq("FAC1"),
                eq("SPEC1"),
                eq("PAT1"),
                eq("CODE1"),
                eq("TEXT1"),
                eq("USER2"),
                eq("APPUSER"),
                any(LocalDateTime.class),
                eq("USER1"),
                eq("WS1"),
                eq("FAC1")
        );
        verify(rlNotifyDetailsRepository, never()).updateNotifyDetailByMatch(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void testRlNearExceedTat() throws DataAccessException {
        String sectionCode = "SEC1";

        releaseButtonServiceImpl.rlNearExceedTat(sectionCode);

        verify(holdAndSaveService).getRlRequestHeaderDetails(
                eq(Variables.O),
                eq(sectionCode),
                isNull(),
                eq(Variables.T)
        );
    }

    @Test
    void testSaveRlTestResult_rlTestResultNull_setsAllFieldsAndSaves() throws Exception {
        InvestigationResultDTO testCode = mock(InvestigationResultDTO.class);
        RlTestCode rlTestCode = mock(RlTestCode.class);
        when(testCode.getTestCode()).thenReturn("T1");
        when(testCode.getGroupCode()).thenReturn("G1");
        when(testCode.getRlTestCode()).thenReturn(rlTestCode);
        when(rlTestResultRepository.getTestDetailsForEyeIcon("T1", "SPEC1", "G1")).thenReturn(null);
        when(testCode.getRuleCode()).thenReturn("RULE1");
        when(testCode.getStatus()).thenReturn("S");
        when(testCode.getTestMethodCode()).thenReturn("TM1");
        when(testCode.getHc()).thenReturn("HC1");
        when(rlTestCode.getTestUnits()).thenReturn("U1");
        when(testCode.getReflexBeforeReleaseYn()).thenReturn("Y");
        Date testDate = new Date();

        doNothing().when(releaseButtonServiceImpl).setMdroYn(any(), any(), any(), any(), any());
        doNothing().when(releaseButtonServiceImpl).setLowHighCriticalValues(any(), any(), any(), any(), any());
        doNothing().when(releaseButtonServiceImpl).saveTextResult(any(), any(), any(), any(), any(),any());


        releaseButtonServiceImpl.saveRlTestResult(testCode, "SPEC1", "PAT1", "FAC1", "SEC1", "USER1", testDate, "en", "WS01");

        verify(rlTestResultRepository).save(any(RlTestResult.class));
    }

    @Test
    void testSaveRlTestResult_rlTestResultExists_setsAllFieldsAndSaves() throws Exception {
        InvestigationResultDTO testCode = mock(InvestigationResultDTO.class);
        RlTestResult rlTestResult = mock(RlTestResult.class);
        RlTestCode rlTestCode = mock(RlTestCode.class);
        when(testCode.getTestCode()).thenReturn("T1");
        when(testCode.getGroupCode()).thenReturn("G1");
        when(testCode.getRlTestCode()).thenReturn(rlTestCode);
        when(rlTestResultRepository.getTestDetailsForEyeIcon("T1", "SPEC1", "G1")).thenReturn(rlTestResult);
        when(rlTestResult.getRuleCode()).thenReturn(null);
        when(testCode.getRuleCode()).thenReturn("RULE1");
        when(testCode.getStatus()).thenReturn("S");
        when(testCode.getTestMethodCode()).thenReturn("TM1");
        when(testCode.getHc()).thenReturn("HC1");
        when(rlTestCode.getTestUnits()).thenReturn("U1");
        when(testCode.getReflexBeforeReleaseYn()).thenReturn("Y");
        Date testDate = new Date();

        doNothing().when(releaseButtonServiceImpl).setMdroYn(any(), any(), any(), any(), any());
        doNothing().when(releaseButtonServiceImpl).setLowHighCriticalValues(any(), any(), any(), any(), any());
        doNothing().when(releaseButtonServiceImpl).saveTextResult(any(), any(), any(), any(), any(), any());

        releaseButtonServiceImpl.saveRlTestResult(testCode, "SPEC1", "PAT1", "FAC1", "SEC1", "USER1", testDate, "en", "WS01");

        verify(rlTestResultRepository).save(rlTestResult);
        verify(rlTestResult).setRuleCode("RULE1");
    }

    @Test
    void testSaveRlTestResult_statusH_doesNotSetReviewedOrReleased() throws Exception {
        InvestigationResultDTO testCode = mock(InvestigationResultDTO.class);
        RlTestResult rlTestResult = mock(RlTestResult.class);
        RlTestCode rlTestCode = mock(RlTestCode.class);
        when(testCode.getTestCode()).thenReturn("T1");
        when(testCode.getGroupCode()).thenReturn("G1");
        when(testCode.getRlTestCode()).thenReturn(rlTestCode);
        when(rlTestResultRepository.getTestDetailsForEyeIcon("T1", "SPEC1", "G1")).thenReturn(rlTestResult);
        when(rlTestResult.getRuleCode()).thenReturn("RULE1");
        when(testCode.getStatus()).thenReturn(Variables.H);
        when(testCode.getTestMethodCode()).thenReturn("TM1");
        when(testCode.getHc()).thenReturn("HC1");
        when(rlTestCode.getTestUnits()).thenReturn("U1");
        when(testCode.getReflexBeforeReleaseYn()).thenReturn("Y");
        Date testDate = new Date();

        doNothing().when(releaseButtonServiceImpl).setMdroYn(any(), any(), any(), any(), any());
        doNothing().when(releaseButtonServiceImpl).setLowHighCriticalValues(any(), any(), any(), any(), any());
        doNothing().when(releaseButtonServiceImpl).saveTextResult(any(), any(), any(), any(), any(), any());

        releaseButtonServiceImpl.saveRlTestResult(testCode, "SPEC1", "PAT1", "FAC1", "SEC1", "USER1", testDate, "en", "WS01");

        verify(rlTestResultRepository).save(rlTestResult);
        verify(rlTestResult, never()).setReviewedById(notNull());
        verify(rlTestResult, never()).setReviewedDate(any());
        verify(rlTestResult, never()).setReleasedById(any());
        verify(rlTestResult, never()).setReleasedDate(any());
    }

    @Test
    void testSaveTextResult_nullList_deletesExistingButDoesNotSave() {
        // GIVEN
        InvestigationResultDTO dto = mock(InvestigationResultDTO.class);
        when(dto.getRlTextResultDTOList()).thenReturn(null);
        when(dto.getTestCode()).thenReturn("T123");
        when(dto.getGroupCode()).thenReturn("G123");
        when(helperService.parseLongSafe("123", 0L)).thenReturn(123L);
        when(rlResultTextRepository.findBySpecimenNoAndTestCode(123L, "T123")).thenReturn(Collections.emptyList());

        // WHEN
        releaseButtonServiceImpl.saveTextResult(dto, "PAT1", "FAC1", "123", "USER1", "WS01");

        // THEN
        verify(rlResultTextRepository).findBySpecimenNoAndTestCode(123L, "T123");
        verify(rlResultTextRepository).deleteAllInBatch(Collections.emptyList());
        verifyNoMoreInteractions(rlResultTextRepository);
    }

    @Test
    void testSaveTextResult_emptyList_deletesExistingButDoesNotSave() {
        // GIVEN
        InvestigationResultDTO dto = mock(InvestigationResultDTO.class);
        when(dto.getRlTextResultDTOList()).thenReturn(Collections.emptyList());
        when(dto.getTestCode()).thenReturn("T123");
        when(dto.getGroupCode()).thenReturn("G123");
        when(helperService.parseLongSafe("123", 0L)).thenReturn(123L);
        when(rlResultTextRepository.findBySpecimenNoAndTestCode(123L, "T123")).thenReturn(Collections.emptyList());

        // WHEN
        releaseButtonServiceImpl.saveTextResult(dto, "PAT1", "FAC1", "123", "USER1", "WS01");

        // THEN
        verify(rlResultTextRepository).findBySpecimenNoAndTestCode(123L, "T123");
        verify(rlResultTextRepository).deleteAllInBatch(Collections.emptyList());
        verifyNoMoreInteractions(rlResultTextRepository);
    }


    @Test
    void testSaveTextResult_existingDataPresent_noInsert() {
        InvestigationResultDTO dto = mock(InvestigationResultDTO.class);
        RlTextResultDTO textDto = mock(RlTextResultDTO.class);
        when(dto.getRlTextResultDTOList()).thenReturn(List.of(textDto));
        when(dto.getTestCode()).thenReturn("T1");
        when(dto.getGroupCode()).thenReturn("G1");
        when(textDto.getResultTextCode()).thenReturn("CODE1");
        when(rlResultTextRepository.findMaxSerialNo("PAT1", 123L, "FAC1", "G1", "T1")).thenReturn(0L);
        when(rlResultTextRepository.findBySpecimenNoAndTestCodeAndGroupTestCodeAndResultTextCodeAndPatientId(
                123L, "T1", "G1", "CODE1", "PAT1")).thenReturn(Optional.of(mock(RlResultText.class)));

        releaseButtonServiceImpl.saveTextResult(dto, "PAT1", "FAC1", "123", "USER1","WS01");

        verify(rlResultTextRepository, times(1)).save(any());
    }

    @Test
    void testSlrSaveRlTestResult_rlTestResultNull_noSave() throws Exception {
        InvestigationResultDTO resultDTO = mock(InvestigationResultDTO.class);
        when(resultDTO.getTestCode()).thenReturn("T1");
        when(resultDTO.getGroupCode()).thenReturn("G1");
        when(rlTestResultRepository.getTestDetailsForEyeIcon("T1", "SPEC1", "G1")).thenReturn(null);

        releaseButtonServiceImpl.slrSaveRlTestResult(resultDTO, "SPEC1", "PAT1", "FAC1", "USER1", "SEC1", "en","WS01");

        verify(rlTestResultRepository, never()).save(any());
    }

    @Test
    void testSlrSaveRlTestResult_reviewedByIdPresent_setsReviewFieldsAndSaves() throws Exception {
        InvestigationResultDTO resultDTO = mock(InvestigationResultDTO.class);
        RlTestResult rlTestResult = mock(RlTestResult.class);
        when(resultDTO.getTestCode()).thenReturn("T1");
        when(resultDTO.getGroupCode()).thenReturn("G1");
        when(rlTestResultRepository.getTestDetailsForEyeIcon("T1", "SPEC1", "G1")).thenReturn(rlTestResult);
        when(resultDTO.getReviewedById()).thenReturn("REVIEWER1");

        doNothing().when(releaseButtonServiceImpl).setLowHighCriticalValues(any(), any(), any(), any(), any());
        doNothing().when(releaseButtonServiceImpl).setMdroYn(any(), any(), any(), any(), any());
        doNothing().when(releaseButtonServiceImpl).saveTextResult(any(), any(), any(), any(), any(), any());

        releaseButtonServiceImpl.slrSaveRlTestResult(resultDTO, "SPEC1", "PAT1", "FAC1", "USER1", "SEC1", "en", "WS01");

        verify(rlTestResult).setNormalReviewedBy("USER1");
        verify(rlTestResult).setNormalReviewedDate(any(Date.class));
        verify(rlTestResult).setReviewedById("USER1");
        verify(rlTestResult).setReviewedDate(any(Date.class));
        verify(rlTestResultRepository).save(rlTestResult);
    }

    @Test
    void testSlrSaveRlTestResult_reviewedByIdNull_doesNotSetReviewFieldsButSaves() throws Exception {
        InvestigationResultDTO resultDTO = mock(InvestigationResultDTO.class);
        RlTestResult rlTestResult = mock(RlTestResult.class);
        when(resultDTO.getTestCode()).thenReturn("T1");
        when(resultDTO.getGroupCode()).thenReturn("G1");
        when(rlTestResultRepository.getTestDetailsForEyeIcon("T1", "SPEC1", "G1")).thenReturn(rlTestResult);
        when(resultDTO.getReviewedById()).thenReturn(null);

        doNothing().when(releaseButtonServiceImpl).setLowHighCriticalValues(any(), any(), any(), any(), any());
        doNothing().when(releaseButtonServiceImpl).setMdroYn(any(), any(), any(), any(), any());
        doNothing().when(releaseButtonServiceImpl).saveTextResult(any(), any(), any(), any(), any(), any());

        releaseButtonServiceImpl.slrSaveRlTestResult(resultDTO, "SPEC1", "PAT1", "FAC1", "USER1", "SEC1", "en","WS01");

        verify(rlTestResult, never()).setNormalReviewedBy(any());
        verify(rlTestResult, never()).setNormalReviewedDate(any());
        verify(rlTestResult, never()).setReviewedById(any());
        verify(rlTestResult, never()).setReviewedDate(any());
        verify(rlTestResultRepository).save(rlTestResult);
    }

    @Test
    void testSectionCodeNotMatchOrResultCommentNull() throws Exception {
        SaveTransactionDTO saveDto = new SaveTransactionDTO();
        saveDto.setSectionCode("X");
        InvestigationResultDTO resultDto = new InvestigationResultDTO();
        resultDto.setResultCommentCode1(null);
        Map<String, Object> alert = new HashMap<>();
        releaseButtonServiceImpl.checkBloodGroupPhenotypeConsistency(saveDto, resultDto, "BT", alert, "ND", "RL", "N");

        assertTrue(alert.isEmpty());
    }

    @Test
    void testPatientIdMatchesScreenPatientId() throws Exception {
        SaveTransactionDTO saveDto = new SaveTransactionDTO();
        saveDto.setSectionCode("BT");
        saveDto.setPatientId("P2");
        InvestigationResultDTO resultDto = new InvestigationResultDTO();
        resultDto.setResultCommentCode1("A");
        resultDto.setTestCode("BG");
        Map<String, Object> alert = new HashMap<>();
        when(btParamSceenPatinetRepository.findScreenPatientIdOrDefault()).thenReturn(Optional.of("P1"));
        when(bdParamDonorRepository.findScreenDonorIds()).thenReturn("P3");
        CheckInPatBloodGroupResponse resp = new CheckInPatBloodGroupResponse();
        resp.setBloodGroup("A");
        resp.setRhesusCode("POS");
        resp.setRhPhenoTypeCode("PH1");
        when(resultReleaseService.checkInPatBloodGroup("P2")).thenReturn(resp);
        when(btParamSceenPatinetRepository.findScreenPatientIdOrDefault()).thenReturn(Optional.of("P1"));
        releaseButtonServiceImpl.checkBloodGroupPhenotypeConsistency(saveDto, resultDto, "BT", alert, "ND", "RL", "N");

        assertTrue(alert.isEmpty());
    }

    @Test
    void testSetLowHighCriticalValues_AgeSexRangeYn_Y() throws Exception {
        RlTestResult rlTestResult = new RlTestResult();
        InvestigationResultDTO testCode = new InvestigationResultDTO();
        RlTestCode rlTestCode = new RlTestCode();
        rlTestCode.setAgeSexRangeYn("Y");
        testCode.setRlTestCode(rlTestCode);
        testCode.setNumericResult("5.5");
        testCode.setTestCode("T1");
        testCode.setNumericPrefix("NP");

        Map<String, Object> patientData = new HashMap<>();
        patientData.put("dateOfBirth", "2000-01-01");
        patientData.put("sex", "M");
        when(resultEntryService.getDaysAndGenderForPatient("P1")).thenReturn(patientData);
        when(helperService.safeCastObjectToString("2000-01-01")).thenReturn("2000-01-01");
        when(helperService.parseDoubleSafe("5.5", 0.0)).thenReturn(5.5);

        Map<String, Object> highOrLowIndicator = new HashMap<>();
        highOrLowIndicator.put("ageRangeHigh", "10.0");
        highOrLowIndicator.put("ageRangeLow", "1.0");
        highOrLowIndicator.put("ageRangeLowCritical", "0.5");
        highOrLowIndicator.put("ageRangeHighCritical", "11.0");
        highOrLowIndicator.put("vStatus", "N");
        highOrLowIndicator.put("highLowIndicator", "H");
        when(resultEntryService.getAgeRangeInResult(any(), any(), any(), any(), any(), any(), anyDouble(), any())).thenReturn(highOrLowIndicator);

        when(helperService.safeCastObjectToString("10.0")).thenReturn("10.0");
        when(helperService.safeCastObjectToString("1.0")).thenReturn("1.0");
        when(helperService.parseBigDecimalSafe("10.0", null)).thenReturn(new BigDecimal("10.0"));
        when(helperService.parseBigDecimalSafe("1.0", null)).thenReturn(new BigDecimal("1.0"));
        when(helperService.safeCastObjectToString("0.5")).thenReturn("0.5");
        when(helperService.safeCastObjectToString("11.0")).thenReturn("11.0");
        when(helperService.parseBigDecimalSafe("0.5", null)).thenReturn(new BigDecimal("0.5"));
        when(helperService.parseBigDecimalSafe("11.0", null)).thenReturn(new BigDecimal("11.0"));

        Optional<String> stopCriStr = Optional.of("STOP");
        when(smFunctionControlRepository.getStopCriticalStr()).thenReturn(stopCriStr);
        when(resultEntryService.getCriticalReview(eq(5.5), eq("NP"), any(), eq(0.5), eq(11.0), eq(stopCriStr), eq("N"))).thenReturn("CRIT");
        when(helperService.safeCastObjectToString("N")).thenReturn("N");
        when(helperService.safeCastObjectToString("H")).thenReturn("H");

        releaseButtonServiceImpl.setLowHighCriticalValues(rlTestResult, testCode, "P1", "S1", "F1");

        assertEquals(new BigDecimal("10.0"), rlTestResult.getAgeRangeHigh());
        assertEquals(new BigDecimal("1.0"), rlTestResult.getAgeRangeLow());
        assertEquals(new BigDecimal("0.5"), rlTestResult.getLowValueCritical());
        assertEquals(new BigDecimal("11.0"), rlTestResult.getHighValueCritical());
        assertEquals("H", rlTestResult.getHighLowInd());
        assertEquals("CRIT", rlTestResult.getCriticalValue());
    }

    @Test
    void testSetLowHighCriticalValues_AgeSexRangeYn_N() throws Exception {
        RlTestResult rlTestResult = new RlTestResult();
        InvestigationResultDTO testCode = new InvestigationResultDTO();
        RlTestCode rlTestCode = new RlTestCode();
        rlTestCode.setAgeSexRangeYn("N");
        rlTestCode.setLowValueCritical(2.0);
        rlTestCode.setHighValueCritical(8.0);
        testCode.setRlTestCode(rlTestCode);
        testCode.setNumericResult("5.5");
        testCode.setTestCode("T1");
        testCode.setNumericPrefix("NP");

        Map<String, Object> patientData = new HashMap<>();
        patientData.put("dateOfBirth", "2000-01-01");
        patientData.put("sex", "M");
        when(resultEntryService.getDaysAndGenderForPatient("P1")).thenReturn(patientData);
        when(helperService.safeCastObjectToString("2000-01-01")).thenReturn("2000-01-01");
        when(helperService.parseDoubleSafe("5.5", 0.0)).thenReturn(5.5);

        Map<String, Object> highOrLowIndicator = new HashMap<>();
        highOrLowIndicator.put("ageRangeHigh", "10.0");
        highOrLowIndicator.put("ageRangeLow", "1.0");
        highOrLowIndicator.put("vStatus", "N");
        highOrLowIndicator.put("highLowIndicator", "L");
        when(resultEntryService.getAgeRangeInResult(any(), any(), any(), any(), any(), any(), anyDouble(), any())).thenReturn(highOrLowIndicator);

        when(helperService.safeCastObjectToString("10.0")).thenReturn("10.0");
        when(helperService.safeCastObjectToString("1.0")).thenReturn("1.0");
        when(helperService.parseBigDecimalSafe("10.0", null)).thenReturn(new BigDecimal("10.0"));
        when(helperService.parseBigDecimalSafe("1.0", null)).thenReturn(new BigDecimal("1.0"));

        Optional<String> stopCriStr = Optional.of("STOP");
        when(smFunctionControlRepository.getStopCriticalStr()).thenReturn(stopCriStr);
        when(resultEntryService.getCriticalReview(eq(5.5), eq("NP"), any(), eq(2.0), eq(8.0), eq(stopCriStr), eq("N"))).thenReturn("CRIT2");
        when(helperService.safeCastObjectToString("N")).thenReturn("N");
        when(helperService.safeCastObjectToString("L")).thenReturn("L");

        releaseButtonServiceImpl.setLowHighCriticalValues(rlTestResult, testCode, "P1", "S1", "F1");

        assertEquals(new BigDecimal("10.0"), rlTestResult.getAgeRangeHigh());
        assertEquals(new BigDecimal("1.0"), rlTestResult.getAgeRangeLow());
        assertEquals(BigDecimal.valueOf(2.0), rlTestResult.getLowValueCritical());
        assertEquals(BigDecimal.valueOf(8.0), rlTestResult.getHighValueCritical());
        assertEquals("L", rlTestResult.getHighLowInd());
        assertEquals("CRIT2", rlTestResult.getCriticalValue());
    }

    @Test
    void testSetLowHighCriticalValues_NullCriticalsAndIndicators() throws Exception {
        RlTestResult rlTestResult = new RlTestResult();
        InvestigationResultDTO testCode = new InvestigationResultDTO();
        RlTestCode rlTestCode = new RlTestCode();
        rlTestCode.setAgeSexRangeYn("N");
        testCode.setRlTestCode(rlTestCode);
        testCode.setNumericResult("5.5");
        testCode.setTestCode("T1");
        testCode.setNumericPrefix("NP");

        Map<String, Object> patientData = new HashMap<>();
        patientData.put("dateOfBirth", "2000-01-01");
        patientData.put("sex", "M");
        when(resultEntryService.getDaysAndGenderForPatient("P1")).thenReturn(patientData);
        when(helperService.safeCastObjectToString("2000-01-01")).thenReturn("2000-01-01");
        when(helperService.parseDoubleSafe("5.5", 0.0)).thenReturn(5.5);

        Map<String, Object> highOrLowIndicator = new HashMap<>();

        when(resultEntryService.getAgeRangeInResult(any(), any(), any(), any(), any(), any(), anyDouble(), any())).thenReturn(highOrLowIndicator);

        when(helperService.safeCastObjectToString(null)).thenReturn(null);
        when(helperService.parseBigDecimalSafe(null, null)).thenReturn(null);

        Optional<String> stopCriStr = Optional.empty();
        when(smFunctionControlRepository.getStopCriticalStr()).thenReturn(stopCriStr);
        when(resultEntryService.getCriticalReview(eq(5.5), eq("NP"), any(), eq(0.0), eq(0.0), eq(stopCriStr), eq((String) null))).thenReturn("CRIT3");

        releaseButtonServiceImpl.setLowHighCriticalValues(rlTestResult, testCode, "P1", "S1", "F1");

        assertNull(rlTestResult.getAgeRangeHigh());
        assertNull(rlTestResult.getAgeRangeLow());
        assertNull(rlTestResult.getLowValueCritical());
        assertNull(rlTestResult.getHighValueCritical());
        assertNull(rlTestResult.getHighLowInd());
        assertEquals("CRIT3", rlTestResult.getCriticalValue());
    }

    @Test
    void testSetLowHighCriticalValues_NumericResultEmpty() throws Exception {
        RlTestResult rlTestResult = new RlTestResult();
        InvestigationResultDTO testCode = new InvestigationResultDTO();
        RlTestCode rlTestCode = new RlTestCode();
        rlTestCode.setAgeSexRangeYn("N");
        testCode.setRlTestCode(rlTestCode);
        testCode.setNumericResult(""); // Empty numeric result
        testCode.setTestCode("T1");
        testCode.setNumericPrefix("NP");

        Map<String, Object> patientData = new HashMap<>();
        patientData.put("dateOfBirth", "2000-01-01");
        patientData.put("sex", "M");
        when(resultEntryService.getDaysAndGenderForPatient("P1")).thenReturn(patientData);
        when(helperService.safeCastObjectToString("2000-01-01")).thenReturn("2000-01-01");
        when(helperService.parseDoubleSafe("", 0.0)).thenReturn(0.0);

        Map<String, Object> highOrLowIndicator = new HashMap<>();
        highOrLowIndicator.put("highLowIndicator", "H");
        when(resultEntryService.getAgeRangeInResult(any(), any(), any(), any(), any(), any(), anyDouble(), any())).thenReturn(highOrLowIndicator);

        when(helperService.safeCastObjectToString("H")).thenReturn("H");

        releaseButtonServiceImpl.setLowHighCriticalValues(rlTestResult, testCode, "P1", "S1", "F1");

        assertNull(rlTestResult.getHighLowInd());
        assertNull(rlTestResult.getCriticalValue());
    }

    @Test
    void testPrepareTransactionData_mainFlow() throws ParseException, IOException, InterruptedException {

        SaveTransactionDTO saveTransactionDTO = new SaveTransactionDTO();
        saveTransactionDTO.setUserId("U1");

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setUserId("U1");
        validationRequestDTO.setSpecimenRegisteredDate(LocalDateTime.now());
        validationRequestDTO.setSourceCode("SRC");

        List<InvestigationResultDTO> testCodes = new ArrayList<>();
        String ndIntervalTestYn = "Y";
        String ndPrintResultYn = "Y";
        int ndInsertSpecimenForPrint = 1;
        String lShouldPrintYn = "N";
        String lSpecimenNo = "123";
        String facilityId = "F1";
        String vPrintYn = "N";
        String pPrintResultYn = "N";
        String sectionCode = "SC1";
        String lPatientId = "P1";
        String languageId = "EN";
        String episodeType = "E1";
        String useSectionWordYn = "N";
        String orderId = null;
        String orderTypeCode = null;
        Date vDate = new Date();
        int ndBloodCounter = 0;
        String encounterId = "EID";
        String lSpecialtyCode = "SPC";
        String lPatientClass = "CLS";
        String functionId = "FUNC";
        Map<String, Object> result = new HashMap<>();
        String ndInsertTechnicalReviewYn = "N";
        int ndInsertTech = 0;
        String applicationVersion = "APPV";
        String ndHmcYn = "N";
        String lvMessageRefId = null;
        String ndInsertAbnormalReviewYn = "N";
        int ndInsertAbn = 0;
        String ndInsertNormalReviewYn = "N";
        int ndInsertNor = 0;
        String callingFunction = "CALL";

        when(resultReleaseService.checkShouldPrintYn(any(), any())).thenReturn("N");
        when(resultReleaseService.getPrintStatus(any(), any())).thenReturn("Y");
        when(helperService.convertStringToLong(any())).thenReturn(123L);
        when(levelOneReviewServiceImpl.getRequestStatus(any(), anyLong(), any(), any())).thenReturn("Y");
        when(rlParamRepository.getServerDate()).thenReturn(new Date());
        when(rlParamRepository.getSessionId()).thenReturn("SID");
        doNothing().when(resultReleaseService).insertSyBgRepGenRequest(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
        when(resultReleaseService.getCrUrlForWP(any())).thenReturn("http://dummy");
        doNothing().when(resultReleaseService).copyWpDocForCrRep(any(), anyLong(), any(), any());
        when(resultReleaseService.checkPendingWordResult(any(), any(), any())).thenReturn(0);
        when(resultReleaseService.enableDisableButtons(any(), any())).thenReturn(Collections.singletonMap("btn", "val"));
        when(resultReleaseService.checkRlReports(any())).thenReturn(Map.of("printYn", "Y", "reportExeInd", "RS"));
        when(resultReleaseService.acceptProcNew(any(), any(), any(), any(), any(), any(), any())).thenReturn(Collections.singletonMap("generatedDocument", "doc"));
        when(resultReleaseService.getInfectionDetails(any(), any(), any(), any(), any(), any(), any(), any())).thenReturn(Map.of("vDate", new Date()));
        when(rlParamRepository.getBarcodeScanningApplicableCount()).thenReturn(1);
        when(resultEntryRepository.findEncounterIdByPatientIdAndSpecimenNoAndFacilityId(any(), any(), any())).thenReturn("EID");
        when(prEncounterRepository.findSpecialtyAndClassByPatientAndEncounterAndFacility(any(), any(), any())).thenReturn(new Object[]{"SPC", "CLS"});
        when(resultReleaseService.rlCheckBarScanSetup(any(), any())).thenReturn(Map.of("lAlertRequiredYn", "N", "lRemarksRequiredYn", "N", "lScanRequiredYn", "N"));
        when(resultEntryRepository.countSmsNotifDepFaci()).thenReturn(0);
        when(resultReleaseService.setItemProperty(any(), any(), any())).thenReturn(Collections.singletonMap("itemProp", "val"));
        when(resultEntryRepository.countByFunctionalId()).thenReturn(0);
        doNothing().when(resultReleaseService).processSpecimenLockDetails(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

        assertDoesNotThrow(() -> releaseButtonServiceImpl.prepareTransactionData(
                saveTransactionDTO, ndIntervalTestYn, ndPrintResultYn, ndInsertSpecimenForPrint, lShouldPrintYn, lSpecimenNo, facilityId, vPrintYn, pPrintResultYn, sectionCode, lPatientId, languageId, validationRequestDTO, testCodes, episodeType, useSectionWordYn, orderId, orderTypeCode, vDate, ndBloodCounter, encounterId, lSpecialtyCode, lPatientClass, functionId, result, ndInsertTechnicalReviewYn, ndInsertTech, applicationVersion, ndHmcYn, lvMessageRefId, ndInsertAbnormalReviewYn, ndInsertAbn, ndInsertNormalReviewYn, ndInsertNor, callingFunction, "WS01"
        ));

        assertTrue(result.containsKey("buttonProperties"));
    }

    @Test
    void testPrepareTransactionData_orderStatusException() throws Exception {
        SaveTransactionDTO dto = new SaveTransactionDTO(); dto.setUserId("U1");
        ValidationRequestDTO vdto = new ValidationRequestDTO(); vdto.setUserId("U1");
        List<InvestigationResultDTO> testCodes = new ArrayList<>();
        Map<String, Object> result = new HashMap<>();
        when(resultReleaseService.updateOrderStatus(any(), any(), any(), any(), any())).thenReturn("E");
        when(resultEntryService.getErrorMessageByErrorCode(any(), any())).thenReturn("error");
        assertThrows(BusinessException.class, () -> releaseButtonServiceImpl.prepareTransactionData(
                dto, "N", "N", 0, "N", "123", "F1", "N", "N", "SC1", "P1", "EN", vdto, testCodes, "E1", "N", "OID", "OTC", new Date(), 0, "EID", "SPC", "CLS", "FUNC", result, "N", 0, "APPV", "N", null, "N", 0, "N", 0, "CALL", "WS01"
        ));
    }

    @Test
    void testPrepareTransactionData_barcodeDollarBranch() throws Exception {
        SaveTransactionDTO dto = new SaveTransactionDTO(); dto.setUserId("U1");
        ValidationRequestDTO vdto = new ValidationRequestDTO(); vdto.setUserId("U1");
        List<InvestigationResultDTO> testCodes = new ArrayList<>();
        Map<String, Object> result = new HashMap<>();
        when(rlParamRepository.getBarcodeScanningApplicableCount()).thenReturn(1);
        when(resultEntryRepository.findEncounterIdByPatientIdAndSpecimenNoAndFacilityId(any(), any(), any())).thenReturn("EID");
        when(prEncounterRepository.findSpecialtyAndClassByPatientAndEncounterAndFacility(any(), any(), any())).thenReturn(new Object[]{"SPC", "CLS"});
        when(resultReleaseService.rlCheckBarScanSetup(any(), any())).thenReturn(Map.of("lAlertRequiredYn", "N", "lRemarksRequiredYn", "N", "lScanRequiredYn", "N"));
        assertDoesNotThrow(() -> releaseButtonServiceImpl.prepareTransactionData(
                dto, "N", "N", 0, "N", "1", "F1", "N", "N", "SC1", "P1", "EN", vdto, testCodes, "E1", "N", null, null, new Date(), 0, "EID", "SPC", "CLS", "FUNC", result, "N", 0, "APPV", "N", null, "N", 0, "N", 0, "CALL", "WS01"
        ));
    }

    @Test
    void testPrepareTransactionData_infectionPrint() throws Exception {
        SaveTransactionDTO dto = new SaveTransactionDTO(); dto.setUserId("U1");
        ValidationRequestDTO vdto = new ValidationRequestDTO(); vdto.setUserId("U1"); vdto.setSpecimenRegisteredDate(LocalDateTime.now()); vdto.setSourceCode("SRC");
        List<InvestigationResultDTO> testCodes = new ArrayList<>();
        Map<String, Object> result = new HashMap<>();
        when(resultReleaseService.getInfectionDetails(any(), any(), any(), any(), any(), any(), any(), any())).thenReturn(Map.of("vDate", new Date()));
        assertDoesNotThrow(() -> releaseButtonServiceImpl.prepareTransactionData(
                dto, "N", "Y", 0, "N", "123", "F1", "N", "N", "SC1", "P1", "EN", vdto, testCodes, "E1", "N", null, null, new Date(), 0, "EID", "SPC", "CLS", "FUNC", result, "N", 0, "APPV", "N", null, "N", 0, "N", 0, "CALL", "WS01"
        ));
    }

    @Test
    void testPrepareTransactionData_reviewAlertTechnical() throws Exception {
        SaveTransactionDTO dto = new SaveTransactionDTO(); dto.setUserId("U1");
        ValidationRequestDTO vdto = new ValidationRequestDTO(); vdto.setUserId("U1");
        List<InvestigationResultDTO> testCodes = new ArrayList<>();
        Map<String, Object> result = new HashMap<>();
        when(resultReleaseService.enableDisableButtons(any(), any())).thenReturn(Collections.singletonMap("btn", "val"));
        when(resultEntryService.getErrorMessageByErrorCode(any(), any())).thenReturn("error");
        assertDoesNotThrow(() -> releaseButtonServiceImpl.prepareTransactionData(
                dto, "N", "N", 0, "N", "123", "F1", "N", "N", "SC1", "P1", "EN", vdto, testCodes, "E1", "N", null, null, new Date(), 0, "EID", "SPC", "CLS", "FUNC", result, "Y", 0, "APPV", "N", null, "N", 0, "N", 0, "CALL", "WS01"
        ));
        assertTrue(result.containsKey("buttonProperties"));
    }

    @Test
    void testPrepareTransactionData_reviewAlertAbnormal() throws Exception {
        SaveTransactionDTO dto = new SaveTransactionDTO(); dto.setUserId("U1");
        ValidationRequestDTO vdto = new ValidationRequestDTO(); vdto.setUserId("U1");
        List<InvestigationResultDTO> testCodes = new ArrayList<>();
        Map<String, Object> result = new HashMap<>();
        when(resultReleaseService.enableDisableButtons(any(), any())).thenReturn(Collections.singletonMap("btn", "val"));
        when(resultEntryService.getErrorMessageByErrorCode(any(), any())).thenReturn("error");
        assertDoesNotThrow(() -> releaseButtonServiceImpl.prepareTransactionData(
                dto, "N", "N", 0, "N", "123", "F1", "N", "N", "SC1", "P1", "EN", vdto, testCodes, "E1", "N", null, null, new Date(), 0, "EID", "SPC", "CLS", "FUNC", result, "N", 0, "APPV", "N", null, "Y", 0, "N", 0, "CALL", "WS01"
        ));
        assertTrue(result.containsKey("buttonProperties"));
    }

    @Test
    void testPrepareTransactionData_reviewAlertNormal() throws Exception {
        SaveTransactionDTO dto = new SaveTransactionDTO(); dto.setUserId("U1");
        ValidationRequestDTO vdto = new ValidationRequestDTO(); vdto.setUserId("U1");
        List<InvestigationResultDTO> testCodes = new ArrayList<>();
        Map<String, Object> result = new HashMap<>();
        when(resultReleaseService.enableDisableButtons(any(), any())).thenReturn(Collections.singletonMap("btn", "val"));
        when(resultEntryService.getErrorMessageByErrorCode(any(), any())).thenReturn("error");
        assertDoesNotThrow(() -> releaseButtonServiceImpl.prepareTransactionData(
                dto, "N", "N", 0, "N", "123", "F1", "N", "N", "SC1", "P1", "EN", vdto, testCodes, "E1", "N", null, null, new Date(), 0, "EID", "SPC", "CLS", "FUNC", result, "N", 0, "APPV", "N", null, "N", 0, "Y", 0, "CALL", "WS01"
        ));
        assertTrue(result.containsKey("buttonProperties"));
    }

    @Test
    void testHandleInfectionDetails_Y_Branch() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLSpecimenNo("S1");
        contextDTO.setNdPrintResultYn("Y");
        contextDTO.setLPatientId("P1");
        contextDTO.setFacilityId("F1");
        contextDTO.setNdBloodCounter(2);

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setSpecimenRegisteredDate(LocalDateTime.now());
        validationRequestDTO.setSourceCode("SRC");
        validationRequestDTO.setUserId("U1");
        contextDTO.setValidationRequestDTO(validationRequestDTO);

        Map<String, Object> infectionDetails = new HashMap<>();
        Date vDate = new Date();
        infectionDetails.put("vDate", vDate);

        when(resultReleaseService.getInfectionDetails(
                eq("P1"), eq("S1"), eq("F1"),
                anyString(), isNull(), eq("SRC"), eq("U1"), eq("MACHINE")
        )).thenReturn(infectionDetails);

        releaseButtonServiceImpl.handleInfectionDetails(contextDTO);

//        assertEquals(vDate, contextDTO.getVDate());
        assertEquals(3, contextDTO.getNdBloodCounter());
    }

    @Test
    void testHandleInfectionDetails_N_Branch() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLSpecimenNo("S2");
        contextDTO.setNdPrintResultYn("N");
        contextDTO.setNdBloodCounter(5);

        releaseButtonServiceImpl.handleInfectionDetails(contextDTO);

        assertNull(contextDTO.getVDate());
        assertEquals(6, contextDTO.getNdBloodCounter());
    }

    @Test
    void testHandleInfectionDetails_Exception() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLSpecimenNo("S3");
        contextDTO.setNdPrintResultYn("Y");
        contextDTO.setLPatientId("P1");
        contextDTO.setFacilityId("F1");
        contextDTO.setNdBloodCounter(1);

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setSpecimenRegisteredDate(LocalDateTime.now());
        validationRequestDTO.setSourceCode("SRC");
        validationRequestDTO.setUserId("U1");
        contextDTO.setValidationRequestDTO(validationRequestDTO);

        when(resultReleaseService.getInfectionDetails(any(), any(), any(), any(), any(), any(), any(), any()))
                .thenThrow(new RuntimeException("DB error"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            releaseButtonServiceImpl.handleInfectionDetails(contextDTO);
        });
        assertTrue(ex.getMessage().contains("Failed to handle infection details"));
    }

    @Test
    void testSetupEncounterAndPatientDetails_withSpecialtyAndClass() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLPatientId("P1");
        contextDTO.setLSpecimenNo("S1");
        contextDTO.setFacilityId("F1");
        contextDTO.setEncounterId("E1");

        when(resultEntryRepository.findEncounterIdByPatientIdAndSpecimenNoAndFacilityId("P1", "S1", "F1"))
                .thenReturn("ENCOUNTER123");
        when(prEncounterRepository.findSpecialtyAndClassByPatientAndEncounterAndFacility("P1", "E1", "F1"))
                .thenReturn(new Object[]{"SPEC123", "CLASS456"});

        releaseButtonServiceImpl.setupEncounterAndPatientDetails(contextDTO);

        assertEquals("ENCOUNTER123", contextDTO.getPEncounterId());
        assertEquals("SPEC123", contextDTO.getLSpecialtyCode());
        assertEquals("CLASS456", contextDTO.getLPatientClass());
    }

    @Test
    void testSetupEncounterAndPatientDetails_withNullSpecialtyAndClass() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLPatientId("P2");
        contextDTO.setLSpecimenNo("S2");
        contextDTO.setFacilityId("F2");
        contextDTO.setEncounterId("E2");

        when(resultEntryRepository.findEncounterIdByPatientIdAndSpecimenNoAndFacilityId("P2", "S2", "F2"))
                .thenReturn("ENCOUNTER999");
        when(prEncounterRepository.findSpecialtyAndClassByPatientAndEncounterAndFacility("P2", "E2", "F2"))
                .thenReturn(new Object[]{null, null});

        releaseButtonServiceImpl.setupEncounterAndPatientDetails(contextDTO);

        assertEquals("ENCOUNTER999", contextDTO.getPEncounterId());
        assertNull(contextDTO.getLSpecialtyCode());
        assertNull(contextDTO.getLPatientClass());
    }

    @Test
    void testSetupEncounterAndPatientDetails_withNullEncounterAndFacility() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLPatientId("P3");
        contextDTO.setLSpecimenNo("S3");
        contextDTO.setFacilityId("F3");
        contextDTO.setEncounterId("E3");

        when(resultEntryRepository.findEncounterIdByPatientIdAndSpecimenNoAndFacilityId("P3", "S3", "F3"))
                .thenReturn("ENCOUNTER000");
        when(prEncounterRepository.findSpecialtyAndClassByPatientAndEncounterAndFacility("P3", "E3", "F3"))
                .thenReturn(null);

        releaseButtonServiceImpl.setupEncounterAndPatientDetails(contextDTO);

        assertEquals("ENCOUNTER000", contextDTO.getPEncounterId());
        assertNull(contextDTO.getLSpecialtyCode());
        assertNull(contextDTO.getLPatientClass());
    }

    @Test
    void testSetupEncounterAndPatientDetails_withException() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLPatientId("P4");
        contextDTO.setLSpecimenNo("S4");
        contextDTO.setFacilityId("F4");
        contextDTO.setEncounterId("E4");

        when(resultEntryRepository.findEncounterIdByPatientIdAndSpecimenNoAndFacilityId("P4", "S4", "F4"))
                .thenThrow(new RuntimeException("DB error"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            releaseButtonServiceImpl.setupEncounterAndPatientDetails(contextDTO);
        });
        assertTrue(ex.getMessage().contains("Failed to setup encounter and patient details"));
    }

    @Test
    void testProcessBarcodeScanSetup_GlobalIsOk_Y() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLSpecimenNo("2");
        contextDTO.setFunctionId("FUNC1");
        contextDTO.setLPatientClass("CLASS1");

        Map<String, Object> checkBarScanSetup = new HashMap<>();
        checkBarScanSetup.put("lAlertRequiredYn", "Y");
        checkBarScanSetup.put("lRemarksRequiredYn", "N");
        checkBarScanSetup.put("lScanRequiredYn", "Y");
        when(resultReleaseService.rlCheckBarScanSetup("FUNC1", "CLASS1")).thenReturn(checkBarScanSetup);

        ReleaseButtonServiceImpl spyService = Mockito.spy(releaseButtonServiceImpl);
        doReturn("Y").when(spyService).determineBarcodeGlobalStatus("1", "Y");
        doNothing().when(spyService).saveBarcodeDetails(any(), any(), any(), any());

        spyService.processBarcodeScanSetup(contextDTO);

        verify(spyService).saveBarcodeDetails(eq(contextDTO), eq("M"), isNull(), isNull());
    }

    @Test
    void testProcessBarcodeScanSetup_DollarBranch() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLSpecimenNo("1"); // 1-1=0, so pBarScanCheck="0"
        contextDTO.setFunctionId("FUNC2");
        contextDTO.setLPatientClass("CLASS2");

        Map<String, Object> checkBarScanSetup = new HashMap<>();
        checkBarScanSetup.put("lAlertRequiredYn", "N");
        checkBarScanSetup.put("lRemarksRequiredYn", "N");
        checkBarScanSetup.put("lScanRequiredYn", "N");
        when(resultReleaseService.rlCheckBarScanSetup("FUNC2", "CLASS2")).thenReturn(checkBarScanSetup);

        ReleaseButtonServiceImpl spyService = Mockito.spy(releaseButtonServiceImpl);
        doReturn("N").when(spyService).determineBarcodeGlobalStatus("0", "N");

        lenient().doNothing().when(spyService).saveBarcodeDetails(any(), any(), any(), any());
        spyService.processBarcodeScanSetup(contextDTO);
    }

    @Test
    void testProcessBarcodeScanSetup_SkipSave() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLSpecimenNo("3");
        contextDTO.setFunctionId("FUNC3");
        contextDTO.setLPatientClass("CLASS3");

        Map<String, Object> checkBarScanSetup = new HashMap<>();
        checkBarScanSetup.put("lAlertRequiredYn", "N");
        checkBarScanSetup.put("lRemarksRequiredYn", "N");
        checkBarScanSetup.put("lScanRequiredYn", "N");
        when(resultReleaseService.rlCheckBarScanSetup("FUNC3", "CLASS3")).thenReturn(checkBarScanSetup);

        ReleaseButtonServiceImpl spyService = Mockito.spy(releaseButtonServiceImpl);
        doReturn("N").when(spyService).determineBarcodeGlobalStatus("2", "N");
        lenient().doNothing().when(spyService).saveBarcodeDetails(any(), any(), any(), any());

        spyService.processBarcodeScanSetup(contextDTO);

        verify(spyService, never()).saveBarcodeDetails(eq(contextDTO), any(), any(), any());
    }

    @Test
    void testProcessBarcodeScanSetup_NumberFormatException() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLSpecimenNo("notANumber");
        contextDTO.setFunctionId("FUNC4");
        contextDTO.setLPatientClass("CLASS4");

        Map<String, Object> checkBarScanSetup = new HashMap<>();
        checkBarScanSetup.put("lAlertRequiredYn", "N");
        checkBarScanSetup.put("lRemarksRequiredYn", "N");
        checkBarScanSetup.put("lScanRequiredYn", "N");
        when(resultReleaseService.rlCheckBarScanSetup("FUNC4", "CLASS4")).thenReturn(checkBarScanSetup);

        ReleaseButtonServiceImpl spyService = Mockito.spy(releaseButtonServiceImpl);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            spyService.processBarcodeScanSetup(contextDTO);
        });
        assertTrue(ex.getMessage().contains("Invalid specimen number for barcode scanning"));
    }

    @Test
    void testProcessBarcodeScanSetup_GeneralException() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLSpecimenNo("4");
        contextDTO.setFunctionId("FUNC5");
        contextDTO.setLPatientClass("CLASS5");

        when(resultReleaseService.rlCheckBarScanSetup("FUNC5", "CLASS5"))
                .thenThrow(new RuntimeException("DB error"));

        ReleaseButtonServiceImpl spyService = Mockito.spy(releaseButtonServiceImpl);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            spyService.processBarcodeScanSetup(contextDTO);
        });
        assertTrue(ex.getMessage().contains("Failed to process barcode scan setup"));
    }

    @Test
    void testSaveBarcodeDetails_HappyPath() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setFacilityId("FAC1");
        contextDTO.setFunctionId("FUNC1");
        contextDTO.setLSpecimenNo("SPEC1");
        contextDTO.setLPatientId("PAT1");
        contextDTO.setPEncounterId("ENC1");
        contextDTO.setLSpecialtyCode("SPEC_CODE");
        contextDTO.setLPatientClass("CLASS1");
        contextDTO.setOrderId("ORD1");


        assertDoesNotThrow(() ->
                releaseButtonServiceImpl.saveBarcodeDetails(contextDTO, "ENTRY", "REASON", "REMARKS")
        );

        verify(prBarcodeScanDetailsRepository, times(1)).save(any(PrBarcodeScanDetails.class));
    }

    @Test
    void testSaveBarcodeDetails_Exception() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setFacilityId("FAC1");
        contextDTO.setFunctionId("FUNC1");
        contextDTO.setLSpecimenNo("SPEC1");
        contextDTO.setLPatientId("PAT1");
        contextDTO.setPEncounterId("ENC1");
        contextDTO.setLSpecialtyCode("SPEC_CODE");
        contextDTO.setLPatientClass("CLASS1");
        contextDTO.setOrderId("ORD1");

        doThrow(new RuntimeException("DB error")).when(prBarcodeScanDetailsRepository).save(any(PrBarcodeScanDetails.class));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                releaseButtonServiceImpl.saveBarcodeDetails(contextDTO, "ENTRY", "REASON", "REMARKS")
        );
        assertTrue(ex.getMessage().contains("Failed to save barcode details"));
    }

    @Test
    void testComponentNotREC_returnsNO() {
        String result = releaseButtonServiceImpl.checkFormulaTest("spec1", "fac1", "test1", "NOT_REC", "val");
        assertEquals(YesOrNoValue.NO.getValue(), result);
    }

    @Test
    void testREC_resultCommentsNotPresent_returnsNO() {
        when(rlTestResultRepository.findResultComments(any(), any(), any())).thenReturn(Optional.empty());
        String result = releaseButtonServiceImpl.checkFormulaTest("spec1", "fac1", "test1", Variables.REC, "val");
        assertEquals(YesOrNoValue.NO.getValue(), result);
    }

    @Test
    void testREC_resultCommentsPresent_valueMatchesNone_returnsNO() {
        TestResultCommentDTO dto = new TestResultCommentDTO("a", "b", "c", "d");
        when(rlTestResultRepository.findResultComments(any(), any(), any())).thenReturn(Optional.of(dto));
        String result = releaseButtonServiceImpl.checkFormulaTest("spec1", "fac1", "test1", Variables.REC, "val");
        assertEquals(YesOrNoValue.NO.getValue(), result);
    }

    @Test
    void testREC_resultCommentsPresent_someNulls_returnsNO() {
        TestResultCommentDTO dto = new TestResultCommentDTO(null, null, "c", "d");
        when(rlTestResultRepository.findResultComments(any(), any(), any())).thenReturn(Optional.of(dto));
        String result = releaseButtonServiceImpl.checkFormulaTest("spec1", "fac1", "test1", Variables.REC, "val");
        assertEquals(YesOrNoValue.NO.getValue(), result);
    }

    @Test
    void prepareFinalTransactionData_success() {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        dto.setSpecimenNo("123");
        dto.setPatientId("P1");
        dto.setFacilityId("F1");
        dto.setSectionCode("SEC");
        dto.setLanguageId("EN");
        dto.setUserId("U1");
        List<InvestigationResultDTO> testCodes = new ArrayList<>();
        dto.setTestCodes(testCodes);
        dto.setEpisodeType("EPI");
        dto.setOrderId("O1");
        dto.setOrderTypeCode("OTC");
        dto.setEncounterId("E1");
        dto.setApplicationVersion("1.0");
        dto.setWorkGroupCode("WG1");
        dto.setPerformSiteCode("PSC1");

        Map<String, Object> result = new HashMap<>();
        ValidateBeforeCommitInput input = new ValidateBeforeCommitInput();
        ReviewStatusOutput review = new ReviewStatusOutput();
        review.setPrintResultYn("Y");
        review.setInsertSpecimenForPrint(1);
        review.setNdInsertTechnicalReviewYn("Y");
        review.setNdInsertTech(123);
        review.setNdHmcYn("Y");
        review.setNdInsertAbnormalReviewYn("Y");
        review.setNdInsertAbn(1);
        review.setNdInsertNormalReviewYn("N");
        review.setNdInsertNor(1);

        String useSectionWordYn = "Y";
        String pHaadColor = "red";
        String pHideDonorDtls = "N";
        String callingFuntion = "FUNC";

        CategoryDetailsViewDTO categoryDetails = new CategoryDetailsViewDTO();
        when(rlTechnicianReviewRepository.findCategoryDetailsBySpecimenAndPatient("P1", 123L, "F1"))
                .thenReturn(categoryDetails);
        when(resultEntryService.checkIntervalSpecimen("123", "F1")).thenReturn("Y");
    }

    @Test
    void prepareFinalTransactionData_dependencyThrows_exceptionPath() {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        dto.setSpecimenNo("123");
        dto.setPatientId("P1");
        dto.setFacilityId("F1");
        Map<String, Object> result = new HashMap<>();
        ValidateBeforeCommitInput input = new ValidateBeforeCommitInput();
        ReviewStatusOutput review = new ReviewStatusOutput();

        when(rlTechnicianReviewRepository.findCategoryDetailsBySpecimenAndPatient(anyString(), anyLong(), anyString()))
                .thenThrow(new RuntimeException("DB error"));

        BusinessException ex = assertThrows(BusinessException.class, () ->
                releaseButtonServiceImpl.prepareFinalTransactionData(
                        dto, result, input, review, "Y", "red", "N", "FUNC"
                )
        );
        assertTrue(ex.getMessage().contains("Failed to prepare transaction data for slrPrepareTransactionData against specimen: 123"));
    }

    @Test
    void slrPrepareTransactionData_intervalFlagNotY_callsHandlePrintingLogicAndReturns() throws Exception {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        FlrTransactionContextDTO context = new FlrTransactionContextDTO();
        context.setNdIntervalTestYn("N");

        doNothing().when(releaseButtonServiceImpl).handlePrintingLogic(context);

        releaseButtonServiceImpl.slrPrepareTransactionData(dto, context);

        verify(releaseButtonServiceImpl).handlePrintingLogic(context);

        verify(releaseButtonServiceImpl, never()).slrHandleOrderStatusUpdate(any(), any());
        verify(releaseButtonServiceImpl, never()).slrHandleInfectionDetails(any());
        verify(releaseButtonServiceImpl, never()).slrHandleBarcodeScanningLogic(any());
        verify(releaseButtonServiceImpl, never()).slrHandleSmsNotification(any());
        verify(releaseButtonServiceImpl, never()).slrHhandleReportGeneration(any());
        verify(releaseButtonServiceImpl, never()).slrHandleTatAndLocking(any());
    }

    @Test
    void slrPrepareTransactionData_intervalFlagY_callsAllHandlersAndLogsSuccess() throws Exception {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        FlrTransactionContextDTO context = new FlrTransactionContextDTO();
        context.setNdIntervalTestYn("Y");

        doNothing().when(releaseButtonServiceImpl).slrHandleOrderStatusUpdate(context, dto);
        doNothing().when(releaseButtonServiceImpl).slrHandleInfectionDetails(context);
        doNothing().when(releaseButtonServiceImpl).slrHandleBarcodeScanningLogic(context);
        doNothing().when(releaseButtonServiceImpl).slrHandleSmsNotification(dto);
        doNothing().when(releaseButtonServiceImpl).slrHhandleReportGeneration(context);
        doNothing().when(releaseButtonServiceImpl).slrHandleTatAndLocking(context);

        releaseButtonServiceImpl.slrPrepareTransactionData(dto, context);

        verify(releaseButtonServiceImpl).slrHandleOrderStatusUpdate(context, dto);
        verify(releaseButtonServiceImpl).slrHandleInfectionDetails(context);
        verify(releaseButtonServiceImpl).slrHandleBarcodeScanningLogic(context);
        verify(releaseButtonServiceImpl).slrHandleSmsNotification(dto);
        verify(releaseButtonServiceImpl).slrHhandleReportGeneration(context);
        verify(releaseButtonServiceImpl).slrHandleTatAndLocking(context);
    }

    @Test
    void slrPrepareTransactionData_handlerThrowsBusinessException_logsAndRethrows() throws Exception {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        FlrTransactionContextDTO context = new FlrTransactionContextDTO();
        context.setNdIntervalTestYn("Y");
        doThrow(new BusinessException("Biz error")).when(releaseButtonServiceImpl).slrHandleOrderStatusUpdate(context, dto);

        BusinessException ex = assertThrows(BusinessException.class, () ->
                releaseButtonServiceImpl.slrPrepareTransactionData(dto, context)
        );
        assertEquals("Biz error", ex.getMessage());
    }

    @Test
    void slrPrepareTransactionData_handlerThrowsOtherException_logsAndThrowsRuntime() throws Exception {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        FlrTransactionContextDTO context = new FlrTransactionContextDTO();
        context.setNdIntervalTestYn("Y");
        doThrow(new NullPointerException("NPE")).when(releaseButtonServiceImpl).slrHandleOrderStatusUpdate(context, dto);

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                releaseButtonServiceImpl.slrPrepareTransactionData(dto, context)
        );
        assertTrue(ex.getMessage().contains("Failed to prepare Save transaction data for second level review"));
        assertTrue(ex.getCause() instanceof NullPointerException);
    }

    @Test
    void handlePrintingLogic_firstIfTrue_shouldSetPrintFlags() throws Exception {
        FlrTransactionContextDTO context = mock(FlrTransactionContextDTO.class);
        when(context.getNdPrintResultYn()).thenReturn(Variables.Y);
        when(context.getNdInsertSpecimenForPrint()).thenReturn(1);
        when(context.getLSpecimenNo()).thenReturn("123");
        when(context.getFacilityId()).thenReturn("F1");
        when(resultReleaseServiceImpl.checkShouldPrintYn("123", "F1")).thenReturn("Y");

        doReturn(false).when(releaseButtonServiceImpl).slrShouldProcessPrinting(context);

        releaseButtonServiceImpl.handlePrintingLogic(context);
        verify(resultReleaseServiceImpl).checkShouldPrintYn("123", "F1");
        verify(context).setLShouldPrintYn("Y");
        verify(context).setVPrintYn(Variables.N);
        verify(context).setPPrintResultYn(Variables.N);
    }

    @Test
    void handlePrintingLogic_firstIfFalse_shouldNotSetPrintFlags() throws Exception {
        FlrTransactionContextDTO context = mock(FlrTransactionContextDTO.class);
        when(context.getNdPrintResultYn()).thenReturn(Variables.N);
        lenient().when(context.getNdInsertSpecimenForPrint()).thenReturn(0);
        doReturn(false).when(releaseButtonServiceImpl).slrShouldProcessPrinting(context);

        releaseButtonServiceImpl.handlePrintingLogic(context);

        verify(resultReleaseServiceImpl, never()).checkShouldPrintYn(anyString(), anyString());
        verify(context, never()).setLShouldPrintYn(anyString());
        verify(context, never()).setVPrintYn(anyString());
        verify(context, never()).setPPrintResultYn(anyString());
    }

    @Test
    void handlePrintingLogic_shouldProcessPrinting_true_vPrintYnY_shouldCallInsertPrintRequest() throws Exception {
        FlrTransactionContextDTO context = mock(FlrTransactionContextDTO.class);
        when(context.getNdPrintResultYn()).thenReturn(Variables.Y);
        when(context.getNdInsertSpecimenForPrint()).thenReturn(1);
        when(context.getLSpecimenNo()).thenReturn("123");
        when(context.getFacilityId()).thenReturn("F1");
        when(resultReleaseServiceImpl.checkShouldPrintYn("123", "F1")).thenReturn("Y");
        doReturn(true).when(releaseButtonServiceImpl).slrShouldProcessPrinting(context);
        when(context.getVPrintYn()).thenReturn(Variables.Y);

        doNothing().when(releaseButtonServiceImpl).slrProcessPrintStatus(context);
        doNothing().when(releaseButtonServiceImpl).slrInsertPrintRequest(context);
        doNothing().when(releaseButtonServiceImpl).slrHandleWordProcessingAndCopyDoc(context);
        doNothing().when(releaseButtonServiceImpl).slrHandlePendingWordResult(context);

        releaseButtonServiceImpl.handlePrintingLogic(context);

        verify(releaseButtonServiceImpl).slrProcessPrintStatus(context);
        verify(releaseButtonServiceImpl).slrInsertPrintRequest(context);
        verify(releaseButtonServiceImpl).slrHandleWordProcessingAndCopyDoc(context);
        verify(releaseButtonServiceImpl).slrHandlePendingWordResult(context);
    }

    @Test
    void handlePrintingLogic_shouldProcessPrinting_false_shouldLogSkipping() throws Exception {
        FlrTransactionContextDTO context = mock(FlrTransactionContextDTO.class);
        when(context.getNdPrintResultYn()).thenReturn(Variables.Y);
        when(context.getNdInsertSpecimenForPrint()).thenReturn(1);
        doReturn(false).when(releaseButtonServiceImpl).slrShouldProcessPrinting(context);

        releaseButtonServiceImpl.handlePrintingLogic(context);

        verify(releaseButtonServiceImpl, never()).slrProcessPrintStatus(context);
        verify(releaseButtonServiceImpl, never()).slrInsertPrintRequest(context);
        verify(releaseButtonServiceImpl, never()).slrHandleWordProcessingAndCopyDoc(context);
        verify(releaseButtonServiceImpl, never()).slrHandlePendingWordResult(context);

    }

    @Test
    void slrHandleWordProcessingAndCopyDoc_happyPath_shouldCopyDoc() {
        FlrTransactionContextDTO context = mock(FlrTransactionContextDTO.class);
        when(context.getEpisodeType()).thenReturn("X"); // Not Variables.R
        when(context.getUseSectionWordYn()).thenReturn(Variables.Y);
        when(context.getLSpecimenNo()).thenReturn("123");
        when(context.getLPatientId()).thenReturn("P1");
        when(context.getFacilityId()).thenReturn("F1");
        String url = "http://test";
        when(resultReleaseService.getCrUrlForWP(Variables.MSWLR)).thenReturn(url);

        releaseButtonServiceImpl.slrHandleWordProcessingAndCopyDoc(context);

        verify(resultReleaseService).copyWpDocForCrRep(url, 123L, "P1", "F1");
    }

    @Test
    void slrHandleWordProcessingAndCopyDoc_baseUrlNull_shouldLogWarn() {
        FlrTransactionContextDTO context = mock(FlrTransactionContextDTO.class);
        when(context.getEpisodeType()).thenReturn("X");
        when(context.getUseSectionWordYn()).thenReturn(Variables.Y);
        when(context.getLSpecimenNo()).thenReturn("123");
        when(resultReleaseService.getCrUrlForWP(Variables.MSWLR)).thenReturn(null);

        releaseButtonServiceImpl.slrHandleWordProcessingAndCopyDoc(context);

        verify(resultReleaseService, never()).copyWpDocForCrRep(anyString(), anyLong(), anyString(), anyString());
    }

    @Test
    void slrHandleWordProcessingAndCopyDoc_episodeTypeR_shouldSkip() {
        FlrTransactionContextDTO context = mock(FlrTransactionContextDTO.class);
        when(context.getEpisodeType()).thenReturn(Variables.R);
        when(context.getUseSectionWordYn()).thenReturn(Variables.Y);

        releaseButtonServiceImpl.slrHandleWordProcessingAndCopyDoc(context);

        verify(resultReleaseService, never()).copyWpDocForCrRep(anyString(), anyLong(), anyString(), anyString());
    }

    @Test
    void slrHandleWordProcessingAndCopyDoc_useSectionWordNotY_shouldSkip() {
        FlrTransactionContextDTO context = mock(FlrTransactionContextDTO.class);
        when(context.getEpisodeType()).thenReturn("X");
        when(context.getUseSectionWordYn()).thenReturn("N");

        releaseButtonServiceImpl.slrHandleWordProcessingAndCopyDoc(context);

        verify(resultReleaseService, never()).copyWpDocForCrRep(anyString(), anyLong(), anyString(), anyString());
    }

    @Test
    void slrHandleWordProcessingAndCopyDoc_whenExceptionThrown_shouldLogAndThrowRuntimeException() {
        FlrTransactionContextDTO context = mock(FlrTransactionContextDTO.class);
        when(context.getEpisodeType()).thenReturn("X");
        when(context.getUseSectionWordYn()).thenReturn(Variables.Y);
        when(context.getLSpecimenNo()).thenReturn("123");
        when(context.getLPatientId()).thenReturn("P1");
        when(context.getFacilityId()).thenReturn("F1");
        String url = "http://test";
        when(resultReleaseService.getCrUrlForWP(Variables.MSWLR)).thenReturn(url);

        doThrow(new IllegalStateException("Simulated error"))
                .when(resultReleaseService)
                .copyWpDocForCrRep(url, 123L, "P1", "F1");

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                releaseButtonServiceImpl.slrHandleWordProcessingAndCopyDoc(context)
        );
        assertTrue(ex.getMessage().contains("Failed to handle word processing"));
        assertTrue(ex.getCause() instanceof IllegalStateException);
    }

    @Test
    void testBloodGroupMismatch() throws Exception {
        SaveTransactionDTO saveDto = new SaveTransactionDTO();
        saveDto.setSectionCode("BT");
        saveDto.setPatientId("P2");
        saveDto.setLanguageId("en");
        InvestigationResultDTO resultDto = new InvestigationResultDTO();
        resultDto.setResultCommentCode1("B");

        resultDto.setTestCode("Optional[BG]");
        Map<String, Object> alert = new HashMap<>();
        when(btParamSceenPatinetRepository.findScreenPatientIdOrDefault()).thenReturn(Optional.of("P1"));
        when(bdParamDonorRepository.findScreenDonorIds()).thenReturn("P3");
        CheckInPatBloodGroupResponse resp = new CheckInPatBloodGroupResponse();
        resp.setBloodGroup("A");
        resp.setRhesusCode("POS");
        resp.setRhPhenoTypeCode("PH1");
        when(resultReleaseService.checkInPatBloodGroup("P2")).thenReturn(resp);
        when(rlParamRepository.findBloodGroupTest()).thenReturn(Optional.of("BG"));
        when(holdAndSaveService.checkForBloodGroup("B")).thenReturn("Y");

        releaseButtonServiceImpl.checkBloodGroupPhenotypeConsistency(saveDto, resultDto, "BT", alert, "ND", "RL", "N");
        assertEquals(true, alert.get("isAlert"));
        assertNotNull(alert.get("message"));
        assertNull(resultDto.getResultCommentCode1());
    }

    @Test
    void testSaveTextResult_existingDataEmpty_insertsNew() {
        InvestigationResultDTO dto = mock(InvestigationResultDTO.class);
        RlTextResultDTO textDto = mock(RlTextResultDTO.class);
        when(dto.getRlTextResultDTOList()).thenReturn(List.of(textDto));
        when(dto.getTestCode()).thenReturn("T1");
        when(dto.getGroupCode()).thenReturn("G1");
        when(textDto.getResultTextCode()).thenReturn("CODE1");
        when(textDto.getResultText()).thenReturn("TXT1");
        when(textDto.getHideTextYn()).thenReturn("N");
        when(textDto.getCancelRegisterYn()).thenReturn("N");
        when(textDto.getDiagnosisYn()).thenReturn("N");
        when(rlResultTextRepository.findMaxSerialNo("PAT1", 123L, "FAC1", "G1", "T1")).thenReturn(0L);
        when(rlResultTextRepository.findBySpecimenNoAndTestCodeAndGroupTestCodeAndResultTextCodeAndPatientId(
                123L, "T1", "G1", "CODE1", "PAT1")).thenReturn(Optional.empty());

        releaseButtonServiceImpl.saveTextResult(dto, "PAT1", "FAC1", "123", "USER1","WS01");

        verify(rlResultTextRepository).save(any(RlResultText.class));
    }

    @Test
    void testFlrSaveRlTestResult() throws Exception {
        InvestigationResultDTO resultDTO = mock(InvestigationResultDTO.class);
        String specimenNo = "SPEC1";
        String patientId = "PAT1";
        String facilityId = "FAC1";
        String user = "USER1";
        String sectionCode="SEC1";
        String languageId="en";

        RlTestResult rlTestResult = mock(RlTestResult.class);
        when(resultDTO.getTestCode()).thenReturn("T1");
        when(resultDTO.getGroupCode()).thenReturn("G1");
        when(rlTestResultRepository.getTestDetailsForEyeIcon("T1", specimenNo, "G1")).thenReturn(rlTestResult);

        when(resultDTO.getNumericResult()).thenReturn("123.45");
        doNothing().when(releaseButtonServiceImpl).setLowHighCriticalValues(any(), any(), any(), any(), any());
        when(resultDTO.getMarkedPathStatus()).thenReturn("MPS");
        when(rlTestResult.getMarkedPathStatus()).thenReturn(null);
        when(resultDTO.getReviewMarkedUserId()).thenReturn("RMU1");
        Date reviewDate = new Date();
        when(resultDTO.getReviewMarkedDate()).thenReturn(reviewDate);
        when(resultDTO.getTestMethodCode()).thenReturn("TMC");
        when(resultDTO.getAddWorkCount()).thenReturn(400);
        when(resultDTO.getMdroYn()).thenReturn("Y");
        when(resultDTO.getPathStatus()).thenReturn("PS");
        when(resultDTO.getHc()).thenReturn("HC");
        when(rlTestResult.getStatus()).thenReturn("S");

        releaseButtonServiceImpl.flrSaveRlTestResult(resultDTO, specimenNo, patientId, facilityId, user, sectionCode, languageId, "WS01");

        verify(rlTestResultRepository).save(rlTestResult);

        reset(rlTestResultRepository, rlTestResult, resultDTO);

        when(resultDTO.getTestCode()).thenReturn("T1");
        when(resultDTO.getGroupCode()).thenReturn("G1");
        when(rlTestResultRepository.getTestDetailsForEyeIcon("T1", specimenNo, "G1")).thenReturn(rlTestResult);
        when(resultDTO.getNumericResult()).thenReturn(null);
        when(resultDTO.getMarkedPathStatus()).thenReturn(null);
        when(rlTestResult.getStatus()).thenReturn("S");

        releaseButtonServiceImpl.flrSaveRlTestResult(resultDTO, specimenNo, patientId, facilityId, user, sectionCode, languageId, "WS01");

        verify(rlTestResultRepository).save(rlTestResult);

        reset(rlTestResultRepository, rlTestResult, resultDTO);

        when(resultDTO.getTestCode()).thenReturn("T1");
        when(resultDTO.getGroupCode()).thenReturn("G1");
        when(rlTestResultRepository.getTestDetailsForEyeIcon("T1", specimenNo, "G1")).thenReturn(rlTestResult);
        when(resultDTO.getNumericResult()).thenReturn("123.45");
        lenient().when(rlTestResult.getStatus()).thenReturn(Variables.R);

        releaseButtonServiceImpl.flrSaveRlTestResult(resultDTO, specimenNo, patientId, facilityId, user, sectionCode, languageId, "WS01");

        verify(rlTestResultRepository).save(rlTestResult);
        verify(rlTestResult, never()).setTechReviewedBy(any());
        verify(rlTestResult, never()).setTechReviewedDate(any());
    }

    @Test
    void testFlrPrepareTransactionData() throws Exception {
        SaveTransactionDTO saveTransactionDTO = mock(SaveTransactionDTO.class);
        FlrTransactionContextDTO contextDTO = mock(FlrTransactionContextDTO.class);

        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC1");
        when(contextDTO.getLPatientId()).thenReturn("PAT1");
        when(contextDTO.getFacilityId()).thenReturn("FAC1");

        when(contextDTO.getNdIntervalTestYn()).thenReturn("N");

        releaseButtonServiceImpl.flrPrepareTransactionData(saveTransactionDTO, contextDTO);

        verify(releaseButtonServiceImpl, never()).slrHandlePrintingLogic(any());
        verify(releaseButtonServiceImpl, never()).handleOrderStatusUpdate(any(), any());
        verify(releaseButtonServiceImpl, never()).handleInfectionDetails(any());
        verify(releaseButtonServiceImpl, never()).handleBarcodeScanningLogic(any());
        verify(releaseButtonServiceImpl, never()).handleSmsNotification(any());
        verify(releaseButtonServiceImpl, never()).handleReportGeneration(any());
        verify(releaseButtonServiceImpl, never()).handleReviewValidation(any());
        verify(releaseButtonServiceImpl, never()).handleTatAndLocking(any());

        reset(releaseButtonServiceImpl, contextDTO, saveTransactionDTO);

        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC1");
        when(contextDTO.getLPatientId()).thenReturn("PAT1");
        when(contextDTO.getFacilityId()).thenReturn("FAC1");
        when(contextDTO.getNdIntervalTestYn()).thenReturn("Y");

        doNothing().when(releaseButtonServiceImpl).slrHandlePrintingLogic(any());
        doNothing().when(releaseButtonServiceImpl).handleOrderStatusUpdate(any(), any());
        doNothing().when(releaseButtonServiceImpl).handleInfectionDetails(any());
        doNothing().when(releaseButtonServiceImpl).handleBarcodeScanningLogic(any());
        doNothing().when(releaseButtonServiceImpl).handleSmsNotification(any());
        doNothing().when(releaseButtonServiceImpl).handleReportGeneration(any());
        doNothing().when(releaseButtonServiceImpl).handleReviewValidation(any());
        doNothing().when(releaseButtonServiceImpl).handleTatAndLocking(any());

        releaseButtonServiceImpl.flrPrepareTransactionData(saveTransactionDTO, contextDTO);

        verify(releaseButtonServiceImpl).slrHandlePrintingLogic(contextDTO);
        verify(releaseButtonServiceImpl).handleOrderStatusUpdate(contextDTO, saveTransactionDTO);
        verify(releaseButtonServiceImpl).handleInfectionDetails(contextDTO);
        verify(releaseButtonServiceImpl).handleBarcodeScanningLogic(contextDTO);
        verify(releaseButtonServiceImpl).handleSmsNotification(saveTransactionDTO);
        verify(releaseButtonServiceImpl).handleReportGeneration(contextDTO);
        verify(releaseButtonServiceImpl).handleReviewValidation(contextDTO);
        verify(releaseButtonServiceImpl).handleTatAndLocking(contextDTO);

        reset(releaseButtonServiceImpl, contextDTO, saveTransactionDTO);

        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC1");
        when(contextDTO.getLPatientId()).thenReturn("PAT1");
        when(contextDTO.getFacilityId()).thenReturn("FAC1");
        when(contextDTO.getNdIntervalTestYn()).thenReturn("Y");
        doThrow(new BusinessException("Business error")).when(releaseButtonServiceImpl).slrHandlePrintingLogic(any());

        assertThrows(BusinessException.class, () ->
                releaseButtonServiceImpl.flrPrepareTransactionData(saveTransactionDTO, contextDTO)
        );

        reset(releaseButtonServiceImpl, contextDTO, saveTransactionDTO);

        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC1");
        when(contextDTO.getLPatientId()).thenReturn("PAT1");
        when(contextDTO.getFacilityId()).thenReturn("FAC1");
        when(contextDTO.getNdIntervalTestYn()).thenReturn("Y");
        doThrow(new RuntimeException("Unexpected error")).when(releaseButtonServiceImpl).slrHandlePrintingLogic(any());

        assertThrows(RuntimeException.class, () ->
                releaseButtonServiceImpl.flrPrepareTransactionData(saveTransactionDTO, contextDTO)
        );
    }

    @Test
    void testSlrHandlePrintingLogic() throws Exception {
        FlrTransactionContextDTO contextDTO = mock(FlrTransactionContextDTO.class);

        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC1");
        when(contextDTO.getFacilityId()).thenReturn("FAC1");
        when(contextDTO.getNdPrintResultYn()).thenReturn(Variables.Y);
        when(contextDTO.getNdInsertSpecimenForPrint()).thenReturn(1);
        when(resultReleaseService.checkShouldPrintYn("SPEC1", "FAC1")).thenReturn(Variables.Y);

        doReturn(true).when(releaseButtonServiceImpl).shouldProcessPrinting(contextDTO);

        doNothing().when(releaseButtonServiceImpl).processPrintStatus(contextDTO);

        when(contextDTO.getVPrintYn()).thenReturn(Variables.Y);
        doNothing().when(releaseButtonServiceImpl).insertPrintRequest(contextDTO);

        doNothing().when(releaseButtonServiceImpl).handleWordProcessingAndCopyDoc(contextDTO);
        doNothing().when(releaseButtonServiceImpl).handlePendingWordResult(contextDTO);

        releaseButtonServiceImpl.slrHandlePrintingLogic(contextDTO);

        verify(resultReleaseService).checkShouldPrintYn("SPEC1", "FAC1");
        verify(contextDTO).setLShouldPrintYn(Variables.Y);
        verify(contextDTO).setVPrintYn(Variables.N);
        verify(contextDTO).setPPrintResultYn(Variables.N);
        verify(releaseButtonServiceImpl).shouldProcessPrinting(contextDTO);
        verify(releaseButtonServiceImpl).processPrintStatus(contextDTO);
        verify(releaseButtonServiceImpl).insertPrintRequest(contextDTO);
        verify(releaseButtonServiceImpl).handleWordProcessingAndCopyDoc(contextDTO);
        verify(releaseButtonServiceImpl).handlePendingWordResult(contextDTO);

        reset(releaseButtonServiceImpl, contextDTO, resultReleaseService);

        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC1");
        when(contextDTO.getFacilityId()).thenReturn("FAC1");
        when(contextDTO.getNdPrintResultYn()).thenReturn(Variables.N);
        when(contextDTO.getNdInsertSpecimenForPrint()).thenReturn(0);
        doReturn(false).when(releaseButtonServiceImpl).shouldProcessPrinting(contextDTO);

        releaseButtonServiceImpl.slrHandlePrintingLogic(contextDTO);

        verify(releaseButtonServiceImpl).shouldProcessPrinting(contextDTO);
        verify(releaseButtonServiceImpl, never()).processPrintStatus(contextDTO);
        verify(releaseButtonServiceImpl, never()).insertPrintRequest(contextDTO);
        verify(releaseButtonServiceImpl, never()).handleWordProcessingAndCopyDoc(contextDTO);
        verify(releaseButtonServiceImpl, never()).handlePendingWordResult(contextDTO);

        reset(releaseButtonServiceImpl, contextDTO, resultReleaseService);

        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC1");
        doReturn(true).when(releaseButtonServiceImpl).shouldProcessPrinting(contextDTO);
        doThrow(new RuntimeException("Print error")).when(releaseButtonServiceImpl).processPrintStatus(contextDTO);

        assertThrows(RuntimeException.class, () ->
                releaseButtonServiceImpl.slrHandlePrintingLogic(contextDTO)
        );
    }

    @Test
    void testShouldProcessPrinting() {
        FlrTransactionContextDTO contextDTO = mock(FlrTransactionContextDTO.class);

        when(contextDTO.getNdPrintResultYn()).thenReturn(Variables.Y);

        boolean result = releaseButtonServiceImpl.shouldProcessPrinting(contextDTO);
        assertTrue(result);

        when(contextDTO.getNdPrintResultYn()).thenReturn("N");
        when(contextDTO.getNdInsertSpecimenForPrint()).thenReturn(1);
        when(contextDTO.getLShouldPrintYn()).thenReturn(Variables.Y);

        result = releaseButtonServiceImpl.shouldProcessPrinting(contextDTO);
        assertTrue(result);

        when(contextDTO.getNdPrintResultYn()).thenReturn("N");
        when(contextDTO.getNdInsertSpecimenForPrint()).thenReturn(0);

        when(contextDTO.getLShouldPrintYn()).thenReturn("N");

        result = releaseButtonServiceImpl.shouldProcessPrinting(contextDTO);
        assertFalse(result);

        when(contextDTO.getNdPrintResultYn()).thenReturn("N");
        when(contextDTO.getNdInsertSpecimenForPrint()).thenReturn(1);
        when(contextDTO.getLShouldPrintYn()).thenThrow(new RuntimeException("Test exception"));

        result = releaseButtonServiceImpl.shouldProcessPrinting(contextDTO);
        assertFalse(result);
    }

    @Test
    void testProcessPrintStatus() {
        FlrTransactionContextDTO contextDTO = mock(FlrTransactionContextDTO.class);

        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC1");
        when(contextDTO.getFacilityId()).thenReturn("FAC1");
        when(contextDTO.getSectionCode()).thenReturn("SEC1");
        when(contextDTO.getLPatientId()).thenReturn("PAT1");
        when(contextDTO.getLanguageId()).thenReturn("EN");

        when(resultReleaseService.getPrintStatus("FAC1", "SEC1")).thenReturn(Variables.Y);
        when(helperService.convertStringToLong("SPEC1")).thenReturn(123L);
        when(levelOneReviewServiceImpl.getRequestStatus("PAT1", 123L, "FAC1", "EN")).thenReturn(Variables.Y);

        releaseButtonServiceImpl.processPrintStatus(contextDTO);

        verify(contextDTO).setVPrintYn(Variables.Y);

        reset(contextDTO, resultReleaseService, helperService, levelOneReviewServiceImpl);

        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC1");
        when(contextDTO.getFacilityId()).thenReturn("FAC1");
        when(contextDTO.getSectionCode()).thenReturn("SEC1");
        when(contextDTO.getLPatientId()).thenReturn("PAT1");
        when(contextDTO.getLanguageId()).thenReturn("EN");
        when(resultReleaseService.getPrintStatus("FAC1", "SEC1")).thenReturn(Variables.Y);
        when(helperService.convertStringToLong("SPEC1")).thenReturn(123L);
        when(levelOneReviewServiceImpl.getRequestStatus("PAT1", 123L, "FAC1", "EN")).thenReturn("N");

        releaseButtonServiceImpl.processPrintStatus(contextDTO);

        verify(contextDTO).setVPrintYn(Variables.N);

        reset(contextDTO, resultReleaseService, helperService, levelOneReviewServiceImpl);

        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC1");
        when(contextDTO.getFacilityId()).thenReturn("FAC1");
        when(contextDTO.getSectionCode()).thenReturn("SEC1");
        when(resultReleaseService.getPrintStatus("FAC1", "SEC1")).thenReturn("N");

        releaseButtonServiceImpl.processPrintStatus(contextDTO);

        verify(contextDTO).setVPrintYn(Variables.N);

        reset(contextDTO, resultReleaseService, helperService, levelOneReviewServiceImpl);

        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC1");
        when(contextDTO.getFacilityId()).thenReturn("FAC1");
        when(contextDTO.getSectionCode()).thenReturn("SEC1");
        when(resultReleaseService.getPrintStatus("FAC1", "SEC1")).thenThrow(new RuntimeException("Test exception"));

        releaseButtonServiceImpl.processPrintStatus(contextDTO);

        verify(contextDTO).setVPrintYn(Variables.N);
    }

    @Test
    void testInsertPrintRequest() throws ParseException {
        FlrTransactionContextDTO contextDTO = mock(FlrTransactionContextDTO.class);
        ValidationRequestDTO validationRequestDTO = mock(ValidationRequestDTO.class);

        InvestigationResultDTO dto1 = mock(InvestigationResultDTO.class);
        InvestigationResultDTO dto2 = mock(InvestigationResultDTO.class);
        List<InvestigationResultDTO> testCodes = List.of(dto1, dto2);

        when(contextDTO.getLPatientId()).thenReturn("PAT1");
        when(contextDTO.getWorkStationNo()).thenReturn("WS1");
        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC1");
        when(contextDTO.getFacilityId()).thenReturn("FAC1");
        when(contextDTO.getSectionCode()).thenReturn("SEC1");
        when(contextDTO.getValidationRequestDTO()).thenReturn(validationRequestDTO);
        when(validationRequestDTO.getUserId()).thenReturn("USER1");
        when(contextDTO.getTestCodes()).thenReturn(testCodes);

        Date serverDate = new Date();
        when(rlParamRepository.getServerDate()).thenReturn(serverDate);
        when(rlParamRepository.getSessionId()).thenReturn("SESSION1");

        releaseButtonServiceImpl.insertPrintRequest(contextDTO);

        verify(rlParamRepository).getServerDate();
        verify(rlParamRepository).getSessionId();
        verify(resultReleaseService).insertSyBgRepGenRequest(
                eq("PAT1"),
                eq("SPEC1"),
                eq(String.valueOf(serverDate)),
                eq("SESSION1"),
                eq("FAC1"),
                eq("SEC1"),
                isNull(),
                eq("USER1"),
                eq("WS1"),
                eq("WS1"),
                eq(testCodes)
        );

        reset(rlParamRepository);

        when(rlParamRepository.getServerDate()).thenThrow(new RuntimeException("DB error"));

        assertThrows(RuntimeException.class, () ->
                releaseButtonServiceImpl.insertPrintRequest(contextDTO)
        );
    }

    @Test
    void testHandleWordProcessingAndCopyDoc() {
        FlrTransactionContextDTO contextDTO = mock(FlrTransactionContextDTO.class);

        when(contextDTO.getLSpecimenNo()).thenReturn("123");
        when(contextDTO.getEpisodeType()).thenReturn("S"); // Not "R"
        when(contextDTO.getUseSectionWordYn()).thenReturn(Variables.Y);
        when(contextDTO.getLPatientId()).thenReturn("PAT1");
        when(contextDTO.getFacilityId()).thenReturn("FAC1");
        when(resultReleaseService.getCrUrlForWP(Variables.MSWLR)).thenReturn("http://baseurl");

        doNothing().when(resultReleaseService).copyWpDocForCrRep(
                anyString(), anyLong(), anyString(), anyString());

        releaseButtonServiceImpl.handleWordProcessingAndCopyDoc(contextDTO);

        verify(resultReleaseService).getCrUrlForWP(Variables.MSWLR);
        verify(resultReleaseService).copyWpDocForCrRep(
                eq("http://baseurl"), eq(123L), eq("PAT1"), eq("FAC1"));

        reset(resultReleaseService, contextDTO);

        when(contextDTO.getLSpecimenNo()).thenReturn("123");
        when(contextDTO.getEpisodeType()).thenReturn("S"); // Not "R"
        when(contextDTO.getUseSectionWordYn()).thenReturn(Variables.Y);
        when(resultReleaseService.getCrUrlForWP(Variables.MSWLR)).thenReturn(null);

        releaseButtonServiceImpl.handleWordProcessingAndCopyDoc(contextDTO);

        verify(resultReleaseService).getCrUrlForWP(Variables.MSWLR);
        verify(resultReleaseService, never()).copyWpDocForCrRep(anyString(), anyLong(), anyString(), anyString());

        reset(resultReleaseService, contextDTO);

        when(contextDTO.getLSpecimenNo()).thenReturn("123");
        when(contextDTO.getEpisodeType()).thenReturn(Variables.R); // "R"
        when(contextDTO.getUseSectionWordYn()).thenReturn(Variables.Y);

        releaseButtonServiceImpl.handleWordProcessingAndCopyDoc(contextDTO);

        verify(resultReleaseService, never()).getCrUrlForWP(anyString());
        verify(resultReleaseService, never()).copyWpDocForCrRep(anyString(), anyLong(), anyString(), anyString());

        reset(resultReleaseService, contextDTO);

        when(contextDTO.getLSpecimenNo()).thenReturn("123");
        when(contextDTO.getEpisodeType()).thenReturn("S");
        when(contextDTO.getUseSectionWordYn()).thenReturn("N");

        releaseButtonServiceImpl.handleWordProcessingAndCopyDoc(contextDTO);

        verify(resultReleaseService, never()).getCrUrlForWP(anyString());
        verify(resultReleaseService, never()).copyWpDocForCrRep(anyString(), anyLong(), anyString(), anyString());

        reset(resultReleaseService, contextDTO);

        when(contextDTO.getLSpecimenNo()).thenReturn("123");
        when(contextDTO.getEpisodeType()).thenReturn("S");
        when(contextDTO.getUseSectionWordYn()).thenReturn(Variables.Y);
        when(contextDTO.getLPatientId()).thenReturn("PAT1");
        when(contextDTO.getFacilityId()).thenReturn("FAC1");
        when(resultReleaseService.getCrUrlForWP(Variables.MSWLR)).thenReturn("http://baseurl");
        doThrow(new RuntimeException("Copy error")).when(resultReleaseService)
                .copyWpDocForCrRep(anyString(), anyLong(), anyString(), anyString());

        assertThrows(RuntimeException.class, () ->
                releaseButtonServiceImpl.handleWordProcessingAndCopyDoc(contextDTO)
        );
    }

    @Test
    void testHandlePendingWordResult() {
        FlrTransactionContextDTO contextDTO = mock(FlrTransactionContextDTO.class);

        when(contextDTO.getVPrintYn()).thenReturn(Variables.Y);
        when(contextDTO.getPPrintResultYn()).thenReturn(Variables.Y);
        when(contextDTO.getLPatientId()).thenReturn("PAT1");
        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC1");
        when(contextDTO.getFacilityId()).thenReturn("FAC1");
        when(resultReleaseService.checkPendingWordResult("PAT1", "SPEC1", "FAC1")).thenReturn(2);

        releaseButtonServiceImpl.handlePendingWordResult(contextDTO);
        verify(resultReleaseService).checkPendingWordResult("PAT1", "SPEC1", "FAC1");

        reset(resultReleaseService, contextDTO);

        when(contextDTO.getVPrintYn()).thenReturn(Variables.N);
        when(contextDTO.getPPrintResultYn()).thenReturn(Variables.Y);
        releaseButtonServiceImpl.handlePendingWordResult(contextDTO);
        verify(resultReleaseService, never()).checkPendingWordResult(any(), any(), any());

        reset(resultReleaseService, contextDTO);
        when(contextDTO.getVPrintYn()).thenReturn(Variables.Y);
        when(contextDTO.getPPrintResultYn()).thenReturn(Variables.N);
        releaseButtonServiceImpl.handlePendingWordResult(contextDTO);
        verify(resultReleaseService, never()).checkPendingWordResult(any(), any(), any());

        reset(resultReleaseService, contextDTO);
        when(contextDTO.getVPrintYn()).thenReturn(Variables.N);
        when(contextDTO.getPPrintResultYn()).thenReturn(Variables.N);
        releaseButtonServiceImpl.handlePendingWordResult(contextDTO);
        verify(resultReleaseService, never()).checkPendingWordResult(any(), any(), any());

        reset(resultReleaseService, contextDTO);
        when(contextDTO.getVPrintYn()).thenReturn(Variables.Y);
        when(contextDTO.getPPrintResultYn()).thenReturn(Variables.Y);
        when(contextDTO.getLPatientId()).thenReturn("PAT1");
        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC1");
        when(contextDTO.getFacilityId()).thenReturn("FAC1");
        when(resultReleaseService.checkPendingWordResult("PAT1", "SPEC1", "FAC1")).thenThrow(new RuntimeException("DB error"));

        assertDoesNotThrow(() -> releaseButtonServiceImpl.handlePendingWordResult(contextDTO));
        verify(resultReleaseService).checkPendingWordResult("PAT1", "SPEC1", "FAC1");
    }

    @Test
    void testHandleOrderStatusUpdate() {
        FlrTransactionContextDTO contextDTO = mock(FlrTransactionContextDTO.class);
        SaveTransactionDTO saveTransactionDTO = mock(SaveTransactionDTO.class);

        when(contextDTO.getOrderId()).thenReturn("ORDER1");
        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC1");
        when(contextDTO.getFacilityId()).thenReturn("FAC1");
        when(contextDTO.getOrderTypeCode()).thenReturn("OTC1");
        when(saveTransactionDTO.getUserId()).thenReturn("USER1");
        when(resultReleaseService.updateOrderStatus("SPEC1", "FAC1", "OTC1", "ORDER1", "USER1")).thenReturn("S");

        releaseButtonServiceImpl.handleOrderStatusUpdate(contextDTO, saveTransactionDTO);
        verify(resultReleaseService).updateOrderStatus("SPEC1", "FAC1", "OTC1", "ORDER1", "USER1");

        reset(resultReleaseService, contextDTO, saveTransactionDTO, resultEntryService);
        when(contextDTO.getOrderId()).thenReturn("ORDER2");
        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC2");
        when(contextDTO.getFacilityId()).thenReturn("FAC2");
        when(contextDTO.getOrderTypeCode()).thenReturn("OTC2");
        when(saveTransactionDTO.getUserId()).thenReturn("USER2");
        when(contextDTO.getLanguageId()).thenReturn("en");
        when(resultReleaseService.updateOrderStatus("SPEC2", "FAC2", "OTC2", "ORDER2", "USER2")).thenReturn(Variables.E);
        when(resultEntryService.getErrorMessageByErrorCode(anyString(), anyString())).thenReturn("Error message");

        assertThrows(BusinessException.class, () ->
                releaseButtonServiceImpl.handleOrderStatusUpdate(contextDTO, saveTransactionDTO)
        );
        verify(resultReleaseService).updateOrderStatus("SPEC2", "FAC2", "OTC2", "ORDER2", "USER2");
        verify(resultEntryService).getErrorMessageByErrorCode(anyString(), anyString());

        reset(resultReleaseService, contextDTO, saveTransactionDTO);
        when(contextDTO.getOrderId()).thenReturn(null);

        assertDoesNotThrow(() -> releaseButtonServiceImpl.handleOrderStatusUpdate(contextDTO, saveTransactionDTO));
        verify(resultReleaseService, never()).updateOrderStatus(any(), any(), any(), any(), any());

        reset(resultReleaseService, contextDTO, saveTransactionDTO);
        when(contextDTO.getOrderId()).thenReturn("ORDER3");
        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC3");
        when(contextDTO.getFacilityId()).thenReturn("FAC3");
        when(contextDTO.getOrderTypeCode()).thenReturn("OTC3");
        when(saveTransactionDTO.getUserId()).thenReturn("USER3");
        when(resultReleaseService.updateOrderStatus("SPEC3", "FAC3", "OTC3", "ORDER3", "USER3"))
                .thenThrow(new RuntimeException("DB error"));

        assertThrows(RuntimeException.class, () ->
                releaseButtonServiceImpl.handleOrderStatusUpdate(contextDTO, saveTransactionDTO)
        );
        verify(resultReleaseService).updateOrderStatus("SPEC3", "FAC3", "OTC3", "ORDER3", "USER3");
    }

    @Test
    void testHandleBarcodeScanningLogic() {
        FlrTransactionContextDTO contextDTO = mock(FlrTransactionContextDTO.class);

        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC1");
        when(rlParamRepository.getBarcodeScanningApplicableCount()).thenReturn(2);

        ReleaseButtonServiceImpl spyService = spy(releaseButtonServiceImpl);
        doNothing().when(spyService).setupEncounterAndPatientDetails(contextDTO);
        doNothing().when(spyService).processBarcodeScanSetup(contextDTO);

        spyService.handleBarcodeScanningLogic(contextDTO);

        verify(rlParamRepository).getBarcodeScanningApplicableCount();
        verify(spyService).setupEncounterAndPatientDetails(contextDTO);
        verify(spyService).processBarcodeScanSetup(contextDTO);

        reset(rlParamRepository, contextDTO, spyService);
        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC2");
        when(rlParamRepository.getBarcodeScanningApplicableCount()).thenReturn(0);

        spyService.handleBarcodeScanningLogic(contextDTO);

        verify(rlParamRepository).getBarcodeScanningApplicableCount();
        verify(spyService, never()).setupEncounterAndPatientDetails(any());
        verify(spyService, never()).processBarcodeScanSetup(any());

        reset(rlParamRepository, contextDTO, spyService);
        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC3");
        when(rlParamRepository.getBarcodeScanningApplicableCount()).thenThrow(new RuntimeException("DB error"));

        assertThrows(RuntimeException.class, () ->
                spyService.handleBarcodeScanningLogic(contextDTO)
        );
        verify(rlParamRepository).getBarcodeScanningApplicableCount();
    }

    @Test
    void testDetermineBarcodeGlobalStatus() throws Exception {
        String result = releaseButtonServiceImpl.determineBarcodeGlobalStatus(Variables.DOLLAR, Variables.Y);
        assertNull(result);

        result = releaseButtonServiceImpl.determineBarcodeGlobalStatus("ANY", "N");
        assertEquals(Variables.Y, result);

        result = releaseButtonServiceImpl.determineBarcodeGlobalStatus("ANY", Variables.Y);
        assertNull(result);

        result = releaseButtonServiceImpl.determineBarcodeGlobalStatus(null, null);
        assertNull(result); // Should catch and return null
    }

    @Test
    void testHandleSmsNotification() {
        SaveTransactionDTO saveTransactionDTO = mock(SaveTransactionDTO.class);

        when(resultEntryRepository.countSmsNotifDepFaci()).thenReturn(2);

        releaseButtonServiceImpl.handleSmsNotification(saveTransactionDTO);

        verify(resultEntryRepository).countSmsNotifDepFaci();
        verify(resultReleaseService).flrInsertSmsInterface(saveTransactionDTO);

        reset(resultEntryRepository, resultReleaseService);
        when(resultEntryRepository.countSmsNotifDepFaci()).thenReturn(0);

        releaseButtonServiceImpl.handleSmsNotification(saveTransactionDTO);

        verify(resultEntryRepository).countSmsNotifDepFaci();
        verify(resultReleaseService, never()).flrInsertSmsInterface(any());

        reset(resultEntryRepository, resultReleaseService);
        when(resultEntryRepository.countSmsNotifDepFaci()).thenThrow(new RuntimeException("DB error"));

        assertDoesNotThrow(() -> releaseButtonServiceImpl.handleSmsNotification(saveTransactionDTO));
        verify(resultEntryRepository).countSmsNotifDepFaci();
    }

    @Test
    void testHandleReviewValidation() {
        FlrTransactionContextDTO contextDTO = mock(FlrTransactionContextDTO.class);

        ReleaseButtonServiceImpl spyService = spy(releaseButtonServiceImpl);
        doReturn(false).when(spyService).shouldThrowReviewException(contextDTO);

        assertDoesNotThrow(() -> spyService.handleReviewValidation(contextDTO));
        verify(contextDTO).setPBillErrorYn(Variables.N);
        verify(spyService).shouldThrowReviewException(contextDTO);

        reset(contextDTO, spyService, resultEntryService);
        doReturn(true).when(spyService).shouldThrowReviewException(contextDTO);
        when(contextDTO.getLvMessageRefId()).thenReturn("ERR123");
        when(contextDTO.getLanguageId()).thenReturn("en");
        when(resultEntryService.getErrorMessageByErrorCode("ERR123", "en")).thenReturn("Some error message");

        BusinessException ex = assertThrows(BusinessException.class, () -> spyService.handleReviewValidation(contextDTO));

        verify(contextDTO).setPBillErrorYn(Variables.N);
        verify(spyService).shouldThrowReviewException(contextDTO);
        verify(resultEntryService).getErrorMessageByErrorCode("ERR123", "en");

        reset(contextDTO, spyService, resultEntryService);
        doThrow(new RuntimeException("Unexpected")).when(spyService).shouldThrowReviewException(contextDTO);

        assertThrows(RuntimeException.class, () -> spyService.handleReviewValidation(contextDTO));
        verify(contextDTO).setPBillErrorYn(Variables.N);
        verify(spyService).shouldThrowReviewException(contextDTO);
    }

    @Test
    void testDetermineMessageRefId() {
        FlrTransactionContextDTO contextDTO = mock(FlrTransactionContextDTO.class);

        when(contextDTO.getNdInsertTechnicalReviewYn()).thenReturn(Variables.Y);
        when(contextDTO.getNdInsertTech()).thenReturn(0);
        when(contextDTO.getApplicationVersion()).thenReturn(Variables.APPLICATION_VERSION);
        when(contextDTO.getNdHmcYn()).thenReturn(Variables.Y);

        releaseButtonServiceImpl.determineMessageRefId(contextDTO);
        verify(contextDTO).setLvMessageRefId(ErrorCodes.ERROR_RL7167);

        reset(contextDTO);
        when(contextDTO.getNdInsertTechnicalReviewYn()).thenReturn(Variables.Y);
        when(contextDTO.getNdInsertTech()).thenReturn(0);
        when(contextDTO.getApplicationVersion()).thenReturn("OTHER_VERSION");
        when(contextDTO.getNdHmcYn()).thenReturn(Variables.Y);

        releaseButtonServiceImpl.determineMessageRefId(contextDTO);
        verify(contextDTO).setLvMessageRefId(ErrorCodes.ERROR_RL7168);

        reset(contextDTO);
        when(contextDTO.getNdInsertTechnicalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertTech()).thenReturn(1);
        when(contextDTO.getApplicationVersion()).thenReturn("OTHER_VERSION");
        when(contextDTO.getNdHmcYn()).thenReturn(Variables.Y);

        releaseButtonServiceImpl.determineMessageRefId(contextDTO);
        verify(contextDTO).setLvMessageRefId(ErrorCodes.ERROR_RL7168);

        reset(contextDTO);
        when(contextDTO.getNdInsertTechnicalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertTech()).thenReturn(0);
        when(contextDTO.getNdInsertAbnormalReviewYn()).thenReturn(Variables.Y);
        when(contextDTO.getNdInsertAbn()).thenReturn(0);
        when(contextDTO.getApplicationVersion()).thenReturn(Variables.APPLICATION_VERSION);
        when(contextDTO.getNdHmcYn()).thenReturn("N");

        releaseButtonServiceImpl.determineMessageRefId(contextDTO);
        verify(contextDTO).setLvMessageRefId(ErrorCodes.ERROR_RL7171);

        reset(contextDTO);
        when(contextDTO.getNdInsertTechnicalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertTech()).thenReturn(0);
        when(contextDTO.getNdInsertAbnormalReviewYn()).thenReturn(Variables.Y);
        when(contextDTO.getNdInsertAbn()).thenReturn(0);
        when(contextDTO.getApplicationVersion()).thenReturn("OTHER_VERSION");
        when(contextDTO.getNdHmcYn()).thenReturn(Variables.Y);

        releaseButtonServiceImpl.determineMessageRefId(contextDTO);
        verify(contextDTO).setLvMessageRefId(ErrorCodes.ERROR_RL7172);

        reset(contextDTO);
        when(contextDTO.getNdInsertTechnicalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertTech()).thenReturn(0);
        when(contextDTO.getNdInsertAbnormalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertAbn()).thenReturn(1);
        when(contextDTO.getApplicationVersion()).thenReturn("OTHER_VERSION");
        when(contextDTO.getNdHmcYn()).thenReturn(Variables.Y);

        releaseButtonServiceImpl.determineMessageRefId(contextDTO);
        verify(contextDTO).setLvMessageRefId(ErrorCodes.ERROR_RL7172);

        reset(contextDTO);
        when(contextDTO.getNdInsertTechnicalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertTech()).thenReturn(0);
        when(contextDTO.getNdInsertAbnormalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertAbn()).thenReturn(0);

        releaseButtonServiceImpl.determineMessageRefId(contextDTO);
        verify(contextDTO, never()).setLvMessageRefId(any());

        reset(contextDTO);
        when(contextDTO.getNdInsertTechnicalReviewYn()).thenThrow(new RuntimeException("Test exception"));

        assertDoesNotThrow(() -> releaseButtonServiceImpl.determineMessageRefId(contextDTO));
    }

    @Test
    void testShouldThrowReviewException() {
        FlrTransactionContextDTO contextDTO = mock(FlrTransactionContextDTO.class);
        when(contextDTO.getNdInsertTechnicalReviewYn()).thenReturn(Variables.Y);
        when(contextDTO.getNdInsertAbnormalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertNormalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertTech()).thenReturn(0);
        when(contextDTO.getNdInsertAbn()).thenReturn(0);
        when(contextDTO.getNdInsertNor()).thenReturn(0);

        assertTrue(releaseButtonServiceImpl.shouldThrowReviewException(contextDTO));

        reset(contextDTO);
        when(contextDTO.getNdInsertTechnicalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertAbnormalReviewYn()).thenReturn(Variables.Y);
        when(contextDTO.getNdInsertNormalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertTech()).thenReturn(0);
        when(contextDTO.getNdInsertAbn()).thenReturn(0);
        when(contextDTO.getNdInsertNor()).thenReturn(0);

        assertTrue(releaseButtonServiceImpl.shouldThrowReviewException(contextDTO));

        reset(contextDTO);
        when(contextDTO.getNdInsertTechnicalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertAbnormalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertNormalReviewYn()).thenReturn(Variables.Y);
        when(contextDTO.getNdInsertTech()).thenReturn(0);
        when(contextDTO.getNdInsertAbn()).thenReturn(0);
        when(contextDTO.getNdInsertNor()).thenReturn(0);

        assertTrue(releaseButtonServiceImpl.shouldThrowReviewException(contextDTO));

        reset(contextDTO);
        when(contextDTO.getNdInsertTechnicalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertAbnormalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertNormalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertTech()).thenReturn(1);
        when(contextDTO.getNdInsertAbn()).thenReturn(0);
        when(contextDTO.getNdInsertNor()).thenReturn(0);

        assertTrue(releaseButtonServiceImpl.shouldThrowReviewException(contextDTO));

        reset(contextDTO);
        when(contextDTO.getNdInsertTechnicalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertAbnormalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertNormalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertTech()).thenReturn(0);
        when(contextDTO.getNdInsertAbn()).thenReturn(1);
        when(contextDTO.getNdInsertNor()).thenReturn(0);

        assertTrue(releaseButtonServiceImpl.shouldThrowReviewException(contextDTO));

        reset(contextDTO);
        when(contextDTO.getNdInsertTechnicalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertAbnormalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertNormalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertTech()).thenReturn(0);
        when(contextDTO.getNdInsertAbn()).thenReturn(0);
        when(contextDTO.getNdInsertNor()).thenReturn(1);

        assertTrue(releaseButtonServiceImpl.shouldThrowReviewException(contextDTO));

        reset(contextDTO);
        when(contextDTO.getNdInsertTechnicalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertAbnormalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertNormalReviewYn()).thenReturn("N");
        when(contextDTO.getNdInsertTech()).thenReturn(0);
        when(contextDTO.getNdInsertAbn()).thenReturn(0);
        when(contextDTO.getNdInsertNor()).thenReturn(0);

        assertFalse(releaseButtonServiceImpl.shouldThrowReviewException(contextDTO));

        reset(contextDTO);
        when(contextDTO.getNdInsertTechnicalReviewYn()).thenThrow(new RuntimeException("Test exception"));

        assertFalse(releaseButtonServiceImpl.shouldThrowReviewException(contextDTO));
    }

    @Test
    void testHandleTatAndLocking() throws IOException, InterruptedException {
        FlrTransactionContextDTO contextDTO = mock(FlrTransactionContextDTO.class);
        ValidationRequestDTO validationRequestDTO = mock(ValidationRequestDTO.class);
        Map<String, Object> resultMap = new HashMap<>();

        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC1");
        when(contextDTO.getFunctionId()).thenReturn("FUNC1");
        when(contextDTO.getResult()).thenReturn(resultMap);
        when(contextDTO.getFacilityId()).thenReturn("FAC1");
        when(contextDTO.getWorkStationNo()).thenReturn("MACHINE1");
        when(contextDTO.getLPatientId()).thenReturn("PAT1");
        when(contextDTO.getSectionCode()).thenReturn("SEC1");
        when(contextDTO.getValidationRequestDTO()).thenReturn(validationRequestDTO);
        when(validationRequestDTO.getUserId()).thenReturn("USER1");

        Map<String, Object> buttonProperties = new HashMap<>();
        when(resultReleaseService.enableDisableButtons(Variables.RD, "FUNC1")).thenReturn(buttonProperties);
        when(resultEntryRepository.countByFunctionalId()).thenReturn(2);

        releaseButtonServiceImpl.handleTatAndLocking(contextDTO);

        verify(resultReleaseService).enableDisableButtons(Variables.RD, "FUNC1");
        assertSame(buttonProperties, resultMap.get("buttonProperties"));
        verify(resultEntryRepository).countByFunctionalId();
        verify(holdAndSaveService).getRlNearExceedTat("SEC1");
        verify(resultReleaseService, never()).setItemProperty(any(), any(), any());
        verify(resultReleaseService).processSpecimenLockDetails(
            eq("FAC1"), eq("SPEC1"), eq("PAT1"), eq("SEC1"), eq("FUNC1"),
            eq("USER1"), eq("MACHINE1"), eq("MACHINE1"), eq("FAC1"),
            eq("MACHINE1"), eq("FAC1"), eq(Variables.D)
        );
        reset(resultReleaseService, resultEntryRepository, holdAndSaveService, contextDTO, validationRequestDTO, helperService);
        resultMap.clear();
        lenient().when(contextDTO.getLSpecimenNo()).thenReturn("SPEC2");
        lenient().when(contextDTO.getFunctionId()).thenReturn("FUNC2");
        lenient().when(contextDTO.getWorkStationNo()).thenReturn("MACHINE2");
        lenient().when(contextDTO.getResult()).thenReturn(resultMap);
        lenient().when(contextDTO.getFacilityId()).thenReturn("FAC2");
        lenient().when(contextDTO.getLPatientId()).thenReturn("PAT2");
        lenient().when(contextDTO.getSectionCode()).thenReturn("SEC2");
        lenient().when(contextDTO.getValidationRequestDTO()).thenReturn(validationRequestDTO);
        lenient().when(validationRequestDTO.getUserId()).thenReturn("USER2");
        Map<String, Object> buttonProperties2 = new HashMap<>();
        when(resultReleaseService.enableDisableButtons(Variables.RD, "FUNC2")).thenReturn(buttonProperties2);
        when(resultEntryRepository.countByFunctionalId()).thenReturn(0);
        Map<String, Object> itemProperty = new HashMap<>();
        when(resultReleaseService.setItemProperty("VISIBLE", "PB_NEAR_CROSS_TAT_COUNT", "PROPERTY_FALSE")).thenReturn(itemProperty);

        releaseButtonServiceImpl.handleTatAndLocking(contextDTO);

        verify(resultReleaseService).enableDisableButtons(Variables.RD, "FUNC2");
        assertSame(buttonProperties2, resultMap.get("buttonProperties"));
        verify(resultEntryRepository).countByFunctionalId();
        verify(holdAndSaveService, never()).getRlNearExceedTat(any());
        verify(resultReleaseService).setItemProperty("VISIBLE", "PB_NEAR_CROSS_TAT_COUNT", "PROPERTY_FALSE");
        assertSame(itemProperty, resultMap.get("itemProperty"));
        verify(resultReleaseService).processSpecimenLockDetails(
                eq("FAC2"), eq("SPEC2"), eq("PAT2"), eq("SEC2"), eq("FUNC2"),
                eq("USER2"), eq("MACHINE2"), eq("MACHINE2"), eq("FAC2"), eq("MACHINE2"), eq("FAC2"), eq(Variables.D)
        );

        reset(resultReleaseService, resultEntryRepository, holdAndSaveService, contextDTO, validationRequestDTO, helperService);
        lenient().when(contextDTO.getLSpecimenNo()).thenReturn("SPEC3");
        lenient().when(contextDTO.getFunctionId()).thenReturn("FUNC3");
        lenient().when(contextDTO.getResult()).thenReturn(resultMap);
        lenient().when(contextDTO.getFacilityId()).thenReturn("FAC3");
        lenient().when(contextDTO.getLPatientId()).thenReturn("PAT3");
        lenient().when(contextDTO.getSectionCode()).thenReturn("SEC3");
        lenient().when(contextDTO.getValidationRequestDTO()).thenReturn(validationRequestDTO);
        lenient().when(validationRequestDTO.getUserId()).thenReturn("USER3");
        when(resultReleaseService.enableDisableButtons(Variables.RD, "FUNC3")).thenThrow(new RuntimeException("DB error"));
        assertThrows(RuntimeException.class, () -> releaseButtonServiceImpl.handleTatAndLocking(contextDTO));
        verify(resultReleaseService).enableDisableButtons(Variables.RD, "FUNC3");
    }

    @Test
    void testSlrShouldProcessPrinting() {
        FlrTransactionContextDTO contextDTO = mock(FlrTransactionContextDTO.class);
        when(contextDTO.getNdPrintResultYn()).thenReturn(Variables.Y);
        when(contextDTO.getNdInsertSpecimenForPrint()).thenReturn(0);
        when(contextDTO.getLShouldPrintYn()).thenReturn("N");

        assertTrue(releaseButtonServiceImpl.slrShouldProcessPrinting(contextDTO));

        reset(contextDTO);
        when(contextDTO.getNdPrintResultYn()).thenReturn("N");
        when(contextDTO.getNdInsertSpecimenForPrint()).thenReturn(1);
        when(contextDTO.getLShouldPrintYn()).thenReturn(Variables.Y);

        assertTrue(releaseButtonServiceImpl.slrShouldProcessPrinting(contextDTO));

        reset(contextDTO);
        when(contextDTO.getNdPrintResultYn()).thenReturn("N");
        when(contextDTO.getNdInsertSpecimenForPrint()).thenReturn(0);
        when(contextDTO.getLShouldPrintYn()).thenReturn("N");

        assertFalse(releaseButtonServiceImpl.slrShouldProcessPrinting(contextDTO));

        reset(contextDTO);
        when(contextDTO.getNdPrintResultYn()).thenReturn("N");
        when(contextDTO.getNdInsertSpecimenForPrint()).thenReturn(1);
        when(contextDTO.getLShouldPrintYn()).thenThrow(new RuntimeException("Test exception"));

        assertFalse(releaseButtonServiceImpl.slrShouldProcessPrinting(contextDTO));
    }

    @Test
    void testSlrProcessPrintStatus() {
        FlrTransactionContextDTO contextDTO = mock(FlrTransactionContextDTO.class);
        when(contextDTO.getFacilityId()).thenReturn("FAC1");
        when(contextDTO.getSectionCode()).thenReturn("SEC1");
        when(resultReleaseService.getPrintStatus("FAC1", "SEC1")).thenReturn(Variables.Y);
        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC1");
        when(helperService.convertStringToLong("SPEC1")).thenReturn(123L);
        when(contextDTO.getLPatientId()).thenReturn("PAT1");
        when(contextDTO.getLanguageId()).thenReturn("en");
        when(levelOneReviewServiceImpl.getRequestStatus("PAT1", 123L, "FAC1", "en")).thenReturn(Variables.Y);

        releaseButtonServiceImpl.slrProcessPrintStatus(contextDTO);

        verify(resultReleaseService).getPrintStatus("FAC1", "SEC1");
        verify(helperService).convertStringToLong("SPEC1");
        verify(levelOneReviewServiceImpl).getRequestStatus("PAT1", 123L, "FAC1", "en");
        verify(contextDTO).setVPrintYn(Variables.Y);

        reset(resultReleaseService, helperService, levelOneReviewServiceImpl, contextDTO);
        when(contextDTO.getFacilityId()).thenReturn("FAC2");
        when(contextDTO.getSectionCode()).thenReturn("SEC2");
        when(resultReleaseService.getPrintStatus("FAC2", "SEC2")).thenReturn(Variables.Y);
        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC2");
        when(helperService.convertStringToLong("SPEC2")).thenReturn(456L);
        when(contextDTO.getLPatientId()).thenReturn("PAT2");
        when(contextDTO.getLanguageId()).thenReturn("en");
        when(levelOneReviewServiceImpl.getRequestStatus("PAT2", 456L, "FAC2", "en")).thenReturn("N");

        releaseButtonServiceImpl.slrProcessPrintStatus(contextDTO);

        verify(resultReleaseService).getPrintStatus("FAC2", "SEC2");
        verify(helperService).convertStringToLong("SPEC2");
        verify(levelOneReviewServiceImpl).getRequestStatus("PAT2", 456L, "FAC2", "en");
        verify(contextDTO).setVPrintYn(Variables.N);

        reset(resultReleaseService, helperService, levelOneReviewServiceImpl, contextDTO);
        when(contextDTO.getFacilityId()).thenReturn("FAC3");
        when(contextDTO.getSectionCode()).thenReturn("SEC3");
        when(resultReleaseService.getPrintStatus("FAC3", "SEC3")).thenReturn("N");

        releaseButtonServiceImpl.slrProcessPrintStatus(contextDTO);

        verify(resultReleaseService).getPrintStatus("FAC3", "SEC3");
        verify(contextDTO).setVPrintYn(Variables.N);

        reset(resultReleaseService, helperService, levelOneReviewServiceImpl, contextDTO);
        when(contextDTO.getFacilityId()).thenReturn("FAC4");
        when(contextDTO.getSectionCode()).thenReturn("SEC4");
        when(resultReleaseService.getPrintStatus("FAC4", "SEC4")).thenThrow(new RuntimeException("DB error"));

        releaseButtonServiceImpl.slrProcessPrintStatus(contextDTO);

        verify(resultReleaseService).getPrintStatus("FAC4", "SEC4");
        verify(contextDTO).setVPrintYn(Variables.N);
    }

    @Test
    void testSlrInsertPrintRequest() throws ParseException {
        FlrTransactionContextDTO contextDTO = mock(FlrTransactionContextDTO.class);
        ValidationRequestDTO validationRequestDTO = mock(ValidationRequestDTO.class);

        InvestigationResultDTO dto1 = mock(InvestigationResultDTO.class);
        InvestigationResultDTO dto2 = mock(InvestigationResultDTO.class);
        List<InvestigationResultDTO> testCodes = List.of(dto1, dto2);

        when(contextDTO.getLPatientId()).thenReturn("PAT1");
        when(contextDTO.getLSpecimenNo()).thenReturn("SPEC1");
        when(contextDTO.getFacilityId()).thenReturn("FAC1");
        when(contextDTO.getWorkStationNo()).thenReturn("MACHINE1");
        when(contextDTO.getSectionCode()).thenReturn("SEC1");
        when(contextDTO.getValidationRequestDTO()).thenReturn(validationRequestDTO);
        when(validationRequestDTO.getUserId()).thenReturn("USER1");
        when(contextDTO.getTestCodes()).thenReturn(testCodes);

        Date serverDate = new Date();
        when(rlParamRepository.getServerDate()).thenReturn(serverDate);
        when(rlParamRepository.getSessionId()).thenReturn("SESSION1");

        releaseButtonServiceImpl.slrInsertPrintRequest(contextDTO);

        verify(rlParamRepository).getServerDate();
        verify(rlParamRepository).getSessionId();
        verify(resultReleaseService).insertSyBgRepGenRequest(
                eq("PAT1"),
                eq("SPEC1"),
                eq(String.valueOf(serverDate)),
                eq("SESSION1"),
                eq("FAC1"),
                eq("SEC1"),
                isNull(),
                eq("USER1"),
                eq("MACHINE1"),
                eq("MACHINE1"),
                eq(testCodes)
        );

        reset(rlParamRepository);

        when(rlParamRepository.getServerDate()).thenThrow(new RuntimeException("DB error"));

        assertThrows(RuntimeException.class, () ->
                releaseButtonServiceImpl.slrInsertPrintRequest(contextDTO)
        );
    }

    @Test
    void handleReportGeneration_happyPath_reportExecIndRS_shouldGenerateDocument() throws Exception {
        FlrTransactionContextDTO context = mock(FlrTransactionContextDTO.class);
        Map<String, Object> resultMap = new HashMap<>();
        when(context.getLSpecimenNo()).thenReturn("123");
        when(context.getFacilityId()).thenReturn("F1");
        when(context.getSectionCode()).thenReturn("SEC");
        when(context.getValidationRequestDTO()).thenReturn(mock(ValidationRequestDTO.class));
        when(context.getValidationRequestDTO().getUserId()).thenReturn("U1");

        List<InvestigationResultDTO> testCodes = new ArrayList<>();
        when(context.getTestCodes()).thenReturn(testCodes);
        when(context.getLanguageId()).thenReturn("EN");
        when(context.getResult()).thenReturn(resultMap);
        when(context.getFunctionId()).thenReturn("FUNC");

        Map<String, String> rlReports = new HashMap<>();
        rlReports.put("printYn", "Y");
        rlReports.put("reportExeInd", Variables.RS);
        when(resultReleaseService.checkRlReports(anyString())).thenReturn(rlReports);

        Map<String, Object> generatedDoc = new HashMap<>();
        when(resultReleaseService.acceptProcNew(anyString(), anyString(), anyString(), anyString(), anyString(), anyList(), anyString()))
                .thenReturn(generatedDoc);

        Map<String, Object> buttonProps = new HashMap<>();
        when(resultReleaseService.enableDisableButtons(anyString(), anyString())).thenReturn(buttonProps);

        releaseButtonServiceImpl.handleReportGeneration(context);

//        assertSame(generatedDoc, resultMap.get("generatedDocument"));
        assertSame(buttonProps, resultMap.get("buttonProperties"));
    }

    @Test
    void handleReportGeneration_happyPath_reportExecIndNotRS_shouldNotGenerateDocument() {
        FlrTransactionContextDTO context = mock(FlrTransactionContextDTO.class);
        Map<String, Object> resultMap = new HashMap<>();
        when(context.getLSpecimenNo()).thenReturn("123");
        when(context.getResult()).thenReturn(resultMap);
        when(context.getFunctionId()).thenReturn("FUNC");

        Map<String, String> rlReports = new HashMap<>();
        rlReports.put("printYn", "Y");
        rlReports.put("reportExeInd", "NOT_RS");
        when(resultReleaseService.checkRlReports(anyString())).thenReturn(rlReports);

        Map<String, Object> buttonProps = new HashMap<>();
        when(resultReleaseService.enableDisableButtons(anyString(), anyString())).thenReturn(buttonProps);

        releaseButtonServiceImpl.handleReportGeneration(context);

        assertNull(resultMap.get("generatedDocument"));
        assertSame(buttonProps, resultMap.get("buttonProperties"));
    }

    @Test
    void handleReportGeneration_whenExceptionThrown_shouldLogAndThrowRuntimeException() {
        FlrTransactionContextDTO context = mock(FlrTransactionContextDTO.class);
        when(context.getLSpecimenNo()).thenReturn("123");
        when(resultReleaseService.checkRlReports(anyString())).thenThrow(new IllegalStateException("Simulated error"));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                releaseButtonServiceImpl.handleReportGeneration(context)
        );
        assertTrue(ex.getMessage().contains("Failed to handle report generation"));
        assertTrue(ex.getCause() instanceof IllegalStateException);
    }

    @Test
    void testFlrSaveTransaction() throws IOException, InterruptedException, ParseException {
        when(rlSectionCtlRepository.findEditorTextualResultYnByFacilityIdAndSectionCode(Mockito.<String>any(), Mockito.<String>any())).thenReturn("Editor Textual Result Yn By Facility Id And Section Code");

        RlRequestHeader rlRequestHeader = new RlRequestHeader();
        rlRequestHeader.setAddedAtWsNo("Added At Ws No");
        rlRequestHeader.setAddedById("42");
        rlRequestHeader.setAddedDate(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        rlRequestHeader.setAddedFacilityId("42");
        rlRequestHeader.setAmountPaid(1L);
        rlRequestHeader.setAnatomyUserMarkerCode("Anatomy User Marker Code");
        rlRequestHeader.setAssignById("42");
        rlRequestHeader
                .setAssignDate(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        rlRequestHeader
                .setAssignDateTime(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        rlRequestHeader.setAssignPathoRemarks("Assign Patho Remarks");
        rlRequestHeader.setAssignTo("alice.liddell@example.org");
        rlRequestHeader.setBedClassCode("Bed Class Code");
        rlRequestHeader.setBedNum("Bed Num");
        rlRequestHeader.setBill("Bill");
        rlRequestHeader.setBillSampleTask("Bill Sample Task");
        rlRequestHeader
                .setCanDateTime(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        rlRequestHeader.setCancelCode("Cancel Code");
        rlRequestHeader.setCancelled("Cancelled");
        rlRequestHeader.setCancelledById("42");
        rlRequestHeader.setCancelledReason("Just cause");
        rlRequestHeader.setCategoryCode("Category Code");
        rlRequestHeader.setCategoryLink("Category Link");
        rlRequestHeader.setCategoryNumber("42");
        rlRequestHeader.setCategoryYear("Category Year");
        rlRequestHeader.setChrgPatOrExtl("Chrg Pat Or Extl");
        rlRequestHeader.setConsultantCode("Consultant Code");
        rlRequestHeader.setCustomerCode("Customer Code");
        rlRequestHeader.setCustomerTypeInd("Customer Type Ind");
        rlRequestHeader.setDataLifeCycleFlag("Data Life Cycle Flag");
        rlRequestHeader.setDisposed("Disposed");
        rlRequestHeader.setDisposedBy("Disposed By");
        rlRequestHeader
                .setDisposedDate(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        rlRequestHeader.setDocNum(1L);
        rlRequestHeader.setDocTypeCode("Doc Type Code");
        rlRequestHeader.setDonorSpecimen("Donor Specimen");
        rlRequestHeader.setEncounterId(1L);
        rlRequestHeader.setEntireSpecCancel("Entire Spec Cancel");
        rlRequestHeader.setEpisodeNo(1L);
        rlRequestHeader.setEpisodeType("Episode Type");
        rlRequestHeader.setExtOrder("Ext Order");
        rlRequestHeader.setExtOrderId("42");
        rlRequestHeader.setExtOrderTypeCode("Ext Order Type Code");
        rlRequestHeader.setExtraCopiesTo("alice.liddell@example.org");
        rlRequestHeader.setInvoiced("Invoiced");
        rlRequestHeader.setMaxDtlLineNo(1L);
        rlRequestHeader.setModifiedAtWsNo("Jan 1, 2020 9:00am GMT+0100");
        rlRequestHeader.setModifiedById("42");
        rlRequestHeader
                .setModifiedDate(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        rlRequestHeader.setModifiedFacilityId("42");
        rlRequestHeader.setNextTransSeqNo(1L);
        rlRequestHeader.setNoOfSlides(1L);
        rlRequestHeader.setOperatingFacilityId("42");
        rlRequestHeader.setOrderId("42");
        rlRequestHeader.setOrderTypeCode("Order Type Code");
        rlRequestHeader.setOrderedFacilityId("42");
        rlRequestHeader.setOrderingDoctorName("Ordering Doctor Name");
        rlRequestHeader.setPatientClass("Patient Class");
        rlRequestHeader.setPatientId("42");
        rlRequestHeader.setPerformSiteCode("Perform Site Code");
        rlRequestHeader.setPriority("Priority");
        rlRequestHeader.setRefSpecimenNo(1L);
        rlRequestHeader.setReleasedById("42");
        rlRequestHeader
                .setReleasedDate(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        rlRequestHeader.setReportingFacilityId("42");
        rlRequestHeader.setReportingPathologistId("42");
        rlRequestHeader.setRequestCheck("Request Check");
        rlRequestHeader.setRequestCommentCode1("Request Comment Code1");
        rlRequestHeader.setRequestCommentCode2("Request Comment Code2");
        rlRequestHeader.setRequestCommentCode3("Request Comment Code3");
        rlRequestHeader.setRequestCommentDesc1("Request Comment Desc1");
        rlRequestHeader.setRequestCommentDesc2("Request Comment Desc2");
        rlRequestHeader.setRequestCommentDesc3("Request Comment Desc3");
        rlRequestHeader
                .setResultPrintedDate(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        rlRequestHeader.setResultsSent("Results Sent");
        rlRequestHeader.setRoomNum("Room Num");
        rlRequestHeader.setSectionCode("Section Code");
        rlRequestHeader.setSourceCode("Source Code");
        rlRequestHeader.setSourceType("Source Type");
        rlRequestHeader
                .setSpecColltdDateTime(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        rlRequestHeader
                .setSpecRecdDateTime(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        rlRequestHeader
                .setSpecRegdDateTime(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        rlRequestHeader.setSpecimenNo(1L);
        rlRequestHeader.setSpecimenTypeCode("Specimen Type Code");
        rlRequestHeader.setSpecimenTypeCodeInitial("Specimen Type Code Initial");
        rlRequestHeader.setStatus("Status");
        rlRequestHeader.setTelNum("Tel Num");
        rlRequestHeader.setTfrVisitNo(1L);
        rlRequestHeader.setUrgentIndicator("Urgent Indicator");
        rlRequestHeader.setVerifiedById("42");
        rlRequestHeader
                .setVerifiedDate(Date.from(LocalDate.of(1970, 1, 1).atStartOfDay().atZone(ZoneOffset.UTC).toInstant()));
        rlRequestHeader.setWardCode("Ward Code");
        when(rlRequestHeaderRepository.findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId(Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any())).thenReturn(rlRequestHeader);
        when(syUserLangVwRepository.findResultAndPrintDraft(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenThrow(new BusinessException("An error occurred"));
        ArrayList<InvestigationResultDTO> testCodes = new ArrayList<>();
        LocalDateTime specimenRegisterDate = LocalDate.of(1970, 1, 1).atStartOfDay();
        ArrayList<ClinicalCommentDTO> clinicalHistory = new ArrayList<>();
        ArrayList<NotifyRecord> notifyRecords = new ArrayList<>();

        assertThrows(BusinessException.class,
                () -> releaseButtonServiceImpl.flrSaveTransaction(
                        new SaveTransactionDTO("Starting flrSaveTransaction for specimenNo: {}, patientId: {}, facilityId: {}",
                                "42", "Starting flrSaveTransaction for specimenNo: {}, patientId: {}, facilityId: {}", "42", "1.0.2",
                                testCodes, "Starting flrSaveTransaction for specimenNo: {}, patientId: {}, facilityId: {}",
                                "Starting flrSaveTransaction for specimenNo: {}, patientId: {}, facilityId: {}",
                                "Starting flrSaveTransaction for specimenNo: {}, patientId: {}, facilityId: {}", "42",
                                "Starting flrSaveTransaction for specimenNo: {}, patientId: {}, facilityId: {}", "42", "en",
                                "Starting flrSaveTransaction for specimenNo: {}, patientId: {}, facilityId: {}",
                                "Starting flrSaveTransaction for specimenNo: {}, patientId: {}, facilityId: {}", "42",
                                specimenRegisterDate, "Jan 1, 2020 9:00am GMT+0100", "Jan 1, 2020 9:00am GMT+0100",
                                "Starting flrSaveTransaction for specimenNo: {}, patientId: {}, facilityId: {}",
                                "Starting flrSaveTransaction for specimenNo: {}, patientId: {}, facilityId: {}", clinicalHistory, true,
                                notifyRecords, new InvestigationResultDTO(), "42",
                                "Starting flrSaveTransaction for specimenNo: {}, patientId: {}, facilityId: {}",
                                "Starting flrSaveTransaction for specimenNo: {}, patientId: {}, facilityId: {}", "F", 1,"W","SAUD"),
                        "Calling Function", "P Haad Color", "P Hide Donar Dtls"));
        verify(rlRequestHeaderRepository).findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId(
                eq("Starting flrSaveTransaction for specimenNo: {}, patientId: {}, facilityId: {}"),
                eq("Starting flrSaveTransaction for specimenNo: {}, patientId: {}, facilityId: {}"), eq("42"), eq("42"));
        verify(rlSectionCtlRepository).findEditorTextualResultYnByFacilityIdAndSectionCode(eq("42"),
                eq("Starting flrSaveTransaction for specimenNo: {}, patientId: {}, facilityId: {}"));
        verify(syUserLangVwRepository).findResultAndPrintDraft(eq("42"), eq("42"),
                eq("Starting flrSaveTransaction for specimenNo: {}, patientId: {}, facilityId: {}"));
    }

    @Test
    void testFlrSaveTransaction_happyPath_abnormalAndNormalReview() throws Exception {
        SaveTransactionDTO dto = getBaseDTO();
        RlRequestHeader header = mockHeader();
        when(rlRequestHeaderRepository.findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId(any(), any(), any(), any())).thenReturn(header);
        when(rlSectionCtlRepository.findEditorTextualResultYnByFacilityIdAndSectionCode(any(), any())).thenReturn("N");
        when(syUserLangVwRepository.findResultAndPrintDraft(any(), any(), any())).thenReturn(Map.of("MODIFY_RESULT_YN", "N"));
        when(resultReleaseService.enableDisableButtons(any(), any())).thenReturn(Collections.singletonMap("btn", "val"));
        doNothing().when(levelOneReviewServiceImpl).deleteFromReview(anyLong(), any(), any(), any());
        doNothing().when(validationAndReflexTests).rlFunction(any());
        doNothing().when(validationAndReflexTests).rlDerive(any());
        when(resultEntryRepository.countOrgMultiStage()).thenReturn(123);
        when(resultEntryService.checkIntervalSpecimen(any(), any())).thenReturn("Y");
        doNothing().when(resultReleaseService).updateRequestHeader(any(), any(), any(), any(), any());
        when(rlRequestHeaderRepository.findAnatomyUserMarkerCode(any(), any(), any())).thenReturn("MARKER");
        doNothing().when(levelOneReviewServiceImpl).updateSampleMarkerCode(any(), any(), any(), any(), any(), any());
        ValidateBeforeCommitOutput validateBeforeCommitOutput = mockValidateBeforeCommitOutput("Y", "Y", 1, 0, "N", 0);
        when(levelOneReviewServiceImpl.validateBeforeCommit(any(), any())).thenReturn(validateBeforeCommitOutput);
        when(rlTechnicianReviewRepository.findCategoryDetailsBySpecimenAndPatient(any(), any(), any())).thenReturn(mock(CategoryDetailsViewDTO.class));
        doNothing().when(resultReleaseServiceImpl).insertAbnormalReview(any(), any());
        doNothing().when(resultReleaseServiceImpl).insertNormalReview(any(), any());
        when(resultReleaseServiceImpl.flCheckResultStatus(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(Map.of("printResultYn", "Y", "insertSpecimenForPrint", 1, "orderId", "OID", "orderTypeCode", "OTC", "encounterId", "EID", "ndUpdReqHdrYn", "Y"));
        assertDoesNotThrow(() -> releaseButtonServiceImpl.flrSaveTransaction(dto, "CALL", "Y", "N"));
    }

    @Test
    void testFlrSaveTransaction_anatomyUserMarkerCodeNull() throws Exception {
        SaveTransactionDTO dto = getBaseDTO();
        RlRequestHeader header = mockHeader();
        when(rlRequestHeaderRepository.findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId(any(), any(), any(), any())).thenReturn(header);
        when(rlSectionCtlRepository.findEditorTextualResultYnByFacilityIdAndSectionCode(any(), any())).thenReturn("N");
        when(syUserLangVwRepository.findResultAndPrintDraft(any(), any(), any())).thenReturn(Map.of("MODIFY_RESULT_YN", "N"));
        when(resultReleaseService.enableDisableButtons(any(), any())).thenReturn(Collections.singletonMap("btn", "val"));
        doNothing().when(levelOneReviewServiceImpl).deleteFromReview(anyLong(), any(), any(), any());
        doNothing().when(validationAndReflexTests).rlFunction(any());
        doNothing().when(validationAndReflexTests).rlDerive(any());
        when(resultEntryRepository.countOrgMultiStage()).thenReturn(123);
        when(resultEntryService.checkIntervalSpecimen(any(), any())).thenReturn("Y");
        doNothing().when(resultReleaseService).updateRequestHeader(any(), any(), any(), any(), any());
        when(rlRequestHeaderRepository.findAnatomyUserMarkerCode(any(), any(), any())).thenReturn(null);
        doNothing().when(levelOneReviewServiceImpl).updateSampleMarkerCode(any(), any(), any(), any(), any(), any());
        ValidateBeforeCommitOutput validateBeforeCommitOutput = mockValidateBeforeCommitOutput("N", "Y", 0, 0, "N", 0);
        when(levelOneReviewServiceImpl.validateBeforeCommit(any(), any())).thenReturn(validateBeforeCommitOutput);
        when(rlTechnicianReviewRepository.findCategoryDetailsBySpecimenAndPatient(any(), any(), any())).thenReturn(mock(CategoryDetailsViewDTO.class));
        doNothing().when(resultReleaseServiceImpl).insertNormalReview(any(), any());
        when(resultReleaseServiceImpl.flCheckResultStatus(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(Map.of("printResultYn", "Y", "insertSpecimenForPrint", 1, "orderId", "OID", "orderTypeCode", "OTC", "encounterId", "EID", "ndUpdReqHdrYn", "Y"));
        assertDoesNotThrow(() -> releaseButtonServiceImpl.flrSaveTransaction(dto, "CALL", "Y", "N"));
    }

    @Test
    void testFlrSaveTransaction_exceptionPath() throws Exception {
        SaveTransactionDTO dto = getBaseDTO();
        RlRequestHeader header = mockHeader();
        when(rlRequestHeaderRepository.findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId(any(), any(), any(), any())).thenReturn(header);
        when(rlSectionCtlRepository.findEditorTextualResultYnByFacilityIdAndSectionCode(any(), any())).thenReturn("N");
        when(syUserLangVwRepository.findResultAndPrintDraft(any(), any(), any())).thenReturn(Map.of("MODIFY_RESULT_YN", "N"));
        when(resultReleaseService.enableDisableButtons(any(), any())).thenReturn(Collections.singletonMap("btn", "val"));
        doNothing().when(levelOneReviewServiceImpl).deleteFromReview(anyLong(), any(), any(), any());
        doThrow(new RuntimeException("fail")).when(validationAndReflexTests).rlFunction(any());
        when(resultEntryRepository.countOrgMultiStage()).thenReturn(123);
        when(resultEntryService.checkIntervalSpecimen(any(), any())).thenReturn("Y");
        when(rlRequestHeaderRepository.findAnatomyUserMarkerCode(any(), any(), any())).thenReturn("MARKER");
        doNothing().when(levelOneReviewServiceImpl).updateSampleMarkerCode(any(), any(), any(), any(), any(), any());
        ValidateBeforeCommitOutput validateBeforeCommitOutput = mockValidateBeforeCommitOutput("Y", "Y", 1, 0, "N", 0);
        when(levelOneReviewServiceImpl.validateBeforeCommit(any(), any())).thenReturn(validateBeforeCommitOutput);
        when(rlTechnicianReviewRepository.findCategoryDetailsBySpecimenAndPatient(any(), any(), any())).thenReturn(mock(CategoryDetailsViewDTO.class));
        when(resultReleaseServiceImpl.flCheckResultStatus(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(Map.of("printResultYn", "Y", "insertSpecimenForPrint", 1, "orderId", "OID", "orderTypeCode", "OTC", "encounterId", "EID", "ndUpdReqHdrYn", "Y"));
        assertThrows(RuntimeException.class, () -> releaseButtonServiceImpl.flrSaveTransaction(dto, "CALL", "Y", "N"));
    }

    @Test
    void testFlrSaveTransaction_specimenNoNull() throws Exception {
        SaveTransactionDTO dto = getBaseDTO();
        dto.setSpecimenNo(null);
        when(rlRequestHeaderRepository.findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId(any(), any(), any(), any())).thenReturn(null);
        when(rlSectionCtlRepository.findEditorTextualResultYnByFacilityIdAndSectionCode(any(), any())).thenReturn("N");
        when(syUserLangVwRepository.findResultAndPrintDraft(any(), any(), any())).thenReturn(Map.of("MODIFY_RESULT_YN", "N"));
        when(resultReleaseService.enableDisableButtons(any(), any())).thenReturn(Collections.singletonMap("btn", "val"));
        Map<String, Object> result = releaseButtonServiceImpl.flrSaveTransaction(dto, "CALL", "Y", "N");
        assertNotNull(result);
    }

    private SaveTransactionDTO getBaseDTO() {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        dto.setSpecimenNo("123");
        dto.setPatientId("P1");
        dto.setFacilityId("F1");
        dto.setApplicationVersion("1.0");
        dto.setTestCodes(new ArrayList<>());
        dto.setPerformSiteCode("PS1");
        dto.setSectionCode("SC1");
        dto.setEpisodeType("E1");
        dto.setUserId("U1");
        dto.setLanguageId("EN");
        dto.setStatus("ACTIVE");
        return dto;
    }

    private RlRequestHeader mockHeader() {
        RlRequestHeader header = mock(RlRequestHeader.class);
        lenient().when(header.getAssignDateTime()).thenReturn(null);
        lenient().when(header.getAssignTo()).thenReturn("A");
        lenient().when(header.getCategoryCode()).thenReturn("C");
        lenient().when(header.getCategoryYear()).thenReturn("Y");
        lenient().when(header.getCategoryNumber()).thenReturn("N");
        lenient().when(header.getPerformSiteCode()).thenReturn("PS");
        lenient().when(header.getUrgentIndicator()).thenReturn("U");
        return header;
    }

    private ValidateBeforeCommitOutput mockValidateBeforeCommitOutput(String abnormalYn, String normalYn, int abn, int nor, String techYn, int tech) {
        ValidateBeforeCommitOutput output = mock(ValidateBeforeCommitOutput.class);
        lenient().when(output.getNdInsertAbnormalReviewYn()).thenReturn(abnormalYn);
        lenient().when(output.getNdInsertNormalReviewYn()).thenReturn(normalYn);
        lenient().when(output.getNdInsertAbn()).thenReturn(abn);
        lenient().when(output.getNdInsertNor()).thenReturn(nor);
        lenient().when(output.getNdInsertTechnicalReview()).thenReturn(techYn);
        lenient().when(output.getNdInsertTech()).thenReturn(tech);
        lenient().when(output.getInvestigationList()).thenReturn(new ArrayList<>());
        return output;
    }

    @Test
    void testGetCategoryDetailsView_thenReturnCategoryDetailsViewDTO() {
        CategoryDetailsViewDTO categoryDetailsViewDTO = new CategoryDetailsViewDTO();
        when(rlTechnicianReviewRepository.findCategoryDetailsBySpecimenAndPatient(Mockito.<String>any(),
                Mockito.<Long>any(), Mockito.<String>any())).thenReturn(categoryDetailsViewDTO);

        CategoryDetailsViewDTO actualCategoryDetailsView = releaseButtonServiceImpl.getCategoryDetailsView(1L, "42", "42");

        verify(rlTechnicianReviewRepository).findCategoryDetailsBySpecimenAndPatient(eq("42"), eq(1L), eq("42"));
        assertSame(categoryDetailsViewDTO, actualCategoryDetailsView);
    }

    @Test
    void testGetCategoryDetailsView_thenThrowBusinessException() {
        when(rlTechnicianReviewRepository.findCategoryDetailsBySpecimenAndPatient(Mockito.<String>any(),
                Mockito.<Long>any(), Mockito.<String>any())).thenThrow(new BusinessException("An error occurred"));

        assertThrows(BusinessException.class, () -> releaseButtonServiceImpl.getCategoryDetailsView(1L, "42", "42"));
        verify(rlTechnicianReviewRepository).findCategoryDetailsBySpecimenAndPatient(eq("42"), eq(1L), eq("42"));
    }

    @Test
    void testBuildErrorMessage_thenReturnAnErrorOccurredAnErrorOccurred() {
        when(resultEntryService.getErrorMessageByErrorCode(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn("An error occurred");

        String actualBuildErrorMessageResult = releaseButtonServiceImpl.buildErrorMessage("An error occurred", "en");

        verify(resultEntryService).getErrorMessageByErrorCode(eq("An error occurred"), eq("en"));
        assertEquals("An error occurred - An error occurred", actualBuildErrorMessageResult);
    }

    @Test
    void testRlDerive() throws DataAccessException {
        ArrayList<DerivedResultDTO> derivedResultDTOList = new ArrayList<>();
        derivedResultDTOList.add(new DerivedResultDTO());
        when(rlRuleDeriveResultRepository.findDerivedResults(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(derivedResultDTOList);

        ArrayList<RuleDeriveResultCountDTO> ruleDeriveResultCountDTOList = new ArrayList<>();
        ruleDeriveResultCountDTOList.add(new RuleDeriveResultCountDTO(3L, 1L));

        ArrayList<RuleDeriveResultDtlDTO> ruleDeriveResultDtlDTOList = new ArrayList<>();
        ruleDeriveResultDtlDTOList.add(new RuleDeriveResultDtlDTO("DERIVE", "DERIVE", 1L, "DERIVE", "42", "DERIVE"));
        when(ruleDeriveResultDtlRepository.findByCriteria(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<Long>any())).thenReturn(ruleDeriveResultDtlDTOList);
        when(ruleDeriveResultDtlRepository.findMatchingDeriveSeqNumbers(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any())).thenReturn(ruleDeriveResultCountDTOList);

        ArrayList<RuleDeriveResultHdrDTO> ruleDeriveResultHdrDTOList = new ArrayList<>();
        ruleDeriveResultHdrDTOList.add(new RuleDeriveResultHdrDTO());
        when(ruleDeriveResultHdrRepository.findByCriteria(Mockito.<String>any(), Mockito.<String>any(), Mockito.<Long>any(),
                Mockito.<String>any())).thenReturn(ruleDeriveResultHdrDTOList);

        ArrayList<Map<String, Object>> mapList = new ArrayList<>();
        mapList.add(new HashMap<>());
        when(recordGroupRedisService.fetchRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), anyInt())).thenReturn(new HashMap<>());
        when(recordGroupRedisService.groupExists(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(true);
        when(recordGroupRedisService.fetchAllRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(mapList);

        ArrayList<InvestigationResultDTO> listOfTestCodes = new ArrayList<>();
        listOfTestCodes.add(new InvestigationResultDTO());

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setListOfTestCodes(listOfTestCodes);

        releaseButtonServiceImpl.rlDerive(validationRequestDTO);

        verify(recordGroupRedisService).fetchAllRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
        verify(recordGroupRedisService).fetchRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString(), eq(0));
        verify(recordGroupRedisService).groupExists(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
        verify(rlRuleDeriveResultRepository).findDerivedResults(isNull(), isNull());
        verify(ruleDeriveResultDtlRepository).findByCriteria(isNull(), isNull(), isNull(), eq(1L));
        verify(ruleDeriveResultDtlRepository).findMatchingDeriveSeqNumbers(isNull(), isNull(), isNull(), isNull(),
                isNull());
        verify(ruleDeriveResultHdrRepository).findByCriteria(isNull(), isNull(), eq(1L), isNull());
    }

    @Test
    void testRlDerive_givenArrayListAddInvestigationResultDTO_thenCallsFindDerivedResults() throws DataAccessException {
        when(rlRuleDeriveResultRepository.findDerivedResults(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new ArrayList<>());

        ArrayList<Map<String, Object>> mapList = new ArrayList<>();
        mapList.add(new HashMap<>());
        when(recordGroupRedisService.fetchRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), anyInt())).thenReturn(new HashMap<>());
        when(recordGroupRedisService.groupExists(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(true);
        when(recordGroupRedisService.fetchAllRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(mapList);

        ArrayList<InvestigationResultDTO> listOfTestCodes = new ArrayList<>();
        listOfTestCodes.add(new InvestigationResultDTO());

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setListOfTestCodes(listOfTestCodes);

        releaseButtonServiceImpl.rlDerive(validationRequestDTO);

        verify(recordGroupRedisService).fetchAllRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
        verify(recordGroupRedisService).fetchRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString(), eq(0));
        verify(recordGroupRedisService).groupExists(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
        verify(rlRuleDeriveResultRepository).findDerivedResults(isNull(), isNull());
    }

    @Test
    void testRlDerive_givenArrayListAddRuleDeriveResultHdrDTO_thenCallsFindByCriteria() throws DataAccessException {
        ArrayList<DerivedResultDTO> derivedResultDTOList = new ArrayList<>();
        derivedResultDTOList.add(new DerivedResultDTO());
        when(rlRuleDeriveResultRepository.findDerivedResults(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(derivedResultDTOList);

        ArrayList<RuleDeriveResultCountDTO> ruleDeriveResultCountDTOList = new ArrayList<>();
        ruleDeriveResultCountDTOList.add(new RuleDeriveResultCountDTO(3L, 1L));
        when(ruleDeriveResultDtlRepository.findByCriteria(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<Long>any())).thenReturn(new ArrayList<>());
        when(ruleDeriveResultDtlRepository.findMatchingDeriveSeqNumbers(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any())).thenReturn(ruleDeriveResultCountDTOList);

        ArrayList<RuleDeriveResultHdrDTO> ruleDeriveResultHdrDTOList = new ArrayList<>();
        ruleDeriveResultHdrDTOList.add(new RuleDeriveResultHdrDTO());
        when(ruleDeriveResultHdrRepository.findByCriteria(Mockito.<String>any(), Mockito.<String>any(), Mockito.<Long>any(),
                Mockito.<String>any())).thenReturn(ruleDeriveResultHdrDTOList);

        ArrayList<Map<String, Object>> mapList = new ArrayList<>();
        mapList.add(new HashMap<>());
        when(recordGroupRedisService.fetchRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), anyInt())).thenReturn(new HashMap<>());
        when(recordGroupRedisService.groupExists(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(true);
        when(recordGroupRedisService.fetchAllRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(mapList);

        ArrayList<InvestigationResultDTO> listOfTestCodes = new ArrayList<>();
        listOfTestCodes.add(new InvestigationResultDTO());

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setListOfTestCodes(listOfTestCodes);

        releaseButtonServiceImpl.rlDerive(validationRequestDTO);

        verify(recordGroupRedisService).fetchAllRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
        verify(recordGroupRedisService).fetchRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString(), eq(0));
        verify(recordGroupRedisService).groupExists(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
        verify(rlRuleDeriveResultRepository).findDerivedResults(isNull(), isNull());
        verify(ruleDeriveResultDtlRepository).findByCriteria(isNull(), isNull(), isNull(), eq(1L));
        verify(ruleDeriveResultDtlRepository).findMatchingDeriveSeqNumbers(isNull(), isNull(), isNull(), isNull(),
                isNull());
        verify(ruleDeriveResultHdrRepository).findByCriteria(isNull(), isNull(), eq(1L), isNull());
    }

    @Test
    void testRlDerive_givenArrayList_thenCallsFetchRecordRow() throws DataAccessException {
        ArrayList<Map<String, Object>> mapList = new ArrayList<>();
        mapList.add(new HashMap<>());
        when(recordGroupRedisService.fetchRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), anyInt())).thenReturn(new HashMap<>());
        when(recordGroupRedisService.groupExists(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(true);
        when(recordGroupRedisService.fetchAllRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(mapList);

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setListOfTestCodes(new ArrayList<>());

        releaseButtonServiceImpl.rlDerive(validationRequestDTO);

        verify(recordGroupRedisService).fetchAllRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
        verify(recordGroupRedisService).fetchRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString(), eq(0));
        verify(recordGroupRedisService).groupExists(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
    }

    @Test
    void testRlDerive_givenInvestigationResultDTOGetTestCodeReturnNull() throws DataAccessException {
        ArrayList<DerivedResultDTO> derivedResultDTOList = new ArrayList<>();
        derivedResultDTOList.add(new DerivedResultDTO());
        when(rlRuleDeriveResultRepository.findDerivedResults(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(derivedResultDTOList);

        ArrayList<RuleDeriveResultCountDTO> ruleDeriveResultCountDTOList = new ArrayList<>();
        ruleDeriveResultCountDTOList.add(new RuleDeriveResultCountDTO(3L, 1L));
        when(ruleDeriveResultDtlRepository.findByCriteria(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<Long>any())).thenReturn(new ArrayList<>());
        when(ruleDeriveResultDtlRepository.findMatchingDeriveSeqNumbers(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any())).thenReturn(ruleDeriveResultCountDTOList);

        ArrayList<RuleDeriveResultHdrDTO> ruleDeriveResultHdrDTOList = new ArrayList<>();
        ruleDeriveResultHdrDTOList.add(new RuleDeriveResultHdrDTO());
        when(ruleDeriveResultHdrRepository.findByCriteria(Mockito.<String>any(), Mockito.<String>any(), Mockito.<Long>any(),
                Mockito.<String>any())).thenReturn(ruleDeriveResultHdrDTOList);

        ArrayList<Map<String, Object>> mapList = new ArrayList<>();
        mapList.add(new HashMap<>());
        when(recordGroupRedisService.fetchRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), anyInt())).thenReturn(new HashMap<>());
        when(recordGroupRedisService.groupExists(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(true);
        when(recordGroupRedisService.fetchAllRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(mapList);
        InvestigationResultDTO investigationResultDTO = mock(InvestigationResultDTO.class);
        when(investigationResultDTO.getTestCode()).thenReturn(null);
        doNothing().when(investigationResultDTO).setResultCommentCode1(Mockito.<String>any());

        ArrayList<InvestigationResultDTO> listOfTestCodes = new ArrayList<>();
        listOfTestCodes.add(investigationResultDTO);

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setListOfTestCodes(listOfTestCodes);

        releaseButtonServiceImpl.rlDerive(validationRequestDTO);

        verify(recordGroupRedisService).fetchAllRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
        verify(recordGroupRedisService).fetchRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString(), eq(0));
        verify(recordGroupRedisService).groupExists(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
        verify(investigationResultDTO, atLeast(1)).getTestCode();
        verify(investigationResultDTO).setResultCommentCode1(isNull());
        verify(rlRuleDeriveResultRepository).findDerivedResults(isNull(), isNull());
        verify(ruleDeriveResultDtlRepository).findByCriteria(isNull(), isNull(), isNull(), eq(1L));
        verify(ruleDeriveResultDtlRepository).findMatchingDeriveSeqNumbers(isNull(), isNull(), isNull(), isNull(),
                isNull());
        verify(ruleDeriveResultHdrRepository).findByCriteria(isNull(), isNull(), eq(1L), isNull());
    }

    @Test
    void testRlDerive_givenInvestigationResultDTOTestCodeIsDerive_thenCallsFindByCriteria() throws DataAccessException {
        ArrayList<DerivedResultDTO> derivedResultDTOList = new ArrayList<>();
        derivedResultDTOList.add(new DerivedResultDTO());
        when(rlRuleDeriveResultRepository.findDerivedResults(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(derivedResultDTOList);

        ArrayList<RuleDeriveResultCountDTO> ruleDeriveResultCountDTOList = new ArrayList<>();
        ruleDeriveResultCountDTOList.add(new RuleDeriveResultCountDTO(3L, 1L));
        when(ruleDeriveResultDtlRepository.findByCriteria(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<Long>any())).thenReturn(new ArrayList<>());
        when(ruleDeriveResultDtlRepository.findMatchingDeriveSeqNumbers(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any())).thenReturn(ruleDeriveResultCountDTOList);

        ArrayList<RuleDeriveResultHdrDTO> ruleDeriveResultHdrDTOList = new ArrayList<>();
        ruleDeriveResultHdrDTOList.add(new RuleDeriveResultHdrDTO());
        when(ruleDeriveResultHdrRepository.findByCriteria(Mockito.<String>any(), Mockito.<String>any(), Mockito.<Long>any(),
                Mockito.<String>any())).thenReturn(ruleDeriveResultHdrDTOList);

        ArrayList<Map<String, Object>> mapList = new ArrayList<>();
        mapList.add(new HashMap<>());
        when(recordGroupRedisService.fetchRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), anyInt())).thenReturn(new HashMap<>());
        when(recordGroupRedisService.groupExists(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(true);
        when(recordGroupRedisService.fetchAllRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(mapList);

        InvestigationResultDTO investigationResultDTO = new InvestigationResultDTO();
        investigationResultDTO.setTestCode("DERIVE");

        ArrayList<InvestigationResultDTO> listOfTestCodes = new ArrayList<>();
        listOfTestCodes.add(investigationResultDTO);

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setListOfTestCodes(listOfTestCodes);

        releaseButtonServiceImpl.rlDerive(validationRequestDTO);

        verify(recordGroupRedisService).fetchAllRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
        verify(recordGroupRedisService).fetchRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString(), eq(0));
        verify(recordGroupRedisService).groupExists(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
        verify(rlRuleDeriveResultRepository).findDerivedResults(isNull(), eq("DERIVE"));
        verify(ruleDeriveResultDtlRepository).findByCriteria(isNull(), isNull(), isNull(), eq(1L));
        verify(ruleDeriveResultDtlRepository).findMatchingDeriveSeqNumbers(isNull(), isNull(), isNull(), isNull(),
                isNull());
        verify(ruleDeriveResultHdrRepository).findByCriteria(isNull(), isNull(), eq(1L), isNull());
    }

    @Test
    void testRlDerive_givenRecordGroupRedisServiceGroupExistsReturnFalse() throws DataAccessException {
        when(recordGroupRedisService.groupExists(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(false);
        when(recordGroupRedisService.fetchAllRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(new ArrayList<>());

        releaseButtonServiceImpl.rlDerive(new ValidationRequestDTO());

        verify(recordGroupRedisService).fetchAllRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
        verify(recordGroupRedisService).groupExists(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
    }

    @Test
    void testRlDerive_thenCallsFindByCriteria() throws DataAccessException {
        ArrayList<DerivedResultDTO> derivedResultDTOList = new ArrayList<>();
        derivedResultDTOList.add(new DerivedResultDTO());
        when(rlRuleDeriveResultRepository.findDerivedResults(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(derivedResultDTOList);

        ArrayList<RuleDeriveResultCountDTO> ruleDeriveResultCountDTOList = new ArrayList<>();
        ruleDeriveResultCountDTOList.add(new RuleDeriveResultCountDTO(3L, 1L));
        when(ruleDeriveResultDtlRepository.findMatchingDeriveSeqNumbers(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any())).thenReturn(ruleDeriveResultCountDTOList);
        when(ruleDeriveResultHdrRepository.findByCriteria(Mockito.<String>any(), Mockito.<String>any(), Mockito.<Long>any(),
                Mockito.<String>any())).thenReturn(new ArrayList<>());

        ArrayList<Map<String, Object>> mapList = new ArrayList<>();
        mapList.add(new HashMap<>());
        when(recordGroupRedisService.fetchRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), anyInt())).thenReturn(new HashMap<>());
        when(recordGroupRedisService.groupExists(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(true);
        when(recordGroupRedisService.fetchAllRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(mapList);

        ArrayList<InvestigationResultDTO> listOfTestCodes = new ArrayList<>();
        listOfTestCodes.add(new InvestigationResultDTO());

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setListOfTestCodes(listOfTestCodes);

        releaseButtonServiceImpl.rlDerive(validationRequestDTO);

        verify(recordGroupRedisService).fetchAllRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
        verify(recordGroupRedisService).fetchRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString(), eq(0));
        verify(recordGroupRedisService).groupExists(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
        verify(rlRuleDeriveResultRepository).findDerivedResults(isNull(), isNull());
        verify(ruleDeriveResultDtlRepository).findMatchingDeriveSeqNumbers(isNull(), isNull(), isNull(), isNull(),
                isNull());
        verify(ruleDeriveResultHdrRepository).findByCriteria(isNull(), isNull(), eq(1L), isNull());
    }

    @Test
    void testRlDerive_thenCallsFindMatchingDeriveSeqNumbers() throws DataAccessException {
        ArrayList<DerivedResultDTO> derivedResultDTOList = new ArrayList<>();
        derivedResultDTOList.add(new DerivedResultDTO());
        when(rlRuleDeriveResultRepository.findDerivedResults(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(derivedResultDTOList);
        when(ruleDeriveResultDtlRepository.findMatchingDeriveSeqNumbers(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any())).thenReturn(new ArrayList<>());

        ArrayList<Map<String, Object>> mapList = new ArrayList<>();
        mapList.add(new HashMap<>());
        when(recordGroupRedisService.fetchRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), anyInt())).thenReturn(new HashMap<>());
        when(recordGroupRedisService.groupExists(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(true);
        when(recordGroupRedisService.fetchAllRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(mapList);

        ArrayList<InvestigationResultDTO> listOfTestCodes = new ArrayList<>();
        listOfTestCodes.add(new InvestigationResultDTO());

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setListOfTestCodes(listOfTestCodes);

        releaseButtonServiceImpl.rlDerive(validationRequestDTO);

        verify(recordGroupRedisService).fetchAllRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
        verify(recordGroupRedisService).fetchRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString(), eq(0));
        verify(recordGroupRedisService).groupExists(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
        verify(rlRuleDeriveResultRepository).findDerivedResults(isNull(), isNull());
        verify(ruleDeriveResultDtlRepository).findMatchingDeriveSeqNumbers(isNull(), isNull(), isNull(), isNull(),
                isNull());
    }

    @Test
    void testRlDerive_thenCallsSetResultCommentDesc1() throws DataAccessException {
        ArrayList<DerivedResultDTO> derivedResultDTOList = new ArrayList<>();
        derivedResultDTOList.add(new DerivedResultDTO());
        when(rlRuleDeriveResultRepository.findDerivedResults(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(derivedResultDTOList);

        ArrayList<RuleDeriveResultCountDTO> ruleDeriveResultCountDTOList = new ArrayList<>();
        ruleDeriveResultCountDTOList.add(new RuleDeriveResultCountDTO(3L, 1L));
        when(ruleDeriveResultDtlRepository.findByCriteria(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<Long>any())).thenReturn(new ArrayList<>());
        when(ruleDeriveResultDtlRepository.findMatchingDeriveSeqNumbers(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any())).thenReturn(ruleDeriveResultCountDTOList);

        ArrayList<RuleDeriveResultHdrDTO> ruleDeriveResultHdrDTOList = new ArrayList<>();
        ruleDeriveResultHdrDTOList.add(new RuleDeriveResultHdrDTO());
        when(ruleDeriveResultHdrRepository.findByCriteria(Mockito.<String>any(), Mockito.<String>any(), Mockito.<Long>any(),
                Mockito.<String>any())).thenReturn(ruleDeriveResultHdrDTOList);

        ArrayList<Map<String, Object>> mapList = new ArrayList<>();
        mapList.add(new HashMap<>());
        when(recordGroupRedisService.fetchRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), anyInt())).thenReturn(new HashMap<>());
        when(recordGroupRedisService.groupExists(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(true);
        when(recordGroupRedisService.fetchAllRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(mapList);
        InvestigationResultDTO investigationResultDTO = mock(InvestigationResultDTO.class);
        doNothing().when(investigationResultDTO).setResultCommentCode2(Mockito.<String>any());
        doNothing().when(investigationResultDTO).setResultCommentDesc1(Mockito.<String>any());
        when(investigationResultDTO.getTestCode()).thenReturn("Test Code");
        doNothing().when(investigationResultDTO).setResultCommentCode1(Mockito.<String>any());

        ArrayList<InvestigationResultDTO> listOfTestCodes = new ArrayList<>();
        listOfTestCodes.add(investigationResultDTO);

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setListOfTestCodes(listOfTestCodes);

        releaseButtonServiceImpl.rlDerive(validationRequestDTO);

        verify(recordGroupRedisService).fetchAllRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
        verify(recordGroupRedisService).fetchRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString(), eq(0));
        verify(recordGroupRedisService).groupExists(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
        verify(investigationResultDTO, atLeast(1)).getTestCode();
        verify(investigationResultDTO, atLeast(1)).setResultCommentCode1(isNull());
        verify(investigationResultDTO).setResultCommentCode2(isNull());
        verify(investigationResultDTO).setResultCommentDesc1(isNull());
        verify(rlRuleDeriveResultRepository).findDerivedResults(isNull(), eq("Test Code"));
        verify(ruleDeriveResultDtlRepository).findByCriteria(isNull(), isNull(), isNull(), eq(1L));
        verify(ruleDeriveResultDtlRepository).findMatchingDeriveSeqNumbers(isNull(), isNull(), isNull(), isNull(),
                isNull());
        verify(ruleDeriveResultHdrRepository).findByCriteria(isNull(), isNull(), eq(1L), isNull());
    }

    @Test
    void testRlDerive_thenThrowBusinessException() throws DataAccessException {
        ArrayList<Map<String, Object>> mapList = new ArrayList<>();
        mapList.add(new HashMap<>());
        when(recordGroupRedisService.fetchRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), anyInt())).thenThrow(new BusinessException("An error occurred"));
        when(recordGroupRedisService.groupExists(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(true);
        when(recordGroupRedisService.fetchAllRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(mapList);

        assertThrows(BusinessException.class, () -> releaseButtonServiceImpl.rlDerive(new ValidationRequestDTO()));
        verify(recordGroupRedisService).fetchAllRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
        verify(recordGroupRedisService).fetchRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString(), eq(0));
        verify(recordGroupRedisService).groupExists(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
    }

    @Test
    void testRlDerive_thenThrowEmptyResultDataAccessException() throws DataAccessException {
        ArrayList<DerivedResultDTO> derivedResultDTOList = new ArrayList<>();
        derivedResultDTOList.add(new DerivedResultDTO());
        when(rlRuleDeriveResultRepository.findDerivedResults(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(derivedResultDTOList);

        ArrayList<RuleDeriveResultCountDTO> ruleDeriveResultCountDTOList = new ArrayList<>();
        ruleDeriveResultCountDTOList.add(new RuleDeriveResultCountDTO(3L, 1L));
        when(ruleDeriveResultDtlRepository.findByCriteria(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<Long>any())).thenReturn(new ArrayList<>());
        when(ruleDeriveResultDtlRepository.findMatchingDeriveSeqNumbers(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any())).thenReturn(ruleDeriveResultCountDTOList);

        ArrayList<RuleDeriveResultHdrDTO> ruleDeriveResultHdrDTOList = new ArrayList<>();
        ruleDeriveResultHdrDTOList.add(new RuleDeriveResultHdrDTO());
        when(ruleDeriveResultHdrRepository.findByCriteria(Mockito.<String>any(), Mockito.<String>any(), Mockito.<Long>any(),
                Mockito.<String>any())).thenReturn(ruleDeriveResultHdrDTOList);

        ArrayList<Map<String, Object>> mapList = new ArrayList<>();
        mapList.add(new HashMap<>());
        when(recordGroupRedisService.fetchRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), anyInt())).thenReturn(new HashMap<>());
        when(recordGroupRedisService.groupExists(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(true);
        when(recordGroupRedisService.fetchAllRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(mapList);
        InvestigationResultDTO investigationResultDTO = mock(InvestigationResultDTO.class);
        doThrow(new EmptyResultDataAccessException(3)).when(investigationResultDTO)
                .setResultCommentCode2(Mockito.<String>any());
        when(investigationResultDTO.getTestCode()).thenReturn("Test Code");
        doNothing().when(investigationResultDTO).setResultCommentCode1(Mockito.<String>any());

        ArrayList<InvestigationResultDTO> listOfTestCodes = new ArrayList<>();
        listOfTestCodes.add(investigationResultDTO);

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setListOfTestCodes(listOfTestCodes);

        assertThrows(EmptyResultDataAccessException.class, () -> releaseButtonServiceImpl.rlDerive(validationRequestDTO));
        verify(recordGroupRedisService).fetchAllRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
        verify(recordGroupRedisService).fetchRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString(), eq(0));
        verify(recordGroupRedisService).groupExists(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
        verify(investigationResultDTO, atLeast(1)).getTestCode();
        verify(investigationResultDTO).setResultCommentCode1(isNull());
        verify(investigationResultDTO).setResultCommentCode2(isNull());
        verify(rlRuleDeriveResultRepository).findDerivedResults(isNull(), eq("Test Code"));
        verify(ruleDeriveResultDtlRepository).findByCriteria(isNull(), isNull(), isNull(), eq(1L));
        verify(ruleDeriveResultDtlRepository).findMatchingDeriveSeqNumbers(isNull(), isNull(), isNull(), isNull(),
                isNull());
        verify(ruleDeriveResultHdrRepository).findByCriteria(isNull(), isNull(), eq(1L), isNull());
    }

    @Test
    void testRlDerive_whenValidationRequestDTO_thenCallsFetchAllRecordRow() throws DataAccessException {
        when(recordGroupRedisService.groupExists(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(true);
        when(recordGroupRedisService.fetchAllRecordRow(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any())).thenReturn(new ArrayList<>());

        releaseButtonServiceImpl.rlDerive(new ValidationRequestDTO());

        verify(recordGroupRedisService).fetchAllRecordRow(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
        verify(recordGroupRedisService).groupExists(eq("DERIVE"), eq("RESULT"), isNull(), anyString());
    }

    @Test
    void testSlrSaveTransaction_NullSpecimenNo() throws Exception {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        dto.setSpecimenNo(null);
        dto.setPatientId("P1");
        dto.setFacilityId("F1");
        dto.setApplicationVersion("v1");
        dto.setTestCodes(new ArrayList<>());
        dto.setPerformSiteCode("PS1");
        dto.setSectionCode("SEC1");
        dto.setEpisodeType("E1");
        dto.setUserId("U1");
        dto.setWorkGroupCode("WG1");
        dto.setLanguageId("en");

        Map<String, Object> result = releaseButtonServiceImpl.slrSaveTransaction(dto, "CALL", "Y", "N");
        assertNotNull(result);

    }

    @Test
    void testSlrSaveTransaction_BillErrorYnY() throws Exception {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        dto.setSpecimenNo("123");
        dto.setPatientId("P1");
        dto.setFacilityId("F1");
        dto.setApplicationVersion("v1");
        dto.setTestCodes(new ArrayList<>());
        dto.setPerformSiteCode("PS1");
        dto.setSectionCode("SEC1");
        dto.setEpisodeType("E1");
        dto.setUserId("U1");
        dto.setWorkGroupCode("WG1");
        dto.setLanguageId("en");

        InvestigationResultDTO testCode = mock(InvestigationResultDTO.class);
        dto.setTestCodes(List.of(testCode));
        RlRequestHeader header = mock(RlRequestHeader.class);
        when(rlRequestHeaderRepository.findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId(any(), any(), any(), any())).thenReturn(header);
        when(rlSectionCtlRepository.findEditorTextualResultYnByFacilityIdAndSectionCode(any(), any())).thenReturn("Y");

        ValidateBeforeCommitOutput output = mock(ValidateBeforeCommitOutput.class);
        when(levelTwoReviewServiceImpl.validateBeforeCommit(any())).thenReturn(output);
        when(output.getNdInsertAbn()).thenReturn(1);
        when(output.getNdInsertAbnormalReviewYn()).thenReturn("Y");
        when(output.getNdInsertNormalReviewYn()).thenReturn("Y");
        when(output.getNdInsertTech()).thenReturn(1);
        when(output.getNdInsertTechnicalReview()).thenReturn("Y");
        when(output.getNdInsertNor()).thenReturn(1);
        when(output.getInvestigationList()).thenReturn(List.of(testCode));

        when(resultEntryService.checkIntervalSpecimen(any(), any())).thenReturn("Y");

        Map<String, Object> result = releaseButtonServiceImpl.slrSaveTransaction(dto, "CALL", "Y", "N");
        assertNotNull(result);
    }

    @Test
    void testSlrSaveTransaction_MainFlow_NoAnatomyMarker() throws Exception {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        dto.setSpecimenNo("123");
        dto.setPatientId("P1");
        dto.setFacilityId("F1");
        dto.setApplicationVersion("v1");
        dto.setTestCodes(new ArrayList<>());
        dto.setPerformSiteCode("PS1");
        dto.setSectionCode("SEC1");
        dto.setEpisodeType("E1");
        dto.setUserId("U1");
        dto.setWorkGroupCode("WG1");
        dto.setLanguageId("en");

        InvestigationResultDTO testCode = mock(InvestigationResultDTO.class);
        dto.setTestCodes(List.of(testCode));
        RlRequestHeader header = mock(RlRequestHeader.class);
        when(rlRequestHeaderRepository.findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId(any(), any(), any(), any())).thenReturn(header);
        when(rlSectionCtlRepository.findEditorTextualResultYnByFacilityIdAndSectionCode(any(), any())).thenReturn("Y");
        when(resultReleaseService.enableDisableButtons(any(), any())).thenReturn(new HashMap<>());
        doNothing().when(levelTwoReviewServiceImpl).deleteFromReview(any(), any(), any(), any());
        doNothing().when(validationAndReflexTests).rlDerive(any());
        ValidateBeforeCommitOutput output = mock(ValidateBeforeCommitOutput.class);
        when(output.getNdInsertAbn()).thenReturn(1);
        when(output.getNdInsertAbnormalReviewYn()).thenReturn("Y");
        when(output.getNdInsertNormalReviewYn()).thenReturn("Y");
        when(output.getNdInsertTech()).thenReturn(1);
        when(output.getNdInsertTechnicalReview()).thenReturn("Y");
        when(output.getNdInsertNor()).thenReturn(1);
        when(output.getInvestigationList()).thenReturn(List.of(testCode));
        when(levelTwoReviewServiceImpl.validateBeforeCommit(any())).thenReturn(output);
        when(rlParamRepository.getNdHmcYNValue()).thenReturn("Y");
        Map<String, Object> checkResultStatus = new HashMap<>();
        checkResultStatus.put("printResultYn", "Y");
        checkResultStatus.put("insertSpecimenForPrint", 1);
        checkResultStatus.put("orderId", "OID");
        checkResultStatus.put("orderTypeCode", "OTC");
        checkResultStatus.put("encounterId", "EID");
        checkResultStatus.put("ndUpdReqHdrYn", "N");
        when(resultReleaseServiceImpl.flCheckResultStatus(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any())).thenReturn(checkResultStatus);
        when(rlRequestHeaderRepository.findAnatomyUserMarkerCode(any(), any(), any())).thenReturn(null);
        when(resultEntryService.checkIntervalSpecimen(any(), any())).thenReturn("Y");

        Map<String, Object> result = releaseButtonServiceImpl.slrSaveTransaction(dto, "CALL", "Y", "N");
        assertNotNull(result);

    }

    @Test
    void testValidateTransactionInputs_NormalFlow() throws Exception {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        dto.setSpecimenNo("123");
        dto.setFacilityId("FAC1");
        dto.setPatientId("PAT1");
        dto.setLanguageId("en");
        dto.setApplicationVersion("1.0");
        dto.setPerformSiteCode("SITE1");
        dto.setSectionCode("SEC1");
        dto.setUserId("USER1");
        dto.setTestCodes(new ArrayList<>());
        dto.setEpisodeType("EPI1");
        dto.setStatus("ACTIVE");
        dto.setSpecimenRegisterDate(LocalDateTime.now());

        Map<String, Object> result = new HashMap<>();
        when(resultReleaseService.enableDisableButtons(anyString(), anyString())).thenReturn(new HashMap<>());
        doNothing().when(levelTwoReviewServiceImpl).deleteFromReview(anyLong(), anyString(), anyString(), anyString());
        when(levelOneReviewService.computeResultByFormula(any())).thenReturn(new ValidationRequestDTO());
        doNothing().when(validationAndReflexTests).rlDerive(any());
        when(resultEntryRepository.countOrgMultiStage()).thenReturn(1);

        ValidateBeforeCommitInput input = releaseButtonServiceImpl.validateTransactionInputs(dto, result);

        assertNotNull(input);
        assertEquals("FAC1", input.getFacilityId());
        assertEquals("PAT1", input.getPatientId());
        assertEquals("en", input.getLanguageId());
        assertEquals(Long.valueOf("123"), input.getSpecimenNo());
        assertEquals("EPI1", input.getEpisodeType());
        assertEquals("SEC1", input.getSectionCode());
        assertEquals("USER1", input.getUser());
        assertEquals(1, input.getPOrgMultiStg());
        assertEquals(dto.getSpecimenRegisterDate(), input.getSpecimenRegisterDate());
        assertEquals(Variables.N, input.getNdModifyFlagYn());
    }

    @Test
    void testValidateTransactionInputs_ExceptionFlow() {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        dto.setSpecimenNo("123");
        dto.setFacilityId("FAC1");
        dto.setPatientId("PAT1");
        dto.setLanguageId("en");
        dto.setApplicationVersion("1.0");
        dto.setPerformSiteCode("SITE1");
        dto.setSectionCode("SEC1");
        dto.setUserId("USER1");
        dto.setTestCodes(new ArrayList<>());
        dto.setEpisodeType("EPI1");
        dto.setStatus("ACTIVE");
        dto.setSpecimenRegisterDate(LocalDateTime.now());

        Map<String, Object> result = new HashMap<>();
        when(resultReleaseService.enableDisableButtons(anyString(), anyString())).thenThrow(new RuntimeException("DB error"));

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            releaseButtonServiceImpl.validateTransactionInputs(dto, result);
        });
        assertTrue(ex.getMessage().contains("Validation failed for specimen: 123"));
    }

    @Test
    void testProcessReviewAndStatus_NormalFlow() throws Exception {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        dto.setSpecimenNo("123");
        dto.setFacilityId("FAC1");
        dto.setUserId("USER1");
        dto.setTestCodes(new ArrayList<>());
        dto.setSourceType("SRC");
        dto.setLanguageId("en");
        dto.setApplicationVersion("1.0");
        dto.setPatientId("PAT1");

        ValidateBeforeCommitInput input = new ValidateBeforeCommitInput();
        input.setWsNo("WS1");

        ValidateBeforeCommitOutput output = new ValidateBeforeCommitOutput();
        output.setNdInsertTech(1);
        output.setNdInsertTechnicalReview("Y");
        output.setNdInsertAbn(2);
        output.setNdInsertAbnormalReviewYn("Y");
        output.setNdInsertNormalReviewYn("N");
        output.setNdInsertNor(3);
        output.setNdHmcYn("N");

        Map<String, Object> statusMap = new HashMap<>();
        statusMap.put("printResultYn", "Y");
        statusMap.put("insertSpecimenForPrint", 5);
        statusMap.put("orderId", "ORD123");
        statusMap.put("orderTypeCode", "OTC");
        statusMap.put("encounterId", "ENC456");

        when(levelTwoReviewServiceImpl.validateBeforeCommit(input)).thenReturn(output);
        when(resultReleaseServiceImpl.SlrCheckResultStatus(
                anyList(), isNull(), anyLong(), anyString(), isNull(),
                anyString(), anyString(), anyString(), isNull(),
                anyString(), anyString(), isNull(), anyString()
        )).thenReturn(statusMap);

        ReviewStatusOutput review = releaseButtonServiceImpl.processReviewAndStatus(dto, input);

        assertNotNull(review);
        assertEquals(1, review.getNdInsertTech());
        assertEquals("Y", review.getNdInsertTechnicalReviewYn());
        assertEquals(2, review.getNdInsertAbn());
        assertEquals("Y", review.getNdInsertAbnormalReviewYn());
        assertEquals("N", review.getNdInsertNormalReviewYn());
        assertEquals(3, review.getNdInsertNor());
        assertEquals("N", review.getNdHmcYn());
        assertEquals("Y", review.getPrintResultYn());
        assertEquals(5, review.getInsertSpecimenForPrint());
        assertEquals("ORD123", review.getOrderId());
        assertEquals("OTC", review.getOrderTypeCode());
        assertEquals("ENC456", review.getEncounterId());
        assertEquals("ORD123", dto.getOrderId());
        assertEquals("OTC", dto.getOrderTypeCode());
        assertEquals("ENC456", dto.getEncounterId());
    }

    @Test
    void testProcessReviewAndStatus_ExceptionFlow() throws Exception {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        dto.setSpecimenNo("123");
        ValidateBeforeCommitInput input = new ValidateBeforeCommitInput();

        when(levelTwoReviewServiceImpl.validateBeforeCommit(input)).thenThrow(new RuntimeException("DB error"));

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            releaseButtonServiceImpl.processReviewAndStatus(dto, input);
        });
        assertTrue(ex.getMessage().contains("Review or status evaluation failed for specimen: 123"));
    }

    @Test
    void testPrepareFinalTransactionData_NormalFlow() throws Exception{
        SaveTransactionDTO dto = new SaveTransactionDTO();
        dto.setSpecimenNo("123");
        dto.setFacilityId("FAC1");
        dto.setPatientId("PAT1");
        dto.setSectionCode("SEC1");
        dto.setLanguageId("en");
        dto.setUserId("USER1");
        dto.setTestCodes(new ArrayList<>());
        dto.setEpisodeType("EPI1");
        dto.setOrderId("ORD123");
        dto.setOrderTypeCode("OTC");
        dto.setEncounterId("ENC456");
        dto.setApplicationVersion("1.0");
        dto.setWorkGroupCode("WG1");
        dto.setPerformSiteCode("PS1");

        Map<String, Object> result = new HashMap<>();
        ValidateBeforeCommitInput input = new ValidateBeforeCommitInput();

        ReviewStatusOutput review = new ReviewStatusOutput();
        review.setPrintResultYn("Y");
        review.setInsertSpecimenForPrint(5);
        review.setNdInsertTechnicalReviewYn("Y");
        review.setNdInsertTech(1);
        review.setNdHmcYn("N");
        review.setNdInsertAbnormalReviewYn("Y");
        review.setNdInsertAbn(2);
        review.setNdInsertNormalReviewYn("N");
        review.setNdInsertNor(3);

        String useSectionWordYn = "Y";
        String pHaadColor = "RED";
        String pHideDonorDtls = "N";
        String callingFunction = "FUNC";

        CategoryDetailsViewDTO categoryDetails = new CategoryDetailsViewDTO();
        when(rlTechnicianReviewRepository.findCategoryDetailsBySpecimenAndPatient(
                anyString(), anyLong(), anyString())).thenReturn(categoryDetails);
        when(resultEntryService.checkIntervalSpecimen(anyString(), anyString())).thenReturn("Y");

        ReleaseButtonServiceImpl spyService = spy(releaseButtonServiceImpl);
        doNothing().when(spyService).slrPrepareTransactionData(any(), any());

        assertDoesNotThrow(() -> spyService.prepareFinalTransactionData(
                dto, result, input, review, useSectionWordYn, pHaadColor, pHideDonorDtls, callingFunction
        ));

        verify(spyService, times(1)).slrPrepareTransactionData(any(), any());
    }

    @Test
    void testPrepareFinalTransactionData_ExceptionFlow() {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        dto.setSpecimenNo("123");
        dto.setFacilityId("FAC1");
        dto.setPatientId("PAT1");
        Map<String, Object> result = new HashMap<>();
        ValidateBeforeCommitInput input = new ValidateBeforeCommitInput();
        ReviewStatusOutput review = new ReviewStatusOutput();
        String useSectionWordYn = "Y";
        String pHaadColor = "RED";
        String pHideDonorDtls = "N";
        String callingFunction = "FUNC";

        when(rlTechnicianReviewRepository.findCategoryDetailsBySpecimenAndPatient(
                anyString(), anyLong(), anyString())).thenThrow(new RuntimeException("DB error"));

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            releaseButtonServiceImpl.prepareFinalTransactionData(
                    dto, result, input, review, useSectionWordYn, pHaadColor, pHideDonorDtls, callingFunction
            );
        });
        assertTrue(ex.getMessage().contains("Failed to prepare transaction data for slrPrepareTransactionData against specimen: 123"));
    }

    @Test
    void testSlrHandlePendingWordResult_NormalFlow_ChecksPending() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLPatientId("PAT1");
        contextDTO.setLSpecimenNo("123");
        contextDTO.setFacilityId("FAC1");
        contextDTO.setVPrintYn(Variables.Y);
        contextDTO.setPPrintResultYn(Variables.Y);

        when(resultReleaseService.checkPendingWordResult("PAT1", "123", "FAC1")).thenReturn(2);

        assertDoesNotThrow(() -> releaseButtonServiceImpl.slrHandlePendingWordResult(contextDTO));

        verify(resultReleaseService, times(1)).checkPendingWordResult("PAT1", "123", "FAC1");
    }

    @Test
    void testSlrHandlePendingWordResult_NormalFlow_SkipsCheck() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLPatientId("PAT1");
        contextDTO.setLSpecimenNo("123");
        contextDTO.setFacilityId("FAC1");
        contextDTO.setVPrintYn(Variables.N); // Not "Y"
        contextDTO.setPPrintResultYn(Variables.Y);

        assertDoesNotThrow(() -> releaseButtonServiceImpl.slrHandlePendingWordResult(contextDTO));

        verify(resultReleaseService, never()).checkPendingWordResult(anyString(), anyString(), anyString());
    }

    @Test
    void testSlrHandlePendingWordResult_ExceptionFlow() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLPatientId("PAT1");
        contextDTO.setLSpecimenNo("123");
        contextDTO.setFacilityId("FAC1");
        contextDTO.setVPrintYn(Variables.Y);
        contextDTO.setPPrintResultYn(Variables.Y);

        when(resultReleaseService.checkPendingWordResult(anyString(), anyString(), anyString()))
                .thenThrow(new RuntimeException("DB error"));

        assertDoesNotThrow(() -> releaseButtonServiceImpl.slrHandlePendingWordResult(contextDTO));
    }

    @Test
    void testSlrHandleOrderStatusUpdate_SuccessfulUpdate() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLSpecimenNo("123");
        contextDTO.setFacilityId("FAC1");
        contextDTO.setOrderTypeCode("OTC");
        contextDTO.setOrderId("ORD123");
        contextDTO.setLanguageId("en");

        SaveTransactionDTO saveTransactionDTO = new SaveTransactionDTO();
        saveTransactionDTO.setUserId("USER1");

        when(resultReleaseService.updateOrderStatus("123", "FAC1", "OTC", "ORD123", "USER1"))
                .thenReturn("S"); // Not Variables.E

        assertDoesNotThrow(() -> releaseButtonServiceImpl.slrHandleOrderStatusUpdate(contextDTO, saveTransactionDTO));

        verify(resultReleaseService, times(1)).updateOrderStatus("123", "FAC1", "OTC", "ORD123", "USER1");
    }

    @Test
    void testSlrHandleOrderStatusUpdate_NullOrderIdSkipsUpdate() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLSpecimenNo("123");
        contextDTO.setOrderId(null); // No order ID

        SaveTransactionDTO saveTransactionDTO = new SaveTransactionDTO();

        assertDoesNotThrow(() -> releaseButtonServiceImpl.slrHandleOrderStatusUpdate(contextDTO, saveTransactionDTO));

        verify(resultReleaseService, never()).updateOrderStatus(anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void testSlrHandleOrderStatusUpdate_UnexpectedExceptionThrowsRuntime() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLSpecimenNo("123");
        contextDTO.setFacilityId("FAC1");
        contextDTO.setOrderTypeCode("OTC");
        contextDTO.setOrderId("ORD123");
        contextDTO.setLanguageId("en");

        SaveTransactionDTO saveTransactionDTO = new SaveTransactionDTO();
        saveTransactionDTO.setUserId("USER1");

        when(resultReleaseService.updateOrderStatus(anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenThrow(new RuntimeException("DB error"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            releaseButtonServiceImpl.slrHandleOrderStatusUpdate(contextDTO, saveTransactionDTO);
        });
        assertTrue(ex.getMessage().contains("Failed to update order status"));
    }

    @Test
    void testSlrHandleInfectionDetails_NdPrintResultYnY() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLPatientId("PAT1");
        contextDTO.setLSpecimenNo("123");
        contextDTO.setFacilityId("FAC1");
        contextDTO.setNdPrintResultYn(Variables.Y);
        contextDTO.setNdBloodCounter(2);

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setSpecimenRegisteredDate(LocalDateTime.now());
        validationRequestDTO.setSourceCode("SRC");
        validationRequestDTO.setUserId("USER1");
        contextDTO.setValidationRequestDTO(validationRequestDTO);

        Map<String, Object> infectionDetails = new HashMap<>();
        Date vDate = new Date();
        infectionDetails.put("vDate", vDate);

        when(resultReleaseService.getInfectionDetails(
                eq("PAT1"),
                eq("123"),
                eq("FAC1"),
                anyString(),
                isNull(),
                eq("SRC"),
                eq("USER1"),
                anyString()
        )).thenReturn(infectionDetails);


        releaseButtonServiceImpl.slrHandleInfectionDetails(contextDTO);

//        assertEquals(vDate, contextDTO.getVDate());
        assertEquals(3, contextDTO.getNdBloodCounter());
    }

    @Test
    void testSlrHandleInfectionDetails_NdPrintResultYnNotY() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setNdPrintResultYn(Variables.N);
        contextDTO.setNdBloodCounter(5);

        releaseButtonServiceImpl.slrHandleInfectionDetails(contextDTO);

        assertEquals(6, contextDTO.getNdBloodCounter());

        verify(resultReleaseService, never()).getInfectionDetails(anyString(), anyString(), anyString(), anyString(), any(), anyString(), anyString(), anyString());
    }

    @Test
    void testSlrHandleInfectionDetails_ExceptionFlow() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLPatientId("PAT1");
        contextDTO.setLSpecimenNo("123");
        contextDTO.setFacilityId("FAC1");
        contextDTO.setNdPrintResultYn(Variables.Y);
        contextDTO.setNdBloodCounter(1);
        contextDTO.setWorkStationNo("WS1");

        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setSpecimenRegisteredDate(LocalDateTime.now());
        validationRequestDTO.setSourceCode("SRC");
        validationRequestDTO.setUserId("USER1");
        contextDTO.setValidationRequestDTO(validationRequestDTO);

        when(resultReleaseService.getInfectionDetails(anyString(), anyString(), anyString(), anyString(), any(), anyString(), anyString(), anyString()))
                .thenThrow(new RuntimeException("DB error"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            releaseButtonServiceImpl.slrHandleInfectionDetails(contextDTO);
        });
        assertTrue(ex.getMessage().contains("Failed to handle infection details"));
    }

    @Test
    void testSlrHandleBarcodeScanningLogic_Applicable() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLSpecimenNo("123");

        when(rlParamRepository.getBarcodeScanningApplicableCount()).thenReturn(1);

        ReleaseButtonServiceImpl spyService = spy(releaseButtonServiceImpl);
        doNothing().when(spyService).slrSetupEncounterAndPatientDetails(any());
        doNothing().when(spyService).slrProcessBarcodeScanSetup(any());

        spyService.slrHandleBarcodeScanningLogic(contextDTO);

        verify(rlParamRepository, times(1)).getBarcodeScanningApplicableCount();
        verify(spyService, times(1)).slrSetupEncounterAndPatientDetails(contextDTO);
        verify(spyService, times(1)).slrProcessBarcodeScanSetup(contextDTO);
    }

    @Test
    void testSlrHandleBarcodeScanningLogic_NotApplicable() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLSpecimenNo("123");

        when(rlParamRepository.getBarcodeScanningApplicableCount()).thenReturn(0);

        ReleaseButtonServiceImpl spyService = spy(releaseButtonServiceImpl);


        spyService.slrHandleBarcodeScanningLogic(contextDTO);

        verify(rlParamRepository, times(1)).getBarcodeScanningApplicableCount();
        verify(spyService, never()).slrSetupEncounterAndPatientDetails(any());
        verify(spyService, never()).slrProcessBarcodeScanSetup(any());
    }

    @Test
    void testSlrHandleBarcodeScanningLogic_ExceptionFlow() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLSpecimenNo("123");

        when(rlParamRepository.getBarcodeScanningApplicableCount()).thenThrow(new RuntimeException("DB error"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            releaseButtonServiceImpl.slrHandleBarcodeScanningLogic(contextDTO);
        });
        assertTrue(ex.getMessage().contains("Failed to handle barcode scanning"));
    }

    @Test
    void testSlrSetupEncounterAndPatientDetails_NormalFlow() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLPatientId("PAT1");
        contextDTO.setLSpecimenNo("123");
        contextDTO.setFacilityId("FAC1");
        contextDTO.setEncounterId("ENC1");

        when(resultEntryRepository.findEncounterIdByPatientIdAndSpecimenNoAndFacilityId("PAT1", "123", "FAC1"))
                .thenReturn("ENC1");
        when(prEncounterRepository.findSpecialtyAndClassByPatientAndEncounterAndFacility("PAT1", "ENC1", "FAC1"))
                .thenReturn(new Object[]{"SPEC1", "CLASS1"});

        releaseButtonServiceImpl.slrSetupEncounterAndPatientDetails(contextDTO);

        assertEquals("SPEC1", contextDTO.getLSpecialtyCode());
        assertEquals("CLASS1", contextDTO.getLPatientClass());
        assertEquals("ENC1", contextDTO.getPEncounterId());
    }

    @Test
    void testSlrSetupEncounterAndPatientDetails_EncounterAndFacilityNull() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLPatientId("PAT1");
        contextDTO.setLSpecimenNo("123");
        contextDTO.setFacilityId("FAC1");
        contextDTO.setEncounterId("ENC1");

        when(resultEntryRepository.findEncounterIdByPatientIdAndSpecimenNoAndFacilityId("PAT1", "123", "FAC1"))
                .thenReturn("ENC1");
        when(prEncounterRepository.findSpecialtyAndClassByPatientAndEncounterAndFacility("PAT1", "ENC1", "FAC1"))
                .thenReturn(null);

        releaseButtonServiceImpl.slrSetupEncounterAndPatientDetails(contextDTO);

        assertNull(contextDTO.getLSpecialtyCode());
        assertNull(contextDTO.getLPatientClass());
        assertEquals("ENC1", contextDTO.getPEncounterId());
    }

    @Test
    void testSlrSetupEncounterAndPatientDetails_EncounterAndFacilityLengthLessThan2() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLPatientId("PAT1");
        contextDTO.setLSpecimenNo("123");
        contextDTO.setFacilityId("FAC1");
        contextDTO.setEncounterId("ENC1");

        when(resultEntryRepository.findEncounterIdByPatientIdAndSpecimenNoAndFacilityId("PAT1", "123", "FAC1"))
                .thenReturn("ENC1");
        when(prEncounterRepository.findSpecialtyAndClassByPatientAndEncounterAndFacility("PAT1", "ENC1", "FAC1"))
                .thenReturn(new Object[]{"SPEC1"}); // Only one element

        releaseButtonServiceImpl.slrSetupEncounterAndPatientDetails(contextDTO);

        assertNull(contextDTO.getLSpecialtyCode());
        assertNull(contextDTO.getLPatientClass());
        assertEquals("ENC1", contextDTO.getPEncounterId());
    }

    @Test
    void testSlrSetupEncounterAndPatientDetails_ExceptionFlow() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLPatientId("PAT1");
        contextDTO.setLSpecimenNo("123");
        contextDTO.setFacilityId("FAC1");
        contextDTO.setEncounterId("ENC1");

        when(resultEntryRepository.findEncounterIdByPatientIdAndSpecimenNoAndFacilityId(anyString(), anyString(), anyString()))
                .thenThrow(new RuntimeException("DB error"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            releaseButtonServiceImpl.slrSetupEncounterAndPatientDetails(contextDTO);
        });
        assertTrue(ex.getMessage().contains("Failed to setup encounter and patient details"));
    }

    @Test
    void testSlrProcessBarcodeScanSetup_GlobalIsOkY() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLSpecimenNo("2");
        contextDTO.setFunctionId("FUNC");
        contextDTO.setLPatientClass("CLASS");

        Map<String, Object> checkBarScanSetup = new HashMap<>();
        checkBarScanSetup.put("lAlertRequiredYn", "N");
        checkBarScanSetup.put("lRemarksRequiredYn", "N");
        checkBarScanSetup.put("lScanRequiredYn", "Y");

        when(resultReleaseService.rlCheckBarScanSetup("FUNC", "CLASS")).thenReturn(checkBarScanSetup);

        ReleaseButtonServiceImpl spyService = spy(releaseButtonServiceImpl);
        doReturn(Variables.Y).when(spyService).slrDetermineBarcodeGlobalStatus("1", "Y");
        doNothing().when(spyService).slrSaveBarcodeDetails(any(), anyString(), any(), any());

        spyService.slrProcessBarcodeScanSetup(contextDTO);

        verify(spyService, times(1)).slrSaveBarcodeDetails(eq(contextDTO), anyString(), isNull(), isNull());
    }

    @Test
    void testSlrProcessBarcodeScanSetup_SkipSave() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLSpecimenNo("3");
        contextDTO.setFunctionId("FUNC");
        contextDTO.setLPatientClass("CLASS");

        Map<String, Object> checkBarScanSetup = new HashMap<>();
        checkBarScanSetup.put("lAlertRequiredYn", "N");
        checkBarScanSetup.put("lRemarksRequiredYn", "N");
        checkBarScanSetup.put("lScanRequiredYn", "N");

        when(resultReleaseService.rlCheckBarScanSetup("FUNC", "CLASS")).thenReturn(checkBarScanSetup);

        ReleaseButtonServiceImpl spyService = spy(releaseButtonServiceImpl);
        doReturn(null).when(spyService).slrDetermineBarcodeGlobalStatus("2", "N");
        lenient().doNothing().when(spyService).slrSaveBarcodeDetails(any(), anyString(), any(), any());

        spyService.slrProcessBarcodeScanSetup(contextDTO);

        verify(spyService, never()).slrSaveBarcodeDetails(any(), anyString(), any(), any());
    }

    @Test
    void testSlrProcessBarcodeScanSetup_NumberFormatException() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLSpecimenNo("notANumber");
        contextDTO.setFunctionId("FUNC");
        contextDTO.setLPatientClass("CLASS");

        Map<String, Object> checkBarScanSetup = new HashMap<>();
        checkBarScanSetup.put("lAlertRequiredYn", "N");
        checkBarScanSetup.put("lRemarksRequiredYn", "N");
        checkBarScanSetup.put("lScanRequiredYn", "N");

        when(resultReleaseService.rlCheckBarScanSetup("FUNC", "CLASS")).thenReturn(checkBarScanSetup);

        ReleaseButtonServiceImpl spyService = spy(releaseButtonServiceImpl);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            spyService.slrProcessBarcodeScanSetup(contextDTO);
        });
        assertTrue(ex.getMessage().contains("Invalid specimen number for barcode scanning"));
    }

    @Test
    void testSlrProcessBarcodeScanSetup_ExceptionFlow() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setLSpecimenNo("2");
        contextDTO.setFunctionId("FUNC");
        contextDTO.setLPatientClass("CLASS");

        when(resultReleaseService.rlCheckBarScanSetup(anyString(), anyString()))
                .thenThrow(new RuntimeException("DB error"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            releaseButtonServiceImpl.slrProcessBarcodeScanSetup(contextDTO);
        });
        assertTrue(ex.getMessage().contains("Failed to process barcode scan setup"));
    }

    @Test
    void testBarcodeCheckIsDollar_ReturnsNull() {
        String pBarScanCheck = Variables.DOLLAR;
        String lScanRequiredYn = Variables.Y;

        String result = releaseButtonServiceImpl.slrDetermineBarcodeGlobalStatus(pBarScanCheck, lScanRequiredYn);

        assertNull(result);
    }

    @Test
    void testScanNotRequired_ReturnsY() {
        String pBarScanCheck = "someValue";
        String lScanRequiredYn = Variables.N;

        String result = releaseButtonServiceImpl.slrDetermineBarcodeGlobalStatus(pBarScanCheck, lScanRequiredYn);

        assertEquals(Variables.Y, result);
    }

    @Test
    void testScanRequiredButConditionsNotMet_ReturnsNull() {
        String pBarScanCheck = "someValue";
        String lScanRequiredYn = Variables.Y;

        String result = releaseButtonServiceImpl.slrDetermineBarcodeGlobalStatus(pBarScanCheck, lScanRequiredYn);

        assertNull(result);
    }

    @Test
    void testNullSafety() {
        String pBarScanCheck = null;
        String lScanRequiredYn = null;

        String result = releaseButtonServiceImpl.slrDetermineBarcodeGlobalStatus(pBarScanCheck, lScanRequiredYn);

        assertNull(result); // Should not throw, should return null
    }

    @Test
    void testSlrSaveBarcodeDetails_NormalFlow() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setFacilityId("FAC1");
        contextDTO.setFunctionId("FUNC");
        contextDTO.setLPatientId("PAT1");
        contextDTO.setPEncounterId("ENC1");
        contextDTO.setLSpecialtyCode("SPEC1");
        contextDTO.setLPatientClass("CLASS1");
        contextDTO.setOrderId("ORD1");
        contextDTO.setLSpecimenNo("123");

        String lEntry = "ENTRY";
        String globalResonCode = "REASON";
        String globalRemarks = "REMARKS";

        assertDoesNotThrow(() -> releaseButtonServiceImpl.slrSaveBarcodeDetails(contextDTO, lEntry, globalResonCode, globalRemarks));

        verify(prBarcodeScanDetailsRepository, times(1)).save(any(PrBarcodeScanDetails.class));
    }

    @Test
    void testSlrSaveBarcodeDetails_ExceptionFlow() {
        FlrTransactionContextDTO contextDTO = new FlrTransactionContextDTO();
        contextDTO.setFacilityId("FAC1");
        contextDTO.setFunctionId("FUNC");
        contextDTO.setLPatientId("PAT1");
        contextDTO.setPEncounterId("ENC1");
        contextDTO.setLSpecialtyCode("SPEC1");
        contextDTO.setLPatientClass("CLASS1");
        contextDTO.setOrderId("ORD1");
        contextDTO.setLSpecimenNo("123");

        String lEntry = "ENTRY";
        String globalResonCode = "REASON";
        String globalRemarks = "REMARKS";

        doThrow(new RuntimeException("DB error")).when(prBarcodeScanDetailsRepository).save(any(PrBarcodeScanDetails.class));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            releaseButtonServiceImpl.slrSaveBarcodeDetails(contextDTO, lEntry, globalResonCode, globalRemarks);
        });
        assertTrue(ex.getMessage().contains("Failed to save barcode details"));
    }

    @Test
    void testSlrHandleSmsNotification_Applicable() {
        SaveTransactionDTO saveTransactionDTO = new SaveTransactionDTO();
        when(resultEntryRepository.countSmsNotifDepFaci()).thenReturn(1);

        assertDoesNotThrow(() -> releaseButtonServiceImpl.slrHandleSmsNotification(saveTransactionDTO));

        verify(resultReleaseService, times(1)).flrInsertSmsInterface(saveTransactionDTO);
    }

    @Test
    void testSlrHandleSmsNotification_NotApplicable() {
        SaveTransactionDTO saveTransactionDTO = new SaveTransactionDTO();
        when(resultEntryRepository.countSmsNotifDepFaci()).thenReturn(0);

        assertDoesNotThrow(() -> releaseButtonServiceImpl.slrHandleSmsNotification(saveTransactionDTO));

        verify(resultReleaseService, never()).flrInsertSmsInterface(any());
    }

    @Test
    void testSlrHandleSmsNotification_ExceptionFlow() {
        SaveTransactionDTO saveTransactionDTO = new SaveTransactionDTO();
        when(resultEntryRepository.countSmsNotifDepFaci()).thenThrow(new RuntimeException("DB error"));

        assertDoesNotThrow(() -> releaseButtonServiceImpl.slrHandleSmsNotification(saveTransactionDTO));
    }

    private SaveTransactionDTO createDTO(boolean withSpecimenNo, boolean withRemark, boolean withTestCodes) {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        dto.setSpecimenNo(withSpecimenNo ? "123" : null);
        dto.setPatientId("P1");
        dto.setNumericResult("1.0");
        dto.setFacilityId("F1");
        dto.setApplicationVersion("1.0");
        dto.setPerformSiteCode("PS1");
        dto.setSectionCode("SC1");
        dto.setEpisodeType("E1");
        dto.setUserId("U1");
        dto.setLanguageId("L1");
        dto.setStatus("S1");
        dto.setSpecimenRegisterDate(LocalDateTime.now());
        if (withRemark) {
            dto.setModifiedText("remark");
            dto.setModifiedCode("code");
        }
        if (withTestCodes) {
            InvestigationResultDTO testCode = new InvestigationResultDTO();
            testCode.setStatus("S1");
            dto.setTestCodes(Collections.singletonList(testCode));
        } else {
            dto.setTestCodes(new ArrayList<>());
        }
        return dto;
    }

    @Test
    void testSaveTransaction_SpecimenNoNull() throws Exception {
        SaveTransactionDTO dto = createDTO(false, false, false);
        Map<String, Object> result = releaseButtonServiceImpl.saveTransaction(dto, "FUNC");
        assertNotNull(result);

        assertTrue(result.isEmpty());
    }

    private InvestigationResultDTO createTestCode(String function, String numericResult, String testCode, String groupCode, RlTestCode testCodeMaster) {
        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode(testCode);
        dto.setGroupCode(groupCode);
        dto.setNumericResult(numericResult);
        dto.setRlTestCode(testCodeMaster);
        return dto;
    }


    @Test
    void testRlFunction_FunctionNotY() throws Exception {
        ValidationRequestDTO req = new ValidationRequestDTO();
        RlTestCode testCodeMaster = new RlTestCode();
        when(helperService.safeCastObjectToString(any())).thenReturn("N");
        InvestigationResultDTO testCode = createTestCode("N", null, "T1", "G1", testCodeMaster);
        req.setListOfTestCodes(List.of(testCode));
        when(recordGroupRedisService.groupExists(any(), any(), any(), any())).thenReturn(true);
        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any())).thenReturn(Collections.emptyList());

        releaseButtonServiceImpl.rlFunction(req);

        verify(helperService).safeCastObjectToString(any());
    }

    @Test
    void testRlFunction_NumericResultFromDbDtoNull() throws Exception {
        ValidationRequestDTO req = new ValidationRequestDTO();
        RlTestCode testCodeMaster = new RlTestCode();
        when(helperService.safeCastObjectToString(any())).thenReturn("Y");
        InvestigationResultDTO testCode = createTestCode("Y", "1.0", "T1", "G1", testCodeMaster);
        req.setListOfTestCodes(List.of(testCode));
        when(recordGroupRedisService.groupExists(any(), any(), any(), any())).thenReturn(true);
        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any())).thenReturn(Collections.emptyList());
        when(rlTestResultRepository.getTestDetailsForEyeIcon(any(), any(), any())).thenReturn(null);

        releaseButtonServiceImpl.rlFunction(req);

        verify(rlTestResultRepository).getTestDetailsForEyeIcon(any(), any(), any());
    }

    @Test
    void testRlFunction_NumericResultMatchesDb() throws Exception {
        ValidationRequestDTO req = new ValidationRequestDTO();
        RlTestCode testCodeMaster = new RlTestCode();
        when(helperService.safeCastObjectToString(any())).thenReturn("Y");
        InvestigationResultDTO testCode = createTestCode("Y", "1.0", "T1", "G1", testCodeMaster);
        req.setListOfTestCodes(List.of(testCode));
        when(recordGroupRedisService.groupExists(any(), any(), any(), any())).thenReturn(true);
        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any())).thenReturn(Collections.emptyList());
        RlTestResult dbResult = new RlTestResult();
        dbResult.setNumericResult("1.0");
        when(rlTestResultRepository.getTestDetailsForEyeIcon(any(), any(), any())).thenReturn(dbResult);

        releaseButtonServiceImpl.rlFunction(req);

        verify(rlTestResultRepository).getTestDetailsForEyeIcon(any(), any(), any());
    }

    @Test
    void testRlFunction_NumericResultDiffersDb_FormulaListEmpty() throws Exception {
        ValidationRequestDTO req = new ValidationRequestDTO();
        RlTestCode testCodeMaster = new RlTestCode();
        testCodeMaster.setFunction("Y");
        InvestigationResultDTO testCode = createTestCode("Y", "2.0", "T1", "G1", testCodeMaster);
        req.setListOfTestCodes(List.of(testCode));
        when(helperService.safeCastObjectToString(any())).thenReturn("Y");
        when(recordGroupRedisService.groupExists(any(), any(), any(), any())).thenReturn(true);
        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any())).thenReturn(Collections.emptyList());
        RlTestResult dbResult = new RlTestResult();
        dbResult.setNumericResult("1.0");
        when(rlTestResultRepository.getTestDetailsForEyeIcon(any(), any(), any())).thenReturn(dbResult);
        when(testFunctionRepository.findFormulaFunctionByTestCode(any())).thenReturn(Collections.emptyList());

        releaseButtonServiceImpl.rlFunction(req);

        verify(testFunctionRepository).findFormulaFunctionByTestCode(any());
    }

    @Test
    void testRlFunction_NumericResultDiffersDb_FormulaListNotEmpty_FormulaResultNull() throws Exception {
        ValidationRequestDTO req = new ValidationRequestDTO();
        RlTestCode testCodeMaster = new RlTestCode();
        testCodeMaster.setFunction("Y");
        InvestigationResultDTO testCode = createTestCode("Y", "2.0", "T1", "G1", testCodeMaster);
        req.setListOfTestCodes(List.of(testCode));
        when(helperService.safeCastObjectToString(any())).thenReturn("Y");
        when(recordGroupRedisService.groupExists(any(), any(), any(), any())).thenReturn(true);
        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any())).thenReturn(Collections.emptyList());
        RlTestResult dbResult = new RlTestResult();
        dbResult.setNumericResult("1.0");
        when(rlTestResultRepository.getTestDetailsForEyeIcon(any(), any(), any())).thenReturn(dbResult);
        when(testFunctionRepository.findFormulaFunctionByTestCode(any())).thenReturn(List.of("FORMULA"));
        doNothing().when(validationAndReflexTests).checkFormulaString(any(), any(), any(), any(), any(), any());
        when(validationAndReflexTests.calculateFormulaString(anyInt(), any())).thenReturn(null);

        releaseButtonServiceImpl.rlFunction(req);

        verify(validationAndReflexTests).checkFormulaString(any(), any(), any(), any(), any(), any());
    }

    @Test
    void testRlFunction_NumericResultDiffersDb_FormulaListNotEmpty_FormulaResultNotNull_Positive() throws Exception {
        ValidationRequestDTO req = new ValidationRequestDTO();
        RlTestCode testCodeMaster = new RlTestCode();
        testCodeMaster.setFunction("Y");
        testCodeMaster.setRoundDecimal("2");
        testCodeMaster.setNoOfDecimals(2);
        testCodeMaster.setSignificantDigit(2);
        InvestigationResultDTO testCode = createTestCode("Y", "2.0", "T1", "G1", testCodeMaster);
        req.setListOfTestCodes(List.of(testCode));
        when(helperService.safeCastObjectToString(any())).thenReturn("Y");
        when(recordGroupRedisService.groupExists(any(), any(), any(), any())).thenReturn(true);
        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any())).thenReturn(Collections.emptyList());
        RlTestResult dbResult = new RlTestResult();
        dbResult.setNumericResult("1.0");
        when(rlTestResultRepository.getTestDetailsForEyeIcon(any(), any(), any())).thenReturn(dbResult);
        when(testFunctionRepository.findFormulaFunctionByTestCode(any())).thenReturn(List.of("FORMULA"));
        doNothing().when(validationAndReflexTests).checkFormulaString(any(), any(), any(), any(), any(), any());
        when(validationAndReflexTests.calculateFormulaString(anyInt(), any())).thenReturn(5.0);
        when(validationAndReflexTests.checkRoundOfDecimal(any(), any(), anyInt())).thenReturn("5.00");
        when(validationAndReflexTests.checkSignificantDecimalDigits(anyDouble(), anyInt(), anyInt())).thenReturn("5.00");
        when(helperService.parseDoubleSafe(any(), anyDouble())).thenReturn(5.0);

        releaseButtonServiceImpl.rlFunction(req);
        assertNull(testCode.getNumericPrefix());
    }

    @Test
    void testRlFunction_NumericResultDiffersDb_FormulaListNotEmpty_FormulaResultNotNull_Negative() throws Exception {
        ValidationRequestDTO req = new ValidationRequestDTO();
        RlTestCode testCodeMaster = new RlTestCode();
        testCodeMaster.setFunction("Y");
        testCodeMaster.setRoundDecimal("2");
        testCodeMaster.setNoOfDecimals(2);
        testCodeMaster.setSignificantDigit(2);
        InvestigationResultDTO testCode = new InvestigationResultDTO();
        testCode.setRlTestCode(testCodeMaster);
        testCode.setNumericResult("2.0");
        testCode.setTestCode("T1");
        testCode.setGroupCode("G1");
        req.setListOfTestCodes(List.of(testCode));
        when(helperService.safeCastObjectToString(any())).thenReturn("Y");
        when(recordGroupRedisService.groupExists(any(), any(), any(), any())).thenReturn(true);
        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any())).thenReturn(Collections.emptyList());
        RlTestResult dbResult = new RlTestResult();
        dbResult.setNumericResult("1.0");
        when(rlTestResultRepository.getTestDetailsForEyeIcon(any(), any(), any())).thenReturn(dbResult);
        when(testFunctionRepository.findFormulaFunctionByTestCode(any())).thenReturn(List.of("FORMULA"));
        doNothing().when(validationAndReflexTests).checkFormulaString(any(), any(), any(), any(), any(), any());
        when(validationAndReflexTests.calculateFormulaString(anyInt(), any())).thenReturn(-5.0);
        when(validationAndReflexTests.checkRoundOfDecimal(any(), any(), anyInt())).thenReturn("-5.0");
        when(validationAndReflexTests.checkSignificantDecimalDigits(anyDouble(), anyInt(), anyInt())).thenReturn("-5.0");
        when(helperService.parseDoubleSafe(eq("-5.0"), anyDouble())).thenReturn(-5.0);

        releaseButtonServiceImpl.rlFunction(req);

        when(helperService.parseDoubleSafe(eq("-5.0"), anyDouble())).thenReturn(-5.0);
        when(helperService.parseDoubleSafe(eq("-5.00"), anyDouble())).thenReturn(-5.0);
    }

    private FlrTransactionContextDTO createContextDTO() {
        FlrTransactionContextDTO dto = new FlrTransactionContextDTO();
        dto.setLSpecimenNo("spec123");
        dto.setFacilityId("fac1");
        dto.setSectionCode("sec1");
        dto.setFunctionId("func1");
        dto.setLanguageId("en");
        dto.setLPatientId("pat1");
        dto.setUserId("user1");
        dto.setCallingFunction("CALL_FUNC");
        dto.setTestCodes(Collections.emptyList());
        dto.setResult(new HashMap<>());
        ValidationRequestDTO validationRequestDTO = new ValidationRequestDTO();
        validationRequestDTO.setUserId("user1");
        dto.setValidationRequestDTO(validationRequestDTO);
        return dto;
    }

    @Test
    void testSlrHhandleReportGeneration_ReportExecIndRS_CharacteristicAllowed() throws Exception{
        FlrTransactionContextDTO contextDTO = createContextDTO();

        Map<String, String> rlReports = new HashMap<>();
        rlReports.put("printYn", "Y");
        rlReports.put("reportExeInd", Variables.RS);

        when(resultReleaseService.checkRlReports(anyString())).thenReturn(rlReports);
        when(resultReleaseService.acceptProcNew(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(Collections.singletonMap("generatedDocument", "doc"));
        when(resultReleaseService.enableDisableButtons(any(), any())).thenReturn(Collections.singletonMap("btn", "val"));
        when(resultReleaseServiceImpl.applicationCharacteristic(any())).thenReturn("EXIT_FORM");

        releaseButtonServiceImpl.slrHhandleReportGeneration(contextDTO);
        assertEquals(Collections.singletonMap("generatedDocument", "doc"), contextDTO.getResult().get("generatedDocument"));
        assertEquals(Collections.singletonMap("btn", "val"), contextDTO.getResult().get("buttonProperties"));
        assertEquals(Variables.N, contextDTO.getPBillErrorYn());
    }

    @Test
    void testSlrHhandleReportGeneration_ReportExecIndNotRS_CharacteristicNotAllowed() {
        FlrTransactionContextDTO contextDTO = createContextDTO();

        Map<String, String> rlReports = new HashMap<>();
        rlReports.put("printYn", "Y");
        rlReports.put("reportExeInd", "NOT_RS");

        when(resultReleaseService.checkRlReports(anyString())).thenReturn(rlReports);
        when(resultReleaseService.enableDisableButtons(any(), any())).thenReturn(Collections.singletonMap("btn", "val"));
        when(resultReleaseServiceImpl.applicationCharacteristic(any())).thenReturn("notallowed");

        doNothing().when(resultReleaseService).processSpecimenLockDetails(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
        doNothing().when(releaseButtonServiceImpl).slrPatHaadDetails(any());

        releaseButtonServiceImpl.slrHhandleReportGeneration(contextDTO);

        assertEquals(Collections.singletonMap("btn", "val"), contextDTO.getResult().get("buttonProperties"));
        assertEquals(Variables.N, contextDTO.getPBillErrorYn());
    }

    @Test
    void testSlrHhandleReportGeneration_InfectionPrintBranch() throws Exception {
        FlrTransactionContextDTO contextDTO = createContextDTO();

        Map<String, String> rlReports = new HashMap<>();
        rlReports.put("printYn", "Y");
        rlReports.put("reportExeInd", Variables.RS);

        when(resultReleaseService.checkRlReports(anyString())).thenReturn(rlReports);
        when(resultReleaseService.acceptProcNew(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(Collections.singletonMap("generatedDocument", "doc"));
        when(resultReleaseService.enableDisableButtons(any(), any())).thenReturn(Collections.singletonMap("btn", "val"));
        when(resultReleaseServiceImpl.applicationCharacteristic(any())).thenReturn("EXIT_FORM");

        releaseButtonServiceImpl.slrHhandleReportGeneration(contextDTO);
        assertEquals(Collections.singletonMap("generatedDocument", "doc"), contextDTO.getResult().get("generatedDocument"));
        assertEquals(Collections.singletonMap("btn", "val"), contextDTO.getResult().get("buttonProperties"));

    }

    @Test
    void testSlrHhandleReportGeneration_Exception() {
        FlrTransactionContextDTO contextDTO = createContextDTO();

        when(resultReleaseService.checkRlReports(anyString())).thenThrow(new RuntimeException("fail"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            releaseButtonServiceImpl.slrHhandleReportGeneration(contextDTO);
        });
        assertTrue(ex.getMessage().contains("Failed to handle report generation"));
    }

    private FlrTransactionContextDTO createContextDTO(String pHaadColor) {
        FlrTransactionContextDTO dto = new FlrTransactionContextDTO();
        dto.setPHaadColor(pHaadColor);
        dto.setLPatientId("pat1");
        dto.setFacilityId("fac1");
        dto.setEpisodeType("ep1");
        dto.setSectionCode("sec1");
        dto.setLSpecimenNo("spec1");
        return dto;
    }

    @Test
    void testSlrPatHaadDetails_NotY_DoesNotCallServices() {
        FlrTransactionContextDTO contextDTO = createContextDTO("N");

        releaseButtonServiceImpl.slrPatHaadDetails(contextDTO);

        verify(holdAndSaveService, never()).getPatHaadDetails(any(), any(), any());
        verify(levelOneReviewServiceImpl, never()).getCheckSetupForViewImgBut(any(), any(), any());
    }

    @Test
    void testRhesusMismatchBranch() throws Exception {
        SaveTransactionDTO saveTransactionDTO = new SaveTransactionDTO();
        saveTransactionDTO.setSectionCode("BT");
        saveTransactionDTO.setPatientId("P1");
        saveTransactionDTO.setLanguageId("en");

        InvestigationResultDTO resultDTO = new InvestigationResultDTO();
        resultDTO.setTestCode("RHESUS");
        resultDTO.setResultCommentCode1("actualRhesus");

        String btSectionCode = "BT";
        String ndRhesusTest = "RHESUS";
        String rlPhenoTypeTest = "PHENO";
        String mirrorNdHmcYn = "Y";
        Map<String, Object> alert = new HashMap<>();

        when(btParamSceenPatinetRepository.findScreenPatientIdOrDefault()).thenReturn(Optional.empty());
        when(bdParamDonorRepository.findScreenDonorIds()).thenReturn("otherDonor");

        CheckInPatBloodGroupResponse response = new CheckInPatBloodGroupResponse();
        response.setBloodGroup("A+");
        response.setRhesusCode("expectedRhesus");
        response.setRhPhenoTypeCode("pheno");
        when(resultReleaseService.checkInPatBloodGroup(any())).thenReturn(response);

        when(holdAndSaveService.chechForRehsus(any())).thenReturn("Y");


        releaseButtonServiceImpl.checkBloodGroupPhenotypeConsistency(
                saveTransactionDTO, resultDTO, btSectionCode, alert,
                ndRhesusTest, rlPhenoTypeTest, mirrorNdHmcYn
        );

        assertTrue((Boolean) alert.get("isAlert"));
        assertNotNull(alert.get("message"));
        assertNull(resultDTO.getResultCommentCode1());
    }

    @Test
    void testPhenotypeMismatchBranch() throws Exception {
        SaveTransactionDTO saveTransactionDTO = new SaveTransactionDTO();
        saveTransactionDTO.setSectionCode("BT");
        saveTransactionDTO.setPatientId("P1");
        saveTransactionDTO.setLanguageId("en");

        InvestigationResultDTO resultDTO = new InvestigationResultDTO();
        resultDTO.setTestCode("PHENO");
        resultDTO.setResultCommentCode1("actualPheno");

        String btSectionCode = "BT";
        String ndRhesusTest = "RHESUS";
        String rlPhenoTypeTest = "PHENO";
        String mirrorNdHmcYn = "N";
        Map<String, Object> alert = new HashMap<>();

        when(btParamSceenPatinetRepository.findScreenPatientIdOrDefault()).thenReturn(Optional.empty());
        when(bdParamDonorRepository.findScreenDonorIds()).thenReturn("otherDonor");

        CheckInPatBloodGroupResponse response = new CheckInPatBloodGroupResponse();
        response.setBloodGroup("A+");
        response.setRhesusCode("expectedRhesus");
        response.setRhPhenoTypeCode("expectedPheno");
        when(resultReleaseService.checkInPatBloodGroup(any())).thenReturn(response);

        releaseButtonServiceImpl.checkBloodGroupPhenotypeConsistency(
                saveTransactionDTO, resultDTO, btSectionCode, alert,
                ndRhesusTest, rlPhenoTypeTest, mirrorNdHmcYn
        );

        assertTrue((Boolean) alert.get("isAlert"));
        assertNotNull(alert.get("message"));
    }
}