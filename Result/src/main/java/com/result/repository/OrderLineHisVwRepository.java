package com.result.repository;

import com.result.model.OrderLineHisVw;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The interface Order line his vw repository.
 */
@Repository
public interface OrderLineHisVwRepository extends JpaRepository<OrderLineHisVw, Long> {

    @Query(value = "SELECT ORDER_ID as orderId, ORDER_CATALOG_CODE as orderCatalogCode " +
            "FROM OR_ORDER_LINE_HIS_VW " +
            "WHERE ORDER_ID = :orderId " +
            "AND ORDER_CATALOG_CODE = :orderCatalogCode " +
            "AND ORDER_LINE_STATUS NOT IN ( " +
            "  SELECT ORDER_STATUS_CODE FROM OR_ORDER_STATUS_CODE " +
            "  WHERE ORDER_STATUS_TYPE IN ('93','96','99') ) FOR UPDATE OF BILLED_YN",
            nativeQuery = true)
    Optional<Map<String, Object>> findByOrderIdAndOrderCatalogCodeAndStatus(
            @Param("orderId") String orderId,
            @Param("orderCatalogCode") String orderCatalogCode);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(value = "SELECT ORDER_ID as orderId, ORDER_TYPE_CODE as orderTypeCode, " +
            "ORDER_CATALOG_CODE as orderCatalogCode, ORDER_LINE_STATUS as orderLineStatus " +
            "FROM OR_ORDER_LINE_HIS_VW " +
            "WHERE ORDER_TYPE_CODE = :orderTypeCode " +
            "AND ORDER_ID = :orderId " +
            "AND ORDER_CATALOG_CODE = :orderCatalogCode " +
            "AND ORDER_LINE_STATUS NOT IN ( " +
            "    SELECT ORDER_STATUS_CODE FROM OR_ORDER_STATUS_CODE " +
            "    WHERE ORDER_STATUS_TYPE IN ('93','96','99'))",
            nativeQuery = true)
    Optional<Map<String, Object>> findByOrderIdAndOrderCatalogCodeAndTypeAndStatus(
            @Param("orderId") String orderId,
            @Param("orderTypeCode") String orderTypeCode,
            @Param("orderCatalogCode") String orderCatalogCode);

    @Query(value = "SELECT ORDER_STATUS_CODE FROM OR_ORDER_STATUS_CODE WHERE ORDER_STATUS_TYPE IN (:types)", nativeQuery = true)
    List<String> findOrderStatusCodesByTypes(@Param("types") List<String> types);

}
