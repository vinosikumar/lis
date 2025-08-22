package com.result.repository;

import com.result.model.TestFunction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestFunctionRepository extends JpaRepository<TestFunction, String> {

    @Query("SELECT t.formulaFunction FROM TestFunction t WHERE t.testCode = :testCode")
    List<String> findFormulaFunctionByTestCode(@Param("testCode") String testCode);

}
