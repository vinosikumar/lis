package com.order.repository;

import com.order.model.OrderHistoryEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Order History.
 */
@Repository
public interface OrderHistoryRepository extends JpaRepository<OrderHistoryEntity, String>, CustomOrderHistoryRepository {

  /**
   * Find order history entity.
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
   * @return the order history entity
   */
  @Query(value = "SELECT oh.*, " +
          "olh.start_Date_Time, " +
          "ool.specimen_type, " +
          "ool.SPECIMEN_COLLECT_DATE_TIME " +
          "FROM or_order_his_vw oh " +
          "JOIN or_order_line_his_vw olh ON oh.order_id = olh.order_id " +
          "JOIN or_order_line_lb ool ON olh.order_id = ool.order_id " +
          "WHERE oh.order_id = :orderId " +
          "AND olh.ORDER_ID = :orderId " +
          "AND ool.order_id = :orderId " +
          "AND olh.order_line_num = ool.order_line_num " +
          "AND olh.order_line_num = 1 " +
          "AND oh.order_type_code = :orderTypeCode " +
          "AND olh.start_Date_Time < (TRUNC(SYSDATE) + 1) " +
          "AND ( " +
          "(NVL(ool.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X') AND NVL(:mirrorNdRegPossBeforeCollYn, 'N') = 'N') OR " +
          "(NVL(ool.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X', 'P') AND NVL(:mirrorNdRegPossBeforeCollYn, 'N') = 'Y') " +
          ") " +
          "AND ( " +
          "NVL(:mirrorNdRegPossBeforeCollYn, 'N') = 'Y' OR " +
          "(:applicationVersion = '4.1' AND NVL(ool.COLL_REQD_YN, 'N') = 'N') OR " +
          "( " +
          "(:applicationVersion = '4.1' AND NVL(ool.COLL_REQD_YN, 'N') = 'Y' AND NVL(ool.SPECIMEN_COLLECT_REMARKS, 'N') = 'Y') OR " +
          "(:applicationVersion = '2.1' AND NVL(ool.SPECIMEN_COLLECT_YN, 'N') = 'Y') " +
          ") " +
          ") " +
          "AND ( " +
          "NVL(:mirrorNdRegPossBeforeDispYn, 'N') = 'Y' OR " +
          "NVL(ool.DISPATCH_REQD_YN, 'N') = 'N' OR " +
          "(NVL(ool.DISPATCH_REQD_YN, 'N') = 'Y' AND NVL(ool.SPECIMEN_DISPATCH_YN, 'N') = 'Y') " +
          ") " +
          "AND NVL(oh.performing_facility_Id, oh.ordering_Facility_Id) = 'QF' " +
          "AND oh.ORDER_STATUS IN ( " +
          "SELECT osc.ORDER_STATUS_CODE " +
          "FROM OR_ORDER_STATUS_CODE osc " +
          "WHERE osc.ORDER_STATUS_TYPE IN (:l1, :l2, :l3, :l4) " +
          ")",
          nativeQuery = true)
  OrderHistoryEntity findOrderHistory(@Param("orderId") String orderId,
                                      @Param("orderTypeCode") String orderTypeCode,
                                      @Param("applicationVersion") String applicationVersion,
                                      @Param("l1") String l1,
                                      @Param("l2") String l2,
                                      @Param("l3") String l3,
                                      @Param("l4") String l4,
                                      @Param("mirrorNdRegPossBeforeCollYn") String mirrorNdRegPossBeforeCollYn,
                                      @Param("mirrorNdRegPossBeforeDispYn") String mirrorNdRegPossBeforeDispYn);

  /**
   * Find order history entity for acknowledgment scenarios.
   *
   * @param orderId                     the order id
   * @param orderTypeCode               the order type code
   * @param applicationVersion          the application version
   * @param mirrorNdRegPossBeforeCollYn the mirror nd reg poss before coll yn
   * @param mirrorNdRegPossBeforeDispYn the mirror nd reg poss before disp yn
   * @return the order history entity
   */
  @Query(value = "SELECT oh.*, " +
          "olh.start_Date_Time, " +
          "ool.specimen_type, " +
          "ool.SPECIMEN_COLLECT_DATE_TIME " +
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
  OrderHistoryEntity findOrderHistoryAck(@Param("orderId") String orderId,
                                      @Param("orderTypeCode") String orderTypeCode,
                                      @Param("applicationVersion") String applicationVersion,
                                      @Param("mirrorNdRegPossBeforeCollYn") String mirrorNdRegPossBeforeCollYn,
                                      @Param("mirrorNdRegPossBeforeDispYn") String mirrorNdRegPossBeforeDispYn);

  /**
   * Find by order id order history entity.
   *
   * @param orderId the order id
   * @return the order history entity
   */
  OrderHistoryEntity findByOrderId(String orderId);


  /**
   * Gets order id by passing facility.
   *
   * @param facilityId the facility id
   * @param specimenNo the specimen no
   * @return the order id by passing facility
   */
  @Query(value = """
        SELECT A.order_id
        FROM OR_ORDER_HIS_VW A
        JOIN OR_ORDER_LINE_HIS_VW B ON A.order_id = B.order_id
        WHERE B.accession_num = :specimenNo
        AND NVL(A.performing_facility_id, A.ordering_facility_id) = :facilityId
        AND NVL(A.cont_order_ind, 'DO') IN ('DS', 'DO')
        AND A.ORDER_STATUS NOT IN (
            SELECT ORDER_STATUS_CODE
            FROM OR_ORDER_STATUS_CODE
            WHERE ORDER_STATUS_TYPE IN ('93', '96', '99')
        )
        AND B.order_line_num = 1
        """, nativeQuery = true)
  Optional<String> getOrderIdByPassingFacility(@Param("facilityId") String facilityId,
                                              @Param("specimenNo") String specimenNo);

  /**
   * Gets order date time.
   *
   * @param orderId       the order id
   * @param orderTypeCode the order type code
   * @return the order date time
   */
  @Query("SELECT TO_CHAR(o.ordDateTime, 'DD/MM/YYYY') FROM OrderHistoryEntity o WHERE o.orderId = :orderId AND o.orderTypeCode = :orderTypeCode")
  String getOrderDateTime(@Param("orderId") String orderId, @Param("orderTypeCode" )String orderTypeCode);

  /**
   * Gets order date time. YYYY-MM-DD HH:MM
   *
   * @param orderId       the order id
   * @param orderTypeCode the order type code
   * @return the order date time
   */
  @Query("SELECT o.ordDateTime FROM OrderHistoryEntity o WHERE o.orderId = :orderId AND o.orderTypeCode = :orderTypeCode")
  String getOrderDate(@Param("orderId") String orderId, @Param("orderTypeCode" )String orderTypeCode);

  /**
   * Gets hospital orders.
   *
   * @param orderTypeCode       the order type code
   * @param facilityId          the facility id
   * @param regPossBeforeCollYn the reg poss before coll yn
   * @param applicationVersion  the application version
   * @param regPossBeforeDispYn the reg poss before disp yn
   * @param priority            the priority
   * @param orderStatusTypes    the order status types
   * @param pageable            the pageable
   * @return the hospital orders
   */
  @Query(value = "SELECT DISTINCT OHV.ORDER_ID AS OHV_ORDER_ID, OHV.* " +
          "FROM OR_ORDER_HIS_VW OHV " +
          "LEFT JOIN OR_ORDER_LINE_HIS_VW OLV " +
          "ON OHV.ORDER_ID = OLV.ORDER_ID " +
          "WHERE ORDER_TYPE_CODE = :orderTypeCode " +
          "AND ( " +
          ":searchKeyword IS NULL " +
          "OR OHV.PATIENT_ID = :searchKeyword " +
          "OR OHV.ORD_PRACT_ID = :searchKeyword " +
          "OR OLV.ACCESSION_NUM = :searchKeyword " +
          ") " +
          "AND OHV.ORDER_ID IN ( " +
          "    SELECT B.ORDER_ID " +
          "    FROM RL_ORDER_OUTSTAND A, OR_ORDER_LINE_LB B " +
          "    WHERE B.ORDER_ID = A.ORDER_ID " +
          "    AND A.ORDER_TYPE_CODE = :orderTypeCode " +
          "    AND B.ORDER_LINE_NUM = 1 " +
          "    AND A.START_DATE_TIME < TRUNC(SYSDATE) + 1 " +
          "    AND NVL(PERFORMING_FACILITY_ID, ORDERING_FACILITY_ID) = :facilityId " +
          "    AND ( " +
          "        (NVL(B.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X') AND :regPossBeforeCollYn = 'N') OR " +
          "        (NVL(B.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X', 'P') AND :regPossBeforeCollYn = 'Y') " +
          "    ) " +
          "    AND ( " +
          "        :regPossBeforeCollYn = 'Y' OR " +
          "        (NVL(B.COLL_REQD_YN, 'N') = 'N' AND :applicationVersion = '4.1') OR " +
          "        ( " +
          "            (:applicationVersion = '4.1' AND NVL(B.COLL_REQD_YN, 'N') = 'Y' AND NVL(B.SPECIMEN_COLLECT_YN, 'N') = 'Y') OR " +
          "            (:applicationVersion = '2.1' AND NVL(B.SPECIMEN_COLLECT_YN, 'N') = 'Y') " +
          "        ) " +
          "    ) " +
          "    AND ( " +
          "        :regPossBeforeDispYn = 'Y' OR " +
          "        NVL(B.DISPATCH_REQD_YN, 'N') = 'N' OR " +
          "        (NVL(B.DISPATCH_REQD_YN, 'N') = 'Y' AND NVL(B.SPECIMEN_DISPATCH_YN, 'N') = 'Y') " +
          "    ) " +
          "    AND NVL(PERFORMING_FACILITY_ID, ORDERING_FACILITY_ID) = :facilityId " +
          "    AND OHV.ORDER_STATUS IN ( " +
          "        SELECT ORDER_STATUS_CODE " +
          "        FROM OR_ORDER_STATUS_CODE " +
          "        WHERE ORDER_STATUS_TYPE IN :orderStatusTypes " +
          "    ) " +
          "    AND OHV.PRIORITY = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', OHV.PRIORITY) " +
           ")", nativeQuery = true)
  Page<OrderHistoryEntity> getHospitalOrders(
          @Param("orderTypeCode") String orderTypeCode,
          @Param("facilityId") String facilityId,
          @Param("regPossBeforeCollYn") String regPossBeforeCollYn,
          @Param("applicationVersion") String applicationVersion,
          @Param("regPossBeforeDispYn") String regPossBeforeDispYn,
          @Param("priority") String priority,
          @Param("orderStatusTypes") String[] orderStatusTypes,
          @Param("searchKeyword") String searchKeyword,
          Pageable pageable
  );

  /**
   * Find orders list.
   *
   * @param orderTypeCode       the order type code
   * @param facilityId          the facility id
   * @param regPossBeforeCollYn the reg poss before coll yn
   * @param applicationVersion  the application version
   * @param regPossBeforeDispYn the reg poss before disp yn
   * @param priority            the priority
   * @param orderStatusTypes    the order status types
   * @return the list
   */
  @Query(value = "SELECT * " +
          "FROM OR_ORDER_HIS_VW " +
          "WHERE ORDER_TYPE_CODE = :orderTypeCode " +
          "AND ORDER_ID IN ( " +
          "    SELECT B.ORDER_ID " +
          "    FROM OR_ORDER_LINE_HIS_VW A, OR_ORDER_LINE_LB B "+
          "    WHERE B.ORDER_ID = A.ORDER_ID " +
          "    AND A.ORDER_TYPE_CODE = :orderTypeCode " +
          "    AND B.ORDER_LINE_NUM = 1 " +
          "      AND B.ORDER_LINE_NUM = A.ORDER_LINE_NUM" +
          "    AND A.START_DATE_TIME < TRUNC(SYSDATE) + 1 " +
          "    AND ( " +
          "        (NVL(B.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X') AND :regPossBeforeCollYn = 'N') OR " +
          "        (NVL(B.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X', 'P') AND :regPossBeforeCollYn = 'Y') " +
          "    ) " +
          "    AND ( " +
          "        :regPossBeforeCollYn = 'Y' OR " +
          "        ( " +
          "            (:applicationVersion = '4.1' AND NVL(B.COLL_REQD_YN, 'N') = 'Y' AND NVL(B.SPECIMEN_COLLECT_YN, 'N') = 'Y') OR " +
          "            (:applicationVersion = '2.1' AND NVL(B.SPECIMEN_COLLECT_YN, 'N') = 'Y') " +
          "        ) " +
          "    ) " +
          "    AND ( " +
          "        :regPossBeforeDispYn = 'Y' OR " +
          "        NVL(B.DISPATCH_REQD_YN, 'N') = 'N' OR " +
          "        (NVL(B.DISPATCH_REQD_YN, 'N') = 'Y' AND NVL(B.SPECIMEN_DISPATCH_YN, 'N') = 'Y') " +
          "    ) " +
          "    AND NVL(PERFORMING_FACILITY_ID, ORDERING_FACILITY_ID) = :facilityId " +
          "    AND ORDER_STATUS IN ( " +
          "        SELECT ORDER_STATUS_CODE " +
          "        FROM OR_ORDER_STATUS_CODE " +
          "        WHERE ORDER_STATUS_TYPE IN :orderStatusTypes " +
          "    ) " +
          "    AND PRIORITY = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', PRIORITY) " +
          ")", nativeQuery = true)
  List<OrderHistoryEntity> findOrders(
          @Param("orderTypeCode") String orderTypeCode,
          @Param("facilityId") String facilityId,
          @Param("regPossBeforeCollYn") String regPossBeforeCollYn,
          @Param("applicationVersion") String applicationVersion,
          @Param("regPossBeforeDispYn") String regPossBeforeDispYn,
          @Param("priority") String priority,
          @Param("orderStatusTypes") String[] orderStatusTypes
  );

  /**
   * Gets hospital orders for aa.
   *
   * @param orderTypeCode       the order type code
   * @param facilityId          the facility id
   * @param regPossBeforeCollYn the reg poss before coll yn
   * @param applicationVersion  the application version
   * @param regPossBeforeDispYn the reg poss before disp yn
   * @param priority            the priority
   * @param orderStatusTypes    the order status types
   * @param performSiteCode     the perform site code
   * @return the hospital orders for aa
   */
  @Query(value = """
  SELECT DISTINCT OHV.ORDER_ID AS OHV_ORDER_ID, OHV.*
  FROM OR_ORDER_HIS_VW OHV
  LEFT JOIN OR_ORDER_LINE_HIS_VW OLV
    ON OHV.ORDER_ID = OLV.ORDER_ID
  WHERE OHV.ORDER_TYPE_CODE = :orderTypeCode
    AND (
        :searchKeyword IS NULL
        OR OHV.PATIENT_ID = :searchKeyword
        OR OHV.ORD_PRACT_ID = :searchKeyword
        OR OLV.ACCESSION_NUM = :searchKeyword
    )
    AND OHV.ORDER_ID IN (
        SELECT DISTINCT B.ORDER_ID
                 FROM RL_ORDER_OUTSTAND A, OR_ORDER_LINE_LB B
                 WHERE B.ORDER_ID = A.ORDER_ID
                 AND A.ORDER_TYPE_CODE = :orderTypeCode
                   AND B.ORDER_LINE_NUM = 1
                   AND A.START_DATE_TIME < CURRENT_DATE + INTERVAL '1' DAY
                   AND COALESCE(A.PERFORMING_FACILITY_ID, A.ORDERING_FACILITY_ID) = :facilityId
                   AND (
                     (COALESCE(B.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X') AND :regPossBeforeCollYn = 'N')
                     OR (COALESCE(B.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X', 'P') AND :regPossBeforeCollYn = 'Y')
                   )
                   AND (
                     :regPossBeforeCollYn = 'Y'
                     OR (COALESCE(B.COLL_REQD_YN, 'N') = 'N' AND :applicationVersion = '4.1')
                     OR (
                       (:applicationVersion = '4.1' AND COALESCE(B.COLL_REQD_YN, 'N') = 'Y' AND COALESCE(B.SPECIMEN_COLLECT_YN, 'N') = 'Y')
                       OR (:applicationVersion = '2.1' AND COALESCE(B.SPECIMEN_COLLECT_YN, 'N') = 'Y')
                     )
                   )
                   AND (
                     :regPossBeforeDispYn = 'Y'
                     OR COALESCE(B.DISPATCH_REQD_YN, 'N') = 'N'
                     OR (COALESCE(B.DISPATCH_REQD_YN, 'N') = 'Y' AND COALESCE(B.SPECIMEN_DISPATCH_YN, 'N') = 'Y')
                   )
                   AND COALESCE(A.PERFORMING_FACILITY_ID, A.ORDERING_FACILITY_ID) = :facilityId
    )
    AND OHV.ORDER_STATUS IN (
                     SELECT DISTINCT ORDER_STATUS_CODE
                     FROM OR_ORDER_STATUS_CODE
                     WHERE ORDER_STATUS_TYPE IN :orderStatusTypes
    )
    AND OHV.PRIORITY = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', OHV.PRIORITY)
    AND NVL(OHV.PERFORMING_DEPTLOC_CODE, '!') = NVL(:performSiteCode, NVL(OHV.PERFORMING_DEPTLOC_CODE, '!'))
  """,
          countQuery = """
  SELECT COUNT(DISTINCT OHV.ORDER_ID)
  FROM OR_ORDER_HIS_VW OHV
  LEFT JOIN OR_ORDER_LINE_HIS_VW OLV ON OHV.ORDER_ID = OLV.ORDER_ID
  WHERE OHV.ORDER_TYPE_CODE = :orderTypeCode
    AND (
        :searchKeyword IS NULL
        OR OHV.PATIENT_ID = :searchKeyword
        OR OHV.ORD_PRACT_ID = :searchKeyword
        OR OLV.ACCESSION_NUM = :searchKeyword
    )
    AND OHV.ORDER_ID IN (
        SELECT DISTINCT B.ORDER_ID
                 FROM RL_ORDER_OUTSTAND A, OR_ORDER_LINE_LB B
                 WHERE B.ORDER_ID = A.ORDER_ID
                 AND A.ORDER_TYPE_CODE = :orderTypeCode
                   AND B.ORDER_LINE_NUM = 1
                   AND A.START_DATE_TIME < CURRENT_DATE + INTERVAL '1' DAY
                   AND COALESCE(A.PERFORMING_FACILITY_ID, A.ORDERING_FACILITY_ID) = :facilityId
                   AND (
                     (COALESCE(B.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X') AND :regPossBeforeCollYn = 'N')
                     OR (COALESCE(B.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X', 'P') AND :regPossBeforeCollYn = 'Y')
                   )
                   AND (
                     :regPossBeforeCollYn = 'Y'
                     OR (COALESCE(B.COLL_REQD_YN, 'N') = 'N' AND :applicationVersion = '4.1')
                     OR (
                       (:applicationVersion = '4.1' AND COALESCE(B.COLL_REQD_YN, 'N') = 'Y' AND COALESCE(B.SPECIMEN_COLLECT_YN, 'N') = 'Y')
                       OR (:applicationVersion = '2.1' AND COALESCE(B.SPECIMEN_COLLECT_YN, 'N') = 'Y')
                     )
                   )
                   AND (
                     :regPossBeforeDispYn = 'Y'
                     OR COALESCE(B.DISPATCH_REQD_YN, 'N') = 'N'
                     OR (COALESCE(B.DISPATCH_REQD_YN, 'N') = 'Y' AND COALESCE(B.SPECIMEN_DISPATCH_YN, 'N') = 'Y')
                   )
                   AND COALESCE(A.PERFORMING_FACILITY_ID, A.ORDERING_FACILITY_ID) = :facilityId
    )
    AND OHV.ORDER_STATUS IN (
                     SELECT DISTINCT ORDER_STATUS_CODE
                     FROM OR_ORDER_STATUS_CODE
                     WHERE ORDER_STATUS_TYPE IN :orderStatusTypes
    )
    AND OHV.PRIORITY = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', OHV.PRIORITY)
    AND NVL(OHV.PERFORMING_DEPTLOC_CODE, '!') = NVL(:performSiteCode, NVL(OHV.PERFORMING_DEPTLOC_CODE, '!'))
  """,
          nativeQuery = true)
  Page<OrderHistoryEntity> getHospitalOrdersForAA(
          @Param("orderTypeCode") String orderTypeCode,
          @Param("facilityId") String facilityId,
          @Param("regPossBeforeCollYn") String regPossBeforeCollYn,
          @Param("applicationVersion") String applicationVersion,
          @Param("regPossBeforeDispYn") String regPossBeforeDispYn,
          @Param("priority") String priority,
          @Param("orderStatusTypes") String[] orderStatusTypes,
          @Param("performSiteCode") String performSiteCode,
          @Param("searchKeyword") String searchKeyword,
          Pageable pageable
  );
  
    @Query(value = """
    SELECT COUNT(*)
    FROM (
        SELECT DISTINCT
            OHV.ORDER_ID AS OHV_ORDER_ID,
            OHV.*
        FROM
            OR_ORDER_HIS_VW OHV
        LEFT JOIN
            OR_ORDER_LINE_HIS_VW OLV ON OHV.ORDER_ID = OLV.ORDER_ID
        WHERE
            OHV.ORDER_TYPE_CODE = :orderTypeCode
            AND (
                :searchKeyword IS NULL
                OR OHV.PATIENT_ID = :searchKeyword
                OR OHV.ORD_PRACT_ID = :searchKeyword
                OR OLV.ACCESSION_NUM = :searchKeyword
            )
            AND OHV.ORDER_ID IN (
                SELECT DISTINCT
                    B.ORDER_ID
                FROM
                    RL_ORDER_OUTSTAND A
                JOIN
                    OR_ORDER_LINE_LB B ON B.ORDER_ID = A.ORDER_ID
                WHERE
                    A.ORDER_TYPE_CODE = :orderTypeCode
                    AND B.ORDER_LINE_NUM = 1
                    AND A.START_DATE_TIME < CURRENT_DATE + INTERVAL '1' DAY
                    AND COALESCE(A.PERFORMING_FACILITY_ID, A.ORDERING_FACILITY_ID) = :facilityId
                    AND (
                        (COALESCE(B.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X') AND :regPossBeforeCollYn = 'N')
                        OR (COALESCE(B.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X', 'P') AND :regPossBeforeCollYn = 'Y')
                    )
                    AND (
                        :regPossBeforeCollYn = 'Y'
                        OR (COALESCE(B.COLL_REQD_YN, 'N') = 'N' AND :applicationVersion = '4.1')
                        OR (
                            (:applicationVersion = '4.1' AND COALESCE(B.COLL_REQD_YN, 'N') = 'Y' AND COALESCE(B.SPECIMEN_COLLECT_YN, 'N') = 'Y')
                            OR (:applicationVersion = '2.1' AND COALESCE(B.SPECIMEN_COLLECT_YN, 'N') = 'Y')
                        )
                    )
                    AND (
                        :regPossBeforeDispYn = 'Y'
                        OR COALESCE(B.DISPATCH_REQD_YN, 'N') = 'N'
                        OR (COALESCE(B.DISPATCH_REQD_YN, 'N') = 'Y' AND COALESCE(B.SPECIMEN_DISPATCH_YN, 'N') = 'Y')
                    )
                    AND COALESCE(A.PERFORMING_FACILITY_ID, A.ORDERING_FACILITY_ID) = :facilityId
            )
            AND OHV.ORDER_STATUS IN (
                SELECT DISTINCT ORDER_STATUS_CODE
                FROM OR_ORDER_STATUS_CODE
                WHERE ORDER_STATUS_TYPE IN (:statusType0, :statusType1, :statusType2, :statusType3)
            )
            AND OHV.PRIORITY =
                CASE :priority
                    WHEN 'R' THEN 'R'
                    WHEN 'S' THEN 'S'
                    WHEN 'U' THEN 'U'
                    WHEN 'A' THEN OHV.PRIORITY
                END
            AND NVL(OHV.PERFORMING_DEPTLOC_CODE, '!') = NVL(:performSiteCode, NVL(OHV.PERFORMING_DEPTLOC_CODE, '!'))
    ) result
    """, nativeQuery = true)
    long countTotalOrders(
        @Param("orderTypeCode") String orderTypeCode,
        @Param("searchKeyword") String searchKeyword,
        @Param("facilityId") String facilityId,
        @Param("regPossBeforeCollYn") String regPossBeforeCollYn,
        @Param("applicationVersion") String applicationVersion,
        @Param("regPossBeforeDispYn") String regPossBeforeDispYn,
        @Param("priority") String priority,
        @Param("performSiteCode") String performSiteCode,
        @Param("statusType0") String statusType0,
        @Param("statusType1") String statusType1,
        @Param("statusType2") String statusType2,
        @Param("statusType3") String statusType3
    );


    /**
   * Gets hospital orders for s aand ss.
   *
   * @param orderTypeCode       the order type code
   * @param facilityId          the facility id
   * @param regPossBeforeCollYn the reg poss before coll yn
   * @param applicationVersion  the application version
   * @param regPossBeforeDispYn the reg poss before disp yn
   * @param priority            the priority
   * @param orderStatusTypes    the order status types
   * @param paramSiteCode       the param site code
   * @return the hospital orders for s aand ss
   */
    @Query(value = "SELECT DISTINCT OHV.ORDER_ID AS OHV_ORDER_ID, OHV.* " +
            "FROM OR_ORDER_HIS_VW OHV " +
            "LEFT JOIN OR_ORDER_LINE_HIS_VW OLV " +
            "ON OHV.ORDER_ID = OLV.ORDER_ID " +
            "AND (:searchKeyword IS NULL " +
            "     OR OHV.PATIENT_ID LIKE UPPER('%' || :searchKeyword || '%')) " +
            "WHERE OHV.ORDER_ID IN ( " +
            "    SELECT B.ORDER_ID " +
            "    FROM RL_ORDER_OUTSTAND A, OR_ORDER_LINE_LB B " +
            "    WHERE B.ORDER_ID = A.ORDER_ID " +
            "      AND A.ORDER_TYPE_CODE = :orderTypeCode " +
            "      AND B.ORDER_LINE_NUM = 1 " +
            "      AND A.START_DATE_TIME < TRUNC(SYSDATE) + 1 " +
            "      AND NVL(PERFORMING_FACILITY_ID, ORDERING_FACILITY_ID) = :facilityId " +
            "      AND NVL(PERFORMING_DEPTLOC_CODE, '!!!!') = :paramSiteCode " +
            "      AND ( " +
            "           (NVL(B.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X') AND :regPossBeforeCollYn = 'N') OR " +
            "           (NVL(B.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X', 'P') AND :regPossBeforeCollYn = 'Y') " +
            "      ) " +
            "      AND ( " +
            "           :regPossBeforeCollYn = 'Y' OR " +
            "           (NVL(B.COLL_REQD_YN, 'N') = 'N' AND :applicationVersion = '4.1') OR " +
            "           ( " +
            "               (:applicationVersion = '4.1' AND NVL(B.COLL_REQD_YN, 'N') = 'Y' AND NVL(B.SPECIMEN_COLLECT_YN, 'N') = 'Y') OR " +
            "               (:applicationVersion = '2.1' AND NVL(B.SPECIMEN_COLLECT_YN, 'N') = 'Y') " +
            "           ) " +
            "      ) " +
            "      AND ( " +
            "           :regPossBeforeDispYn = 'Y' OR " +
            "           NVL(B.DISPATCH_REQD_YN, 'N') = 'N' OR " +
            "           (NVL(B.DISPATCH_REQD_YN, 'N') = 'Y' AND NVL(B.SPECIMEN_DISPATCH_YN, 'N') = 'Y') " +
            "      ) " +
            "      AND NVL(PERFORMING_FACILITY_ID, ORDERING_FACILITY_ID) = :facilityId " +
            ") " +
            "AND OHV.ORDER_STATUS IN ( " +
            "    SELECT ORDER_STATUS_CODE " +
            "    FROM OR_ORDER_STATUS_CODE " +
            "    WHERE ORDER_STATUS_TYPE IN :orderStatusTypes " +
            ") " +
            "AND OHV.PRIORITY = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', OHV.PRIORITY) ",
            nativeQuery = true)
    Page<OrderHistoryEntity> getHospitalOrdersForSAandSS(
            @Param("orderTypeCode") String orderTypeCode,
            @Param("facilityId") String facilityId,
            @Param("regPossBeforeCollYn") String regPossBeforeCollYn,
            @Param("applicationVersion") String applicationVersion,
            @Param("regPossBeforeDispYn") String regPossBeforeDispYn,
            @Param("priority") String priority,
            @Param("orderStatusTypes") String[] orderStatusTypes,
            @Param("paramSiteCode") String paramSiteCode,
            @Param("searchKeyword") String searchKeyword,
            Pageable pageable
    );


  /**
   * Gets hospital orders as.
   *
   * @param orderTypeCode       the order type code
   * @param facilityId          the facility id
   * @param regPossBeforeCollYn the reg poss before coll yn
   * @param applicationVersion  the application version
   * @param regPossBeforeDispYn the reg poss before disp yn
   * @param priority            the priority
   * @param orderStatusTypes    the order status types
   * @param sectionCode         the section code
   * @param performSiteCode     the perform site code
   * @return the hospital orders as
   */
  @Query(value = "SELECT DISTINCT " +
          "OHV.ORDER_ID as ORDER_ID, " +
          "OHV.ORDER_TYPE_CODE as ORDER_TYPE_CODE, " +
          "OHV.PATIENT_ID as PATIENT_ID, " +
          "OHV.EPISODE_ID as EPISODE_ID, " +
          "OHV.SOURCE_TYPE as SOURCE_TYPE, " +
          "OHV.SOURCE_CODE as SOURCE_CODE, " +
          "OHV.ORD_DATE_TIME as ORD_DATE_TIME, " +
          "OHV.RESULT_STATUS as RESULT_STATUS, " +
          "OHV.EPISODE_VISIT_NUM as EPISODE_VISIT_NUM, " +
          "OHV.ORD_PRACT_ID as ORD_PRACT_ID, " +
          "OHV.PARENT_ORDER_ID as PARENT_ORDER_ID, " +
          "OHV.CAN_REASON as CAN_REASON, " +
          "OHV.PATIENT_CLASS as PATIENT_CLASS, " +
          "OHV.ENCOUNTER_ID as ENCOUNTER_ID, " +
          "OHV.ORDERING_FACILITY_ID as ORDERING_FACILITY_ID, " +
          "OHV.PERFORMING_FACILITY_ID as PERFORMING_FACILITY_ID, " +
          "OHV.CONT_ORDER_IND as CONT_ORDER_IND, " +
          "OHV.PERFORMING_DEPTLOC_TYPE as PERFORMING_DEPTLOC_TYPE, " +
          "OHV.PERFORMING_DEPTLOC_CODE as PERFORMING_DEPTLOC_CODE, " +
          "OHV.PERFORMING_PRACT_ID as PERFORMING_PRACT_ID, " +
          "OHV.PRIORITY as PRIORITY, " +
          "OHV.ORDER_STATUS as ORDER_STATUS " +
          "FROM OR_ORDER_HIS_VW OHV " +
          "LEFT JOIN OR_ORDER_LINE_HIS_VW OLV ON OHV.ORDER_ID = OLV.ORDER_ID " +
          "WHERE OHV.ORDER_TYPE_CODE = :orderTypeCode " +
          "  AND ( :searchKeyword IS NULL " +
          "        OR OHV.PATIENT_ID LIKE UPPER('%' || :searchKeyword || '%') " +
          ") " +
          "  AND OHV.ORDER_ID IN ( " +
          "        SELECT DISTINCT B.ORDER_ID " +
          "        FROM RL_ORDER_OUTSTAND A, OR_ORDER_LINE_LB B " +
          "        WHERE B.ORDER_ID = A.ORDER_ID " +
          "          AND A.ORDER_TYPE_CODE = :orderTypeCode " +
          "          AND B.ORDER_LINE_NUM = 1 " +
          "          AND A.START_DATE_TIME < TRUNC(SYSDATE) + 1 " +
          "          AND NVL(PERFORMING_FACILITY_ID, ORDERING_FACILITY_ID) = :facilityId " +
          "          AND NVL(PERFORMING_DEPTLOC_CODE, '!!!!') IN ( " +
          "                SELECT DISTINCT SITE_CODE " +
          "                FROM RL_USER_DEPT_SITES " +
          "                WHERE OPERATING_FACILITY_ID = :facilityId " +
          "                  AND USER_ID = USER " +
          "                  AND SECTION_CODE = :sectionCode " +
          "                UNION " +
          "                SELECT '!!!!' FROM DUAL ) " +
          "          AND NVL(PERFORMING_DEPTLOC_CODE, '!') = NVL(:performSiteCode, NVL(PERFORMING_DEPTLOC_CODE, '!')) " +
          "          AND ( (NVL(B.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X') AND :regPossBeforeCollYn = 'N') " +
          "                OR (NVL(B.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X', 'P') AND :regPossBeforeCollYn = 'Y') ) " +
          "          AND ( :regPossBeforeCollYn = 'Y' " +
          "                OR (NVL(B.COLL_REQD_YN, 'N') = 'N' AND :applicationVersion = '4.1') " +
          "                OR ( (:applicationVersion = '4.1' AND NVL(B.COLL_REQD_YN, 'N') = 'Y' " +
          "                     AND NVL(B.SPECIMEN_COLLECT_YN, 'N') = 'Y') " +
          "                     OR (:applicationVersion = '2.1' AND NVL(B.SPECIMEN_COLLECT_YN, 'N') = 'Y') ) ) " +
          "          AND ( :regPossBeforeDispYn = 'Y' " +
          "                OR NVL(B.DISPATCH_REQD_YN, 'N') = 'N' " +
          "                OR (NVL(B.DISPATCH_REQD_YN, 'N') = 'Y' " +
          "                    AND NVL(B.SPECIMEN_DISPATCH_YN, 'N') = 'Y') ) " +
          "          AND OHV.ORDER_STATUS IN ( " +
          "                SELECT DISTINCT ORDER_STATUS_CODE " +
          "                FROM OR_ORDER_STATUS_CODE " +
          "                WHERE ORDER_STATUS_TYPE IN :orderStatusTypes ) " +
          "          AND OHV.PRIORITY = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', OHV.PRIORITY) " +
          "  ) " , nativeQuery = true ,countQuery = "SELECT COUNT(*) FROM ( " +
          " SELECT DISTINCT " +
          "     OHV.ORDER_ID, OHV.ORDER_TYPE_CODE, OHV.PATIENT_ID, OHV.EPISODE_ID, OHV.SOURCE_TYPE, " +
          "     OHV.SOURCE_CODE, OHV.ORD_DATE_TIME, OHV.RESULT_STATUS, OHV.EPISODE_VISIT_NUM, OHV.ORD_PRACT_ID, " +
          "     OHV.PARENT_ORDER_ID, OHV.CAN_REASON, OHV.PATIENT_CLASS, OHV.ENCOUNTER_ID, " +
          "     OHV.ORDERING_FACILITY_ID, OHV.PERFORMING_FACILITY_ID, OHV.CONT_ORDER_IND, " +
          "     OHV.PERFORMING_DEPTLOC_TYPE, OHV.PERFORMING_DEPTLOC_CODE, OHV.PERFORMING_PRACT_ID, " +
          "     OHV.PRIORITY, OHV.ORDER_STATUS " +
          " FROM OR_ORDER_HIS_VW OHV " +
          " LEFT JOIN OR_ORDER_LINE_HIS_VW OLV ON OHV.ORDER_ID = OLV.ORDER_ID " +
          " WHERE OHV.ORDER_TYPE_CODE = :orderTypeCode " +
          " AND (:searchKeyword IS NULL OR OHV.PATIENT_ID LIKE UPPER('%' || :searchKeyword || '%') " +
          ") " +
          " AND OHV.ORDER_ID IN ( " +
          "     SELECT DISTINCT B.ORDER_ID FROM RL_ORDER_OUTSTAND A " +
          "     JOIN OR_ORDER_LINE_LB B ON B.ORDER_ID = A.ORDER_ID " +
          "     WHERE A.ORDER_TYPE_CODE = :orderTypeCode " +
          "     AND B.ORDER_LINE_NUM = 1 " +
          "     AND A.START_DATE_TIME < TRUNC(SYSDATE + 1) " +
          "     AND NVL(PERFORMING_FACILITY_ID, ORDERING_FACILITY_ID) = :facilityId " +
          "     AND NVL(PERFORMING_DEPTLOC_CODE, '!!!!') IN ( " +
          "         SELECT DISTINCT SITE_CODE FROM RL_USER_DEPT_SITES " +
          "         WHERE OPERATING_FACILITY_ID = :facilityId AND USER_ID = USER " +
          "         AND SECTION_CODE = :sectionCode " +
          "         UNION SELECT '!!!!' FROM DUAL ) " +
          "     AND NVL(PERFORMING_DEPTLOC_CODE, '!') = NVL(:performSiteCode, NVL(PERFORMING_DEPTLOC_CODE, '!')) " +
          "     AND ((NVL(B.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X') AND :regPossBeforeCollYn = 'N') " +
          "         OR (NVL(B.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X', 'P') AND :regPossBeforeCollYn = 'Y')) " +
          "     AND (:regPossBeforeCollYn = 'Y' " +
          "         OR (NVL(B.COLL_REQD_YN, 'N') = 'N' AND :applicationVersion = '4.1') " +
          "         OR ((:applicationVersion = '4.1' AND NVL(B.COLL_REQD_YN, 'N') = 'Y' AND NVL(B.SPECIMEN_COLLECT_YN, 'N') = 'Y') " +
          "             OR (:applicationVersion = '2.1' AND NVL(B.SPECIMEN_COLLECT_YN, 'N') = 'Y'))) " +
          "     AND (:regPossBeforeDispYn = 'Y' " +
          "         OR NVL(B.DISPATCH_REQD_YN, 'N') = 'N' " +
          "         OR (NVL(B.DISPATCH_REQD_YN, 'N') = 'Y' AND NVL(B.SPECIMEN_DISPATCH_YN, 'N') = 'Y')) " +
          "     AND OHV.PRIORITY = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', OHV.PRIORITY) " +
          " ) ) TOTAL_ORDERS")

  Page<OrderHistoryEntity> getHospitalOrdersAS(
          @Param("orderTypeCode") String orderTypeCode,
          @Param("facilityId") String facilityId,
          @Param("regPossBeforeCollYn") String regPossBeforeCollYn,
          @Param("applicationVersion") String applicationVersion,
          @Param("regPossBeforeDispYn") String regPossBeforeDispYn,
          @Param("priority") String priority,
          @Param("orderStatusTypes") String[] orderStatusTypes,
          @Param("sectionCode") String sectionCode,
          @Param("performSiteCode") String performSiteCode,
          @Param("searchKeyword") String searchKeyword,
          Pageable pageable
  );



  /**
   * Gets l order status.
   *
   * @param orderId the order id
   * @param l1      the l 1
   * @param l2      the l 2
   * @param l3      the l 3
   * @param l4      the l 4
   * @return the l order status
   */
  @Query("""
        SELECT o.orderStatus
        FROM OrderHistoryEntity o
        WHERE o.orderId = :orderId
        AND o.orderStatus IN (
            SELECT os.orderStatusCode
            FROM OrderStatusCode os
            WHERE os.orderStatusType IN (:l1, :l2, :l3, :l4)
        )
    """)
  String getLOrderStatus(@Param("orderId") String orderId,
                         @Param("l1") String l1,
                         @Param("l2") String l2,
                         @Param("l3") String l3,
                         @Param("l4") String l4);

  /**
   * Search orders page.
   *
   * @param patientId      the patient id
   * @param doctorName     the doctor name
   * @param priority       the priority
   * @param specimenNumber the specimen number
   * @param pageable       the pageable
   * @return the page
   */
  @Query(value = """
          SELECT *
          FROM OR_ORDER_HIS_VW o
          JOIN OR_ORDER_LINE_HIS_VW ol ON o.ORDER_ID = ol.ORDER_ID
          WHERE
              (:patientId IS NULL OR o.PATIENT_ID = :patientId)
              AND (:doctorName IS NULL OR o.ORD_PRACT_ID = :doctorName)
              AND (:priority IS NULL OR o.PRIORITY = :priority)
              AND (:specimenNumber IS NULL OR ol.ACCESSION_NUM = :specimenNumber)
          ORDER BY o.PRIORITY DESC
          """, nativeQuery = true)
  Page<Object[]> searchOrders(@Param("patientId") String patientId,
                                        @Param("doctorName") String doctorName,
                                        @Param("priority") String priority,
                                        @Param("specimenNumber") String specimenNumber,
                                        Pageable pageable);

  /**
   * Gets order id pkg.
   *
   * @param specimenNo the specimen no
   * @param facilityId the facility id
   * @return the order id pkg
   */
  @Query(value = "SELECT A.order_id " +
      "FROM OR_ORDER_HIS_VW A, OR_ORDER_LINE_HIS_VW B " +
      "WHERE A.order_id = B.order_id " +
      "AND B.accession_num = :specimenNo " +
      "AND NVL(A.performing_facility_id, A.ordering_facility_id) = :facilityId " +
      "AND NVL(A.cont_order_ind, 'DO') IN ('DS','DO') " +
      "AND A.ORDER_STATUS NOT IN (SELECT ORDER_STATUS_CODE " +
      "FROM OR_ORDER_STATUS_CODE " +
      "WHERE ORDER_STATUS_TYPE IN ('93','96','99')) " +
      "AND order_line_num = 1",
      nativeQuery = true)
  String getOrderIdPkg(@Param("specimenNo") String specimenNo,
                       @Param("facilityId") String facilityId);


  /**
   * Gets order list by encounter.
   *
   * @param patientId           the patient id
   * @param facilityId          the facility id
   * @param regPossBeforeCollYn the reg poss before coll yn
   * @param regPossBeforeDispYn the reg poss before disp yn
   * @param applicationVersion  the application version
   * @param parameterPL1        the parameter pl 1
   * @param parameterPL2        the parameter pl 2
   * @param parameterPL3        the parameter pl 3
   * @param parameterPL4        the parameter pl 4
   * @param pageable            the pageable
   * @return the order list by encounter
   */
  @Query(value = """
    SELECT *
    FROM OR_ORDER_HIS_VW
    WHERE ORDER_ID IN (
        SELECT A.ORDER_ID
        FROM OR_ORDER_LINE_LB A, OR_ORDER_LINE_HIS_VW B
        WHERE B.ORDER_ID = OR_ORDER_HIS_VW.ORDER_ID
          AND B.ORDER_LINE_NUM = 1
          AND A.ORDER_ID = B.ORDER_ID
          AND B.ORDER_ID LIKE 'LB%'
          AND A.ORDER_LINE_NUM = B.ORDER_LINE_NUM
          AND B.ORDER_TYPE_CODE = :orderTypeCode
          AND B.START_DATE_TIME < (TRUNC(SYSDATE) + 1)
          AND (
              (
                  NVL(A.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X')
                  AND NVL(:mirror_nd_reg_poss_before_coll_yn, 'N') = 'N'
              )
              OR (
                  NVL(A.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X', 'P')
                  AND NVL(:mirror_nd_reg_poss_before_coll_yn, 'N') = 'Y'
              )
          )
          AND (
              NVL(:mirror_nd_reg_poss_before_coll_yn, 'N') = 'Y'
              OR (
                  :PARAMETER_P_APPL_VERSION = '4.1'
                  AND NVL(A.COLL_REQD_YN, 'N') = 'N'
              )
              OR (
                  (
                      :PARAMETER_P_APPL_VERSION = '4.1'
                      AND NVL(A.COLL_REQD_YN, 'N') = 'Y'
                      AND NVL(A.SPECIMEN_COLLECT_YN, 'N') = 'Y'
                  )
                  OR (
                      :PARAMETER_P_APPL_VERSION = '2.1'
                      AND NVL(A.SPECIMEN_COLLECT_YN, 'N') = 'Y'
                  )
              )
          )
      AND NVL(performing_facility_id, ordering_facility_id) = :facilityId
      AND ORDER_STATUS IN (
          SELECT ORDER_STATUS_CODE
          FROM OR_ORDER_STATUS_CODE
          WHERE ORDER_STATUS_TYPE IN (
              :statusType1, :statusType2, :statusType3, :statusType4
          )
      )
      AND PATIENT_ID = :patientId
    """, nativeQuery = true)
  Page<OrderHistoryEntity> getOrderListByEncounter(
          @Param("patientId") String patientId,
          @Param("facilityId") String facilityId,
          @Param("mirror_nd_reg_poss_before_coll_yn") String regPossBeforeCollYn,
          @Param("PARAMETER_P_APPL_VERSION") String applicationVersion,
          @Param("statusType1") String parameterPL1,
          @Param("statusType2") String parameterPL2,
          @Param("statusType3") String parameterPL3,
          @Param("statusType4") String parameterPL4,
          @Param("orderTypeCode") String orderTypeCode,
          Pageable  pageable
  );

  @Query(value = """
    SELECT *
    FROM OR_ORDER_HIS_VW o
    JOIN OR_ORDER_LINE_HIS_VW ol ON o.ORDER_ID = ol.ORDER_ID
    WHERE
        (:searchKeyword IS NULL OR
            LOWER(o.PATIENT_ID) = LOWER(:searchKeyword)
            OR LOWER(o.ORD_PRACT_ID) = LOWER(:searchKeyword)
            OR LOWER(ol.ACCESSION_NUM) = LOWER(:searchKeyword)
        )
        AND (:priorityValue IS NULL OR o.PRIORITY = :priorityValue)
    ORDER BY o.PRIORITY DESC
    """, nativeQuery = true)
  List<Object[]> searchHospitalOrders(@Param("searchKeyword") String searchKeyword, @Param("priorityValue") String priorityValue);

  @Query("SELECT DISTINCT a.orderId FROM OrderHistoryEntity a, OrderLineHistoryEntity b " +
          "WHERE a.orderId = b.orderId " +
          "AND b.accessionNum = :specimenNo " +
          "AND COALESCE(a.performingFacilityId, a.orderingFacilityId) = :facilityId")
  String findOrderIdBySpecimenNoAndFacilityId(@Param("specimenNo") String specimenNo,
                                            @Param("facilityId") String facilityId);

  @Query(value = "SELECT e.episode_type " +
          "FROM MP_EPISODE_TYPE_VW e " +
          "WHERE e.patient_class = ( " +
          "   SELECT DISTINCT a.patient_class " +
          "   FROM OR_ORDER_HIS_VW a, OR_ORDER_LINE_HIS_VW b " +
          "   WHERE a.order_id = b.order_id " +
          "   AND b.accession_num = :specimenNo " +
          "   AND COALESCE(a.performing_facility_id, a.ordering_facility_id) = :facilityId " +
          ")",
          nativeQuery = true)
  String findEpisodeTypeBySpecimenAndFacility(@Param("specimenNo") String specimenNo,
                                              @Param("facilityId") String facilityId);

  @Query("SELECT TO_CHAR(o.ordDateTime, 'DD/MM/YYYY') FROM OrderHistoryEntity o " +
          "WHERE o.orderId = :orderId AND o.orderTypeCode = :orderTypeCode")
  String findFormattedOrderDate(@Param("orderId") String orderId, @Param("orderTypeCode") String orderTypeCode);

  @Query(value = "SELECT LONG_NAME FROM RL_CONSULTANTS_LANG_VW WHERE REF_CONSULTANT_ID = :physicianId AND  language_id = :languageId", nativeQuery = true)
  String fetchPhysicianName(@Param("physicianId") String physicianId,
                            @Param("languageId") String languageId);
}
