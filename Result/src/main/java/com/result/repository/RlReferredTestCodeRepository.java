package com.result.repository;

import com.result.dto.ReferredRequestDto;
import com.result.model.RlReferredTestCode;
import com.result.model.compositekeys.RlReferredTestCodeId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RlReferredTestCodeRepository extends JpaRepository<RlReferredTestCode, RlReferredTestCodeId> {

    @Query("SELECT 'Y' FROM RlReferredTestCode r WHERE r.id.operatingFacilityId = :facilityId AND r.id.testCode = :testCode")
    String findReferredTestYn(@Param("facilityId") String facilityId, @Param("testCode") String testCode);

    @Query("SELECT new com.result.dto.ReferredRequestDto(r.id.referredLabCode, r.units, r.leadTime) " +
            "FROM RlReferredTestCode r " +
            "WHERE r.id.operatingFacilityId = :facilityId " +
            "AND r.id.testCode = :testCode")
    ReferredRequestDto fetchReferredTestDetails(@Param("facilityId") String facilityId, @Param("testCode") String testCode);

    @Query(value = """
        SELECT test_method_code 
        FROM RL_REFER_IN_TEST_CODE 
        WHERE test_code = :testCode 
          AND operating_facility_id = :facilityId
        FETCH FIRST 1 ROWS ONLY
    """, nativeQuery = true)
    Optional<String> findTestMethodCode(@Param("testCode") String testCode,
                                        @Param("facilityId") String facilityId);

    @Query(value = "SELECT test_method_code FROM RL_REFER_IN_TEST_CODE WHERE test_code = :testCode AND operating_facility_id = :facilityId", nativeQuery = true)
    String flFindTestMethodCode(String testCode, String facilityId);


}
