package com.order.repository;

import com.order.composite.RlRequestDetailsId;
import com.order.model.RlRequestDetails;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Map;

/**
 * The interface Rl request details repository.
 */
public interface RlRequestDetailsRepository extends JpaRepository<RlRequestDetails, RlRequestDetailsId> {

  /**
   * Count valid requests for l count int.
   *
   * @param specimenNo the specimen no
   * @return the int
   */
  @Query("SELECT COUNT(r) " +
      "FROM RlRequestDetails r " +
      "WHERE r.id.specimenNo = :specimenNo " +
      "AND COALESCE(r.resultStatus, 'O') NOT IN ('R', 'P') " +
      "AND COALESCE(r.cancelledYn, 'N') <> 'Y'")
  int countValidRequestsForLCount(@Param("specimenNo") String specimenNo);

  /**
   * Count valid requests for k count int.
   *
   * @param specimenNo the specimen no
   * @return the int
   */
  @Query("SELECT COUNT(r) " +
      "FROM RlRequestDetails r " +
      "WHERE r.id.specimenNo = :specimenNo " +
      "AND COALESCE(r.resultStatus, 'O') NOT IN ('R', 'P') " +
      "AND COALESCE(r.cancelledYn, 'N') <> 'Y'")
  int countValidRequestsForKCount(@Param("specimenNo") String specimenNo);

  /**
   * Finds the test codes and their associated process dates for a given specimen number.
   *
   * <p>This method queries the `RlRequestDetails` entity to fetch test codes and their corresponding process dates
   * based on the provided specimen number.
   *
   * @param specimenNo the specimen no
   * @return A list of `Object[]`
   */
  @Query("SELECT r.id.testCode, r.processDate, r.orderLineNo, r.numericPrefix, r.numericResult " +
          "FROM RlRequestDetails r " +
          "WHERE r.id.specimenNo = :specimenNo")
  List<Object[]> findTestCodesBySpecimenNo(@Param("specimenNo") Long specimenNo);

  @Query("SELECT r.reasonCode FROM RlRequestDetails r WHERE r.id.specimenNo = :specimenNo")
  String findReasonCodeBySpecimenNo(@Param("specimenNo") String specimenNo);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("""
    SELECT r.resultStatus AS resultStatus, 
           r.billedYn AS billedYn, 
           r.lineNo AS lineNo, 
           r.orderLineNo AS orderLineNo, 
           COALESCE(r.billTestYn, 'N') AS billTestYn, 
           COALESCE(r.cancelledYn, 'N') AS cancelledYn, 
           COALESCE(r.testAttributeForOrder, '!!!!') AS testAttributeForOrder, 
           COALESCE(r.orderTestYn, 'N') AS orderTestYn, 
           r.releasedDate AS releasedDate, 
           COALESCE(r.groupTestYn, 'N') AS groupTestYn
    FROM RlRequestDetails r 
    WHERE r.id.patientId = :patientId 
      AND r.id.specimenNo = :specimenNo 
      AND r.id.testCode = :testCode 
      AND r.id.operatingFacilityId = :facilityId
  """)
  Map<String, Object> findRequestDetails(@Param("patientId") String patientId,
                                                   @Param("specimenNo") String specimenNo,
                                                   @Param("testCode") String testCode,
                                                   @Param("facilityId") String facilityId);


  @Query(value = "SELECT rrd.LINE_NO FROM RL_REQUEST_DETAIL rrd WHERE rrd.SPECIMEN_NO = :specimenNo AND rrd.TEST_CODE = :testCode ", nativeQuery = true)
  Integer getLineNumber(@Param("specimenNo") String specimenNo,
                        @Param("testCode") String testCode);
}