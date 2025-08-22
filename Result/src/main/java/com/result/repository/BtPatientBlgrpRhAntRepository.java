package com.result.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.model.BtPatientBlgrpRhAnt;

@Repository
public interface BtPatientBlgrpRhAntRepository extends JpaRepository<BtPatientBlgrpRhAnt, String> {
	Optional<BtPatientBlgrpRhAnt> findByPatientId(String patientId);
	/**
	 * Finds and locks a patient record for update of RH_PHENO_TYPE_CODE
	 * 
	 * @param patientId the patient ID to find and lock
	 * @return true if the record exists, false otherwise
	 */
@Query(value = "SELECT CASE WHEN EXISTS (SELECT 1 FROM BT_PATIENT_BLGRP_RH_ANT WHERE PATIENT_ID = :patientId) THEN TRUE ELSE FALSE END FOR UPDATE OF RH_PHENO_TYPE_CODE", nativeQuery = true)
boolean findAndLockForRhPhenoTypeCodeUpdate(@Param("patientId") String patientId);
}
