package com.acknowledge.repository;

import com.acknowledge.model.UserDepartment;
import com.acknowledge.model.compositekeys.UserDepartmentId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserDepartmentRepository extends JpaRepository<UserDepartment, UserDepartmentId> {

    @Query("SELECT COUNT(r) " +
            "FROM UserDepartment r " +
            "WHERE r.id.operatingFacilityId = :facilityId " +
            "AND r.id.userId = :assignTo " +
            "AND r.id.sectionCode = :sectionCode " +
            "AND COALESCE(r.status, '!') <> 'S'")
    int countValidUserDept(@Param("facilityId") String facilityId,
                            @Param("assignTo") String assignTo,
                            @Param("sectionCode") String sectionCode);

    @Query(value = """
    SELECT COUNT(*) 
    FROM RL_USER_DEPT rud
    WHERE rud.OPERATING_FACILITY_ID = :facilityId
      AND rud.USER_ID = :assignTo
      AND rud.SECTION_CODE = :sectionCode
      AND NVL(rud.STATUS, '!') <> 'S'
      AND rud.USER_ID IN (
          SELECT spm.USER_ID
          FROM SY_PHYSICIAN_MAST spm
          WHERE spm.FACILITY_ID = :facilityId
            AND (
                 (:version = '4.1' AND spm.PRACT_TYPE IN ('TL', 'PT')) 
                 OR (:version <> '4.1')
            )
            AND NVL(spm.STATUS, '!') <> 'S'
      )
""", nativeQuery = true)
    int countValidAssignedUser(
            @Param("facilityId") String facilityId,
            @Param("assignTo") String assignTo,
            @Param("sectionCode") String sectionCode,
            @Param("version") String version
    );


}