package com.order.repository;

import com.order.dto.OrderCatalogDetailsDTO;
import com.order.model.OrderLineHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Repository interface for Order Line History.
 */
@Repository
public interface OrderLineHistoryRepository extends JpaRepository<OrderLineHistoryEntity, String> {
  /**
   * Find order line history order line history entity.
   *
   * @param orderId                     the order id
   * @param orderTypeCode               the order type code
   * @param applicationVersion          the application version
   * @param l1                          the l 1
   * @param l2                          the l 2
   * @param l3                          the l 3
   * @param l4                          the l 4
   * @param mirrorNdRegPossBeforeCollYn the mirror nd reg poss before coll yn
   * @param mirrorNdRegPossBeforeDispYn the mirror nd reg poss before disp yn
   * @return the order line history entity
   */
  @Query(value = """
          SELECT olh.*
          FROM or_order_his_vw oh
          JOIN or_order_line_his_vw olh 
              ON oh.order_id = olh.order_id
          JOIN or_order_line_lb ool 
              ON olh.order_id = ool.order_id
             AND olh.order_line_num = ool.order_line_num
          WHERE oh.order_id = :orderId
            AND olh.order_id = :orderId
            AND ool.order_id = :orderId
            AND olh.order_line_num = 1
            AND oh.order_type_code = :orderTypeCode
            AND olh.start_date_time < (TRUNC(SYSDATE) + 1)
            AND (
                  (NVL(ool.coll_label_gen_rule, 'N') IN ('G','X') 
                   AND NVL(:mirrorNdRegPossBeforeCollYn, 'N') = 'N')
               OR (NVL(ool.coll_label_gen_rule, 'N') IN ('G','X','P') 
                   AND NVL(:mirrorNdRegPossBeforeCollYn, 'N') = 'Y')
                )
            AND (
                  NVL(:mirrorNdRegPossBeforeCollYn, 'N') = 'Y'
               OR (:applicationVersion = '4.1' AND NVL(ool.coll_reqd_yn, 'N') = 'N')
               OR (
                     (:applicationVersion = '4.1' AND NVL(ool.coll_reqd_yn, 'N') = 'Y' 
                      AND NVL(ool.specimen_collect_yn, 'N') = 'Y')
                  OR (:applicationVersion = '2.1' AND NVL(ool.specimen_collect_yn, 'N') = 'Y')
                  )
                )
            AND (
                  NVL(:mirrorNdRegPossBeforeDispYn, 'N') = 'Y'
               OR NVL(ool.dispatch_reqd_yn, 'N') = 'N'
               OR (NVL(ool.dispatch_reqd_yn, 'N') = 'Y' 
                   AND NVL(ool.specimen_dispatch_yn, 'N') = 'Y')
                )
            AND NVL(oh.performing_facility_id, oh.ordering_facility_id) = 'QF'
            AND EXISTS (
                  SELECT 1
                  FROM or_order_status_code osc
                  WHERE osc.order_status_code = oh.order_status
                    AND osc.order_status_type IN (:l1, :l2, :l3, :l4)
                )
          """, nativeQuery = true)
  OrderLineHistoryEntity findOrderLineHistory(@Param("orderId") String orderId,
                                              @Param("orderTypeCode") String orderTypeCode,
                                              @Param("applicationVersion") String applicationVersion,
                                              @Param("l1") String l1,
                                              @Param("l2") String l2,
                                              @Param("l3") String l3,
                                              @Param("l4") String l4,
                                              @Param("mirrorNdRegPossBeforeCollYn") String mirrorNdRegPossBeforeCollYn,
                                              @Param("mirrorNdRegPossBeforeDispYn") String mirrorNdRegPossBeforeDispYn);

  /**
   * Find order line history order line history entity for acknowledgment scenarios.
   *
   * @param orderId                     the order id
   * @param orderTypeCode               the order type code
   * @param applicationVersion          the application version
   * @param mirrorNdRegPossBeforeCollYn the mirror nd reg poss before coll yn
   * @param mirrorNdRegPossBeforeDispYn the mirror nd reg poss before disp yn
   * @return the order line history entity
   */
  @Query(value = "SELECT olh.* " +
          "FROM or_order_his_vw oh " +
          "JOIN or_order_line_his_vw olh ON oh.order_id = olh.order_id " +
          "JOIN or_order_line_lb ool ON olh.order_id = ool.order_id " +
          "WHERE oh.order_id = :orderId " +
          "AND olh.ORDER_ID = :orderId " +
          "AND ool.order_id = :orderId " +
          "AND olh.order_line_num = ool.order_line_num " +
          "AND olh.order_line_num = 1 " +
          "AND oh.order_type_code = :orderTypeCode " +
          "AND olh.start_Date_Time < (CURRENT_DATE + 1) " +
          "AND ( " +
          "(COALESCE(ool.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X') AND COALESCE(:mirrorNdRegPossBeforeCollYn, 'N') = 'N') OR " +
          "(COALESCE(ool.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X', 'P') AND COALESCE(:mirrorNdRegPossBeforeCollYn, 'N') = 'Y') " +
          ") " +
          "AND ( " +
          "COALESCE(:mirrorNdRegPossBeforeCollYn, 'N') = 'Y' OR " +
          "(:applicationVersion = '4.1' AND COALESCE(ool.COLL_REQD_YN, 'N') = 'N') OR " +
          "( " +
          "(:applicationVersion = '4.1' AND COALESCE(ool.COLL_REQD_YN, 'N') = 'Y' AND COALESCE(ool.SPECIMEN_COLLECT_REMARKS, 'N') = 'Y') OR " +
          "(:applicationVersion = '2.1' AND COALESCE(ool.SPECIMEN_COLLECT_YN, 'N') = 'Y') " +
          ") " +
          ") " +
          "AND ( " +
          "COALESCE(:mirrorNdRegPossBeforeDispYn, 'N') = 'Y' OR " +
          "COALESCE(ool.DISPATCH_REQD_YN, 'N') = 'N' OR " +
          "(COALESCE(ool.DISPATCH_REQD_YN, 'N') = 'Y' AND COALESCE(ool.SPECIMEN_DISPATCH_YN, 'N') = 'Y') " +
          ") " +
          "AND COALESCE(oh.performing_facility_Id, oh.ordering_Facility_Id) = 'QF' ",
          nativeQuery = true)
  OrderLineHistoryEntity findOrderLineHistoryAck(@Param("orderId") String orderId,
                                              @Param("orderTypeCode") String orderTypeCode,
                                              @Param("applicationVersion") String applicationVersion,
                                              @Param("mirrorNdRegPossBeforeCollYn") String mirrorNdRegPossBeforeCollYn,
                                              @Param("mirrorNdRegPossBeforeDispYn") String mirrorNdRegPossBeforeDispYn);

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

  /**
   * Gets accession number.
   *
   * @param vOrderId      the v order id
   * @param vOrderLineNum the v order line num
   * @return the accession number
   */
  @Query("SELECT o.accessionNum " +
      "FROM OrderLineHistoryEntity o " +
      "WHERE o.orderId = :vOrderId " +
      "AND o.orderLineNum = :vOrderLineNum")
  String getAccessionNumber(@Param("vOrderId") String vOrderId, @Param("vOrderLineNum") Integer vOrderLineNum);

  /**
   * Gets l or dtl count 1.
   *
   * @param orderId the order id
   * @return the l or dtl count 1
   */
  @Query("SELECT COUNT(o) " +
      "FROM OrderLineHistoryEntity o " +
      "WHERE o.orderId = :orderId " +
      "AND o.orderLineStatus IN (" +
      "   SELECT os.orderStatusCode " +
      "   FROM OrderStatusCode os " +
      "   WHERE os.orderStatusType NOT IN ('93', '96', '99'))")
  Integer getLOrDtlCount1(@Param("orderId") String orderId);
  
  @Query(value = "SELECT ORDER_CATALOG_CODE, ITEM_NARRATION, ORDER_LINE_NUM " +
          "FROM OR_ORDER_LINE_HIS_VW " +
          "WHERE ORDER_ID = ?1 " +
          "AND ORDER_TYPE_CODE = ?2 " +
          "AND ITEM_NARRATION IS NOT NULL " +
          "AND NVL(ORDER_LINE_STATUS, 'XX') IN (SELECT ORDER_STATUS_CODE " +
          "FROM OR_ORDER_STATUS_CODE " +
          "WHERE ORDER_STATUS_TYPE NOT IN ('93','96','99')) " +
          "ORDER BY ORDER_LINE_NUM", 
          nativeQuery = true)
  List<Object[]> findFilteredOrderCatalogDetailsNative(String orderId, String orderTypeCode);

  @Query(value = "SELECT ORDER_CATALOG_CODE as orderCatalogCode, ITEM_NARRATION as itemNarration " +
          "FROM OR_ORDER_LINE_HIS_VW " +
          "WHERE ORDER_ID = :orderId " +
          "AND ORDER_TYPE_CODE = :orderTypeCode " +
          "AND ORDER_LINE_NUM = :orderLineNum " +
          "AND NVL(ORDER_LINE_STATUS, 'XX') IN ( " +
          "    SELECT ORDER_STATUS_CODE " +
          "    FROM OR_ORDER_STATUS_CODE " +
          "    WHERE ORDER_STATUS_TYPE NOT IN ('93', '96', '99'))",  
          nativeQuery = true)
  Map<String, Object> findOrderCatalogAndNarration(
          @Param("orderId") String orderId, 
          @Param("orderTypeCode") String orderTypeCode, 
          @Param("orderLineNum") Integer orderLineNum);
}