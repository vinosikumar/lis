package com.order.repository;

import com.order.model.UserDepartment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * The interface User department repository.
 */
@Repository
public interface UserDepartmentRepository extends JpaRepository<UserDepartment, String> {

    /**
     * Gets user ids.
     *
     * @param facilityId         the facility id
     * @param sectionCode        the section code
     * @param applicationVersion the application version
     * @return the user ids
     */
    @Query(value = " SELECT user_id FROM RL_USER_DEPT WHERE operating_facility_id = :facilityId and section_code = :sectionCode AND USER_ID " +
            "      IN(SELECT user_id FROM SY_PHYSICIAN_MAST WHERE facility_id = :facilityId " +
            "      AND ( (:applicationVersion = '4.1' AND pract_type IN ('TL', 'PT') ) OR ( :applicationVersion <> '4.1'))" +
            "      AND NVL(status, '!') <> 'S') AND NVL(status, '!') <> 'S' ORDER BY 1", nativeQuery = true)
    List<String> getUserIds(@Param("facilityId") String facilityId, @Param("sectionCode") String sectionCode, @Param("applicationVersion") String applicationVersion);

    /**
     * Find location access type string.
     *
     * @param facilityId  the facility id
     * @param userId      the user id
     * @param sectionCode the section code
     * @return the string
     */
    @Query(value = " SELECT SECTION_LOC_ACCESS_TYPE " +
        "        FROM   RL_USER_DEPT " +
        "        WHERE  OPERATING_FACILITY_ID = :facilityId " +
        "        AND    USER_ID = :userId " +
        "        AND    SECTION_CODE = :sectionCode ", nativeQuery = true)
    String findLocationAccessType(
        @Param("facilityId") String facilityId,
        @Param("userId") String userId,
        @Param("sectionCode") String sectionCode);
}