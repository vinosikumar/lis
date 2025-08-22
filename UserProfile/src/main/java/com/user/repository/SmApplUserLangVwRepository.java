package com.user.repository;

import com.user.model.SmApplUserLangVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for managing SM_APPL_USER_LANG_VW data.
 */
@Repository
public interface SmApplUserLangVwRepository extends JpaRepository<SmApplUserLangVw, String> {
}
