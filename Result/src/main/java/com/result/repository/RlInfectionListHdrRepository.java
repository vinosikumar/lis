package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.result.model.RlInfectionListHdr;
import jakarta.transaction.Transactional;

public interface RlInfectionListHdrRepository extends JpaRepository<RlInfectionListHdr, Long> {

	@Modifying
	@Transactional
	@Query(value = "INSERT INTO RL_INFECTION_LIST_HDR (OPERATING_FACILITY_ID, SEQUENCE_NO, SOURCE_TYPE, SOURCE_CODE, "
			+ "ORGANISM_CODE, ANTIBIOTIC_CODE, SENSITIVITY_IND, ADDED_BY_ID, ADDED_DATE, ADDED_AT_WS_NO, ADDED_FACILITY_ID) "
			+ "VALUES (:facilityId, :sequenceNo, :sourceType, :sourceCode, :organismCode, "
			+ ":antibioticCode, :sensitivityInd, :user, :specRegDateTime, :addedAtWsNo, :addedFacilityId)", nativeQuery = true)
	void insertInfectionListHdr(@Param("facilityId") String facilityId, @Param("sequenceNo") Long sequenceNo,
			@Param("sourceType") String sourceType, @Param("sourceCode") String sourceCode,
			@Param("organismCode") String organismCode, @Param("antibioticCode") String antibioticCode,
			@Param("sensitivityInd") String sensitivityInd, @Param("user") String user,
			@Param("specRegDateTime") String specRegDateTime, @Param("addedAtWsNo") String addedAtWsNo,
			@Param("addedFacilityId") String addedFacilityId);
}
