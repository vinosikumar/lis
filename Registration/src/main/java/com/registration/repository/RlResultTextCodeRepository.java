package com.registration.repository;

import com.registration.dto.CRsTxtDTO;
import com.registration.model.RlResultTextCode;
import com.registration.model.compositekeys.RlResultTextCodeId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RlResultTextCodeRepository extends JpaRepository<RlResultTextCode, RlResultTextCodeId> {

    @Query("SELECT new com.registration.dto.CRsTxtDTO(a.id.resultTextCode, a.resultText, a.cancerRegisterYn, a.diagnosisYn) " +
            "FROM RlResultTextCode a, RlPromptResultText b " +
            "WHERE b.id.testCode = :testCode " +
            "AND a.id.sectionCode = :sectionCode " +
            "AND a.id.resultTextCode = b.id.resultTextCode " +
            "ORDER BY b.serialNo")
    List<CRsTxtDTO> fetchResultTextDetails(@Param("testCode") String testCode, @Param("sectionCode") String sectionCode);

}
