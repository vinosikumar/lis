package com.order.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.emlis.common.constant.CommonVariables;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.order.constant.Variables;
import com.order.dto.*;
import com.order.exception.BusinessException;
import com.order.service.OrderService;
import com.order.service.PreInsertHeaderService;
import com.order.service.impl.OrderServiceImpl;

import java.io.IOException;

import java.text.ParseException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;


@WebMvcTest(OrderController.class)
@ExtendWith(SpringExtension.class)
@DisabledInAotMode
class OrderControllerTest {
  @Autowired
  private OrderController orderController;

  @MockBean
  private OrderService orderService;

  @MockBean
  private PreInsertHeaderService preInsertHeaderService;

  @Autowired
  private MockMvc mockMvc;

  @Mock
  private ObjectMapper objectMapper;

  /**
   * Test {@link OrderController#getFilteredCategories(String, String, String)}.
   * <p>
   * Method under test:
   * {@link OrderController#getFilteredCategories(String, String, String)}
   */
  @Test
  @DisplayName("Test getFilteredCategories(String, String, String)")
  void testGetFilteredCategories() throws Exception {
    // Arrange
    when(orderService.getFilteredCategories(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any()))
        .thenReturn(null);
    MockHttpServletRequestBuilder requestBuilder = get("/api/order/categoryFields/{facilityId}/{sectionCode}/{languageId}", "42", "Section Code", "en");

    // Act and Assert
    MockMvcBuilders.standaloneSetup(orderController)
        .build()
        .perform(requestBuilder)
        .andExpect(status().isOk());
  }


  /**
   * Test {@link OrderController#getTestCodes(String, String, String, String)}.
   * <p>
   * Method under test:
   * {@link OrderController#getTestCodes(String, String, String, String)}
   */
  @Test
  @DisplayName("Test getTestCodes(String, String, String, String)")
  void testGetTestCodes() throws Exception {
    // Arrange
    when(orderService.getTestCodes(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
        Mockito.<String>any())).thenReturn(null);
    MockHttpServletRequestBuilder requestBuilder = get(
        "/api/order/referredTests/{facilityId}/{sectionCode}/{languageId}/{performSiteCode}", "42", "Section Code",
        "en", "Perform Site Code");

    // Act and Assert
    MockMvcBuilders.standaloneSetup(orderController)
        .build()
        .perform(requestBuilder)
        .andExpect(status().isOk());
  }

  /**
   * Test
   * {@link OrderController#formInit(String, String, String, String, String)}.
   * <p>
   * Method under test:
   * {@link OrderController#formInit(String, String, String, String, String)}
   */
  @Test
  @DisplayName("Test formInit(String, String, String, String, String)")
  void testFormInit() throws Exception {
    // Arrange
    when(orderService.formInit(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
        Mockito.<String>any(), Mockito.<Boolean>any(), Mockito.<String>any(), Mockito.<String>any())).thenReturn(null);
    MockHttpServletRequestBuilder requestBuilder = get(
        "/api/order/form-init/{specimenNo}/{facilityId}/{languageId}/{applicationVersion}/{callingForm}", "Specimen No",
        "42", "en", "1.0.2", "Calling Form");

    // Act and Assert
    MockMvcBuilders.standaloneSetup(orderController)
        .build()
        .perform(requestBuilder)
        .andExpect(status().isOk());
  }

  /**
   * Test
   * {@link OrderController#specimenUnitLogonValidation(String, String, String, String, String, String)}.
   * <p>
   * Method under test:
   * {@link OrderController#specimenUnitLogonValidation(String, String, String, String, String, String)}
   */
  @Test
  @DisplayName("Test specimenUnitLogonValidation(String, String, String, String, String, String)")
  void testSpecimenUnitLogonValidation() throws Exception {
    // Arrange
    when(orderService.specimenUnitLogonValidation(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
        Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),Mockito.<String>any())).thenReturn(null);
    MockHttpServletRequestBuilder requestBuilder = get("/api/order/specimen-unit-logon-validation")
        .param("applicationVersion", "foo")
        .param("calledFromSpecimenNoOrClose", "foo")
        .param("callingForm", "foo")
        .param("facilityId", "foo")
        .param("languageId", "foo")
        .param("specimenNo", "foo");

    // Act and Assert
    MockMvcBuilders.standaloneSetup(orderController)
        .build()
        .perform(requestBuilder)
        .andExpect(status().isOk());
  }

  /**
   * Test
   * {@link OrderController#populateFromSMListItemLang(String, String, String, String)}.
   * <p>
   * Method under test:
   * {@link OrderController#populateFromSMListItemLang(String, String, String, String)}
   */
  @Test
  @DisplayName("Test populateFromSMListItemLang(String, String, String, String)")
  void testPopulateFromSMListItemLang() throws Exception {
    // Arrange
    when(orderService.populateFromSMListItemLang(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
        Mockito.<String>any())).thenReturn("jane.doe@example.org");
    MockHttpServletRequestBuilder requestBuilder = get("/api/order/list-item/{functionId}/{languageId}/{listElementValue}/{item}", "42", "en", "42", "Item");

    // Act and Assert
    MockMvcBuilders.standaloneSetup(orderController)
        .build()
        .perform(requestBuilder)
        .andExpect(status().isOk())
        .andExpect(content().contentType("text/plain;charset=ISO-8859-1"))
        .andExpect(content().string("jane.doe@example.org"));
  }

  /**
   * Test
   * {@link OrderController#getHospitalOrders(String, String, String, String, String, String, int, int, String, String, String, String)}.
   * <ul>
   *   <li>When {@code Perform Site Code}.</li>
   * </ul>
   * <p>
   * Method under test:
   * {@link OrderController#getHospitalOrders(String, String, String, String, String, String, int, int, String, String, String, String)}
   */
  @DisplayName("Test getHospitalOrders - performSiteCode set")
  @Test
  void testGetHospitalOrders_whenPerformSiteCode() throws IOException, InterruptedException {
    // Arrange
    OrderService orderService = mock(OrderService.class);
    PreInsertHeaderService preInsertHeaderService = mock(PreInsertHeaderService.class);

    OrderController orderController = new OrderController(orderService, preInsertHeaderService);

    String orderTypeCode = "Order Type Code";
    String facilityId = "42";
    String applicationVersion = "1.0.2";
    String sectionCode = "Section Code";
    String userId = "42";
    String performSiteCode = "Perform Site Code";
    int page = 1;
    int size = 3;
    String sort = "Sort";
    String searchKeyword = "SearchKeyword";
    String priorityValue = "42";
    String languageId = "en";

    Pageable pageable = PageRequest.of(page, size, Sort.by("Sort"));
    Map<String, Object> mockResponse = new HashMap<>();
    mockResponse.put("total", 1);
    mockResponse.put("data", List.of("order1"));

    when(orderService.hospitalOrders(
        eq(orderTypeCode),
        eq(facilityId),
        eq(applicationVersion),
        eq(sectionCode),
        eq(userId),
        eq(performSiteCode),
        eq(searchKeyword),
        eq(priorityValue),
        any(Pageable.class),
        eq(languageId)
    )).thenReturn(mockResponse);

    // Act
    ResponseEntity<Map<String, Object>> response = orderController.getHospitalOrders(
        orderTypeCode, facilityId, applicationVersion, sectionCode, userId, performSiteCode,
        page, size, sort, searchKeyword, priorityValue, languageId
    );

    // Assert
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(mockResponse, response.getBody());
  }


  /**
   * Test
   * {@link OrderController#fetchRegistrationDetailsThroughHospitalOrder(String, String, String, String, String, String, String, String, Boolean)}.
   * <ul>
   *   <li>When {@code Specimen No}.</li>
   * </ul>
   * <p>
   * Method under test:
   * {@link OrderController#fetchRegistrationDetailsThroughHospitalOrder(String, String, String, String, String, String, String, String, Boolean)}
   */
  @Test
  @DisplayName("Test fetchRegistrationDetailsThroughHospitalOrder() when valid specimenNo and ack = false")
  void testFetchRegistrationDetailsThroughHospitalOrder_whenValidSpecimenNo() throws IOException, InterruptedException {
    // Arrange
    OrderService mockOrderService = mock(OrderService.class);
    PreInsertHeaderService mockPreInsertHeaderService = mock(PreInsertHeaderService.class);

    OrderController controller = new OrderController(mockOrderService, mockPreInsertHeaderService);

    String facilityId = "42";
    String specimenNo = "12345"; // Valid numeric string
    String orderId = "98765"; // Valid numeric string
    String languageId = "en";
    String orderTypeCode = "Order Type Code";
    String applicationVersion = "1.0.2";
    String sectionCode = "Section Code";
    String userId = "user42";
    String wsNo = CommonVariables.DEFAULT_WS_NO;
    Boolean ack = false;

    Map<String, Object> mockResponse = new HashMap<>();
    mockResponse.put("status", "success");

    when(mockOrderService.fetchRegistrationDetailsThroughHospitalOrder(
        eq(Long.parseLong(specimenNo)),
        eq(orderId),
        eq(languageId),
        eq(orderTypeCode),
        eq(applicationVersion),
        eq(facilityId),
        eq(sectionCode),
        eq(false),
        eq(userId),
            eq(wsNo)
    )).thenReturn(mockResponse);

    // Act
    ResponseEntity<Map<String, Object>> response = controller.fetchRegistrationDetailsThroughHospitalOrder(
        facilityId, specimenNo, orderId, languageId, orderTypeCode,
        applicationVersion, sectionCode, userId, ack, wsNo
    );

    // Assert
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(mockResponse, response.getBody());
  }

  @Test
  @DisplayName("fetchRegistrationDetailsThroughHospitalOrder should use populateSpecimenDetailsForAck when ack is true")
  void testFetchRegistrationDetailsThroughHospitalOrder_whenAckTrue() throws Exception {
    // Arrange
    Map<String, Object> mockResponse = new HashMap<>();
    mockResponse.put("status", "success");


    when(orderService.populateSpecimenDetailsForAck(
        eq("42"), eq(12345L), eq("en"), eq("1.0.2"), eq("98765")
    )).thenReturn(mockResponse);

    // Act
    ResponseEntity<Map<String, Object>> response = orderController.fetchRegistrationDetailsThroughHospitalOrder(
        "42", "12345", "98765", "en", "Order Type Code", "1.0.2", "Section Code", "user42", true, CommonVariables.DEFAULT_WS_NO
    );

    // Assert
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(mockResponse, response.getBody());
    verify(orderService).populateSpecimenDetailsForAck(
        eq("42"), eq(12345L), eq("en"), eq("1.0.2"), eq("98765")
    );
  }

  /**
   * Test
   * {@link OrderController#updateNextSpecimenNo(String, String, String, boolean)}.
   * <p>
   * Method under test:
   * {@link OrderController#updateNextSpecimenNo(String, String, String, boolean)}
   */
  @Test
  @DisplayName("Test updateNextSpecimenNo(String, String, String, boolean)")
  void testUpdateNextSpecimenNo() throws Exception {
    // Arrange
    doNothing().when(orderService)
        .updateNextSpecimenNo(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), anyBoolean());
    MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.put(
        "/api/order/updateNexSpecimen/{specimenNo}/{facilityId}/{sectionCode}/{flag}", "Specimen No", "42",
        "Section Code", true);

    // Act and Assert
    MockMvcBuilders.standaloneSetup(orderController)
        .build()
        .perform(requestBuilder)
        .andExpect(status().isOk());
  }

  /**
   * Test {@link OrderController#checkCancelCodeForSuspend()}.
   * <p>
   * Method under test: {@link OrderController#checkCancelCodeForSuspend()}
   */
  @Test
  @DisplayName("Test checkCancelCodeForSuspend()")
  void testCheckCancelCodeForSuspend() throws Exception {
    // Arrange
    when(orderService.checkCancelCodeForSuspend()).thenReturn(null);
    MockHttpServletRequestBuilder requestBuilder = get("/api/order/checkCancelCode");

    // Act and Assert
    MockMvcBuilders.standaloneSetup(orderController)
        .build()
        .perform(requestBuilder)
        .andExpect(status().isOk());
  }

  /**
   * Test
   * {@link OrderController#getSourceDescription(String, String, String, String, String)}.
   * <p>
   * Method under test:
   * {@link OrderController#getSourceDescription(String, String, String, String, String)}
   */
  @Test
  @DisplayName("Test getSourceDescription(String, String, String, String, String)")
  void testGetSourceDescription() throws Exception {
    // Arrange
    when(orderService.getSourceDescription(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
        Mockito.<String>any(), Mockito.<String>any())).thenReturn(null);
    MockHttpServletRequestBuilder requestBuilder = get(
        "/api/order/source-description/{sourceType}/{sourceCode}/{episodeType}/{languageId}/{facilityId}",
        "Source Type", "Source Code", "Episode Type", "en", "42");

    // Act and Assert
    MockMvcBuilders.standaloneSetup(orderController)
        .build()
        .perform(requestBuilder)
        .andExpect(status().isOk());
  }

  /**
   * Test
   * {@link OrderController#searchOrders(String, String, String, String, int, int)}.
   * <ul>
   *   <li>Then throw {@link IllegalArgumentException}.</li>
   * </ul>
   * <p>
   * Method under test:
   * {@link OrderController#searchOrders(String, String, String, String, int, int)}
   */
  @Test
  @DisplayName("Test searchOrders(String, String, String, String, int, int); then throw IllegalArgumentException")
  void testSearchOrders_thenThrowIllegalArgumentException() {
    //   Diffblue Cover was unable to create a Spring-specific test for this Spring method.

    // Arrange, Act and Assert
    assertThrows(IllegalArgumentException.class,
        () -> (new OrderController(mock(OrderServiceImpl.class), mock(PreInsertHeaderService.class))).searchOrders("42",
            "Doctor Name", "Priority", "42", -1, 3));
    assertThrows(IllegalArgumentException.class,
        () -> (new OrderController(mock(OrderServiceImpl.class), mock(PreInsertHeaderService.class))).searchOrders("42",
            "Doctor Name", "Priority", "42", 1, 0));
  }

  /**
   * Test {@link OrderController#getSpecimenGenerateYn(String, String, String)}.
   * <p>
   * Method under test:
   * {@link OrderController#getSpecimenGenerateYn(String, String, String)}
   */
  @Test
  @DisplayName("Test getSpecimenGenerateYn(String, String, String)")
  void testGetSpecimenGenerateYn() throws Exception {
    // Arrange
    when(orderService.getSpecimenGenerateYn(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any()))
        .thenReturn(null);
    MockHttpServletRequestBuilder requestBuilder = get("/api/order/generateYn/{facilityId}/{sectionCode}/{applicationVersion}", "42", "Section Code", "1.0.2");

    // Act and Assert
    MockMvcBuilders.standaloneSetup(orderController)
        .build()
        .perform(requestBuilder)
        .andExpect(status().isOk());
  }

  /**
   * Test {@link OrderController#checkIfAccessionExists(String)}.
   * <p>
   * Method under test: {@link OrderController#checkIfAccessionExists(String)}
   */
  @Test
  @DisplayName("Test checkIfAccessionExists(String)")
  void testCheckIfAccessionExists() throws Exception {
    // Arrange
    when(orderService.checkIfAccessionExists(Mockito.<String>any())).thenReturn("Check If Accession Exists");
    MockHttpServletRequestBuilder requestBuilder = get("/api/order/check-accession/{specimenNo}",
        "Specimen No");

    // Act and Assert
    MockMvcBuilders.standaloneSetup(orderController)
        .build()
        .perform(requestBuilder)
        .andExpect(status().isOk())
        .andExpect(content().contentType("text/plain;charset=ISO-8859-1"))
        .andExpect(content().string("Check If Accession Exists"));
  }

  /**
   * Test {@link OrderController#getOrderTypeCode(String)}.
   * <p>
   * Method under test: {@link OrderController#getOrderTypeCode(String)}
   */
  @Test
  @DisplayName("Test getOrderTypeCode(String)")
  void testGetOrderTypeCode() throws Exception {
    // Arrange
    when(orderService.getOrderTypeCode(Mockito.<String>any())).thenReturn(null);
    MockHttpServletRequestBuilder requestBuilder = get("/api/order/getSectionDescriptionAndOrderTypeCode/{sectionCode}", "Section Code");

    // Act and Assert
    MockMvcBuilders.standaloneSetup(orderController)
        .build()
        .perform(requestBuilder)
        .andExpect(status().isOk());
  }

  /**
   * Test
   * {@link OrderController#formInitForInvestigation(String, String, String, String)}.
   * <ul>
   *   <li>When {@code Specimen No}.</li>
   * </ul>
   * <p>
   * Method under test:
   * {@link OrderController#formInitForInvestigation(String, String, String, String)}
   */
  @Test
  @DisplayName("Test formInitForInvestigation with valid specimenNo")
  void testFormInitForInvestigation_whenSpecimenNo() throws IOException, InterruptedException {
    // Given
    OrderService mockOrderService = mock(OrderService.class);
    PreInsertHeaderService mockPreInsertHeaderService = mock(PreInsertHeaderService.class);

    Map<String, Object> mockResult = new HashMap<>();
    mockResult.put("status", "success");

    when(mockOrderService.formInitForInvestigation(
        eq("Specimen No"), eq("42"), eq("en"), eq("1.0.2"), eq(false)))
        .thenReturn(mockResult);

    OrderController orderController = new OrderController(mockOrderService, mockPreInsertHeaderService);

    // When
    ResponseEntity<Map<String, Object>> response = orderController.formInitForInvestigation(
        "Specimen No", "42", "en", "1.0.2");

    // Then
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertNotNull(response.getBody());
    assertEquals("success", response.getBody().get("status"));
  }

  @Test
  @DisplayName("formInitForInvestigation should handle 'null' string as null")
  void testFormInitForInvestigation_whenSpecimenNoIsNullString() throws Exception {
    // Arrange
    Map<String, Object> mockResponse = new HashMap<>();
    mockResponse.put("status", "success");

    when(orderService.formInitForInvestigation(
        isNull(), eq("42"), eq("en"), eq("1.0.2"), eq(false)
    )).thenReturn(mockResponse);

    // Act
    ResponseEntity<Map<String, Object>> response = orderController.formInitForInvestigation(
        "null", "42", "en", "1.0.2"
    );

    // Assert
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(mockResponse, response.getBody());
  }

  @Test
  @DisplayName("formInitForInvestigation should throw when facilityId is null or blank")
  void testFormInitForInvestigation_whenFacilityIdInvalid_shouldThrow() {
    assertThrows(IllegalArgumentException.class, () ->
        orderController.formInitForInvestigation("specimenNo", null, "en", "1.0.2")
    );
    assertThrows(IllegalArgumentException.class, () ->
        orderController.formInitForInvestigation("specimenNo", "", "en", "1.0.2")
    );
  }

  @Test
  @DisplayName("formInitForInvestigation should throw when languageId is null or blank")
  void testFormInitForInvestigation_whenLanguageIdInvalid_shouldThrow() {
    assertThrows(IllegalArgumentException.class, () ->
        orderController.formInitForInvestigation("specimenNo", "42", null, "1.0.2")
    );
    assertThrows(IllegalArgumentException.class, () ->
        orderController.formInitForInvestigation("specimenNo", "42", "", "1.0.2")
    );
  }

  @Test
  @DisplayName("formInitForInvestigation should throw when applicationVersion is null or blank")
  void testFormInitForInvestigation_whenApplicationVersionInvalid_shouldThrow() {
    assertThrows(IllegalArgumentException.class, () ->
        orderController.formInitForInvestigation("specimenNo", "42", "en", null)
    );
    assertThrows(IllegalArgumentException.class, () ->
        orderController.formInitForInvestigation("specimenNo", "42", "en", "")
    );
  }

  /**
   * Test
   * {@link OrderController#getOrderDataForInvestigation(String, Long, String, String, String, String)}.
   * <ul>
   *   <li>When one.</li>
   * </ul>
   * <p>
   * Method under test:
   * {@link OrderController#getOrderDataForInvestigation(String, Long, String, String, String, String)}
   */
  @Test
  @DisplayName("Test getOrderDataForInvestigation with valid inputs")
  void testGetOrderDataForInvestigation_whenValid() throws Exception {
    // Arrange
    String facilityId = "HOSP1";
    Long specimenNo = 123456L;
    String languageId = "en";
    String applicationVersion = "1.0.0";
    String orderId = "ORD123";
    String orderTypeCode = "LAB";

    Map<String, Object> expectedResponse = new HashMap<>();
    expectedResponse.put("status", "SUCCESS");

    Mockito.when(orderService.validateOrderIdInvestigation(
        Mockito.eq(facilityId),
        Mockito.eq(specimenNo),
        Mockito.eq(orderId),
        Mockito.eq(languageId),
        Mockito.eq(orderTypeCode),
        Mockito.eq(applicationVersion),
        Mockito.anyBoolean()
    )).thenReturn(expectedResponse);

    // Act
    Map<String, Object> actualResponse = orderController.getOrderDataForInvestigation(
        facilityId, specimenNo, languageId, applicationVersion, orderId, orderTypeCode);

    // Assert
    assertNotNull(actualResponse);
    assertEquals("SUCCESS", actualResponse.get("status"));
  }

  @Test
  @DisplayName("getOrderDataForInvestigation should throw when facilityId is null or blank")
  void testGetOrderDataForInvestigation_whenFacilityIdInvalid_shouldThrow() {
    assertThrows(IllegalArgumentException.class, () ->
        orderController.getOrderDataForInvestigation(null, 12345L, "en", "1.0.2", "orderId", "orderTypeCode")
    );
    assertThrows(IllegalArgumentException.class, () ->
        orderController.getOrderDataForInvestigation("", 12345L, "en", "1.0.2", "orderId", "orderTypeCode")
    );
  }

  @Test
  @DisplayName("getOrderDataForInvestigation should throw when languageId is null or blank")
  void testGetOrderDataForInvestigation_whenLanguageIdInvalid_shouldThrow() {
    assertThrows(IllegalArgumentException.class, () ->
        orderController.getOrderDataForInvestigation("42", 12345L, null, "1.0.2", "orderId", "orderTypeCode")
    );
    assertThrows(IllegalArgumentException.class, () ->
        orderController.getOrderDataForInvestigation("42", 12345L, "", "1.0.2", "orderId", "orderTypeCode")
    );
  }

  @Test
  @DisplayName("getOrderDataForInvestigation should throw when applicationVersion is null or blank")
  void testGetOrderDataForInvestigation_whenApplicationVersionInvalid_shouldThrow() {
    assertThrows(IllegalArgumentException.class, () ->
        orderController.getOrderDataForInvestigation("42", 12345L, "en", null, "orderId", "orderTypeCode")
    );
    assertThrows(IllegalArgumentException.class, () ->
        orderController.getOrderDataForInvestigation("42", 12345L, "en", "", "orderId", "orderTypeCode")
    );
  }

  @Test
  @DisplayName("getOrderDataForInvestigation should throw when orderId is null or blank")
  void testGetOrderDataForInvestigation_whenOrderIdInvalid_shouldThrow() {
    assertThrows(IllegalArgumentException.class, () ->
        orderController.getOrderDataForInvestigation("42", 12345L, "en", "1.0.2", null, "orderTypeCode")
    );
    assertThrows(IllegalArgumentException.class, () ->
        orderController.getOrderDataForInvestigation("42", 12345L, "en", "1.0.2", "", "orderTypeCode")
    );
  }

  @Test
  @DisplayName("getOrderDataForInvestigation should throw when orderTypeCode is null or blank")
  void testGetOrderDataForInvestigation_whenOrderTypeCodeInvalid_shouldThrow() {
    assertThrows(IllegalArgumentException.class, () ->
        orderController.getOrderDataForInvestigation("42", 12345L, "en", "1.0.2", "orderId", null)
    );
    assertThrows(IllegalArgumentException.class, () ->
        orderController.getOrderDataForInvestigation("42", 12345L, "en", "1.0.2", "orderId", "")
    );
  }

  /**
   * Test {@link OrderController#getSectionInd(String)}.
   * <p>
   * Method under test: {@link OrderController#getSectionInd(String)}
   */
  @Test
  @DisplayName("Test getSectionInd(String)")
  void testGetSectionInd() throws Exception {
    // Arrange
    when(orderService.getSectionInd(Mockito.<String>any())).thenReturn("Section Ind");
    MockHttpServletRequestBuilder requestBuilder = get("/api/order/getSectionInd")
        .param("sectionCode", "foo");

    // Act and Assert
    MockMvcBuilders.standaloneSetup(orderController)
        .build()
        .perform(requestBuilder)
        .andExpect(status().isOk())
        .andExpect(content().contentType("text/plain;charset=ISO-8859-1"))
        .andExpect(content().string("Section Ind"));
  }

  /**
   * Test
   * {@link OrderController#getOrderClinicalHistory(String, Long, String, String, String)}.
   * <ul>
   *   <li>When one.</li>
   * </ul>
   * <p>
   * Method under test:
   * {@link OrderController#getOrderClinicalHistory(String, Long, String, String, String)}
   */
  @Test
  void testGetOrderClinicalHistory_Success() throws Exception {
    Map<String, Object> mockResponse = Map.of("result", "clinical data");

    when(orderService.populateClinicalHistory(anyString(), anyLong(), anyString(), anyString(), anyString()))
        .thenReturn(mockResponse);

    mockMvc.perform(get("/api/order/previousSpecimenHistory")
            .param("patientId", "P123")
            .param("specimenNo", "1001")
            .param("facilityId", "F001")
            .param("languageId", "EN")
            .param("sectionCode", "LAB"))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.result").value("clinical data"));
  }

  @Test
  @DisplayName("getOrderClinicalHistory should throw when specimenNo is null")
  void testGetOrderClinicalHistory_whenSpecimenNoNull_shouldThrow() {
    String patientId = "P123";
    Long specimenNo = null;
    String facilityId = "F001";
    String languageId = "EN";
    String sectionCode = "LAB";

    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
        orderController.getOrderClinicalHistory(patientId, specimenNo, facilityId, languageId, sectionCode)
    );

    assertEquals("Specimen number cannot be null.", exception.getMessage());
  }


  /**
   * Test
   * {@link OrderController#getClinicalHistoryCodeAndDescription(String, String)}.
   * <ul>
   *   <li>Then StatusCode return {@link HttpStatus}.</li>
   * </ul>
   * <p>
   * Method under test:
   * {@link OrderController#getClinicalHistoryCodeAndDescription(String, String)}
   */
  @Test
  @DisplayName("Test getClinicalHistoryCodeAndDescription(String, String); then StatusCode return HttpStatus")
  void testGetClinicalHistoryCodeAndDescription_thenStatusCodeReturnHttpStatus() {
    //   Diffblue Cover was unable to create a Spring-specific test for this Spring method.

    // Arrange
    OrderServiceImpl orderService = mock(OrderServiceImpl.class);
    when(orderService.getClinicalHistoryCodeAndDescription(Mockito.<String>any(), Mockito.<String>any()))
        .thenReturn(null);

    // Act
    ResponseEntity<List<Map<String, Object>>> actualClinicalHistoryCodeAndDescription = (new OrderController(
        orderService, mock(PreInsertHeaderService.class))).getClinicalHistoryCodeAndDescription("Specimen No", "42");

    // Assert
    verify(orderService).getClinicalHistoryCodeAndDescription(eq("Specimen No"), eq("42"));
    HttpStatusCode statusCode = actualClinicalHistoryCodeAndDescription.getStatusCode();
    assertTrue(statusCode instanceof HttpStatus);
    assertNull(actualClinicalHistoryCodeAndDescription.getBody());
    assertEquals(200, actualClinicalHistoryCodeAndDescription.getStatusCodeValue());
    assertEquals(HttpStatus.OK, statusCode);
    assertFalse(actualClinicalHistoryCodeAndDescription.hasBody());
    assertTrue(actualClinicalHistoryCodeAndDescription.getHeaders().isEmpty());
  }

  /**
   * Test
   * {@link OrderController#getClinicalHistoryCodeAndDescription(String, String)}.
   * <ul>
   *   <li>Then throw {@link IllegalArgumentException}.</li>
   * </ul>
   * <p>
   * Method under test:
   * {@link OrderController#getClinicalHistoryCodeAndDescription(String, String)}
   */
  @Test
  @DisplayName("Test getClinicalHistoryCodeAndDescription(String, String); then throw IllegalArgumentException")
  void testGetClinicalHistoryCodeAndDescription_thenThrowIllegalArgumentException() {
    //   Diffblue Cover was unable to create a Spring-specific test for this Spring method.

    // Arrange, Act and Assert
    assertThrows(IllegalArgumentException.class,
        () -> (new OrderController(mock(OrderServiceImpl.class), mock(PreInsertHeaderService.class)))
            .getClinicalHistoryCodeAndDescription(null, "42"));
    assertThrows(IllegalArgumentException.class,
        () -> (new OrderController(mock(OrderServiceImpl.class), mock(PreInsertHeaderService.class)))
            .getClinicalHistoryCodeAndDescription("Specimen No", null));
  }

  /**
   * Test
   * {@link OrderController#getClinicalHistoryCodeAndDescription(String, String)}.
   * <ul>
   *   <li>When empty string.</li>
   * </ul>
   * <p>
   * Method under test:
   * {@link OrderController#getClinicalHistoryCodeAndDescription(String, String)}
   */
  @Test
  @DisplayName("Test getClinicalHistoryCodeAndDescription(String, String); when empty string")
  void testGetClinicalHistoryCodeAndDescription_whenEmptyString() {
    //   Diffblue Cover was unable to create a Spring-specific test for this Spring method.

    // Arrange, Act and Assert
    assertThrows(IllegalArgumentException.class,
        () -> (new OrderController(mock(OrderServiceImpl.class), mock(PreInsertHeaderService.class)))
            .getClinicalHistoryCodeAndDescription("", "42"));
  }

  /**
   * Test
   * {@link OrderController#getTestDetails(String, String, String, String, String, String)}.
   * <p>
   * Method under test:
   * {@link OrderController#getTestDetails(String, String, String, String, String, String)}
   */
  @Test
  @DisplayName("Test getTestDetails(String, String, String, String, String, String)")
  void testGetTestDetails() throws Exception {
    // Arrange
    when(orderService.fetchTestDetails(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
        Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any())).thenReturn(null);
    MockHttpServletRequestBuilder requestBuilder = get(
        "/api/order/testDetails/{orderId}/{orderTypeCode}/{sectionCode}/{languageId}/{facilityId}/{applicationVersion"
            + "}",
        "42", "Order Type Code", "Section Code", "en", "42", "1.0.2");

    // Act and Assert
    MockMvcBuilders.standaloneSetup(orderController)
        .build()
        .perform(requestBuilder)
        .andExpect(status().isOk());
  }

  /**
   * Test {@link OrderController#getlocaiton(String, String, String)}.
   * <p>
   * Method under test:
   * {@link OrderController#getlocaiton(String, String, String)}
   */
  @Test
  @DisplayName("Test getlocaiton(String, String, String)")
  void testGetlocaiton() throws Exception {
    // Arrange
    when(orderService.getLocationAccessType(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any()))
        .thenReturn("Location Access Type");
    MockHttpServletRequestBuilder requestBuilder = get("/api/order/getNdLocation/{facilityId}/{sectionCode}/{userId}", "42", "Section Code", "42");

    // Act and Assert
    MockMvcBuilders.standaloneSetup(orderController)
        .build()
        .perform(requestBuilder)
        .andExpect(status().isOk())
        .andExpect(content().contentType("text/plain;charset=ISO-8859-1"))
        .andExpect(content().string("Location Access Type"));
  }

  /**
   * Test
   * {@link OrderController#formInitAck(String, String, String, String, String)}.
   * <p>
   * Method under test:
   * {@link OrderController#formInitAck(String, String, String, String, String)}
   */
  @Test
  @DisplayName("Test formInitAck(String, String, String, String, String)")
  void testFormInitAck() throws Exception {
    // Arrange
    when(orderService.formInit(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
        Mockito.<String>any(), Mockito.<Boolean>any(), Mockito.<String>any(),Mockito.<String>any())).thenReturn(null);
    MockHttpServletRequestBuilder requestBuilder = get(
        "/api/order/form-init-ack/{specimenNo}/{facilityId}/{languageId}/{applicationVersion}/{callingForm}",
        "Specimen No", "42", "en", "1.0.2", "Calling Form");

    // Act and Assert
    MockMvcBuilders.standaloneSetup(orderController)
        .build()
        .perform(requestBuilder)
        .andExpect(status().isOk());
  }

  /**
   * Test
   * {@link OrderController#getDeptInstructions(String, String, String, int)}.
   * <p>
   * Method under test:
   * {@link OrderController#getDeptInstructions(String, String, String, int)}
   */
  @Test
  @DisplayName("Test getDeptInstructions(String, String, String, int)")
  void testGetDeptInstructions() throws Exception {
    // Arrange
    when(orderService.processDeptInstructions(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
        anyInt())).thenReturn(null);
    MockHttpServletRequestBuilder requestBuilder = get(
        "/api/order/dept-instructions/{orderId}/{testCode}/{sectionCode}/{orderLineNo}", "42", "Test Code",
        "Section Code", 2);

    // Act and Assert
    MockMvcBuilders.standaloneSetup(orderController)
        .build()
        .perform(requestBuilder)
        .andExpect(status().isOk());
  }

  @Test
  @DisplayName("Unit test: getDeptInstructions throws IllegalArgumentException for negative orderLineNo")
  void testGetDeptInstructions_directCall_shouldThrowException() {
    assertThrows(IllegalArgumentException.class, () -> {
      orderController.getDeptInstructions("42", "Test Code", "Section Code", -1);
    });
  }


  /**
   * Test {@link OrderController#populateOrderTests(Map)}.
   * <p>
   * Method under test: {@link OrderController#populateOrderTests(Map)}
   */
  @Test
  void testPopulateOrderTests_Success() throws Exception {
    Map<String, String> requestBody = Map.of(
        "orderId", "order123",
        "orderTypeCode", "typeA",
        "sectionCode", "sec1",
        "languageId", "en",
        "facilityId", "fac1",
        "applicationVersion", "1.0"
    );

    List<Map<String, Object>> mockResponse = List.of(
        Map.of("testCode", "T1", "testName", "Test 1"),
        Map.of("testCode", "T2", "testName", "Test 2")
    );

    when(orderService.populateOrderTests(
        eq("order123"),
        eq("typeA"),
        eq("sec1"),
        eq("en"),
        eq("fac1"),
        eq("1.0")
    )).thenReturn(mockResponse);
    ObjectMapper objectMapper = new ObjectMapper();
    mockMvc.perform(post("/api/order/populate-order-tests")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(requestBody)))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$[0].testCode").value("T1"))
        .andExpect(jsonPath("$[1].testName").value("Test 2"));

    verify(orderService, times(1)).populateOrderTests(
        "order123", "typeA", "sec1", "en", "fac1", "1.0");
  }

  /**
   * Test {@link OrderController#getUserIds(String, String, String)}.
   * <p>
   * Method under test: {@link OrderController#getUserIds(String, String, String)}
   */
  @Test
  @DisplayName("Test getUserIds(String, String, String)")
  void testGetUserIds() throws Exception {
    // Arrange
    when(orderService.getAssignToUsers(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any()))
        .thenReturn(null);
    MockHttpServletRequestBuilder requestBuilder = get("/api/order/UsersList/{facilityId}/{sectionCode}/{applicationVersion}", "42", "Section Code", "1.0.2");

    // Act and Assert
    MockMvcBuilders.standaloneSetup(orderController)
        .build()
        .perform(requestBuilder)
        .andExpect(status().isOk());
  }

  /**
   * Test {@link OrderController#getClinicalTextCodeAndDesc(String, String)}.
   * <p>
   * Method under test:
   * {@link OrderController#getClinicalTextCodeAndDesc(String, String)}
   */
  @Test
  @DisplayName("Test getClinicalTextCodeAndDesc(String, String)")
  void testGetClinicalTextCodeAndDesc() throws Exception {
    // Arrange
    when(orderService.getClinicalTextCodeAndDescription(Mockito.<String>any(), Mockito.<String>any())).thenReturn(null);
    MockHttpServletRequestBuilder requestBuilder = get("/api/order/clinicalHistory/{sectionCode}/{languageId}", "Section Code", "en");

    // Act and Assert
    MockMvcBuilders.standaloneSetup(orderController)
        .build()
        .perform(requestBuilder)
        .andExpect(status().isOk());
  }

  /**
   * Test {@link OrderController#getCommentsDescription(String, String)}.
   * <p>
   * Method under test:
   * {@link OrderController#getCommentsDescription(String, String)}
   */
  @Test
  @DisplayName("Test getCommentsDescription(String, String)")
  void testGetCommentsDescription() throws Exception {
    // Arrange
    when(orderService.getClinicalComments(Mockito.<String>any(), Mockito.<String>any())).thenReturn(null);
    MockHttpServletRequestBuilder requestBuilder = get("/api/order/clinicalComments/{sectionCode}/{languageId}", "Section Code", "en");

    // Act and Assert
    MockMvcBuilders.standaloneSetup(orderController)
        .build()
        .perform(requestBuilder)
        .andExpect(status().isOk());
  }

  /**
   * Test
   * {@link OrderController#getOrderData(Long, String, String, String, String, String)}.
   * <p>
   * Method under test:
   * {@link OrderController#getOrderData(Long, String, String, String, String, String)}
   */
  @Test
  @DisplayName("Test getOrderData(Long, String, String, String, String, String)")
  void testGetOrderData() throws Exception {
    // Arrange
    when(orderService.validateOrderId(Mockito.<String>any(), Mockito.<Long>any(), Mockito.<String>any(),
        Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<Boolean>any(), any())).thenReturn(null);
    MockHttpServletRequestBuilder requestBuilder = get("/api/order/validate-orderId/{facilityId}/{specimenNo}/{languageId}/{applicationVersion}/{orderId}/"
            + "{orderTypeCode}/{workStationNo}", "42", 1L, "en", "1.0.2", "42", "Order Type Code", "123");

    // Act and Assert
    MockMvcBuilders.standaloneSetup(orderController)
        .build()
        .perform(requestBuilder)
        .andExpect(status().isOk());
  }

  /**
   * Test
   * {@link OrderController#getOrderDataAck(Long, String, String, String, String, String)}.
   * <p>
   * Method under test:
   * {@link OrderController#getOrderDataAck(Long, String, String, String, String, String)}
   */
  @Test
  @DisplayName("Test getOrderDataAck(Long, String, String, String, String, String)")
  void testGetOrderDataAck() throws Exception {
    // Arrange
    when(orderService.validateOrderId(Mockito.<String>any(), Mockito.<Long>any(), Mockito.<String>any(),
        Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<Boolean>any(), any())).thenReturn(null);
    MockHttpServletRequestBuilder requestBuilder = get("/api/order/validate-orderId-ack/{facilityId}/{specimenNo}/{languageId}/{applicationVersion}/{orderId"
            + "}/{orderTypeCode}/{workStationNo}", "42", 1L, "en", "1.0.2", "42", "Order Type Code", "123");

    // Act and Assert
    MockMvcBuilders.standaloneSetup(orderController)
        .build()
        .perform(requestBuilder)
        .andExpect(status().isOk());
  }

  @Test
  void testGetOrderListByEncounter_Success() throws Exception {
    // Prepare mock response
    Map<String, Object> mockResponse = Map.of(
        "totalElements", 2,
        "content", new String[]{"order1", "order2"}
    );

    // Mock the service call with any Pageable matching expected args
    when(orderService.getOrderListByEncounter(
        eq("patient1"),
        eq("facility1"),
        eq("Y"),
        eq("N"),
        eq("1.0"),
        eq("OTC"),
        any() // Pageable - will verify below
    )).thenAnswer(invocation -> {
      // Verify Pageable params if needed
      Object pageableObj = invocation.getArgument(6);
      // You can cast and verify if needed here
      return mockResponse;
    });

    mockMvc.perform(get("/api/order/orderListByEncounter/{patientId}/{facilityId}/{regPossBeforeCollYn}/{regPossBeforeDispYn}/{applicationVersion}/{orderTypeCode}/{page}/{size}/{sort}",
            "patient1", "facility1", "Y", "N", "1.0", "OTC", 0, 10, "orderDate,desc")
            .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.totalElements").value(2))
        .andExpect(jsonPath("$.content[0]").value("order1"))
        .andExpect(jsonPath("$.content[1]").value("order2"));

    verify(orderService, times(1)).getOrderListByEncounter(
        eq("patient1"),
        eq("facility1"),
        eq("Y"),
        eq("N"),
        eq("1.0"),
        eq("OTC"),
        any()
    );
  }

  @Test
  void testGetCurrentSpecimenHistory() {
    List<Map<String, Object>> expectedHistory =
        List.of(Map.of("getOrderClinicalHistoryResponse", "getOrderClinicalHistoryResponse"));

    when(orderService.getOrderClinicalHistory(anyLong(), anyString(), anyString(), anyString()))
        .thenReturn(expectedHistory);

    ResponseEntity<List<Map<String, Object>>> result = orderController.getCurrentSpecimenHistory(
        1L, "patientId", "languageId", "sectionCode");

    Assertions.assertEquals(ResponseEntity.ok(expectedHistory), result);
  }

  @Test
  void testGetCurrentSpecimenHistory_whenSpecimenNoIsNull_shouldThrowException() {
    IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
      orderController.getCurrentSpecimenHistory(
          null, "patientId", "languageId", "sectionCode");
    });

    Assertions.assertEquals("Specimen number cannot be null.", exception.getMessage());
  }


  @Test
  void testGetClinicalTextCodeDescAndText() {
    List<Map<String, String>> expectedList =
        List.of(Map.of("getClinicalTextCodeDescAndTextResponse", "getClinicalTextCodeDescAndTextResponse"));

    when(orderService.getClinicalTextCodeDescAndText(anyString(), anyString())).thenReturn(expectedList);

    ResponseEntity<List<Map<String, String>>> result =
        orderController.getClinicalTextCodeDescAndText("sectionCode", "languageId");

    Assertions.assertEquals(ResponseEntity.ok(expectedList), result);
  }


  @Test
  void testGetOrderDetails() throws IOException, InterruptedException {
    Map<String, Object> expectedMap = Map.of("getOrderDetailsToInvestionTabResponse", "getOrderDetailsToInvestionTabResponse");

    when(orderService.getOrderDetailsToInvestionTab(
        anyLong(), anyString(), anyString(), anyString(), anyString(), anyString(), anyBoolean()))
        .thenReturn(expectedMap);

    ResponseEntity<Map<String, Object>> result = orderController.getOrderDetails(
        1L, "facilityId", "orderId", "applicationVersion", "languageId", "orderTypeCode");

    Assertions.assertEquals(ResponseEntity.ok(expectedMap), result);
  }


  @Test
  void testGetSectionDesc() throws IOException, InterruptedException {
    Map<String, Object> expectedMap = Map.of("getSectionDescResponse", "getSectionDescResponse");
    when(orderService.getSectionDesc(anyString(), anyString())).thenReturn(expectedMap);

    Map<String, Object> result = orderController.getSectionDesc("sectionCode", "facilityId");

    Assertions.assertEquals(expectedMap, result);
  }


  @Test
  void testGetSpecimenLockStatus() throws IOException {
    when(orderService.getSpecimenLockYn(anyString(), anyString())).thenReturn("getSpecimenLockYnResponse");

    ResponseEntity<String> result = orderController.getSpecimenLockStatus("facilityId", "sectionCode");

    Assertions.assertEquals(ResponseEntity.ok("getSpecimenLockYnResponse"), result);
  }

  @Test
  void testGetSpecimenLockStatus_whenFacilityIdIsNull_shouldThrowException() {
    IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
      orderController.getSpecimenLockStatus(null, "sectionCode");
    });

    Assertions.assertEquals("faclityId and Section Code cannot be null", exception.getMessage());
  }



  @Test
  void testPopulateSpecimenDetails() throws IOException, InterruptedException {
    Map<String, Object> expectedMap = Map.of("populateSpecimenDetailsForRequestResponse", "populateSpecimenDetailsForRequestResponse");
    when(orderService.populateSpecimenDetailsForRequest(anyString(), anyLong(), anyString(), anyString()))
        .thenReturn(expectedMap);

    ResponseEntity<Map<String, Object>> result = orderController.populateSpecimenDetails("facilityId", 1L, "languageId", "applicationVersion");

    Assertions.assertEquals(ResponseEntity.ok(expectedMap), result);
  }


  @Test
  void testProcessRequestComment() {
    when(orderService.processRequestComment(anyString(), anyString(), anyString()))
        .thenReturn("processRequestCommentResponse");

    ResponseEntity<String> result = orderController.processRequestComment("requestCommentCode", "sectionCode", "languageId");

    Assertions.assertEquals(ResponseEntity.ok("processRequestCommentResponse"), result);
  }


  @Test
  void testProcessClinicalDesc() {
    ClinicalDescriptionDTO expectedDto = new ClinicalDescriptionDTO("clinicalDescription", "clinicalText");
    when(orderService.checkClinicalDescAndHandleError(anyString(), anyString(), anyString()))
        .thenReturn(expectedDto);

    ResponseEntity<ClinicalDescriptionDTO> result = orderController.processClinicalDesc("clinicalTextCode", "sectionCode", "languageId");

    Assertions.assertEquals(ResponseEntity.ok(expectedDto), result);
  }


  @Test
  void testProcessOrder() {
    when(orderService.processOrder(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyInt(), anyString()))
        .thenReturn("processOrderResponse");

    ResponseEntity<String> result = orderController.processOrder(
        "orderId", "testCode", "orderTestYn", "specimenNo", "patientId", "ndSectionCode", 0, "orderTypeCode");

    Assertions.assertEquals(ResponseEntity.ok("processOrderResponse"), result);
  }


  @Test
  void testCheckSpecimenStatus() {
    when(orderService.checkSpecimenStatus(anyLong(), anyString(), anyString()))
        .thenReturn("checkSpecimenStatusResponse");

    ResponseEntity<String> result = orderController.checkSpecimenStatus(1L, "facilityId", "languageId");

    Assertions.assertEquals(ResponseEntity.ok("checkSpecimenStatusResponse"), result);
  }


  @Test
  void testValidateIntervalTestCode() throws IOException, InterruptedException {
    Map<String, Object> mockResponse = Map.of("validateIntervalTestCodeResponse", "validateIntervalTestCodeResponse");

    when(orderService.validateIntervalTestCode(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString()))
        .thenReturn(mockResponse);

    ResponseEntity<Map<String, Object>> result = orderController.validateIntervalTestCode(
        "testCode", "orderId", "orderTypecode", "languageId", "numericResult", "numericPrefix", "sectionCode"
    );

    Assertions.assertEquals(
        new ResponseEntity<>(mockResponse, HttpStatus.OK),
        result
    );
  }



  @Test
  void testValidateCommentsCode() {
    // Mock service call
    when(orderService.validateCommentsCode(anyString(), any(List.class), anyString(), anyString()))
        .thenReturn(Map.of("validateCommentsCodeResponse", "validateCommentsCodeResponse"));

    // Call controller
    ResponseEntity<Map<String, Object>> result = orderController.validateCommentsCode(
        "orderId",
        List.of(Map.of("orderClinicalComments", "orderClinicalComments")),
        "sectionCode",
        "languageId"
    );

    // Validate response
    Assertions.assertEquals(
        new ResponseEntity<>(Map.of("validateCommentsCodeResponse", "validateCommentsCodeResponse"), HttpStatus.OK),
        result
    );
  }



  @Test
  void testGettingErrorCodeForDuplicationCode() {
    Map<String, Object> expectedResponse = Map.of("validateClinicalTextCodeResponse", "validateClinicalTextCodeResponse");

    List<Map<String, Object>> clinicalComments = List.of(
        Map.of("orderClinicalComments", "orderClinicalComments")
    );

    when(orderService.validateClinicalTextCode(anyString(), any(List.class), anyString(), anyString()))
        .thenReturn(expectedResponse);

    ResponseEntity<Map<String, Object>> result = orderController.gettingErrorCodeForDuplicationCode(
        "orderId", clinicalComments, "sectionCode", "languageId"
    );

    Assertions.assertEquals(ResponseEntity.ok(expectedResponse), result);
  }


  @Test
  void testWhenListChanged() throws IOException, InterruptedException {
    Map<String, Object> expectedResponse = Map.of("whenListChangedResponse", "whenListChangedResponse");

    WhenListChangedDTO requestDTO = new WhenListChangedDTO(
        "episodeType", "orderId", "sourceType", "facilityId", "patientId",
        "visitId", "specimenNo", "applicationVersion", "sectionCode",
        "userId", "ndLocAccessType", "languageId", "episodeId", "wsNo"
    );

    when(orderService.whenListChanged(any(WhenListChangedDTO.class))).thenReturn(expectedResponse);

    ResponseEntity<Map<String, Object>> result = orderController.whenListChanged(requestDTO);

    Assertions.assertEquals(ResponseEntity.ok(expectedResponse), result);
  }



  @Test
  void testBuildOrQuestText() throws IOException, InterruptedException {
    OrderRequestDto dto = new OrderRequestDto(
        "orderId", "specimenNo", "patientId", "sectionCode", "facilityId",
        "orderTypeCode", "orderComment", "userId", "performSiteCode",
        "applicationVersion", "ndLocAccessType", "languageId",
        List.of(new ClinicalTextDto("clinicalTextCode", "clinicalText")),
        "wsNo"
    );

    ResponseEntity<Void> result = orderController.buildOrQuestText(dto);

    verify(preInsertHeaderService).rlBuildOrQuestText(any(OrderRequestDto.class));
    Assertions.assertEquals(ResponseEntity.ok().build(), result);
  }


  @Test
  void testGetOrderComments() {
    Map<String, Object> mockResponse = Map.of("rlBuildOrQuestnTextRegnResponse", "rlBuildOrQuestnTextRegnResponse");

    when(orderService.rlBuildOrQuestnTextRegn(
        anyString(), anyString(), anyString(), anyString(), anyString(), anyString())
    ).thenReturn(mockResponse);

    ResponseEntity<Map<String, Object>> result = orderController.getOrderComments(
        "orderId", "specimenNo", "patientId", "sectionId", "orderTypeCode", "languageId");

    Assertions.assertEquals(ResponseEntity.ok(mockResponse), result);
  }

  @Test
  void testPopulateOrderTestsAck() {
    List<Map<String, Object>> mockResponse = List.of(Map.of("populateOrderTestsAckResponse", "populateOrderTestsAckResponse"));

    when(orderService.populateOrderTestsAck(anyLong(), anyString(), anyString(), anyString()))
        .thenReturn(mockResponse);

    ResponseEntity<List<Map<String, Object>>> result = orderController.populateOrderTestsAck(
        Long.valueOf(1), "sectionCode", "languageId", "orderId");

    Assertions.assertEquals(ResponseEntity.ok(mockResponse), result);
  }


  @Test
  void testValidateClinicalText() throws IOException, InterruptedException {
    Map<String, Object> mockResponse = Map.of("whenValidateItemForClinicalTextResponse", "whenValidateItemForClinicalTextResponse");
    when(orderService.whenValidateItemForClinicalText(anyString(), anyString(), anyString(), anyString(), anyString()))
        .thenReturn(mockResponse);

    ResponseEntity<Map<String, Object>> result = orderController.validateClinicalText("clinicalTextCode", "specimenNo", "facilityId", "languageId", "sectionCode");
    Assertions.assertEquals(ResponseEntity.ok(mockResponse), result);
  }


  @Test
  void testGetPatientClass() throws IOException, InterruptedException {
    Map<String, Object> mockResponse = Map.of("getPatientClassResponse", "getPatientClassResponse");
    when(orderService.getPatientClass(anyString(), anyString(), anyString(), anyString()))
        .thenReturn(mockResponse);

    ResponseEntity<Map<String, Object>> result = orderController.getPatientClass("orderId", "orderTypeCode", "applicationVersion", "facilityId");
    Assertions.assertEquals(ResponseEntity.ok(mockResponse), result);
  }


  @Test
  void testEnableDisableRequestSlip() throws IOException, InterruptedException {
    Map<String, Object> mockResponse = Map.of("enableDisableRequestSlipResponse", "enableDisableRequestSlipResponse");
    when(orderService.enableDisableRequestSlip(anyString(), anyString())).thenReturn(mockResponse);

    ResponseEntity<Map<String, Object>> result = orderController.enableDisableRequestSlip("facilityId", "sectionCode");
    Assertions.assertEquals(ResponseEntity.ok(mockResponse), result);
  }


  @Test
  void testValidateNumericResult() {
    Map<String, Object> mockResponse = Map.of("validateNumResultResponse", "validateNumResultResponse");

    when(orderService.validateNumResult(
        anyString(), anyString(), anyString(), anyString(), anyString(), isNull(), isNull()))
        .thenReturn(mockResponse);

    ResponseEntity<Map<String, Object>> result = orderController.validateNumericResult(
        "testCode", "numericResult", "numericPrefix", "sectionCode", "languageId");

    ResponseEntity<Map<String, Object>> expectedResponse = ResponseEntity.ok(mockResponse);

    Assertions.assertEquals(expectedResponse, result);
  }


//  @Test
//  void testCheckClinicalComment() {
//    orderController.checkClinicalComment(List.of(Map.of("requestCommentCode", "requestCommentCode")), "orderId", "sectionCode", "languageId");
//    verify(orderService).checkClinicalComment(any(List.class), anyString(), anyString(), anyString());
//  }

  @Test
  @DisplayName("getOrderData should throw when languageId is null")
  void testGetOrderData_whenLanguageIdNull_shouldThrow() {
    String facilityId = "QF";
    long specimenNo = 12324232;
    String languageId = null;
    String applicationVersion = "1.0.2";
    String orderId = "42";
    String orderTypeCode = "Order Type Code";

    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
        orderController.getOrderData( specimenNo, languageId, applicationVersion, facilityId ,orderId, orderTypeCode, CommonVariables.DEFAULT_WS_NO)
    );

    assertEquals("Language Id cannot be null or blank.", exception.getMessage());
  }

  @Test
  @DisplayName("getOrderDataAck should throw when specimenNo is null")
  void testGetOrderDataAck_whenSpecimenNoNull_shouldThrow() {
    String facilityId = "QF";
    Long specimenNo = null;
    String languageId = "en";
    String applicationVersion = "1.0.2";
    String orderId = "42";
    String orderTypeCode = "Order Type Code";

    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
        orderController.getOrderDataAck(specimenNo, languageId, applicationVersion, facilityId, orderId, orderTypeCode, CommonVariables.DEFAULT_WS_NO)
    );

    assertEquals("Specimen number cannot be null.", exception.getMessage());
  }

  @Test
  @DisplayName("formInit should handle 'null' string as null")
  void testFormInit_whenSpecimenNoIsNullString() throws Exception {
    // Arrange
    when(orderService.formInit(Mockito.isNull(), Mockito.eq("42"), Mockito.eq("en"),
        Mockito.eq("1.0.2"), Mockito.eq(false), Mockito.eq("Calling Form"),Mockito.<String>any())).thenReturn(null);
    MockHttpServletRequestBuilder requestBuilder = get(
        "/api/order/form-init/{specimenNo}/{facilityId}/{languageId}/{applicationVersion}/{callingForm}", 
        "null", "42", "en", "1.0.2", "Calling Form");

    // Act and Assert
    MockMvcBuilders.standaloneSetup(orderController)
        .build()
        .perform(requestBuilder)
        .andExpect(status().isOk());
  }

  @Test
  @DisplayName("formInitAck should handle 'null' string as null")
  void testFormInitAck_whenSpecimenNoIsNullString() throws Exception {
    // Arrange
    when(orderService.formInit(Mockito.isNull(), Mockito.eq("42"), Mockito.eq("en"),
        Mockito.eq("1.0.2"), Mockito.eq(false), Mockito.eq("Calling Form"),Mockito.<String>any())).thenReturn(null);
    MockHttpServletRequestBuilder requestBuilder = get(
        "/api/order/form-init-ack/{specimenNo}/{facilityId}/{languageId}/{applicationVersion}/{callingForm}",
        "null", "42", "en", "1.0.2", "Calling Form");

    // Act and Assert
    MockMvcBuilders.standaloneSetup(orderController)
        .build()
        .perform(requestBuilder)
        .andExpect(status().isOk());
  }

  @Test
  @DisplayName("getHospitalOrders should throw when page is negative")
  void testGetHospitalOrders_whenPageNegative_shouldThrow() {
    assertThrows(IllegalArgumentException.class, () ->
        orderController.getHospitalOrders(
            "orderTypeCode", "42", "1.0.2", "sectionCode", "userId", "performSiteCode",
            -1, 10, "orderDate,desc", "search", "priority", "en"
        )
    );
  }

  @Test
  @DisplayName("getHospitalOrders should throw when size is zero or negative")
  void testGetHospitalOrders_whenSizeInvalid_shouldThrow() {
    assertThrows(IllegalArgumentException.class, () ->
        orderController.getHospitalOrders(
            "orderTypeCode", "42", "1.0.2", "sectionCode", "userId", "performSiteCode",
            0, 0, "orderDate,desc", "search", "priority", "en"
        )
    );
  }

  @Test
  @DisplayName("getHospitalOrders should handle DESC sort direction")
  void testGetHospitalOrders_whenSortDirectionDesc() throws Exception {
    // Arrange
    Map<String, Object> mockResponse = new HashMap<>();
    mockResponse.put("total", 1);
    mockResponse.put("data", List.of("order1"));

    when(orderService.hospitalOrders(
        anyString(), anyString(), anyString(), anyString(), anyString(), anyString(),
        anyString(), anyString(), any(Pageable.class), anyString()
    )).thenReturn(mockResponse);

    // Act
    ResponseEntity<Map<String, Object>> response = orderController.getHospitalOrders(
        "orderTypeCode", "42", "1.0.2", "sectionCode", "userId", "performSiteCode",
        0, 10, "orderDate,DESC", "search", "priority", "en"
    );

    // Assert
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(mockResponse, response.getBody());
  }

  @Test
  @DisplayName("getHospitalOrders should handle null performSiteCode")
  void testGetHospitalOrders_whenPerformSiteCodeIsNull() throws Exception {
    // Arrange
    Map<String, Object> mockResponse = new HashMap<>();
    mockResponse.put("total", 1);
    mockResponse.put("data", List.of("order1"));

    when(orderService.hospitalOrders(
        anyString(), anyString(), anyString(), anyString(), anyString(), isNull(),
        anyString(), anyString(), any(Pageable.class), anyString()
    )).thenReturn(mockResponse);

    // Act
    ResponseEntity<Map<String, Object>> response = orderController.getHospitalOrders(
        "orderTypeCode", "42", "1.0.2", "sectionCode", "userId", "null",
        0, 10, "orderDate,asc", "search", "priority", "en"
    );

    // Assert
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(mockResponse, response.getBody());
  }

  @Test
  @DisplayName("getHospitalOrders should handle null priorityValue")
  void testGetHospitalOrders_whenPriorityValueIsNull() throws Exception {
    // Arrange
    Map<String, Object> mockResponse = new HashMap<>();
    mockResponse.put("total", 1);
    mockResponse.put("data", List.of("order1"));

    when(orderService.hospitalOrders(
        anyString(), anyString(), anyString(), anyString(), anyString(), anyString(),
        anyString(), eq("A"), any(Pageable.class), anyString()
    )).thenReturn(mockResponse);

    // Act
    ResponseEntity<Map<String, Object>> response = orderController.getHospitalOrders(
        "orderTypeCode", "42", "1.0.2", "sectionCode", "userId", "performSiteCode",
        0, 10, "orderDate,asc", "search", null, "en"
    );

    // Assert
    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(mockResponse, response.getBody());
  }

  @Test
  @DisplayName("getHospitalOrders should throw when searchKeyword contains special characters")
  void testGetHospitalOrders_whenSearchKeywordHasSpecialChars_shouldThrow() {
    assertThrows(BusinessException.class, () ->
        orderController.getHospitalOrders(
            "orderTypeCode", "42", "1.0.2", "sectionCode", "userId", "performSiteCode",
            0, 10, "orderDate,asc", "search@123", "priority", "en"
        )
    );
  }

  @Test
  @DisplayName("getOrderListByEncounter should throw when page is negative")
  void testGetOrderListByEncounter_whenPageNegative_shouldThrow() {
    assertThrows(IllegalArgumentException.class, () ->
        orderController.getOrderListByEncounter(
            "patient1", "facility1", "Y", "N", "1.0", "OTC", -1, 10, "orderDate,desc"
        )
    );
  }

  @Test
  @DisplayName("getOrderListByEncounter should throw when size is zero or negative")
  void testGetOrderListByEncounter_whenSizeInvalid_shouldThrow() {
    assertThrows(IllegalArgumentException.class, () ->
        orderController.getOrderListByEncounter(
            "patient1", "facility1", "Y", "N", "1.0", "OTC", 0, 0, "orderDate,desc"
        )
    );
  }

  @Test
  @DisplayName("getCurrentSpecimenHistory should return no content when history is empty")
  void testGetCurrentSpecimenHistory_whenEmpty_shouldReturnNoContent() {
    // Arrange
    Long specimenNo = 12345L;
    String patientId = "P123";
    String languageId = "en";
    String sectionCode = "LAB";

    when(orderService.getOrderClinicalHistory(
        eq(specimenNo), eq(patientId), eq(languageId), eq(sectionCode)
    )).thenReturn(Collections.emptyList());

    // Act
    ResponseEntity<List<Map<String, Object>>> response = orderController.getCurrentSpecimenHistory(
        specimenNo, patientId, languageId, sectionCode
    );

    // Assert
    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    assertNull(response.getBody());
    verify(orderService).getOrderClinicalHistory(
        eq(specimenNo), eq(patientId), eq(languageId), eq(sectionCode)
    );
  }

  @Test
  @DisplayName("checkDuplicateCommentCodes should call service with all params")
  void testCheckDuplicateCommentCodes_withParams() {
    // Arrange
    List<Map<String, Object>> commentCodes = List.of(
        Map.of("commentCode", "C001", "commentDesc", "Test Desc")
    );
    String orderId = "ORD123";
    String sectionCode = "SEC001";
    String languageId = "EN";

    // Act
    orderController.checkDuplicateCommentCodes(commentCodes, orderId, sectionCode, languageId);

    // Assert
    verify(orderService).checkDuplicateCommentCodes(commentCodes, orderId, sectionCode, languageId);
  }

  @Test
  @DisplayName("checkDuplicateCommentCodes should call service with null params")
  void testCheckDuplicateCommentCodes_withNullParams() {
    // Arrange
    List<Map<String, Object>> commentCodes = List.of(
        Map.of("commentCode", "C002", "commentDesc", "Another Desc")
    );

    // Act
    orderController.checkDuplicateCommentCodes(commentCodes, null, null, null);

    // Assert
    verify(orderService).checkDuplicateCommentCodes(commentCodes, null, null, null);
  }

  @Test
  @DisplayName("checkCommentCodeStatus should call service with all params")
  void testCheckCommentCodeStatus_withParams() {
    // Arrange
    List<Map<String, Object>> commentCodes = List.of(
        Map.of("commentCode", "C005", "commentDesc", "Desc 5")
    );
    String orderId = "ORD789";
    String sectionCode = "SEC789";
    String languageId = "EN";

    // Act
    orderController.checkCommentCodeStatus(commentCodes, orderId, sectionCode, languageId);

    // Assert
    verify(orderService).checkCommentCodeStatus(commentCodes, orderId, sectionCode, languageId);
  }

  @Test
  @DisplayName("checkCommentCodeStatus should call service with null params")
  void testCheckCommentCodeStatus_withNullParams() {
    // Arrange
    List<Map<String, Object>> commentCodes = List.of(
        Map.of("commentCode", "C999", "commentDesc", "No Param Test")
    );

    // Act
    orderController.checkCommentCodeStatus(commentCodes, null, null, null);

    // Assert
    verify(orderService).checkCommentCodeStatus(commentCodes, null, null, null);
  }

  @Test
  @DisplayName("getOrderDataForInvestigation should throw IllegalArgumentException when specimenNo is null")
  void testGetOrderDataForInvestigation_whenSpecimenNoIsNull_shouldThrowException() {
    // Arrange
    String facilityId = "FAC123";
    String languageId = "EN";
    String applicationVersion = "1.0.0";
    String orderId = "ORD001";
    String orderTypeCode = "TYPE001";

    // Act & Assert
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      orderController.getOrderDataForInvestigation(
          facilityId,
          null, // specimenNo is null (to hit the line)
          languageId,
          applicationVersion,
          orderId,
          orderTypeCode
      );
    });

    // Verify the exact exception message
    assertEquals("Specimen number cannot be null.", exception.getMessage());
  }

  @Test
  @DisplayName("getOrderData should throw IllegalArgumentException when specimenNo is null")
  void testGetOrderData_whenSpecimenNoIsNull_shouldThrowException() {
    // Arrange
    String languageId = "EN";
    String applicationVersion = "1.0.0";
    String facilityId = "FAC001";
    String orderId = "ORD001";
    String orderTypeCode = "OTC001";

    // Act & Assert
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
      orderController.getOrderData(
          null, // specimenNo is null
          languageId,
          applicationVersion,
          facilityId,
          orderId,
          orderTypeCode,
          CommonVariables.DEFAULT_WS_NO
      );
    });

    assertEquals("Specimen number cannot be null.", exception.getMessage());
  }



}

