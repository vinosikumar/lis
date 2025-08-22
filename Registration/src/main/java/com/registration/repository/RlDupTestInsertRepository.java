package com.registration.repository;

import com.registration.model.RlDupTestInsert;
import com.registration.model.compositekeys.RlDupTestInsertId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface RlDupTestInsertRepository extends JpaRepository<RlDupTestInsert, RlDupTestInsertId> {

    @Transactional
    @Modifying
    @Query("UPDATE RlDupTestInsert r " +
            "SET r.id.specimenNo = :specimenNo, " +
            "    r.sectionCode = :sectionCode, " +
            "    r.groupSeqNo = :seqNo, " +
            "    r.testSeqNo = :testSeqNo " +
            "WHERE r.sessionId = :sessionId " +
            "AND r.id.groupTestCode = :groupTestCode " +
            "AND r.id.testCode = :testCode " +
            "AND r.id.patientId = :patientId " +
            "AND r.id.operatingFacilityId = :operatingFacilityId")
    int updateTestRecord(
            @Param("specimenNo") String specimenNo,
            @Param("sectionCode") String sectionCode,
            @Param("seqNo") Integer groupSeqNo,
            @Param("testSeqNo") Integer testSeqNo,
            @Param("sessionId") String sessionId,
            @Param("groupTestCode") String groupTestCode,
            @Param("testCode") String testCode,
            @Param("patientId") String patientId,
            @Param("operatingFacilityId") String operatingFacilityId
    );

    @Query("SELECT COUNT(r) FROM RlDupTestInsert r " +
            "WHERE r.sessionId = :sessionId " +
            "AND r.id.groupTestCode = :groupTestCode " +
            "AND r.id.testCode = :testCode " +
            "AND r.id.patientId = :patientId " +
            "AND r.id.operatingFacilityId = :operatingFacilityId")
    long countBySessionIdAndGroupTestCodeAndTestCodeAndPatientIdAndOperatingFacilityId(
            @Param("sessionId") String sessionId,
            @Param("groupTestCode") String groupTestCode,
            @Param("testCode") String testCode,
            @Param("patientId") String patientId,
            @Param("operatingFacilityId") String operatingFacilityId);

    @Modifying
    @Query("UPDATE RlDupTestInsert r SET r.id.specimenNo = :specimenNo, r.sectionCode = :sectionCode, " +
            "r.groupSeqNo = :groupSeqNo, r.testSeqNo = :testSeqNo " +
            "WHERE r.sessionId = :sessionId AND r.id.groupTestCode = :groupTestCode " +
            "AND r.id.testCode = :testCode AND r.id.patientId = :patientId " +
            "AND r.id.operatingFacilityId = :operatingFacilityId")
    void updateSpecimenInfoForDuplicate(
            @Param("specimenNo") String specimenNo,
            @Param("sectionCode") String sectionCode,
            @Param("groupSeqNo") Integer groupSeqNo,
            @Param("testSeqNo") Integer testSeqNo,
            @Param("sessionId") String sessionId,
            @Param("groupTestCode") String groupTestCode,
            @Param("testCode") String testCode,
            @Param("patientId") String patientId,
            @Param("operatingFacilityId") String operatingFacilityId);

    @Query(value = "SELECT USERENV('SESSIONID') " +
            "       as l_sessionid FROM DUAL ", nativeQuery = true)
    String getSessionId();

}
