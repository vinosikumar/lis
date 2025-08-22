package com.result.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.result.model.RlSpecimenLockDetails;
import com.result.model.compositekeys.RlSpecimenLockDetailsId;


public interface RlSpecimenLockDetailsRepository extends JpaRepository<RlSpecimenLockDetails, RlSpecimenLockDetailsId> {
	@Modifying
	@Transactional
	@Query("DELETE FROM RlSpecimenLockDetails WHERE rlSpecimenLockDetailsId.operatingFacilityId = :facilityId AND patientId = :patientId AND rlSpecimenLockDetailsId.specimenNo = :specimenNo")
	void deleteLockDetails(@Param("facilityId") String facilityId, @Param("patientId") String patientId,
			@Param("specimenNo") String specimenNo);
	
	/**
	 * Finds lock details for a specific specimen in a facility.
	 * Maps to the SELECT query in the SPECIMEN_LOCK_CHECK_NEW procedure.
	 *
	 * @param facilityId the facility ID
	 * @param specimenNo the specimen number
	 * @return an Optional containing the lock details if found
	 */
	@Query("SELECT r FROM RlSpecimenLockDetails r WHERE r.rlSpecimenLockDetailsId.operatingFacilityId = :facilityId AND r.rlSpecimenLockDetailsId.specimenNo = :specimenNo")
	List<RlSpecimenLockDetails> findByFacilityAndSpecimen(
			@Param("facilityId") String facilityId,
			@Param("specimenNo") String specimenNo);
	
	@Modifying
	@Transactional
	@Query("DELETE FROM RlSpecimenLockDetails r " + "WHERE r.rlSpecimenLockDetailsId.specimenNo = :specimenNo "
			+ "AND r.sectionCode = :sectionCode")
	void deleteBySpecimenNoAndSectionCode(@Param("specimenNo") String specimenNo,
			@Param("sectionCode") String sectionCode);
}
