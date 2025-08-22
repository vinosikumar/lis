package com.result.repository;

import com.result.model.SpecimenRuleValidation;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SpecimenRuleValidationRepository extends JpaRepository<SpecimenRuleValidation, com.result.model.compositekeys.SpecimenRuleValidationId> {

    @Transactional
    @Modifying
    @Query(value = "SELECT NVL(SPEC_RULE_COUNT, 0) " +
            "FROM RL_SPECIMEN_RULE_VALIDATION " +
            "WHERE TEST_CODE = :testCode " +
            "AND OPERATING_FACILITY_ID = :facilityId " +
            "FOR UPDATE OF SPEC_RULE_COUNT",
            nativeQuery = true)
    int findSpecRuleCountWithVMode(@Param("testCode") String testCode,
                                   @Param("facilityId") String facilityId);

    @Query("SELECT COALESCE(s.specRuleCount, 0) " +
            "FROM SpecimenRuleValidation s " +
            "WHERE s.id.testCode = :testCode " +
            "AND s.id.operatingFacilityId = :facilityId")
    int findSpecRuleCount(@Param("testCode") String testCode,
                              @Param("facilityId") String facilityId);

    @Modifying
    @Transactional
    @Query(value = "UPDATE RL_SPECIMEN_RULE_VALIDATION " +
            "SET SPEC_RULE_COUNT = :specRuleCount " +
            "WHERE OPERATING_FACILITY_ID = :facilityId AND TEST_CODE = :testCode",
            nativeQuery = true)
    int updateSpecimenRuleCount(@Param("testCode") String testCode,
                                @Param("specRuleCount") Integer specRuleCount,
                                @Param("facilityId") String facilityId);


    @Transactional
    @Modifying
    @Query("UPDATE SpecimenRuleValidation r " +
            "SET r.specRuleCount = :count " +
            "WHERE r.id.testCode = :testCode " +
            "AND r.id.operatingFacilityId = :facilityId")
    void updateSpecRuleCount(
            @Param("count") int count,
            @Param("testCode") String testCode,
            @Param("facilityId") String facilityId);


}
