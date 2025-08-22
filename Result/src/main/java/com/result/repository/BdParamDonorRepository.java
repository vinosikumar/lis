package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.result.model.BdParamDonor;

public interface BdParamDonorRepository extends JpaRepository<BdParamDonor, Long>{
	
	@Query("SELECT COALESCE(screenDonorId, '~')FROM BdParamDonor")
	String findScreenDonorIds();

	@Query(value = "SELECT NVL(screen_donor_id, '~') FROM BD_PARAM ", nativeQuery = true)
	String getScreenDonorId();
}
