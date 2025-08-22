package com.order.repository;


import com.order.dto.OrderCatalogItemDto;
import com.order.model.OrderLineHisVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * The interface Order line his vw repository.
 */
@Repository
public interface OrderLineHisVwRepository extends JpaRepository<OrderLineHisVw, Long> {

    /**
     * Find order lines list.
     *
     * @param orderId       the order id
     * @param orderTypeCode the order type code
     * @return the list
     */
    @Query(value = "SELECT o.ORDER_CATALOG_CODE, o.ITEM_NARRATION, o.ORDER_LINE_NUM " +
            "FROM OR_ORDER_LINE_HIS_VW o " +
            "WHERE o.ORDER_ID = :orderId " +
            "AND o.ORDER_TYPE_CODE = :orderTypeCode " +
            "AND o.ITEM_NARRATION IS NOT NULL " +
            "AND NVL(o.ORDER_LINE_STATUS, 'XX') IN ( " +
            "   SELECT os.ORDER_STATUS_CODE " +
            "   FROM OR_ORDER_STATUS_CODE os " +
            "   WHERE os.ORDER_STATUS_TYPE NOT IN ('93', '96', '99')) " +
            "ORDER BY o.ORDER_LINE_NUM",
            nativeQuery = true)
    List<Object> findOrderLines(@Param("orderId") String orderId,
                                  @Param("orderTypeCode") String orderTypeCode);


    /**
     * Find order catalog code string.
     *
     * @param orderId       the order id
     * @param orderTypeCode the order type code
     * @param orderLineNum  the order line num
     * @return the string
     */
    @Query("SELECT o.orderCatalogCode " +
            "FROM OrderLineHisVw o " +
            "WHERE o.orderId = :orderId " +
            "AND o.orderTypeCode = :orderTypeCode " +
            "AND o.orderLineNum = :orderLineNum")
    String findOrderCatalogCode(
            @Param("orderId") String orderId,
            @Param("orderTypeCode") String orderTypeCode,
            @Param("orderLineNum") Integer orderLineNum
    );

    /**
     * Find specimen number by order id and type string.
     *
     * @param orderId       the order id
     * @param orderTypeCode the order type code
     * @return the string
     */
    @Query(value = " SELECT accession_num " +
            "   FROM OR_ORDER_LINE_HIS_VW " +
            "   WHERE order_id = :orderId" +
            "   AND order_type_code = :orderTypeCode" +
            "   AND order_line_num = 1", nativeQuery = true)
    String findSpecimenNumberByOrderIdAndType(@Param("orderId") String orderId, @Param("orderTypeCode") String orderTypeCode);

    /**
     * Gets l or dtl count 1.
     *
     * @param orderId       the order id
     * @param orderTypeCode the order type code
     * @return the l or dtl count 1
     */
    @Query("SELECT COUNT(o) FROM OrderLineHisVw o " +
        "WHERE o.orderId = :orderId " +
        "AND o.orderTypeCode = :orderTypeCode " +
        "AND o.itemNarration IS NOT NULL " +
        "AND COALESCE(o.orderLineStatus, 'XX') IN (SELECT oStatus.orderStatusCode " +
        "FROM OrderStatusCode oStatus " +
        "WHERE oStatus.orderStatusType NOT IN ('93', '96', '99'))")
    int getLOrDtlCount1(@Param("orderId") String orderId, @Param("orderTypeCode") String orderTypeCode);

    @Query(value = "SELECT o.ORD_DATE_TIME FROM OR_ORDER_HIS_VW o WHERE o.ORDER_ID = :orderId ", nativeQuery = true)
    Date findOrderDateTimeByOrderId(@Param("orderId") String orderId);

    @Query(value = "SELECT COUNT(1) FROM OR_ORDER_LINE_HIS_VW " +
            "WHERE ORDER_ID = :orderId " +
            "AND ORDER_TYPE_CODE = :orderTypeCode " +
            "AND ORDER_CATALOG_CODE = :orderCatalogCode",
            nativeQuery = true)
    int countByOrderDetails(@Param("orderId") String orderId,
                            @Param("orderTypeCode") String orderTypeCode,
                            @Param("orderCatalogCode") String orderCatalogCode);

    @Query(value = """
    SELECT o.ORDER_CATALOG_CODE, o.ITEM_NARRATION, o.ORDER_LINE_NUM
    FROM OR_ORDER_LINE_HIS_VW o
    WHERE o.ORDER_ID = :orderId
    AND o.ORDER_TYPE_CODE = :orderTypeCode
    AND o.ITEM_NARRATION IS NOT NULL
    AND NVL(o.ORDER_LINE_STATUS, 'XX') IN (
        SELECT s.ORDER_STATUS_CODE 
        FROM OR_ORDER_STATUS_CODE s
        WHERE s.ORDER_STATUS_TYPE NOT IN ('93','96','99')
    )
    ORDER BY o.ORDER_LINE_NUM
    """, nativeQuery = true)
    List<Object[]> findValidOrderLines(
            @Param("orderId") String orderId,
            @Param("orderTypeCode") String orderTypeCode
    );
    
    @Query("""
            SELECT new com.order.dto.OrderCatalogItemDto(ol.orderCatalogCode, ol.itemNarration)
            FROM OrderLineHisVw ol
            WHERE ol.orderId = :orderId
            AND ol.orderTypeCode = :orderTypeCode
            AND ol.orderLineNum = :orderLineNum
            AND COALESCE(ol.orderLineStatus, 'XX') IN (
                SELECT osc.orderStatusCode
                FROM OrderStatusCode osc
                WHERE osc.orderStatusType IN (:orderStatusTypes)
            )
        """)
    List<OrderCatalogItemDto> findOrderCatalogItems(
            @Param("orderId") String orderId,
            @Param("orderTypeCode") String orderTypeCode,
            @Param("orderLineNum") Integer orderLineNum,
            @Param("orderStatusTypes") List<String> orderStatusTypes);

    @Query(value = """
            SELECT COUNT(1) 
            FROM OR_ORDER_LINE_FIELD_VALUES A, OR_ORDER_LINE_HIS_VW B
            WHERE A.ORDER_ID = :orderId
            AND A.ORDER_ID = B.ORDER_ID
            AND A.ORDER_LINE_NUM = B.ORDER_LINE_NUM
            AND B.ORDER_LINE_STATUS IN (
                SELECT ORDER_STATUS_CODE 
                FROM OR_ORDER_STATUS_CODE 
                WHERE ORDER_STATUS_TYPE NOT IN ('93', '96', '99')
            )
            AND A.order_line_field_mnemonic NOT IN (
                'BLOOD_CATEGORY_RQST', 'BLOOD_CATEGORY_RQST_QTY', 'BLOOD_CATEGORY_RQST_DATE',
                'BLOOD_PROD_RQST', 'BLOOD_PROD_RQST_QTY', 'BLOOD_PROD_RQST_DATE',
                'BLOOD_CATG_RQST_QTY', 'BLOOD_CATG_RQST_DATE', 'BLOOD_CATG_RQST',
                'SPECIMEN_TYPE', 'NURSE_COLLECT_YN', 'REQUEST_COMMENT',
                'REQUEST_COMMENT_DESC', 'PAT_PREPS_TEXT', 'DEPT_INSTRNS',
                'SCHED_ADMIN_TIME', 'BLOOD_CATG_RQST_RMKS', 'BLOOD_PROD_RQST_RMKS',
                'ANATOMY_SITE', 'FIXATIVE', 'TISSUE_DESC', 'ANATOMY_SAMPLE_ID',
                'COLLECTION_STAGE', 'DISPATCH_REQD_YN'
            )
            """, nativeQuery = true)
    int countCatalogExists(@Param("orderId") String orderId);
}
