package com.registration.service.impl;

import static com.registration.service.impl.PopulateOrderTestServiceImpl.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.lang.reflect.Method;
import java.net.http.HttpResponse;
import java.util.*;

import com.emlis.common.constant.CommonVariables;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.registration.client.ApiService;
import com.registration.config.ApiEndpoints;
import com.registration.constant.Variables;
import com.registration.dto.OrderCatalogDTO;
import com.registration.dto.OrderCatalogForTestCodeDescriptionDTO;
import com.registration.dto.TestCodesDTO;
import com.registration.enums.YesOrNoValue;
import com.registration.model.OrOrderCatalog;
import com.registration.model.RLTestCodeLangVW;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.registration.constant.Defaultvalues;
import com.registration.exception.BusinessException;
import com.registration.exception.ErrorCodes;
import com.registration.model.SyProcMsg;
import com.registration.repository.*;
import com.registration.service.InsertReflexTestService;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PopulateOrderTestServiceImplTest {

    @Spy
    @InjectMocks
    private PopulateOrderTestServiceImpl populateOrderTestService;

    @Mock private OrOrderCatalogRepository orOrderCatalogRepository;
    @Mock private UserDepartmentRepository userDepartmentRepository;
    @Mock private SyProcMsgRepository syProcMsgRepository;
    @Mock private RegistrationServiceImpl registrationServiceImpl;
    @Mock private InsertReflexTestService insertReflexTestService;
    @Mock private OrOrderLineRepository orOrderLineRepository;
    @Mock private RLReportsRepository rLReportsRepository;
    @Mock private ReferralTestCodeRepository referralTestCodeRepository;
    @Mock private ReferredTestCodeAndDescriptionRepository referredTestCodeAndDescriptionRepository;
    @Mock private OrderLineHistoryRepository orderLineHistoryRepository;
    @Mock private ApiService apiService;
    @Mock private ObjectMapper objectMapper;
    @Mock private  RLTestCodeLangVWRepository rlTestCodeLangVWRepository;
    @Mock private ApiEndpoints apiEndpoints;
    private static final String ORDER_ID = "ORD001";
    private static final String TEST_CODE = "TC001";
    private static final String ORDER_TYPE_CODE = "OTC";
    private static final String SECTION_CODE = "SEC001";
    private static final String LANGUAGE_ID = "EN";
    private static final String FACILITY_ID = "FAC001";
    private static final String APP_VERSION = "1.0";


    @Test
    void testGetOrderStatusTypes_regMode() {
        List<String> result = populateOrderTestService.getOrderStatusTypes("REG", Defaultvalues.APPLICATION_VERSION);

        assertNotNull(result);
        assertEquals(4, result.size());
        assertEquals("10", result.get(0));
        assertEquals("15", result.get(1));
        assertEquals("20", result.get(2));
        assertEquals("23", result.get(3));
    }

    @Test
    void testGetOrderStatusTypes_canMode() {
        List<String> result = populateOrderTestService.getOrderStatusTypes("CAN", Defaultvalues.APPLICATION_VERSION);

        assertNotNull(result);
        assertEquals(4, result.size());
        assertEquals("93", result.get(0));
        assertEquals("96", result.get(1));
        assertEquals("99", result.get(2));
        assertEquals("99", result.get(3));
    }

    @Test
    void testValidateCancelCode_withOrderId() {
        Object[] cancelCodeArray = {"CANCEL001", "Description"};
        List<Object[]> cancelCodes = Collections.singletonList(cancelCodeArray);
        when(orOrderCatalogRepository.findCancelCodeForSuspend()).thenReturn(cancelCodes);

        assertDoesNotThrow(() -> populateOrderTestService.validateCancelCode("ORD001", "EN"));
    }

    @Test
    void testValidateCancelCode_withoutOrderId() {
        when(registrationServiceImpl.getErrorMessageByErrorCode(anyString(), anyString()))
                .thenReturn("Error message");

        BusinessException exception = assertThrows(BusinessException.class, () ->
                populateOrderTestService.validateCancelCode(null, "EN"));

        assertEquals(ErrorCodes.ERROR_RL1019, exception.getErrorCode());
    }

    @Test
    void testGetCancelCodeForSuspend_found() {
        Object[] cancelCodeArray = {"CANCEL001", "Description"};
        List<Object[]> cancelCodes = Collections.singletonList(cancelCodeArray);
        when(orOrderCatalogRepository.findCancelCodeForSuspend()).thenReturn(cancelCodes);

        Map<String, String> result = populateOrderTestService.getCancelCodeForSuspend();

        assertNotNull(result);
        assertEquals("Y", result.get("status"));
        assertEquals("CANCEL001", result.get("cancelCode"));
        assertEquals("Description", result.get("longDesc"));
    }

    @Test
    void testGetCancelCodeForSuspend_notFound() {
        when(orOrderCatalogRepository.findCancelCodeForSuspend()).thenReturn(Collections.emptyList());

        Map<String, String> result = populateOrderTestService.getCancelCodeForSuspend();

        assertNotNull(result);
        assertEquals("N", result.get("status"));
    }

    @Test
    void testCheckPatientChartAccess_found() {
        when(userDepartmentRepository.getPatientChartAccess("CC", "USER001", "F001"))
                .thenReturn("Y");

        String result = populateOrderTestService.checkPatientChartAccess("CC", "USER001", "F001");

        assertEquals("Y", result);
    }

    @Test
    void testCheckPatientChartAccess_notFound() {
        when(userDepartmentRepository.getPatientChartAccess("CC", "USER001", "F001"))
                .thenReturn(null);

        String result = populateOrderTestService.checkPatientChartAccess("CC", "USER001", "F001");

        assertEquals("N", result);
    }

    @Test
    void testGetScanSetup_found() {
        Map<String, Object> scanSetup = new HashMap<>();
        scanSetup.put("scanRequiredYn", "Y");
        scanSetup.put("alertRequiredYn", "Y");
        scanSetup.put("remarksRequiredYn", "N");

        when(userDepartmentRepository.findScanSetup("FUNC001", "INPATIENT"))
                .thenReturn(scanSetup);

        Map<String, Object> result = populateOrderTestService.getScanSetup("FUNC001", "INPATIENT");

        assertNotNull(result);
        assertEquals("Y", result.get("scanRequiredYn"));
        assertEquals("Y", result.get("alertRequiredYn"));
        assertEquals("N", result.get("remarksRequiredYn"));
    }

    @Test
    void testGetScanSetup_notFound() {
        when(userDepartmentRepository.findScanSetup("FUNC001", "INPATIENT"))
                .thenReturn(null);

        Map<String, Object> result = populateOrderTestService.getScanSetup("FUNC001", "INPATIENT");

        assertNotNull(result);
        assertEquals("N", result.get("scanRequiredYn"));
        assertEquals("N", result.get("alertRequiredYn"));
        assertEquals("N", result.get("remarksRequiredYn"));
    }

    @Test
    void testRegisterError() {
        populateOrderTestService.registerError(1, "PROC001", null, null, null, null);

        verify(syProcMsgRepository).save(any(SyProcMsg.class));
    }

    @Test
    void testUpdateOrderLineStatusReq_catalogNotFound() throws IOException, InterruptedException {
        when(insertReflexTestService.getCatalogFromTests("TEST001")).thenReturn(null);

        populateOrderTestService.updateOrderLineStatusReq(
                "SPEC001", "ORD001", "OTC001", "TEST001", "ACTIVE", "REASON", "USER001", CommonVariables.DEFAULT_WS_NO);

        verify(orOrderLineRepository, never())
                .updateOrderLinesWithSpecimen(anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void GIVEN_shiftTimesAvailable_WHEN_rlUpdateShiftStat_THEN_insertDtlAndNoInsertHdrIfExists() {
        // GIVEN
        Map<String, Object> shiftTimes = Map.of("SHIFT1", "08:00");
        when(rLReportsRepository.findShiftTimesForFacility(anyString())).thenReturn(shiftTimes);
        when(rLReportsRepository.countInstrumentTests(anyString(), anyString())).thenReturn(5);
        when(rLReportsRepository.countShiftWiseStatHdr(anyString(), anyString(), anyString())).thenReturn(1);

        // WHEN
        populateOrderTestService.rlUpdateShiftStat("FAC1", "SPEC123", "SEC01");

        // THEN
        verify(rLReportsRepository, never()).insertShiftWiseStatHdr(anyString(), anyString(), anyString());
        verify(rLReportsRepository).insertShiftWiseStatDtl(eq("FAC1"), anyString(), eq("SEC01"), eq(1));
    }

    @Test
    void GIVEN_noShiftTimesInFacilityOrDefault_WHEN_rlUpdateShiftStat_THEN_useEmptyMapAndInsertHdr() {
        // GIVEN
        when(rLReportsRepository.findShiftTimesForFacility(anyString())).thenReturn(null);
        when(rLReportsRepository.findDefaultShiftTimes()).thenReturn(null);
        when(rLReportsRepository.countInstrumentTests(anyString(), anyString())).thenReturn(0);
        when(rLReportsRepository.countShiftWiseStatHdr(anyString(), anyString(), anyString())).thenReturn(0);

        // WHEN
        populateOrderTestService.rlUpdateShiftStat("FAC2", "SPEC999", "SEC02");

        // THEN
        verify(rLReportsRepository).insertShiftWiseStatHdr(eq("FAC2"), anyString(), eq("SEC02"));
        verify(rLReportsRepository).insertShiftWiseStatDtl(eq("FAC2"), anyString(), eq("SEC02"), eq(0));
    }

    @Test
    void GIVEN_facilityHasNoShiftTimesButDefaultExists_WHEN_rlUpdateShiftStat_THEN_useDefaultShiftTimes() {
        // GIVEN
        when(rLReportsRepository.findShiftTimesForFacility(anyString())).thenReturn(Collections.emptyMap());
        when(rLReportsRepository.findDefaultShiftTimes()).thenReturn(Map.of("SHIFT2", "16:00"));
        when(rLReportsRepository.countInstrumentTests(anyString(), anyString())).thenReturn(2);
        when(rLReportsRepository.countShiftWiseStatHdr(anyString(), anyString(), anyString())).thenReturn(0);

        // WHEN
        populateOrderTestService.rlUpdateShiftStat("FAC3", "SPEC888", "SEC03");

        // THEN
        verify(rLReportsRepository).insertShiftWiseStatHdr(eq("FAC3"), anyString(), eq("SEC03"));
        verify(rLReportsRepository).insertShiftWiseStatDtl(eq("FAC3"), anyString(), eq("SEC03"), eq(0));
    }

    @Test
    void GIVEN_validTestCode_WHEN_getCatalogFromTests_THEN_returnCatalogCode() {
        // GIVEN
        when(orOrderCatalogRepository.findOrderCatalogCode(anyString())).thenReturn("CAT123");

        // WHEN
        String result = populateOrderTestService.getCatalogFromTests("TEST01");

        // THEN
        assertEquals("CAT123", result);
        verify(orOrderCatalogRepository).findOrderCatalogCode("TEST01");
    }

    @Test
    void GIVEN_validTestCode_WHEN_getOrderCatalogFromTest_THEN_returnOrderCatalog() {
        // GIVEN
        when(orOrderCatalogRepository.findOrderCatalog(anyString())).thenReturn("ORD456");

        // WHEN
        String result = populateOrderTestService.getOrderCatalogFromTest("TEST02");

        // THEN
        assertEquals("ORD456", result);
        verify(orOrderCatalogRepository).findOrderCatalog("TEST02");
    }

    @Test
    void GIVEN_shiftTimesNullAndDefaultEmpty_WHEN_rlUpdateShiftStat_THEN_useEmptyMapAndInsertHdr() {
        // GIVEN
        when(rLReportsRepository.findShiftTimesForFacility(anyString())).thenReturn(null);
        when(rLReportsRepository.findDefaultShiftTimes()).thenReturn(Collections.emptyMap());
        when(rLReportsRepository.countInstrumentTests(anyString(), anyString())).thenReturn(3);
        when(rLReportsRepository.countShiftWiseStatHdr(anyString(), anyString(), anyString())).thenReturn(0);

        // WHEN
        populateOrderTestService.rlUpdateShiftStat("FAC4", "SPEC777", "SEC04");

        // THEN
        verify(rLReportsRepository).insertShiftWiseStatHdr(eq("FAC4"), anyString(), eq("SEC04"));
        verify(rLReportsRepository).insertShiftWiseStatDtl(eq("FAC4"), anyString(), eq("SEC04"), eq(0));
    }

    // Add to your existing test class for maximum coverage
    @Test
    void GIVEN_shiftTimesEmptyMap_WHEN_rlUpdateShiftStat_THEN_fallsBackToDefaultAndInserts() {
        // GIVEN
        when(rLReportsRepository.findShiftTimesForFacility(anyString())).thenReturn(Collections.emptyMap());
        when(rLReportsRepository.findDefaultShiftTimes()).thenReturn(Collections.emptyMap());
        when(rLReportsRepository.countInstrumentTests(anyString(), anyString())).thenReturn(1);
        when(rLReportsRepository.countShiftWiseStatHdr(anyString(), anyString(), anyString())).thenReturn(0);

        // WHEN
        populateOrderTestService.rlUpdateShiftStat("FAC5", "SPEC555", "SEC05");

        // THEN
        verify(rLReportsRepository).insertShiftWiseStatHdr(eq("FAC5"), anyString(), eq("SEC05"));
        verify(rLReportsRepository).insertShiftWiseStatDtl(eq("FAC5"), anyString(), eq("SEC05"), eq(0));
    }

    @Test
    void GIVEN_shiftStatCountGreaterThanZero_WHEN_rlUpdateShiftStat_THEN_noHdrInsertOnlyDtlInsert() {
        // GIVEN
        Map<String, Object> shiftTimes = Map.of("SHIFT", "07:00");
        when(rLReportsRepository.findShiftTimesForFacility(anyString())).thenReturn(shiftTimes);
        when(rLReportsRepository.countInstrumentTests(anyString(), anyString())).thenReturn(4);
        when(rLReportsRepository.countShiftWiseStatHdr(anyString(), anyString(), anyString())).thenReturn(2);

        // WHEN
        populateOrderTestService.rlUpdateShiftStat("FAC6", "SPEC666", "SEC06");

        // THEN
        verify(rLReportsRepository, never()).insertShiftWiseStatHdr(anyString(), anyString(), anyString());
        verify(rLReportsRepository).insertShiftWiseStatDtl(eq("FAC6"), anyString(), eq("SEC06"), eq(2));
    }

    @Test
    void GIVEN_nullTestCode_WHEN_getCatalogFromTests_THEN_returnNull() {
        // GIVEN
        when(orOrderCatalogRepository.findOrderCatalogCode(isNull())).thenReturn(null);

        // WHEN
        String result = populateOrderTestService.getCatalogFromTests(null);

        // THEN
        assertNull(result);
        verify(orOrderCatalogRepository).findOrderCatalogCode(isNull());
    }

    @Test
    void GIVEN_nullTestCode_WHEN_getOrderCatalogFromTest_THEN_returnNull() {
        // GIVEN
        when(orOrderCatalogRepository.findOrderCatalog(isNull())).thenReturn(null);

        // WHEN
        String result = populateOrderTestService.getOrderCatalogFromTest(null);

        // THEN
        assertNull(result);
        verify(orOrderCatalogRepository).findOrderCatalog(isNull());
    }


    @Test
    void GIVEN_nullPerformSiteCodeAndResultMapHasStatus_WHEN_validateReferInOutStatus_THEN_returnsPopulatedMap() {
        // GIVEN
        Map<String,Object> resultMap = Map.of(VSTAT, "ACTIVE");
        when(referralTestCodeRepository.getEffStatus(anyString(), anyString())).thenReturn(resultMap);
        when(referredTestCodeAndDescriptionRepository.getVStat(anyString(), anyString()))
                .thenReturn("ACTIVE");

        // This path uses getOrderCatalogFromTest()
        when(orOrderCatalogRepository.findOrderCatalog(anyString())).thenReturn("CAT123");

        OrderCatalogForTestCodeDescriptionDTO dto = new OrderCatalogForTestCodeDescriptionDTO();
        dto.setChkForDuplBehindPeriod(5);
        dto.setChkForDuplBehindUnit("DAYS");
        dto.setChkForDuplBehindAction("WARN");
        dto.setDeptOnly("Y");
        when(orOrderCatalogRepository.findOrderCatalogByCode(anyString())).thenReturn(dto);

        // WHEN
        Map<String,Object> result = populateOrderTestService.validateReferInOutStatus(
                null, "FAC", "TESTCODE", null, Variables.VAR_APPLICATION_VERSION, "Y");

        // THEN
        assertEquals("ACTIVE", result.get(VSTAT));
        assertEquals(5, result.get("vRoPeriod"));
        assertEquals("DAYS", result.get("vRoUnits"));
        assertEquals("WARN", result.get("vAction"));
        assertEquals("Y", result.get("vDeptOnlyYn"));
    }

    @Test
    void GIVEN_nullPerformSiteCodeAndResultMapNullCheckInReferOutReturnsStatus_WHEN_validateReferInOutStatus_THEN_returnsStatus() {
        // GIVEN
        when(referralTestCodeRepository.getEffStatus(anyString(), anyString())).thenReturn(null);
        when(referredTestCodeAndDescriptionRepository.getVStat(anyString(), anyString()))
                .thenReturn("INACTIVE");

        // This path uses getOrderCatalogFromTest()
        when(orOrderCatalogRepository.findOrderCatalog(anyString())).thenReturn("CAT456");

        OrderCatalogForTestCodeDescriptionDTO dto = new OrderCatalogForTestCodeDescriptionDTO();
        dto.setChkForDuplBehindPeriod(3);
        dto.setChkForDuplBehindUnit("HOURS");
        dto.setChkForDuplBehindAction("BLOCK");
        dto.setDeptOnly("N");
        when(orOrderCatalogRepository.findOrderCatalogByCode(anyString())).thenReturn(dto);

        // WHEN
        Map<String,Object> result = populateOrderTestService.validateReferInOutStatus(
                null, "FAC", "TESTCODE", null, Variables.VAR_APPLICATION_VERSION, "Y");

        // THEN
        assertEquals("INACTIVE", result.get(VSTAT));
        assertEquals(3, result.get("vRoPeriod"));
        assertEquals("HOURS", result.get("vRoUnits"));
        assertEquals("BLOCK", result.get("vAction"));
        assertEquals("N", result.get("vDeptOnlyYn"));
    }

    @Test
    void GIVEN_nonNullPerformSiteCodeAndStatusNullCheckInReferOutReturnsStatus_WHEN_validateReferInOutStatus_THEN_returnsStatus() {
        // GIVEN
        when(referralTestCodeRepository.getEffStatus(anyString(), anyString(), anyString()))
                .thenReturn(null);
        when(referredTestCodeAndDescriptionRepository.getVStat(anyString(), anyString()))
                .thenReturn("REFERRED");

        // This path uses getOrderCatalogFromTest()
        when(orOrderCatalogRepository.findOrderCatalog(anyString()))
                .thenReturn("CAT789");

        OrderCatalogForTestCodeDescriptionDTO dto = new OrderCatalogForTestCodeDescriptionDTO();
        dto.setChkForDuplBehindPeriod(7);
        dto.setChkForDuplBehindUnit("WEEKS");
        dto.setChkForDuplBehindAction("ALLOW");
        dto.setDeptOnly("Y");
        when(orOrderCatalogRepository.findOrderCatalogByCode(anyString()))
                .thenReturn(dto);

        // WHEN
        Map<String,Object> result = populateOrderTestService.validateReferInOutStatus(
                "SITE", "FAC", "TESTCODE", null, Variables.VAR_APPLICATION_VERSION, "Y");

        // THEN
        assertEquals("REFERRED", result.get(VSTAT));
        assertEquals(7, result.get("vRoPeriod"));
        assertEquals("WEEKS", result.get("vRoUnits"));
        assertEquals("ALLOW", result.get("vAction"));
        assertEquals("Y", result.get("vDeptOnlyYn"));
    }

    @Test
    void GIVEN_validRow_WHEN_mapToTestCodesDTO_THEN_mapsAllFieldsCorrectly() {
        // GIVEN
        Object[] row = {
                "desc", "Y", "N", "result", "ERR", "R", 1, "SPEC",
                "Y", "N", "Y", "Y", "Y", "Y", "Y", "Y", "N",
                2, "Y", 3, "N"
        };

        // WHEN
        TestCodesDTO dto = populateOrderTestService.mapToTestCodesDTO(row);

        // THEN
        assertEquals("desc", dto.getLongDesc());
        assertEquals("Y", dto.getGroupTestYn());
        assertEquals("N", dto.getPromptResultYn());
        assertEquals("result", dto.getResultNameText());
        assertEquals("ERR", dto.getErrorWarningFlag());
        assertEquals("R", dto.getReferredTestYn());
        assertEquals(1, dto.getSeqNo());
        assertEquals("SPEC", dto.getSpecimenTypeCode());
        assertEquals("Y", dto.getNumericResultYn());
        assertEquals("N", dto.getPatientMarkerYn());
        assertEquals("Y", dto.getStatus());
        assertEquals("Y", dto.getReflexTestYn());
        assertEquals("Y", dto.getDetailblkNdStatus());
        assertEquals("Y", dto.getSystemDefinedYn());
        assertEquals("Y", dto.getIntervalTestYn());
        assertEquals("Y", dto.getSystemDefinedInd());
        assertEquals("N", dto.getAliquotLabelYn());
        assertEquals(2, dto.getNoOfAliquotLabels());
        assertEquals("Y", dto.getSlideLabelYn());
        assertEquals(3, dto.getNoOfSlideLabels());
    }

    // FINAL minimal GIVEN-WHEN-THEN test for mapToTestCodesDTO with mixed null and non-null elements

    @Test
    void GIVEN_mixedNullAndNonNullRow_WHEN_mapToTestCodesDTO_THEN_correctlyMapsValues() {
        // GIVEN
        Object[] row = new Object[21];
        row[0] = "LongDesc";
        row[6] = 5;
        row[17] = null;
        row[19] = 2;

        // WHEN
        TestCodesDTO dto = populateOrderTestService.mapToTestCodesDTO(row);

        // THEN
        assertEquals("LongDesc", dto.getLongDesc());
        assertEquals(5, dto.getSeqNo());
        assertEquals(0, dto.getNoOfAliquotLabels());
        assertEquals(2, dto.getNoOfSlideLabels());
    }

    @Test
    void GIVEN_rowWithNumericObjects_WHEN_mapToTestCodesDTO_THEN_correctlyCastsNumbers() {
        // GIVEN
        Object[] row = new Object[21];
        row[6] = Integer.valueOf(10);
        row[17] = Long.valueOf(5L);
        row[19] = Double.valueOf(3.0);

        // WHEN
        TestCodesDTO dto = populateOrderTestService.mapToTestCodesDTO(row);

        // THEN
        assertEquals(10, dto.getSeqNo());
        assertEquals(5, dto.getNoOfAliquotLabels());
        assertEquals(3, dto.getNoOfSlideLabels());
    }

    // FINAL strict GIVEN-WHEN-THEN for mapToTestCodesDTO handling of Strings for numerics

    @Test
    void GIVEN_rowWithStringNumbers_WHEN_mapToTestCodesDTO_THEN_throwsClassCastException() {
        // GIVEN
        Object[] row = new Object[21];
        row[6] = "10";
        row[17] = "5";
        row[19] = "3";

        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> populateOrderTestService.mapToTestCodesDTO(row));
    }

    // FINAL safe GIVEN-WHEN-THEN test for mapToTestCodesDTO with minimal filled fields

    @Test
    void GIVEN_partialRow_WHEN_mapToTestCodesDTO_THEN_setsAvailableValuesAndDefaults() {
        // GIVEN
        Object[] row = new Object[21];
        row[0] = "DESC";
        row[6] = 7;

        // WHEN
        TestCodesDTO dto = populateOrderTestService.mapToTestCodesDTO(row);

        // THEN
        assertEquals("DESC", dto.getLongDesc());
        assertEquals(7, dto.getSeqNo());
        assertEquals(0, dto.getNoOfAliquotLabels());
        assertEquals(0, dto.getNoOfSlideLabels());
    }

    @Test
    void GIVEN_fullRowWithStrings_WHEN_mapToTestCodesDTO_THEN_setsAllFields() {
        // GIVEN
        Object[] row = {
                "desc", "Y", "N", "result", "ERR", "R", 10, "SPEC",
                "Y", "N", "Y", "ACTIVE", "Y", "ACTIVE", "N", "Y", "N",
                5, "Y", 3, "N"
        };

        // WHEN
        TestCodesDTO dto = populateOrderTestService.mapToTestCodesDTO(row);

        // THEN
        assertEquals("desc", dto.getLongDesc());
        assertEquals(10, dto.getSeqNo());
        assertEquals(5, dto.getNoOfAliquotLabels());
        assertEquals(3, dto.getNoOfSlideLabels());
        assertEquals("Y", dto.getStatus());
    }

    // FINAL edge-case GIVEN-WHEN-THEN test for mapToTestCodesDTO with minimal non-null row

    @Test
    void GIVEN_minimallyFilledRow_WHEN_mapToTestCodesDTO_THEN_correctlyMapsSingleField() {
        // GIVEN
        Object[] row = new Object[21];
        row[0] = "Desc Only";

        // WHEN
        TestCodesDTO dto = populateOrderTestService.mapToTestCodesDTO(row);

        // THEN
        assertEquals("Desc Only", dto.getLongDesc());
        assertNull(dto.getSeqNo());
        assertEquals(0, dto.getNoOfAliquotLabels());
        assertEquals(0, dto.getNoOfSlideLabels());
    }

    // FINAL ultra-clean GIVEN-WHEN-THEN test for mapToTestCodesDTO with only description

    @Test
    void GIVEN_onlyDescription_WHEN_mapToTestCodesDTO_THEN_setsLongDesc() {
        // GIVEN
        Object[] row = new Object[21];
        row[0] = "Test Description";

        // WHEN
        TestCodesDTO dto = populateOrderTestService.mapToTestCodesDTO(row);

        // THEN
        assertEquals("Test Description", dto.getLongDesc());
        assertNull(dto.getSeqNo());
        assertEquals(0, dto.getNoOfAliquotLabels());
        assertEquals(0, dto.getNoOfSlideLabels());
    }

    @Test
    void testGetCatalogDetails_shouldReturnDTOWhenCatalogExists() throws Exception {
        // GIVEN
        String catalogCode = "CAT123";
        OrOrderCatalog mockCatalog = new OrOrderCatalog();
        mockCatalog.setOrderCatalogCode(catalogCode);
        mockCatalog.setOrderCategory("CATEGORY");
        mockCatalog.setContrModId("MODID");
        when(orOrderCatalogRepository.findByOrderCatalogCode(eq(catalogCode)))
                .thenReturn(mockCatalog);

        // WHEN
        Method method = PopulateOrderTestServiceImpl.class
                .getDeclaredMethod("getCatalogDetails", String.class);
        method.setAccessible(true);
        OrderCatalogDTO dto = (OrderCatalogDTO) method.invoke(populateOrderTestService, catalogCode);

        // THEN
        assertNotNull(dto);
        assertEquals(catalogCode, dto.getOrderCatalogCode());
        assertEquals("CATEGORY", dto.getOrderCategory());
        assertEquals("MODID", dto.getContrModId());
    }

    @Test
    void testGetCatalogDetails_shouldReturnDefaultDTOWhenCatalogIsNull() throws Exception {
        // GIVEN
        String catalogCode = "CAT123";
        when(orOrderCatalogRepository.findByOrderCatalogCode(eq(catalogCode)))
                .thenReturn(null);

        // WHEN
        Method method = PopulateOrderTestServiceImpl.class
                .getDeclaredMethod("getCatalogDetails", String.class);
        method.setAccessible(true);
        OrderCatalogDTO dto = (OrderCatalogDTO) method.invoke(populateOrderTestService, catalogCode);

        // THEN
        assertNotNull(dto);
        assertEquals(catalogCode, dto.getOrderCatalogCode());
        assertNull(dto.getOrderCategory());
        assertNull(dto.getContrModId());
    }

    @Test
    void testGetTestFromCatalog_shouldReturnTestCodeWhenFound() throws Exception {
        // GIVEN
        String catalogCode = "CAT123";
        String testCode = "TESTCODE";
        when(orOrderCatalogRepository.findTestCodeByCatalogCodeAndCategoryAndModId(
                eq(catalogCode), eq("LB"), eq("RL"))).thenReturn(testCode);

        // WHEN
        Method method = PopulateOrderTestServiceImpl.class
                .getDeclaredMethod("getTestFromCatalog", String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(populateOrderTestService, catalogCode);

        // THEN
        assertEquals(testCode, result);
    }

    @Test
    void testGetTestFromCatalog_shouldReturnShortenedCatalogCodeWhenNotFound() throws Exception {
        // GIVEN
        String longCatalogCode = "CATALOGCODETOOSHORTEN";
        when(orOrderCatalogRepository.findTestCodeByCatalogCodeAndCategoryAndModId(
                eq(longCatalogCode), eq("LB"), eq("RL"))).thenReturn(null);

        // WHEN
        Method method = PopulateOrderTestServiceImpl.class
                .getDeclaredMethod("getTestFromCatalog", String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(populateOrderTestService, longCatalogCode);

        // THEN
        assertEquals(longCatalogCode.substring(0, 10), result);
    }

    @Test
    void testGetTestFromCatalog_shouldReturnNullWhenCatalogCodeIsNull() throws Exception {
        // GIVEN - populateOrderTestService must not be null
        assertNotNull(populateOrderTestService);

        // WHEN
        Method method = PopulateOrderTestServiceImpl.class.getDeclaredMethod("getTestFromCatalog", String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(populateOrderTestService, (Object) null);

        // THEN
        assertNull(result);
    }

    @Test
    void testGetCatalogDetails_shouldReturnDTOWithData() throws Exception {
        // GIVEN
        String catalogCode = "CAT123";
        OrOrderCatalog mockCatalog = new OrOrderCatalog();
        mockCatalog.setOrderCatalogCode(catalogCode);
        mockCatalog.setOrderCategory("CATEGORY");
        mockCatalog.setContrModId("BT");

        when(orOrderCatalogRepository.findByOrderCatalogCode(catalogCode)).thenReturn(mockCatalog);

        // WHEN
        Method method = PopulateOrderTestServiceImpl.class.getDeclaredMethod(
                "getCatalogDetails", String.class);
        method.setAccessible(true);
        OrderCatalogDTO result = (OrderCatalogDTO) method.invoke(populateOrderTestService, catalogCode);

        // THEN
        assertEquals(catalogCode, result.getOrderCatalogCode());
        assertEquals("CATEGORY", result.getOrderCategory());
        assertEquals("BT", result.getContrModId());
    }

    @Test
    void testGetCatalogDetails_shouldHandleNullCatalog() throws Exception {
        // GIVEN
        String catalogCode = "CAT123";
        when(orOrderCatalogRepository.findByOrderCatalogCode(catalogCode)).thenReturn(null);

        // WHEN
        Method method = PopulateOrderTestServiceImpl.class.getDeclaredMethod(
                "getCatalogDetails", String.class);
        method.setAccessible(true);
        OrderCatalogDTO result = (OrderCatalogDTO) method.invoke(populateOrderTestService, catalogCode);

        // THEN
        assertEquals(catalogCode, result.getOrderCatalogCode());
        assertNull(result.getOrderCategory());
        assertNull(result.getContrModId());
    }

    @Test
    void testGetTestFromCatalog_shouldReturnFoundTestCode() throws Exception {
        // GIVEN
        String catalogCode = "CAT123";
        when(orOrderCatalogRepository.findTestCodeByCatalogCodeAndCategoryAndModId(
                eq(catalogCode), eq("LB"), eq("RL"))).thenReturn("TST456");

        // WHEN
        Method method = PopulateOrderTestServiceImpl.class.getDeclaredMethod(
                "getTestFromCatalog", String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(populateOrderTestService, catalogCode);

        // THEN
        assertEquals("TST456", result);
    }

    @Test
    void testGetTestFromCatalog_shouldFallbackToCatalogSubstring() throws Exception {
        // GIVEN
        String catalogCode = "CAT1234567890";
        when(orOrderCatalogRepository.findTestCodeByCatalogCodeAndCategoryAndModId(
                eq(catalogCode), eq("LB"), eq("RL"))).thenReturn(null);

        // WHEN
        Method method = PopulateOrderTestServiceImpl.class.getDeclaredMethod(
                "getTestFromCatalog", String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(populateOrderTestService, catalogCode);

        // THEN
        assertEquals(catalogCode.substring(0, 10), result);
    }

    @Test
    void testGetTestFromCatalog_ReturnNullWhenCatalogCodeIsNull() throws Exception {
        // WHEN
        Method method = PopulateOrderTestServiceImpl.class.getDeclaredMethod(
                "getTestFromCatalog", String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(populateOrderTestService, (Object) null);

        // THEN
        assertNull(result);
    }

    @Test
    void testGetTestCodeDescription_shouldReturnMappedValues_whenNonSystemDefined() throws Exception {
        // GIVEN
        String vTestCode = "TST001";
        String sectionCode = "SEC";
        String languageId = "EN";
        String performSiteCode = "SITE";
        String facilityId = "FAC";
        String appVersion = "1.0";

        Object[] rawResult = new Object[]{"TST001", "N", "X"};
        List<Object[]> rawResultsList = new ArrayList<>();
        rawResultsList.add(rawResult);

        when(rlTestCodeLangVWRepository.findTestDetailsNative(vTestCode, sectionCode, languageId))
                .thenReturn(rawResultsList);  // ✅ List<Object[]>


        // Spy mapToTestCodesDTO to return expected DTO
        TestCodesDTO dto = new TestCodesDTO();
        dto.setStatus("ACTIVE");
        dto.setSystemDefinedYn(YesOrNoValue.NO.getValue());
        dto.setSystemDefinedInd("X");
        doReturn(dto).when(populateOrderTestService).mapToTestCodesDTO(any());

        // Stub api call
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn("N");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

        // Stub endpoint URL
        when(apiEndpoints.getPatient()).thenReturn("http://mock-host/");

        // Stub validateReferInOutStatus
        Map<String, Object> referMap = Map.of("someKey", "someValue");
        doReturn(referMap).when(populateOrderTestService).validateReferInOutStatus(
                any(), any(), any(), any(), any(), any());

        // WHEN: invoke private method
        Method method = PopulateOrderTestServiceImpl.class
                .getDeclaredMethod("getTestCodeDescription", String.class, String.class, String.class, String.class, String.class, String.class);
        method.setAccessible(true);

        Map<String, Object> result = (Map<String, Object>) method.invoke(populateOrderTestService,
                vTestCode, sectionCode, languageId, performSiteCode, facilityId, appVersion);

        // THEN
        assertTrue(result.containsKey("someKey"));
    }

    @Test
    void testGetTestCodeDescription_shouldReturnDefaultMap_whenSystemDefined() throws Exception {
        // GIVEN
        String vTestCode = "TST002";
        String sectionCode = "SEC";
        String languageId = "EN";
        String performSiteCode = "SITE";
        String facilityId = "FAC";
        String appVersion = "1.0";

        Object[] rawResult = new Object[]{"TST002", YesOrNoValue.YES.getValue(), Variables.VAR_BTS_UNIT};
        List<Object[]> rawResultsList = new ArrayList<>();
        rawResultsList.add(rawResult);

        when(rlTestCodeLangVWRepository.findTestDetailsNative(vTestCode, sectionCode, languageId))
                .thenReturn(rawResultsList);

        PopulateOrderTestServiceImpl spyService = spy(populateOrderTestService);
        TestCodesDTO dto = new TestCodesDTO();
        dto.setStatus("ACTIVE");
        dto.setSystemDefinedYn(YesOrNoValue.YES.getValue());
        dto.setSystemDefinedInd(Variables.VAR_BTS_UNIT);
        doReturn(dto).when(spyService).mapToTestCodesDTO(any());

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn("Y");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

        // WHEN
        Method method = PopulateOrderTestServiceImpl.class
                .getDeclaredMethod("getTestCodeDescription", String.class, String.class, String.class, String.class, String.class, String.class);
        method.setAccessible(true);

        Map<String, Object> result = (Map<String, Object>) method.invoke(spyService, vTestCode, sectionCode, languageId, performSiteCode, facilityId, appVersion);

        // THEN
        assertTrue(result.containsKey("vRoPeriod"));
        assertTrue(result.containsKey("vRoUnits"));
    }

    @Test
    void testInsertCrossMatchTest_shouldCallValidateCancelCodeOnNOStatus() throws Exception {
        // GIVEN
        String lastTestCodeRecord = "CODE123";
        String orderId = "ORD001";
        String sectionCode = "SEC";
        String languageId = "EN";
        String facilityId = "FAC";
        String appVersion = "1.0";

        // Mock rlTestCodeLangVWRepository to return test data
        Object[] rawResult = new Object[]{"TST001", "N", "X"};
        List<Object[]> rawResultsList = new ArrayList<>();
        rawResultsList.add(rawResult);

        when(rlTestCodeLangVWRepository.findTestDetailsNative(lastTestCodeRecord, sectionCode, languageId))
                .thenReturn(rawResultsList);

        // Prepare DTO returned by mapToTestCodesDTO (you can use reflection if it's private)
        TestCodesDTO testDto = new TestCodesDTO();
        testDto.setStatus("ACTIVE");
        testDto.setSystemDefinedYn("N");
        testDto.setSystemDefinedInd("X");

        // Spy and override private method mapToTestCodesDTO
        PopulateOrderTestServiceImpl spyService = spy(populateOrderTestService);
        doReturn(testDto).when(spyService).mapToTestCodesDTO(any());

        // Mock apiService
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn("N");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

        // Mock API endpoint
        when(apiEndpoints.getPatient()).thenReturn("http://mock-api/");

        // Stub validateReferInOutStatus to return the desired map with vStat = 'N'
        Map<String, Object> mockTestDescMap = new HashMap<>();
        mockTestDescMap.put("vStat", YesOrNoValue.NO.getValue());
        doReturn(mockTestDescMap).when(spyService).validateReferInOutStatus(any(), any(), any(), any(), any(), any());

        // Stub validateCancelCode
        doNothing().when(spyService).validateCancelCode(orderId, languageId);

        // WHEN: invoke private method insertCrossMatchTest
        ReflectionTestUtils.invokeMethod(
                spyService,
                "insertCrossMatchTest",
                lastTestCodeRecord, orderId, sectionCode, languageId, facilityId, appVersion
        );

        // THEN
        verify(spyService, times(1)).validateCancelCode(orderId, languageId);
    }

    @Test
    void testUpdateOrderLineStatusReq_withAccessNumNull_andContOrderIndVAR_DS_shouldCallAllUpdates() throws Exception {
        // GIVEN
        String specimenNo = "SP001";
        String orderId = "ORD123";
        String orderTypeCode = "TYPE1";
        String testCode = "TST001";
        String mordStatus = "MORD";
        String cancelReason = "REASON";
        String userId = "USER1";

        // catalog not null
        when(insertReflexTestService.getCatalogFromTests(testCode)).thenReturn("CAT001");

        // simulate order line found with values
        Object[] values = new Object[]{"STATUS", null, Variables.VAR_DS, "PARENT001"};
        Object[] rowWrapper = new Object[]{values}; // wrapper like resultSet
        Optional<Object[]> orderLineOpt = Optional.of(rowWrapper);
        when(orOrderLineRepository.findOrderLine(orderId, orderTypeCode, "CAT001"))
                .thenReturn(orderLineOpt);

        // WHEN
        populateOrderTestService.updateOrderLineStatusReq(
                specimenNo, orderId, orderTypeCode, testCode, mordStatus, cancelReason, userId, CommonVariables.DEFAULT_WS_NO
        );

        // THEN
        verify(orOrderLineRepository).updateOrderLinesWithSpecimen(specimenNo, mordStatus, userId, orderId, orderTypeCode, "CAT001");
        verify(orOrderLineRepository, never()).updateOrderLinesWithoutSpecimen(any(), any(), any(), any(), any());
        verify(insertReflexTestService).updateOrderLineParentChildL(orderTypeCode, "CAT001", "PARENT001", cancelReason, userId);
    }

    @Test
    void testUpdateOrderLineStatusReq_whenOrderCatalogNull_shouldReturnEarly() throws Exception{
        when(insertReflexTestService.getCatalogFromTests("TST001")).thenReturn(null);

        populateOrderTestService.updateOrderLineStatusReq(
                "SP001", "ORD123", "TYPE1", "TST001", "MORD", "REASON", "USER1", CommonVariables.DEFAULT_WS_NO
        );

        verifyNoInteractions(orOrderLineRepository); // no DB update calls
    }

    @Test
    void testUpdateOrderLineStatusReq_whenOrderLineNotFound_shouldUpdateWithoutSpecimen()throws Exception {
        when(insertReflexTestService.getCatalogFromTests("TST001")).thenReturn("CAT001");
        when(orOrderLineRepository.findOrderLine(any(), any(), any())).thenReturn(Optional.empty());

        populateOrderTestService.updateOrderLineStatusReq(
                "SP001", "ORD123", "TYPE1", "TST001", "MORD", "REASON", "USER1", CommonVariables.DEFAULT_WS_NO
        );

        verify(orOrderLineRepository).updateOrderLinesWithSpecimen("SP001", "MORD", "USER1", "ORD123", "TYPE1", "CAT001");
        verify(orOrderLineRepository, never()).updateOrderLinesWithoutSpecimen(any(), any(), any(), any(), any());
    }
    @Test
    void testUpdateOrderLineStatusReq_whenAccessNumPresent_shouldCallUpdateWithoutSpecimen() throws Exception{
        when(insertReflexTestService.getCatalogFromTests("TST001")).thenReturn("CAT001");

        Object[] values = new Object[]{"STATUS", "ACC001", "N", null};
        Object[] rowWrapper = new Object[]{values};
        when(orOrderLineRepository.findOrderLine(any(), any(), any())).thenReturn(Optional.of(rowWrapper));

        populateOrderTestService.updateOrderLineStatusReq(
                "SP001", "ORD123", "TYPE1", "TST001", "MORD", "REASON", "USER1", CommonVariables.DEFAULT_WS_NO
        );

        verify(orOrderLineRepository).updateOrderLinesWithoutSpecimen("MORD", "USER1", "ORD123", "TYPE1", "CAT001");
        verify(orOrderLineRepository, never()).updateOrderLinesWithSpecimen(any(), any(), any(), any(), any(), any());
        verify(insertReflexTestService, never()).updateOrderLineParentChildL(any(), any(), any(), any(), any());
    }

    @Test
    void testUpdateOrderLineStatusReq_shouldThrowException_whenErrorOccurs() throws Exception {
        when(insertReflexTestService.getCatalogFromTests("TST001")).thenThrow(new RuntimeException("DB failure"));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                populateOrderTestService.updateOrderLineStatusReq(
                        "SP001", "ORD123", "TYPE1", "TST001", "MORD", "REASON", "USER1", CommonVariables.DEFAULT_WS_NO
                )
        );

        assertTrue(ex.getMessage().contains("Error updating order line status: DB failure"));
    }

    @Test
    void testFetchLongDescAndAddedDate_whenBothPresent_shouldReturnMapWithValues() throws Exception {
        // GIVEN
        String testCode = "T001";
        String sectionCode = "S001";
        String languageId = "EN";
        String orderId = "O001";
        String orderLineNumber = "1";

        RLTestCodeLangVW testCodeLangVW = new RLTestCodeLangVW();
        testCodeLangVW.setLongDesc("Hemoglobin");

        Date mockDate = new Date();

        when(rlTestCodeLangVWRepository.findLongDescAndAddedDate(testCode, sectionCode, languageId))
                .thenReturn(Optional.of(testCodeLangVW));
        when(orderLineHistoryRepository.findOrderDateTimeByOrderId(orderId, 1))
                .thenReturn(mockDate);

        // Use reflection to access private method
        Method method = PopulateOrderTestServiceImpl.class.getDeclaredMethod(
                "fetchLongDescAndAddedDate",
                String.class, String.class, String.class, String.class, String.class
        );
        method.setAccessible(true);

        // WHEN
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) method.invoke(
                populateOrderTestService, testCode, sectionCode, languageId, orderId, orderLineNumber
        );

        // THEN
        assertEquals("Hemoglobin", result.get("longDesc"));
        assertEquals(mockDate, result.get("orderDateTime"));
    }

    @Test
    void testFetchLongDescAndAddedDate_whenLongDescMissing_shouldReturnNullForLongDesc() throws Exception {
        String testCode = "T002";
        String sectionCode = "S002";
        String languageId = "EN";
        String orderId = "O002";
        String orderLineNumber = "2";

        when(rlTestCodeLangVWRepository.findLongDescAndAddedDate(testCode, sectionCode, languageId))
                .thenReturn(Optional.empty());
        when(orderLineHistoryRepository.findOrderDateTimeByOrderId(orderId, 2))
                .thenReturn(null);

        Method method = PopulateOrderTestServiceImpl.class.getDeclaredMethod(
                "fetchLongDescAndAddedDate",
                String.class, String.class, String.class, String.class, String.class
        );
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) method.invoke(
                populateOrderTestService, testCode, sectionCode, languageId, orderId, orderLineNumber
        );

        assertNull(result.get("longDesc"));
        assertNull(result.get("orderDateTime"));
    }

    @Test
    void GIVEN_orderLines_with_BT_modId_WHEN_populateOrderTests_THEN_insertsCrossMatchAnd_returnsEmptyList() throws Exception {
        // GIVEN
        when(populateOrderTestService.getOrderStatusTypes(anyString(), anyString()))
                .thenReturn(List.of("STAT1"));
        when(orderLineHistoryRepository.findOrderLineHistory(ORDER_ID, ORDER_TYPE_CODE, List.of("STAT1")))
                .thenReturn(List.<Object[]>of(new Object[]{"1", "ignored"}));
        OrderCatalogDTO mockDto = new OrderCatalogDTO();
        mockDto.setContrModId("BT");
        when(populateOrderTestService.getCatalogDetails(TEST_CODE)).thenReturn(mockDto);

        // WHEN
        List<Map<String, Object>> result = populateOrderTestService
                .populateOrderTests(ORDER_ID, ORDER_TYPE_CODE, SECTION_CODE, LANGUAGE_ID, FACILITY_ID, APP_VERSION, TEST_CODE);

        assertTrue(result.isEmpty());
    }


    @Test
    void GIVEN_orderLine_with_nonBT_modId_mStat_NO_and_cancelVStat_NO_WHEN_populateOrderTests_THEN_throwsRL7034() throws Exception {
        // GIVEN status lists
        when(populateOrderTestService.getOrderStatusTypes(anyString(), anyString()))
                .thenReturn(List.of("STAT1"));

        when(orderLineHistoryRepository.findOrderLineHistory(ORDER_ID, ORDER_TYPE_CODE, List.of("STAT1")))
                .thenReturn(List.<Object[]>of(new Object[]{"1", "ignore"}));

        // Catalog modId != BT
        OrderCatalogDTO mockDto = new OrderCatalogDTO();
        mockDto.setContrModId("XYZ");
        when(populateOrderTestService.getCatalogDetails(TEST_CODE)).thenReturn(mockDto);
        when(populateOrderTestService.getCatalogDetails("ignore")).thenReturn(new OrderCatalogDTO());

        // test not interval
        when(registrationServiceImpl.checkForIntervalTests(TEST_CODE)).thenReturn(null);
        when(populateOrderTestService.getTestFromCatalog(TEST_CODE)).thenReturn("catalogDetails");

        // test description VSTAT = NO
        Map<String, Object> desc = Map.of(VSTAT, YesOrNoValue.NO.getValue());
        when(populateOrderTestService.getTestCodeDescription(anyString(), eq(SECTION_CODE), eq(LANGUAGE_ID), any(), eq(FACILITY_ID), eq(APP_VERSION)))
                .thenReturn(desc);

        // cancel code returns VSTAT=NO
        Map<String, String> cancel = Map.of(VSTAT, YesOrNoValue.NO.getValue());
        when(populateOrderTestService.getCancelCodeForSuspend()).thenReturn(cancel);

        // Stub error message lookup
        when(registrationServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7034, LANGUAGE_ID))
                .thenReturn("Test error message");

        // WHEN / THEN
        BusinessException ex = assertThrows(BusinessException.class, () ->
                populateOrderTestService.populateOrderTests(
                        ORDER_ID, ORDER_TYPE_CODE, SECTION_CODE, LANGUAGE_ID, FACILITY_ID, APP_VERSION, TEST_CODE
                )
        );
        assertNotNull(ex.getExceptionMessage());
        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL7034));

    }

    @Test
    void GIVEN_mode_REG_and_nonDefaultVersion_WHEN_getOrderStatusTypes_THEN_returnsList_10_15_10_15() {
        // GIVEN
        String mode = "REG";
        String appVersion = "non-default-version";

        // WHEN
        List<String> result = populateOrderTestService.getOrderStatusTypes(mode, appVersion);

        // THEN
        assertEquals(List.of("10", "15", "10", "15"), result);
    }

    @Test
    void GIVEN_mode_CAN_and_nonDefaultVersion_WHEN_getOrderStatusTypes_THEN_returnsList_96_96_99_99() {
        // GIVEN
        String mode = "CAN";
        String appVersion = "non-default-version";

        // WHEN
        List<String> result = populateOrderTestService.getOrderStatusTypes(mode, appVersion);

        // THEN
        assertEquals(List.of("96", "96", "99", "99"), result);
    }

    @Test
    void GIVEN_nonMatchingAppVersionAndNdHmcYn_WHEN_validateReferInOutStatus_THEN_getCatalogFromTests_and_findOrderCatalogByCodeWithoutBillYn_are_used() {
        // GIVEN
        String vTestCode = "TEST123";
        String vStat = "S";
        String performSiteCode = "PERF001";
        String facilityId = "FAC001";
        String applicationVersion = "non-default-version";
        String ndHmcYn = "N";

        // mock status returned
        when(referralTestCodeRepository.getEffStatus(facilityId, vTestCode, performSiteCode))
                .thenReturn(vStat);

        // this triggers: vOrderCatalog = getCatalogFromTests(...)
        when(populateOrderTestService.getCatalogFromTests(vTestCode))
                .thenReturn("CAT123");

        // this triggers: findOrderCatalogByCodeWithoutBillYn(...)
        OrderCatalogForTestCodeDescriptionDTO dto = new OrderCatalogForTestCodeDescriptionDTO();
        dto.setChkForDuplBehindPeriod(30);
        dto.setChkForDuplBehindUnit("D");
        dto.setChkForDuplBehindAction("REJECT");
        dto.setDeptOnly("Y");

        when(orOrderCatalogRepository.findOrderCatalogByCodeWithoutBillYn("CAT123"))
                .thenReturn(dto);

        // WHEN
        Map<String, Object> result = populateOrderTestService.validateReferInOutStatus(
                performSiteCode, facilityId, vTestCode, vStat, applicationVersion, ndHmcYn
        );

        // THEN
        assertEquals("S", result.get(VSTAT));
        assertEquals(30, result.get("vRoPeriod"));
        assertEquals("D", result.get("vRoUnits"));
        assertEquals("REJECT", result.get("vAction"));
        assertEquals("Y", result.get("vDeptOnlyYn"));
    }

    @Test
    void GIVEN_orderId_notNull_and_vStat_NO_WHEN_validateCancelCode_THEN_throwsRL7066() {
        // GIVEN
        String orderId = "ORD123";
        String languageId = "EN";

        // mock cancel code with VSTAT = NO
        when(populateOrderTestService.getCancelCodeForSuspend())
                .thenReturn(Map.of(VSTAT, YesOrNoValue.NO.getValue()));

        // mock error message
        when(registrationServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7066, languageId))
                .thenReturn("Cancel not allowed");

        // WHEN / THEN
        BusinessException ex = assertThrows(BusinessException.class, () ->
                populateOrderTestService.validateCancelCode(orderId, languageId)
        );

        assertEquals("500", ex.getErrorCode());
        assertEquals("RL7066- Cancel not allowed", ex.getExceptionMessage());

    }

    @Test
    void GIVEN_orderLine_mStat_NO_and_orderId_null_WHEN_populateOrderTests_THEN_throwsRL1019() throws IOException, InterruptedException {
        // GIVEN
        when(populateOrderTestService.getOrderStatusTypes(anyString(), anyString()))
                .thenReturn(List.of("STAT1"));
        when(orderLineHistoryRepository.findOrderLineHistory(null, ORDER_TYPE_CODE, List.of("STAT1")))
                .thenReturn(List.<Object[]>of(new Object[]{"1", "code"}));

        OrderCatalogDTO dto = new OrderCatalogDTO();
        dto.setContrModId("MOD");
        when(populateOrderTestService.getCatalogDetails(TEST_CODE)).thenReturn(dto);
        when(populateOrderTestService.getTestFromCatalog(TEST_CODE)).thenReturn("catalogDetails");
        when(registrationServiceImpl.checkForIntervalTests(TEST_CODE)).thenReturn(null);
        when(populateOrderTestService.getTestCodeDescription(any(), any(), any(), any(), any(), any()))
                .thenReturn(Map.of(VSTAT, YesOrNoValue.NO.getValue()));

        when(registrationServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1019, LANGUAGE_ID))
                .thenReturn("Missing Order ID");

        // WHEN / THEN
        BusinessException ex = assertThrows(BusinessException.class, () ->
                populateOrderTestService.populateOrderTests(null, ORDER_TYPE_CODE, SECTION_CODE, LANGUAGE_ID, FACILITY_ID, APP_VERSION, TEST_CODE)
        );

        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL1019));
    }

    @Test
    void GIVEN_orderLine_mStat_S_WHEN_populateOrderTests_THEN_throwsRL1020() throws IOException, InterruptedException {
        // GIVEN
        when(populateOrderTestService.getOrderStatusTypes(anyString(), anyString()))
                .thenReturn(List.of("STAT1"));
        when(orderLineHistoryRepository.findOrderLineHistory(ORDER_ID, ORDER_TYPE_CODE, List.of("STAT1")))
                .thenReturn(List.<Object[]>of(new Object[]{"1", "code"}));

        OrderCatalogDTO dto = new OrderCatalogDTO();
        dto.setContrModId("MOD");
        when(populateOrderTestService.getCatalogDetails(TEST_CODE)).thenReturn(dto);
        when(populateOrderTestService.getTestFromCatalog(TEST_CODE)).thenReturn("catalogDetails");
        when(registrationServiceImpl.checkForIntervalTests(TEST_CODE)).thenReturn(null);
        when(populateOrderTestService.getTestCodeDescription(any(), any(), any(), any(), any(), any()))
                .thenReturn(Map.of(VSTAT, Variables.VAR_S));

        when(registrationServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1020, LANGUAGE_ID))
                .thenReturn("Invalid mStat S");

        // WHEN / THEN
        BusinessException ex = assertThrows(BusinessException.class, () ->
                populateOrderTestService.populateOrderTests(ORDER_ID, ORDER_TYPE_CODE, SECTION_CODE, LANGUAGE_ID, FACILITY_ID, APP_VERSION, TEST_CODE)
        );

        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL1020));
    }

    @Test
    void GIVEN_validNonBT_and_valid_mStat_WHEN_populateOrderTests_THEN_responseList_is_populated() throws Exception {
        // GIVEN
        when(populateOrderTestService.getOrderStatusTypes(anyString(), anyString()))
                .thenReturn(List.of("STAT1"));
        when(orderLineHistoryRepository.findOrderLineHistory(ORDER_ID, ORDER_TYPE_CODE, List.of("STAT1")))
                .thenReturn(List.<Object[]>of(new Object[]{"1", "T123"}));

        // vModId != BT
        OrderCatalogDTO dto = new OrderCatalogDTO();
        dto.setContrModId("NONBT");
        when(populateOrderTestService.getCatalogDetails(TEST_CODE)).thenReturn(dto);
        when(populateOrderTestService.getCatalogDetails("T123")).thenReturn(new OrderCatalogDTO());

        when(registrationServiceImpl.checkForIntervalTests(TEST_CODE)).thenReturn(null);
        when(populateOrderTestService.getTestFromCatalog(TEST_CODE)).thenReturn("testCatalogDetails");

        // Valid mStat != "N" or "S"
        when(populateOrderTestService.getTestCodeDescription(any(), any(), any(), any(), any(), any()))
                .thenReturn(Map.of(VSTAT, "Y"));

        // Fetching extra fields
        Map<String, Object> additionalFields = Map.of(
                LONG_DESC, "Long Desc",
                "addedDate", "2025-06-30",
                ORDER_DATE_ITEM, "2025-06-29"
        );

        doReturn(additionalFields).when(populateOrderTestService)
                .fetchLongDescAndAddedDate(any(), any(), any(), any(), any());


        // WHEN
        List<Map<String, Object>> result = populateOrderTestService.populateOrderTests(
                ORDER_ID, ORDER_TYPE_CODE, SECTION_CODE, LANGUAGE_ID, FACILITY_ID, APP_VERSION, TEST_CODE);

        // THEN
        assertEquals(1, result.size());
        Map<String, Object> map = result.get(0);
        assertEquals("Long Desc", map.get(LONG_DESC));
        assertEquals("2025-06-30", map.get("addedDate"));
        assertEquals("2025-06-29", map.get(ORDER_DATE_ITEM));
        assertEquals(TEST_CODE, map.get("testCode"));
        assertEquals("testCatalogDetails", map.get("testCatalogDetails"));
    }

    @Test
    void GIVEN_BT_modId_and_mStat_S_and_null_orderId_WHEN_populateOrderTests_THEN_throwsRL1020() throws Exception {
        // GIVEN
        String nullOrderId = null;

        when(populateOrderTestService.getOrderStatusTypes(anyString(), anyString()))
                .thenReturn(List.of("STAT1"));
        when(orderLineHistoryRepository.findOrderLineHistory(nullOrderId, ORDER_TYPE_CODE, List.of("STAT1")))
                .thenReturn(List.<Object[]>of(new Object[]{"1", "T123"}));

        // force modId = BT to enter insertCrossMatchTest
        OrderCatalogDTO btDto = new OrderCatalogDTO();
        btDto.setContrModId("BT");
        when(populateOrderTestService.getCatalogDetails(TEST_CODE)).thenReturn(btDto);

        // mStat = "S" in insertCrossMatchTest
        when(populateOrderTestService.getTestCodeDescription(any(), any(), any(), any(), any(), any()))
                .thenReturn(Map.of(VSTAT, Variables.VAR_S));

        when(registrationServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1020, LANGUAGE_ID))
                .thenReturn("Invalid state for BT test");

        // WHEN / THEN
        BusinessException ex = assertThrows(BusinessException.class, () ->
                populateOrderTestService.populateOrderTests(
                        nullOrderId, ORDER_TYPE_CODE, SECTION_CODE, LANGUAGE_ID, FACILITY_ID, APP_VERSION, TEST_CODE
                )
        );

        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL1020));
    }
}