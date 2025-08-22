package com.testbase.repository;

import com.testbase.model.RLReferInTestCode;
import com.testbase.model.compositeKey.RLReferInTestCodeId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RLReferInTestCodeRepository extends JpaRepository<RLReferInTestCode, RLReferInTestCodeId> {

    @Query("SELECT r.testMethodCode FROM RLReferInTestCode r " +
            "WHERE r.id.testCode = :testCode AND r.id.operatingFacilityId = :facilityId")
    String findTestMethodCodeByTestCodeAndOperatingFacilityId(
            @Param("testCode") String testCode,
            @Param("facilityId") String facilityId);

    @Query(value = "SELECT DECODE(B.GROUP_TEST_YN, 'Y', 'G', 'I') AS groupType "
            + "FROM RL_REFER_IN_TEST_CODE A, RL_TEST_CODE_LANG_VW B " + "WHERE B.TEST_CODE = A.TEST_CODE "
            + "AND A.OPERATING_FACILITY_ID = :facilityId " + "AND B.LANGUAGE_ID = :languageId "
            + "AND B.TEST_CODE = :testCode " + "AND NVL(B.STATUS, '!') <> 'S' " + "AND NVL(A.EFF_STATUS, 'D') <> 'D' " +
            "UNION " +
            "SELECT DECODE(B.GROUP_TEST_YN, 'Y', 'G', 'I') AS groupType "
            + "FROM RL_REFERRED_TEST_CODE A, RL_TEST_CODE_LANG_VW B " + "WHERE B.TEST_CODE = A.TEST_CODE "
            + "AND A.OPERATING_FACILITY_ID = :facilityId " + "AND B.LANGUAGE_ID = :languageId "
            + "AND B.TEST_CODE = :testCode " + "AND NVL(B.STATUS, '!') <> 'S' " +
            "UNION " +
            "SELECT DECODE(A.GROUP_TEST_YN, 'Y', 'G', 'I') AS groupType " + "FROM RL_TEST_CODE_LANG_VW A "
            + "WHERE A.TEST_CODE = :testCode " + "AND A.LANGUAGE_ID = :languageId "
            + "AND NVL(A.SYSTEM_DEFINED_YN, 'N') = 'Y' " + "AND NVL(A.STATUS, '!') <> 'S'", nativeQuery = true)
    List<String> findGroupType(@Param("testCode") String testCode, @Param("languageId") String languageId,
                               @Param("facilityId") String facilityId);

}
