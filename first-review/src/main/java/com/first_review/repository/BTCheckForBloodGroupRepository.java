package com.first_review.repository;


import com.emlis.common.model.BtBloodGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;



public interface BTCheckForBloodGroupRepository extends JpaRepository<BtBloodGroup, String> {

    @Query(value = """
			SELECT COUNT(1) FROM BT_BLOOD_GROUP_MAST b WHERE b.BLOOD_GROUP = :bloodGroup
			""", nativeQuery = true)
    long countByBloodGroup(String bloodGroup);
}
