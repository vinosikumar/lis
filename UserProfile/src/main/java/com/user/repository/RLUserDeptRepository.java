package com.user.repository;

import com.user.model.RLUserDept;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RLUserDeptRepository extends CrudRepository<RLUserDept, Long> {


    @Query(value = "SELECT COUNT(r.section_code) FROM RL_USER_DEPT r WHERE r.user_id = :userId  AND r.operating_facility_id = :facilityId", nativeQuery = true)
    int countByUserIdAndFacilityId(@Param("facilityId") String facilityId,@Param("userId") String userId);



    @Query(value = "SELECT r.section_code FROM RL_USER_DEPT r WHERE r.user_id = :userId AND r.operating_facility_id = :facilityId AND COALESCE(r.default_section_yn, 'N') = 'Y'", nativeQuery = true)
    String findSectionCodeByUserIdAndFacilityIdWithDefault(@Param("facilityId") String facilityId,@Param("userId") String userId);

    @Query(value = "SELECT COUNT(*) FROM RL_USER_DEPT r " +
            "WHERE r.operating_facility_id = :facilityId " +
            "AND r.user_id = :userId " +
            "AND r.section_code = :sectionCode " +
            "AND COALESCE(r.status, '!') <> 'S'",
            nativeQuery = true)
    int countValidSections(@Param("facilityId") String facilityId,
                           @Param("userId") String userId,
                           @Param("sectionCode") String sectionCode);

    @Query(value = "SELECT COUNT(*) FROM RL_USER_DEPT r " +
            "WHERE r.operating_facility_id = :facilityId " +
            "AND r.user_id = :userId " +
            "AND r.section_code = :sectionCode " +
            "AND COALESCE(r.status, '!') <> 'S' " +
            "AND r.user_id IN ( " +
            "    SELECT p.user_id FROM SY_PHYSICIAN_MAST p " +
            "    WHERE p.facility_id = COALESCE(:orderedFacilityId, :facilityId) " +
            "    AND ( " +
            "        (:version = '4.1' AND p.pract_type IN ('TL', 'PT')) " +
            "        OR (:version <> '4.1') " +
            "    ) " +
            "    AND COALESCE(p.status, '!') <> 'S' " +
            ")",
            nativeQuery = true)
    int countValidSectionsWithPhysician(
            @Param("facilityId") String facilityId,
            @Param("userId") String userId,
            @Param("sectionCode") String sectionCode,
            @Param("orderedFacilityId") String orderedFacilityId,
            @Param("version") String version);
}
