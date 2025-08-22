package com.order.service.impl;

import com.order.dto.OrderLineHistoryDTO;
import com.order.model.OrderLineHistoryEntity;
import com.order.repository.OrderCatalogRepository;
import com.order.repository.OrderLineHistoryRepository;
import com.order.client.ApiService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.repository.query.Param;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.beanutils.ConversionException;
import org.apache.commons.beanutils.ConvertUtils;
import org.apache.commons.beanutils.converters.DateConverter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Test class for {@link OrderLineHistoryServiceImpl}
 * This class contains unit tests for all the methods in OrderLineHistoryServiceImpl
 * including both success and failure scenarios.
 */
@ExtendWith(MockitoExtension.class)
class OrderLineHistoryServiceImplTest {

    @Mock
    private OrderLineHistoryRepository orderLineHistoryRepository;

    @Mock
    private OrderCatalogRepository orderCatalogRepository;

    @Mock
    private ApiService apiService;

    @InjectMocks
    private OrderLineHistoryServiceImpl orderLineHistoryService;

    private static final String TEST_ORDER_ID = "TEST123";
    private static final String TEST_ORDER_TYPE_CODE = "LAB";
    private static final String TEST_APPLICATION_VERSION = "4.1";
    private static final Long TEST_ORDER_LINE_NUM = 1L;

    private OrderLineHistoryEntity testEntity;
    private OrderLineHistoryDTO testDTO;
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    @BeforeEach
    void setUp() {
        // Register DateConverter for BeanUtils
        DateConverter dateConverter = new DateConverter();
        dateConverter.setPattern("yyyy-MM-dd");
        ConvertUtils.register(dateConverter, Date.class);

        // Initialize test data
        testEntity = new OrderLineHistoryEntity();
        testEntity.setOrderId(TEST_ORDER_ID);
        testEntity.setOrderLineNum(TEST_ORDER_LINE_NUM);
        testEntity.setOrderTypeCode(TEST_ORDER_TYPE_CODE);
        testEntity.setOrderCatalogCode("TEST_CODE");
        testEntity.setPriority("NORMAL");
        testEntity.setStartDateTime(new Date());
        testEntity.setItemNarration("Test Item");
        testEntity.setBill("N");
        testEntity.setBilled("N");
        testEntity.setAccessionNum("ACC123");
        testEntity.setAccessionLineNum(1L);
        testEntity.setOrderLineStatus("ACTIVE");
        testEntity.setResultLineStatus("PENDING");
        testEntity.setLineFieldsDisplayText("Test Display Text");
        testEntity.setChildOrder("N");
        testEntity.setParentOrderId(null);
        testEntity.setParentOrderLineNum(null);
        testEntity.setOrdPractId("PRACT123");
        testEntity.setCanLineReason(null);
        testEntity.setCanPractId(null);

        testDTO = new OrderLineHistoryDTO();
        testDTO.setOrderId(TEST_ORDER_ID);
        testDTO.setOrderLineNum(TEST_ORDER_LINE_NUM);
        testDTO.setOrderTypeCode(TEST_ORDER_TYPE_CODE);
        testDTO.setOrderCatalogCode("TEST_CODE");
        testDTO.setPriority("NORMAL");
        testDTO.setStartDateTime(dateFormat.format(new Date()));
        testDTO.setItemNarration("Test Item");
        testDTO.setBill("N");
        testDTO.setBilled("N");
        testDTO.setAccessionNum("ACC123");
        testDTO.setAccessionLineNum(1L);
        testDTO.setOrderLineStatus("ACTIVE");
        testDTO.setResultLineStatus("PENDING");
        testDTO.setLineFieldsDisplayText("Test Display Text");
        testDTO.setChildOrder("N");
        testDTO.setParentOrderId(null);
        testDTO.setParentOrderLineNum(null);
        testDTO.setOrdPractId("PRACT123");
        testDTO.setCanLineReason(null);
        testDTO.setCanPractId(null);
    }

    /**
     * Test cases for basic CRUD operations
     */
    @Test
    @DisplayName("Should retrieve all order line histories successfully")
    void shouldRetrieveAllOrderLineHistories() {
        // Arrange
        List<OrderLineHistoryEntity> mockEntities = new ArrayList<>();
        mockEntities.add(testEntity);
        when(orderLineHistoryRepository.findAll()).thenReturn(mockEntities);

        // Act
        List<OrderLineHistoryDTO> result = orderLineHistoryService.getAllOrderLineHistories();

        // Assert
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(orderLineHistoryRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should retrieve order line history by ID successfully")
    void shouldRetrieveOrderLineHistoryById() {
        // Arrange
        when(orderLineHistoryRepository.findById(TEST_ORDER_ID)).thenReturn(Optional.of(testEntity));

        // Act
        OrderLineHistoryDTO result = orderLineHistoryService.getOrderLineHistoryById(TEST_ORDER_ID);

        // Assert
        assertNotNull(result);
        assertEquals(TEST_ORDER_ID, result.getOrderId());
        assertEquals(TEST_ORDER_LINE_NUM, result.getOrderLineNum());
        verify(orderLineHistoryRepository, times(1)).findById(TEST_ORDER_ID);
    }

    @Test
    @DisplayName("Should return null when order line history not found by ID")
    void shouldReturnNullWhenOrderLineHistoryNotFound() {
        // Arrange
        when(orderLineHistoryRepository.findById("NONEXISTENT")).thenReturn(Optional.empty());

        // Act
        OrderLineHistoryDTO result = orderLineHistoryService.getOrderLineHistoryById("NONEXISTENT");

        // Assert
        assertNotNull(result);
        assertNull(result.getOrderId());
        assertNull(result.getOrderTypeCode());
        assertNull(result.getOrderLineNum());
        assertNull(result.getOrderCatalogCode());
        assertNull(result.getPriority());
        assertNull(result.getStartDateTime());
        assertNull(result.getItemNarration());
        assertNull(result.getBill());
        assertNull(result.getBilled());
        assertNull(result.getAccessionNum());
        assertNull(result.getAccessionLineNum());
        assertNull(result.getOrderLineStatus());
        assertNull(result.getResultLineStatus());
        assertNull(result.getLineFieldsDisplayText());
        assertNull(result.getChildOrder());
        assertNull(result.getParentOrderId());
        assertNull(result.getParentOrderLineNum());
        assertNull(result.getOrdPractId());
        assertNull(result.getCanLineReason());
        assertNull(result.getCanPractId());
        verify(orderLineHistoryRepository).findById("NONEXISTENT");
    }

    @Test
    @DisplayName("Should save order line history successfully")
    void shouldSaveOrderLineHistory() {
        // Arrange
        when(orderLineHistoryRepository.save(any(OrderLineHistoryEntity.class))).thenReturn(testEntity);

        // Act
        orderLineHistoryService.saveOrderLineHistory(testDTO);

        // Assert
        verify(orderLineHistoryRepository, times(1)).save(any(OrderLineHistoryEntity.class));
    }

    @Test
    @DisplayName("Should throw exception when saving null order line history")
    void shouldThrowExceptionWhenSavingNullOrderLineHistory() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> orderLineHistoryService.saveOrderLineHistory(null));
        verify(orderLineHistoryRepository, never()).save(any(OrderLineHistoryEntity.class));
    }

    /**
     * Test cases for find order line history operations
     */
    @Test
    @DisplayName("Should find order line history successfully")
    void shouldFindOrderLineHistory() {
        // Arrange
        when(orderLineHistoryRepository.findOrderLineHistory(
            eq(TEST_ORDER_ID),
            eq(TEST_ORDER_TYPE_CODE),
            eq(TEST_APPLICATION_VERSION),
            anyString(),
            anyString(),
            anyString(),
            anyString(),
            eq("Y"),
            eq("Y")
        )).thenReturn(testEntity);

        // Act
        OrderLineHistoryEntity result = orderLineHistoryService.findByOrderId(
            TEST_ORDER_ID,
            TEST_ORDER_TYPE_CODE,
            TEST_APPLICATION_VERSION,
            "L1", "L2", "L3", "L4",
            "Y", "Y"
        );

        // Assert
        assertNotNull(result);
        assertEquals(TEST_ORDER_ID, result.getOrderId());
        assertEquals(TEST_ORDER_LINE_NUM, result.getOrderLineNum());
        verify(orderLineHistoryRepository, times(1)).findOrderLineHistory(
            eq(TEST_ORDER_ID),
            eq(TEST_ORDER_TYPE_CODE),
            eq(TEST_APPLICATION_VERSION),
            anyString(),
            anyString(),
            anyString(),
            anyString(),
            eq("Y"),
            eq("Y")
        );
    }

    @Test
    @DisplayName("Should find order line history for acknowledgment successfully")
    void shouldFindOrderLineHistoryAck() {
        // Arrange
        when(orderLineHistoryRepository.findOrderLineHistoryAck(
            eq(TEST_ORDER_ID),
            eq(TEST_ORDER_TYPE_CODE),
            eq(TEST_APPLICATION_VERSION),
            eq("Y"),
            eq("Y")
        )).thenReturn(testEntity);

        // Act
        OrderLineHistoryEntity result = orderLineHistoryService.findByOrderIdAck(
            TEST_ORDER_ID,
            TEST_ORDER_TYPE_CODE,
            TEST_APPLICATION_VERSION,
            "Y", "Y"
        );

        // Assert
        assertNotNull(result);
        assertEquals(TEST_ORDER_ID, result.getOrderId());
        assertEquals(TEST_ORDER_LINE_NUM, result.getOrderLineNum());
        verify(orderLineHistoryRepository, times(1)).findOrderLineHistoryAck(
            eq(TEST_ORDER_ID),
            eq(TEST_ORDER_TYPE_CODE),
            eq(TEST_APPLICATION_VERSION),
            eq("Y"),
            eq("Y")
        );
    }

    /**
     * Test cases for error scenarios
     */
    @Test
    @DisplayName("Should handle repository exception when finding order line history")
    void shouldHandleRepositoryExceptionWhenFindingOrderLineHistory() {
        // Arrange
        when(orderLineHistoryRepository.findOrderLineHistory(
            anyString(),
            anyString(),
            anyString(),
            anyString(),
            anyString(),
            anyString(),
            anyString(),
            anyString(),
            anyString()
        )).thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> orderLineHistoryService.findByOrderId(
            TEST_ORDER_ID,
            TEST_ORDER_TYPE_CODE,
            TEST_APPLICATION_VERSION,
            "L1", "L2", "L3", "L4",
            "Y", "Y"
        ));
    }

    @Test
    @DisplayName("Should handle repository exception when finding order line history for acknowledgment")
    void shouldHandleRepositoryExceptionWhenFindingOrderLineHistoryAck() {
        // Arrange
        when(orderLineHistoryRepository.findOrderLineHistoryAck(
            anyString(),
            anyString(),
            anyString(),
            anyString(),
            anyString()
        )).thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> orderLineHistoryService.findByOrderIdAck(
            TEST_ORDER_ID,
            TEST_ORDER_TYPE_CODE,
            TEST_APPLICATION_VERSION,
            "Y", "Y"
        ));
    }

    @Test
    @DisplayName("Should handle bean copy exception and return null")
    void shouldHandleBeanCopyException() throws Exception {
        // Arrange
        when(orderLineHistoryRepository.findById("TEST123")).thenReturn(Optional.of(testEntity));
        try (MockedStatic<BeanUtils> beanUtilsMockedStatic = mockStatic(BeanUtils.class)) {
            beanUtilsMockedStatic.when(() -> BeanUtils.copyProperties(any(), any()))
                .thenThrow(new ConversionException("Date conversion failed"));

            // Act
            OrderLineHistoryDTO result = orderLineHistoryService.getOrderLineHistoryById("TEST123");

            // Assert
            assertNotNull(result);
            assertNull(result.getOrderId()); // Copy failed, so fields remain null
        }
    }

    @Test
    @DisplayName("getAllOrderLineHistories: should handle BeanUtils exception")
    void getAllOrderLineHistories_ShouldHandleBeanUtilsException() throws Exception {
        // Arrange
        when(orderLineHistoryRepository.findAll()).thenReturn(Arrays.asList(testEntity));
        try (MockedStatic<BeanUtils> beanUtilsMockedStatic = mockStatic(BeanUtils.class)) {
            beanUtilsMockedStatic.when(() -> BeanUtils.copyProperties(any(), any()))
                .thenThrow(new ConversionException("Date conversion failed"));

            // Act
            List<OrderLineHistoryDTO> result = orderLineHistoryService.getAllOrderLineHistories();

            // Assert
            assertNotNull(result);
            assertEquals(0, result.size()); // Exception prevents adding to list
        }
    }

//    @Test
//    @DisplayName("getOrderLineHistoryById: should return empty DTO when not found")
//    void shouldReturnNullWhenOrderLineHistoryNotFound() {
//        // Arrange
//        when(orderLineHistoryRepository.findById("NONEXISTENT")).thenReturn(Optional.empty());
//
//        // Act
//        OrderLineHistoryDTO result = orderLineHistoryService.getOrderLineHistoryById("NONEXISTENT");
//
//        // Assert
//        assertNotNull(result);
//        assertNull(result.getOrderId());
//        assertNull(result.getOrderTypeCode());
//        assertNull(result.getOrderLineNum());
//        assertNull(result.getOrderCatalogCode());
//        assertNull(result.getPriority());
//        assertNull(result.getStartDateTime());
//        assertNull(result.getItemNarration());
//        assertNull(result.getBill());
//        assertNull(result.getBilled());
//        assertNull(result.getAccessionNum());
//        assertNull(result.getAccessionLineNum());
//        assertNull(result.getOrderLineStatus());
//        assertNull(result.getResultLineStatus());
//        assertNull(result.getLineFieldsDisplayText());
//        assertNull(result.getChildOrder());
//        assertNull(result.getParentOrderId());
//        assertNull(result.getParentOrderLineNum());
//        assertNull(result.getOrdPractId());
//        assertNull(result.getCanLineReason());
//        assertNull(result.getCanPractId());
//        verify(orderLineHistoryRepository).findById("NONEXISTENT");
//    }


    @Test
    @DisplayName("saveOrderLineHistory: should handle BeanUtils exception")
    void saveOrderLineHistory_ShouldHandleBeanUtilsException() throws Exception {
        // Arrange
        try (MockedStatic<BeanUtils> beanUtilsMockedStatic = mockStatic(BeanUtils.class)) {
            beanUtilsMockedStatic.when(() -> BeanUtils.copyProperties(any(), any()))
                .thenThrow(new ConversionException("Date conversion failed"));

            // Act & Assert
            assertDoesNotThrow(() -> orderLineHistoryService.saveOrderLineHistory(testDTO));
            verify(orderLineHistoryRepository, never()).save(any(OrderLineHistoryEntity.class));
        }
    }
}