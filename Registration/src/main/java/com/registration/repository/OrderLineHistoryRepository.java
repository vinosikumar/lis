package com.registration.repository;

import com.registration.model.OrderLineHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.*;

/**
 * Repository interface for Order Line History.
 */
@Repository
public interface OrderLineHistoryRepository extends JpaRepository<OrderLineHistoryEntity, String> {

  /**
   * Find by order id order line history entity.
   *
   * @param orderId the order id
   * @return the order line history entity
   */
  OrderLineHistoryEntity findByOrderId(String orderId);

  /**
   * Find order line history list.
   *
   * @param orderId          the order id
   * @param orderTypeCode    the order type code
   * @param orderStatusTypes the order status types
   * @return the list
   */
  @Query(value = "SELECT o.ORDER_LINE_NUM AS orderLineNum, " +
      "SUBSTR(LTRIM(RTRIM(o.ORDER_CATALOG_CODE)), 1, 15) AS testCode, " +
      "NVL(o.BILLED_YN, 'N') AS billed, " +
      "NVL(o.BILL_YN, 'N') AS bill " +
      "FROM OR_ORDER_LINE_HIS_VW o " +
      "WHERE o.ORDER_ID = :orderId " +
      "AND o.ORDER_TYPE_CODE = :orderTypeCode " +
      "AND NVL(o.ORDER_LINE_STATUS, 'XX') IN ( " +
      "    SELECT s.ORDER_STATUS_CODE " +
      "    FROM OR_ORDER_STATUS_CODE s " +
      "    WHERE s.ORDER_STATUS_TYPE IN :orderStatusTypes " +
      ")",
      nativeQuery = true)
  List<Object[]> findOrderLineHistory(
      @Param("orderId") String orderId,
      @Param("orderTypeCode") String orderTypeCode,
      @Param("orderStatusTypes") List<String> orderStatusTypes);

  @Query("SELECT o.itemNarration FROM OrderLineHistoryEntity o " +
      "WHERE o.orderTypeCode = :orderTypeCode " +
      "AND o.orderId = :orderId " +
      "AND o.orderCatalogCode = :testCode " +
      "AND COALESCE(o.orderLineStatus, 'XX') IN (:orderStatusTypes)")
  String findOrderTestComments(@Param("orderTypeCode") String orderTypeCode,
      @Param("orderId") String orderId,
      @Param("testCode") String testCode,
      @Param("orderStatusTypes") List<String> orderStatusTypes);

  @Query(value = "SELECT o.START_DATE_TIME FROM OR_ORDER_LINE_HIS_VW o WHERE o.ORDER_ID = :orderId and o.ORDER_LINE_NUM = :orderLineNumber", nativeQuery = true)
  Date findOrderDateTimeByOrderId(@Param("orderId") String orderId,
      @Param("orderLineNumber") Integer orderLineNumber);

  @Query(value = """
    SELECT ORDER_LINE_STATUS 
    FROM OR_ORDER_LINE_HIS_VW 
    WHERE ORDER_CATALOG_CODE = :orderCatalog 
      AND ORDER_LINE_STATUS NOT IN (
          SELECT ORDER_STATUS_CODE 
          FROM OR_ORDER_STATUS_CODE 
          WHERE ORDER_STATUS_TYPE IN (:orderStatusTypes)
      )
""", nativeQuery = true)
  List<String> getOrderDetails(@Param("orderCatalog") String orderCatalog,
                               @Param("orderStatusTypes") List<String> orderStatusTypes);

  @Query(value = "SELECT o.ORDER_LINE_NUM AS orderLineNum, " +
          "        SUBSTR(LTRIM(RTRIM(o.ORDER_CATALOG_CODE)), 1, 15) AS testCode, " +
          "        NVL(o.BILLED_YN, 'N') AS billed, " +
          "        NVL(o.BILL_YN, 'N') AS bill " +
          "        FROM OR_ORDER_LINE_HIS_VW o " +
          "        WHERE o.ORDER_ID = :orderId " +
          "        AND o.ORDER_TYPE_CODE = :orderTypeCode " +
          "        AND o.ORDER_CATALOG_CODE = :catalogCode ", nativeQuery = true)

  Map<String, Object> getBillDetails(@Param("orderId") String orderId,
                                     @Param("orderTypeCode") String orderTypeCode,
                                     @Param("catalogCode") String catalogCode);

}