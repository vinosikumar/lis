package com.result.repository;

import com.result.dto.RuleDeriveResultCountDTO;
import com.result.dto.RuleDeriveResultDtlDTO;
import com.result.model.RuleDeriveResultDtl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RuleDeriveResultDtlRepository extends JpaRepository<RuleDeriveResultDtl, String> {

    @Query("SELECT new com.result.dto.RuleDeriveResultDtlDTO( " +
            "r.testCode, r.component, r.seqNo, r.operator1, r.value, r.numericPrefix) " +
            "FROM RuleDeriveResultDtl r " +
            "WHERE r.deriveCode = :deriveCode " +
            "AND r.sectionCode = :sectionCode " +
            "AND r.deriveTestCode = :deriveTestCode " +
            "AND r.deriveSeqNo = :deriveSeqNo " +
            "ORDER BY r.seqNo, r.deriveCode ASC")
    List<RuleDeriveResultDtlDTO> findByCriteria(
            @Param("deriveCode") String deriveCode,
            @Param("sectionCode") String sectionCode,
            @Param("deriveTestCode") String deriveTestCode,
            @Param("deriveSeqNo") Long deriveSeqNo);

    @Query("SELECT new com.result.dto.RuleDeriveResultCountDTO( " +
            "COUNT(r.testCode), r.deriveSeqNo) " +
            "FROM RuleDeriveResultDtl r " +
            "WHERE r.deriveCode = :deriveCode " +
            "AND r.sectionCode = :sectionCode " +
            "AND r.deriveTestCode = :deriveTestCode " +
            "GROUP BY r.deriveSeqNo " +
            "HAVING COUNT(r.testCode) = ( " +
            "   SELECT COUNT(t.id.testCode) FROM RlTestResult t " +
            "   WHERE t.id.specimenNo = :specimenNo " +
            "   AND t.id.testCode IN ( " +
            "       SELECT DISTINCT d.testCode FROM RuleDeriveResultDtl d " +
            "       WHERE d.deriveCode = :deriveCode " +
            "       AND d.sectionCode = :sectionCode " +
            "       AND d.deriveTestCode = :deriveTestCode " +
            "   ) " +
            "   AND t.id.operatingFacilityId = :facilityId " +
            ") " +
            "ORDER BY r.deriveSeqNo, COUNT(r.testCode) ASC")
    List<RuleDeriveResultCountDTO> findMatchingDeriveSeqNumbers(
            @Param("deriveCode") String deriveCode,
            @Param("sectionCode") String sectionCode,
            @Param("deriveTestCode") String deriveTestCode,
            @Param("specimenNo") String specimenNo,
            @Param("facilityId") String facilityId);

}
