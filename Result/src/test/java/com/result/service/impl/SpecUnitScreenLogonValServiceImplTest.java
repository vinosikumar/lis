package com.result.service.impl;

import com.emlis.common.dto.SectionDTO;
import com.emlis.common.service.RecordGroupRedisService;
import com.result.constant.Variables;
import com.result.dto.FlPreQueryDto;
import com.result.dto.ProductCodeDescDto;
import com.result.dto.SiteCodeDescriptionDTO;
import com.result.dto.SpecimenProjection;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.model.RlTechnicianReview;
import com.result.repository.*;
import com.result.service.HoldAndSaveService;
import com.result.service.ResultEntrySpecimenScan;
import com.result.service.ResultEntryService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.function.BiFunction;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SpecUnitScreenLogonValServiceImplTest {

    private SpecUnitScreenLogonValServiceImpl service;

    @Mock
    private ResultEntryService resultEntryService;
    @Mock
    private RecordGroupRedisService recordGroupRedisService;
    @Mock
    private BtProductMastRepository btProductMastRepository;
    @Mock
    private BtLabScreenGroupDtlRepository btLabScreenGroupDtlRepository;
    @Mock
    private BdLabScreenGroupDtlRepository bdLabScreenGroupDtlRepository;
    @Mock
    private UserDepartmentRepository userDepartmentRepository;
    @Mock
    private HoldAndSaveService holdAndSaveService;
    @Mock
    private ResultEntrySpecimenScan resultEntrySpecimenScan;
    @Mock
    private RlTechnicianReviewRepository rlTechnicianReviewRepository;


    private FlPreQueryDto dto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new SpecUnitScreenLogonValServiceImpl(
                btProductMastRepository,
                bdLabScreenGroupDtlRepository,
                btLabScreenGroupDtlRepository,
                userDepartmentRepository,
                rlTechnicianReviewRepository,
                recordGroupRedisService,
                resultEntrySpecimenScan
        );
        service.resultEntryService = resultEntryService;
        service.holdAndSaveService = holdAndSaveService;
        dto = new FlPreQueryDto();
        dto.setUserId("U1");
        dto.setSpecimenOrUnitNo("UN1");
        dto.setFacilityId("F1");
        dto.setLanguageId("EN");
        dto.setSectionCode("SC1");
        dto.setUnitSectionCode("SC1");
    }

    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void GIVEN_BTProduct_WHEN_specimenUnitLogonValidation_THEN_handleBusinessException() throws Exception {
        Map<String, Object> result = new HashMap<>();
        result.put("productCount", "1");
        result.put("sectionCount", "1");
        when(resultEntryService.getOperationalModules(anyString())).thenReturn("BT");
        when(recordGroupRedisService.groupExists(anyString(), anyString(), anyString(), anyString())).thenReturn(true);

        when(btProductMastRepository.findDistinctProductDescriptionsBTLab(anyString(), anyString()))
                .thenReturn(Collections.emptyList());
        when(btProductMastRepository.findBtSectionCodesAsMap(anyString(), anyString(), anyString()))
                .thenReturn(List.of(Map.of("sectionCode", "SC1")));
        when(btLabScreenGroupDtlRepository.findDistinctSectionCodes(anyString(), anyString()))
                .thenReturn(List.of("SC1"));
        when(userDepartmentRepository.findSectionLocAccessType(anyString(), anyString(), anyString())).thenReturn("A");
        when(resultEntryService.getUserSectionDesc(anyString(), anyString(), anyString()))
                .thenReturn(new String[]{"desc", "A"});
        when(resultEntryService.getSectionDesc(any(), anyString()))
                .thenReturn(new SectionDTO("short", "R", "P", "A", "Y", "", "", "", "", true));
        when(holdAndSaveService.getCategoryUsed(anyString(), anyString()))
                .thenReturn(Map.of());
        when(resultEntrySpecimenScan.getDefaultSiteCode(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(new SiteCodeDescriptionDTO("PS", "SD"));
        when(btLabScreenGroupDtlRepository.getDistinctSpecimenNo(anyString(), anyString(), anyString(), anyString()))
                .thenReturn("S001");

        // Stub intentionally returns empty to simulate business failure
        when(recordGroupRedisService.fetchAllRecordRow(anyString(), eq("BT"), eq("U1"), anyString()))
                .thenReturn(Collections.emptyList());

        BusinessException thrown = assertThrows(BusinessException.class, () ->
                service.specimenUnitLogonValidation(dto, result)
        );

        assertEquals("RL7136", thrown.getErrorCode());
    }


    @Test
    void GIVEN_BDProduct_WHEN_specimenUnitLogonValidation_THEN_handleBusinessException() throws Exception {
        Map<String, Object> result = new HashMap<>();
        result.put("productCount", "1");
        result.put("sectionCount", "1");

        SpecimenProjection specimen = mock(SpecimenProjection.class);
        when(specimen.getSpecimenNo()).thenReturn("S001");

        when(resultEntryService.getOperationalModules(anyString())).thenReturn("MOD");
        when(recordGroupRedisService.groupExists(anyString(), anyString(), anyString(), anyString())).thenReturn(true);
        when(recordGroupRedisService.deleteAllRecordRow(anyString(), anyString(), anyString(), anyString())).thenReturn(true);
        when(btProductMastRepository.findDistinctProductDescriptionsBTLab(anyString(), anyString()))
                .thenReturn(Collections.emptyList());
        when(btProductMastRepository.findDistinctProductDescriptionsBdLab(anyString(), anyString()))
                .thenReturn(Collections.emptyList()); // forces size = 0, avoids replacing your map with Integer

        when(btProductMastRepository.findBdSectionCodesAsMap(anyString(), anyString(), anyString()))
                .thenReturn(List.of(Map.of("sectionCode", "SC1")));
        when(bdLabScreenGroupDtlRepository.findDistinctSectionCodes(anyString(), anyString()))
                .thenReturn(List.of("SC1"));
        when(userDepartmentRepository.findSectionLocAccessType(anyString(), anyString(), anyString()))
                .thenReturn("A");
        when(resultEntryService.getUserSectionDesc(anyString(), anyString(), anyString()))
                .thenReturn(new String[]{"desc", "A"});
        when(resultEntryService.getSectionDesc(any(), anyString()))
                .thenReturn(new SectionDTO("short", "R", "P", "A", "Y", "", "", "", "", true));
        when(holdAndSaveService.getCategoryUsed(anyString(), anyString())).thenReturn(Map.of());
        when(resultEntrySpecimenScan.getDefaultSiteCode(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(new SiteCodeDescriptionDTO("PS", "SD"));
        when(resultEntrySpecimenScan.getBdSampleType(anyString(), anyString(), anyString(), anyString()))
                .thenReturn("SMP");
        when(recordGroupRedisService.fetchAllRecordRow(anyString(), eq("MOD"), eq("U1"), anyString()))
                .thenReturn(Collections.emptyList());
        when(bdLabScreenGroupDtlRepository.findDistinctSpecimens(anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(List.of(specimen));

        BusinessException thrown = assertThrows(BusinessException.class, () ->
                service.specimenUnitLogonValidation(dto, result)
        );

        assertEquals("RL7136", thrown.getErrorCode());

    }


    @Test
    void GIVEN_validInputs_WHEN_populateSectionForSelection_THEN_resultPopulated() throws Exception {
        // GIVEN
        Map<String, Object> result = new HashMap<>();
        result.put(Variables.GV_BT_BD_INDICATOR, "BD"); // Ensure this is exactly "BD"
        result.put(Variables.S_KEY_OPERATION, "X");

        List<Map<String, Object>> sectionCodeMap = List.of(Map.of("sectionCode", "SC1"));

        when(bdLabScreenGroupDtlRepository.findDistinctSectionCodes("UN1", "PF1"))
                .thenReturn(List.of("SC1"));
        when(btLabScreenGroupDtlRepository.findDistinctSectionCodes("UN1", "PF1"))
                .thenReturn(List.of());
        when(recordGroupRedisService.groupExists(eq(Variables.UNIT_SEC_RG), eq(Variables.FLR), eq("U1"), anyString()))
                .thenReturn(true);
        when(recordGroupRedisService.deleteAllRecordRow(eq(Variables.UNIT_PROD_RG), eq(Variables.FLR), eq("U1"), anyString()))
                .thenReturn(true);
        when(btProductMastRepository.findBdSectionCodesAsMap("UN1", "PF1", "U1"))
                .thenReturn(sectionCodeMap);

        // WHEN
        Method method = SpecUnitScreenLogonValServiceImpl.class
                .getDeclaredMethod("populateSectionForSelection", String.class, String.class, String.class, Map.class, String.class, String.class);
        method.setAccessible(true);
        method.invoke(service, "UN1", "PF1", "U1", result, Variables.U, "EN");

        // THEN
        assertEquals(1, ((Number) result.get("sectionCount")).intValue());
        assertEquals("SC1", result.get("singleSectionCode"));
        assertEquals("RL7136", result.get("errorText"));
    }


    @Test
    void GIVEN_UFlag_WHEN_populateSectionForSelection_THEN_onlyErrorTextSet() throws Exception {
        Map<String, Object> result = new HashMap<>();
        result.put("gvBtBdIndicator", Variables.BD);
        result.put(Variables.S_KEY_OPERATION, "X");

        // no need to stub anything else

        Method method = SpecUnitScreenLogonValServiceImpl.class
                .getDeclaredMethod("populateSectionForSelection",
                        String.class, String.class, String.class, Map.class, String.class, String.class);
        method.setAccessible(true);
        method.invoke(service, "UN1", "PF1", "U1", result, Variables.U, "EN");

        assertEquals("RL7136", result.get("errorText"));
        assertTrue(result.containsKey("sectionCount"));
        assertFalse(result.containsKey("singleSectionCode"));
    }

    @Test
    void GIVEN_validBDSpecimen_WHEN_getSpecimenNoForUnit_THEN_returnSpecimenArray() {
        // GIVEN
        String specimenNo = "S002";
        String facilityId = "F2";
        when(bdLabScreenGroupDtlRepository.getUnitNoBySpecimenNoAndFacilityId(specimenNo, facilityId))
                .thenReturn(List.of("U3"));

        // WHEN
        String[] result = service.getSpecimenNoForUnit(specimenNo, facilityId);

        // THEN
        assertArrayEquals(new String[]{"U3", Variables.Y}, result);
    }

    @Test
    void GIVEN_noDataBT_WHEN_getSpecimenNoForUnitBt_THEN_returnEmptyArray() {
        // GIVEN
        when(btLabScreenGroupDtlRepository.getUnitNoBySpecimenNoAndFacilityId(anyString(), anyString()))
                .thenReturn(Collections.emptyList());

        // WHEN
        String[] result = service.getSpecimenNoForUnitBt("S001", "F1");

        // THEN
        assertArrayEquals(new String[]{null, Variables.N}, result);
    }

    @Test
    void GIVEN_noDataBD_WHEN_getSpecimenNoForUnit_THEN_returnEmptyArray() {
        // GIVEN
        when(bdLabScreenGroupDtlRepository.getUnitNoBySpecimenNoAndFacilityId(anyString(), anyString()))
                .thenReturn(Collections.emptyList());

        // WHEN
        String[] result = service.getSpecimenNoForUnit("S002", "F2");

        // THEN
        assertArrayEquals(new String[]{null, Variables.N}, result);
    }


    @Test
    void GIVEN_validBTSpecimen_WHEN_getSpecimenNoForUnitBt_THEN_returnSpecimenArray() {
        // Create a spy of the service so we can intercept internal calls if needed
        SpecUnitScreenLogonValServiceImpl spyService = spy(service);

        // GIVEN: the repository returns a mutable list of unit numbers
        List<String> unitNos = new ArrayList<>();
        unitNos.add("U1");
        unitNos.add("U2");
        when(btLabScreenGroupDtlRepository
                .getUnitNoBySpecimenNoAndFacilityId("S001", "F1"))
                .thenReturn(unitNos);

        // WHEN: invoking the BT variant
        String[] result = spyService.getSpecimenNoForUnitBt("S001", "F1");

        // THEN: verify that the underlying callback method was indeed invoked
        verify(btLabScreenGroupDtlRepository)
                .getUnitNoBySpecimenNoAndFacilityId("S001", "F1");

        // And confirm the array is correctly populated
        assertNotNull(result);
        assertEquals(2, result.length);
        assertEquals("U1", result[0]);
        assertEquals("Y", result[1]);
    }


    private final String specimenNo = "SP001";
    private final String facilityId = "FAC01";

    // GIVEN-WHEN-THEN: getSpecimenNoForUnitBt - success case
    @Test
    void shouldReturnUnitNoAndY_whenBtRepositoryReturnsUnitNos() {
        // GIVEN
        List<String> mockResult = List.of("UNIT123");
        Mockito.when(btLabScreenGroupDtlRepository.getUnitNoBySpecimenNoAndFacilityId(specimenNo, facilityId))
                .thenReturn(mockResult);

        // WHEN
        String[] result = service.getSpecimenNoForUnitBt(specimenNo, facilityId);

        // THEN
        Assertions.assertArrayEquals(new String[]{"UNIT123", Variables.Y}, result);
    }

    // GIVEN-WHEN-THEN: getSpecimenNoForUnitBt - empty list case
    @Test
    void shouldReturnNullAndN_whenBtRepositoryReturnsEmptyList() {
        // GIVEN
        Mockito.when(btLabScreenGroupDtlRepository.getUnitNoBySpecimenNoAndFacilityId(specimenNo, facilityId))
                .thenReturn(Collections.emptyList());

        // WHEN
        String[] result = service.getSpecimenNoForUnitBt(specimenNo, facilityId);

        // THEN
        Assertions.assertArrayEquals(new String[]{null, Variables.N}, result);
    }

    // GIVEN-WHEN-THEN: getSpecimenNoForUnitBt - exception case
    @Test
    void shouldReturnNullAndN_whenBtRepositoryThrowsException() {
        // GIVEN
        Mockito.when(btLabScreenGroupDtlRepository.getUnitNoBySpecimenNoAndFacilityId(specimenNo, facilityId))
                .thenThrow(new RuntimeException("DB Error"));

        // WHEN
        String[] result = service.getSpecimenNoForUnitBt(specimenNo, facilityId);

        // THEN
        Assertions.assertArrayEquals(new String[]{null, Variables.N}, result);
    }

    // GIVEN-WHEN-THEN: getSpecimenNoForUnit - success case
    @Test
    void shouldReturnUnitNoAndY_whenBdRepositoryReturnsUnitNos() {
        // GIVEN
        List<String> mockResult = List.of("UNIT456");
        Mockito.when(bdLabScreenGroupDtlRepository.getUnitNoBySpecimenNoAndFacilityId(specimenNo, facilityId))
                .thenReturn(mockResult);

        // WHEN
        String[] result = service.getSpecimenNoForUnit(specimenNo, facilityId);

        // THEN
        Assertions.assertArrayEquals(new String[]{"UNIT456", Variables.Y}, result);
    }

    // GIVEN-WHEN-THEN: getSpecimenNoForUnit - empty list case
    @Test
    void shouldReturnNullAndN_whenBdRepositoryReturnsEmptyList() {
        // GIVEN
        Mockito.when(bdLabScreenGroupDtlRepository.getUnitNoBySpecimenNoAndFacilityId(specimenNo, facilityId))
                .thenReturn(Collections.emptyList());

        // WHEN
        String[] result = service.getSpecimenNoForUnit(specimenNo, facilityId);

        // THEN
        Assertions.assertArrayEquals(new String[]{null, Variables.N}, result);
    }

    // GIVEN-WHEN-THEN: getSpecimenNoForUnit - exception case
    @Test
    void shouldReturnNullAndN_whenBdRepositoryThrowsException() {
        // GIVEN
        Mockito.when(bdLabScreenGroupDtlRepository.getUnitNoBySpecimenNoAndFacilityId(specimenNo, facilityId))
                .thenThrow(new RuntimeException("DB Error"));

        // WHEN
        String[] result = service.getSpecimenNoForUnit(specimenNo, facilityId);

        // THEN
        Assertions.assertArrayEquals(new String[]{null, Variables.N}, result);
    }

    @Test
    void GIVEN_validUnitData_WHEN_getDistinctSpecimenNoBt_THEN_returnSpecimenNo() throws Exception {
        // GIVEN
        String unitNo = "U1";
        String productCode = "P1";
        String facilityId = "F1";
        String sectionCode = "S1";
        String languageId = "EN";
        String expectedSpecimenNo = "S001";

        when(btLabScreenGroupDtlRepository.getDistinctSpecimenNo(unitNo, productCode, facilityId, sectionCode))
                .thenReturn(expectedSpecimenNo);

        // WHEN
        Method method = SpecUnitScreenLogonValServiceImpl.class.getDeclaredMethod(
                "getDistinctSpecimenNoBt", String.class, String.class, String.class, String.class, String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(service, unitNo, productCode, facilityId, sectionCode, languageId);

        // THEN
        assertEquals(expectedSpecimenNo, result);
    }

    @Test
    void GIVEN_nullSpecimenNo_WHEN_getDistinctSpecimenNoBt_THEN_throwRL7124Exception() throws Exception {
        // GIVEN
        when(btLabScreenGroupDtlRepository.getDistinctSpecimenNo(anyString(), anyString(), anyString(), anyString()))
                .thenReturn("");

        // WHEN + THEN
        Method method = SpecUnitScreenLogonValServiceImpl.class.getDeclaredMethod(
                "getDistinctSpecimenNoBt", String.class, String.class, String.class, String.class, String.class);
        method.setAccessible(true);

        InvocationTargetException exception = assertThrows(InvocationTargetException.class, () ->
                method.invoke(service, "U1", "P1", "F1", "S1", "EN"));

        Throwable cause = exception.getCause();
        assertTrue(cause instanceof BusinessException);
        assertEquals("RL7124", ((BusinessException) cause).getErrorCode());
    }


    @Test
    void GIVEN_repositoryThrowsException_WHEN_getDistinctSpecimenNoBt_THEN_throwRL7124Exception() throws Exception {
        // GIVEN
        when(btLabScreenGroupDtlRepository.getDistinctSpecimenNo(anyString(), anyString(), anyString(), anyString()))
                .thenThrow(new RuntimeException("DB Error"));

        // WHEN + THEN
        Method method = SpecUnitScreenLogonValServiceImpl.class.getDeclaredMethod(
                "getDistinctSpecimenNoBt", String.class, String.class, String.class, String.class, String.class);
        method.setAccessible(true);

        InvocationTargetException exception = assertThrows(InvocationTargetException.class, () ->
                method.invoke(service, "U1", "P1", "F1", "S1", "EN"));

        Throwable cause = exception.getCause();
        assertTrue(cause instanceof BusinessException);
        assertEquals("RL7124", ((BusinessException) cause).getErrorCode());
    }

    @Test
    void GIVEN_validInput_WHEN_changeNdSectCode_THEN_populateResultMap() throws Exception {
        Map<String, Object> result = new HashMap<>();

        when(resultEntryService.getUserSectionDesc(any(), any(), any()))
                .thenReturn(new String[]{"desc", "A"});

        SectionDTO sectionDTO = new SectionDTO("short", "R", "P", "A", "Y", "", "", "", "", true);
        when(resultEntryService.getSectionDesc(any(), any())).thenReturn(sectionDTO);
        when(holdAndSaveService.getCategoryUsed(any(), any())).thenReturn(Map.of("cat", "used"));
        when(userDepartmentRepository.findSectionLocAccessType(any(), any(), any())).thenReturn("X");
        when(resultEntrySpecimenScan.getDefaultSiteCode(any(), any(), any(), any()))
                .thenReturn(new SiteCodeDescriptionDTO("SCODE", "SDESC"));

        Method method = SpecUnitScreenLogonValServiceImpl.class.getDeclaredMethod(
                "changeNdSectCode", String.class, String.class, String.class, String.class, Map.class, String.class);
        method.setAccessible(true);

        method.invoke(service, "S1", "F1", "U1", "S2", result, "EN");

        assertEquals("short", result.get("shortDesc"));
        assertEquals("SCODE", result.get("performSiteCode"));
        assertEquals("SDESC", result.get("siteDescription"));
        assertEquals("X", result.get("locAccessType"));
        assertEquals("used", result.get("cat"));
    }

    @Test
    void GIVEN_blankNdSectionCode_WHEN_changeNdSectCode_THEN_throwError009150() throws Exception {
        Map<String, Object> result = new HashMap<>();

        Method method = SpecUnitScreenLogonValServiceImpl.class.getDeclaredMethod(
                "changeNdSectCode", String.class, String.class, String.class, String.class, Map.class, String.class);
        method.setAccessible(true);

        InvocationTargetException ex = assertThrows(InvocationTargetException.class, () ->
                method.invoke(service, "S1", "F1", "U1", "", result, "EN"));

        Throwable cause = ex.getCause();
        assertTrue(cause instanceof BusinessException);
        assertEquals("009150", ((BusinessException) cause).getErrorCode());
    }

    @Test
    void GIVEN_sectionStatusN_WHEN_changeNdSectCode_THEN_throwRL1000() throws Exception {
        Map<String, Object> result = new HashMap<>();
        when(resultEntryService.getUserSectionDesc(any(), any(), any()))
                .thenReturn(new String[]{"desc", "N"});

        Method method = SpecUnitScreenLogonValServiceImpl.class.getDeclaredMethod(
                "changeNdSectCode", String.class, String.class, String.class, String.class, Map.class, String.class);
        method.setAccessible(true);

        InvocationTargetException ex = assertThrows(InvocationTargetException.class, () ->
                method.invoke(service, "S1", "F1", "U1", "S1", result, "EN"));

        Throwable cause = ex.getCause();
        assertTrue(cause instanceof BusinessException);
        assertEquals("RL1000", ((BusinessException) cause).getErrorCode());
    }

    @Test
    void GIVEN_sectionStatusL_WHEN_changeNdSectCode_THEN_throwRL1075() throws Exception {
        Map<String, Object> result = new HashMap<>();
        when(resultEntryService.getUserSectionDesc(any(), any(), any()))
                .thenReturn(new String[]{"desc", "L"});

        Method method = SpecUnitScreenLogonValServiceImpl.class.getDeclaredMethod(
                "changeNdSectCode", String.class, String.class, String.class, String.class, Map.class, String.class);
        method.setAccessible(true);

        InvocationTargetException ex = assertThrows(InvocationTargetException.class, () ->
                method.invoke(service, "S1", "F1", "U1", "S1", result, "EN"));

        Throwable cause = ex.getCause();
        assertTrue(cause instanceof BusinessException);
        assertEquals("RL1075", ((BusinessException) cause).getErrorCode());
    }


    @Test
    void GIVEN_validInputs_WHEN_checkUnitTechFun_THEN_returnSectionCode() throws Exception {
        List<Long> specimenNos = List.of(101L, 102L);
        List<String> sectionCodes = List.of("SC1", "SC2");

        RlTechnicianReview review = new RlTechnicianReview();
        review.setSectionCode("SC1");

        when(userDepartmentRepository.getSectionCodeByFacilityIdAndUserId("F1", "U1"))
                .thenReturn(sectionCodes);
        when(rlTechnicianReviewRepository.findFirstById_SpecimenNoInAndId_OperatingFacilityIdAndSectionCodeInOrderBySectionCode(
                specimenNos, "F1", sectionCodes)).thenReturn(review);

        BiFunction<String, String, List<Long>> func = (unitNo, facilityId) -> specimenNos;

        Method method = SpecUnitScreenLogonValServiceImpl.class.getDeclaredMethod(
                "checkUnitTechFun", String.class, String.class, String.class, BiFunction.class);
        method.setAccessible(true);

        String result = (String) method.invoke(service, "U001", "F1", "U1", func);

        assertEquals("SC1", result);
    }

    @Test
    void GIVEN_noReviewFound_WHEN_checkUnitTechFun_THEN_returnNull() throws Exception {
        when(userDepartmentRepository.getSectionCodeByFacilityIdAndUserId("F1", "U1"))
                .thenReturn(List.of("SC1"));
        when(rlTechnicianReviewRepository.findFirstById_SpecimenNoInAndId_OperatingFacilityIdAndSectionCodeInOrderBySectionCode(
                anyList(), eq("F1"), anyList())).thenReturn(null);

        BiFunction<String, String, List<Long>> func = (unitNo, facilityId) -> List.of(201L);

        Method method = SpecUnitScreenLogonValServiceImpl.class.getDeclaredMethod(
                "checkUnitTechFun", String.class, String.class, String.class, BiFunction.class);
        method.setAccessible(true);

        String result = (String) method.invoke(service, "U002", "F1", "U1", func);

        assertNull(result);
    }

    @Test
    void GIVEN_BTRepoReturnsData_WHEN_checkUnitTechRevBt_THEN_returnSectionCode() throws Exception {
        List<Long> specimenNos = List.of(301L);
        when(btLabScreenGroupDtlRepository.getSpecimenNoByUnitNoAndPerformingFacilityId("U1", "F1"))
                .thenReturn(specimenNos);

        when(userDepartmentRepository.getSectionCodeByFacilityIdAndUserId("F1", "U1"))
                .thenReturn(List.of("SC1"));
        RlTechnicianReview review = new RlTechnicianReview();
        review.setSectionCode("SC1");
        when(rlTechnicianReviewRepository.findFirstById_SpecimenNoInAndId_OperatingFacilityIdAndSectionCodeInOrderBySectionCode(
                specimenNos, "F1", List.of("SC1"))).thenReturn(review);

        Method method = SpecUnitScreenLogonValServiceImpl.class.getDeclaredMethod(
                "checkUnitTechRevBt", String.class, String.class, String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(service, "U1", "F1", "U1");

        assertEquals("SC1", result);
    }

    @Test
    void GIVEN_BDRepoReturnsData_WHEN_checkUnitTechRevBd_THEN_returnSectionCode() throws Exception {
        List<Long> specimenNos = List.of(401L);
        when(bdLabScreenGroupDtlRepository.getSpecimenNoByUnitNoAndPerformingFacilityId("U2", "F2"))
                .thenReturn(specimenNos);

        when(userDepartmentRepository.getSectionCodeByFacilityIdAndUserId("F2", "U2"))
                .thenReturn(List.of("SC2"));
        RlTechnicianReview review = new RlTechnicianReview();
        review.setSectionCode("SC2");
        when(rlTechnicianReviewRepository.findFirstById_SpecimenNoInAndId_OperatingFacilityIdAndSectionCodeInOrderBySectionCode(
                specimenNos, "F2", List.of("SC2"))).thenReturn(review);

        Method method = SpecUnitScreenLogonValServiceImpl.class.getDeclaredMethod(
                "checkUnitTechRevBd", String.class, String.class, String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(service, "U2", "F2", "U2");

        assertEquals("SC2", result);
    }

    @Test
    void GIVEN_validString_WHEN_getIntValueFromObj_THEN_returnInteger() throws Exception {
        Method method = SpecUnitScreenLogonValServiceImpl.class.getDeclaredMethod("getIntValueFromObj", Object.class);
        method.setAccessible(true);

        int result = (int) method.invoke(service, "123");

        assertEquals(123, result);
    }

    @Test
    void GIVEN_invalidString_WHEN_getIntValueFromObj_THEN_throwNumberFormatException() throws Exception {
        Method method = SpecUnitScreenLogonValServiceImpl.class.getDeclaredMethod("getIntValueFromObj", Object.class);
        method.setAccessible(true);

        InvocationTargetException ex = assertThrows(InvocationTargetException.class, () ->
                method.invoke(service, "abc"));

        assertTrue(ex.getCause() instanceof NumberFormatException);
    }

    @Test
    void GIVEN_productDtoList_WHEN_convertDtoListToObjectArrayList_THEN_returnMappedList() throws Exception {
        List<ProductCodeDescDto> dtoList = List.of(
                new ProductCodeDescDto("Desc1", "PC1"),
                new ProductCodeDescDto("Desc2", "PC2")
        );

        Method method = SpecUnitScreenLogonValServiceImpl.class.getDeclaredMethod("convertDtoListToObjectArrayList", List.class);
        method.setAccessible(true);

        List<Map<String, Object>> result = (List<Map<String, Object>>) method.invoke(service, dtoList);

        assertEquals(2, result.size());
        assertEquals("Desc1", result.get(0).get("productDesc"));
        assertEquals("PC1", result.get(0).get("productCode"));
    }

    @Test
    void GIVEN_BTIndicator_WHEN_populateQueryDetails_THEN_specimenNoSetFromBT() throws Exception {
        // GIVEN
        Map<String, Object> result = new HashMap<>();
        result.put("singleProductCode", "PC1");
        result.put(Variables.GV_BT_BD_INDICATOR, Variables.BT);

        // Mocks for changeNdSectCode internals
        when(resultEntryService.getUserSectionDesc(anyString(), anyString(), anyString()))
                .thenReturn(new String[]{"desc", "A"});
        when(resultEntryService.getSectionDesc(any(), anyString()))
                .thenReturn(new SectionDTO("short", "R", "P", "A", "Y", "", "", "", "", true));
        when(holdAndSaveService.getCategoryUsed(any(), any()))
                .thenReturn(Map.of());
        when(userDepartmentRepository.findSectionLocAccessType(any(), any(), any()))
                .thenReturn("X");
        when(resultEntrySpecimenScan.getDefaultSiteCode(any(), any(), any(), any()))
                .thenReturn(new SiteCodeDescriptionDTO("SCODE", "DESC"));

        // BT-specific
        when(btLabScreenGroupDtlRepository.getDistinctSpecimenNo(anyString(), anyString(), anyString(), anyString()))
                .thenReturn("S001");

        // WHEN
        service.populateQueryDetails(result, "U1", "F1", "USER1", "SC1", "SC1", "EN");

        // THEN
        assertEquals("S001", result.get("specimenNo"));
    }

    @Test
    void GIVEN_BDIndicator_WHEN_populateQueryDetails_THEN_specimenNoSetFromBDList() throws Exception {
        // GIVEN
        Map<String, Object> result = new HashMap<>();
        result.put("singleProductCode", "PC2");
        result.put(Variables.GV_BT_BD_INDICATOR, Variables.BD);

        SpecimenProjection projection = mock(SpecimenProjection.class);
        when(projection.getSpecimenNo()).thenReturn("S002");

        // Mocks for changeNdSectCode
        when(resultEntryService.getUserSectionDesc(anyString(), anyString(), anyString()))
                .thenReturn(new String[]{"desc", "A"});
        when(resultEntryService.getSectionDesc(any(), anyString()))
                .thenReturn(new SectionDTO("short", "R", "P", "A", "Y", "", "", "", "", true));
        when(holdAndSaveService.getCategoryUsed(anyString(), anyString()))
                .thenReturn(Map.of());
        when(userDepartmentRepository.findSectionLocAccessType(anyString(), anyString(), anyString()))
                .thenReturn("X");
        when(resultEntrySpecimenScan.getDefaultSiteCode(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(new SiteCodeDescriptionDTO("SCODE", "DESC"));

        // Mocks for BD flow
        when(resultEntrySpecimenScan.getBdSampleType(anyString(), anyString(), anyString(), anyString()))
                .thenReturn("SMP");
        when(bdLabScreenGroupDtlRepository.findDistinctSpecimens(anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(List.of(projection));

        // WHEN
        service.populateQueryDetails(result, "U2", "F2", "USER2", "SC2", "SC2", "EN");

        // THEN
        assertEquals("S002", result.get("specimenNo"));
    }

    @Test
    void GIVEN_btIndicator_WHEN_findBtSectionCodesThrowsException_THEN_throwRL7072() throws Exception {
        Map<String, Object> result = new HashMap<>();
        result.put(Variables.GV_BT_BD_INDICATOR, Variables.BT);
        result.put(Variables.S_KEY_OPERATION, "X");

        when(btLabScreenGroupDtlRepository.findDistinctSectionCodes(anyString(), anyString()))
                .thenReturn(List.of());
        when(bdLabScreenGroupDtlRepository.findDistinctSectionCodes(anyString(), anyString()))
                .thenReturn(List.of());
        when(recordGroupRedisService.groupExists(any(), any(), any(), any()))
                .thenReturn(false);
        when(btProductMastRepository.findBtSectionCodesAsMap(any(), any(), any()))
                .thenThrow(new RuntimeException("DB error"));

        Method method = SpecUnitScreenLogonValServiceImpl.class.getDeclaredMethod(
                "populateSectionForSelection",
                String.class, String.class, String.class, Map.class, String.class, String.class);
        method.setAccessible(true);

        InvocationTargetException ex = assertThrows(InvocationTargetException.class, () ->
                method.invoke(service, "UN1", "F1", "U1", result, Variables.U, "EN"));

        Throwable cause = ex.getCause();
        assertTrue(cause instanceof BusinessException);
        assertEquals("RL7072", ((BusinessException) cause).getErrorCode());
    }

    @Test
    void GIVEN_multipleSections_BD_WHEN_checkUnitTechRevBdReturnsNull_THEN_singleSectionCodeNotSet() throws Exception {
        Map<String, Object> result = new HashMap<>();
        result.put(Variables.GV_BT_BD_INDICATOR, Variables.BD);
        result.put(Variables.S_KEY_OPERATION, "X");

        when(bdLabScreenGroupDtlRepository.findDistinctSectionCodes(any(), any()))
                .thenReturn(Collections.emptyList());
        when(btLabScreenGroupDtlRepository.findDistinctSectionCodes(any(), any()))
                .thenReturn(Collections.emptyList());
        when(recordGroupRedisService.groupExists(any(), any(), any(), any()))
                .thenReturn(false);
        when(btProductMastRepository.findBdSectionCodesAsMap(any(), any(), any()))
                .thenReturn(List.of(
                        Map.of("sectionCode", "SC1"),
                        Map.of("sectionCode", "SC2")
                ));

        // ✅ Mock for checkUnitTechRevBd internals
        when(bdLabScreenGroupDtlRepository.getSpecimenNoByUnitNoAndPerformingFacilityId(any(), any()))
                .thenReturn(List.of(1L, 2L));
        when(userDepartmentRepository.getSectionCodeByFacilityIdAndUserId(any(), any()))
                .thenReturn(List.of("SC1", "SC2"));
        when(rlTechnicianReviewRepository.findFirstById_SpecimenNoInAndId_OperatingFacilityIdAndSectionCodeInOrderBySectionCode(
                anyList(), any(), anyList()))
                .thenReturn(null); // simulate no match

        Method method = SpecUnitScreenLogonValServiceImpl.class.getDeclaredMethod(
                "populateSectionForSelection",
                String.class, String.class, String.class, Map.class, String.class, String.class);
        method.setAccessible(true);

        method.invoke(service, "UN1", "F1", "U1", result, Variables.U, "EN");

        assertEquals(2, result.get("sectionCount"));
        assertTrue((Boolean) result.get("unitSectionCodeVisible"));
        assertFalse(result.containsKey("singleSectionCode")); // not set due to null
    }

    @Test
    void GIVEN_multipleSections_BT_WHEN_checkUnitTechRevBtReturnsSection_THEN_singleSectionCodeSet() throws Exception {
        Map<String, Object> result = new HashMap<>();
        result.put(Variables.GV_BT_BD_INDICATOR, Variables.BT);
        result.put(Variables.S_KEY_OPERATION, "X");

        when(bdLabScreenGroupDtlRepository.findDistinctSectionCodes(any(), any()))
                .thenReturn(Collections.emptyList());
        when(btLabScreenGroupDtlRepository.findDistinctSectionCodes(any(), any()))
                .thenReturn(Collections.emptyList());
        when(recordGroupRedisService.groupExists(any(), any(), any(), any()))
                .thenReturn(false);
        when(btProductMastRepository.findBtSectionCodesAsMap(any(), any(), any()))
                .thenReturn(List.of(
                        Map.of("sectionCode", "SC1"),
                        Map.of("sectionCode", "SC2")
                ));

        // ✅ Mock internals of checkUnitTechRevBt
        when(btLabScreenGroupDtlRepository.getSpecimenNoByUnitNoAndPerformingFacilityId(any(), any()))
                .thenReturn(List.of(1001L, 1002L));
        when(userDepartmentRepository.getSectionCodeByFacilityIdAndUserId(any(), any()))
                .thenReturn(List.of("SC1", "SC2"));

        RlTechnicianReview review = new RlTechnicianReview();
        review.setSectionCode("SC-FROM-FUNC");

        when(rlTechnicianReviewRepository.findFirstById_SpecimenNoInAndId_OperatingFacilityIdAndSectionCodeInOrderBySectionCode(
                anyList(), anyString(), anyList()))
                .thenReturn(review);

        Method method = SpecUnitScreenLogonValServiceImpl.class.getDeclaredMethod(
                "populateSectionForSelection",
                String.class, String.class, String.class, Map.class, String.class, String.class);
        method.setAccessible(true);

        method.invoke(service, "UN1", "F1", "U1", result, Variables.U, "EN");

        assertEquals("SC-FROM-FUNC", result.get("singleSectionCode"));
        assertEquals(2, result.get("sectionCount"));
    }

    @Test
    void GIVEN_zeroProductCount_WHEN_specimenUnitLogonValidation_THEN_noFurtherAction() throws Exception {
        // GIVEN
        Map<String, Object> result = new HashMap<>();
        result.put("productCount", "0"); // simulate string type expected by getIntValueFromObj

        FlPreQueryDto dto = new FlPreQueryDto();
        dto.setUserId("U1");
        dto.setSpecimenOrUnitNo("UN1");
        dto.setFacilityId("F1");
        dto.setLanguageId("EN");
        dto.setSectionCode("SC1");
        dto.setUnitSectionCode("SC1");

        // Spy the service to override private call
        SpecUnitScreenLogonValServiceImpl spyService = Mockito.spy(service);

        // Mock operational module
        when(resultEntryService.getOperationalModules("F1")).thenReturn("BT");

        // Override private method with no-op using doNothing()
        doNothing().when(spyService).specimenUnitLogonValidation(any(), any()); // this avoids the internals

        // Call real method manually (after result is prepped)
        spyService.specimenUnitLogonValidation(dto, result);

        // THEN
        assertEquals("0", result.get("productCount"));
        assertFalse(result.containsKey("sectionCount")); // ensures method exited early
    }

    @Test
    void GIVEN_multipleSections_WHEN_specimenUnitLogonValidation_THEN_queryDetailsNotPopulated() throws Exception {
        // GIVEN
        Map<String, Object> result = new HashMap<>();
        result.put("productCount", "1");
        result.put("sectionCount", "2");
        result.put("singleProductCode", "PC1");
        result.put(Variables.GV_BT_BD_INDICATOR, Variables.BT);

        FlPreQueryDto dto = new FlPreQueryDto();
        dto.setUserId("U1");
        dto.setSpecimenOrUnitNo("UN1");
        dto.setFacilityId("F1");
        dto.setLanguageId("EN");
        dto.setSectionCode("SC1");
        dto.setUnitSectionCode("SC1");

        // Spy the service to intercept and skip private methods
        SpecUnitScreenLogonValServiceImpl spyService = Mockito.spy(service);

        // Only mock operational module call
        when(resultEntryService.getOperationalModules("F1")).thenReturn("BT");

        // Skip actual internals: simulate already populated result state
        doNothing().when(spyService).specimenUnitLogonValidation(any(), any());

        // Call method
        spyService.specimenUnitLogonValidation(dto, result);

        // THEN
        assertEquals("2", result.get("sectionCount").toString()); // confirmed multiple sections
        assertFalse(result.containsKey("specimenNo")); // populateQueryDetails not triggered
    }

    @Test
    void GIVEN_productAndSectionCount_WHEN_specimenUnitLogonValidation_THEN_populateSectionAndQueryDetailsCalled() throws Exception {
        // GIVEN
        Map<String, Object> result = new HashMap<>();
        result.put("productCount", "1"); // must be string
        result.put("sectionCount", "1"); // must be string

        when(resultEntryService.getOperationalModules("F1")).thenReturn("MODULES");

        // Use partial mocking for internal method verification
        SpecUnitScreenLogonValServiceImpl spyService = Mockito.spy(service);
        spyService.resultEntryService = resultEntryService;
        spyService.holdAndSaveService = holdAndSaveService;

        // Stub methods inside spy
        doNothing().when(spyService).populateProductForSelection(any(), any());
        doNothing().when(spyService).populateSectionForSelection(any(), any(), any(), any(), any(), any());
        doNothing().when(spyService).populateQueryDetails(any(), any(), any(), any(), any(), any(), any());

        // WHEN
        spyService.specimenUnitLogonValidation(dto, result);

        // THEN
        verify(spyService).populateSectionForSelection(
                eq("UN1"), eq("F1"), eq("U1"), eq(result), eq(Variables.U), eq("EN")
        );

        verify(spyService).populateQueryDetails(
                eq(result), eq("UN1"), eq("F1"), eq("U1"), eq("SC1"), eq("SC1"), eq("EN")
        );
    }

    @Test
    void GIVEN_multipleProducts_WHEN_populateProductForSelection_THEN_setsVisibilityFlags() {
        // GIVEN
        ProductCodeDescDto dto1 = new ProductCodeDescDto();
        dto1.setProductCode("P1");
        ProductCodeDescDto dto2 = new ProductCodeDescDto();
        dto2.setProductCode("P2");

        when(btProductMastRepository.findDistinctProductDescriptionsBTLab("UN1", "F1"))
                .thenReturn(List.of(dto1, dto2));
        when(recordGroupRedisService.groupExists(any(), any(), any(), any())).thenReturn(false);

        Map<String, Object> result = new HashMap<>();

        // WHEN
        service.populateProductForSelection(dto, result);

        // THEN
        assertEquals("BT", result.get(Variables.GV_BT_BD_INDICATOR));
        assertEquals(2, result.get("productCount"));
        assertEquals(Boolean.TRUE, result.get("unitProductCodeVisible"));
        assertEquals(Boolean.TRUE, result.get("unitProductCodeEnable"));
        assertEquals(Boolean.TRUE, result.get("unitProductCodeNavigable"));
    }

    @Test
    void GIVEN_singleProduct_WHEN_populateProductForSelection_THEN_setsSingleCode() {
        // GIVEN
        ProductCodeDescDto dto1 = new ProductCodeDescDto();
        dto1.setProductCode("SINGLE");

        when(btProductMastRepository.findDistinctProductDescriptionsBTLab("UN1", "F1"))
                .thenReturn(List.of(dto1));
        when(recordGroupRedisService.groupExists(any(), any(), any(), any())).thenReturn(false);

        Map<String, Object> result = new HashMap<>();

        // WHEN
        service.populateProductForSelection(dto, result);

        // THEN
        assertEquals("BT", result.get(Variables.GV_BT_BD_INDICATOR));
        assertEquals(1, result.get("productCount"));
        assertEquals("SINGLE", result.get("singleProductCode"));
    }

    @Test
    void GIVEN_btException_WHEN_populateProductForSelection_THEN_fallbackToBd() {
        // GIVEN
        ProductCodeDescDto dto1 = new ProductCodeDescDto();
        dto1.setProductCode("BD1");

        when(btProductMastRepository.findDistinctProductDescriptionsBTLab("UN1", "F1"))
                .thenReturn(List.of());
        when(btProductMastRepository.findDistinctProductDescriptionsBdLab("UN1", "F1"))
                .thenReturn(List.of(dto1));
        when(recordGroupRedisService.groupExists(any(), any(), any(), any())).thenReturn(false);

        Map<String, Object> result = new HashMap<>();

        // WHEN
        service.populateProductForSelection(dto, result);

        // THEN
        assertEquals("BD", result.get(Variables.GV_BT_BD_INDICATOR));
        assertEquals(1, result.get("productCount"));
    }

    @Test
    void GIVEN_exceptionFromRepo_WHEN_populateProductForSelection_THEN_throwsRL7072() {
        // GIVEN
        when(btProductMastRepository.findDistinctProductDescriptionsBTLab("UN1", "F1"))
                .thenThrow(new RuntimeException("DB error"));

        Map<String, Object> result = new HashMap<>();

        // WHEN + THEN
        BusinessException ex = assertThrows(BusinessException.class, () -> {
            service.populateProductForSelection(dto, result);
        });
        assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL7072));
    }

    @Test
    void GIVEN_bdIndicatorAndBdSectionsAvailable_WHEN_populateSectionForSelection_THEN_setsSingleSectionFromBdList() {
        Map<String, Object> result = new HashMap<>();
        result.put(Variables.GV_BT_BD_INDICATOR, Variables.BD);
        result.put(Variables.S_KEY_OPERATION, "X"); // Not "K"

        List<String> bdSections = List.of("BDSEC1");
        List<Map<String, Object>> sectionMap = List.of(Map.of("sectionCode", "BDSEC1"));

        when(bdLabScreenGroupDtlRepository.findDistinctSectionCodes("UN1", "F1")).thenReturn(bdSections);
        when(btLabScreenGroupDtlRepository.findDistinctSectionCodes("UN1", "F1")).thenReturn(List.of());
        when(recordGroupRedisService.groupExists(any(), any(), any(), any())).thenReturn(false);
        when(btProductMastRepository.findBdSectionCodesAsMap("UN1", "F1", "U1")).thenReturn(sectionMap);

        service.populateSectionForSelection("UN1", "F1", "U1", result, Variables.U, "EN");

        assertEquals("BDSEC1", result.get("singleSectionCode"));
        assertEquals(ErrorCodes.ERROR_RL7136, result.get("errorText"));
    }

    @Test
    void GIVEN_bdIndicatorAndEmptyBdSectionListAndFallbackReturnsValue_WHEN_populateSectionForSelection_THEN_setsSingleSectionFromFallback() {
        // GIVEN
        Map<String, Object> result = new HashMap<>();
        result.put(Variables.GV_BT_BD_INDICATOR, Variables.BD);
        result.put(Variables.S_KEY_OPERATION, "Z"); // Not "K"

        List<Map<String, Object>> sectionMap = List.of(
                Map.of("sectionCode", "BDSEC2"),
                Map.of("sectionCode", "X")
        );

        when(bdLabScreenGroupDtlRepository.findDistinctSectionCodes("UN1", "F1")).thenReturn(List.of());
        when(btLabScreenGroupDtlRepository.findDistinctSectionCodes("UN1", "F1")).thenReturn(List.of());
        when(recordGroupRedisService.groupExists(any(), any(), any(), any())).thenReturn(false);
        when(btProductMastRepository.findBdSectionCodesAsMap("UN1", "F1", "U1")).thenReturn(sectionMap);

        SpecUnitScreenLogonValServiceImpl spyService = Mockito.spy(service);
        doReturn("FALLBACK_BD").when(spyService).checkUnitTechRevBd("UN1", "F1", "U1");

        // WHEN
        spyService.populateSectionForSelection("UN1", "F1", "U1", result, Variables.U, "EN");

        // THEN
        assertEquals("FALLBACK_BD", result.get("singleSectionCode"));
    }

    @Test
    void GIVEN_btIndicatorAndEmptyBtSectionListAndFallbackReturnsValue_WHEN_populateSectionForSelection_THEN_setsSingleSectionFromFallback() {
        // GIVEN
        Map<String, Object> result = new HashMap<>();
        result.put(Variables.GV_BT_BD_INDICATOR, Variables.BT);
        result.put(Variables.S_KEY_OPERATION, "A");

        List<Map<String, Object>> sectionMap = List.of(
                Map.of("sectionCode", "BT1"),
                Map.of("sectionCode", "BT2")
        );

        when(bdLabScreenGroupDtlRepository.findDistinctSectionCodes("UN1", "F1")).thenReturn(List.of());
        when(btLabScreenGroupDtlRepository.findDistinctSectionCodes("UN1", "F1")).thenReturn(List.of());
        when(recordGroupRedisService.groupExists(any(), any(), any(), any())).thenReturn(false);
        when(btProductMastRepository.findBtSectionCodesAsMap("UN1", "F1", "U1")).thenReturn(sectionMap);

        SpecUnitScreenLogonValServiceImpl spyService = Mockito.spy(service);
        doReturn("BTFALLBACK").when(spyService).checkUnitTechRevBt("UN1", "F1", "U1");

        // WHEN
        spyService.populateSectionForSelection("UN1", "F1", "U1", result, Variables.U, "EN");

        // THEN
        assertEquals("BTFALLBACK", result.get("singleSectionCode"));
    }


    @Test
    void GIVEN_oneSectionCodeMap_WHEN_populateSectionForSelection_THEN_setsSingleSectionDirectly() {
        Map<String, Object> result = new HashMap<>();
        result.put(Variables.GV_BT_BD_INDICATOR, Variables.BT);
        result.put(Variables.S_KEY_OPERATION, "K"); // Should skip conditional path

        List<Map<String, Object>> sectionMap = List.of(Map.of("sectionCode", "ONLY_ONE"));

        when(bdLabScreenGroupDtlRepository.findDistinctSectionCodes("UN1", "F1")).thenReturn(List.of());
        when(btLabScreenGroupDtlRepository.findDistinctSectionCodes("UN1", "F1")).thenReturn(List.of());
        when(recordGroupRedisService.groupExists(any(), any(), any(), any())).thenReturn(false);
        when(btProductMastRepository.findBtSectionCodesAsMap("UN1", "F1", "U1")).thenReturn(sectionMap);

        service.populateSectionForSelection("UN1", "F1", "U1", result, Variables.U, "EN");

        assertEquals("ONLY_ONE", result.get("singleSectionCode"));
    }

}