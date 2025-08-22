package com.registration.repository;

import com.registration.dto.IntervalTestDetailsDTO;
import com.registration.model.RlIntervalTestSpecimen;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface RlIntervalTestSpecimenRepository extends JpaRepository<RlIntervalTestSpecimen, Long> {

    @Query("SELECT r.groupTestCode " +
            "FROM RlIntervalTestSpecimen r " +
            "WHERE r.specimenNo = :specimenNo " +
            "AND r.operatingFacilityId = :facilityId " +
            "AND r.testCode = :testCode")
    String findGroupTestCodeBySpecimenAndFacilityAndTestCode(@Param("specimenNo") Integer specimenNo,
                                                                    @Param("facilityId") String facilityId,
                                                                    @Param("testCode") String testCode);

	@Modifying
	@Transactional
	@Query("UPDATE RlIntervalTestSpecimen SET cancelledYn= 'Y' WHERE intervalTestSpecimenNo = :SPECIMEN_NO AND operatingFacilityId = :P_FACILITY_ID")
	void updateCancelledYN(@Param("SPECIMEN_NO") Long specimenNo, @Param("P_FACILITY_ID") String facilityId);

	@Query(value = "SELECT COUNT(*) FROM RL_INTERVAL_TEST_SPECIMENS " + "WHERE INTERVAL_TEST_SPECIMEN_NO = :SPECIMEN_NO "
			+ "AND OPERATING_FACILITY_ID = :P_FACILITY_ID", nativeQuery = true)
	Long getCountOfIntervalTest(@Param("SPECIMEN_NO") Long specimenNo, @Param("P_FACILITY_ID") String facilityId);

	@Query("SELECT COUNT(i) FROM RlIntervalTestSpecimen i WHERE i.specimenNo = :specimenNo AND i.operatingFacilityId = :facilityId AND i.testCode = :testCode")
	long countBySpecimenNoAndFacilityIdAndTestCode(@Param("specimenNo") Long specimenNo,
												   @Param("facilityId") String facilityId,
												   @Param("testCode") String testCode);

	@Query("""
       SELECT COUNT(r) FROM RlIntervalTestSpecimen r
       WHERE r.specimenNo = :specimenNo
         AND r.operatingFacilityId = :facilityId
         AND (r.testCode = :testCode
              OR r.testCode IN (
                   SELECT d.testCode FROM RlGroupTestDetail d
                   WHERE d.groupTestCode = :testCode
               ))
   """)
	long countBySpecimenAndTest(@Param("specimenNo") String specimenNo,
								@Param("testCode") String testCode,
								@Param("facilityId") String facilityId);

	@Query("""
       SELECT COUNT(r) FROM RlIntervalTestSpecimen r
       WHERE r.orderId = :orderId
         AND r.orderTypeCode = :orderTypeCode
         AND r.operatingFacilityId = :facilityId
         AND (r.testCode = :testCode
              OR r.testCode IN (
                   SELECT d.testCode FROM RlGroupTestDetail d
                   WHERE d.groupTestCode = :testCode
               ))
   """)
	long countByOrderAndTest(@Param("orderId") String orderId,
							 @Param("orderTypeCode") String orderTypeCode,
							 @Param("testCode") String testCode,
							 @Param("facilityId") String facilityId);

	Optional<RlIntervalTestSpecimen> findByOrderIdAndOrderTypeCodeAndOperatingFacilityIdAndTestCodeAndSeqNo(
			String orderId, String orderTypeCode, String facilityId, String testCode, Long seqNo);

	@Query(value = """
    SELECT SPECIMEN_NO FROM RL_INTERVAL_TEST_SPECIMENS
    WHERE INTERVAL_TEST_SPECIMEN_NO = :specimenNo
    """, nativeQuery = true)
	List<String> fetchSpecimensForIntervalSpecimen(@Param("specimenNo") Long specimenNo);

	@Query("""
    SELECT new com.registration.dto.IntervalTestDetailsDTO(
        a.description,
        b.specimenNo,
        b.testCode,
        b.groupTestCode,
        a.durationUnit,
        a.durationForNextSpecs,
        b.specimenCollectDateTime,
        a.seqNo
    )
    FROM RlIntervalTestDescLangVw a
    JOIN RlIntervalTestSpecimen b
      ON a.testCode = b.testCode
     AND a.seqNo = b.seqNo
    WHERE b.operatingFacilityId = :facilityId
      AND (b.groupTestCode = :testCode
           OR a.testCode IN (
               SELECT d.testCode FROM RlGroupTestDetail d WHERE d.groupTestCode = :testCode
           ))
      AND b.orderId = :orderId
      AND b.orderTypeCode = :orderTypeCode
      AND a.languageId = :languageId
    ORDER BY a.seqNo
    """)
	List<IntervalTestDetailsDTO> findIntervalTestDetails(
			@Param("facilityId") String facilityId,
			@Param("testCode") String testCode,
			@Param("orderId") String orderId,
			@Param("orderTypeCode") String orderTypeCode,
			@Param("languageId") String languageId
	);

}


