package com.result.repository;

import com.result.model.RlTestFunction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RlTestFunctionRepository extends JpaRepository<RlTestFunction, String> {

    @Query(value = "SELECT FORMULA_FUNCTION FROM RL_TEST_FUNCTION WHERE TEST_CODE = :testCode", nativeQuery = true)
    List<String> findFormulaFunctionByTestCode(@Param("testCode") String testCode);
}
