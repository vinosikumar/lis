package com.result.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.model.ReferInTestCode;
import com.result.model.compositekeys.ReferInTestCodeId;

@Repository
public interface ReferInTestCodeRepository extends JpaRepository<ReferInTestCode, ReferInTestCodeId> {

	@Query(value = """
			SELECT NVL(eff_status, '!') AS effStatus, NVL(REFERRED_TEST_YN, 'N') AS referredTestYn
			FROM RL_REFER_IN_TEST_CODE
			WHERE OPERATING_FACILITY_ID = :facilityId
			AND TEST_CODE = :testCode
			""", nativeQuery = true)
	Object[] findReflexTestStatus(@Param("facilityId") String facilityId, @Param("testCode") String testCode);

	@Query(value = """
			SELECT CASE WHEN COUNT(1) > 0 THEN 'X' ELSE NULL END
			FROM RL_REFERRED_TEST_CODE
			WHERE OPERATING_FACILITY_ID = :facilityId
			AND TEST_CODE = :testCode
			""", nativeQuery = true)
	String findReferredTestStatus(@Param("facilityId") String facilityId, @Param("testCode") String testCode);

	@Query(value = "SELECT r FROM ReferInTestCode r WHERE r.id.testCode = :testCode AND r.id.operatingFacilityId = :facilityId")
	Optional<ReferInTestCode> findByTestCodeAndFacilityId(@Param("testCode") String testCode,
			@Param("facilityId") String facilityId);
}
