package com.registration.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.registration.model.RlPatientClinicalText;

import java.util.List;

/**
 * Repository for RL_PATIENT_CLINICAL_TEXT table.
 */
@Repository
public interface RlPatientClinicalTextRepository extends JpaRepository<RlPatientClinicalText, Long> {
    
    /**
     * Count clinical text records for a specific specimen and facility.
     * Used for the CHECK_CLINICAL_COMM_EXIST procedure implementation.
     *
     * @param specimenNo The specimen number
     * @param facilityId The facility ID
     * @return Count of clinical text records
     */
    @Query("SELECT COUNT(t) FROM RlPatientClinicalText t WHERE t.specimenNo = :specimenNo AND t.operatingFacilityId = :facilityId")
    long countBySpecimenAndFacility(@Param("specimenNo") Long specimenNo, @Param("facilityId") String facilityId);

    /**
     * Checks if clinical comments exist for a given specimen and facility.
     * 
     * @param specimenNo The specimen number
     * @param facilityId The facility ID
     * @return true if records exist, false otherwise
     */
    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM RlPatientClinicalText p " +
           "WHERE p.specimenNo = :specimenNo AND p.operatingFacilityId = :facilityId")
    boolean existsBySpecimenNoAndFacilityId(@Param("specimenNo") Long specimenNo, 
                                          @Param("facilityId") String facilityId);

    @Query(value = " SELECT COALESCE(MAX(c.SERIAL_NO), 0) " +
            "   FROM RL_PATIENT_CLINICAL_TEXT c " +
            "   WHERE c.SPECIMEN_NO = :specimenNo " +
            "   AND c.OPERATING_FACILITY_ID = :facilityId  AND "+
            "   PATIENT_ID = :patientId ", nativeQuery = true)
    int getMaxLineNo(@Param("specimenNo") Long specimenNo,
                     @Param("facilityId") String facilityId,
                     @Param("patientId") String patientId);


    @Query(value = "SELECT r.clinicalTextCode FROM RlPatientClinicalText r where r.specimenNo = :specimenNo AND r.patientId = :patientId")
    List<String> getAllClinicalTextCodeBySpecimenNoAndPatientId(@Param("specimenNo") Long specimenNo,
                                                                @Param("patientId") String patientId);

    @Modifying
    @Query(value = "UPDATE RL_PATIENT_CLINICAL_TEXT " +
            "SET CLINICAL_TEXT = :clinicalText, " +
            "MODIFIED_BY_ID = :userId, " +
            "MODIFIED_DATE = SYSDATE, " +
            "MODIFIED_AT_WS_NO = :wsNo " +
            "WHERE SPECIMEN_NO = :specimenNo AND PATIENT_ID = :patientId AND CLINICAL_TEXT_CODE = :clinicalTextCode ", nativeQuery = true)
    int updateExistingRecords(@Param("clinicalText") String clinicalText,
                              @Param("userId") String userId,
                              @Param("wsNo") String wsNo,
                              @Param("specimenNo") Long specimenNo,
                              @Param("patientId") String patientId,
                              @Param("clinicalTextCode") String clinicalTextCode);


    @Query(value = "SELECT COUNT(*) FROM RL_PATIENT_CLINICAL_TEXT WHERE SPECIMEN_NO = :specimenNo AND PATIENT_ID = :patientId AND CLINICAL_TEXT_CODE  = :clinicalTextCode ", nativeQuery = true)
    int getCountForSpecificTextCode(@Param("specimenNo") Long specimenNo,
                                    @Param("patientId") String patientId,
                                    @Param("clinicalTextCode") String clinicalTextCode);

    @Query("SELECT r.clinicalText FROM RlPatientClinicalText r " +
            "WHERE r.specimenNo = :specimenNo " +
            "AND r.patientId = :patientId " +
            "AND r.clinicalTextCode = :clinicalTextCode")
    String getClinicalTextForUpdateForClinical(@Param("specimenNo") Long specimenNo,
                                    @Param("patientId") String patientId,
                                    @Param("clinicalTextCode") String clinicalTextCode);



}