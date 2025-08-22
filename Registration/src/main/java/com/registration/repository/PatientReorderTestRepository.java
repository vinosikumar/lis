package com.registration.repository;

import com.registration.model.PatientReorderTest;
import com.registration.model.compositekeys.PatientReorderTestId;
import com.registration.model.compositekeys.RlOnlineInstrumentId;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;

@Repository
public interface PatientReorderTestRepository extends JpaRepository<PatientReorderTest, PatientReorderTestId> {

    @Query("SELECT 'Y' FROM PatientReorderTest p WHERE p.id.patientId = :patientId AND p.id.testCode = :testCode")
    String checkIfExists(@Param("patientId") String patientId, @Param("testCode") String testCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p.testDate FROM PatientReorderTest p WHERE p.id.patientId = :patientId AND p.id.testCode = :testCode")
    Date findTestDateWithLock(@Param("patientId") String patientId, @Param("testCode") String testCode);

    @Modifying
    @Query("UPDATE PatientReorderTest p SET p.testDate = :sysDate, p.modifiedById = :modifiedById, p.modifiedDate = :sysDate WHERE p.id.patientId = :patientId AND p.id.testCode = :testCode")
    void updateTestDate(@Param("patientId") String patientId, @Param("testCode") String testCode, @Param("modifiedById") String modifiedById, @Param("sysDate") Date sysDate);



}
