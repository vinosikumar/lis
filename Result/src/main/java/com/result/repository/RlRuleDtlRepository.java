package com.result.repository;

import com.result.dto.RlRuleDtlDTO;
import com.result.model.RlRuleDtl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RlRuleDtlRepository extends JpaRepository<RlRuleDtl, Long> {

    @Query("SELECT new com.result.dto.RlRuleDtlDTO(r.testCode, r.component, r.operator1, r.value, r.operator2) " +
            "FROM RlRuleDtl r WHERE r.ruleCode = :ruleCode ORDER BY r.seqNo")
    List<RlRuleDtlDTO> findByRuleCodeOrdered(@Param("ruleCode") String ruleCode);

}
