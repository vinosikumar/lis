package com.result.repository;


import com.result.dto.IntervalTestSpecimenDto;
import com.result.model.RlIntervalTestSpecimens;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface RlIntervalTestSpecimensRepository extends JpaRepository<RlIntervalTestSpecimens, Long> {

    @Query("SELECT COALESCE(r.seqNo, 1) " +
            "FROM RlIntervalTestSpecimens r " +
            "WHERE r.specimenNo = :specimenNo " +
            "AND r.operatingFacilityId = :operatingFacilityId " +
            "AND r.testCode = :testCode " +
            "AND COALESCE(r.cancelledYn, 'N') <> 'Y'")
    Long findIntervalSeqNo(@Param("specimenNo") Long specimenNo,
                           @Param("operatingFacilityId") String operatingFacilityId,
                           @Param("testCode") String testCode);
    
    
    @Query(value = "SELECT DISTINCT A.interval_test_specimen_no " +
            "FROM RL_INTERVAL_TEST_SPECIMENS A " +
            "WHERE A.specimen_no = :specimenNo " +
            "AND A.operating_facility_id = :operatingFacilityId " +
            "AND NVL(A.cancelled_yn, 'N') <> 'Y' " +
            "AND NVL(A.status, 'O') = 'R'", 
            nativeQuery = true)
	List<String> findDistinctIntervalTestSpecimenNos(@Param("specimenNo") String specimenNo,
			@Param("operatingFacilityId") String operatingFacilityId);

    @Query(value = "SELECT test_code FROM RL_REQUEST_DETAIL " +
            "WHERE specimen_no = :specimenNo " +
            "AND operating_facility_id = :operatingFacilityId " +
            "AND NVL(result_status, 'O') = 'R'", 
    nativeQuery = true)
	List<String> findTestCodesBySpecimen(@Param("specimenNo") String specimenNo,
			@Param("operatingFacilityId") String operatingFacilityId);
    
    @Query(value = "SELECT COUNT(*) FROM RL_INTERVAL_TEST_SPECIMENS " +
            "WHERE interval_test_specimen_no = :intervalTestSpecimenNo " +
            "AND operating_facility_id = :operatingFacilityId " +
            "AND NVL(cancelled_yn, 'N') <> 'Y' " +
            "AND NVL(status, 'O') NOT IN ('R', 'P')", 
    nativeQuery = true)
	Long countValidSpecimens(@Param("intervalTestSpecimenNo") String intervalTestSpecimenNo,
			@Param("operatingFacilityId") String operatingFacilityId);

    @Query(value = "SELECT COUNT(*) FROM RL_INTERVAL_TEST_SPECIMENS " +
            "WHERE specimen_no = :specimenNo " +
            "AND operating_facility_id = :operatingFacilityId " +
            "AND group_test_code = :groupTestCode " +
            "AND NVL(cancelled_yn, 'N') <> 'Y'", 
    nativeQuery = true)
	Long countValidSpecimens(@Param("specimenNo") String specimenNo,
			@Param("operatingFacilityId") String operatingFacilityId, @Param("groupTestCode") String groupTestCode);


    @Query("""
            SELECT new com.result.dto.IntervalTestSpecimenDto(
                r.specimenNo, r.intervalTestSpecimenNo, r.status, r.testCode, r.groupTestCode)
            FROM RlIntervalTestSpecimens r
            WHERE r.intervalTestSpecimenNo = :intervalTestSpecimenNo
            AND r.operatingFacilityId = :facilityId
            AND COALESCE(r.cancelledYn, 'N') <> 'Y'
            AND COALESCE(r.status, 'O') IN ('R', 'P')
        """)
	List<IntervalTestSpecimenDto> findMatchingSpecimens(@Param("intervalTestSpecimenNo") Long intervalTestSpecimenNo,
			@Param("facilityId") String facilityId);

	
	@Query(value = """
            SELECT new com.result.dto.IntervalTestSpecimenDto(
                r.specimenNo, r.intervalTestSpecimenNo, r.status, r.testCode, r.groupTestCode)
            FROM RlIntervalTestSpecimens r
            WHERE r.intervalTestSpecimenNo = :intervalTestSpecimenNo
            AND r.operatingFacilityId = :facilityId
            AND r.groupTestCode IN (:groupTestCodes)
            AND COALESCE(r.cancelledYn, 'N') <> 'Y'
            AND COALESCE(r.status, 'O') IN ('R', 'P')
        """)
	List<IntervalTestSpecimenDto> findMatchingSpecimens(@Param("intervalTestSpecimenNo") Long intervalTestSpecimenNo,
			@Param("facilityId") String facilityId, @Param("groupTestCodes") List<String> groupTestCodes);

	@Query(value = """
            SELECT new com.result.dto.IntervalTestSpecimenDto(
                r.specimenNo, r.intervalTestSpecimenNo, r.status, r.testCode, r.groupTestCode)
            FROM RlIntervalTestSpecimens r
            WHERE r.intervalTestSpecimenNo = :intervalTestSpecimenNo
            AND r.operatingFacilityId = :facilityId
            AND r.specimenNo <> :specimenNo
            AND COALESCE(r.cancelledYn, 'N') <> 'Y'
        """)
	List<IntervalTestSpecimenDto> findMatchingSpecimens(@Param("intervalTestSpecimenNo") Long intervalTestSpecimenNo,
														@Param("facilityId") String facilityId, @Param("specimenNo") Long specimenNo);
	
	@Query("""
		    SELECT r.intervalTestSpecimenNo 
		    FROM RlIntervalTestSpecimens r 
		    WHERE r.specimenNo = :specimenNo 
		      AND r.operatingFacilityId = :facilityId
		      AND r.groupTestCode = :groupTestCode
		      AND r.testCode = :testCode
		      AND COALESCE(r.cancelledYn, 'N') <> 'Y'
		""")
	String findIntervalTestSpecimenNo(@Param("specimenNo") Long specimenNo, @Param("facilityId") String facilityId,
			@Param("groupTestCode") String groupTestCode, @Param("testCode") String testCode);

	@Modifying
	@Query("""
	    UPDATE RlIntervalTestSpecimens r 
	    SET r.status = :status 
	    WHERE r.specimenNo = :specimenNo 
	      AND r.operatingFacilityId = :facilityId 
	      AND r.testCode = :testCode
	""")
	void updateTestSpecimenStatus(@Param("status") String status, @Param("specimenNo") Long specimenNo,
			@Param("facilityId") String facilityId, @Param("testCode") String testCode);
	
	@Query("""
		    SELECT COUNT(a) 
		    FROM RlIntervalTestSpecimens a, RlGroupTestDetail b
		    WHERE a.intervalTestSpecimenNo = :dNo
		      AND a.operatingFacilityId = :facilityId
		      AND a.groupTestCode = b.id.groupTestCode
		      AND COALESCE(a.cancelledYn, 'N') <> 'Y'
		""")
	long countMatchingSpecimens(@Param("dNo") String dNo, @Param("facilityId") String facilityId);
	
	@Query("""
		    SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END 
		    FROM RlIntervalTestSpecimens r
		    WHERE r.specimenNo = :specimenNo
		      AND r.operatingFacilityId = :facilityId
		      AND r.testCode = :testCode
		      AND COALESCE(r.cancelledYn, 'N') = :cancelledYn
		      AND r.status IN :statuses
		""")
	boolean existsBySpecimenNoAndFacilityIdAndTestCodeAndCancelledYnAndStatus(@Param("specimenNo") Long specimenNo,
			@Param("facilityId") String facilityId, @Param("testCode") String testCode,
			@Param("cancelledYn") String cancelledYn, @Param("statuses") List<String> statuses);
	
	@Transactional
	@Modifying
	@Query("""
	    UPDATE RlIntervalTestSpecimens r 
	    SET r.status = :status
	    WHERE r.specimenNo = :specimenNo
	      AND r.operatingFacilityId = :facilityId
	      AND r.testCode = :testCode
	""")
	void updateStatusBySpecimenNoAndFacilityIdAndTestCode(@Param("status") String status,
			@Param("specimenNo") Long specimenNo, @Param("facilityId") String facilityId,
			@Param("testCode") String testCode);


	@Query(value = "SELECT DISTINCT INTERVAL_TEST_SPECIMEN_NO " +
            "FROM RL_INTERVAL_TEST_SPECIMENS " +
            "WHERE SPECIMEN_NO = :specimenNo " +
            "AND OPERATING_FACILITY_ID = :facilityId " +
            "AND COALESCE(CANCELLED_YN, 'N') <> 'Y' " +
            "AND COALESCE(STATUS, 'O') = 'R'",
			nativeQuery = true)
	List<Long> findDistinctIntervalTestSpecimenNos(Long specimenNo, String facilityId);

	@Query(value = "SELECT COUNT(*) " +
            "FROM RL_INTERVAL_TEST_SPECIMENS " +
            "WHERE INTERVAL_TEST_SPECIMEN_NO = :intervalNo " +
            "AND OPERATING_FACILITY_ID = :facilityId " +
            "AND COALESCE(OPERATING_FACILITY_ID, 'N') <> 'Y' " +
            "AND COALESCE(STATUS, 'O') NOT IN :statuses",
			nativeQuery = true)
	Long countByIntervalTestSpecimenNoAndFacilityIdAndStatusNotIn(Long intervalNo, String facilityId, List<String> statuses);

	@Query(value = "SELECT COUNT(*) " +
            "FROM RL_INTERVAL_TEST_SPECIMENS " +
            "WHERE SPECIMEN_NO = :specimenNo " +
            "AND OPERATING_FACILITY_ID = :facilityId " +
            "AND GROUP_TEST_CODE = :testCode " +
            "AND COALESCE(CANCELLED_YN, 'N') <> 'Y'",
			nativeQuery = true)
	Long countBySpecimenNoAndFacilityIdAndGroupTestCode(Long specimenNo, String facilityId, String testCode);

	@Query(value = """
            SELECT interval_test_specimen_no, group_test_code
            FROM RL_INTERVAL_TEST_SPECIMENS
            WHERE specimen_no = :specimenNo
            AND operating_facility_id = :facilityId
            AND (test_code = :groupTest OR group_test_code = :groupTest)
            """, nativeQuery = true)
	List<Object[]> findIntervalTestSpecimenNoAndGroupTestCode(
			@Param("specimenNo") Long specimenNo,
			@Param("facilityId") String facilityId,
			@Param("groupTest") String groupTest
	);

	@Query(value = """
            SELECT COUNT(1)
            FROM RL_INTERVAL_TEST_SPECIMENS
            WHERE interval_test_specimen_no = :intervalTestSpecNo
            AND operating_facility_id = :facilityId
            AND (test_code = :groupTest OR group_test_code = :groupTest)
            AND NVL(cancelled_yn, 'N') <> 'Y'
            """, nativeQuery = true)
	Long countIntervalTestSpecimens(
			@Param("intervalTestSpecNo") Long intervalTestSpecNo,
			@Param("facilityId") String facilityId,
			@Param("groupTest") String groupTest
	);

	@Query(value = """
            SELECT NVL(status, 'O') as status, group_test_code
            FROM RL_INTERVAL_TEST_SPECIMENS A
            WHERE A.interval_test_specimen_no = :intervalTestSpecNo
            AND A.operating_facility_id = :facilityId
            AND (A.test_code = :groupTest OR A.group_test_code = :groupTest)
            AND NVL(A.cancelled_yn, 'N') <> 'Y'
            """, nativeQuery = true)
	List<Object[]> findStatusAndGroupTestCode(
			@Param("intervalTestSpecNo") Long intervalTestSpecNo,
			@Param("facilityId") String facilityId,
			@Param("groupTest") String groupTest
	);

	@Query(value = """
        SELECT interval_test_specimen_no
        FROM RL_INTERVAL_TEST_SPECIMENS 
        WHERE specimen_no = :specimenNo 
          AND operating_facility_id = :facilityId 
          AND NVL(cancelled_yn, 'N') <> 'Y'
    """, nativeQuery = true)
	List<Long> findIntervalTestSpecimenNo(@Param("specimenNo") Long specimenNo, @Param("facilityId") String facilityId);

	@Query("SELECT COALESCE(r.seqNo, 1) FROM RlIntervalTestSpecimens r " +
			"WHERE r.specimenNo = :specimenNo " +
			"AND r.operatingFacilityId = :facilityId " +
			"AND r.testCode = :testCode " +
			"AND COALESCE(r.cancelledYn, 'N') <> 'Y'")
	Integer findSeqNoBySpecimenNoAndFacilityIdAndTestCode(
			@Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId,
			@Param("testCode") String testCode);

	@Query("SELECT intervalTestSpecimenNo FROM RlIntervalTestSpecimens WHERE specimenNo= :specimenNo AND COALESCE(cancelledYn,'N') <> 'Y'")
	List<Object[]> getIntervaltestBySpecimenNo(@Param("specimenNo") String specimenNo);

	@Query(value = """
			SELECT a.GROUP_TEST_CODE FROM RL_INTERVAL_TEST_SPECIMENS a WHERE a.SPECIMEN_NO = :vdNo
			AND a.OPERATING_FACILITY_ID = :facilityId
			AND (a.TEST_CODE = :groupTest OR a.GROUP_TEST_CODE = :groupTest) AND (a.ORDER_ID, a.ORDER_TYPE_CODE) IN (
			SELECT o.OrderLineId.orderId, o.OrderLineId.orderTypeCode FROM OrOrderLine o WHERE o.OrderLineId.orderId = :vOrderId
			AND o.orderTypeCode = :vOrderTypeCode AND o.orderCatalogCode = :vOrderCatalog)
			AND COALESCE(a.cancelledYn, 'N') <> 'Y'""", nativeQuery = true)
	List<String> findGroupTestCode(@Param("vdNo") Long vdNo, @Param("facilityId") String facilityId,
			@Param("groupTest") String groupTest, @Param("vOrderId") String vOrderId,
			@Param("vOrderTypeCode") String vOrderTypeCode, @Param("vOrderCatalog") String vOrderCatalog);

	@Query(value = """
        SELECT COALESCE(seq_no, 1)
        FROM RL_INTERVAL_TEST_SPECIMENS
        WHERE specimen_no = :specimenNo
          AND operating_facility_id = :facilityId
          AND test_code = :testCode
          AND COALESCE(cancelled_yn, 'N') <> 'Y'
        FETCH FIRST 1 ROWS ONLY
    """, nativeQuery = true)
	Integer findIntervalSeqNo(@Param("specimenNo") String specimenNo,
										@Param("facilityId") String facilityId,
										@Param("testCode") String testCode);

	@Query(value = """
    SELECT COUNT(1)
    FROM RL_INTERVAL_TEST_SPECIMENS
    WHERE specimen_no = :specimenNo
      AND operating_facility_id = :facilityId
      AND NVL(cancelled_yn, 'N') <> 'Y'
    """, nativeQuery = true)
	Long countIntervalSpecimens(
			@Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId
	);


	@Query(value = "SELECT NVL(seq_no, 1) FROM RL_INTERVAL_TEST_SPECIMENS " +
			"WHERE specimen_no = :specimenNo " +
			"AND operating_facility_id = :facilityId " +
			"AND test_code = :testCode " +
			"AND NVL(cancelled_yn, 'N') <> 'Y'", nativeQuery = true)
	String checkIntervalSpecimen(@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId, @Param("testCode") String testCode);

	@Query("""
    SELECT new com.result.dto.IntervalTestSpecimenDto(r.specimenNo, r.intervalTestSpecimenNo,
                                               r.status, r.testCode, r.groupTestCode)
    FROM RlIntervalTestSpecimens r
    WHERE r.intervalTestSpecimenNo = :intervalTestSpecimenNo
      AND r.operatingFacilityId = :facilityId
      AND r.specimenNo <> :specimenNo
      AND COALESCE(r.cancelledYn, 'N') <> 'Y'
""")
	List<IntervalTestSpecimenDto> findValidSpecimensExcluding(@Param("intervalTestSpecimenNo") Long intervalTestSpecimenNo,
															  @Param("specimenNo") Long specimenNo,
															  @Param("facilityId") String facilityId);

	@Query("""
    SELECT r.intervalTestSpecimenNo
    FROM RlIntervalTestSpecimens r
    WHERE r.specimenNo = :specimenNo
      AND r.testCode = :testCode
      AND r.groupTestCode = :groupTestCode
      AND r.operatingFacilityId = :facilityId
      AND COALESCE(r.cancelledYn, 'N') <> 'Y'
""")
	Long findIntervalTestSpecimenNum(@Param("specimenNo") Long specimenNo,
									@Param("testCode") String testCode,
									@Param("groupTestCode") String groupTestCode,
									@Param("facilityId") String facilityId);
}
