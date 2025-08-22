package com.registration.repository;

import com.registration.model.UserDepartment;
import com.registration.model.compositekeys.UserDepartmentId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;

@Repository
public interface UserDepartmentRepository extends JpaRepository<UserDepartment, UserDepartmentId> {

    Optional<UserDepartment> findById_OperatingFacilityIdAndId_UserIdAndId_SectionCode(
            String operatingFacilityId, String userId, String sectionCode);
    
    @Query("SELECT COALESCE(u.patChartYn, 'N') FROM UserDepartment u " +
            "WHERE u.id.sectionCode = :sectionCode " +
            "AND u.id.operatingFacilityId = :facilityId " +
            "AND u.id.userId = :userId")
     String getPatientChartAccess(@Param("sectionCode") String sectionCode,
                                  @Param("userId") String userId,
                                  @Param("facilityId") String facilityId);
   
    @Query(value = "SELECT " +
            "NVL(SCAN_REQUIRED_YN, 'N') AS scanRequiredYn, " +
            "NVL(ALERT_REQUIRED_YN, 'N') AS alertRequiredYn, " +
            "NVL(REMARKS_REQUIRED_YN, 'N') AS remarksRequiredYn " +
            "FROM PR_BARCODE_SCAN_SETUP " +
            "WHERE FUNCTION_ID = :functionId " +
            "AND PATIENT_CLASS = :patientClassss",
    nativeQuery = true)
    Map<String, Object> findScanSetup(@Param("functionId") String functionId, 
                               @Param("patientClass") String patientClass);


    @Query(value = " SELECT VIEW_CONFIDENTIAL_YN " +
            "      FROM  RL_USER_DEPT_VIEW_RESULTS " +
            "      WHERE SECTION_CODE= :sectionCode " +
            "      AND OPERATING_FACILITY_ID= :facilityId " +
            "      AND USER_ID = :userId ", nativeQuery = true)
    String viewConfidentialTestValue(@Param("sectionCode") String sectionCode,
                                     @Param("facilityId") String facilityId,
                                     @Param("userId") String userId);
}
