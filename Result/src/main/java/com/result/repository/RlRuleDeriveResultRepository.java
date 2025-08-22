package com.result.repository;

import com.result.dto.DerivedResultDTO;
import com.result.model.RlRuleDeriveResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RlRuleDeriveResultRepository extends JpaRepository<RlRuleDeriveResult, String> {

    @Query("SELECT NEW com.result.dto.DerivedResultDTO(r.deriveCode, r.deriveTestCode) " +
            "FROM RlRuleDeriveResult r " +
            "WHERE r.sectionCode = :sectionCode " +
            "AND r.deriveTestCode = :testCode " +
            "AND COALESCE(r.status, '!') <> 'S' " +
            "ORDER BY r.deriveCode")
    List<DerivedResultDTO> findDerivedResults(@Param("sectionCode") String sectionCode,
                                              @Param("testCode") String testCode);


}
