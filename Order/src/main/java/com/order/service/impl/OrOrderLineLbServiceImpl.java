package com.order.service.impl;

import com.order.dto.OrOrderLineLbDTO;
import com.order.model.OrOrderLineLb;
import com.order.repository.OrOrderLineLbRepository;
import com.order.service.OrOrderLineLbService;
import org.springframework.beans.BeanUtils;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of {@link OrOrderLineLbService} for performing CRUD operations on the order lines.
 * <p>
 * This service class handles the business logic for creating, updating, retrieving, and deleting order lines
 * using the repository to interact with the database.
 * </p>
 */
@Service
public class OrOrderLineLbServiceImpl implements OrOrderLineLbService {

    private final OrOrderLineLbRepository orOrderLineLbRepository;

    /**
     * Constructor to initialize the OrOrderLineLbServiceImpl with the given repository.
     *
     * @param orOrderLineLbRepository The repository for accessing order line data in the database.
     */
    public OrOrderLineLbServiceImpl(OrOrderLineLbRepository orOrderLineLbRepository) {
        this.orOrderLineLbRepository = orOrderLineLbRepository;
    }

    /**
     * Creates a new order line in the database.
     * <p>
     * This method takes a {@link OrOrderLineLbDTO} object, converts it to an entity, saves it to the database,
     * and then copies the properties back into the DTO to return.
     * </p>
     *
     * @param dto The DTO containing the order line data to be created.
     * @return The DTO containing the created order line.
     */
    @Override
    public OrOrderLineLbDTO createOrderLine(OrOrderLineLbDTO dto) {
        OrOrderLineLb entity = new OrOrderLineLb();
        BeanUtils.copyProperties(dto, entity);
        entity = orOrderLineLbRepository.save(entity);
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    /**
     * Updates an existing order line in the database.
     * <p>
     * This method finds an existing order line by its orderId, updates its properties using the given DTO,
     * and saves the updated order line back to the database.
     * </p>
     *
     * @param orderId The ID of the order line to be updated.
     * @param dto The DTO containing the updated order line data.
     * @return The DTO containing the updated order line.
     * @throws RuntimeException If the order line with the given orderId is not found.
     */
    @Override
    public OrOrderLineLbDTO updateOrderLine(String orderId, OrOrderLineLbDTO dto) {
        OrOrderLineLb entity = orOrderLineLbRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
        BeanUtils.copyProperties(dto, entity);
        entity = orOrderLineLbRepository.save(entity);
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    /**
     * Retrieves an order line by its orderId.
     * <p>
     * This method fetches the order line from the database by its ID and converts the entity into a DTO.
     * </p>
     *
     * @param orderId The ID of the order line to be retrieved.
     * @return The DTO containing the details of the order line.
     * @throws RuntimeException If the order line with the given orderId is not found.
     */
    @Override
    public OrOrderLineLbDTO getOrderLineById(String orderId) {
        OrOrderLineLb entity = orOrderLineLbRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
        OrOrderLineLbDTO dto = new OrOrderLineLbDTO();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    /**
     * Retrieves all order lines from the database.
     * <p>
     * This method fetches all order lines, converts each entity to a DTO, and returns the list of DTOs.
     * </p>
     *
     * @return A list of DTOs containing the details of all order lines.
     */
    @Override
    public List<OrOrderLineLbDTO> getAllOrderLines() {
        return orOrderLineLbRepository.findAll().stream().map(entity -> {
            OrOrderLineLbDTO dto = new OrOrderLineLbDTO();
            BeanUtils.copyProperties(entity, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    /**
     * Deletes an order line from the database by its orderId.
     * <p>
     * This method deletes the order line identified by the given orderId from the database.
     * </p>
     *
     * @param orderId The ID of the order line to be deleted.
     */
    @Override
    public void deleteOrderLine(String orderId) {
        orOrderLineLbRepository.deleteById(orderId);
    }

    /**
     * Finds an order line based on various parameters, such as order ID, type code, application version, and specific levels.
     * Referred Procedure - GET_ORDER_DETAILS
     *
     * @param orderId                       the ID of the order
     * @param orderTypeCode                 the type code of the order
     * @param applicationVersion            the application version
     * @param l1                            level 1 parameter for filtering
     * @param l2                            level 2 parameter for filtering
     * @param l3                            level 3 parameter for filtering
     * @param l4                            level 4 parameter for filtering
     * @param mirrorNdRegPossBeforeCollYn   indicator for mirror and registration possible before collection (default: "Y")
     * @param mirrorNdRegPossBeforeDispYn   indicator for mirror and registration possible before dispatch (default: "Y")
     * @return the order line object matching the specified criteria, or null if not found
     *
     */

    @Override
    public OrOrderLineLb findByOrderId(@Param("orderId") String orderId,
                                       @Param("orderTypeCode") String orderTypeCode,
                                       @Param("applicationVersion") String applicationVersion,
                                       @Param("l1") String l1,
                                       @Param("l2") String l2,
                                       @Param("l3") String l3,
                                       @Param("l4") String l4,
                                       @Param("mirrorNdRegPossBeforeCollYn") String mirrorNdRegPossBeforeCollYn,
                                       @Param("mirrorNdRegPossBeforeDispYn") String mirrorNdRegPossBeforeDispYn) {
        return orOrderLineLbRepository.findOrderLineLb(orderId, orderTypeCode, applicationVersion, l1, l2, l3, l4, mirrorNdRegPossBeforeCollYn, mirrorNdRegPossBeforeDispYn);
    }

    /**
     * Finds an order line based on various parameters, such as order ID, type code, application version, and specific levels for acknowledgment scenarios.
     *
     * @param orderId                       the ID of the order
     * @param orderTypeCode                 the type code of the order
     * @param applicationVersion            the application version
     * @param mirrorNdRegPossBeforeCollYn   indicator for mirror and registration possible before collection (default: "Y")
     * @param mirrorNdRegPossBeforeDispYn   indicator for mirror and registration possible before dispatch (default: "Y")
     * @return the order line object matching the specified criteria, or null if not found
     *
     */
    @Override
    public OrOrderLineLb findByOrderIdAck(@Param("orderId") String orderId,
                                       @Param("orderTypeCode") String orderTypeCode,
                                       @Param("applicationVersion") String applicationVersion,
                                       @Param("mirrorNdRegPossBeforeCollYn") String mirrorNdRegPossBeforeCollYn,
                                       @Param("mirrorNdRegPossBeforeDispYn") String mirrorNdRegPossBeforeDispYn) {
        return orOrderLineLbRepository.findOrderLineLbAck(orderId, orderTypeCode, applicationVersion, "Y", "Y");
    }
}
