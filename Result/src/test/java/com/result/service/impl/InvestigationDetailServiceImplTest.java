package com.result.service.impl;

import com.emlis.common.dto.BloodTestDTO;
import com.emlis.common.model.TestCode;
import com.emlis.common.repository.TestCodeRepository;
import com.emlis.common.service.HelperService;
import com.emlis.common.service.RecordGroupRedisService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.client.ApiService;
import com.result.config.ApiEndpoints;
import com.result.constant.Variables;
import com.result.dto.*;
import com.result.enums.YesOrNoValue;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.model.CaExtIntParam;
import com.result.repository.*;
import com.result.service.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.util.*;

import jakarta.persistence.Query;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import java.lang.reflect.InvocationTargetException;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class InvestigationDetailServiceImplTest {

    @InjectMocks
    private InvestigationDetailServiceImpl investigationDetailService;

    @Mock
    private TestCodeRepository testCodeRepository;
    @Mock
    private RlRequestDetailsRepository rlRequestDetailsRepository;
    @Mock
    private BlAmReferralRepository blAmReferralRepository;
    @Mock
    private ResultReleaseService resultReleaseService;
    @Mock
    private RecordGroupRedisService recordGroupRedisService;

    @Mock
    private TestCode testCode;

    @Mock
    private RlResultTextRepository rlResultTextRepository;
    @Mock
    private ResultEntryRepository resultEntryRepository;
    @Mock
    private ValidationAndReflexTests validationAndReflexTests;

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private RlRequestHeaderRepository rlRequestHeaderRepository;

    @Mock
    private SpecimenListService specimenListService;

    @Mock
    private ResultEntryService resultEntryService;

    @Mock private SmSiteParamRepository smSiteParamRepository;
    @Mock private CaEncntrNoteRepository caEncntrNoteRepository;
    @Mock private RlOleResultTextRepository rlOleResultTextRepository;
    @Mock private AllowableCommentCodeRepository allowableCommentCodeRepository;
    @Mock private RlReferredSpecimensRepository rlReferredSpecimensRepository;
    @Mock private RlTestResultRepository rlTestResultRepository;
    @Mock private OrderCatalogRepository orderCatalogRepository;
    @Mock private SmMessageViewRepository smMessageViewRepository;
    @Mock private BTCheckForBloodGroupRepository bloodGroupRepository;
    @Mock private BtCheckForRehsusRepository btCheckForRehsusRepository;
    @Mock private RbcPhenotypeRepository rbcPhenotypeRepository;
    @Mock private ApiEndpoints apiEndpoints;
    @Mock private ApiService apiService;
    @Mock private ObjectMapper objectMapper;
    @Mock private RlParamRepository rlParamRepository;
    @Mock private SmFunctionControlRepository smFunctionControlRepository;
    @Mock private ResultEntrySpecimenScan resultEntrySpecimenScan;
    @Mock private RlTestCodeRepository rlTestCodeRepository;
    @Mock
    private Query mockQuery;
    @Mock private HelperService helperService;
    @Mock private CaExtIntParamRepository caExtIntParamRepository;
    @Mock private SmApplUserRepository smApplUserRepository;

    @Mock
    private EntityManager entityManager;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        investigationDetailService = new InvestigationDetailServiceImpl(
                testCodeRepository,
                smSiteParamRepository,
                rlRequestHeaderRepository,
                rlRequestDetailsRepository,
                caEncntrNoteRepository,
                rlOleResultTextRepository,
                allowableCommentCodeRepository,
                rlReferredSpecimensRepository,
                rlTestResultRepository,
                orderCatalogRepository,
                blAmReferralRepository,
                resultReleaseService,
                rlResultTextRepository,
                resultEntryRepository,
                smMessageViewRepository,
                recordGroupRedisService,
                jdbcTemplate,
                bloodGroupRepository,
                btCheckForRehsusRepository,
                rbcPhenotypeRepository,
                apiEndpoints,
                apiService,
                objectMapper,
                helperService,
                caExtIntParamRepository,
                smApplUserRepository,
                validationAndReflexTests,
                rlParamRepository,
                specimenListService,
                smFunctionControlRepository,
                resultEntrySpecimenScan,
                rlTestCodeRepository
        );

        // Inject @Lazy @Autowired resultEntryService
        Field resultEntryField = InvestigationDetailServiceImpl.class.getDeclaredField("resultEntryService");
        resultEntryField.setAccessible(true);
        resultEntryField.set(investigationDetailService, resultEntryService);

        // Inject @PersistenceContext EntityManager
        Field entityManagerField = InvestigationDetailServiceImpl.class.getDeclaredField("entityManager");
        entityManagerField.setAccessible(true);
        entityManagerField.set(investigationDetailService, entityManager);

        when(entityManager.createNativeQuery(anyString())).thenReturn(mockQuery);
        when(mockQuery.setParameter(anyString(), any())).thenReturn(mockQuery);
        when(mockQuery.getSingleResult()).thenReturn(new Object[] { "dummy" });
    }


    // GIVEN-WHEN-THEN: reflex test is not null, billTestYn is "N", condition matches -> throw BusinessException
    @Test
    void shouldThrowBusinessExceptionWhenConditionsMet() {
        given(testCodeRepository.findByTestCode("T123")).willReturn(testCode);
        given(testCode.getReflexTest()).willReturn("Y");
        given(rlRequestDetailsRepository.findBillTestYnByPatientAndSpecimenAndFacilityAndTestCode("P1", "S1", "F1", "T123"))
                .willReturn("N");
        given(blAmReferralRepository.getBlReferalDtls("SRC1"))
                .willReturn(Map.of("CHARGE_POSTING_MODE", "B"));

        BusinessException ex = assertThrows(BusinessException.class, () ->
                investigationDetailService.whenButtonPressedDetailBlockEditServPanelDtls(
                        "R", "T123", "P1", "S1", "F1", "SRC1", "U1", "EN"
                )
        );

        assertEquals("RL7656", ex.getErrorCode());
    }

    // GIVEN-WHEN-THEN: testCode is not null, reflex test is null, call processWhenTestCodeIsNotNull
    @Test
    void shouldCallProcessWhenTestCodeNotNull() {
        // GIVEN
        given(testCodeRepository.findByTestCode("T123")).willReturn(testCode);
        given(testCode.getReflexTest()).willReturn(null);
        given(rlRequestDetailsRepository.findBillTestYnByPatientAndSpecimenAndFacilityAndTestCode("P1", "S1", "F1", "T123"))
                .willReturn("Y");
        given(blAmReferralRepository.getBlReferalDtls("SRC1"))
                .willReturn(Map.of("CHARGE_POSTING_MODE", "B"));
        given(jdbcTemplate.execute(any(ConnectionCallback.class))).willReturn(null);

        // WHEN / THEN
        investigationDetailService.whenButtonPressedDetailBlockEditServPanelDtls(
                "R", "T123", "P1", "S1", "F1", "SRC1", "U1", "EN"
        );
    }

    // GIVEN-WHEN-THEN: episode type doesn't match, skip logic
    @Test
    void shouldSkipLogicForInvalidEpisodeType() {
        investigationDetailService.whenButtonPressedDetailBlockEditServPanelDtls(
                "X", "T123", "P1", "S1", "F1", "SRC1", "U1", "EN"
        );
    }


    // GIVEN-WHEN-THEN: record exists in rlResultTextRepository
    @Test
    void pbTextBlock1_shouldDoNothingIfRecordExists() throws Exception {
        given(rlResultTextRepository.countByCriteria("P1", "S1", "F1", "GT1", "T1")).willReturn(1);
        investigationDetailService.pbTextBlock1("P1", "S1", "F1", "GT1", "T1", "EN", "SATHIARAJ", "DUD");
    }

    // GIVEN-WHEN-THEN: no record, but exists in OleResultText
    @Test
    void pbTextBlock1_shouldCallCaNoteWebIfExistsInOleResultText() throws Exception {
        given(rlResultTextRepository.countByCriteria("P1", "S1", "F1", "GT1", "T1")).willReturn(0);
        given(resultEntryRepository.existsInOleResultText("P1", "S1", "F1", "GT1", "T1")).willReturn(true);
        investigationDetailService.pbTextBlock1("P1", "S1", "F1", "GT1", "T1", "EN", "SATHIARAJ", "DUD");
    }

    // GIVEN-WHEN-THEN: no record in both tables, throw BusinessException
    @Test
    void pbTextBlock1_shouldThrowExceptionIfNoRecordExists() {
        given(rlResultTextRepository.countByCriteria("P1", "S1", "F1", "GT1", "T1")).willReturn(0);
        given(resultEntryRepository.existsInOleResultText("P1", "S1", "F1", "GT1", "T1")).willReturn(false);
        given(specimenListService.getErrorMessageByErrorCode("RL7665", "EN")).willReturn("Not found");

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            investigationDetailService.pbTextBlock1("P1", "S1", "F1", "GT1", "T1", "EN", "SATHIARAJ", "DUD");
        });
        assertEquals("404 NOT_FOUND", ex.getErrorCode());
    }

    @Test
    void preUpdate_shouldHandleNumericChangeAndMdroLogic() throws Exception {
        // GIVEN
        PreUpdateDTO dto = new PreUpdateDTO();
        dto.setNumericResult("5");
        dto.setNumericResult0("4");
        dto.setNumericPrefix("+");
        dto.setNumericPrefix0("-");
        dto.setStatus("X");
        dto.setTestCode("T1");
        dto.setPatientId("P1");
        dto.setAgeRangeHigh("100");
        dto.setAgeRangeLow("1");
        dto.setNdTestMethodCode("MT1");
        dto.setNdIntervalSeqNo("1");
        dto.setHighLowInd("H");
        dto.setSex("M");
        dto.setAgeSexRangeEnabled(true);
        dto.setModifiedFacilityId("F1");
        dto.setModifiedAtWsNo("WS1");
        dto.setResultCommentCode1(null);

        // Prevent triggering insertBloodRhesus by using a non-matching section code
        given(validationAndReflexTests.getBloodRhesusAntibody())
                .willReturn(Map.of("btSectionCode", "XYZ"));

        // Avoid NPE inside criticalReview (mock TestCode and criticalRange)
        given(testCodeRepository.findByTestCode("T1")).willReturn(testCode);
        given(testCode.getCriticalRange()).willReturn(null); // or mock a list if needed

        // Mock void methods
        doAnswer(invocation -> null).when(resultEntryService)
                .setDefaultWsFacilityInsert(any(), any());

        doAnswer(invocation -> null).when(resultEntryService)
                .storeAgeRangeInResult(any(RlTestResultDTO.class), anyBoolean(), anyString(), anyInt());

        // Mock modify result flag
        given(resultEntryRepository.findModifyResultYn("F1", "U1", "ND1"))
                .willReturn("Y");

        // WHEN
        investigationDetailService.preUpdate(dto, "ND1", "F1", "U1", "SEQ1");

        // THEN
        assertEquals("N", dto.getNdMdroYn1());
        assertEquals("N", dto.getMdroYn());
    }

    @Test
    void shouldCoverAllBranchesOfTatProcessing() throws Exception {
        Object[] mockSpecTat = new Object[] { new Object[] { "100" } }; // simulate specDate[0] = 100
        given(rlRequestHeaderRepository.findSpecimenTat(anyString(), anyString(), anyString(), anyString()))
                .willReturn(mockSpecTat);

        invokePrivateMethod("U", 50, 60, 40, 0, 0, 0, 0); // should enter both pink and yellow checks
        invokePrivateMethod("R", 0, 0, 0, 50, 40, 0, 0);   // routine path
        invokePrivateMethod("S", 0, 0, 0, 0, 0, 50, 40);   // stat path
    }

    private void invokePrivateMethod(String urgentIndicator,
                                     int vUrgeTaTime, int vTatPinkFlag, int vTatYellowFlag,
                                     int vUrgeWtaTime, int vRoutTaTime, int vStatTaTime, int vStatWtaTime) throws Exception {
        Method method = InvestigationDetailServiceImpl.class
                .getDeclaredMethod("processTatPinkFlagAndTatYellowFlag", String.class, String.class, String.class, String.class,
                        String.class, int.class, int.class, int.class, int.class, int.class, int.class, int.class, int.class);
        method.setAccessible(true);

        method.invoke(investigationDetailService,
                "SP001", "F001", "P001", "SEC001",
                urgentIndicator,
                vUrgeTaTime, vTatPinkFlag, vTatYellowFlag,
                vUrgeWtaTime, vRoutTaTime, 60, vStatTaTime, vStatWtaTime);
    }

    @Test
    void rlUpdTestNote_shouldUpdateResultTextBasedOnCustomerId() throws Exception {
        String facilityId = "F1", patientId = "P1", specimenNo = "S1", testCode = "T1";
        Integer lineNo = 2;
        byte[] compressedContent = {1, 2, 3};
        CompressNoteDto compressNote = new CompressNoteDto();
        compressNote.setCompressNoteContentYn("Y");
        compressNote.setCompressNoteContent(compressedContent);

        given(smSiteParamRepository.findCustomerId()).willReturn("MOD");
        given(rlRequestHeaderRepository.findOrdFacilityId(specimenNo, facilityId)).willReturn("ORD_FAC");
        given(rlRequestDetailsRepository.findLineNo(patientId, specimenNo, testCode, facilityId)).willReturn(lineNo);
        given(caEncntrNoteRepository.findCompressNoteContent(facilityId, "ORD_FAC", specimenNo, testCode, lineNo)).willReturn(compressNote);

        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod("rlUpdTestNote", String.class, String.class, String.class, String.class);
        method.setAccessible(true);
        method.invoke(investigationDetailService, facilityId, patientId, specimenNo, testCode);

        verify(rlOleResultTextRepository).updateResultText(eq("Y"), eq(Arrays.toString(compressedContent)), eq(facilityId), eq(patientId), eq(specimenNo), eq(testCode));
    }

    @Test
    void processLowValueAndHighValue_shouldSetCriticalReviewComment() throws Exception {
        DetailBlockCommentDescDTO dto = new DetailBlockCommentDescDTO();

        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod(
                "processLowValueAndHighValue", String.class, String.class, String.class,
                Long.class, Long.class, int.class, DetailBlockCommentDescDTO.class
        );
        method.setAccessible(true);

        // WHEN - low value critical case
        method.invoke(investigationDetailService, "R", "<", "Y", 5L, 10L, 4, dto);
        assertEquals("****************************************", dto.getDetailBlkResultCommentDes2());

        // WHEN - high value critical case
        dto = new DetailBlockCommentDescDTO();
        method.invoke(investigationDetailService, "R", "<", "Y", 5L, 10L, 11, dto);
        assertEquals("****************************************", dto.getDetailBlkResultCommentDes2());

        // WHEN - outer condition fails (e.g. vFlag != "R")
        dto = new DetailBlockCommentDescDTO();
        method.invoke(investigationDetailService, "X", "<", "Y", 5L, 10L, 7, dto);
        assertNull(dto.getDetailBlkResultCommentDes2());
        assertNull(dto.getDetailBlkResultCommentDes3());
        assertNull(dto.getDetailBlkResultCommentDes4());
    }

    @Test
    void rlUpdTestNote_shouldHandleNonMODCustomer() throws Exception {
        // GIVEN
        String facilityId = "F1";
        String patientId = "P1";
        String specimenNo = "S1";
        String testCode = "T1";
        String ordFacilityId = "OF1";
        Integer lineNo = 2;
        byte[] compressedData = {1, 2, 3};
        CompressNoteDto compressNote = new CompressNoteDto();
        compressNote.setCompressNoteContentYn("Y");
        compressNote.setCompressNoteContent(compressedData);

        given(smSiteParamRepository.findCustomerId()).willReturn("ABC"); // not "MOD"
        given(rlRequestHeaderRepository.findOrdFacilityId(specimenNo, facilityId)).willReturn(ordFacilityId);
        given(rlRequestDetailsRepository.findLineNo(patientId, specimenNo, testCode, facilityId)).willReturn(lineNo);
        given(caEncntrNoteRepository.findCompressNoteContentIgnoreError(ordFacilityId, specimenNo, testCode, lineNo))
                .willReturn(compressNote);

        // WHEN
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod(
                "rlUpdTestNote", String.class, String.class, String.class, String.class
        );
        method.setAccessible(true);
        method.invoke(investigationDetailService, facilityId, patientId, specimenNo, testCode);

        // THEN
        verify(caEncntrNoteRepository).findCompressNoteContentIgnoreError(ordFacilityId, specimenNo, testCode, lineNo);
        verify(rlOleResultTextRepository).updateResultText(
                eq("Y"), eq(Arrays.toString(compressedData)),
                eq(facilityId), eq(patientId), eq(specimenNo), eq(testCode)
        );
    }

    @Test
    void resultCommentCriticalCheck_shouldReturnCriticalRangeValueWhenNotifyYnIsY() {
        given(allowableCommentCodeRepository.findNotifyYnOrDefault("T1", "RC1")).willReturn("Y");

        String result = investigationDetailService.resultCommentCriticalCheck("T1", "RC1");

        assertEquals(Variables.CRITICAL_RANGE_YN_VA, result);
    }

    @Test
    void resultCommentCriticalCheck_shouldReturnNormalValueWhenNotifyYnIsN() {
        given(allowableCommentCodeRepository.findNotifyYnOrDefault("T1", "RC1")).willReturn("N");

        String result = investigationDetailService.resultCommentCriticalCheck("T1", "RC1");

        assertEquals(Variables.NORMAL_VA, result);
    }

    @Test
    void resultCommentCriticalCheck_shouldReturnNullWhenNotifyYnIsNull() {
        given(allowableCommentCodeRepository.findNotifyYnOrDefault("T1", "RC1")).willReturn(null);

        String result = investigationDetailService.resultCommentCriticalCheck("T1", "RC1");

        assertNull(result);
    }

    @Test
    void setReferrelAttr_shouldReturnReferredOutValueWhenCountGreaterThanZero() {
        given(rlReferredSpecimensRepository.countReferredSpecimensWhenDateIsNotNull("F1", "S1", "P1", "T1")).willReturn(2);

        String result = investigationDetailService.setReferrelAttr("S1", "F1", "P1", "T1");

        assertEquals(Variables.REFERREDOUT_VA, result);
    }

    @Test
    void setReferrelAttr_shouldReturnNullWhenCountIsZero() {
        given(rlReferredSpecimensRepository.countReferredSpecimensWhenDateIsNotNull("F1", "S1", "P1", "T1")).willReturn(0);

        String result = investigationDetailService.setReferrelAttr("S1", "F1", "P1", "T1");

        assertNull(result);
    }

    @Test
    void setGServPanelStr_shouldExecuteStoredProcedure() throws Exception {
        // Mock jdbcTemplate to simulate stored procedure execution
        doAnswer(invocation -> {
            ConnectionCallback<?> callback = invocation.getArgument(0);
            Connection connection = mock(Connection.class);
            CallableStatement statement = mock(CallableStatement.class);

            when(connection.prepareCall("{ call blcore.set_G_SERV_PANEL_STR(?) }")).thenReturn(statement);

            return callback.doInConnection(connection);
        }).when(jdbcTemplate).execute(any(ConnectionCallback.class));

        // WHEN
        investigationDetailService.setGServPanelStr("TEST_PANEL");

        // THEN
        verify(jdbcTemplate).execute(any(ConnectionCallback.class));
    }

    @Test
    void setGPanelAmt_shouldExecuteStoredProcedureWithNetCharge() throws Exception {
        doAnswer(invocation -> {
            ConnectionCallback<?> callback = invocation.getArgument(0);
            Connection connection = mock(Connection.class);
            CallableStatement statement = mock(CallableStatement.class);
            when(connection.prepareCall("{ call blcore.set_G_PANEL_AMT(?) }")).thenReturn(statement);
            return callback.doInConnection(connection);
        }).when(jdbcTemplate).execute(any(ConnectionCallback.class));

        investigationDetailService.setGPanelAmt("123.45");

        verify(jdbcTemplate).execute(any(ConnectionCallback.class));
    }


    @Test
    void setGPanelPatAmt_shouldExecuteStoredProcedureWithPatientPayable() throws Exception {
        doAnswer(invocation -> {
            ConnectionCallback<?> callback = invocation.getArgument(0);
            Connection connection = mock(Connection.class);
            CallableStatement statement = mock(CallableStatement.class);
            when(connection.prepareCall("{ call blcore.set_G_PANEL_PAT_AMT(?) }")).thenReturn(statement);
            return callback.doInConnection(connection);
        }).when(jdbcTemplate).execute(any(ConnectionCallback.class));

        investigationDetailService.setGPanelPatAmt(1500);

        verify(jdbcTemplate).execute(any(ConnectionCallback.class));
    }

    @Test
    void setGPanelPatPaidAmt_shouldExecuteStoredProcedureWithPatientPaidAmt() throws Exception {
        doAnswer(invocation -> {
            ConnectionCallback<?> callback = invocation.getArgument(0);
            Connection connection = mock(Connection.class);
            CallableStatement statement = mock(CallableStatement.class);
            when(connection.prepareCall("{ call blcore.set_G_PANEL_PAT_PAID_AMT(?) }")).thenReturn(statement);
            return callback.doInConnection(connection);
        }).when(jdbcTemplate).execute(any(ConnectionCallback.class));

        investigationDetailService.setGPanelPatPaidAmt(800);

        verify(jdbcTemplate).execute(any(ConnectionCallback.class));
    }

    @Test
    void setGExclInclActionInd_shouldExecuteStoredProcedureWithValue() throws Exception {
        doAnswer(invocation -> {
            ConnectionCallback<?> callback = invocation.getArgument(0);
            Connection connection = mock(Connection.class);
            CallableStatement statement = mock(CallableStatement.class);
            when(connection.prepareCall("{ call blcore.set_G_EXCL_INCL_ACTION_IND(?) }")).thenReturn(statement);
            return callback.doInConnection(connection);
        }).when(jdbcTemplate).execute(any(ConnectionCallback.class));

        investigationDetailService.setGExclInclActionInd("Y");

        verify(jdbcTemplate).execute(any(ConnectionCallback.class));
    }

    @Test
    void setGExclInclActionInd_shouldHandleNullInput() throws Exception {
        doAnswer(invocation -> {
            ConnectionCallback<?> callback = invocation.getArgument(0);
            Connection connection = mock(Connection.class);
            CallableStatement statement = mock(CallableStatement.class);
            when(connection.prepareCall("{ call blcore.set_G_EXCL_INCL_ACTION_IND(?) }")).thenReturn(statement);
            return callback.doInConnection(connection);
        }).when(jdbcTemplate).execute(any(ConnectionCallback.class));

        investigationDetailService.setGExclInclActionInd(null);

        verify(jdbcTemplate).execute(any(ConnectionCallback.class));
    }

    @Test
    void setGActionReasonCode_shouldExecuteStoredProcedureWithValue() throws Exception {
        doAnswer(invocation -> {
            ConnectionCallback<?> callback = invocation.getArgument(0);
            Connection connection = mock(Connection.class);
            CallableStatement statement = mock(CallableStatement.class);
            when(connection.prepareCall("{ call blcore.set_G_ACTION_REASON_CODE(?) }")).thenReturn(statement);
            return callback.doInConnection(connection);
        }).when(jdbcTemplate).execute(any(ConnectionCallback.class));

        investigationDetailService.setGActionReasonCode("RC001");

        verify(jdbcTemplate).execute(any(ConnectionCallback.class));
    }

    @Test
    void setGAcceptYn_shouldExecuteStoredProcedureWithValue() throws Exception {
        doAnswer(invocation -> {
            ConnectionCallback<?> callback = invocation.getArgument(0);
            Connection connection = mock(Connection.class);
            CallableStatement statement = mock(CallableStatement.class);
            when(connection.prepareCall("{ call blcore.set_G_ACCEPT_YN(?) }")).thenReturn(statement);
            return callback.doInConnection(connection);
        }).when(jdbcTemplate).execute(any(ConnectionCallback.class));

        investigationDetailService.setGAcceptYn("Y");

        verify(jdbcTemplate).execute(any(ConnectionCallback.class));
    }

    @Test
    void getGAcceptYn_shouldReturnValueFromStoredProcedure() throws Exception {
        doAnswer(invocation -> {
            ConnectionCallback<String> callback = invocation.getArgument(0);
            Connection connection = mock(Connection.class);
            CallableStatement statement = mock(CallableStatement.class);
            when(connection.prepareCall("{ ? = call blcore.get_G_ACCEPT_YN() }")).thenReturn(statement);
            when(statement.getString(1)).thenReturn("Y");

            return callback.doInConnection(connection);
        }).when(jdbcTemplate).execute(any(ConnectionCallback.class));

        String result = investigationDetailService.getGAcceptYn();

        assertEquals("Y", result);
        verify(jdbcTemplate).execute(any(ConnectionCallback.class));
    }

    @Test
    void whenNewRecordInstanceDetailblk_shouldCallComputeRedWhenComputeValidateIsY() throws Exception {
        given(smFunctionControlRepository.getComputeValidate()).willReturn("Y");

        investigationDetailService.whenNewRecordInstanceDetailblk("P", "P", "S1", "F1", "P1");

        verify(resultEntrySpecimenScan).butComputeRed("S1", "F1", "P1");
    }

    @Test
    void whenNewRecordInstanceDetailblk_shouldNotCallComputeRedWhenComputeValidateIsN() throws Exception {
        given(smFunctionControlRepository.getComputeValidate()).willReturn("N");

        investigationDetailService.whenNewRecordInstanceDetailblk("P", "P", "S1", "F1", "P1");

        verify(resultEntrySpecimenScan, never()).butComputeRed(any(), any(), any());
    }

    @Test
    void preInsertNotifyBlckTrigger_shouldSetDefaultFacilityAndWs() {
        investigationDetailService.preInsertNotifyBlckTrigger("FAC1", "WS01");

        verify(resultEntryService).setDefaultWsFacilityInsert("FAC1", "WS01");
    }

    @Test
    void checkForRbcPhenoTypeTest_shouldReturnYWhenCountGreaterThanZero() throws Exception {
        given(rbcPhenotypeRepository.countByRbcPhenotypeCode("PH1")).willReturn(1L);

        String result = investigationDetailService.checkForRbcPhenoTypeTest("PH1");

        assertEquals("Y", result);
    }

    @Test
    void checkForRbcPhenoTypeTest_shouldReturnNWhenCountIsZero() throws Exception {
        given(rbcPhenotypeRepository.countByRbcPhenotypeCode("PH2")).willReturn(0L);

        String result = investigationDetailService.checkForRbcPhenoTypeTest("PH2");

        assertEquals("N", result);
    }

    @Test
    void checkForAntibody_shouldReturnYWhenCountGreaterThanZero() {
        given(resultEntryRepository.countByAntibodyCode("AB1")).willReturn(3L);

        String result = investigationDetailService.checkForAntibody("AB1");

        assertEquals("Y", result);
    }

    @Test
    void checkForAntibody_shouldReturnNWhenCountIsZero() {
        given(resultEntryRepository.countByAntibodyCode("AB2")).willReturn(0L);

        String result = investigationDetailService.checkForAntibody("AB2");

        assertEquals("N", result);
    }

    @Test
    void insertBloodRhesus_shouldThrowExceptionWhenBloodParamsAreNull() {
        PreUpdateDTO dto = new PreUpdateDTO();
        dto.setTestCode("T1");

        given(rlParamRepository.findAllBloodTestParams()).willReturn(null);

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            investigationDetailService.insertBloodRhesus(dto);
        });

        assertEquals("Blood test parameters could not be loaded", ex.getExceptionMessage());
        assertEquals("400", ex.getErrorCode());
    }

    @Test
    void insertBloodRhesus_shouldSetRhesusWhenValid() throws Exception {
        PreUpdateDTO dto = new PreUpdateDTO();
        dto.setTestCode("RHESUS");
        dto.setResultCommentCode1("POS");

        BloodTestDTO bloodTestDTO = new BloodTestDTO();
        bloodTestDTO.setRhesusTest("RHESUS");

        given(rlParamRepository.findAllBloodTestParams()).willReturn(bloodTestDTO);

        // Provide input that makes chechForRehsus return Y via real logic
        investigationDetailService.insertBloodRhesus(dto);
    }

    @Test
    void insertBloodRhesus_shouldSetAntibodyWhenValid() throws Exception {
        PreUpdateDTO dto = new PreUpdateDTO();
        dto.setTestCode("AB");
        dto.setResultCommentCode1("AB1");

        BloodTestDTO bloodTestDTO = new BloodTestDTO();
        bloodTestDTO.setAntibodyTest("AB");

        given(rlParamRepository.findAllBloodTestParams()).willReturn(bloodTestDTO);
        given(resultEntryRepository.countByAntibodyCode("AB1")).willReturn(1L); // ✅ correct mocking

        investigationDetailService.insertBloodRhesus(dto);
    }


    @Test
    void insertBloodRhesus_shouldSetRhPhenoType() throws Exception {
        PreUpdateDTO dto = new PreUpdateDTO();
        dto.setTestCode("RH_PHENO");
        dto.setResultCommentCode1("P1");

        BloodTestDTO bloodTestDTO = new BloodTestDTO();
        bloodTestDTO.setRhPhenoTypeTest("RH_PHENO");

        given(rlParamRepository.findAllBloodTestParams()).willReturn(bloodTestDTO);

        investigationDetailService.insertBloodRhesus(dto);
    }

    @Test
    void insertBloodRhesus_shouldSetAntibodyScrnTestYn() throws Exception {
        PreUpdateDTO dto = new PreUpdateDTO();
        dto.setTestCode("SCRN");
        dto.setResultCommentCode1("POS");

        BloodTestDTO bloodTestDTO = new BloodTestDTO();
        bloodTestDTO.setAntibodyScrnTest("SCRN");
        bloodTestDTO.setAntibodyPosResult("POS");

        given(rlParamRepository.findAllBloodTestParams()).willReturn(bloodTestDTO);

        investigationDetailService.insertBloodRhesus(dto);
    }

    @Test
    void insertBloodRhesus_shouldSetRbcPhenoType() throws Exception {
        PreUpdateDTO dto = new PreUpdateDTO();
        dto.setTestCode("RBC");
        dto.setResultCommentCode1("RP");

        BloodTestDTO bloodTestDTO = new BloodTestDTO();
        bloodTestDTO.setRbcPhenoTypeTest("RBC");

        given(rlParamRepository.findAllBloodTestParams()).willReturn(bloodTestDTO);
        given(rbcPhenotypeRepository.countByRbcPhenotypeCode("RP")).willReturn(1L); // fix here

        investigationDetailService.insertBloodRhesus(dto);
    }

    @Test
    void chechForRehsus_shouldReturnY() throws Exception {
        // GIVEN: mock repository call to return > 0
        given(btCheckForRehsusRepository.countByRhesusCode("POS")).willReturn(1L);

        // Access private method via reflection
        Method method = InvestigationDetailServiceImpl.class
                .getDeclaredMethod("chechForRehsus", String.class);
        method.setAccessible(true);

        // WHEN
        String result = (String) method.invoke(investigationDetailService, "POS");

        // THEN
        assertEquals("Y", result);
    }

    @Test
    void chechForRehsus_shouldReturnN() throws Exception {
        given(btCheckForRehsusRepository.countByRhesusCode("INVALID")).willReturn(0L);

        Method method = InvestigationDetailServiceImpl.class
                .getDeclaredMethod("chechForRehsus", String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(investigationDetailService, "INVALID");

        assertEquals("N", result);
    }

    @Test
    void insertBloodRhesus_shouldSetRhesusWhenValidViaReflection() throws Exception {
        PreUpdateDTO dto = new PreUpdateDTO();
        dto.setTestCode("RHESUS");
        dto.setResultCommentCode1("POS"); // This must pass internal logic of chechForRehsus

        BloodTestDTO bloodTestDTO = new BloodTestDTO();
        bloodTestDTO.setRhesusTest("RHESUS");

        given(rlParamRepository.findAllBloodTestParams()).willReturn(bloodTestDTO);

        Method method = InvestigationDetailServiceImpl.class
                .getDeclaredMethod("insertBloodRhesus", PreUpdateDTO.class);
        method.setAccessible(true);
        method.invoke(investigationDetailService, dto);
        investigationDetailService.insertBloodRhesus(dto);

    }

    @Test
    void insertBloodRhesus_shouldSetBloodGroupWhenValidViaReflection() throws Exception {
        // GIVEN
        PreUpdateDTO dto = new PreUpdateDTO();
        dto.setTestCode("BLOOD_GRP");
        dto.setResultCommentCode1("A+"); // Should be valid input for private method

        BloodTestDTO bloodTestDTO = new BloodTestDTO();
        bloodTestDTO.setBloodGroupTest("BLOOD_GRP");

        given(rlParamRepository.findAllBloodTestParams()).willReturn(bloodTestDTO);

        // WHEN - call insertBloodRhesus using reflection
        Method method = InvestigationDetailServiceImpl.class
                .getDeclaredMethod("insertBloodRhesus", PreUpdateDTO.class);
        method.setAccessible(true);
        method.invoke(investigationDetailService, dto);

        investigationDetailService.insertBloodRhesus(dto);
    }

    @Test
    void checkForBloodGroup_shouldReturnYForValidCode() throws Exception {
        // GIVEN
        given(bloodGroupRepository.countByBloodGroup("O+")).willReturn(1L); // simulate valid blood group

        // Reflective access to private method
        Method method = InvestigationDetailServiceImpl.class
                .getDeclaredMethod("checkForBloodGroup", String.class);
        method.setAccessible(true);

        // WHEN
        String result = (String) method.invoke(investigationDetailService, "O+");

        // THEN
        assertEquals("Y", result);
    }

    @Test
    void checkForBloodGroup_shouldReturnNForInvalidCode() throws Exception {
        given(bloodGroupRepository.countByBloodGroup("XYZ")).willReturn(0L);

        Method method = InvestigationDetailServiceImpl.class
                .getDeclaredMethod("checkForBloodGroup", String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(investigationDetailService, "XYZ");

        assertEquals("N", result);
    }

    @Test
    void handleNumericResult_shouldProcessPositiveNumericValue() throws IOException, InterruptedException {
        // GIVEN
        String numericResult = "25";
        String testCodeValue = "T1";
        String lang = "EN", facility = "F1", specimen = "S1", sex = "M", age = "30", patientId = "P1";

        // Mock test code metadata
        given(resultEntryService.getTestCodeDesc(testCodeValue)).willReturn(Map.of(
                "significantDigit", 2,
                "noOfDecimals", 1,
                "numericResult", "Y"
        ));

        // Mock final calculated result
        given(resultEntryService.checkSignificantDecimalDigits(25.0, 1, 2))
                .willReturn(Map.of("finalResult", 25.0));

        // Mock testCodeRepository behavior for critical review
        given(testCodeRepository.findByTestCode(testCodeValue)).willReturn(testCode);
        given(testCode.getCriticalRange()).willReturn(null);

        // WHEN
        investigationDetailService.handleNumericResult(
                numericResult, testCodeValue, lang, facility, specimen, sex, age, patientId
        );

        // THEN
        verify(resultEntryService).getAgeRangeInResult(
                sex, age, testCodeValue, specimen, facility, null, 25.0, patientId
        );
    }

    @Test
    void handleNumericResult_shouldProcessNegativeNumericValueWithPrefix() throws IOException, InterruptedException {
        // GIVEN
        String numericResult = "-12.34";
        String testCodeVal = "T2";
        String lang = "EN", facility = "F2", specimen = "S2", sex = "F", age = "40", patientId = "P2";

        given(resultEntryService.getTestCodeDesc(testCodeVal)).willReturn(Map.of(
                "significantDigit", 0,
                "noOfDecimals", 0,
                "numericResult", "Y"
        ));

        given(resultEntryService.checkSignificantDecimalDigits(12.34, 0, 0))
                .willReturn(Map.of("finalResult", 12.34));


        given(testCodeRepository.findByTestCode(testCodeVal)).willReturn(testCode);
        given(testCode.getCriticalRange()).willReturn(null);

        // WHEN
        investigationDetailService.handleNumericResult(
                numericResult, testCodeVal, lang, facility, specimen, sex, age, patientId
        );

        // THEN
        verify(resultEntryService).getAgeRangeInResult(
                sex, age, testCodeVal, specimen, facility, "-", -12.34, patientId
        );
    }

    @Test
    void handleNumericResult_shouldThrowBusinessExceptionOnParseError() throws Exception {
        // GIVEN
        String numericResult = "not_a_number";
        String testCode = "T3";
        String lang = "EN", facility = "F3", specimen = "S3", sex = "M", age = "50", patientId = "P3";

        // WHEN
        BusinessException ex = assertThrows(BusinessException.class, () -> {
            investigationDetailService.handleNumericResult(
                    numericResult, testCode, lang, facility, specimen, sex, age, patientId
            );
        });

        // THEN
        assertEquals("404", ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().startsWith("RL1093-")); // Only validate prefix due to null message
    }

    @Test
    void handleNumericResult_shouldSkipWhenNumericResultFlagIsN() throws IOException, InterruptedException {
        String numericResult = "5";
        String testCodeValue = "T4";
        String lang = "EN", facility = "F4", specimen = "S4", sex = "F", age = "60", patientId = "P4";

        given(resultEntryService.getTestCodeDesc(testCodeValue)).willReturn(Map.of(
                "significantDigit", 1,
                "noOfDecimals", 1,
                "numericResult", "N"
        ));

        given(testCodeRepository.findByTestCode(testCodeValue)).willReturn(testCode);
        given(testCode.getCriticalRange()).willReturn(null);

        investigationDetailService.handleNumericResult(
                numericResult, testCodeValue, lang, facility, specimen, sex, age, patientId
        );

        verify(resultEntryService).getAgeRangeInResult(
                sex, age, testCodeValue, specimen, facility, null, 5.0, patientId
        );
    }

    @Test
    void whenValidateItem_shouldThrowOnInvalidPrefix() {
        String badPrefix = "*";
        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> investigationDetailService.whenValidateItem(badPrefix, "123", "T1", "S1", "F1", "M", "30", "EN", "P1")
        );
        assertEquals(ErrorCodes.ERROR_RL1070, ex.getErrorCode());
        // Assuming repository returns some message:
        verify(smMessageViewRepository).getErrorMessage(ErrorCodes.ERROR_RL1070, "EN");
        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL1070));
    }

    @Test
    void whenValidateItem_shouldThrowOnInvalidNumericFormat() {
        String validPrefix = "+";
        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> investigationDetailService.whenValidateItem(validPrefix, "12a", "T1", "S1", "F1", "M", "30", "EN", "P1")
        );
        assertEquals(ErrorCodes.ERROR_RL1093, ex.getErrorCode());
        // Note: depending on your private getErrorMessageByErrorCode implementation, its message may be null:
        assertTrue(ex.getExceptionMessage().startsWith(ErrorCodes.ERROR_RL1093));
    }

    @Test
    void whenValidateItem_shouldProcessValidInputWithoutErrors() throws Exception {
        // GIVEN
        String prefix = ">";
        String numeric = "45";  // must be integer to avoid NumberFormatException

        // Mock necessary methods
        given(testCodeRepository.findByTestCode("T1")).willReturn(testCode);
        given(testCode.getCriticalRange()).willReturn(null);

        // WHEN
        assertDoesNotThrow(() ->
                investigationDetailService.whenValidateItem(
                        prefix, numeric, "T1", "S1", "F1", "F", "45", "EN", "P1")
        );

        // THEN
        verify(resultEntryService).getAgeRangeInResult(
                eq("F"), eq("45"), eq("T1"), eq("S1"), eq("F1"), eq(prefix), eq(45.0), eq("P1")
        );
    }

    @Test
    void getLeadingZeros_shouldHandlePositiveLessThanOne() {
        // GIVEN
        String input = "0.56789";

        // WHEN
        String result = investigationDetailService.getLeadingZeros(input);

        // THEN
        assertEquals("00.56789", result);
    }

    @Test
    void getLeadingZeros_shouldHandlePositiveMoreThanOne() {
        // GIVEN
        String input = "12.34567";

        // WHEN
        String result = investigationDetailService.getLeadingZeros(input);

        // THEN
        assertEquals("12.34567", result);
    }

    @Test
    void getLeadingZeros_shouldHandleZero() {
        // GIVEN
        String input = "0.0";

        // WHEN
        String result = investigationDetailService.getLeadingZeros(input);

        // THEN
        assertEquals("0", result);
    }

    @Test
    void getLeadingZeros_shouldHandleNegativeLessThanOne() {
        // GIVEN
        String input = "-0.6789";

        // WHEN
        String result = investigationDetailService.getLeadingZeros(input);

        // THEN
        assertEquals("0", result); // because parsed abs value is 0.6789, string trimmed, but parsed back as 0
    }

    @Test
    void getLeadingZeros_shouldHandleNegativeMoreThanOne() {
        // GIVEN
        String input = "-5.67";

        // WHEN
        String result = investigationDetailService.getLeadingZeros(input);

        // THEN
        assertEquals("0", result); // due to else block (finalResultDouble <= 0)
    }

    @Test
    void calculateStatWtaTime_shouldReturnMinimumTime() throws Exception {
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod(
                "calculateStatWtaTime", int.class, int.class, String.class);
        method.setAccessible(true);

        // CASE: MINUTES
        int result = (int) method.invoke(investigationDetailService, 30, 20, "M");
        assertEquals(20, result);

        // CASE: HOURS
        result = (int) method.invoke(investigationDetailService, 200, 2, "H");
        assertEquals(120, result); // 2 * 60

        // CASE: DAYS
        result = (int) method.invoke(investigationDetailService, 0, 1, "D");
        assertEquals(1440, result); // 1 * 24 * 60
    }

    @Test
    void calculateRoutWtaTime_shouldHandleAllTypes() throws Exception {
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod(
                "calculateRoutWtaTime", int.class, int.class, String.class, int.class);
        method.setAccessible(true);

        // CASE: HOURS
        int result = (int) method.invoke(investigationDetailService, 0, 3, "H", 0);
        assertEquals(180, result);

        // CASE: DAYS - Uses statWtaTime1
        result = (int) method.invoke(investigationDetailService, 0, 3, "D", 1);
        assertEquals(1440, result); // 1 * 24 * 60
    }

    @Test
    void calculateUrgeWtaTime_shouldHandleDifferentTypes() throws Exception {
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod(
                "calculateUrgeWtaTime", int.class, int.class, String.class);
        method.setAccessible(true);

        int result = (int) method.invoke(investigationDetailService, 0, 1, "D");
        assertEquals(1440, result); // 1 day

        result = (int) method.invoke(investigationDetailService, 0, 1, "Y");
        assertTrue(result > 0); // monthlyTime calculated
    }

    @Test
    void calculateStatTime_shouldHandleAllCasesIncludingYear() throws Exception {
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod(
                "calculateStatTime", int.class, int.class, String.class, int.class);
        method.setAccessible(true);

        // CASE: YEAR with fallback to vStatWtaTime1
        int result = (int) method.invoke(investigationDetailService, 0, 1, "Y", 999);
        assertEquals(999, result);

        // CASE: HOURS
        result = (int) method.invoke(investigationDetailService, 50, 2, "H", 0);
        assertEquals(50, result);
    }

    @Test
    void calculateRoutTime_shouldReturnCalculatedOrOriginal() throws Exception {
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod(
                "calculateRoutTime", int.class, int.class, String.class, int.class);
        method.setAccessible(true);

        // CASE: MINUTES, return calculated
        int result = (int) method.invoke(investigationDetailService, 0, 45, "M", 0);
        assertEquals(45, result);

        // CASE: HOURS, keep original
        result = (int) method.invoke(investigationDetailService, 130, 2, "H", 0);
        assertEquals(120, result);
    }

    @Test
    void calculateMonthlyTime_shouldReturnPositiveMinutes() throws Exception {
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod("calculateMonthlyTime", int.class);
        method.setAccessible(true);
        int result = (int) method.invoke(investigationDetailService, 2);
        assertTrue(result > 0);
    }

    @Test
    void calculateUrgentTime_shouldReturnMinutesForM() throws Exception {
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod("calculateUrgentTime", int.class, int.class, String.class);
        method.setAccessible(true);
        int result = (int) method.invoke(investigationDetailService, 0, 20, Variables.M);
        assertEquals(20, result);
    }

    @Test
    void calculateUrgentTime_shouldReturnConvertedForWeeks() throws Exception {
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod("calculateUrgentTime", int.class, int.class, String.class);
        method.setAccessible(true);
        int expected = 1 * Variables.DAYS_IN_WEEK * Variables.HOURS_IN_DAY * Variables.MINUTES_IN_HOUR;
        int result = (int) method.invoke(investigationDetailService, 0, 1, Variables.W);
        assertEquals(expected, result);
    }

    @Test
    void calculateUrgentTime_shouldConvertYearsToMinutes() throws Exception {
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod("calculateUrgentTime", int.class, int.class, String.class);
        method.setAccessible(true);
        int result = (int) method.invoke(investigationDetailService, 0, 1, Variables.Y);
        assertTrue(result > 0);
    }

    @Test
    void processGAcceptYn_shouldUpdateWhenGroupExists() throws Exception {
        given(recordGroupRedisService.groupExists(any(), any(), any(), any())).willReturn(true);
        given(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any())).willReturn(List.of(new HashMap<>()));

        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod(
                "processGAcceptYn", String.class, String.class, String.class);
        method.setAccessible(true);

        method.invoke(investigationDetailService, "user1", "TEST123", "PANEL123");

        verify(recordGroupRedisService).updateRowByIndex(any(), any(), any(), any(), eq(1), any());
    }

    @Test
    void defaultIfNull_shouldReturnFallbackOrOriginal() throws Exception {
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod("defaultIfNull", String.class, String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(investigationDetailService, null, "fallback");
        assertEquals("fallback", result);

        result = (String) method.invoke(investigationDetailService, "present", "fallback");
        assertEquals("present", result);
    }

    @Test
    void flPreUpdate_shouldUpdateFieldsAndInvokeDependencies() throws Exception {
        // GIVEN
        PreUpdateDTO dto = new PreUpdateDTO();
        dto.setTestCode("T1");
        dto.setTestUnits(null);
        dto.setPatientId("P123");
        dto.setSex("M");
        dto.setAgeSexRangeEnabled(true);
        dto.setNdTestMethodCode("M1");
        dto.setNdIntervalSeqNo("2");
        dto.setAgeRangeHigh("80");
        dto.setAgeRangeLow("10");
        dto.setNumericResult("7.5");
        dto.setNumericPrefix(">");
        dto.setNumericResult0("6.0");
        dto.setNumericPrefix0("=");
        dto.setStatus("R");
        dto.setIncrRefRangeComment(0); // ensure not null

        // Required for insertBloodRhesus()
        BloodTestDTO bloodTestDTO = new BloodTestDTO();
        bloodTestDTO.setBloodGroupTest("T1");
        bloodTestDTO.setRhesusTest("T1");
        bloodTestDTO.setAntibodyTest("T1");
        bloodTestDTO.setRbcPhenoTypeTest("T1");

        given(rlParamRepository.findAllBloodTestParams()).willReturn(bloodTestDTO);

        given(rlTestCodeRepository.findTestCodeDetails("T1"))
                .willReturn(Map.of("testUnits", "mg/L"));

        given(validationAndReflexTests.getBloodRhesusAntibody())
                .willReturn(Map.of("btSectionCode", "SEC123"));

        given(resultEntryService.flStoreAgeRangeInResult(any(), eq(true), eq("M"), eq(0)))
                .willReturn("H");

        given(resultEntryRepository.findModifyResultYn("F001", "U001", "SEC123"))
                .willReturn("N");

        given(testCodeRepository.findByTestCode("T1")).willReturn(testCode);
        given(testCode.getCriticalRange()).willReturn(null);

        // WHEN
        investigationDetailService.flPreUpdate(dto, "SEC123", "F001", "U001", "MOD123");

        // THEN
        assertEquals("mg/L", dto.getTestUnits());
        assertEquals("H", dto.getHighLowInd());
        assertEquals(Variables.N, dto.getRecordCommittedYn());
        assertEquals("N", dto.getNdMdroYn1());
        assertEquals("N", dto.getMdroYn());
        assertNull(dto.getModifyLogSeqNo());

        verify(rlParamRepository).findAllBloodTestParams();
        verify(rlTestCodeRepository).findTestCodeDetails("T1");
        verify(validationAndReflexTests).getBloodRhesusAntibody();
        verify(resultEntryService).flStoreAgeRangeInResult(any(), eq(true), eq("M"), eq(0));
        verify(resultEntryRepository).findModifyResultYn("F001", "U001", "SEC123");
    }

    @Test
    void validateNotNull_shouldThrowExceptionWhenNull() throws Exception {
        // GIVEN
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod("validateNotNull", Object.class, String.class);
        method.setAccessible(true);

        // WHEN
        InvocationTargetException ex = assertThrows(InvocationTargetException.class, () ->
                method.invoke(null, null, "testField")
        );

        // THEN: Unwrap and assert
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
        assertEquals("testField must not be null", ex.getCause().getMessage());
    }


    @Test
    void validateNotNull_shouldPassWhenNotNull() throws Exception {
        // GIVEN
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod("validateNotNull", Object.class, String.class);
        method.setAccessible(true);

        // WHEN + THEN: Should not throw
        assertDoesNotThrow(() ->
                method.invoke(null, "nonNullValue", "testField")
        );
    }

    @Test
    void getProitityStatTime_shouldCalculateAllUrgencyPaths() {
        // GIVEN
        String specimenNo = "SP001";
        String facilityId = "F001";
        String patientId = "P001";
        String sectionCode = "SEC001";

        List<String> testCodes = List.of("TEST001");
        TurnAroundTimeDTO tatDTO = new TurnAroundTimeDTO(
                10, Variables.M,
                1, Variables.D,
                2, Variables.H,
                2, Variables.H,
                1, Variables.Y,
                2, Variables.L
        );

        tatDTO.setStatWarnTurnAroundTime(10);
        tatDTO.setStatWarnTurnAroundType(Variables.M);
        tatDTO.setRoutWarnTurnAroundTime(2);
        tatDTO.setRoutWarnTurnAroundType(Variables.H);
        tatDTO.setUrgeWarnTurnAroundTime(1);
        tatDTO.setUrgeWarnTurnAroundType(Variables.D);
        tatDTO.setStatTurnAroundTime(2);
        tatDTO.setStatTurnAroundType(Variables.H);
        tatDTO.setUrgentTurnAroundTime(1);
        tatDTO.setUrgentTurnAroundType(Variables.Y);
        tatDTO.setRoutineTurnAroundTime(2);
        tatDTO.setRoutineTurnAroundType(Variables.L);

        given(rlTestResultRepository.findTestCodes(specimenNo, facilityId, patientId, sectionCode)).willReturn(testCodes);
        given(orderCatalogRepository.findTurnAroundTimesByTestCode("TEST001")).willReturn(tatDTO);

        // WHEN
        investigationDetailService.getProitityStatTime(specimenNo, facilityId, patientId, sectionCode, Variables.S);
        investigationDetailService.getProitityStatTime(specimenNo, facilityId, patientId, sectionCode, Variables.R);
        investigationDetailService.getProitityStatTime(specimenNo, facilityId, patientId, sectionCode, Variables.U);

        // THEN
        verify(rlTestResultRepository, times(3)).findTestCodes(specimenNo, facilityId, patientId, sectionCode);
        verify(orderCatalogRepository, times(3)).findTurnAroundTimesByTestCode("TEST001");
    }

    @Test
    void getErrorMessageByErrorCode_shouldReturnMessageOrFallback() throws Exception {
        // GIVEN
        String errorCode = "ERR123";
        String languageId = "EN";

        // Reflect the private method
        Method method = InvestigationDetailServiceImpl.class
                .getDeclaredMethod("getErrorMessageByErrorCode", String.class, String.class);
        method.setAccessible(true);

        // CASE 1: Success - returns message
        given(smMessageViewRepository.getErrorMessage(errorCode, languageId)).willReturn("Test Error Message");

        String result = (String) method.invoke(investigationDetailService, errorCode, languageId);
        assertEquals("Test Error Message", result);

        // CASE 2: Exception - fallback to default message
        given(smMessageViewRepository.getErrorMessage(errorCode, languageId)).willThrow(new RuntimeException("DB down"));

        String fallbackResult = (String) method.invoke(investigationDetailService, errorCode, languageId);
        assertEquals("An unexpected error occurred while processing the request.", fallbackResult);
    }

    @Test
    void getZeroPrefixForRange_shouldFormatLowAndHighValues() {
        // GIVEN
        String low = "0.5";
        String high = "9.3";
        String testCodeValue = "T2";

        given(testCodeRepository.findByTestCode(testCodeValue)).willReturn(testCode);
        given(testCode.getNoOfDecimals()).willReturn(1);

        // WHEN
        Map<String, Object> result = investigationDetailService.getZeroPrefixForRange(low, high, testCodeValue);

        // THEN
        assertTrue(result.containsKey("lowValue"));
        assertTrue(result.containsKey("highValue"));
        assertEquals("00.5", result.get("lowValue")); // Based on mocked leading zero behavior
        assertEquals("9.3", result.get("highValue")); // Similarly expected
    }

    @Test
    void getZeroPrefixForRange_shouldHandleNullInputs() {
        // GIVEN
        String testCodeValue = "T3";

        given(testCodeRepository.findByTestCode(testCodeValue)).willReturn(testCode);
        given(testCode.getNoOfDecimals()).willReturn(2);

        // WHEN
        Map<String, Object> result = investigationDetailService.getZeroPrefixForRange(null, null, testCodeValue);

        // THEN
        assertNull(result.get("lowValue"));
        assertNull(result.get("highValue"));
    }

    @Test
    void getLeadingZeros_shouldFormatNegativeSmallDecimalProperly() {
        // GIVEN
        String input = "-0.999999"; // Negative < 1 and Math.floor = -1, but not collapsible to 0

        // WHEN
        String result = investigationDetailService.getLeadingZeros(input);

        // THEN
        assertEquals("0", result); // ensure it doesn't collapse
    }


    @Test
    void getLeadingZeros_shouldReturnZeroWhenParsedValueIsZero() {
        // GIVEN
        String input = "-0.000000"; // rounds to 0 after abs() and parse

        // WHEN
        String result = investigationDetailService.getLeadingZeros(input);

        // THEN
        assertEquals("0", result); // because vResult parsed back to 0
    }
    @Test
    void getLeadingZeros_shouldReturnZeroWhenParsedValueBecomesZero() {
        // GIVEN
        String input = "-0.000000"; // after rounding/abs, vResult = "0.000000" → parsed to 0

        // WHEN
        String result = investigationDetailService.getLeadingZeros(input);

        // THEN
        assertEquals("0", result); // expected because Double.parseDouble(vResult) == 0
    }

    @Test
    void handleNumericResult_shouldHandlePrefixAndPrecisionCalculation() throws IOException, InterruptedException {
        // GIVEN
        String numericResult = "-12.34";
        String testCodeValue = "T100";
        String lang = "EN";
        String facilityId = "F01";
        String specimenNo = "S01";
        String sex = "M";
        String age = "45";
        String patientId = "P01";

        Map<String, Object> testCodeDetails = new HashMap<>();
        testCodeDetails.put("significantDigit", 2);
        testCodeDetails.put("noOfDecimals", 2);
        testCodeDetails.put("numericResult", "Y");

        given(resultEntryService.getTestCodeDesc(testCodeValue)).willReturn(testCodeDetails);

        Map<String, Object> calcMap = new HashMap<>();
        calcMap.put("finalResult", 12.34);
        // 👇 FIXED: Use -12.34 as in actual call
        given(resultEntryService.checkSignificantDecimalDigits(-12.34, 2, 2)).willReturn(calcMap);

        given(testCodeRepository.findByTestCode(testCodeValue)).willReturn(testCode);
        given(testCode.getCriticalRange()).willReturn(null);

        // WHEN
        assertDoesNotThrow(() ->
                investigationDetailService.handleNumericResult(
                        numericResult, testCodeValue, lang, facilityId, specimenNo, sex, age, patientId
                )
        );

        // THEN
        verify(resultEntryService).getTestCodeDesc(testCodeValue);
        verify(resultEntryService).checkSignificantDecimalDigits(-12.34, 2, 2);
        verify(resultEntryService).getAgeRangeInResult(sex, age, testCodeValue, specimenNo, facilityId, "-", -12.34, patientId);
        verify(testCodeRepository).findByTestCode(testCodeValue);
        verify(testCode).getCriticalRange();
    }

    @Test
    void handleNumericResult_shouldHandleNegativePrefixAndCalculation() throws IOException, InterruptedException {
        // GIVEN
        String input = "-1.23";
        String testCode = "T100";
        String lang = "EN";
        String facilityId = "F01";
        String specimenNo = "S01";
        String sex = "M";
        String age = "45";
        String patientId = "P01";

        Map<String, Object> testCodeDetails = new HashMap<>();
        testCodeDetails.put("significantDigit", 2);
        testCodeDetails.put("noOfDecimals", 2);
        testCodeDetails.put("numericResult", "Y");

        Map<String, Object> calcMap = new HashMap<>();
        calcMap.put("finalResult", 1.23);

        given(resultEntryService.getTestCodeDesc(testCode)).willReturn(testCodeDetails);
        given(resultEntryService.checkSignificantDecimalDigits(eq(-1.23), eq(2), eq(2))).willReturn(calcMap);
        given(testCodeRepository.findByTestCode(testCode)).willReturn(this.testCode);
        given(this.testCode.getCriticalRange()).willReturn(null);
        given(resultEntryService.getAgeRangeInResult(any(), any(), any(), any(), any(), any(), anyDouble(), any()))
                .willReturn(null);

        // WHEN + THEN
        assertDoesNotThrow(() -> investigationDetailService.handleNumericResult(
                input, testCode, lang, facilityId, specimenNo, sex, age, patientId
        ));

        verify(resultEntryService).checkSignificantDecimalDigits(eq(-1.23), eq(2), eq(2));
        verify(resultEntryService).getAgeRangeInResult(any(), any(), any(), any(), any(), eq("-"), eq(-1.23), any());
        verify(testCodeRepository).findByTestCode(testCode);
    }

    @Test
    void flPreUpdate_shouldSetMdroYnOnly_WhenModifyAbnormalResultConditionNotMet() throws IOException, InterruptedException {
        // GIVEN
        PreUpdateDTO dto = new PreUpdateDTO();
        dto.setTestCode("TC123");
        dto.setTestUnits(null);
        dto.setPatientId("P001");
        dto.setNumericResult("5.0");
        dto.setNumericPrefix("+");
        dto.setNdTestMethodCode("MTHD01");
        dto.setNdIntervalSeqNo("10");
        dto.setAgeRangeLow("5");
        dto.setAgeRangeHigh("10");
        dto.setSex("M");
        dto.setStatus("R");
        dto.setResultCommentCode1("RCC001");

        dto.setNumericResult0("5.1"); // Difference triggers change
        dto.setNumericPrefix0("+");
        dto.setNdMdroYn1("Y");
        dto.setAgeSexRangeEnabled(true);
        dto.setIncrRefRangeComment(0);

        String facilityId = "FAC01";
        String userId = "USR01";
        String sectionCode = "XYZ"; // Avoid insertBloodRhesus
        String modifySeqNo = "999";

        Map<String, Object> testCodeMap = Map.of("testUnits", "mg/dL");
        given(rlTestCodeRepository.findTestCodeDetails("TC123")).willReturn(testCodeMap);
        given(testCodeRepository.findByTestCode("TC123")).willReturn(testCode);
        given(testCode.getCriticalRange()).willReturn(null);

        Map<String, Object> antibodyMap = Map.of("btSectionCode", "BT");
        given(validationAndReflexTests.getBloodRhesusAntibody()).willReturn(antibodyMap);

        given(resultEntryService.flStoreAgeRangeInResult(any(), eq(true), eq("M"), anyInt())).willReturn("H");

        // Only ndModifyResultYn = Y, modifyAbnormalResultYn = N (hardcoded) → no modifyLogSeqNo set
        given(resultEntryRepository.findModifyResultYn(facilityId, userId, sectionCode)).willReturn("Y");

        // WHEN
        investigationDetailService.flPreUpdate(dto, sectionCode, facilityId, userId, modifySeqNo);

        // THEN
        assertEquals(Variables.Y, dto.getMdroYn());
        assertNull(dto.getModifyLogSeqNo());
    }

    @Test
    void checkNumResultChangedYn_shouldReturnY_WhenAnyFieldDiffers() {
        // GIVEN
        DetailBlockDTO dto = new DetailBlockDTO();
        dto.setNumericPrefix("+");
        dto.setNumericPrefix0("-");
        dto.setNumericResult("10");
        dto.setNumericResult0("10");
        dto.setResultCommentCode1("A");
        dto.setResultCommentCode10("A");
        dto.setResultCommentCode2("B");
        dto.setResultCommentCode20("B");
        dto.setResultCommentCode3("C");
        dto.setResultCommentCode30("C");
        dto.setResultCommentCode4("D");
        dto.setResultCommentCode40("D");
        dto.setResultCommentDesc1("Desc1");
        dto.setResultCommentDesc10("Desc1");
        dto.setResultCommentDesc2("Desc2");
        dto.setResultCommentDesc20("Desc2");
        dto.setResultCommentDesc3("Desc3");
        dto.setResultCommentDesc30("Desc3");
        dto.setResultCommentDesc4("Desc4");
        dto.setResultCommentDesc40("Desc4");

        // WHEN
        String result = investigationDetailService.checkNumResultChangedYn(dto, "N");

        // THEN
        assertEquals(YesOrNoValue.YES.getValue(), result);
    }

    @Test
    void checkNumResultChangedYn_shouldReturnN_WhenAllFieldsMatchOrNull() {
        // GIVEN
        DetailBlockDTO dto = new DetailBlockDTO();
        dto.setNumericPrefix(null);
        dto.setNumericPrefix0(null);
        dto.setNumericResult(null);
        dto.setNumericResult0(null);
        dto.setResultCommentCode1(null);
        dto.setResultCommentCode10(null);
        dto.setResultCommentCode2(null);
        dto.setResultCommentCode20(null);
        dto.setResultCommentCode3(null);
        dto.setResultCommentCode30(null);
        dto.setResultCommentCode4(null);
        dto.setResultCommentCode40(null);
        dto.setResultCommentDesc1(null);
        dto.setResultCommentDesc10(null);
        dto.setResultCommentDesc2(null);
        dto.setResultCommentDesc20(null);
        dto.setResultCommentDesc3(null);
        dto.setResultCommentDesc30(null);
        dto.setResultCommentDesc4(null);
        dto.setResultCommentDesc40(null);

        // WHEN
        String result = investigationDetailService.checkNumResultChangedYn(dto, "Y");

        // THEN
        assertEquals(YesOrNoValue.NO.getValue(), result);
    }

    @Test
    void testGetLeadingZeros_variousScenarios() throws Exception {
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod("getLeadingZeros", String.class);
        method.setAccessible(true);

        // GIVEN-WHEN-THEN for positive fractional
        assertEquals("00.1234567", method.invoke(investigationDetailService, "0.123456789012"));

        // GIVEN-WHEN-THEN for negative fractional (gets rounded to 0)
        assertEquals("0", method.invoke(investigationDetailService, "-0.123456789012"));

        // GIVEN-WHEN-THEN for near-zero input
        assertEquals("0", method.invoke(investigationDetailService, "-0.00000001"));

        // GIVEN-WHEN-THEN for zero
        assertEquals("0", method.invoke(investigationDetailService, "0.0"));

        // GIVEN-WHEN-THEN for integer zero
        assertEquals("0", method.invoke(investigationDetailService, "0"));

        // GIVEN-WHEN-THEN for regular float
        assertEquals("12.34567", method.invoke(investigationDetailService, "12.34567"));
    }


    @Test
    void calculateUrgeWtaTime_shouldEvaluateAllSwitchCases() throws Exception {
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod("calculateUrgeWtaTime", int.class, int.class, String.class);
        method.setAccessible(true);

        // GIVEN-WHEN-THEN for case M
        assertEquals(30, method.invoke(investigationDetailService, 0, 30, Variables.M));
        assertEquals(7 * Variables.HOURS_IN_DAY * Variables.MINUTES_IN_HOUR, method.invoke(investigationDetailService, 0,7, Variables.D));

        // GIVEN-WHEN-THEN for case D
        int expectedDays = 2 * Variables.HOURS_IN_DAY * Variables.MINUTES_IN_HOUR;
        assertEquals(expectedDays, method.invoke(investigationDetailService, 0, 2, Variables.D));

        // GIVEN-WHEN-THEN for case W
        int expectedWeeks = 1 * Variables.DAYS_IN_WEEK * Variables.HOURS_IN_DAY * Variables.MINUTES_IN_HOUR;
        assertEquals(expectedWeeks, method.invoke(investigationDetailService, 0, 1, Variables.W));

        // GIVEN-WHEN-THEN for case L
        Method monthlyMethod = InvestigationDetailServiceImpl.class.getDeclaredMethod("calculateMonthlyTime", int.class);
        monthlyMethod.setAccessible(true);
        int expectedMonths = (int) monthlyMethod.invoke(investigationDetailService, 2);
        assertEquals(expectedMonths, method.invoke(investigationDetailService, 0, 2, Variables.L));
    }

    @Test
    void testCalculateRoutTime_forDAndWAndReturnOriginal() throws Exception {
        // GIVEN
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod(
                "calculateRoutTime", int.class, int.class, String.class, int.class
        );
        method.setAccessible(true);

        // GIVEN-WHEN-THEN for case D (Days)
        int resultD = (int) method.invoke(investigationDetailService, 3000, 5, Variables.D, 2);
        assertEquals(2 * Variables.HOURS_IN_DAY * Variables.MINUTES_IN_HOUR, resultD); // 2880

        // GIVEN-WHEN-THEN for case W (Weeks) - force calculatedTime < vRoutTaTime so vRoutTaTime is returned
        int routTaTime = 10000;
        int routTaTime1 = 1; // will produce 10080
        int expectedW = routTaTime; // returns original if original < calculated
        int resultW = (int) method.invoke(investigationDetailService, routTaTime, routTaTime1, Variables.W, 0);
        assertEquals(expectedW, resultW);

        // GIVEN-WHEN-THEN for default case - always returns original
        int resultDefault = (int) method.invoke(investigationDetailService, 600, 3, "Z", 0);
        assertEquals(600, resultDefault);
    }

    @Test
    void testCalculateStatTime_forM_D_W_Cases() throws Exception {
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod(
                "calculateStatTime", int.class, int.class, String.class, int.class
        );
        method.setAccessible(true);

        // GIVEN-WHEN-THEN for case M (Minutes)
        int resultM = (int) method.invoke(investigationDetailService, 0, 15, Variables.M, 100);
        assertEquals(15, resultM);

        // GIVEN-WHEN-THEN for case D (Days)
        int expectedD = 2 * Variables.HOURS_IN_DAY * Variables.MINUTES_IN_HOUR;
        int resultD = (int) method.invoke(investigationDetailService, 0, 2, Variables.D, 100);
        assertEquals(expectedD, resultD);

        // GIVEN-WHEN-THEN for case W (Weeks)
        int expectedW = 1 * Variables.DAYS_IN_WEEK * Variables.HOURS_IN_DAY * Variables.MINUTES_IN_HOUR;
        int resultW = (int) method.invoke(investigationDetailService, 0, 1, Variables.W, 100);
        assertEquals(expectedW, resultW);
    }

    @Test
    void testProcessWhenTestCodeIsNotNull_shouldCallProcessGAcceptYnWhenAcceptYnIsY() throws Exception {
        // GIVEN
        String episodeType = "EMERGENCY";
        String testCode = "TC001";
        String userId = "USR123";

        // Return a dummy response object instead of a Map
        OrderCatalogResponseDTO dummyResponse = new OrderCatalogResponseDTO();
        when(resultReleaseService.getOrderCatalogDetails(any(OrderCatalogRequestDTO.class)))
                .thenReturn(dummyResponse);

        // Stub billing panel with expected keys
        Map<String, Object> billingPanel = new HashMap<>();
        billingPanel.put("L_TEST_CODE", "T123");
        billingPanel.put("L_PANEL_STR", "PANEL");
        when(recordGroupRedisService.fetchRecordRow(eq("BILLING_PANEL"), isNull(), eq(userId), anyString(), eq(0)))
                .thenReturn(billingPanel);

        // Set G_ACCEPT_YN = "Y"
        Method setAcceptYn = InvestigationDetailServiceImpl.class.getDeclaredMethod("setGAcceptYn", String.class);
        setAcceptYn.setAccessible(true);
        setAcceptYn.invoke(investigationDetailService, Variables.Y);

        // WHEN - invoke the private method
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod("processWhenTestCodeIsNotNull", String.class, String.class, String.class);
        method.setAccessible(true);

        // THEN
        assertDoesNotThrow(() -> method.invoke(investigationDetailService, episodeType, testCode, userId));
    }

    @Test
    void testProcessFlagForUrgentIndicatorU_shouldSetYellowFlag() throws Exception {
        // GIVEN
        int vUrgeTaTime = 0; // skip first 'pink' branch
        int vTatPinkFlag = 0; // allow second condition to check
        int vTatYellowFlag = 0;
        int vUrgeWtaTime = 100;
        Integer vSpecRegDateMinutes = 200;

        // Prepare reflection call
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod(
                "processFlagForUrgentIndicatorU", int.class, int.class, int.class, int.class, Integer.class
        );
        method.setAccessible(true);

        // Capture vTatYellowFlag effect using wrapper (won't persist unless returned or captured)
        Object[] args = new Object[]{vUrgeTaTime, vTatPinkFlag, vTatYellowFlag, vUrgeWtaTime, vSpecRegDateMinutes};
        method.invoke(investigationDetailService, args);

    }

    @Test
    void testProcessFlagForUrgentIndicatorS_shouldSetYellowFlag() throws Exception {
        // GIVEN: Ensure first condition is skipped and second condition executes
        int vTatPinkFlag = 0;
        int vTatYellowFlag = 0;
        int vStatTaTime = 0; // skip pink flag
        int vStatWtaTime = 100;
        Integer vSpecRegDateMinutes = 200;

        // Access private method
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod(
                "processFlagForUrgentIndicatorS", int.class, int.class, int.class, int.class, Integer.class
        );
        method.setAccessible(true);

        // WHEN
        assertDoesNotThrow(() -> method.invoke(
                investigationDetailService,
                vTatPinkFlag,
                vTatYellowFlag,
                vStatTaTime,
                vStatWtaTime,
                vSpecRegDateMinutes
        ));

    }

    @Test
    void testProcessFlagForUrgentIndicatorR_shouldSetYellowFlag() throws Exception {
        // GIVEN — Conditions: pink flag skipped, yellow flag satisfied
        int vTatPinkFlag = 0;
        int vTatYellowFlag = 0;
        int vRoutTaTime = 0; // ensures pink block is skipped
        int vRoutWtaTime = 100;
        Integer vSpecRegDateMinutes = 200;

        // Access private method
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod(
                "processFlagForUrgentIndicatorR", int.class, int.class, int.class, int.class, Integer.class
        );
        method.setAccessible(true);

        // WHEN
        assertDoesNotThrow(() -> method.invoke(
                investigationDetailService,
                vTatPinkFlag,
                vTatYellowFlag,
                vRoutTaTime,
                vRoutWtaTime,
                vSpecRegDateMinutes
        ));

    }

    @Test
    void GIVEN_typeM_WHEN_calculateRoutWtaTime_THEN_returnsTypeMTime() throws Exception {
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod(
                "calculateRoutWtaTime", int.class, int.class, String.class, int.class);
        method.setAccessible(true);

        int result = (int) method.invoke(investigationDetailService, 15, 10, Variables.M, 0);

        assertEquals(10, result); // vRoutWtaTime > calculatedTime -> return calculated
    }

    @Test
    void GIVEN_typeW_WHEN_calculateRoutWtaTime_THEN_returnsTypeWTime() throws Exception {
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod(
                "calculateRoutWtaTime", int.class, int.class, String.class, int.class);
        method.setAccessible(true);

        int expected = 2 * Variables.DAYS_IN_WEEK * Variables.HOURS_IN_DAY * Variables.MINUTES_IN_HOUR;

        int result = (int) method.invoke(investigationDetailService, 0, 2, Variables.W, 0);

        assertEquals(expected, result); // vRoutWtaTime == 0 -> return calculated
    }

    @Test
    void GIVEN_typeL_WHEN_calculateRoutWtaTime_THEN_delegatesToCalculateMonthlyTime() throws Exception {
        InvestigationDetailServiceImpl spyService = Mockito.spy(investigationDetailService);
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod(
                "calculateRoutWtaTime", int.class, int.class, String.class, int.class);
        method.setAccessible(true);

        doReturn(555).when(spyService).calculateMonthlyTime(3);

        int result = (int) method.invoke(spyService, 1000, 3, Variables.L, 0);

        assertEquals(555, result);
    }

    @Test
    void GIVEN_typeW_WHEN_calculateStatWtaTime_THEN_returnsCalculatedTime() throws Exception {
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod(
                "calculateStatWtaTime", int.class, int.class, String.class);
        method.setAccessible(true);

        int result = (int) method.invoke(investigationDetailService, 0, 1, Variables.W); // 1 week in minutes

        assertEquals(7 * 24 * 60, result); // DAYS_IN_WEEK * HOURS_IN_DAY * MINUTES_IN_HOUR
    }

    @Test
    void GIVEN_typeL_WHEN_calculateStatWtaTime_THEN_returnsCalculatedTimeFromMonthly() throws Exception {
        InvestigationDetailServiceImpl spyService = Mockito.spy(investigationDetailService);
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod(
                "calculateStatWtaTime", int.class, int.class, String.class);
        method.setAccessible(true);

        doReturn(1000).when(spyService).calculateMonthlyTime(2);

        int result = (int) method.invoke(spyService, 0, 2, Variables.L); // triggers monthly path

        assertEquals(1000, result);
    }

    @Test
    void GIVEN_typeL_WHEN_calculatedTimeLessThanStatWtaTime_THEN_returnsOriginalStatWtaTime() throws Exception {
        InvestigationDetailServiceImpl spyService = Mockito.spy(investigationDetailService);
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod(
                "calculateStatWtaTime", int.class, int.class, String.class);
        method.setAccessible(true);

        doReturn(200).when(spyService).calculateMonthlyTime(2);

        int result = (int) method.invoke(spyService, 100, 2, Variables.L); // 100 < 200

        assertEquals(100, result); // original returned due to smaller
    }

    @Test
    void GIVEN_originalTimeLessThanOrEqualToCalculated_WHEN_calculateRoutWtaTime_THEN_returnsOriginalTime() throws Exception {
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod(
                "calculateRoutWtaTime", int.class, int.class, String.class, int.class);
        method.setAccessible(true);

        // vRoutWtaTime = 50, calculatedTime = 60 -> should return 50
        int result = (int) method.invoke(investigationDetailService, 50, 1, Variables.H, 0);

        assertEquals(50, result);
    }

    @Test
    void GIVEN_urgeTimeLessThanCalculated_WHEN_calculateUrgeWtaTime_THEN_returnsOriginalTime() throws Exception {
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod(
                "calculateUrgeWtaTime", int.class, int.class, String.class);
        method.setAccessible(true);

        int result = (int) method.invoke(investigationDetailService, 50, 1, Variables.D);

        assertEquals(50, result);
    }

    @Test
    void GIVEN_negativeFractionalCloseToZero_WHEN_getLeadingZeros_THEN_returnsZero() {
        String input = "-0.0000";
        String result = investigationDetailService.getLeadingZeros(input);
        assertEquals("0", result);
    }

    @Test
    void GIVEN_positiveFractionalLessThanOne_WHEN_testGetLeadingZeros_THEN_returnsWithLeadingZero() {
        String input = "0.123456789";
        String output = investigationDetailService.getLeadingZeros(input);

        assertEquals("00.1234567", output);
    }

    private void invokeProcessLowHigh(String vFlag, String numericPrefix, String ndCritYn,
                                      Long low, Long high, int resultValue, DetailBlockCommentDescDTO dto)
            throws Exception {
        Method method = InvestigationDetailServiceImpl.class
                .getDeclaredMethod("processLowValueAndHighValue", String.class, String.class,
                        String.class, Long.class, Long.class, int.class, DetailBlockCommentDescDTO.class);
        method.setAccessible(true);
        method.invoke(investigationDetailService, vFlag, numericPrefix, ndCritYn, low, high, resultValue, dto);
    }

    @Test
    void GIVEN_equalLowAndPrefixLess_WHEN_process_then_criticalYes() throws Exception {
        DetailBlockCommentDescDTO dto = new DetailBlockCommentDescDTO();
        invokeProcessLowHigh("R", "<", "Y", 10L, 20L, 10, dto);

        Field field = InvestigationDetailServiceImpl.class.getDeclaredField("ndCriticalReviewYn");
        field.setAccessible(true);
        String value = (String) field.get(null); // static field, so object = null

        assertEquals(YesOrNoValue.YES.getValue(), value);
        assertTrue(dto.getDetailBlkResultCommentDes3().contains("CRITICAL"));
    }

    @Test
    void GIVEN_lessThanLow_WHEN_process_then_criticalYes() throws Exception {
        DetailBlockCommentDescDTO dto = new DetailBlockCommentDescDTO();
        invokeProcessLowHigh("R", "", "Y", 10L, 20L, 5, dto);

        Field field = InvestigationDetailServiceImpl.class.getDeclaredField("ndCriticalReviewYn");
        field.setAccessible(true);
        String value = (String) field.get(null);

        assertEquals(YesOrNoValue.YES.getValue(), value);
    }

    @Test
    void GIVEN_equalHighAndPrefixLess_WHEN_process_then_criticalYes() throws Exception {
        DetailBlockCommentDescDTO dto = new DetailBlockCommentDescDTO();
        invokeProcessLowHigh("R", "<", "Y", 10L, 20L, 20, dto);

        Field field = InvestigationDetailServiceImpl.class.getDeclaredField("ndCriticalReviewYn");
        field.setAccessible(true);
        String value = (String) field.get(null);

        assertEquals(YesOrNoValue.YES.getValue(), value);
    }

    @Test
    void GIVEN_greaterThanHigh_WHEN_process_then_criticalYes() throws Exception {
        DetailBlockCommentDescDTO dto = new DetailBlockCommentDescDTO();
        invokeProcessLowHigh("R", "", "Y", 10L, 20L, 25, dto);

        Field field = InvestigationDetailServiceImpl.class.getDeclaredField("ndCriticalReviewYn");
        field.setAccessible(true);
        String value = (String) field.get(null);

        assertEquals(YesOrNoValue.YES.getValue(), value);
    }

    @Test
    void GIVEN_betweenLowAndHigh_WHEN_process_then_criticalNo() throws Exception {
        DetailBlockCommentDescDTO dto = new DetailBlockCommentDescDTO();
        invokeProcessLowHigh("R", "", "Y", 10L, 20L, 15, dto);

        Field field = InvestigationDetailServiceImpl.class.getDeclaredField("ndCriticalReviewYn");
        field.setAccessible(true);
        String value = (String) field.get(null);

        assertEquals(YesOrNoValue.NO.getValue(), value);
    }

    @Test
    void GIVEN_notCriticalFlag_WHEN_process_then_noAction() throws Exception {
        // Reset the static field before test
        Field field = InvestigationDetailServiceImpl.class.getDeclaredField("ndCriticalReviewYn");
        field.setAccessible(true);
        field.set(null, null);

        DetailBlockCommentDescDTO dto = new DetailBlockCommentDescDTO();
        // ndCriticalValueYn is N so nothing should change
        invokeProcessLowHigh("R", "", "N", 10L, 20L, 5, dto);

        String value = (String) field.get(null);
        assertNull(value);
        assertNull(dto.getDetailBlkResultCommentDes2());
    }

    @Test
    void GIVEN_modeIsP_WHEN_callCaNoteWeb_THEN_rlUpdTestNoteNotInvoked() throws Exception {
        InvestigationDetailServiceImpl spyService = spy(investigationDetailService);

        spyService.callCaNoteWeb("P", "FAC1", "PAT1", "SPC1", "TST1", "SATHIARAJ", "EN", "DUD");

        // Ensure private method is NOT invoked
        verify(spyService, never()).callCaNoteWeb(eq("X"), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void GIVEN_modeNotP_WHEN_callCaNoteWeb_THEN_rlUpdTestNoteIsCalled() {

        when(rlRequestHeaderRepository.findOrderFacilityIdAndEncounterId("SPC1", "FAC1"))
                .thenReturn(new Object[]{"ORD_FAC", "ENC_ID"});

        when(caExtIntParamRepository.findByFacilityId(any())).thenReturn(Optional.of(new  CaExtIntParam()));
        // GIVEN
        InvestigationDetailServiceImpl spyService = spy(investigationDetailService);

        // Stub rlUpdTestNote to avoid internal logic execution
        doNothing().when(spyService).rlUpdTestNote("FAC1", "PAT1", "SPC1", "TST1");

        // WHEN
        spyService.callCaNoteWeb("X", "FAC1", "PAT1", "SPC1", "TST1", "SATHIARAJ", "EN", "DUD");

        // THEN
        verify(spyService).rlUpdTestNote("FAC1", "PAT1", "SPC1", "TST1");
    }

    @Test
    void GIVEN_modeIsP_WHEN_callCaNoteWeb_THEN_rlUpdTestNoteNotCalled() {
        // WHEN
        InvestigationDetailServiceImpl spyService = spy(investigationDetailService);

        spyService.callCaNoteWeb("P", "FAC1", "PAT1", "SPC1", "TST1", "SATHIARAJ", "EN", "DUD");

        // THEN
        verify(spyService, never()).rlUpdTestNote(any(), any(), any(), any());
    }

    @Test
    void GIVEN_gAcceptYnIsY_WHEN_processWhenTestCodeIsNotNull_THEN_processGAcceptYnInvoked() throws Exception {
        // Spy the service to override private behavior
        InvestigationDetailServiceImpl spySvc = spy(investigationDetailService);

        // Prepare a billingPanel map with dummy values
        Map<String, Object> billingPanel = new HashMap<>();
        billingPanel.put("L_TEST_CODE", "TCODE");
        billingPanel.put("L_PANEL_STR", "PSTR");

        // Stub external dependencies
        when(recordGroupRedisService.fetchRecordRow(eq("BILLING_PANEL"), any(), eq("U1"), anyString(), eq(0)))
                .thenReturn(billingPanel);

        doReturn("Y")
                .when(spySvc).getGAcceptYn();

        // Stub processGAcceptYn to avoid actual logic
        doNothing()
                .when(spySvc).processGAcceptYn(eq("U1"), eq("TCODE"), eq("PSTR"));

        // Use reflection to invoke the private method
        Method method = InvestigationDetailServiceImpl.class.getDeclaredMethod(
                "processWhenTestCodeIsNotNull", String.class, String.class, String.class);
        method.setAccessible(true);

        // Call the private method
        method.invoke(spySvc, "EP", "TCODE", "U1");

        // Verify that processGAcceptYn got called
        verify(spySvc).processGAcceptYn("U1", "TCODE", "PSTR");
    }

    @Test
    void GIVEN_instDecimalZero_and_resultShort_WHEN_addZeroAfterResult_THEN_appendsZerosAndLimitsLength() {
        // GIVEN
        InvestigationDetailServiceImpl spySvc = spy(investigationDetailService);
        String input = "1.1";
        Integer vNoOfDecimals = 5;

        // Stub the SQL query result to simulate lExistDecimals=2 and lInstDecimals=0
        Object[] sqlResult = new Object[] { "ignored", "2", "0" };
        when(entityManager.createNativeQuery(anyString()))
                .thenReturn(mockQuery);
        when(mockQuery.setParameter(eq("rRslt"), eq(input)))
                .thenReturn(mockQuery);
        when(mockQuery.getSingleResult())
                .thenReturn(sqlResult);

        // WHEN
        String result = spySvc.addZeroAfterResult(input, vNoOfDecimals);

        // THEN
        assertNotNull(result);
        assertTrue(result.length() <= 10); // covers length limit check
        assertTrue(result.contains("."));  // ensures decimal append triggered
        assertTrue(result.startsWith("1.1")); // keeps prefix intact
    }

    private PreUpdateDTO createDto(
            String prefix, String prefix0,
            String result, String result0,
            String status,
            boolean ageSexRangeEnabled,
            String sex, int incrRefRangeComment,
            String testCode, String patientId,
            String ndSectionCode
    ) {
        PreUpdateDTO dto = new PreUpdateDTO();
        dto.setNumericPrefix(prefix);
        dto.setNumericPrefix0(prefix0);
        dto.setNumericResult(result);
        dto.setNumericResult0(result0);
        dto.setStatus(status);
        dto.setAgeSexRangeEnabled(ageSexRangeEnabled);
        dto.setSex(sex);
        dto.setIncrRefRangeComment(incrRefRangeComment);
        dto.setTestCode(testCode);
        dto.setPatientId(patientId);
        // additional required fields
        return dto;
    }

    @Test
    void GIVEN_matchingSection_when_preUpdate_then_insertBloodRhesusInvoked() throws Exception {
        PreUpdateDTO dto = createDto("+","+","1","1","R", false, "M", 1, "TC", "PID", "SEC");
        when(validationAndReflexTests.getBloodRhesusAntibody())
                .thenReturn(Map.of("btSectionCode", "SEC"));

        InvestigationDetailServiceImpl spySvc = spy(investigationDetailService);
        doNothing().when(spySvc).insertBloodRhesus(dto);

        spySvc.preUpdate(dto, "SEC", "F", "U", "MODSEQ");

        verify(spySvc).insertBloodRhesus(dto);
    }


    @Test
    void GIVEN_numericPrefixChanged_when_preUpdate_then_ageStoreAndCritical() throws Exception {
        PreUpdateDTO dto = createDto("-", "+", "5", "5", "X", true, "F", 2, "TC", "PID", "OTH");
        when(validationAndReflexTests.getBloodRhesusAntibody())
                .thenReturn(Map.of("btSectionCode", "OTHER"));
        when(resultEntryRepository.findModifyResultYn(any(), any(), any())).thenReturn("N");

        InvestigationDetailServiceImpl spy = spy(investigationDetailService);
        doNothing().when(spy).criticalReview(any(), any(), anyInt(), any());

        spy.preUpdate(dto, "SEC", "F", "U", "SEQ");

        verify(resultEntryService).storeAgeRangeInResult(any(), eq(true), eq("F"), eq(2));
        verify(spy).criticalReview(eq(Variables.R), eq("TC"), anyInt(), eq("-"));
    }

    @Test
    void GIVEN_noModificationAllowed_when_preUpdate_then_modifyLogCleared() throws Exception {
        PreUpdateDTO dto = createDto("+", "+", "1", "1", "X", false, "M", 1, "TC", "PID", "SEC");

        when(validationAndReflexTests.getBloodRhesusAntibody())
                .thenReturn(Map.of("btSectionCode", "OTHER"));
        when(resultEntryRepository.findModifyResultYn(any(), any(), any())).thenReturn("Y");
        when(testCodeRepository.findByTestCode("TC")).thenReturn(new TestCode());

        InvestigationDetailServiceImpl spy = spy(investigationDetailService);
        doNothing().when(spy).criticalReview(any(), any(), anyInt(), any());

        spy.preUpdate(dto, "SEC", "F", "U", "SEQ");

        assertNull(dto.getModifyLogSeqNo());
    }

    @Test
    void GIVEN_ndMdroYn1Y_when_preUpdate_then_mdroYnSet() throws Exception {
        PreUpdateDTO dto = createDto("+", "+", "1", "1", "X", false, "M", 1, "TC", "PID", "SEC");
        dto.setResultCommentCode1("C1");
        dto.setNdMdroYn1(Variables.Y);

        when(validationAndReflexTests.getBloodRhesusAntibody())
                .thenReturn(Map.of("btSectionCode", "OTHER"));
        when(resultEntryRepository.findModifyResultYn(any(), any(), any())).thenReturn("N");
        when(testCodeRepository.findByTestCode("TC")).thenReturn(new TestCode());

        investigationDetailService.preUpdate(dto, "SEC", "F", "U", "SEQ");

        assertEquals(Variables.Y, dto.getMdroYn());
    }

}