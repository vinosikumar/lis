package com.order.repository;

import com.order.model.OrOrderLineLb;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for performing CRUD operations on OR_ORDER_LINE_LB table.
 */
@Repository
public interface OrOrderLineLbRepository extends JpaRepository<OrOrderLineLb, String> {

  /**
   * Find order line lb or order line lb.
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
   * @return the or order line lb
   */
  @Query(value = """
    SELECT ool.*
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
  OrOrderLineLb findOrderLineLb(@Param("orderId") String orderId,
                                      @Param("orderTypeCode") String orderTypeCode,
                                      @Param("applicationVersion") String applicationVersion,
                                      @Param("l1") String l1,
                                      @Param("l2") String l2,
                                      @Param("l3") String l3,
                                      @Param("l4") String l4,
                                      @Param("mirrorNdRegPossBeforeCollYn") String mirrorNdRegPossBeforeCollYn,
                                      @Param("mirrorNdRegPossBeforeDispYn") String mirrorNdRegPossBeforeDispYn);

  /**
   * Find order line lb or order line lb for acknowledgment scenarios.
   *
   * @param orderId                     the order id
   * @param orderTypeCode               the order type code
   * @param applicationVersion          the application version
   * @param mirrorNdRegPossBeforeCollYn the mirror nd reg poss before coll yn
   * @param mirrorNdRegPossBeforeDispYn the mirror nd reg poss before disp yn
   * @return the or order line lb
   */
  @Query(value = "SELECT ool.*" +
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
  OrOrderLineLb findOrderLineLbAck(@Param("orderId") String orderId,
                                @Param("orderTypeCode") String orderTypeCode,
                                @Param("applicationVersion") String applicationVersion,
                                @Param("mirrorNdRegPossBeforeCollYn") String mirrorNdRegPossBeforeCollYn,
                                @Param("mirrorNdRegPossBeforeDispYn") String mirrorNdRegPossBeforeDispYn);
}