package com.user.repository;

import com.user.model.SmRespLangVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for accessing SM_RESP_LANG_VW data.
 */
@Repository
public interface SmRespLangVwRepository extends JpaRepository<SmRespLangVw, String> {
}
