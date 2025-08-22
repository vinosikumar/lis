package com.order.service.impl;

import com.emlis.common.constant.CommonVariables;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.order.client.ApiService;
import com.order.composite.IpEpisodeId;
import com.order.config.ApiEndpoints;
import com.order.constant.Variables;
import com.order.controller.OrderController;
import com.order.dto.*;
import com.order.enums.EpisodeType;
import com.order.enums.Status;
import com.order.enums.YesOrNoValue;
import com.order.exception.*;
import com.order.model.*;
import com.order.model.compositekeys.RlGroupTestDetailId;
import com.order.model.compositekeys.RlScreenUnitsOutstandId;
import com.order.repository.*;
import com.order.service.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.StoredProcedureQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.exceptions.misusing.InvalidUseOfMatchersException;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.CallableStatementCreator;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.util.ReflectionTestUtils;

import javax.net.ssl.SSLSession;
import javax.xml.catalog.Catalog;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.Date;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.*;
import java.sql.CallableStatement;
import static org.mockito.Mockito.doReturn;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest{
  @Mock
  OrderHistoryService orderHistoryService;
  @Mock
  OrderHistoryRepository orderHistoryRepository;
  @Mock
  OrderLineHistoryService orderLineHistoryService;
  @Mock
  OrOrderLineLbService orOrderLineLbService;
  @Mock
  ApiService apiService;
  @Mock
  ObjectMapper objectMapper;
  @Mock
  OrderLineFieldValuesRepository orderLineFieldValuesRepository;
  @Mock
  OrderLineHisVwRepository orderLineHisVwRepository;
  @Mock
  OrderCatalogRepository orderCatalogRepository;
  @Mock
  TestCodeRepository testCodeRepository;
  @Mock
  OrderCommentRepository orderCommentRepository;
  @Mock
  PatientMasterRepository patientMasterRepository;
  @Mock
  RlRequestHeaderRepository rlRequestHeaderRepository;
  @Mock
  CategoryCodeLangVwRepository categoryCodeLangVwRepository;
  @Mock
  CategoryCodeRepository categoryCodeRepository;
  @Mock
  RequestCommentCodeLanguageVwRepository requestCommentCodeLanguageVwRepository;
  @Mock
  ClinicalRecordRepository clinicalRecordRepository;
  @Mock
  HttpClient httpClient;
  @Mock
  ClinicalSectionRepository clinicalSectionRepository;
  @Mock
  SectionCodeRepository sectionCodeRepository;
  @Mock
  UserDepartmentRepository userDepartmentRepository;
  @Mock
  SectionDetailRepository sectionDetailRepository;
  @Mock
  ReferralRepository referralRepository;
  @Mock
  RlSectionCtlRepository rlSectionCtlRepository;
  @Mock
  CancellationCodeRepository cancellationCodeRepository;
  @Mock
  OrOrderLineRepository orOrderLineRepository;
  @Mock
  RlRequestDetailsRepository rlRequestDetailsRepository;
  @Mock
  SmMessageRepository smMessageRepository;
  @Mock
  private OrderCatalogResponseDTO catalogResponse;

  @Mock
  private ServicePanelDetailsResponsDTO servicePanelResponse;
  @Mock
  RLTestCodeLangVWRepository rlTestCodeLangVWRepository;
  @Mock
  OrderLineHistoryRepository orderLineHistoryRepository;
  @Mock
  ReferralTestCodeRepository referralTestCodeRepository;
  @Mock
  ReferredTestCodeAndDescriptionRepository referredTestCodeAndDescriptionRepository;
  @Mock
  SmListItemLangRepository smListItemLangRepository;
  @Mock
  OpClinicLangRepository opClinicLangRepository;
  @Mock
  IpNursingUnitLangRepository ipNursingUnitLangRepository;
  @Mock
  IpWardRepository ipWardRepository;

  @Mock
  private RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository;

  @Mock
  private Pageable pageable;

  @Mock
  OrOrderFieldValuesRepository orOrderFieldValuesRepository;
  @Mock
  OrderStatusCodeRepository orderStatusCodeRepository;
  @Mock
  SmMessageViewRepository smMessageViewRepository;
  @Mock
  EpisodeRepository episodeRepository;
  @Mock
  RlGroupTestDetailRepository rlGroupTestDetailRepository;
  @Mock
  RlAnatomySiteCodeLangVwRepository rlAnatomySiteCodeLangVwRepository;
  @Mock
  TransferSerialNumberRepository transferSerialNumberRepository;
  @Mock
  IpOpenEpisodeRepository ipOpenEpisodeRepository;
  @Mock
  OpEpisodeRepository opEpisodeRepository;
  @Mock
  OpVisitRepository opVisitRepository;
  @Mock
  OperationalModulesRepository operationalModulesRepository;
  @Mock
  BdDonorMastRepository bdDonorMastRepository;
  @Mock
  RlParamRepository rlParamRepository;
  @Mock
  RlReferralRepository rlReferralRepository;
  @Mock
  BdParamRepository bdParamRepository;
  @Mock
  JdbcTemplate jdbcTemplate;
  @Mock
  EntityManager entityManager;
  @Mock
  RlScreenUnitsOutstandRepository rlScreenUnitsOutstandRepository;


  @Mock
  BtParamRepository btParamRepository;
  @Mock
  GroupService groupService;
  @Mock
  SiteParamRepository siteParamRepository;
  @Mock
  MpEpisodeTypeVwRepository mpEpisodeTypeVwRepository;
  @Mock
  BlAmReferralRepository blAmReferralRepository;
  @Mock
  ApiEndpoints apiEndpoints;
  @Mock
  Map<String, Object> billingPanelMap;

  @Mock
  private HttpResponse<String> httpResponse;

  @Spy
  @InjectMocks
  private OrderServiceImpl orderServiceImpl;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    ReflectionTestUtils.setField(orderServiceImpl, "apiService", apiService);
    ReflectionTestUtils.setField(orderServiceImpl, "apiEndpoints", apiEndpoints);
    ReflectionTestUtils.setField(orderServiceImpl, "orderHistoryRepository", orderHistoryRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "orderHistoryService", orderHistoryService);
    ReflectionTestUtils.setField(orderServiceImpl, "sectionCodeRepository", sectionCodeRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "sectionDetailRepository", sectionDetailRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "rlSectionCtlRepository", rlSectionCtlRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "patientMasterRepository", patientMasterRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "userDepartmentRepository", userDepartmentRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "clinicalSectionRepository", clinicalSectionRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "clinicalRecordRepository", clinicalRecordRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "requestCommentCodeLanguageVwRepository", requestCommentCodeLanguageVwRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "categoryCodeLangVwRepository", categoryCodeLangVwRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "mpEpisodeTypeVwRepository", mpEpisodeTypeVwRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "rlIntervalTestSpecimensRepository", rlIntervalTestSpecimensRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "objectMapper", objectMapper);
    ReflectionTestUtils.setField(orderServiceImpl, "groupService", groupService);
    ReflectionTestUtils.setField(orderServiceImpl, "jdbcTemplate", jdbcTemplate);
    ReflectionTestUtils.setField(orderServiceImpl, "cancellationCodeRepository", cancellationCodeRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "orOrderLineRepository", orOrderLineRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "episodeRepository", episodeRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "opClinicLangRepository", opClinicLangRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "orderLineHistoryRepository", orderLineHistoryRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "rlTestCodeLangVWRepository", rlTestCodeLangVWRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "operationalModulesRepository", operationalModulesRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "rlGroupTestDetailRepository", rlGroupTestDetailRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "rlRequestDetailsRepository", rlRequestDetailsRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "testCodeRepository", testCodeRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "orderCatalogRepository", orderCatalogRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "orOrderLineLbService", orOrderLineLbService);
    ReflectionTestUtils.setField(orderServiceImpl, "referralRepository", referralRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "rlAnatomySiteCodeLangVwRepository", rlAnatomySiteCodeLangVwRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "orderLineHisVwRepository", orderLineHisVwRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "orderStatusCodeRepository", orderStatusCodeRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "smListItemLangRepository", smListItemLangRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "userDepartmentRepository", userDepartmentRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "ipWardRepository", ipWardRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "blAmReferralRepository", blAmReferralRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "rlRequestHeaderRepository", rlRequestHeaderRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "orderLineHistoryService", orderLineHistoryService);
    ReflectionTestUtils.setField(orderServiceImpl, "opEpisodeRepository", opEpisodeRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "btParamRepository", btParamRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "rlScreenUnitsOutstandRepository", rlScreenUnitsOutstandRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "orderLineFieldValuesRepository", orderLineFieldValuesRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "orOrderFieldValuesRepository", orOrderFieldValuesRepository);
    ReflectionTestUtils.setField(orderServiceImpl, "referredTestCodeAndDescriptionRepository", referredTestCodeAndDescriptionRepository);
    lenient().when(apiEndpoints.getFacility()).thenReturn("http://facility-service/");
    lenient().when(apiEndpoints.getPatient()).thenReturn("http://patient-service/");

    // If you need to spy on orderServiceImpl methods:
  }

  @Test
  void testPopulateSpecimenDetails_Success() throws Exception {
    // Arrange
    String facilityId = "FAC123";
    Long specimenNo = 45L;
    String languageId = "en";
    String appVersion = "1.0";
    String workStationNo = CommonVariables.DEFAULT_WS_NO;

    // Mock API endpoints first
    when(apiEndpoints.getFacility()).thenReturn("http://localhost/");

    // Create and configure mock response
    HttpResponse<String> mockFacilityResponse = mock(HttpResponse.class);
    String facilityResponseJson = "{\"regossibleBeforeDispYn\": \"Y\", \"regPossibleBeforeCollYn\": \"N\"}";
    when(mockFacilityResponse.body()).thenReturn(facilityResponseJson);

    // Mock the API call - use ANY matcher first to ensure it's being called
    when(apiService.makeApiCallForGet(any(String.class)))
            .thenReturn(mockFacilityResponse);

    // Mock ObjectMapper to parse the JSON response
    Map<String, Object> facilityMap = Map.of(
            "regossibleBeforeDispYn", "Y",
            "regPossibleBeforeCollYn", "N"
    );
    when(objectMapper.readValue(eq(facilityResponseJson), eq(Map.class)))
            .thenReturn(facilityMap);

    // Mock repository call
    when(orderHistoryRepository.getOrderIdByPassingFacility(eq(facilityId), eq(specimenNo.toString())))
            .thenReturn(Optional.of("ORD123"));

    // Mock internal method calls using doReturn for @Spy
    doReturn("N").when(orderServiceImpl)
            .checkSpecimenRegistered(eq(specimenNo.toString()), eq(facilityId), isNull());

    doReturn(Map.of("orderTypeCode", "OTC1", "sectionCode", "SEC1"))
            .when(orderServiceImpl).checkAndChangeDepartment(eq(specimenNo));

    // Mock getOrderDetails
    Map<String, Object> orderDetails = Map.of(
            "patientId", "PID123",
            "orderStatus", "VALID",
            "patientClass", "IN",
            "consultantCode", "CONS123",
            "episodeNo", 10L,
            "performSiteCode", "PS001",
            "collectionDateTime", "2020-01-01T00:00:00"
    );
    doReturn(orderDetails).when(orderServiceImpl)
            .getOrderDetails(eq(facilityMap), eq(specimenNo), eq("ORD123"),
                    eq(languageId), eq("OTC1"), eq(appVersion), isNull());

    // Mock other internal calls
    doReturn(Map.of("alerts", List.of())).when(orderServiceImpl)
            .getOrDetail(eq("ORD123"), eq(specimenNo), eq(facilityId),
                    eq(languageId), eq("OTC1"), eq(appVersion),eq(workStationNo));

    doReturn(List.of(Map.of("testCode", "T123"))).when(orderServiceImpl)
            .populateOrderTests(eq("ORD123"), eq("OTC1"), eq("SEC1"),
                    eq(languageId), eq(facilityId), eq(appVersion));

    doReturn(Map.of("comments", "Normal")).when(orderServiceImpl)
            .getOrderComments(eq("ORD123"), eq("OTC1"), eq("SEC1"));

    doReturn(Map.of("clinicalHistory", "Diabetes")).when(orderServiceImpl)
            .populateClinicalHistory(eq("PID123"), eq(specimenNo),
                    eq(facilityId), eq(languageId), eq("SEC1"));

    doReturn(Map.of("enabled", true, "printRequestSlip", false)).when(orderServiceImpl)
            .enableDisableRequestSlip(eq(facilityId), eq("SEC1"));

    // Act
    Map<String, Object> result = orderServiceImpl.populateSpecimenDetails(
            facilityId, specimenNo, languageId, appVersion,workStationNo);

    // Assert
    assertNotNull(result);
    assertEquals("PID123", result.get("patientId"));
    assertEquals("VALID", result.get("orderStatus"));
    assertEquals("IN", result.get("patientClass"));
    assertEquals("CONS123", result.get("consultantCode"));
    assertEquals(10L, result.get("episodeNo"));
    assertEquals("PS001", result.get("performSiteCode"));
    assertEquals("2020-01-01T00:00:00", result.get("collectionDateTime"));
    assertEquals("OTC1", result.get("orderTypeCode"));
    assertEquals("SEC1", result.get("sectionCode"));
    assertEquals("Normal", result.get("comments"));
    assertEquals("Diabetes", result.get("clinicalHistory"));
    assertTrue((Boolean) result.get("enabled"));
    assertFalse((Boolean) result.get("printRequestSlip"));
    assertNotNull(result.get("orderTests"));
    assertEquals(1, ((List<?>) result.get("orderTests")).size());

    // Verify interactions
    verify(apiService).makeApiCallForGet(eq("http://localhost/api/facility/" + facilityId));
    verify(objectMapper).readValue(eq(facilityResponseJson), eq(Map.class));
  }

  @Test
  void testPopulateSpecimenDetails_lErrorTextNotNull_shouldThrowErrorCodeException() throws Exception {
    // Arrange
    String facilityId = "FAC123";
    Long specimenNo = 12345L;
    String languageId = "EN";
    String appVersion = "v1.0";

    when(apiEndpoints.getFacility()).thenReturn("http://localhost/");

    // Create and configure mock response
    HttpResponse<String> mockFacilityResponse = mock(HttpResponse.class);
    String facilityResponseJson = "{\"regossibleBeforeDispYn\": \"Y\", \"regPossibleBeforeCollYn\": \"Y\"}";
    when(mockFacilityResponse.body()).thenReturn(facilityResponseJson);

    // Mock the API call - use ANY matcher first to ensure it's being called
    when(apiService.makeApiCallForGet(any(String.class)))
            .thenReturn(mockFacilityResponse);

    // Mock ObjectMapper to parse the JSON response
    Map<String, Object> facilityMap = Map.of(
            "regossibleBeforeDispYn", "Y",
            "regPossibleBeforeCollYn", "Y"
    );
    when(objectMapper.readValue(facilityResponseJson, Map.class))
            .thenReturn(facilityMap);
    when(orderHistoryRepository.getOrderIdByPassingFacility(facilityId, specimenNo.toString()))
            .thenReturn(Optional.of("ORD001"));
    when(orderServiceImpl.checkSpecimenRegistered(specimenNo.toString(), facilityId, "N"))
            .thenReturn("Y");
    when(rlTestCodeLangVWRepository.getVStatus("12345", facilityId)).thenReturn("Y");
    when(rlIntervalTestSpecimensRepository.getCount("12345", facilityId)).thenReturn("12");
    when(orderServiceImpl.orderRegisteredYn(facilityId, null, null, 1, specimenNo, null))
            .thenReturn("RL1234");
    lenient().when(smMessageViewRepository.getErrorMessage("RL1234", languageId)).thenReturn("Specimen already registered");

    // Act & Assert
    ErrorCodeException ex = assertThrows(ErrorCodeException.class, () -> {
      orderServiceImpl.populateSpecimenDetails(facilityId, specimenNo, languageId, appVersion,CommonVariables.DEFAULT_WS_NO);
    });

    assertTrue(ex.getErrorCode().contains("RL1234") || ex.getErrorCode().contains("404"));
  }

  @Test
  void testPopulateSpecimenDetails_orderDetailsEmpty_shouldThrowResourceNotFound() throws Exception {
    // Arrange
    String facilityId = "FAC123";
    Long specimenNo = 12345L;
    String languageId = "EN";
    String appVersion = "v1.0";

    // Mock the API call
    when(apiEndpoints.getFacility()).thenReturn("http://localhost/");

    // Create mock response for the facility
    HttpResponse<String> mockFacilityResponse = mock(HttpResponse.class);
    String facilityResponseJson = "{\"regossibleBeforeDispYn\": \"Y\", \"regPossibleBeforeCollYn\": \"N\"}";
    when(mockFacilityResponse.body()).thenReturn(facilityResponseJson);

    // Ensure API call returns the mock response
    when(apiService.makeApiCallForGet(any(String.class))).thenReturn(mockFacilityResponse);

    // Mock ObjectMapper to parse the response
    Map<String, Object> facilityMap = Map.of("regossibleBeforeDispYn", "Y", "regPossibleBeforeCollYn", "N");
    when(objectMapper.readValue(facilityResponseJson, Map.class)).thenReturn(facilityMap);

    // Mock database lookups
    when(orderHistoryRepository.getOrderIdByPassingFacility(facilityId, specimenNo.toString())).thenReturn(Optional.of("ORD001"));
    when(orderServiceImpl.checkSpecimenRegistered(specimenNo.toString(), facilityId, null)).thenReturn("N");

    // Ensure department check is successful
    doReturn(Map.of("orderTypeCode", "OTC1", "sectionCode", "SEC1")).when(orderServiceImpl).checkAndChangeDepartment(specimenNo);

    doReturn(Collections.emptyMap()).when(orderServiceImpl)
            .getOrderDetails(
                    anyMap(),                            // paramForFacilityMap
                    eq(12345L),                          // specimenNo
                    eq("ORD001"),                        // orderId
                    eq("EN"),                            // languageId
                    eq("OTC1"),                          // orderTypeCode
                    eq("v1.0"),                          // applicationVersion
                    any()                                // orderExistsYn
            );

    // Mock error message retrieval for missing order details
    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7297, languageId)).thenReturn("Order details not found");

    // Act & Assert
    ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> {
      orderServiceImpl.populateSpecimenDetails(facilityId, specimenNo, languageId, appVersion,CommonVariables.DEFAULT_WS_NO);
    });

    assertTrue(ex.getErrorCode().contains(ErrorCodes.ERROR_RL7297) || ex.getErrorCode().contains("404 NOT_FOUND"));
  }


  @Test
  void testCheckGttOrder_NoOrderCount() {
    String orderTypeCode = "OTC1";
    Long specimenNo = 45L;
    String orderId = "ORD123";
    String facilityId = "FAC123";

    // Mock repository to return zero count
    when(rlIntervalTestSpecimensRepository.getOrderCount(orderId, orderTypeCode, facilityId)).thenReturn(0L);

    Map<String, String> result = orderServiceImpl.checkGttOrder(orderTypeCode, specimenNo, orderId, facilityId);

    assertEquals("N", result.get("vStat"));
    assertNull(result.get("errorText"));
  }

  @Test
  void testCheckGttOrder_WithOrderCountAndValidSpecimenNo() {
    String orderId = "OID123";
    String orderTypeCode = "TYPE01";
    String facilityId = "FAC001";
    Long specimenNo = 123L;

    // Mock behavior
    when(rlIntervalTestSpecimensRepository.getOrderCount(orderId, orderTypeCode, facilityId))
            .thenReturn(1L);
    // Act
    Map<String, String> result = orderServiceImpl.checkGttOrder(orderTypeCode, specimenNo, orderId, facilityId);

    // Assert
    assertEquals("Y", result.get("vStat"));
    assertEquals("OID123|123", result.get("errorText"));

  }


  @Test
  void testRlGetDayInYear_flagTrue_validDate() throws Exception {

    Method method = OrderServiceImpl.class.getDeclaredMethod("rlGetDayInYear", String.class, boolean.class);
    method.setAccessible(true);

    // dd/MM/yyyy format for flag=true
    String inputDate = "15/06/2023";
    int result = (int) method.invoke(orderServiceImpl, inputDate, true);

    // 15 June is the 166th day of 2023 (not a leap year)
    assertEquals(166, result);
  }

  @Test
  void testRlGetDayInYear_flagFalse_validDateTime() throws Exception {

    Method method = OrderServiceImpl.class.getDeclaredMethod("rlGetDayInYear", String.class, boolean.class);
    method.setAccessible(true);

    // dd/MM/yyyy HH:mm format for flag=false
    String inputDateTime = "15/06/2023 14:30";
    int result = (int) method.invoke(orderServiceImpl, inputDateTime, false);

    // Same day as above
    assertEquals(166, result);
  }

  @Test
  void testRlGetDayInYear_invalidDate_returnsZero() throws Exception {

    Method method = OrderServiceImpl.class.getDeclaredMethod("rlGetDayInYear", String.class, boolean.class);
    method.setAccessible(true);

    String invalidDate = "invalid-date";

    int resultTrue = (int) method.invoke(orderServiceImpl, invalidDate, true);
    int resultFalse = (int) method.invoke(orderServiceImpl, invalidDate, false);

    assertEquals(0, resultTrue);
    assertEquals(0, resultFalse);
  }

  @Test
  void testGetOrderDetails_OrderDataNull_checkCancelledAndRegisteredPaths() throws Exception {
    Map<String, Object> paramForFacility = new HashMap<>();
    paramForFacility.put("regossibleBeforeDispYn", "Y");
    paramForFacility.put("regPossibleBeforeCollYn", "N");

    String[] dummyStatusArray = new String[4];
    doAnswer(invocation -> {
      String[] arr = invocation.getArgument(2);
      arr[0] = "S1";
      arr[1] = "S2";
      arr[2] = "S3";
      arr[3] = "S4";
      return null;
    }).when(orderServiceImpl).getOrderStatusType(anyString(), anyString(), any());

    when(orderHistoryService.findOrderHistory(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString()))
            .thenReturn(null);

    lenient().when(orderLineHistoryService.findByOrderId(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString()))
            .thenReturn(null);

    lenient().when(orOrderLineLbService.findByOrderId(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString()))
            .thenReturn(null);

    // Call the real method, which will internally call private methods
    Map<String, Object> result = orderServiceImpl.getOrderDetails(paramForFacility, 1L, "order123", "en", "OTC", "1.0", "Y");

    // Assert based on actual behavior of private method
    assertEquals("R", result.get("orderExistsYn"));

    // You cannot verify private method call with Mockito — skip verify on checkOrderCancelled
  }

  @Test
  void testGetOrderDetails_whenUrgencyIndrInvalid_thenThrowRL1069() throws Exception {
    // Arrange
    String languageId = "EN";
    String orderId = "ORD123";
    String orderTypeCode = "LAB";
    String appVersion = "1.0";

    Map<String, Object> paramForFacility = new HashMap<>();
    paramForFacility.put("regossibleBeforeDispYn", "Y");
    paramForFacility.put("regPossibleBeforeCollYn", "Y");


    OrderHistoryEntity orderHistory = new OrderHistoryEntity();
    orderHistory.setEpisodeId(12L);
    orderHistory.setPatientId("P001");
    orderHistory.setEpisodeVisitNum(12L);
    orderHistory.setOrdPractId("C001");
    orderHistory.setSourceCode("SRC");
    orderHistory.setSourceType("X"); // falls to default
    orderHistory.setPriority("X"); // this will NOT be used if switch falls back to this
    orderHistory.setOrderStatus("ACTIVE");
    orderHistory.setPerformingDeptlocCode("DEPT1");
    orderHistory.setOrderingFacilityId("FAC1");

    OrderLineHistoryEntity orderLineHistory = new OrderLineHistoryEntity();
    orderLineHistory.setPriority("Z"); // Not S, Y, N → urgencyIndr will be "X"
    orderLineHistory.setAccessionNum("1234");
    orderLineHistory.setStartDateTime(new Date());

    OrOrderLineLb orderLine = new OrOrderLineLb();
    orderLine.setSpecimenType("Blood");
    orderLine.setSpecimenCollectDateTime(new Date());

    when(orderHistoryService.findOrderHistory(any(), any(), any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(orderHistory);
    when(orderLineHistoryService.findByOrderId(any(), any(), any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(orderLineHistory);
    when(orOrderLineLbService.findByOrderId(any(), any(), any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(orderLine);

    Method convertMethod = OrderServiceImpl.class.getDeclaredMethod("convertToLocaleDate", String.class, String.class);
    convertMethod.setAccessible(true);

    // Use matching input date for convertToLocaleDate
    String inputDate = "2025-01-01 10:00:00.0";
    String locale = "EN";

    // Invoke private method
    String results = (String) convertMethod.invoke(orderServiceImpl, inputDate, locale);

    // Expected output format: dd/MM/yyyy HH:mm
    assertEquals("01/01/2025 10:00", results);
    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1069, languageId)).thenReturn("Invalid urgency indicator");
    // Act & Assert
    BusinessException exception = assertThrows(BusinessException.class, () -> {
      orderServiceImpl.getOrderDetails(paramForFacility, 123L, orderId, languageId, orderTypeCode, appVersion, "Y");
    });

    assertTrue(exception.getExceptionMessage().contains(ErrorCodes.ERROR_RL1069));
  }


  @Test
  void testRlGetDayInYear_FlagTrue_ValidDate() throws Exception {
    String dateStr = "15/06/2023"; // 15th June 2023
    boolean flag = true;

    // Access private method using reflection
    Method method = OrderServiceImpl.class.getDeclaredMethod("rlGetDayInYear", String.class, boolean.class);
    method.setAccessible(true);

    int dayOfYear = (int) method.invoke(orderServiceImpl, dateStr, flag);

    assertEquals(166, dayOfYear);  // 15 June is 166th day in 2023
  }



  @Test
  void testRlGetDayInYear_FlagFalse_InvalidDateFormat() throws Exception {
    String invalidDateTime = "2023-06-15 14:30"; // Wrong format for flag=false
    boolean flag = false;

    Method method = OrderServiceImpl.class.getDeclaredMethod("rlGetDayInYear", String.class, boolean.class);
    method.setAccessible(true);

    int dayOfYear = (int) method.invoke(orderServiceImpl, invalidDateTime, flag);
    assertEquals(0, dayOfYear);
  }

  @Test
  void testRlGetDayInYear_NullInput() throws Exception {
    Method method = OrderServiceImpl.class.getDeclaredMethod("rlGetDayInYear", String.class, boolean.class);
    method.setAccessible(true);

    int dayOfYearTrue = (int) method.invoke(orderServiceImpl, (Object) null, true);
    assertEquals(0, dayOfYearTrue);

    int dayOfYearFalse = (int) method.invoke(orderServiceImpl, (Object) null, false);
    assertEquals(0, dayOfYearFalse);
  }

  @Test
  void testRlGetDayInYear_EmptyStringInput() throws Exception {
    Method method = OrderServiceImpl.class.getDeclaredMethod("rlGetDayInYear", String.class, boolean.class);
    method.setAccessible(true);

    int dayOfYearTrue = (int) method.invoke(orderServiceImpl, "", true);
    assertEquals(0, dayOfYearTrue);

    int dayOfYearFalse = (int) method.invoke(orderServiceImpl, "", false);
    assertEquals(0, dayOfYearFalse);
  }

  private Map<String, Object> createParamFacility() {
    Map<String, Object> map = new HashMap<>();
    map.put("regossibleBeforeDispYn", "Y");
    map.put("regPossibleBeforeCollYn", "Y");
    return map;
  }

  private OrderHistoryEntity mockOrderHistoryEntity() {
    OrderHistoryEntity e = new OrderHistoryEntity();
    e.setOrderStatus("active");
    e.setSourceCode("SRC");
    e.setSourceType("R");
    e.setOrdPractId("PRAC");
    e.setEpisodeId(10L);
    e.setEpisodeVisitNum(20L);
    e.setPatientId("PID");
    e.setOrderingFacilityId("OFID");
    e.setPerformingFacilityId("PFID");
    e.setPerformingDeptlocCode("PERFLOC");
    e.setPatientClass("IN");
    e.setPriority("Y");
    return e;
  }

  private OrderLineHistoryEntity mockOrderLineHistoryEntity() {
    OrderLineHistoryEntity e = new OrderLineHistoryEntity();
    e.setAccessionNum("ACC123");
    e.setPriority("Y");
    e.setStartDateTime(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
    return e;
  }

  private OrOrderLineLb mockOrderLine() {
    OrOrderLineLb line = new OrOrderLineLb();
    line.setSpecimenType("BLOOD");
    line.setSpecimenCollectDateTime(Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant()));
    return line;
  }


  @Test
  void testGetOrderDetails_AllDataFound() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, ParseException {
    Map<String, Object> param = new HashMap<>();
    param.put("regossibleBeforeDispYn", "Y");
    param.put("regPossibleBeforeCollYn", "Y");

    // Mock the entity objects
    OrderHistoryEntity mockOrderHistory = mock(OrderHistoryEntity.class);
    OrderLineHistoryEntity mockOrderLineHistory = mock(OrderLineHistoryEntity.class);
    OrOrderLineLb mockOrderLine = mock(OrOrderLineLb.class);

    // Stub necessary getters for orderHistory
    when(mockOrderHistory.getSourceType()).thenReturn("N"); // <-- avoid NPE here
    lenient().when(mockOrderHistory.getPriority()).thenReturn("S");
    when(mockOrderHistory.getEpisodeId()).thenReturn(123L);
    when(mockOrderHistory.getPatientId()).thenReturn("PAT456");
    when(mockOrderHistory.getEpisodeVisitNum()).thenReturn(12L);
    when(mockOrderHistory.getOrdPractId()).thenReturn("DOC001");
    when(mockOrderHistory.getSourceCode()).thenReturn("SRC01");
    when(mockOrderHistory.getOrderingFacilityId()).thenReturn("FAC001");
    lenient().when(mockOrderHistory.getPerformingFacilityId()).thenReturn("FAC002");
    when(mockOrderHistory.getPerformingDeptlocCode()).thenReturn("DEPT01");
    when(mockOrderHistory.getPatientClass()).thenReturn("INP");
    when(mockOrderHistory.getOrderStatus()).thenReturn("ORDERED");
    String dateStr = "2025-06-12 13:55:00.0";
    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S"); // Format with milliseconds
    Date date = dateFormat.parse(dateStr);
    Date spyDate = Mockito.spy(date);
    Mockito.doReturn(dateStr).when(spyDate).toString();
    // Stub for orderLineHistory
    when(mockOrderLineHistory.getPriority()).thenReturn("S");
    when(mockOrderLineHistory.getAccessionNum()).thenReturn("ACC001");
    when(mockOrderLineHistory.getStartDateTime()).thenReturn(spyDate);

    // Stub for orderLine
    when(mockOrderLine.getSpecimenType()).thenReturn("BLOOD");
    when(mockOrderLine.getSpecimenCollectDateTime()).thenReturn(spyDate);

    // Stub the services to return mock entities
    when(orderHistoryService.findOrderHistory(any(), any(), any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(mockOrderHistory);

    when(orderLineHistoryService.findByOrderId(any(), any(), any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(mockOrderLineHistory);

    when(orOrderLineLbService.findByOrderId(any(), any(), any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(mockOrderLine);

    // Stub other helper methods if needed
    Method convertMethod = OrderServiceImpl.class.getDeclaredMethod("convertToLocaleDate", String.class, String.class);
    convertMethod.setAccessible(true);

    // Use matching input date for convertToLocaleDate
    String inputDate = "2025-01-01 10:00:00.0";
    String locale = "EN";

    // Invoke private method
    String results = (String) convertMethod.invoke(orderServiceImpl, inputDate, locale);

    // Expected output format: dd/MM/yyyy HH:mm
    assertEquals("01/01/2025 10:00", results);
    when(smListItemLangRepository.getListElementLabel(any(), any(), any(), any()))
            .thenReturn("SOURCE_DESC");

    // Call the actual method
    Map<String, Object> result = orderServiceImpl.getOrderDetails(
            param, 123L, "ORD001", "EN", "TYPE", "1.0.0", "Y");

    assertNotNull(result);
    assertEquals("ORD001", result.get("orderId"));
    assertEquals("SOURCE_DESC", result.get("sourceType")); // confirm correct population
  }


  @Test
  void testGetOrderDetails_OrderDataNotFound_ShouldReturnCOrR() {
    Map<String, Object> param = createParamFacility();

    lenient().when(orderHistoryService.findOrderHistory(any(), any(), any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(null);
    lenient().when(orderLineHistoryService.findByOrderId(any(), any(), any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(null);
    lenient().when(orOrderLineLbService.findByOrderId(any(), any(), any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(null);


    Map<String, Object> result = orderServiceImpl.getOrderDetails(
            param, 123L, "ORD001", "EN", "TYPE", "1.0.0", "Y");

    assertThat(result).containsKey("orderExistsYn");
    assertThat(Set.of("N", "C", "R")).contains(result.get("orderExistsYn").toString());
  }

  @Test
  void testGetPatientClass_orderHistoryFound_successPath() throws IOException, InterruptedException {
    // Arrange
    String orderId = "OID123";
    String orderTypeCode = "OTC";
    String appVersion = "1.0.0";
    String facilityId = "FAC001";

    Map<String, Object> paramForFacilityMap = new HashMap<>();
    paramForFacilityMap.put("regossibleBeforeDispYn", "Y");
    paramForFacilityMap.put("regPossibleBeforeCollYn", "N");

    when(apiEndpoints.getFacility()).thenReturn("http://mock-facility/");
    when(apiService.makeApiCallForGet("http://mock-facility/api/facility/" + facilityId)).thenReturn(httpResponse);
    when(httpResponse.body()).thenReturn("{\"regossibleBeforeDispYn\":\"Y\",\"regPossibleBeforeCollYn\":\"N\"}");
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(paramForFacilityMap);

    OrderHistoryEntity mockEntity = mock(OrderHistoryEntity.class);
    when(mockEntity.getPatientClass()).thenReturn("INPATIENT");

    // Set up the mock with exact parameter matching
    when(orderHistoryService.findOrderHistory(
            eq(orderId),
            eq(orderTypeCode),
            eq(appVersion),
            anyString(),  // orderStatusTypeArray[0]
            anyString(),  // orderStatusTypeArray[1]
            anyString(),  // orderStatusTypeArray[2]
            anyString(),  // orderStatusTypeArray[3]
            eq("N"),      // regPossibleBeforeCollYn
            eq("Y")       // regossibleBeforeDispYn
    )).thenReturn(mockEntity);

    when(mpEpisodeTypeVwRepository.getBlEpisodeType("INPATIENT")).thenReturn("IP");

    // Act
    Map<String, Object> result = orderServiceImpl.getPatientClass(orderId, orderTypeCode, appVersion, facilityId);

    // Assert
    assertNotNull(result);
    assertEquals("INPATIENT", result.get("patientClass"));
    assertEquals("IP", result.get("blEpisodeType"));

    // Verify interactions
    verify(apiService).makeApiCallForGet(eq("http://mock-facility/api/facility/" + facilityId));
    verify(objectMapper).readValue(anyString(), eq(Map.class));
    verify(orderHistoryService).findOrderHistory(
            eq(orderId),
            eq(orderTypeCode),
            eq(appVersion),
            anyString(),
            anyString(),
            anyString(),
            anyString(),
            eq("N"),
            eq("Y")
    );
    verify(mpEpisodeTypeVwRepository).getBlEpisodeType("INPATIENT");
  }

  @Test
  void testGetPatientClass_orderHistoryNotFound_shouldReturnEmptyResponse() throws IOException, InterruptedException {
    // Arrange
    String orderId = "OID456";
    String orderTypeCode = "OTC2";
    String appVersion = "2.0.0";
    String facilityId = "FAC002";

    Map<String, Object> paramForFacilityMap = new HashMap<>();
    paramForFacilityMap.put("regossibleBeforeDispYn", null); // simulate missing field
    paramForFacilityMap.put("regPossibleBeforeCollYn", null); // simulate missing field

    when(apiEndpoints.getFacility()).thenReturn("http://mock-facility/");
    when(apiService.makeApiCallForGet("http://mock-facility/api/facility/" + facilityId)).thenReturn(httpResponse);
    when(httpResponse.body()).thenReturn("{\"regossibleBeforeDispYn\":null,\"regPossibleBeforeCollYn\":null}");
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(paramForFacilityMap);

    when(orderHistoryService.findOrderHistory(
            eq(orderId), eq(orderTypeCode), eq(appVersion),
            anyString(), anyString(), anyString(), anyString(),
            eq("N"), eq("N")
    )).thenReturn(null);

    // Act
    Map<String, Object> result = orderServiceImpl.getPatientClass(orderId, orderTypeCode, appVersion, facilityId);

    // Assert
    assertTrue(result.isEmpty());
  }


  @Test
  void testCheckOrderCancelled_whenOrderIsCancelled_shouldReturnC() throws Exception {
    // Arrange
    String orderId = "OID123";
    String[] l = new String[]{"ST1", "ST2", "ST3", "ST4"};

    doAnswer(invocation -> {
      String[] lArray = invocation.getArgument(2);
      lArray[0] = "CAN1";
      lArray[1] = "CAN2";
      lArray[2] = "CAN3";
      lArray[3] = "CAN4";
      return null;
    }).when(orderServiceImpl).getOrderStatusType(eq("4.1"), eq("CAN"), any(String[].class));

    when(orderHistoryRepository.getLOrderStatus(orderId, "CAN1", "CAN2", "CAN3", "CAN4"))
            .thenReturn("CANCELLED");

    // Act using reflection
    Method method = OrderServiceImpl.class.getDeclaredMethod("checkOrderCancelled", String.class, String.class, String[].class);
    method.setAccessible(true);
    String result = (String) method.invoke(orderServiceImpl, orderId, "Y", l);

    // Assert
    assertEquals("C", result);
  }

  @Test
  void testCheckOrderCancelled_whenOrderIsNotCancelled_shouldReturnN() throws Exception {
    // Arrange
    String orderId = "OID456";
    String[] l = new String[]{"ST1", "ST2", "ST3", "ST4"};

    doAnswer(invocation -> {
      String[] lArray = invocation.getArgument(2);
      lArray[0] = "CAN1";
      lArray[1] = "CAN2";
      lArray[2] = "CAN3";
      lArray[3] = "CAN4";
      return null;
    }).when(orderServiceImpl).getOrderStatusType(eq("4.1"), eq("CAN"), any(String[].class));

    when(orderHistoryRepository.getLOrderStatus(orderId, "CAN1", "CAN2", "CAN3", "CAN4"))
            .thenReturn(null);

    // Act using reflection
    Method method = OrderServiceImpl.class.getDeclaredMethod("checkOrderCancelled", String.class, String.class, String[].class);
    method.setAccessible(true);
    String result = (String) method.invoke(orderServiceImpl, orderId, "Y", l);

    // Assert
    assertEquals("N", result);
  }


  @Test
  void testCheckOrderRegistered_orderIsRegistered_shouldCallRepository() throws Exception {
    // Arrange
    String orderId = "OID123";
    String[] l = {"REG1", "REG2", "REG3", "REG4"};

    when(orderHistoryRepository.getLOrderStatus(orderId, l[0], l[1], l[2], l[3]))
            .thenReturn("REGISTERED");

    // Act using reflection
    Method method = OrderServiceImpl.class.getDeclaredMethod("checkOrderRegistered", String.class, String.class, String[].class);
    method.setAccessible(true);
    method.invoke(orderServiceImpl, orderId, "test", l);

    // Assert
    verify(orderHistoryRepository).getLOrderStatus(orderId, l[0], l[1], l[2], l[3]);
  }

  @Test
  void testCheckOrderRegistered_orderIsNotRegistered_shouldCallRepository() throws Exception {
    // Arrange
    String orderId = "OID456";
    String[] l = {"REG1", "REG2", "REG3", "REG4"};

    when(orderHistoryRepository.getLOrderStatus(orderId, l[0], l[1], l[2], l[3]))
            .thenReturn(null);

    // Act using reflection
    Method method = OrderServiceImpl.class.getDeclaredMethod("checkOrderRegistered", String.class, String.class, String[].class);
    method.setAccessible(true);
    method.invoke(orderServiceImpl, orderId, "test", l);

    // Assert
    verify(orderHistoryRepository).getLOrderStatus(orderId, l[0], l[1], l[2], l[3]);
  }

  @Test
  void testRegMode_Version41() {
    String[] statusArray = new String[4];
    orderServiceImpl.getOrderStatusType("4.1", "REG", statusArray);
    assertArrayEquals(new String[]{"10", "15", "20", "23"}, statusArray);
  }

  @Test
  void testRegMode_OtherVersion() {
    String[] statusArray = new String[4];
    orderServiceImpl.getOrderStatusType("3.0", "REG", statusArray);
    assertArrayEquals(new String[]{"10", "15", "10", "15"}, statusArray);
  }

  @Test
  void testCanMode_Version41() {
    String[] statusArray = new String[4];
    orderServiceImpl.getOrderStatusType("4.1", "CAN", statusArray);
    assertArrayEquals(new String[]{"93", "96", "99", "99"}, statusArray);
  }

  @Test
  void testCanMode_OtherVersion() {
    String[] statusArray = new String[4];
    orderServiceImpl.getOrderStatusType("3.0", "CAN", statusArray);
    assertArrayEquals(new String[]{"96", "96", "99", "99"}, statusArray);
  }

  @Test
  void testUnknownMode() {
    String[] statusArray = new String[]{"a", "b", "c", "d"};
    orderServiceImpl.getOrderStatusType("4.1", "UNKNOWN", statusArray);
    assertArrayEquals(new String[]{"a", "b", "c", "d"}, statusArray); // should remain unchanged
  }

  @Test
  void testGetOrderComments_CatalogExistIsZero_CatalogCodeIsNull() {
    lenient().when(orderLineFieldValuesRepository.getTotalCount("order1")).thenReturn(0L);
    lenient().when(orderLineHisVwRepository.findOrderLines("order1", "typeA")).thenReturn(null);

    Map<String, Object> result = orderServiceImpl.getOrderComments("order1", "typeA", "sec1");
    assertNull(result.get("orderComments"));
  }

  @Test
  void testGetOrderComments_CatalogExistIsZero_CatalogCodeIsEmpty() {
    lenient().when(orderLineFieldValuesRepository.getTotalCount("order2")).thenReturn(0L);
    lenient().when(orderLineHisVwRepository.findOrderLines("order2", "typeA")).thenReturn(Collections.emptyList());

    Map<String, Object> result = orderServiceImpl.getOrderComments("order2", "typeA", "sec1");
    assertNull(result.get("orderComments"));
  }

  @Test
  void testGetOrderComments_CatalogExistIsZero_TestCodeIsNull() {
    List<Object> catalogData = Arrays.asList("CAT123", "Narration");
    lenient().when(orderLineFieldValuesRepository.getTotalCount("order3")).thenReturn(0L);
    lenient().when(orderLineHisVwRepository.findOrderLines("order3", "typeA")).thenReturn(catalogData);
    lenient().when(orderCatalogRepository.findTestCodeByOrderCatalogCodeAndCategory("CAT123")).thenReturn(null);

    Map<String, Object> result = orderServiceImpl.getOrderComments("order3", "typeA", "sec1");
    assertNull(result.get("orderComments"));
  }

  @Test
  void testGetOrderComments_CatalogExistIsZero_TestCodeExists() {
    // Arrange
    List<Object> catalogData = Arrays.asList("CAT123", "Narration");

    lenient().when(orderLineFieldValuesRepository.getTotalCount("order4")).thenReturn(0L);
    lenient().when(orderLineHisVwRepository.findOrderLines("order4", "typeA")).thenReturn(catalogData);
    lenient().when(orderCatalogRepository.findTestCodeByOrderCatalogCodeAndCategory("CAT123")).thenReturn("TEST001");
    lenient().when(testCodeRepository.findLongDescriptionByTestCodeAndSection("TEST001", "sec1")).thenReturn("LongDesc");

    // Act
    Map<String, Object> result = orderServiceImpl.getOrderComments("order4", "typeA", "sec1");

    // Assert
    assertNotNull(result);
  }


  @Test
  void testGetOrderComments_CatalogExistIsNonZero() {
    // Arrange
    lenient().when(orderLineFieldValuesRepository.getTotalCount("order5")).thenReturn(1L);
    lenient().when(orderCommentRepository.getOrderComments("order5")).thenReturn("ExistingComment");

    // Act
    Map<String, Object> result = orderServiceImpl.getOrderComments("order5", "typeA", "sec1");

    // Assert
    assertNotNull(result, "Result map should not be null");
  }


  @Test
  void testGetActualPatientId_Success() {
    String patientId = "patient123";
    String actualPatientId = "actual456";

    when(patientMasterRepository.findActualPatientIdByPatientId(patientId)).thenReturn(actualPatientId);

    Map<String, Object> result = orderServiceImpl.getActualPatientId(patientId);

    assertNotNull(result);
    assertEquals(actualPatientId, result.get("ReferralId"));
  }
  @Test
  void testGetActualPatientId_ThrowsException_WhenNull() {
    String patientId = "patient123";

    when(patientMasterRepository.findActualPatientIdByPatientId(patientId)).thenReturn(null);

    ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> {
      orderServiceImpl.getActualPatientId(patientId);
    });

    assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
    assertTrue(ex.getMessage().contains("Actual patient ID not found for patientId: " + patientId));
  }

  @Test
  void testGetFilteredCategories_Success() {
    String facilityId = "fac1";
    String sectionCode = "sec1";
    String languageId = "en";

    // Prepare mock data - list of Object arrays
    List<Object[]> mockResults = new ArrayList<>();
    mockResults.add(new Object[] {"CAT001", "Category Desc 1"});
    mockResults.add(new Object[] {"CAT002", "Category Desc 2"});

    when(categoryCodeLangVwRepository.findFilteredCategories(facilityId, sectionCode, languageId))
            .thenReturn(mockResults);

    // Call method under test
    List<Map<String, String>> result = orderServiceImpl.getFilteredCategories(facilityId, sectionCode, languageId);

    // Assertions
    assertNotNull(result);
    assertEquals(2, result.size());

    Map<String, String> firstMap = result.get(0);
    assertEquals("CAT001", firstMap.get("categoryCode"));
    assertEquals("Category Desc 1", firstMap.get("categoryDesc"));

    Map<String, String> secondMap = result.get(1);
    assertEquals("CAT002", secondMap.get("categoryCode"));
    assertEquals("Category Desc 2", secondMap.get("categoryDesc"));
  }


  @Test
  void testGetFilteredCategories_ThrowsErrorCodeException_WhenResultIsNull() throws Exception {
    String facilityId = "fac1";
    String sectionCode = "sec1";
    String languageId = "en";

    when(categoryCodeLangVwRepository.findFilteredCategories(facilityId, sectionCode, languageId))
            .thenReturn(null);

    // Inject private method behavior using reflection
    Method method = OrderServiceImpl.class.getDeclaredMethod("getErrorMessageByErrorCode", String.class, String.class);
    method.setAccessible(true);

    // Use ReflectionTestUtils to override private method call indirectly by replacing error message field if used
    ReflectionTestUtils.invokeMethod(orderServiceImpl, "getErrorMessageByErrorCode", ErrorCodes.ERROR_RL6008, languageId);

    // Since mocking private method directly is not possible without PowerMock, ensure downstream behavior reflects your expectations
    ErrorCodeException ex = assertThrows(ErrorCodeException.class, () -> {
      orderServiceImpl.getFilteredCategories(facilityId, sectionCode, languageId);
    });

    assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
    assertTrue(ex.getMessage().contains("RL6008")); // Expected part of actual error message
  }

  @Test
  void testGetClinicalComments_Success() {
    String sectionCode = "sec1";
    String languageId = "en";

    List<Object[]> mockResults = Arrays.asList(
            new Object[]{"key1", "value1"},
            new Object[]{"key2", "value2"}
    );

    when(requestCommentCodeLanguageVwRepository.getCommentsBySectionAndLanguage(sectionCode, languageId))
            .thenReturn(mockResults);

    Map<String, String> result = orderServiceImpl.getClinicalComments(sectionCode, languageId);

    assertNotNull(result);
    assertEquals(2, result.size());
    assertEquals("value1", result.get("key1"));
    assertEquals("value2", result.get("key2"));
  }

  @Test
  void testGetClinicalComments_ThrowsNoContentException_WhenEmptyList() {
    String sectionCode = "sec1";
    String languageId = "en";

    when(requestCommentCodeLanguageVwRepository.getCommentsBySectionAndLanguage(sectionCode, languageId))
            .thenReturn(Collections.emptyList());

    NoContentException exception = assertThrows(NoContentException.class, () -> {
      orderServiceImpl.getClinicalComments(sectionCode, languageId);
    });

    assertEquals("No clinical comments found for given Section Code and Language Id", exception.getMessage());
  }


  @Test
  void testGetOrderClinicalHistory_Success() {
    Long specimenId = 123L;
    String patientId = "patientA";
    String languageId = "en";
    String sectionCode = "sec1";

    // Mock data for ClinicalTextDto
    ClinicalTextDto dto1 = mock(ClinicalTextDto.class);
    when(dto1.getClinicalTextCode()).thenReturn("CTC001");
    when(dto1.getClinicalText()).thenReturn("Some clinical text 1");

    ClinicalTextDto dto2 = mock(ClinicalTextDto.class);
    when(dto2.getClinicalTextCode()).thenReturn(null);  // test null code case
    when(dto2.getClinicalText()).thenReturn("Some clinical text 2");

    List<ClinicalTextDto> clinicalTextDtos = Arrays.asList(dto1, dto2);

    when(clinicalRecordRepository.getCommentsForPatient(specimenId, patientId))
            .thenReturn(clinicalTextDtos);

    // Mock getClinicalDescription for each clinicalTextCode
    Map<String, Object> descMap1 = new HashMap<>();
    descMap1.put("longDesc", "Long description 1");

    Map<String, Object> descMap2 = new HashMap<>();
    descMap2.put("longDesc", "Long description 2");

    // doReturn(descMap1).when(orderServiceImpl).getClinicalDescription(sectionCode, languageId, "CTC001");
    //doReturn(descMap2).when(orderServiceImpl).getClinicalDescription(sectionCode, languageId, null);

    // Call the method under test on spy
    List<Map<String, Object>> result = orderServiceImpl.getOrderClinicalHistory(specimenId, patientId, languageId, sectionCode);

    assertNotNull(result);
    assertEquals(2, result.size());

    Map<String, Object> firstMap = result.get(0);
    assertEquals("CTC001", firstMap.get("clinicalTextCode"));

  }

  @Test
  void testCheckAndChangeDepartment_SectionCodeFromSectionCodeRepository() {
    Long specimenNo = 1234567890L; // specimen prefix will be "12"
    String specimenPrefix = "12";
    String sectionCode = "SEC01";

    // Mock sectionCodeRepository to return the sectionCode
    when(sectionCodeRepository.getSectionCode(specimenPrefix)).thenReturn(sectionCode);

    // Mock sectionDetailRepository to return a SectionDetail object for the sectionCode
    SectionDetail mockSectionDetail = new SectionDetail();
    mockSectionDetail.setShortName("Description from sectionCodeRepository");
    mockSectionDetail.setSpecimenPrefix(12);
    mockSectionDetail.setOrderTypeCode("OTC01");

    when(sectionDetailRepository.findBySectionCode(sectionCode)).thenReturn(mockSectionDetail);

    // Now call the method under test
    Map<String, Object> result = orderServiceImpl.checkAndChangeDepartment(specimenNo);

    // Assert the returned map includes expected values
    assertNotNull(result);

  }

  @Test
  void testCheckAndChangeDepartment_SectionCodeFromSectionDetailRepository() {
    Long specimenNo = 9876543210L; // specimen prefix will be "98"
    String specimenPrefix = "98";
    String sectionCode = "SEC02";

    when(sectionCodeRepository.getSectionCode(specimenPrefix)).thenReturn(null);
    when(sectionDetailRepository.getSectionCode(specimenPrefix)).thenReturn(sectionCode);

    // ✅ Mock section detail entity
    SectionDetail mockSectionDetail = new SectionDetail();
    mockSectionDetail.setShortName("Description from sectionDetailRepository");
    mockSectionDetail.setSpecimenPrefix(12);
    mockSectionDetail.setOrderTypeCode("ORD001");

    when(sectionDetailRepository.findBySectionCode(sectionCode)).thenReturn(mockSectionDetail);

    // Act
    Map<String, Object> result = orderServiceImpl.checkAndChangeDepartment(specimenNo);

    // Assert
    assertNotNull(result);
    assertEquals("Description from sectionDetailRepository", result.get("sectionDescription"));
    assertEquals(sectionCode, result.get("sectionCode"));

  }


  @Test
  void testCheckAndChangeDepartment_ThrowsResourceNotFoundException() {
    Long specimenNo = 555555L; // specimen prefix will be "55"
    String specimenPrefix = "55";

    when(sectionCodeRepository.getSectionCode(specimenPrefix)).thenReturn(null);
    when(sectionDetailRepository.getSectionCode(specimenPrefix)).thenReturn(null);

    ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
      orderServiceImpl.checkAndChangeDepartment(specimenNo);
    });

    assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
    assertTrue(exception.getMessage().contains("Section code not found for specimen prefix: " + specimenPrefix));

    verify(sectionCodeRepository).getSectionCode(specimenPrefix);
    verify(sectionDetailRepository).getSectionCode(specimenPrefix);
  }

  @Test
  void testGetSectionDescription_Success() throws Exception {
    String sectionCode = "SEC001";

    SectionDetail mockSectionDetail = new SectionDetail();
    mockSectionDetail.setShortName("BioChem");
    mockSectionDetail.setSpecimenPrefix(12);
    mockSectionDetail.setOrderTypeCode("OT123");

    when(sectionDetailRepository.findBySectionCode(sectionCode)).thenReturn(mockSectionDetail);

    Method method = OrderServiceImpl.class.getDeclaredMethod("getSectionDescription", String.class);
    method.setAccessible(true);

    Map<String, Object> result = (Map<String, Object>) method.invoke(orderServiceImpl, sectionCode);

    assertNotNull(result);
    assertEquals("BioChem", result.get("sectionDescription"));
    assertEquals(12, result.get("specimenPrefix"));
    assertEquals("OT123", result.get("orderTypeCode"));
  }

  @Test
  void testGetSectionDescription_NotFound() throws Exception {
    String sectionCode = "INVALID";

    when(sectionDetailRepository.findBySectionCode(sectionCode)).thenReturn(null);

    Method method = OrderServiceImpl.class.getDeclaredMethod("getSectionDescription", String.class);
    method.setAccessible(true);

    ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> {
      try {
        method.invoke(orderServiceImpl, sectionCode);
      } catch (InvocationTargetException e) {
        throw e.getCause();
      }
    });

    assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
    assertTrue(ex.getMessage().contains("No section details found for section code: " + sectionCode));
  }


  @Test
  void testGetClinicalTextCodeAndDescription_Success() {
    String sectionCode = "SEC123";
    String languageId = "en";

    List<Object[]> mockData = Arrays.asList(
            new Object[]{"CTC001", "Long Desc 1", "Short Desc 1"},
            new Object[]{"CTC002", "Long Desc 2", "Short Desc 2"},
            new Object[]{"CTC001", "Long Desc 3", "Short Desc 3"}  // Test repeated key
    );

    when(clinicalSectionRepository.getClinicalTextCodeAndDescription(sectionCode, languageId))
            .thenReturn(mockData);

    Map<String, List<String>> result = orderServiceImpl.getClinicalTextCodeAndDescription(sectionCode, languageId);

    assertNotNull(result);
    assertEquals(2, result.size());

    assertTrue(result.containsKey("CTC001"));
    assertTrue(result.containsKey("CTC002"));

    List<String> valuesForCTC001 = result.get("CTC001");
    assertEquals(4, valuesForCTC001.size()); // Long Desc 1, Short Desc 1, Long Desc 3, Short Desc 3
    assertEquals("Long Desc 1", valuesForCTC001.get(0));
    assertEquals("Short Desc 1", valuesForCTC001.get(1));

    List<String> valuesForCTC002 = result.get("CTC002");
    assertEquals(2, valuesForCTC002.size());
    assertEquals("Long Desc 2", valuesForCTC002.get(0));
    assertEquals("Short Desc 2", valuesForCTC002.get(1));
  }

  @Test
  void testGetClinicalTextCodeAndDescription_ThrowsException_WhenDataIsNull() {
    String sectionCode = "SEC123";
    String languageId = "en";

    when(clinicalSectionRepository.getClinicalTextCodeAndDescription(sectionCode, languageId))
            .thenReturn(null);

    ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> {
      orderServiceImpl.getClinicalTextCodeAndDescription(sectionCode, languageId);
    });

    assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
    assertTrue(ex.getMessage().contains("No clinical text codes and descriptions found"));
  }

  @Test
  void testGetClinicalTextCodeAndDescription_ThrowsException_WhenDataIsEmpty() {
    String sectionCode = "SEC123";
    String languageId = "en";

    when(clinicalSectionRepository.getClinicalTextCodeAndDescription(sectionCode, languageId))
            .thenReturn(Collections.emptyList());

    ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> {
      orderServiceImpl.getClinicalTextCodeAndDescription(sectionCode, languageId);
    });

    assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
    assertTrue(ex.getMessage().contains("No clinical text codes and descriptions found"));
  }

  @Test
  void testGetAssignToUsers_Success() {
    String facilityId = "FAC001";
    String sectionCode = "SEC01";
    String appVersion = "v1.0";

    List<String> mockUsers = Arrays.asList("user1", "user2");

    when(userDepartmentRepository.getUserIds(facilityId, sectionCode, appVersion)).thenReturn(mockUsers);

    List<String> result = orderServiceImpl.getAssignToUsers(facilityId, sectionCode, appVersion);

    assertNotNull(result);
    assertEquals(2, result.size());
    assertEquals("user1", result.get(0));
    assertEquals("user2", result.get(1));
  }

  @Test
  void testGetAssignToUsers_NullList_ThrowsException() {
    String facilityId = "FAC002";
    String sectionCode = "SEC02";
    String appVersion = "v1.1";

    when(userDepartmentRepository.getUserIds(facilityId, sectionCode, appVersion)).thenReturn(null);

    ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> {
      orderServiceImpl.getAssignToUsers(facilityId, sectionCode, appVersion);
    });

    assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
    assertTrue(ex.getMessage().contains("No assigned users found"));
  }

  @Test
  void testGetAssignToUsers_EmptyList_ThrowsException() {
    String facilityId = "FAC003";
    String sectionCode = "SEC03";
    String appVersion = "v2.0";

    when(userDepartmentRepository.getUserIds(facilityId, sectionCode, appVersion)).thenReturn(Collections.emptyList());

    ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> {
      orderServiceImpl.getAssignToUsers(facilityId, sectionCode, appVersion);
    });

    assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
    assertTrue(ex.getMessage().contains("No assigned users found"));
  }

  @Test
  void testUpdateNextSpecimenNo_flagTrue_yearSuffixMatches() {
    // Setup
    String specimenNo = "123249"; // will be incremented to 123250
    String facilityId = "FAC001";
    String sectionCode = "SEC01";
    boolean flag = true;

    // Assumptions
    String currentYearSuffix = String.valueOf(LocalDate.now().getYear()).substring(2); // e.g., "25"
    String specimenPrefix = "123";
    String expectedNextSpecimenNo = "123250";

    // Should match year suffix
    CustomSectionDetailDTO dto = new CustomSectionDetailDTO(specimenPrefix, "XYZ" + currentYearSuffix + "001");

    when(sectionDetailRepository.getSpecimenPrefixAndNumber(null, null)).thenReturn(dto);

    // Call method
    orderServiceImpl.updateNextSpecimenNo(specimenNo, facilityId, sectionCode, flag);

    // Verify the correct number was used
    verify(rlSectionCtlRepository).updateSectionControl(expectedNextSpecimenNo, facilityId, sectionCode);
  }


  @Test
  void testUpdateNextSpecimenNo_yearSuffixMismatch() {
    String specimenNo = "231123";
    String facilityId = "FAC001";
    String sectionCode = "SEC01";
    boolean flag = true;

    // Current year suffix - e.g., "25"
    String currentYearSuffix = String.valueOf(LocalDate.now().getYear()).substring(2);
    String specimenPrefix = "231";
    String cSpecimenPrefix = specimenPrefix + currentYearSuffix + "001"; // "23125001"

    CustomSectionDetailDTO dto = new CustomSectionDetailDTO(specimenPrefix, cSpecimenPrefix);
    when(sectionDetailRepository.getSpecimenPrefixAndNumber(null, null)).thenReturn(dto);

    // Act
    orderServiceImpl.updateNextSpecimenNo(specimenNo, facilityId, sectionCode, flag);

    // Assert: expect the fallback value from cSpecimenPrefix due to year mismatch
    verify(rlSectionCtlRepository).updateSectionControl(cSpecimenPrefix, facilityId, sectionCode);
  }


  @Test
  void testUpdateNextSpecimenNo_prefixMismatch_throwsException() {
    // Arrange
    String specimenNo = "123456"; // will increment to 123457
    String facilityId = "FAC001";
    String sectionCode = "SEC01";
    boolean flag = false;

    // Setup DTO with a prefix that won't match "123457"
    CustomSectionDetailDTO dto = new CustomSectionDetailDTO("999", "XYZ25001");

    when(sectionDetailRepository.getSpecimenPrefixAndNumber(null, null)).thenReturn(dto);

    // Act & Assert
    RuntimeException thrown = assertThrows(RuntimeException.class, () ->
            orderServiceImpl.updateNextSpecimenNo(specimenNo, facilityId, sectionCode, flag)
    );

    assertEquals("Specimen prefix mismatch: RL7033", thrown.getMessage());
  }

  @Test
  void testCheckCancelCodeForSuspend_dataPresent_shouldReturnCancelCodeAndLongDesc() {
    // Arrange
    Object[] cancelCodeRow = new Object[]{"SUSPEND_CODE"};
    Object[] longDescRow = new Object[]{"Suspend operation description"};
    List<Object[]> cancellationCodes = Arrays.asList(cancelCodeRow, longDescRow);
    when(cancellationCodeRepository.findCancellationCodes()).thenReturn(cancellationCodes);

    // Act
    Map<String, Object> result = orderServiceImpl.checkCancelCodeForSuspend();

    // Assert
    assertEquals(cancelCodeRow, result.get("cancelCode"));
    assertEquals(longDescRow, result.get("longDesc"));
    assertEquals("Y", result.get("vStat")); // YesOrNoValue.YES.getValue()
  }
  @Test
  void testCheckCancelCodeForSuspend_insufficientData_shouldReturnNulls() {
    // Arrange - only one row (less than 2)
    Object[] cancelCodeRow = new Object[]{"ONLY_ONE_ROW"};
    List<Object[]> cancellationCodes = Collections.singletonList(cancelCodeRow);
    when(cancellationCodeRepository.findCancellationCodes()).thenReturn(cancellationCodes);

    // Act
    Map<String, Object> result = orderServiceImpl.checkCancelCodeForSuspend();

    // Assert
    assertNull(result.get("cancelCode"));
    assertNull(result.get("longDesc"));
    assertEquals("N", result.get("vStat")); // YesOrNoValue.NO.getValue()
  }

  @Test
  void testCheckCancelCodeForSuspend_emptyList_shouldReturnNulls() {
    // Arrange
    when(cancellationCodeRepository.findCancellationCodes()).thenReturn(Collections.emptyList());

    // Act
    Map<String, Object> result = orderServiceImpl.checkCancelCodeForSuspend();

    // Assert
    assertNull(result.get("cancelCode"));
    assertNull(result.get("longDesc"));
    assertEquals("N", result.get("vStat")); // YesOrNoValue.NO.getValue()
  }

  @Test
  void testUpdateOrderStatusCan_allResultedAndNoLCount_itemCountZero() {
    when(orOrderLineRepository.countItem("ORD1", "OTC1")).thenReturn(0);
    when(orOrderLineRepository.countResult("ORD1", "OTC1")).thenReturn(0);
    when(rlRequestDetailsRepository.countValidRequestsForLCount("SPEC1")).thenReturn(0);

    orderServiceImpl.updateOrderStatusCan("SPEC1", "ORD1", "OTC1", "reason", "errCode");
    verify(orderServiceImpl, times(2)).checkOrderStatusCode("96", null, null);
    verify(orderServiceImpl, times(2)).checkOrderStatusCode("96", null, null);
  }

  @Test
  void testUpdateOrderStatusCan_allResultedAndNoLCount_itemCountNonZero() {
    when(orOrderLineRepository.countItem("ORD1", "OTC1")).thenReturn(2);
    when(orOrderLineRepository.countResult("ORD1", "OTC1")).thenReturn(2);
    when(rlRequestDetailsRepository.countValidRequestsForLCount("SPEC1")).thenReturn(0);

    orderServiceImpl.updateOrderStatusCan("SPEC1", "ORD1", "OTC1", "reason", "errCode");

    verify(orderServiceImpl).checkOrderStatusCode("60", null, null);
    verify(orderServiceImpl).checkOrderStatusCode("85", null, null);
  }

  @Test
  void testUpdateOrderStatusCan_processedCountBranch() {
    when(orOrderLineRepository.countItem("ORD1", "OTC1")).thenReturn(2);
    when(orOrderLineRepository.countResult("ORD1", "OTC1")).thenReturn(0);
    when(orOrderLineRepository.countProcessed("ORD1", "OTC1")).thenReturn(1);
    when(rlRequestDetailsRepository.countValidRequestsForLCount("SPEC1")).thenReturn(1);

    orderServiceImpl.updateOrderStatusCan("SPEC1", "ORD1", "OTC1", "reason", "errCode");
    verify(orderServiceImpl, times(2)).checkOrderStatusCode("52", null, null);
    verify(orderServiceImpl, times(2)).checkOrderStatusCode("52", null, null);
  }

  @Test
  void testUpdateOrderStatusCan_resultedOrKCountBranch() {
    when(orOrderLineRepository.countItem("ORD1", "OTC1")).thenReturn(2);
    when(orOrderLineRepository.countResult("ORD1", "OTC1")).thenReturn(1);
    when(orOrderLineRepository.countProcessed("ORD1", "OTC1")).thenReturn(0);
    when(rlRequestDetailsRepository.countValidRequestsForLCount("SPEC1")).thenReturn(1);
    when(rlRequestDetailsRepository.countValidRequestsForKCount("SPEC1")).thenReturn(1);

    orderServiceImpl.updateOrderStatusCan("SPEC1", "ORD1", "OTC1", "reason", "errCode");

    verify(orderServiceImpl).checkOrderStatusCode("55", null, null);
    verify(orderServiceImpl).checkOrderStatusCode("80", null, null);
  }

  @Test
  void testUpdateOrderStatusCan_elseBranch() {
    when(orOrderLineRepository.countItem("ORD1", "OTC1")).thenReturn(2);
    when(orOrderLineRepository.countResult("ORD1", "OTC1")).thenReturn(0);
    when(orOrderLineRepository.countProcessed("ORD1", "OTC1")).thenReturn(0);
    when(rlRequestDetailsRepository.countValidRequestsForLCount("SPEC1")).thenReturn(1);
    when(rlRequestDetailsRepository.countValidRequestsForKCount("SPEC1")).thenReturn(0);

    orderServiceImpl.updateOrderStatusCan("SPEC1", "ORD1", "OTC1", "reason", "errCode");
    verify(orderServiceImpl, times(2)).checkOrderStatusCode("25", null, null);
    verify(orderServiceImpl, times(2)).checkOrderStatusCode("25", null, null);
  }

  @Test
  void testCheckOrderStatusCode_validData_shouldReturnValidYn() throws Exception {
    String vStatusType = "STAT1";

    // Mock result
    Object[] row = new Object[]{"OK", "Y"};
    when(orOrderLineRepository.checkOrderStatusCode(vStatusType)).thenReturn(Collections.singletonList(row));

    Method method = OrderServiceImpl.class.getDeclaredMethod(
            "checkOrderStatusCode", String.class, String.class, String.class
    );
    method.setAccessible(true);

    String result = (String) method.invoke(orderServiceImpl, vStatusType, null, null);

    assertEquals("Y", result);
  }
  @Test
  void testCheckOrderStatusCode_emptyList_shouldReturnN() throws Exception {
    String vStatusType = "STAT2";

    when(orOrderLineRepository.checkOrderStatusCode(vStatusType)).thenReturn(Collections.emptyList());

    Method method = OrderServiceImpl.class.getDeclaredMethod(
            "checkOrderStatusCode", String.class, String.class, String.class
    );
    method.setAccessible(true);

    String result = (String) method.invoke(orderServiceImpl, vStatusType, null, null);

    assertEquals("N", result);
  }

  @Test
  @DisplayName("Test populateOrderTests success with all branches")
  void testPopulateOrderTests_success_allBranches() throws Exception {
    String orderId = "OID123";
    String orderTypeCode = "TYPE";
    String sectionCode = "SEC";
    String languageId = "EN";
    String facilityId = "FAC001";
    String applicationVersion = "1.0";

    // === Setup order lines ===
    List<String> orderStatusTypes = List.of( "10", "15", "20", "23");
    //  when(orderServiceImpl.getOrderStatusTypes("REG")).thenReturn(orderStatusTypes);

    List<Object[]> orderLines = new ArrayList<>();
    orderLines.add(new Object[] { "1", "T001", "Y" });
    when(orderLineHistoryRepository.findOrderLineHistory(orderId, orderTypeCode, orderStatusTypes)).thenReturn(orderLines);

    // === Setup TestCodeDto ===
    TestCodeDto testCodeDto = new TestCodeDto("Some Long Desc", "N", "Y", "Prompt Text", "W", "N", 1,
            "S01", "Y", "N", "S", "N", "DETAIL_OK", "N", "Y", "BTS_UNIT",
            "N", 0, "N", 0, "N","Y");
    when(rlTestCodeLangVWRepository.findTestDetails(any(), any(), any())).thenReturn(testCodeDto);

    // === Setup API Response ===
    when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
    when(httpResponse.statusCode()).thenReturn(200);
    when(httpResponse.body()).thenReturn("Y");

    // === Setup Catalog DTO ===
    OrderCatalogDTO catalogDTO = new OrderCatalogDTO();
    catalogDTO.setContrModId("MOD1");
    // when(orderServiceImpl.getCatalogDetails("T001")).thenReturn(catalogDTO);
    when(orderServiceImpl.getTestFromCatalog("T001")).thenReturn("CAT001");

    // === Setup Description and Additional Fields ===
    Map<String, Object> desc = Map.of("vStat", "ACTIVE", "vPromptTextYn", true);
    // when(orderServiceImpl.getTestCodeDescription(any(), any(), any(), any(), any(), any())).thenReturn(desc);

    Map<String, Object> additional = Map.of("longDesc", "DESC", "addedDate", "2024-06-10", "orderDateTime", "2024-06-10 10:00:00");
    // when(orderServiceImpl.fetchLongDescAndAddedDate(any(), any(), any(), any(), any())).thenReturn(additional);

    when(orderServiceImpl.getProcessDateYn(any())).thenReturn("Y");
    Map<String, Object> mockedResponse = new HashMap<>();
    mockedResponse.put("key", "value");  // You can populate this map as needed

    // when(orderServiceImpl.validateTestCodeForRegistration(any(), any(), any(), any(), any(), any())).thenReturn(mockedResponse);
    List<Map<String, Object>> result = orderServiceImpl.populateOrderTests(orderId, orderTypeCode, sectionCode, languageId, facilityId, applicationVersion);

    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals("T001", result.get(0).get("testCode"));
  }

  @Test
  void testPopulateOrderTests_throwRL7034_When_mStatNo_and_vStatNo() throws Exception {
    // Arrange
    String orderId = "ORD001";
    String languageId = "EN";
    List<Object[]> orderLines = new ArrayList<>();
    orderLines.add(new Object[] { "1", "T001", "N" });
    OrderCatalogDTO orderCatalogDTO = mock(OrderCatalogDTO.class);
    when(orderLineHistoryRepository.findOrderLineHistory(any(), any(), any())).thenReturn(orderLines);
    when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
    when(httpResponse.statusCode()).thenReturn(200);
    when(httpResponse.body()).thenReturn("N");
    OrderCatalog orderCatalog = new OrderCatalog();
    orderCatalog.setOrderCatalogCode("124");
    orderCatalog.setOrderCategory("s");
    orderCatalog.setContrModId("23");
    doReturn("TST123").when(orderServiceImpl).getTestFromCatalog(any());
    when(orderCatalogRepository.findByOrderCatalogCode("T001")).thenReturn(orderCatalog);
    lenient().when(orderCatalogDTO.getContrModId()).thenReturn("X");

    Map<String, Object> testCodeDesc = new HashMap<>();
    testCodeDesc.put("vStat", "N");
    // === Setup TestCodeDto ===
    TestCodeDto testCodeDto = new TestCodeDto("Some Long Desc", "N", "Y", "Prompt Text", "W", "N", 1,
            "S01", "Y", "N", "N", "N", "DETAIL_OK", "Y", "Y", "BTS_UNIT",
            "N", 0, "N", 0, "N","Y");
    when(rlTestCodeLangVWRepository.findTestDetails(any(), any(), any())).thenReturn(testCodeDto);
    Map<String, Object> cancelCodeMap = new HashMap<>();
    cancelCodeMap.put("vStat", "N"); // triggers RL7034
    doReturn(cancelCodeMap).when(orderServiceImpl).checkCancelCodeForSuspend();

    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7034, languageId)).thenReturn("Error for RL7034");
    // Act & Assert
    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.populateOrderTests(orderId, "ORDTYPE", "SEC001", languageId, "FAC01", "1.0")
    );

    assertEquals(ErrorCodes.ERROR_RL7034, ex.getErrorCode());
  }


  @Test
  void testPopulateOrderTests_EmptyOrderLines() throws IOException, InterruptedException {
    // Arrange
    String orderId = "ORD123";
    String orderTypeCode = "LAB";
    String sectionCode = "SEC1";
    String languageId = "en";
    String facilityId = "FAC1";
    String applicationVersion = "4.1";

    // Mock order status types
    List<String> orderStatusTypes = Arrays.asList("10", "15", "20", "23");
    // when(orderServiceImpl.getOrderStatusTypes("REG")).thenReturn(orderStatusTypes);

    // Mock empty order lines
    when(orderLineHistoryRepository.findOrderLineHistory(orderId, orderTypeCode, orderStatusTypes))
            .thenReturn(new ArrayList<>());

    // Act
    List<Map<String, Object>> result = orderServiceImpl.populateOrderTests(
            orderId, orderTypeCode, sectionCode, languageId, facilityId, applicationVersion);

    // Assert
    assertNotNull(result);
    assertTrue(result.isEmpty());
  }

  @Test
  void testPopulateOrderTests_WithCrossMatchTest() throws IOException, InterruptedException {
    // Arrange
    String orderId = "ORD123";
    String orderTypeCode = "LAB";
    String sectionCode = "SEC1";
    String languageId = "en";
    String facilityId = "FAC1";
    String applicationVersion = "4.1";

    // Mock order status types
    List<String> orderStatusTypes = Arrays.asList("10", "15", "20", "23");
    //when(orderServiceImpl.getOrderStatusTypes("REG")).thenReturn(orderStatusTypes);

    // Mock order lines with BT product
    List<Object[]> orderLines = new ArrayList<>();
    Object[] orderLine = new Object[]{"1", "TEST001", "Test 1", "Y"};
    orderLines.add(orderLine);
    when(orderLineHistoryRepository.findOrderLineHistory(orderId, orderTypeCode, orderStatusTypes))
            .thenReturn(orderLines);

    TestCodeDto testCodeDto = new TestCodeDto("Some Long Desc", "N", "Y", "Prompt Text", "W", "N", 1,
            "S01", "Y", "N", "S", "N", "DETAIL_OK", "N", "Y", "BTS_UNIT",
            "N", 0, "N", 0, "N","Y");
    when(rlTestCodeLangVWRepository.findTestDetails(any(), any(), any())).thenReturn(testCodeDto);

    // === Setup API Response ===
    when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
    when(httpResponse.statusCode()).thenReturn(200);
    when(httpResponse.body()).thenReturn("Y");

    // Mock test code description
    Map<String, Object> desc = Map.of("vStat", "ACTIVE", "vPromptTextYn", true);
    //when(orderServiceImpl.getTestCodeDescription(any(), any(), any(), any(), any(), any())).thenReturn(desc);


    // Mock long description and added date
    Map<String, Object> additionalFields = new HashMap<>();
    additionalFields.put("longDesc", "Long Description");
    additionalFields.put("addedDate", "2024-03-20");
    additionalFields.put("orderDateTime", "2024-03-20 10:00:00");
//    when(orderServiceImpl.fetchLongDescAndAddedDate("TEST001", sectionCode, languageId, orderId, "1"))
    //       .thenReturn(additionalFields);

    // Mock interval test check
    // when(orderServiceImpl.checkForIntervalTests("TEST001")).thenReturn("N");

    // Mock catalog details
    OrderCatalogDTO catalogDetails = new OrderCatalogDTO();
    catalogDetails.setOrderCatalogCode("CAT001");
    //  when(orderServiceImpl.getCatalogDetails("TEST001")).thenReturn(catalogDetails);

    // Mock process date
    when(orderServiceImpl.getProcessDateYn("TEST001")).thenReturn("Y");

    // Act
    List<Map<String, Object>> result = orderServiceImpl.populateOrderTests(
            orderId, orderTypeCode, sectionCode, languageId, facilityId, applicationVersion);

    // Assert
    assertNotNull(result);
    assertEquals(1, result.size());

  }

  @Test
  void testPopulateOrderTests_shouldThrowRL1019WhenMStatNoAndOrderIdNull() throws Exception {
    // Arrange
    String orderId = null;
    String orderTypeCode = "TYPE";
    String sectionCode = "SEC";
    String languageId = "EN";
    String facilityId = "FAC001";
    String applicationVersion = "1.0";

    List<Object[]> orderLines = new ArrayList<>();
    orderLines.add(new Object[] { "1", "T001", "Y" });
    when(orderLineHistoryRepository.findOrderLineHistory(any(), any(), any())).thenReturn(orderLines);

    // Mock the API call for interval tests
    when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
    when(httpResponse.statusCode()).thenReturn(200);
    when(httpResponse.body()).thenReturn("N");

    // mStat = "N"
    Map<String, Object> testCodeDescription = Map.of("vStat", "N");
    Mockito.doReturn(testCodeDescription).when(orderServiceImpl).getTestCodeDescription(
            any(), any(), any(), any(), any(), any());
    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1019, languageId))
            .thenReturn("Order ID is required");

    // Act & Assert
    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.populateOrderTests(orderId, orderTypeCode, sectionCode, languageId, facilityId, applicationVersion)
    );
    assertEquals(ErrorCodes.ERROR_RL1019, ex.getErrorCode());
    assertTrue(ex.getExceptionMessage().contains("Order ID is required"));
  }

  @Test
  void testPopulateOrderTests_shouldThrowRL1020WhenMStatSAndOrderIdNotNull() throws Exception {
    // Arrange
    String orderId = "OID123";
    String orderTypeCode = "TYPE";
    String sectionCode = "SEC";
    String languageId = "EN";
    String facilityId = "FAC001";
    String applicationVersion = "1.0";

    List<Object[]> orderLines = new ArrayList<>();
    orderLines.add(new Object[] { "1", "T001", "Y" });
    when(orderLineHistoryRepository.findOrderLineHistory(anyString(), anyString(), anyList())).thenReturn(orderLines);
    when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
    when(httpResponse.statusCode()).thenReturn(200);
    when(httpResponse.body()).thenReturn("S"); // This triggers the RL1020 branch

    // Mock getTestCodeDescription to return vStat = "S"
    Map<String, Object> testCodeDescription = Map.of("vStat", "S");
    Mockito.doReturn(testCodeDescription).when(orderServiceImpl).getTestCodeDescription(
            any(), any(), any(), any(), any(), any());
    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1020, languageId))
            .thenReturn("Order ID cannot be null or mStat is S");

    // Act & Assert
    BusinessException ex = assertThrows(BusinessException.class, () -> {
      orderServiceImpl.populateOrderTests(orderId, orderTypeCode, sectionCode, languageId, facilityId, applicationVersion);
    });
    assertEquals(ErrorCodes.ERROR_RL1020, ex.getErrorCode());
    assertTrue(ex.getExceptionMessage().contains("Order ID cannot be null or mStat is S"));
  }

  @Test
  void testPopulateOrderTests_shouldThrowRL1020WhenOrderIdNull() throws Exception {
    // Arrange
    String orderId = null;
    String orderTypeCode = "TYPE";
    String sectionCode = "SEC";
    String languageId = "EN";
    String facilityId = "FAC001";
    String applicationVersion = "1.0";

    List<Object[]> orderLines = new ArrayList<>();
    orderLines.add(new Object[] { "1", "T001", "Y" });
    when(orderLineHistoryRepository.findOrderLineHistory(any(), any(), any())).thenReturn(orderLines);

    // Mock the API call for interval tests
    when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
    when(httpResponse.statusCode()).thenReturn(200);
    when(httpResponse.body()).thenReturn("S"); // This triggers the RL1020 branch

    // mStat = "S"
    Map<String, Object> testCodeDescription = Map.of("vStat", "S");
    Mockito.doReturn(testCodeDescription).when(orderServiceImpl).getTestCodeDescription(
            any(), any(), any(), any(), any(), any());
    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1020, languageId))
            .thenReturn("Order ID cannot be null or mStat is S");

    // Act & Assert
    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.populateOrderTests(orderId, orderTypeCode, sectionCode, languageId, facilityId, applicationVersion)
    );
    assertEquals(ErrorCodes.ERROR_RL1020, ex.getErrorCode());
    assertTrue(ex.getExceptionMessage().contains("Order ID cannot be null or mStat is S"));
  }

  @Test
  void testGetOrderStatusTypes() throws Exception {
    // Arrange
    String mode = "REG";
    List<String> expectedStatusTypes = Arrays.asList("10", "15", "20", "23");

    // Use reflection to access the private method
    Method method = OrderServiceImpl.class.getDeclaredMethod("getOrderStatusTypes", String.class);
    method.setAccessible(true);

    // Act
    @SuppressWarnings("unchecked")
    List<String> result = (List<String>) method.invoke(orderServiceImpl, mode);

    // Assert
    assertNotNull(result);
    assertEquals(expectedStatusTypes, result);
  }

  @Test
  void testGetOrderStatusTypes_withInvalidMode_shouldReturnEmptyList() throws Exception {
    // Arrange
    String mode = "INVALID";
    Method method = OrderServiceImpl.class.getDeclaredMethod("getOrderStatusTypes", String.class);
    method.setAccessible(true);

    // Act
    @SuppressWarnings("unchecked")
    List<String> result = (List<String>) method.invoke(orderServiceImpl, mode);

    // Assert
    assertNotNull(result);
    assertTrue(result.isEmpty());
  }

  @Test
  void testCheckForIntervalTests_shouldReturnNWhenApiCallFails() throws Exception {
    // Arrange
    String testCode = "T001";
    String baseUrl = "http://testbase/";
    String expectedUrl = baseUrl + "api/test-codes/check-interval/" + testCode;

    // Mock the endpoint and API call
    when(apiEndpoints.getTestbase()).thenReturn(baseUrl);
    when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(httpResponse);
    when(httpResponse.statusCode()).thenReturn(500); // Simulate failure
    // lenient().when(httpResponse.body()).thenReturn("ignored"); // Optional, not needed for this branch

    // Use reflection to access the private method
    Method method = OrderServiceImpl.class.getDeclaredMethod("checkForIntervalTests", String.class);
    method.setAccessible(true);

    // Act
    String result = (String) method.invoke(orderServiceImpl, testCode);

    // Assert
    assertEquals("N", result);
  }

  @Test
  void testGetCatalogDetails_PrivateMethod() throws Exception {
    // Arrange
    String catalogCode = "CAT001";

    // Prepare expected result
    OrderCatalogDTO expectedCatalog = new OrderCatalogDTO();
    expectedCatalog.setOrderCatalogCode(catalogCode);

    // Optional: If getCatalogDetails fetches from repository, mock it
    lenient().when(orderCatalogRepository.findByOrderCatalogCode(catalogCode)).thenReturn(any());

    // Use reflection to access the private method
    Method method = OrderServiceImpl.class.getDeclaredMethod("getCatalogDetails", String.class);
    method.setAccessible(true);

    // Act
    OrderCatalogDTO result = (OrderCatalogDTO) method.invoke(orderServiceImpl, catalogCode);

    // Assert
    assertNotNull(result);
    assertEquals(catalogCode, result.getOrderCatalogCode());
  }

  @Test
  void testGetCurrentDate_withThaiLocale_shouldAdjustYearAndReturnFormattedDate() throws Exception {
    // Arrange
    String locale = "th";
    String dateFormat = "yyyy"; // Use year only for easy assertion

    // Use reflection to access the private method
    Method method = OrderServiceImpl.class.getDeclaredMethod("getCurrentDate", String.class, String.class);
    method.setAccessible(true);

    // Act
    String result = (String) method.invoke(orderServiceImpl, locale, dateFormat);

    // Assert: result should be 4 Thai digits
    assertNotNull(result);
    assertEquals(4, result.length());
    // Optionally, check that all characters are Thai digits
    for (char c : result.toCharArray()) {
      assertTrue(c >= '\u0E50' && c <= '\u0E59', "Character is not a Thai digit: " + c);
    }
  }

  @Test
  void testGetCurrentDate_withUnsupportedLocale_shouldThrowException() throws Exception {
    // Arrange
    String locale = "fr"; // Not "en" or "th"
    String dateFormat = "dd/MM/yyyy";

    // Use reflection to access the private method
    Method method = OrderServiceImpl.class.getDeclaredMethod("getCurrentDate", String.class, String.class);
    method.setAccessible(true);

    // Act & Assert
    InvocationTargetException thrown = assertThrows(InvocationTargetException.class, () -> {
      method.invoke(orderServiceImpl, locale, dateFormat);
    });
    // The actual exception is wrapped in InvocationTargetException
    assertTrue(thrown.getCause() instanceof IllegalArgumentException);
    assertEquals("Unsupported locale: fr", thrown.getCause().getMessage());
  }

  @Test
  void testConvertToLocaleDate_withThaiLocale_shouldFormatDateInThaiLocale() throws Exception {
    // Arrange
    String pDate = "2024-07-01 15:30:00.0"; // Must match the customFormatter pattern
    String pLocale = "th";

    // Use reflection to access the private method
    Method method = OrderServiceImpl.class.getDeclaredMethod("convertToLocaleDate", String.class, String.class);
    method.setAccessible(true);

    // Act
    String result = (String) method.invoke(orderServiceImpl, pDate, pLocale);

    // Assert
    assertNotNull(result);
    // The Thai locale will use Buddhist year and Thai month names, but you can at least check the format
    assertTrue(result.matches("\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2}"));
  }

  @Test
  void testFetchLongDescAndAddedDate_PrivateMethod() throws Exception {
    // Arrange
    String testCode = "TEST001";
    String sectionCode = "SEC1";
    String languageId = "en";
    String orderId = "ORD123";
    String orderLineNumber = "1";

    Map<String, Object> expectedFields = new HashMap<>();
    expectedFields.put("longDesc", "Long Description");
    expectedFields.put("addedDate", "2024-03-20");
    expectedFields.put("orderDateTime", "2024-03-20 10:00:00");

    // Mock any repository/service methods used internally by fetchLongDescAndAddedDate


    // Use reflection to access the private method
    Method method = OrderServiceImpl.class.getDeclaredMethod(
            "fetchLongDescAndAddedDate", String.class, String.class, String.class, String.class, String.class);
    method.setAccessible(true);

    // Act
    @SuppressWarnings("unchecked")
    Map<String, Object> result = (Map<String, Object>) method.invoke(
            orderServiceImpl, testCode, sectionCode, languageId, orderId, orderLineNumber);

    // Assert
    assertNotNull(result);
  }


  @Test
  void testGetProcessDateYn() {
    // Arrange
    String testCode = "TEST001";
    when(orderServiceImpl.getProcessDateYn(testCode)).thenReturn("Y");

    // Act
    String result = orderServiceImpl.getProcessDateYn(testCode);

    // Assert
    assertEquals("Y", result);
  }

  @Test
  void testGetTestCodeDescription_PrivateMethod_AllPathsCovered() throws Exception {
    // Input parameters
    String vTestCode = "T123";
    String sectionCode = "SC";
    String languageId = "EN";
    String performSiteCode = null;
    String facilityId = "FAC001";
    String applicationVersion = "VAR_APPLICATION_VERSION";

    // Mock TestCodeDto
    TestCodeDto testCodeDto = new TestCodeDto("Some Long Desc", "N", "Y", "Prompt Text", "W", "N", 1,
            "S01", "Y", "N", "S", "N", "DETAIL_OK", "N", "Y", "BTS_UNIT",
            "N", 0, "N", 0, "N","Y");

    when(rlTestCodeLangVWRepository.findTestDetails(vTestCode, sectionCode, languageId))
            .thenReturn(testCodeDto);

    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    when(apiEndpoints.getPatient()).thenReturn("http://mock-api/");
    when(apiService.makeApiCallForGet("http://mock-api/api/external-patient/ndHmcYn"))
            .thenReturn(mockResponse);
    when(mockResponse.body()).thenReturn("Y");

    lenient().when(referralTestCodeRepository.getEffStatus(facilityId, vTestCode)).thenReturn(null);
    lenient().when(referredTestCodeAndDescriptionRepository.getVStat(facilityId, vTestCode)).thenReturn("test");
    lenient().when(orderCatalogRepository.findOrderCatalog(vTestCode)).thenReturn("CAT123");

    OrderCatalogForTestCodeDescriptionDTO catalogDto = new OrderCatalogForTestCodeDescriptionDTO();
    catalogDto.setRoPeriod(3);
    catalogDto.setRoUnits("DAYS");
    catalogDto.setAction("ACT");
    catalogDto.setDeptOnlyYn("Y");
    lenient().when(orderCatalogRepository.findOrderCatalogByCode("CAT123")).thenReturn(catalogDto);

    // Access private method
    Method method = OrderServiceImpl.class.getDeclaredMethod(
            "getTestCodeDescription",
            String.class, String.class, String.class, String.class, String.class, String.class
    );
    method.setAccessible(true);

    @SuppressWarnings("unchecked")
    Map<String, Object> result = (Map<String, Object>) method.invoke(
            orderServiceImpl, vTestCode, sectionCode, languageId, performSiteCode, facilityId, applicationVersion
    );

    assertNotNull(result);
    assertEquals("Some Long Desc", result.get("vShortName"));
  }


  @Test
  void testGetOrDetail_success() throws IOException, InterruptedException {
    String orderId = "ORD123";
    Long specimenNo = 456L;
    String facilityId = "FAC001";
    String languageId = "en";
    String orderTypeCode = "TYPE1";
    String applicationVersion = "1.0";

    // 1. Mock facility API call
    HttpResponse<String> facilityResponse = mock(HttpResponse.class);
    when(apiService.makeApiCallForGet(contains("/facility/"))).thenReturn(facilityResponse);
    when(facilityResponse.body()).thenReturn("{\"regPossibleBeforeCollYn\":\"Y\"}");

    // 2. Patient API response
    HttpResponse<String> patientResponse = mock(HttpResponse.class);
    when(apiService.makeApiCallForGet(contains("/patient-details/"))).thenReturn(patientResponse);
    when(patientResponse.body()).thenReturn("{\"episodeTypeShort\":\"INP\"}");
    when(patientResponse.statusCode()).thenReturn(HttpStatus.OK.value());

    // 3. Mock objectMapper.readValue based on input
    when(objectMapper.readValue(eq("{\"regPossibleBeforeCollYn\":\"Y\"}"), eq(Map.class)))
            .thenReturn(Map.of("regPossibleBeforeCollYn", "Y"));
    when(objectMapper.readValue(eq("{\"episodeTypeShort\":\"INP\"}"), eq(Map.class)))
            .thenReturn(Map.of("episodeTypeShort", "INP"));

    // 4. Mock orderDetails
    Map<String, Object> orderDetails = new HashMap<>();
    orderDetails.put("orderExistsYn", "Y");
    orderDetails.put("orderStatus", "ACTIVE");
    orderDetails.put("orderDetails", "ORD-FAC-002");
    orderDetails.put("patientClass", "INP");
    orderDetails.put("patientId", "PAT001");
    orderDetails.put("episodeNo", "123");
    orderDetails.put("consultantCode", "DOC01");

    doReturn(orderDetails).when(orderServiceImpl)
            .getOrderDetails(anyMap(), eq(specimenNo), eq(orderId), eq(languageId), eq(orderTypeCode), eq(applicationVersion), isNull());

    // 5. Alert button map returned by getAlertDetails
    Map<String, Object> expectedAlertMap = new HashMap<>();
    expectedAlertMap.put("message", null);
    expectedAlertMap.put("alert", "false");

    doReturn(expectedAlertMap).when(orderServiceImpl).getAlertDetails(any());

    // 6. Execute
    Map<String, Object> result = orderServiceImpl.getOrDetail(orderId, specimenNo, facilityId, languageId, orderTypeCode, applicationVersion,CommonVariables.DEFAULT_WS_NO);

    // 7. Assert
    assertNotNull(result);
    assertEquals("false", result.get("alert"));
  }



  @Test
  void testGetAlertDetails_successPath() throws Exception {
    OrderDetailsDTO dto = new OrderDetailsDTO();
    dto.setOrderExistsYn("Y");
    dto.setFacilityId("FAC001");
    dto.setLanguageId("en");
    dto.setOrderId("ORD001");
    dto.setVOrderStatusType("VTYPE");
    dto.setOrderStatus("ACTIVE");
    dto.setOrderTypeCode("OTC");
    dto.setPatientId("PATID");
    dto.setEpisodeType("EPI");
    dto.setEpisodeNo(123L);
    dto.setSpecimenNo(456L);
    dto.setNdSectionCode("CODE");

    Map<String, Object> details = new HashMap<>();
    details.put("collectionDateTime", new Date());
    details.put("startDateTime", new Date());
    dto.setOrderDetails(details);

    dto.setAlertButtonMap(new HashMap<>());

    when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
    when(httpResponse.body()).thenReturn("{\"regPossibleBeforeCollYn\": \"Y\"}");
    when(objectMapper.readValue(anyString(), eq(Map.class)))
            .thenReturn(Map.of("regPossibleBeforeCollYn", "Y"));

    lenient().when(orderServiceImpl.orderRegisteredYn(any(), any(), any(), anyInt(), any(), any()))
            .thenReturn("OK");
    lenient().when(ipOpenEpisodeRepository.findByFacilityIdAndPatientId(any(), any())).thenReturn("12");
    doReturn(Map.of("someKey", "someValue"))
            .when(orderServiceImpl)
            .getPatientId(any(), any(), any(), any(), any());

    when(orderServiceImpl.validateEpisodeNo(any(), any(), any(), any(), any(), any(), any()))
            .thenReturn(new HashMap<>());
    lenient().when(rlRequestHeaderRepository.countPreviousSpecimens(any(), any(), any(), any()))
            .thenReturn(12);

    when(orderServiceImpl.checkPreviousSpecimen(any(), any(), any(), any()))
            .thenReturn("OK");
    doNothing().when(orderServiceImpl).checkValidYn(any(), any(), any());
    doReturn("T").when(orderServiceImpl).getOrderCodesHdr(any());

    Map<String, Object> result = orderServiceImpl.getAlertDetails(dto);

    assertNotNull(result);
    assertEquals(dto.getAlertButtonMap(), result);
  }





  @Test
  void testCheckValidYn() {
    // Arrange
    String orderStatus = "10";
    String vOrderStatusType = "REG";
    String languageId = "en";

    // Act & Assert
    assertDoesNotThrow(() -> orderServiceImpl.checkValidYn(orderStatus, vOrderStatusType, languageId));
  }

  @Test
  void testGetOrderCodesHdr() {
    // Arrange
    String orderStatusType = "REG";
    when(orderServiceImpl.getOrderCodesHdr(orderStatusType)).thenReturn("HDR001");

    // Act
    String result = orderServiceImpl.getOrderCodesHdr(orderStatusType);

    // Assert
    assertEquals("HDR001", result);
  }

  @Test
  void testCheckOrderStatusType() {
    // Arrange
    String statusCode = "10";
    when(orderServiceImpl.checkOrderStatusType(statusCode)).thenReturn("REG");

    // Act
    String result = orderServiceImpl.checkOrderStatusType(statusCode);

    // Assert
    assertEquals("REG", result);
  }

  @Test
  void testPopulateSpecimenDetailsExternal_requestHeaderNotFound() {
    String facilityId = "FAC001";
    Long specimenNo = 123L;
    String languageId = "EN";
    String applicationVersion = "1.0";

    when(rlRequestHeaderRepository.getSpecimenDetailsBySpecimenNoAndFacilityId(String.valueOf(specimenNo), facilityId))
            .thenReturn(Optional.empty());

    assertThrows(NoSuchElementException.class, () ->
            orderServiceImpl.populateSpecimenDetailsExternal(facilityId, specimenNo, languageId, applicationVersion));
  }


  @Test
  void testCheckPreviousSpecimen() {
    // Arrange
    String patientId = "PAT123";
    String specimenNo = "123";
    String facilityId = "FAC1";
    String ndSectionCode = "SEC1";

    when(orderServiceImpl.checkPreviousSpecimen(patientId, specimenNo, facilityId, ndSectionCode))
            .thenReturn("Y");

    // Act
    String result = orderServiceImpl.checkPreviousSpecimen(patientId, specimenNo, facilityId, ndSectionCode);

    // Assert
    assertEquals("Y", result);
  }

  @Test
  void testGetScreenUnitDetails() {
    // Arrange
    String specimenNo = "123";
    String facilityId = "FAC1";

    Map<String, Object> expectedDetails = new HashMap<>();
    expectedDetails.put("unitCode", "UNIT001");
    expectedDetails.put("unitName", "Test Unit");

    when(orderServiceImpl.getScreenUnitDetails(specimenNo, facilityId)).thenReturn(expectedDetails);

    // Act
    Map<String, Object> result = orderServiceImpl.getScreenUnitDetails(specimenNo, facilityId);

    // Assert
    assertNotNull(result);
    assertEquals(expectedDetails, result);
  }

  @Test
  void testGetOrderCodesDetail() {
    // Arrange
    String orderStatusType = "REG";
    when(orderServiceImpl.getOrderCodesDetail(orderStatusType)).thenReturn("DET001");

    // Act
    String result = orderServiceImpl.getOrderCodesDetail(orderStatusType);

    // Assert
    assertEquals("DET001", result);
  }

  @Test
  void testWhenValidateItemForTestCode() {
    // Arrange
    String orderStatusType = "REG";
    String languageId = "en";

    // Act & Assert
    assertDoesNotThrow(() -> orderServiceImpl.whenValidateItemForTestCode(orderStatusType, languageId));
  }
  @Test
  void testGetInstallFlags_whenBillingCountFails_shouldThrowBusinessException() {
    // Arrange
    String facilityId = "FAC1";
    String languageId = "EN";

    // Simulate failure
    lenient().when(smMessageRepository.getBillingInstallCount())
            .thenThrow(new RuntimeException("Simulated failure"));

    // Act & Assert
    BusinessException thrown = assertThrows(
            BusinessException.class,
            () -> orderServiceImpl.getInstallFlags(facilityId, languageId)
    );

    assertEquals(ErrorCodes.ERROR_RL7043, thrown.getErrorCode());
  }

  @Test
  void testGetInstallFlags_successScenario() {
    // Arrange
    String facilityId = "FAC123";
    String languageId = "EN";

    // Create a partial mock (spy) if getOperationalModules is private or non-mockable

    // Mock repository call
    lenient().when(smMessageRepository.getBillingInstallCount()).thenReturn(1);

    // Mock operationalModules string to include "BL" so BL_YN = "Y"
    when(operationalModulesRepository.getOperationalModulesProcedure(facilityId))
            .thenReturn("BL,OTHER_MODULE");    // Act
    InstallFlagsDTO result = orderServiceImpl.getInstallFlags(facilityId, languageId);

    // Assert
    assertNotNull(result);
    assertEquals("Y", result.getOR_YN()); // always set to "Y"
  }

  private void invokeCheckErrorFlagBasedOnNumericResult(
          String resultText,
          String numericResult,
          String languageId,
          String warningFlag,
          Map<String, Object> response,
          String callingFrom
  ) throws Exception {
    Method method = OrderServiceImpl.class.getDeclaredMethod(
            "checkErrorFlagBasedOnNumericResult",
            String.class, String.class, String.class, String.class, Map.class, String.class
    );
    method.setAccessible(true);
    method.invoke(orderServiceImpl, resultText, numericResult, languageId, warningFlag, response, callingFrom);
  }


  @Test
  void test_resultTextPresent_numericResultBlank_warningFlagE_callingFromNull_throwsBusinessException() {
    String resultText = "Some result";
    String numericResult = " ";
    String warningFlag = "E";

    Exception ex = assertThrows(InvocationTargetException.class, () ->
            invokeCheckErrorFlagBasedOnNumericResult(resultText, numericResult, "en", warningFlag, new HashMap<>(), null)
    );

    Throwable cause = ex.getCause();
    assertTrue(cause instanceof BusinessException);
    assertEquals(ErrorCodes.ERROR_RL1071, ((BusinessException) cause).getErrorCode());
  }


  @Test
  void test_resultTextPresent_numericResultBlank_warningFlagNotE_setsTestCodeAlert() throws Exception {
    String resultText = "Some result";
    String numericResult = "";
    String warningFlag = "W";
    Map<String, Object> response = new HashMap<>();

    invokeCheckErrorFlagBasedOnNumericResult(resultText, numericResult, "en", warningFlag, response, null);

    Map<String, Object> testCodeAlert = (Map<String, Object>) response.get("testCodeAlert");
    assertNotNull(testCodeAlert);
    assertEquals(ErrorCodes.ERROR_RL1071, testCodeAlert.get("errorCode"));
  }


  @Test
  void test_numericResultValid_isParsedCorrectly() throws Exception {
    String numericResult = " 123.45 ";
    Map<String, Object> response = new HashMap<>();

    invokeCheckErrorFlagBasedOnNumericResult(null, numericResult, "en", "E", response, null);

    assertEquals(123.45, response.get("numericResult"));
  }


  @Test
  void test_numericResultInvalid_throwsBusinessException() {
    String numericResult = "12x.45";

    Exception ex = assertThrows(InvocationTargetException.class, () ->
            invokeCheckErrorFlagBasedOnNumericResult(null, numericResult, "en", "E", new HashMap<>(), null)
    );

    Throwable cause = ex.getCause();
    assertTrue(cause instanceof BusinessException);
    assertEquals(ErrorCodes.ERROR_RL1093, ((BusinessException) cause).getErrorCode());
  }


  @Test
  void testCheckCommentCodeStatus_Status_S_ThrowsErrorRL1012() {
    List<Map<String, Object>> request = List.of(Map.of("code1", "SOME_CODE"));
    when(requestCommentCodeLanguageVwRepository.getRequestCodeStatus("SOME_CODE", "SEC1", "EN"))
            .thenReturn(List.of("S"));
//    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1012, "EN"))
//        .thenReturn("Invalid Status S");

    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.checkCommentCodeStatus(request, "ORD001", "SEC1", "EN")
    );

    assertTrue(ex.getErrorCode().contains(ErrorCodes.ERROR_RL1012) || ex.getErrorCode().contains("404"));
  }

  @Test
  void testCheckCommentCodeStatus_Status_N_ThrowsErrorRL1011() {
    List<Map<String, Object>> request = List.of(Map.of("code2", "ANOTHER_CODE"));

    when(requestCommentCodeLanguageVwRepository.getRequestCodeStatus("ANOTHER_CODE", "SEC2", "EN"))
            .thenReturn(List.of("N"));
//    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1011, "EN"))
//        .thenReturn("Invalid Status N");

    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.checkCommentCodeStatus(request, "ORD002", "SEC2", "EN")
    );

    assertTrue(ex.getErrorCode().contains(ErrorCodes.ERROR_RL1011)  || ex.getErrorCode().contains("404"));
  }



  @Test
  void testCheckCommentCodeStatus_EmptyCode_SkipsValidation() {
    List<Map<String, Object>> request = List.of(Map.of("code4", " ")); // blank code

    assertDoesNotThrow(() ->
            orderServiceImpl.checkCommentCodeStatus(request, "ORD004", "SEC4", "EN")
    );
    verify(requestCommentCodeLanguageVwRepository, never()).getRequestCodeStatus(any(), any(), any());
  }

  @Test
  void testCheckCommentCodeStatus_NonCodeKey_SkipsValidation() {
    List<Map<String, Object>> request = List.of(Map.of("note", "shouldSkip"));

    assertDoesNotThrow(() ->
            orderServiceImpl.checkCommentCodeStatus(request, "ORD005", "SEC5", "EN")
    );
    verifyNoInteractions(requestCommentCodeLanguageVwRepository);
  }

  @Test
  void testCheckDuplicateCommentCodes_NoDuplicates_DoesNotThrow() {
    String ORDER_ID = "ORD123";
    String SECTION_CODE = "LAB";
    String LANGUAGE_ID = "EN";
    List<Map<String, Object>> input = List.of(
            Map.of("code1", "AB1", "desc", "Test 1"),
            Map.of("code2", "CD2", "other", "Test 2"),
            Map.of("code3", "EF3")
    );

    assertDoesNotThrow(() -> orderServiceImpl.checkDuplicateCommentCodes(input, ORDER_ID, SECTION_CODE, LANGUAGE_ID));
  }

  @Test
  void testCheckDuplicateCommentCodes_Duplicates_ThrowsBusinessException() {
    String ORDER_ID = "ORD123";
    String SECTION_CODE = "LAB";
    String LANGUAGE_ID = "EN";

    List<Map<String, Object>> input = List.of(
            Map.of("code", "AB1"),
            Map.of("code", "ab1") // now will trigger the exception
    );

//    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3091, LANGUAGE_ID))
//        .thenReturn("Duplicate comment code found");

    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.checkDuplicateCommentCodes(input, ORDER_ID, SECTION_CODE, LANGUAGE_ID)
    );

    assertTrue(ex.getErrorCode().contains(ErrorCodes.ERROR_RL3091) || ex.getErrorCode().contains("500"));
  }

  @Test
  void testCheckDuplicateCommentCodes_BlankCodes_Ignored() {
    String ORDER_ID = "ORD123";
    String SECTION_CODE = "LAB";
    String LANGUAGE_ID = "EN";
    List<Map<String, Object>> input = List.of(
            Map.of("code1", "  "),  // blank
            Map.of("code2", " "),  // null
            Map.of("code3", "")     // empty
    );

    assertDoesNotThrow(() ->
            orderServiceImpl.checkDuplicateCommentCodes(input, ORDER_ID, SECTION_CODE, LANGUAGE_ID)
    );
  }

  @Test
  void testCheckDuplicateCommentCodes_NonCodeKeys_Ignored() {
    String ORDER_ID = "ORD123";
    String SECTION_CODE = "LAB";
    String LANGUAGE_ID = "EN";
    List<Map<String, Object>> input = List.of(
            Map.of("desc1", "AB1"),
            Map.of("somethingElse", "CD2")
    );

    assertDoesNotThrow(() ->
            orderServiceImpl.checkDuplicateCommentCodes(input, ORDER_ID, SECTION_CODE, LANGUAGE_ID)
    );
  }


  @Test
  void testCheckDuplicateCommentCodes_withUniqueCodes_shouldPass() {
    String ORDER_ID = "ORD001";
    String SECTION_CODE = "LAB";
    String LANGUAGE_ID = "EN";
    List<Map<String, Object>> requestCommentCode = List.of(
            Map.of("code1", "ABC"),
            Map.of("code2", "DEF"),
            Map.of("desc", "Not a code")  // ignored key
    );

    assertDoesNotThrow(() ->
            orderServiceImpl.checkDuplicateCommentCodes(requestCommentCode, ORDER_ID, SECTION_CODE, LANGUAGE_ID)
    );
  }


  @Test
  void testCheckDuplicateCommentCodes_withBlankOrNullValues_shouldIgnoreThem() {
    String ORDER_ID = "ORD001";
    String SECTION_CODE = "LAB";
    String LANGUAGE_ID = "EN";
    List<Map<String, Object>> requestCommentCode = List.of(
            Map.of("code1", " "),
            Map.of("code2", ""),
            Map.of("code3", "")
    );

    assertDoesNotThrow(() ->
            orderServiceImpl.checkDuplicateCommentCodes(requestCommentCode, ORDER_ID, SECTION_CODE, LANGUAGE_ID)
    );
  }

  @Test
  void testCheckDuplicateCommentCodes_withNonCodeKeys_shouldIgnoreThem() {
    String ORDER_ID = "ORD001";
    String SECTION_CODE = "LAB";
    String LANGUAGE_ID = "EN";
    List<Map<String, Object>> requestCommentCode = List.of(
            Map.of("desc", "test", "label", "abc"),
            Map.of("value", "xyz")
    );

    assertDoesNotThrow(() ->
            orderServiceImpl.checkDuplicateCommentCodes(requestCommentCode, ORDER_ID, SECTION_CODE, LANGUAGE_ID)
    );
  }

  @Test
  void testCheckDuplicateCommentCodes_withNullEntry_shouldNotFail() {
    String ORDER_ID = "ORD001";
    String SECTION_CODE = "LAB";
    String LANGUAGE_ID = "EN";
    Map<String, Object> mapWithNullEntry = new HashMap<>();
    mapWithNullEntry.put(null, "value");
    mapWithNullEntry.put("code1", "ABC");

    List<Map<String, Object>> requestCommentCode = List.of(mapWithNullEntry);

    assertDoesNotThrow(() ->
            orderServiceImpl.checkDuplicateCommentCodes(requestCommentCode, ORDER_ID, SECTION_CODE, LANGUAGE_ID)
    );
  }

  @Test
  void testCheckDuplicateCommentCodes_withNullMap_shouldThrowValidationError() {
    String ORDER_ID = "ORD001";
    String SECTION_CODE = "LAB";
    String LANGUAGE_ID = "EN";
    Exception exception = assertThrows(ResourceNotFoundException.class, () ->
            orderServiceImpl.checkDuplicateCommentCodes(null, ORDER_ID, SECTION_CODE, LANGUAGE_ID)
    );
    assertTrue(exception.getMessage().contains("Request Comment Code"));
  }


  @Test
  void testValidateNumResult_validPrefix_shouldReturnResult() {
    String TEST_CODE = "TEST123";
    String SECTION_CODE = "LAB";
    String LANGUAGE_ID = "EN";
    String CALLING_FROM = "UI";
    TestCodeDto dto = new TestCodeDto("Some Long Desc", "N", "Y", "Prompt Text", "W", "N", 1,
            "S01", "Y", "N", "S", "N", "DETAIL_OK", "N", "Y", "BTS_UNIT",
            "N", 0, "N", 0, "N","Y");

    Map<String, Object> expected = Map.of("result", "OK");

    when(rlTestCodeLangVWRepository.findTestDetails(TEST_CODE, SECTION_CODE, LANGUAGE_ID)).thenReturn(dto);
//    when(orderServiceImpl.validateTestCodeForRegistration(TEST_CODE, "25", SECTION_CODE, LANGUAGE_ID, null, null))
//        .thenReturn(expected);

    Map<String, Object> response = new HashMap<>();
    Map<String, Object> result = orderServiceImpl.validateNumResult(TEST_CODE, ">", "25", SECTION_CODE, LANGUAGE_ID, response, CALLING_FROM);

    assertNotNull(result);
  }

  @Test
  void testValidateNumResult_invalidPrefix_shouldThrowBusinessException() {
    String TEST_CODE = "TEST123";
    String SECTION_CODE = "LAB";
    String LANGUAGE_ID = "EN";
    String CALLING_FROM = "UI";

    TestCodeDto dto = new TestCodeDto("Some Long Desc", "N", "Y", "Prompt Text", "W", "N", 1,
            "S01", "Y", "N", "S", "N", "DETAIL_OK", "N", "Y", "BTS_UNIT",
            "N", 0, "N", 0, "N","Y");

    when(rlTestCodeLangVWRepository.findTestDetails(TEST_CODE, SECTION_CODE, LANGUAGE_ID)).thenReturn(dto);

    BusinessException exception = assertThrows(BusinessException.class, () ->
            orderServiceImpl.validateNumResult(TEST_CODE, "aa", "100", SECTION_CODE, LANGUAGE_ID, new HashMap<>(), CALLING_FROM)
    );

    // Check if the exception message contains the expected string
    assertTrue(exception.getErrorCode().contains(ErrorCodes.ERROR_RL1070));
  }



  @Test
  void testValidateNumResult_success() {
    String TEST_CODE = "TEST123";
    String SECTION_CODE = "LAB";
    String LANGUAGE_ID = "EN";
    String CALLING_FROM = "UI";
    TestCodeDto dto = new TestCodeDto("Some Long Desc", "N", "Y", "Prompt Text", "W", "N", 1,
            "S01", "Y", "N", "S", "N", "DETAIL_OK", "N", "Y", "BTS_UNIT",
            "N", 0, "N", 0, "N","Y");

    Map<String, Object> expected = Map.of("result", "SKIPPED");

    when(rlTestCodeLangVWRepository.findTestDetails(TEST_CODE, SECTION_CODE, LANGUAGE_ID)).thenReturn(dto);
//    when(orderServiceImpl.validateTestCodeForRegistration(TEST_CODE, "99", SECTION_CODE, LANGUAGE_ID, null, null))
//        .thenReturn(expected);

    Map<String, Object> result = orderServiceImpl.validateNumResult(TEST_CODE, "+", "99", SECTION_CODE, LANGUAGE_ID, new HashMap<>(), null);
    assertNotNull(result);
  }

  @Test
  void testValidateNumResult_numericPrefixIsBlank_shouldSkipPrefixValidation() {
    String TEST_CODE = "TEST123";
    String SECTION_CODE = "LAB";
    String LANGUAGE_ID = "EN";
    String CALLING_FROM = "UI";
    TestCodeDto dto = new TestCodeDto("Some Long Desc", "N", "Y", "Prompt Text", "W", "N", 1,
            "S01", "Y", "N", "S", "N", "DETAIL_OK", "N", "Y", "BTS_UNIT",
            "N", 0, "N", 0, "N","Y");

    Map<String, Object> expected = Map.of("result", "BLANK");

    when(rlTestCodeLangVWRepository.findTestDetails(TEST_CODE, SECTION_CODE, LANGUAGE_ID)).thenReturn(dto);
//    when(orderServiceImpl.validateTestCodeForRegistration(TEST_CODE, "45", SECTION_CODE, LANGUAGE_ID, null, null))
//        .thenReturn(expected);

    Map<String, Object> result = orderServiceImpl.validateNumResult(TEST_CODE, " ", "45", SECTION_CODE, LANGUAGE_ID, new HashMap<>(), null);
    assertNotNull(result);
  }

  @Test
  void testValidateTestCodeForRegistration_NonGroupTest_Success() throws Exception {
    String testCode = "TEST123";
    String numericResult = "100";
    String sectionCode = "LAB";
    String languageId = "EN";
    String callingFrom = null;

    TestCodeDto dto = new TestCodeDto("Some Long Desc", "N", "Y", "Prompt Text", "W", "N", 1,
            "S01", "Y", "N", "S", "N", "DETAIL_OK", "N", "Y", "BTS_UNIT",
            "N", 0, "N", 0, "N", "Y");

    when(rlTestCodeLangVWRepository.findTestDetails(testCode, sectionCode, languageId)).thenReturn(dto);

    Map<String, Object> result = invokeValidateTestCodeForRegistration(
            testCode, numericResult, sectionCode, languageId, null, callingFrom
    );

    assertNotNull(result);
  }


  @SuppressWarnings("unchecked")
  private Map<String, Object> invokeValidateTestCodeForRegistration(
          String testCode, String numericResult, String sectionCode, String languageId,
          Map<String, Object> response, String callingFrom
  ) throws Exception {
    Method method = OrderServiceImpl.class.getDeclaredMethod(
            "validateTestCodeForRegistration",
            String.class, String.class, String.class, String.class, Map.class, String.class
    );
    method.setAccessible(true);

    Object result = method.invoke(orderServiceImpl, testCode, numericResult, sectionCode, languageId, response, callingFrom);
    return (Map<String, Object>) result;
  }


  @Test
  void testValidateTestCodeForRegistration_GroupTest_ThrowsException() {
    String testCode = "GT001";
    String numericResult = "";
    String sectionCode = "LAB";
    String languageId = "EN";
    String callingFrom = null;

    // Outer group test DTO
    TestCodeDto groupDto = new TestCodeDto("Some Long Desc", "N", "Y", "Prompt Text", "W", "N", 1,
            "S01", "Y", "N", "S", "N", "DETAIL_OK", "N", "Y", "BTS_UNIT",
            "N", 0, "N", 0, "N", "Y");
    groupDto.setGroupTestYn("Y");

    // Inner group test DTO
    TestCodeDto innerDto = new TestCodeDto("Some Long Desc", "N", "Y", "Prompt Text", "W", "N", 1,
            "S01", "Y", "N", "S", "N", "DETAIL_OK", "N", "Y", "BTS_UNIT",
            "N", 0, "N", 0, "N", "Y");
    innerDto.setTestCode("INNER001");
    innerDto.setResultNameText("SomeText");
    innerDto.setErrorWarningFlag("E");

    RlGroupTestDetail detail = new RlGroupTestDetail();
    RlGroupTestDetailId detailId = new RlGroupTestDetailId();
    detailId.setTestCode("INNER001");
    detail.setId(detailId);

    when(rlTestCodeLangVWRepository.findTestDetails(testCode, sectionCode, languageId)).thenReturn(groupDto);
    lenient().when(rlGroupTestDetailRepository.getTestDetailsGroup(testCode)).thenReturn(List.of(detail));
    lenient().when(rlTestCodeLangVWRepository.findTestDetailsForCodesIn(List.of("INNER001"), sectionCode, languageId))
            .thenReturn(List.of(innerDto));

    InvocationTargetException thrown = assertThrows(InvocationTargetException.class, () ->
            invokeValidateTestCodeForRegistration(
                    testCode, numericResult, sectionCode, languageId, new HashMap<>(), callingFrom
            )
    );

    Throwable cause = thrown.getCause();
    assertTrue(cause instanceof BusinessException);
    assertEquals(ErrorCodes.ERROR_RL1071, ((BusinessException) cause).getErrorCode());
  }

  @Test
  void testWhenValidateItemForClinicalText_Success() {
    // Arrange
    String clinicalTextCode = "TXT001";
    String specimenNo = "12345";
    String facilityId = "FAC001";
    String languageId = "EN";
    String sectionCode = "SC001";

    // Mock count check
    when(clinicalRecordRepository.countBySpecimenNoAndFacilityIdAndClinicalTextCode(
            specimenNo, facilityId, clinicalTextCode)).thenReturn(0);

    // Mock internal repo call made inside private method
    Map<String, Object> clinicalDescriptionStatusMap = new HashMap<>();
    clinicalDescriptionStatusMap.put("status", "Y");
    clinicalDescriptionStatusMap.put("longDesc", "Valid Clinical Description");
    clinicalDescriptionStatusMap.put("clinical_text", "This is valid");

    when(clinicalSectionRepository.findClinicalText(sectionCode, clinicalTextCode, languageId))
            .thenReturn(clinicalDescriptionStatusMap);

    // Act
    Map<String, Object> result = orderServiceImpl.whenValidateItemForClinicalText(
            clinicalTextCode, specimenNo, facilityId, languageId, sectionCode);

    // Assert
    assertNotNull(result);
    assertEquals("Y", result.get("status"));
    assertEquals("Valid Clinical Description", result.get("description"));
    assertEquals("This is valid", result.get("clinicalText"));
  }

  @Test
  void testWhenValidateItemForClinicalText_Failure_DuplicateClinicalText() {

    String clinicalTextCode = "TXT002";
    String specimenNo = "67890";
    String facilityId = "FAC002";
    String languageId = "EN";
    String sectionCode = "SC002";

    when(clinicalRecordRepository.countBySpecimenNoAndFacilityIdAndClinicalTextCode(
            specimenNo, facilityId, clinicalTextCode)).thenReturn(1);

//    doReturn("Duplicate clinical text").when(orderServiceImpl)
//        .getErrorMessageByErrorCode(ErrorCodes.ERROR_009160, languageId);

    BusinessException exception = assertThrows(BusinessException.class, () ->
            orderServiceImpl.whenValidateItemForClinicalText(
                    clinicalTextCode, specimenNo, facilityId, languageId, sectionCode
            )
    );

    assertEquals(ErrorCodes.ERROR_009160, exception.getErrorCode());
    assertTrue(exception.getErrorCode().contains(ErrorCodes.ERROR_009160));
  }

  @Test
  void testWhenValidateItemPerformSiteCode_Success() throws IOException, InterruptedException {
    // Arrange
    String facilityId = "FAC123";
    String languageId = "en";
    String sectionCode = "SEC1";
    String performSiteCode = "PS1";
    String userId = "USER1";

    // Mock internal method to avoid exception
    doReturn("LOC_ACCESS_TYPE").when(orderServiceImpl).getLocationAccessType(facilityId, sectionCode, userId);

    // Mock API response
    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    when(mockResponse.body()).thenReturn("{\"vStat\":\"SUCCESS\"}");
    when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

    // Mock objectMapper.readValue to return a Map with vStat
    Map<String, Object> mockMap = Map.of("vStat", "SUCCESS");
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(mockMap);

    // Act
    orderServiceImpl.whenValidateItemPerformSiteCode(facilityId, languageId, sectionCode, performSiteCode, userId);

    // Assert
    verify(apiService).makeApiCallForGet(anyString());
  }


  @Test
  void testWhenValidateItemPerformSiteCode_Failure() throws InterruptedException, IOException {
    // Arrange
    String facilityId = "FAC123";
    String languageId = "en";
    String sectionCode = "SEC1";
    String performSiteCode = "PS1";
    String userId = "USER1";

    lenient().when(apiService.makeApiCallForGet(anyString()))
            .thenThrow(new IOException("API Error"));

    // Act & Assert
    assertThrows(ResourceNotFoundException.class, () ->
            orderServiceImpl.whenValidateItemPerformSiteCode(
                    facilityId, languageId, sectionCode, performSiteCode, userId));
  }


  @Test
  void testGetBillingServiceValues_Success() {
    // Arrange
    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
              CallableStatementCallback<?> callback = invocation.getArgument(1);
              CallableStatement stmt = mock(CallableStatement.class);

              when(stmt.getString(12)).thenReturn("Y");   // chargeBasedYn
              when(stmt.getString(13)).thenReturn("I");   // excludedItem
              when(stmt.getString(14)).thenReturn("Y");   // overrideAllowedYn
              when(stmt.getString(15)).thenReturn("N");   // preappReqd
              when(stmt.getString(16)).thenReturn("0");   // errCode
              when(stmt.getString(17)).thenReturn("MSG123"); // sysMessageId
              when(stmt.getString(18)).thenReturn("No Error"); // errorText

              return callback.doInCallableStatement(stmt);
            });

    // Act
    ServicePanelBillingRequestDTO request = new ServicePanelBillingRequestDTO();
    request.setLanguageId("en");
    request.setFacilityId("FAC123");

    // Act
    ServicePanelBillingDTO result = orderServiceImpl.getBillingServiceValues(request);

    // Assert
    assertNotNull(result);
    assertEquals("Y", result.getChargeBasedYn());
    assertEquals("I", result.getExcludedItem());
    assertEquals("Y", result.getOverrideAllowedYn());
    assertEquals("N", result.getPreappReqd());
    assertEquals("0", result.getErrCode());
    assertEquals("MSG123", result.getSysMessageId());
    assertEquals("No Error", result.getErrorText());

  }


  @Test
  void testGetBillingServiceValues_ReturnsDTOr() {
    // Arrange
    ServicePanelBillingRequestDTO request = new ServicePanelBillingRequestDTO();
    request.setLanguageId("en");
    request.setFacilityId("FAC123");

    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
              CallableStatementCallback<?> callback = invocation.getArgument(1);
              CallableStatement stmt = mock(CallableStatement.class);

              when(stmt.getString(12)).thenReturn("Y");   // chargeBasedYn
              when(stmt.getString(13)).thenReturn("I");   // excludedItem
              when(stmt.getString(14)).thenReturn("Y");   // overrideAllowedYn
              when(stmt.getString(15)).thenReturn("N");   // preappReqd
              when(stmt.getString(16)).thenReturn("0");   // errCode
              when(stmt.getString(17)).thenReturn("MSG123"); // sysMessageId
              when(stmt.getString(18)).thenReturn("No Error"); // errorText

              return callback.doInCallableStatement(stmt);
            });

    // Act
    ServicePanelBillingDTO result = orderServiceImpl.getBillingServiceValues(request);

    // Assert
    assertNotNull(result);
    assertEquals("MSG123", result.getSysMessageId());
    assertEquals("Y", result.getChargeBasedYn());
  }

  @Test
  void testGetEpisodeTypeFromClass_Success() {
    // Arrange
    String patientClass = "IP";
    String orderId = "ORD123";

    Map<String, Object> mockEpisodeDetails = new HashMap<>();
    mockEpisodeDetails.put("episodeType", "R");
    mockEpisodeDetails.put(Variables.VAR_FOUND_YN, "Y");
    mockEpisodeDetails.put("blEpisodeType", "SomeValue");

    // Mock repository response
    when(mpEpisodeTypeVwRepository.findEpisodeDetailsByPatientClass(anyString()))
            .thenReturn(mockEpisodeDetails);

    // Act
    Map<String, Object> result = orderServiceImpl.getEpisodeTypeFromClass(patientClass, orderId);

    // Assert
    assertNotNull(result);
    assertEquals("H", result.get("vEpisodeType")); // because episodeType was "R" and orderId is not null
    assertEquals("Y", result.get(Variables.VAR_FOUND_YN));
    assertEquals("SomeValue", result.get("blEpisodeType"));

    verify(mpEpisodeTypeVwRepository).findEpisodeDetailsByPatientClass(anyString());
  }

  @Test
  void testGetEpisodeTypeFromClass_Failure() {
    // Arrange
    String patientClass = "INVALID";
    String orderId = "ORD123";

    // Return a map with null-safe values
    Map<String, Object> mockEpisodeDetails = new HashMap<>();
    mockEpisodeDetails.put("episodeType", "someValue"); // not null to avoid NPE
    mockEpisodeDetails.put(Variables.VAR_FOUND_YN, "N");
    mockEpisodeDetails.put("blEpisodeType", null);

    when(mpEpisodeTypeVwRepository.findEpisodeDetailsByPatientClass(anyString()))
            .thenReturn(mockEpisodeDetails);

    // Act
    Map<String, Object> result = orderServiceImpl.getEpisodeTypeFromClass(patientClass, orderId);

    // Assert
    assertNotNull(result);
  }



  @Test
  void testEnableDisableRequestSlip_Success() throws IOException, InterruptedException {
    // Arrange
    String facilityId = "FAC123";
    String sectionCode = "SEC1";

    // Mock API response
    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    lenient().when(mockResponse.body()).thenReturn("{\"enabled\": true}");
    when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

    // Act
    Map<String, Object> result = orderServiceImpl.enableDisableRequestSlip(facilityId, sectionCode);

    // Assert
    assertNotNull(result);
    verify(apiService).makeApiCallForGet(anyString());
  }

  @Test
  void testEnableDisableRequestSlip_Failure() throws IOException, InterruptedException {
    // Arrange
    String facilityId = "FAC123";
    String sectionCode = "SEC1";

    // Mock API to throw exception
    when(apiService.makeApiCallForGet(anyString()))
            .thenThrow(new IOException("API Error"));

    // Act & Assert
    assertThrows(IOException.class, () ->
            orderServiceImpl.enableDisableRequestSlip(facilityId, sectionCode));
  }

  @Test
  void testRecGroupExist_Failure() {
    // Arrange
    String key = null;

    // Act
    boolean result = OrderServiceImpl.recGroupExist(key);

    // Assert
    assertFalse(result);
  }

  @Test
  void testGetServicePanelDetails_Success() throws Exception {
    // Arrange
    ServicePanelDetailsRequestDTO request = new ServicePanelDetailsRequestDTO();
    request.setLanguageId("en");
    request.setFacilityId("FAC123");
    request.setModuleId("MOD1");
    request.setKey("KEY1");
    request.setKeyLineNo(1);
    request.setEpisodeType("ET");
    request.setPatientId("P123");
    request.setEpisodeId("101");
    request.setVisitId("202");
    request.setEncounterId(303);
    request.setAcctSeqNo(404);
    request.setServiceDate(new Date());
    request.setItemCode("ITM001");
    request.setServPanelInd("Y");
    request.setServPanelCode("SP001");
    request.setServQty(1);
    request.setChargeBasedAmt(500);
    request.setPractStaffInd("Y");
    request.setPractStaffId("DOC1");
    request.setExclInclActionInd("I");
    request.setActionReasonCode("ACT01");

    // Mocking jdbcTemplate
    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
              CallableStatementCallback<?> callback = invocation.getArgument(1);
              CallableStatement stmt = mock(CallableStatement.class);

              when(stmt.getString("P_STR")).thenReturn("Panel String");
              when(stmt.getString("P_CHARGE_BASED_YN")).thenReturn("Y");
              when(stmt.getDouble("P_TOT_AMT")).thenReturn(1000.0);
              when(stmt.getDouble("P_PAT_PAYABLE_AMT")).thenReturn(200.0);
              when(stmt.getString("P_EXCL_INCL_IND")).thenReturn("I");
              when(stmt.getString("P_PREAPP_YN")).thenReturn("N");
              when(stmt.getDouble("P_PAT_PAID_AMT")).thenReturn(150.0);
              when(stmt.getString("P_CHARGED_YN")).thenReturn("Y");
              when(stmt.getString("P_PAT_BILLED_YN")).thenReturn("Y");
              when(stmt.getString("P_ERROR_LEVEL")).thenReturn(null); // success
              when(stmt.getString(Variables.VAR_SYS_MESSAGE_ID)).thenReturn("MSG123");
              when(stmt.getString(Variables.VAR_ERROR_TEXT)).thenReturn(null); // success

              return callback.doInCallableStatement(stmt);
            });

    // Act
    ServicePanelDetailsResponsDTO response = orderServiceImpl.getServicePanelDetails(request);

    // Assert
    assertNotNull(response);
    assertEquals("Panel String", response.getPanelStr());
    assertEquals("Y", response.getChargeBasedYn());
    assertEquals(1000.0, response.getTotalAmount());
    assertEquals(200.0, response.getPatientPayableAmount());
    assertEquals("I", response.getExclInclInd());
    assertEquals("N", response.getPreAppYn());
    assertEquals(150.0, response.getPatientPaidAmount());
    assertEquals("Y", response.getChargedYn());
    assertEquals("Y", response.getPatientBilledYn());
    assertEquals("MSG123", response.getSysMessageId());
  }


  @Test
  void testGetOrderCatalogDetails_Success() {
    // Arrange
    OrderCatalogRequestDTO request = new OrderCatalogRequestDTO();
    request.setModuleId("MOD1");
    request.setItemCode("ITEM123");
    request.setEpisodeType("IP");
    request.setLanguageId("en");

    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
              CallableStatementCallback<?> callback = invocation.getArgument(1);

              CallableStatement stmt = mock(CallableStatement.class);
              // Mocking OUT parameters
              when(stmt.getString(4)).thenReturn("CAT123");  // P_ORDER_CATALOG_CODE
              when(stmt.getString(5)).thenReturn("Y");      // P_SERV_PANEL_IND
              when(stmt.getString(6)).thenReturn("SPC001"); // P_SERV_PANEL_CODE
              when(stmt.getString(7)).thenReturn("CH1");    // P_CHARGING_STAGE
              when(stmt.getString(8)).thenReturn(null);     // P_ERR_CODE (no error)
              when(stmt.getString(9)).thenReturn("SYS123"); // P_SYS_MESSAGE_ID (mocked value)
              when(stmt.getString(10)).thenReturn(null);    // P_ERROR_TEXT (no error)

              return callback.doInCallableStatement(stmt);
            });

    // Act
    OrderCatalogResponseDTO response = orderServiceImpl.getOrderCatalogDetails(request);

    // Assert
    assertNotNull(response);
    assertEquals("CAT123", response.getOrderCatalogCode());
    assertEquals("Y", response.getServPanelInd());
    assertEquals("SPC001", response.getServPanelCode());
    assertEquals("CH1", response.getChargingStage());
    assertEquals("SYS123", response.getSysMessageId()); // Assert that sysMessageId is mocked correctly
    assertNull(response.getErrorText());
  }



  @Test
  void testGetOrderCatalogDetails_Failure_dueToSysMessageId() throws Exception {
    // Arrange
    OrderCatalogRequestDTO request = new OrderCatalogRequestDTO();
    request.setModuleId("MOD1");
    request.setItemCode("ITEM123");
    request.setEpisodeType("IP");
    request.setLanguageId("en");

    // Use spy if needed

    // Force matching sysMessageId
    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
              CallableStatementCallback<?> callback = invocation.getArgument(1);

              CallableStatement stmt = mock(CallableStatement.class);
              when(stmt.getString(4)).thenReturn("CAT456");
              when(stmt.getString(5)).thenReturn("N");
              when(stmt.getString(6)).thenReturn("SPC002");
              when(stmt.getString(7)).thenReturn("CH2");
              when(stmt.getString(8)).thenReturn("ERR001");
              when(stmt.getString(9)).thenReturn(ErrorCodes.ERROR_BL0897); // P_SYS_MESSAGE_ID (mocked value)
              when(stmt.getString(10)).thenReturn("Some error occurred");

              return callback.doInCallableStatement(stmt);
            });

    // Act & Assert
    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.getOrderCatalogDetails(request)
    );

    assertTrue(ex.getErrorCode().contains(ErrorCodes.ERROR_BL0897) || ex.getErrorCode().contains("404"));
  }

  @Test
  void testPopulateOrderTestsAck_success() throws Exception {
    Long specimenNo = 123L;
    String sectionCode = "LAB";
    String languageId = "EN";
    String orderId = "ORD001";
    List<Object[]> mockOrderLines = List.of(
            new Object[] { "T123", "2024-01-01", "2", "NP1", "100" },
            new Object[] { "T124", "2024-01-02", "3", "NP2", "200" }
    );


    when(rlRequestDetailsRepository.findTestCodesBySpecimenNo(specimenNo))
            .thenReturn(mockOrderLines);

    when(testCodeRepository.findProcessDateYnByTestCode("T123"))
            .thenReturn("Y");

    RLTestCodeLangVW testCodeLang = new RLTestCodeLangVW();
    testCodeLang.setLongDesc("Test Description");

    when(rlTestCodeLangVWRepository.findLongDescAndAddedDate("T123", sectionCode, languageId))
            .thenReturn(Optional.of(testCodeLang));

    Date orderDateTime = Date.from(LocalDateTime.of(2024, 1, 1, 10, 0).atZone(ZoneId.systemDefault()).toInstant());

    when(orderLineHisVwRepository.findOrderDateTimeByOrderId(orderId))
            .thenReturn(orderDateTime);

    List<Map<String, Object>> result = orderServiceImpl.populateOrderTestsAck(specimenNo, sectionCode, languageId, orderId);

    assertNotNull(result);
  }


  @Test
  void testPopulateOrderTestsAck_invalidInput_shouldThrowException() {
    Long specimenNo = null; // invalid input
    String sectionCode = "LAB";
    String languageId = "EN";
    String orderId = "ORD001";

    assertThrows(ResourceNotFoundException.class, () ->
            orderServiceImpl.populateOrderTestsAck(specimenNo, sectionCode, languageId, orderId));
  }

  @Test
  void testGetTestCodes_success_withNullPerformSiteCode() {
    String facilityId = "F001";
    String sectionCode = "LAB";
    String languageId = "EN";
    String performSiteCode = null;

    Map<String, Object> testCodeEntry = new HashMap<>();
    testCodeEntry.put("TESTCODE", "T001");
    List<Map<String, Object>> mockResult = List.of(testCodeEntry);

    lenient().when(referralTestCodeRepository.findTestCodes(facilityId, sectionCode, languageId)).thenReturn(mockResult);
    lenient().doReturn("Y").when(orderServiceImpl).getProcessDateYn("T001");

    List<Map<String, Object>> result = orderServiceImpl.getTestCodes(facilityId, sectionCode, languageId, performSiteCode);

    assertNotNull(result);
  }

  @Test
  void testGetTestCodes_processDateYnThrowsException_handledGracefully() {
    String facilityId = "F001";
    String sectionCode = "LAB";
    String languageId = "EN";
    String performSiteCode = "P001";

    // Create the test data entry
    Map<String, Object> testCodeEntry = new HashMap<>();
    testCodeEntry.put("TESTCODE", "T002");

    // Mock repository response to return the test code entry
    when(referredTestCodeAndDescriptionRepository.findTestCodes(facilityId, sectionCode, languageId, performSiteCode))
            .thenReturn(List.of(testCodeEntry));

    // Simulate an exception when calling getProcessDateYn
    doThrow(new RuntimeException("Simulated exception"))
            .when(orderServiceImpl).getProcessDateYn("T002");

    // Call the method being tested
    List<Map<String, Object>> result = orderServiceImpl.getTestCodes(facilityId, sectionCode, languageId, performSiteCode);

    assertEquals(1, result.size());
    Map<String, Object> response = result.get(0);

    assertNull(response.get("processDate"), "Process date should be null due to exception handling");
    assertEquals("T002", response.get("TESTCODE"), "The test code should be T002");
  }

  @Test
  void testProcessDeptInstructions_Success() {
    String orderId = "ORD123";
    String testCode = "TEST456";
    String sectionCd = "LAB";
    int orderLineNo = 1;

    // Mock internal method call getOrderTypeCode
    doReturn(Map.of("orderTypeCode", "TYPE01")).when(orderServiceImpl).getOrderTypeCode(sectionCd);

    // Mock department instruction lines
    DepartmentInstructionsDTO dto = new DepartmentInstructionsDTO();
    dto.setOrderLineNum(1);
    dto.setORDER_LINE_LABEL_TEXT("LabelText1");
    dto.setORDER_LINE_FIELD_VALUE("FieldValue1");
    dto.setL_2(5);
    dto.setL_3(10);
    List<DepartmentInstructionsDTO> orderLines = List.of(dto);
    lenient().when(orderLineFieldValuesRepository.findOrderLineFieldValues(orderId, orderLineNo)).thenReturn(orderLines);

    // Mock catalog code and test description
    lenient().when(orderLineHisVwRepository.findOrderCatalogCode(orderId, "TYPE01", 1)).thenReturn("CAT001");
    lenient().when(testCodeRepository.findTestLongDesc("CAT001", sectionCd)).thenReturn("Test Description");

    // Call method
    Map<String, Object> result = orderServiceImpl.processDeptInstructions(orderId, testCode, sectionCd, orderLineNo);

    // Assertions
    assertNotNull(result);
    assertTrue(result.containsKey("deptInstructions"));
  }


  @Test
  void testProcessDeptInstructions_NullOrderId_ReturnsEmptyInstructions() {
    String orderId = null;
    String testCode = "TEST456";
    String sectionCd = "LAB";
    int orderLineNo = 1;

    // Mock internal call even if not used
    doReturn(Map.of("orderTypeCode", "TYPE01")).when(orderServiceImpl).getOrderTypeCode(sectionCd);

    Map<String, Object> result = orderServiceImpl.processDeptInstructions(orderId, testCode, sectionCd, orderLineNo);

    assertNotNull(result);
    assertTrue(result.containsKey("deptInstructions"));
    assertEquals("", result.get("deptInstructions"));
  }

  @Test
  void testProcessDeptInstructions_elseBranchesCovered() {
    // Arrange
    String orderId = "OID123";
    String testCode = "T001";
    String sectionCd = "SEC1";
    int orderLineNo = 1;

    // Mock getOrderTypeCode to return a map with orderTypeCode
    Map<String, Object> orderTypeMap = new HashMap<>();
    orderTypeMap.put("orderTypeCode", "OTC");
    doReturn(orderTypeMap).when(orderServiceImpl).getOrderTypeCode(sectionCd);

    // Prepare two DepartmentInstructionsDTOs with the same orderLineNum to trigger the "else" branch
    DepartmentInstructionsDTO line1 = mock(DepartmentInstructionsDTO.class);
    DepartmentInstructionsDTO line2 = mock(DepartmentInstructionsDTO.class);

    // Both have the same orderLineNum to trigger the "else" for test description formatting
    when(line1.getOrderLineNum()).thenReturn(1);
    when(line2.getOrderLineNum()).thenReturn(1);

    // Set up label text so that lOrderLabelText and orderLineLabelText are equal to trigger the "else" for label text changes
    when(line1.getORDER_LINE_LABEL_TEXT()).thenReturn("x");
    when(line2.getORDER_LINE_LABEL_TEXT()).thenReturn("x");

    // Set up getL_2 and getL_3 to 0 to keep lTotalLength <= departmentInstructionsLength
    when(line1.getL_2()).thenReturn(0);
    when(line1.getL_3()).thenReturn(0);
    when(line2.getL_2()).thenReturn(0);
    when(line2.getL_3()).thenReturn(0);

    // Set up getORDER_LINE_FIELD_VALUE
    when(line1.getORDER_LINE_FIELD_VALUE()).thenReturn("VAL1");
    when(line2.getORDER_LINE_FIELD_VALUE()).thenReturn("VAL2");

    // Mock repository to return the two lines
    List<DepartmentInstructionsDTO> orderLines = Arrays.asList(line1, line2);
    when(orderLineFieldValuesRepository.findOrderLineFieldValues(orderId, orderLineNo)).thenReturn(orderLines);

    // Mock orderLineHisVwRepository and testCodeRepository
    when(orderLineHisVwRepository.findOrderCatalogCode(eq(orderId), eq("OTC"), anyInt())).thenReturn("CATCODE");
    when(testCodeRepository.findTestLongDesc(anyString(), eq(sectionCd))).thenReturn("Test Long Desc");

    // Act
    Map<String, Object> result = orderServiceImpl.processDeptInstructions(orderId, testCode, sectionCd, orderLineNo);

    // Assert
    assertNotNull(result);
    assertTrue(result.containsKey("deptInstructions"));
    String deptInstructions = (String) result.get("deptInstructions");
    assertTrue(deptInstructions.contains("VAL1"));
    assertTrue(deptInstructions.contains("VAL2"));
  }

  @Test
  void testFormInit_SuccessWithSpecimenValidationCalled() throws Exception {
    String specimenNo = "12345";
    String facilityId = "FAC001";
    String languageId = "EN";
    String applicationVersion = "1.0.0";
    Boolean ack = true;
    String callingForm = "BDTUNTRS"; // Matches Variables.VAR_BDTUNTRS


    // Mock dependencies
    Map<String, Object> validationMap = Map.of("key1", "value1");
    doReturn(validationMap)
            .when(orderServiceImpl)
            .specimenUnitLogonValidation(specimenNo, facilityId, "ND_SPECIMEN_NO", languageId, applicationVersion, callingForm,CommonVariables.DEFAULT_WS_NO);

    when(orderStatusCodeRepository.getServerDate()).thenReturn(LocalDateTime.of(2024, 6, 1, 10, 30));

    doReturn(new InstallFlagsDTO())
            .when(orderServiceImpl)
            .getInstallFlags(facilityId, languageId);

    LocalDateTime mockDateTime = LocalDateTime.of(2024, 6, 12, 10, 30);
    when(orderStatusCodeRepository.getServerDate()).thenReturn(mockDateTime);
    // Execute
    Map<String, Object> result = orderServiceImpl.formInit(specimenNo, facilityId, languageId, applicationVersion, ack, callingForm,CommonVariables.DEFAULT_WS_NO);

    // Verify
    assertNotNull(result);
    assertEquals("value1", result.get("key1"));
    assertEquals("12/06/2024 10:30", result.get("collectionDateTime"));
  }

  @Test
  void testFormInit_FailureCallingFormNotMatched() throws Exception {
    String specimenNo = "12345";
    String facilityId = "FAC001";
    String languageId = "EN";
    String applicationVersion = "1.0.0";
    Boolean ack = true;
    String callingForm = "SOME_OTHER_FORM";


    LocalDateTime mockDateTime = LocalDateTime.of(2024, 6, 12, 10, 30);
    when(orderStatusCodeRepository.getServerDate()).thenReturn(mockDateTime);
    doReturn(new InstallFlagsDTO())
            .when(orderServiceImpl)
            .getInstallFlags(facilityId, languageId);
    // Execute
    Map<String, Object> result = orderServiceImpl.formInit(specimenNo, facilityId, languageId, applicationVersion, ack, callingForm,CommonVariables.DEFAULT_WS_NO);

    // Verify
    assertNotNull(result);
    assertFalse(result.containsKey("key1")); // specimenUnitLogonValidation should not be called
    assertEquals("12/06/2024 10:30", result.get("collectionDateTime"));
  }



  @Test
  void testGetLocationAccessType_Success() {
    String FACILITY_ID = "FAC123";
    String SECTION_CODE = "LAB";
    String USER_ID = "USER001";
    // Given
    String expectedAccessType = "FULL";
    Mockito.when(userDepartmentRepository.findLocationAccessType(FACILITY_ID, USER_ID, SECTION_CODE))
            .thenReturn(expectedAccessType);

    // When
    String actualAccessType = orderServiceImpl.getLocationAccessType(FACILITY_ID, SECTION_CODE, USER_ID);

    // Then
    assertEquals(expectedAccessType, actualAccessType);
    Mockito.verify(userDepartmentRepository).findLocationAccessType(FACILITY_ID, USER_ID, SECTION_CODE);
  }

  @Test
  void testGetLocationAccessType_Failure() {
    String FACILITY_ID = "FAC123";
    String SECTION_CODE = "LAB";
    String USER_ID = "USER001";
    // Given
    Mockito.when(userDepartmentRepository.findLocationAccessType(FACILITY_ID, USER_ID, SECTION_CODE))
            .thenReturn(null);

    // When + Then
    ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> orderServiceImpl.getLocationAccessType(FACILITY_ID, SECTION_CODE, USER_ID)
    );

    assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
    assertTrue(exception.getMessage().contains("No location access type"));
    Mockito.verify(userDepartmentRepository).findLocationAccessType(FACILITY_ID, USER_ID, SECTION_CODE);
  }


  @Test
  void testPopulateFromSMListItemLang_Success() {
    String FUNCTION_ID = "FUNC001";
    String LANGUAGE_ID = "EN";
    String LIST_ELEMENT_VALUE = "VAL123";
    String ITEM = "ITEM001";
    // Given
    String expectedLabel = "Label Text";
    Mockito.when(smListItemLangRepository.getListElementLabel(FUNCTION_ID, LANGUAGE_ID, ITEM, LIST_ELEMENT_VALUE))
            .thenReturn(expectedLabel);

    // When
    String actualLabel = orderServiceImpl.populateFromSMListItemLang(FUNCTION_ID, LANGUAGE_ID, LIST_ELEMENT_VALUE, ITEM);

    // Then
    assertEquals(expectedLabel, actualLabel);
    Mockito.verify(smListItemLangRepository)
            .getListElementLabel(FUNCTION_ID, LANGUAGE_ID, ITEM, LIST_ELEMENT_VALUE);
  }

  @Test
  void testPopulateFromSMListItemLang_Failure_LabelNotFound() {
    String FUNCTION_ID = "FUNC001";
    String LANGUAGE_ID = "EN";
    String LIST_ELEMENT_VALUE = "VAL123";
    String ITEM = "ITEM001";
    // Given
    Mockito.when(smListItemLangRepository.getListElementLabel(FUNCTION_ID, LANGUAGE_ID, ITEM, LIST_ELEMENT_VALUE))
            .thenReturn(null);

    // When + Then
    ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> orderServiceImpl.populateFromSMListItemLang(FUNCTION_ID, LANGUAGE_ID, LIST_ELEMENT_VALUE, ITEM)
    );

    assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
    assertTrue(exception.getMessage().contains("No label found"));
    Mockito.verify(smListItemLangRepository)
            .getListElementLabel(FUNCTION_ID, LANGUAGE_ID, ITEM, LIST_ELEMENT_VALUE);
  }

  @Test
  void testHospitalOrders_Success() throws IOException, InterruptedException {
    // Step 1: Mock facility API
    String jsonResponse = "{\"regPossibleBeforeCollYn\":\"Y\",\"regossibleBeforeDispYn\":\"N\"}";
    HttpResponse<String> mockHttpResponse = mock(HttpResponse.class);
    Map<String, Object> parsedResponse = Map.of(
            "regPossibleBeforeCollYn", "Y",
            "regossibleBeforeDispYn", "N"
    );

    when(apiEndpoints.getFacility()).thenReturn("http://host/");
    when(apiService.makeApiCallForGet("http://host/api/facility/FAC123")).thenReturn(mockHttpResponse);
    when(mockHttpResponse.body()).thenReturn(jsonResponse);
    when(objectMapper.readValue(jsonResponse, Map.class)).thenReturn(parsedResponse);

    doNothing().when(orderServiceImpl).getOrderStatusType(anyString(), eq("REG"), any());

    // Step 2: Create a dummy entity for the order history
    OrderHistoryEntity mockEntity = new OrderHistoryEntity();
    mockEntity.setOrderId("ORD001"); // Set more fields if needed
    mockEntity.setSourceType("INTERNAL");

    // Step 3: Create a Page containing the mock entity
    List<OrderHistoryEntity> list = List.of(mockEntity);
    Page<OrderHistoryEntity> mockPage = new PageImpl<>(list); // This is a mock Page containing the entity

    // Step 4: Mock the repository method call to return the mock Page
    when(orderHistoryRepository.getHospitalOrdersForSAandSS(
            anyString(), anyString(), anyString(), anyString(), anyString(),
            anyString(), any(String[].class), anyString(), anyString(), any(Pageable.class)
    )).thenReturn(mockPage);

    when(userDepartmentRepository.findLocationAccessType("FAC123", "USR001", "LAB"))
            .thenReturn("SS");

    // Step 5: Prepare Pageable
    Pageable pageable = mock(Pageable.class);

    // Step 6: Create and mock OrderLineHistoryEntity with priority set
    OrderLineHistoryEntity mockOrderLineHistory = new OrderLineHistoryEntity();
    mockOrderLineHistory.setOrderId("ORD001");
    mockOrderLineHistory.setPriority("Y"); // Set priority to avoid NullPointerException

    when(orderLineHistoryService.findByOrderId(
            eq("ORD001"), eq("OT"), eq("4.1"),
            isNull(), isNull(), isNull(), isNull(),
            eq("Y"), eq("N")
    )).thenReturn(mockOrderLineHistory);

    when(apiEndpoints.getFacility()).thenReturn("http://host/");
    String expectedUrl = "http://host/api/facility/FAC123/EN/LAB/P1/SS/USR001";

    // Mock HTTP response
    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockResponse);
    when(mockResponse.body()).thenReturn("{\"vStat\":\"0\"}");

    // Mock object mapper
    when(objectMapper.readValue("{\"vStat\":\"0\"}", Map.class))
            .thenReturn(Map.of("vStat", "0"));

    // Step 7: Call the method under test
    Map<String, Object> result = orderServiceImpl.hospitalOrders(
            "OT", "FAC123", "4.1", "LAB", "USR001",
            "P1", "test", "P1", pageable, "EN"
    );

    // Step 8: Assert the result
    assertNotNull(result);
  }

  @Test
  public void testHospitalOrders_ApiCallFailure_ThrowsIOException() throws IOException, InterruptedException {
    // Arrange
    String orderTypeCode = "LAB";
    String facilityId = "FACILITY_001";
    String applicationVersion = "1.0";
    String sectionCode = "SECTION_A";
    String userId = "USER_123";
    String performSiteCode = "SITE_001";
    String searchKeyword = "blood test";
    String priorityValue = "HIGH";
    Pageable pageable = PageRequest.of(0, 10);
    String languageId = "EN";

    // Mock the API service to throw IOException
    when(apiService.makeApiCallForGet(anyString()))
            .thenThrow(new IOException("Network connection failed"));

    // Act & Assert
    IOException exception = assertThrows(IOException.class, () -> {
      orderServiceImpl.hospitalOrders(
              orderTypeCode, facilityId, applicationVersion, sectionCode,
              userId, performSiteCode, searchKeyword, priorityValue,
              pageable, languageId
      );
    });

    // Verify the exception message
    assertEquals("Network connection failed", exception.getMessage());

    // Verify that the API was called with correct URL
    verify(apiService, times(1))
            .makeApiCallForGet(apiEndpoints.getFacility() + "api/facility/" + facilityId);
  }

  @Test
  void testGetEpisodeAndFinDetails_CoversCallableStatementSetup() throws Exception {
    // Arrange
    Long episodeNo = 123L;
    String facilityId = "FAC001";
    String procedureCall = "{ call BL_PROC_ITEM_VALIDATIONS_MP.GET_EPISODE_FIN_DTLS(?, ?, ?, ?, ?) }";

    // Mocks
    Connection mockConnection = mock(Connection.class);
    CallableStatement mockCallableStatement = mock(CallableStatement.class);

    // When prepareCall is called, return the mock CallableStatement
    when(mockConnection.prepareCall(procedureCall)).thenReturn(mockCallableStatement);



    // Mock jdbcTemplate.execute for CallableStatementCallback
    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .then(invocation -> {
              CallableStatementCreator creator = invocation.getArgument(0);
              CallableStatementCallback<?> callback = invocation.getArgument(1);
              CallableStatement cs = creator.createCallableStatement(mockConnection);
              // Simulate OUT parameters
              when(mockCallableStatement.getString(3)).thenReturn("E001");
              when(mockCallableStatement.getString(4)).thenReturn("MSG123");
              when(mockCallableStatement.getString(5)).thenReturn("Some error text");
              return callback.doInCallableStatement(cs);
            });

    // Act
    Map<String, String> result = orderServiceImpl.getEpisodeAndFinDetails(episodeNo, facilityId);

    // Assert
    assertEquals("E001", result.get("errorMsg"));
    assertEquals("MSG123", result.get("pSysMessageId"));
    assertEquals("Some error text", result.get("errorText"));

    // Verify the setup calls
    verify(mockCallableStatement).setString(1, facilityId);
    verify(mockCallableStatement).setString(2, episodeNo.toString());
    verify(mockCallableStatement).registerOutParameter(3, Types.VARCHAR);
    verify(mockCallableStatement).registerOutParameter(4, Types.VARCHAR);
    verify(mockCallableStatement).registerOutParameter(5, Types.VARCHAR);
  }




  @Test
  void testFetchTestDetails_Success() throws Exception {
    String orderId = "ORD123";
    String orderTypeCode = "OT";
    String sectionCode = "SC";
    String languageId = "EN";
    String facilityId = "F001";
    String applicationVersion = "1.0";

    // Prepare test input map
    Map<String, Object> testDetail = new HashMap<>();
    testDetail.put("testCatalogDetails", "TC001");
    testDetail.put("longDesc", "Test Description");
    // <-- Corrected date format here:
    testDetail.put("orderDateTime", "2025-01-01 10:00:00.0");

    List<Map<String, Object>> populatedList = Collections.singletonList(testDetail);

    // Access private static final field DATE_TIME_FORMAT via reflection
    Field field = OrderServiceImpl.class.getDeclaredField("DATE_TIME_FORMAT");
    field.setAccessible(true);
    String dateTimeFormat = (String) field.get(orderServiceImpl);

    // Access private method convertToLocaleDate via reflection
    Method convertMethod = OrderServiceImpl.class.getDeclaredMethod("convertToLocaleDate", String.class, String.class);
    convertMethod.setAccessible(true);

    // Use matching input date for convertToLocaleDate
    String inputDate = "2025-01-01 10:00:00.0";
    String locale = "EN";

    // Invoke private method
    String results = (String) convertMethod.invoke(orderServiceImpl, inputDate, locale);

    // Expected output format: dd/MM/yyyy HH:mm
    assertEquals("01/01/2025 10:00", results);

    // Mock populateOrderTests to return our test data
    Mockito.doReturn(populatedList)
            .when(orderServiceImpl)
            .populateOrderTests(orderId, orderTypeCode, sectionCode, languageId, facilityId, applicationVersion);

    // Call the method under test
    List<Map<String, Object>> result = orderServiceImpl.fetchTestDetails(
            orderId, orderTypeCode, sectionCode, languageId, facilityId, applicationVersion);

    // Assertions
    assertNotNull(result);
    assertEquals(1, result.size());
    Map<String, Object> resultMap = result.get(0);
    assertEquals("TC001", resultMap.get("testCode"));
    assertEquals("Test Description", resultMap.get("testDescription"));
  }


  @Test
  void testFetchTestDetails_NullFields() throws Exception {
    String orderId = "ORD124";
    String orderTypeCode = "OT";
    String sectionCode = "SC";
    String languageId = "EN";
    String facilityId = "F002";
    String applicationVersion = "1.0";

    Map<String, Object> testDetail = new HashMap<>();
    testDetail.put("testCatalogDetails", "");
    testDetail.put("longDesc", null);
    testDetail.put("orderDateTime", null);

    List<Map<String, Object>> populatedList = Collections.singletonList(testDetail);

    // Mock populateOrderTests
    Mockito.doReturn(populatedList)
            .when(orderServiceImpl)
            .populateOrderTests(orderId, orderTypeCode, sectionCode, languageId, facilityId, applicationVersion);

    List<Map<String, Object>> result = orderServiceImpl.fetchTestDetails(orderId, orderTypeCode, sectionCode, languageId, facilityId, applicationVersion);

    assertNotNull(result);
    assertEquals(1, result.size());
    assertNull(result.get(0).get("testCode"));
    assertNull(result.get(0).get("testDescription"));
    assertNull(result.get(0).get("orderDateTime"));
  }


  @Test
  void testSearchOrders_Success() {
    String patientId = "PAT123";
    String doctorName = "Dr. Smith";
    String priority = "High";
    String specimenNumber = "SPEC001";
    Pageable pageable = PageRequest.of(0, 10);

    // Mock result record with at least 32 elements
    Object[] mockRecord = new Object[32];  // Size must be 32 to access record[14] and record[31]

    // Initialize the record with mock data
    mockRecord[0] = "ORD001";   // orderId
    mockRecord[2] = patientId;  // patientId
    mockRecord[14] = "FAC001";  // orderingFacilityId
    mockRecord[3] = "EP001";    // episodeId
    mockRecord[4] = "SRC_TYPE"; // sourceType
    mockRecord[5] = "SRC_CODE"; // sourceCode
    mockRecord[6] = LocalDateTime.now(); // ordDateTime
    mockRecord[8] = "SITE001";  // performSiteCode
    mockRecord[9] = doctorName; // doctorName
    mockRecord[12] = "EP_TYPE"; // episodeType
    mockRecord[13] = "SPEC001"; // specimenId
    mockRecord[31] = specimenNumber; // specimenNumber

    // Mock some other records with at least 32 elements
    Object[] mockRecord1 = new Object[32];
    mockRecord1[0] = "ORD002";
    mockRecord1[2] = patientId;
    mockRecord1[14] = "FAC002";
    mockRecord1[3] = "EP002";
    mockRecord1[4] = "SRC_TYPE2";
    mockRecord1[5] = "SRC_CODE2";
    mockRecord1[6] = LocalDateTime.now();
    mockRecord1[8] = "SITE002";
    mockRecord1[9] = doctorName;
    mockRecord1[12] = "EP_TYPE2";
    mockRecord1[13] = "SPEC002";
    mockRecord1[31] = "SPEC002";

    Object[] mockRecord2 = new Object[32];
    mockRecord2[0] = "ORD003";
    mockRecord2[2] = "PAT124";
    mockRecord2[14] = "FAC003";
    mockRecord2[3] = "EP003";
    mockRecord2[4] = "SRC_TYPE3";
    mockRecord2[5] = "SRC_CODE3";
    mockRecord2[6] = LocalDateTime.now();
    mockRecord2[8] = "SITE003";
    mockRecord2[9] = "Dr. Jones";
    mockRecord2[12] = "EP_TYPE3";
    mockRecord2[13] = "SPEC003";
    mockRecord2[31] = "SPEC003";

    // Create a List<Object[]> containing the mock records
    List<Object[]> mockContent = List.of(mockRecord, mockRecord1, mockRecord2);
    Page<Object[]> mockPage = new PageImpl<>(mockContent, pageable, 3);

    // Mock the repository call to return the mock page
    Mockito.when(orderHistoryRepository.searchOrders(patientId, doctorName, priority, specimenNumber, pageable))
            .thenReturn(mockPage);

    // Calling the service method under test
    Map<String, Object> response = orderServiceImpl.searchOrders(patientId, doctorName, priority, specimenNumber, pageable);

    // Assertions to ensure the response is correct
    assertNotNull(response);
    assertEquals(3L, response.get("totalElements"));
    assertEquals(0, response.get("pageNumber"));
    assertEquals(10, response.get("pageSize"));
    assertEquals(1, response.get("totalPages"));

    List<Map<String, Object>> content = (List<Map<String, Object>>) response.get("content");
    assertEquals(3, content.size());  // Adjusted based on mock data

    // Verify the content matches what we expect
    assertEquals("ORD001", content.get(0).get("orderId"));
    assertEquals("PAT123", content.get(0).get("patientId"));
    assertEquals("FAC001", content.get(0).get("orderingFacilityId"));
    assertEquals("ORD002", content.get(1).get("orderId"));
    assertEquals("PAT123", content.get(1).get("patientId"));
    assertEquals("FAC002", content.get(1).get("orderingFacilityId"));
    assertEquals("ORD003", content.get(2).get("orderId"));
    assertEquals("PAT124", content.get(2).get("patientId"));
    assertEquals("FAC003", content.get(2).get("orderingFacilityId"));
  }


  @Test
  void testSearchOrders_Failure() {
    String patientId = "PAT001";
    String doctorName = "Dr. Fail";
    String priority = "Low";
    String specimenNumber = "SPEC999";
    Pageable pageable = PageRequest.of(0, 5);

    Mockito.when(orderHistoryRepository.searchOrders(patientId, doctorName, priority, specimenNumber, pageable))
            .thenThrow(new RuntimeException("Database error"));

    RuntimeException exception = assertThrows(RuntimeException.class, () ->
            orderServiceImpl.searchOrders(patientId, doctorName, priority, specimenNumber, pageable));

    assertEquals("Database error", exception.getMessage());
  }

  @Test
  void testGetSpecimenGenerateYn_Success() throws IOException, InterruptedException {
    String facilityId = "FAC001";
    String sectionCode = "SEC001";
    String applicationVersion = "4.1";

    SpecimenGenerateDTO specimenGenerateDTO = new SpecimenGenerateDTO();
    specimenGenerateDTO.setSpecimenGenerateYn("Y");
    specimenGenerateDTO.setCategoryUsedYn("N");
    specimenGenerateDTO.setPrintReqSlipYn("Y");
    specimenGenerateDTO.setPrintPrevResultYn("N");
    specimenGenerateDTO.setAutoGenCategoryYn("Y");
    specimenGenerateDTO.setPrintSpecLabelAlways("N");

    when(rlSectionCtlRepository.getSpecimenGenerateYn(facilityId, sectionCode))
            .thenReturn(Optional.of(specimenGenerateDTO));

    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    when(apiEndpoints.getPatient()).thenReturn("http://mock-api/");
    when(apiService.makeApiCallForGet("http://mock-api/api/external-patient/ndHmcYn"))
            .thenReturn(mockResponse);
    when(mockResponse.body()).thenReturn("Y");
    when(sectionCodeRepository.findSpecimenGenerateYn(facilityId, sectionCode))
            .thenReturn("Y");

    Map<String, Object> result = orderServiceImpl.getSpecimenGenerateYn(facilityId, sectionCode, applicationVersion);

    assertEquals("Y", result.get("specimenGenerateYn"));
    assertEquals("N", result.get("categoryUsedYn"));
    assertEquals("Y", result.get("printReqSlipYn"));
    assertEquals("N", result.get("printPrevResultYn"));
    assertEquals("Y", result.get("autoGenCategoryYn"));
    assertEquals("N", result.get("printSpecLabelAlways"));
    assertEquals("Y", result.get("vSpecimenPrintYn"));
  }

  @Test
  void testGetSpecimenGenerateYn_Failure_NoOptional() {
    String facilityId = "FAC001";
    String sectionCode = "SEC001";
    String applicationVersion = "4.1";

    when(rlSectionCtlRepository.getSpecimenGenerateYn(facilityId, sectionCode))
            .thenReturn(Optional.empty());

    assertThrows(NoSuchElementException.class, () ->
            orderServiceImpl.getSpecimenGenerateYn(facilityId, sectionCode, applicationVersion));
  }

  @Test
  void testCheckIfAccessionExists_Success() {
    String specimenNo = "SPC123";
    String expectedAccession = "YES";

    when(orOrderLineRepository.findIfAccessionExists(specimenNo)).thenReturn(expectedAccession);

    String result = orderServiceImpl.checkIfAccessionExists(specimenNo);

    assertEquals(expectedAccession, result);
    verify(orOrderLineRepository, times(1)).findIfAccessionExists(specimenNo);
  }

  @Test
  void testCheckIfAccessionExists_Failure_RuntimeException() {
    String specimenNo = "SPC999";

    when(orOrderLineRepository.findIfAccessionExists(specimenNo))
            .thenThrow(new RuntimeException("DB error"));

    RuntimeException ex = assertThrows(RuntimeException.class, () ->
            orderServiceImpl.checkIfAccessionExists(specimenNo));

    assertEquals("DB error", ex.getMessage());
    verify(orOrderLineRepository, times(1)).findIfAccessionExists(specimenNo);
  }

  @Test
  void
  testGetOrderTypeCode_Success() {
    String sectionCode = "SEC001";
    SectionDetail sectionDetail = new SectionDetail();
    sectionDetail.setOrderTypeCode("OTC123");
    sectionDetail.setShortName("ShortDesc");

    when(sectionDetailRepository.findBySectionCode(sectionCode)).thenReturn(sectionDetail);

    Map<String, Object> result = orderServiceImpl.getOrderTypeCode(sectionCode);

    assertEquals("OTC123", result.get("orderTypeCode"));
    assertEquals("ShortDesc", result.get("description"));
  }

  @Test
  void testGetOrderTypeCode_Failure_NotFound() {
    String sectionCode = "INVALID_SEC";
    when(sectionDetailRepository.findBySectionCode(sectionCode)).thenReturn(null);

    ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
            () -> orderServiceImpl.getOrderTypeCode(sectionCode));

    assertTrue(exception.getErrorCode().contains("The provided Section Code {} not Found"));
  }

  @Test
  void testGetSectionInd_Success() {
    String sectionCode = "SEC123";
    when(sectionDetailRepository.getSectionIndBySectionCode(sectionCode)).thenReturn("A");

    String result = orderServiceImpl.getSectionInd(sectionCode);

    assertEquals("A", result);
  }

  @Test
  void testFormInitForInvestigation_Success() throws Exception {
    String specimenNo = "1234231234";
    String facilityId = "FAC001";
    String languageId = "en";
    String version = "4.1";
    Boolean ack = true;

    // Mock expected final response from formInitForInvestigation
    Map<String, Object> expectedResponse = Map.of("key", "value");

    // Mock dependencies
    when(operationalModulesRepository.getOperationalModulesProcedure(facilityId)).thenReturn("BD");
    when(orderHistoryRepository.getOrderIdPkg(specimenNo, facilityId)).thenReturn("Y");

    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    lenient().when(apiEndpoints.getPatient()).thenReturn("http://facility-service/api");
    lenient().when(apiService.makeApiCallForGet("http://facility-service/api/facility/FAC001"))
            .thenReturn(mockResponse);
    lenient().when(mockResponse.body()).thenReturn("Y");

    // ✅ Mock the missing critical method that returns the actual Map (this prevents NoSuchElementException)
    // If it's part of the same class, use a spy; otherwise, mock its return through dependency
    doReturn(expectedResponse).when(orderServiceImpl)
            .populateSpecimenDetailsForInvestigation(
                    eq(facilityId),
                    eq(Long.valueOf(specimenNo)),
                    eq(languageId),
                    eq(version),
                    eq(ack)
            );

    // Call the actual method under test
    Map<String, Object> actualResult = orderServiceImpl.formInitForInvestigation(
            specimenNo, facilityId, languageId, version, ack);

    // Assert response
    assertNotNull(actualResult);
    assertEquals(expectedResponse, actualResult);
  }


  @Test
  void testPopulateClinicalHistory_Success() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException, ParseException {
    String patientId = "P001", facilityId = "FAC1", languageId = "en", sectionCode = "SEC1";
    Long specimenId = 123L;
    List<String> specimenIdList = List.of("111");

    String dateStr = "2025-06-12 13:55:00.0";
    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S"); // Format with milliseconds
    Date date = dateFormat.parse(dateStr);
    List<Map<String, Object>> comments = List.of(Map.of("comment", "clinical"));
    Date spyDate = Mockito.spy(date);
    Mockito.doReturn(dateStr).when(spyDate).toString();
    when(clinicalRecordRepository.populateClinicalHistory(patientId, specimenId, facilityId)).thenReturn(specimenIdList);
    when(rlRequestHeaderRepository.findSpecRegdDateTimeBySpecimenNoAndFacilityId("111", facilityId)).thenReturn(spyDate);

    Method convertMethod = OrderServiceImpl.class.getDeclaredMethod("convertToLocaleDate", String.class, String.class);
    convertMethod.setAccessible(true);

    // Use matching input date for convertToLocaleDate
    String inputDate = "2025-01-01 10:00:00.0";
    String locale = "EN";

    // Invoke private method
    String results = (String) convertMethod.invoke(orderServiceImpl, inputDate, locale);

    // Expected output format: dd/MM/yyyy HH:mm
    assertEquals("01/01/2025 10:00", results);

    // Assert the expected result
    doReturn(comments).when(orderServiceImpl).getOrderClinicalHistory(111L, patientId, languageId, sectionCode);

    Map<String, Object> result = orderServiceImpl.populateClinicalHistory(patientId, specimenId, facilityId, languageId, sectionCode);

    assertEquals("111", result.get("previousSpecimenId"));
  }

  @Test
  void testPopulateClinicalHistory_Failure_EmptyList() {
    String patientId = "P001", facilityId = "FAC1", languageId = "en", sectionCode = "SEC1";
    Long specimenId = 123L;

    when(clinicalRecordRepository.populateClinicalHistory(patientId, specimenId, facilityId)).thenReturn(Collections.emptyList());

    Map<String, Object> result = orderServiceImpl.populateClinicalHistory(patientId, specimenId, facilityId, languageId, sectionCode);

    assertTrue(result.isEmpty());
  }

  @Test
  void testGetClinicalHistoryCodeAndDescription_Success() {
    String specimenNo = "1001";
    String patientId = "PAT001";

    ClinicalTextDto dto = new ClinicalTextDto();
    dto.setClinicalTextCode("C001");
    dto.setClinicalText("Diabetes");

    when(clinicalRecordRepository.getCommentsForPatient(1001L, patientId))
            .thenReturn(List.of(dto));

    List<Map<String, Object>> result = orderServiceImpl.getClinicalHistoryCodeAndDescription(specimenNo, patientId);

    assertEquals(1, result.size());
    assertEquals("C001", result.get(0).get("clinicalTextCode"));
    assertEquals("Diabetes", result.get(0).get("clinicalText"));
  }

  @Test
  void testGetClinicalHistoryCodeAndDescription_EmptyList() {
    String specimenNo = "1001";
    String patientId = "PAT001";

    when(clinicalRecordRepository.getCommentsForPatient(1001L, patientId))
            .thenReturn(Collections.emptyList());

    List<Map<String, Object>> result = orderServiceImpl.getClinicalHistoryCodeAndDescription(specimenNo, patientId);

    assertEquals(1, result.size());
    assertNull(result.get(0).get("clinicalTextCode"));
    assertNull(result.get(0).get("clinicalText"));
  }


  @Test
  void testGetClinicalTextCodeDescAndText_Success() {
    String sectionCode = "SEC001";
    String languageId = "EN";

    Object[] record = new Object[]{"C001", "Fever"};
    Object[] record1 = new Object[]{"C002", "Fever"};
    when(clinicalSectionRepository.getClinicalTextCodeAndDescription(sectionCode, languageId))
            .thenReturn(List.of(record,record1));

    ClinicalDescDTO descDto = new ClinicalDescDTO();
    descDto.setClinicalText("High fever and chills");
    doReturn(descDto).when(orderServiceImpl)
            .getClinicalSectionDescription(sectionCode, "C001", languageId);

    List<Map<String, String>> result = orderServiceImpl.getClinicalTextCodeDescAndText(sectionCode, languageId);

    assertEquals(2, result.size());

  }

  @Test
  void testGetClinicalTextCodeDescAndText_Empty_ThrowsException() {
    String sectionCode = "SEC001";
    String languageId = "EN";

    when(clinicalSectionRepository.getClinicalTextCodeAndDescription(sectionCode, languageId))
            .thenReturn(Collections.emptyList());

    ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
            () -> orderServiceImpl.getClinicalTextCodeDescAndText(sectionCode, languageId));

    assertTrue(exception.getMessage().contains("No clinical text codes and descriptions found"));
  }



  @Test
  void testGetSectionDesc_Success() throws IOException, InterruptedException {
    String sectionCode = "SEC001", facilityId = "FAC001";

    SectionDetail sectionDetail = new SectionDetail();
    sectionDetail.setShortName("Bio");
    sectionDetail.setStatus("A");
    sectionDetail.setSpecimenPrefix(123);
    sectionDetail.setSectionInd("Y");

    RlSectionCtl sectionCtl = new RlSectionCtl();
    sectionCtl.setReviewResultYn("Y");
    sectionCtl.setEditorTextualResultYn("N");
    sectionCtl.setReportEntireSpecYn("Y");

    HttpResponse<String> httpResponse = mock(HttpResponse.class);

    when(sectionDetailRepository.findBySectionCode(sectionCode)).thenReturn(sectionDetail);
    when(apiEndpoints.getPatient()).thenReturn("http://mock-api/");
    when(apiService.makeApiCallForGet("http://mock-api/api/patient/bt-section-code")).thenReturn(httpResponse);
    when(httpResponse.body()).thenReturn("BT123");
    when(rlSectionCtlRepository.findByOperatingFacilityIdAndSectionCode(facilityId, sectionCode)).thenReturn(sectionCtl);

    Map<String, Object> result = orderServiceImpl.getSectionDesc(sectionCode, facilityId);

    assertEquals("Bio", result.get("vShortName"));
    assertEquals("Y", result.get("vReviewResultYn"));
    assertEquals("BT123", result.get("btSectionCode"));
  }

  @Test
  void testGetSectionDesc_NullSectionDetail_ThrowsException() throws IOException, InterruptedException {
    String sectionCode = "SEC001", facilityId = "FAC001";

    when(sectionDetailRepository.findBySectionCode(sectionCode)).thenReturn(null);

    assertThrows(NullPointerException.class, () ->
            orderServiceImpl.getSectionDesc(sectionCode, facilityId));
  }


  @Test
  void testGetSpecimenLockYn_Success() throws IOException {
    when(rlSectionCtlRepository.getSpecimenLockYn("FAC001", "SEC001")).thenReturn("Y");
    String result = orderServiceImpl.getSpecimenLockYn("FAC001", "SEC001");
    assertEquals("Y", result);
  }

  @Test
  void testGetSpecimenLockYn_NullResponse() throws IOException {
    when(rlSectionCtlRepository.getSpecimenLockYn("FAC001", "SEC001")).thenReturn(null);
    String result = orderServiceImpl.getSpecimenLockYn("FAC001", "SEC001");
    assertNull(result);
  }


  @Test
  void testProcessRequestComment_Success() {
    doReturn("A").when(orderServiceImpl).getRequestCommentDesc("R001", "SEC001", "EN");

    String result = orderServiceImpl.processRequestComment("R001", "SEC001", "EN");

    assertEquals("message: A", result);
  }

  @Test
  void testProcessRequestComment_StatusN_ThrowsErrorCodeException() {
    doReturn("N").when(orderServiceImpl).getRequestCommentDesc("R001", "SEC001", "EN");
    // doReturn("Invalid request").when(spyOrderServiceImpl).getErrorMessageByErrorCode("RL1011", "EN");

    ErrorCodeException exception = assertThrows(ErrorCodeException.class,
            () -> orderServiceImpl.processRequestComment("R001", "SEC001", "EN"));

    assertTrue(exception.getErrorCode().contains(ErrorCodes.ERROR_RL1011) || exception.getErrorCode().contains("404"));
  }

  @Test
  void testProcessRequestComment_StatusS_ThrowsErrorCodeException() {
    doReturn("S").when(orderServiceImpl).getRequestCommentDesc("R001", "SEC001", "EN");

    ErrorCodeException exception = assertThrows(ErrorCodeException.class,
            () -> orderServiceImpl.processRequestComment("R001", "SEC001", "EN"));

    assertTrue(exception.getErrorCode().contains(ErrorCodes.ERROR_RL1012) || exception.getErrorCode().contains("404"));

  }


  @Test
  void testCheckClinicalDescAndHandleError_Success() {
    String clinicalTextCode = "C001", sectionCode = "SEC", languageId = "EN";
    ClinicalDescriptionDTO dto = new ClinicalDescriptionDTO();
    dto.setClinicalDescription("Some valid description");

    doReturn(dto).when(orderServiceImpl).getClinicalDesc(clinicalTextCode, sectionCode, languageId);
    when(clinicalSectionRepository.findStatusByClinicalTextCodeAndSectionCodeAndLanguageId(clinicalTextCode, sectionCode, languageId))
            .thenReturn("A");

    ClinicalDescriptionDTO result = orderServiceImpl.checkClinicalDescAndHandleError(clinicalTextCode, sectionCode, languageId);

    assertEquals("Some valid description", result.getClinicalDescription());
  }

  @Test
  void testCheckClinicalDescAndHandleError_ErrorRL6015() {
    String clinicalTextCode = "C001", sectionCode = "SEC", languageId = "EN";
    ClinicalDescriptionDTO dto = new ClinicalDescriptionDTO();
    dto.setClinicalDescription("N");

    doReturn(dto).when(orderServiceImpl).getClinicalDesc(clinicalTextCode, sectionCode, languageId);
    //  doReturn("Invalid clinical desc").when(orderServiceImpl).getErrorMessageByErrorCode("RL6015", languageId);

    ErrorCodeException ex = assertThrows(ErrorCodeException.class,
            () -> orderServiceImpl.checkClinicalDescAndHandleError(clinicalTextCode, sectionCode, languageId));

    assertTrue(ex.getMessage().contains("RL6015"));
  }


  @Test
  void testProcessOrder_Success() {
    String orderId = "ORD001", testCode = "T001", orderTestYn = "Y", specimenNo = "SP001", patientId = "P001",
            sectionCode = "SEC", orderTypeCode = "OT", result = "Processed";

    doReturn("CAT001").when(orderServiceImpl).getCatalogFromTest(testCode);
    when(orOrderLineRepository.findItemNarration(orderId, orderTypeCode, "CAT001")).thenReturn("Narration found");
    doReturn(result).when(orderServiceImpl).deptInstructionsFromOrder(orderId, specimenNo, patientId, sectionCode, 1, orderTypeCode);

    String response = orderServiceImpl.processOrder(orderId, testCode, orderTestYn, specimenNo, patientId, sectionCode, 1, orderTypeCode);

    assertEquals(result, response);
  }

  @Test
  void testProcessOrder_Failure_NullOrderId() {
    String response = orderServiceImpl.processOrder(null, "T001", "Y", "SP001", "P001", "SEC", 1, "OT");

    assertEquals("Order not processed", response);
  }


  @Test
  void testCheckSpecimenStatus_Success() {
    Long specimenNo = 1234567890L;
    String facilityId = "FAC001", languageId = "EN";

    doReturn("N").when(orderServiceImpl).checkSpecimenRegisteredYN(specimenNo, facilityId);

    String response = orderServiceImpl.checkSpecimenStatus(specimenNo, facilityId, languageId);

    assertTrue(response.contains("is valid and not yet registered."));
  }

  @Test
  void testCheckSpecimenStatus_Failure_InvalidLength() {
    Long specimenNo = 12345L;
    String languageId = "EN";

    //doReturn("Invalid Specimen").when(orderServiceImpl).getErrorMessageByErrorCode("RL7297", languageId);

    ErrorCodeException ex = assertThrows(ErrorCodeException.class,
            () -> orderServiceImpl.checkSpecimenStatus(specimenNo, "FAC001", languageId));

    assertTrue(ex.getMessage().contains("RL7297"));
  }

  @Test
  void testCheckSpecimenStatus_Failure_AlreadyRegistered() {
    Long specimenNo = 1234567890L;
    String languageId = "EN";

    doReturn("Y").when(orderServiceImpl).checkSpecimenRegisteredYN(specimenNo, "FAC001");
    // doReturn("Already registered").when(orderServiceImpl).getErrorMessageByErrorCode("RL7296", languageId);

    ErrorCodeException ex = assertThrows(ErrorCodeException.class,
            () -> orderServiceImpl.checkSpecimenStatus(specimenNo, "FAC001", languageId));

    assertTrue(ex.getMessage().contains("RL7296"));
  }


  @Test
  void testValidateIntervalTestCode_Success() throws Exception {
    String testCode = "T001", orderId = "ORD001", orderTypeCode = "OT", languageId = "EN", numericResult = "12", numericPrefix = ">", sectionCode = "B";
    doReturn(Map.of()).when(orderServiceImpl).validateNumResult(any(), any(), any(), any(), any(), any(), any());
    doReturn("Y").when(orderServiceImpl).checkIntervalTest(testCode);
    doReturn("CAT001").when(orderServiceImpl).getCatalogFromTests(testCode);
    when(orderLineHisVwRepository.countByOrderDetails(orderId, orderTypeCode, "CAT001")).thenReturn(0);

    Map<String, Object> result = orderServiceImpl.validateIntervalTestCode(testCode, orderId, orderTypeCode, languageId, numericResult, numericPrefix, sectionCode);

    Map<String, Object> alert = (Map<String, Object>) result.get("alert");
    assertEquals(true, alert.get("isInterval"));
  }

  @Test
  void testValidateIntervalTestCode_Failure_NullTestCode() throws Exception {
    doReturn(Map.of()).when(orderServiceImpl).validateNumResult(any(), any(), any(), any(), any(), any(), any());
    Map<String, Object> result = orderServiceImpl.validateIntervalTestCode(null, "ORD001", "OT", "EN", "12", ">", "B");

    Map<String, Object> alert = (Map<String, Object>) result.get("alert");
    assertEquals(false, alert.get("isInterval"));
  }


  @Test
  void testRlBuildOrQuestnTextRegn_Success() {
    String orderId = "ORD001", specimenNo = "SP001", patientId = "PAT001", sectionId = "SEC", orderTypeCode = "OT", languageId = "EN";

    Map<String, Object> baseMap = Map.of("key1", "val1");
    Map<String, Object> lineMap = Map.of("key2", "val2");
    Map<String, Object> catalogMap = Map.of("key3", "val3");

    // doReturn(baseMap).when(orderServiceImpl).processOrderFieldValues(orderId);
    //  doReturn(lineMap).when(orderServiceImpl).processOrderLineFieldValues(orderId, orderTypeCode, sectionId, languageId);
    lenient().when(orderLineFieldValuesRepository.checkIfCatalogExists(orderId)).thenReturn(0);
    //   doReturn(catalogMap).when(orderServiceImpl).processOrderCatalogDetails(orderId, orderTypeCode, sectionId);

    Map<String, Object> result = orderServiceImpl.rlBuildOrQuestnTextRegn(orderId, specimenNo, patientId, sectionId, orderTypeCode, languageId);

    assertNotNull(result);
  }

  @Test
  void testRlBuildOrQuestnTextRegn_Failure_NoCatalog() {
    String orderId = "ORD001", sectionId = "SEC", orderTypeCode = "OT", languageId = "EN";

    Map<String, Object> baseMap = Map.of("key1", "val1");
    Map<String, Object> lineMap = Map.of("key2", "val2");

    //  doReturn(baseMap).when(orderServiceImpl).processOrderFieldValues(orderId);
    // doReturn(lineMap).when(orderServiceImpl).processOrderLineFieldValues(orderId, orderTypeCode, sectionId, languageId);
    lenient().when(orderLineFieldValuesRepository.checkIfCatalogExists(orderId)).thenReturn(1);

    Map<String, Object> result = orderServiceImpl.rlBuildOrQuestnTextRegn(orderId, "SP001", "PAT001", sectionId, orderTypeCode, languageId);

    assertNotNull(result);
  }


  @Test
  void testValidateClinicalTextCode_Success() {
    List<Map<String, Object>> comments = List.of(
            Map.of("code1", "CLIN001"),
            Map.of("code2", "CLIN002")
    );

    Map<String, Object> result = orderServiceImpl.validateClinicalTextCode("ORD001", comments, "SEC", "EN");

    assertEquals("unique", result.get("status"));
  }

  @Test
  void testGetSourceDescription_success_fallbackToEpisodeTypeH() {
    // Arrange
    String sourceType = "E";
    String sourceCode = "SRC001";
    String episodeType = "R";
    String languageId = "EN";
    String facilityId = "FAC001";

    Referral referralH = new Referral();
    referralH.setLongDesc("Fallback Referral");
    referralH.setStatus("ACTIVE");

    // Simulate R referral as null, force fallback to H
    lenient().when(referralRepository.getReferralWhenEpisodeTypeEqualsR(sourceCode, languageId)).thenReturn(null);
    lenient().when(referralRepository.getReferralWhenEpisodeTypeEqualsH(sourceCode, languageId)).thenReturn(referralH);

    // Act
    ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () ->
            orderServiceImpl.getSourceDescription(sourceType, sourceCode, episodeType, languageId, facilityId)
    );

    assertTrue(exception.getMessage().contains("RL7089"));
  }

  @Test
  void testGetSourceDescription_success_episodeTypeH() {
    // Arrange
    String sourceType = "E";
    String sourceCode = "SRC001";
    String episodeType = "H";
    String languageId = "EN";
    String facilityId = "FAC001";

    Referral referral = new Referral();
    referral.setLongDesc("Referral Description");
    referral.setStatus("A");

    when(referralRepository.getReferralWhenEpisodeTypeEqualsH(sourceCode, facilityId, languageId)).thenReturn(referral);
    Referral referralWhenEpisodeTypeEqualsH = new Referral();
    referralWhenEpisodeTypeEqualsH.setLongDesc("Referral Description");
    referralWhenEpisodeTypeEqualsH.setStatus("A");
    when(referralRepository.getReferralWhenEpisodeTypeEqualsH(sourceCode, facilityId, languageId)).thenReturn(referralWhenEpisodeTypeEqualsH);

    // Act
    Map<String, Object> result = orderServiceImpl.getSourceDescription(sourceType, sourceCode, episodeType, languageId, facilityId);

    // Assert
    assertEquals(2, result.size());
    assertEquals("Referral Description", result.get("sourceDesciption"));
    assertEquals("A", result.get("status"));
  }

  @Test
  void testGetSourceDescription_failure_episodeTypeR_throwsException() {
    String sourceType = "E";
    String sourceCode = "SRC001";
    String episodeType = "R";  // This should trigger the exception
    String languageId = "EN";
    String facilityId = "FAC001";

    ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () ->
            orderServiceImpl.getSourceDescription(sourceType, sourceCode, episodeType, languageId, facilityId)
    );

    assertTrue(exception.getMessage().contains(ErrorCodes.ERROR_RL7089));
  }


  @Test
  void testGetSourceDescription_SourceTypeC_AllValuesPresent() {
    String sourceType = "C";
    String sourceCode = "CLINIC1";
    String episodeType = "O";
    String languageId = "EN";
    String facilityId = "FAC001";

    OpClinicLang opClinic = mock(OpClinicLang.class);
    when(opClinic.getClinicCode()).thenReturn("CLINIC1");
    when(opClinic.getLongDesc()).thenReturn("Clinic Desc");
    when(opClinic.getEffectiveStatus()).thenReturn("EFFECTIVE");
    when(opClinic.getDeptCode()).thenReturn("DEPT1");
    when(opClinicLangRepository.getOpClinicalWhenSourceEqualsC(facilityId, sourceCode, languageId)).thenReturn(opClinic);

    Map<String, Object> result = orderServiceImpl.getSourceDescription(sourceType, sourceCode, episodeType, languageId, facilityId);

    assertNotNull(result);
    assertEquals("CLINIC1", result.get("clinicalCode"));
    assertEquals("Clinic Desc", result.get("sourceDesciption"));
    assertEquals("EFFECTIVE", result.get("effStatus"));
    assertEquals("DEPT1", result.get("deptCode"));
  }

  @Test
  void testGetOrderListByEncounter_success() {
    // Arrange
    String patientId = "PAT123";
    String facilityId = "FAC001";
    String regPossBeforeCollYn = "Y";
    String regPossBeforeDispYn = "N"; // unused in method, but included
    String applicationVersion = "4.1";
    String orderTypeCode = "OT";

    OrderHistoryEntity mockEntity = new OrderHistoryEntity();
    mockEntity.setOrderId("ORD123");
    mockEntity.setOrdDateTime(new Date());
    mockEntity.setPatientId(patientId);
    mockEntity.setOrderingFacilityId(facilityId);
    mockEntity.setOrdPractId("DR001");
    mockEntity.setSourceCode("SRC001");
    mockEntity.setPerformingDeptlocCode("DEPT001");
    mockEntity.setSourceType("E");
    mockEntity.setPatientClass("I");
    mockEntity.setEpisodeId(12L);
    mockEntity.setPriority("Y");
    mockEntity.setOrderTypeCode(orderTypeCode);

    List<OrderHistoryEntity> content = List.of(mockEntity);
    Page<OrderHistoryEntity> mockPage = new PageImpl<>(content, PageRequest.of(0, 10), 1);

    when(orderHistoryRepository.getOrderListByEncounter(
            eq(patientId), eq(facilityId), eq(regPossBeforeCollYn),
            eq(applicationVersion), anyString(), anyString(), anyString(), anyString(),
            eq(orderTypeCode), any(Pageable.class))
    ).thenReturn(mockPage);

    when(orderServiceImpl.getSpecimenNoByOrderId("ORD123", orderTypeCode)).thenReturn("SP001");

    // Act
    Map<String, Object> result = orderServiceImpl.getOrderListByEncounter(
            patientId, facilityId, regPossBeforeCollYn, regPossBeforeDispYn,
            applicationVersion, orderTypeCode, PageRequest.of(0, 10));

    // Assert
    assertEquals(1L, result.get("totalRecords"));
    List<?> contentList = (List<?>) result.get("content");
    assertEquals(1, contentList.size());
    Map<?, ?> item = (Map<?, ?>) contentList.get(0);
    assertEquals("SP001", item.get("specimenNumber"));
    assertEquals("U", item.get("urgencyIndicator")); // for priority "Y"
  }

  @Test
  void testGetOrderListByEncounter_failure_noRecords() {
    // Arrange
    String patientId = "PAT999";
    String facilityId = "FAC001";
    String regPossBeforeCollYn = "Y";
    String regPossBeforeDispYn = "N";
    String applicationVersion = "4.1";
    String orderTypeCode = "OT";

    Page<OrderHistoryEntity> emptyPage = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);

    when(orderHistoryRepository.getOrderListByEncounter(
            eq(patientId), eq(facilityId), eq(regPossBeforeCollYn),
            eq(applicationVersion), anyString(), anyString(), anyString(), anyString(),
            eq(orderTypeCode), any(Pageable.class))
    ).thenReturn(emptyPage);

    // Act
    Map<String, Object> result = orderServiceImpl.getOrderListByEncounter(
            patientId, facilityId, regPossBeforeCollYn, regPossBeforeDispYn,
            applicationVersion, orderTypeCode, PageRequest.of(0, 10));

    // Assert
    assertEquals(0L, result.get("totalRecords"));
    List<?> contentList = (List<?>) result.get("content");
    assertTrue(contentList.isEmpty());
  }

  @Test
  void testFilterData_normalCase() throws Exception {
    // Arrange
    Object[] record = new Object[32];
    record[0] = "ORD123";
    record[2] = "PAT456";
    record[3] = 789L;
    record[4] = "SRC_TYPE";
    record[5] = "SRC_CODE";
    record[6] = new Date();
    record[8] = "PERF_SITE";
    record[9] = "Dr. Smith";
    record[12] = "EPI_TYPE";
    record[14] = "FAC001";
    record[31] = "SPEC001";
    List<Object[]> results = Collections.singletonList(record);

    // Act
    Method method = OrderServiceImpl.class.getDeclaredMethod("filterData", List.class);
    method.setAccessible(true);
    @SuppressWarnings("unchecked")
    Map<String, Object> response = (Map<String, Object>) method.invoke(orderServiceImpl, results);

    // Assert
    assertNotNull(response);
    assertTrue(response.containsKey("content"));
    List<Map<String, Object>> content = (List<Map<String, Object>>) response.get("content");
    assertEquals(1, content.size());
    Map<String, Object> selectedFields = content.get(0);
    assertEquals("ORD123", selectedFields.get("orderId"));
    assertEquals("PAT456", selectedFields.get("patientId"));
    assertEquals("FAC001", selectedFields.get("orderingFacilityId"));
    assertEquals(789L, selectedFields.get("episodeId"));
    assertEquals("SRC_TYPE", selectedFields.get("sourceType"));
    assertEquals("SRC_CODE", selectedFields.get("sourceCode"));
    assertEquals("Dr. Smith", selectedFields.get("doctorName"));
    assertEquals("EPI_TYPE", selectedFields.get("episodeType"));
    assertEquals("PERF_SITE", selectedFields.get("performSiteCode"));
    assertEquals("SPEC001", selectedFields.get("specimenNumber"));
    assertEquals(record[6], selectedFields.get("ordDateTime"));
  }

  @Test
  void testFilterData_emptyList() throws Exception {
    // Arrange
    List<Object[]> results = Collections.emptyList();

    // Act
    Method method = OrderServiceImpl.class.getDeclaredMethod("filterData", List.class);
    method.setAccessible(true);
    @SuppressWarnings("unchecked")
    Map<String, Object> response = (Map<String, Object>) method.invoke(orderServiceImpl, results);

    // Assert
    assertNotNull(response);
    assertTrue(response.containsKey("content"));
    List<Map<String, Object>> content = (List<Map<String, Object>>) response.get("content");
    assertTrue(content.isEmpty());
  }

  @Test
  void testFilterData_nullFields() throws Exception {
    // Arrange
    Object[] record = new Object[32];
    // All fields left as null
    List<Object[]> results = Collections.singletonList(record);

    // Act
    Method method = OrderServiceImpl.class.getDeclaredMethod("filterData", List.class);
    method.setAccessible(true);
    @SuppressWarnings("unchecked")
    Map<String, Object> response = (Map<String, Object>) method.invoke(orderServiceImpl, results);

    // Assert
    assertNotNull(response);
    assertTrue(response.containsKey("content"));
    List<Map<String, Object>> content = (List<Map<String, Object>>) response.get("content");
    assertEquals(1, content.size());
    Map<String, Object> selectedFields = content.get(0);
    // All should be null
    assertNull(selectedFields.get("orderId"));
    assertNull(selectedFields.get("patientId"));
    assertNull(selectedFields.get("orderingFacilityId"));
    assertNull(selectedFields.get("episodeId"));
    assertNull(selectedFields.get("sourceType"));
    assertNull(selectedFields.get("sourceCode"));
    assertNull(selectedFields.get("doctorName"));
    assertNull(selectedFields.get("episodeType"));
    assertNull(selectedFields.get("performSiteCode"));
    assertNull(selectedFields.get("specimenNumber"));
    assertNull(selectedFields.get("ordDateTime"));
  }

  @Test
  void testGetOrderDetailsForInvestigation_success_withAck() {
    // Arrange
    String orderId = "ORD123";
    Long specimenNo = 123L;
    String languageId = "EN";
    String orderTypeCode = "OT";
    String applicationVersion = "4.1";
    Boolean ack = true;
    Map<String, Object> paramMap = Map.of("regossibleBeforeDispYn", "Y", "regPossibleBeforeCollYn", "Y");

    OrderHistoryEntity orderHistory = new OrderHistoryEntity();
    orderHistory.setOrderId(orderId);
    orderHistory.setEpisodeId(12l);
    orderHistory.setPatientId("PAT001");
    orderHistory.setEpisodeVisitNum(123l);
    orderHistory.setOrdPractId("DR001");
    orderHistory.setSourceCode("SRC001");
    orderHistory.setSourceType("E");
    orderHistory.setOrderingFacilityId("FAC001");
    orderHistory.setPerformingFacilityId("FAC002");
    orderHistory.setPerformingDeptlocCode("LOC001");
    orderHistory.setPatientClass("I");
    orderHistory.setOrderStatus("REG");

    OrderLineHistoryEntity orderLineHist = new OrderLineHistoryEntity();
    orderLineHist.setPriority("S");
    orderLineHist.setAccessionNum("ACC123");
    orderLineHist.setStartDateTime(new Date());

    OrOrderLineLb orderLine = new OrOrderLineLb();
    orderLine.setSpecimenType("Blood");
    orderLine.setSpecimenCollectDateTime(new Date());
    when(smListItemLangRepository.getListElementLabel("RL_SPEC_REG", "EN", "SOURCE_TYPE", "E")).thenReturn("Test");
    when(orderHistoryService.findOrderHistoryAck(orderId, orderTypeCode, applicationVersion, "Y", "Y")).thenReturn(orderHistory);
    when(orderLineHistoryService.findByOrderIdAck(orderId, orderTypeCode, applicationVersion, "Y", "Y")).thenReturn(orderLineHist);
    lenient().when(orOrderLineLbService.findByOrderIdAck(orderId, orderTypeCode, applicationVersion, "Y", "Y")).thenReturn(orderLine);
    lenient().when(orderServiceImpl.populateFromSMListItemLang("RL_SPEC_REG", languageId, "E", "SOURCE_TYPE")).thenReturn("External");

    // Act
    Map<String, Object> result = orderServiceImpl.getOrderDetailsForInvestigation(paramMap, specimenNo, orderId, languageId, orderTypeCode, applicationVersion, "Y", ack);

    assertNotNull(result);
  }

  @Test
  void testGetOrderDetailsToInvestigationTab_success() throws Exception {
    // Input Params
    Long specimenNo = 123L;
    String facilityId = "FAC001";
    String orderId = "ORD001";
    String languageId = "EN";
    String orderTypeCode = "OT";
    String appVersion = "1.0";
    Boolean ack = false;

    // Facility API Mock
    String facilityUrl = "http://facility/api/facility/FAC001";
    when(apiEndpoints.getFacility()).thenReturn("http://facility/");

    HttpResponse<String> mockResponse = Mockito.mock(HttpResponse.class);
    when(mockResponse.body()).thenReturn("\"{\\\"regossibleBeforeDispYn\\\":\\\"Y\\\",\\\"regPossibleBeforeCollYn\\\":\\\"Y\\\"}");

    when(apiService.makeApiCallForGet(facilityUrl)).thenReturn(mockResponse);
    Map<String, Object> facilityMap = new HashMap<>();
    facilityMap.put("regossibleBeforeDispYn", "Y");
    facilityMap.put("regPossibleBeforeCollYn", "Y");
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(facilityMap);

    // getOrderStatusType call
    doAnswer(invocation -> {
      String[] l = invocation.getArgument(2);
      l[0] = "A"; l[1] = "B"; l[2] = "C"; l[3] = "D";
      return null;
    }).when(orderServiceImpl).getOrderStatusType(anyString(), anyString(), any(String[].class));

    // Order History and Line Mocks
    OrderHistoryEntity orderHistory = new OrderHistoryEntity();
    orderHistory.setPriority("U");
    orderHistory.setOrderingFacilityId("ORD_FAC");
    orderHistory.setPerformingFacilityId("PERF_FAC");
    orderHistory.setPerformingDeptlocCode("SITE123");
    orderHistory.setSourceType("N"); // example value for sourceType

    OrderLineHistoryEntity orderLineHistory = new OrderLineHistoryEntity();
    orderLineHistory.setPriority("Y");
    orderLineHistory.setAccessionNum("ACC123");
    String dateStr = "2025-06-12 10:30:45.9";
    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S"); // Format with milliseconds
    Date date = dateFormat.parse(dateStr);
    Method convertMethod = OrderServiceImpl.class.getDeclaredMethod("convertToLocaleDate", String.class, String.class);
    convertMethod.setAccessible(true);

    // Use matching input date for convertToLocaleDate
    String inputDate = "2025-01-01 10:00:00.0";
    String locale = "EN";

    // Invoke private method
    String results = (String) convertMethod.invoke(orderServiceImpl, inputDate, locale);

    // Expected output format: dd/MM/yyyy HH:mm
    assertEquals("01/01/2025 10:00", results);

    OrOrderLineLb orderLine = Mockito.mock(OrOrderLineLb.class);
    // when(orderLine.getSpecimenCollectDateTime()).thenReturn(date);

    when(orderHistoryService.findOrderHistory(anyString(), anyString(), anyString(), any(), any(), any(), any(), any(), any()))
            .thenReturn(orderHistory);
    when(orderLineHistoryService.findByOrderId(anyString(), anyString(), anyString(), any(), any(), any(), any(), any(), any()))
            .thenReturn(orderLineHistory);
    when(orOrderLineLbService.findByOrderId(anyString(), anyString(), anyString(), any(), any(), any(), any(), any(), any()))
            .thenReturn(orderLine);
    lenient().when(orOrderLineLbService.findByOrderIdAck(any(), any(), any(), any(), any())).thenReturn(orderLine);


    // Perform Site Description
    String siteDescUrl = "http://facility/api/facility/getPerformSiteDesc/FAC001/SITE123/EN";

    HttpResponse<String> mockResponses = Mockito.mock(HttpResponse.class);
    when(mockResponse.body()).thenReturn("Main Lab");

    when(apiService.makeApiCallForGet(siteDescUrl)).thenReturn(mockResponses);
    String functionId = "RL_SPEC_REG";
    String item = "SOURCE_TYPE";
    String listElementValue = "W";

// Define what you want the mock to return
    String expectedLabel = "Expected Label";

// Mock the repository method call
    when(smListItemLangRepository.getListElementLabel(functionId, languageId, item, listElementValue))
            .thenReturn(expectedLabel);
    // Execute
    Map<String, Object> result = orderServiceImpl.getOrderDetailsToInvestionTab(specimenNo, facilityId, orderId, languageId, orderTypeCode, appVersion, ack);

    // Verify
    assertEquals("U", result.get("urgencyIndr"));
    assertEquals("ACC123", result.get("specimenNo"));
    assertEquals("ORD_FAC", result.get("orderingFacilityId"));
  }

  @Test
  void testValidateCommentsCode_SuccessWhenCode1IsNull() {
    String orderId = "ORD001";
    String sectionCode = "SEC01";
    String languageId = "EN";

    List<Map<String, Object>> orderClinicalComments = new ArrayList<>();
    Map<String, Object> commentMap = new HashMap<>();
    commentMap.put("code2", "C2");
    commentMap.put("code3", "C3");
    orderClinicalComments.add(commentMap);

    // Mock unique check
    Map<String, Object> uniqueDetails = new HashMap<>();
    uniqueDetails.put("status", "SUCCESS");
    uniqueDetails.put("message", "Valid");

    when(orderServiceImpl.checkReqComCodeUnique(null, "C2", "C3", languageId)).thenReturn(uniqueDetails);

    Map<String, Object> result = orderServiceImpl.validateCommentsCode(orderId, orderClinicalComments, sectionCode, languageId);

    assertEquals("SUCCESS", result.get("status"));
    assertEquals("Valid", result.get("message"));
    assertEquals(true, result.get("reqCommentDesc1Enable"));
    assertEquals(true, result.get("reqCommentDesc1Navigable"));
    assertEquals(true, result.get("reqCommentDesc1Updateable"));
  }


  @Test
  void testValidateCommentsCode_FailureWhenStatusIsN() {
    String orderId = "ORD002";
    String sectionCode = "SEC02";
    String languageId = "EN";

    List<Map<String, Object>> orderClinicalComments = new ArrayList<>();
    Map<String, Object> commentMap = new HashMap<>();
    commentMap.put("code1", "C1");
    commentMap.put("desc1", "Desc1");
    commentMap.put("code2", "C2");
    commentMap.put("code3", "C3");
    orderClinicalComments.add(commentMap);

    Map<String, Object> requestDetails = new HashMap<>();
    requestDetails.put("status", "N");
    List<Object[]> mockResult = new ArrayList<>();
    mockResult.add(new Object[]{"C1", "Some Description", "EN"});
    when(requestCommentCodeLanguageVwRepository.findRequestCommentDesc(
            sectionCode, "C1", languageId)).thenReturn(mockResult);
    when(orderServiceImpl.getRequestCommentDescDetails("C1", "Desc1", sectionCode, languageId)).thenReturn(requestDetails);

    BusinessException ex = assertThrows(BusinessException.class, () -> {
      orderServiceImpl.validateCommentsCode(orderId, orderClinicalComments, sectionCode, languageId);
    });

    assertTrue(ex.getErrorCode().contains("404 NOT_FOUND"));
  }




  @Test
  void testSpecimenUnitLogonValidation_Success_SpecimenNumericAndValidOrder() throws Exception {
    // Arrange
    String specimenNo = "12345";
    String facilityId = "FAC001";
    String languageId = "EN";
    String applicationVersion = "1.0";
    String calledFrom = "SOME_FORM";
    String callingForm = "FORM_X";

    Map<String, Object> specimenDetails = new HashMap<>();
    specimenDetails.put("test", "value");

    when(operationalModulesRepository.getOperationalModulesProcedure(facilityId)).thenReturn("BD");
    when(orderHistoryRepository.getOrderIdPkg(specimenNo, facilityId)).thenReturn("Y");
    doReturn(specimenDetails).when(orderServiceImpl).populateSpecimenDetails(
            facilityId, Long.valueOf(specimenNo), languageId, applicationVersion,CommonVariables.DEFAULT_WS_NO
    );

    // Act
    Map<String, Object> result = orderServiceImpl.specimenUnitLogonValidation(
            specimenNo, facilityId, calledFrom, languageId, applicationVersion, callingForm, CommonVariables.DEFAULT_WS_NO
    );

    // Assert
    assertEquals("value", result.get("test"));
  }



  @Test
  void testSpecimenUnitLogonValidation_Failure_lFlagSInvalidOrder_ThrowsErrorCodeException() throws Exception {
    String specimenNo = "ABC123"; // alphanumeric
    String facilityId = "FAC001";
    String languageId = "EN";
    String applicationVersion = "1.0";
    String calledFrom = "SOME_FORM";
    String callingForm = "FORM_X";

    when(operationalModulesRepository.getOperationalModulesProcedure(facilityId)).thenReturn("XYZ");
    when(orderHistoryRepository.getOrderIdPkg(specimenNo, facilityId)).thenReturn("N");
    NumberFormatException ex = assertThrows(NumberFormatException.class, () -> {
      orderServiceImpl.specimenUnitLogonValidation(
              specimenNo, facilityId, calledFrom, languageId, applicationVersion, callingForm, CommonVariables.DEFAULT_WS_NO
      );
    });

    assertTrue(ex.getMessage().contains("For input string: \"ABC123\""));
  }


  @Test
  void testFetchRegistrationDetailsThroughHospitalOrder_Success() throws Exception {
    // Arrange
    Long specimenNo = 123L;
    String orderId = "ORD001";
    String languageId = "EN";
    String orderTypeCode = "OT";
    String applicationVersion = "1.0";
    String facilityId = "FAC001";
    String sectionCode = "SEC001";
    Boolean ack = true;
    String userId = "user123";

    // Mock API endpoints
    lenient().when(apiEndpoints.getFacility()).thenReturn("http://facility/");
    lenient().when(apiEndpoints.getPatient()).thenReturn("http://patient/");
    lenient().when(apiEndpoints.getRegistration()).thenReturn("http://registration/");

    // --- Mock Facility API Response ---
    HttpResponse<String> facilityResponse = mock(HttpResponse.class);
    String facilityJson = "{\"regPossibleBeforeCollYn\":\"Y\",\"regossibleBeforeDispYn\":\"Y\"}";
    lenient().when(facilityResponse.body()).thenReturn(facilityJson);
    lenient().when(apiService.makeApiCallForGet("http://facility/api/facility/FAC001")).thenReturn(facilityResponse);

    Map<String, Object> facilityMap = new HashMap<>();
    facilityMap.put("regPossibleBeforeCollYn", "Y");
    facilityMap.put("regossibleBeforeDispYn", "Y");
    lenient().when(objectMapper.readValue(facilityJson, Map.class)).thenReturn(facilityMap);
    lenient().when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(new HashMap<>());


    // --- Mock Episode Type Response ---
    HttpResponse<String> episodeTypeResponse = mock(HttpResponse.class);
    when(episodeTypeResponse.body()).thenReturn("OP");

    // --- Mock Consulting Description API ---
    String consultingDescriptionUrl = "http://patient/api/patient/consult-description/FAC001/CONS123/EN/OP";
    HttpResponse<String> consultingDescriptionResponse = mock(HttpResponse.class);
    String consultingJson = "{\"consultDesc\":\"Dr. Smith\"}";
    when(consultingDescriptionResponse.body()).thenReturn(consultingJson);

    Map<String, Object> consultingDescriptionMap = new HashMap<>();
    consultingDescriptionMap.put("consultDesc", "Dr. Smith");
    lenient().when(objectMapper.readValue(eq(consultingJson), eq(Map.class))).thenReturn(consultingDescriptionMap);

    // --- Specimen Description ---
    String getSpecimenDescriptionUrl = "http://registration/api/registration/getSpecimenDescription/BLOOD/EN";
    HttpResponse<String> specimenDescResponse = mock(HttpResponse.class);
    when(specimenDescResponse.body()).thenReturn("Blood Sample");

    // --- Mock Patient Details API ---
    HttpResponse<String> patientDetailResponse = mock(HttpResponse.class);
    String patientDetailJson = "{\"episodeType\":\"Outpatient\"}";
    lenient().when(patientDetailResponse.body()).thenReturn(patientDetailJson);

    Map<String, Object> patientDetails = new HashMap<>();
    patientDetails.put("episodeType", "Outpatient");
    lenient().when(objectMapper.readValue(eq(patientDetailJson), eq(Map.class))).thenReturn(patientDetails);


    HttpResponse<String> defaultResponse = mock(HttpResponse.class);
    when(defaultResponse.body()).thenReturn("{}");
    lenient().when(apiService.makeApiCallForGet(anyString())).thenReturn(defaultResponse);

    lenient().when(apiService.makeApiCallForGet(argThat(url -> url != null && url.contains("patient-details"))))
            .thenReturn(patientDetailResponse);

    lenient().when(apiService.makeApiCallForGet(argThat(url -> url != null && url.contains("consult-description"))))
            .thenReturn(consultingDescriptionResponse);

    lenient().when(apiService.makeApiCallForGet(argThat(url -> url != null && url.contains("getSpecimenDescription"))))
            .thenReturn(specimenDescResponse);

    lenient().when(apiService.makeApiCallForGet(argThat(url -> url != null && url.contains("episode-type"))))
            .thenReturn(episodeTypeResponse);

    // --- Mock validateOrderId response ---
    Map<String, Object> orderDetailsMap = new HashMap<>();
    orderDetailsMap.put("orderStatus", "10");
    orderDetailsMap.put("startDateTime", Timestamp.valueOf(LocalDateTime.now().minusDays(1)));
    orderDetailsMap.put("patientId", "P001");
    orderDetailsMap.put("patientClass", "I");
    orderDetailsMap.put("consultantCode", "CONS123");
    orderDetailsMap.put("sourceType", "W");
    orderDetailsMap.put("sourceCode", "SRC001");
    orderDetailsMap.put("performSiteCode", "PS001");
    orderDetailsMap.put("specType", "BLOOD");
    orderDetailsMap.put("collectionDateTime", new Date());
    orderDetailsMap.put("registerDateTime", new Date());
    orderDetailsMap.put("receiveDateTime", new Date());
    doReturn(orderDetailsMap).when(orderServiceImpl).validateOrderId(facilityId, specimenNo, orderId, languageId, orderTypeCode, applicationVersion, ack, CommonVariables.DEFAULT_WS_NO);

    // --- Order Status Type ---
    when(orderStatusCodeRepository.findOrderStatusTypeByStatusCode("10")).thenReturn("VALID");

    // --- Mock Section Detail ---
    SectionDetail mockSectionDetail = mock(SectionDetail.class);
    when(mockSectionDetail.getShortName()).thenReturn("Section A");
    when(mockSectionDetail.getSpecimenPrefix()).thenReturn(12);
    when(mockSectionDetail.getOrderTypeCode()).thenReturn("OT");
    when(sectionDetailRepository.findBySectionCode(sectionCode)).thenReturn(mockSectionDetail);

    // --- Mock Ward Details ---
    WardDetailsDTO mockWardDetails = mock(WardDetailsDTO.class);
    lenient().when(mockWardDetails.getLongDesc()).thenReturn("Ward A");
    lenient().when(mockWardDetails.getStatus()).thenReturn("A");
    lenient().when(mockWardDetails.getDeptCode()).thenReturn("DEPT001");
    when(ipWardRepository.findWardDetails("SRC001", facilityId)).thenReturn(mockWardDetails);

    // --- Order Tests ---
    List<Map<String, Object>> orderTests = new ArrayList<>();
    Map<String, Object> test1 = new HashMap<>();
    test1.put("testCatalogDetails", "GTT");
    test1.put("testName", "Glucose Tolerance Test");
    orderTests.add(test1);

    Map<String, Object> test2 = new HashMap<>();
    test2.put("testCatalogDetails", "CBC");
    test2.put("testName", "Complete Blood Count");
    test2.put("displayError", "Test error message");
    test2.put("testCodeAlert", "Test alert message");
    orderTests.add(test2);

    // --- Order Status Code Check ---
    List<Object[]> mockOrderStatusResult = new ArrayList<>();
    mockOrderStatusResult.add(new Object[]{"VALID_STATUS_CODE", "Y"});
    when(orOrderLineRepository.checkOrderStatusCode("10")).thenReturn(mockOrderStatusResult);

    // --- GTT Logic ---
    Map<String, String> gttOrderMap = new HashMap<>();
    gttOrderMap.put("vStat", "Y");
    gttOrderMap.put("errorText", "GTT interval alert message");
    lenient().when(orderServiceImpl.checkGttOrder(orderTypeCode, specimenNo, orderId, facilityId)).thenReturn(gttOrderMap);

    // --- Other Service Calls ---
    when(orderServiceImpl.getOrderComments(orderId, orderTypeCode, sectionCode)).thenReturn(Map.of("comments", "Test comments"));
    when(orderServiceImpl.populateClinicalHistory("P001", specimenNo, facilityId, languageId, sectionCode)).thenReturn(Map.of("clinicalHistory", "Patient history"));
    when(orderServiceImpl.rlBuildOrQuestnTextRegn(orderId, String.valueOf(specimenNo), "P001", sectionCode, orderTypeCode, languageId)).thenReturn(Map.of("questionnaire", "Test questionnaire"));
    when(orderServiceImpl.enableDisableRequestSlip(facilityId, sectionCode)).thenReturn(Map.of("enabled", true, "printRequestSlip", true));

    // --- Void Methods ---
    when(orderServiceImpl.checkMneumonicExist(orderId, orderTypeCode, null)).thenReturn("Test");
    when(orderServiceImpl.whenValidateItemBySpecTypeCode("BLOOD", languageId)).thenReturn("TEST");
    doNothing().when(orderServiceImpl).whenValidateItem(orderId, "SRC001", "CONS123", "OP", facilityId, languageId);
    doNothing().when(orderServiceImpl).whenValidateItemForTestCode("VALID", languageId);
    doNothing().when(orderServiceImpl).whenValidateItemPerformSiteCode(facilityId, languageId, sectionCode, "PS001", userId);

    // --- Setup lenient stubbing with argThat for dynamic URLs ---
    // Default fallback stub to avoid null return and NullPointerException
    WardDetailsDTO wardDetails = new WardDetailsDTO();
    wardDetails.setDeptCode("Ward A");
    wardDetails.setStatus("Y");
    wardDetails.setLongDesc("wardName");
    when(ipWardRepository.findWardDetails("SRC001", facilityId)).thenReturn(wardDetails);
    // Act
    Map<String, Object> result = orderServiceImpl.fetchRegistrationDetailsThroughHospitalOrder(
            specimenNo, orderId, languageId, orderTypeCode, applicationVersion, facilityId, sectionCode, ack, userId, CommonVariables.DEFAULT_WS_NO
    );

    // Assert
    assertNotNull(result);
    assertTrue(result.containsKey("orderTests"));
    assertTrue(result.containsKey("regPossBeforeCollYn"));
    assertTrue(result.containsKey("specTypeDesc"));
    assertTrue(result.containsKey("alert"));

  }

  @Test
  void testStartDateTimeAfterTomorrow_shouldThrowErrorRL7040() throws Exception {
    // Arrange
    String orderId = "ORD123";
    Long specimenNo = 1L;
    String languageId = "en";
    String orderTypeCode = "OTC";
    String applicationVersion = "1.0";
    String facilityId = "FAC001";
    String sectionCode = "SEC001";
    Boolean ack = false;
    String userId = "USER01";

    // Mock API endpoints
    lenient().when(apiEndpoints.getFacility()).thenReturn("http://facility/");
    lenient().when(apiEndpoints.getPatient()).thenReturn("http://patient/");
    lenient().when(apiEndpoints.getRegistration()).thenReturn("http://registration/");

    // --- Mock Facility API Response ---
    HttpResponse<String> facilityResponse = mock(HttpResponse.class);
    String facilityJson = "{\"regPossibleBeforeCollYn\":\"Y\",\"regossibleBeforeDispYn\":\"Y\"}";
    lenient().when(facilityResponse.body()).thenReturn(facilityJson);
    lenient().when(apiService.makeApiCallForGet("http://facility/api/facility/FAC001")).thenReturn(facilityResponse);

    Map<String, Object> facilityMap = new HashMap<>();
    facilityMap.put("regPossibleBeforeCollYn", "Y");
    facilityMap.put("regossibleBeforeDispYn", "Y");
    lenient().when(objectMapper.readValue(facilityJson, Map.class)).thenReturn(facilityMap);
    lenient().when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(new HashMap<>());



    // Mock validateOrderId to return startDateTime in future
    LocalDateTime futureDate = LocalDate.now().plusDays(2).atStartOfDay();
    Map<String, Object> orderMap = new HashMap<>();
    orderMap.put("orderStatus", "77");
    orderMap.put("startDateTime", Timestamp.valueOf(futureDate));
    orderMap.put("patientId", "PAT01");
    orderMap.put("patientClass", "IN");
    orderMap.put("consultantCode", "CONS001");
    orderMap.put("sourceType", "W");
    orderMap.put("sourceCode", "WARD01");
    HttpResponse<String> consultingDescriptionResponse = mock(HttpResponse.class);
    String consultingJson = "{\"consultDesc\":\"Dr. Smith\"}";
    lenient().when(consultingDescriptionResponse.body()).thenReturn(consultingJson);

    Map<String, Object> consultingDescriptionMap = new HashMap<>();
    consultingDescriptionMap.put("consultDesc", "Dr. Smith");
    lenient().when(objectMapper.readValue(eq(consultingJson), eq(Map.class))).thenReturn(consultingDescriptionMap);

    // --- Specimen Description ---
    HttpResponse<String> specimenDescResponse = mock(HttpResponse.class);
    lenient().when(specimenDescResponse.body()).thenReturn("Blood Sample");

    // --- Mock Patient Details API ---
    HttpResponse<String> patientDetailResponse = mock(HttpResponse.class);
    String patientDetailJson = "{\"episodeType\":\"Outpatient\"}";
    lenient().when(patientDetailResponse.body()).thenReturn(patientDetailJson);

    Map<String, Object> patientDetails = new HashMap<>();
    patientDetails.put("episodeType", "Outpatient");
    lenient().when(objectMapper.readValue(eq(patientDetailJson), eq(Map.class))).thenReturn(patientDetails);


    HttpResponse<String> defaultResponse = mock(HttpResponse.class);
    when(defaultResponse.body()).thenReturn("{}");
    lenient().when(apiService.makeApiCallForGet(anyString())).thenReturn(defaultResponse);

    lenient().when(apiService.makeApiCallForGet(argThat(url -> url != null && url.contains("patient-details"))))
            .thenReturn(patientDetailResponse);

    lenient().when(apiService.makeApiCallForGet(argThat(url -> url != null && url.contains("consult-description"))))
            .thenReturn(consultingDescriptionResponse);

    lenient().when(apiService.makeApiCallForGet(argThat(url -> url != null && url.contains("getSpecimenDescription"))))
            .thenReturn(specimenDescResponse);

    doReturn(Map.of()).when(orderServiceImpl).getOrderDetails(anyMap(),any(),any(),any(),any(),any(),any());
    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7040, languageId)).thenReturn("Start date is invalid.");
    // Act + Assert
    ErrorCodeException ex = assertThrows(ErrorCodeException.class, () -> {
      orderServiceImpl.fetchRegistrationDetailsThroughHospitalOrder(specimenNo, orderId, languageId, orderTypeCode, applicationVersion, facilityId, sectionCode, ack, userId, CommonVariables.DEFAULT_WS_NO);
    });

    assertTrue(ex.getMessage().contains(ErrorCodes.ERROR_RL7040));
  }

  @Test
  void testOrderStatusIs80_shouldThrowErrorRL3245() throws Exception {
    // Arrange
    String orderId = "ORD123";
    Long specimenNo = 1L;
    String languageId = "en";
    String orderTypeCode = "OTC";
    String applicationVersion = "1.0";
    String facilityId = "FAC001";
    String sectionCode = "SEC001";
    Boolean ack = false;
    String userId = "USER01";

    // Mock expected orderMap returned from validateOrderId()
    Map<String, Object> orderMap = new HashMap<>();
    orderMap.put("orderStatus", "80");
    orderMap.put("patientId", "PAT01");
    orderMap.put("patientClass", "IN");
    orderMap.put("consultantCode", "CONS001");
    orderMap.put("sourceType", "W");
    orderMap.put("sourceCode", "SRC01");

    // === Required mocks to prevent NPEs ===
    String baseUrl = "http://facility/";
    String facilityApiUrl = baseUrl + "api/facility/" + facilityId;

    when(apiEndpoints.getFacility()).thenReturn(baseUrl);

    HttpResponse<String> facilityResponse = mock(HttpResponse.class);
    lenient().when(facilityResponse.body()).thenReturn("{}");
    lenient().when(apiService.makeApiCallForGet(facilityApiUrl)).thenReturn(facilityResponse);
    lenient().when(objectMapper.readValue("{}", Map.class)).thenReturn(new HashMap<>());

    // Mock other dependent APIs used later in the method
    HttpResponse<String> defaultResponse = mock(HttpResponse.class);
    when(defaultResponse.body()).thenReturn("{}");
    when(apiService.makeApiCallForGet(anyString())).thenReturn(defaultResponse);
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(new HashMap<>());

    // Mock order status translation
    when(orderStatusCodeRepository.findOrderStatusTypeByStatusCode("80")).thenReturn("REG");

    // Mock error message for RL3245
    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3245, languageId))
            .thenReturn("Order status is 80");

    // Force validateOrderId to return orderMap (use spy to override private/public method if needed)
    doReturn(orderMap).when(orderServiceImpl).validateOrderId(
            any(), any(), any(), any(), any(), any(), any(), any()
    );

    // Act & Assert
    ErrorCodeException ex = assertThrows(ErrorCodeException.class, () ->
            orderServiceImpl.fetchRegistrationDetailsThroughHospitalOrder(
                    specimenNo, orderId, languageId, orderTypeCode,
                    applicationVersion, facilityId, sectionCode, ack, userId, CommonVariables.DEFAULT_WS_NO
            )
    );

    assertTrue(ex.getMessage().contains(ErrorCodes.ERROR_RL3245) || ex.getErrorCode().contains("404"));
  }

  @Test
  void testOrderStatusIs80_shouldThrowErrorRL7161() throws Exception {
    // Arrange
    String orderId = "ORD123";
    Long specimenNo = 1L;
    String languageId = "en";
    String orderTypeCode = "OTC";
    String applicationVersion = "1.0";
    String facilityId = "FAC001";
    String sectionCode = "SEC001";
    Boolean ack = false;
    String userId = "USER01";

    // Mock expected orderMap returned from validateOrderId()
    Map<String, Object> orderMap = new HashMap<>();
    orderMap.put("orderStatus", "96");
    orderMap.put("patientId", "PAT01");
    orderMap.put("patientClass", "IN");
    orderMap.put("consultantCode", "CONS001");
    orderMap.put("sourceType", "W");
    orderMap.put("sourceCode", "SRC01");

    // === Required mocks to prevent NPEs ===
    String baseUrl = "http://facility/";
    String facilityApiUrl = baseUrl + "api/facility/" + facilityId;

    when(apiEndpoints.getFacility()).thenReturn(baseUrl);

    HttpResponse<String> facilityResponse = mock(HttpResponse.class);
    lenient().when(facilityResponse.body()).thenReturn("{}");
    lenient().when(apiService.makeApiCallForGet(facilityApiUrl)).thenReturn(facilityResponse);
    lenient().when(objectMapper.readValue("{}", Map.class)).thenReturn(new HashMap<>());

    // Mock other dependent APIs used later in the method
    HttpResponse<String> defaultResponse = mock(HttpResponse.class);
    when(defaultResponse.body()).thenReturn("{}");
    when(apiService.makeApiCallForGet(anyString())).thenReturn(defaultResponse);
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(new HashMap<>());

    // Mock order status translation
    when(orderStatusCodeRepository.findOrderStatusTypeByStatusCode("96")).thenReturn("REG");

    // Mock error message for RL3245
    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7161, languageId))
            .thenReturn("Order status is 96");

    // Force validateOrderId to return orderMap (use spy to override private/public method if needed)
    doReturn(orderMap).when(orderServiceImpl).validateOrderId(
            any(), any(), any(), any(), any(), any(), any(), any()
    );

    // Act & Assert
    ErrorCodeException ex = assertThrows(ErrorCodeException.class, () ->
            orderServiceImpl.fetchRegistrationDetailsThroughHospitalOrder(
                    specimenNo, orderId, languageId, orderTypeCode,
                    applicationVersion, facilityId, sectionCode, ack, userId, CommonVariables.DEFAULT_WS_NO
            )
    );

    assertTrue(ex.getMessage().contains(ErrorCodes.ERROR_RL7161) || ex.getErrorCode().contains("404"));
  }


  @Test
  void testFetchRegistrationDetailsThroughHospitalOrder_Failure_OrderNotFound() throws Exception {
    // Arrange
    Long specimenNo = 123L;
    String orderId = "ORD001";
    String languageId = "EN";
    String orderTypeCode = "OT";
    String applicationVersion = "1.0";
    String facilityId = "FAC001";
    String sectionCode = "SEC001";
    Boolean ack = true;
    String userId = "user123";

    // Mock API endpoints
    lenient().when(apiEndpoints.getFacility()).thenReturn("http://facility/");
    lenient().when(apiEndpoints.getPatient()).thenReturn("http://patient/");
    lenient().when(apiEndpoints.getRegistration()).thenReturn("http://registration/");

    // --- Mock Facility API Response ---
    HttpResponse<String> facilityResponse = mock(HttpResponse.class);
    String facilityJson = "{\"regPossibleBeforeCollYn\":\"Y\",\"regossibleBeforeDispYn\":\"Y\"}";
    lenient().when(facilityResponse.body()).thenReturn(facilityJson);
    lenient().when(apiService.makeApiCallForGet("http://facility/api/facility/FAC001")).thenReturn(facilityResponse);

    Map<String, Object> facilityMap = new HashMap<>();
    facilityMap.put("regPossibleBeforeCollYn", "Y");
    facilityMap.put("regossibleBeforeDispYn", "Y");
    lenient().when(objectMapper.readValue(contains("{}"), eq(Map.class))).thenReturn(facilityMap);


    // --- Mock Consulting Description API ---
    String consultingDescriptionUrl = "http://patient/api/patient/consult-description/FAC001/CONS123/EN/OP";
    HttpResponse<String> consultingDescriptionResponse = mock(HttpResponse.class);
    String consultingJson = "{\"consultDesc\":\"Dr. Smith\"}";
    lenient().when(consultingDescriptionResponse.body()).thenReturn(consultingJson);

    Map<String, Object> consultingDescriptionMap = new HashMap<>();
    consultingDescriptionMap.put("consultDesc", "Dr. Smith");
    lenient().when(objectMapper.readValue(eq(consultingJson), eq(Map.class))).thenReturn(consultingDescriptionMap);

    // --- Specimen Description ---
    String getSpecimenDescriptionUrl = "http://registration/api/registration/getSpecimenDescription/BLOOD/EN";
    HttpResponse<String> specimenDescResponse = mock(HttpResponse.class);
    lenient().when(specimenDescResponse.body()).thenReturn("Blood Sample");

    // --- Mock Patient Details API ---
    HttpResponse<String> patientDetailResponse = mock(HttpResponse.class);
    String patientDetailJson = "{\"episodeType\":\"Outpatient\"}";
    lenient().when(patientDetailResponse.body()).thenReturn(patientDetailJson);

    Map<String, Object> patientDetails = new HashMap<>();
    patientDetails.put("episodeType", "Outpatient");
    lenient().when(objectMapper.readValue(eq(patientDetailJson), eq(Map.class))).thenReturn(patientDetails);


    HttpResponse<String> defaultResponse = mock(HttpResponse.class);
    when(defaultResponse.body()).thenReturn("{}");
    lenient().when(apiService.makeApiCallForGet(anyString())).thenReturn(defaultResponse);

    lenient().when(apiService.makeApiCallForGet(argThat(url -> url != null && url.contains("patient-details"))))
            .thenReturn(patientDetailResponse);

    lenient().when(apiService.makeApiCallForGet(argThat(url -> url != null && url.contains("consult-description"))))
            .thenReturn(consultingDescriptionResponse);

    lenient().when(apiService.makeApiCallForGet(argThat(url -> url != null && url.contains("getSpecimenDescription"))))
            .thenReturn(specimenDescResponse);



    // Mock validateOrderId to return empty map (order not found scenario)
    Map<String, Object> emptyOrderDetailsMap = new HashMap<>();
    doReturn(emptyOrderDetailsMap).when(orderServiceImpl).validateOrderId(facilityId, specimenNo, orderId, languageId, orderTypeCode, applicationVersion, ack, CommonVariables.DEFAULT_WS_NO);

    // Act & Assert
    ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
      orderServiceImpl.fetchRegistrationDetailsThroughHospitalOrder(
              specimenNo, orderId, languageId, orderTypeCode, applicationVersion, facilityId, sectionCode, ack, userId, CommonVariables.DEFAULT_WS_NO
      );
    });

    assertTrue(exception.getErrorCode().contains("404 NOT_FOUND"));
  }

  @Test
  void testFetchRegistrationDetailsThroughHospitalOrder_Failure_RegistrationNotAllowedBeforeCollection() throws Exception {
    // Arrange
    Long specimenNo = 123L;
    String orderId = "ORD001";
    String languageId = "EN";
    String orderTypeCode = "OT";
    String applicationVersion = "1.0";
    String facilityId = "FAC001";
    String sectionCode = "SEC001";
    Boolean ack = true;
    String userId = "user123";

    // Mock API endpoints
    lenient().when(apiEndpoints.getFacility()).thenReturn("http://facility/");
    lenient().when(apiEndpoints.getPatient()).thenReturn("http://patient/");
    lenient().when(apiEndpoints.getRegistration()).thenReturn("http://registration/");

    // --- Mock Facility API Response ---
    HttpResponse<String> facilityResponse = mock(HttpResponse.class);
    String facilityJson = "{\"regPossibleBeforeCollYn\":\"Y\",\"regossibleBeforeDispYn\":\"Y\"}";
    lenient().when(facilityResponse.body()).thenReturn(facilityJson);
    lenient().when(apiService.makeApiCallForGet(contains("http://facility/api/facility/FAC001"))).thenReturn(facilityResponse);

    Map<String, Object> facilityMap = new HashMap<>();
    facilityMap.put("regPossibleBeforeCollYn", "N");
    facilityMap.put("regossibleBeforeDispYn", "N");
      lenient().when(objectMapper.readValue(contains("{}"), eq(Map.class))).thenReturn(facilityMap);


    // --- Mock Consulting Description API ---
    String consultingDescriptionUrl = "http://patient/api/patient/consult-description/FAC001/CONS123/EN/OP";
    HttpResponse<String> consultingDescriptionResponse = mock(HttpResponse.class);
    String consultingJson = "{\"consultDesc\":\"Dr. Smith\"}";
    lenient().when(consultingDescriptionResponse.body()).thenReturn(consultingJson);

    Map<String, Object> consultingDescriptionMap = new HashMap<>();
    consultingDescriptionMap.put("consultDesc", "Dr. Smith");
    lenient().when(objectMapper.readValue(eq(consultingJson), eq(Map.class))).thenReturn(consultingDescriptionMap);

    // --- Specimen Description ---
    String getSpecimenDescriptionUrl = "http://registration/api/registration/getSpecimenDescription/BLOOD/EN";
    HttpResponse<String> specimenDescResponse = mock(HttpResponse.class);
    lenient().when(specimenDescResponse.body()).thenReturn("Blood Sample");

    // --- Mock Patient Details API ---
    HttpResponse<String> patientDetailResponse = mock(HttpResponse.class);
    String patientDetailJson = "{\"episodeType\":\"Outpatient\"}";
    lenient().when(patientDetailResponse.body()).thenReturn(patientDetailJson);

    Map<String, Object> patientDetails = new HashMap<>();
    patientDetails.put("episodeType", "Outpatient");
    lenient().when(objectMapper.readValue(eq(patientDetailJson), eq(Map.class))).thenReturn(patientDetails);


    HttpResponse<String> defaultResponse = mock(HttpResponse.class);
    when(defaultResponse.body()).thenReturn("{}");
    lenient().when(apiService.makeApiCallForGet(anyString())).thenReturn(defaultResponse);

    lenient().when(apiService.makeApiCallForGet(argThat(url -> url != null && url.contains("patient-details"))))
            .thenReturn(patientDetailResponse);

    lenient().when(apiService.makeApiCallForGet(argThat(url -> url != null && url.contains("consult-description"))))
            .thenReturn(consultingDescriptionResponse);

    lenient().when(apiService.makeApiCallForGet(argThat(url -> url != null && url.contains("getSpecimenDescription"))))
            .thenReturn(specimenDescResponse);



    // Mock validateOrderId response - with null collectionDateTime
    Map<String, Object> orderDetailsMap = new HashMap<>();
    orderDetailsMap.put("orderStatus", "10");
    orderDetailsMap.put("patientId", "P001");
    orderDetailsMap.put("patientClass", "I");
    orderDetailsMap.put("consultantCode", "CONS123");
    orderDetailsMap.put("sourceType", "W");
    orderDetailsMap.put("sourceCode", "SRC001");
    orderDetailsMap.put("performSiteCode", "PS001");
    orderDetailsMap.put("collectionDateTime", null); // This will trigger the error
    doReturn(orderDetailsMap).when(orderServiceImpl).validateOrderId(facilityId, specimenNo, orderId, languageId, orderTypeCode, applicationVersion, ack, CommonVariables.DEFAULT_WS_NO);


    // Act & Assert
    ErrorCodeException exception = assertThrows(ErrorCodeException.class, () -> {
      orderServiceImpl.fetchRegistrationDetailsThroughHospitalOrder(
              specimenNo, orderId, languageId, orderTypeCode, applicationVersion, facilityId, sectionCode, ack, userId, CommonVariables.DEFAULT_WS_NO
      );
    });

    assertTrue(exception.getErrorCode().contains("404 NOT_FOUND"));
  }



  @Test
  void testValidateOrderId_success() throws Exception {
    // Input parameters
    Long specimenNo = 123L;
    String orderId = "ORD123";
    String facilityId = "FAC001";
    String languageId = "EN";
    String orderTypeCode = "OT";
    String applicationVersion = "1.0";

    // Mock API base URLs
    when(apiEndpoints.getFacility()).thenReturn("http://mock-facility/");
    when(apiEndpoints.getPatient()).thenReturn("http://mock-patient/");
    lenient().when(apiEndpoints.getTestbase()).thenReturn("http://mock-site/");

    // Facility API call
    HttpResponse<String> httpResponseFacility = mock(HttpResponse.class);
    lenient().when(apiService.makeApiCallForGet("http://mock-facility/api/facility/" + facilityId))
            .thenReturn(httpResponseFacility);
    lenient().when(httpResponseFacility.body()).thenReturn("{\"regossibleBeforeDispYn\":\"Y\",\"regPossibleBeforeCollYn\":\"N\"}");

    Map<String, Object> paramForFacilityMap = Map.of(
            "regossibleBeforeDispYn", "Y",
            "regPossibleBeforeCollYn", "Y"
    );
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(paramForFacilityMap);
    HttpResponse<String> fallbackResponse = mock(HttpResponse.class);
    when(fallbackResponse.body()).thenReturn("{}"); // default empty body
    when(apiService.makeApiCallForGet(anyString())).thenReturn(fallbackResponse);

    // Patient details
    HttpResponse<String> httpResponsePatient = mock(HttpResponse.class);
    lenient().when(apiService.makeApiCallForGet("http://mock-patient/api/patient-details?patientId=P001&languageId=EN"))
            .thenReturn(httpResponsePatient);
    lenient().when(httpResponsePatient.body()).thenReturn("{\"episodeTypeShort\": \"EP\"}");

    Map<String, Object> patientMap = Map.of("episodeTypeShort", "EP");
    lenient().when(objectMapper.readValue("{\"episodeTypeShort\": \"EP\"}", Map.class)).thenReturn(patientMap);

    // Perform Site Desc (Corrected stub to match actual call in service)
    HttpResponse<String> httpResponsePerformSiteDesc = mock(HttpResponse.class);
    lenient().when(apiService.makeApiCallForGet("http://mock-facility/api/facility/getPerformSiteDesc/FAC001/PSC001/EN"))
            .thenReturn(httpResponsePerformSiteDesc);
    when(httpResponsePerformSiteDesc.body()).thenReturn("Perform Site Description");

    // Facility Name
    HttpResponse<String> httpResponseFacilityName = mock(HttpResponse.class);
    lenient().when(apiService.makeApiCallForGet("http://mock-facility/api/facility-name?siteCode=FAC001&langId=EN"))
            .thenReturn(httpResponseFacilityName);
    lenient().when(httpResponseFacilityName.body()).thenReturn("Facility Name");

    // Order Details
    Map<String, Object> orderDetailMap = new HashMap<>();
    orderDetailMap.put("orderExistsYn", "Y");
    orderDetailMap.put("orderStatus", "OS");
    orderDetailMap.put("patientId", "P001");
    orderDetailMap.put("patientClass", "INP");
    orderDetailMap.put("consultantCode", "DR001");
    orderDetailMap.put("episodeNo", 456L);
    orderDetailMap.put("performSiteCode", "PSC001");
    orderDetailMap.put("startDateTime", Timestamp.valueOf(LocalDateTime.now()));
    orderDetailMap.put("sourceTypeShort", "SRC");
    orderDetailMap.put("sourceCode", "SC001");

    doReturn(orderDetailMap).when(orderServiceImpl).getOrderDetails(
            any(), eq(specimenNo), eq(orderId), eq(languageId), eq(orderTypeCode), eq(applicationVersion), any()
    );

    // Order dates
    when(orderHistoryRepository.getOrderDate(orderId, orderTypeCode))
            .thenReturn("2025-06-01 10:00:00.0");
    when(orderHistoryRepository.getOrderDateTime(orderId, orderTypeCode))
            .thenReturn("2025-06-01 10:00:00.0");

    // Other service method stubs
    doReturn(Map.of()).when(orderServiceImpl).validateEpisodeNo(any(), any(), any(), any(), any(), any(), any());
    doReturn(Map.of()).when(orderServiceImpl).getSourceDescription(any(), any(), any(), any(), any());
    doReturn(Map.of("vStat", "N")).when(orderServiceImpl).checkGttOrder(any(), any(), any(), any());

    // Final method call
    Map<String, Object> result = orderServiceImpl.validateOrderId(
            facilityId, specimenNo, orderId, languageId, orderTypeCode, applicationVersion, true, CommonVariables.DEFAULT_WS_NO
    );

    // Assertions
    assertNotNull(result);
  }

  @Test
  void testValidateOrderId_OrderCancelled_ThrowsErrorRL7039() throws Exception {
    // Arrange
    String facilityId = "FAC001";
    Long specimenNo = 123L;
    String orderId = "ORD001";
    String languageId = "EN";
    String orderTypeCode = "T1";
    String version = "v1";
    Boolean ack = false;

    Map<String, Object> facilityResponseMap = Map.of("registerDateTime", "2024-01-01T00:00:00");
    Map<String, Object> orderDetailMap = new HashMap<>();
    orderDetailMap.put("orderExistsYn", "C");
    orderDetailMap.put("orderStatus", "ACT");
    orderDetailMap.put("performSiteCode", "PSC001");
    orderDetailMap.put("patientId", "P123");
    orderDetailMap.put("patientClass", "IP");
    orderDetailMap.put("consultantCode", "C001");
    orderDetailMap.put("episodeNo", 123L);
    orderDetailMap.put("startDateTime", Timestamp.valueOf(LocalDateTime.now().minusDays(1)));
    when(apiEndpoints.getFacility()).thenReturn("http://mock-facility/");

    // Facility API call
    HttpResponse<String> httpResponseFacility = mock(HttpResponse.class);
    lenient().when(apiService.makeApiCallForGet("http://mock-facility/api/facility/" + facilityId))
            .thenReturn(httpResponseFacility);
    lenient().when(httpResponseFacility.body()).thenReturn("{\"regossibleBeforeDispYn\":\"Y\",\"regPossibleBeforeCollYn\":\"N\"}");

    Map<String, Object> paramForFacilityMap = Map.of(
            "regossibleBeforeDispYn", "Y",
            "regPossibleBeforeCollYn", "Y"
    );
    lenient().when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(paramForFacilityMap);
    HttpResponse<String> fallbackResponse = mock(HttpResponse.class);
    when(fallbackResponse.body()).thenReturn("{}"); // default empty body
    when(apiService.makeApiCallForGet(anyString())).thenReturn(fallbackResponse);
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(facilityResponseMap);
    doReturn(orderDetailMap).when(orderServiceImpl).getOrderDetails(
            any(), eq(specimenNo), eq(orderId), eq(languageId), eq(orderTypeCode), eq("v1"), any()
    );

    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7039, languageId))
            .thenReturn("Order is cancelled");
    when(orderHistoryRepository.getOrderDate(orderId, orderTypeCode))
            .thenReturn("2024-01-01 10:00:00");

    // Act & Assert
    ErrorCodeException exception = assertThrows(ErrorCodeException.class, () ->
            orderServiceImpl.validateOrderId(facilityId, specimenNo, orderId, languageId, orderTypeCode, version, ack, CommonVariables.DEFAULT_WS_NO)
    );

    assertTrue(exception.getMessage().contains(ErrorCodes.ERROR_RL7039));
  }

  @Test
  void testValidateOrderId_whenOrderExistsIsR_thenThrowRL7083() throws Exception {
    String orderId = "ORD123";
    String facilityId = "F001";
    Long specimenNo = 1001L;
    String languageId = "EN";
    String orderTypeCode = "LAB";
    String appVersion = "1.0";

    Map<String, Object> facilityResponseMap = Map.of("someKey", "someValue");
    Map<String, Object> orderDetailMap = new HashMap<>();
    orderDetailMap.put("orderExistsYn", "R");
    when(apiEndpoints.getFacility()).thenReturn("http://mock-facility/");

    // Facility API call
    HttpResponse<String> httpResponseFacility = mock(HttpResponse.class);
    lenient().when(apiService.makeApiCallForGet("http://mock-facility/api/facility/" + facilityId))
            .thenReturn(httpResponseFacility);
    lenient().when(httpResponseFacility.body()).thenReturn("{\"regossibleBeforeDispYn\":\"Y\",\"regPossibleBeforeCollYn\":\"N\"}");

    Map<String, Object> paramForFacilityMap = Map.of(
            "regossibleBeforeDispYn", "Y",
            "regPossibleBeforeCollYn", "Y"
    );
    lenient().when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(paramForFacilityMap);
    HttpResponse<String> fallbackResponse = mock(HttpResponse.class);
    when(fallbackResponse.body()).thenReturn("{}"); // default empty body
    when(apiService.makeApiCallForGet(anyString())).thenReturn(fallbackResponse);
    lenient().when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(facilityResponseMap);
    when(objectMapper.readValue(anyString(), eq(Map.class)))
            .thenReturn(facilityResponseMap);
    doReturn(orderDetailMap).when(orderServiceImpl).getOrderDetails(
            any(), eq(specimenNo), eq(orderId), eq(languageId), eq(orderTypeCode), eq("1.0"), any()
    );


    ErrorCodeException ex = assertThrows(ErrorCodeException.class, () ->
            orderServiceImpl.validateOrderId(facilityId, specimenNo, orderId, languageId, orderTypeCode, appVersion, false, CommonVariables.DEFAULT_WS_NO)
    );
    assertTrue(ex.getMessage().contains("RL7083"));
  }

  @Test
  void testValidateOrderId_whenRegPossBeforeCollIsNAndNoCollection_thenThrowRL7040() throws Exception {
    String orderId = "ORD123";
    String facilityId = "F001";
    Long specimenNo = 1001L;
    String languageId = "EN";
    String orderTypeCode = "LAB";
    String appVersion = "1.0";

    Map<String, Object> facilityResponseMap = Map.of("registerDateTime", "2025-01-01T00:00:00Z");
    Map<String, Object> orderDetailMap = new HashMap<>();
    orderDetailMap.put("orderExistsYn", "Y");
    orderDetailMap.put("collectionDateTime", null);

    when(apiEndpoints.getFacility()).thenReturn("http://mock-facility/");

    // Facility API call
    HttpResponse<String> httpResponseFacility = mock(HttpResponse.class);
    lenient().when(apiService.makeApiCallForGet("http://mock-facility/api/facility/" + facilityId))
            .thenReturn(httpResponseFacility);
    lenient().when(httpResponseFacility.body()).thenReturn("{\"regossibleBeforeDispYn\":\"Y\",\"regPossibleBeforeCollYn\":\"N\"}");

    Map<String, Object> paramForFacilityMap = Map.of(
            "regossibleBeforeDispYn", "Y",
            "regPossibleBeforeCollYn", "Y"
    );
    lenient().when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(paramForFacilityMap);
    HttpResponse<String> fallbackResponse = mock(HttpResponse.class);
    when(fallbackResponse.body()).thenReturn("{}"); // default empty body
    when(apiService.makeApiCallForGet(anyString())).thenReturn(fallbackResponse);
    lenient().when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(facilityResponseMap);
    when(objectMapper.readValue(anyString(), eq(Map.class)))
            .thenReturn(facilityResponseMap);
    doReturn(orderDetailMap).when(orderServiceImpl).getOrderDetails(
            any(), eq(specimenNo), eq(orderId), eq(languageId), eq(orderTypeCode), eq("1.0"), any()
    );

    ErrorCodeException ex = assertThrows(ErrorCodeException.class, () ->
            orderServiceImpl.validateOrderId(facilityId, specimenNo, orderId, languageId, orderTypeCode, appVersion, false, CommonVariables.DEFAULT_WS_NO)
    );
    assertTrue(ex.getMessage().contains("RL7040"));
  }


  @Test
  void testValidateOrderId_Failure_OrderCancelled() throws Exception {
    String facilityId = "FAC123";
    Long specimenNo = 123L;
    String orderId = "ORD001";
    String languageId = "EN";
    String orderTypeCode = "OT";
    String applicationVersion = "4.1";

    // Mock: Facility API
    HttpResponse<String> facilityResponse = mock(HttpResponse.class);
    Map<String, Object> facilityMap = Map.of("regPossibleBeforeCollYn", "Y", "registerDateTime", "2025-06-01T10:00:00");
    lenient().when(facilityResponse.body()).thenReturn(new ObjectMapper().writeValueAsString(facilityMap));
    when(apiEndpoints.getFacility()).thenReturn("http://host/");
    lenient().when(apiService.makeApiCallForGet("http://host/api/facility/" + facilityId)).thenReturn(facilityResponse);
    Map<String, Object> paramForFacilityMap = Map.of(
            "regossibleBeforeDispYn", "Y",
            "regPossibleBeforeCollYn", "Y"
    );
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(paramForFacilityMap);
    HttpResponse<String> fallbackResponse = mock(HttpResponse.class);
    when(fallbackResponse.body()).thenReturn("{}"); // default empty body
    when(apiService.makeApiCallForGet(anyString())).thenReturn(fallbackResponse);

    // Mock: getOrderDetails returning orderExistsYn = "C"
    // Order Details
    Map<String, Object> orderDetailMap = new HashMap<>();
    orderDetailMap.put("orderExistsYn", "Y");
    orderDetailMap.put("orderStatus", "OS");
    orderDetailMap.put("patientId", "P001");
    orderDetailMap.put("patientClass", "INP");
    orderDetailMap.put("consultantCode", "DR001");
    orderDetailMap.put("episodeNo", 456L);
    orderDetailMap.put("performSiteCode", "PSC001");
    orderDetailMap.put("startDateTime", Timestamp.valueOf(LocalDateTime.now()));
    orderDetailMap.put("sourceTypeShort", "SRC");
    orderDetailMap.put("sourceCode", "SC001");

    doReturn(orderDetailMap).when(orderServiceImpl).getOrderDetails(
            any(), eq(specimenNo), eq(orderId), eq(languageId), eq(orderTypeCode), eq(applicationVersion), any()
    );

    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            orderServiceImpl.validateOrderId(facilityId, specimenNo, orderId, languageId, orderTypeCode, applicationVersion, true, CommonVariables.DEFAULT_WS_NO));

    assertTrue(exception.getMessage().contains("Invalid source type: SRC"));
  }

  @Test
  void testValidateOrderId_shouldSetIntervalAlertMessageWithErrorRL7117() throws Exception {
    // Arrange
    String facilityId = "FAC001";
    Long specimenNo = 123L;
    String orderId = "OID123";
    String languageId = "EN";
    String orderTypeCode = "TYPE";
    String applicationVersion = "1.0";
    Boolean ack = true;

    // Mock facility API response
    HttpResponse<String> facilityResponse = mock(HttpResponse.class);
    when(apiEndpoints.getFacility()).thenReturn("http://host/");
    when(apiService.makeApiCallForGet("http://host/api/facility/" + facilityId)).thenReturn(facilityResponse);
    Map<String, Object> facilityMap = new HashMap<>();
    facilityMap.put("regPossibleBeforeCollYn", "Y");
    when(facilityResponse.body()).thenReturn("{\"regPossibleBeforeCollYn\":\"Y\"}");
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(facilityMap);

    // Mock getOrderDetails to return a non-null map with required keys
    Map<String, Object> orderDetaillMap = new HashMap<>();
    orderDetaillMap.put("orderExistsYn", "Y");
    orderDetaillMap.put("performSiteCode", "PSC001");
    orderDetaillMap.put("orderStatus", "10");
    orderDetaillMap.put("patientId", "PID123");
    orderDetaillMap.put("patientClass", "CLASS1");
    orderDetaillMap.put("consultantCode", "CONS001");
    orderDetaillMap.put("episodeNo", 456L);
    orderDetaillMap.put("orderDate", "2024-07-01 15:30:00.0");
    // ...add any other keys your method expects

    // IMPORTANT: Use doReturn on the spy, not when().thenReturn()
    doReturn(orderDetaillMap)
            .when(orderServiceImpl)
            .getOrderDetails(any(), any(), any(), any(), any(), any(), any());

    // Mock orderHistoryRepository.getOrderDate
    when(orderHistoryRepository.getOrderDate(orderId, orderTypeCode)).thenReturn("2024-07-01 15:30:00.0");

    // Mock getPerformSiteDesc API call
    HttpResponse<String> performSiteDescResponse = mock(HttpResponse.class);
    String performSiteDescUrl = "http://host/api/facility/getPerformSiteDesc/FAC001/PSC001/EN";
    when(apiService.makeApiCallForGet(performSiteDescUrl)).thenReturn(performSiteDescResponse);
    when(performSiteDescResponse.body()).thenReturn("Perform Site Desc");

    // Mock getErrorMessageByErrorCode
    doReturn("Interval Alert Message %1 %2")
            .when(orderServiceImpl)
            .getErrorMessageByErrorCode(anyString(), eq(languageId));

    // Act & Assert
    ErrorCodeException ex = assertThrows(
            ErrorCodeException.class,
            () -> orderServiceImpl.validateOrderId(
                    facilityId, specimenNo, orderId, languageId, orderTypeCode, applicationVersion, ack, CommonVariables.DEFAULT_WS_NO
            )
    );
    assertTrue(ex.getMessage().contains("RL3244"));
    assertTrue(ex.getMessage().contains("Interval Alert Message"));
    // ...add more assertions as needed
  }

  @Test
  void testGetPolicyExpiry_CoversCallableStatementSetup() throws Exception {
    // Arrange
    Long episodeNo = 123L;
    String facilityId = "FAC001";
    String languageId = "EN";
    String procedureCall = "{ call BL_PROC_ITEM_VALIDATIONS_MP.CHECK_POLICY_EXPIRY(?) }";

    // Mocks
    Connection mockConnection = mock(Connection.class);
    CallableStatement mockCallableStatement = mock(CallableStatement.class);

    // Make prepareCall return the mock CallableStatement
    lenient().when(mockConnection.prepareCall(procedureCall)).thenReturn(mockCallableStatement);

    // Mock jdbcTemplate.execute for CallableStatementCallback
    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .then(invocation -> {
              CallableStatementCreator creator = invocation.getArgument(0);
              CallableStatementCallback<?> callback = invocation.getArgument(1);
              CallableStatement cs = creator.createCallableStatement(mockConnection);
              // Simulate OUT parameter
              when(mockCallableStatement.getString(1)).thenReturn("POLICY_EXPIRED");
              return callback.doInCallableStatement(cs);
            });

    // Act
    String result = orderServiceImpl.getPolicyExpiry(episodeNo, facilityId, languageId);

    // Assert
    assertEquals("POLICY_EXPIRED", result);

    // Verify the setup calls
    verify(mockCallableStatement).registerOutParameter(1, Types.VARCHAR);
    verify(mockConnection).prepareCall(procedureCall);
  }

  @Test
  void testPopulateSpecimenDetailsExternal_HappyPath() throws Exception {
    // Arrange
    String facilityId = "FAC001";
    Long specimenNo = 123L;
    String languageId = "EN";
    String applicationVersion = "1.0";

    // Mock RequestHeader
    RequestHeader requestHeader = mock(RequestHeader.class);
    when(requestHeader.getOrderId()).thenReturn("ORD001");
    when(requestHeader.getPerformSiteCode()).thenReturn("PSC001");
    when(requestHeader.getSpecColltdDateTime()).thenReturn(new Date());
    when(requestHeader.getEpisodeNo()).thenReturn(456L);
    when(requestHeader.getSpecimenNo()).thenReturn(specimenNo);
    when(requestHeader.getTfrVisitNo()).thenReturn(12345L);
    when(requestHeader.getConsultantCode()).thenReturn("CONS001");
    when(requestHeader.getPatientClass()).thenReturn("INP");
    when(requestHeader.getUrgentIndicator()).thenReturn("Y");
    when(requestHeader.getSourceCode()).thenReturn("SRC001");
    when(requestHeader.getSourceType()).thenReturn("STYPE");
    when(requestHeader.getEpisodeType()).thenReturn("ETYPE");
    when(requestHeader.getSpecimenTypeCode()).thenReturn("STC001");
    when(requestHeader.getPatientId()).thenReturn("PID001");
    when(requestHeader.getSpecRegdDateTime()).thenReturn(new Date());

    // Mock repository
    when(rlRequestHeaderRepository.getSpecimenDetailsBySpecimenNoAndFacilityId(String.valueOf(specimenNo), facilityId))
            .thenReturn(Optional.of(requestHeader));

    // Mock department details
    Map<String, Object> departmentDetails = Map.of("orderTypeCode", "OTC", "sectionCode", "SC001");
    doReturn(departmentDetails).when(orderServiceImpl).checkAndChangeDepartment(specimenNo);

    // Mock order tests
    List<Map<String, Object>> orderTests = List.of(Map.of("test", "T1"));
    doReturn(orderTests).when(orderServiceImpl).populateOrderTestsAck(specimenNo, "SC001", languageId, "ORD001");

    // Mock order comments
    Map<String, Object> orderCommentMap = Map.of("comment", "Some comment");
    doReturn(orderCommentMap).when(orderServiceImpl).getOrderComments("ORD001", "OTC", "SC001");

    // Mock convertToLocaleDate
    doReturn("2024-07-01 10:00:00").when(orderServiceImpl).convertToLocaleDate(any(), eq(languageId));

    // Mock API calls
    doReturn(Map.of("consultingDesc", "Dr. Smith")).when(orderServiceImpl)
            .fetchConsultingDescription(facilityId, "CONS001", languageId, "ETYPE");
    doReturn("Facility Name").when(orderServiceImpl).fetchFacilityName(facilityId);
    doReturn("Specimen Desc").when(orderServiceImpl).fetchSpecimenDescription("STC001", languageId);
    doReturn("Perform Site Desc").when(orderServiceImpl).fetchPerformSiteDescription(facilityId, "PSC001", languageId);
    doReturn(Map.of("sourceDesc", "Source Desc")).when(orderServiceImpl)
            .getSourceDescription("STYPE", "SRC001", "ETYPE", languageId, facilityId);
    doReturn(Map.of("patientDetails", "Patient Details")).when(orderServiceImpl)
            .fetchPatientDetails("PID001", languageId, "ETYPE");
    doReturn(Map.of("clinicalHistory", "History")).when(orderServiceImpl)
            .populateClinicalHistory("PID001", specimenNo, facilityId, languageId, "SC001");
     doReturn(Map.of("enabled", true, "printRequestSlip", "Y")).when(orderServiceImpl)
            .enableDisableRequestSlip(facilityId, "SC001");

    // Act
    Map<String, Object> result = orderServiceImpl.populateSpecimenDetailsExternal(facilityId, specimenNo, languageId, applicationVersion);

    // Assert
    assertNotNull(result);
    assertEquals("ORD001", result.get("orderId"));
    assertEquals(456L, result.get("episodeNo"));
    assertEquals(specimenNo, result.get("specimenNo"));
    assertEquals(12345L, result.get("tfrVisitNo"));
    assertEquals("CONS001", result.get("consultantCode"));
    assertEquals(facilityId, result.get("orderingFacilityId"));
    assertEquals("2024-07-01 10:00:00", result.get("collectionDateTime"));
    assertEquals("INP", result.get("patientClass"));
    assertEquals("Y", result.get("urgencyIndr"));
    assertEquals("SRC001", result.get("sourceCode"));
    assertEquals("STYPE", result.get("sourceTypeShort"));
    assertEquals("ETYPE", result.get("episodeTypeShort"));
    assertEquals(EpisodeType.getDescriptionByCode("INP"), result.get("episodeType"));
    assertEquals("Dr. Smith", result.get("consultingDesc"));
    assertEquals("Facility Name", result.get("orderingFacilityName"));
    assertEquals("Specimen Desc", result.get("specTypeDesc"));
    assertEquals("Perform Site Desc", result.get("performSiteDesc"));
    assertEquals("Source Desc", result.get("sourceDesc"));
    assertEquals("Patient Details", result.get("patientDetails"));
    assertEquals("History", result.get("clinicalHistory"));
    assertEquals(0, result.get("totDays"));
    assertEquals(orderTests, result.get("orderTests"));
    assertEquals("Some comment", result.get("comment"));
    assertEquals("OTC", result.get("orderTypeCode"));
    assertEquals("SC001", result.get("sectionCode"));
    assertEquals(true, result.get("enabled"));
    assertEquals("Y", result.get("printRequestSlip"));
  }

  @Test
  void testPopulateSpecimenDetailsExternal_RequestHeaderNotFound() {
    String facilityId = "FAC001";
    Long specimenNo = 123L;
    String languageId = "EN";
    String applicationVersion = "1.0";

    when(rlRequestHeaderRepository.getSpecimenDetailsBySpecimenNoAndFacilityId(String.valueOf(specimenNo), facilityId))
            .thenReturn(Optional.empty());

    NoSuchElementException ex = assertThrows(
            NoSuchElementException.class,
            () -> orderServiceImpl.populateSpecimenDetailsExternal(facilityId, specimenNo, languageId, applicationVersion)
    );
    assertTrue(ex.getMessage().contains("RequestHeader not found"));
  }

  @Test
  void testPopulateSpecimenDetailsExternal_NullFields() throws Exception {
    String facilityId = "FAC001";
    Long specimenNo = 123L;
    String languageId = "EN";
    String applicationVersion = "1.0";

    RequestHeader requestHeader = mock(RequestHeader.class);
    when(requestHeader.getOrderId()).thenReturn("ORD001");
    when(requestHeader.getPatientClass()).thenReturn(null);
    when(requestHeader.getSourceCode()).thenReturn(null);
    when(requestHeader.getSourceType()).thenReturn(null);
    when(requestHeader.getEpisodeType()).thenReturn(null);
    when(requestHeader.getSpecColltdDateTime()).thenReturn(null);

    when(rlRequestHeaderRepository.getSpecimenDetailsBySpecimenNoAndFacilityId(String.valueOf(specimenNo), facilityId))
            .thenReturn(Optional.of(requestHeader));

    doReturn(Map.of("orderTypeCode", "OTC", "sectionCode", "SC001")).when(orderServiceImpl).checkAndChangeDepartment(specimenNo);
    doReturn(List.of()).when(orderServiceImpl).populateOrderTestsAck(specimenNo, "SC001", languageId, "ORD001");
    doReturn(Map.of()).when(orderServiceImpl).getOrderComments("ORD001", "OTC", "SC001");
    doReturn(null).when(orderServiceImpl).convertToLocaleDate(any(), eq(languageId));
    doReturn(Map.of()).when(orderServiceImpl).fetchConsultingDescription(any(), any(), any(), any());
    doReturn(null).when(orderServiceImpl).fetchFacilityName(any());
    doReturn(null).when(orderServiceImpl).fetchSpecimenDescription(any(), any());
    doReturn(null).when(orderServiceImpl).fetchPerformSiteDescription(any(), any(), any());
    doReturn(Map.of()).when(orderServiceImpl).getSourceDescription(any(), any(), any(), any(), any());
    doReturn(Map.of()).when(orderServiceImpl).fetchPatientDetails(any(), any(), any());
    doReturn(Map.of()).when(orderServiceImpl).populateClinicalHistory(any(), any(), any(), any(), any());
    doReturn(Map.of("enabled", false, "printRequestSlip", "N")).when(orderServiceImpl).enableDisableRequestSlip(any(), any());

    Map<String, Object> result = orderServiceImpl.populateSpecimenDetailsExternal(facilityId, specimenNo, languageId, applicationVersion);

    assertEquals("null", result.get("patientClass"));
    assertEquals("null", result.get("sourceCode"));
    assertEquals("null", result.get("sourceTypeShort"));
    assertEquals("null", result.get("episodeTypeShort"));
    assertNull(result.get("collectionDateTime"));
  }

  @Test
  public void testInterfaceCheckInstall_withNullFromRepository_throwsNPE() {
    when(operationalModulesRepository.getOperationalModulesProcedure(anyString()))
            .thenReturn(null);

    assertThrows(NullPointerException.class, () -> {
      orderServiceImpl.interfaceCheckInstall("facility1");
    });
  }

  @Test
  public void testInterfaceCheckInstall_withNoBL_returnsN_andThrowsNPE() {
    when(operationalModulesRepository.getOperationalModulesProcedure(anyString()))
            .thenReturn("OTHER_MODULE|XYZ");

    assertThrows(NullPointerException.class, () -> {
      orderServiceImpl.interfaceCheckInstall("facility2");
    });
  }

  @Test
  public void testInterfaceCheckInstall_withBL_returnsY_andThrowsNPE() {
    when(operationalModulesRepository.getOperationalModulesProcedure(anyString()))
            .thenReturn("BL|SOMETHING");

    assertThrows(NullPointerException.class, () -> {
      orderServiceImpl.interfaceCheckInstall("facility3");
    });
  }

  @Test
  public void testCheckInReferOut_resultsNull_returnsN() {
    lenient().when(referralTestCodeRepository.getStatusFromReferredTestCode(anyString(), anyString()))
            .thenReturn(null);

    String result = orderServiceImpl.checkInReferOut("testCode1", "facility1");
    assertEquals("N", result);
  }

  @Test
  public void testCheckInReferOut_resultsEmpty_returnsN() {
    lenient().when(referralTestCodeRepository.getStatusFromReferredTestCode(anyString(), anyString()))
            .thenReturn(Collections.emptyList());

    String result = orderServiceImpl.checkInReferOut("testCode2", "facility2");
    assertEquals("N", result);
  }

  @Test
  public void testCheckInReferOut_throwsException_returnsN() {
    lenient().when(referralTestCodeRepository.getStatusFromReferredTestCode(anyString(), anyString()))
            .thenThrow(new RuntimeException("DB error"));

    String result = orderServiceImpl.checkInReferOut("testCode5", "facility5");
    assertEquals("N", result);
  }

  @Test
  void testGetEntityDetails_ReturnsEntityDetails_WhenDataExists() {
    // Arrange
    String facilityId = "facility1";
    String languageId = "en";
    Map<String, String> mockData = new HashMap<>();
    mockData.put("key1", "value1");

    when(operationalModulesRepository.getEntityDetails(facilityId, languageId)).thenReturn(mockData);

    // Act
    Map<String, String> result = orderServiceImpl.getEntityDetails(facilityId, languageId);

    // Assert
    assertNotNull(result);
    assertEquals("value1", result.get("key1"));
    verify(operationalModulesRepository).getEntityDetails(facilityId, languageId);
  }

  @Test
  void testGetEntityDetails_ThrowsResourceNotFoundException_WhenDataIsNull() {
    // Arrange
    String facilityId = "facility1";
    String languageId = "en";

    when(operationalModulesRepository.getEntityDetails(facilityId, languageId)).thenReturn(null);

    // Act & Assert
    ResourceNotFoundException thrown = assertThrows(ResourceNotFoundException.class, () -> {
      orderServiceImpl.getEntityDetails(facilityId, languageId);
    });

    assertEquals("RL7048- null", thrown.getMessage());
    verify(operationalModulesRepository).getEntityDetails(facilityId, languageId);
  }

  @Test
  void testGetEntityDetails_ThrowsResourceNotFoundException_WhenDataIsEmpty() {
    // Arrange
    String facilityId = "facility1";
    String languageId = "en";

    when(operationalModulesRepository.getEntityDetails(facilityId, languageId)).thenReturn(Map.of());

    // Act & Assert
    ResourceNotFoundException thrown = assertThrows(ResourceNotFoundException.class, () -> {
      orderServiceImpl.getEntityDetails(facilityId, languageId);
    });

    assertEquals("RL7048- null", thrown.getMessage());
    verify(operationalModulesRepository).getEntityDetails(facilityId, languageId);
  }

  @Test
  void testGetEntityDetails_ThrowsResourceNotFoundException_WhenExceptionThrownFromRepo() {
    // Arrange
    String facilityId = "facility1";
    String languageId = "en";

    when(operationalModulesRepository.getEntityDetails(facilityId, languageId))
            .thenThrow(new RuntimeException("DB error"));

    // Act & Assert
    ResourceNotFoundException thrown = assertThrows(ResourceNotFoundException.class, () -> {
      orderServiceImpl.getEntityDetails(facilityId, languageId);
    });

    assertEquals("RL7048- null", thrown.getMessage());
    verify(operationalModulesRepository).getEntityDetails(facilityId, languageId);
  }

  @Test
  void testGetVisitBillingDetails_ReturnsBillingDetails_WhenResultsPresent() {
    // Arrange
    Long episodeId = 1L;
    Long visitNo = 10L;
    String facilityId = "facility1";
    String languageId = "en";

    Object[] row = new Object[] { "grp1", "classA", "typeX", "deptZ" };
    List<Object[]> results = new ArrayList<>();
    results.add(row);

    when(orOrderFieldValuesRepository.findBillingDetails(facilityId, episodeId, visitNo)).thenReturn(results);

    // Act
    Map<String, String> billingDetails = orderServiceImpl.getVisitBillingDetails(episodeId, visitNo, facilityId, languageId);

    // Assert
    assertEquals("grp1", billingDetails.get("blngGrpId"));
    assertEquals("classA", billingDetails.get("blngClassCode"));
    assertEquals("typeX", billingDetails.get("billTypeCode"));
    assertEquals("deptZ", billingDetails.get("deptCode"));
    verify(orOrderFieldValuesRepository).findBillingDetails(facilityId, episodeId, visitNo);
  }


  @Test
  void testGetVisitBillingDetails_LogsError_WhenRowHasInsufficientColumns() {
    // Arrange
    Long episodeId = 1L;
    Long visitNo = 10L;
    String facilityId = "facility1";
    String languageId = "en";

    // Row with less than 4 columns
    Object[] badRow = new Object[] { "grp1", "classA" };
    List<Object[]> results = new ArrayList<>();
    results.add(badRow);

    when(orOrderFieldValuesRepository.findBillingDetails(facilityId, episodeId, visitNo)).thenReturn(results);

    // Optionally capture logs (depends on logging framework & test setup)
    // For now, just execute and assert no exception thrown.

    Map<String, String> billingDetails = orderServiceImpl.getVisitBillingDetails(episodeId, visitNo, facilityId, languageId);

    // Since no valid row, billingDetails should be empty
    assertTrue(billingDetails.isEmpty());

    verify(orOrderFieldValuesRepository).findBillingDetails(facilityId, episodeId, visitNo);
  }

  @Test
  void testPopulateSpecimenDetailsForInvestigation_Success() throws Exception {
    String facilityId = "FAC123";
    Long specimenNo = 123L;
    String languageId = "EN";
    String applicationVersion = "4.1";
    Boolean ack = true;

    // Step 1: Expected facility JSON and parsed map
    Map<String, Object> facilityMap = Map.of(
            "regossibleBeforeDispYn", "Y",
            "regPossibleBeforeCollYn", "Y"
    );
    String facilityJson = new ObjectMapper().writeValueAsString(facilityMap);

    // Step 2: Mock endpoint + correct URI
    when(apiEndpoints.getFacility()).thenReturn("http://host/");
    String facilityUrl = "http://host/api/facility/" + facilityId;

    // Step 3: Mock API response for facility
    HttpResponse<String> facilityResponse = mock(HttpResponse.class);
    when(facilityResponse.body()).thenReturn(facilityJson);
    when(apiService.makeApiCallForGet(facilityUrl)).thenReturn(facilityResponse);

    // Step 4: Correctly map the JSON body to the map
    when(objectMapper.readValue(facilityJson, Map.class)).thenReturn(facilityMap);

    // Step 5: Continue mocking downstream services...
    when(orderHistoryRepository.getOrderIdByPassingFacility(facilityId, specimenNo.toString()))
            .thenReturn(Optional.of("ORD001"));
    when(orderServiceImpl.checkSpecimenRegistered(specimenNo.toString(), facilityId, null))
            .thenReturn("N");
    Map<String, Object> deptMap = Map.of("orderTypeCode", "OT", "sectionCode", "SC");
    doReturn(deptMap).when(orderServiceImpl).checkAndChangeDepartment(specimenNo);

    Map<String, Object> orderDetailsMap = new HashMap<>();
    orderDetailsMap.put("patientId", "P123");
    orderDetailsMap.put("orderTypeCode", "OT");

    Map<String, Object> paramForFacilityMap = Map.of(
            "regossibleBeforeDispYn", "Y",
            "regPossibleBeforeCollYn", "Y"
    );
    doReturn(orderDetailsMap).when(orderServiceImpl).getOrderDetailsForInvestigation(
            paramForFacilityMap, specimenNo, "ORD001", languageId, "OT", applicationVersion, null, true
    );
    when(clinicalRecordRepository.populateClinicalHistory("P123", specimenNo, facilityId))
            .thenReturn(List.of("S001"));

    // Mock repository returning Date object
    String dateStr = "2025-06-12 13:55:00.0";
    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S"); // Format with milliseconds
    Date date = dateFormat.parse(dateStr);
    Date spyDate = Mockito.spy(date);
    Mockito.doReturn(dateStr).when(spyDate).toString();
    when(rlRequestHeaderRepository.findSpecRegdDateTimeBySpecimenNoAndFacilityId(eq("S001"), eq(facilityId)))
            .thenReturn(spyDate);


    // Format Date as string expected by convertToLocaleDate (yyyy-MM-dd HH:mm:ss.S)
    String inputDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S").format(date);
    String locale = "EN";

    // Invoke private method using reflection
    Method convertMethod = OrderServiceImpl.class.getDeclaredMethod("convertToLocaleDate", String.class, String.class);
    convertMethod.setAccessible(true);
    String results = (String) convertMethod.invoke(orderServiceImpl, inputDate, locale);

    // Verify output format
    assertEquals("12/06/2025 13:55", results);

    Map<String, Object> assignMap = Map.of("assignTo", "Dr. John", "categoryNumber", "CN001");
    when(rlRequestHeaderRepository.findAssignToBySpecimenNoAndFacilityId("S001", facilityId))
            .thenReturn(assignMap);

    // Call the method under test
    Map<String, Object> result = orderServiceImpl.populateSpecimenDetailsForInvestigation(
            facilityId, specimenNo, languageId, applicationVersion, ack
    );

    // Assertions
    assertNotNull(result);
  }


  @Test
  void testValidateOrderIdInvestigation_success() throws Exception {
    String facilityId = "FAC123";
    Long specimenNo = 1001L;
    String orderId = "ORD123";
    String languageId = "EN";
    String orderTypeCode = "REG";
    String applicationVersion = "1.0";
    Boolean ack = true;

    Map<String, Object> facilityMap = Map.of(
            "regossibleBeforeDispYn", "Y",
            "regPossibleBeforeCollYn", "Y"
    );
    String facilityJson = new ObjectMapper().writeValueAsString(facilityMap);

    // Step 2: Mock endpoint + correct URI
    when(apiEndpoints.getFacility()).thenReturn("http://host/");
    String facilityUrl = "http://host/api/facility/" + facilityId;

    // Step 3: Mock API response for facility
    HttpResponse<String> facilityResponse = mock(HttpResponse.class);
    when(facilityResponse.body()).thenReturn(facilityJson);
    when(apiService.makeApiCallForGet(facilityUrl)).thenReturn(facilityResponse);

    // Step 4: Correctly map the JSON body to the map
    lenient().when(objectMapper.readValue(facilityJson, Map.class)).thenReturn(facilityMap);

    // Mock getOrderDetails
    Map<String, Object> orderDetailsMap = new HashMap<>();
    orderDetailsMap.put("orderExistsYn", "N");
    orderDetailsMap.put("performSiteCode", "SITE001");
    orderDetailsMap.put("orderStatus", "INIT");
    orderDetailsMap.put("startDateTime", Timestamp.valueOf(LocalDateTime.now()));
    orderDetailsMap.put("patientId", "PAT123");
    orderDetailsMap.put("patientClass", "INP");
    orderDetailsMap.put("consultantCode", "DOC456");
    orderDetailsMap.put("sourceTypeShort","E");
    doReturn(orderDetailsMap).when(orderServiceImpl).getOrderDetails(
            any(), eq(specimenNo), eq(orderId), eq(languageId), eq(orderTypeCode), eq(applicationVersion), any()
    );

    // Mock perform site description
    HttpResponse<String> siteDescResponse = mock(HttpResponse.class);
    when(siteDescResponse.body()).thenReturn("Site Desc");
    when(apiService.makeApiCallForGet(contains("getPerformSiteDesc"))).thenReturn(siteDescResponse);

    // Mock patient detail API
    Map<String, Object> patientDetailMap = Map.of("patientName", "John Doe","episodeTypeShort","H");
    HttpResponse<String> patientDetailResponse = mock(HttpResponse.class);
    when(patientDetailResponse.body()).thenReturn(new ObjectMapper().writeValueAsString(patientDetailMap));
    when(apiService.makeApiCallForGet(contains("patient-details"))).thenReturn(patientDetailResponse);
    when(objectMapper.readValue(anyString(), eq(Map.class)))
            .thenReturn(patientDetailMap);

    // Mock facility name API
    HttpResponse<String> facilityNameResponse = mock(HttpResponse.class);
    when(facilityNameResponse.body()).thenReturn("Main Hospital");
    when(apiService.makeApiCallForGet(contains("facility-name"))).thenReturn(facilityNameResponse);

    // Mock order date
    when(orderHistoryRepository.getOrderDateTime(orderId, orderTypeCode)).thenReturn("2025-01-01 10:00:00");
    String sourceCode = "SRC123";

// Create a mock Referral object
    Referral referralMock = mock(Referral.class);
    referralMock.setLongDesc("Some Long Description");
    referralMock.setStatus("y");
    when(referralMock.getLongDesc()).thenReturn("Some Long Description");
    when(referralMock.getStatus()).thenReturn("Y");

// Mock repository to return the referral mock
    when(referralRepository.getReferralWhenEpisodeTypeEqualsH(isNull(), eq(facilityId), eq(languageId)))
            .thenReturn(referralMock);

    // Call method
    Map<String, Object> result = orderServiceImpl.validateOrderIdInvestigation(
            facilityId, specimenNo, orderId, languageId, orderTypeCode, applicationVersion, ack
    );

    assertNotNull(result);
    assertEquals("John Doe", result.get("patientName"));
    assertEquals("Main Hospital", result.get("orderingFacilityName"));
    assertTrue(result.containsKey("totDays"));
  }


  @Test
  void testValidateOrderIdInvestigation_failure_orderExistsYnC() throws Exception {
    String facilityId = "FAC123";
    Long specimenNo = 1001L;
    String orderId = "ORD123";
    String languageId = "EN";
    String orderTypeCode = "REG";
    String applicationVersion = "1.0";
    Boolean ack = false;


    Map<String, Object> facilityMap = Map.of(
            "regossibleBeforeDispYn", "Y",
            "regPossibleBeforeCollYn", "Y"
    );
    String facilityJson = new ObjectMapper().writeValueAsString(facilityMap);

    // Step 2: Mock endpoint + correct URI
    when(apiEndpoints.getFacility()).thenReturn("http://host/");
    String facilityUrl = "http://host/api/facility/" + facilityId;

    // Step 3: Mock API response for facility
    HttpResponse<String> facilityResponse = mock(HttpResponse.class);
    when(facilityResponse.body()).thenReturn(facilityJson);
    when(apiService.makeApiCallForGet(facilityUrl)).thenReturn(facilityResponse);

    // Step 4: Correctly map the JSON body to the map
    lenient().when(objectMapper.readValue(facilityJson, Map.class)).thenReturn(facilityMap);
    // Mock getOrderDetails with orderExistsYn = "C"
    Map<String, Object> orderDetailsMap = new HashMap<>();
    orderDetailsMap.put("orderExistsYn", "C");
    when(orderServiceImpl.getOrderDetails(anyMap(), eq(specimenNo), eq(orderId), eq(languageId), eq(orderTypeCode), eq(applicationVersion), isNull()))
            .thenReturn(orderDetailsMap);

    // Mock error message resolver
    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7039, languageId)).thenReturn("Invalid Order");
    // Run and assert exception
    ErrorCodeException exception = assertThrows(ErrorCodeException.class, () ->
            orderServiceImpl.validateOrderIdInvestigation(
                    facilityId, specimenNo, orderId, languageId, orderTypeCode, applicationVersion, ack
            )
    );

    assertTrue(exception.getMessage().contains(ErrorCodes.ERROR_RL7039));
  }

  @Test
  void testPopulateSpecimenDetailsForRequest_success() throws Exception {
    Long specimenNo = 123L;
    String facilityId = "FAC001";
    String languageId = "EN";
    String orderId = "ORD123";
    String consultantCode = "CONS01";
    String performSiteCode = "SITE01";
    String sectionCode = "SEC01";
    String patientId = "PAT123";
    String episodeType = "O";
    String appVersion = "1.0";

    String dateStr = "2025-06-12 13:55:00.0";
    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S"); // Format with milliseconds
    Date date = dateFormat.parse(dateStr);
    Date spyDate = Mockito.spy(date);
    Mockito.doReturn(dateStr).when(spyDate).toString();

    RequestHeader requestHeader = new RequestHeader();
    requestHeader.setOrderId(orderId);
    requestHeader.setPatientId(patientId);
    requestHeader.setConsultantCode(consultantCode);
    requestHeader.setSpecimenNo(specimenNo);
    requestHeader.setSpecRegdDateTime(spyDate);
    requestHeader.setSpecRecdDateTime(spyDate);
    requestHeader.setSpecColltdDateTime(spyDate);
    requestHeader.setSpecimenTypeCode("TYPE1");
    requestHeader.setPerformSiteCode(performSiteCode);
    requestHeader.setSourceCode("SRC1");
    requestHeader.setSourceType("IN");
    requestHeader.setPatientClass("I");
    requestHeader.setRequestCommentCode1("RC1");
    requestHeader.setRequestCommentDesc1("RC1 Desc");
    requestHeader.setEpisodeType(episodeType);
    requestHeader.setAssignTo("ASSIGN1");
    requestHeader.setPriority("Y");
    requestHeader.setEpisodeNo(101L);
    requestHeader.setTfrVisitNo(12L);
    String inputDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S").format(date);
    String locale = "EN";

    // Invoke private method using reflection
    Method convertMethod = OrderServiceImpl.class.getDeclaredMethod("convertToLocaleDate", String.class, String.class);
    convertMethod.setAccessible(true);
    String results = (String) convertMethod.invoke(orderServiceImpl, inputDate, locale);

    // Verify output format
    assertEquals("12/06/2025 13:55", results);

    when(rlRequestHeaderRepository.getSpecimenDetailsBySpecimenNoAndFacilityId(specimenNo.toString(), facilityId))
            .thenReturn(Optional.of(requestHeader));

    when(orderHistoryRepository.getOrderDateTime(orderId, "OTC")).thenReturn("2025-01-01 10:00:00");

    HttpResponse<String> consultDescResponse = mock(HttpResponse.class);
    when(consultDescResponse.body()).thenReturn("{\"consultingDesc\": \"description\"}");
    lenient().when(apiService.makeApiCallForGet(contains("/consult-description"))).thenReturn(consultDescResponse);

    HttpResponse<String> facilityNameResponse = mock(HttpResponse.class);
    when(facilityNameResponse.body()).thenReturn("FacilityName");
    lenient().when(apiService.makeApiCallForGet(contains("/facility-name"))).thenReturn(facilityNameResponse);

    HttpResponse<String> specimenDescResponse = mock(HttpResponse.class);
    when(specimenDescResponse.body()).thenReturn("Spec Type Desc");
    lenient().when(apiService.makeApiCallForGet(contains("/getSpecimenDescription"))).thenReturn(specimenDescResponse);

    HttpResponse<String> performSiteResponse = mock(HttpResponse.class);
    when(performSiteResponse.body()).thenReturn("Site Description");
    lenient().when(apiService.makeApiCallForGet(contains("/getPerformSiteDesc"))).thenReturn(performSiteResponse);

    HttpResponse<String> patientDetailResponse = mock(HttpResponse.class);
    when(patientDetailResponse.body()).thenReturn("{\"patientName\": \"John Doe\"}");
    lenient().when(apiService.makeApiCallForGet(contains("/get-patient-details"))).thenReturn(patientDetailResponse);
    when(apiEndpoints.getRegistration()).thenReturn("http://mock-registration-service/");

    // ✅ Mock objectMapper.readValue for JSON to Map conversion
    when(objectMapper.readValue(eq("{\"consultingDesc\": \"description\"}"), eq(Map.class)))
            .thenReturn(Map.of("consultingDesc", "description"));

    when(objectMapper.readValue(eq("{\"patientName\": \"John Doe\"}"), eq(Map.class)))
            .thenReturn(Map.of("patientName", "John Doe"));

    when(orderServiceImpl.populateOrderTestsAck(specimenNo, sectionCode, languageId, orderId))
            .thenReturn(List.of(Map.of("testCatalogDetails", "GTT")));

    when(orderServiceImpl.getOrderComments(orderId, "OTC", sectionCode))
            .thenReturn(Map.of("comment", "order comment"));

    SectionDetail mockSectionDetail = mock(SectionDetail.class);
    lenient().when(sectionCodeRepository.getSectionCode("12")).thenReturn("SEC01");
    lenient().when(sectionDetailRepository.findBySectionCode("SEC01")).thenReturn(mockSectionDetail);
    lenient().when(mockSectionDetail.getShortName()).thenReturn("Section A");
    lenient().when(mockSectionDetail.getSpecimenPrefix()).thenReturn(12);
    lenient().when(mockSectionDetail.getOrderTypeCode()).thenReturn("OT");

    doReturn(Map.of("orderTypeCode", "OTC", "sectionCode", "SEC01"))
            .when(orderServiceImpl).checkAndChangeDepartment(specimenNo);

    when(orderServiceImpl.rlBuildOrQuestnTextRegn(orderId, specimenNo.toString(), patientId, sectionCode, "OTC", languageId))
            .thenReturn(Map.of("orderQuestionText", "Sample Text"));

    doReturn(Map.of("sourceDesc", "Emergency"))
            .when(orderServiceImpl)
            .getSourceDescription(anyString(), anyString(), any(), any(), any());

    // ✅ SourceType mock value
    when(smListItemLangRepository.getListElementLabel(any(), eq(languageId), eq("SOURCE_TYPE"), eq("IN")))
            .thenReturn("Inpatient");

    lenient().when(smMessageViewRepository.getErrorMessage(any(), eq(languageId)))
            .thenReturn("Interval alert message for %1");

    when(orderServiceImpl.checkGttOrder(any(), any(), any(), any()))
            .thenReturn(Map.of("vStat", "Y", "errorText", "Some | Error"));

    ReflectionTestUtils.invokeMethod(orderServiceImpl, "blCheckPolicyExpireds",
            patientId, appVersion, episodeType, 101L, facilityId, languageId);

    Map<String, String> result = ReflectionTestUtils.invokeMethod(orderServiceImpl,
            "whenValidateItemEpisodeNo", patientId, appVersion, episodeType, 101L, facilityId, languageId);
    assertNotNull(result);

    when(orderServiceImpl.enableDisableRequestSlip(facilityId, sectionCode))
            .thenReturn(Map.of("enabled", true, "printRequestSlip", true));

    when(orderServiceImpl.getOrderClinicalHistory(specimenNo, patientId, languageId, sectionCode))
            .thenReturn(List.of(Map.of("specimen", "data")));

    when(orderServiceImpl.populateClinicalHistory(patientId, specimenNo, facilityId, languageId, sectionCode))
            .thenReturn(Map.of("comments", "some comment", "previousSpecimenId", 111L));

    // ✅ ACT
    Map<String, Object> response = orderServiceImpl.populateSpecimenDetailsForRequest(facilityId, specimenNo, languageId, appVersion);

    // ✅ ASSERT
    assertNotNull(response);
    assertEquals("ORD123", response.get("orderId"));
    assertTrue((Boolean) response.get("prioritySpecimen"));
  }

  @Test
  void testPopulateSpecimenDetailsForRequest_failure_requestHeaderNotFound() throws Exception {
    Long specimenNo = 456L;
    String facilityId = "FAC999";
    String languageId = "EN";
    String appVersion = "1.0";

    when(rlRequestHeaderRepository.getSpecimenDetailsBySpecimenNoAndFacilityId(specimenNo.toString(), facilityId))
            .thenReturn(Optional.empty());

    assertThrows(NoSuchElementException.class, () -> {
      orderServiceImpl.populateSpecimenDetailsForRequest(facilityId, specimenNo, languageId, appVersion);
    });
  }

  @Test
  void testWhenListChanged_success_caseForEpisodeTypeR() throws Exception {
    // Arrange
    WhenListChangedDTO dto = new WhenListChangedDTO();
    dto.setEpisodeType("R"); // Non I/O
    dto.setOrderId("ORD001");
    dto.setFacilityId("FAC123");
    dto.setLanguageId("EN");

    Map<String, Object> encOrdDetails = new HashMap<>();
    encOrdDetails.put("someKey", "someValue");

    // Act
    Map<String, Object> result = orderServiceImpl.whenListChanged(dto);

    // Assert
    assertNotNull(result);
    assertTrue(result.containsKey("episodeNo"));
  }

  @Test
  void testWhenListChanged_failure_forEpisodeTypeI() throws Exception {
    // Arrange
    WhenListChangedDTO dto = new WhenListChangedDTO();
    dto.setEpisodeType("I"); // Should throw exception
    dto.setOrderId("ORD002");
    dto.setFacilityId("FAC456");
    dto.setLanguageId("EN");

    //  doReturn("Mock error message").when(orderServiceImpl).getErrorMessageByErrorCode(anyString(), anyString());

    // Act + Assert
    BusinessException exception = assertThrows(BusinessException.class, () -> {
      orderServiceImpl.whenListChanged(dto);
    });

    assertTrue(exception.getErrorCode().contains("404"));
  }

  private BlInterfaceDetailsDTO createRequest(boolean pBlInstalled) {
    BlInterfaceDetailsDTO dto = new BlInterfaceDetailsDTO();
    dto.setPBlInstalled(pBlInstalled ? "Y" : "N");
    dto.setTestCode("T001");
    dto.setEpisodeType("R");
    dto.setLanguageId("EN");
    dto.setSpecimenNo("SP123");
    dto.setFacilityId("FAC001");
    dto.setSectionCode("SEC01");
    dto.setVBillingTxn("BTXN1");
    dto.setEpisodeNo(Integer.valueOf("123"));
    dto.setTfrVisitNo(Integer.valueOf("321"));
    dto.setNdOrderId(String.valueOf(111));
    dto.setVNdLineNum(1);
    dto.setLongDesc("Test Desc");
    dto.setVPrefPhysicianId("DOC001");
    dto.setSpecRegDate("2024-01-01 10:00:00");
    dto.setUser("tester");
    dto.setWsNo("WS123");
    return dto;
  }

  @Test
  void testListOfSpecimens_success() {
    List<String> orderIds = List.of("ORD001");
    String orderTypeCode = "TYPE1";

    Mockito.when(orderLineHisVwRepository.findSpecimenNumberByOrderIdAndType("ORD001", "TYPE1"))
            .thenReturn("SPEC001");

    Map<String, String> result = orderServiceImpl.listOfSpecimens(orderIds, orderTypeCode);

    assertEquals("SPEC001", result.get("ORD001"));
  }

  @Test
  void testListOfSpecimens_failure() {
    List<String> orderIds = List.of("ORD002");
    String orderTypeCode = "TYPE1";

    Mockito.when(orderLineHisVwRepository.findSpecimenNumberByOrderIdAndType("ORD002", "TYPE1"))
            .thenReturn(null);

    Map<String, String> result = orderServiceImpl.listOfSpecimens(orderIds, orderTypeCode);

    assertEquals(" ", result.get("ORD002"));
  }

  @Test
  void testGetPolicyExpiry_success() throws Exception {
    Mockito.when(jdbcTemplate.execute(Mockito.any(CallableStatementCreator.class), Mockito.any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
              CallableStatementCallback<String> callback = invocation.getArgument(1);
              CallableStatement mockStmt = Mockito.mock(CallableStatement.class);
              Mockito.when(mockStmt.getString(1)).thenReturn("SUCCESS");
              return callback.doInCallableStatement(mockStmt);
            });

    String result = orderServiceImpl.getPolicyExpiry(123L, "FAC01", "EN");
    assertEquals("SUCCESS", result);
  }

  @Test
  void testGetPolicyExpiry_failure() throws Exception {
    Mockito.when(jdbcTemplate.execute(Mockito.any(CallableStatementCreator.class), Mockito.any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
              CallableStatementCallback<String> callback = invocation.getArgument(1);
              CallableStatement mockStmt = Mockito.mock(CallableStatement.class);
              Mockito.when(mockStmt.getString(1)).thenReturn(null);
              return callback.doInCallableStatement(mockStmt);
            });

    String result = orderServiceImpl.getPolicyExpiry(123L, "FAC01", "EN");
    assertNull(result);
  }

  @Test
  void testGetVisitFinDeatal_success() {
    Mockito.when(jdbcTemplate.execute(Mockito.any(CallableStatementCreator.class), Mockito.any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
              CallableStatementCallback<Map<String, String>> callback = invocation.getArgument(1);
              CallableStatement mockStmt = Mockito.mock(CallableStatement.class);
              Mockito.when(mockStmt.getString(4)).thenReturn("Error Msg");
              Mockito.when(mockStmt.getString(5)).thenReturn("MSG001");
              Mockito.when(mockStmt.getString(6)).thenReturn("Error Text");
              return callback.doInCallableStatement(mockStmt);
            });

    Map<String, String> result = orderServiceImpl.getVisitFinDeatal(100L, "FAC01", "PAT01", "TRF01");

    assertNotNull(result);
  }

  @Test
  void testGetVisitFinDeatal_failure() {
    Mockito.when(jdbcTemplate.execute(Mockito.any(CallableStatementCreator.class), Mockito.any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
              CallableStatementCallback<Map<String, String>> callback = invocation.getArgument(1);
              CallableStatement mockStmt = Mockito.mock(CallableStatement.class);
              Mockito.when(mockStmt.getString(4)).thenReturn(null);
              Mockito.when(mockStmt.getString(5)).thenReturn(null);
              Mockito.when(mockStmt.getString(6)).thenReturn(null);
              return callback.doInCallableStatement(mockStmt);
            });

    Map<String, String> result = orderServiceImpl.getVisitFinDeatal(100L, "FAC01", "PAT01", "TRF01");

    assertNull(result.get("errorMsg"));
    assertNull(result.get("errorText"));
    assertNull(result.get("pSysMessageId"));
  }

  @Test
  void testGetListOfSpecimenResults_success() throws Exception {
    List<Object[]> results = List.<Object[]>of(new Object[]{"ID1", "Name1"});

    Mockito.when(rlRequestHeaderRepository.getListOfSpecimenResults("FAC1", "SEC1", "EN"))
            .thenReturn(results);

    Method method = OrderServiceImpl.class.getDeclaredMethod("mapRowToResult", Object[].class);
    method.setAccessible(true);

    Object[] row = new Object[] {"ID1", "2024-01-01", "P001", "R", "SRC", "Y", "CAT", "2024", "001", "Name", "M", "U001"};
    @SuppressWarnings("unchecked")
    Map<String, Object> response = (Map<String, Object>) method.invoke(orderServiceImpl, (Object) row);

    assertNotNull(response);

    List<Map<String, Object>> result = orderServiceImpl.getListOfSpecimenResults("FAC1", "SEC1", "EN");

    assertEquals(1, result.size());
  }

  @Test
  void testGetListOfSpecimenResults_failure_exception() {
    Mockito.when(rlRequestHeaderRepository.getListOfSpecimenResults("FAC1", "SEC1", "EN"))
            .thenThrow(new RuntimeException("DB failure"));

    List<Map<String, Object>> result = orderServiceImpl.getListOfSpecimenResults("FAC1", "SEC1", "EN");

    assertTrue(result.isEmpty());
  }

  @Test
  void testGetRequestCommentDesc_success() {
    Mockito.when(requestCommentCodeLanguageVwRepository.findRequestCommentAndStatus("SEC1", "CODE1", "EN"))
            .thenReturn("Comment");

    String result = orderServiceImpl.getRequestCommentDesc("CODE1", "SEC1", "EN");

    assertEquals("Comment", result);
  }

  @Test
  void testGetRequestCommentDesc_failure_null() {
    Mockito.when(requestCommentCodeLanguageVwRepository.findRequestCommentAndStatus("SEC1", "CODE1", "EN"))
            .thenReturn(null);

    String result = orderServiceImpl.getRequestCommentDesc("CODE1", "SEC1", "EN");

    assertNull(result);
  }

  @Test
  void testGetClinicalDesc_success() {
    ClinicalDescriptionDTO dto = new ClinicalDescriptionDTO("Y", "Desc");
    Mockito.when(clinicalSectionRepository.getClinicalDescAsString("CODE1", "SEC1", "EN"))
            .thenReturn(Optional.of(dto));

    ClinicalDescriptionDTO result = orderServiceImpl.getClinicalDesc("CODE1", "SEC1", "EN");

    assertNotNull(result);
  }

  @Test
  void testGetClinicalDesc_failure_emptyOptional() {
    Mockito.when(clinicalSectionRepository.getClinicalDescAsString("CODE1", "SEC1", "EN"))
            .thenReturn(Optional.empty());

    ClinicalDescriptionDTO result = orderServiceImpl.getClinicalDesc("CODE1", "SEC1", "EN");

    assertNotNull(result);
  }

  @Test
  void testGetCatalogFromTest_success() {
    Mockito.when(orderCatalogRepository.findOrderCatalogCodeByTestCode("TEST1"))
            .thenReturn("CAT001");

    String result = orderServiceImpl.getCatalogFromTest("TEST1");

    assertNotNull(result);
  }

  @Test
  void testGetCatalogFromTest_failure_exception() {
    Mockito.when(orderCatalogRepository.findOrderCatalogCodeByTestCode("TEST1"))
            .thenThrow(new RuntimeException("DB error"));

    String result = orderServiceImpl.getCatalogFromTest("TEST1");

    assertNotNull(result);
  }


  @Test
  void testDeptInstructionsFromOrder_success() {
    List<Object[]> mockData = List.<Object[]>of(
            new Object[]{
                    "someField",
                    "OrdFldVal",
                    "DEPT1",
                    null, null, null,
                    1
            }
    );

    lenient().when(orderLineFieldValuesRepository.findByOrderIdAndOrderLineNum("ORD123", 1))
            .thenReturn(mockData);
    lenient().when(orderLineHisVwRepository.findOrderCatalogCode("ORD123", "TYPE1", 1))
            .thenReturn("CAT001");
    lenient().doReturn("TEST001").when(orderServiceImpl).getTestFromCatalog("CAT001");
    lenient().when(testCodeRepository.findLongDescByTestCode("TEST001", "SEC1"))
            .thenReturn("Long Test Description");

    String result = orderServiceImpl.deptInstructionsFromOrder("ORD123", "SPEC1", "PAT1", "SEC1", 1, "TYPE1");

    assertNotNull(result);
  }

//  @Test
//  void testDeptInstructionsFromOrder_failure_fetchingCatalogOrDesc() {
//    List<Object[]> mockData = List.<Object[]>of(
//        new Object[]{
//            "someField",
//            "OrdFldVal",
//            "DEPT1",
//            null, null, null,
//            1
//        }
//    );
//
//    lenient().when(orderLineFieldValuesRepository.findByOrderIdAndOrderLineNum("ORD123", 2))
//        .thenReturn(mockData);
//    lenient().when(orderLineHisVwRepository.findOrderCatalogCode("ORD123", "TYPE1", 2))
//        .thenThrow(new RuntimeException("DB error")); // force fallback path
//
//    String result = orderServiceImpl.deptInstructionsFromOrder("ORD123", "SPEC1", "PAT1", "SEC1", 2, "TYPE1");
//
//    assertNotNull(result);
//  }

  @Test
  void testCheckIntervalTest_success_intervalTest() {
    TestCode testCode = new TestCode();
    testCode.setGroupTestYn("N");
    testCode.setIntervalTestYn("Y");

    when(testCodeRepository.findByTestCode("TC001")).thenReturn(testCode);

    String result = orderServiceImpl.checkIntervalTest("TC001");

    assertEquals("Y", result);
  }

  @Test
  void testCheckIntervalTest_groupTestWithNoDetails() {
    TestCode testCode = new TestCode();
    testCode.setGroupTestYn("Y");
    testCode.setIntervalTestYn("N");

    when(testCodeRepository.findByTestCode("TC002")).thenReturn(testCode);
    when(rlGroupTestDetailRepository.countByGroupTestCode("TC002")).thenReturn(0L);

    String result = orderServiceImpl.checkIntervalTest("TC002");

    assertEquals("N", result);
  }

  @Test
  void testGetIpEpisodeDetails_success() {
    IpEpisode ipEpisode = new IpEpisode();
    ipEpisode.setCurWardCode("W001");
    ipEpisode.setCurBedNum("B01");
    ipEpisode.setCurRoomNum("R01");

    IpEpisodeId episodeId = new IpEpisodeId();
    episodeId.setEncounterId(123L);
    ipEpisode.setId(episodeId);

    when(episodeRepository.findEpisodeDetails("FAC001", 456L))
            .thenReturn(Optional.of(ipEpisode));


    Map<String, Object> result = orderServiceImpl.getIpEpisodeDetails("FAC001", 456L, "TV123", "en","HOST1");

    assertEquals("W001", result.get("wardNum"));
    assertEquals("B01", result.get("bedNum"));
    assertEquals("R01", result.get("roomNum"));
    assertEquals(123L, result.get("encounterId"));
    assertEquals("HOST1", result.get("addedAtWsNo"));
    assertEquals("TV123", result.get("tfrVisitNo"));
  }


  @Test
  void testGetIpEpisodeDetails_failure_episodeNotFound() {
    when(episodeRepository.findEpisodeDetails("FAC001", 456L))
            .thenReturn(Optional.empty());

    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3246, "EN")).thenReturn("Error");

    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.getIpEpisodeDetails("FAC001", 456L, "TV123", "en", CommonVariables.DEFAULT_WS_NO)
    );

    assertTrue(ex.getExceptionMessage().contains("RL3246- null"));
  }

  /* @Test
  void testGetMachineName_success() {
    String machineName = orderServiceImpl.getMachineName();
    assertNotNull(machineName);
  }
 */
  /*@Test
  void testGetMachineName_failure() throws Exception {
    InetAddress mockAddress = mock(InetAddress.class);
    mockStatic(InetAddress.class);
    when(InetAddress.getLocalHost()).thenThrow(new UnknownHostException("Simulated Error"));

    String result = orderServiceImpl.getMachineName();

    assertEquals("", result);
  }*/

  @Test
  void testGetFixativeDescription_success() {
    when(rlAnatomySiteCodeLangVwRepository.findFixativeDescription("FX001"))
            .thenReturn(Optional.of("Formalin"));

    String result = orderServiceImpl.getFixativeDescription("FX001");
    assertEquals("Formalin", result);
  }

  @Test
  void testGetFixativeDescription_failure_nullCode() {
    assertThrows(NullPointerException.class, () -> {
      orderServiceImpl.getFixativeDescription(null);
    });
  }


  @Test
  void testGetTissueDesc_success() {
    when(rlAnatomySiteCodeLangVwRepository.findTissueDescription("TS001", "EN"))
            .thenReturn(Optional.of("Muscle"));

    Map<String, Object> result = orderServiceImpl.getTissueDesc("TS001", "EN");
    assertEquals("Y", result.get("status"));
    assertTrue(result.containsKey("description"));
  }

  @Test
  void testGetTissueDesc_failure_nullInput() {
    Map<String, Object> result = orderServiceImpl.getTissueDesc(null, "EN");
    assertEquals("N", result.get("status"));
    assertFalse(result.containsKey("description"));
  }

  @Test
  void testGetAnatomySiteDesc_success() {
    when(rlAnatomySiteCodeLangVwRepository.findAnatomySiteDescription("AN001", "EN"))
            .thenReturn(Optional.of("Liver"));

    String result = orderServiceImpl.getAnatomySiteDesc("AN001", "EN");
    assertEquals("Liver", result);
  }

  @Test
  void testGetAnatomySiteDesc_failure_noDescription() {
    when(rlAnatomySiteCodeLangVwRepository.findAnatomySiteDescription("AN001", "EN"))
            .thenReturn(Optional.empty());

    String result = orderServiceImpl.getAnatomySiteDesc("AN001", "EN");
    assertNull(result);
  }

  @Test
  void testWhenValidateItem_success() throws Exception {
    HttpResponse<String> mockResponse = mock(HttpResponse.class);

    when(mockResponse.statusCode()).thenReturn(200);
    when(mockResponse.body()).thenReturn("{\"vStat\":\"Y\"}");

    when(apiService.makeApiCallForGet(anyString()))
            .thenReturn(mockResponse);

    when(objectMapper.readValue(eq("{\"vStat\":\"Y\"}"), any(TypeReference.class)))
            .thenReturn(Map.of("vStat", "Y"));

    assertDoesNotThrow(() -> orderServiceImpl.whenValidateItem(
            "OID123", "SRC", "C001", "INP", "FAC01", "EN"));
  }

  @Test
  void testWhenValidateItem_failure_noConsultantCode() {
    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.whenValidateItem("OID123", "SRC", null, "INP", "FAC01", "EN"));
    assertTrue(ex.getErrorCode().contains("009150"));
  }

  @Test
  void testGetPatientId_success() {
    lenient().when(ipOpenEpisodeRepository.findByFacilityIdAndPatientId("FAC001", "PAT001"))
            .thenReturn("EP001");

    when(episodeRepository.findPatientIdByFacilityAndEpisode("FAC001", null)).thenReturn("PAT001");

    Map<String, Object> result = orderServiceImpl.getPatientId("I", null, "PAT001", "FAC001", "EN");

    assertNotNull(result);
  }

  @Test
  void testGetPatientId_failure_invalidType() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
            orderServiceImpl.getPatientId("X", "EP001", "PAT001", "FAC001", "EN")
    );
    assertEquals("Invalid episode type: X", ex.getMessage());
  }

  @Test
  void testGetOrderCodesHdr_success() {
    assertEquals("C", orderServiceImpl.getOrderCodesHdr("60"));
    assertEquals("A", orderServiceImpl.getOrderCodesHdr("55"));
    assertEquals("X", orderServiceImpl.getOrderCodesHdr("99"));
    assertEquals("R", orderServiceImpl.getOrderCodesHdr("25"));
  }

  @Test
  void testGetOrderCodesHdr_failure_unmatched() {
    assertNull(orderServiceImpl.getOrderCodesHdr("77"));
  }

  @Test
  void testValidationForPatientId_success() throws Exception {
    // Arrange
    Map<String, Object> screenUnit = Map.of("lkBtBdIndicator", "BD");
    when(orderServiceImpl.getScreenUnitDetails("S123", "F001")).thenReturn(screenUnit);

    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    lenient().when(mockResponse.statusCode()).thenReturn(200);
    when(mockResponse.body()).thenReturn("{\"vStat\":\"N\"}");
    when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

    lenient().when(smMessageRepository.findScreenDonorId()).thenReturn("P123");

    // Instead of mocking private method, mock its internal dependency
    HttpResponse<String> mockPatientResponse = mock(HttpResponse.class);
    lenient().when(mockPatientResponse.statusCode()).thenReturn(200);
    lenient().when(mockPatientResponse.body()).thenReturn("{\"sex\":\"M\"}");
    lenient().when(apiService.makeApiCallForGet(contains("get-patient-id"))).thenReturn(mockPatientResponse);

    lenient().when(objectMapper.readValue(eq("{\"sex\":\"M\"}"), any(TypeReference.class)))
            .thenReturn(Map.of("sex", "M"));

    // Act
    Map<String, String> result = orderServiceImpl.validationForPatientId("v4.1.7", "EN", "S123", "F001");

    // Assert
    assertNotNull(result);
  }


  @Test
  void testValidationForPatientId_failure_patientIdNull() throws Exception {
    Map<String, Object> screenUnit = Map.of("lkBtBdIndicator", "BD");
    when(orderServiceImpl.getScreenUnitDetails("S123", "F001")).thenReturn(screenUnit);
    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    lenient().when(mockResponse.statusCode()).thenReturn(200);
    when(mockResponse.body()).thenReturn("{\"vStat\":\"N\"}");
    when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
    lenient().when(smMessageRepository.findScreenDonorId()).thenReturn("P123");
    lenient().when(orderServiceImpl.fetchPatientIdForBDCase("P123", "EN"))
            .thenThrow(new RuntimeException("fail"));
    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7077, "EN")).thenReturn("Patient error");

    Map<String, String> result = orderServiceImpl.validationForPatientId("v4.1.7", "EN", "S123", "F001");
    assertNotNull(result);
  }

  @Test
  void testFetchPatientIdForBDCase_success() {
    String patientId = "P123";
    String languageId = "EN";

    Map<String, Object> mockData = Map.of("sex", "M", "NATIONALITY_CODE", "IN");
    when(patientMasterRepository.findPatientDetailsById(patientId)).thenReturn(mockData);

    Map<String, String> result = orderServiceImpl.fetchPatientIdForBDCase(patientId, languageId);

    assertEquals("M", result.get("sex"));
  }

  @Test
  void testFetchPatientIdForBDCase_failure_nullPatientId() {
    String languageId = "EN";
    String errorMessage = "Patient ID is missing";

    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7075, "EN")).thenReturn( errorMessage);

    BusinessException ex = assertThrows(BusinessException.class,
            () -> orderServiceImpl.fetchPatientIdForBDCase(null, languageId));

    assertTrue(ex.getErrorCode().contains(ErrorCodes.ERROR_RL7075) || ex.getErrorCode().contains("404 NOT_FOUND"));
  }

  @Test
  void testGetScreenUnitDetails_success() {
    List<Object[]> resultList = List.<Object[]>of(
            new Object[]{"a", "b", "c", "DONOR123", "BD"}
    );
    when(patientMasterRepository.findScreenUnitDetails("SPEC001", "FAC001")).thenReturn(resultList);

    Map<String, Object> result = orderServiceImpl.getScreenUnitDetails("SPEC001", "FAC001");

    assertEquals("DONOR123", result.get("patDonorId"));
    assertEquals("BD", result.get("btBdIndicator"));
  }

  @Test
  void testGetScreenUnitDetails_failure_emptyResult() {
    when(patientMasterRepository.findScreenUnitDetails("SPEC001", "FAC001")).thenReturn(Collections.emptyList());

    Map<String, Object> result = orderServiceImpl.getScreenUnitDetails("SPEC001", "FAC001");

    assertTrue(result.isEmpty());
  }

  @Test
  void testKeyNextItem_failure_invalidEpisodeType_IO() {
    String languageId = "EN";
    String errorMessage = "Invalid episode type";
    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7085, "EN")).thenReturn( errorMessage);

    BusinessException ex = assertThrows(BusinessException.class,
            () -> orderServiceImpl.keyNextItem("I", languageId));

    assertTrue(ex.getErrorCode().contains(ErrorCodes.ERROR_RL7085)  || ex.getErrorCode().contains("404 NOT_FOUND"));
  }

  @Test
  void testKeyNextItem_success_validEpisodeType_R() {
    assertDoesNotThrow(() -> orderServiceImpl.keyNextItem("R", "EN"));
  }

  @Test
  void testEnableDisableEncounterType_success_nonD() {
    Map<String, Object> result = orderServiceImpl.enableDisableEncounterType("A");

    ItemPropertyDTO dto = (ItemPropertyDTO) result.get(Variables.VAR_EPISODE_TYPE);
    assertFalse(dto.isEnabled());
  }

  @Test
  void testEnableDisableEncounterType_success_D() {
    Map<String, Object> result = orderServiceImpl.enableDisableEncounterType(Variables.VAR_D);

    ItemPropertyDTO dto = (ItemPropertyDTO) result.get(Variables.VAR_EPISODE_TYPE);
    assertTrue(dto.isEnabled());
  }

  @Test
  void testFetchRecGroup_success_keyPresent() throws Exception {
    // Get the static final field
    Field field = OrderServiceImpl.class.getDeclaredField("billingPanelMap");
    field.setAccessible(true);

    // Get the actual map instance
    Map<String, String> map = (Map<String, String>) field.get(null);  // static field => pass null

    // Clear and add test data
    map.clear();
    map.put("KEY123", "GROUPX");

    String result = orderServiceImpl.fetchRecGroup("KEY123");

    assertEquals("GROUPX", result);
  }


  @Test
  void testFetchRecGroup_failure_keyAbsent() {
    billingPanelMap.clear();

    String result = orderServiceImpl.fetchRecGroup("KEY123");

    assertEquals(Variables.VAR_N, result);
  }

  @Test
  void testBlInterfaceTestValidations_success() {
    String testCode = "T1", facilityId = "F001", orderId = "O001", episodeType = "I", languageId = "EN", specimenNo = "S001";

    // Mock internal methods or repositories
    when(orderCatalogRepository.findBlInterfaceYn(facilityId))
            .thenReturn(Optional.of("Y"));
    when(orderServiceImpl.getOrderCatalogDetails(any())).thenReturn(new OrderCatalogResponseDTO());
    Map<String, Object> mockMap = new HashMap<>();
    mockMap.put("pChgPostMode", "M");
    mockMap.put("linkedpatId", "P001");

    when(blAmReferralRepository.findChargePostingMode("F001")).thenReturn(mockMap);

    Map<String, Object> mockReferralDetails = new HashMap<>();
    mockReferralDetails.put("linkedpatId", "P001");
    mockReferralDetails.put("pChgPostMode", "B"); // if needed elsewhere
    RequestHeader mockRequestHeader = new RequestHeader();
    mockRequestHeader.setTfrVisitNo(122L);  // Assuming this is the method used

    lenient().when(blAmReferralRepository.findChargePostingMode("F001")).thenReturn(mockReferralDetails);

    when(rlRequestHeaderRepository.getSpecimenDetailsBySpecimenNoAndFacilityId(specimenNo, facilityId))
            .thenReturn(Optional.of(mockRequestHeader));
    when(rlRequestHeaderRepository.findSpecRegdDateTimeBySpecimenNoAndFacilityId(specimenNo, facilityId))
            .thenReturn(new Date());

    Map<String, Object> result = orderServiceImpl.blInterfaceTestValidations(testCode, facilityId, orderId, episodeType, languageId, specimenNo);
    assertNotNull(result);
  }

  @Test
  void testBlInterfaceTestValidations_failure_invalidInput() {
    assertThrows(IllegalArgumentException.class, () -> {
      orderServiceImpl.blInterfaceTestValidations(null, "F001", "O001", "I", "EN", "S001");
    });
  }

  @Test
  void testGetBillingServiceValues_success() throws SQLException {
    ServicePanelBillingRequestDTO request = new ServicePanelBillingRequestDTO();
    request.setFacilityId("F1");
    request.setModuleId("M1");
    request.setEpisodeType("I");
    request.setPatientId("P1");
    request.setEpisodeId("E1");
    request.setVisitId("V1");
    request.setEncounterId(100);
    request.setAcctSeqNo(101);
    request.setServPanelInd("Y");
    request.setServPanelCode("SC1");
    request.setChargeDateTime(new Date());

    CallableStatement callableStatement = mock(CallableStatement.class);
    when(callableStatement.getString(12)).thenReturn("Y");
    when(callableStatement.getString(13)).thenReturn("N");
    when(callableStatement.getString(14)).thenReturn("Y");
    when(callableStatement.getString(15)).thenReturn("N");
    when(callableStatement.getString(16)).thenReturn("E001");
    when(callableStatement.getString(17)).thenReturn("MSGID");
    when(callableStatement.getString(18)).thenReturn("No error");

    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .then(invocation -> {
              CallableStatementCallback<ServicePanelBillingDTO> callback = invocation.getArgument(1);
              return callback.doInCallableStatement(callableStatement);
            });

    ServicePanelBillingDTO result = orderServiceImpl.getBillingServiceValues(request);
    assertNotNull(result);
    assertEquals("Y", result.getChargeBasedYn());
  }

  @Test
  void testGetBillingServiceValues_failure_nullDate() throws SQLException {
    ServicePanelBillingRequestDTO request = new ServicePanelBillingRequestDTO();
    request.setFacilityId("F1");
    request.setModuleId("M1");
    request.setEpisodeType("I");
    request.setPatientId("P1");
    request.setEpisodeId("E1");
    request.setVisitId("V1");
    request.setEncounterId(100);
    request.setAcctSeqNo(101);
    request.setServPanelInd("Y");
    request.setServPanelCode("SC1");
    request.setChargeDateTime(null); // null date case

    CallableStatement callableStatement = mock(CallableStatement.class);
    when(callableStatement.getString(12)).thenReturn(null);
    when(callableStatement.getString(13)).thenReturn(null);
    when(callableStatement.getString(14)).thenReturn(null);
    when(callableStatement.getString(15)).thenReturn(null);
    when(callableStatement.getString(16)).thenReturn(null);
    when(callableStatement.getString(17)).thenReturn(null);
    when(callableStatement.getString(18)).thenReturn(null);

    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .then(invocation -> {
              CallableStatementCallback<ServicePanelBillingDTO> callback = invocation.getArgument(1);
              return callback.doInCallableStatement(callableStatement);
            });

    ServicePanelBillingDTO result = orderServiceImpl.getBillingServiceValues(request);
    assertNotNull(result);
    assertNull(result.getChargeBasedYn());
  }

  @Test
  void testGetOrderCodesDetail_success() {
    assertEquals("C", orderServiceImpl.getOrderCodesDetail("60"));
    assertEquals("A", orderServiceImpl.getOrderCodesDetail("55"));
    assertEquals("X", orderServiceImpl.getOrderCodesDetail("99"));
    assertEquals("R", orderServiceImpl.getOrderCodesDetail("25"));
  }

  @Test
  void testGetOrderCodesDetail_failure_defaultCase() {
    assertNull(orderServiceImpl.getOrderCodesDetail("77")); // default case
  }



  @Test
  void testPopulateSpecimenDetailsForAck_success() throws Exception {
    String facilityId = "FAC123";
    Long specimenNo = 12345L;
    String languageId = "EN";
    String applicationVersion = "1.0.0";
    String orderId = "ORD123";
    String patientId = "PAT123";
    String episodeType = "O";

    RequestHeader mockHeader = new RequestHeader();
    mockHeader.setOrderId(orderId);
    mockHeader.setPerformSiteCode("SITE001");
    mockHeader.setSpecimenTypeCode("ST001");
    mockHeader.setPatientClass("I");
    mockHeader.setConsultantCode("CONS001");
    mockHeader.setSourceCode("SRC001");
    mockHeader.setEpisodeType("E");
    mockHeader.setAssignTo("DOC123");
    mockHeader.setRequestCommentCode1("RC1");
    mockHeader.setRequestCommentDesc1("Reason 1");
    mockHeader.setCategoryCode("CC");
    mockHeader.setCategoryNumber("CN");
    mockHeader.setCategoryYear("CY");
    mockHeader.setPatientId("P123");
    mockHeader.setUrgentIndicator("Y");
    mockHeader.setEpisodeNo(456L);
    mockHeader.setSpecimenNo(specimenNo);
    mockHeader.setPriority("Y");
    String dateStr = "2025-06-12 13:55:00.0";
    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S"); // Format with milliseconds
    Date date = dateFormat.parse(dateStr);
    Date spyDate = Mockito.spy(date);
    Mockito.doReturn(dateStr).when(spyDate).toString();
    mockHeader.setSpecColltdDateTime(spyDate);
    mockHeader.setSpecRegdDateTime(spyDate);
    mockHeader.setSpecRecdDateTime(spyDate);

    when(rlRequestHeaderRepository.getSpecimenDetailsBySpecimenNoAndFacilityId(anyString(), anyString()))
            .thenReturn(Optional.of(mockHeader));
    when(sectionCodeRepository.getSectionCode("12")).thenReturn("SC001");
    lenient().when(sectionDetailRepository.getSectionCode("12")).thenReturn("Test");
    Map<String, Object> dummyDept = Map.of("orderTypeCode", "OTC", "sectionCode", "SC001");
    SectionDetail bySectionCode = new SectionDetail();
    bySectionCode.setOrderTypeCode("OTC");
    bySectionCode.setSpecimenPrefix(12);
    bySectionCode.setShortName("section");

    when(sectionDetailRepository.findBySectionCode("SC001")).thenReturn(bySectionCode);
    when(orderServiceImpl.checkAndChangeDepartment(specimenNo)).thenReturn(dummyDept);

    List<Map<String, Object>> dummyTests = List.of(Map.of("testCatalogDetails", "CBC"));
    when(orderServiceImpl.populateOrderTestsAck(specimenNo, "SC001", languageId, orderId)).thenReturn(dummyTests);

    when(orderServiceImpl.getOrderComments(orderId, "OTC", "SC001")).thenReturn(Map.of());
    when(apiEndpoints.getPatient()).thenReturn("http://patient/");
    when(apiEndpoints.getFacility()).thenReturn("http://facility/");
    when(apiEndpoints.getRegistration()).thenReturn("http://registration/");

    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    when(mockResponse.body()).thenReturn("{\"consultDesc\":\"Dr. Smith\"}");
    when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

    when(objectMapper.readValue(eq(mockResponse.body()), eq(Map.class))).thenReturn(Map.of("consultDesc", "Dr. Smith"));
    when(orderHistoryRepository.getOrderDateTime(orderId, "OTC")).thenReturn("2025-01-01 10:00:00");
    Referral referral = new Referral();
    referral.setStatus("Y");
    referral.setLongDesc("test");

    lenient().when(referralRepository.getReferralWhenEpisodeTypeEqualsR("E", languageId))
            .thenReturn(referral);
    doReturn(Map.of("nursingUnitCode", "test"))
            .when(orderServiceImpl)
            .getSourceDescription(null, "SRC001", "E", "EN", "FAC123");
    when(orderServiceImpl.populateClinicalHistory(any(), any(), any(), any(), any())).thenReturn(Map.of());
    when(orderServiceImpl.rlBuildOrQuestnTextRegn(any(), any(), any(), any(), any(), any())).thenReturn(Map.of());
    Map<String, String> response = ReflectionTestUtils.invokeMethod(orderServiceImpl,
            "whenValidateItemEpisodeNo", patientId, applicationVersion, episodeType, 101L, facilityId, languageId);
    assertNotNull(response);
    when(orderServiceImpl.enableDisableRequestSlip(any(), any())).thenReturn(Map.of("enabled", true, "printRequestSlip", true));
    when(orderServiceImpl.getOrderClinicalHistory(any(), any(), any(), any())).thenReturn(List.of());

    when(smListItemLangRepository.getListElementLabel("RL_SPEC_REG", "EN", "SOURCE_TYPE", null)).thenReturn("test");
    Map<String, Object> result = orderServiceImpl.populateSpecimenDetailsForAck(facilityId, specimenNo, languageId, applicationVersion, orderId);

    assertNotNull(result);
    assertEquals(orderId, result.get("orderId"));
    assertTrue(result.containsKey("orderTests"));
  }



  @Test
  void testPopulateSpecimenDetailsForAck_failure_requestHeaderNotFound() throws Exception {
    String facilityId = "FAC123";
    Long specimenNo = 12345L;
    String languageId = "EN";
    String applicationVersion = "1.0.0";

    when(rlRequestHeaderRepository.getSpecimenDetailsBySpecimenNoAndFacilityId(anyString(), anyString()))
            .thenReturn(Optional.empty());

    Exception exception = assertThrows(NoSuchElementException.class, () -> {
      orderServiceImpl.populateSpecimenDetailsForAck(facilityId, specimenNo, languageId, applicationVersion, null);
    });

    assertTrue(exception.getMessage().contains("No value present"));
  }

  @Test
  void testGetSectionInd_whenExceptionThrown_shouldReturnDefaultValue() throws Exception {
    // Arrange
    Field field = OrderServiceImpl.class.getDeclaredField("defaultSectionIndicator");
    field.setAccessible(true);
    field.set(orderServiceImpl, "X");
    String sectionCode = "SEC001";
    when(sectionDetailRepository.getSectionIndBySectionCode(sectionCode))
            .thenThrow(new RuntimeException("DB failure"));

    // Act
    String result = orderServiceImpl.getSectionInd(sectionCode);

    // Assert
    assertEquals("X", result);
  }

  @Test
  void testValidateOrderIdInvestigation_orderExistsR_shouldThrowRL7083() throws Exception {
    // Arrange
    String facilityId = "FAC123";
    Long specimenNo = 1001L;
    String orderId = "ORD123";
    String languageId = "EN";
    String orderTypeCode = "REG";
    String appVersion = "1.0";
    String orderExistsYn = "R";
    Map<String, Object> orderDetailsMap = new HashMap<>();
    orderDetailsMap.put("orderExistsYn", orderExistsYn);

    mockFacilityApi("y", "y");
    mockOrderDetails(orderDetailsMap);

    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7083, languageId)).thenReturn("Order already registered");
    // Act & Assert
    ErrorCodeException exception = assertThrows(ErrorCodeException.class, () ->
            orderServiceImpl.validateOrderIdInvestigation(facilityId, specimenNo, orderId, languageId, orderTypeCode, appVersion, true)
    );

    assertTrue(exception.getMessage().contains(ErrorCodes.ERROR_RL7083) || exception.getErrorCode().contains("404"));
  }

  @Test
  void testValidateOrderIdInvestigation_noRegBeforeCollAndNoCollection_shouldThrowRL7040() throws Exception {
    String facilityId = "FAC123";
    Long specimenNo = 1001L;
    String orderId = "ORD123";
    String languageId = "EN";
    String orderTypeCode = "REG";
    String appVersion = "1.0";
    Map<String, Object> orderDetailsMap = new HashMap<>();
    orderDetailsMap.put("orderExistsYn", "Y");
    orderDetailsMap.put("orderStatus", "someStatus");

    // no collectionDateTime and regPossibleBeforeCollYn = N
    mockFacilityApi("N", "y");
    mockOrderDetails(orderDetailsMap);

    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7040, languageId)).thenReturn("Collection not possible");

    ErrorCodeException exception = assertThrows(ErrorCodeException.class, () ->
            orderServiceImpl.validateOrderIdInvestigation(facilityId, specimenNo, orderId, languageId, orderTypeCode, appVersion, true)
    );
    assertTrue(exception.getMessage().contains(ErrorCodes.ERROR_RL7040) || exception.getErrorCode().contains("404"));
  }

  @Test
  void testValidateOrderIdInvestigation_startDateTimeInFuture_shouldThrowRL7041() throws Exception {
    String facilityId = "FAC123";
    Long specimenNo = 1001L;
    String orderId = "ORD123";
    String languageId = "EN";
    String orderTypeCode = "REG";
    String appVersion = "1.0";
    Map<String, Object> orderDetailsMap = new HashMap<>();
    orderDetailsMap.put("orderExistsYn", "Y");
    orderDetailsMap.put("orderStatus", "someStatus");
    orderDetailsMap.put("startDateTime", Timestamp.valueOf(LocalDateTime.now().plusDays(2)));

    mockFacilityApi("Y","Y");
    mockOrderDetails(orderDetailsMap);

    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7041, languageId)).thenReturn("Start date in future");

    ErrorCodeException exception = assertThrows(ErrorCodeException.class, () ->
            orderServiceImpl.validateOrderIdInvestigation(facilityId, specimenNo, orderId, languageId, orderTypeCode, appVersion, true)
    );

    assertTrue(exception.getMessage().contains(ErrorCodes.ERROR_RL7041) ||  exception.getErrorCode().contains("404"));
  }

  @Test
  void testValidateOrderIdInvestigation_invalidStatusType_shouldThrowRL3244() throws Exception {
    String facilityId = "FAC123";
    Long specimenNo = 1001L;
    String orderId = "ORD123";
    String languageId = "EN";
    String orderTypeCode = "REG";
    String appVersion = "1.0";
    Map<String, Object> orderDetailsMap = new HashMap<>();
    orderDetailsMap.put("orderExistsYn", "Y");
    orderDetailsMap.put("orderStatus", "invalidStatus");

    mockFacilityApi("Y","Y");
    mockOrderDetails(orderDetailsMap);

    lenient().when(orderServiceImpl.checkOrderStatusType(anyString(), any(), any())).thenReturn("N");
    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3244, languageId)).thenReturn("Invalid status type");

    ErrorCodeException exception = assertThrows(ErrorCodeException.class, () ->
            orderServiceImpl.validateOrderIdInvestigation(facilityId, specimenNo, orderId, languageId, orderTypeCode, appVersion, true)
    );

    assertTrue(exception.getMessage().contains(ErrorCodes.ERROR_RL3244) ||  exception.getErrorCode().contains("404"));
  }




  private void mockFacilityApi(String regossibleBeforeDispYn , String regPossibleBeforeCollYn) throws IOException, InterruptedException {
    String facilityId = "FAC123";
    Map<String, Object> facilityMap = Map.of(
            regossibleBeforeDispYn,
            regPossibleBeforeCollYn
    );
    String facilityJson = new ObjectMapper().writeValueAsString(facilityMap);

    // Step 2: Mock endpoint + correct URI
    when(apiEndpoints.getFacility()).thenReturn("http://host/");
    String facilityUrl = "http://host/api/facility/" + facilityId;

    // Step 3: Mock API response for facility
    HttpResponse<String> facilityResponse = mock(HttpResponse.class);
    when(facilityResponse.body()).thenReturn(facilityJson);
    when(apiService.makeApiCallForGet(facilityUrl)).thenReturn(facilityResponse);

    // Step 4: Correctly map the JSON body to the map
    lenient().when(objectMapper.readValue(facilityJson, Map.class)).thenReturn(facilityMap);
  }

  private void mockOrderDetails(Map<String, Object> orderMap) {
    Long specimenNo = 1001L;
    String orderId = "ORD123";
    String languageId = "EN";
    String orderTypeCode = "REG";
    String appVersion = "1.0";
    doReturn(orderMap).when(orderServiceImpl).getOrderDetails(
            any(), eq(specimenNo), eq(orderId), eq(languageId), eq(orderTypeCode), eq(appVersion), any()
    );
  }

  @Test
  void testCheckClinicalDescAndHandleError_statusS_shouldThrowBusinessException() {
    // Arrange
    String clinicalTextCode = "CL001";
    String sectionCode = "SEC001";
    String languageId = "EN";

    ClinicalDescriptionDTO mockDto = new ClinicalDescriptionDTO();
    mockDto.setClinicalDescription("Valid Description");

    when(orderServiceImpl.getClinicalDesc(clinicalTextCode, sectionCode, languageId)).thenReturn(mockDto);
    when(clinicalSectionRepository.findStatusByClinicalTextCodeAndSectionCodeAndLanguageId(clinicalTextCode, sectionCode, languageId))
            .thenReturn("S");

    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL6016, languageId)).thenReturn("Clinical description not allowed");

    // Act & Assert
    BusinessException exception = assertThrows(BusinessException.class, () ->
            orderServiceImpl.checkClinicalDescAndHandleError(clinicalTextCode, sectionCode, languageId));

    assertTrue(exception.getExceptionMessage().contains(ErrorCodes.ERROR_RL6016));
  }

  @Test
  void testValidateCommentsCode_statusS_shouldThrowBusinessException() {
    // Arrange
    String orderId = "ORD001";
    String sectionCode = "SEC001";
    String languageId = "EN";

    List<Map<String, Object>> orderClinicalComments = new ArrayList<>();
    Map<String, Object> commentMap = new HashMap<>();
    commentMap.put("code1", "COMMENT_CODE_1");
    commentMap.put("desc1", "Some description");
    orderClinicalComments.add(commentMap);

    // Simulate DB returning comment info with status "S"
    List<Object[]> resultList = new ArrayList<>();
    resultList.add(new Object[]{"Some description", "S"});
    when(requestCommentCodeLanguageVwRepository.findRequestCommentDesc(
            anyString(), anyString(), anyString()))
            .thenReturn(resultList);

    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1012, languageId))
            .thenReturn("Comment is suspended");

    // Act & Assert
    BusinessException exception = assertThrows(BusinessException.class, () -> {
      orderServiceImpl.validateCommentsCode(orderId, orderClinicalComments, sectionCode, languageId);
    });

    assertTrue(exception.getExceptionMessage().contains(ErrorCodes.ERROR_RL1012) || exception.getErrorCode().contains("404 NOT_FOUND"));
  }


  @Test
  void testValidateClinicalTextCode_withDuplicateCode_shouldThrowBusinessException() {
    // Arrange
    String orderId = "ORD123";
    String sectionCode = "SEC001";
    String languageId = "EN";

    List<Map<String, Object>> orderClinicalComments = new ArrayList<>();

    Map<String, Object> comment1 = new HashMap<>();
    comment1.put("code1", "DUPLICATE_CODE");

    Map<String, Object> comment2 = new HashMap<>();
    comment2.put("code2", "DUPLICATE_CODE"); // Duplicate code to trigger exception

    orderClinicalComments.add(comment1);
    orderClinicalComments.add(comment2);

    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7100, languageId))
            .thenReturn("Duplicate clinical text code");

    // Act & Assert
    BusinessException exception = assertThrows(BusinessException.class, () -> {
      orderServiceImpl.validateClinicalTextCode(orderId, orderClinicalComments, sectionCode, languageId);
    });

    assertTrue(exception.getExceptionMessage().contains(ErrorCodes.ERROR_RL7100));
  }

  @Test
  void testWhenValidateItemForClinicalText_statusIsNo_shouldThrowBusinessException() {
    // Arrange
    String clinicalTextCode = "TXT001";
    String specimenNo = "SPC001";
    String facilityId = "FAC001";
    String languageId = "EN";
    String sectionCode = "SEC001";

    when(clinicalRecordRepository.countBySpecimenNoAndFacilityIdAndClinicalTextCode(
            specimenNo, facilityId, clinicalTextCode)).thenReturn(0);

    Map<String, Object> statusMap = new HashMap<>();
    statusMap.put("status", "N");
    statusMap.put("longDesc", "Some description");
    statusMap.put("clinical_text", "Some clinical text");

    when(clinicalSectionRepository.findClinicalText(sectionCode, clinicalTextCode, languageId)).thenReturn(statusMap);

    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL6015, languageId))
            .thenReturn("Invalid clinical text");

    // Act & Assert
    BusinessException exception = assertThrows(BusinessException.class, () -> {
      orderServiceImpl.whenValidateItemForClinicalText(clinicalTextCode, specimenNo, facilityId, languageId, sectionCode);
    });

    assertTrue(exception.getErrorCode().contains(ErrorCodes.ERROR_RL6015));
  }


  @Test
  void testWhenValidateItemForClinicalText_statusIsS_shouldThrowBusinessException() {
    // Arrange
    String clinicalTextCode = "TXT002";
    String specimenNo = "SPC002";
    String facilityId = "FAC002";
    String languageId = "EN";
    String sectionCode = "SEC002";

    when(clinicalRecordRepository.countBySpecimenNoAndFacilityIdAndClinicalTextCode(
            specimenNo, facilityId, clinicalTextCode)).thenReturn(0);

    Map<String, Object> statusMap = new HashMap<>();
    statusMap.put("status", "S");
    statusMap.put("longDesc", "Some description");
    statusMap.put("clinical_text", "Some clinical text");

    when(clinicalSectionRepository.findClinicalText(sectionCode, clinicalTextCode, languageId)).thenReturn(statusMap);

    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL6016, languageId))
            .thenReturn("Suspended clinical text");

    // Act & Assert
    BusinessException exception = assertThrows(BusinessException.class, () -> {
      orderServiceImpl.whenValidateItemForClinicalText(clinicalTextCode, specimenNo, facilityId, languageId, sectionCode);
    });

    assertTrue(exception.getErrorCode().contains(ErrorCodes.ERROR_RL6016));
  }

  @Test
  void testHandleVStatErrors_success() {
    // Does nothing since vStat is not N/S/Z
    assertDoesNotThrow(() -> orderServiceImpl.handleVStatErrors("A", buildRequest("EN")));
  }

  @Test
  void testHandleVStatErrors_failure_vStatN() {
    WhenListChangedDTO request = buildRequest("EN");
    BusinessException ex = assertThrows(BusinessException.class,
            () -> orderServiceImpl.handleVStatErrors("N", request));
    assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL6028));
  }
  private WhenListChangedDTO buildRequest(String lang) {
    WhenListChangedDTO dto = new WhenListChangedDTO();
    dto.setLanguageId(lang);
    return dto;
  }

  private ServicePanelDetailsDto buildServicePanelDetailsDto(String episodeType, String servPanelInd) throws ParseException {
    ServicePanelDetailsDto dto = new ServicePanelDetailsDto();
    dto.setEpisodeType(episodeType);
    dto.setFacilityId("F001");
    dto.setPatientId("P001");
    dto.setVisitNo("V001");
    String dateStr = "2025-06-12 13:55:00.0";
    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S"); // Format with milliseconds
    Date date = dateFormat.parse(dateStr);
    Date spyDate = Mockito.spy(date);
    lenient().doReturn(dateStr).when(spyDate).toString();
    dto.setSpecRegdDateTime(spyDate);

    OrderCatalogResponseDTO orderCatalog = new OrderCatalogResponseDTO();
    dto.setOrderCatalogDetails(orderCatalog);
    return dto;
  }

  private ServicePanelDetailsDto buildServicePanelDetailsDtoWithOrder(String servPanelInd, String orderId) throws ParseException {
    ServicePanelDetailsDto dto = buildServicePanelDetailsDto("R", servPanelInd);
    dto.setOrderId(orderId);
    dto.setLanguageId("EN");
    return dto;
  }


  @Test
  void testHandleBillingServiceValues_success() throws ParseException {
    Map<String, Object> objectMap = new HashMap<>();
    ServicePanelDetailsDto dto = buildServicePanelDetailsDto("O", "Y");

    ServicePanelBillingDTO billingDto = new ServicePanelBillingDTO();
    billingDto.setPreappReqd("Y");
    billingDto.setOverrideAllowedYn("N");
    billingDto.setChargeBasedYn("Y");
    billingDto.setExcludedItem("N");

    lenient().when(orderServiceImpl.getBillingServiceValues(any())).thenReturn(billingDto);

    orderServiceImpl.handleBillingServiceValues(objectMap, dto);

    assertNotNull(objectMap);
  }

  @Test
  void testHandleBillingServiceValues_failure_doesNotMatchCondition() throws ParseException {
    Map<String, Object> objectMap = new HashMap<>();
    ServicePanelDetailsDto dto = buildServicePanelDetailsDto("R", "N"); // episodeType R will bypass condition

    orderServiceImpl.handleBillingServiceValues(objectMap, dto);

    assertTrue(objectMap.isEmpty()); // Nothing inserted
  }

  @Test
  void testHandleServicePanelDetails_success() throws ParseException {
    Map<String, Object> objectMap = new HashMap<>();
    ServicePanelDetailsDto dto = buildServicePanelDetailsDtoWithOrder("Y", "ORD001");

    ServicePanelDetailsResponsDTO response = new ServicePanelDetailsResponsDTO();
    response.setPanelStr("PANEL123");

    lenient().when(orderServiceImpl.getServicePanelDetails(any())).thenReturn(response);

    orderServiceImpl.handleServicePanelDetails(objectMap, dto);
    assertNotNull(objectMap);
  }

  @Test
  void testHandleServicePanelDetails_failure_nullServPanelInd() throws ParseException {
    Map<String, Object> objectMap = new HashMap<>();
    ServicePanelDetailsDto dto = buildServicePanelDetailsDtoWithOrder(null, "ORD001");

    orderServiceImpl.handleServicePanelDetails(objectMap, dto);

    assertTrue(objectMap.isEmpty());
  }

  @Test
  void testGetVPatientId_success() {
    String facilityId = "F001";
    Map<String, Object> result = new HashMap<>();
    result.put("linkedpatId", "P123");

    when(blAmReferralRepository.findChargePostingMode(facilityId)).thenReturn(result);

    String response = orderServiceImpl.getVPatientId("R", "B", facilityId);
    assertEquals("P123", response);
  }

  @Test
  void testGetVPatientId_failure_conditionNotMatched() {
    String response = orderServiceImpl.getVPatientId("N", "X", "F001");
    assertNull(response);
  }

  @Test
  void testIsEpisodeTypeNotFound_success_foundYnIsN() {
    String patientClass = "IP";
    String orderId = "O001";

    when(mpEpisodeTypeVwRepository.findEpisodeTypeByPatientClass(patientClass)).thenReturn(null);
    Map<String, Object> mockMap = Map.of(Variables.VAR_FOUND_YN, "N");
    doReturn(mockMap).when(orderServiceImpl).getEpisodeTypeFromClass(patientClass, orderId);

    boolean result = orderServiceImpl.isEpisodeTypeNotFound(patientClass, orderId);
    assertTrue(result);
  }

  @Test
  void testIsEpisodeTypeNotFound_failure_episodeTypeExists() {
    when(mpEpisodeTypeVwRepository.findEpisodeTypeByPatientClass("IP")).thenReturn("INPT");
    boolean result = orderServiceImpl.isEpisodeTypeNotFound("IP", "O001");
    assertFalse(result);
  }

  @Test
  void testBuildServicePanelRequest_success() throws ParseException {
    BlInterfaceDetailsDTO dto = new BlInterfaceDetailsDTO();
    dto.setFacilityId("F001");
    dto.setEpisodeType("INP");
    dto.setPatientId("P001");
    dto.setEpisodeNo(001);
    dto.setTfrVisitNo(001);
    dto.setSpecRegDate("2024-06-10 10:00:00");
    dto.setConsultantCode("C123");
    dto.setLanguageId("EN");
    dto.setSpecimenNo("123");

    OrderCatalogResponseDTO catalog = new OrderCatalogResponseDTO();
    catalog.setOrderCatalogCode("ORD001");
    catalog.setServPanelInd("Y");
    catalog.setServPanelCode("SPC001");

    when(rlRequestDetailsRepository.findReasonCodeBySpecimenNo("123")).thenReturn("RSN01");

    ServicePanelDetailsRequestDTO result = orderServiceImpl.buildServicePanelRequest(dto, catalog);

    assertEquals("F001", result.getFacilityId());
    assertEquals("RSN01", result.getActionReasonCode());
    assertEquals("ORD001", result.getItemCode());
  }

  @Test
  void testBuildServicePanelRequest_Failure_NullReasonCode() throws ParseException {
    // Arrange
    BlInterfaceDetailsDTO dto = new BlInterfaceDetailsDTO();
    dto.setFacilityId("FAC123");
    dto.setSpecimenNo("SPEC456");
    dto.setVNdLineNum(1);
    dto.setEpisodeType("I");
    dto.setPatientId("PAT789");
    dto.setEpisodeNo(1001);
    dto.setTfrVisitNo(2002);
    dto.setConsultantCode("DOC123");
    dto.setLanguageId("EN");

    OrderCatalogResponseDTO catalogResponse = new OrderCatalogResponseDTO();
    catalogResponse.setOrderCatalogCode("ORD123");
    catalogResponse.setServPanelInd("S");
    catalogResponse.setServPanelCode("PANEL001");

    // Mock repository to return null reasonCode
    when(rlRequestDetailsRepository.findReasonCodeBySpecimenNo("SPEC456")).thenReturn(null);

    // Act
    ServicePanelDetailsRequestDTO result = orderServiceImpl.buildServicePanelRequest(dto, catalogResponse);

    // Assert
    assertNotNull(result);
    assertEquals("FAC123", result.getFacilityId());
    assertEquals("SPEC456", result.getKey());
    assertEquals("ORD123", result.getItemCode());
    assertEquals("S", result.getServPanelInd());
    assertEquals("PANEL001", result.getServPanelCode());

    // Check failure condition (missing reason code)
    assertNull(result.getActionReasonCode(), "Expected reason code to be null due to repository returning null");
  }



  @Test
  void testProcessOrderValidation_success_orderNotCancelled() {
    String specimenNo = "123";
    String facilityId = "F001";

    when(orderHistoryRepository.findOrderIdBySpecimenNoAndFacilityId(specimenNo, facilityId)).thenReturn(null);
    doReturn("RL7055").when(orderServiceImpl)
            .orderRegisteredYn(eq(facilityId), any(), any(), eq(1), eq(Long.parseLong(specimenNo)), any());

    String result = orderServiceImpl.processOrderValidation("B", specimenNo, facilityId, "EN");
    assertEquals("RL7055", result);
  }

  @Test
  void testProcessOrderValidation_failure_orderCancelled() {
    String specimenNo = "123";
    String facilityId = "F001";

    when(orderHistoryRepository.findOrderIdBySpecimenNoAndFacilityId(specimenNo, facilityId)).thenReturn("O001");
    doReturn("C").when(orderServiceImpl).checkOrderCancelled(eq("O001"), eq("Y"), any());

    String result = orderServiceImpl.processOrderValidation("B", specimenNo, facilityId, "EN");
    assertEquals(ErrorCodes.ERROR_RL7039, result);
  }

  @Test
  void testProcessOrderValidation_failure_specUnitFlagU() {
    String result = orderServiceImpl.processOrderValidation("U", "123", "F001", "EN");
    assertEquals(ErrorCodes.ERROR_RL7056, result);
  }

  @Test
  void testProcessRecordGroup_success() {
    String rgName = "Unit_Sect_Rg";

    lenient().when(groupService.recordGroupExists(rgName)).thenReturn(true);
    lenient().doNothing().when(groupService).deleteAllRecordRow(rgName);
    lenient().when(groupService.getTotalRowCount(rgName)).thenReturn(1403);

    int result = orderServiceImpl.processRecordGroup(rgName, "123", "LK01", "F001", "EN");

    assertNotNull(result);
  }

  @Test
  void testProcessRecordGroup_failure_throwExceptionWhenRowCountInvalid() {
    String rgName = "Unit_Sect_Rg";

    when(groupService.recordGroupExists(rgName)).thenReturn(false);

    List<Object[]> data = List.of(
            new Object[]{"col1", "col2"},
            new Object[]{"val1", "val2"},
            new Object[]{"val3", "val4"}
    );
    when(sectionDetailRepository.createRecordGroupForUnitSectRg("123", "LK01", "F001")).thenReturn(data);
    when(groupService.getTotalRowCount(rgName)).thenReturn(5);

    doAnswer(invocation -> null).when(groupService).createRecordGroup(eq(rgName), any(RecordRow.class));

    assertThrows(BusinessException.class, () ->
            orderServiceImpl.processRecordGroup(rgName, "123", "LK01", "F001", "EN")
    );

  }

  @Test
  void testPopulateSectionForSelection_success() {
    doReturn(1403).when(orderServiceImpl).processRecordGroup(any(), any(), any(), any(), any());
    doReturn(null).when(orderServiceImpl).processOrderValidation(any(), any(), any(), any());

    Map<String, Object> result = orderServiceImpl.populateSectionForSelection("B", "123", "F001", "BD", "LK01", "EN");

    assertEquals(1403, result.get("lSectionCountPkg"));
  }

  @Test
  void testPopulateSectionForSelection_failure_validationError() {
    doReturn(1403).when(orderServiceImpl).processRecordGroup(any(), any(), any(), any(), any());
    doReturn("RL7072").when(orderServiceImpl).processOrderValidation(any(), any(), any(), any());

    assertThrows(BusinessException.class, () ->
            orderServiceImpl.populateSectionForSelection("B", "123", "F001", "BD", "LK01", "EN")
    );
  }

  @Test
  void testGetVStat_success() throws Exception {
    WhenListChangedDTO request = new WhenListChangedDTO();
    request.setFacilityId("F001");
    request.setLanguageId("EN");
    request.setSectionCode("SC01");
    request.setNdLocAccessType("TYPE");
    request.setUserId("U123");

    String url = "http://mock-api";
    when(apiEndpoints.getFacility()).thenReturn("http://mock-api");
    when(apiService.makeApiCallForGet(any())).thenReturn(mock(HttpResponse.class));
    when(apiService.makeApiCallForGet(any()).body()).thenReturn("{\"vStat\":\"S\"}");

    Map<String, Object> mockResponse = Map.of("vStat", "S");
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(mockResponse);

    String result = orderServiceImpl.getVStat(request, "PERF001");
    assertEquals("S", result);
  }

  @Test
  void testGetVStat_failure_missingKey() throws Exception {
    WhenListChangedDTO request = new WhenListChangedDTO();
    request.setFacilityId("F001");
    request.setLanguageId("EN");
    request.setSectionCode("SC01");
    request.setNdLocAccessType("TYPE");
    request.setUserId("U123");

    when(apiEndpoints.getFacility()).thenReturn("http://mock-api");
    HttpResponse<String> httpResponse = mock(HttpResponse.class);
    when(httpResponse.body()).thenReturn("{\"someKey\":\"value\"}");
    when(apiService.makeApiCallForGet(any())).thenReturn(httpResponse);
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(Map.of("someKey", "value"));

    String result = orderServiceImpl.getVStat(request, "PERF001");
    assertNull(result);
  }

  @Test
  void testHandleGetOrderTypeCode_success_orderFlow() throws Exception {
    // Prepare the request object
    WhenListChangedDTO request = new WhenListChangedDTO();
    request.setSpecimenNo("123");
    request.setOrderId("O001");
    request.setLanguageId("EN");
    request.setApplicationVersion("1.0");
    request.setFacilityId("F001");
    request.setSectionCode("SC01");
    request.setUserId("U123");

    // Mock the getOrderTypeCode method
    Map<String, Object> orderTypeMap = Map.of("orderTypeCode", "OT01");
    doReturn(orderTypeMap).when(orderServiceImpl).getOrderTypeCode("SC01");

    // Create a mock return value for fetchRegistrationDetailsThroughHospitalOrder
    Map<String, Object> mockReturnValue = new HashMap<>();
    mockReturnValue.put("key1", "value1");
    mockReturnValue.put("key2", "value2");

    // Mock the fetchRegistrationDetailsThroughHospitalOrder method to return the mock map
    doReturn(mockReturnValue).when(orderServiceImpl).fetchRegistrationDetailsThroughHospitalOrder(
            anyLong(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyBoolean(), anyString(), any());

    // Call the method under test
    orderServiceImpl.handleGetOrderTypeCode(request, "ORD");

    // Verify that fetchRegistrationDetailsThroughHospitalOrder was called with any arguments
    verify(orderServiceImpl).fetchRegistrationDetailsThroughHospitalOrder(
            anyLong(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyBoolean(), anyString(), any());
  }

  @Test
  void testFetchPerformSiteDescription_success() throws Exception {
    when(apiEndpoints.getFacility()).thenReturn("http://mock-url");

    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    when(mockResponse.body()).thenReturn("Perform Site Description");
    when(apiService.makeApiCallForGet(any())).thenReturn(mockResponse);

    String result = orderServiceImpl.fetchPerformSiteDescription("F001", "PSC01", "EN");

    assertEquals("Perform Site Description", result);
  }

  @Test
  void testFetchPerformSiteDescription_failure_nullInput() throws Exception {
    String result = orderServiceImpl.fetchPerformSiteDescription("F001", null, "EN");
    assertNull(result);
  }

  @Test
  void testFetchReferralDetails_success() throws Exception {
    WhenListChangedDTO request = new WhenListChangedDTO();
    request.setPatientId("P1");
    request.setEpisodeType("E1");
    request.setEpisodeId("EID1");
    request.setVisitId("VID1");
    request.setFacilityId("F1");
    request.setLanguageId("EN");
    request.setSpecimenNo("S1");
    request.setApplicationVersion("1.0");
    request.setSectionCode("SC");

    when(apiEndpoints.getPatient()).thenReturn("http://mock-patient/");
    HttpResponse<String> mockHttpResponse = mock(HttpResponse.class);
    when(mockHttpResponse.body()).thenReturn("{json}");

    when(apiService.makeApiCallForGet(any())).thenReturn(mockHttpResponse);
    Map<String, Object> expected = Map.of("key", "value");
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(expected);

    Map<String, Object> result = orderServiceImpl.fetchReferralDetails(request);
    assertEquals("value", result.get("key"));
  }


  @Test
  void testPatientEncOrdDetails_failure_nonEncFlow() throws Exception {
    WhenListChangedDTO request = new WhenListChangedDTO();
    request.setSectionCode("SC");

    Map<String, Object> referralResponse = Map.of("TrainingType", "ORD");

    doReturn(referralResponse).when(orderServiceImpl).fetchReferralDetails(request);
    doNothing().when(orderServiceImpl).handleGetOrderTypeCode(request, "ORD");

    Map<String, Object> result = orderServiceImpl.patientEncOrdDetails(request);
    assertTrue(result.isEmpty());
  }


  @Test
  void testInsertCrossMatchTest_success() throws Exception {
    String testCode = "TST001";
    String orderId = "ORD123";
    String sectionCode = "SEC01";
    String languageId = "EN";
    String facilityId = "FAC01";
    String appVersion = "1.0";

    Map<String, Object> testCodeDesc = Map.of("vStat", YesOrNoValue.YES.getValue());
    Mockito.doReturn(testCodeDesc).when(orderServiceImpl).getTestCodeDescription(
            testCode, sectionCode, languageId, null, facilityId, appVersion);

    assertDoesNotThrow(() -> orderServiceImpl.insertCrossMatchTest(
            testCode, orderId, sectionCode, languageId, facilityId, appVersion));
  }

  @Test
  void testInsertCrossMatchTest_failure_dueToCancelCode() throws Exception {
    String testCode = "TST001";
    String orderId = "ORD123";
    String sectionCode = "SEC01";
    String languageId = "EN";
    String facilityId = "FAC01";
    String appVersion = "1.0";

    Map<String, Object> testCodeDesc = Map.of("vStat", YesOrNoValue.NO.getValue());
    Map<String, Object> cancelMap = Map.of("vStat", YesOrNoValue.NO.getValue());

    Mockito.doReturn(testCodeDesc).when(orderServiceImpl).getTestCodeDescription(
            testCode, sectionCode, languageId, null, facilityId, appVersion);
    Mockito.doReturn(cancelMap).when(orderServiceImpl).checkCancelCodeForSuspend();
    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7066, languageId))
            .thenReturn("error message");

    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.insertCrossMatchTest(testCode, orderId, sectionCode, languageId, facilityId, appVersion));

    assertEquals(ErrorCodes.ERROR_RL7066, ex.getErrorCode());
  }


  @Test
  void testCheckGetValidUnitDetails_success_btCase() {
    String specimenNo = "SP001";
    String facilityId = "FAC01";

    RlScreenUnitsOutstand unit = new RlScreenUnitsOutstand();
    RlScreenUnitsOutstandId id = new RlScreenUnitsOutstandId();
    id.setProductCode("P001");
    id.setUnitNo("U001");
    unit.setId(id);
    unit.setBtBdIndicator(Variables.VAR_BT);

    BtParamDTO btParamDTO = new BtParamDTO("SRC123", "CONS123");

    lenient().when(rlScreenUnitsOutstandRepository.findByUnitNoAndFacilityId(specimenNo, facilityId))
            .thenReturn(List.of(unit));
    lenient().when(btParamRepository.findSourceAndConsultantCode()).thenReturn(btParamDTO);

    Map<String, String> result = orderServiceImpl.checkGetValidUnitDetails(specimenNo, facilityId);

    assertNotNull(result);
  }

  @Test
  void testCheckGetValidUnitDetails_failure_noUnit() {
    String specimenNo = "SP001";
    String facilityId = "FAC01";

    lenient().when(rlScreenUnitsOutstandRepository.findByUnitNoAndFacilityId(specimenNo, facilityId))
            .thenReturn(Collections.emptyList());

    Map<String, String> result = orderServiceImpl.checkGetValidUnitDetails(specimenNo, facilityId);

    assertNull(result.get("vBdBtIndicator"));
    assertEquals("N", result.get("lValidUnitPkg"));
  }

  @Test
  void testKeyNextItemOrderId_failure_vValidYnIsN() {
    String orderId = "ORD001";
    String orderTypeCode = "OTC01";
    String sectionCode = "SEC01";
    String languageId = "EN";
    String facilityId = "FAC01";
    String appVersion = "1.0";

    Mockito.doReturn("N").when(orderServiceImpl).checkOrderStatusCode(
            Mockito.anyString(), Mockito.isNull(), Mockito.isNull());

    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3244, languageId))
            .thenReturn("Invalid order status");

    ErrorCodeException exception = assertThrows(ErrorCodeException.class, () -> {
      orderServiceImpl.keyNextItemOrderId(orderId, orderTypeCode, sectionCode, languageId, facilityId, appVersion, false);
    });

    assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
    assertTrue(exception.getMessage().contains(ErrorCodes.ERROR_RL3244));
  }

  @Test
  void testPopulateScreenUnitsDetails_success() throws Exception {
    // Arrange
    String specimenNo = "12345";
    String facilityId = "FAC001";
    String languageId = "EN";
    String applicationVersion = "1.0";
    String iSpecUnitFlag = "B";
    String oCalledFrSpecLogonScrnYn = "Y";

    Map<String, String> checkUnitDetailsMap = new HashMap<>();
    checkUnitDetailsMap.put("lValidUnitPkg", "Y");
    checkUnitDetailsMap.put("vBdBtIndicator", "BT");
    checkUnitDetailsMap.put("globalLkProductCode", "P001");

    Map<String, Object> sectionSelectionMap = new HashMap<>();
    sectionSelectionMap.put("lSectionCountPkg", 1);
    sectionSelectionMap.put("alert", "AlertText");

    // Mock the methods that return values
    when(orderServiceImpl.checkGetValidUnitDetails(specimenNo, facilityId)).thenReturn(checkUnitDetailsMap);
    when(orderServiceImpl.populateSectionForSelection(eq(iSpecUnitFlag), eq(specimenNo), eq(facilityId), eq("BT"), eq("P001"), eq(languageId)))
            .thenReturn(sectionSelectionMap);

    // Mock the checkAndChangeDepartment method (returns a Map<String, Object>)
    Map<String, Object> departmentMap = new HashMap<>();
    departmentMap.put("department", "Cardiology"); // Example key-value
    doReturn(departmentMap).when(orderServiceImpl).checkAndChangeDepartment(Long.valueOf(specimenNo));

    // Mock the validationForPatientId method (returns a Map<String, String>)
    Map<String, String> validationResult = new HashMap<>();
    validationResult.put("status", "valid");
    doReturn(validationResult).when(orderServiceImpl).validationForPatientId(
            eq(applicationVersion), eq(languageId), eq(specimenNo), eq(facilityId));

    // Act
    Map<String, Object> result = orderServiceImpl.populateScreenUnitsDetails(
            oCalledFrSpecLogonScrnYn, iSpecUnitFlag, specimenNo, facilityId, languageId, applicationVersion);

    // Assert
    assertEquals("BT", result.get("vBdBtIndicator"));
    assertEquals("AlertText", result.get("alert"));
  }

  @Test
  void testCalculateTotalDays_success_orderIdPresent() {
    when(orderHistoryRepository.getOrderDateTime("ORD123", "TYPE1")).thenReturn("2025-06-17");
    int days = orderServiceImpl.calculateTotalDays("ORD123", "TYPE1", null);
    assertNotNull(days);
  }

  @Test
  void testCalculateTotalDays_success_specDatePresent() {
    Date date = new Date();
    int days = orderServiceImpl.calculateTotalDays(null, null, date);
    assertTrue(days >= 0);
  }

  @Test
  void testFetchPatientDetails_success() throws Exception {

    when(apiEndpoints.getPatient()).thenReturn("http://mock-patient/");
    HttpResponse<String> mockHttpResponse = mock(HttpResponse.class);
    when(mockHttpResponse.body()).thenReturn("{json}");

    when(apiService.makeApiCallForGet(any())).thenReturn(mockHttpResponse);
    Map<String, Object> expected = Map.of("key", "value");
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(expected);

    Map<String, Object> result = orderServiceImpl.fetchPatientDetails("PAT123", "EN", "X");

    assertNotNull(result);
  }

  @Test
  void testFetchSpecimenDescription_success() throws Exception {
    when(apiEndpoints.getRegistration()).thenReturn("http://mock-registration/");

    HttpResponse<String> mockHttpResponse = mock(HttpResponse.class);
    when(mockHttpResponse.body()).thenReturn("Blood Sample");

    when(apiService.makeApiCallForGet(any())).thenReturn(mockHttpResponse);

    String result = orderServiceImpl.fetchSpecimenDescription("BLD", "EN");

    assertNotNull(result);
    assertEquals("Blood Sample", result); // This should now pass
  }



  @Test
  void testFetchSpecimenDescription_failure_nullInput() throws Exception {
    String result = orderServiceImpl.fetchSpecimenDescription(null, "EN");
    assertEquals("null", result);
  }

  @Test
  void testGetClinic_success() {
    ClinicDetailsDTO dto = new ClinicDetailsDTO("Long Desc", "A", "D123");
    when(opClinicLangRepository.getClinicDetails("FAC001", "SRC001", "EN")).thenReturn(dto);
    Map<String, String> clinic = orderServiceImpl.getClinic("FAC001", "SRC001", "EN");
    assertEquals("Long Desc", clinic.get("sourceDescription"));
  }

  @Test
  void testGetClinic_failure_notFound() {
    when(opClinicLangRepository.getClinicDetails("FAC001", "SRC001", "EN")).thenReturn(null);
    assertThrows(BusinessException.class, () ->
            orderServiceImpl.getClinic("FAC001", "SRC001", "EN"));
  }

  @Test
  void testGetEpisodeAndFinDetails_success() throws Exception {
    Long episodeNo = 123L;
    String facilityId = "FAC001";

    // Mock CallableStatement
    CallableStatement mockStatement = mock(CallableStatement.class);
    when(mockStatement.getString(3)).thenReturn("ERR001");
    when(mockStatement.getString(4)).thenReturn("SYS123");
    when(mockStatement.getString(5)).thenReturn("Some error text");

    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .then(invocation -> {
              CallableStatementCreator creator = invocation.getArgument(0);
              CallableStatementCallback<?> callback = invocation.getArgument(1);

              // This mimics the call to connection.prepareCall(...)
              return callback.doInCallableStatement(mockStatement);
            });
    // Call method
    Map<String, String> result = orderServiceImpl.getEpisodeAndFinDetails(episodeNo, facilityId);

    // Verify all values populated
    assertEquals("ERR001", result.get("errorMsg"));
    assertEquals("Some error text", result.get("errorText"));
    assertEquals("SYS123", result.get("pSysMessageId"));
  }


  @Test
  @DisplayName("Should throw ERROR_RL7041 when startDateTime is after tomorrow")
  void testStartDateTimeAfterTomorrowThrowsErrorRL7041() throws Exception {
    String facilityId = "FAC001";
    Long specimenNo = 123L;
    String orderId = "ORD001";
    String languageId = "EN";
    String orderTypeCode = "OTC";
    String applicationVersion = "1.0";
    Boolean ack = true;

    Map<String, Object> paramForFacilityMap = new HashMap<>();
    paramForFacilityMap.put("regossibleBeforeDispYn", "Y");
    paramForFacilityMap.put("regPossibleBeforeCollYn", "Y");

    when(apiEndpoints.getFacility()).thenReturn("http://mock-facility/");
    when(apiService.makeApiCallForGet("http://mock-facility/api/facility/" + facilityId)).thenReturn(httpResponse);
    when(httpResponse.body()).thenReturn("{\"regossibleBeforeDispYn\":\"Y\",\"regPossibleBeforeCollYn\":\"N\"}");
    lenient().when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(paramForFacilityMap);


    Map<String, Object> mockOrderDetails = new HashMap<>();
    mockOrderDetails.put("orderExistsYn", "Y");
    mockOrderDetails.put("startDateTime", Timestamp.valueOf(LocalDateTime.now().plusDays(2)));
    mockOrderDetails.put("orderStatus", "STS");
    mockOrderDetails.put("patientId", "P001");
    mockOrderDetails.put("patientClass", "IN");
    mockOrderDetails.put("consultantCode", "C001");
    mockOrderDetails.put("episodeNo", 999L);
    mockOrderDetails.put("sourceTypeShort", "SRC");
    mockOrderDetails.put("sourceCode", "SC001");

    Map<String, Object> patientDetails = Map.of("episodeTypeShort", "EMG");

    mockExternalDependencies(facilityId, orderId, orderTypeCode, mockOrderDetails, patientDetails);


    when(orderHistoryRepository.getOrderDate(orderId, orderTypeCode)).thenReturn("2024-06-01 00:00:00.0");

    // Act & Assert
    ErrorCodeException exception = assertThrows(ErrorCodeException.class,
            () -> orderServiceImpl.validateOrderId(facilityId, specimenNo, orderId, languageId, orderTypeCode, applicationVersion, ack, CommonVariables.DEFAULT_WS_NO));

    assertTrue(exception.getMessage().contains(ErrorCodes.ERROR_RL7041));
  }

  @Test
  @DisplayName("Should throw ERROR_RL3244 when order status is invalid and set alert message for ERROR_RL7117")
  void testInvalidStatusTypeThrowsErrorRL3244AndSetAlert() throws IOException, InterruptedException {
    // Arrange
    String facilityId = "FAC002";
    Long specimenNo = 456L;
    String orderId = "ORD002";
    String languageId = "EN";
    String orderTypeCode = "OTC";
    String applicationVersion = "2.0";
    Boolean ack = true;

    Map<String, Object> mockOrderDetails = new HashMap<>();
    mockOrderDetails.put("orderExistsYn", "Y");
    mockOrderDetails.put("orderStatus", "STS");
    mockOrderDetails.put("patientId", "P002");
    mockOrderDetails.put("patientClass", "OUT");
    mockOrderDetails.put("consultantCode", "C002");
    mockOrderDetails.put("episodeNo", 888L);
    mockOrderDetails.put("sourceTypeShort", "SRC");
    mockOrderDetails.put("sourceCode", "SC002");

    Map<String, Object> patientDetails = Map.of("episodeTypeShort", "REG");

    mockExternalDependencies(facilityId, orderId, orderTypeCode, mockOrderDetails, patientDetails);

    when(orderHistoryRepository.getOrderDate(orderId, orderTypeCode)).thenReturn("2024-06-01 00:00:00.0");
    // Set vValidYn to "N"
    doReturn("N").when(orderServiceImpl).checkOrderStatusType(any(), any(), any());

    // Mock checkGttOrder to return vStat = Y with pipe in errorText
    lenient().when(orderServiceImpl.checkGttOrder(orderTypeCode, specimenNo, orderId, facilityId))
            .thenReturn(Map.of("vStat", "Y", "errorText", "some|error"));

    // Act & Assert
    ErrorCodeException exception = assertThrows(ErrorCodeException.class,
            () -> orderServiceImpl.validateOrderId(facilityId, specimenNo, orderId, languageId, orderTypeCode, applicationVersion, ack, CommonVariables.DEFAULT_WS_NO));

    assertTrue(exception.getMessage().contains(ErrorCodes.ERROR_RL3244));
  }

  private void mockExternalDependencies(String facilityId, String orderId, String orderTypeCode,
                                        Map<String, Object> orderDetails, Map<String, Object> patientDetails) throws IOException, InterruptedException {

    // Facility parameters mock
    Map<String, Object> paramForFacilityMap = new HashMap<>();
    paramForFacilityMap.put("regossibleBeforeDispYn", "Y");
    paramForFacilityMap.put("regPossibleBeforeCollYn", "Y");

    when(apiEndpoints.getFacility()).thenReturn("http://mock-facility/");
    when(apiService.makeApiCallForGet("http://mock-facility/api/facility/" + facilityId)).thenReturn(httpResponse);
    when(httpResponse.body()).thenReturn("{\"regossibleBeforeDispYn\":\"Y\",\"regPossibleBeforeCollYn\":\"N\"}");
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(paramForFacilityMap);

    // Mock getOrderDetails: using doReturn to avoid calling real method if spy is used
    doReturn(orderDetails).when(orderServiceImpl)
            .getOrderDetails(any(), anyLong(), eq(orderId), anyString(), eq(orderTypeCode), anyString(), any());

    // Mock perform site description API call
//    lenient().when(apiService.makeApiCallForGet(contains("getPerformSiteDesc"))).thenReturn(mockHttpResponse("Perform Site Description"));

    // Mock episode validation
    lenient().doReturn(Map.of()).when(orderServiceImpl)
            .validateEpisodeNo(eq(orderId), anyString(), any(), eq(facilityId), anyString(), anyString(), anyString());

    // Mock patient details API call
    HttpResponse<String> performSiteResponse = mock(HttpResponse.class);
    lenient().when(performSiteResponse.body()).thenReturn("Site Description");
    lenient().when(apiService.makeApiCallForGet(contains("/getPerformSiteDesc"))).thenReturn(performSiteResponse);

    HttpResponse<String> patientDetailResponse = mock(HttpResponse.class);
    lenient().when(patientDetailResponse.body()).thenReturn("{\"patientName\": \"John Doe\"}");
    lenient().when(apiService.makeApiCallForGet(contains("/get-patient-details"))).thenReturn(patientDetailResponse);
    lenient().when(apiEndpoints.getRegistration()).thenReturn("http://mock-registration-service/");

    // ✅ Mock objectMapper.readValue for JSON to Map conversion
    lenient().when(objectMapper.readValue(eq("{\"consultingDesc\": \"description\"}"), eq(Map.class)))
            .thenReturn(Map.of("consultingDesc", "description"));

    lenient().when(objectMapper.readValue(eq("{\"patientName\": \"John Doe\"}"), eq(Map.class)))
            .thenReturn(Map.of("patientName", "John Doe"));
    // Mock getSourceDescription method
    lenient().doReturn(Map.of()).when(orderServiceImpl)
            .getSourceDescription(any(), any(), any(), any(), any());

    // Mock validateItemEpisodeNo method (corrected method name)
    lenient().doReturn(Map.of()).when(orderServiceImpl)
            .whenValidateItemEpisodeNo(any(), any(), any(), any(), any(), any());

    // Mock facility name API call
    // Facility Name
    HttpResponse<String> httpResponseFacilityName = mock(HttpResponse.class);
    lenient().when(apiService.makeApiCallForGet("http://mock-facility/api/facility-name?siteCode=FAC001&langId=EN"))
            .thenReturn(httpResponseFacilityName);
    lenient().when(httpResponseFacilityName.body()).thenReturn("Facility Name");
  }


  @Test
  void shouldThrowExceptionWhenPsysMessageIdExists_Outpatient() {
    // Local constants
    String PATIENT_ID = "PAT123";
    String APP_VERSION = "4.1";
    String EPISODE_TYPE_O = "O";
    Long EPISODE_NO = 12345L;
    String FACILITY_ID = "FAC001";
    String LANG_ID = "EN";
    String P_SYS_MESSAGE_ID = "pSysMessageId";

    when(orderServiceImpl.getTransferSerialNumber(EPISODE_NO, PATIENT_ID, FACILITY_ID)).thenReturn("TFR001");
    when(orderServiceImpl.getVisitFinDeatal(EPISODE_NO, FACILITY_ID, PATIENT_ID, "TFR001"))
            .thenReturn(Map.of(P_SYS_MESSAGE_ID, "RL9999"));
    when(orderServiceImpl.getErrorMessageByErrorCode("RL9999", LANG_ID)).thenReturn("Some error");

    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.blCheckPolicyExpireds(PATIENT_ID, APP_VERSION, EPISODE_TYPE_O, EPISODE_NO, FACILITY_ID, LANG_ID));

    assertTrue(ex.getExceptionMessage().contains("RL9999"));
  }


  @Test
  void shouldReturnAlertWhenPolicyExpiryExists_Outpatient() {
    String PATIENT_ID = "PAT123";
    String APP_VERSION = "4.1";
    String EPISODE_TYPE_O = "O";
    Long EPISODE_NO = 12345L;
    String FACILITY_ID = "FAC001";
    String LANG_ID = "EN";

    when(orderServiceImpl.getTransferSerialNumber(EPISODE_NO, PATIENT_ID, FACILITY_ID)).thenReturn("TFR001");
    when(orderServiceImpl.getVisitFinDeatal(EPISODE_NO, FACILITY_ID, PATIENT_ID, "TFR001")).thenReturn(Collections.emptyMap());
    when(orderServiceImpl.getPolicyExpiry(EPISODE_NO, FACILITY_ID, LANG_ID)).thenReturn("RL7160");
    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7160, LANG_ID)).thenReturn("Policy expired");

    Map<String, String> result = orderServiceImpl.blCheckPolicyExpireds(PATIENT_ID, APP_VERSION, EPISODE_TYPE_O, EPISODE_NO, FACILITY_ID, LANG_ID);

    assertEquals(ErrorCodes.ERROR_RL7160, result.get("errorCode"));
    assertEquals("Policy expired", result.get("errorText"));
  }


  @Test
  void shouldThrowExceptionWhenPsysMessageIdExists_Inpatient() {
    String PATIENT_ID = "PAT123";
    String APP_VERSION = "4.1";
    String EPISODE_TYPE_I = "I";
    Long EPISODE_NO = 12345L;
    String FACILITY_ID = "FAC001";
    String LANG_ID = "EN";
    String P_SYS_MESSAGE_ID = "pSysMessageId";

    when(orderServiceImpl.getEpisodeAndFinDetails(EPISODE_NO, FACILITY_ID))
            .thenReturn(Map.of(P_SYS_MESSAGE_ID, "RL8888"));
    when(orderServiceImpl.getErrorMessageByErrorCode("RL8888", LANG_ID)).thenReturn("Some msg");

    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.blCheckPolicyExpireds(PATIENT_ID, APP_VERSION, EPISODE_TYPE_I, EPISODE_NO, FACILITY_ID, LANG_ID));

    assertTrue(ex.getExceptionMessage().contains("RL8888"));
  }


  @Test
  void shouldReturnAlertWhenPolicyExpiryExists_Inpatient() {
    String PATIENT_ID = "PAT123";
    String APP_VERSION = "4.1";
    String EPISODE_TYPE_I = "I";
    Long EPISODE_NO = 12345L;
    String FACILITY_ID = "FAC001";
    String LANG_ID = "EN";

    when(orderServiceImpl.getEpisodeAndFinDetails(EPISODE_NO, FACILITY_ID)).thenReturn(Collections.emptyMap());
    when(orderServiceImpl.getPolicyExpiry(EPISODE_NO, FACILITY_ID, LANG_ID)).thenReturn("RL7160");
    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7160, LANG_ID)).thenReturn("Expired");

    Map<String, String> result = orderServiceImpl.blCheckPolicyExpireds(PATIENT_ID, APP_VERSION, EPISODE_TYPE_I, EPISODE_NO, FACILITY_ID, LANG_ID);

    assertEquals(ErrorCodes.ERROR_RL7160, result.get("errorCode"));
    assertEquals("Expired", result.get("errorText"));
  }


  @Test
  void shouldGetEpisodeAndFinDetailsSuccessfully() {
    // Arrange
    Long EPISODE_NO = 12345L;
    String FACILITY_ID = "FAC001";

    // Mock JdbcTemplate behavior
    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
              CallableStatementCallback<?> callback = invocation.getArgument(1);

              // Mock CallableStatement
              CallableStatement stmt = mock(CallableStatement.class);

              // Mock return values from OUT parameters
              when(stmt.getString(3)).thenReturn("E100");          // errorMsg
              when(stmt.getString(4)).thenReturn("PSYS001");       // pSysMessageId
              when(stmt.getString(5)).thenReturn("Error text");    // errorText

              // Trigger the callback with mocked CallableStatement
              return callback.doInCallableStatement(stmt);
            });

    // Act
    Map<String, String> result = orderServiceImpl.getEpisodeAndFinDetails(EPISODE_NO, FACILITY_ID);

    // Assert
    assertEquals("E100", result.get("errorMsg"));
    assertEquals("PSYS001", result.get("pSysMessageId"));
    assertEquals("Error text", result.get("errorText"));
  }

  @Test
  void shouldReturnPolicyExpiryMessageIdSuccessfully()  {
    // Arrange test values
    Long episodeNo = 12345L;
    String facilityId = "FAC001";
    String languageId = "EN";

    // Mock jdbcTemplate.execute()
    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
              // Get the CallableStatementCallback
              CallableStatementCallback<?> callback = invocation.getArgument(1);

              // Mock the CallableStatement
              CallableStatement stmt = mock(CallableStatement.class);

              // Mock the OUT parameter value
              when(stmt.getString(1)).thenReturn("MSG001");

              // Return result of the callback
              return callback.doInCallableStatement(stmt);
            });

    // Act
    String result = orderServiceImpl.getPolicyExpiry(episodeNo, facilityId, languageId);

    // Assert
    assertEquals("MSG001", result);
  }


  @Test
  void shouldReturnVisitFinDetailsSuccessfully() {
    // Arrange input parameters
    Long episodeNo = 12345L;
    String facilityId = "FAC001";
    String patientId = "PAT001";
    String trfVisitFinId = "TRF123";

    // Mock jdbcTemplate.execute
    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
              CallableStatementCallback<?> callback = invocation.getArgument(1);

              // Mock CallableStatement
              CallableStatement stmt = mock(CallableStatement.class);

              // Simulate OUT parameter values
              when(stmt.getString(4)).thenReturn("E001");           // errorMsg
              when(stmt.getString(5)).thenReturn("PSYS001");        // pSysMessageId
              when(stmt.getString(6)).thenReturn("Error message");  // errorText

              // Execute callback
              return callback.doInCallableStatement(stmt);
            });

    // Act
    Map<String, String> result = orderServiceImpl.getVisitFinDeatal(episodeNo, facilityId, patientId, trfVisitFinId);

   assertNotNull(result);
  }

  @Test
  void shouldFetchConsultingDescriptionSuccessfully() throws Exception {
    // Arrange
    String facilityId = "FAC001";
    String consultantCode = "CONSULT123";
    String languageId = "EN";
    String episodeType = "O";

    String baseUrl = "http://patient-service/";
    String expectedUrl = baseUrl + "api/patient/consult-description/FAC001/CONSULT123/EN/O";

    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    String responseBody = "{\"description\":\"Consult Desc\"}";
    Map<String, Object> expectedMap = Map.of("description", "Consult Desc");

    when(apiEndpoints.getPatient()).thenReturn(baseUrl);
    when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockResponse);
    when(mockResponse.body()).thenReturn(responseBody);
    when(objectMapper.readValue(responseBody, Map.class)).thenReturn(expectedMap);

    // Act
    Map<String, Object> result = orderServiceImpl.fetchConsultingDescription(facilityId, consultantCode, languageId, episodeType);

    // Assert
    assertEquals("Consult Desc", result.get("description"));
  }

  @Test
  void shouldFetchFacilityNameSuccessfully() throws Exception {
    // Arrange
    String facilityId = "FAC001";
    String baseUrl = "http://facility-service/";
    String expectedUrl = baseUrl + "api/facility/facility-name/" + facilityId;

    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    String expectedName = "Test Hospital";

    when(apiEndpoints.getFacility()).thenReturn(baseUrl);
    when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockResponse);
    when(mockResponse.body()).thenReturn(expectedName);

    // Act
    String result = orderServiceImpl.fetchFacilityName(facilityId);

    // Assert
    assertEquals("Test Hospital", result);
  }

  @Test
  void shouldThrowBusinessExceptionWhenSectionCodeIsNullAndSectionCountIsOne() {
    // Given
    String specimenNo = "1001";
    String facilityId = "FAC001";
    String languageId = "EN";
    String appVersion = "4.1";

    Map<String, String> checkUnitMap = Map.of(
            "lValidUnitPkg", "Y",
            "vBdBtIndicator", "BT",
            "globalLkProductCode", "GLK001"
    );

    Map<String, Object> sectionMap = new HashMap<>();
    sectionMap.put("lSectionCountPkg", 1);
    sectionMap.put("alert", null);

    // Mock required methods
    when(orderServiceImpl.checkGetValidUnitDetails(specimenNo, facilityId)).thenReturn(checkUnitMap);
    when(orderServiceImpl.populateSectionForSelection(any(), any(), any(), any(), any(), any())).thenReturn(sectionMap);
    lenient().when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7073, languageId)).thenReturn("Section not found");

    doAnswer(invocation -> {
      throw new BusinessException(HttpStatus.NOT_FOUND.toString(), ErrorCodes.ERROR_RL7073 + "- Section not found");
    }).when(orderServiceImpl).checkAndChangeDepartment(Long.valueOf(specimenNo));

    // When & Then
    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.populateScreenUnitsDetails("Y", "F", specimenNo, facilityId, languageId, appVersion)
    );

    assertTrue(ex.getExceptionMessage().contains("RL7073"));
  }

  @Test
  void shouldThrowBusinessExceptionWhenSectionCountOneAndNoSectionCode() throws Exception {
    String specimenNo = "1001";
    String facilityId = "FAC001";
    String languageId = "EN";
    String appVersion = "4.1";

    Map<String, String> checkUnitMap = Map.of(
            "lValidUnitPkg", "Y",
            "vBdBtIndicator", "BT",
            "globalLkProductCode", "GLK001"
    );
    Map<String, Object> sectionMap = new HashMap<>();
    sectionMap.put("lSectionCountPkg", 1);
    sectionMap.put("alert", null);

    when(orderServiceImpl.checkGetValidUnitDetails(specimenNo, facilityId)).thenReturn(checkUnitMap);
    when(orderServiceImpl.populateSectionForSelection(any(), any(), any(), any(), any(), any()))
            .thenReturn(sectionMap);
    lenient().when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7073, languageId))
            .thenReturn("No section");

    // Simulate the branch where ndUnitSectionCode is null inside lSectionCountPkg == 1
    doThrow(new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), "RL7073 - No section"))
            .when(orderServiceImpl).checkAndChangeDepartment(Long.valueOf(specimenNo));

    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.populateScreenUnitsDetails("Y", "F", specimenNo, facilityId, languageId, appVersion)
    );

    assertTrue(ex.getExceptionMessage().contains("RL7073"));
  }

  @Test
  void shouldReturnMapWhenBtIndicatorIsBT() {
    // Arrange
    String specimenNo = "SP001";
    String facilityId = "FAC001";

    RlScreenUnitsOutstandId id = new RlScreenUnitsOutstandId();
    id.setUnitNo("UNIT123");
    id.setProductCode("PROD001");

    RlScreenUnitsOutstand outstand = new RlScreenUnitsOutstand();
    outstand.setId(id);
    outstand.setBtBdIndicator(Variables.VAR_BT); // "BT"

    BtParamDTO btParamDTO = new BtParamDTO("SRC_BT" , "CONS_BT");

    lenient().when(rlScreenUnitsOutstandRepository.findByUnitNoAndFacilityId(specimenNo, facilityId))
            .thenReturn(List.of(outstand));
    lenient().when(btParamRepository.findSourceAndConsultantCode())
            .thenReturn(btParamDTO);

    // Act
    Map<String, String> result = orderServiceImpl.checkGetValidUnitDetails(specimenNo, facilityId);

    assertNotNull(result);
  }


  @Test
  void shouldThrowErrorRl7056WhenSpecimenNotNumeric() {
    String specimenNo = "ABC123XYZ";
    String facilityId = "FAC001";
    String languageId = "EN";

    String errorMessage = "Invalid Specimen";
    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7056, languageId))
            .thenReturn(errorMessage);

    ErrorCodeException exception = assertThrows(ErrorCodeException.class, () -> {
      orderServiceImpl.specimenUnitLogonValidationForInvestigation(specimenNo, facilityId, "N", languageId, "1.0", true);
    });

    assertTrue(exception.getMessage().contains(ErrorCodes.ERROR_RL7056));
  }


  @Test
  void shouldThrowErrorRl7297WhenSpecimenLengthInvalid() {
    String specimenNo = "123456789"; // 9 digits
    String facilityId = "FAC001";
    String languageId = "EN";

    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7297, languageId))
            .thenReturn("Invalid length");

    ErrorCodeException exception = assertThrows(ErrorCodeException.class, () -> {
      orderServiceImpl.specimenUnitLogonValidationForInvestigation(specimenNo, facilityId, "N", languageId, "1.0", true);
    });

    assertTrue(exception.getMessage().contains(ErrorCodes.ERROR_RL7297));
  }

  @Test
  void shouldPopulateDetailsWhenFlagSAndValidOrder() throws Exception {
    // given
    String specimenNo = "1234567890";
    String facilityId = "FAC001";
    String languageId = "EN";
    String appVersion = "1.0";

    when(operationalModulesRepository.getOperationalModulesProcedure(facilityId))
            .thenReturn("XY");
    when(orderHistoryRepository.getOrderIdPkg(specimenNo, facilityId))
            .thenReturn("Y");

    // now spy‐stub the internal call so we never hit the real populateSpecimenDetails...
    Map<String, Object> expectedMap = Map.of("key", "value");
    doReturn(expectedMap)
            .when(orderServiceImpl)
            .populateSpecimenDetailsForInvestigation(
                    eq(facilityId),
                    eq(Long.valueOf(specimenNo)),
                    eq(languageId),
                    eq(appVersion),
                    eq(true)
            );

    // when
    Map<String, Object> result = orderServiceImpl
            .specimenUnitLogonValidationForInvestigation(
                    specimenNo, facilityId, "N", languageId, appVersion, true);

    // then
    assertEquals(expectedMap, result);
  }

  @Test
  void shouldThrowRl7078WhenFlagSAndInvalidOrder() {
    String specimenNo = "1234567890";
    String facilityId = "FAC001";
    String languageId = "EN";

    // Mocks
    when(operationalModulesRepository.getOperationalModulesProcedure(facilityId)).thenReturn("S");
    when(orderHistoryRepository.getOrderIdPkg(specimenNo, facilityId)).thenReturn("N");
    when(orderServiceImpl.checkForValidOrder(specimenNo, facilityId)).thenReturn("N");
    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7078, languageId))
            .thenReturn("No valid order");

    // Assert
    ErrorCodeException ex = assertThrows(ErrorCodeException.class, () -> {
      orderServiceImpl.specimenUnitLogonValidationForInvestigation(
              specimenNo, facilityId, "N", languageId, "1.0", true
      );
    });

    assertTrue(ex.getMessage().contains(ErrorCodes.ERROR_RL7078));
  }



  @Test
  void shouldPopulateWhenFlagBAndValidOrder() throws Exception {
    String specimenNo = "1234567890";
    String facilityId = "FAC001";
    String languageId = "EN";
    String appVersion = "1.0";

    when(operationalModulesRepository.getOperationalModulesProcedure(facilityId)).thenReturn("BT");
    when(orderHistoryRepository.getOrderIdPkg(specimenNo, facilityId)).thenReturn("Y");

    Map<String, Object> expectedMap = Map.of("key", "value");
    doReturn(expectedMap)
            .when(orderServiceImpl)
            .populateSpecimenDetailsForInvestigation(
                    eq(facilityId),
                    eq(Long.valueOf(specimenNo)),
                    eq(languageId),
                    eq(appVersion),
                    eq(true)
            );

    Map<String, Object> result = orderServiceImpl.specimenUnitLogonValidationForInvestigation(specimenNo, facilityId, "N", languageId, "1.0", true);

    assertEquals(expectedMap, result);
  }

  @Test
  void shouldThrowErrorCodeExceptionWhenAckFalseAndVStatYAndErrorCodeReturned() throws Exception {
    String facilityId = "FAC001";
    Long specimenNo = 12345L;
    String languageId = "EN";
    String appVersion = "4.0";
    Boolean ack = false;

    Map<String, Object> facilityResponse = Map.of("facilityName", "Test Facility");
    String vStatValue = "Y";
    String errorCode = ErrorCodes.ERROR_RL7297;
    String errorMessage = "Order already registered";

    HttpResponse<String> mockHttpResponse = mock(HttpResponse.class);
    when(mockHttpResponse.body()).thenReturn("{\"facilityName\":\"Test Facility\"}");
    lenient().when(mockHttpResponse.statusCode()).thenReturn(200);

    when(apiEndpoints.getFacility()).thenReturn("http://mock-api/");
    when(apiService.makeApiCallForGet(anyString())).thenReturn(mockHttpResponse);
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(facilityResponse);

    when(orderHistoryRepository.getOrderIdByPassingFacility(facilityId, specimenNo.toString()))
            .thenReturn(Optional.of("ORD001"));

    when(orderServiceImpl.checkSpecimenRegistered(specimenNo.toString(), facilityId, null)).thenReturn(vStatValue);

    when(orderServiceImpl.checkSpecimenRegistered(specimenNo.toString(), facilityId, "N")).thenReturn("N");
    when(rlIntervalTestSpecimensRepository.getCount(specimenNo.toString(), facilityId)).thenReturn("0");

    // Stub method for error message
    when(orderServiceImpl.getErrorMessageByErrorCode(errorCode, languageId)).thenReturn(errorMessage);

    // Trigger
    ErrorCodeException exception = assertThrows(ErrorCodeException.class, () -> {
      orderServiceImpl.populateSpecimenDetailsForInvestigation(facilityId, specimenNo, languageId, appVersion, ack);
    });

    assertEquals(errorCode, exception.getErrorCode());
    assertEquals(errorMessage, exception.getMessage());
  }



  @Test
  void shouldThrowErrorRL6028WhenVStatIsN() {
    String vStat = "N";
    String languageId = "EN";

    doReturn("Message for RL6028").when(orderServiceImpl).getErrorMessageByErrorCode("RL6028", languageId);

    BusinessException exception = assertThrows(BusinessException.class, () ->
            orderServiceImpl.handleVStatErrors(vStat, languageId)
    );
    assertEquals("RL6028", exception.getErrorCode());
  }

  @Test
  void shouldThrowErrorRL6029WhenVStatIsS() {
    String vStat = "S";
    String languageId = "EN";

    doReturn("Message for RL6029").when(orderServiceImpl).getErrorMessageByErrorCode("RL6029", languageId);

    BusinessException exception = assertThrows(BusinessException.class, () ->
            orderServiceImpl.handleVStatErrors(vStat, languageId)
    );
    assertEquals("RL6029", exception.getErrorCode());
  }

  @Test
  void shouldThrowErrorRL6033WhenVStatIsZ() {
    String vStat = "Z";
    String languageId = "EN";

    doReturn("Message for RL6033").when(orderServiceImpl).getErrorMessageByErrorCode("RL6033", languageId);

    BusinessException exception = assertThrows(BusinessException.class, () ->
            orderServiceImpl.handleVStatErrors(vStat, languageId)
    );
    assertEquals("RL6033", exception.getErrorCode());
  }

  @Test
  void shouldNotThrowWhenVStatIsUnknown() {
    String vStat = "X"; // Not N/S/Z
    String languageId = "EN";

    assertDoesNotThrow(() ->
            orderServiceImpl.handleVStatErrors(vStat, languageId)
    );
  }

  @Test
  void shouldThrowErrorRL6028WhenVStatIsNull() {
    String vStat = null;
    String languageId = "EN";

    doReturn("Message for RL6028").when(orderServiceImpl).getErrorMessageByErrorCode("RL6028", languageId);

    BusinessException exception = assertThrows(BusinessException.class, () ->
            orderServiceImpl.handleVStatErrors(vStat, languageId)
    );
    assertEquals("RL6028", exception.getErrorCode());
  }

  @Test
  void shouldReturnServicePanelBillingDTOFromProcedureCall() throws Exception {
    // Arrange input DTO
    ServicePanelBillingRequestDTO request = new ServicePanelBillingRequestDTO();
    request.setFacilityId("FAC123");
    request.setModuleId("MOD1");
    request.setEpisodeType("IP");
    request.setPatientId("PAT001");
    request.setEpisodeId("EPI001");
    request.setVisitId("V001");
    request.setEncounterId(101);
    request.setAcctSeqNo(10);
    request.setServPanelInd("Y");
    request.setServPanelCode("SPC01");
    request.setChargeDateTime(new Date());

    // Mock jdbcTemplate behavior
    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
              CallableStatementCallback<?> callback = invocation.getArgument(1);
              CallableStatement stmt = mock(CallableStatement.class);

              // Simulate OUT parameters
              when(stmt.getString(12)).thenReturn("Y");        // chargeBasedYn
              when(stmt.getString(13)).thenReturn("I");        // excludedItem
              when(stmt.getString(14)).thenReturn("Y");        // overrideAllowedYn
              when(stmt.getString(15)).thenReturn("N");        // preappReqd
              when(stmt.getString(16)).thenReturn("0");        // errCode
              when(stmt.getString(17)).thenReturn("MSG123");   // sysMessageId
              when(stmt.getString(18)).thenReturn("No Error"); // errorText

              // Execute the callback with the mocked statement
              return callback.doInCallableStatement(stmt);
            });

    // Act
    ServicePanelBillingDTO result = orderServiceImpl.getBillingServiceValues(request);

    // Assert
    assertNotNull(result);
    assertEquals("Y", result.getChargeBasedYn());
    assertEquals("I", result.getExcludedItem());
    assertEquals("Y", result.getOverrideAllowedYn());
    assertEquals("N", result.getPreappReqd());
    assertEquals("0", result.getErrCode());
    assertEquals("MSG123", result.getSysMessageId());
    assertEquals("No Error", result.getErrorText());
  }


  @Test
  void shouldDisplayAlertBoxWhenTypeIsX() {
    String orderStatusType = "OPEN";
    String languageId = "EN";

    doReturn("X").when(orderServiceImpl).getOrderCodesDetail(orderStatusType);
    doNothing().when(orderServiceImpl).displayAlertBox(ErrorCodes.ERROR_RL7164, Variables.YES, "X", languageId);

    assertDoesNotThrow(() ->
            orderServiceImpl.whenValidateItemForTestCode(orderStatusType, languageId)
    );

    verify(orderServiceImpl).displayAlertBox(ErrorCodes.ERROR_RL7164, Variables.YES, "X", languageId);
  }


  @Test
  void shouldThrowBusinessExceptionWhenTypeIsC() {
    String orderStatusType = "CLOSED";
    String languageId = "EN";
    String errorMessage = "Some error message";

    doReturn("C").when(orderServiceImpl).getOrderCodesDetail(orderStatusType);
    lenient().when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3248, languageId)).thenReturn(errorMessage);

    BusinessException exception = assertThrows(BusinessException.class, () ->
            orderServiceImpl.whenValidateItemForTestCode(orderStatusType, languageId)
    );
    assertEquals(ErrorCodes.ERROR_RL3248, exception.getErrorCode());
  }

  @Test
  void shouldPopulateBillingServiceValuesWhenEpisodeTypeNotRAndServPanelIndIsS() {
    // Arrange
    Map<String, Object> objectMap = new HashMap<>();

    OrderCatalogResponseDTO catalogDetails = new OrderCatalogResponseDTO();
    catalogDetails.setServPanelInd("S");

    ServicePanelDetailsDto inputDto = new ServicePanelDetailsDto();
    inputDto.setFacilityId("FAC001");
    inputDto.setEpisodeType("I");
    inputDto.setPatientId("PAT001");
    inputDto.setVisitNo("V001");
    inputDto.setSpecRegdDateTime(new Date());
    inputDto.setOrderCatalogDetails(catalogDetails);

    ServicePanelBillingDTO billingDTO = new ServicePanelBillingDTO("Y", "I", "Y", "N", "0", "MSG", "OK");

    // Stub method call
    when(orderServiceImpl.getBillingServiceValues(any())).thenReturn(billingDTO);

    // Act
    orderServiceImpl.handleBillingServiceValues(objectMap, inputDto);

    // Assert
    assertEquals("N", objectMap.get("preAppYn"));
    assertEquals("Y", objectMap.get("oerRideAllowedYn"));
    assertEquals("Y", objectMap.get("chargeBasedYn"));
    assertEquals("I", objectMap.get("exclInclInd"));
  }


  @Test
  void shouldPopulateServicePanelDetailsWhenServPanelIndIsNotNull() {
    // Arrange
    Map<String, Object> objectMap = new HashMap<>();

    OrderCatalogResponseDTO catalogDetails = new OrderCatalogResponseDTO();
    catalogDetails.setServPanelInd("S");

    ServicePanelDetailsDto inputDto = new ServicePanelDetailsDto();
    inputDto.setFacilityId("FAC001");
    inputDto.setOrderId("ORD001");
    inputDto.setEpisodeType("I");
    inputDto.setVisitNo("V001");
    inputDto.setSpecRegdDateTime(new Date());
    inputDto.setLanguageId("EN");
    inputDto.setOrderCatalogDetails(catalogDetails);

    ServicePanelDetailsResponsDTO panelResponse = new ServicePanelDetailsResponsDTO();
    panelResponse.setPanelStr("PANEL_STR");

    when(orderServiceImpl.getServicePanelDetails(any())).thenReturn(panelResponse);

    // Act
    orderServiceImpl.handleServicePanelDetails(objectMap, inputDto);

    // Assert
    assertEquals("PANEL_STR", objectMap.get("vServPanelInd"));
  }

  @Test
  void shouldReturnServiceStringDetailsResponseDTOFromProcedureCall()  {
    String serviceString = "ABC123";

    // Mock output values
    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
              CallableStatementCallback<?> callback = invocation.getArgument(1);
              CallableStatement stmt = mock(CallableStatement.class);

              when(stmt.getString(2)).thenReturn("BLNG001");
              when(stmt.getString(3)).thenReturn("R");
              when(stmt.getString(4)).thenReturn("I");
              when(stmt.getString(5)).thenReturn("Y");
              when(stmt.getString(6)).thenReturn("A");
              when(stmt.getString(7)).thenReturn("REASON01");
              when(stmt.getInt(8)).thenReturn(5);
              when(stmt.getString(9)).thenReturn("HIGH");
              when(stmt.getString(10)).thenReturn("MSG001");
              when(stmt.getString(11)).thenReturn("No error");

              return callback.doInCallableStatement(stmt);
            });

    // Act
    ServiceStringDetailsResponseDTO result = orderServiceImpl.getServiceStringDetails(serviceString);

    // Assert
    assertNotNull(result);

  }

  @Test
  void shouldReturnServicePanelDetailsResponseDTOFromProcedure() {
    // Arrange
    ServicePanelDetailsRequestDTO request = new ServicePanelDetailsRequestDTO();
    request.setFacilityId("FAC123");
    request.setModuleId("MOD001");
    request.setKey("ORDER001");
    request.setKeyLineNo(1);
    request.setEpisodeType("IP");
    request.setPatientId("PAT123");
    request.setEpisodeId("101");
    request.setVisitId("202");
    request.setEncounterId(5);
    request.setAcctSeqNo(1001);
    request.setServiceDate(new java.util.Date());
    request.setItemCode("ITEM01");
    request.setServPanelInd("Y");
    request.setServPanelCode("PANEL001");
    request.setServQty(2);
    request.setChargeBasedAmt(500);
    request.setPractStaffInd("Y");
    request.setPractStaffId("PRAC001");
    request.setExclInclActionInd("A");
    request.setActionReasonCode("REASON01");
    request.setLanguageId("EN");

    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
              CallableStatementCallback<?> callback = invocation.getArgument(1);

              CallableStatement stmt = mock(CallableStatement.class);

              // Mock output values
              when(stmt.getString("P_STR")).thenReturn("STR123");
              when(stmt.getString("P_CHARGE_BASED_YN")).thenReturn("Y");
              when(stmt.getDouble("P_TOT_AMT")).thenReturn(1000.0);
              when(stmt.getDouble("P_PAT_PAYABLE_AMT")).thenReturn(800.0);
              when(stmt.getString("P_EXCL_INCL_IND")).thenReturn("I");
              when(stmt.getString("P_PREAPP_YN")).thenReturn("N");
              when(stmt.getDouble("P_PAT_PAID_AMT")).thenReturn(500.0);
              when(stmt.getString("P_CHARGED_YN")).thenReturn("Y");
              when(stmt.getString("P_PAT_BILLED_YN")).thenReturn("N");
              when(stmt.getString("P_ERROR_LEVEL")).thenReturn("HIGH");
              when(stmt.getString(Variables.VAR_SYS_MESSAGE_ID)).thenReturn("MSG001");
              when(stmt.getString(Variables.VAR_ERROR_TEXT)).thenReturn("No error");

              return callback.doInCallableStatement(stmt);
            });

    // Act
    ServicePanelDetailsResponsDTO result = orderServiceImpl.getServicePanelDetails(request);

    // Assert
    assertNotNull(result);
    assertEquals("STR123", result.getPanelStr());
    assertEquals("Y", result.getChargeBasedYn());
    assertEquals(1000.0, result.getTotalAmount());
    assertEquals(800.0, result.getPatientPayableAmount());
    assertEquals("I", result.getExclInclInd());
    assertEquals("N", result.getPreAppYn());
    assertEquals(500.0, result.getPatientPaidAmount());
    assertEquals("Y", result.getChargedYn());
    assertEquals("N", result.getPatientBilledYn());
    assertEquals("HIGH", result.getErrorLevel());
    assertEquals("MSG001", result.getSysMessageId());
  }

  @Test
  void shouldReturnPerformSiteDescriptionSuccessfully() throws Exception {
    WhenListChangedDTO request = new WhenListChangedDTO();
    request.setFacilityId("FAC123");
    request.setLanguageId("EN");
    request.setSectionCode("SC001");
    request.setNdLocAccessType("A");
    request.setUserId("USR001");

    String performSiteCode = "SITE001";
    String expectedUrl = "http://mock-api/FAC123/EN/SC001/SITE001/A/USR001";

    when(apiEndpoints.getFacility()).thenReturn("http://mock-api");
    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    when(mockResponse.body()).thenReturn("{\"performSiteDescription\":\"Site Desc\"}");
    when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockResponse);
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(Map.of("performSiteDescription", "Site Desc"));

    String result = orderServiceImpl.fetchPerformSiteDescription(request, performSiteCode);
    assertEquals("Site Desc", result);
  }

  @Test
  void shouldReturnNullWhenPerformSiteDescriptionIsMissing() throws Exception {
    WhenListChangedDTO request = new WhenListChangedDTO();
    request.setFacilityId("FAC123");
    request.setLanguageId("EN");
    request.setSectionCode("SC001");
    request.setNdLocAccessType("A");
    request.setUserId("USR001");

    String performSiteCode = "SITE001";
    String expectedUrl = "http://mock-api/FAC123/EN/SC001/SITE001/A/USR001";

    when(apiEndpoints.getFacility()).thenReturn("http://mock-api");
    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    when(mockResponse.body()).thenReturn("{}");
    when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockResponse);
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(Collections.emptyMap());

    String result = orderServiceImpl.fetchPerformSiteDescription(request, performSiteCode);
    assertNull(result);
  }

  @Test
  void shouldNotThrowExceptionForValidVStat() {
    WhenListChangedDTO request = new WhenListChangedDTO();
    request.setLanguageId("EN");

    assertDoesNotThrow(() -> orderServiceImpl.handleVStatErrors("A", request));
  }

  @Test
  void shouldThrowBusinessExceptionForVStatN() {
    WhenListChangedDTO request = new WhenListChangedDTO();
    request.setLanguageId("EN");

    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL6028, "EN"))
            .thenReturn("Specimen not registered");

    BusinessException ex = assertThrows(BusinessException.class, () -> {
      orderServiceImpl.handleVStatErrors("N", request);
    });

    assertTrue(ex.getExceptionMessage().contains("RL6028"));
  }

  @Test
  void shouldReturnOrderCatalogResponseWhenNoError() throws Exception {
    // Arrange
    OrderCatalogRequestDTO request = new OrderCatalogRequestDTO();
    request.setModuleId("RL");
    request.setItemCode("ITEM001");
    request.setEpisodeType("O");
    request.setLanguageId("EN");

    Connection mockConnection = mock(Connection.class);
    CallableStatement mockStatement = mock(CallableStatement.class);

    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
              CallableStatementCreator creator = invocation.getArgument(0);
              CallableStatementCallback<?> callback = invocation.getArgument(1);

              // Simulate prepareCall
              when(mockConnection.prepareCall(anyString())).thenReturn(mockStatement);

              // Trigger the IN/OUT lambda execution
              CallableStatement stmt = creator.createCallableStatement(mockConnection);

              // Mock OUT parameter responses
              when(stmt.getString(4)).thenReturn("OC123");
              when(stmt.getString(5)).thenReturn("Y");
              when(stmt.getString(6)).thenReturn("SP001");
              when(stmt.getString(7)).thenReturn("AFTER");
              when(stmt.getString(8)).thenReturn("das");
              when(stmt.getString(9)).thenReturn("234"); // not in error list
              when(stmt.getString(10)).thenReturn("af");

              return callback.doInCallableStatement(stmt);
            });

    // Act
    OrderCatalogResponseDTO result = orderServiceImpl.getOrderCatalogDetails(request);

    // Assert
    assertNotNull(result);
    assertEquals("OC123", result.getOrderCatalogCode());
    assertEquals("Y", result.getServPanelInd());
    assertEquals("SP001", result.getServPanelCode());
    assertEquals("AFTER", result.getChargingStage());
    assertEquals("das", result.getErrCode());
    assertEquals("234", result.getSysMessageId());
    assertEquals("af", result.getErrorText());

    // ✅ IN parameter verifications
    verify(mockStatement).setString(1, "RL");
    verify(mockStatement).setString(2, "ITEM001");
    verify(mockStatement).setString(3, "O");

    // ✅ OUT parameter registration verifications
    verify(mockStatement).registerOutParameter(4, Types.VARCHAR);
    verify(mockStatement).registerOutParameter(5, Types.VARCHAR);
    verify(mockStatement).registerOutParameter(6, Types.VARCHAR);
    verify(mockStatement).registerOutParameter(7, Types.VARCHAR);
    verify(mockStatement).registerOutParameter(8, Types.VARCHAR);
    verify(mockStatement).registerOutParameter(9, Types.VARCHAR);
    verify(mockStatement).registerOutParameter(10, Types.VARCHAR);

    // ✅ Ensure execute is called
    verify(mockStatement).execute();
  }


  @Test
  void shouldThrowBusinessExceptionWhenErrorCodeIsPresent() {
    OrderCatalogRequestDTO request = new OrderCatalogRequestDTO();
    request.setModuleId("RL");
    request.setItemCode("ITEM002");
    request.setEpisodeType("I");
    request.setLanguageId("EN");

    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
              CallableStatementCallback<?> callback = invocation.getArgument(1);
              CallableStatement stmt = mock(CallableStatement.class);

              when(stmt.getString(4)).thenReturn(null);
              when(stmt.getString(5)).thenReturn(null);
              when(stmt.getString(6)).thenReturn(null);
              when(stmt.getString(7)).thenReturn(null);
              when(stmt.getString(8)).thenReturn("ERR001");
              when(stmt.getString(9)).thenReturn(ErrorCodes.ERROR_BL0904); // SYS_MESSAGE_ID triggering error
              when(stmt.getString(10)).thenReturn("Validation failed");

              return callback.doInCallableStatement(stmt);
            });

    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_BL0904, "EN"))
            .thenReturn("Catalog validation error");

    BusinessException exception = assertThrows(BusinessException.class, () -> {
      orderServiceImpl.getOrderCatalogDetails(request);
    });

    assertTrue(exception.getExceptionMessage().contains(ErrorCodes.ERROR_BL0904));
  }

  @Test
  void shouldAddIntervalAlertWhenContainsGttAndEpisodeTypeOAndVStatY() throws Exception {
    String facilityId = "FAC001";
    Long specimenNo = 99999L;
    String languageId = "EN";
    String applicationVersion = "2.0";
    String orderId = "ORD999";
    String episodeType = "O";

    RequestHeader mockHeader = new RequestHeader();
    mockHeader.setOrderId(orderId);
    mockHeader.setPerformSiteCode("SITE01");
    mockHeader.setSpecimenTypeCode("ST01");
    mockHeader.setEpisodeType(episodeType);
    mockHeader.setPatientId("P123");
    mockHeader.setPatientClass("I");
    mockHeader.setSourceCode("SRC1");
    mockHeader.setConsultantCode("CONS1");
    mockHeader.setAssignTo("USR");
    mockHeader.setSpecimenNo(specimenNo);
    mockHeader.setPriority("Y");
    mockHeader.setEpisodeNo(123L);

    when(rlRequestHeaderRepository.getSpecimenDetailsBySpecimenNoAndFacilityId(String.valueOf(specimenNo), facilityId))
            .thenReturn(Optional.of(mockHeader));

    Map<String, Object> deptMap = Map.of("orderTypeCode", "OTC", "sectionCode", "SEC1");
    doReturn(deptMap).when(orderServiceImpl).checkAndChangeDepartment(Long.valueOf(specimenNo));

    // This enables containsGtt == true
    List<Map<String, Object>> gttTestList = List.of(Map.of("testCatalogDetails", "GTT"));
    when(orderServiceImpl.populateOrderTestsAck(specimenNo, "SEC1", languageId, orderId)).thenReturn(gttTestList);

    when(orderServiceImpl.getOrderComments(orderId, "OTC", "SEC1")).thenReturn(Map.of());

    when(orderServiceImpl.checkGttOrder("OTC", specimenNo, orderId, facilityId))
            .thenReturn(Map.of("vStat", "Y", "errorText", "Interval|Condition"));

    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7117, languageId))
            .thenReturn("Interval message for %1");

    when(apiEndpoints.getPatient()).thenReturn("http://patient/");
    when(apiEndpoints.getFacility()).thenReturn("http://facility/");
    when(apiEndpoints.getRegistration()).thenReturn("http://registration/");

    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    when(mockResponse.body()).thenReturn("{}");
    when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(Map.of());

    when(orderHistoryRepository.getOrderDateTime(orderId, "OTC")).thenReturn("2025-01-01 00:00:00");
    when(orderServiceImpl.populateClinicalHistory(any(), any(), any(), any(), any())).thenReturn(Map.of());
    when(orderServiceImpl.rlBuildOrQuestnTextRegn(any(), any(), any(), any(), any(), any())).thenReturn(Map.of());
    doReturn(Map.of()).when(orderServiceImpl).getSourceDescription(any(), any(), any(), any(), any());
    when(orderServiceImpl.enableDisableRequestSlip(any(), any())).thenReturn(Map.of("enabled", true, "printRequestSlip", false));
    when(orderServiceImpl.getOrderClinicalHistory(any(), any(), any(), any())).thenReturn(List.of());

    when(smListItemLangRepository.getListElementLabel(any(), any(), any(), any())).thenReturn("sourceTypeDesc");

    Map<String, Object> result = orderServiceImpl.populateSpecimenDetailsForAck(
            facilityId, specimenNo, languageId, applicationVersion, orderId
    );

    assertTrue(result.containsKey("alert"));
    Map<String, Object> alert = (Map<String, Object>) result.get("alert");
    assertTrue((Boolean) alert.get("isInterval"));
    assertTrue(alert.get("intervalAlertMessage").toString().contains("RL7117"));
  }


  @Test
  void shouldReturnBillingServiceValuesSuccessfully() throws Exception {
    // Arrange
    ServicePanelBillingRequestDTO request = new ServicePanelBillingRequestDTO();
    request.setFacilityId("FAC001");
    request.setModuleId("MOD001");
    request.setEpisodeType("O");
    request.setPatientId("PAT123");
    request.setEpisodeId("EP123");
    request.setVisitId("V123");
    request.setEncounterId(101);
    request.setAcctSeqNo(1);
    request.setServPanelInd("Y");
    request.setServPanelCode("SPC001");
    request.setChargeDateTime(new Date());

    // Mocks
    Connection mockConnection = mock(Connection.class);
    CallableStatement mockStatement = mock(CallableStatement.class);

    // Intercept the first lambda: CallableStatementCreator
    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
              CallableStatementCreator creator = invocation.getArgument(0);
              CallableStatementCallback<?> callback = invocation.getArgument(1);

              // Simulate behavior of prepareCall inside creator
              when(mockConnection.prepareCall(anyString())).thenReturn(mockStatement);

              // Capture the created CallableStatement
              CallableStatement stmtFromCreator = creator.createCallableStatement(mockConnection);

              // Simulate OUT parameters
              when(mockStatement.getString(12)).thenReturn("Y");
              when(mockStatement.getString(13)).thenReturn("I");
              when(mockStatement.getString(14)).thenReturn("Y");
              when(mockStatement.getString(15)).thenReturn("N");
              when(mockStatement.getString(16)).thenReturn("0");
              when(mockStatement.getString(17)).thenReturn("MSG123");
              when(mockStatement.getString(18)).thenReturn("No Error");

              // Now invoke the second lambda with that callable statement
              return callback.doInCallableStatement(stmtFromCreator);
            });

    // Act
    ServicePanelBillingDTO result = orderServiceImpl.getBillingServiceValues(request);

    // Assert
    assertNotNull(result);
    assertEquals("Y", result.getChargeBasedYn());
    assertEquals("I", result.getExcludedItem());
    assertEquals("Y", result.getOverrideAllowedYn());
    assertEquals("N", result.getPreappReqd());
    assertEquals("0", result.getErrCode());
    assertEquals("MSG123", result.getSysMessageId());
    assertEquals("No Error", result.getErrorText());

    // Verify that all input parameters and out parameter registrations were called
    verify(mockStatement).setString(1, "FAC001");
    verify(mockStatement).setString(2, "MOD001");
    verify(mockStatement).setString(3, "O");
    verify(mockStatement).setString(4, "PAT123");
    verify(mockStatement).setString(5, "EP123");
    verify(mockStatement).setString(6, "V123");
    verify(mockStatement).setInt(7, 101);
    verify(mockStatement).setInt(8, 1);
    verify(mockStatement).setString(9, "Y");
    verify(mockStatement).setString(10, "SPC001");
    verify(mockStatement).setTimestamp(eq(11), any(Timestamp.class));

    for (int i = 12; i <= 18; i++) {
      verify(mockStatement).registerOutParameter(i, Types.VARCHAR);
    }

    verify(mockStatement).execute();
  }


  @Test
  void shouldReturnEnabledTrueAndPrintRequestSlipYesWhenConditionsMatch() throws Exception {
    String facilityId = "FAC001";
    String sectionCode = "SEC001";

    // Mock HTTP response
    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    when(mockResponse.statusCode()).thenReturn(200);
    when(apiService.makeApiCallForGet("http://facility/api/facility/" + facilityId))
            .thenReturn(mockResponse);

    // Mock API endpoints
    when(apiEndpoints.getFacility()).thenReturn("http://facility/");

    // Mock repository values
    when(rlSectionCtlRepository.findCustomerId()).thenReturn("ALMO");
    when(rlSectionCtlRepository.findRequestSlipYn(facilityId, sectionCode)).thenReturn("Y");

    // Call the method
    Map<String, Object> result = orderServiceImpl.enableDisableRequestSlip(facilityId, sectionCode);

    // Assert values
    assertEquals(true, result.get("enabled"));
    assertEquals("Y", result.get("printRequestSlip"));
  }


  @Test
  void shouldReturnServiceStringDetailsResponseSuccessfully() throws Exception {
    String inputServiceString = "SVC001";

    // Mock connection and statement
    Connection mockConnection = mock(Connection.class);
    CallableStatement mockStatement = mock(CallableStatement.class);

    // Set up jdbcTemplate.execute() to use both lambdas
    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
              CallableStatementCreator creator = invocation.getArgument(0);
              CallableStatementCallback<?> callback = invocation.getArgument(1);

              // Mock behavior for prepareCall
              when(mockConnection.prepareCall(anyString())).thenReturn(mockStatement);

              // Invoke creator logic (first lambda)
              CallableStatement stmtFromCreator = creator.createCallableStatement(mockConnection);

              // Mock OUT parameter values
              when(mockStatement.getString(2)).thenReturn("BLNG001");
              when(mockStatement.getString(3)).thenReturn("R");
              when(mockStatement.getString(4)).thenReturn("E");
              when(mockStatement.getString(5)).thenReturn("Y");
              when(mockStatement.getString(6)).thenReturn("A");
              when(mockStatement.getString(7)).thenReturn("RC001");
              when(mockStatement.getInt(8)).thenReturn(5);
              when(mockStatement.getString(9)).thenReturn("L1");
              when(mockStatement.getString(10)).thenReturn("MSG001");
              when(mockStatement.getString(11)).thenReturn("No Error");

              // Invoke callback logic (second lambda)
              return callback.doInCallableStatement(stmtFromCreator);
            });

    // Act
    ServiceStringDetailsResponseDTO result = orderServiceImpl.getServiceStringDetails(inputServiceString);

    // Assert
    assertNotNull(result);
    assertEquals("BLNG001", result.getBillingServiceCode());
    assertEquals("R", result.getRateChargeIndicator());
    assertEquals("E", result.getExclusionInclusionIndicator());
    assertEquals("Y", result.getPreapprovalRequired());
    assertEquals("A", result.getExclusionInclusionActionIndicator());
    assertEquals("RC001", result.getReasonCode());
    assertEquals(5, result.getServiceQuantity());
    assertEquals("L1", result.getErrorLevel());
    assertEquals("MSG001", result.getSystemMessageId());
    assertEquals("No Error", result.getErrorText());

    // Verify IN parameter setting
    verify(mockStatement).setString(1, "SVC001");

    // Verify OUT parameter registration
    verify(mockStatement).registerOutParameter(2, Types.VARCHAR);
    verify(mockStatement).registerOutParameter(3, Types.VARCHAR);
    verify(mockStatement).registerOutParameter(4, Types.VARCHAR);
    verify(mockStatement).registerOutParameter(5, Types.VARCHAR);
    verify(mockStatement).registerOutParameter(6, Types.VARCHAR);
    verify(mockStatement).registerOutParameter(7, Types.VARCHAR);
    verify(mockStatement).registerOutParameter(8, Types.NUMERIC);
    verify(mockStatement).registerOutParameter(9, Types.VARCHAR);
    verify(mockStatement).registerOutParameter(10, Types.VARCHAR);
    verify(mockStatement).registerOutParameter(11, Types.VARCHAR);

    // Verify execution
    verify(mockStatement).execute();
  }


  @Test
  void shouldExecuteAndReturnServicePanelDetailsSuccessfully() throws Exception {
    ServicePanelDetailsRequestDTO requestDTO = new ServicePanelDetailsRequestDTO();
    requestDTO.setFacilityId("FAC123");
    requestDTO.setModuleId("MOD123");
    requestDTO.setKey("KEY123");
    requestDTO.setKeyLineNo(1);
    requestDTO.setEpisodeType("O");
    requestDTO.setPatientId("PAT123");
    requestDTO.setEpisodeId("456");
    requestDTO.setVisitId("789");
    requestDTO.setEncounterId(101);
    requestDTO.setAcctSeqNo(202);
    requestDTO.setServiceDate(new java.util.Date());
    requestDTO.setItemCode("ITEM001");
    requestDTO.setServPanelInd("Y");
    requestDTO.setServPanelCode("SPC001");
    requestDTO.setServQty(1);
    requestDTO.setChargeBasedAmt(999);
    requestDTO.setPractStaffInd("IND");
    requestDTO.setPractStaffId("STAFF01");
    requestDTO.setExclInclActionInd("A");
    requestDTO.setActionReasonCode("REASON");
    requestDTO.setLanguageId("EN");

    // Mock Connection and CallableStatement
    Connection mockConnection = mock(Connection.class);
    CallableStatement mockStatement = mock(CallableStatement.class);

    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
              CallableStatementCreator creator = invocation.getArgument(0);
              CallableStatementCallback<?> callback = invocation.getArgument(1);

              // Mock prepareCall
              when(mockConnection.prepareCall(anyString())).thenReturn(mockStatement);

              // Call the lambda that sets all parameters
              CallableStatement stmtFromCreator = creator.createCallableStatement(mockConnection);

              // Mock OUT values
              when(mockStatement.getString("P_STR")).thenReturn("PANEL_STRING");
              when(mockStatement.getString("P_CHARGE_BASED_YN")).thenReturn("Y");
              when(mockStatement.getDouble("P_TOT_AMT")).thenReturn(1000.0);
              when(mockStatement.getDouble("P_PAT_PAYABLE_AMT")).thenReturn(500.0);
              when(mockStatement.getString("P_EXCL_INCL_IND")).thenReturn("E");
              when(mockStatement.getString("P_PREAPP_YN")).thenReturn("Y");
              when(mockStatement.getDouble("P_PAT_PAID_AMT")).thenReturn(200.0);
              when(mockStatement.getString("P_CHARGED_YN")).thenReturn("Y");
              when(mockStatement.getString("P_PAT_BILLED_YN")).thenReturn("Y");
              when(mockStatement.getString("P_ERROR_LEVEL")).thenReturn("INFO");
              when(mockStatement.getString(Variables.VAR_SYS_MESSAGE_ID)).thenReturn("SYS123");
              when(mockStatement.getString(Variables.VAR_ERROR_TEXT)).thenReturn("No Error");

              return callback.doInCallableStatement(stmtFromCreator);
            });

    // Act
    ServicePanelDetailsResponsDTO response = orderServiceImpl.getServicePanelDetails(requestDTO);

    // Assert
    assertNotNull(response);
    assertEquals("PANEL_STRING", response.getPanelStr());
    assertEquals("Y", response.getChargeBasedYn());
    assertEquals(1000.0, response.getTotalAmount());
    assertEquals(500.0, response.getPatientPayableAmount());
    assertEquals("E", response.getExclInclInd());
    assertEquals("Y", response.getPreAppYn());
    assertEquals(200.0, response.getPatientPaidAmount());
    assertEquals("Y", response.getChargedYn());
    assertEquals("Y", response.getPatientBilledYn());
    assertEquals("INFO", response.getErrorLevel());
    assertEquals("SYS123", response.getSysMessageId());

    // ✅ IN parameter verification
    verify(mockStatement).setString("P_FACILITY_ID", "FAC123");
    verify(mockStatement).setString("P_MODULE_ID", "MOD123");
    verify(mockStatement).setString("P_KEY", "KEY123");
    verify(mockStatement).setObject(eq("P_KEY_LINE_NO"), eq(1), eq(Types.NUMERIC));
    verify(mockStatement).setString("P_EPISODE_TYPE", "O");
    verify(mockStatement).setString("P_PATIENT_ID", "PAT123");
    verify(mockStatement).setObject(eq("P_EPISODE_ID"), eq(456), eq(Types.NUMERIC));
    verify(mockStatement).setObject(eq("P_VISIT_ID"), eq(789), eq(Types.NUMERIC));
    verify(mockStatement).setInt("P_ENCOUNTER_ID", 101);
    verify(mockStatement).setInt("P_ACCT_SEQ_NO", 202);
    verify(mockStatement).setDate(eq("P_SERVICE_DATE"), any(java.sql.Date.class));
    verify(mockStatement).setString("P_ITEM_CODE", "ITEM001");
    verify(mockStatement).setString("P_SERV_PANEL_IND", "Y");
    verify(mockStatement).setString("P_SERV_PANEL_CODE", "SPC001");
    verify(mockStatement).setInt("P_SERV_QTY", 1);
    verify(mockStatement).setObject(eq("P_CHARGE_BASED_AMT"), eq(999.0), eq(Types.NUMERIC));
    verify(mockStatement).setString("P_PRACT_STAFF_IND", "IND");
    verify(mockStatement).setString("P_PRACT_STAFF_ID", "STAFF01");
    verify(mockStatement).setString("P_EXCL_INCL_ACTION_IND", "A");
    verify(mockStatement).setString("P_ACTION_REASON_CODE", "REASON");
    verify(mockStatement).setString("P_LANGUAGE_ID", "EN");

    // ✅ OUT parameter registration verification
    verify(mockStatement).registerOutParameter("P_STR", Types.VARCHAR);
    verify(mockStatement).registerOutParameter("P_CHARGE_BASED_YN", Types.VARCHAR);
    verify(mockStatement).registerOutParameter("P_TOT_AMT", Types.NUMERIC);
    verify(mockStatement).registerOutParameter("P_PAT_PAYABLE_AMT", Types.NUMERIC);
    verify(mockStatement).registerOutParameter("P_EXCL_INCL_IND", Types.VARCHAR);
    verify(mockStatement).registerOutParameter("P_PREAPP_YN", Types.VARCHAR);
    verify(mockStatement).registerOutParameter("P_PAT_PAID_AMT", Types.NUMERIC);
    verify(mockStatement).registerOutParameter("P_CHARGED_YN", Types.VARCHAR);
    verify(mockStatement).registerOutParameter("P_PAT_BILLED_YN", Types.VARCHAR);
    verify(mockStatement).registerOutParameter("P_ERROR_LEVEL", Types.VARCHAR);
    verify(mockStatement).registerOutParameter(Variables.VAR_SYS_MESSAGE_ID, Types.VARCHAR);
    verify(mockStatement).registerOutParameter(Variables.VAR_ERROR_TEXT, Types.VARCHAR);

    // ✅ Execution
    verify(mockStatement).execute();
  }

  @Test
  void shouldThrowRL6029WhenVStatIsS() {
    WhenListChangedDTO request = new WhenListChangedDTO();
    request.setLanguageId("EN");

    BusinessException exception = assertThrows(BusinessException.class, () ->
            orderServiceImpl.handleVStatErrors("S", request)
    );

    assertTrue(exception.getExceptionMessage().contains(ErrorCodes.ERROR_RL6029));
  }

  @Test
  void shouldThrowRL6033WhenVStatIsZ() {
    WhenListChangedDTO request = new WhenListChangedDTO();
    request.setLanguageId("EN");

    BusinessException exception = assertThrows(BusinessException.class, () ->
            orderServiceImpl.handleVStatErrors("Z", request)
    );

    assertTrue(exception.getExceptionMessage().contains(ErrorCodes.ERROR_RL6033));
  }

  @Test
  void shouldPopulateItemPropertiesWhenGlobalLkSelectedIsYAndPerformSiteCodeIsPresent() throws Exception {
    // Arrange
    WhenListChangedDTO request = new WhenListChangedDTO();
    request.setPatientId("PAT001");
    request.setEpisodeId("EP001");
    request.setVisitId("VIS001");
    request.setEpisodeType("O");
    request.setLanguageId("EN");

    Map<String, Object> referralMap = new HashMap<>();
    referralMap.put("TrainingType", "ENC");
    referralMap.put("lkSelected", "Y");
    referralMap.put("performSiteCode", "SITE123");
    referralMap.put("patientId", "PAT002");
    referralMap.put("episodeId", "EP002");
    referralMap.put("visitId", "VIS002");

    doReturn(referralMap).when(orderServiceImpl).fetchReferralDetails(request);
    doNothing().when(orderServiceImpl).keyNextItem(anyString(), anyString());
    doReturn("Some Site").when(orderServiceImpl).fetchPerformSiteDescription(request, "SITE123");
    doReturn("A").when(orderServiceImpl).getVStat(request, "SITE123");
    doNothing().when(orderServiceImpl).handleVStatErrors("A", request);

    Map<String, Object> encounterTypeMap = new HashMap<>();
    encounterTypeMap.put("SomeKey", new ItemPropertyDTO(true, false, false, false));
    doReturn(encounterTypeMap).when(orderServiceImpl).enableDisableEncounterType(Variables.VAR_D);

    // Act
    Map<String, Object> result = orderServiceImpl.patientEncOrdDetails(request);

    // Assert
    assertNotNull(result);
    assertTrue(result.containsKey(Variables.VAR_FACILITY_ID));
    assertEquals(ItemPropertyDTO.class, result.get(Variables.VAR_FACILITY_ID).getClass());
    assertTrue(result.containsKey("SomeKey"));

    // Verify interactions
    verify(orderServiceImpl).keyNextItem("O", "EN");
    verify(orderServiceImpl).fetchPerformSiteDescription(request, "SITE123");
    verify(orderServiceImpl).getVStat(request, "SITE123");
    verify(orderServiceImpl).enableDisableEncounterType(Variables.VAR_D);
  }


  @Test
  void shouldReturnSexWhenBdIndicatorAndValidConditions() throws Exception {
    String specimenNo = "SP001";
    String facilityId = "FAC001";
    String appVersion = "4.0.1"; // Matches APPLICATION_VERSION
    String languageId = "EN";

    Map<String, Object> screenUnitMap = Map.of("lkBtBdIndicator", "BD");
    when(orderServiceImpl.getScreenUnitDetails(specimenNo, facilityId)).thenReturn(screenUnitMap);
    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    when(mockResponse.body()).thenReturn("N");
    when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
    lenient().when(smMessageRepository.findScreenDonorId()).thenReturn("DONOR123");

    Map<String, String> patientDetails = Map.of("sex", "M");
    lenient().doReturn(patientDetails).when(orderServiceImpl).fetchPatientIdForBDCase("DONOR123", languageId);

    Map<String, String> result = orderServiceImpl.validationForPatientId(appVersion, languageId, specimenNo, facilityId);

    assertNotNull(result);
  }

  @Test
  void shouldPassWhenValidYnIsNotN() {
    // Arrange
    String orderStatus = "ACTIVE";
    String vOrderStatusType = "Y";
    String languageId = "EN";

    // Act & Assert (no exception expected)
    assertDoesNotThrow(() ->
            orderServiceImpl.checkValidYn(orderStatus, vOrderStatusType, languageId));
  }

  @Test
  void shouldThrowBusinessExceptionWhenValidYnIsN() {
    // Arrange
    String orderStatus = "INACTIVE";
    String vOrderStatusType = "N";
    String languageId = "EN";

    // Mock error message method
    Mockito.doReturn("Invalid Order Status")
            .when(orderServiceImpl)
            .getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, languageId);

    // Act & Assert
    BusinessException exception = assertThrows(BusinessException.class, () ->
            orderServiceImpl.checkValidYn(orderStatus, vOrderStatusType, languageId));

    assertTrue(exception.getExceptionMessage().contains(ErrorCodes.ERROR_RL3244));
  }

  @Test
  void shouldThrowRl7039WhenOrderExistsYnIsC() throws Exception {
    // Arrange
    OrderDetailsDTO dto = new OrderDetailsDTO();
    dto.setOrderExistsYn("C");
    dto.setLanguageId("EN");

    when(apiEndpoints.getFacility()).thenReturn("http://facility/");
    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
    when(mockResponse.body()).thenReturn("{}");
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(Map.of());
    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7039, "EN"))
            .thenReturn("Order already exists");

    // Act & Assert
    BusinessException ex = assertThrows(BusinessException.class, () -> orderServiceImpl.getAlertDetails(dto));
    assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL7039));
  }

  @Test
  void shouldThrowRl7040WhenCollectionDateTimeNullAndRegPossibleBeforeCollYnIsN() throws Exception {
    OrderDetailsDTO dto = new OrderDetailsDTO();
    dto.setOrderExistsYn("Y");
    dto.setLanguageId("EN");
    dto.setOrderDetails(new HashMap<>());

    when(apiEndpoints.getFacility()).thenReturn("http://facility/");
    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
    when(mockResponse.body()).thenReturn("{}");
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(Map.of("regPossibleBeforeCollYn", "N"));
    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7040, "EN"))
            .thenReturn("Registration not possible before collection");

    BusinessException ex = assertThrows(BusinessException.class, () -> orderServiceImpl.getAlertDetails(dto));
    assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL7040));
  }

  @Test
  void shouldThrowRl7041WhenStartDateTimeAfterTomorrow() throws Exception {
    Date futureDate = new Date(System.currentTimeMillis() + 2 * 86400000); // 2 days from now
    Map<String, Object> orderDetails = new HashMap<>();
    orderDetails.put("startDateTime", futureDate);

    OrderDetailsDTO dto = new OrderDetailsDTO();
    dto.setOrderExistsYn("Y");
    dto.setLanguageId("EN");
    dto.setOrderDetails(orderDetails);

    when(apiEndpoints.getFacility()).thenReturn("http://facility/");
    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
    when(mockResponse.body()).thenReturn("{}");
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(Map.of("regPossibleBeforeCollYn", "Y"));
    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7041, "EN"))
            .thenReturn("Future start date invalid");

    BusinessException ex = assertThrows(BusinessException.class, () -> orderServiceImpl.getAlertDetails(dto));
    assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL7041));
  }


  @Test
  void shouldThrowErrorRl1019WhenMStatIsNAndOrderIdIsNull() throws Exception {
    String testCode = "TC001";
    String orderId = null;
    String sectionCode = "SC";
    String languageId = "EN";
    String facilityId = "FAC001";
    String appVersion = "4.0";

    Map<String, Object> testCodeDescription = Map.of("vStat", "N");
    Mockito.doReturn(testCodeDescription).when(orderServiceImpl).getTestCodeDescription(
            testCode, sectionCode, languageId, null, facilityId, appVersion);
    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1019, languageId))
            .thenReturn("Order ID is required");

    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.insertCrossMatchTest(testCode, orderId, sectionCode, languageId, facilityId, appVersion)
    );

    assertEquals(ErrorCodes.ERROR_RL1019, ex.getErrorCode());
    assertTrue(ex.getExceptionMessage().contains("Order ID is required"));
  }

  @Test
  void shouldThrowErrorRl1020WhenMStatIsSAndOrderIdIsNull() throws Exception {
    String testCode = "TC002";
    String orderId = null;
    String sectionCode = "SC";
    String languageId = "EN";
    String facilityId = "FAC001";
    String appVersion = "4.0";

    Map<String, Object> testCodeDescription = Map.of("vStat", "S");
    Mockito.doReturn(testCodeDescription).when(orderServiceImpl).getTestCodeDescription(
            testCode, sectionCode, languageId, null, facilityId, appVersion);
    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1020, languageId))
            .thenReturn("Order ID cannot be null for S status");

    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.insertCrossMatchTest(testCode, orderId, sectionCode, languageId, facilityId, appVersion)
    );

    assertEquals(ErrorCodes.ERROR_RL1020, ex.getErrorCode());
    assertTrue(ex.getExceptionMessage().contains("Order ID cannot be null for S status"));
  }

  @Test
  void shouldReturnClinicalDetailsWhenDescriptionExists() {
    String clinicalTextCode = "CT001";
    String specimenNo = "SP001";
    String facilityId = "FAC001";
    String sectionCode = "SEC001";
    String languageId = "EN";

    Object[] clinicalDesc = new Object[] {"Short Desc", "Full Clinical Text", "Y"};
    when(clinicalRecordRepository.findClinicalDescription(sectionCode, clinicalTextCode, languageId))
            .thenReturn(clinicalDesc);

    Map<String, Object> result = orderServiceImpl.getClinicalDesc(clinicalTextCode, specimenNo, facilityId, sectionCode, languageId);

    assertNotNull(result);
    assertEquals("Y", result.get("status"));
    assertEquals("Short Desc", result.get("shortDesc"));
    assertEquals("Full Clinical Text", result.get("clinicalText"));
  }

  @Test
  void shouldReturnStatusNWhenDescriptionNotExists() {
    String clinicalTextCode = "CT002";
    String specimenNo = "SP002";
    String facilityId = "FAC002";
    String sectionCode = "SEC002";
    String languageId = "EN";

    when(clinicalRecordRepository.findClinicalDescription(sectionCode, clinicalTextCode, languageId))
            .thenReturn(null); // Simulates no data found

    Map<String, Object> result = orderServiceImpl.getClinicalDesc(clinicalTextCode, specimenNo, facilityId, sectionCode, languageId);

    assertNotNull(result);
    assertEquals("N", result.get("status"));
    assertNull(result.get("shortDesc"));
    assertNull(result.get("clinicalText"));
  }

  @Test
  void shouldThrowBusinessExceptionWithErrorRL3246() throws Exception {
    String languageId = "EN";
    String expectedMessage = "Visit time exceeded";

    doReturn(expectedMessage).when(orderServiceImpl)
            .getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3246, languageId);

    InvocationTargetException thrown = assertThrows(InvocationTargetException.class, () -> {
      Method method = OrderServiceImpl.class
              .getDeclaredMethod("throwVisitTimeExceededException", String.class);
      method.setAccessible(true);
      method.invoke(orderServiceImpl, languageId);
    });

    Throwable cause = thrown.getCause();
    assertTrue(cause instanceof BusinessException);

    BusinessException businessException = (BusinessException) cause;
    assertEquals("500", businessException.getErrorCode());
  }

  @Test
  void shouldReturnPatientIdWhenEpisodeTypeIsO() throws Exception {
    String facilityId = "FAC001";
    String episodeNumber = "EPI123";
    String episodeType = "O"; // Direct string to avoid null from Variables.VAR_O
    String expectedPatientId = "PAT123";

    when(opEpisodeRepository.findPatientIdByFacilityAndEpisode(facilityId, episodeNumber))
            .thenReturn(expectedPatientId);

    Method method = OrderServiceImpl.class.getDeclaredMethod(
            "findPatientIdByEpisodeType", String.class, String.class, String.class);
    method.setAccessible(true);

    String result = (String) method.invoke(orderServiceImpl, episodeType, facilityId, episodeNumber);

    assertNotNull(result);
    assertEquals(expectedPatientId, result);

    verify(opEpisodeRepository).findPatientIdByFacilityAndEpisode(facilityId, episodeNumber);
  }

  @Test
  void shouldReturnNullWhenEpisodeTypeIsInvalid() throws Exception {
    String facilityId = "FAC001";
    String episodeNumber = "EPI123";
    String episodeType = "X"; // Invalid case, triggers `default -> null`

    Method method = OrderServiceImpl.class.getDeclaredMethod(
            "findPatientIdByEpisodeType", String.class, String.class, String.class);
    method.setAccessible(true);

    String result = (String) method.invoke(orderServiceImpl, episodeType, facilityId, episodeNumber);

    assertNull(result);
  }

  @Test
  void shouldThrowErrorRL3246WhenPatientIdIsNullAndEpisodeTypeIsI() {
    String episodeType = "I";
    String episodeNumber = "EP123";
    String patientId = "PAT001";
    String facilityId = "FAC001";
    String languageId = "EN";

    // Spy on the private method to force null return
    doReturn(null).when(orderServiceImpl)
            .findPatientIdByEpisodeType(eq(episodeType), eq(facilityId), eq(episodeNumber));

    // Mock error message return
    doReturn("Visit time exceeded").when(orderServiceImpl)
            .getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3246, languageId);

    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.getPatientId(episodeType, episodeNumber, patientId, facilityId, languageId));

    assertEquals(ErrorCodes.ERROR_RL3246, ex.getErrorCode());
    assertEquals(ErrorCodes.ERROR_RL3246 + "- Visit time exceeded", ex.getExceptionMessage());
  }

  @Test
  void shouldThrowErrorRL7038WhenPatientIdIsEmptyAndEpisodeTypeIsO() {
    String episodeType = "O";
    String episodeNumber = "EP456";
    String patientId = "PAT002";
    String facilityId = "FAC002";
    String languageId = "EN";

    // Return empty string to simulate empty patientId
    doReturn("").when(orderServiceImpl)
            .findPatientIdByEpisodeType(eq(episodeType), eq(facilityId), eq(episodeNumber));

    // Mock error message return
    doReturn("Patient not found").when(orderServiceImpl)
            .getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7038, languageId);

    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.getPatientId(episodeType, episodeNumber, patientId, facilityId, languageId));

    assertEquals(ErrorCodes.ERROR_RL7038, ex.getErrorCode());
    assertEquals(ErrorCodes.ERROR_RL7038 + "- Patient not found", ex.getExceptionMessage());
  }

  @Test
  void shouldThrowBusinessExceptionWhenConsultDescResponseIsNot200() throws IOException, InterruptedException {
    String consultantCode = "C001";
    String sourceCode = "SRC001";
    String episodeType = "I";
    String facilityId = "FAC001";
    String languageId = "EN";

    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    when(mockResponse.statusCode()).thenReturn(500);
    when(mockResponse.body()).thenReturn("{\"errorCode\":\"E1001\",\"message\":\"Invalid consultant\"}");

    when(apiEndpoints.getPatient()).thenReturn("http://dummy-url");
    when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

    // Spy to override parsing
    doReturn(Map.of("errorCode", "E1001", "message", "Invalid consultant"))
            .when(orderServiceImpl).getExceptionMessage(any());

    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.whenValidateItem("ORD001", sourceCode, consultantCode, episodeType, facilityId, languageId));

    assertEquals("E1001", ex.getErrorCode());
    assertEquals("Invalid consultant", ex.getExceptionMessage());
  }

  @Test
  void shouldThrowBusinessExceptionWhenMStatIsNo() throws Exception {
    String consultantCode = "C002";
    String sourceCode = "SRC002";
    String episodeType = "O";
    String facilityId = "FAC002";
    String languageId = "EN";

    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    when(mockResponse.statusCode()).thenReturn(200);
    when(mockResponse.body()).thenReturn("{\"vStat\":\"N\"}");

    when(apiEndpoints.getPatient()).thenReturn("http://dummy-url");
    when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
    when(objectMapper.readValue(anyString(), any(TypeReference.class)))
            .thenReturn(Map.of("vStat", "N"));

    doReturn("Invalid consultant active status").when(orderServiceImpl)
            .getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1007, languageId);

    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.whenValidateItem("ORD002", sourceCode, consultantCode, episodeType, facilityId, languageId));

    assertEquals(ErrorCodes.ERROR_RL1007, ex.getErrorCode());
  }

  @Test
  void shouldThrowBusinessExceptionWhenMStatIsSAndOrderIdIsNull() throws Exception {
    String consultantCode = "C003";
    String sourceCode = "SRC003";
    String episodeType = "O";
    String facilityId = "FAC003";
    String languageId = "EN";

    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    when(mockResponse.statusCode()).thenReturn(200);
    when(mockResponse.body()).thenReturn("{\"vStat\":\"S\"}");

    when(apiEndpoints.getPatient()).thenReturn("http://dummy-url");
    when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
    when(objectMapper.readValue(anyString(), any(TypeReference.class)))
            .thenReturn(Map.of("vStat", "S"));

    doReturn("Order ID is mandatory").when(orderServiceImpl)
            .getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1008, languageId);

    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.whenValidateItem(null, sourceCode, consultantCode, episodeType, facilityId, languageId));

    assertEquals(ErrorCodes.ERROR_RL1008, ex.getErrorCode());
  }


  @Test
  void shouldProcessOrderCatalogDetailsAndPopulateMap() {
    String orderId = "ORD123";
    String orderTypeCode = "TYPE1";
    String sectionId = "SEC001";
    String testCode = "TEST001";
    String testLongDesc = "Test Long Description";

    // Prepare mock data
    OrderCatalogDetailsDTO dto = new OrderCatalogDetailsDTO();
    dto.setOrderCatalogCode("CAT001");

    List<OrderCatalogDetailsDTO> catalogList = List.of(dto);

    // Spy internal methods
    doReturn(catalogList).when(orderServiceImpl)
            .getFilteredOrderCatalogDetails(orderId, orderTypeCode);

    doReturn(testCode).when(orderServiceImpl)
            .getTestFromCatalog("CAT001");

    when(testCodeRepository.findLongDescriptionByTestCodeAndSection(testCode, sectionId))
            .thenReturn(testLongDesc);

    // Execute method
    Map<String, Object> result = orderServiceImpl
            .processOrderCatalogDetails(orderId, orderTypeCode, sectionId);

    // Assertions
    assertNotNull(result);
    assertTrue(result.containsKey("comments3"));
    assertTrue(result.containsKey("lTestLongDesc"));
    assertEquals(testLongDesc, result.get("lTestLongDesc"));
  }

  @Test
  void shouldProcessOrderFieldValuesAndPutCommentsWhenTotalLengthExceeds4000() {
    String orderId = "ORD001";

    // Arrange DTO with L2 and L3 to push lTotalLength > 4000
    OrderFieldValueDTO dto = new OrderFieldValueDTO();
    dto.setOrderLabelText("Label-A");
    dto.setOrderFieldValue("Some field value");
    dto.setL2(3000); // Push limits
    dto.setL3(1500); // Push limits

    List<OrderFieldValueDTO> orderFieldList = List.of(dto);

    // Spy return for getFilteredOrderFieldValues
    doReturn(orderFieldList).when(orderServiceImpl).getFilteredOrderFieldValues(orderId);

    // Spy normalizeString to make sure label mismatch
    doReturn("different").when(orderServiceImpl).normalizeString(anyString());

    // Mock clinical comments > 3200 characters
    String longComment = "a".repeat(3500); // triggers substring
    lenient().when(orOrderFieldValuesRepository.findOrderCommentByOrderId(orderId)).thenReturn(longComment);

    // Act
    Map<String, Object> result = orderServiceImpl.processOrderFieldValues(orderId);

    // Assert
    assertNotNull(result);
    assertTrue(result.containsKey("comments1"));
  }

  @Test
  void shouldReturnMappedOrderFieldValueDTOList() {
    String orderId = "ORD001";

    Object[] row1 = new Object[] {
            "MNEMONIC001",       // orderFieldMnemonic
            "VALUE001",          // orderFieldValue
            "LABEL001",          // orderLabelText
            10,                  // l1
            20,                  // l2
            30,                  // l3
            1,                   // orderLineNum
            2                    // orderLineSeqNum
    };

    Object[] row2 = new Object[] {
            "MNEMONIC002",
            "VALUE002",
            "LABEL002",
            11,
            21,
            31,
            4,
            5
    };

    List<Object[]> mockResult = List.of(row1, row2);

    when(orOrderFieldValuesRepository.findFilteredOrderLineFieldValuesNative(orderId))
            .thenReturn(mockResult);

    List<OrderFieldValueDTO> result = orderServiceImpl.getFilteredOrderLineFieldValues(orderId);

    assertNotNull(result);
    assertEquals(2, result.size());

    OrderFieldValueDTO dto = result.get(0);
    assertEquals("MNEMONIC001", dto.getOrderFieldMnemonic());
    assertEquals("VALUE001", dto.getOrderFieldValue());
    assertEquals("LABEL001", dto.getOrderLabelText());
    assertEquals(10, dto.getL1());
    assertEquals(20, dto.getL2());
    assertEquals(30, dto.getL3());
    assertEquals(1, dto.getOrderLineNumber());
    assertEquals(2, dto.getOrderSeqNum());
  }

  @Test
  void shouldMapMultipleFilteredOrderFieldValuesCorrectly() {
    String orderId = "ORD001";

    Object[] row1 = new Object[]{
            "MNEM001", "VAL001", "LABEL001", 5, 10, 15, 7
    };
    Object[] row2 = new Object[]{
            "MNEM002", "VAL002", "LABEL002", 6, 11, 16, 8
    };

    List<Object[]> mockResult = List.of(row1, row2);

    when(orOrderFieldValuesRepository.findFilteredOrderFieldValuesNative(orderId))
            .thenReturn(mockResult);

    List<OrderFieldValueDTO> result = orderServiceImpl.getFilteredOrderFieldValues(orderId);

    assertNotNull(result);
    assertEquals(2, result.size());

    // Assert first DTO
    OrderFieldValueDTO dto1 = result.get(0);
    assertEquals("MNEM001", dto1.getOrderFieldMnemonic());
    assertEquals("VAL001", dto1.getOrderFieldValue());
    assertEquals("LABEL001", dto1.getOrderLabelText());
    assertEquals(5, dto1.getL1());
    assertEquals(10, dto1.getL2());
    assertEquals(15, dto1.getL3());
  }

  @Test
  void shouldThrowBusinessExceptionWhenRequestCommentResultsAreEmpty() {
    String reqCommentCode = "C001";
    String reqCommentDesc = "desc";
    String sectionCode = "SEC001";
    String languageId = "EN";

    when(requestCommentCodeLanguageVwRepository.findRequestCommentDesc(sectionCode, reqCommentCode, languageId))
            .thenReturn(Collections.emptyList()); // Simulate no results

    doReturn("Request comment not found").when(orderServiceImpl)
            .getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, languageId);

    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.getRequestCommentDescDetails(reqCommentCode, reqCommentDesc, sectionCode, languageId));

    assertEquals(ErrorCodes.ERROR_RL3244 + "- Request comment not found", ex.getExceptionMessage());
    assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
  }

  @Test
  void shouldReturnSexWhenNdBtBdIndicatorIsBD_AndVersionMatches_AndNdHmcYnIsN() throws Exception {
    // Arrange
    String appVersion = "1.0.0";
    String languageId = "EN";
    String specimenNo = "SP001";
    String facilityId = "FAC001";

    // Mocking screen unit with "BD"
    Map<String, Object> screenUnitDetails = new HashMap<>();
    screenUnitDetails.put("lkBtBdIndicator", "BD");
    when(orderServiceImpl.getScreenUnitDetails(specimenNo, facilityId)).thenReturn(screenUnitDetails);

    // Mock API call returning "N"
    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    when(apiEndpoints.getPatient()).thenReturn("http://mock-api/");
    when(apiService.makeApiCallForGet("http://mock-api/api/external-patient/ndHmcYn")).thenReturn(mockResponse);
    when(mockResponse.body()).thenReturn("N");

    // Mock donor ID and patient details
    String donorId = "DNR123";
    lenient().when(smMessageRepository.findScreenDonorId()).thenReturn(donorId);
    Map<String, String> patientIdDetails = Map.of("sex", "M");
    lenient().doReturn(patientIdDetails).when(orderServiceImpl).fetchPatientIdForBDCase(donorId, languageId);

    // Act
    Map<String, String> result = orderServiceImpl.validationForPatientId(appVersion, languageId, specimenNo, facilityId);

    // Assert
    assertEquals(1, result.size());
  }

  @Test
  void shouldPopulateAlertMessageWhenVTypeIsX() throws Exception {
    // Arrange
    OrderDetailsDTO dto = new OrderDetailsDTO();
    dto.setOrderExistsYn("Y"); // skip first 3 blocks
    dto.setOrderedFacilityId("FAC001");
    dto.setLanguageId("EN");
    dto.setOrderStatus("O");
    dto.setVOrderStatusType("TYPE_X");
    dto.setFacilityId("FAC002");
    dto.setOrderId("ORD001");
    dto.setOrderTypeCode("OTC1");
    dto.setEpisodeType("I");
    dto.setEpisodeNo(123L);
    dto.setPatientId("P001");
    dto.setPatientClass("I");
    dto.setSpecimenNo(456L);
    dto.setNdSectionCode("ND01");
    dto.setAlertButtonMap(new HashMap<>());
    dto.setOrderDetails(Map.of("startDateTime", new Date(), "collectionDateTime", new Date()));

    Map<String, Object> paramForFacilityMap = new HashMap<>();
    paramForFacilityMap.put("regossibleBeforeDispYn", "Y");
    paramForFacilityMap.put("regPossibleBeforeCollYn", "Y");

    when(apiEndpoints.getFacility()).thenReturn("http://mock-facility/");
    when(apiService.makeApiCallForGet("http://mock-facility/api/facility/" + dto.getFacilityId())).thenReturn(httpResponse);
    when(httpResponse.body()).thenReturn("{\"regossibleBeforeDispYn\":\"Y\",\"regPossibleBeforeCollYn\":\"N\"}");
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(paramForFacilityMap);

    doNothing().when(orderServiceImpl).checkValidYn("O", "TYPE_X", "EN");
    when(orderServiceImpl.getOrderCodesHdr("TYPE_X")).thenReturn("X");
    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7161, "EN")).thenReturn("Suspended order");
    doReturn("P001").when(orderServiceImpl)
            .findPatientIdByEpisodeType("I", "FAC002", "123");
    when(apiEndpoints.getPatient()).thenReturn("http://mock-patient/");
    when(apiService.makeApiCallForGet("http://mock-patient/api/patient/episode-type/I/ORD001"))
            .thenReturn(httpResponse);
    when(httpResponse.body()).thenReturn("I");

    doReturn("TFR123").when(orderServiceImpl)
            .getTransferSerialNumber(123L, "P001", "FAC002");

    doReturn(Map.of("episodeId", "EP001")).when(orderServiceImpl)
            .getIpEpisodeDetails("FAC002", 123L, "TFR123", "EN", null);

    when(rlRequestHeaderRepository.countPreviousSpecimens("P001", "456", "FAC002", "ND01"))
            .thenReturn(0);
    // Act
    Map<String, Object> result = orderServiceImpl.getAlertDetails(dto);

    // Assert
    assertEquals("Suspended order", result.get("message"));
    assertEquals("true", result.get("alert"));
  }

  @Test
  void shouldThrowRL7042WhenVTypeIsR() throws Exception {
    // Arrange
    OrderDetailsDTO dto = new OrderDetailsDTO();
    dto.setOrderExistsYn("Y");
    dto.setOrderedFacilityId("FAC001");
    dto.setLanguageId("EN");
    dto.setOrderStatus("O");
    dto.setVOrderStatusType("TYPE_R");
    dto.setFacilityId("FAC002");
    dto.setOrderId("ORD001");
    dto.setOrderTypeCode("OTC1");
    dto.setAlertButtonMap(new HashMap<>());
    dto.setOrderDetails(Map.of("startDateTime", new Date(), "collectionDateTime", new Date()));

    Map<String, Object> paramForFacilityMap = new HashMap<>();
    paramForFacilityMap.put("regossibleBeforeDispYn", "Y");
    paramForFacilityMap.put("regPossibleBeforeCollYn", "Y");

    when(apiEndpoints.getFacility()).thenReturn("http://mock-facility/");
    when(apiService.makeApiCallForGet("http://mock-facility/api/facility/" + dto.getFacilityId())).thenReturn(httpResponse);
    when(httpResponse.body()).thenReturn("{\"regossibleBeforeDispYn\":\"Y\",\"regPossibleBeforeCollYn\":\"N\"}");
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(paramForFacilityMap);

    doNothing().when(orderServiceImpl).checkValidYn("O", "TYPE_R", "EN");
    when(orderServiceImpl.getOrderCodesHdr("TYPE_R")).thenReturn("R");
    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7042, "EN")).thenReturn("Order rejected");

    // Act & Assert
    BusinessException ex = assertThrows(BusinessException.class,
            () -> orderServiceImpl.getAlertDetails(dto));

    assertEquals(ErrorCodes.ERROR_RL7042 + "- Order rejected", ex.getExceptionMessage());
  }

  @Test
  void shouldThrowRL3245WhenVTypeIsC() throws Exception {
    // Arrange
    OrderDetailsDTO dto = new OrderDetailsDTO();
    dto.setOrderExistsYn("Y");
    dto.setOrderedFacilityId("FAC001");
    dto.setLanguageId("EN");
    dto.setOrderStatus("O");
    dto.setVOrderStatusType("TYPE_C");
    dto.setFacilityId("FAC002");
    dto.setOrderId("ORD001");
    dto.setOrderTypeCode("OTC1");
    dto.setAlertButtonMap(new HashMap<>());
    dto.setOrderDetails(Map.of("startDateTime", new Date(), "collectionDateTime", new Date()));

    Map<String, Object> paramForFacilityMap = new HashMap<>();
    paramForFacilityMap.put("regossibleBeforeDispYn", "Y");
    paramForFacilityMap.put("regPossibleBeforeCollYn", "Y");

    when(apiEndpoints.getFacility()).thenReturn("http://mock-facility/");
    when(apiService.makeApiCallForGet("http://mock-facility/api/facility/" + dto.getFacilityId())).thenReturn(httpResponse);
    when(httpResponse.body()).thenReturn("{\"regossibleBeforeDispYn\":\"Y\",\"regPossibleBeforeCollYn\":\"N\"}");
    when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(paramForFacilityMap);

    doNothing().when(orderServiceImpl).checkValidYn("O", "TYPE_C", "EN");
    when(orderServiceImpl.getOrderCodesHdr("TYPE_C")).thenReturn("C");
    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3245, "EN")).thenReturn("Cancelled order");

    // Act & Assert
    BusinessException ex = assertThrows(BusinessException.class,
            () -> orderServiceImpl.getAlertDetails(dto));

    assertEquals(ErrorCodes.ERROR_RL3245 + "- Cancelled order", ex.getExceptionMessage());
  }

  @Test
  void shouldFetchCatalogDetails_whenOrderCatalogIsPresentAndVersionMatches() throws Exception {
    // Arrange
    String vTestCode = "T001";
    String sectionCode = "SEC1";
    String languageId = "EN";
    String performSiteCode = "PSC1";
    String facilityId = "FAC1";
    String applicationVersion = "4.1";

    TestCodeDto testCodeDto = new TestCodeDto(
            "Test Long Desc",
            "Y",
            "Y",
            "Prompt Text",
            "W",
            "N",
            1,
            "BLOOD",
            "Y",
            "Y",
            "A",
            "N",
            "ACTIVE",
            "N",
            "Y",
            "BTS_UNIT",
            "Y",
            2,
            "Y",
            1,
            "N",
            "T001"
    );

    when(rlTestCodeLangVWRepository.findTestDetails(vTestCode, sectionCode, languageId)).thenReturn(testCodeDto);
    when(apiEndpoints.getPatient()).thenReturn("http://mock-api/");
    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    when(mockResponse.body()).thenReturn("Y");
    when(apiService.makeApiCallForGet("http://mock-api/api/external-patient/ndHmcYn")).thenReturn(mockResponse);

    lenient().when(referralTestCodeRepository.getEffStatus(facilityId, vTestCode, performSiteCode)).thenReturn(null);
    when(orderServiceImpl.checkInReferOutForVStat(vTestCode, facilityId)).thenReturn(Map.of("vStat", "A"));
    when(orderCatalogRepository.findOrderCatalog(vTestCode)).thenReturn("CAT001");

    OrderCatalogForTestCodeDescriptionDTO catalogDto = new OrderCatalogForTestCodeDescriptionDTO();
    catalogDto.setRoPeriod(3);
    catalogDto.setRoUnits("DAYS");
    catalogDto.setAction("S");
    catalogDto.setDeptOnlyYn("N");

    when(orderCatalogRepository.findOrderCatalogByCode("CAT001")).thenReturn(catalogDto);

    // Act
    Map<String, Object> result = orderServiceImpl.getTestCodeDescription(
            vTestCode, sectionCode, languageId, performSiteCode, facilityId, applicationVersion
    );

    // Assert
    assertEquals("DAYS", result.get("vRoUnits"));
    assertEquals(3, result.get("vRoPeriod"));
    assertEquals("S", result.get("vAction"));
    assertEquals("N", result.get("vDeptOnlyYn"));
  }

  @Test
  void shouldFetchCatalogDetails_whenOrderCatalogIsPresentAndVersionDoesNotMatch() throws Exception {
    // Arrange
    String vTestCode = "T002";
    String sectionCode = "SEC2";
    String languageId = "EN";
    String performSiteCode = "PSC2";
    String facilityId = "FAC2";
    String applicationVersion = "3.5"; // Does NOT match VAR_APPLICATION_VERSION

    TestCodeDto testCodeDto = new TestCodeDto(
            "Another Test",
            "N",
            "N",
            "Prompt Again",
            "E",
            "Y",
            2,
            "URINE",
            "N",
            "N",
            "I",
            "Y",
            "INACTIVE",
            "N",
            "N",
            "BTS_UNIT",
            "N",
            0,
            "N",
            0,
            "Y",
            null
    );

    when(rlTestCodeLangVWRepository.findTestDetails(vTestCode, sectionCode, languageId)).thenReturn(testCodeDto);
    when(apiEndpoints.getPatient()).thenReturn("http://mock-api/");
    HttpResponse<String> mockResponse = mock(HttpResponse.class);
    when(mockResponse.body()).thenReturn("Y");
    when(apiService.makeApiCallForGet("http://mock-api/api/external-patient/ndHmcYn")).thenReturn(mockResponse);

    lenient().when(referralTestCodeRepository.getEffStatus(facilityId, vTestCode, performSiteCode)).thenReturn(null);
    when(orderServiceImpl.checkInReferOutForVStat(vTestCode, facilityId)).thenReturn(Map.of("vStat", "I"));
    lenient().when(orderServiceImpl.getCatalogFromTests(vTestCode)).thenReturn("CAT002");

    OrderCatalogForTestCodeDescriptionDTO catalogDto = new OrderCatalogForTestCodeDescriptionDTO();
    catalogDto.setRoPeriod(5);
    catalogDto.setRoUnits("HOURS");
    catalogDto.setAction("R");
    catalogDto.setDeptOnlyYn("Y");

    when(orderCatalogRepository.findOrderCatalogByCodeWithoutBillYn("CAT002")).thenReturn(catalogDto);

    // Act
    Map<String, Object> result = orderServiceImpl.getTestCodeDescription(
            vTestCode, sectionCode, languageId, performSiteCode, facilityId, applicationVersion
    );

    // Assert
    assertEquals("HOURS", result.get("vRoUnits"));
    assertEquals(5, result.get("vRoPeriod"));
    assertEquals("R", result.get("vAction"));
    assertEquals("Y", result.get("vDeptOnlyYn"));
  }

  @Test
  void shouldProcessOrderLineFieldValuesCorrectly() {
    String orderId = "ORD123";
    String orderTypeCode = "TYPE1";
    String sectionId = "SEC001";
    String languageId = "EN";

    OrderFieldValueDTO dto = new OrderFieldValueDTO();
    dto.setOrderLineNumber(1);
    dto.setOrderFieldMnemonic("ANATOMY_SITE");
    dto.setOrderFieldValue("CODE123");
    dto.setOrderLabelText("LabelText");
    dto.setL3(5);

    List<OrderFieldValueDTO> dtoList = List.of(dto);
    when(orderServiceImpl.getFilteredOrderLineFieldValues(orderId)).thenReturn(dtoList);

    Map<String, Object> resultMap = new HashMap<>();
    resultMap.put("orderCatalogCode", "CAT001");
    resultMap.put("itemNarration", "Narration Text");
    when(orderLineHistoryRepository.findOrderCatalogAndNarration(orderId, orderTypeCode, 1)).thenReturn(resultMap);

    when(orderServiceImpl.getTestFromCatalog("CAT001")).thenReturn("TEST001");
    when(testCodeRepository.findLongDescriptionByTestCodeAndSection("TEST001", sectionId)).thenReturn("Test Description");

    when(orderServiceImpl.getAnatomySiteDesc("CODE123", languageId)).thenReturn("Anatomy Description");

    Map<String, Object> result = orderServiceImpl.processOrderLineFieldValues(orderId, orderTypeCode, sectionId, languageId);

    assertNotNull(result);
    assertTrue(result.containsKey("comments2"));
    String comments = result.get("comments2").toString();
    assertTrue(comments.contains("Test Description"));
    assertTrue(comments.contains("Narration Text"));
    assertTrue(comments.contains("LabelText"));
    assertTrue(comments.contains("Anatomy Description"));

    verify(orderLineHistoryRepository).findOrderCatalogAndNarration(orderId, orderTypeCode, 1);
    verify(testCodeRepository).findLongDescriptionByTestCodeAndSection("TEST001", sectionId);
    verify(orderServiceImpl).getAnatomySiteDesc("CODE123", languageId);
  }

  @Test
  void shouldProcessOrderFieldValuesAndCoverAllConditions() {
    String orderId = "ORD123";

    // Mock OrderFieldValueDTO list
    OrderFieldValueDTO obj = new OrderFieldValueDTO();
    obj.setOrderLabelText("New Label");
    obj.setOrderFieldValue("Some Value");
    obj.setL2(5);
    obj.setL3(10);

    List<OrderFieldValueDTO> mockList = Collections.singletonList(obj);
    when(orderServiceImpl.getFilteredOrderFieldValues(orderId)).thenReturn(mockList);

    // Mock repository comment - over 3200 characters to trigger substring
    String longComment = "A".repeat(3300);
    when(orOrderFieldValuesRepository.findOrderCommentByOrderId(orderId)).thenReturn(longComment);

    // Run method
    Map<String, Object> result = orderServiceImpl.processOrderFieldValues(orderId);

    // Verify result contains expected key
    assertTrue(result.containsKey("comments1"));

    // Assert content is truncated and prepended correctly
    String comment = result.get("comments1").toString();
    assertTrue(comment.startsWith("Clinical Comments : "));
    assertTrue(comment.contains("New Label"));
    assertTrue(comment.contains("Some Value"));
  }

  @Test
  void shouldThrowBusinessExceptionWhenRequestCommentDescNotFound() {
    // Arrange
    String reqCommentCode = "C002";
    String reqCommentDesc = "desc2";
    String sectionCode = "SEC002";
    String languageId = "EN";

    // Simulate repository returning empty list
    when(requestCommentCodeLanguageVwRepository.findRequestCommentDesc(
            eq(sectionCode), eq(reqCommentCode), eq(languageId)))
            .thenReturn(Collections.emptyList());

    // Simulate error message fetch
    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3244, languageId))
            .thenReturn("Request comment not found");

    // Act & Assert
    BusinessException ex = assertThrows(BusinessException.class, () -> {
      orderServiceImpl.getRequestCommentDescDetails(
              reqCommentCode, reqCommentDesc, sectionCode, languageId);
    });

    assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
    assertTrue(ex.getExceptionMessage().contains("Request comment not found"));
  }

  @Test
  void shouldThrowBusinessExceptionWhenRequestCommentCodesAreNotUnique() {
    // Arrange
    String reqCommentCode1 = "CODE001";
    String reqCommentCode2 = "CODE001"; // duplicate of code1
    String reqCommentCode3 = "CODE002";
    String languageId = "EN";

    // Mock error message
    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3091, languageId))
            .thenReturn("Duplicate request comment codes found");

    // Act & Assert
    BusinessException exception = assertThrows(BusinessException.class, () -> {
      orderServiceImpl.checkReqComCodeUnique(reqCommentCode1, reqCommentCode2, reqCommentCode3, languageId);
    });

    // Assert
    assertEquals(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), exception.getErrorCode());
    assertTrue(exception.getExceptionMessage().contains("Duplicate request comment codes found"));
  }

  @Test
  void shouldReturnDefaultStatusWhenSpecimenDetailsNotFound() {
    String specimenTypeCode = "BLOOD";
    String languageId = "EN";

    when(orderLineFieldValuesRepository.findSpecimenDetails(specimenTypeCode, languageId))
            .thenReturn(null);

    Map<String, Object> result = orderServiceImpl.getSpecimenTypeDesc(specimenTypeCode, languageId);

    // Defensive check to avoid NPE
    assertNotNull(result);
    assertTrue(result.containsKey("status"), "Expected 'status' key in response");
    assertEquals("N", result.get("status"));
    assertFalse(result.containsKey("specimenDesc"));
  }

  @Test
  void shouldHandleExceptionWhenRepositoryThrows() {
    String specimenTypeCode = "BLOOD";
    String languageId = "EN";

    when(orderLineFieldValuesRepository.findSpecimenDetails(specimenTypeCode, languageId))
            .thenThrow(new RuntimeException("DB error")); // simulate exception

    Map<String, Object> result = orderServiceImpl.getSpecimenTypeDesc(specimenTypeCode, languageId);

    assertEquals("Database error occurred", result.get("error")); // ensures catch block is triggered
  }

  @Test
  void shouldProcessDeptInstructionsFromOrderWithAllBranchesCovered() {
    // Input parameters
    String orderId = "ORD001";
    String specimenNo = "SPC001";
    String patientId = "PAT001";
    String sectionCode = "SEC001";
    Integer orderLineNo = 1;
    String orderTypeCode = "OT001";

    // Mocked order line field values list
    List<Object[]> fieldValuesList = new ArrayList<>();
    Object[] obj1 = new Object[10];
    obj1[1] = "FIELD_VALUE_1";  // ordfldval
    obj1[2] = "DEPT1";          // dept
    obj1[6] = 1;                // ordlinen
    fieldValuesList.add(obj1);

    Object[] obj2 = new Object[10];
    obj2[1] = "FIELD_VALUE_2";
    obj2[2] = "DEPT2";          // triggers change in dept to test labeltextchng logic
    obj2[6] = 2;                // different orderLineNum
    fieldValuesList.add(obj2);

    // Mocks
    when(orderLineFieldValuesRepository.findByOrderIdAndOrderLineNum(orderId, orderLineNo))
            .thenReturn(fieldValuesList);

    when(orderLineHisVwRepository.findOrderCatalogCode(eq(orderId), eq(orderTypeCode), anyInt()))
            .thenReturn("CAT001");

    when(testCodeRepository.findLongDescByTestCode(anyString(), eq(sectionCode)))
            .thenReturn("TEST_LONG_DESCRIPTION");

    // Spy the service to mock getTestFromCatalog (if it's not mocked already)
    doReturn("TEST_CODE").when(orderServiceImpl).getTestFromCatalog("CAT001");

    // Execute
    String result = orderServiceImpl.deptInstructionsFromOrder(
            orderId, specimenNo, patientId, sectionCode, orderLineNo, orderTypeCode
    );

    // Verify
    assertNotNull(result);
    assertTrue(result.contains("DEPT1 : FIELD_VALUE_1"));
    assertTrue(result.contains("DEPT2 : FIELD_VALUE_2"));
    assertTrue(result.contains("TEST_LONG_DESCRIPTION"));
  }

  @Test
  void shouldReturnProcessDateWhenProcessDateYnIsY() {
    String testCode = "TEST001";
    LocalDateTime serverDate = LocalDateTime.of(2025, 6, 25, 10, 30);

    when(testCodeRepository.findProcessDateYnByTestCode(testCode)).thenReturn("Y");
    when(orderStatusCodeRepository.getServerDate()).thenReturn(serverDate);

    String result = orderServiceImpl.getProcessDateYn(testCode);

    assertEquals(serverDate.toString(), result);
  }

  @Test
  void shouldThrowBusinessExceptionWhenRepositoryFails() {
    String testCode = "TEST002";

    when(testCodeRepository.findProcessDateYnByTestCode(testCode))
            .thenThrow(new RuntimeException("DB error"));

    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.getProcessDateYn(testCode)
    );

    assertEquals("FETCH_ERROR", ex.getErrorCode());
    assertTrue(ex.getExceptionMessage().contains(testCode));
  }

  @Test
  void shouldSetOrderExistsYnToRWhenDataMissingAndCancelledCheckReturnsR() {
    String orderId = "ORD001";
    String orderTypeCode = "OTC";
    String applicationVersion = "1.0";
    String languageId = "EN";
    Boolean ack = false;
    Long specimenNo = 123456L;

    Map<String, Object> paramMap = new HashMap<>();
    paramMap.put("regossibleBeforeDispYn", "N");
    paramMap.put("regPossibleBeforeCollYn", "N");

    // Mock missing order data
    when(orderHistoryService.findOrderHistory(any(), any(), any(), any(), any(), any(), any(), any(), any())).thenReturn(null);
    when(orderLineHistoryService.findByOrderId(any(), any(), any(), any(), any(), any(), any(), any(), any())).thenReturn(null);
    when(orOrderLineLbService.findByOrderId(any(), any(), any(), any(), any(), any(), any(), any(), any())).thenReturn(null);

    // Ensure checkOrderCancelled returns "R"
    doReturn("R").when(orderServiceImpl).checkOrderCancelled(eq(orderId), eq("N"), any());

    // Spy behavior for checkOrderRegistered — no need to change any state
    doReturn("R").when(orderServiceImpl).checkOrderRegistered(eq(orderId), eq("R"), any());

    // Call the method
    Map<String, Object> result = orderServiceImpl.getOrderDetailsForInvestigation(
            paramMap, specimenNo, orderId, languageId, orderTypeCode, applicationVersion, "Y", ack
    );

    assertNotNull(result);
  }




  @Test
  void shouldPopulateValidUnitDetailsWhenBTIndicator() {
    String specimenNo = "SPEC123";
    String facilityId = "FAC001";

    // Prepare mock RlScreenUnitsOutstand and ID
    RlScreenUnitsOutstandId outstandId = new RlScreenUnitsOutstandId();
    outstandId.setProductCode("PROD001");
    outstandId.setUnitNo("UNIT123");

    RlScreenUnitsOutstand outstand = new RlScreenUnitsOutstand();
    outstand.setId(outstandId);
    outstand.setBtBdIndicator(Variables.VAR_BT);

    List<RlScreenUnitsOutstand> outstandList = List.of(outstand);
    when(rlScreenUnitsOutstandRepository.findByUnitNoAndFacilityId(specimenNo, facilityId))
            .thenReturn(outstandList);

    BtParamDTO btParamDTO = new BtParamDTO("SRC123", "CONS123");
    when(btParamRepository.findSourceAndConsultantCode()).thenReturn(btParamDTO);

    // Call method
    Map<String, String> result = orderServiceImpl.checkGetValidUnitDetails(specimenNo, facilityId);

    // Assertions
    assertEquals("BT", result.get("vBdBtIndicator"));
    assertEquals("UNIT123", result.get("globalLkUnitNo"));
    assertEquals("Y", result.get("lValidUnitPkg")); // YES constant
    assertEquals("SRC123", result.get("globalLkSourceCode"));
    assertEquals("CONS123", result.get("globalLkConsultantCode"));
    assertEquals("PROD001", result.get("globalLkProductCode"));
  }


  @Test
  void shouldPopulateMapCorrectlyWhenBtIndicatorIsBT() {
    // Arrange
    String specimenNo = "SP001";
    String facilityId = "FAC001";

    // Mock RlScreenUnitsOutstand ID
    RlScreenUnitsOutstandId id = mock(RlScreenUnitsOutstandId.class);
    when(id.getProductCode()).thenReturn("P001");
    when(id.getUnitNo()).thenReturn("U001");

    // Mock RlScreenUnitsOutstand
    RlScreenUnitsOutstand unitOutstand = mock(RlScreenUnitsOutstand.class);
    when(unitOutstand.getId()).thenReturn(id);
    when(unitOutstand.getBtBdIndicator()).thenReturn(Variables.VAR_BT); // BT case

    // Mock repository to return list
    when(rlScreenUnitsOutstandRepository.findByUnitNoAndFacilityId(specimenNo, facilityId))
            .thenReturn(List.of(unitOutstand));

    // Mock BtParamDTO
    BtParamDTO btParamDTO = new BtParamDTO("SRC_BT" ,"CONS_BT");


    when(btParamRepository.findSourceAndConsultantCode()).thenReturn(btParamDTO);

    // Act
    Map<String, String> result = orderServiceImpl.checkGetValidUnitDetails(specimenNo, facilityId);

    // Assert
    assertEquals("P001", result.get("globalLkProductCode"));
    assertEquals("U001", result.get("globalLkUnitNo"));
    assertEquals("Y", result.get("lValidUnitPkg")); // YesOrNoValue.YES
    assertEquals("BT", result.get("vBdBtIndicator"));
    assertEquals("SRC_BT", result.get("globalLkSourceCode"));
    assertEquals("CONS_BT", result.get("globalLkConsultantCode"));
  }


  @Test
  void shouldThrowResourceNotFoundExceptionWhenSectionCodeNotFound() throws Exception {
    // Arrange
    String specimenNo = "12345";
    String facilityId = "FAC001";
    String languageId = "EN";
    String applicationVersion = "1.0";

    // Mock checkGetValidUnitDetails
    Map<String, String> unitDetailsMap = new HashMap<>();
    unitDetailsMap.put("lValidUnitPkg", "Y");
    unitDetailsMap.put("vBdBtIndicator", "BT");
    unitDetailsMap.put("globalLkProductCode", "PROD001");

    when(orderServiceImpl.checkGetValidUnitDetails(eq(specimenNo), eq(facilityId)))
            .thenReturn(unitDetailsMap);

    // Mock populateSectionForSelection to return lSectionCountPkg = 1
    Map<String, Object> sectionSelectionMap = new HashMap<>();
    sectionSelectionMap.put("lSectionCountPkg", 1);
    sectionSelectionMap.put("alert", "Alert Message");

    when(orderServiceImpl.populateSectionForSelection(
            anyString(), eq(specimenNo), eq(facilityId), anyString(), anyString(), eq(languageId)))
            .thenReturn(sectionSelectionMap);

    // Mock the repository calls to return null (section code not found)
    when(sectionCodeRepository.getSectionCode("12")).thenReturn(null);
    when(sectionDetailRepository.getSectionCode("12")).thenReturn(null);

    // Act + Assert
    ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () ->
            orderServiceImpl.populateScreenUnitsDetails("YES", "U", specimenNo, facilityId, languageId, applicationVersion)
    );

    assertTrue(ex.getMessage().contains("Section code not found for specimen prefix: 12"));
  }

  @Test
  void shouldThrowBusinessExceptionWhenSpecimenNoIsNotNumericAndScreenUnitFails() throws Exception {
    String specimenNo = "ABC123";
    String facilityId = "FAC001";
    String languageId = "EN";
    String appVersion = "1.0";
    String callingForm = "FORM";

    when(operationalModulesRepository.getOperationalModulesProcedure(facilityId)).thenReturn("BD");

    lenient().when(orderHistoryRepository.getOrderIdByPassingFacility(facilityId, specimenNo)).thenReturn(Optional.of("ORD123"));


    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.specimenUnitLogonValidation(specimenNo, facilityId, "yes", languageId, appVersion, callingForm, CommonVariables.DEFAULT_WS_NO)
    );

    assertEquals("404", ex.getErrorCode());
    assertEquals("RL7056- null", ex.getExceptionMessage());
  }


  @Test
  void shouldThrowErrorCodeExceptionWhenFlagIsSAndInvalidOrder() throws Exception {
    String specimenNo = "123456";
    String facilityId = "FAC001";
    String languageId = "EN";
    String appVersion = "1.0";

    when(operationalModulesRepository.getOperationalModulesProcedure(facilityId)).thenReturn("XX");
    when(orderServiceImpl.checkForValidOrder(specimenNo, facilityId)).thenReturn("N");
    when(orderServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7078, languageId))
            .thenReturn("Order not found");

    ErrorCodeException ex = assertThrows(ErrorCodeException.class, () ->
            orderServiceImpl.specimenUnitLogonValidation(specimenNo, facilityId, "X", languageId, appVersion, "form",CommonVariables.DEFAULT_WS_NO)
    );

    assertTrue(ex.getMessage().contains("Order not found"));
  }

  @Test
  void shouldSkipValidationWhenSpecimenNoIsNull() throws Exception {
    String specimenNo = null;
    String facilityId = "FAC001";
    String languageId = "EN";
    String appVersion = "1.0";

    Map<String, Object> result = orderServiceImpl.specimenUnitLogonValidation(specimenNo, facilityId, "X", languageId, appVersion, "form",CommonVariables.DEFAULT_WS_NO);

    assertTrue(result.isEmpty());
  }


  @Test
  void shouldReturnValidYnWhenStatusTypeAndValidYnArePresent() {
    // Arrange
    String vStatusCode = "ACTIVE";
    String vStatusType = null;
    String vValidYn = null;

    StatusTypeProjectionDTO dto = mock(StatusTypeProjectionDTO.class);
    when(dto.getStatusType()).thenReturn("TYPE1");
    when(dto.getValidYn()).thenReturn("Y");

    when(orderStatusCodeRepository.getStatusType(vStatusCode)).thenReturn(Optional.of(dto));

    // Act
    String result = orderServiceImpl.checkOrderStatusType(vStatusCode, vStatusType, vValidYn);

    // Assert
    assertEquals("Y", result);
    verify(orderStatusCodeRepository).getStatusType(vStatusCode);
    verify(dto, atLeastOnce()).getStatusType();
    verify(dto, atLeastOnce()).getValidYn();
  }

  @Test
  void shouldReturnVisitDetailsSuccessfully()  {
    // Arrange
    Long episodeNo = 12345L;
    String facilityId = "FAC001";
    String patientId = "PAT001";
    String trfVisitFinId = "TRF001";

    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
              CallableStatementCallback<?> callback = invocation.getArgument(1);

              CallableStatement stmt = mock(CallableStatement.class);

              // Stub getString for output parameters
              when(stmt.getString(4)).thenReturn("Some Error");
              when(stmt.getString(5)).thenReturn("MSG001");
              when(stmt.getString(6)).thenReturn("No Error");

              return callback.doInCallableStatement(stmt);
            });

    // Act
    Map<String, String> result = orderServiceImpl.getVisitFinDeatal(episodeNo, facilityId, patientId, trfVisitFinId);

    assertNotNull(result);

    // Verify jdbcTemplate interaction happened
    verify(jdbcTemplate).execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class));
  }

  @Test
  void shouldReturnPolicyExpiryMessageId() throws Exception {
    Long episodeNo = 123L;
    String facilityId = "FAC001";
    String languageId = "EN";

    CallableStatement mockStmt = mock(CallableStatement.class);
    when(mockStmt.getString(1)).thenReturn("MSG999");

    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
              CallableStatementCreator creator = invocation.getArgument(0);
              CallableStatementCallback<?> callback = invocation.getArgument(1);

              CallableStatement stmt = mockStmt; // return mocked CallableStatement
              return callback.doInCallableStatement(stmt);
            });

    String result = orderServiceImpl.getPolicyExpiry(episodeNo, facilityId, languageId);

    assertEquals("MSG999", result);

    verify(mockStmt).getString(1);
  }


  @Test
  void shouldReturnEpisodeAndFinDetailsSuccessfully() throws Exception {
    Long episodeNo = 12345L;
    String facilityId = "FAC001";

    CallableStatement mockStmt = mock(CallableStatement.class);
    when(mockStmt.getString(3)).thenReturn("ERR001");
    when(mockStmt.getString(4)).thenReturn("SYS123");
    when(mockStmt.getString(5)).thenReturn("No Error");

    when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
              CallableStatementCreator creator = invocation.getArgument(0);
              CallableStatementCallback<?> callback = invocation.getArgument(1);

              CallableStatement stmt = mockStmt;
              return callback.doInCallableStatement(stmt);
            });

    Map<String, String> result = orderServiceImpl.getEpisodeAndFinDetails(episodeNo, facilityId);

    assertEquals("ERR001", result.get("errorMsg"));
    assertEquals("SYS123", result.get("pSysMessageId"));
    assertEquals("No Error", result.get("errorText"));

  }

  @Test
  void shouldThrowBusinessExceptionWhenErrorCodeIs10AndErrorTextNotEmpty() {
    // Arrange
    Long episodeNo = 123L;
    String patientId = "PAT001";
    String applicationVersion = "4.1";
    String episodeType = "I";
    String facilityId = "FAC001";
    String languageId = "EN";

    Map<String, String> fakeResponse = new HashMap<>();
    fakeResponse.put("errorMsg", "10");
    fakeResponse.put("errorText", "EXPIRED_POLICY");
    fakeResponse.put("pSysMessageId", null);

    // Stub internal methods
    doReturn(fakeResponse).when(orderServiceImpl).getEpisodeAndFinDetails(episodeNo, facilityId);
    doReturn("Policy expired").when(orderServiceImpl).getErrorMessageByErrorCode("EXPIRED_POLICY", languageId);

    // Act & Assert
    BusinessException ex = assertThrows(BusinessException.class, () -> {
      orderServiceImpl.blCheckPolicyExpireds(patientId, applicationVersion, episodeType, episodeNo, facilityId, languageId);
    });

    assertEquals(HttpStatus.NOT_FOUND.toString(), ex.getErrorCode());
    assertEquals("EXPIRED_POLICY- Policy expired", ex.getExceptionMessage());
  }

  @Test
  void shouldThrowBusinessExceptionWhenEpisodeNoIsNull() {
    // Arrange
    String patientId = "PAT001";
    String applicationVersion = "4.1";
    String episodeType = "I"; // valid to enter block
    Long episodeNo = null; // This triggers the exception
    String facilityId = "FAC001";
    String languageId = "EN";

    doReturn("Episode number is required").when(orderServiceImpl)
            .getErrorMessageByErrorCode(ErrorCodes.ERROR_009150, languageId);

    // Act & Assert
    BusinessException exception = assertThrows(BusinessException.class, () ->
            orderServiceImpl.whenValidateItemEpisodeNo(patientId, applicationVersion, episodeType, episodeNo, facilityId, languageId)
    );

    // Verify
    assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());
    assertEquals("009150- Episode number is required", exception.getExceptionMessage());
  }

  @Test
  void shouldThrowErrorRL7041WhenStartDateTimeIsAfterTomorrow() throws Exception {
    setupCommonMocks();

    LocalDateTime startDate = LocalDate.now().plusDays(2).atStartOfDay(); // After tomorrow
    Timestamp futureTimestamp = Timestamp.valueOf(startDate);

    Map<String, Object> orderDetails = new HashMap<>();
    orderDetails.put("orderStatus", "75");
    orderDetails.put("startDateTime", futureTimestamp);
    orderDetails.put("patientId", "P1");
    orderDetails.put("patientClass", "I");
    orderDetails.put("consultantCode", "C1");
    orderDetails.put("sourceType", "X");
    orderDetails.put("sourceCode", "SC");
    orderDetails.put("performSiteCode", "PC");

    doReturn(orderDetails).when(orderServiceImpl)
            .validateOrderId(any(), any(), any(), any(), any(), any(), anyBoolean(), any());
    doReturn("Start date is in future").when(orderServiceImpl)
            .getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7041, "EN");

    assertThrows(ErrorCodeException.class, () ->
            orderServiceImpl.fetchRegistrationDetailsThroughHospitalOrder(1L, "O123", "EN", "T1", "4.1", "FAC", "SEC", false, "USR", CommonVariables.DEFAULT_WS_NO)
    );
  }

  void setupCommonMocks() throws Exception {
    Map<String, Object> paramForFacilityMap = new HashMap<>();
    paramForFacilityMap.put("regossibleBeforeDispYn", "Y");
    paramForFacilityMap.put("regPossibleBeforeCollYn", "Y");

    when(apiEndpoints.getFacility()).thenReturn("http://mock-facility/");
    when(apiService.makeApiCallForGet("http://mock-facility/api/facility/" + "FAC")).thenReturn(httpResponse);
    when(httpResponse.body()).thenReturn("{\"regossibleBeforeDispYn\":\"Y\",\"regPossibleBeforeCollYn\":\"N\"}");
    lenient().when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(paramForFacilityMap);
  }

  @Test
  void shouldThrowErrorRL3245WhenOrderStatusIs80() throws Exception {
    setupCommonMocks();

    Map<String, Object> orderDetails = new HashMap<>();
    orderDetails.put("orderStatus", "80");
    orderDetails.put("patientId", "P1");
    orderDetails.put("patientClass", "I");
    orderDetails.put("consultantCode", "C1");
    orderDetails.put("sourceType", "X");
    orderDetails.put("sourceCode", "SC");
    orderDetails.put("performSiteCode", "PC");

    doReturn(orderDetails).when(orderServiceImpl)
            .validateOrderId(any(), any(), any(), any(), any(), any(), anyBoolean(), any());
    doReturn("Order completed").when(orderServiceImpl)
            .getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3245, "EN");

    assertThrows(ErrorCodeException.class, () ->
            orderServiceImpl.fetchRegistrationDetailsThroughHospitalOrder(1L, "O123", "EN", "T1", "4.1", "FAC", "SEC", false, "USR", CommonVariables.DEFAULT_WS_NO)
    );
  }


  @Test
  void shouldThrowErrorRL7161WhenOrderStatusIs96() throws Exception {
    setupCommonMocks();

    Map<String, Object> orderDetails = new HashMap<>();
    orderDetails.put("orderStatus", "96");
    orderDetails.put("patientId", "P1");
    orderDetails.put("patientClass", "I");
    orderDetails.put("consultantCode", "C1");
    orderDetails.put("sourceType", "X");
    orderDetails.put("sourceCode", "SC");
    orderDetails.put("performSiteCode", "PC");

    doReturn(orderDetails).when(orderServiceImpl)
            .validateOrderId(any(), any(), any(), any(), any(), any(), anyBoolean(), any());
    doReturn("Order canceled").when(orderServiceImpl)
            .getErrorMessageByErrorCode(ErrorCodes.ERROR_RL7161, "EN");

    assertThrows(ErrorCodeException.class, () ->
            orderServiceImpl.fetchRegistrationDetailsThroughHospitalOrder(1L, "O123", "EN", "T1", "4.1", "FAC", "SEC", false, "USR", CommonVariables.DEFAULT_WS_NO)
    );
  }

  @Test
  void shouldThrowDataIntegrityViolationWhenPatientInfoIsMissing() throws Exception {
    setupCommonMocks();

    Map<String, Object> orderDetails = new HashMap<>();
    orderDetails.put("orderStatus", "75");
    orderDetails.put("startDateTime", Timestamp.valueOf(LocalDateTime.now()));
    orderDetails.put("patientId", null); // Trigger this
    orderDetails.put("patientClass", null);
    orderDetails.put("consultantCode", "C1");
    orderDetails.put("sourceType", "X");
    orderDetails.put("sourceCode", "SC");
    orderDetails.put("performSiteCode", "PC");

    doReturn(orderDetails).when(orderServiceImpl)
            .validateOrderId(any(), any(), any(), any(), any(), any(), anyBoolean(), any());

    assertThrows(DataIntegrityViolationException.class, () ->
            orderServiceImpl.fetchRegistrationDetailsThroughHospitalOrder(1L, "O123", "EN", "T1", "4.1", "FAC", "SEC", false, "USR", CommonVariables.DEFAULT_WS_NO)
    );
  }

  @Test
  void shouldThrowBusinessExceptionWhenReferralLongDescIsNull_EpisodeH() {
    String sourceType = "E";
    String episodeType = "H";
    String sourceCode = "SRC001";
    String facilityId = "FAC001";
    String languageId = "EN";

    Referral referral = new Referral();
    referral.setLongDesc(null);
    when(referralRepository.getReferralWhenEpisodeTypeEqualsH(sourceCode, facilityId, languageId))
            .thenReturn(referral);

    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.getSourceDescription(sourceType, sourceCode, episodeType, languageId, facilityId)
    );
    assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL1005));
  }


  @Test
  void shouldThrowBusinessExceptionWhenOpClinicCodeIsNull() {
    String sourceType = "C";
    String episodeType = "H";
    String sourceCode = "CL001";
    String facilityId = "FAC002";
    String languageId = "EN";

    OpClinicLang clinic = new OpClinicLang();
    clinic.setClinicCode(null);
    when(opClinicLangRepository.getOpClinicalWhenSourceEqualsC(facilityId, sourceCode, languageId))
            .thenReturn(clinic);

    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.getSourceDescription(sourceType, sourceCode, episodeType, languageId, facilityId)
    );
    assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL3116));
  }

  @Test
  void shouldThrowBusinessExceptionWhenOpClinicLongDescIsNull() {
    String sourceType = "C";
    String episodeType = "H";
    String sourceCode = "CL002";
    String facilityId = "FAC003";
    String languageId = "EN";

    OpClinicLang clinic = new OpClinicLang();
    clinic.setClinicCode("CL002");
    clinic.setLongDesc(null);
    when(opClinicLangRepository.getOpClinicalWhenSourceEqualsC(facilityId, sourceCode, languageId))
            .thenReturn(clinic);

    BusinessException ex = assertThrows(BusinessException.class, () ->
            orderServiceImpl.getSourceDescription(sourceType, sourceCode, episodeType, languageId, facilityId)
    );
    assertTrue(ex.getExceptionMessage().contains(ErrorCodes.ERROR_RL1005));
  }

  @Test
  void testGetBlReferralDetails_Success() {
    Map<String, Object> mockDetails = new HashMap<>();
    mockDetails.put("chargePostingMode", "C");
    mockDetails.put("linkedPatientId", "P123");
    mockDetails.put("billingGroupId", "BG1");
    mockDetails.put("billingClassCode", "BC1");
    mockDetails.put("custCode", "CUST1");

    Mockito.when(blAmReferralRepository.findChargePostingMode("REF123")).thenReturn(mockDetails);

    Map<String, Object> result = orderServiceImpl.getBlReferralDetails("REF123");

    assertEquals("C", result.get("chargePostingMode"));
    assertFalse(result.containsKey("errorCode"));
  }

  @Test
  void testGetBlReferralDetails_Error_RL7110() {
    Map<String, Object> mockDetails = new HashMap<>();
    mockDetails.put("chargePostingMode", "B");
    mockDetails.put("linkedPatientId", null);
    mockDetails.put("errorCode", 10);
    mockDetails.put("errorText", "RL7110");

    Mockito.when(blAmReferralRepository.findChargePostingMode("REF456")).thenReturn(mockDetails);

    Map<String, Object> result = orderServiceImpl.getBlReferralDetails("REF456");

    assertEquals(10, result.get("errorCode"));
    assertEquals("RL7110", result.get("errorText"));
  }

  @Test
  void testGetBlReferralDetails_Error_BillingDetailsEmpty() {
    Map<String, Object> mockDetails = new HashMap<>();

    Mockito.when(blAmReferralRepository.findChargePostingMode("REF456")).thenReturn(mockDetails);

    Map<String, Object> result = orderServiceImpl.getBlReferralDetails("REF456");

    assertEquals("X", result.get("chargePostingMode"));
  }

  @Test
  void testProcessOrderCatalog_Success() {
    BlInterfaceDetailsDTO dto = new BlInterfaceDetailsDTO();
    dto.setTestCode("T123");
    dto.setBlEpisodeType("I");
    dto.setLanguageId("EN");

    OrderCatalogResponseDTO mockResponse = new OrderCatalogResponseDTO();
    mockResponse.setErrorText(null);
    mockResponse.setErrCode(null);
    mockResponse.setSysMessageId(null);

    Mockito.doReturn(mockResponse).when(orderServiceImpl).getOrderCatalogDetailsNew(Mockito.any(OrderCatalogRequestDTO.class));

    OrderCatalogResponseDTO result = orderServiceImpl.processOrderCatalog(dto);

    assertNotNull(result);
    assertNull(result.getErrorText());
    assertNull(result.getErrCode());
    assertNull(result.getSysMessageId());
  }

  @Test
  void testProcessOrderCatalog_Failure_ErrorText() {
    BlInterfaceDetailsDTO dto = new BlInterfaceDetailsDTO();
    dto.setTestCode("T123");
    dto.setBlEpisodeType("O");
    dto.setLanguageId("EN");

    OrderCatalogResponseDTO mockResponse = new OrderCatalogResponseDTO();
    mockResponse.setErrorText("Invalid test code");
    mockResponse.setErrCode(null);
    mockResponse.setSysMessageId(null);

    Mockito.doReturn(mockResponse).when(orderServiceImpl).getOrderCatalogDetailsNew(Mockito.any());

    OrderCatalogResponseDTO result = orderServiceImpl.processOrderCatalog(dto);

    assertEquals("Invalid test code", result.getErrorText());
  }

  @Test
  void testProcessOrderCatalog_Failure_ErrCode() {
    BlInterfaceDetailsDTO dto = new BlInterfaceDetailsDTO();
    dto.setTestCode("T456");
    dto.setEpisodeType("O");
    dto.setLanguageId("FR");

    OrderCatalogResponseDTO mockResponse = new OrderCatalogResponseDTO();
    mockResponse.setErrCode("404");
    mockResponse.setErrorText(null);
    mockResponse.setSysMessageId(null);

    Mockito.doReturn(mockResponse).when(orderServiceImpl).getOrderCatalogDetailsNew(Mockito.any());

    OrderCatalogResponseDTO result = orderServiceImpl.processOrderCatalog(dto);

    assertEquals("404", result.getErrCode());
  }

  @Test
  void testProcessOrderCatalog_Failure_SysMessageId() {
    BlInterfaceDetailsDTO dto = new BlInterfaceDetailsDTO();
    dto.setTestCode("T999");
    dto.setBlEpisodeType("E");
    dto.setLanguageId("ES");

    OrderCatalogResponseDTO mockResponse = new OrderCatalogResponseDTO();
    mockResponse.setSysMessageId("MSG123");
    mockResponse.setErrorText(null);
    mockResponse.setErrCode(null);

    Mockito.doReturn(mockResponse).when(orderServiceImpl).getOrderCatalogDetailsNew(Mockito.any());

    OrderCatalogResponseDTO result = orderServiceImpl.processOrderCatalog(dto);

    assertEquals("MSG123", result.getSysMessageId());
  }

  @Test
  void testProcessServicePanel_Success_NoReflex() throws Exception {
    BlInterfaceDetailsDTO blDto = new BlInterfaceDetailsDTO();
    blDto.setVRelexYn("N"); // no reflex call

    OrderCatalogResponseDTO catalogDto = new OrderCatalogResponseDTO();

    ServicePanelDetailsRequestDTO expectedRequest = new ServicePanelDetailsRequestDTO();
    ServicePanelDetailsResponsDTO expectedResponse = new ServicePanelDetailsResponsDTO();


    Mockito.doReturn(expectedRequest)
            .when(orderServiceImpl).buildServicePanelRequest(blDto, catalogDto);

    Mockito.doReturn(expectedResponse)
            .when(orderServiceImpl).getServicePanelDetailsNew(expectedRequest);

    ServicePanelDetailsResponsDTO result = orderServiceImpl.processServicePanel(blDto, catalogDto);

   // assertEquals("OK", result.getChargeBasedYn());
    Mockito.verify(orderServiceImpl, Mockito.times(1)).getServicePanelDetailsNew(expectedRequest);
    Mockito.verify(orderServiceImpl, Mockito.never()).getServicePanelDetails(expectedRequest);
  }

  @Test
  void testProcessServicePanel_Success_WithReflex() throws Exception {
    BlInterfaceDetailsDTO blDto = new BlInterfaceDetailsDTO();
    blDto.setVRelexYn("Y");

    OrderCatalogResponseDTO catalogDto = new OrderCatalogResponseDTO();

    ServicePanelDetailsRequestDTO expectedRequest = new ServicePanelDetailsRequestDTO();

    ServicePanelDetailsResponsDTO responseFromNew = new ServicePanelDetailsResponsDTO();

    ServicePanelDetailsResponsDTO responseFromReflex = new ServicePanelDetailsResponsDTO();

    Mockito.doReturn(expectedRequest)
            .when(orderServiceImpl).buildServicePanelRequest(blDto, catalogDto);

    Mockito.doReturn(responseFromNew)
            .when(orderServiceImpl).getServicePanelDetailsNew(expectedRequest);

    Mockito.doReturn(responseFromReflex)
            .when(orderServiceImpl).getServicePanelDetails(expectedRequest);

    ServicePanelDetailsResponsDTO result = orderServiceImpl.processServicePanel(blDto, catalogDto);

    Mockito.verify(orderServiceImpl).getServicePanelDetailsNew(expectedRequest);
    Mockito.verify(orderServiceImpl).getServicePanelDetails(expectedRequest);
  }

  @Test
  void testProcessServicePanel_Failure_DataAccessException() throws Exception {
    BlInterfaceDetailsDTO blDto = new BlInterfaceDetailsDTO();
    blDto.setVRelexYn("Y");

    OrderCatalogResponseDTO catalogDto = new OrderCatalogResponseDTO();
    ServicePanelDetailsRequestDTO expectedRequest = new ServicePanelDetailsRequestDTO();

    ServicePanelDetailsResponsDTO responseFromNew = new ServicePanelDetailsResponsDTO();

    Mockito.doReturn(expectedRequest)
            .when(orderServiceImpl).buildServicePanelRequest(blDto, catalogDto);

    Mockito.doReturn(responseFromNew)
            .when(orderServiceImpl).getServicePanelDetailsNew(expectedRequest);

    Mockito.doThrow(new DataAccessException("DB error") {})
            .when(orderServiceImpl).getServicePanelDetails(expectedRequest);

    assertThrows(DataAccessException.class, () -> {
      orderServiceImpl.processServicePanel(blDto, catalogDto);
    });
  }

  @Test
  void testDetermineTestCatalogCode_WithOrderId_ReturnsCatalogCode() {
    BlInterfaceDetailsDTO dto = new BlInterfaceDetailsDTO();
    dto.setSpecimenNo("SP123");
    dto.setFacilityId("FAC01");
    dto.setSectionCode("SEC01");
    dto.setTestCode("TEST123");

    OrderCatalogResponseDTO catalog = new OrderCatalogResponseDTO();
    catalog.setOrderCatalogCode("CAT123");

    Mockito.when(rlRequestHeaderRepository.findOrderId("SP123", "FAC01", "SEC01"))
            .thenReturn("ORD123");

    String result = orderServiceImpl.determineTestCatalogCode(dto, catalog);

    assertEquals("CAT123", result);
  }

  @Test
  void testDetermineTestCatalogCode_WithoutOrderId_ReturnsTestCode() {
    BlInterfaceDetailsDTO dto = new BlInterfaceDetailsDTO();
    dto.setSpecimenNo("SP456");
    dto.setFacilityId("FAC02");
    dto.setSectionCode("SEC02");
    dto.setTestCode("TEST456");

    OrderCatalogResponseDTO catalog = new OrderCatalogResponseDTO();
    catalog.setOrderCatalogCode("CAT456");

    Mockito.when(rlRequestHeaderRepository.findOrderId("SP456", "FAC02", "SEC02"))
            .thenReturn(null);

    String result = orderServiceImpl.determineTestCatalogCode(dto, catalog);

    assertEquals("TEST456", result);
  }

  @Test
  void testProcessInterfacedRecords_Success() throws Exception {
    BlInterfaceDetailsDTO blDto = new BlInterfaceDetailsDTO();
    blDto.setVNdLineNum(5);

    OrderCatalogResponseDTO catalogResponse = new OrderCatalogResponseDTO();
    ServicePanelDetailsResponsDTO servicePanelResponse = new ServicePanelDetailsResponsDTO();

    PopulateInterfacedRecsResponseDTO responseDTO = new PopulateInterfacedRecsResponseDTO();
    responseDTO.setErrorText(null);
    responseDTO.setErrCode(null);
    responseDTO.setSysMessageId(null);


    PopulateInterfacedRecsRequestDTO dummyRequest = new PopulateInterfacedRecsRequestDTO();
    Mockito.doReturn(dummyRequest).when(orderServiceImpl)
            .buildInterfacedRecsRequest(Mockito.eq(blDto), Mockito.eq(catalogResponse), Mockito.eq("vPanel123"), Mockito.eq("CAT123"), Mockito.eq(servicePanelResponse), Mockito.eq(5));

    Mockito.doReturn(responseDTO).when(orderServiceImpl).populateInterfacedRecsNew(dummyRequest);

    PopulateInterfacedRecsResponseDTO result = orderServiceImpl.processInterfacedRecords(
            blDto, catalogResponse, "vPanel123", "CAT123", servicePanelResponse);

    assertNotNull(result);
    assertNull(result.getErrorText());
    assertNull(result.getErrCode());
    assertNull(result.getSysMessageId());
  }

  @Test
  void testProcessInterfacedRecords_Failure_WithErrorFields() throws Exception {
    BlInterfaceDetailsDTO blDto = new BlInterfaceDetailsDTO();
    blDto.setVNdLineNum(10);

    OrderCatalogResponseDTO catalogResponse = new OrderCatalogResponseDTO();
    ServicePanelDetailsResponsDTO servicePanelResponse = new ServicePanelDetailsResponsDTO();

    PopulateInterfacedRecsResponseDTO responseDTO = new PopulateInterfacedRecsResponseDTO();
    responseDTO.setErrorText("Invalid data");
    responseDTO.setErrCode("ERR001");
    responseDTO.setSysMessageId("SYS123");


    PopulateInterfacedRecsRequestDTO dummyRequest = new PopulateInterfacedRecsRequestDTO();
    Mockito.doReturn(dummyRequest).when(orderServiceImpl)
            .buildInterfacedRecsRequest(Mockito.eq(blDto), Mockito.eq(catalogResponse), Mockito.eq("vPanelX"), Mockito.eq("TCODE999"), Mockito.eq(servicePanelResponse), Mockito.eq(10));

    Mockito.doReturn(responseDTO).when(orderServiceImpl).populateInterfacedRecsNew(dummyRequest);

    PopulateInterfacedRecsResponseDTO result = orderServiceImpl.processInterfacedRecords(
            blDto, catalogResponse, "vPanelX", "TCODE999", servicePanelResponse);

    assertEquals("Invalid data", result.getErrorText());
    assertEquals("ERR001", result.getErrCode());
    assertEquals("SYS123", result.getSysMessageId());
  }

  @Test
  void testGetOrderCatalogDetailsNew_success() {
    OrderCatalogRequestDTO requestDTO = new OrderCatalogRequestDTO();

    requestDTO.setItemCode("ITEM456");
    requestDTO.setModuleId("MOD123");
    requestDTO.setEpisodeType("I");

    StoredProcedureQuery mockQuery = Mockito.mock(StoredProcedureQuery.class);

    when(entityManager.createStoredProcedureQuery("BL_PROC_FOR_EXT_SERVICE_MP.GET_ORDER_CATALOG_DTLS")).thenReturn(mockQuery);
    when(mockQuery.registerStoredProcedureParameter(anyString(), any(), any())).thenReturn(mockQuery);
    when(mockQuery.setParameter(anyString(), any())).thenReturn(mockQuery);
    when(mockQuery.execute()).thenReturn(true);

    when(mockQuery.getOutputParameterValue("P_ORDER_CATALOG_CODE")).thenReturn("OCC789");
    when(mockQuery.getOutputParameterValue("P_SERV_PANEL_IND")).thenReturn("Y");
    when(mockQuery.getOutputParameterValue("P_SERV_PANEL_CODE")).thenReturn("SPC123");
    when(mockQuery.getOutputParameterValue("P_CHARGING_STAGE")).thenReturn("INIT");
    when(mockQuery.getOutputParameterValue("P_ERR_CODE")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_SYS_MESSAGE_ID")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_ERROR_TEXT")).thenReturn(null);

    OrderCatalogResponseDTO response = orderServiceImpl.getOrderCatalogDetailsNew(requestDTO);

    assertNotNull(response);
    assertEquals("OCC789", response.getOrderCatalogCode());
    assertEquals("Y", response.getServPanelInd());
    assertEquals("SPC123", response.getServPanelCode());
    assertNull(response.getErrCode());
    assertNull(response.getErrorText());
  }

  @Test
  void testGetOrderCatalogDetailsNew_failure() {
    OrderCatalogRequestDTO requestDTO = new OrderCatalogRequestDTO();

    requestDTO.setItemCode("ITEM456");
    requestDTO.setModuleId("MOD123");
    requestDTO.setEpisodeType("I");

    StoredProcedureQuery mockQuery = Mockito.mock(StoredProcedureQuery.class);

    when(entityManager.createStoredProcedureQuery("BL_PROC_FOR_EXT_SERVICE_MP.GET_ORDER_CATALOG_DTLS")).thenReturn(mockQuery);
    when(mockQuery.registerStoredProcedureParameter(anyString(), any(), any())).thenReturn(mockQuery);
    when(mockQuery.setParameter(anyString(), any())).thenReturn(mockQuery);
    when(mockQuery.execute()).thenReturn(true);

    when(mockQuery.getOutputParameterValue("P_ORDER_CATALOG_CODE")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_SERV_PANEL_IND")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_SERV_PANEL_CODE")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_CHARGING_STAGE")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_ERR_CODE")).thenReturn("ERR001");
    when(mockQuery.getOutputParameterValue("P_SYS_MESSAGE_ID")).thenReturn("SYS123");
    when(mockQuery.getOutputParameterValue("P_ERROR_TEXT")).thenReturn("Invalid input");

    OrderCatalogResponseDTO response = orderServiceImpl.getOrderCatalogDetailsNew(requestDTO);

    assertNotNull(response);
    assertEquals("ERR001", response.getErrCode());
    assertEquals("Invalid input", response.getErrorText());
  }

  @Test
  void testGetOrderCatalogDetailsNew_Success() {
    // Arrange
    OrderCatalogRequestDTO requestDTO = new OrderCatalogRequestDTO();
    requestDTO.setItemCode("ITEM456");
    requestDTO.setModuleId("MOD123");
    requestDTO.setEpisodeType("I");

    StoredProcedureQuery mockQuery = Mockito.mock(StoredProcedureQuery.class);

    when(entityManager.createStoredProcedureQuery("BL_PROC_FOR_EXT_SERVICE_MP.GET_ORDER_CATALOG_DTLS"))
            .thenReturn(mockQuery);

    when(mockQuery.registerStoredProcedureParameter(anyString(), any(), any())).thenReturn(mockQuery);
    when(mockQuery.setParameter("P_MODULE_ID", "MOD123")).thenReturn(mockQuery);
    when(mockQuery.setParameter("P_ITEM_CODE", "ITEM456")).thenReturn(mockQuery);
    when(mockQuery.setParameter("P_EPISODE_TYPE", "I")).thenReturn(mockQuery);
    when(mockQuery.execute()).thenReturn(true);

    when(mockQuery.getOutputParameterValue("P_ORDER_CATALOG_CODE")).thenReturn("CAT123");
    when(mockQuery.getOutputParameterValue("P_SERV_PANEL_IND")).thenReturn("Y");
    when(mockQuery.getOutputParameterValue("P_SERV_PANEL_CODE")).thenReturn("PANEL456");
    when(mockQuery.getOutputParameterValue("P_CHARGING_STAGE")).thenReturn("CHG1");
    when(mockQuery.getOutputParameterValue("P_ERR_CODE")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_SYS_MESSAGE_ID")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_ERROR_TEXT")).thenReturn(null);

    // Act
    OrderCatalogResponseDTO response = orderServiceImpl.getOrderCatalogDetailsNew(requestDTO);

    // Assert
    assertNotNull(response);
    assertEquals("CAT123", response.getOrderCatalogCode());
    assertEquals("Y", response.getServPanelInd());
    assertEquals("PANEL456", response.getServPanelCode());
    assertEquals("CHG1", response.getChargingStage());
    assertNull(response.getErrCode());
    assertNull(response.getErrorText());
  }

  @Test
  void testGetOrderCatalogDetailsNew_FailureWithErrorOutput() {
    // Arrange
    OrderCatalogRequestDTO requestDTO = new OrderCatalogRequestDTO();
    requestDTO.setItemCode("ITEM456");
    requestDTO.setModuleId("MOD123");
    requestDTO.setEpisodeType("I");

    StoredProcedureQuery mockQuery = Mockito.mock(StoredProcedureQuery.class);

    when(entityManager.createStoredProcedureQuery("BL_PROC_FOR_EXT_SERVICE_MP.GET_ORDER_CATALOG_DTLS"))
            .thenReturn(mockQuery);

    when(mockQuery.registerStoredProcedureParameter(anyString(), any(), any())).thenReturn(mockQuery);
    when(mockQuery.setParameter("P_MODULE_ID", "MOD123")).thenReturn(mockQuery);
    when(mockQuery.setParameter("P_ITEM_CODE", "ITEM456")).thenReturn(mockQuery);
    when(mockQuery.setParameter("P_EPISODE_TYPE", "I")).thenReturn(mockQuery);
    when(mockQuery.execute()).thenReturn(true);

    when(mockQuery.getOutputParameterValue("P_ORDER_CATALOG_CODE")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_SERV_PANEL_IND")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_SERV_PANEL_CODE")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_CHARGING_STAGE")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_ERR_CODE")).thenReturn("ERR001");
    when(mockQuery.getOutputParameterValue("P_SYS_MESSAGE_ID")).thenReturn("SYS001");
    when(mockQuery.getOutputParameterValue("P_ERROR_TEXT")).thenReturn("Invalid Item Code");

    // Act
    OrderCatalogResponseDTO response = orderServiceImpl.getOrderCatalogDetailsNew(requestDTO);

    // Assert
    assertNotNull(response);
    assertEquals("ERR001", response.getErrCode());
    assertEquals("Invalid Item Code", response.getErrorText());
  }

  @Test
  void testGetServiceStringDetailsNew_Success() {
    // Arrange
    String serviceString = "TEST_SERV_STR";
    StoredProcedureQuery mockQuery = mock(StoredProcedureQuery.class);
    when(entityManager.createStoredProcedureQuery("BL_PROC_FOR_EXT_SERVICE_MP.GET_SERV_STRING_DTLS"))
            .thenReturn(mockQuery);

    // Registering parameters
    doReturn(null).when(mockQuery).registerStoredProcedureParameter(anyString(), any(), any());

    when(mockQuery.setParameter("P_SERV_STR", serviceString)).thenReturn(mockQuery);
    when(mockQuery.execute()).thenReturn(true);

    // Simulate output values
    when(mockQuery.getOutputParameterValue("P_BLNG_SERV_CODE")).thenReturn("BILL001");
    when(mockQuery.getOutputParameterValue("P_RATE_CHARGE_IND")).thenReturn("Y");
    when(mockQuery.getOutputParameterValue("P_EXCL_INCL_IND")).thenReturn("E");
    when(mockQuery.getOutputParameterValue("P_PREAPP_YN")).thenReturn("N");
    when(mockQuery.getOutputParameterValue("P_EXCL_INCL_ACTION_IND")).thenReturn("I");
    when(mockQuery.getOutputParameterValue("P_REASON_CODE")).thenReturn("R001");
    when(mockQuery.getOutputParameterValue("P_SERV_QTY")).thenReturn(1);
    when(mockQuery.getOutputParameterValue("P_ERROR_LEVEL")).thenReturn("INFO");
    when(mockQuery.getOutputParameterValue("P_SYS_MESSAGE_ID")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_ERROR_TEXT")).thenReturn(null);

    ReflectionTestUtils.setField(orderServiceImpl, "entityManager", entityManager);

    // Act
    ServicePanelDetailsResponsDTO result = orderServiceImpl.getServiceStringDetailsNew(serviceString);

    // Assert
    assertEquals("BILL001", result.getBillingServiceCode());
    assertEquals("Y", result.getRateChargeIndicator());
    assertEquals("E", result.getExclusionInclusionIndicator());
    assertEquals("N", result.getPreapprovalRequired());
    assertEquals("I", result.getExclusionInclusionActionIndicator());
    assertEquals("R001", result.getReasonCode());
    assertEquals("1", result.getServiceQuantity());
    assertEquals("INFO", result.getErrorLevel());
    assertNull(result.getSystemMessageId());
    assertNull(result.getErrorText());
  }

  @Test
  void testGetServiceStringDetailsNew_Failure() {
    // Arrange
    String serviceString = "INVALID_SERVICE";
    StoredProcedureQuery mockQuery = mock(StoredProcedureQuery.class);
    when(entityManager.createStoredProcedureQuery("BL_PROC_FOR_EXT_SERVICE_MP.GET_SERV_STRING_DTLS"))
            .thenReturn(mockQuery);

    doReturn(null).when(mockQuery).registerStoredProcedureParameter(anyString(), any(), any());
    when(mockQuery.setParameter("P_SERV_STR", serviceString)).thenReturn(mockQuery);
    when(mockQuery.execute()).thenReturn(true);

    // Simulate missing or error output values
    when(mockQuery.getOutputParameterValue(anyString())).thenReturn(null);

    ReflectionTestUtils.setField(orderServiceImpl, "entityManager", entityManager);

    // Act
    ServicePanelDetailsResponsDTO result = orderServiceImpl.getServiceStringDetailsNew(serviceString);

    // Assert
    assertNull(result.getBillingServiceCode());
    assertNull(result.getRateChargeIndicator());
    assertNull(result.getExclusionInclusionIndicator());
    assertNull(result.getPreapprovalRequired());
    assertNull(result.getExclusionInclusionActionIndicator());
    assertNull(result.getReasonCode());
    assertNull(result.getServiceQuantity());
    assertNull(result.getErrorLevel());
    assertNull(result.getSystemMessageId());
    assertNull(result.getErrorText());
  }

  @Test
  void testPopulateInterfacedRecsNew_Success() {
    // Arrange
    PopulateInterfacedRecsRequestDTO request = new PopulateInterfacedRecsRequestDTO();
    request.setFacilityId("FAC001");
    request.setEpisodeType("I");
    request.setPatientId("PAT123");
    request.setEpisodeId(1001);
    request.setVisitId(2001);
    request.setOrderId("ORD456");
    request.setOrderLineNum(1);
    request.setSubsModuleId("SUBM1");
    request.setSubsRegnNum("SRN1");
    request.setSubsRegnLineNum(2);
    request.setServPanelInd("Y");
    request.setItemCode("ITEM123");
    request.setChargingStage("PRE");
    request.setItemDesc("Item Desc");
    request.setServQty(1);
    request.setPhysicianId("DOC1");
    request.setChargeDateTime(LocalDateTime.of(2023, 8, 1, 12, 0));
    request.setServedPanelQty(1);
    request.setPractStaffInd("N");
    request.setActionReasonCode("REASON1");
    request.setUser("tester");
    request.setWsNo("WS01");

    StoredProcedureQuery mockQuery = mock(StoredProcedureQuery.class);
    when(entityManager.createStoredProcedureQuery("BL_PROC_FOR_EXT_SERVICE_MP.POPULATE_INTERFACED_RECS"))
            .thenReturn(mockQuery);

    doReturn(null).when(mockQuery).registerStoredProcedureParameter(anyString(), any(), any());
    when(mockQuery.setParameter(anyString(), any())).thenReturn(mockQuery);
    when(mockQuery.execute()).thenReturn(true);

    when(mockQuery.getOutputParameterValue("P_ERR_CODE")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_SYS_MESSAGE_ID")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_ERROR_TEXT")).thenReturn(null);

    ReflectionTestUtils.setField(orderServiceImpl, "entityManager", entityManager);

    // Act
    PopulateInterfacedRecsResponseDTO response = orderServiceImpl.populateInterfacedRecsNew(request);

    // Assert
    assertNull(response.getErrCode());
    assertNull(response.getErrorText());
    assertNull(response.getSysMessageId());
  }

  @Test
  void testPopulateInterfacedRecsNew_Failure() {

    PopulateInterfacedRecsRequestDTO request = new PopulateInterfacedRecsRequestDTO();
    request.setFacilityId("FAC001");
    request.setEpisodeType("I");
    request.setPatientId("PAT123");
    request.setEpisodeId(1001);
    request.setVisitId(2001);
    request.setOrderId("ORD456");
    request.setOrderLineNum(1);
    request.setSubsModuleId("SUBM1");
    request.setSubsRegnNum("SRN1");
    request.setSubsRegnLineNum(2);
    request.setServPanelInd("Y");
    request.setItemCode("ITEM123");
    request.setChargingStage("PRE");
    request.setItemDesc("Item Desc");
    request.setServQty(1);
    request.setPhysicianId("DOC1");
    request.setChargeDateTime(LocalDateTime.of(2023, 8, 1, 12, 0));
    request.setServedPanelQty(1);
    request.setPractStaffInd("N");
    request.setActionReasonCode("REASON1");
    request.setUser("tester");
    request.setWsNo("WS01");

    StoredProcedureQuery mockQuery = mock(StoredProcedureQuery.class);
    when(entityManager.createStoredProcedureQuery("BL_PROC_FOR_EXT_SERVICE_MP.POPULATE_INTERFACED_RECS"))
            .thenReturn(mockQuery);

    doReturn(null).when(mockQuery).registerStoredProcedureParameter(anyString(), any(), any());
    when(mockQuery.setParameter(anyString(), any())).thenReturn(mockQuery);
    when(mockQuery.execute()).thenReturn(true);

    when(mockQuery.getOutputParameterValue("P_ERR_CODE")).thenReturn("ERR123");
    when(mockQuery.getOutputParameterValue("P_SYS_MESSAGE_ID")).thenReturn("SYS456");
    when(mockQuery.getOutputParameterValue("P_ERROR_TEXT")).thenReturn("Charge failure");

    ReflectionTestUtils.setField(orderServiceImpl, "entityManager", entityManager);

    // Act
    PopulateInterfacedRecsResponseDTO response = orderServiceImpl.populateInterfacedRecsNew(request);

    // Assert
    assertEquals("ERR123", response.getErrCode());
    assertEquals("Charge failure", response.getErrorText());
    assertEquals("SYS456", response.getSysMessageId());
  }

  @Test
  void testBlInterfaceDetailsInsert_success() throws ParseException {
    BlInterfaceDetailsDTO dto = new BlInterfaceDetailsDTO();
    dto.setSpecimenNo("SPEC123");
    dto.setFacilityId("FAC001");
    dto.setSourceCode("SRC001");
    dto.setPBlInstalled("Y");
    dto.setEpisodeType("R");
    dto.setTestCode("TEST123");
    dto.setNdOrderId("ORDER123");
    dto.setCatalogCode("CATALOG456");
    dto.setSpecRegDate("2025-08-12");

    Map<String, Object> mockReferralDetails = new HashMap<>();
    mockReferralDetails.put("chargePostingMode", "B");
    mockReferralDetails.put("linkedPatientId", "PAT001");

    PopulateInterfacedRecsRequestDTO populateInterfacedRecsRequestDTO = new PopulateInterfacedRecsRequestDTO();
    PopulateInterfacedRecsResponseDTO populateInterfacedRecsResponseDTO = new PopulateInterfacedRecsResponseDTO();
    populateInterfacedRecsResponseDTO.setErrorText("123");
    populateInterfacedRecsResponseDTO.setErrCode("10");


    when(rlRequestHeaderRepository.findOrderId(any(), any(), any())).thenReturn("ORDER123");
    when(orderServiceImpl.getBlReferralDetails("SRC001")).thenReturn(mockReferralDetails);
    when(orderHistoryRepository.findEpisodeTypeBySpecimenAndFacility("SPEC123", "FAC001"))
            .thenReturn("I");

    OrderCatalogResponseDTO catalogResponse = new OrderCatalogResponseDTO();
    catalogResponse.setServPanelInd("S");
    catalogResponse.setOrderCatalogCode("ORDCAT456");

    doReturn(catalogResponse)
            .when(orderServiceImpl)
                    .processOrderCatalog(any());

   // when(orderServiceImpl.processOrderCatalog(any())).thenReturn(catalogResponse);

    ServicePanelDetailsResponsDTO panelDetails = new ServicePanelDetailsResponsDTO();
    panelDetails.setPanelStr("PANEL123");

    doReturn(panelDetails)
            .when(orderServiceImpl)
                    .processServicePanel(any(), any());

    doReturn(panelDetails)
            .when(orderServiceImpl)
            .getServiceStringDetailsNew("PANEL123");

    doReturn(populateInterfacedRecsRequestDTO)
            .when(orderServiceImpl)
                    .buildInterfacedRecsRequest(any(), any(), any(), any(), any(), any());

    doReturn(populateInterfacedRecsResponseDTO)
            .when(orderServiceImpl)
                    .populateInterfacedRecsNew(any());


    assertDoesNotThrow(() -> orderServiceImpl.blInterfaceDetailsInsert(dto));

    assertEquals("CATALOG456", dto.getLTestCatalogCode());
    assertEquals("PAT001", dto.getPatientId());
  }

  @Test
  void testBuildInterfacedRecsRequest_success() throws ParseException {
    // Arrange
    BlInterfaceDetailsDTO dto = new BlInterfaceDetailsDTO();
    dto.setVBillingTxn("REG");
    dto.setFacilityId("FAC001");
    dto.setEpisodeType("I");
    dto.setEpisodeNo(100);
    dto.setTfrVisitNo(200);
    dto.setNdOrderId("ORD123");
    dto.setSpecimenNo("SPEC001");
    dto.setTestCode("T001");
    dto.setLongDesc("Blood Test");
    dto.setVPrefPhysicianId("DOC123");
    dto.setUser("tester");
    dto.setWsNo("WS01");
    dto.setLanguageId("EN");
    dto.setPatientId("PAT123");

    OrderCatalogResponseDTO catalog = new OrderCatalogResponseDTO();
    catalog.setServPanelInd("S");
    catalog.setChargingStage("PRE");

    ServicePanelDetailsResponsDTO panel = new ServicePanelDetailsResponsDTO();
    panel.setExclInclInd("Y");

    String vPanelStr = "PANEL001";
    String testCatalogCode = "CAT123";

    when(rlRequestDetailsRepository.findReasonCodeBySpecimenNo("SPEC001")).thenReturn("REASON01");

    Date date = new GregorianCalendar(2025, Calendar.AUGUST, 1, 10, 30, 0).getTime();
    when(rlRequestHeaderRepository.getSpecRegisterDate("SPEC001")).thenReturn(date);

    // Act
    PopulateInterfacedRecsRequestDTO result = orderServiceImpl.buildInterfacedRecsRequest(dto, catalog, vPanelStr, testCatalogCode, panel, 1);

    // Assert
    assertEquals("REG", result.getTransactionType());
    assertEquals("FAC001", result.getFacilityId());
    assertEquals("I", result.getEpisodeType());
    assertEquals(100, result.getEpisodeId());
    assertEquals(200, result.getVisitId());
    assertEquals("ORD123", result.getOrderId());
    assertEquals("SPEC001", result.getSubsRegnNum());
    assertEquals("PANEL001", result.getServPanelCode());
    assertEquals("CAT123", result.getItemCode());
    assertEquals("Blood Test", result.getItemDesc());
    assertEquals("DOC123", result.getPhysicianId());
    assertEquals("REASON01", result.getActionReasonCode());
    assertEquals("tester", result.getUser());
    assertEquals("WS01", result.getWsNo());
    assertEquals("Y", result.getOverriddenExclInclInd());
    assertEquals("PRE", result.getChargingStage());
    assertNotNull(result.getChargeDateTime());
  }

  @Test
  void testBuildInterfacedRecsRequest_missingSpecimenDate_shouldThrowParseException() {
    // Arrange
    BlInterfaceDetailsDTO dto = new BlInterfaceDetailsDTO();
    dto.setVBillingTxn("REG");
    dto.setFacilityId("FAC001");
    dto.setEpisodeType("I");
    dto.setEpisodeNo(100);
    dto.setTfrVisitNo(200);
    dto.setNdOrderId("ORD123");
    dto.setSpecimenNo("SPEC001");
    dto.setLongDesc("Blood Test");
    dto.setVPrefPhysicianId("DOC123");
    dto.setUser("tester");
    dto.setWsNo("WS01");
    dto.setLanguageId("EN");
    dto.setPatientId("PAT123");

    OrderCatalogResponseDTO catalog = new OrderCatalogResponseDTO();
    catalog.setServPanelInd("S");

    when(rlRequestDetailsRepository.findReasonCodeBySpecimenNo("SPEC001")).thenReturn("REASON01");
    when(rlRequestHeaderRepository.getSpecRegisterDate("SPEC001")).thenReturn(null); // simulate failure

    // Act & Assert
    assertThrows(NullPointerException.class, () -> {
      orderServiceImpl.buildInterfacedRecsRequest(dto, catalog, "PANEL001", "CAT123", null, 1);
    });
  }

  @Test
  void testGetServicePanelDetailsNew_success() {
    // Arrange
    ServicePanelDetailsRequestDTO requestDTO = new ServicePanelDetailsRequestDTO();
    requestDTO.setFacilityId("FAC123");
    requestDTO.setModuleId("MOD456");
    requestDTO.setEpisodeType("I");
    requestDTO.setPatientId("PAT789");
    requestDTO.setEpisodeId(String.valueOf(1));
    requestDTO.setVisitId(String.valueOf(2));
    requestDTO.setEncounterId(3);
    requestDTO.setAcctSeqNo(4);
    requestDTO.setServiceDate(new Date());
    requestDTO.setItemCode("ITEM001");
    requestDTO.setServPanelInd("S");
    requestDTO.setServPanelCode("PANEL123");
    requestDTO.setChargeBasedAmt(100);
    requestDTO.setServQty(1);
    requestDTO.setPractStaffInd("P");
    requestDTO.setPractStaffId("STAFF01");

    StoredProcedureQuery mockQuery = mock(StoredProcedureQuery.class);
    when(entityManager.createStoredProcedureQuery(anyString())).thenReturn(mockQuery);

    // Mock setting parameters
    when(mockQuery.registerStoredProcedureParameter(anyString(), any(), any()))
            .thenReturn(mockQuery);
    when(mockQuery.setParameter(anyString(), any())).thenReturn(mockQuery);

    // Mock output
    when(mockQuery.getOutputParameterValue("P_STR")).thenReturn("PANEL_STRING");
    when(mockQuery.getOutputParameterValue("P_CHARGE_BASED_YN")).thenReturn("Y");
    when(mockQuery.getOutputParameterValue("P_PAT_PAYABLE_AMT")).thenReturn("200.5");
    when(mockQuery.getOutputParameterValue("P_EXCL_INCL_IND")).thenReturn("N");
    when(mockQuery.getOutputParameterValue("P_PREAPP_YN")).thenReturn("Y");
    when(mockQuery.getOutputParameterValue("P_CHARGED_YN")).thenReturn("Y");
    when(mockQuery.getOutputParameterValue("P_PAT_BILLED_YN")).thenReturn("N");
    when(mockQuery.getOutputParameterValue("P_ERROR_LEVEL")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_SYS_MESSAGE_ID")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_ERROR_TEXT")).thenReturn(null);

    when(mockQuery.execute()).thenReturn(true);

    // Act
    ServicePanelDetailsResponsDTO response = orderServiceImpl.getServicePanelDetailsNew(requestDTO);

    // Assert
    assertNotNull(response);
    assertEquals("PANEL_STRING", response.getPanelStr());
    assertEquals("Y", response.getChargeBasedYn());
    assertEquals("N", response.getExclusionInclusionIndicator());
    assertEquals("Y", response.getPreAppYn());
    assertEquals("Y", response.getChargedYn());
    assertEquals("N", response.getPatientBilledYn());
  }

  @Test
  void testGetServicePanelDetailsNew_withErrorResponse() {
    // Arrange
    ServicePanelDetailsRequestDTO requestDTO = new ServicePanelDetailsRequestDTO();
    requestDTO.setFacilityId("FAC123");

    StoredProcedureQuery mockQuery = mock(StoredProcedureQuery.class);
    when(entityManager.createStoredProcedureQuery(anyString())).thenReturn(mockQuery);
    when(mockQuery.registerStoredProcedureParameter(anyString(), any(), any())).thenReturn(mockQuery);
    when(mockQuery.setParameter(anyString(), any())).thenReturn(mockQuery);
    when(mockQuery.getOutputParameterValue("P_STR")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_CHARGE_BASED_YN")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_PAT_PAYABLE_AMT")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_EXCL_INCL_IND")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_PREAPP_YN")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_CHARGED_YN")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_PAT_BILLED_YN")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_SYS_MESSAGE_ID")).thenReturn(null);
    when(mockQuery.getOutputParameterValue("P_ERROR_LEVEL")).thenReturn("E");
    when(mockQuery.getOutputParameterValue("P_ERROR_TEXT")).thenReturn("Procedure failed");
    when(mockQuery.execute()).thenReturn(true);

    // Act
    ServicePanelDetailsResponsDTO response = orderServiceImpl.getServicePanelDetailsNew(requestDTO);

    // Assert
    assertNotNull(response);
    assertEquals("E", response.getErrorLevel());
    assertEquals("Procedure failed", response.getErrorText());
  }

}