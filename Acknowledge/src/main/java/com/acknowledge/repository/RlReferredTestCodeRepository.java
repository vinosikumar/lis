package com.acknowledge.repository;

import com.acknowledge.model.RlReferredTestCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * The interface Rl referred test code repository.
 */
public interface RlReferredTestCodeRepository extends JpaRepository<RlReferredTestCode, String> {

    /**
     * Find by operating facility id and test code optional.
     *
     * @param operatingFacilityId the operating facility id
     * @param testCode            the test code
     * @return the optional
     */
    Optional<RlReferredTestCode> findByOperatingFacilityIdAndTestCode(String operatingFacilityId, String testCode);

    /**
     * Gets referred test codes.
     *
     * @param facilityId the facility id
     * @param testCode   the test code
     * @return the referred test codes
     */
    @Query(value = " " +
            " SELECT * " +
            "  FROM   RL_REFERRED_TEST_CODE " +
            "  WHERE  OPERATING_FACILITY_ID = :facilityId " +
            "  AND TEST_CODE = :testCode ", nativeQuery = true)
    List<RlReferredTestCode> getReferredTestCodes(@Param("facilityId") String facilityId,
                                      @Param("testCode") String testCode);


}