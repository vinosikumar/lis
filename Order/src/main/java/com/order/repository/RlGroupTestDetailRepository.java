package com.order.repository;

import com.order.model.RlGroupTestDetail;
import com.order.model.compositekeys.RlGroupTestDetailId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RlGroupTestDetailRepository extends JpaRepository<RlGroupTestDetail, RlGroupTestDetailId> {

	@Query("""
	        SELECT COUNT(b)
	          FROM RlGroupTestDetail b
	          JOIN RlTestCode a 
	            ON b.id.testCode = a.testCode
	         WHERE b.id.groupTestCode = :groupTestCode
	           AND COALESCE(a.intervalTestYn, 'N') = 'Y'
	        """)
	long countByGroupTestCode(@Param("groupTestCode") String groupTestCode);

	@Query(value = " SELECT * FROM RL_GROUP_TEST_DETAIL WHERE GROUP_TEST_CODE = :testCode" , nativeQuery = true)
	List<RlGroupTestDetail> getTestDetailsGroup(@Param("testCode")String testCode);

}
