package com.registration.repository;

import com.registration.dto.OrderStatusSummary;
import com.registration.model.OrderStatusCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;


/**
 * Repository for OrOrderStatusCode.
 */
@Repository
public interface OrderStatusCodeRepository extends JpaRepository<OrderStatusCode, String> {

  @Query("SELECT new com.registration.dto.OrderStatusSummary(MAX(osc.orderStatusType), COUNT(osc)) " +
          "FROM OrderStatusCode osc " +
          "WHERE osc.orderStatusType NOT IN ('99', '93', '95', '96', '97') " +
          "AND osc.orderStatusCode IN (SELECT ol.orderLineStatus FROM OrOrderLine ol " +
          "WHERE ol.parentOrderId = :parentOrderId AND ol.orderCatalogCode = :catalogCode)")
  OrderStatusSummary findMaxOrderStatusTypeAndCount(
          @Param("parentOrderId") String parentOrderId,
          @Param("catalogCode") String catalogCode);

  @Query("SELECT COUNT(osc) FROM OrderStatusCode osc " +
          "WHERE osc.orderStatusType = :orderStatusType " +
          "AND osc.orderStatusType NOT IN ('99', '93', '95', '96', '97') " +
          "AND osc.orderStatusCode IN (SELECT ol.orderLineStatus FROM OrOrderLine ol " +
          "WHERE ol.parentOrderId = :parentOrderId AND ol.orderCatalogCode = :catalogCode)")
  Long countByOrderStatusTypeAndParentOrderId(
          @Param("orderStatusType") String orderStatusType,
          @Param("parentOrderId") String parentOrderId,
          @Param("catalogCode") String catalogCode
  );

  @Query("SELECT new com.registration.dto.OrderStatusSummary(MAX(osc.orderStatusType), COUNT(osc)) " +
          "FROM OrderStatusCode osc " +
          "WHERE osc.orderStatusType NOT IN ('99', '93', '95', '96', '97') " +
          "AND osc.orderStatusCode IN (SELECT o.orderStatus FROM OrOrder o " +
          "WHERE o.parentOrderId = :parentOrderId)")
  OrderStatusSummary findMaxOrderStatusTypeAndCountForOrder(
          @Param("parentOrderId") String parentOrderId
  );

  @Query("SELECT COUNT(osc) FROM OrderStatusCode osc " +
          "WHERE osc.orderStatusType = :orderStatusType " +
          "AND osc.orderStatusType NOT IN ('99', '93', '95', '96', '97') " +
          "AND osc.orderStatusCode IN (SELECT o.orderStatus FROM OrOrder o " +
          "WHERE o.parentOrderId = :parentOrderId)")
  Long countByOrderStatusTypeForOrder(
          @Param("orderStatusType") String orderStatusType,
          @Param("parentOrderId") String parentOrderId
  );

  @Query(value = "SELECT ORDER_STATUS_CODE FROM OR_ORDER_STATUS_CODE WHERE ORDER_STATUS_TYPE IN (:types)", nativeQuery = true)
  List<String> findOrderStatusCodesByTypes(@Param("types") List<String> types);
 
  String findByOrderStatusType(String orderTypeCode);
}