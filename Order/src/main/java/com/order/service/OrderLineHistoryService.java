package com.order.service;

import com.order.dto.OrderLineHistoryDTO;
import com.order.model.OrderLineHistoryEntity;

import java.util.List;

/**
 * Service interface for managing Order Line History.
 */
public interface OrderLineHistoryService {

    /**
     * Get all order line histories.
     */
    List<OrderLineHistoryDTO> getAllOrderLineHistories();

    /**
     * Get a specific order line history by ID.
     */
    OrderLineHistoryDTO getOrderLineHistoryById(String orderId);

    /**
     * Save a new order line history.
     */
    void saveOrderLineHistory(OrderLineHistoryDTO orderLineHistoryDTO);

    /**
     * Find by order id order line history entity.
     *
     * @param orderId                     the order id
     * @param orderTypeCode               the order type code
     * @param applicationVersion          the application version
     * @param l1                          the l 1
     * @param l2                          the l 2
     * @param l3                          the l 3
     * @param l4                          the l 4
     * @param mirrorNdRegPossBeforeCollYn the mirror nd reg poss before coll yn
     * @param mirrorNdRegPossBeforeDispYn the mirror nd reg poss before disp yn
     * @return the order line history entity
     */
    OrderLineHistoryEntity findByOrderId(String orderId,
                                         String orderTypeCode, String applicationVersion,
                                         String l1,
                                         String l2,
                                         String l3,
                                         String l4,
                                         String mirrorNdRegPossBeforeCollYn,
                                         String mirrorNdRegPossBeforeDispYn);

    /**
     * Find by order id order line history entity for acknowledgment scenarios.
     *
     * @param orderId                     the order id
     * @param orderTypeCode               the order type code
     * @param applicationVersion          the application version
     * @param mirrorNdRegPossBeforeCollYn the mirror nd reg poss before coll yn
     * @param mirrorNdRegPossBeforeDispYn the mirror nd reg poss before disp yn
     * @return the order line history entity
     */
    OrderLineHistoryEntity findByOrderIdAck(String orderId,
                                         String orderTypeCode, String applicationVersion,
                                         String mirrorNdRegPossBeforeCollYn,
                                         String mirrorNdRegPossBeforeDispYn);

}
