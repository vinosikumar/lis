package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.result.model.RbcPhenotype;

public interface RbcPhenotypeRepository extends JpaRepository<RbcPhenotype, String> {
	@Query("SELECT COUNT(b) FROM RbcPhenotype b WHERE b.rbcPhenotypeCode = :rbcPhenotypeCode")
	long countByRbcPhenotypeCode(@Param("rbcPhenotypeCode") String rbcPhenotypeCode);
}
