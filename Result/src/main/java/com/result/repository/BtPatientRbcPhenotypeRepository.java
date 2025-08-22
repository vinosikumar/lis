package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.model.BtPatientRbcPhenotype;
import com.result.model.BtPatientRbcPhenotype.BtPatientRbcPhenotypeId;

/**
 * Repository for BT_PATIENT_RBC_PHENOTYPE table.
 */
@Repository
public interface BtPatientRbcPhenotypeRepository extends JpaRepository<BtPatientRbcPhenotype, BtPatientRbcPhenotypeId> {

    /**
     * Delete all records for a specific patient and specimen.
     * 
     * @param patientId The patient ID
     * @param specimenNo The specimen number
     */
    @Modifying
    @Query("DELETE FROM BtPatientRbcPhenotype p WHERE p.patientId = :patientId AND p.specimenNo = :specimenNo")
    void deleteByPatientIdAndSpecimenNo(@Param("patientId") String patientId, @Param("specimenNo") Long specimenNo);
    
    /**
     * Delete records for a specific patient, specimen, and phenotype code.
     * 
     * @param patientId The patient ID
     * @param specimenNo The specimen number
     * @param rbcPhenotypeCode The RBC phenotype code
     */
    @Modifying
    @Query("DELETE FROM BtPatientRbcPhenotype p WHERE p.patientId = :patientId AND p.specimenNo = :specimenNo AND p.rbcPhenotypeCode = :rbcPhenotypeCode")
    void deleteByPatientIdAndSpecimenNoAndRbcPhenotypeCode(
        @Param("patientId") String patientId, 
        @Param("specimenNo") Long specimenNo,
        @Param("rbcPhenotypeCode") String rbcPhenotypeCode
    );
} 