package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.result.model.BtBloodGroup;

public interface BTCheckForBloodGroupRepository extends JpaRepository<BtBloodGroup, String> {

	@Query(value = """
			SELECT COUNT(1) FROM BT_BLOOD_GROUP_MAST b WHERE b.BLOOD_GROUP = :bloodGroup
			""", nativeQuery = true)
	long countByBloodGroup(String bloodGroup);
}
