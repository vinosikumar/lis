package com.result.repository;

import com.result.model.RlRuleSensitivityDtl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SensitivityDTlRepository extends JpaRepository<RlRuleSensitivityDtl, Long> {
    @Query(value = "SELECT antibiotic_code, operator_1, sensitivity_indr, operator_2 FROM RL_RULE_SENSITIVITY_DTL WHERE rule_code = ?1 AND test_code = ?2 AND organism_code = ?3 AND antibiotic_group_code = ?4 ORDER BY seq_no", nativeQuery = true)
    List<Object[]> findRuleSensitivities(String ruleCode, String testCode, String organismCode, String antibioticGroupCode);
}
