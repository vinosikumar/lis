package com.registration.repository;

import com.registration.dto.OrderLineDetail;
import com.registration.model.OrOrderLineHisVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Repository interface for Order Line History.
 */
@Repository
public interface OrOrderLineHisVwRepository extends JpaRepository<OrOrderLineHisVw, String> {

    @Query(value = """
        SELECT NVL(BILLED_YN, 'N') 
        FROM OR_ORDER_LINE_HIS_VW 
        WHERE ORDER_ID = :orderId 
          AND ORDER_CATALOG_CODE = :orderCatalogCode 
          AND ORDER_LINE_STATUS NOT IN (
              SELECT ORDER_STATUS_CODE 
              FROM OR_ORDER_STATUS_CODE 
              WHERE ORDER_STATUS_TYPE IN ('93', '96', '99')
          ) 
        FOR UPDATE BILLED_YN
        """, nativeQuery = true)
    String findBilledStatusForUpdate(
            @Param("orderId") String orderId,
            @Param("orderCatalogCode") String orderCatalogCode);

    @Modifying
    @Transactional
    @Query(value = """
        UPDATE OR_ORDER_LINE_HIS_VW 
        SET BILLED_YN = :billedYn 
        WHERE ORDER_ID = :orderId 
          AND ORDER_CATALOG_CODE = :orderCatalogCode 
          AND ORDER_LINE_STATUS NOT IN (
              SELECT ORDER_STATUS_CODE 
              FROM OR_ORDER_STATUS_CODE 
              WHERE ORDER_STATUS_TYPE IN ('93', '96', '99')
          )
        """, nativeQuery = true)
    void updateBilledStatus(
            @Param("billedYn") String billedYn,
            @Param("orderId") String orderId,
            @Param("orderCatalogCode") String orderCatalogCode);

    @Query(value = """
        SELECT NVL(BILLED_YN, 'N'), ORDER_LINE_NUM 
        FROM OR_ORDER_LINE_HIS_VW 
        WHERE ORDER_TYPE_CODE = :orderTypeCode 
          AND ORDER_ID = :orderId 
          AND ORDER_CATALOG_CODE = :orderCatalogCode 
          AND ORDER_LINE_STATUS NOT IN (
              SELECT ORDER_STATUS_CODE 
              FROM OR_ORDER_STATUS_CODE 
              WHERE ORDER_STATUS_TYPE IN ('93', '96', '99')
          ) 
        FOR UPDATE BILLED_YN
        """, nativeQuery = true)
    Object[] findBilledStatusAndOrderLineNumForUpdate(
            @Param("orderTypeCode") String orderTypeCode,
            @Param("orderId") String orderId,
            @Param("orderCatalogCode") String orderCatalogCode);

    @Modifying
    @Transactional
    @Query(value = """
        UPDATE OR_ORDER_LINE_HIS_VW 
        SET BILLED_YN = :billedYn 
        WHERE ORDER_TYPE_CODE = :orderTypeCode 
          AND ORDER_ID = :orderId 
          AND ORDER_CATALOG_CODE = :orderCatalogCode 
          AND ORDER_LINE_STATUS NOT IN (
              SELECT ORDER_STATUS_CODE 
              FROM OR_ORDER_STATUS_CODE 
              WHERE ORDER_STATUS_TYPE IN ('93', '96', '99')
          )
        """, nativeQuery = true)
    int updateBilledStatus(
            @Param("billedYn") String billedYn,
            @Param("orderTypeCode") String orderTypeCode,
            @Param("orderId") String orderId,
            @Param("orderCatalogCode") String orderCatalogCode);

    @Query(value = "SELECT ORDER_LINE_NUM FROM OR_ORDER_LINE_HIS_VW " +
            "WHERE ORDER_ID = :orderId " +
            "AND ORDER_CATALOG_CODE IN ( " +
            "    SELECT A.ORDER_CATALOG_CODE " +
            "    FROM OR_ORDER_CATALOG A, RL_PARAM B " +
            "    WHERE A.CONTR_MSR_PANEL_ID = B.XMATCH_TEST_CODE " +
            "    AND A.CONTR_MOD_ID = 'RL' " +
            ")",
            nativeQuery = true)
    Integer findOrderLineNumByOrderIdAndCatalogCode(@Param("orderId") String orderId);

    @Query("SELECT new com.registration.dto.OrderLineDetail(o.orderLineNum, o.orderCatalogCode, " +
            "o.billed, o.orderQty, o.orderUom) FROM OrOrderLineHisVw o " +
            "WHERE o.orderId = :orderId AND o.orderTypeCode = :orderTypeCode " +
            "AND (o.orderLineStatus IS NULL OR o.orderLineStatus IN :statusCodes) " +
            "ORDER BY o.orderLineNum")
    List<OrderLineDetail> findOrderLinesByOrderIdAndTypeCodeAndStatus(
            @Param("orderId") String orderId,
            @Param("orderTypeCode") String orderTypeCode,
            @Param("statusCodes") List<String> statusCodes);

    @Query(value = """
    SELECT COUNT(*)
    FROM or_order_format_hdr hdr
    JOIN or_order_format_dtl dtl ON hdr.format_id = dtl.format_id
    WHERE hdr.format_level = 'L'
    AND hdr.order_category = 'LB'
    AND hdr.order_type_code = :orderTypeCode
    AND (hdr.order_catalog_code = '*ALL'
         OR EXISTS (
            SELECT 1 FROM or_order_line_his_vw olh
            WHERE olh.order_catalog_code = hdr.order_catalog_code
            AND olh.order_id = :orderId
        ))
    AND dtl.field_or_template_mnemonic = 'ANATOMY_SAMPLE_ID'
    """, nativeQuery = true)
    int countOrderFormats(@Param("orderTypeCode") String orderTypeCode,
                          @Param("orderId") String orderId);

}