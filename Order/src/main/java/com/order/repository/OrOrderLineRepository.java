package com.order.repository;

import com.order.model.OrOrderLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.sql.Clob;
import java.util.List;
import java.util.Optional;

/**
 * The interface Or order line repository.
 */
@Repository
public interface OrOrderLineRepository extends JpaRepository<OrOrderLine, String> {

  /**
   * Count item int.
   *
   * @param orderId       the order id
   * @param orderTypeCode the order type code
   * @return the int
   */
  @Query("SELECT COUNT(1) " +
      "FROM OrOrderLine o " +
      "WHERE o.orderId = :orderId " +
      "AND o.orderTypeCode = :orderTypeCode " +
      "AND o.orderLineStatus IN (" +
      "   SELECT s.orderStatusCode " +
      "   FROM OrderStatusCode s " +
      "   WHERE s.orderStatusType IN ('99', '93', '95', '96', '97'))")
  int countItem(@Param("orderId") String orderId,
                @Param("orderTypeCode") String orderTypeCode);

  /**
   * Count result int.
   *
   * @param orderId       the order id
   * @param orderTypeCode the order type code
   * @return the int
   */
  @Query("SELECT COUNT(1) " +
      "FROM OrOrderLine o " +
      "WHERE o.orderId = :orderId " +
      "AND o.orderTypeCode = :orderTypeCode " +
      "AND o.orderLineStatus IN (" +
      "   SELECT s.orderStatusCode " +
      "   FROM OrderStatusCode s " +
      "   WHERE s.orderStatusType = '60')")
  int countResult(@Param("orderId") String orderId,
                  @Param("orderTypeCode") String orderTypeCode);

  /**
   * Count processed int.
   *
   * @param orderId       the order id
   * @param orderTypeCode the order type code
   * @return the int
   */
  @Query("SELECT COUNT(1) " +
      "FROM OrOrderLine o " +
      "WHERE o.orderId = :orderId " +
      "AND o.orderTypeCode = :orderTypeCode " +
      "AND o.orderLineStatus IN (" +
      "   SELECT s.orderStatusCode " +
      "   FROM OrderStatusCode s " +
      "   WHERE s.orderStatusType IN ('60', '52'))")
  int countProcessed(@Param("orderId") String orderId,
                  @Param("orderTypeCode") String orderTypeCode);

  /**
   * Check order status code list.
   *
   * @param vStatusType the v status type
   * @return the list
   */
  @Query("SELECT o.orderStatusCode, 'Y' " +
      "FROM OrderStatusCode o " +
      "WHERE o.orderStatusType = :vStatusType")
  List<Object[]> checkOrderStatusCode(@Param("vStatusType") String vStatusType);

  @Query("SELECT 'Y' " +
      "FROM OrOrderLine o " +
      "WHERE o.accessionNum = :specimenNo")
  String findIfAccessionExists(@Param("specimenNo") String specimenNo);

    @Query(value = "SELECT ITEM_NARRATION FROM OR_ORDER_LINE " +
        "WHERE ORDER_ID = :orderId " +
        "AND ORDER_TYPE_CODE = :orderTypeCode " +
        "AND ORDER_CATALOG_CODE = :orderCatalogCode", nativeQuery = true)
    String findItemNarration(@Param("orderId") String orderId,
                             @Param("orderTypeCode") String orderTypeCode,
                             @Param("orderCatalogCode") String orderCatalogCode);

  @Query(value = "SELECT ORDER_COMMENT FROM OR_ORDER_COMMENT WHERE ORDER_ID = :orderId", nativeQuery = true)
  Clob  findClobByOrderId(@Param("orderId") String orderId);





}
