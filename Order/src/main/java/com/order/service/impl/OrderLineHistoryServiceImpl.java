package com.order.service.impl;

import com.order.client.ApiService;
import com.order.dto.OrderLineHistoryDTO;
import com.order.model.OrderLineHistoryEntity;
import com.order.repository.OrderCatalogRepository;
import com.order.repository.OrderLineHistoryRepository;
import com.order.service.OrderLineHistoryService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.beanutils.BeanUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service implementation for managing order line history records.
 * This service provides methods for retrieving, saving, and managing
 * individual order line history data.
 */
@Service
@RequiredArgsConstructor
public class OrderLineHistoryServiceImpl implements OrderLineHistoryService {

    Logger logger = LoggerFactory.getLogger(OrderLineHistoryServiceImpl.class);


    private final OrderLineHistoryRepository orderLineHistoryRepository;

    private final OrderCatalogRepository orderCatalogRepository;



    private final ApiService apiService;
    

    /**
     * Retrieves all order line history records.
     * This method fetches all order line history entities from the repository and
     * converts them to DTOs for external use.
     *
     * @return A list of OrderLineHistoryDTO objects representing all order line history records.
     */
    @Override
    public List<OrderLineHistoryDTO> getAllOrderLineHistories() {
        List<OrderLineHistoryDTO> orderIds = new ArrayList<>();
        try {
            List<OrderLineHistoryEntity> entities = orderLineHistoryRepository.findAll();
            for (OrderLineHistoryEntity entity : entities) {
                OrderLineHistoryDTO dto = new OrderLineHistoryDTO();
                BeanUtils.copyProperties(dto, entity);
                orderIds.add(dto);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return orderIds;
    }

    /**
     * Retrieves a specific order line history record by order ID.
     * This method fetches an order line history entity by its ID and converts it
     * to a DTO for external use.
     *
     * @param orderId The ID of the order line history record to retrieve.
     * @return An OrderLineHistoryDTO object representing the order line history record, or null if not found.
     */
    @Override
    public OrderLineHistoryDTO getOrderLineHistoryById(String orderId) {
        OrderLineHistoryEntity entity = orderLineHistoryRepository.findById(orderId).orElse(null);
        OrderLineHistoryDTO dto = new OrderLineHistoryDTO();
        try {
            if (entity != null) {
                BeanUtils.copyProperties(dto, entity);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return dto;
    }

    /**
     * Saves a new order line history record.
     * This method converts the provided DTO to an entity and saves it to the repository.
     *
     * @param orderLineHistoryDTO The DTO containing the order line history data to save.
     */
    @Override
    public void saveOrderLineHistory(OrderLineHistoryDTO orderLineHistoryDTO) {
        if(orderLineHistoryDTO == null){
            throw new IllegalArgumentException("OrderLineHistoryDTO cannot be null");
        }
        OrderLineHistoryEntity entity = new OrderLineHistoryEntity();
        try {
            BeanUtils.copyProperties(entity, orderLineHistoryDTO);
            orderLineHistoryRepository.save(entity);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Finds the order line history entity based on the specified parameters such as order ID, type code, application version, and level information.
     *
     * Referred Procedure - GET_ORDER_DETAILS
     *
     * @return the order line history entity matching the specified criteria, or null if not found
     */

    @Override
    public OrderLineHistoryEntity findByOrderId(@Param("orderId") String orderId,
                                                @Param("orderTypeCode") String orderTypeCode,
                                                @Param("applicationVersion") String applicationVersion,
                                                @Param("l1") String l1,
                                                @Param("l2") String l2,
                                                @Param("l3") String l3,
                                                @Param("l4") String l4,
                                                @Param("mirrorNdRegPossBeforeCollYn") String mirrorNdRegPossBeforeCollYn,
                                                @Param("mirrorNdRegPossBeforeDispYn") String mirrorNdRegPossBeforeDispYn) {
        return orderLineHistoryRepository.findOrderLineHistory(orderId, orderTypeCode, applicationVersion, l1, l2, l3, l4, mirrorNdRegPossBeforeCollYn, mirrorNdRegPossBeforeDispYn);
  }

    /**
     * Finds the order line history entity based on the specified parameters such as order ID, type code, application version, and level information for acknowledgment scenarios.
     *
     * @return the order line history entity matching the specified criteria, or null if not found
     */
    @Override
    public OrderLineHistoryEntity findByOrderIdAck(@Param("orderId") String orderId,
                                                @Param("orderTypeCode") String orderTypeCode,
                                                @Param("applicationVersion") String applicationVersion,
                                                @Param("mirrorNdRegPossBeforeCollYn") String mirrorNdRegPossBeforeCollYn,
                                                @Param("mirrorNdRegPossBeforeDispYn") String mirrorNdRegPossBeforeDispYn) {
        return orderLineHistoryRepository.findOrderLineHistoryAck(orderId, orderTypeCode, applicationVersion, "Y", "Y");
    }
}
