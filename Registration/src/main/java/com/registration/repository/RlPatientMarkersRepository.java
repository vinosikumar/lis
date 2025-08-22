package com.registration.repository;

import com.registration.model.RlPatientMarkers;
import com.registration.model.compositekeys.RlPatientMarkersId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;



@Repository
public interface RlPatientMarkersRepository extends JpaRepository<RlPatientMarkers, RlPatientMarkersId> {

    @Query("SELECT COUNT(p) " +
            "FROM RlPatientMarkers p " +
            "WHERE p.id.patientId = :patientId " +
            "AND p.id.testCode = :testCode " +
            "AND COALESCE(p.id.resultTypeInd, 'NM') = 'NM'")
    int countPatientMarkersForNm(@Param("patientId") String patientId, @Param("testCode") String testCode);

    @Query("SELECT COUNT(p) " +
            "FROM RlPatientMarkers p " +
            "WHERE p.id.patientId = :patientId " +
            "AND p.id.testCode = :testCode " +
            "AND COALESCE(p.id.resultTypeInd, 'NM') = 'RC'")
    int countPatientMarkersForRc(@Param("patientId") String patientId, @Param("testCode") String testCode);



}