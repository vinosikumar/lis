package com.registration.repository;

import com.registration.model.RLReports;

import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
public interface RLReportsRepository extends JpaRepository<RLReports, String> {

  @Query("SELECT COALESCE(r.reportExecInd, 'PC') " +
      "FROM RLReports r " +
      "WHERE r.reportId = 'RLRCOLBL' " +
      "AND (r.operatingFacilityId = :facilityId OR r.operatingFacilityId = '*A')")
  String findReportExecInd(@Param("facilityId") String facilityId);

  @Query("SELECT COALESCE(r.reportExecInd, 'PC') " +
      "FROM RLReports r " +
      "WHERE r.reportId = 'RLRSPCLB' " +
      "AND (r.operatingFacilityId = :facilityId OR r.operatingFacilityId = '*A')")
  String findSpecialReportExecInd(@Param("facilityId") String facilityId);

  @Query(value = "SELECT COALESCE(BL_INTERFACE_YN,'N') as BL_INTERFACE_YN " +
          "FROM RL_PARAM_FOR_FACILITY " +
          "WHERE OPERATING_FACILITY_ID = :facilityId",nativeQuery = true)
  Map<String, Object> getPBLInterfaced(@Param("facilityId") String facilityId);

  @Query(value = "SELECT COALESCE(CHARGE_POSTING_MODE,'X') as CHARGE_POSTING_MODE," +
          " LINKED_PATIENT_ID as LinkedPatientID,BLNG_GRP_ID as BlingGroupId,BLNG_CLASS_CODE as BlingClassCode,CUST_CODE as customerCode" +
          " FROM BL_AM_REFERRAL" +
          " WHERE  REFERRAL_CODE = :referralCode", nativeQuery = true)
  Map<String, Object> getPostModeAndLinkedPatId(@Param("referralCode") String referralCode);
  
	@Query(value = """
			SELECT COALESCE(r.printYn, 'N') as printYn,
			COALESCE(r.reportExecInd, 'PC') as reportExecInd
			FROM RLReports r
			WHERE r.reportId = :reportId
			AND r.lisModuleId = :moduleId""")
	Map<String, String> findPrintYnAndReportExecInd(@Param("moduleId") String moduleId,@Param("reportId") String reportId);
  
  @Query(value = "SELECT SHIFT_1_START_TIME as shift1StartTime, SHIFT_2_START_TIME as shift2StartTime, SHIFT_3_START_TIME as shift3StartTime " +
          "FROM RL_PARAM_FOR_FACILITY " +
          "WHERE OPERATING_FACILITY_ID = :facilityId",
  nativeQuery = true)
  Map<String, Object> findShiftTimesForFacility(@Param("facilityId") String facilityId);

  @Query(value = "SELECT SHIFT_1_START_TIME, SHIFT_2_START_TIME, SHIFT_3_START_TIME " +
          "FROM RL_PARAM",
  nativeQuery = true)
  Map<String, Object> findDefaultShiftTimes();

    @Query(value = "SELECT COUNT(*) FROM RL_ONLINE_INSTRUMENT_TEST " +
            "WHERE OPERATING_FACILITY_ID = :facilityId " +
            "AND TEST_CODE IN ( " +
            "   SELECT TEST_CODE FROM RL_TEST_RESULT " +
            "   WHERE SPECIMEN_NO = :specimenNo " +
            "   AND OPERATING_FACILITY_ID = :facilityId )",
            nativeQuery = true)
    int countInstrumentTests(@Param("facilityId") String facilityId,
                             @Param("specimenNo") String specimenNo);

    @Query(value = "SELECT COUNT(*) FROM RL_SHIFT_WISE_STAT_HDR " + "WHERE OPERATING_FACILITY_ID = :facilityId "
            + "AND SPECIMEN_DATE = :specimenDate " + "AND SECTION_CODE = :sectionCode", nativeQuery = true)
    int countShiftWiseStatHdr(@Param("facilityId") String facilityId, @Param("specimenDate") String specimenDate,
                              @Param("sectionCode") String sectionCode);

    @Modifying
    @Query(value = "INSERT INTO RL_SHIFT_WISE_STAT_HDR " +
            "(OPERATING_FACILITY_ID, SPECIMEN_DATE, SECTION_CODE, ADDED_BY_ID, ADDED_DATE, ADDED_AT_WS_NO, ADDED_FACILITY_ID) " +
            "VALUES (:facilityId, :specimenDate, :sectionCode, 'USER', SYSDATE, 'DFLTWS_NO', :facilityId)",
            nativeQuery = true)
    void insertShiftWiseStatHdr(@Param("facilityId") String facilityId,
                                @Param("specimenDate") String specimenDate,
                                @Param("sectionCode") String sectionCode);

    @Modifying
    @Query(value = "INSERT INTO RL_SHIFT_WISE_STAT_DTL " + "(OPERATING_FACILITY_ID, SPECIMEN_DATE, SECTION_CODE, "
            + " REQUEST_SHIFT_1, ANALYZER_SHIFT_1, REPORTED_SHIFT_1, "
            + " REQUEST_SHIFT_2, ANALYZER_SHIFT_2, REPORTED_SHIFT_2, "
            + " REQUEST_SHIFT_3, ANALYZER_SHIFT_3, REPORTED_SHIFT_3) "
            + "VALUES (:facilityId, :specimenDate, :sectionCode, "
            + " COALESCE(:count, 0), COALESCE(:count, 0), COALESCE(:count, 0), "
            + " COALESCE(:count, 0), COALESCE(:count, 0), COALESCE(:count, 0), "
            + " COALESCE(:count, 0), COALESCE(:count, 0), COALESCE(:count, 0))", nativeQuery = true)
    void insertShiftWiseStatDtl(@Param("facilityId") String facilityId, @Param("specimenDate") String specimenDate,
                                @Param("sectionCode") String sectionCode, @Param("count") Integer count);

	@Query(value = "SELECT NVL(bl_sample_task_yn, 'N') FROM RL_PARAM_FOR_FACILITY "
			+ "WHERE OPERATING_FACILITY_ID = :facilityId", nativeQuery = true)
	String findBlSampleTaskYn(@Param("facilityId") String facilityId);

}
