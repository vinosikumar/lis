package com.patient.repository;

import com.patient.model.BtPatientBlgrpRhAnt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PatientBlgrpRhAntRepository extends JpaRepository<BtPatientBlgrpRhAnt, String> {

    @Query(value = "SELECT * FROM BT_PATIENT_BLGRP_RH_ANT WHERE PATIENT_ID = :patientId", nativeQuery = true)
    Optional<BtPatientBlgrpRhAnt> findBloodGroupByPersonId(@Param("patientId") String patientId);
}