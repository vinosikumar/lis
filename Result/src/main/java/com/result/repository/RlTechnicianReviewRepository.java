package com.result.repository;

import com.result.dto.CategoryDetailsViewDTO;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import com.result.model.RlTechnicianReview;
import com.result.model.compositekeys.RlTechnicianReviewId;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface RlTechnicianReviewRepository extends JpaRepository<RlTechnicianReview, RlTechnicianReviewId> {

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM RL_TECHNICIAN_REVIEW WHERE SPECIMEN_NO = :specimenNo AND OPERATING_FACILITY_ID = :facilityId AND PATIENT_ID = :patientId", nativeQuery = true)
    void deleteFromReview(@Param("specimenNo") Long specimenNo, @Param("facilityId") String facilityId, @Param("patientId") String patientId);
    
    @Query(value = """
    SELECT COUNT(*)
    FROM RL_TECHNICIAN_REVIEW
    WHERE OPERATING_FACILITY_ID = :facilityId
    AND SECTION_CODE = :sectionCode
    AND ASSIGN_TO = :assignTo
    """, nativeQuery = true)
    int countByAssignTo(@Param("facilityId") String facilityId,
                        @Param("sectionCode") String sectionCode,
                        @Param("assignTo") String assignTo);

    @Query(value = """
    SELECT COUNT(*)
    FROM RL_TECHNICIAN_REVIEW r
    WHERE r.OPERATING_FACILITY_ID = :facilityId
    AND r.SECTION_CODE = :sectionCode
    AND (r.ASSIGN_TO = :assignTo OR r.SPECIMEN_NO IN (
        SELECT u.SPECIMEN_NO
        FROM RL_ASSIGN_TO_USERS u
        WHERE u.SECTION_CODE = :sectionCode
        AND u.OPERATING_FACILITY_ID = :facilityId
        AND u.USER_ID = :assignTo
        AND u.DEFAULT_YN = 'N'
    ))
    """, nativeQuery = true)
    int countByAssignToOrSpecimenInUsers(@Param("facilityId") String facilityId,
                                         @Param("sectionCode") String sectionCode,
                                         @Param("assignTo") String assignTo);

    @Query(value = """
    SELECT COUNT(*)
    FROM RL_TECHNICIAN_REVIEW
    WHERE SPECIMEN_NO = :specimenNo
    AND OPERATING_FACILITY_ID = :facilityId
    AND SECTION_CODE = :sectionCode
    AND ASSIGN_TO = :assignTo
    """, nativeQuery = true)
    int countByAssignToAndSpecimenNo(@Param("facilityId") String facilityId,
                                     @Param("sectionCode") String sectionCode,
                                     @Param("assignTo") String assignTo,
                                     @Param("specimenNo") Long specimenNo);


    @Query(value = """
    SELECT COUNT(*)
    FROM RL_TECHNICIAN_REVIEW r
    WHERE SPECIMEN_NO = :specimenNo
    AND OPERATING_FACILITY_ID = :facilityId
    AND SECTION_CODE = :sectionCode
    AND (r.ASSIGN_TO = :assignTo OR r.SPECIMEN_NO IN (
        SELECT u.SPECIMEN_NO
        FROM RL_ASSIGN_TO_USERS u
        WHERE u.SECTION_CODE = :sectionCode
        AND u.OPERATING_FACILITY_ID = :facilityId
        AND u.USER_ID = :assignTo
        AND NVL(u.DEFAULT_YN, 'N') = 'N'
        AND u.SPECIMEN_NO = :specimenNo
    ))
    """, nativeQuery = true)
    int countByAssignToOrSpecimenInUsersWithSpecimenNo(@Param("facilityId") String facilityId,
                                                       @Param("sectionCode") String sectionCode,
                                                       @Param("assignTo") String assignTo,
                                                       @Param("specimenNo") Long specimenNo);
    @Query(value = """
    SELECT COUNT(*)
    FROM RL_TECHNICIAN_REVIEW
    WHERE SPECIMEN_NO = :specimenNo
    AND OPERATING_FACILITY_ID = :facilityId
    AND SECTION_CODE = :sectionCode
    AND PATIENT_ID = :patientId
    """, nativeQuery = true)
    int countBySpecimenNo(@Param("facilityId") String facilityId,
                          @Param("sectionCode") String sectionCode,
                          @Param("specimenNo") Long specimenNo,
                          @Param("patientId") String patientId);

    @Query(value = """
    SELECT COUNT(*)
    FROM RL_TECHNICIAN_REVIEW
    WHERE SPECIMEN_NO = :specimenNo
    AND OPERATING_FACILITY_ID = :facilityId
    AND SECTION_CODE = :sectionCode
    AND PATIENT_ID = :patientId
    AND CATEGORY_CODE = :categoryCode
    AND CATEGORY_YEAR = :categoryYear
    AND CATEGORY_NUMBER = :categoryNumber
    """, nativeQuery = true)
    int countByCategory(@Param("facilityId") String facilityId,
                        @Param("sectionCode") String sectionCode,
                        @Param("specimenNo") Long specimenNo,
                        @Param("patientId") String patientId,
                        @Param("categoryCode") String categoryCode,
                        @Param("categoryYear") String categoryYear,
                        @Param("categoryNumber") String categoryNumber);

    @Query(value = """
    SELECT COUNT(*)
    FROM RL_TECHNICIAN_REVIEW r
    JOIN RL_TEST_RESULT a
        ON a.PATIENT_ID = r.PATIENT_ID
        AND a.SPECIMEN_NO = r.SPECIMEN_NO
        AND a.OPERATING_FACILITY_ID = r.OPERATING_FACILITY_ID
        AND a.SECTION_CODE = r.SECTION_CODE
    JOIN RL_OUTST_WORK_GROUP_DTL b
        ON a.TEST_CODE = b.TEST_CODE
        AND b.OPERATING_FACILITY_ID = r.OPERATING_FACILITY_ID
        AND b.OUTST_WORK_GROUP_CODE = :workgroupCode
    WHERE r.OPERATING_FACILITY_ID = :facilityId
    AND r.SECTION_CODE = :sectionCode
    """, nativeQuery = true)
    int countByWorkgroup(@Param("facilityId") String facilityId,
                         @Param("sectionCode") String sectionCode,
                         @Param("workgroupCode") String workgroupCode);
    /**
     * Check if a technician review exists for a given specimen number and facility ID
     * 
     * @param specimenNo the specimen number
     * @param facilityId the operating facility ID
     * @return 'Y' if a record exists, null otherwise
     */
    @Query(value = """
    SELECT CASE WHEN EXISTS (SELECT 1
    FROM RL_TECHNICIAN_REVIEW
    WHERE SPECIMEN_NO = :specimenNo
    AND OPERATING_FACILITY_ID = :facilityId) THEN 1 ELSE 0 END
    FROM DUAL
    """, nativeQuery = true)
    Integer existsBySpecimenNoAndFacilityId(@Param("specimenNo") Long specimenNo,
                                          @Param("facilityId") String facilityId);

    RlTechnicianReview findFirstById_SpecimenNoInAndId_OperatingFacilityIdAndSectionCodeInOrderBySectionCode(
            Collection<Long> specimenNos,
            String facilityId,
            Collection<String> sectionCodes
    );

    @Query(value = """
    SELECT CATEGORY_CODE, 
           CATEGORY_YEAR, 
           CATEGORY_NUMBER, 
           URGENT_INDICATOR
    FROM RL_TECHNICIAN_REVIEW
    WHERE PATIENT_ID = :patientId
      AND SPECIMEN_NO = :specimenNo
      AND OPERATING_FACILITY_ID = :facilityId
    """, nativeQuery = true)
    CategoryDetailsViewDTO findCategoryDetailsBySpecimenAndPatient(
            @Param("patientId") String patientId,
            @Param("specimenNo") Long specimenNo,
            @Param("facilityId") String facilityId
    );

    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN 'Y' ELSE 'N' END " +
            "FROM RlTechnicianReview r " +
            "WHERE r.id.specimenNo = :specimenNo AND r.id.operatingFacilityId = :facilityId")
    String findReviewExistsFlag(@Param("specimenNo") Long specimenNo,
                                @Param("facilityId") String facilityId);
}
