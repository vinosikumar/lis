package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.result.model.RlOrderReflexTest;
import java.util.List;

@Repository
public interface RlOrderReflexTestRepository extends JpaRepository<RlOrderReflexTest, String> {

	@Query("SELECT r.reflexTestCode FROM RlOrderReflexTest r WHERE r.testCode = :testCode")
	List<String> findReflexTestCodeByTestCode(@Param("testCode") String testCode);

	@Query(value = """
			SELECT reflex_test_code, NVL(bill_yn, 'N') as bill_yn
			FROM RL_ORDER_REFLEX_TEST
			WHERE test_code = :groupTestCode
			""", nativeQuery = true)
	List<Object[]> findReflexTestsByGroupTestCode(@Param("groupTestCode") String groupTestCode);

}
