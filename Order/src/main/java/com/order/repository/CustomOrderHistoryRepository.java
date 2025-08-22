package com.order.repository;

import com.order.model.OrderHistoryEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Custom repository interface for handling dynamic sorting and pagination
 * for hospital orders queries.
 */
public interface CustomOrderHistoryRepository {

    /**
     * Gets hospital orders with dynamic sorting and pagination.
     * This method ensures that the sorting is applied correctly and consistently
     * across different pages of results.
     *
     * @param orderTypeCode       the order type code
     * @param facilityId          the facility id
     * @param regPossBeforeCollYn the reg poss before coll yn
     * @param applicationVersion  the application version
     * @param regPossBeforeDispYn the reg poss before disp yn
     * @param priority            the priority
     * @param orderStatusTypes    the order status types
     * @param performSiteCode     the perform site code
     * @param searchKeyword       the search keyword
     * @param pageable            the pageable with sort information
     * @return a page of OrderHistoryEntity objects
     */
    Page<OrderHistoryEntity> getHospitalOrdersWithDynamicSort(
            String orderTypeCode,
            String facilityId,
            String regPossBeforeCollYn,
            String applicationVersion,
            String regPossBeforeDispYn,
            String priority,
            String[] orderStatusTypes,
            String performSiteCode,
            String searchKeyword,
            Pageable pageable
    );
} 