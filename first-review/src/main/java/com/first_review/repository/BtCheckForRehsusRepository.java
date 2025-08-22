package com.first_review.repository;

import com.emlis.common.model.BtRhesusCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;



public interface BtCheckForRehsusRepository extends JpaRepository<BtRhesusCode, String> {
    @Query(value = """
			SELECT COUNT(1) FROM BT_RHESUS_CODE_MAST b
			 WHERE b.RHESUS_CODE = :rhesuscode
			""", nativeQuery = true)
    long countByRhesusCode(String rhesuscode);
}
