package com.order.repository;

import com.order.model.RlIntervalTestSpecimens;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * The interface Rl interval test specimens repository.
 */
public interface RlIntervalTestSpecimensRepository extends JpaRepository<RlIntervalTestSpecimens, String> {

  /**
   * Gets count.
   *
   * @param lAccessionNum the l accession num
   * @param facilityId    the facility id
   * @return the count
   */
  @Query("SELECT COUNT(1) " +
      "FROM RlIntervalTestSpecimens r " +
      "WHERE r.specimenNo = :lAccessionNum " +
      "AND r.operatingFacilityId = :facilityId")
  String getCount(@Param("lAccessionNum") String lAccessionNum, @Param("facilityId") String facilityId);

  @Query(value = """
        SELECT COUNT(*) 
        FROM RL_INTERVAL_TEST_SPECIMENS r
        WHERE r.ORDER_ID = :orderId
        AND r.ORDER_TYPE_CODE = :orderTypeCode
        AND r.OPERATING_FACILITY_ID = :facilityId
        AND EXISTS ( 
            SELECT 1 
            FROM OR_ORDER_LINE_HIS_VW o, OR_ORDER_CATALOG c 
            WHERE o.ORDER_ID = r.ORDER_ID 
            AND o.ORDER_CATALOG_CODE = c.ORDER_CATALOG_CODE 
            AND c.CONTR_MOD_ID = 'RL' 
            AND c.CONTR_MSR_PANEL_ID = r.TEST_CODE 
            AND o.ORDER_LINE_STATUS NOT IN ( 
                SELECT s.ORDER_STATUS_CODE 
                FROM OR_ORDER_STATUS_CODE s 
                WHERE s.ORDER_STATUS_TYPE IN ('93', '96', '99') 
            ) 
        )
        """, nativeQuery = true)
  Long getOrderCount(
          @Param("orderId") String orderId,
          @Param("orderTypeCode") String orderTypeCode,
          @Param("facilityId") String facilityId);

}