package com.order.service;

import com.order.dto.OrOrderLineLbDTO;
import com.order.model.OrOrderLineLb;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Service interface for performing CRUD operations on OR_ORDER_LINE_LB.
 * <p>
 * This interface defines the methods that will be implemented by the service class to handle the
 * business logic for creating, updating, retrieving, and deleting order line entries in the system.
 * </p>
 */
public interface OrOrderLineLbService {

    /**
     * Creates a new order line.
     * <p>
     * This method is responsible for creating a new order line entry in the database.
     * It accepts an {@link OrOrderLineLbDTO} object containing the details of the order line to be created.
     * </p>
     *
     * @param dto The DTO containing the details of the order line to be created.
     * @return The DTO containing the created order line details.
     */
    OrOrderLineLbDTO createOrderLine(OrOrderLineLbDTO dto);

    /**
     * Updates an existing order line based on the provided order ID.
     * <p>
     * This method is responsible for updating an existing order line entry in the database.
     * It accepts the order ID and an {@link OrOrderLineLbDTO} containing the updated details of the order line.
     * </p>
     *
     * @param orderId The ID of the order line to be updated.
     * @param dto The DTO containing the updated details of the order line.
     * @return The DTO containing the updated order line details.
     */
    OrOrderLineLbDTO updateOrderLine(String orderId, OrOrderLineLbDTO dto);

    /**
     * Retrieves an order line by its ID.
     * <p>
     * This method retrieves an order line entry from the database based on the provided order ID.
     * It returns the order line details in the form of an {@link OrOrderLineLbDTO}.
     * </p>
     *
     * @param orderId The ID of the order line to be retrieved.
     * @return The DTO containing the details of the retrieved order line.
     */
    OrOrderLineLbDTO getOrderLineById(String orderId);

    /**
     * Retrieves all order lines.
     * <p>
     * This method retrieves all order line entries from the database and returns them as a list of
     * {@link OrOrderLineLbDTO} objects.
     * </p>
     *
     * @return A list of DTOs containing the details of all order lines.
     */
    List<OrOrderLineLbDTO> getAllOrderLines();

    /**
     * Deletes an order line by its ID.
     * <p>
     * This method deletes an existing order line from the database based on the provided order ID.
     * </p>
     *
     * @param orderId The ID of the order line to be deleted.
     */
    void deleteOrderLine(String orderId);

    /**
     * Find by order id or order line lb.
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
     * @return the or order line lb
     */
    OrOrderLineLb findByOrderId(@Param("orderId") String orderId,
                                @Param("orderTypeCode") String orderTypeCode,
                                @Param("applicationVersion") String applicationVersion,
                                @Param("l1") String l1,
                                @Param("l2") String l2,
                                @Param("l3") String l3,
                                @Param("l4") String l4,
                                @Param("mirrorNdRegPossBeforeCollYn") String mirrorNdRegPossBeforeCollYn,
                                @Param("mirrorNdRegPossBeforeDispYn") String mirrorNdRegPossBeforeDispYn);

    /**
     * Find by order id or order line lb for acknowledgment scenarios.
     *
     * @param orderId                     the order id
     * @param orderTypeCode               the order type code
     * @param applicationVersion          the application version
     * @param mirrorNdRegPossBeforeCollYn the mirror nd reg poss before coll yn
     * @param mirrorNdRegPossBeforeDispYn the mirror nd reg poss before disp yn
     * @return the or order line lb
     */
    OrOrderLineLb findByOrderIdAck(@Param("orderId") String orderId,
                                @Param("orderTypeCode") String orderTypeCode,
                                @Param("applicationVersion") String applicationVersion,
                                @Param("mirrorNdRegPossBeforeCollYn") String mirrorNdRegPossBeforeCollYn,
                                @Param("mirrorNdRegPossBeforeDispYn") String mirrorNdRegPossBeforeDispYn);
}