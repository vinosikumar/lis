package com.result.repository;

import com.result.model.UserDepartment;
import com.result.model.compositekeys.UserDepartmentId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserDepartmentRepository extends JpaRepository<UserDepartment, UserDepartmentId> {

    Optional<UserDepartment> findById_OperatingFacilityIdAndId_UserIdAndId_SectionCode(
            String operatingFacilityId, String userId, String sectionCode);

    @Query(value = """
    SELECT r.SECTION_LOC_ACCESS_TYPE
    FROM RL_USER_DEPT r
    WHERE r.OPERATING_FACILITY_ID = :facilityId
      AND r.USER_ID = :userId
      AND r.SECTION_CODE = :sectionCode
    """, nativeQuery = true)
    String findSectionLocAccessType(
        @Param("facilityId") String facilityId,
        @Param("userId") String userId,
        @Param("sectionCode") String sectionCode
    );

    @Query(value = "SELECT SECTION_CODE, STATUS FROM RL_USER_DEPT WHERE OPERATING_FACILITY_ID = :facilityId AND USER_ID = :userId", nativeQuery = true)
    List<Object[]> getSectionCodeAndStatus(@Param("facilityId") String facilityId, @Param("userId") String userId);

    @Query(value = """
        SELECT COUNT(section_code)
        FROM RL_USER_DEPT
        WHERE user_id = :userId
        AND operating_facility_id = :facilityId
        """, nativeQuery = true)
    int countUserSections(@Param("userId") String userId,
                          @Param("facilityId") String facilityId);

    @Query(value = """
        SELECT section_code
        FROM RL_USER_DEPT
        WHERE user_id = :userId
        AND operating_facility_id = :facilityId
        AND NVL(default_section_yn, 'N') = 'Y'
        """, nativeQuery = true)
    Optional<String> findDefaultSection(@Param("userId") String userId,
                                        @Param("facilityId") String facilityId);

    @Query(value = "SELECT SECTION_CODE FROM RL_USER_DEPT  " +
            "WHERE operating_facility_id = :facility_id AND user_id = :userId",nativeQuery = true)
    List<String> getSectionCodeByFacilityIdAndUserId(String facility_id, String userId);
}
