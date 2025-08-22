package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.model.RlUserDeptViewResults;
import com.result.model.compositekeys.RlUserDeptViewResultsId;

@Repository
public interface RlUserDeptViewResultsRepository extends JpaRepository<RlUserDeptViewResults, RlUserDeptViewResultsId> {

    @Query("""
        SELECT u.viewConfidentialYn
          FROM RlUserDeptViewResults u
         WHERE u.id.sectionCode          = :sectionCode
           AND u.id.operatingFacilityId  = :facilityId
           AND u.id.userId               = :userId
        """)
    String findViewConfidentialYn(
        @Param("sectionCode") String sectionCode,
        @Param("facilityId")  String facilityId,
        @Param("userId")      String userId
    );
    
    @Query("""
        SELECT COALESCE(u.id.sectionCode, 'N')
          FROM RlUserDeptViewResults u
         WHERE u.id.sectionCode = :sectionCode
           AND u.id.operatingFacilityId = :facilityId
           AND u.id.userId = :userId
        """)
    String findPatientChartAccess(
        @Param("sectionCode") String sectionCode,
        @Param("facilityId")  String facilityId,
        @Param("userId")      String userId
    );
}