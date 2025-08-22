package com.user.repository;

import com.user.model.SmRespHisVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for SM_RESP_HIS_VW entity.
 */
@Repository
public interface SmRespHisVwRepository extends JpaRepository<SmRespHisVw, String> {
}

