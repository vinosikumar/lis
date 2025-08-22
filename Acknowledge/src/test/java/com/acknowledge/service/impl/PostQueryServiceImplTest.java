package com.acknowledge.service.impl;

import com.acknowledge.client.ApiService;
import com.acknowledge.config.ApiEndpoints;
import com.acknowledge.dto.SpecimenDto;
import com.acknowledge.dto.TestCodeDto;
import com.acknowledge.exception.BusinessException;
import com.acknowledge.exception.ErrorCodes;
import com.acknowledge.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostQueryServiceImplTest {


    @Mock private ApiService apiService;
    @Mock private ApiEndpoints apiEndpoints;
    @Mock private ObjectMapper objectMapper;
    @Mock private RlSpecimensForVerifyRepository rlSpecimensForVerifyRepository;
    @Mock private RlRequestHeaderRepository rlRequestHeaderRepository;
    @Mock
    private RlPatientMasterRepository rlPatientMasterRepository;
    @InjectMocks
    @Spy
    private PostQueryServiceImpl spyService;
    @Mock
    private RlRequestDetailRepository rlRequestDetailRepository;
    @Mock
    private SmMessageViewRepository smMessageViewRepository;

    @Mock
    private MpPatientMastRepository mpPatientMastRepository;

    @Mock
    private RlReferralLangVwRepository rlReferralLangVwRepository;

    @Mock
    private  OrderHistoryRepository orderHistoryRepository;

    @Mock
    private IpNursingUnitLangRepository ipNursingUnitLangRepository;

    @Mock
    private OpClinicLangViewRepository opClinicLangViewRepository;

    @Mock
    private SmFunctionControlRepository smFunctionControlRepository;
    @Mock
    private AcknowledgeServiceImpl acknowledgeService;

    @InjectMocks
    private PostQueryServiceImpl postQueryService;

    private final String patientId = "P123";
    private final String languageId = "EN";
    private final String facilityId = "F001";
    private final String sectionCode = "BIO";
    private final String userId = "USR01";
    private final String performSiteCode = "SITE123";
    SpecimenDto dto;

    @BeforeEach
    void setUp() {
        dto = new SpecimenDto();
        dto.setSpecimenNo("123");
    }

    private SpecimenDto createDto(String userId, String facId, String secCode, String specNo, String performSiteCode) {
        SpecimenDto dto = new SpecimenDto();
        dto.setUserId(userId);
        dto.setFacilityId(facId);
        dto.setSectionCode(secCode);
        dto.setSpecimenNo(specNo);
        dto.setPerformSiteCode(performSiteCode);
        return dto;
    }

    @Test
    void testFetchReferralPatientDetailsSuccess() {
        Object[] resultRow = new Object[]{"John Doe", "ACT123", "M", "Y", new Date()};
        when(rlPatientMasterRepository.fetchReferralPatientDetails(patientId, languageId))
                .thenReturn(Collections.singletonList(resultRow));

        Map<String, Object> result = postQueryService.fetchReferralPatientDetails(patientId, languageId);

        assertEquals("John Doe", result.get("shortName"));
        assertEquals("ACT123", result.get("actualPatientId"));
        assertEquals("M", result.get("sex"));
        assertEquals("Y", result.get("actualDobYn"));
        assertNotNull(result.get("dateOfBirth"));
    }

    @Test
    void testFetchReferralPatientDetailsThrowsWhenNoRecord() {
        when(rlPatientMasterRepository.fetchReferralPatientDetails(patientId, languageId))
                .thenReturn(Collections.emptyList());

        when(acknowledgeService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3084, languageId))
                .thenReturn("No patient found");

        BusinessException exception = assertThrows(BusinessException.class,
                () -> postQueryService.fetchReferralPatientDetails(patientId, languageId));

        assertEquals(ErrorCodes.ERROR_RL3084 + "- No patient found", exception.getMessage());
        assertEquals(ErrorCodes.ERROR_RL3084, exception.getErrorCode());
    }

    @Test
    void testFetchReferralPatientDetailsThrowsWhenMultipleRecords() {
        Object[] row1 = new Object[]{"John", "ACT1", "M", "Y", new Date()};
        Object[] row2 = new Object[]{"Jane", "ACT2", "F", "N", new Date()};
        when(rlPatientMasterRepository.fetchReferralPatientDetails(patientId, languageId))
                .thenReturn(Arrays.asList(row1, row2));

        when(acknowledgeService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3080, languageId))
                .thenReturn("Multiple patients found");

        BusinessException exception = assertThrows(BusinessException.class,
                () -> postQueryService.fetchReferralPatientDetails(patientId, languageId));

        assertEquals(ErrorCodes.ERROR_RL3080 + "- Multiple patients found", exception.getMessage());
        assertEquals(ErrorCodes.ERROR_RL3080, exception.getErrorCode());
    }

    @Test
    void testFetchInOutPatientDetailsSuccess() {
        Object[] resultRow = new Object[]{"Jane Doe", "F", new Date(), "N"};
        when(mpPatientMastRepository.fetchInOutPatientDetails(patientId, languageId))
                .thenReturn(Collections.singletonList(resultRow));

        Map<String, Object> result = postQueryService.fetchInOutPatientDetails(patientId, languageId);

        assertEquals("Jane Doe", result.get("shortName"));
        assertEquals("F", result.get("sex"));
        assertNotNull(result.get("dateOfBirth"));
        assertEquals("N", result.get("actualDobYn"));
    }

    @Test
    void testFetchInOutPatientDetailsThrowsWhenNoRecord() {
        when(mpPatientMastRepository.fetchInOutPatientDetails(patientId, languageId))
                .thenReturn(Collections.emptyList());

        when(acknowledgeService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3084, languageId))
                .thenReturn("No in/out patient found");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> postQueryService.fetchInOutPatientDetails(patientId, languageId));

        assertEquals(ErrorCodes.ERROR_RL3084 + "- No in/out patient found", ex.getMessage());
        assertEquals(ErrorCodes.ERROR_RL3084, ex.getErrorCode());
    }

    @Test
    void testFetchInOutPatientDetailsThrowsWhenMultipleRecords() {
        Object[] row1 = new Object[]{"Jane", "F", new Date(), "Y"};
        Object[] row2 = new Object[]{"Janet", "F", new Date(), "N"};
        when(mpPatientMastRepository.fetchInOutPatientDetails(patientId, languageId))
                .thenReturn(Arrays.asList(row1, row2));

        when(acknowledgeService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3080, languageId))
                .thenReturn("Multiple in/out patients found");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> postQueryService.fetchInOutPatientDetails(patientId, languageId));

        assertEquals(ErrorCodes.ERROR_RL3080 + "- Multiple in/out patients found", ex.getMessage());
        assertEquals(ErrorCodes.ERROR_RL3080, ex.getErrorCode());
    }

    @Test
    void testGetReferralSuccess() {
        String sourceCode = "SRC001";
        String languageId = "EN";
        String expectedDescription = "Referral Description";

        when(rlReferralLangVwRepository.findReferralDescription(sourceCode, languageId))
                .thenReturn(expectedDescription);

        String result = postQueryService.getReferral(sourceCode, languageId);

        assertEquals(expectedDescription, result);
    }

    @Test
    void testGetReferralThrowsBusinessException() {
        String sourceCode = "SRC001";
        String languageId = "EN";

        when(rlReferralLangVwRepository.findReferralDescription(sourceCode, languageId))
                .thenThrow(new RuntimeException("DB error"));
        when(acknowledgeService.getErrorMessageByErrorCode(ErrorCodes.ERROR_SY0127, languageId))
                .thenReturn("Unable to fetch referral");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> postQueryService.getReferral(sourceCode, languageId));

        assertEquals(ErrorCodes.ERROR_SY0127, ex.getErrorCode());
        assertEquals(ErrorCodes.ERROR_SY0127 + "- Unable to fetch referral", ex.getMessage());
    }

    @Test
    void testGetWardSuccess() {
        String sourceCode = "WARD001";
        String facilityId = "FAC123";
        String languageId = "EN";
        String expectedDescription = "Ward A";

        when(ipNursingUnitLangRepository.findWardDescription(facilityId, sourceCode, languageId))
                .thenReturn(expectedDescription);

        String result = postQueryService.getWard(sourceCode, facilityId, languageId);

        assertEquals(expectedDescription, result);
    }

    @Test
    void testGetWardThrowsBusinessException() {
        String sourceCode = "WARD001";
        String facilityId = "FAC123";
        String languageId = "EN";

        when(ipNursingUnitLangRepository.findWardDescription(facilityId, sourceCode, languageId))
                .thenThrow(new RuntimeException("DB failure"));
        when(acknowledgeService.getErrorMessageByErrorCode(ErrorCodes.ERROR_SY0127, languageId))
                .thenReturn("Failed to fetch ward description");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> postQueryService.getWard(sourceCode, facilityId, languageId));

        assertEquals(ErrorCodes.ERROR_SY0127, ex.getErrorCode());
        assertEquals(ErrorCodes.ERROR_SY0127 + "- Failed to fetch ward description", ex.getMessage());
    }

    @Test
    void testGetClinicSuccess() {
        String sourceCode = "CLINIC001";
        String facilityId = "FAC456";
        String languageId = "EN";
        String expectedDescription = "Clinic A";

        when(opClinicLangViewRepository.findClinicDescription(facilityId, sourceCode, languageId))
                .thenReturn(expectedDescription);

        String result = postQueryService.getClinic(sourceCode, facilityId, languageId);

        assertEquals(expectedDescription, result);
    }

    @Test
    void testGetClinicThrowsBusinessException() {
        String sourceCode = "CLINIC001";
        String facilityId = "FAC456";
        String languageId = "EN";

        when(opClinicLangViewRepository.findClinicDescription(facilityId, sourceCode, languageId))
                .thenThrow(new RuntimeException("DB error"));
        when(acknowledgeService.getErrorMessageByErrorCode(ErrorCodes.ERROR_SY0127, languageId))
                .thenReturn("Unable to fetch clinic");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> postQueryService.getClinic(sourceCode, facilityId, languageId));

        assertEquals(ErrorCodes.ERROR_SY0127, ex.getErrorCode());
        assertEquals(ErrorCodes.ERROR_SY0127 + "- Unable to fetch clinic", ex.getMessage());
    }
    @Test
    void testGetSpecimenVisualAttributeUrgent() {
        String result = postQueryService.getSpecimenVisualAttribute("U");
        assertEquals("URGENT_VA", result);
    }

    @Test
    void testGetSpecimenVisualAttributeStat() {
        String result = postQueryService.getSpecimenVisualAttribute("S");
        assertEquals("STAT_VA", result);
    }

    @Test
    void testGetSpecimenVisualAttributeRoutine() {
        String result = postQueryService.getSpecimenVisualAttribute("R");
        assertEquals("ROUTINE_VA", result);
    }

    @Test
    void testGetSpecimenVisualAttributeNullOrOther() {
        assertNull(postQueryService.getSpecimenVisualAttribute("X"));
        assertNull(postQueryService.getSpecimenVisualAttribute(null));
    }

    @Test
    void testSetSpecimenAttributeUrgent() {
        String specimenNo = "SPC001";
        String urgentIndicator = "U";

        Map<String, String> result = postQueryService.setSpecimenAttribute(specimenNo, urgentIndicator);

        assertEquals(specimenNo, result.get("specimenNo"));
        assertEquals("URGENT_VA", result.get("visualAttribute"));
    }

    @Test
    void testSetSpecimenAttributeStat() {
        String specimenNo = "SPC002";
        String urgentIndicator = "S";

        Map<String, String> result = postQueryService.setSpecimenAttribute(specimenNo, urgentIndicator);

        assertEquals(specimenNo, result.get("specimenNo"));
        assertEquals("STAT_VA", result.get("visualAttribute"));
    }

    @Test
    void testSetSpecimenAttributeRoutine() {
        String specimenNo = "SPC003";
        String urgentIndicator = "R";

        Map<String, String> result = postQueryService.setSpecimenAttribute(specimenNo, urgentIndicator);

        assertEquals(specimenNo, result.get("specimenNo"));
        assertEquals("ROUTINE_VA", result.get("visualAttribute"));
    }

    @Test
    void testSetSpecimenAttributeUnknownIndicator() {
        String specimenNo = "SPC004";
        String urgentIndicator = "X";

        Map<String, String> result = postQueryService.setSpecimenAttribute(specimenNo, urgentIndicator);

        assertEquals(specimenNo, result.get("specimenNo"));
        assertNull(result.get("visualAttribute"));
    }

    @Test
    void testSetSpecimenAttributeNullIndicator() {
        String specimenNo = "SPC005";
        String urgentIndicator = null;

        Map<String, String> result = postQueryService.setSpecimenAttribute(specimenNo, urgentIndicator);

        assertEquals(specimenNo, result.get("specimenNo"));
        assertNull(result.get("visualAttribute"));
    }

    @Test
    void testGetSiteDescription_validPerformSiteCode_success() throws Exception {
        String ndLocAccessType = "RW";
        String locationAccessUrl = "http://order-service/api/order/getNdLocation/F001/BIO/USR01";
        String siteDescriptionUrl = "http://facility-service/api/facility/F001/EN/BIO/SITE123/RW/USR01";

        Map<String, Object> expectedResponseMap = new HashMap<>();
        expectedResponseMap.put("performSiteDescription", "Lab Floor A");
        expectedResponseMap.put("vStat", "OK");

        when(apiEndpoints.getOrder()).thenReturn("http://order-service");
        when(apiEndpoints.getFacility()).thenReturn("http://facility-service");

        HttpResponse<String> mockLocationResponse = mock(HttpResponse.class);
        when(mockLocationResponse.body()).thenReturn(ndLocAccessType);
        when(apiService.makeApiCallForGet(locationAccessUrl)).thenReturn(mockLocationResponse);

        HttpResponse<String> mockSiteDescResponse = mock(HttpResponse.class);
        when(mockSiteDescResponse.body()).thenReturn("{\"performSiteDescription\":\"Lab Floor A\",\"vStat\":\"OK\"}");
        when(apiService.makeApiCallForGet(siteDescriptionUrl)).thenReturn(mockSiteDescResponse);

        when(objectMapper.readValue("{\"performSiteDescription\":\"Lab Floor A\",\"vStat\":\"OK\"}", Map.class))
                .thenReturn(expectedResponseMap);

        Map<String, Object> result = postQueryService.getSiteDescription(facilityId, languageId, sectionCode, performSiteCode, userId);

        assertEquals("Lab Floor A", result.get("performSiteDescription"));
        assertEquals("OK", result.get("vStat"));
    }

    @Test
    void testGetSiteDescription_performSiteCodeAsStringNull_returnsNulls() throws Exception {
        Map<String, Object> result = postQueryService.getSiteDescription(facilityId, languageId, sectionCode, "null", userId);

        assertNull(result.get("performSiteDescription"));
        assertNull(result.get("vStat"));
    }

    @Test
    void testGetSiteDescription_blankPerformSiteCode_returnsNulls() throws Exception {
        Map<String, Object> result = postQueryService.getSiteDescription(facilityId, languageId, sectionCode, "   ", userId);

        assertNull(result.get("performSiteDescription"));
        assertNull(result.get("vStat"));
    }

    @SuppressWarnings("unchecked")
    private HttpResponse<String> mockHttpResponse(String jsonResponse) {
        HttpResponse<String> response = mock(HttpResponse.class);
        when(response.body()).thenReturn(jsonResponse);
        return response;
    }

    @Test
    void testCalculateAndDisplayAge_nullDateOfBirth_returnsInvalid() {
        String result = postQueryService.calculateAndDisplayAge(null);
        assertEquals("Invalid Date of Birth", result);
    }

    @Test
    void testCalculateAndDisplayAge_futureDateOfBirth_returnsInvalid() {
        Date futureDate = Date.from(LocalDate.now().plusDays(1)
                .atStartOfDay(ZoneId.systemDefault()).toInstant());

        String result = postQueryService.calculateAndDisplayAge(futureDate);
        assertEquals("Invalid Date of Birth", result);
    }

    @Test
    void testCalculateAndDisplayAge_todayDateOfBirth_returnsZero() {
        Date today = Date.from(LocalDate.now()
                .atStartOfDay(ZoneId.systemDefault()).toInstant());

        String result = postQueryService.calculateAndDisplayAge(today);
        assertEquals("0Y 0M 0D", result);
    }

    @Test
    void testCalculateAndDisplayAge_onlyDaysOld_returnsDaysOnly() {
        LocalDate tenDaysAgo = LocalDate.now().minusDays(10);
        Date dob = Date.from(tenDaysAgo.atStartOfDay(ZoneId.systemDefault()).toInstant());

        String result = postQueryService.calculateAndDisplayAge(dob);
        assertEquals("0Y 0M 10D", result);
    }

    @Test
    void testCalculateAndDisplayAge_onlyMonthsOld_returnsMonthsDays() {
        LocalDate threeMonthsAgo = LocalDate.now().minusMonths(3).minusDays(5);
        Date dob = Date.from(threeMonthsAgo.atStartOfDay(ZoneId.systemDefault()).toInstant());

        String result = postQueryService.calculateAndDisplayAge(dob);
        Period period = Period.between(threeMonthsAgo, LocalDate.now());
        String expected = period.getYears() + "Y " + period.getMonths() + "M " + period.getDays() + "D";

        assertEquals(expected, result);
    }

    @Test
    void testCalculateAndDisplayAge_yearsMonthsDays_returnsFullAge() {
        LocalDate dobDate = LocalDate.now().minusYears(2).minusMonths(4).minusDays(6);
        Date dob = Date.from(dobDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

        String result = postQueryService.calculateAndDisplayAge(dob);
        Period period = Period.between(dobDate, LocalDate.now());
        String expected = period.getYears() + "Y " + period.getMonths() + "M " + period.getDays() + "D";

        assertEquals(expected, result);
    }

    @Test
    void testProcessPostQuery_whenSpecimenDtoIsNull_thenThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> {
            postQueryService.processPostQuery(null);
        });
    }


    @Test
    void testProcessPostQuery_whenLanguageIdIsNull_thenThrowsBusinessException() {
        SpecimenDto dto = new SpecimenDto();
        dto.setSpecimenNo("123");

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            postQueryService.processPostQuery(dto);
        });
        assertEquals("400", ex.getErrorCode());
        assertTrue(ex.getMessage().contains("Language ID is required"));
    }

    @Test
    void testProcessPostQuery_whenSpecimenNoInvalid_thenThrowsBusinessException() {
        SpecimenDto dto = new SpecimenDto();
        dto.setLanguageId("EN");
        dto.setSpecimenNo("ABC"); // invalid
        BusinessException ex = assertThrows(BusinessException.class, () -> {
            postQueryService.processPostQuery(dto);
        });
        assertEquals("404", ex.getErrorCode());
        assertTrue(ex.getMessage().contains("Invalid specimen number format"));
    }

    @Test
    void testGetAssignToFlagInfo_whenAssignToValueIsNull_returnsDefaultN() throws Exception {
        // Arrange
        when(smFunctionControlRepository.getAssignToValue()).thenReturn(null);

        // Use reflection to invoke private method
        Method method = PostQueryServiceImpl.class.getDeclaredMethod("getAssignToFlagInfo");
        method.setAccessible(true);

        // Act
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) method.invoke(postQueryService);

        // Assert
        assertEquals("N", result.get("assignToFlag"));
    }

    @Test
    void testGetAssignToFlagInfo_whenAssignToValueExists_returnsActualValue() throws Exception {
        // Arrange
        when(smFunctionControlRepository.getAssignToValue()).thenReturn("Y");

        // Use reflection to invoke private method
        Method method = PostQueryServiceImpl.class.getDeclaredMethod("getAssignToFlagInfo");
        method.setAccessible(true);

        // Act
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) method.invoke(postQueryService);

        // Assert
        assertEquals("Y", result.get("assignToFlag"));
    }

    @Test
    void testGetSpecimenAttributesInfo_whenSpecimenDtoIsNull_returnsEmptyMap() throws Exception {
        // Access private method
        Method method = PostQueryServiceImpl.class.getDeclaredMethod("getSpecimenAttributesInfo", SpecimenDto.class);
        method.setAccessible(true);

        Map<String, Object> result = (Map<String, Object>) method.invoke(postQueryService, (Object) null);

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetSpecimenAttributesInfo_whenSpecimenNoIsNull_returnsEmptyMap() throws Exception {
        SpecimenDto dto = new SpecimenDto();
        dto.setSpecimenNo(null); // important

        Method method = PostQueryServiceImpl.class.getDeclaredMethod("getSpecimenAttributesInfo", SpecimenDto.class);
        method.setAccessible(true);

        Map<String, Object> result = (Map<String, Object>) method.invoke(postQueryService, dto);

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetSpecimenAttributesInfo_whenSpecimenNoExists_returnsAttributes() throws Exception {
        SpecimenDto dto = new SpecimenDto();
        dto.setSpecimenNo("123");
        dto.setUrgentIndicator("Y");

        // Spy to stub setSpecimenAttribute
        PostQueryServiceImpl spy = Mockito.spy(postQueryService);

        Map<String, String> mockAttr = Map.of("attr1", "value1");
        Mockito.doReturn(mockAttr).when(spy).setSpecimenAttribute("123", "Y");

        Method method = PostQueryServiceImpl.class.getDeclaredMethod("getSpecimenAttributesInfo", SpecimenDto.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) method.invoke(spy, dto);

        assertEquals(mockAttr, result.get("specimenAttributes"));
    }

    @Test
    void testGetPerformSiteInfo_whenAllFieldsPresent_returnsPerformSiteInfo() throws Exception {
        SpecimenDto dto = new SpecimenDto();
        dto.setPerformSiteCode("PSC001");
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUserId("USR001");

        Map<String, Object> expected = Map.of("siteDesc", "Test Lab");

        // Spy the service
        PostQueryServiceImpl spyService = Mockito.spy(postQueryService);
        doReturn(expected).when(spyService).getSiteDescription("FAC001", "EN", "SEC001", "PSC001", "USR001");

        Map<String, Object> result = invokePrivate(
                spyService,
                "getPerformSiteInfo",
                new Class[]{SpecimenDto.class, String.class},
                dto, "EN"
        );

        assertEquals("Test Lab", result.get("siteDesc"));
    }


    @Test
    void testGetPerformSiteInfo_whenRequiredFieldsMissing_returnsEmptyMap() throws Exception {
        SpecimenDto dto = new SpecimenDto(); // no fields set

        Map<String, Object> result = invokePrivate(
                postQueryService,
                "getPerformSiteInfo",
                new Class[]{SpecimenDto.class, String.class},
                dto, "EN"
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetPerformSiteInfo_whenLanguageIdNull_returnsEmptyMap() throws Exception {
        SpecimenDto dto = new SpecimenDto();
        dto.setPerformSiteCode("PSC001");
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUserId("USR001");

        Map<String, Object> result = invokePrivate(
                postQueryService,
                "getPerformSiteInfo",
                new Class[]{SpecimenDto.class, String.class},
                dto, null
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetPerformSiteInfo_whenSomeFieldsMissing_returnsEmptyMap() throws Exception {
        SpecimenDto dto = new SpecimenDto();
        dto.setFacilityId("FAC001");
        dto.setUserId("USR001");
        // Missing performSiteCode and sectionCode

        Map<String, Object> result = invokePrivate(
                postQueryService,
                "getPerformSiteInfo",
                new Class[]{SpecimenDto.class, String.class},
                dto, "EN"
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetPerformSiteInfo_whenGetSiteDescriptionReturnsNull_returnsNull() throws Exception {
        SpecimenDto dto = new SpecimenDto();
        dto.setPerformSiteCode("PSC001");
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUserId("USR001");

        PostQueryServiceImpl spyService = Mockito.spy(postQueryService);
        doReturn(null).when(spyService).getSiteDescription(any(), any(), any(), any(), any());

        Map<String, Object> result = invokePrivate(
                spyService,
                "getPerformSiteInfo",
                new Class[]{SpecimenDto.class, String.class},
                dto, "EN"
        );

        assertNull(result);
    }

    @Test
    void testGetOrderTotalDays_validDate_returnsDays() throws Exception {
        String orderId = "ORD100";
        String orderTypeCode = "L";
        String orderDate = "16-06-2025";
        String totalDays = "167";

        PostQueryServiceImpl spyService = Mockito.spy(postQueryService);
        Mockito.when(orderHistoryRepository.getOrderDate(orderId, orderTypeCode)).thenReturn(orderDate);
        Mockito.when(orderHistoryRepository.getTotalDays(orderDate)).thenReturn(totalDays);

        String result = invokePrivate(
                spyService,
                "getOrderTotalDays",
                new Class[]{String.class, String.class},
                orderId, orderTypeCode
        );

        assertEquals("167", result);
    }

    @Test
    void testGetOrderTotalDays_nullDate_returnsFromNullInput() throws Exception {
        String orderId = "ORD101";
        String orderTypeCode = "L";

        PostQueryServiceImpl spyService = Mockito.spy(postQueryService);
        Mockito.when(orderHistoryRepository.getOrderDate(orderId, orderTypeCode)).thenReturn(null);
        Mockito.when(orderHistoryRepository.getTotalDays(null)).thenReturn("0");

        String result = invokePrivate(
                spyService,
                "getOrderTotalDays",
                new Class[]{String.class, String.class},
                orderId, orderTypeCode
        );

        assertEquals("0", result);
    }

    @Test
    void testGetOrderTotalDays_getOrderDateThrowsException() {
        String orderId = "ORD102";
        String orderTypeCode = "L";
        PostQueryServiceImpl spyService = Mockito.spy(postQueryService);
        Mockito.when(orderHistoryRepository.getOrderDate(orderId, orderTypeCode))
                .thenThrow(new DataAccessException("DB error") {});

        Exception exception = assertThrows(InvocationTargetException.class, () -> {
            invokePrivate(
                    spyService,
                    "getOrderTotalDays",
                    new Class[]{String.class, String.class},
                    orderId, orderTypeCode
            );
        });

        assertTrue(exception.getCause() instanceof DataAccessException);
    }

    @Test
    void testGetOrderTotalDays_getTotalDaysThrowsException() {
        String orderId = "ORD103";
        String orderTypeCode = "L";
        String orderDate = "16-06-2025";

        PostQueryServiceImpl spyService = Mockito.spy(postQueryService);
        Mockito.when(orderHistoryRepository.getOrderDate(orderId, orderTypeCode)).thenReturn(orderDate);
        Mockito.when(orderHistoryRepository.getTotalDays(orderDate))
                .thenThrow(new DataAccessException("Total Days Error") {});

        Exception exception = assertThrows(InvocationTargetException.class, () -> {
            invokePrivate(
                    spyService,
                    "getOrderTotalDays",
                    new Class[]{String.class, String.class},
                    orderId, orderTypeCode
            );
        });

        assertTrue(exception.getCause() instanceof DataAccessException);
    }

    @Test
    void testGetOrderInfo_validInput_returnsFullInfo() throws Exception {
        String orderId = "ORD001";
        String orderType = "L";
        String orderDate = "16/06/2025";

        PostQueryServiceImpl spyService = Mockito.spy(postQueryService);

        // Mock orderHistoryRepository methods used inside getOrderInfo AND getOrderTotalDays
        Mockito.when(orderHistoryRepository.getOrderDate(orderId, orderType)).thenReturn(orderDate);
        Mockito.when(orderHistoryRepository.getTotalDays(orderDate)).thenReturn("168");

        // Now call the private method using reflection
        Map<String, Object> result = invokePrivate(
                spyService, "getOrderInfo", new Class[]{String.class, String.class}, orderId, orderType
        );

        assertEquals(orderDate, result.get("orderDate"));
        assertEquals("168", result.get("dayInYear"));
        assertTrue(result.get("parsedOrderDate") instanceof Date);
    }



    @Test
    void testGetOrderInfo_dateParseFails_returnsPartialInfo() throws Exception {
        String orderId = "ORD002";
        String orderType = "L";
        String badDate = "invalid-date";

        Mockito.when(orderHistoryRepository.getOrderDate(orderId, orderType)).thenReturn(badDate);
        PostQueryServiceImpl spyService = Mockito.spy(postQueryService);
        Map<String, Object> result = invokePrivate(
                spyService, "getOrderInfo", new Class[]{String.class, String.class}, orderId, orderType
        );

        assertEquals(badDate, result.get("orderDate"));
        assertNull(result.get("parsedOrderDate"));
        assertNull(result.get("dayInYear"));
    }

    @Test
    void testGetOrderInfo_orderTimeDateIsNull_returnsEmptyMap() throws Exception {
        String orderId = "ORD003";
        String orderType = "L";

        Mockito.when(orderHistoryRepository.getOrderDate(orderId, orderType)).thenReturn(null);
        PostQueryServiceImpl spyService = Mockito.spy(postQueryService);
        Map<String, Object> result = invokePrivate(
                spyService, "getOrderInfo", new Class[]{String.class, String.class}, orderId, orderType
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetOrderInfo_nullOrderId_returnsEmptyMap() throws Exception {
        PostQueryServiceImpl spyService = Mockito.spy(postQueryService);
        Map<String, Object> result = invokePrivate(
                spyService, "getOrderInfo", new Class[]{String.class, String.class}, null, "L"
        );
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetOrderInfo_nullOrderTypeCode_returnsEmptyMap() throws Exception {
        PostQueryServiceImpl spyService = Mockito.spy(postQueryService);
        Map<String, Object> result = invokePrivate(
                spyService, "getOrderInfo", new Class[]{String.class, String.class}, "ORD004", null
        );
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetOrderInfo_getOrderTotalDaysThrowsException_handlesGracefully() throws Exception {
        String orderId = "ORD005";
        String orderType = "L";
        String orderDate = "16/06/2025";

        PostQueryServiceImpl spyService = Mockito.spy(postQueryService);

        // Mock the dependencies that private method relies on
        Mockito.when(orderHistoryRepository.getOrderDate(orderId, orderType)).thenReturn(orderDate);
        Mockito.when(orderHistoryRepository.getTotalDays(orderDate))
                .thenThrow(new DataAccessException("Simulated DB failure") {});

        Map<String, Object> result = invokePrivate(
                spyService, "getOrderInfo", new Class[]{String.class, String.class}, orderId, orderType
        );

        // The method should return what it can, even if getOrderTotalDays fails
        assertEquals(orderDate, result.get("orderDate"));
        assertNull(result.get("dayInYear")); // Since exception occurred, this won't be set
        assertNotNull(result.get("parsedOrderDate")); // Should still be parsed
    }

    @Test
    void testGetErrorMessageByErrorCode_success() throws Exception {
        String errorCode = "E001";
        String languageId = "EN";
        String expectedMessage = "Invalid specimen ID";

        PostQueryServiceImpl spyService = Mockito.spy(postQueryService);

        // Mock repository call
        Mockito.when(smMessageViewRepository.getErrorMessage(errorCode, languageId)).thenReturn(expectedMessage);

        // Invoke private method using reflection
        Method method = PostQueryServiceImpl.class.getDeclaredMethod("getErrorMessageByErrorCode", String.class, String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(spyService, errorCode, languageId);

        assertEquals(expectedMessage, result);
    }

    @Test
    void testGetErrorMessageByErrorCode_exceptionFallback() throws Exception {
        String errorCode = "E002";
        String languageId = "EN";

        PostQueryServiceImpl spyService = Mockito.spy(postQueryService);

        // Simulate exception from repository
        Mockito.when(smMessageViewRepository.getErrorMessage(errorCode, languageId))
                .thenThrow(new RuntimeException("DB down"));

        // Invoke private method using reflection
        Method method = PostQueryServiceImpl.class.getDeclaredMethod("getErrorMessageByErrorCode", String.class, String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(spyService, errorCode, languageId);

        assertEquals("An unexpected error occurred while processing the request.", result);
    }

    @Test
    void testAssignToNull_defaultsToN_andAddsCodeAndYear() throws Exception {
        SpecimenDto dto = new SpecimenDto();
        dto.setCategoryCode("C001");
        dto.setCategoryYear("2025");

        Map<String, Object> result = invokePrivate(
                postQueryService, "getCategoryInfo",
                new Class[]{SpecimenDto.class, String.class}, dto, null
        );

        assertEquals("C001", result.get("categoryCode"));
        assertEquals("2025", result.get("categoryYear"));
    }

    @Test
    void testAssignToY_withCategoryNumber_addsCodeAndYear() throws Exception {
        SpecimenDto dto = new SpecimenDto();
        dto.setCategoryNumber("123"); // presence triggers logic
        dto.setCategoryCode("C002");
        dto.setCategoryYear("2026");

        Map<String, Object> result = invokePrivate(
                postQueryService, "getCategoryInfo",
                new Class[]{SpecimenDto.class, String.class}, dto, "Y"
        );

        assertEquals("C002", result.get("categoryCode"));
        assertEquals("2026", result.get("categoryYear"));
    }

    @Test
    void testAssignToY_categoryNumberNull_returnsEmpty() throws Exception {
        SpecimenDto dto = new SpecimenDto(); // no categoryNumber
        dto.setCategoryCode("C003");
        dto.setCategoryYear("2027");

        Map<String, Object> result = invokePrivate(
                postQueryService, "getCategoryInfo",
                new Class[]{SpecimenDto.class, String.class}, dto, "Y"
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void testAssignToN_onlyCodePresent() throws Exception {
        SpecimenDto dto = new SpecimenDto();
        dto.setCategoryCode("C004");

        Map<String, Object> result = invokePrivate(
                postQueryService, "getCategoryInfo",
                new Class[]{SpecimenDto.class, String.class}, dto, "N"
        );

        assertEquals("C004", result.get("categoryCode"));
        assertFalse(result.containsKey("categoryYear"));
    }

    @Test
    void testAssignToN_neitherCodeNorYear_present() throws Exception {
        SpecimenDto dto = new SpecimenDto(); // no fields set

        Map<String, Object> result = invokePrivate(
                postQueryService, "getCategoryInfo",
                new Class[]{SpecimenDto.class, String.class}, dto, "N"
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void testInvalidEpisodeType_skipsFetching_returnsEmptyMap() throws Exception {
        SpecimenDto dto = new SpecimenDto();
        dto.setSourceCode("SRC6");
        dto.setFacilityId("FAC4");
        String languageId = "EN";

        Map<String, Object> result = invokePrivate(postQueryService, "getSourceDescriptionInfo",
                new Class[]{SpecimenDto.class, String.class, String.class}, dto, "X", languageId);

        assertTrue(result.isEmpty());
    }

    @Test
    void testEpisodeTypeNull_returnsEmpty() throws Exception {
        SpecimenDto dto = new SpecimenDto();
        dto.setSourceCode("SRC7");
        dto.setFacilityId("FAC5");
        String languageId = "EN";

        Map<String, Object> result = invokePrivate(postQueryService, "getSourceDescriptionInfo",
                new Class[]{SpecimenDto.class, String.class, String.class}, dto, null, languageId);

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetCancelledStatusInfo_notCancelled_returnsStatusN() throws Exception {
        SpecimenDto dto = new SpecimenDto();
        dto.setPatientId("P001");
        dto.setFacilityId("FAC1");

        TestCodeDto testCodeDto = new TestCodeDto();
        testCodeDto.setTestCode("T001");
        dto.setTestCode(List.of(testCodeDto));

        Long specimenNo = 1001L;
        String languageId = "EN";

        Mockito.when(rlRequestDetailRepository.findCancelledYn("P001", specimenNo, "FAC1", "T001"))
                .thenReturn(Optional.of("N"));

        Map<String, Object> result = invokePrivate(postQueryService, "getCancelledStatusInfo",
                new Class[]{SpecimenDto.class, Long.class, String.class}, dto, specimenNo, languageId);

        assertEquals("N", result.get("cancelledYn"));
    }

    @Test
    void testGetCancelledStatusInfo_cancelled_throwsBusinessException() throws Exception {
        // Arrange
        SpecimenDto dto = new SpecimenDto();
        dto.setPatientId("P001");
        dto.setFacilityId("FAC1");

        TestCodeDto testCodeDto = new TestCodeDto();
        testCodeDto.setTestCode("T001");
        dto.setTestCode(List.of(testCodeDto));

        Long specimenNo = 1002L;
        String languageId = "EN";

        PostQueryServiceImpl spyService = Mockito.spy(postQueryService);

        Mockito.when(rlRequestDetailRepository.findCancelledYn("P001", specimenNo, "FAC1", "T001"))
                .thenReturn(Optional.of("Y"));

        // Use reflection to make private method accessible and mock response
        Method getErrorMsgMethod = PostQueryServiceImpl.class.getDeclaredMethod(
                "getErrorMessageByErrorCode", String.class, String.class);
        getErrorMsgMethod.setAccessible(true);

        try {
            invokePrivate(spyService, "getCancelledStatusInfo",
                    new Class[]{SpecimenDto.class, Long.class, String.class},
                    dto, specimenNo, languageId);
            fail("Expected BusinessException to be thrown");
        } catch (InvocationTargetException ex) {
            // unwrap and assert actual exception
            Throwable targetException = ex.getTargetException();
            assertTrue(targetException instanceof BusinessException);
            assertTrue(targetException.getMessage().contains(ErrorCodes.ERROR_RL3255));
        }
    }


    @Test
    void testGetCancelledStatusInfo_noCancelledStatus_defaultsToN() throws Exception {
        SpecimenDto dto = new SpecimenDto();
        dto.setPatientId("P001");
        dto.setFacilityId("FAC1");

        TestCodeDto testCodeDto = new TestCodeDto();
        testCodeDto.setTestCode("T001");
        dto.setTestCode(List.of(testCodeDto));

        Long specimenNo = 1003L;
        String languageId = "EN";

        Mockito.when(rlRequestDetailRepository.findCancelledYn("P001", specimenNo, "FAC1", "T001"))
                .thenReturn(Optional.empty());

        Map<String, Object> result = invokePrivate(postQueryService, "getCancelledStatusInfo",
                new Class[]{SpecimenDto.class, Long.class, String.class}, dto, specimenNo, languageId);

        assertEquals("N", result.get("cancelledYn"));
    }

    @Test
    void testGetCancelledStatusInfo_missingRequiredFields_returnsEmptyMap() throws Exception {
        SpecimenDto dto = new SpecimenDto(); // All nulls
        Long specimenNo = null;
        String languageId = "EN";

        Map<String, Object> result = invokePrivate(postQueryService, "getCancelledStatusInfo",
                new Class[]{SpecimenDto.class, Long.class, String.class}, dto, specimenNo, languageId);

        assertTrue(result.isEmpty());
    }

    @Test
    void testPreQuery_SpecimenMatches_Success() {
        SpecimenDto dto = createDto("U1", "FAC1", "SEC1", "SPEC123", "PS1");

        Mockito.when(rlRequestHeaderRepository.getLocationAccessType("FAC1", "SEC1", "U1"))
                .thenReturn("SA");
        Mockito.when(rlSpecimensForVerifyRepository.getSpecimenNoByFacIdAndSecCode("FAC1", "SEC1"))
                .thenReturn("SPEC123");

        Map<String, Object> result = postQueryService.preQuery(dto);

        assertEquals("SA", result.get("locAccessType"));
        assertEquals("success", result.get("specimenMatchStatus"));
        assertEquals("SPEC123", result.get("specimensFoundFromQuery"));
        assertEquals("success", result.get("status"));
        assertEquals("Pre-query validation completed", result.get("message"));
    }

    @Test
    void testPreQuery_SpecimenMismatch_Failure() {
        SpecimenDto dto = createDto("U1", "FAC1", "SEC1", "SPEC123", "PS1");

        Mockito.when(rlRequestHeaderRepository.getLocationAccessType("FAC1", "SEC1", "U1"))
                .thenReturn("SS");
        Mockito.when(rlSpecimensForVerifyRepository.getSpecimenNoByFacIdAndSecCode("FAC1", "SEC1"))
                .thenReturn("SPEC999");

        Map<String, Object> result = postQueryService.preQuery(dto);

        assertEquals("failure", result.get("specimenMatchStatus"));
        assertEquals("Specimen number does not match", result.get("message"));
    }

    @Test
    void testPreQuery_NoSpecimenFound() {
        SpecimenDto dto = createDto("U1", "FAC1", "SEC1", "SPEC123", "PS1");

        Mockito.when(rlRequestHeaderRepository.getLocationAccessType("FAC1", "SEC1", "U1"))
                .thenReturn("SS");
        Mockito.when(rlSpecimensForVerifyRepository.getSpecimenNoByFacIdAndSecCode("FAC1", "SEC1"))
                .thenReturn(null);

        Map<String, Object> result = postQueryService.preQuery(dto);

        assertEquals("SS", result.get("locAccessType"));
        assertEquals("success", result.get("status")); // Still success
        assertEquals("Pre-query validation completed", result.get("message"));
        assertFalse(result.containsKey("specimenMatchStatus")); // Not set
    }

    @Test
    void testPreQuery_UserHasNoAccess() {
        SpecimenDto dto = createDto("U1", "FAC1", "SEC1", "SPEC123", "PS1");

        Mockito.when(rlRequestHeaderRepository.getLocationAccessType("FAC1", "SEC1", "U1"))
                .thenReturn("NA");

        Map<String, Object> result = postQueryService.preQuery(dto);

        assertEquals("NA", result.get("locAccessType"));
        assertFalse(result.containsKey("specimenMatchStatus"));
        assertEquals("success", result.get("status"));
    }

    @Test
    void testPreQuery_PerformSiteCodeIsNull_SkipSpecimenLogic() {
        SpecimenDto dto = createDto("U1", "FAC1", "SEC1", "SPEC123", null);

        Mockito.when(rlRequestHeaderRepository.getLocationAccessType("FAC1", "SEC1", "U1"))
                .thenReturn("SA");

        Map<String, Object> result = postQueryService.preQuery(dto);

        assertEquals("SA", result.get("locAccessType"));
        assertFalse(result.containsKey("specimensFoundFromQuery"));
    }

    @Test
    void testPreQuery_LocAccessTypeIsNull_SkipAll() {
        SpecimenDto dto = createDto("U1", "FAC1", "SEC1", "SPEC123", "PS1");

        Mockito.when(rlRequestHeaderRepository.getLocationAccessType("FAC1", "SEC1", "U1"))
                .thenReturn(null);

        Map<String, Object> result = postQueryService.preQuery(dto);

        assertNull(result.get("specimensFoundFromQuery"));
        assertEquals("success", result.get("status"));
        assertEquals("Pre-query validation completed", result.get("message"));
    }

    @Test
    void testWhenSpecimenButtonPressed_NullDto_ReturnsError() throws Exception {
        Map<String, Object> result = postQueryService.whenSpecimenButtonPressed(null);

        assertEquals("error", result.get("status"));
        assertEquals("Specimen data is missing", result.get("message"));
    }

    @Test
    void testWhenSpecimenButtonPressed_PreAndPostSuccess() throws Exception {
        SpecimenDto dto = new SpecimenDto();

        Map<String, Object> preQueryResult = Map.of("status", "success");
        Map<String, Object> postQueryResult = Map.of("status", "success");

        PostQueryServiceImpl spy = Mockito.spy(postQueryService);
        Mockito.doReturn(preQueryResult).when(spy).preQuery(dto);
        Mockito.doReturn(postQueryResult).when(spy).processPostQuery(dto);

        Map<String, Object> result = spy.whenSpecimenButtonPressed(dto);

        assertEquals("success", result.get("status"));
        assertEquals(preQueryResult, result.get("preQuery"));
        assertEquals(postQueryResult, result.get("postQuery"));
    }

    @Test
    void testWhenSpecimenButtonPressed_PreFailPostSuccess() throws Exception {
        SpecimenDto dto = new SpecimenDto();

        Map<String, Object> preQueryResult = Map.of("status", "failure");
        Map<String, Object> postQueryResult = Map.of("status", "success");

        PostQueryServiceImpl spy = Mockito.spy(postQueryService);
        Mockito.doReturn(preQueryResult).when(spy).preQuery(dto);
        Mockito.doReturn(postQueryResult).when(spy).processPostQuery(dto);

        Map<String, Object> result = spy.whenSpecimenButtonPressed(dto);

        assertEquals("success", result.get("status"));
    }

    @Test
    void testWhenSpecimenButtonPressed_PreSuccessPostFail() throws Exception {
        SpecimenDto dto = new SpecimenDto();

        Map<String, Object> preQueryResult = Map.of("status", "success");
        Map<String, Object> postQueryResult = Map.of("status", "failure");

        PostQueryServiceImpl spy = Mockito.spy(postQueryService);
        Mockito.doReturn(preQueryResult).when(spy).preQuery(dto);
        Mockito.doReturn(postQueryResult).when(spy).processPostQuery(dto);

        Map<String, Object> result = spy.whenSpecimenButtonPressed(dto);

        assertEquals("success", result.get("status"));
    }

    @Test
    void testWhenSpecimenButtonPressed_BothFail() throws Exception {
        SpecimenDto dto = new SpecimenDto();

        Map<String, Object> preQueryResult = Map.of("status", "failure");
        Map<String, Object> postQueryResult = Map.of("status", "failure");

        PostQueryServiceImpl spy = Mockito.spy(postQueryService);
        Mockito.doReturn(preQueryResult).when(spy).preQuery(dto);
        Mockito.doReturn(postQueryResult).when(spy).processPostQuery(dto);

        Map<String, Object> result = spy.whenSpecimenButtonPressed(dto);

        assertEquals("failure", result.get("status"));
    }

    @Test
    void testProcessPostQuery_NullSpecimenNo_Success() throws Exception {
        SpecimenDto dto = buildValidDto();
        dto.setSpecimenNo(null); // simulate null


        Map<String, Object> result = postQueryService.processPostQuery(dto);

        assertNotNull(result);
        assertTrue(result.containsKey("assignToFlag"));
    }

    @Test
    void testProcessPostQuery_ValidFlow_Success() throws Exception {
        SpecimenDto dto = buildValidDto();


        Map<String, Object> result = postQueryService.processPostQuery(dto);

        assertEquals("N", result.get("assignToFlag"));
        assertEquals(null, result.get("category"));
    }

    @Test
    void testCancelledStatus_TestCodeListEmpty() throws Exception {
        SpecimenDto dto = new SpecimenDto();
        dto.setPatientId("P123");
        dto.setFacilityId("F001");
        dto.setTestCode(new ArrayList<>()); // this triggers the filter -> false branch

        Long specimenNo = 100L;

        when(rlRequestDetailRepository.findCancelledYn("P123", 100L, "F001", null))
                .thenReturn(Optional.of("N"));

        Map<String, Object> result = invokePrivate(postQueryService, "getCancelledStatusInfo",
                new Class[]{SpecimenDto.class, Long.class, String.class}, dto, specimenNo, languageId);

        assertEquals("N", result.get("cancelledYn")); // default or retrieved value
    }

    private SpecimenDto buildValidDto() {
        SpecimenDto dto = new SpecimenDto();
        dto.setLanguageId("EN");
        dto.setSpecimenNo("1001");
        dto.setOrderId("OID123");
        dto.setOrderTypeCode("OT123");
        return dto;
    }

    @Test
    void testWhenPerformSiteInfoIsNull_returnsEmptyMap() throws Exception {
        SpecimenDto dto = new SpecimenDto();


        Map<String, Object> result = postQueryService.getValidatedPerformSiteInfo(dto, "EN");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testWhenVStatIsNull_returnsMap() throws Exception {
        // Setup test data
        SpecimenDto dto = new SpecimenDto();
        dto.setPerformSiteCode("P1");
        dto.setFacilityId("FAC1");
        dto.setSectionCode("SEC1");
        dto.setUserId("USR1");
        String languageId = "EN";

        // Mock API endpoints
        when(apiEndpoints.getOrder()).thenReturn("http://order-api/");
        when(apiEndpoints.getFacility()).thenReturn("http://facility-api/");

        String expectedLocationUrl = "http://order-api/api/order/getNdLocation/FAC1/SEC1/USR1";
        HttpResponse<String> locationResponse = mock(HttpResponse.class);

        String expectedSiteDescUrl = "http://facility-api/api/facility/FAC1/EN/SEC1/P1/ND_LOC_ACCESS_TYPE/USR1";
        HttpResponse<String> siteDescResponse = mock(HttpResponse.class);

        HttpResponse<String> emptyResponse = mock(HttpResponse.class);
        when(emptyResponse.body()).thenReturn("");
        doReturn(emptyResponse)
                .when(apiService).makeApiCallForGet(anyString());

        // Mock objectMapper
        Map<String, Object> mockSiteDesc = new HashMap<>();
        mockSiteDesc.put("vStat", null);
        mockSiteDesc.put("performSiteDescription", "Site Desc");
        when(objectMapper.readValue(anyString(), eq(Map.class)))
                .thenReturn(mockSiteDesc);

        // Execute
        Map<String, Object> result = postQueryService.getValidatedPerformSiteInfo(dto, languageId);

        // Verify
        assertNotNull(result);
        assertEquals("Site Desc", result.get("performSiteDescription"));
        assertNull(result.get("vStat"));
    }

    private SpecimenDto createSpecimenDto() {
        SpecimenDto dto = new SpecimenDto();
        dto.setPerformSiteCode("P1");
        dto.setFacilityId("FAC1");
        dto.setSectionCode("SEC1");
        dto.setUserId("USR1");
        return dto;
    }

    @Test
    void testWhenVStatIsY_returnsMap() throws Exception {
        SpecimenDto dto = createSpecimenDto();
        String languageId = "EN";

        when(apiEndpoints.getOrder()).thenReturn("http://order-api/");
        when(apiEndpoints.getFacility()).thenReturn("http://facility-api/");

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn("");

        doReturn(mockResponse).when(apiService).makeApiCallForGet(anyString());

        Map<String, Object> siteDesc = new HashMap<>();
        siteDesc.put("vStat", "Y");
        siteDesc.put("performSiteDescription", "Site Desc");

        when(objectMapper.readValue(anyString(), eq(Map.class)))
                .thenReturn(siteDesc);

        Map<String, Object> result = postQueryService.getValidatedPerformSiteInfo(dto, languageId);

        assertNotNull(result);
        assertEquals("Y", result.get("vStat"));
    }

    @Test
    void testWhenVStatIsN_throwsErrorRl6028() throws Exception {
        SpecimenDto dto = createSpecimenDto();
        String languageId = "EN";

        when(apiEndpoints.getOrder()).thenReturn("http://order-api/");
        when(apiEndpoints.getFacility()).thenReturn("http://facility-api/");

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn("");

        doReturn(mockResponse).when(apiService).makeApiCallForGet(anyString());

        Map<String, Object> siteDesc = new HashMap<>();
        siteDesc.put("vStat", "N");

        when(objectMapper.readValue(anyString(), eq(Map.class)))
                .thenReturn(siteDesc);

        BusinessException exception = assertThrows(BusinessException.class, () ->
                postQueryService.getValidatedPerformSiteInfo(dto, languageId));

        assertEquals("RL6028", exception.getErrorCode());
    }

    @Test
    void testWhenVStatIsS_throwsErrorRl6029() throws Exception {
        SpecimenDto dto = createSpecimenDto();
        String languageId = "EN";

        when(apiEndpoints.getOrder()).thenReturn("http://order-api/");
        when(apiEndpoints.getFacility()).thenReturn("http://facility-api/");

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn("");

        doReturn(mockResponse).when(apiService).makeApiCallForGet(anyString());

        Map<String, Object> siteDesc = new HashMap<>();
        siteDesc.put("vStat", "S");

        when(objectMapper.readValue(anyString(), eq(Map.class)))
                .thenReturn(siteDesc);

        BusinessException exception = assertThrows(BusinessException.class, () ->
                postQueryService.getValidatedPerformSiteInfo(dto, languageId));

        assertEquals("RL6029", exception.getErrorCode());
    }
    @Test
    void testWhenVStatIsZ_throwsErrorRl6033() throws Exception {
        SpecimenDto dto = createSpecimenDto();
        String languageId = "EN";

        when(apiEndpoints.getOrder()).thenReturn("http://order-api/");
        when(apiEndpoints.getFacility()).thenReturn("http://facility-api/");

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn("");

        doReturn(mockResponse).when(apiService).makeApiCallForGet(anyString());

        Map<String, Object> siteDesc = new HashMap<>();
        siteDesc.put("vStat", "Z");

        when(objectMapper.readValue(anyString(), eq(Map.class)))
                .thenReturn(siteDesc);

        BusinessException exception = assertThrows(BusinessException.class, () ->
                postQueryService.getValidatedPerformSiteInfo(dto, languageId));

        assertEquals("RL6033", exception.getErrorCode());
    }

    @Test
    void testWhenVStatIsUnhandled_returnsMap() throws Exception {
        SpecimenDto dto = createSpecimenDto();
        String languageId = "EN";

        when(apiEndpoints.getOrder()).thenReturn("http://order-api/");
        when(apiEndpoints.getFacility()).thenReturn("http://facility-api/");

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn("");

        doReturn(mockResponse).when(apiService).makeApiCallForGet(anyString());

        Map<String, Object> siteDesc = new HashMap<>();
        siteDesc.put("vStat", "X");
        siteDesc.put("performSiteDescription", "Site Desc");

        when(objectMapper.readValue(anyString(), eq(Map.class)))
                .thenReturn(siteDesc);

        Map<String, Object> result = postQueryService.getValidatedPerformSiteInfo(dto, languageId);

        assertNotNull(result);
        assertEquals("X", result.get("vStat"));
        assertEquals("Site Desc", result.get("performSiteDescription"));
    }

    @SuppressWarnings("unchecked")
    private <T> T invokePrivate(Object target, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method method = target.getClass().getDeclaredMethod(methodName, paramTypes);
        method.setAccessible(true);
        return (T) method.invoke(target, args);
    }

}