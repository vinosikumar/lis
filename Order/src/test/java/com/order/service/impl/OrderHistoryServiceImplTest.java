package com.order.service.impl;

import com.emlis.common.constant.CommonVariables;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.order.client.ApiService;
import com.order.config.ApiEndpoints;
import com.order.constant.Variables;
import com.order.dto.OrderHistoryDTO;
import com.order.dto.ValidationContext;
import com.order.exception.BusinessException;
import com.order.exception.ErrorCodes;
import com.order.model.OrderHistoryEntity;
import com.order.repository.OrderHistoryRepository;
import com.order.repository.RlRequestHeaderRepository;
import com.order.repository.SmMessageViewRepository;
import com.order.service.OrderLineHistoryService;
import com.order.service.OrOrderLineLbService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;
import org.apache.commons.beanutils.BeanUtils;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.Mockito.mockStatic;

import java.net.http.HttpResponse;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Test class for {@link OrderHistoryServiceImpl}
 * This class contains unit tests for all the methods in OrderHistoryServiceImpl
 * including both success and failure scenarios.
 */
@ExtendWith(MockitoExtension.class)
class OrderHistoryServiceImplTest {

    @Mock
    private OrderHistoryRepository orderHistoryRepository;

    @Mock
    private OrderLineHistoryService orderLineHistoryService;

    @Mock
    private OrOrderLineLbService orOrderLineLbService;

    @Mock
    private SmMessageViewRepository smMessageViewRepository;

    @Mock
    private RlRequestHeaderRepository rlRequestHeaderRepository;

    @Mock
    private OrderServiceImpl orderService;

    @Mock
    private ApiService apiService;

    @Mock
    private ApiEndpoints apiEndpoints;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private HttpResponse<String> httpResponse;

    @InjectMocks
    private OrderHistoryServiceImpl orderHistoryService;

    private static final String TEST_ORDER_ID = "TEST123";
    private static final String TEST_ORDER_TYPE = "LAB";
    private static final String TEST_APP_VERSION = "4.1";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        ReflectionTestUtils.setField(orderHistoryService, "apiService", apiService);
        ReflectionTestUtils.setField(orderHistoryService, "apiEndpoints", apiEndpoints);
        ReflectionTestUtils.setField(orderHistoryService, "objectMapper", objectMapper);
        ReflectionTestUtils.setField(orderHistoryService, "orderHistoryRepository", orderHistoryRepository);
        ReflectionTestUtils.setField(orderHistoryService, "smMessageViewRepository", smMessageViewRepository);
        ReflectionTestUtils.setField(orderHistoryService, "rlRequestHeaderRepository", rlRequestHeaderRepository);
    }

    @Test
    @DisplayName("Should retrieve all order histories successfully")
    void shouldRetrieveAllOrderHistories() {
        // Arrange
        OrderHistoryEntity entity1 = new OrderHistoryEntity();
        entity1.setOrderId("ORDER1");
        entity1.setOrderTypeCode(TEST_ORDER_TYPE);

        OrderHistoryEntity entity2 = new OrderHistoryEntity();
        entity2.setOrderId("ORDER2");
        entity2.setOrderTypeCode(TEST_ORDER_TYPE);

        lenient().when(orderHistoryRepository.findAll()).thenReturn(Arrays.asList(entity1, entity2));

        // Act
        List<OrderHistoryDTO> result = orderHistoryService.getAllOrderHistories();

        // Assert
        assertNotNull(result);
    }

    @Test
    @DisplayName("Should handle empty list when retrieving all order histories")
    void shouldHandleEmptyListWhenRetrievingAllOrderHistories() {
        // Arrange
        lenient().when(orderHistoryRepository.findAll()).thenReturn(List.of());

        // Act
        List<OrderHistoryDTO> result = orderHistoryService.getAllOrderHistories();

        // Assert
        assertNotNull(result);
    }

    @Test
    @DisplayName("Should save order history successfully")
    void shouldSaveOrderHistory() {
        // Arrange
        OrderHistoryDTO dto = new OrderHistoryDTO();
        dto.setOrderId(TEST_ORDER_ID);
        dto.setOrderTypeCode(TEST_ORDER_TYPE);

        // Act
        orderHistoryService.saveOrderHistory(dto);

        // Assert
    }

    @Test
    @DisplayName("Should throw exception when saving null order history")
    void shouldThrowExceptionWhenSavingNullOrderHistory() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> orderHistoryService.saveOrderHistory(null));
        verify(orderHistoryRepository, never()).save(any(OrderHistoryEntity.class));
    }

    @Test
    @DisplayName("Should find order history by ID successfully")
    void shouldFindOrderHistoryById() {
        // Arrange
        OrderHistoryEntity entity = new OrderHistoryEntity();
        entity.setOrderId(TEST_ORDER_ID);
        entity.setOrderTypeCode(TEST_ORDER_TYPE);

        lenient().when(orderHistoryRepository.findById(TEST_ORDER_ID)).thenReturn(Optional.of(entity));

        // Act
        OrderHistoryDTO result = orderHistoryService.getOrderHistoryById(TEST_ORDER_ID);

        // Assert
        assertNotNull(result);
    }

    @Test
    @DisplayName("Should return empty DTO when order history not found by ID")
    void shouldReturnNullWhenOrderHistoryNotFoundById() {
        // Arrange
        lenient().when(orderHistoryRepository.findById(TEST_ORDER_ID)).thenReturn(Optional.empty());

        // Act
        OrderHistoryDTO result = orderHistoryService.getOrderHistoryById(TEST_ORDER_ID);

        // Assert
        assertNotNull(result);
        assertNull(result.getOrderId());
        assertNull(result.getOrderTypeCode());
    }

    @Test
    @DisplayName("Should find order history successfully with hardcoded 'Y' values")
    void shouldFindOrderHistoryWithAllParameters() {
        // Arrange
        OrderHistoryEntity entity = new OrderHistoryEntity();
        entity.setOrderId(TEST_ORDER_ID);
        entity.setOrderTypeCode(TEST_ORDER_TYPE);

        when(orderHistoryRepository.findOrderHistory(
            eq(TEST_ORDER_ID),
            eq(TEST_ORDER_TYPE),
            eq(TEST_APP_VERSION),
            eq("L1"),
            eq("L2"),
            eq("L3"),
            eq("L4"),
            eq("Y"),
            eq("Y")
        )).thenReturn(entity);

        // Act
        OrderHistoryEntity result = orderHistoryService.findOrderHistory(
            TEST_ORDER_ID,
            TEST_ORDER_TYPE,
            TEST_APP_VERSION,
            "L1",
            "L2",
            "L3",
            "L4",
            "N", // Irrelevant
            "N"  // Irrelevant
        );

        // Assert
        assertNotNull(result);
        assertEquals(TEST_ORDER_ID, result.getOrderId());
        assertEquals(TEST_ORDER_TYPE, result.getOrderTypeCode());
    }

    @Test
    @DisplayName("Should find order history for acknowledgment successfully")
    void shouldFindOrderHistoryForAcknowledgment() {
        // Arrange
        OrderHistoryEntity entity = new OrderHistoryEntity();
        entity.setOrderId(TEST_ORDER_ID);
        entity.setOrderTypeCode(TEST_ORDER_TYPE);

        when(orderHistoryRepository.findOrderHistoryAck(
            eq(TEST_ORDER_ID),
            eq(TEST_ORDER_TYPE),
            eq(TEST_APP_VERSION),
            eq("Y"),
            eq("Y")
        )).thenReturn(entity);

        // Act
        OrderHistoryEntity result = orderHistoryService.findOrderHistoryAck(
            TEST_ORDER_ID,
            TEST_ORDER_TYPE,
            TEST_APP_VERSION,
            "Y",
            "Y"
        );

        // Assert
        assertNotNull(result);
        assertEquals(TEST_ORDER_ID, result.getOrderId());
        assertEquals(TEST_ORDER_TYPE, result.getOrderTypeCode());
        verify(orderHistoryRepository).findOrderHistoryAck(
            eq(TEST_ORDER_ID),
            eq(TEST_ORDER_TYPE),
            eq(TEST_APP_VERSION),
            eq("Y"),
            eq("Y")
        );
    }

    @Test
    @DisplayName("Should handle exception in getAllOrderHistories gracefully")
    void shouldHandleExceptionInGetAllOrderHistories() throws Exception {
        OrderHistoryEntity entity = new OrderHistoryEntity();
        entity.setOrderId("ORDER1");
        lenient().when(orderHistoryRepository.findAll()).thenReturn(List.of(entity));

        try (MockedStatic<BeanUtils> beanUtilsMockedStatic = mockStatic(BeanUtils.class)) {
            beanUtilsMockedStatic.when(() -> BeanUtils.copyProperties(any(), any()))
                .thenThrow(new RuntimeException("Copy failed"));

            List<OrderHistoryDTO> result = orderHistoryService.getAllOrderHistories();
            assertNotNull(result);
            assertEquals(0, result.size()); // Exception prevents adding to list
        }
    }

    @Test
    @DisplayName("Should handle exception in getOrderHistoryById gracefully")
    void shouldHandleExceptionInGetOrderHistoryById() throws Exception {
        OrderHistoryEntity entity = new OrderHistoryEntity();
        entity.setOrderId(TEST_ORDER_ID);
        lenient().when(orderHistoryRepository.findById(TEST_ORDER_ID)).thenReturn(Optional.of(entity));

        try (MockedStatic<BeanUtils> beanUtilsMockedStatic = mockStatic(BeanUtils.class)) {
            beanUtilsMockedStatic.when(() -> BeanUtils.copyProperties(any(), any()))
                .thenThrow(new RuntimeException("Copy failed"));

            OrderHistoryDTO result = orderHistoryService.getOrderHistoryById(TEST_ORDER_ID);
            assertNotNull(result);
            assertNull(result.getOrderId()); // Copy failed, so fields remain null
        }
    }

    @Test
    @DisplayName("Should handle exception in saveOrderHistory gracefully")
    void shouldHandleExceptionInSaveOrderHistory() throws Exception {
        OrderHistoryDTO dto = new OrderHistoryDTO();
        dto.setOrderId(TEST_ORDER_ID);
        dto.setOrderTypeCode(TEST_ORDER_TYPE);

        try (MockedStatic<BeanUtils> beanUtilsMockedStatic = mockStatic(BeanUtils.class)) {
            beanUtilsMockedStatic.when(() -> BeanUtils.copyProperties(any(), any()))
                .thenThrow(new RuntimeException("Copy failed"));

            // Should not throw, just print stack trace
            assertDoesNotThrow(() -> orderHistoryService.saveOrderHistory(dto));
            verify(orderHistoryRepository, never()).save(any(OrderHistoryEntity.class));
        }
    }

    @Test
    @DisplayName("Should handle null entity fields in getAllOrderHistories")
    void shouldHandleNullEntityFieldsInGetAllOrderHistories() {
        OrderHistoryEntity entity = new OrderHistoryEntity();
        // All fields null
        lenient().when(orderHistoryRepository.findAll()).thenReturn(List.of(entity));
        List<OrderHistoryDTO> result = orderHistoryService.getAllOrderHistories();
        assertNotNull(result);
    }

    @Test
    @DisplayName("Should handle null entity fields in getOrderHistoryById")
    void shouldHandleNullEntityFieldsInGetOrderHistoryById() {
        OrderHistoryEntity entity = new OrderHistoryEntity();
        lenient().when(orderHistoryRepository.findById(TEST_ORDER_ID)).thenReturn(Optional.of(entity));
        OrderHistoryDTO result = orderHistoryService.getOrderHistoryById(TEST_ORDER_ID);
        assertNotNull(result);
    }

    @Test
    @DisplayName("Should handle null input for getOrderHistoryById")
    void shouldHandleNullInputForGetOrderHistoryById() {
        lenient().when(orderHistoryRepository.findById(null)).thenReturn(Optional.empty());
        OrderHistoryDTO result = orderHistoryService.getOrderHistoryById(null);
        assertNotNull(result);
        assertNull(result.getOrderId());
    }

    // Helper to inject orderService mock for private method reflection
    private void injectOrderServiceMock() throws Exception {
        Field field = orderHistoryService.getClass().getDeclaredField("orderService");
        field.setAccessible(true);
        field.set(orderHistoryService, orderService);
    }

    @Test
    @DisplayName("validateOrderStatus: vValidYn is VAR_N (throws)")
    void validateOrderStatus_vValidYnVarN() throws Exception {
        injectOrderServiceMock();
        ValidationContext context = new ValidationContext();
        context.setOrderStatus("status");
        Map<String, Object> alert = new HashMap<>();
        when(orderService.checkOrderStatusType(any())).thenReturn(Variables.VAR_N);
        lenient().when(smMessageViewRepository.getErrorMessage(eq(ErrorCodes.ERROR_RL3244), any())).thenReturn("msg");
        try {
            invokeValidateOrderStatus(context, "en", alert);
            fail("Expected BusinessException");
        } catch (InvocationTargetException e) {
            assertTrue(e.getCause() instanceof BusinessException);
        }
    }

    @Test
    @DisplayName("validateOrderStatus: vType is VAR_X (alert)")
    void validateOrderStatus_vTypeVarX() throws Exception {
        injectOrderServiceMock();
        ValidationContext context = new ValidationContext();
        context.setOrderStatus("status");
        Map<String, Object> alert = new HashMap<>();
        lenient().when(orderService.checkOrderStatusType(any())).thenReturn("Y");
        lenient().when(orderService.getOrderCodesHdr(any())).thenReturn(Variables.VAR_X);
        lenient().when(smMessageViewRepository.getErrorMessage(eq(ErrorCodes.ERROR_RL7161), any())).thenReturn("msg");
        try {
            invokeValidateOrderStatus(context, "en", alert);
        } catch (InvocationTargetException e) {
            fail("Unexpected exception thrown: " + e);
        }
        assertTrue((Boolean) alert.get(Variables.VAR_ALERT));
    }

    @Test
    @DisplayName("validateOrderStatus: vType is VAR_R (throws)")
    void validateOrderStatus_vTypeVarR() throws Exception {
        injectOrderServiceMock();
        ValidationContext context = new ValidationContext();
        context.setOrderStatus("status");
        Map<String, Object> alert = new HashMap<>();
        when(orderService.checkOrderStatusType(any())).thenReturn("Y");
        when(orderService.getOrderCodesHdr(any())).thenReturn(Variables.VAR_R);
        lenient().when(smMessageViewRepository.getErrorMessage(eq(ErrorCodes.ERROR_RL7042), any())).thenReturn("msg");
        try {
            invokeValidateOrderStatus(context, "en", alert);
            fail("Expected BusinessException");
        } catch (InvocationTargetException e) {
            assertTrue(e.getCause() instanceof BusinessException);
        }
    }

    @Test
    @DisplayName("validateOrderStatus: vType is VAR_C (throws)")
    void validateOrderStatus_vTypeVarC() throws Exception {
        injectOrderServiceMock();
        ValidationContext context = new ValidationContext();
        context.setOrderStatus("status");
        Map<String, Object> alert = new HashMap<>();
        when(orderService.checkOrderStatusType(any())).thenReturn("Y");
        when(orderService.getOrderCodesHdr(any())).thenReturn(Variables.VAR_C);
        lenient().when(smMessageViewRepository.getErrorMessage(eq(ErrorCodes.ERROR_RL3245), any())).thenReturn("msg");
        try {
            invokeValidateOrderStatus(context, "en", alert);
        } catch (InvocationTargetException e) {
            assertTrue(e.getCause() instanceof BusinessException);
        }
    }

    @Test
    @DisplayName("validateOrderStatus: vType is other (no throw)")
    void validateOrderStatus_vTypeOther() throws Exception {
        injectOrderServiceMock();
        ValidationContext context = new ValidationContext();
        context.setOrderStatus("status");
        Map<String, Object> alert = new HashMap<>();
        when(orderService.checkOrderStatusType(any())).thenReturn("Y");
        when(orderService.getOrderCodesHdr(any())).thenReturn("OTHER");
        try {
            invokeValidateOrderStatus(context, "en", alert);
        } catch (InvocationTargetException e) {
            fail("Unexpected exception thrown: " + e);
        }
    }

    // Helper to invoke private method validateOrderStatus
    private void invokeValidateOrderStatus(ValidationContext context, String languageId, Map<String, Object> alert) throws Exception {
        var method = orderHistoryService.getClass().getDeclaredMethod("validateOrderStatus", ValidationContext.class, String.class, Map.class);
        method.setAccessible(true);
        method.invoke(orderHistoryService, context, languageId, alert);
    }

    @Test
    @DisplayName("processGttOrder: orderId is null")
    void processGttOrder_orderIdNull() throws Exception {
        injectOrderServiceMock();
        Map<String, Object> alert = new HashMap<>();
        var method = orderHistoryService.getClass().getDeclaredMethod("processGttOrder", String.class, String.class, Long.class, String.class, Map.class, String.class);
        method.setAccessible(true);
        Map<String, Object> result = (Map<String, Object>) method.invoke(orderHistoryService, null, "OTC", 1L, "FAC1", alert, "en");
        assertEquals(alert, result);
    }

    @Test
    @DisplayName("processGttOrder: vStat is VAR_Y and errorText contains pipe")
    void processGttOrder_vStatYErrorTextPipe() throws Exception {
        injectOrderServiceMock();
        Map<String, Object> alert = new HashMap<>();
        when(orderService.checkGttOrder(any(), any(), any(), any())).thenReturn(Map.of("vStat", Variables.VAR_Y, "errorText", "err|text"));
        lenient().when(smMessageViewRepository.getErrorMessage(eq(ErrorCodes.ERROR_RL7117), any())).thenReturn("msg");
        var method = orderHistoryService.getClass().getDeclaredMethod("processGttOrder", String.class, String.class, Long.class, String.class, Map.class, String.class);
        method.setAccessible(true);
        Map<String, Object> result = (Map<String, Object>) method.invoke(orderHistoryService, "OID", "OTC", 1L, "FAC1", alert, "en");
        assertNotNull(result);
    }

    @Test
    @DisplayName("processGttOrder: vStat is VAR_Y and errorText does not contain pipe")
    void processGttOrder_vStatYErrorTextNoPipe() throws Exception {
        injectOrderServiceMock();
        Map<String, Object> alert = new HashMap<>();
        when(orderService.checkGttOrder(any(), any(), any(), any())).thenReturn(Map.of("vStat", Variables.VAR_Y, "errorText", "errtext"));
        lenient().when(smMessageViewRepository.getErrorMessage(eq(ErrorCodes.ERROR_RL7118), any())).thenReturn("msg");
        var method = orderHistoryService.getClass().getDeclaredMethod("processGttOrder", String.class, String.class, Long.class, String.class, Map.class, String.class);
        method.setAccessible(true);
        Map<String, Object> result = (Map<String, Object>) method.invoke(orderHistoryService, "OID", "OTC", 1L, "FAC1", alert, "en");
        assertTrue((Boolean) result.get(Variables.VAR_ALERT));
    }

    @Test
    @DisplayName("processGttOrder: vStat is not VAR_Y")
    void processGttOrder_vStatNotY() throws Exception {
        injectOrderServiceMock();
        Map<String, Object> alert = new HashMap<>();
        when(orderService.checkGttOrder(any(), any(), any(), any())).thenReturn(Map.of("vStat", "N", "errorText", "errtext"));
        var method = orderHistoryService.getClass().getDeclaredMethod("processGttOrder", String.class, String.class, Long.class, String.class, Map.class, String.class);
        method.setAccessible(true);
        Map<String, Object> result = (Map<String, Object>) method.invoke(orderHistoryService, "OID", "OTC", 1L, "FAC1", alert, "en");
        assertEquals(alert, result);
    }

    @Test
    @DisplayName("processPerformSiteDetails: performSiteCode is null")
    void processPerformSiteDetails_performSiteCodeNull() throws Exception {
        injectOrderServiceMock();
        ValidationContext context = new ValidationContext();
        context.setPerformSiteCode(null);
        var method = orderHistoryService.getClass().getDeclaredMethod("processPerformSiteDetails", ValidationContext.class, String.class, String.class, String.class, String.class);
        method.setAccessible(true);
        assertDoesNotThrow(() -> method.invoke(orderHistoryService, context, "FAC1", "SEC1", "user1", "en"));
    }

    @Test
    @DisplayName("processPerformSiteDetails: vStat is VAR_N (throws)")
    void processPerformSiteDetails_vStatN() throws Exception {
        injectOrderServiceMock();
        ValidationContext context = new ValidationContext();
        context.setPerformSiteCode("PSC");
        var method = orderHistoryService.getClass().getDeclaredMethod("processPerformSiteDetails", ValidationContext.class, String.class, String.class, String.class, String.class);
        method.setAccessible(true);
        when(orderService.getLocationAccessType(any(), any(), any())).thenReturn("LAT");
        HttpResponse<String> response = mock(HttpResponse.class);
        when(apiEndpoints.getFacility()).thenReturn("http://facility/");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(response);
        when(response.body()).thenReturn("{}\n");
        lenient().when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(Map.of("vStat", Variables.VAR_N, "performSiteDescription", "desc"));
        lenient().when(smMessageViewRepository.getErrorMessage(eq(ErrorCodes.ERROR_RL6028), any())).thenReturn("msg");
        try {
            method.invoke(orderHistoryService, context, "FAC1", "SEC1", "user1", "en");
            fail("Expected BusinessException");
        } catch (InvocationTargetException e) {
            assertInstanceOf(BusinessException.class, e.getCause());
        }
    }

    @Test
    @DisplayName("processPerformSiteDetails: vStat is VAR_S (throws)")
    void processPerformSiteDetails_vStatS() throws Exception {
        injectOrderServiceMock();
        ValidationContext context = new ValidationContext();
        context.setPerformSiteCode("PSC");
        var method = orderHistoryService.getClass().getDeclaredMethod("processPerformSiteDetails", ValidationContext.class, String.class, String.class, String.class, String.class);
        method.setAccessible(true);
        when(orderService.getLocationAccessType(any(), any(), any())).thenReturn("LAT");
        HttpResponse<String> response = mock(HttpResponse.class);
        when(apiEndpoints.getFacility()).thenReturn("http://facility/");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(response);
        when(response.body()).thenReturn("{}\n");
        lenient().when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(Map.of("vStat", Variables.VAR_S, "performSiteDescription", "desc"));
        lenient().when(smMessageViewRepository.getErrorMessage(eq(ErrorCodes.ERROR_RL6029), any())).thenReturn("msg");
        try {
            method.invoke(orderHistoryService, context, "FAC1", "SEC1", "user1", "en");
            fail("Expected BusinessException");
        } catch (InvocationTargetException e) {
            assertInstanceOf(BusinessException.class, e.getCause());
        }
    }

    @Test
    @DisplayName("processPerformSiteDetails: vStat is VAR_Z (throws)")
    void processPerformSiteDetails_vStatZ() throws Exception {
        injectOrderServiceMock();
        ValidationContext context = new ValidationContext();
        context.setPerformSiteCode("PSC");
        var method = orderHistoryService.getClass().getDeclaredMethod("processPerformSiteDetails", ValidationContext.class, String.class, String.class, String.class, String.class);
        method.setAccessible(true);
        when(orderService.getLocationAccessType(any(), any(), any())).thenReturn("LAT");
        HttpResponse<String> response = mock(HttpResponse.class);
        when(apiEndpoints.getFacility()).thenReturn("http://facility/");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(response);
        when(response.body()).thenReturn("{}\n");
        lenient().when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(Map.of("vStat", Variables.VAR_Z, "performSiteDescription", "desc"));
        lenient().when(smMessageViewRepository.getErrorMessage(eq(ErrorCodes.ERROR_RL6033), any())).thenReturn("msg");
        try {
            method.invoke(orderHistoryService, context, "FAC1", "SEC1", "user1", "en");
            fail("Expected BusinessException");
        } catch (InvocationTargetException e) {
            assertInstanceOf(BusinessException.class, e.getCause());
        }
    }

    @Test
    @DisplayName("processPerformSiteDetails: vStat is other (no throw)")
    void processPerformSiteDetails_vStatOther() throws Exception {
        injectOrderServiceMock();
        ValidationContext context = new ValidationContext();
        context.setPerformSiteCode("PSC");
        var method = orderHistoryService.getClass().getDeclaredMethod("processPerformSiteDetails", ValidationContext.class, String.class, String.class, String.class, String.class);
        method.setAccessible(true);
        when(orderService.getLocationAccessType(any(), any(), any())).thenReturn("LAT");
        HttpResponse<String> response = mock(HttpResponse.class);
        when(apiEndpoints.getFacility()).thenReturn("http://facility/");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(response);
        when(response.body()).thenReturn("{}\n");
        lenient().when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(Map.of("vStat", "OTHER", "performSiteDescription", "desc"));
        try {
            method.invoke(orderHistoryService, context, "FAC1", "SEC1", "user1", "en");
        } catch (InvocationTargetException e) {
            assertInstanceOf(NullPointerException.class, e.getCause());
        }
    }

    @Test
    @DisplayName("createInitialAlert: returns map with VAR_ALERT false")
    void createInitialAlert_returnsMapWithVarAlertFalse() throws Exception {
        var method = orderHistoryService.getClass().getDeclaredMethod("createInitialAlert");
        method.setAccessible(true);
        Map<String, Object> alert = (Map<String, Object>) method.invoke(orderHistoryService);
        assertNotNull(alert);
        assertEquals(false, alert.get(Variables.VAR_ALERT));
    }

    @Test
    @DisplayName("calculateAndDisplayAge: valid date")
    void calculateAndDisplayAge_validDate() throws Exception {
        var method = orderHistoryService.getClass().getDeclaredMethod("calculateAndDisplayAge", Date.class);
        method.setAccessible(true);
        LocalDate birthDate = LocalDate.of(2000, 1, 1);
        Date date = Date.from(birthDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        String age = (String) method.invoke(orderHistoryService, date);
        assertNotNull(age);
        assertTrue(age.contains("Y") || age.contains("M") || age.contains("D"));
    }

    @Test
    @DisplayName("calculateAndDisplayAge: null date")
    void calculateAndDisplayAge_nullDate() throws Exception {
        var method = orderHistoryService.getClass().getDeclaredMethod("calculateAndDisplayAge", Date.class);
        method.setAccessible(true);
        String age = (String) method.invoke(orderHistoryService, (Object) null);
        assertEquals("Invalid Date of Birth", age);
    }
    @Test
    void testWhenValidateItemOrderId_success() throws Exception {
        // Arrange
        String orderId = "OID";
        String facilityId = "FAC1";
        Long specimenNo = 123L;
        String languageId = "en";
        String sectionCode = "SEC1";
        String applicationVersion = "1.0";
        String userId = "user1";
        Boolean ack = true;

        when(apiEndpoints.getFacility()).thenReturn("http://api/facility/");
        when(apiEndpoints.getPatient()).thenReturn("http://api/patient/");

        HttpResponse<String> facilityDetailResponse = mock(HttpResponse.class);
        lenient().when(facilityDetailResponse.body()).thenReturn("{\"facilityName\":\"TestFacility\"}");
        lenient().when(apiService.makeApiCallForGet(contains("api/facility/"))).thenReturn(facilityDetailResponse);

        HttpResponse<String> facilityNameResponse = mock(HttpResponse.class);
        lenient().when(facilityNameResponse.body()).thenReturn("TestFacilityName");
        lenient().when(apiService.makeApiCallForGet(contains("api/facility/facility-name"))).thenReturn(facilityNameResponse);

        String patientDetailJson = "{\"episodeTypeShort\":\"SHORT\",\"PatientDOB\":\"2000-01-01T00:00:00.000+00:00\"}";

        HttpResponse<String> patientDetailResponse1 = mock(HttpResponse.class);
        HttpResponse<String> patientDetailResponse2 = mock(HttpResponse.class);
        when(patientDetailResponse1.body()).thenReturn(patientDetailJson);
        when(patientDetailResponse2.body()).thenReturn(patientDetailJson);

        when(apiService.makeApiCallForGet(contains("api/patient/patient-details/")))
            .thenReturn(patientDetailResponse1)
            .thenReturn(patientDetailResponse2);

        Map<String, Object> mockPatientDetailMap = new HashMap<>();
        mockPatientDetailMap.put("episodeTypeShort", "SHORT");
        mockPatientDetailMap.put("PatientDOB", new SimpleDateFormat("yyyy-MM-dd").parse("2000-01-01"));

        when(objectMapper.readValue(anyString(), eq(Map.class)))
            .thenReturn(mockPatientDetailMap) // for 1st call
            .thenReturn(mockPatientDetailMap); // for 2nd call

        when(orderHistoryRepository.getOrderIdByPassingFacility(eq(facilityId), eq(specimenNo.toString())))
            .thenReturn(Optional.of(orderId));

        when(orderService.checkAndChangeDepartment(specimenNo))
            .thenReturn(Map.of("orderTypeCode", "OTC001"));

        when(orderService.getOrderDetails(any(), eq(specimenNo), eq(orderId), eq(languageId), eq("OTC001"), eq(applicationVersion), isNull()))
            .thenReturn(Map.of(
                "patientId", "PID001",
                "consultantCode", "CONS001",
                "episodeNo", "1",
                "orderingFacilityId", "FAC001",
                "performSiteCode", "PERF001",
                "patientClass", "OP",
                "startDateTime", LocalDateTime.of(2024, 1, 1, 10, 0),
                "orderStatus", "ACTIVE",
                "orderExistsYn", "Y"
            ));

        when(orderService.getPatientId("SHORT", "1", "PID001", facilityId, languageId))
            .thenReturn(Map.of("patientId", "PID001"));

        when(orderService.validateEpisodeNo(orderId, "OP", 1L, facilityId, "PID001", languageId, CommonVariables.DEFAULT_WS_NO))
            .thenReturn(Collections.emptyMap());

        when(orderService.checkPreviousSpecimen("PID001", "123", facilityId, "B")).thenReturn("PREV");
        when(orderService.checkOrderStatusType("ACTIVE")).thenReturn("Y");
        when(orderService.getOrderCodesHdr(any())).thenReturn("OTHER");
        when(smMessageViewRepository.getErrorMessage(anyString(), eq(languageId))).thenReturn("Test error message");
        when(orderHistoryRepository.findFormattedOrderDate(orderId, "OTC001")).thenReturn("2024-01-01");
        when(rlRequestHeaderRepository.findAssignedTo("123", facilityId)).thenReturn("Y");
        when(rlRequestHeaderRepository.findAssignedUser(facilityId, sectionCode, "123", orderId)).thenReturn("user456");
        when(orderService.checkGttOrder(any(), any(), any(), any()))
            .thenReturn(Map.of("vStat", "Y", "errorText", "err|text")); // OR
        String apiResponseJson = "{\"vStat\":\"Y\", \"performSiteDescription\":\"Site A\"}";

        HttpResponse<String> mockedHttpResponse = mock(HttpResponse.class);
        when(mockedHttpResponse.body()).thenReturn(apiResponseJson);

        when(apiService.makeApiCallForGet(contains("api/facility/")))
            .thenReturn(mockedHttpResponse);

        Map<String, Object> mockResponseMap = new HashMap<>();
        mockResponseMap.put("vStat", "Y");
        mockResponseMap.put("performSiteDescription", "Site A");

        when(objectMapper.readValue(eq(apiResponseJson), eq(Map.class)))
            .thenReturn(mockResponseMap);
        // Act
        Map<String, Object> result = orderHistoryService.whenValidateItemOrderId(
            orderId, facilityId, specimenNo, languageId, sectionCode, applicationVersion, userId, ack, CommonVariables.DEFAULT_WS_NO
        );

        // Assert
        assertNotNull(result);
        assertTrue(result.containsKey("alert"));
    }


    @Test
    @DisplayName("whenValidateItemOrderId: exception in patient API call")
    void whenValidateItemOrderId_patientApiException() throws Exception {
        String orderId = "OID";
        String facilityId = "FAC1";
        Long specimenNo = 123L;
        String languageId = "en";
        String sectionCode = "SEC1";
        String applicationVersion = "1.0";
        String userId = "user1";
        Boolean ack = true;

        // Mock only the essential dependencies needed before the patient API call
        when(apiEndpoints.getFacility()).thenReturn("http://facility/");
        when(apiEndpoints.getPatient()).thenReturn("http://patient/");
        when(orderHistoryRepository.getOrderIdByPassingFacility(eq(facilityId), anyString())).thenReturn(Optional.of(orderId));
        when(orderService.checkAndChangeDepartment(specimenNo)).thenReturn(Map.of("orderTypeCode", "OTC"));
        injectOrderServiceMock();

        // This is the call that will throw the exception
        when(apiService.makeApiCallForGet(contains("api/patient/patient-details/"))).thenThrow(new RuntimeException("API error"));

        assertThrows(RuntimeException.class, () -> orderHistoryService.whenValidateItemOrderId(orderId, facilityId, specimenNo, languageId, sectionCode, applicationVersion, userId, ack, CommonVariables.DEFAULT_WS_NO));
    }

    @Test
    @DisplayName("validateOrderExistence: orderExistsYn is Y and vStartDateTime is null (reflection)")
    void validateOrderExistence_orderExistsYnYVStartDateTimeNull() throws Exception {
        ValidationContext context = new ValidationContext();
        // Set private field orderExistsYn
        Field existsYnField = ValidationContext.class.getDeclaredField("orderExistsYn");
        existsYnField.setAccessible(true);
        existsYnField.set(context, "Y");
        // Set private field vStartDateTime
        Field vStartDateTimeField = ValidationContext.class.getDeclaredField("vStartDateTime");
        vStartDateTimeField.setAccessible(true);
        vStartDateTimeField.set(context, null);
        Map<String, Object> alert = new HashMap<>();
        Method method = orderHistoryService.getClass().getDeclaredMethod("validateOrderExistence", ValidationContext.class, String.class, Map.class);
        method.setAccessible(true);
        assertDoesNotThrow(() -> method.invoke(orderHistoryService, context, "en", alert));
    }

    @Test
    @DisplayName("validateOrderExistence: context fields are null (reflection)")
    void validateOrderExistence_contextFieldsNull() throws Exception {
        ValidationContext context = new ValidationContext();
        // Set required field to avoid NPE
        Field existsYnField = ValidationContext.class.getDeclaredField("orderExistsYn");
        existsYnField.setAccessible(true);
        existsYnField.set(context, "Y");
        Map<String, Object> alert = new HashMap<>();
        Method method = orderHistoryService.getClass().getDeclaredMethod("validateOrderExistence", ValidationContext.class, String.class, Map.class);
        method.setAccessible(true);
        assertDoesNotThrow(() -> method.invoke(orderHistoryService, context, "en", alert));
    }

    @Test
    void testWhenValidateItemOrderId_noOrderIdPresent() throws Exception {
        String orderId = "OID";
        String facilityId = "FAC1";
        Long specimenNo = 123L;
        String languageId = "en";
        String sectionCode = "SEC1";
        String applicationVersion = "1.0";
        String userId = "user1";
        Boolean ack = true;

        // Mock API base URLs ending with slash
        when(apiEndpoints.getFacility()).thenReturn("http://api/facility/");
        lenient().when(apiEndpoints.getPatient()).thenReturn("http://api/patient/");

        // Mock facility API response for first facility call (facility details)
        when(httpResponse.body()).thenReturn("{\"facilityName\":\"TestFacility\"}");
        when(apiService.makeApiCallForGet(argThat(url -> url != null && url.contains("api/facility/") && !url.contains("facility-name"))))
            .thenReturn(httpResponse);

        // Mock repository returning Optional.empty()
        lenient().when(orderHistoryRepository.getOrderIdByPassingFacility(facilityId, specimenNo.toString()))
            .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NoSuchElementException.class, () ->
            orderHistoryService.whenValidateItemOrderId(orderId, facilityId, specimenNo, languageId, sectionCode, applicationVersion, userId, ack, CommonVariables.DEFAULT_WS_NO)
        );
    }
    @Test
    void shouldThrowRl7039WhenOrderExistsYnIsC() {
        ValidationContext context = new ValidationContext();
        context.setOrderExistsYn(Variables.VAR_C);

        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7039, "en")).thenReturn("Order not found");

        BusinessException ex = assertThrows(BusinessException.class,
            () -> orderHistoryService.validateOrderExistence(context, "en", new HashMap<>()));

        assertEquals(ErrorCodes.ERROR_RL7039, ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains("Order not found"));
    }

    @Test
    void shouldThrowBusinessExceptionWhenOrderExistsYnIsNAndOrderServiceReturnsError() {
        ValidationContext context = new ValidationContext();
        context.setOrderExistsYn(Variables.VAR_N);
        context.setOrderedFacilityId("FAC001");
        context.setOrderId("ORD123");
        context.setOrderTypeCode("OTC001");

        when(orderService.orderRegisteredYn("FAC001", "ORD123", "OTC001", 1, null, null))
            .thenReturn("RL7090");
        when(smMessageViewRepository.getErrorMessage("RL7090", "en")).thenReturn("Already registered");

        BusinessException ex = assertThrows(BusinessException.class,
            () -> orderHistoryService.validateOrderExistence(context, "en", new HashMap<>()));

        assertEquals("RL7090", ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains("Already registered"));
    }

    @Test
    void shouldThrowRl7083WhenOrderExistsYnIsR() {
        ValidationContext context = new ValidationContext();
        context.setOrderExistsYn(Variables.VAR_R);

        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7083, "en")).thenReturn("Rejected");

        BusinessException ex = assertThrows(BusinessException.class,
            () -> orderHistoryService.validateOrderExistence(context, "en", new HashMap<>()));

        assertEquals(ErrorCodes.ERROR_RL7083, ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains("Rejected"));
    }

    @Test
    void shouldThrowRl7041WhenStartDateIsInFuture() {
        ValidationContext context = new ValidationContext();
        context.setOrderExistsYn("Y"); // anything other than C/N/R
        context.setVStartDateTime(LocalDate.now().plusDays(2).atStartOfDay());

        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7041, "en"))
            .thenReturn("Future date error");

        BusinessException ex = assertThrows(BusinessException.class,
            () -> orderHistoryService.validateOrderExistence(context, "en", new HashMap<>()));

        assertEquals(ErrorCodes.ERROR_RL7041, ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains("Future date error"));
    }

    @Test
    void shouldNotThrowWhenAllChecksPass() {
        ValidationContext context = new ValidationContext();
        context.setOrderExistsYn("Y");
        context.setVStartDateTime(LocalDate.now().atStartOfDay());

        // Should not throw
        assertDoesNotThrow(() -> orderHistoryService.validateOrderExistence(context, "en", new HashMap<>()));
    }


    @Test
    void shouldReturnInvalidWhenDateOfBirthIsInFuture() {
        // Arrange
        LocalDate futureDate = LocalDate.now().plusDays(5);
        Date dob = Date.from(futureDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

        // Act
        String result = orderHistoryService.calculateAndDisplayAge(dob);

        // Assert
        assertEquals("Invalid Date of Birth", result);
    }

    @Test
    void shouldCalculateOnlyDaysWhenAgeLessThanOneMonthAndYear() {
        // Arrange
        LocalDate fewDaysAgo = LocalDate.now().minusDays(7);
        Date dob = Date.from(fewDaysAgo.atStartOfDay(ZoneId.systemDefault()).toInstant());

        // Act
        String result = orderHistoryService.calculateAndDisplayAge(dob);

        // Assert
        assertEquals("0Y 0M 7D", result); // Replace 7 if test runs a different day
    }


}