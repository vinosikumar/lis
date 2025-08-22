package com.result.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.model.RLRulesOnSpecimen;

import java.util.Date;
import java.util.List;

@Repository
public interface RLRulesOnSpecimenRepository extends JpaRepository<RLRulesOnSpecimen, Long> {

	@Query("SELECT r FROM RLRulesOnSpecimen r " + "WHERE r.specimenNo = :specimenNo "
			+ "  AND r.operatingFacilityId = :facilityId " + "  AND r.testCode = :testCode "
			+ "  AND r.testReleasedDate IS NULL")
	List<RLRulesOnSpecimen> findForUpdate(@Param("specimenNo") Long specimenNo, @Param("facilityId") String facilityId,
										  @Param("testCode") String testCode);

	@Modifying
	@Transactional
	@Query(value = """
    INSERT INTO RL_RULES_ON_SPECIMEN (
        OPERATING_FACILITY_ID,
        SPECIMEN_NO,
        TEST_CODE,
        RULE_CODE,
        REFLEX_TEST_CODE,
        RULE_TECH_STATUS,
        RULE_PATH_STATUS,
        TEST_RELEASED_DATE,
        ADDED_BY_ID,
        MODIFIED_BY_ID,
        ADDED_DATE,
        MODIFIED_DATE,
        ADDED_AT_WS_NO,
        ADDED_FACILITY_ID,
        MODIFIED_AT_WS_NO,
        MODIFIED_FACILITY_ID,
        DATA_LIFE_CYCLE_FLAG
    ) VALUES (
        :operatingFacilityId,
        :specimenNo,
        :testCode,
        :ruleCode,
        :reflexTestCode,
        :ruleTechStatus,
        :rulePathStatus,
        :testReleasedDate,
        :addedById,
        :modifiedById,
        :addedDate,
        :modifiedDate,
        :addedAtWsNo,
        :addedFacilityId,
        :modifiedAtWsNo,
        :modifiedFacilityId,
        NULL
    )
""", nativeQuery = true)
	void insertRulesOnSpecimenNative(
			@Param("operatingFacilityId") String operatingFacilityId,
			@Param("specimenNo") Long specimenNo,
			@Param("testCode") String testCode,
			@Param("ruleCode") String ruleCode,
			@Param("reflexTestCode") String reflexTestCode,
			@Param("ruleTechStatus") String ruleTechStatus,
			@Param("rulePathStatus") String rulePathStatus,
			@Param("testReleasedDate") Date testReleasedDate,
			@Param("addedById") String addedById,
			@Param("modifiedById") String modifiedById,
			@Param("addedDate") Date addedDate,
			@Param("modifiedDate") Date modifiedDate,
			@Param("addedAtWsNo") String addedAtWsNo,
			@Param("addedFacilityId") String addedFacilityId,
			@Param("modifiedAtWsNo") String modifiedAtWsNo,
			@Param("modifiedFacilityId") String modifiedFacilityId
	);

}
