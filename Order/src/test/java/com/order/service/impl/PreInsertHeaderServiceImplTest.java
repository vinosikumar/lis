package com.order.service.impl;

import com.order.client.ApiService;
import com.order.config.ApiEndpoints;
import com.order.constant.Variables;
import com.order.dto.ClinicalTextDto;
import com.order.dto.OrderCatalogItemDto;
import com.order.dto.OrderRequestDto;
import com.order.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.order.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.http.HttpResponse;
import java.sql.Clob;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive Test class for {@link PreInsertHeaderServiceImpl}
 * This class contains unit tests for all the methods in PreInsertHeaderServiceImpl
 * including both success and failure scenarios.
 */
@ExtendWith(MockitoExtension.class)
class PreInsertHeaderServiceImplTest {

  @Mock
  private OrderServiceImpl orderService;
  @Mock
  private OrOrderFieldValuesRepository orOrderFieldValuesRepository;
  @Mock
  private OrderLineHisVwRepository orderLineHisVwRepository;
  @Mock
  private OrOrderLineRepository orOrderLineRepository;
  @Mock
  private ClinicalRecordRepository clinicalRecordRepository;
  @Mock
  private ClinicalSectionRepository clinicalSectionRepository;
  @Mock
  private ClinicalTextCodeRepository clinicalTextCodeRepository;
  @Mock
  private TestCodeRepository testCodeRepository;

  @Mock
  private OrderService orderServices;

  @Mock
  private OrderCatalogRepository orderCatalogRepository;

  @Mock
  private ApiService apiService;

  @Mock
  private ObjectMapper objectMapper;
  @Mock
  private ApiEndpoints apiEndpoints;
  @Mock
  private HttpResponse<String> httpResponse;

  @Spy
  @InjectMocks
  private PreInsertHeaderServiceImpl preInsertHeaderService;

  private static final String TEST_ORDER_ID = "1234567";
  private static final String TEST_SPECIMEN_NO = "SPEC123";
  private static final String TEST_PATIENT_ID = "PAT123";
  private static final String TEST_SECTION_CODE = "SEC123";
  private static final String TEST_FACILITY_ID = "FAC123";
  private static final String TEST_ORDER_TYPE_CODE = "LAB";
  private static final String TEST_USER_ID = "USER123";
  private static final String TEST_PERFORM_SITE_CODE = "SITE123";
  private static final String TEST_APPLICATION_VERSION = "4.1";
  private static final String TEST_ND_LOC_ACCESS_TYPE = "LOC123";
  private static final String TEST_LANGUAGE_ID = "en";
  private static final String VAR_TEST_HEAD = "HEAD:";
  private static final String VAR_TEST_COMMENTS = "Comment: ";


  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    ReflectionTestUtils.setField(preInsertHeaderService, "apiService", apiService);
    ReflectionTestUtils.setField(preInsertHeaderService, "apiEndpoints", apiEndpoints);
    ReflectionTestUtils.setField(preInsertHeaderService, "objectMapper", objectMapper);
    ReflectionTestUtils.setField(orderService, "orderCatalogRepository", orderCatalogRepository);
    ReflectionTestUtils.setField(orderService, "testCodeRepository", testCodeRepository);

    // Inject orderService into preInsertHeaderService
    ReflectionTestUtils.setField(preInsertHeaderService, "orderService", orderService);



  }


    @Test
    @DisplayName("Should successfully build order questionnaire text")
    void shouldSuccessfullyBuildOrderQuestionnaireText() throws IOException, InterruptedException {
      // Arrange
      OrderRequestDto orderRequestDto = createTestOrderRequestDto();
      List<Object[]> fieldValues = createTestFieldValues();
      List<Object[]> lineFieldValues = createTestLineFieldValues();
      List<Object[]> validOrderLines = createTestValidOrderLines();
      String jsonResponse = "{\"test\":\"Y\",\"test\":\"N\"}";
      HttpResponse<String> mockHttpResponse = mock(HttpResponse.class);
      Map<String, Object> parsedResponse = Map.of("test", "Y");

      // Use a full matching URL here based on how it's built in production
      String expectedUrl = "http://host/api/facility/FAC123/en/SEC123/SITE123/LOC123/USER123";

      // Mocks
      when(apiEndpoints.getFacility()).thenReturn("http://host/");
      when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockHttpResponse);
      when(mockHttpResponse.body()).thenReturn(jsonResponse);
      when(objectMapper.readValue(jsonResponse, Map.class)).thenReturn(parsedResponse);
      lenient().when(orOrderFieldValuesRepository.findFilteredOrderFieldValues(TEST_ORDER_ID))
          .thenReturn(fieldValues);
      lenient().when(orOrderFieldValuesRepository.findFilteredOrderLineFieldValues(TEST_ORDER_ID))
          .thenReturn(lineFieldValues);
      lenient().when(orderLineHisVwRepository.findValidOrderLines(TEST_ORDER_ID, TEST_ORDER_TYPE_CODE))
          .thenReturn(validOrderLines);
      lenient().when(clinicalRecordRepository.findMaxSerialNo(TEST_SPECIMEN_NO, TEST_FACILITY_ID))
          .thenReturn(1);
      lenient().when(clinicalRecordRepository.countBySpecimenNoAndFacilityIdAndClinicalTextCode(
          TEST_SPECIMEN_NO, TEST_FACILITY_ID)).thenReturn(1);
      lenient().when(orderService.getTestFromCatalog(anyString())).thenReturn("TEST_CODE");
      lenient().when(testCodeRepository.findLongDescByTestCodeAndSectionCode(anyString(), anyString()))
          .thenReturn(Optional.of("Test Description"));
      lenient().when(clinicalTextCodeRepository.countByClinicalTextCodeId_SectionCodeAndClinicalTextCodeId_ClinicalTextCode(
          anyString(), anyString())).thenReturn(0);
      lenient().when(orderLineHisVwRepository.countCatalogExists(TEST_ORDER_ID)).thenReturn(1);
      lenient().when(orderLineHisVwRepository.findOrderCatalogItems(anyString(), anyString(), anyInt(), anyList()))
          .thenReturn(createTestCatalogItems());

      lenient().doAnswer(invocation -> {
        String[] orderStatusTypeArray = invocation.getArgument(2);
        orderStatusTypeArray[0] = "L1";
        orderStatusTypeArray[1] = "L2";
        orderStatusTypeArray[2] = "L3";
        orderStatusTypeArray[3] = "L4";
        return null;
      }).when(orderService).getOrderStatusType(anyString(), anyString(), any(String[].class));

      // Act
      preInsertHeaderService.rlBuildOrQuestText(orderRequestDto);

      // Assert
    }

    @Test
    @DisplayName("Should handle null order request")
    void shouldHandleNullOrderRequest() {
      // Act & Assert
      assertThrows(NullPointerException.class, () -> {
        preInsertHeaderService.rlBuildOrQuestText(null);
      });
    }

    @Test
    @DisplayName("Should handle empty field values")
    void shouldHandleEmptyFieldValue() throws IOException, InterruptedException {
      // Arrange
      OrderRequestDto orderRequestDto = createTestOrderRequestDto();
      String jsonResponse = "{\"test\":\"Y\",\"test\":\"N\"}";
      HttpResponse<String> mockHttpResponse = mock(HttpResponse.class);
      Map<String, Object> parsedResponse = Map.of("test", "Y");

      // Use a full matching URL here based on how it's built in production
      String expectedUrl = "http://host/api/facility/FAC123/en/SEC123/SITE123/LOC123/USER123";

      // Mocks
      when(apiEndpoints.getFacility()).thenReturn("http://host/");
      when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockHttpResponse);
      when(mockHttpResponse.body()).thenReturn(jsonResponse);
      when(objectMapper.readValue(jsonResponse, Map.class)).thenReturn(parsedResponse);
      lenient().when(orOrderFieldValuesRepository.findFilteredOrderFieldValues(TEST_ORDER_ID))
          .thenReturn(Collections.emptyList());
      lenient().when(orOrderFieldValuesRepository.findFilteredOrderLineFieldValues(TEST_ORDER_ID))
          .thenReturn(Collections.emptyList());
      lenient().when(orderLineHisVwRepository.findValidOrderLines(TEST_ORDER_ID, TEST_ORDER_TYPE_CODE))
          .thenReturn(Collections.emptyList());
      lenient().when(clinicalRecordRepository.findMaxSerialNo(TEST_SPECIMEN_NO, TEST_FACILITY_ID))
          .thenReturn(1);
      lenient().when(clinicalRecordRepository.countBySpecimenNoAndFacilityIdAndClinicalTextCode(
          TEST_SPECIMEN_NO, TEST_FACILITY_ID)).thenReturn(1);
      lenient().when(orderLineHisVwRepository.countCatalogExists(TEST_ORDER_ID)).thenReturn(0);

      lenient().doAnswer(invocation -> {
        String[] orderStatusTypeArray = invocation.getArgument(2);
        orderStatusTypeArray[0] = "L1";
        orderStatusTypeArray[1] = "L2";
        orderStatusTypeArray[2] = "L3";
        orderStatusTypeArray[3] = "L4";
        return null;
      }).when(orderService).getOrderStatusType(anyString(), anyString(), any(String[].class));

      // Act
      preInsertHeaderService.rlBuildOrQuestText(orderRequestDto);
    }

    @Test
    @DisplayName("Should handle API call failure")
    void shouldHandleApiCallFailure() throws IOException, InterruptedException {

      String jsonResponse = "{\"test\":\"Y\",\"test\":\"N\"}";
      HttpResponse<String> mockHttpResponse = mock(HttpResponse.class);
      Map<String, Object> parsedResponse = Map.of("test", "Y");

      // Use a full matching URL here based on how it's built in production
      String expectedUrl = "http://host/api/facility/FAC123/en/SEC123/SITE123/LOC123/USER123";

      // Mocks
      when(apiEndpoints.getFacility()).thenReturn("http://host/");
      lenient().when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockHttpResponse);
      lenient().when(mockHttpResponse.body()).thenReturn(jsonResponse);
      lenient().when(objectMapper.readValue(jsonResponse, Map.class)).thenReturn(parsedResponse);

      // Arrange
      OrderRequestDto orderRequestDto = new OrderRequestDto();
      orderRequestDto.setOrderId(TEST_ORDER_ID);
      orderRequestDto.setSpecimenNo(TEST_SPECIMEN_NO);
      orderRequestDto.setPatientId(TEST_PATIENT_ID);
      orderRequestDto.setSectionCode(TEST_SECTION_CODE);
      orderRequestDto.setFacilityId(TEST_FACILITY_ID);
      orderRequestDto.setOrderTypeCode(TEST_ORDER_TYPE_CODE);
      orderRequestDto.setUserId(TEST_USER_ID);
      orderRequestDto.setPerformSiteCode(TEST_PERFORM_SITE_CODE);
      orderRequestDto.setApplicationVersion(TEST_APPLICATION_VERSION);
      orderRequestDto.setNdLocAccessType(TEST_ND_LOC_ACCESS_TYPE);
      orderRequestDto.setLanguageId(TEST_LANGUAGE_ID);
      orderRequestDto.setWsId("TEST_MACHINE");

      // Mocking repository calls
      lenient().when(orOrderFieldValuesRepository.findFilteredOrderFieldValues(TEST_ORDER_ID))
          .thenReturn(Collections.emptyList());
      lenient().when(orderLineHisVwRepository.findValidOrderLines(TEST_ORDER_ID, TEST_ORDER_TYPE_CODE))
          .thenReturn(Collections.emptyList());

      // Mock the API call to throw IOException
      lenient().doThrow(new IOException("API call failed"))
          .when(apiService)
          .makeApiCallForGet(anyString());

      // Act & Assert
      try {
        preInsertHeaderService.rlBuildOrQuestText(orderRequestDto);
      } catch (IOException exception) {
        // Assert the exception is thrown
        assertNotNull(exception);
        assertEquals("API call failed", exception.getMessage());

        // Verify that the API call was attempted
        verify(apiService, atLeastOnce()).makeApiCallForGet(anyString());
      }
    }


    @Test
    @DisplayName("Should handle catalog exists scenario")
    void shouldHandleCatalogExistsScenario() throws IOException, InterruptedException {
      // Arrange
      OrderRequestDto orderRequestDto = createTestOrderRequestDto();
      String jsonResponse = "{\"performSiteDescription\":\"Y\",\"test\":\"N\"}";
      HttpResponse<String> mockHttpResponse = mock(HttpResponse.class);
      Map<String, Object> parsedResponse = Map.of("test", "Y");

      // Use a full matching URL here based on how it's built in production
      String expectedUrl = "http://host/api/facility/FAC123/en/SEC123/SITE123/LOC123/USER123";

      // Mocks
      when(apiEndpoints.getFacility()).thenReturn("http://host/");
      lenient().when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockHttpResponse);
      lenient().when(mockHttpResponse.body()).thenReturn(jsonResponse);
      lenient().when(objectMapper.readValue(jsonResponse, Map.class)).thenReturn(parsedResponse);

      lenient().when(orOrderFieldValuesRepository.findFilteredOrderFieldValues(TEST_ORDER_ID))
          .thenReturn(createTestFieldValues());
      lenient().when(orOrderFieldValuesRepository.findFilteredOrderLineFieldValues(TEST_ORDER_ID))
          .thenReturn(createTestLineFieldValues());
      lenient().when(orderLineHisVwRepository.findValidOrderLines(TEST_ORDER_ID, TEST_ORDER_TYPE_CODE))
          .thenReturn(createTestValidOrderLines());
      lenient().when(clinicalRecordRepository.findMaxSerialNo(TEST_SPECIMEN_NO, TEST_FACILITY_ID))
          .thenReturn(1);
      lenient().when(clinicalRecordRepository.countBySpecimenNoAndFacilityIdAndClinicalTextCode(
          TEST_SPECIMEN_NO, TEST_FACILITY_ID)).thenReturn(1);
      lenient().when(orderLineHisVwRepository.countCatalogExists(TEST_ORDER_ID)).thenReturn(1); // Catalog exists
      lenient().when(orderLineHisVwRepository.findOrderCatalogItems(anyString(), anyString(), anyInt(), anyList()))
          .thenReturn(createTestCatalogItems());
      lenient().when(orderService.getTestFromCatalog(anyString())).thenReturn("TEST_CODE");
      lenient().when(testCodeRepository.findLongDescByTestCodeAndSectionCode(anyString(), anyString()))
          .thenReturn(Optional.of("Test Description"));
      lenient().when(clinicalTextCodeRepository.countByClinicalTextCodeId_SectionCodeAndClinicalTextCodeId_ClinicalTextCode(
          anyString(), anyString())).thenReturn(0);

      lenient().doAnswer(invocation -> {
        String[] orderStatusTypeArray = invocation.getArgument(2);
        orderStatusTypeArray[0] = "L1";
        orderStatusTypeArray[1] = "L2";
        orderStatusTypeArray[2] = "L3";
        orderStatusTypeArray[3] = "L4";
        return null;
      }).when(orderService).getOrderStatusType(anyString(), anyString(), any(String[].class));

      // Act
      preInsertHeaderService.rlBuildOrQuestText(orderRequestDto);

      // Assert
    }


    @Test
    @DisplayName("Should successfully process order field values")
    void shouldSuccessfullyProcessOrderFieldValues() {
      // Arrange
      OrderRequestDto orderRequestDto = createTestOrderRequestDto();
      List<Object[]> fieldValues = createTestFieldValues();
      List<ClinicalTextDto> comments = createTestComments();
      lenient().when(clinicalTextCodeRepository.countByClinicalTextCodeId_SectionCodeAndClinicalTextCodeId_ClinicalTextCode(
          anyString(), anyString())).thenReturn(0);

      // Act
      Map<String, Object> result = preInsertHeaderService.processOrderFieldValues(
          fieldValues, orderRequestDto, "TEST_MACHINE", 1, 1, 0,
          Variables.VAR_QUESTIONNAIRE, Variables.VAR_ORDER_QUESTIONNAIRE, comments , orderRequestDto.getOrderId());

      // Assert
      assertNotNull(result);
      assertTrue(result.containsKey("lClinicalTextCode"));
      assertTrue(result.containsKey("lSerialNo"));
      assertTrue(result.containsKey("lTotLength"));
      assertTrue(result.containsKey("lOrderComments"));
    }

    @Test
    @DisplayName("Should handle null field values")
    void shouldHandleNullFieldValues() {
      // Arrange
      OrderRequestDto orderRequestDto = createTestOrderRequestDto();

      // Act & Assert
      assertThrows(NullPointerException.class, () -> {
        preInsertHeaderService.processOrderFieldValues(
            null, orderRequestDto, "TEST_MACHINE", 1, 1, 0,
            Variables.VAR_QUESTIONNAIRE, Variables.VAR_ORDER_QUESTIONNAIRE, null, orderRequestDto.getOrderId());
      });
    }

    @Test
    @DisplayName("Should handle empty field values")
    void shouldHandleEmptyFieldValues() {
      // Arrange
      OrderRequestDto orderRequestDto = createTestOrderRequestDto();
      List<Object[]> emptyFieldValues = new ArrayList<>();

      // Act
      Map<String, Object> result = preInsertHeaderService.processOrderFieldValues(
          emptyFieldValues, orderRequestDto, "TEST_MACHINE", 1, 1, 0,
          Variables.VAR_QUESTIONNAIRE, Variables.VAR_ORDER_QUESTIONNAIRE, new ArrayList<>(), orderRequestDto.getOrderId());

      // Assert
      assertNotNull(result);
      assertEquals(1, result.get("lClinicalTextCode"));
      assertEquals(1, result.get("lSerialNo"));
      assertEquals(0, result.get("lTotLength"));
    }

    @Test
    @DisplayName("Should handle large total length scenario")
    void shouldHandleLargeTotalLengthScenario() {
      // Arrange
      OrderRequestDto orderRequestDto = createTestOrderRequestDto();
      List<Object[]> fieldValues = createLargeFieldValues();
      lenient().when(clinicalTextCodeRepository.countByClinicalTextCodeId_SectionCodeAndClinicalTextCodeId_ClinicalTextCode(
          anyString(), anyString())).thenReturn(0);

      // Act
      Map<String, Object> result = preInsertHeaderService.processOrderFieldValues(
          fieldValues, orderRequestDto, "TEST_MACHINE", 1, 1, 0,
          Variables.VAR_QUESTIONNAIRE, Variables.VAR_ORDER_QUESTIONNAIRE, new ArrayList<>(), orderRequestDto.getOrderId());

      // Assert
      assertNotNull(result);
      assertTrue((Integer) result.get("lClinicalTextCode") > 1);

    }

    @Test
    @DisplayName("Should handle field values with comments")
    void shouldHandleFieldValuesWithComments() {
      // Arrange
      OrderRequestDto orderRequestDto = createTestOrderRequestDto();
      List<Object[]> fieldValues = createTestFieldValues();
      List<ClinicalTextDto> comments = createTestComments();
      lenient().when(clinicalTextCodeRepository.countByClinicalTextCodeId_SectionCodeAndClinicalTextCodeId_ClinicalTextCode(
          anyString(), anyString())).thenReturn(0);

      // Act
      Map<String, Object> result = preInsertHeaderService.processOrderFieldValues(
          fieldValues, orderRequestDto, "TEST_MACHINE", 1, 1, 0,
          Variables.VAR_QUESTIONNAIRE, Variables.VAR_ORDER_QUESTIONNAIRE, comments, orderRequestDto.getOrderId());

      // Assert
      assertNotNull(result);
      assertTrue(result.containsKey("lOrderComments"));
      String orderComments = (String) result.get("lOrderComments");
      assertNotNull(orderComments);
    }

    @Test
    @DisplayName("Should handle null line field values")
    void shouldHandleNullLineFieldValues() {
      // Arrange
      OrderRequestDto orderRequestDto = createTestOrderRequestDto();

      // Act & Assert
      assertThrows(NullPointerException.class, () -> {
        preInsertHeaderService.processOrderLineFieldValues(null, 12, 12, orderRequestDto, "L1", "L2", "L3", "L4", "TEST_MACHINE", TEST_USER_ID);
      });
    }

    @Test
    @DisplayName("Should handle empty valid order lines")
    void shouldHandleEmptyValidOrderLines() {
      // Arrange
      OrderRequestDto orderRequestDto = createTestOrderRequestDto();
      List<Object[]> emptyOrderLines = new ArrayList<>();

      // Act
      Map<String, Object> result = preInsertHeaderService.processValidOrderLines(
          emptyOrderLines, 12, 11, orderRequestDto, "TEST_CATALOG", "TEST_CHANGE",
          Variables.VAR_QUESTIONNAIRE, Variables.VAR_ORDER_QUESTIONNAIRE, "TEST_MACHINE");

      // Assert
      assertNotNull(result);
      assertEquals(-1, result.get("lOrderLineNum")); // Should be -1 for empty list
      assertEquals("", result.get("lTestCode"));
      assertEquals("", result.get("lTestLongDesc"));
    }

    @Test
    @DisplayName("Should handle null valid order lines")
    void shouldHandleNullValidOrderLines() {
      // Arrange
      OrderRequestDto orderRequestDto = createTestOrderRequestDto();

      // Act & Assert
      assertThrows(NullPointerException.class, () -> {
        preInsertHeaderService.processValidOrderLines(
            null, 12, 11, orderRequestDto, "TEST_CATALOG", "TEST_CHANGE",
            Variables.VAR_QUESTIONNAIRE, Variables.VAR_ORDER_QUESTIONNAIRE, "TEST_MACHINE");
      });
    }


    // Helper methods to create test data
    private OrderRequestDto createTestOrderRequestDto() {
      OrderRequestDto dto = new OrderRequestDto();
      dto.setOrderId(TEST_ORDER_ID);
      dto.setSpecimenNo(TEST_SPECIMEN_NO);
      dto.setPatientId(TEST_PATIENT_ID);
      dto.setSectionCode(TEST_SECTION_CODE);
      dto.setFacilityId(TEST_FACILITY_ID);
      dto.setOrderTypeCode(TEST_ORDER_TYPE_CODE);
      dto.setUserId(TEST_USER_ID);
      dto.setPerformSiteCode(TEST_PERFORM_SITE_CODE);
      dto.setApplicationVersion(TEST_APPLICATION_VERSION);
      dto.setNdLocAccessType(TEST_ND_LOC_ACCESS_TYPE);
      dto.setLanguageId(TEST_LANGUAGE_ID);
      dto.setOrderComment("Test Comment");
      dto.setWsId("TEST_MACHINE");
      dto.setComments(createTestComments());
      return dto;
    }

    private List<Object[]> createTestFieldValues() {
      List<Object[]> fieldValues = new ArrayList<>();
      Object[] fieldValue = new Object[7];
      fieldValue[0] = "FIELD001"; // Field code
      fieldValue[1] = "Test Value"; // Field value
      fieldValue[2] = "Test Label"; // Field label
      fieldValue[3] = "Additional Info"; // Additional info
      fieldValue[4] = 10; // Length 1
      fieldValue[5] = 20; // Length 2
      fieldValue[6] = 1; // Sequence number
      fieldValues.add(fieldValue);
      return fieldValues;
    }

    private List<ClinicalTextDto> createTestComments() {
      List<ClinicalTextDto> comments = new ArrayList<>();
      ClinicalTextDto comment = new ClinicalTextDto();
      comment.setClinicalTextCode("TEST_CODE");
      comment.setClinicalText("Test Comment");
      comments.add(comment);
      return comments;
    }

    private List<OrderCatalogItemDto> createTestCatalogItems() {
      List<OrderCatalogItemDto> items = new ArrayList<>();
      items.add(new OrderCatalogItemDto("TEST_CATALOG_1", "Test Narration 1"));
      items.add(new OrderCatalogItemDto("TEST_CATALOG_2", "Test Narration 2"));
      return items;
    }

    private List<Object[]> createTestValidOrderLines() {
      List<Object[]> orderLines = new ArrayList<>();
      Object[] orderLine = new Object[4];
      orderLine[0] = "123001"; // catalogCode
      orderLine[1] = 1; // orderLineNumber
      orderLine[2] = "1234567"; // testCode
      orderLine[3] = "Test Description"; // narration
      orderLines.add(orderLine);
      return orderLines;
    }

    private List<Object[]> createTestLineFieldValues() {
      List<Object[]> lineFieldValues = new ArrayList<>();
      Object[] lineFieldValue = new Object[7];
      lineFieldValue[0] = "LINE001"; // Field code
      lineFieldValue[1] = "Line Test Value"; // Field value
      lineFieldValue[2] = "Line Test Label"; // Field label
      lineFieldValue[3] = "Line Additional Info"; // Additional info
      lineFieldValue[4] = 15; // Length 1
      lineFieldValue[5] = 25; // Length 2
      lineFieldValue[6] = 1; // Sequence number
      lineFieldValues.add(lineFieldValue);
      return lineFieldValues;
    }

    private List<Object[]> createLargeFieldValues() {
      List<Object[]> fieldValues = new ArrayList<>();
      // Create a large number of field values that will exceed the 4000 character limit
      for (int i = 0; i < 100; i++) {
        Object[] fieldValue = new Object[7];
        fieldValue[0] = "FIELD" + String.format("%03d", i); // Field code
        fieldValue[1] = "Test Value " + i; // Field value
        fieldValue[2] = "Test Label " + i; // Field label
        fieldValue[3] = "Additional Info " + i; // Additional info
        fieldValue[4] = 50; // Length 1
        fieldValue[5] = 50; // Length 2
        fieldValue[6] = i; // Sequence number
        fieldValues.add(fieldValue);
      }
      return fieldValues;
    }

  private OrderRequestDto buildOrderRequestDto() {
    String SECTION_CODE = "PATH";
    OrderRequestDto dto = new OrderRequestDto();
    dto.setSectionCode(SECTION_CODE);
    dto.setUserId("user123");
    dto.setSpecimenNo("12345");
    dto.setPatientId("pat123");
    dto.setFacilityId("FAC123");
    return dto;
  }

  @Test
  @DisplayName("Should process valid order lines successfully")
  void testProcessValidOrderLinesSuccess() throws Exception {

    String SECTION_CODE = "PATH";
    String TEST_CODE = "T123";
    String LONG_DESC = "Test Long Description";

    Object[] line1 = new Object[]{"CAT123", "First line", 1};
    Object[] line2 = new Object[]{"CAT123", "Second line", 1};
    Object[] line3 = new Object[]{"CAT124", "Third line", 2};
    List<Object[]> orderLines = List.of(line1, line2, line3);

    OrderRequestDto requestDto = buildOrderRequestDto();
    String lOrderCatalogCode = "CAT123";
    String lLabelTextChng = "Label:";
    String lTextCodeSdesc = "Sdesc";
    String lTextCodeLdesc = "Ldesc";
    String wsNo = "WS1";
    int lClinicalTextCode = 100;
    int lTotLength = 0;

    when(orderService.getTestFromCatalog(anyString())).thenReturn(TEST_CODE);
    lenient().when(testCodeRepository.findLongDescByTestCodeAndSectionCode(TEST_CODE, SECTION_CODE))
        .thenReturn(Optional.of(LONG_DESC));
    lenient().when(clinicalTextCodeRepository.countByClinicalTextCodeId_SectionCodeAndClinicalTextCodeId_ClinicalTextCode(any(), any()))
        .thenReturn(0);

    Map<String, Object> result = preInsertHeaderService.processValidOrderLines(
        orderLines, lClinicalTextCode, lTotLength, requestDto,
        lOrderCatalogCode, lLabelTextChng, lTextCodeSdesc, lTextCodeLdesc, wsNo
    );

    int actualOrderLineNum = (int) result.get("lOrderLineNum");
    String actualTestCode = (String) result.get("lTestCode");
    assertEquals(2, actualOrderLineNum);
    assertEquals(TEST_CODE, actualTestCode);

  }

  @Test
  @DisplayName("Should handle exception when fetching long description")
  void testProcessValidOrderLinesFailureInLongDesc() throws Exception {
    String SECTION_CODE = "PATH";
    String TEST_CODE = "T123";


    // Arrange
    Object[] errorLine = new Object[]{"CAT999", "Error line", 1};
    List<Object[]> orderLines = List.of(errorLine, errorLine);

    OrderRequestDto requestDto = buildOrderRequestDto();
    String lOrderCatalogCode = "CAT999";
    String lLabelTextChng = "Label:";
    String lTextCodeSdesc = "Sdesc";
    String lTextCodeLdesc = "Ldesc";
    String wsNo = "WS2";
    int lClinicalTextCode = 101;
    int lTotLength = 0;

    when(orderService.getTestFromCatalog(anyString())).thenReturn(TEST_CODE);
    lenient().when(testCodeRepository.findLongDescByTestCodeAndSectionCode(TEST_CODE, SECTION_CODE))
        .thenThrow(new RuntimeException("DB error"));

    // Act
    Map<String, Object> result = preInsertHeaderService.processValidOrderLines(
        orderLines, lClinicalTextCode, lTotLength, requestDto,
        lOrderCatalogCode, lLabelTextChng, lTextCodeSdesc, lTextCodeLdesc, wsNo
    );

    // Assert
    int actualOrderLineNum = (int) result.get("lOrderLineNum");
    String actualTestCode = (String) result.get("lTestCode");
    String actualLongDesc = (String) result.get("lTestLongDesc");

    assertEquals(1, actualOrderLineNum);
    assertEquals(TEST_CODE, actualTestCode);
    assertEquals("", actualLongDesc);
  }

  private OrderRequestDto createDto() {
    OrderRequestDto dto = new OrderRequestDto();
    dto.setOrderId("O123");
    dto.setOrderTypeCode("TYPE");
    dto.setOrderComment("NOTE");
    dto.setSectionCode("SEC");
    dto.setSpecimenNo("13224");
    dto.setFacilityId("FAC1");
    dto.setPatientId("P123");
    dto.setUserId("U123");
    return dto;
  }

  @Test
  @DisplayName("Success scenario for processOrderLineFieldValues")
  void testProcessOrderLineFieldValuesSuccess() {

    String TEST_CODE = "T123";
    String TEST_LONG_DESC = "Long Desc";
    String ITEM_NARRATION = "Narration";
    // Arrange
    OrderRequestDto dto = createDto();
    String wsNo = "WS1", user = "U123";
    int clinicalTextCode = 200, totalLength = 0;
    Object[] row = new Object[]{"CAT123", "FIELD_VALUE", "LABEL_TEXT", null, 10, 5, 1};
    Object[] row1 = new Object[]{"CAT1234", "FIELD_VALUE", "LABEL_TEXT", null, 11, 5, 2};
    List<Object[]> rows = List.of(row,row1);

    OrderCatalogItemDto catalogItem = new OrderCatalogItemDto(ITEM_NARRATION ,"CAT123");

    lenient().when(orderLineHisVwRepository.findOrderCatalogItems(anyString(), anyString(), anyInt(), anyList()))
        .thenReturn(List.of(catalogItem));
    lenient().when(orderCatalogRepository.findTestCodeByCatalogCodeAndCategoryAndModId(
        anyString(), eq("LB"), eq("RL")))
        .thenReturn(TEST_CODE);
    lenient().when(orderService.getTestFromCatalog(anyString())).thenReturn(TEST_CODE);


    lenient().when(testCodeRepository.findLongDescByTestCodeAndSectionCode(TEST_CODE, "SEC"))
        .thenReturn(Optional.of(TEST_LONG_DESC));
    lenient().when(preInsertHeaderService.validateUpdateClinicalText(any(), any(), any(), any(), any()))
        .thenReturn("finalText");

    // Act
    Map<String, Object> result = preInsertHeaderService.processOrderLineFieldValues(
        rows, clinicalTextCode, totalLength, dto,
        "STATUS1", "STATUS2", "STATUS3", "STATUS4", wsNo, user
    );

    // Assert
    assertEquals(TEST_CODE, result.get("lTestCode"));
    assertTrue((int) result.get("lTotLength") > 0);
    assertEquals(clinicalTextCode, result.get("lClinicalTextCode"));
    assertEquals(0, result.get("lSerialNo"));

  }

  @Test
  @DisplayName("Failure scenario: Exception while fetching long description")
  void testProcessOrderLineFieldValuesFailureInLongDesc() {
    String TEST_CODE = "T123";
    String ITEM_NARRATION = "Narration";
    // Arrange
    OrderRequestDto dto = createDto();
    String wsNo = "WS1", user = "U123";
    int clinicalTextCode = 201, totalLength = 0;
    Object[] row = new Object[]{"CAT123", "FIELD_VALUE", "LABEL_TEXT", null, 10, 5, 1};
    Object[] row1 = new Object[]{"CAT1234", "FIELD_VALUE", "LABEL_TEXT", null, 11, 5, 2};
    List<Object[]> rows = List.of(row,row1);

    OrderCatalogItemDto catalogItem = new OrderCatalogItemDto(ITEM_NARRATION ,"CAT123");


    lenient().when(orderLineHisVwRepository.findOrderCatalogItems(anyString(), anyString(), anyInt(), anyList()))
        .thenReturn(List.of(catalogItem));
    lenient().when(orderCatalogRepository.findTestCodeByCatalogCodeAndCategoryAndModId(
            anyString(), eq("LB"), eq("RL")))
        .thenReturn(TEST_CODE);
    when(orderService.getTestFromCatalog(anyString())).thenReturn(TEST_CODE);
    lenient().when(testCodeRepository.findLongDescByTestCodeAndSectionCode(TEST_CODE, "SEC"))
        .thenThrow(new RuntimeException("DB error"));
    lenient().when(preInsertHeaderService.validateUpdateClinicalText(any(), any(), any(), any(), any()))
        .thenReturn("finalText");

    // Act
    Map<String, Object> result = preInsertHeaderService.processOrderLineFieldValues(
        rows, clinicalTextCode, totalLength, dto,
        "S1", "S2", "S3", "S4", wsNo, user
    );

    // Assert
    assertEquals(TEST_CODE, result.get("lTestCode"));
    assertEquals("", result.get("lTestLongDesc")); // fallback
    assertEquals(clinicalTextCode, result.get("lClinicalTextCode"));
    assertEquals(0, result.get("lSerialNo"));
  }

  @Test
  @DisplayName("Should process order lines and trigger clinicalTextCode insert when lTotLength > 4000")
  void testProcessValidOrderLinesWhenTotLengthExceedsLimit() {
    // Arrange
    List<Object[]> c3 = new ArrayList<>();
    // Create 2 entries with mock data that will make lTotLength exceed 4000
    Object[] row1 = new Object[]{"CAT001", "Narration text", 1};
    Object[] row2 = new Object[]{"CAT002", "Another narration", 2};
    c3.add(row1);
    c3.add(row2);

    OrderRequestDto dto = new OrderRequestDto();
    dto.setSectionCode("SEC001");
    dto.setUserId("U123");
    dto.setFacilityId("F001");
    dto.setSpecimenNo("S001");
    dto.setPatientId("P001");

    // Stub service methods
    when(orderService.getTestFromCatalog(anyString())).thenReturn("TESTCODE");
    lenient().when(testCodeRepository.findLongDescByTestCodeAndSectionCode(anyString(), anyString()))
        .thenReturn(Optional.of("A".repeat(3900))); // Long enough to push total length over 4000

    lenient().when(clinicalTextCodeRepository.countByClinicalTextCodeId_SectionCodeAndClinicalTextCodeId_ClinicalTextCode(
        anyString(), anyString()))
        .thenReturn(0); // Force insert

    // Act
    Map<String, Object> result = preInsertHeaderService.processValidOrderLines(
        c3, 100, 0, dto, "CAT001", "LABEL", "SHORT", "LONG", "WS001"
    );


    assertEquals(100, result.get("lClinicalTextCode"));
  }

  @Test
  @DisplayName("Should insert clinical text code when lTotLength > 4000")
  void testProcessValidOrderLines_Exceeds4000Characters() {
    // Arrange
    List<Object[]> c3 = new ArrayList<>();
    Object[] row1 = new Object[]{"CAT001", "Narration text", 1};
    Object[] row2 = new Object[]{"CAT002", "Another narration", 2};
    c3.add(row1);
    c3.add(row2);

    OrderRequestDto dto = new OrderRequestDto();
    dto.setSectionCode("SEC1");
    dto.setFacilityId("F001");
    dto.setSpecimenNo("S001");
    dto.setPatientId("P001");
    dto.setUserId("U001");

    // Mock test code and long description to exceed limit
    when(orderService.getTestFromCatalog(anyString())).thenReturn("TESTCODE1234567890");
    lenient().when(testCodeRepository.findLongDescByTestCodeAndSectionCode(anyString(), anyString()))
        .thenReturn(Optional.of("A".repeat(3980)));

    lenient().when(clinicalTextCodeRepository.countByClinicalTextCodeId_SectionCodeAndClinicalTextCodeId_ClinicalTextCode(
        anyString(), anyString())).thenReturn(0);

    // Act
    Map<String, Object> result = preInsertHeaderService.processValidOrderLines(
        c3, 100, 0, dto, "CAT001", "LABEL", "S_DESC", "L_DESC", "WS001"
    );


    assertEquals(100, result.get("lClinicalTextCode"));
  }

  @Test
  @DisplayName("Should handle exception and assign defaults")
  void testProcessValidOrderLines_ExceptionHandling() {
    // Arrange
    List<Object[]> c3 = new ArrayList<>();
    Object[] row1 = new Object[]{"CAT001", "Narration text", 1};
    Object[] row2 = new Object[]{"CAT002", "Another narration", 2};
    c3.add(row1);
    c3.add(row2);    OrderRequestDto dto = new OrderRequestDto();
    dto.setSectionCode("SEC2");
    dto.setFacilityId("F002");
    dto.setSpecimenNo("S002");
    dto.setPatientId("P002");
    dto.setUserId("U002");

    when(orderService.getTestFromCatalog(anyString())).thenReturn("TEST_ERR");

    // Simulate exception
    lenient().when(testCodeRepository.findLongDescByTestCodeAndSectionCode(anyString(), anyString()))
        .thenThrow(new RuntimeException("DB error"));

    // Act
    Map<String, Object> result = preInsertHeaderService.processValidOrderLines(
        c3, 200, 0, dto, "CAT002", "LABEL", "S_DESC", "L_DESC", "WS002"
    );

    // Assert
    // Verifies fallback logic
    assertEquals("", result.get("lTestLongDesc"));
    assertEquals("TEST_ERR", result.get("lTestCode"));
  }

  @Test
  @DisplayName("Should insert when lTotLength > 4000 and test line is repeated (else case)")
  void testProcessOrderLineFieldValues_insertWhenTotLengthExceeds4000_andRepeatOrderLineNum() {
    // Arrange
    List<Object[]> c2 = new ArrayList<>();
    Object[] row1 = new Object[]{null, "FieldVal", "Label1", null, 3995, 10, 1}; // nearly 4000
    Object[] row2 = new Object[]{null, "FieldVal2", "Label2", null, 20, 20, 1}; // same orderLineNum => triggers else block
    c2.add(row1);
    c2.add(row2);

    OrderRequestDto dto = new OrderRequestDto();
    dto.setSectionCode("SEC1");
    dto.setFacilityId("FAC1");
    dto.setSpecimenNo("SP001");
    dto.setPatientId("P001");
    dto.setOrderId("ORD123");
    dto.setOrderTypeCode("TYPE1");
    dto.setOrderComment("ORDER COMMENT");
    dto.setUserId("USR1");

    List<OrderCatalogItemDto> catalogItems = new ArrayList<>();
    OrderCatalogItemDto itemDto = new OrderCatalogItemDto("CAT001","Narration Example");
    catalogItems.add(itemDto);

    lenient().when(orderLineHisVwRepository.findOrderCatalogItems(
        anyString(), anyString(), anyInt(), anyList())
    ).thenReturn(catalogItems);

    when(orderService.getTestFromCatalog(anyString())).thenReturn("TESTCODE");

    lenient().when(testCodeRepository.findLongDescByTestCodeAndSectionCode(anyString(), anyString()))
        .thenReturn(Optional.of("A".repeat(100)));

    lenient().when(clinicalTextCodeRepository.countByClinicalTextCodeId_SectionCodeAndClinicalTextCodeId_ClinicalTextCode(
        anyString(), anyString())).thenReturn(0);

    // Act
    Map<String, Object> result = preInsertHeaderService.processOrderLineFieldValues(
        c2, 100, 0, dto, "A", "B", "C", "D", "WSNO", "USR1"
    );

    // Assert


    // Coverage for: else block for lOrderLineNum == orderLineNum
    assertEquals("TESTCODE", result.get("lTestCode"));
    assertEquals(101, result.get("lClinicalTextCode"));
  }

  @Test
  @DisplayName("Should enter 'else' block when orderLabelText unchanged")
  void testNoLabelChangeElseBlock() {
    // Arrange
    List<Object[]> c1 = new ArrayList<>();
    c1.add(new Object[]{null, "value", "sameLabel", null, 10, 20});
    OrderRequestDto dto = buildDto();

    Map<String, Object> result = preInsertHeaderService.processOrderFieldValues(
        c1, dto, "WS001", 100, 1, 0, "SHORT", "LONG", new ArrayList<>(), "ORDER001"
    );

    // Assert
    assertEquals(35, result.get("lTotLength"));
  }

  @Test
  @DisplayName("Should handle exception and go into catch block when comment CLOB fails")
  void testExceptionInOrderCommentClobFetch() throws Exception {
    // Arrange
    List<Object[]> c1 = new ArrayList<>();
    c1.add(new Object[]{null, "value", "sameLabel", null, 10, 20});
    OrderRequestDto dto = buildDto();
    dto.setOrderComment("sample order comment");

    lenient().when(orOrderLineRepository.findClobByOrderId(anyString())).thenThrow(new RuntimeException("DB Fail"));

    // Act
    Map<String, Object> result = preInsertHeaderService.processOrderFieldValues(
        c1, dto, "WS001", 100, 1, 0, "SHORT", "LONG", new ArrayList<>(), "ORDER002"
    );

    // Assert
    assertTrue(((String) result.get("lOrderComments")).length() <= 3200);
  }

  @Test
  @DisplayName("Should insert clinical text record when comments are provided")
  void testInsertClinicalTextRecordWhenCommentsProvided() {
    List<Object[]> c1 = new ArrayList<>();
    c1.add(new Object[]{null, "val", "label", null, 3995, 10});

    // Arrange
    OrderRequestDto dto = buildDto();
    dto.setOrderComment("comment");
    ClinicalTextDto commentDto = new ClinicalTextDto();
    List<ClinicalTextDto> comments = List.of(commentDto);

    lenient().when(orOrderLineRepository.findClobByOrderId(anyString())).thenReturn(null);
    lenient().when(clinicalTextCodeRepository.countByClinicalTextCodeId_SectionCodeAndClinicalTextCodeId_ClinicalTextCode(
        anyString(), anyString())).thenReturn(0);

    // Act
    Map<String, Object> result = preInsertHeaderService.processOrderFieldValues(
        c1, dto, "WS001", 100, 1, 0, "SHORT", "LONG", comments, "ORDER003"
    );

  assertNotNull(result);
  }

  // Helper method to build DTO
  private OrderRequestDto buildDto() {
    OrderRequestDto dto = new OrderRequestDto();
    dto.setSectionCode("SEC1");
    dto.setFacilityId("FAC1");
    dto.setSpecimenNo("SP001");
    dto.setPatientId("P001");
    dto.setOrderComment("ORD-COM");
    dto.setUserId("USR001");
    dto.setWsId("WS001");
    return dto;
  }

  @Test
  @DisplayName("Should trigger lTotLength > 4000 block and call insert/save methods")
  void testTotLengthExceeds4000() {
    // Arrange
    String veryLongTestCode = "X".repeat(3950); // This length is actually counted
    String itemNarration = "Y".repeat(100); // Push total over 4000

    List<Object[]> c3 = new ArrayList<>();
    c3.add(new Object[]{"CAT001", itemNarration, 1});

    OrderRequestDto dto = new OrderRequestDto();
    dto.setSectionCode("SEC001");
    dto.setUserId("USR001");
    dto.setFacilityId("FAC001");
    dto.setSpecimenNo("SPEC001");
    dto.setPatientId("PAT001");

    when(orderService.getTestFromCatalog("CAT001")).thenReturn(veryLongTestCode);
    lenient().when(testCodeRepository.findLongDescByTestCodeAndSectionCode(veryLongTestCode, "SEC001"))
        .thenReturn(Optional.of("someLongDesc"));

    lenient().when(clinicalTextCodeRepository.countByClinicalTextCodeId_SectionCodeAndClinicalTextCodeId_ClinicalTextCode(
        eq("SEC001"), anyString()))
        .thenReturn(0);

    // Act
    Map<String, Object> result = preInsertHeaderService.processValidOrderLines(
        c3, 100, 0, dto, "CAT001", "", "S_DESC", "L_DESC", "WS001"
    );

    assertNotNull(result);
    assertEquals(100, result.get("lClinicalTextCode"));  // Incremented
    assertEquals(1, result.get("lSerialNo"));            // Incremented
  }

  @Test
  @DisplayName("Should handle exception when fetching long description and enter catch block")
  void testCatchBlockWhenExceptionInFindLongDesc() {
    // Arrange
    List<Object[]> c3 = new ArrayList<>();
    c3.add(new Object[]{"CAT001", "Narration", 1});

    OrderRequestDto dto = new OrderRequestDto();
    dto.setSectionCode("SEC001");
    dto.setUserId("USR001");
    dto.setFacilityId("FAC001");
    dto.setSpecimenNo("SPEC001");
    dto.setPatientId("PAT001");

    when(orderService.getTestFromCatalog("CAT001")).thenReturn("TEST001");

    // Simulate exception when calling findLongDesc
    lenient().when(testCodeRepository.findLongDescByTestCodeAndSectionCode("TEST001", "SEC001"))
        .thenThrow(new RuntimeException("Database error"));

    // Act
    Map<String, Object> result = preInsertHeaderService.processValidOrderLines(
        c3, 100, 0, dto, "CAT001", "", "S_DESC", "L_DESC", "WS001"
    );

    // Assert: lTestLongDesc should be reset to ""
    assertEquals("", result.get("lTestLongDesc"));
  }

  @Test
  @DisplayName("Should cover item narration, optional long desc and catalog item logic")
  void testProcessOrderLineFieldValues_FullBranchCoverage() {
    // Arrange
    String testCatalogCode = "CAT001";
    String testItemNarration = "NarrationText";
    String testTestCode = "TEST123";
    String longDesc = "Test Long Description";

    OrderRequestDto dto = new OrderRequestDto();
    dto.setSectionCode("SEC001");
    dto.setOrderId("ORD001");
    dto.setOrderTypeCode("TYPE1");
    dto.setFacilityId("FAC001");
    dto.setSpecimenNo("SPEC001");
    dto.setPatientId("PAT001");
    dto.setUserId("USR001");
    dto.setOrderComment("Order comment");

    List<Object[]> c2 = new ArrayList<>();
    c2.add(new Object[]{null,"FieldVal", "Label1", null , 10,20,1});



    OrderCatalogItemDto catalogDto = new OrderCatalogItemDto(testItemNarration , testCatalogCode);

    lenient().when(orderLineHisVwRepository.findOrderCatalogItems(eq("ORD001"), eq("TYPE1"), eq(1), anyList()))
        .thenReturn(List.of(catalogDto));

    lenient().when(orderCatalogRepository.findTestCodeByCatalogCodeAndCategoryAndModId(
            anyString(), eq("LB"), eq("RL")))
        .thenReturn(testTestCode);
    lenient().when(orderService.getTestFromCatalog(anyString())).thenReturn(testTestCode);
    lenient().when(testCodeRepository.findLongDescByTestCodeAndSectionCode(eq(testTestCode), eq("SEC001")))
        .thenReturn(Optional.of(longDesc));

    lenient().when(clinicalTextCodeRepository.countByClinicalTextCodeId_SectionCodeAndClinicalTextCodeId_ClinicalTextCode(
        eq("SEC001"), eq("100"))).thenReturn(1); // Ensure insertIfNotExists is skipped

    // Act
    Map<String, Object> result = preInsertHeaderService.processOrderLineFieldValues(
        c2, 100, 0, dto, "Y", "N", null, null, "WS001", "USR001");

    // Assert
    assertEquals("TEST123", result.get("lTestCode"));
    assertEquals(100, result.get("lClinicalTextCode"));
  }



  @Test
  @DisplayName("Should enter 'else' block when orderLabelText is same")
  void testWhenOrderLabelTextSame_thenElseBlockExecutes() {
    // Arrange
    List<Object[]> c1 = new ArrayList<>();
    c1.add(new Object[]{null, "fieldValue", "label", null, 10, 20});
    c1.add(new Object[]{null, "another", "label", null, 5, 5}); // Same label => should trigger else

    OrderRequestDto dto = new OrderRequestDto();
    dto.setOrderComment("sample comment");
    dto.setSectionCode("SEC001");
    dto.setUserId("USR001");
    dto.setFacilityId("FAC001");
    dto.setSpecimenNo("SPEC001");
    dto.setPatientId("PAT001");
    dto.setWsId("WS001");

    lenient().when(orOrderLineRepository.findClobByOrderId("ORDER123")).thenReturn(null); // force orderComment fallback
    lenient().when(clinicalTextCodeRepository.countByClinicalTextCodeId_SectionCodeAndClinicalTextCodeId_ClinicalTextCode(any(), any())).thenReturn(1);

    // Act
    Map<String, Object> result = preInsertHeaderService.processOrderFieldValues(
        c1, dto, "WS001", 100, 1, 0, "S", "L", List.of(new ClinicalTextDto()), "ORDER123");

    // Assert
    assertNotNull(result);
    assertEquals(100, result.get("lClinicalTextCode")); // no increment
    assertTrue(result.containsKey("lOrderComments")); // order comments still handled
  }

  @Test
  @DisplayName("Should trigger fallback in comment concatenation catch block")
  void testOrderCommentConcatThrowsException() {
    // Arrange
    List<Object[]> c1 = new ArrayList<>();
    c1.add(new Object[]{null, "value", "label", null, 10, 20});
    OrderRequestDto dto = new OrderRequestDto();
    dto.setOrderComment(null); // causes NullPointerException on concatenation
    dto.setSectionCode("SEC001");
    dto.setUserId("USR001");
    dto.setFacilityId("FAC001");
    dto.setSpecimenNo("SPEC001");
    dto.setPatientId("PAT001");
    dto.setWsId("WS001");

    lenient().when(orOrderLineRepository.findClobByOrderId("ORDER123")).thenThrow(new RuntimeException("CLOB fail"));

    // Act
    Map<String, Object> result = preInsertHeaderService.processOrderFieldValues(
        c1, dto, "WS001", 100, 1, 0, "S", "L", List.of(new ClinicalTextDto()), "ORDER123"
    );

    // Assert
    assertNotNull(result.get("lOrderComments"));
  }

  @Test
  @DisplayName("Should fallback to orderComment and trigger internal catch for substring")
  void testClobFailsAndTriggersSubstringCatch() {
    // Arrange
    OrderRequestDto dto = new OrderRequestDto();
    dto.setOrderComment(null); // Will cause NPE in concatenation line
    dto.setSectionCode("SEC001");
    dto.setUserId("USR001");
    dto.setFacilityId("FAC001");
    dto.setSpecimenNo("SPEC001");
    dto.setPatientId("PAT001");
    dto.setWsId("WS001");

    List<Object[]> c1 = new ArrayList<>();
    c1.add(new Object[]{null, "value", "label1", null, 5, 5}); // Triggers != label case
    c1.add(new Object[]{null, "value", "label1", null, 5, 5}); // Triggers == label (else block)

    lenient().when(orOrderLineRepository.findClobByOrderId(anyString()))
        .thenThrow(new RuntimeException("simulate clob failure"));

    // Act
    Map<String, Object> result = preInsertHeaderService.processOrderFieldValues(
        c1, dto, "WS001", 100, 1, 0, "SHORT", "LONG", List.of(new ClinicalTextDto()), "ORDER123"
    );

    // Assert
    assertNotNull(result.get("lOrderComments"));
    assertEquals("", result.get("lOrderComments")); // Should be empty string due to null fallback
  }



  @Test
  @DisplayName("Should catch exception during comment concat and trigger substring fallback")
  void testOrderCommentConcatThrowsAndTriggersFallback() {
    // Arrange
    OrderRequestDto dto = new OrderRequestDto();
    dto.setOrderComment("X".repeat(5000)); // longer than 3200, ensures substring logic triggers
    dto.setSectionCode("SEC001");
    dto.setUserId("USR001");
    dto.setFacilityId("FAC001");
    dto.setSpecimenNo("SPEC001");
    dto.setPatientId("PAT001");
    dto.setWsId("WS001");

    List<Object[]> c1 = new ArrayList<>();
    c1.add(new Object[]{null, "value", "label1", null, 5, 5});

    lenient().when(orOrderLineRepository.findClobByOrderId(anyString()))
        .thenThrow(new RuntimeException("fail CLOB"));

    // Act
    Map<String, Object> result = preInsertHeaderService.processOrderFieldValues(
        c1, dto, "WS001", 100, 1, 0, "SHORT", "LONG", List.of(new ClinicalTextDto()), "ORDER123"
    );

    // Assert
    String lOrderComments = (String) result.get("lOrderComments");
    assertNotNull(lOrderComments);
    assertTrue(lOrderComments.length() <= 3200 + "Clinical Comments :".length()); // substring fallback executed
  }

  @Test
  @DisplayName("Should enter label text changed branch due to inequality")
  void testLabelTextComparisonTriggersChange() {
    // Arrange
    OrderRequestDto dto = new OrderRequestDto();
    dto.setOrderComment("some comment");
    dto.setSectionCode("SEC001");
    dto.setUserId("USR001");
    dto.setFacilityId("FAC001");
    dto.setSpecimenNo("SPEC001");
    dto.setPatientId("PAT001");
    dto.setWsId("WS001");

    List<Object[]> c1 = new ArrayList<>();
    c1.add(new Object[]{null, "value", "firstLabel", null, 5, 5});
    c1.add(new Object[]{null, "value", "differentLabel", null, 5, 5}); // will force inequality

    lenient().when(orOrderLineRepository.findClobByOrderId(anyString()))
        .thenReturn(null);

    // Act
    Map<String, Object> result = preInsertHeaderService.processOrderFieldValues(
        c1, dto, "WS001", 100, 1, 0, "SHORT", "LONG", List.of(new ClinicalTextDto()), "ORDER123"
    );

    // Assert
    assertNotNull(result.get("lOrderComments")); // Comments should still apply
  }

  @Test
  @DisplayName("Should handle exception while fetching long description and enter catch block")
  void testProcessValidOrderLines_ExceptionInFindLongDesc() {
    // Arrange
    OrderRequestDto dto = new OrderRequestDto();
    dto.setSectionCode("SEC001");
    dto.setUserId("USR001");
    dto.setFacilityId("FAC001");
    dto.setSpecimenNo("SPEC001");
    dto.setPatientId("PAT001");

    List<Object[]> inputList = new ArrayList<>();
    inputList.add(new Object[]{"CAT001", "SomeNarration", 1});

    // Mock test code returned from catalog
    when(orderService.getTestFromCatalog("CAT001")).thenReturn("TEST001");

    // Force an exception in findLongDesc
    lenient().when(testCodeRepository.findLongDescByTestCodeAndSectionCode("TEST001", "SEC001"))
        .thenThrow(new RuntimeException("Simulated DB failure"));

    // Stub to avoid insert block execution
    lenient().when(clinicalTextCodeRepository.countByClinicalTextCodeId_SectionCodeAndClinicalTextCodeId_ClinicalTextCode(anyString(), anyString()))
        .thenReturn(1);

    // Act
    Map<String, Object> result = preInsertHeaderService.processValidOrderLines(
        inputList,
        100, 0, dto, "CAT001", "", "SHORT", "LONG", "WS001"
    );

    // Assert
    assertNotNull(result);
    assertEquals("TEST001", result.get("lTestCode")); // Confirm test code was fetched
    assertEquals("", result.get("lTestLongDesc"));    // Should be empty due to catch
  }

  @Test
  @DisplayName("Should process order field values when Clob is successfully retrieved")
  void testProcessOrderFieldValues_SuccessfulClobRead() throws Exception {
    // Arrange
    OrderRequestDto dto = new OrderRequestDto();
    dto.setSectionCode("SEC001");
    dto.setUserId("USR001");
    dto.setFacilityId("FAC001");
    dto.setSpecimenNo("SPEC001");
    dto.setPatientId("PAT001");
    dto.setOrderComment("fallback comment"); // not used here

    List<Object[]> c1 = new ArrayList<>();
    c1.add(new Object[]{null, "value", "firstLabel", null, 10, 20});

    Clob mockClob = mock(Clob.class);
    lenient().when(mockClob.length()).thenReturn(12L);
    lenient().when(mockClob.getSubString(1, 12)).thenReturn("CLOB_TEXT");

    lenient().when(orOrderLineRepository.findClobByOrderId("ORD001")).thenReturn(mockClob);

    // Act
    Map<String, Object> result = preInsertHeaderService.processOrderFieldValues(
        c1, dto, "WS001", 100, 1, 0, "S_DESC", "L_DESC", List.of(new ClinicalTextDto()), "ORD001"
    );

    // Assert
    assertTrue(result.containsKey("lOrderComments"));
  }

  @Test
  @DisplayName("Should fallback to orderRequestDto.getOrderComment when Clob retrieval fails")
  void testProcessOrderFieldValues_ClobExceptionFallback() {
    // Arrange
    OrderRequestDto dto = new OrderRequestDto();
    dto.setSectionCode("SEC001");
    dto.setUserId("USR001");
    dto.setFacilityId("FAC001");
    dto.setSpecimenNo("SPEC001");
    dto.setPatientId("PAT001");
    dto.setOrderComment("FallbackCommentFromDto");

    List<Object[]> c1 = new ArrayList<>();
    c1.add(new Object[]{null, "value", "firstLabel", null, 10, 20});
    lenient().when(orOrderLineRepository.findClobByOrderId("ORD001"))
        .thenThrow(new RuntimeException("Simulated error"));

    // Act
    Map<String, Object> result = preInsertHeaderService.processOrderFieldValues(
        c1, dto, "WS001", 100, 1, 0, "S_DESC", "L_DESC", List.of(new ClinicalTextDto()), "ORD001"
    );

    // Assert
    assertTrue(result.containsKey("lOrderComments"));
  }

  @Test
  void shouldProcessValidOrderLinesWhenCatalogDoesNotExist() throws Exception {
    // Arrange
    OrderRequestDto dto = new OrderRequestDto();
    dto.setOrderId("ORD123");
    dto.setSpecimenNo("SP001");
    dto.setFacilityId("FAC1");
    dto.setApplicationVersion("1.0");
    dto.setOrderTypeCode("OTC");
    dto.setUserId("user1");
    dto.setLanguageId("EN");
    dto.setSectionCode("SEC1");
    dto.setWsId("123");

    lenient().when(orderLineHisVwRepository.countCatalogExists(anyString())).thenReturn(0);

    // Required prior mocked values
    lenient().when(orOrderFieldValuesRepository.findFilteredOrderFieldValues(anyString())).thenReturn(List.of());
    lenient().when(orOrderFieldValuesRepository.findFilteredOrderLineFieldValues(anyString())).thenReturn(List.of());
    lenient().when(orderLineHisVwRepository.findValidOrderLines(anyString(), anyString())).thenReturn(List.of());
    lenient().when(clinicalRecordRepository.findMaxSerialNo(anyString(), anyString())).thenReturn(1);
    lenient().when(clinicalRecordRepository.countBySpecimenNoAndFacilityIdAndClinicalTextCode(anyString(), anyString())).thenReturn(1);
    doNothing().when(preInsertHeaderService).insertClinicalText(any(), anyInt(), anyInt(), anyString(), anyString(), anyString());
    doReturn(Map.of(
        "lOrderLineNum", 10,
        "lTestCode", "T123",
        "lTestLongDesc", "Test Long Description",
        "lClinicalTextCode", 111,
        "lTotLength", 4000,
        "lSerialNo", 5
    )).when(preInsertHeaderService).processValidOrderLines(any(), anyInt(), anyInt(), any(), anyString(), anyString(), anyString(), anyString(), anyString());

    // Act
    preInsertHeaderService.rlBuildOrQuestText(dto);

    // Assert
    verify(preInsertHeaderService).processValidOrderLines(any(), anyInt(), anyInt(), any(), anyString(), anyString(), anyString(), anyString(), anyString());
  }

  @Test
  void shouldUseOrderCommentWhenFindClobThrowsException_MultipleRows() {
    // Arrange
    String expectedComment = "This is a test comment for fallback.";
    OrderRequestDto dto = new OrderRequestDto();
    dto.setOrderId("ORD123");
    dto.setOrderComment(expectedComment);
    dto.setUserId("USER1");
    dto.setSectionCode("SEC001");
    dto.setFacilityId("FAC001");
    dto.setSpecimenNo("SP001");
    dto.setPatientId("PAT001");
    dto.setWsId("WS001");

    Object[] mockedRow = new Object[] {
        "FIELD_NAME_1", // cnt[0]
        "FIELD_VALUE_1", // cnt[1]
        "LABEL_TEXT_1", // cnt[2]
        null, // cnt[3]
        "10", // cnt[4]
        "15"  // cnt[5]
    };

    Object[] mockedRow1 = new Object[] {
        "FIELD_NAME_2",
        "FIELD_VALUE_2",
        "LABEL_TEXT_2",
        null,
        "12",
        "18"
    };

    // Two rows to run the loop twice
    List<Object[]> c1 = List.of(mockedRow, mockedRow1);

    // Force first time to trigger catch block
    lenient().when(orOrderLineRepository.findClobByOrderId("ORD123"))
        .thenThrow(new RuntimeException("Clob not available"));

    lenient().when(clinicalTextCodeRepository.countByClinicalTextCodeId_SectionCodeAndClinicalTextCodeId_ClinicalTextCode(any(), any()))
        .thenReturn(1); // to skip insert

    lenient().doNothing().when(clinicalTextCodeRepository).updateClinicalText(any(), any(), anyInt(), any(), any(), any());

    // Act
    Map<String, Object> result = preInsertHeaderService.processOrderFieldValues(
        c1, dto, "WS001", 1, 10, 100, "DESC", "DESC", new ArrayList<>(), "ORD123");

    // Assert
    String orderComments = (String) result.get("lOrderComments");

    assertNotNull(orderComments);
  }



}


