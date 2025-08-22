package com.acknowledge.repository;


import com.acknowledge.model.OrderHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * The interface Order history repository.
 */
public interface OrderHistoryRepository extends JpaRepository<OrderHistoryEntity, String> {
    /**
     * Gets order date.
     *
     * @param orderId       the order id
     * @param orderTypeCode the order type code
     * @return the order date
     */
    @Query(value = "SELECT TO_CHAR (ord_date_time, 'DD/MM/YYYY') " +
            "     FROM or_order_his_vw " +
            "    WHERE order_id = :orderId " +
            "      AND order_type_code = :orderTypeCode ", nativeQuery = true)
    String getOrderDate(@Param("orderId") String orderId,
                        @Param("orderTypeCode") String orderTypeCode);

    /**
     * Gets total days.
     *
     * @param orderDate the order date
     * @return the total days
     */
    @Query(value = "  SELECT rl_get_day_in_year (TO_DATE (:orderDate, 'DD/MM/YYYY')) " +
            "     AS tot_days " +
            "     FROM DUAL ", nativeQuery = true)
    String getTotalDays(@Param("orderDate") String orderDate);


    /**
     * Find order status for update string.
     *
     * @param orderId       the order id
     * @param orderTypeCode the order type code
     * @return the string
     */
    @Query(value = """
        SELECT ORDER_STATUS
        FROM OR_ORDER
        WHERE ORDER_ID = :orderId AND ORDER_TYPE_CODE = :orderTypeCode
        FOR UPDATE
    """, nativeQuery = true)
    String findOrderStatusForUpdate(@Param("orderId") String orderId,
                                    @Param("orderTypeCode") String orderTypeCode);


    /**
     * Update order status.
     *
     * @param orderStatusCode  the order status code
     * @param resultStatusCode the result status code
     * @param cancelReason     the cancel reason
     * @param statusType       the status type
     * @param orderId          the order id
     * @param orderTypeCode    the order type code
     * @param userId           the user id
     * @param modifiedDate     the modified date
     */
    @Modifying
    @Transactional
    @Query(value = """
        UPDATE OR_ORDER
        SET ORDER_STATUS = :orderStatusCode,
            result_status = :resultStatusCode,
            can_reason = CASE WHEN :statusType = '96' THEN :cancelReason ELSE NULL END,
            modified_by_id = :userId,
            modified_date = :modifiedDate
        WHERE ORDER_ID = :orderId
        AND ORDER_TYPE_CODE = :orderTypeCode
    """, nativeQuery = true)
    void updateOrderStatus(@Param("orderStatusCode") String orderStatusCode,
                           @Param("resultStatusCode") String resultStatusCode,
                           @Param("cancelReason") String cancelReason,
                           @Param("statusType") String statusType,
                           @Param("orderId") String orderId,
                           @Param("orderTypeCode") String orderTypeCode,
                           @Param("userId") String userId,
                           @Param("modifiedDate") LocalDateTime modifiedDate);


    /**
     * Find order status details object [ ].
     *
     * @param orderId       the order id
     * @param orderTypeCode the order type code
     * @return the object [ ]
     */
    @Query(value = """
        SELECT ORDER_STATUS, cont_order_ind, parent_order_id
        FROM OR_ORDER
        WHERE ORDER_ID = :orderId AND ORDER_TYPE_CODE = :orderTypeCode
        FOR UPDATE
    """, nativeQuery = true)
    Object[] findOrderStatusDetails(@Param("orderId") String orderId, @Param("orderTypeCode") String orderTypeCode);

    /**
     * Update order.
     *
     * @param orderStatus   the order status
     * @param resultStatus  the result status
     * @param userId        the user id
     * @param modifiedDate  the modified date
     * @param orderId       the order id
     * @param orderTypeCode the order type code
     */
    @Modifying
    @Transactional
    @Query(value = """
        UPDATE OR_ORDER
        SET ORDER_STATUS = :orderStatus,
            result_status = :resultStatus,
            modified_by_id = :userId,
            modified_date = :modifiedDate
        WHERE ORDER_ID = :orderId AND ORDER_TYPE_CODE = :orderTypeCode
    """, nativeQuery = true)
    void updateOrder(@Param("orderStatus") String orderStatus, @Param("resultStatus") String resultStatus,
                     @Param("userId") String userId, @Param("modifiedDate") LocalDateTime modifiedDate,
                     @Param("orderId") String orderId, @Param("orderTypeCode") String orderTypeCode);

    /**
     * Find order line details list.
     *
     * @param orderId the order id
     * @return the list
     */
    @Query(value = """
        SELECT ORDER_ID, SPECIMEN_COLLECT_DATE_TIME,
               NVL(SPECIMEN_COLLECT_YN, 'N') AS SPECIMEN_COLLECT_YN,
               NVL(coll_reqd_yn, 'N') AS coll_reqd_yn
        FROM OR_ORDER_LINE_LB
        WHERE ORDER_ID = :orderId
        FOR UPDATE OF SPECIMEN_COLLECT_DATE_TIME
    """, nativeQuery = true)
    List<Object[]> findOrderLineDetails(@Param("orderId") String orderId);

    /**
     * Update order line.
     *
     * @param orderId           the order id
     * @param specCollnDateTime the spec colln date time
     */
    @Modifying
    @Transactional
    @Query(value = """
        UPDATE OR_ORDER_LINE_LB
        SET SPECIMEN_COLLECT_DATE_TIME = CASE WHEN SPECIMEN_COLLECT_DATE_TIME IS NULL 
                                              THEN TO_DATE(:specCollnDateTime, 'DD/MM/YYYY HH24:MI:SS') 
                                              ELSE SPECIMEN_COLLECT_DATE_TIME END,
            SPECIMEN_COLLECT_YN = CASE WHEN SPECIMEN_COLLECT_YN = 'N' THEN 'Y' ELSE SPECIMEN_COLLECT_YN END
        WHERE ORDER_ID = :orderId
    """, nativeQuery = true)
    void updateOrderLine(@Param("orderId") String orderId, @Param("specCollnDateTime") LocalDateTime specCollnDateTime);

    /**
     * Update category number.
     *
     * @param categoryNumber the category number
     * @param orderId        the order id
     */
    @Modifying
    @Transactional
    @Query(value = """ 
            UPDATE OR_ORDER o
            SET o.CATEGORY_NUMBER = :categoryNumber
            WHERE o.ORDER_ID = :orderId
            """, nativeQuery = true)
    void updateCategoryNumber( @Param("categoryNumber") String categoryNumber,@Param("orderId") String orderId);

    @Query(value = "SELECT SYS_CONTEXT('USERENV', 'SESSIONID') FROM DUAL", nativeQuery = true)
    Long getCurrentSessionId();
}