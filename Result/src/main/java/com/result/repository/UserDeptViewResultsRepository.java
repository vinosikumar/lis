package com.result.repository;

import com.result.model.RlUserDeptViewResults;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserDeptViewResultsRepository extends JpaRepository<RlUserDeptViewResults, Long> {

    @Query(value = "SELECT u.VIEW_CONFIDENTIAL_YN FROM RL_USER_DEPT_VIEW_RESULTS u " +
            "WHERE u.SECTION_CODE = :sectionCode " +
            "AND u.OPERATING_FACILITY_ID = :facilityId " +
            "AND u.USER_ID = :userId", nativeQuery = true)
    Optional<String> findViewConfidentialYnBySectionCodeAndFacilityIdAndUserId(
            @Param("sectionCode") String sectionCode,
            @Param("facilityId") String facilityId,
            @Param("userId") String userId);

    @Query(value = "select userenv('sessionid'), to_char(sysdate,'DDMMYYYYHH24:MI') \n" +
            "      from dual ", nativeQuery = true)
    Object[] getSessionDetails();
}

