package com.result.repository;

import com.result.model.RlRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RlRuleRepository extends JpaRepository<RlRule, Long> {

    @Query("SELECT r.ruleCode FROM RlRule r WHERE r.ruleCode IN " +
            "(SELECT tr.ruleCode FROM RlTestRule tr WHERE tr.testCode = :testCode AND tr.ruleCode = :ruleCode) " +
            "AND r.orderTestsYn = 'Y'")
    List<String> findRuleCodes(@Param("testCode") String testCode, @Param("ruleCode") String ruleCode);


}
