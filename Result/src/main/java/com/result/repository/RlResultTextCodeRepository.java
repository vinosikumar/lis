package com.result.repository;

import com.result.dto.CRsTxtDTO;
import com.result.model.RlResultTextCode;
import com.result.model.compositekeys.RlResultTextCodeId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface RlResultTextCodeRepository extends JpaRepository<RlResultTextCode, RlResultTextCodeId> {

    @Query("SELECT new com.result.dto.CRsTxtDTO(a.id.resultTextCode, a.resultText, a.cancerRegisterYn, a.diagnosisYn) " +
            "FROM RlResultTextCode a, RlPromptResultText b " +
            "WHERE b.id.testCode = :testCode " +
            "AND a.id.sectionCode = :sectionCode " +
            "AND a.id.resultTextCode = b.id.resultTextCode " +
            "ORDER BY b.serialNo")
    List<CRsTxtDTO> fetchResultTextDetails(@Param("testCode") String testCode, @Param("sectionCode") String sectionCode);

    @Query(value = "SELECT r.result_text as resultText, NVL(r.cancer_register_yn, 'Y') as registerYn " +
            "FROM RL_RESULT_TEXT_CODE r " +
            "WHERE r.result_text_code = :reflexTextCode " +
            "AND r.section_code = (SELECT t.section_code FROM RL_TEST_CODE t WHERE t.test_code = :testCode)",
            nativeQuery = true)
    Map<String, Object> findResultTextAndCancerRegisterYn(@Param("reflexTextCode") String reflexTextCode,
                                               @Param("testCode") String testCode);


}
