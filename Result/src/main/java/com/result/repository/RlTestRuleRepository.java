package com.result.repository;

import com.result.model.RlTestRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RlTestRuleRepository extends JpaRepository<RlTestRule, Long> {

    @Query("SELECT r.ruleCode FROM RlTestRule r WHERE r.testCode = :testCode")
    List<String> findRuleCodesByTestCode(@Param("testCode") String testCode);


}
