package com.acknowledge.repository;

import com.acknowledge.model.OrderStatusCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Map;

/**
 * The interface Order status code repository.
 */
public interface OrderStatusCodeRepository extends JpaRepository<OrderStatusCode, String > {

    /**
     * Gets order status code.
     *
     * @param orderStatusType the order status type
     * @return the order status code
     */
    @Query(value = " SELECT ORDER_STATUS_CODE  " +
            "    FROM OR_ORDER_STATUS_CODE " +
            "    WHERE ORDER_STATUS_TYPE = :orderStatusType ", nativeQuery = true)

    String getOrderStatusCode(@Param("orderStatusType") String orderStatusType );

    /**
     * Find order status code by type string.
     *
     * @param statusType the status type
     * @return the string
     */
    @Query(value = """
        SELECT ORDER_STATUS_CODE
        FROM OR_ORDER_STATUS_CODE 
        WHERE ORDER_STATUS_TYPE = :statusType
    """, nativeQuery = true)
    String findOrderStatusCodeByType(@Param("statusType") String statusType);


    @Query(value = """
    SELECT ORDER_STATUS_CODE AS V_STATUS_CODE, 'Y' AS V_VALID_YN
    FROM OR_ORDER_STATUS_CODE
    WHERE ORDER_STATUS_TYPE = :statusType
    AND ROWNUM = 1
""", nativeQuery = true)
    Object[] findOrderStatusCodeByTypeForOrderUpdate(@Param("statusType") String statusType);



    /**
     * Find order status type and count object [ ].
     *
     * @param parentOrderId the parent order id
     * @return the object [ ]
     */
    @Query(value = """
        SELECT MAX(order_status_type), COUNT(1)
        FROM OR_ORDER_STATUS_CODE
        WHERE order_status_type NOT IN ('99', '93', '95', '96', '97')
        AND order_status_code IN (
            SELECT order_status
            FROM OR_ORDER
            WHERE parent_order_id = :parentOrderId
        )
    """, nativeQuery = true)
    Object[] findOrderStatusTypeAndCount(@Param("parentOrderId") String parentOrderId);

    /**
     * Find count for order status type 60 integer.
     *
     * @param parentOrderId the parent order id
     * @return the integer
     */
    @Query(value = """
        SELECT COUNT(1)
        FROM OR_ORDER_STATUS_CODE
        WHERE order_status_type = '60'
        AND order_status_type NOT IN ('99', '93', '95', '96', '97')
        AND order_status_code IN (
            SELECT order_status
            FROM OR_ORDER
            WHERE parent_order_id = :parentOrderId
        )
    """, nativeQuery = true)
    Integer findCountForOrderStatusType60(@Param("parentOrderId") String parentOrderId);
}