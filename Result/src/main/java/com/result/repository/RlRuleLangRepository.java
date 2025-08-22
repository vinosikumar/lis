package com.result.repository;

import com.result.dto.GetRuleSetupDTO;
import com.result.model.RlRuleLang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RlRuleLangRepository extends JpaRepository<RlRuleLang, String> {

    @Query("SELECT new com.result.dto.GetRuleSetupDTO( " +
            "COALESCE(r.tecRevYn, 'N'), " +
            "r.pathRevType, " +
            "COALESCE(r.orderTestsYn, 'N'), " +
            "'Y', " +
            "r.userMarkerCode, " +
            "r.longDesc " +
            ") " +
            "FROM RlRuleLang r " +
            "WHERE r.ruleCode = :ruleCode " +
            "AND r.languageId = :languageId")
    GetRuleSetupDTO findRuleLangByRuleCodeAndLanguageId(
            @Param("ruleCode") String ruleCode,
            @Param("languageId") String languageId);

    @Query(value = "SELECT LONG_DESC, STATUS FROM RL_RULE_LANG_VW WHERE RULE_CODE = :ruleCode AND LANGUAGE_ID = :languageId", nativeQuery = true)
    Object[] getLongDescAndStatusByRuleCodeAndLanguageId(
            @Param("ruleCode") String ruleCode,
            @Param("languageId") String languageId);

}
