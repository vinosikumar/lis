package com.patient.repository;


import com.patient.model.SpecimenTypeCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpecimenTypeCodeRepository extends JpaRepository<SpecimenTypeCode, String> {

    @Query(value = """
            SELECT specimen_type_code AS specimenTypeCode, specimen_desc AS specimenDesc
            FROM rl_specimen_type_code_lang_vw
            WHERE language_id = :languageId
              AND status IS NULL
              AND (:sourceExt = 'N' OR (:sourceExt = 'Y' AND :testCode IS NULL))
            UNION
            SELECT specimen_type_code AS specimenTypeCode, specimen_desc AS specimenDesc
            FROM rl_specimen_type_code_lang_vw
            WHERE language_id = :languageId
              AND status IS NULL
              AND :testCode IS NOT NULL
              AND :sourceExt = 'Y'
              AND specimen_type_code IN (
                  SELECT specimen_type_code FROM rl_specimen_type_for_test WHERE test_code = :testCode
                  UNION
                  SELECT specimen_type_code FROM rl_test_code WHERE test_code = :testCode
              )
            ORDER BY 2
        """, nativeQuery = true)
    List<Object[]> getSpecimenTypeCodeAndDesc(
        @Param("languageId") String languageId,
        @Param("sourceExt") String sourceExt,
        @Param("testCode") String testCode
    );
}
