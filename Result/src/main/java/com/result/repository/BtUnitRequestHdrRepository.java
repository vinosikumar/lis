package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.model.BtUnitRequestHdr;

import jakarta.transaction.Transactional;

import java.util.List;

@Repository
public interface BtUnitRequestHdrRepository extends JpaRepository<BtUnitRequestHdr, Long> {
	
	@Modifying
    @Transactional
    @Query(value = "INSERT INTO BT_UNIT_REQUEST_HDR " +
                   "(SPECIMEN_NO, PATIENT_ID, BLOOD_GROUP, RHESUS_CODE, ANTIBODY_CODE1, " +
                   "CANCELLED_YN, ADDED_BY_ID, MODIFIED_BY_ID, ADDED_DATE, MODIFIED_DATE, " +
                   "OPERATING_FACILITY_ID, ADDED_AT_WS_NO, ADDED_FACILITY_ID, " +
                   "MODIFIED_AT_WS_NO, MODIFIED_FACILITY_ID, SOURCE_CODE, CONSULTANT_CODE, " +
                   "EPISODE_TYPE, SOURCE_TYPE, BED_CLASS_CODE, BILL_YN, TFR_VISIT_NO) " +
                   "VALUES " +
                   "(:specimenNo, :patientId, :bloodGroup, :rhesusCode, :antibodyCode1, " +
                   "'N', :addedById, :modifiedById, SYSDATE, SYSDATE, :facilityId, :wsNo, " +
                   ":facilityId, :wsNo, :facilityId, :sourceCode, :consultantCode, " +
                   ":episodeType, :sourceType, :bedClassCode, :billYn, :tfrVisitNo)",
           nativeQuery = true)
	void insertBtUnitRequestHdr(@Param("specimenNo") String specimenNo, @Param("patientId") String patientId,
			@Param("bloodGroup") String bloodGroup, @Param("rhesusCode") String rhesusCode,
			@Param("antibodyCode1") String antibodyCode1, @Param("addedById") String addedById,
			@Param("modifiedById") String modifiedById, @Param("facilityId") String facilityId,
			@Param("wsNo") String wsNo, @Param("sourceCode") String sourceCode,
			@Param("consultantCode") String consultantCode, @Param("episodeType") String episodeType,
			@Param("sourceType") String sourceType, @Param("bedClassCode") String bedClassCode,
			@Param("billYn") String billYn, @Param("tfrVisitNo") String tfrVisitNo);
	
	
}
