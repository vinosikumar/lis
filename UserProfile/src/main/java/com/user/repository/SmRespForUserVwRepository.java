package com.user.repository;

import com.user.model.SmRespForUserVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for accessing SM_RESP_FOR_USER_VW data.
 * <p>
 * This interface provides methods to interact with the SM_RESP_FOR_USER_VW table in the database.
 * </p>
 */
@Repository
public interface SmRespForUserVwRepository extends JpaRepository<SmRespForUserVw, String> {
}

