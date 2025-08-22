package com.result.repository;

import com.result.dto.ReflexTestDTO;
import com.result.model.RlRuleReflexTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RlRuleReflexTestRepository extends JpaRepository<RlRuleReflexTest, Long> {

    @Query("SELECT new com.result.dto.ReflexTestDTO(rt.testCode, rt.billYn) " +
            "FROM RlRuleReflexTest rt WHERE rt.ruleCode = :ruleCode")
    List<ReflexTestDTO> findReflexTestsByRuleCode(@Param("ruleCode") String ruleCode);

}
