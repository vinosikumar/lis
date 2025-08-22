package com.user.repository;

import com.user.model.SmMenuHdrLangVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for SMMenuHdrLangVw entity.
 */
@Repository
public interface SmMenuHdrLangVwRepository extends JpaRepository<SmMenuHdrLangVw, String> {
}

