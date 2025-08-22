package com.user.repository;

import com.user.model.SmMenuDtl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for SMMenuDtl entity.
 */
@Repository
public interface SmMenuDtlRepository extends JpaRepository<SmMenuDtl, String> {
}
