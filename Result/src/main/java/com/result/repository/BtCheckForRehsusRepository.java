package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.result.model.BtRhesusCode;

public interface BtCheckForRehsusRepository extends JpaRepository<BtRhesusCode, String> {
	@Query(value = """
			SELECT COUNT(1) FROM BT_RHESUS_CODE_MAST b
			 WHERE b.RHESUS_CODE = :rhesuscode
			""", nativeQuery = true)
	long countByRhesusCode(String rhesuscode);
}
