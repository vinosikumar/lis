package com.testbase.repository;

import com.testbase.model.RlGroupTestDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for accessing RL_GROUP_TEST_DETAIL data.
 */
@Repository
public interface RlGroupTestDetailRepository extends JpaRepository<RlGroupTestDetail, String> {

    long countByGroupTestCode(String testCode);

}

