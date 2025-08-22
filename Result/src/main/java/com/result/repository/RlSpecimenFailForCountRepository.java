package com.result.repository;

import java.util.Date;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.model.RlSpecimenFailForCount;
import com.result.model.compositekeys.RlSpecimenFailForCountId;

@Repository
public interface RlSpecimenFailForCountRepository
		extends JpaRepository<RlSpecimenFailForCount, RlSpecimenFailForCountId> {
	@Query("SELECT r FROM RlSpecimenFailForCount r WHERE r.id.specimenNo = :specimenNo "
			+ "AND r.id.operatingFacilityId = :facilityId " + "  AND r.id.reportedDate > :threshold")
	RlSpecimenFailForCount findForUpdate(@Param("specimenNo") Long specimenNo, @Param("facilityId") String facilityId,
			@Param("threshold") Date threshold);
}
