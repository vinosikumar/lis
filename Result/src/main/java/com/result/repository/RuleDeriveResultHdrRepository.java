package com.result.repository;

import com.result.dto.RuleDeriveResultHdrDTO;
import com.result.model.RuleDeriveResultHdr;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RuleDeriveResultHdrRepository extends JpaRepository<RuleDeriveResultHdr, String> {

    @Query("SELECT new com.result.dto.RuleDeriveResultHdrDTO( " +
            "r.deriveCode, r.deriveTestCode, r.deriveTestValue, r.component, " +
            "r.numericPrefix, r.deriveSeqNo) " +
            "FROM RuleDeriveResultHdr r " +
            "WHERE r.deriveCode = :deriveCode " +
            "AND r.sectionCode = :sectionCode " +
            "AND r.deriveSeqNo = :deriveSeqNo " +
            "AND r.deriveTestCode = :deriveTestCode " +
            "ORDER BY r.deriveCode")
    List<RuleDeriveResultHdrDTO> findByCriteria(
            @Param("deriveCode") String deriveCode,
            @Param("sectionCode") String sectionCode,
            @Param("deriveSeqNo") Long deriveSeqNo,
            @Param("deriveTestCode") String deriveTestCode);

}
