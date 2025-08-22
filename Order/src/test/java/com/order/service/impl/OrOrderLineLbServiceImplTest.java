package com.order.service.impl;

import com.order.dto.OrOrderLineLbDTO;
import com.order.exception.BusinessException;
import com.order.exception.ResourceNotFoundException;
import com.order.model.OrOrderLineLb;
import com.order.repository.OrOrderLineLbRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Test class for {@link OrOrderLineLbServiceImpl}
 * This class contains unit tests for all the methods in OrOrderLineLbServiceImpl
 * including both success and failure scenarios.
 */
@ExtendWith(MockitoExtension.class)
class OrOrderLineLbServiceImplTest {

    @Mock
    private OrOrderLineLbRepository orOrderLineLbRepository;

    @InjectMocks
    private OrOrderLineLbServiceImpl orOrderLineLbService;

    private static final String TEST_ORDER_ID = "TEST123";
    private static final String TEST_ORDER_TYPE_CODE = "LAB";
    private static final String TEST_APPLICATION_VERSION = "4.1";
    private static final String TEST_LANGUAGE_ID = "en";

    /**
     * Test cases for basic CRUD operations
     */
    @Nested
    @DisplayName("Basic CRUD Tests")
    class BasicCrudTests {

        @Test
        @DisplayName("Should successfully create order line")
        void shouldSuccessfullyCreateOrderLine() {
            // Arrange
            OrOrderLineLbDTO dto = new OrOrderLineLbDTO();
            dto.setOrderId(TEST_ORDER_ID);
            dto.setSpecimenType("BLOOD");
            dto.setCollLabelGenRule("G");
            dto.setCollLabelGenDateTime(new Date());

            OrOrderLineLb entity = new OrOrderLineLb();
            entity.setOrderId(TEST_ORDER_ID);
            entity.setSpecimenType("BLOOD");
            entity.setCollLabelGenRule("G");
            entity.setCollLabelGenDateTime(new Date());

            when(orOrderLineLbRepository.save(any(OrOrderLineLb.class))).thenReturn(entity);

            // Act
            OrOrderLineLbDTO result = orOrderLineLbService.createOrderLine(dto);

            // Assert
            assertNotNull(result);
            assertEquals(TEST_ORDER_ID, result.getOrderId());
            assertEquals("BLOOD", result.getSpecimenType());
            verify(orOrderLineLbRepository).save(any(OrOrderLineLb.class));
        }

        @Test
        @DisplayName("Should successfully update order line")
        void shouldSuccessfullyUpdateOrderLine() {
            // Arrange
            OrOrderLineLbDTO dto = new OrOrderLineLbDTO();
            dto.setOrderId(TEST_ORDER_ID);
            dto.setSpecimenType("URINE");

            OrOrderLineLb existingEntity = new OrOrderLineLb();
            existingEntity.setOrderId(TEST_ORDER_ID);
            existingEntity.setSpecimenType("BLOOD");

            when(orOrderLineLbRepository.findById(TEST_ORDER_ID)).thenReturn(Optional.of(existingEntity));
            when(orOrderLineLbRepository.save(any(OrOrderLineLb.class))).thenReturn(existingEntity);

            // Act
            OrOrderLineLbDTO result = orOrderLineLbService.updateOrderLine(TEST_ORDER_ID, dto);

            // Assert
            assertNotNull(result);
            assertEquals(TEST_ORDER_ID, result.getOrderId());
            verify(orOrderLineLbRepository).findById(TEST_ORDER_ID);
            verify(orOrderLineLbRepository).save(any(OrOrderLineLb.class));
        }

        @Test
        @DisplayName("Should successfully retrieve order line by ID")
        void shouldSuccessfullyRetrieveOrderLineById() {
            // Arrange
            OrOrderLineLb entity = new OrOrderLineLb();
            entity.setOrderId(TEST_ORDER_ID);
            entity.setSpecimenType("BLOOD");

            when(orOrderLineLbRepository.findById(TEST_ORDER_ID)).thenReturn(Optional.of(entity));

            // Act
            OrOrderLineLbDTO result = orOrderLineLbService.getOrderLineById(TEST_ORDER_ID);

            // Assert
            assertNotNull(result);
            assertEquals(TEST_ORDER_ID, result.getOrderId());
            assertEquals("BLOOD", result.getSpecimenType());
            verify(orOrderLineLbRepository).findById(TEST_ORDER_ID);
        }

        @Test
        @DisplayName("Should successfully retrieve all order lines")
        void shouldSuccessfullyRetrieveAllOrderLines() {
            // Arrange
            OrOrderLineLb entity1 = new OrOrderLineLb();
            entity1.setOrderId("TEST1");
            entity1.setSpecimenType("BLOOD");

            OrOrderLineLb entity2 = new OrOrderLineLb();
            entity2.setOrderId("TEST2");
            entity2.setSpecimenType("URINE");

            when(orOrderLineLbRepository.findAll()).thenReturn(List.of(entity1, entity2));

            // Act
            List<OrOrderLineLbDTO> result = orOrderLineLbService.getAllOrderLines();

            // Assert
            assertNotNull(result);
            assertEquals(2, result.size());
            assertEquals("TEST1", result.get(0).getOrderId());
            assertEquals("TEST2", result.get(1).getOrderId());
            verify(orOrderLineLbRepository).findAll();
        }

        @Test
        @DisplayName("Should successfully delete order line")
        void shouldSuccessfullyDeleteOrderLine() {
            // Act
            orOrderLineLbService.deleteOrderLine(TEST_ORDER_ID);

            // Assert
            verify(orOrderLineLbRepository).deleteById(TEST_ORDER_ID);
        }
    }

    /**
     * Test cases for find operations
     */
    @Nested
    @DisplayName("Find Operation Tests")
    class FindOperationTests {

        @Test
        @DisplayName("Should successfully find order line by order ID")
        void shouldSuccessfullyFindByOrderId() {
            // Arrange
            OrOrderLineLb entity = new OrOrderLineLb();
            entity.setOrderId(TEST_ORDER_ID);
            entity.setSpecimenType("BLOOD");

            when(orOrderLineLbRepository.findOrderLineLb(
                anyString(), anyString(), anyString(), anyString(), anyString(), 
                anyString(), anyString(), anyString(), anyString()
            )).thenReturn(entity);

            // Act
            OrOrderLineLb result = orOrderLineLbService.findByOrderId(
                TEST_ORDER_ID, TEST_ORDER_TYPE_CODE, TEST_APPLICATION_VERSION,
                "l1", "l2", "l3", "l4", "Y", "Y"
            );

            // Assert
            assertNotNull(result);
            assertEquals(TEST_ORDER_ID, result.getOrderId());
            assertEquals("BLOOD", result.getSpecimenType());
            verify(orOrderLineLbRepository).findOrderLineLb(
                anyString(), anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString(), anyString()
            );
        }

        @Test
        @DisplayName("Should successfully find order line by order ID for acknowledgment")
        void shouldSuccessfullyFindByOrderIdAck() {
            // Arrange
            OrOrderLineLb entity = new OrOrderLineLb();
            entity.setOrderId(TEST_ORDER_ID);
            entity.setSpecimenType("BLOOD");

            when(orOrderLineLbRepository.findOrderLineLbAck(
                anyString(), anyString(), anyString(), anyString(), anyString()
            )).thenReturn(entity);

            // Act
            OrOrderLineLb result = orOrderLineLbService.findByOrderIdAck(
                TEST_ORDER_ID, TEST_ORDER_TYPE_CODE, TEST_APPLICATION_VERSION,
                "Y", "Y"
            );

            // Assert
            assertNotNull(result);
            assertEquals(TEST_ORDER_ID, result.getOrderId());
            assertEquals("BLOOD", result.getSpecimenType());
            verify(orOrderLineLbRepository).findOrderLineLbAck(
                anyString(), anyString(), anyString(), anyString(), anyString()
            );
        }
    }

    /**
     * Test cases for error scenarios
     */
    @Nested
    @DisplayName("Error Scenario Tests")
    class ErrorScenarioTests {

        @Test
        @DisplayName("Should handle null input for create order line")
        void shouldHandleNullInputForCreateOrderLine() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> {
                orOrderLineLbService.createOrderLine(null);
            });
        }

        @Test
        @DisplayName("Should handle order not found for update")
        void shouldHandleOrderNotFoundForUpdate() {
            // Arrange
            OrOrderLineLbDTO dto = new OrOrderLineLbDTO();
            dto.setOrderId(TEST_ORDER_ID);

            when(orOrderLineLbRepository.findById(TEST_ORDER_ID)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(RuntimeException.class, () -> {
                orOrderLineLbService.updateOrderLine(TEST_ORDER_ID, dto);
            });
        }

        @Test
        @DisplayName("Should handle order not found for get by ID")
        void shouldHandleOrderNotFoundForGetById() {
            // Arrange
            when(orOrderLineLbRepository.findById(TEST_ORDER_ID)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(RuntimeException.class, () -> {
                orOrderLineLbService.getOrderLineById(TEST_ORDER_ID);
            });
        }

        @Test
        @DisplayName("Should handle empty result for find by order ID")
        void shouldHandleEmptyResultForFindByOrderId() {
            // Arrange
            when(orOrderLineLbRepository.findOrderLineLb(
                anyString(), anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString(), anyString()
            )).thenReturn(null);

            // Act
            OrOrderLineLb result = orOrderLineLbService.findByOrderId(
                TEST_ORDER_ID, TEST_ORDER_TYPE_CODE, TEST_APPLICATION_VERSION,
                "l1", "l2", "l3", "l4", "Y", "Y"
            );

            // Assert
            assertNull(result);
        }

        @Test
        @DisplayName("Should handle empty result for find by order ID ack")
        void shouldHandleEmptyResultForFindByOrderIdAck() {
            // Arrange
            when(orOrderLineLbRepository.findOrderLineLbAck(
                anyString(), anyString(), anyString(), anyString(), anyString()
            )).thenReturn(null);

            // Act
            OrOrderLineLb result = orOrderLineLbService.findByOrderIdAck(
                TEST_ORDER_ID, TEST_ORDER_TYPE_CODE, TEST_APPLICATION_VERSION,
                "Y", "Y"
            );

            // Assert
            assertNull(result);
        }
    }
}