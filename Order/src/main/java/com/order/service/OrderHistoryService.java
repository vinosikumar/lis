package com.order.service;

import com.order.dto.OrderHistoryDTO;
import com.order.model.OrderHistoryEntity;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Service interface for managing Order History.
 */
public interface OrderHistoryService {

    /**
     * Get all order histories.
     */
    List<OrderHistoryDTO> getAllOrderHistories();

    /**
     * Get a specific order history by ID.
     */
    OrderHistoryDTO getOrderHistoryById(String orderId);

    /**
     * Save a new order history.
     */
    void saveOrderHistory(OrderHistoryDTO orderHistoryDTO);

    /**
     * Find order history entity.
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
     * @return the order history entity
     */
    OrderHistoryEntity findOrderHistory(String orderId,
                     String orderTypeCode, String applicationVersion,
                     String l1,
                     String l2,
                     String l3,
                     String l4,
                     String mirrorNdRegPossBeforeCollYn,
                     String mirrorNdRegPossBeforeDispYn);

    /**
     * Find order history entity for acknowledgment scenarios
     *
     * @param orderId                     the order id
     * @param orderTypeCode               the order type code
     * @param applicationVersion          the application version
     * @param mirrorNdRegPossBeforeCollYn the mirror nd reg poss before coll yn
     * @param mirrorNdRegPossBeforeDispYn the mirror nd reg poss before disp yn
     * @return the order history entity
     */
    OrderHistoryEntity findOrderHistoryAck(String orderId,
                                        String orderTypeCode, String applicationVersion,
                                        String mirrorNdRegPossBeforeCollYn,
                                        String mirrorNdRegPossBeforeDispYn);


    /**
     * Validates an item order based on various parameters and retrieves related order details.
     *
     * @param orderId            The unique identifier of the order.
     * @param facilityId         The identifier of the facility associated with the order.
     * @param specimenNo         The specimen number associated with the order.
     * @param languageId         The language identifier for localized responses.
     * @param sectionCode        The section code where the order is being processed.
     * @param applicationVersion The version of the application making the request.
     * @param userId             The identifier of the user making the request.
     * @param ack                Acknowledgment flag for processing order existence.
     * @return A map containing order validation results, patient details, facility information, and other related data.
     * @throws IOException        If an error occurs during API communication.
     * @throws InterruptedException If the thread is interrupted while waiting for a response.
     */
    Map<String, Object> whenValidateItemOrderId(String orderId, String facilityId, Long specimenNo, String languageId,
                                                String sectionCode, String applicationVersion, String userId, Boolean ack, String workStationNo) throws IOException, InterruptedException;

}
