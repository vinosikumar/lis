package com.result.service.impl;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.emlis.common.constant.LocationAccessTypes;
import com.result.constant.Variables;
import com.result.dto.SpecimenLockStatusDTO;
import com.result.dto.WorkGroupDescriptionDTO;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.model.BtPatientBlgrpRhAnt;
import com.result.model.RlSpecimenLockDetails;
import com.result.model.RlTestResult;
import com.result.repository.BdLabScreenGroupDtlRepository;
import com.result.repository.BtPatientBlgrpRhAntRepository;
import com.result.repository.RbcPhenotypeRepository;
import com.result.repository.ResultEntryRepository;
import com.result.repository.RlOutstWorkGroupLangVwRepository;
import com.result.repository.RlParamRepository;
import com.result.repository.RlPatientMarkersRepository;
import com.result.repository.RlRequestHeaderRepository;
import com.result.repository.RlSpecimenLockDetailsRepository;
import com.result.repository.RlTestCodeRepository;
import com.result.repository.RlTestResultRepository;
import com.result.repository.RlUserDeptViewResultsRepository;
import com.result.repository.SmMessageViewRepository;
import com.result.repository.RlPatientClinicalTextRepository;
import com.result.repository.RlUserDeptSitesRepository;
import com.result.repository.BtPatientRbcPhenotypeRepository;
import com.result.service.ResultEntrySpecimenScan;
import com.result.dto.SiteCodeDescriptionDTO;
import com.result.dto.TestReviewFlagsDTO;
import com.result.model.BtPatientRbcPhenotype;

import lombok.RequiredArgsConstructor;

// Note: Lombok annotations work correctly in STS but may show errors in Cursor IDE.
// The code compiles and runs correctly despite Cursor's warnings.
@Service
@RequiredArgsConstructor
public class ResultEntrySpecimenScanImpl implements ResultEntrySpecimenScan {

	private static final Logger log = LoggerFactory.getLogger(ResultEntrySpecimenScanImpl.class);

	private final RlTestResultRepository rlTestResultRepository;
	private final RlParamRepository rlParamRepository;
	private final RbcPhenotypeRepository rbcPhenotypeRepository;
	private final RlRequestHeaderRepository rlRequestHeaderRepository;
	private final RlTestCodeRepository rlTestCodeRepository;
	private final RlUserDeptViewResultsRepository rlUserDeptViewResultsRepository;
	private final SmMessageViewRepository smMessageViewRepository;
	private final RlSpecimenLockDetailsRepository rlSpecimenLockDetailsRepository;
	private final BdLabScreenGroupDtlRepository bdLabScreenGroupDtlRepository;
	private final RlOutstWorkGroupLangVwRepository rlOutstWorkGroupLangVwRepository;
	private final BtPatientBlgrpRhAntRepository patientBlgrpRhAntRepository;
	private final RlPatientMarkersRepository rlPatientMarkersRepository;
	private final RlPatientClinicalTextRepository rlPatientClinicalTextRepository;
	private final RlUserDeptSitesRepository rlUserDeptSitesRepository;
	private final BtPatientRbcPhenotypeRepository btPatientRbcPhenotypeRepository;
	private final ResultReleaseServiceImpl resultReleaseServiceImpl;
	private final ResultEntryRepository resultEntryRepository;

	/**
	 * Checks the RBC phenotype status for a specimen
	 * 
	 * Conversion of PL/SQL procedure CHECK_RBC_PHENOTYPE_STATUS
	 *
	 * @param specimenNo Specimen number
	 * @param facilityId Facility ID
	 * @return Status 'Y' if phenotype status is 'R' or 'P', otherwise 'N'
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException          if an I/O error occurs
	 */
	@Override
	public String checkRbcPhenotypeStatus(Long specimenNo, String facilityId) throws InterruptedException, IOException {
			// Get the RBC phenotype test code
			String rbcPhenoTypeTest = rlParamRepository.findRbcPhenoTypeTest();

			// Check if rbcPhenoTypeTest is null
			if (rbcPhenoTypeTest == null) {
				log.warn("RBC phenotype test code not found in parameters");
				return Variables.N;
			}

			Optional<String> statusOptional = rlTestResultRepository.findStatusBySpecimenAndTestCode(specimenNo,
					facilityId, rbcPhenoTypeTest);

			String status = statusOptional.orElse(Variables.O);

			if (Arrays.asList(Variables.R, Variables.P).contains(status)) {
				return Variables.Y;
			}

			return Variables.N;
		}

	/**
	 * Conversion of PL/SQL procedure CHECK_FOR_RBC_PHENO_TYPE_TEST
	 *
	 * @param resultCommentCode1 incoming VARCHAR2
	 * @return 'Y' if a row exists in BT_RBC_PHENOTYPE_CODE for that code, otherwise
	 *         'N'
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException          if an I/O error occurs
	 */
	@Override
	public String checkForRbcPhenoTypeTest(String resultCommentCode1) throws InterruptedException, IOException {
			long count = rbcPhenotypeRepository.countByRbcPhenotypeCode(resultCommentCode1);

			return (count == 0) ? Variables.N : Variables.Y;

	}

	/**
	 * Conversion of PL/SQL MULTIFACILITY_COUNT
	 *
	 * @param userId the application user ID (maps to PARAMETER.P_USER_ID)
	 * @return the number of non-cancelled, non-R/P-status requests for that
	 *         pathologist across all facilities
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException          if an I/O error occurs
	 */
	@Override
	public Long getMultiFacilityCount(Long userId) throws InterruptedException, IOException {
		try {
			return rlRequestHeaderRepository.countMultiFacilityRequests(userId);
		} catch (Exception e) {
			log.error("Error getting multi-facility count for user {}: {}", userId, e.getMessage(), e);
			throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR.name(), "Error getting multi-facility count");
		}
	}

	/**
	 * Checks if the user has access to confidential test results.
	 * 
	 * Conversion of PL/SQL procedure CHECK_CONFIDENTIAL_ACCESS
	 *
	 * @param specimenNo Specimen number
	 * @param facilityId Facility ID
	 * @param userId     User ID
	 * @throws BusinessException    if the user doesn't have access to confidential
	 *                              results
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException          if an I/O error occurs
	 */
	@Override
	public void checkConfidentialAccess(Long specimenNo, String facilityId, String userId, String languageId)
			throws InterruptedException, IOException {
		String confidentialYn = Variables.N;
		String selectedSection = null;

		try {
			// 1) scan for any confidential test
			List<RlTestResult> results = rlTestResultRepository.findActiveResults(specimenNo, facilityId);

			for (RlTestResult r : results) {
				String yn = rlTestCodeRepository.findConfidentialYn(r.getId().getTestCode(), r.getSectionCode());

				if (Variables.Y.equals(yn)) {
					confidentialYn = Variables.Y;
					selectedSection = r.getSectionCode();
					break;
				}
			}

			// 2) if nothing confidential, just return (access granted)
			if (!Variables.Y.equals(confidentialYn)) {
				return;
			}

			// 3) otherwise check user's view permission
			String viewConfYn;
			try {
				viewConfYn = rlUserDeptViewResultsRepository.findViewConfidentialYn(selectedSection, facilityId,
						userId);
			} catch (EmptyResultDataAccessException ex) {
				viewConfYn = Variables.N;
			}

			if (!Variables.Y.equals(viewConfYn)) {
				// Get localized error message for RL7797 (consistent with other
				// implementations)
				String errorMessage = smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7797, languageId);
				throw new BusinessException(ErrorCodes.ERROR_RL7797,
						ErrorCodes.ERROR_RL7797 + "- " + (errorMessage != null ? errorMessage
								: "User does not have access to confidential test results"));
			}

		} catch (BusinessException be) {
			throw be; // re‐throw intended access exception
		} catch (Exception e) {
			log.error("Error in checkConfidentialAccess(specimen={}, facility={}, user={}): {}", specimenNo, facilityId,
					userId, e.getMessage(), e);
			throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR.name(), "Error checking confidential access");
		}
	}

	/**
	 * Checks if a specimen is locked and by whom. Implementation of PL/SQL
	 * procedure SPECIMEN_LOCK_CHECK_NEW.
	 *
	 * @param facilityId The facility ID
	 * @param specimenNo The specimen number
	 * @return DTO containing lock status and details
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException          if an I/O error occurs
	 */
	@Override
	public SpecimenLockStatusDTO checkSpecimenLock(String facilityId, String specimenNo)
			throws InterruptedException, IOException {
		SpecimenLockStatusDTO result = new SpecimenLockStatusDTO();

		List<RlSpecimenLockDetails> lockDetails = rlSpecimenLockDetailsRepository
				.findByFacilityAndSpecimen(facilityId, specimenNo);
		if (lockDetails.isEmpty()) {
			result.setStatus(Variables.N);
		} else if (lockDetails.size() > 1) {
			result.setStatus(Variables.L);
		} else {
			result.setStatus(Variables.L);
			RlSpecimenLockDetails lockDetail = lockDetails.get(0);
			result.setUserId(lockDetail.getLockedById());
			result.setWsNo(lockDetail.getLockedByWsNo());
			result.setPatientId(lockDetail.getPatientId());
		}

		return result;
	}

	/**
	 * Gets the BD sample type for a specific unit/product/facility/section
	 * combination. Implementation of PL/SQL procedure GET_BD_SAMPLE_TYPE.
	 *
	 * @param unitNo      The unit number
	 * @param productCode The product code
	 * @param facilityId  The facility ID
	 * @param sectionCode The section code
	 * @return The sample type or null if not found
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException          if an I/O error occurs
	 */
	@Override
	public String getBdSampleType(String unitNo, String productCode, String facilityId, String sectionCode)
			throws InterruptedException, IOException {
		try {
			// Query the BD_LAB_SCREEN_GROUP_DTL table
			List<String> sampleTypes = bdLabScreenGroupDtlRepository.findSampleType(unitNo, productCode, facilityId,
					sectionCode);

			// Return the first record (as in PL/SQL with EXIT after first record)
			if (!sampleTypes.isEmpty()) {
				return sampleTypes.get(0);
			}

			return null;
		} catch (Exception e) {
			log.error(
					"Error getting BD sample type: unitNo={}, productCode={}, facilityId={}, sectionCode={}, error={}",
					unitNo, productCode, facilityId, sectionCode, e.getMessage(), e);
			// Similar to PL/SQL exception handler, we're just logging the error
			// and returning null (the OUT param would remain null in PL/SQL)
			return null;
		}
	}

	/**
	 * Gets work group status. Implementation of PL/SQL procedure
	 * GET_WORKGROUP_DESC.
	 *
	 * @param facilityId    The facility ID
	 * @param sectionCode   The section code
	 * @param workGroupCode The work group code
	 * @param userId        The user ID
	 * @param languageId    The language ID
	 * @return Status string - 'N' if not found or error
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException          if an I/O error occurs
	 */
	@Override
	public String getWorkGroupDesc(String facilityId, String sectionCode, String workGroupCode, String userId,
			String languageId) throws InterruptedException, IOException {
		try {
			// Query the work group description and status
			Optional<String> status = rlOutstWorkGroupLangVwRepository.findWorkGroupStatus(facilityId, sectionCode,
					workGroupCode, userId, languageId);
			return status.orElse(Variables.N);
		}
		 catch (Exception e) {
			log.error(
					"Error getting work group status: facilityId={}, sectionCode={}, workGroupCode={}, userId={}, error={}",
					facilityId, sectionCode, workGroupCode, userId, e.getMessage(), e);
			return Variables.N;
		}
	}

	/**
	 * Checks if a specimen is valid for a given facility. Implementation of PL/SQL
	 * procedure CHECK_VALID_SPECIMEN.
	 *
	 * @param specUnitNo The specimen unit number to check
	 * @param facilityId The facility ID
	 * @return Map containing the specimen number ("specimenNo") and status
	 *         ("status") - 'Y' if valid, 'N' if not
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException          if an I/O error occurs
	 */
	@Override
	public Map<String, Object> checkValidSpecimen(Long specUnitNo, String facilityId)
			throws InterruptedException, IOException {
		Map<String, Object> result = new HashMap<>();
		result.put("status", Variables.Y); // Initial status is 'Y', same as in PL/SQL

		try {
			// Query the rl_request_header table to find the specimen
			Optional<Long> specimenNo = rlRequestHeaderRepository.findSpecimenByNumberAndFacility(specUnitNo,
					facilityId);

			// If found, set the specimen number and keep status as 'Y'
			if (specimenNo.isPresent()) {
				result.put("specimenNo", specimenNo.get());
				// Status is already 'Y'
			} else {
				// Not found case - handled in catch block in the original PL/SQL
				result.put("status", Variables.N);
			}
		} catch (Exception e) {
			// Handle any exceptions - set status to 'N'
			log.error("Error checking valid specimen: specUnitNo={}, facilityId={}, error={}", specUnitNo, facilityId,
					e.getMessage(), e);
			result.put("status", Variables.N);
		}

		return result;
	}

	/**
	 * Updates or inserts a patient's blood group information. Implementation of
	 * PL/SQL procedure UPDATE_INSERT_BG_RH_NON_HMC.
	 * 
	 * @param patientId        Patient ID
	 * @param bloodGroup       Blood group value
	 * @param rhesusValue      Rhesus value
	 * @param antibodyValue    Antibody value
	 * @param rhPhenoTypeValue RH phenotype value
	 * @param rareBloodGroupYn Rare blood group indicator (Y/N)
	 * @param userId           Current user ID
	 * @param wsNo             Current workstation number
	 * @param facilityId       Current facility ID
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException          if an I/O error occurs
	 */
	@Override
	@Transactional
	public void updateInsertBloodGroupNonHmc(String patientId, String bloodGroup, String rhesusValue,
			String antibodyValue, String rhPhenoTypeValue, String rareBloodGroupYn, String userId, String wsNo,
			String facilityId, String specimenNo, String testcode, String callingFunction) throws InterruptedException, IOException {

		// Check RH phenotype test status - equivalent to
		// CHECK_RH_PHENO_TYPE_TEST_STAT(m_stat)
		Optional<String> rhPhenoTypeStatus = rlTestResultRepository
				.findStatusBySpecimenAndTestCode(Long.parseLong(specimenNo), facilityId, testcode);
		String status = "N";
		String antibodyStatus = (rhPhenoTypeStatus == null) ? "O" : rhPhenoTypeStatus.toString();
		if ("R".equals(antibodyStatus) || "P".equals(antibodyStatus)) {
			status = "Y";
		}

		// Set up phenotype date (similar to l_pheno_type_reported_date in PL/SQL)
		LocalDateTime phenoTypeReportedDate = LocalDateTime.now(); // equivalent to SYSDATE

		// If status is not 'Y', clear the phenotype value and date (similar to IF
		// M_STAT <> 'Y' THEN block)
		if (!Variables.Y.equals(status)) {
			rhPhenoTypeValue = null;
			phenoTypeReportedDate = null;
		}
		// Try to find the record with a lock for update
		// Equivalent to: SELECT 'X' INTO L_TEMP FROM BT_PATIENT_BLGRP_RH_ANT WHERE
		// PATIENT_ID = :HEADERBLK.PATIENT_ID FOR UPDATE OF blood_group
		Optional<BtPatientBlgrpRhAnt> existingRecord = patientBlgrpRhAntRepository.findByPatientId(patientId);

		if (existingRecord.isPresent()) {
			// Update existing record
			// Equivalent to UPDATE BT_PATIENT_BLGRP_RH_ANT ... WHERE PATIENT_ID =
			// :HEADERBLK.PATIENT_ID
			BtPatientBlgrpRhAnt record = existingRecord.get();

			record.setBloodGroup(bloodGroup);
			record.setRhesusCode(rhesusValue);
			record.setBloodGroupReportedDate(new Date()); // SYSDATE

			// NVL logic for antibody code
			if (record.getAntibodyCode1() == null) {
				record.setAntibodyCode1(antibodyValue);
			}

			// NVL logic for RH phenotype code
			if (record.getRhPhenoTypeCode() == null) {
				record.setRhPhenoTypeCode(rhPhenoTypeValue);
			}

			// NVL logic for phenotype reported date
			if (record.getPhenoTypeReportedDate() == null) {
				record.setPhenoTypeReportedDate(phenoTypeReportedDate);
			}
			if(!Variables.FIRST_LEVEL_REVIEW.equals(callingFunction)) {
				record.setRareBloodGroupYn(rareBloodGroupYn);
			}
			// Update audit fields
			record.setModifiedDate(LocalDateTime.now());
			record.setModifiedById(userId);
			record.setModifiedAtWsNo(wsNo);
			record.setModifiedFacilityId(facilityId);

			patientBlgrpRhAntRepository.save(record);
		} else {
			// NO_DATA_FOUND exception - insert a new record
			// This is equivalent to the EXCEPTION WHEN NO_DATA_FOUND block in PL/SQL
			BtPatientBlgrpRhAnt newRecord = new BtPatientBlgrpRhAnt();
			newRecord.setPatientId(patientId);
			newRecord.setBloodGroup(bloodGroup);
			newRecord.setRhesusCode(rhesusValue);
			newRecord.setAntibodyCode1(antibodyValue);
			newRecord.setRhPhenoTypeCode(rhPhenoTypeValue);
			newRecord.setPhenoTypeReportedDate(phenoTypeReportedDate);
			newRecord.setBloodGroupReportedDate(new Date()); // SYSDATE
			if(!Variables.FIRST_LEVEL_REVIEW.equals(callingFunction)) {
				newRecord.setRareBloodGroupYn(rareBloodGroupYn);
			}
			// Set audit fields
			newRecord.setAddedDate(LocalDateTime.now());
			newRecord.setModifiedDate(LocalDateTime.now());
			newRecord.setAddedById(userId);
			newRecord.setModifiedById(userId);
			newRecord.setAddedAtWsNo(wsNo);
			newRecord.setModifiedAtWsNo(wsNo);
			newRecord.setAddedFacilityId(facilityId);
			newRecord.setModifiedFacilityId(facilityId);

			patientBlgrpRhAntRepository.save(newRecord);
		}

	}

	/**
	 * Checks if patient markers exist for a patient. Implementation of PL/SQL
	 * procedure CHECK_PATIENT_MARKERS_EXIST.
	 * 
	 * @param patientId Patient ID
	 * @return 'Y' if markers exist, 'N' if not or in case of error
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException          if an I/O error occurs
	 */
	@Override
	public String checkPatientMarkersExist(String patientId) throws InterruptedException, IOException {
			// Count records from RL_PATIENT_MARKERS for the patient
			long count = rlPatientMarkersRepository.countByPatientId(patientId);

			// Return 'Y' if count > 0, otherwise 'N'
			return (count > 0) ? Variables.Y : Variables.N;
	}

	/**
	 * Checks if clinical comments exist for a specimen. Implementation of PL/SQL
	 * procedure CHECK_CLINICAL_COMM_EXIST.
	 * 
	 * @param specimenNo The specimen number
	 * @param facilityId The facility ID
	 * @param comment1   First comment text
	 * @param comment2   Second comment text
	 * @param comment3   Third comment text
	 * @return 'Y' if comments exist, 'N' if not or in case of error
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException          if an I/O error occurs
	 */
	@Override
	public String checkClinicalCommExist(Long specimenNo, String facilityId, String comment1, String comment2,
			String comment3) throws InterruptedException, IOException {
		String status = Variables.N; // Initialize to 'N'
		// First check if any of the provided comments are not null or empty
		if ((comment1 != null && !comment1.trim().isEmpty()) || (comment2 != null && !comment2.trim().isEmpty())
				|| (comment3 != null && !comment3.trim().isEmpty())) {
			return Variables.Y;
		}

		// If no comments in parameters, check if records exist in the database
		boolean exists = rlPatientClinicalTextRepository.existsBySpecimenNoAndFacilityId(specimenNo, facilityId);

		status = exists ? Variables.Y : Variables.N;
		return status;
	}

	/**
	 * Gets the default site code and description if user has access to only one
	 * site. Implementation of PL/SQL procedure DEFAULT_IF_ONE_SITE_CODE.
	 * 
	 * @param facilityId    The facility ID
	 * @param sectionCode   The section code
	 * @param locAccessType The location access type
	 * @param userId        The user ID
	 * @return DTO containing site code and description, or null if not found or
	 *         error
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException          if an I/O error occurs
	 */
	@Override
	public SiteCodeDescriptionDTO getDefaultSiteCode(String facilityId, String sectionCode, String locAccessType,
			String userId) throws InterruptedException, IOException {
		// Check if location access type is 'SS' (Single Site)
		if (LocationAccessTypes.SS.getValue().equals(locAccessType)) {
			// Query for the site code and description
			Optional<SiteCodeDescriptionDTO> siteInfo = rlUserDeptSitesRepository.findDefaultSiteCode(facilityId,
					sectionCode, userId);

			// Return the site info if found
			return siteInfo.orElse(null);
		}

		// Return null if location access type is not 'SS'
		return null;
	}

	/**
	 * Inserts or updates patient RBC phenotype records. Implementation of PL/SQL
	 * procedure INS_PATIENT_RBC_PHENOTYPE.
	 * 
	 * @param patientId       Patient ID
	 * @param specimenNo      Specimen number
	 * @param rbcPhenoTypeYn  First phenotype indicator (Y/N)
	 * @param rbcPhenoValue   First phenotype value
	 * @param rbcPhenoTypeYn2 Second phenotype indicator (Y/N)
	 * @param rbcPhenoValue2  Second phenotype value
	 * @param rbcPhenoTypeYn3 Third phenotype indicator (Y/N)
	 * @param rbcPhenoValue3  Third phenotype value
	 * @param rbcPhenoTypeYn4 Fourth phenotype indicator (Y/N)
	 * @param rbcPhenoValue4  Fourth phenotype value
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException          if an I/O error occurs
	 */
	@Override
	@Transactional
	public void insertPatientRbcPhenotype(String patientId, String specimenNo, String rbcPhenoTypeYn,
			String rbcPhenoValue, String rbcPhenoTypeYn2, String rbcPhenoValue2, String rbcPhenoTypeYn3,
			String rbcPhenoValue3, String rbcPhenoTypeYn4, String rbcPhenoValue4, String wsNo, String facilityId,
			String userId) throws InterruptedException, IOException {
			// Convert specimenNo from String to Long
			Long specimenNoLong=Long.parseLong(specimenNo);			

			// Delete existing records for this patient and specimen
			btPatientRbcPhenotypeRepository.deleteByPatientIdAndSpecimenNo(patientId, specimenNoLong);

			// Process first phenotype pair
			if (Variables.Y.equals(rbcPhenoTypeYn == null ? Variables.N : rbcPhenoTypeYn)) {
				insertRbcPhenotypeRecord(patientId, specimenNo, rbcPhenoValue, wsNo, facilityId, userId);
			}

			// Process second phenotype pair
			if (Variables.Y.equals(rbcPhenoTypeYn2 == null ? Variables.N : rbcPhenoTypeYn2)) {
				// Delete existing records with this phenotype code
				btPatientRbcPhenotypeRepository.deleteByPatientIdAndSpecimenNoAndRbcPhenotypeCode(patientId,
						specimenNoLong, rbcPhenoValue2);

				insertRbcPhenotypeRecord(patientId, specimenNo, rbcPhenoValue2, wsNo, facilityId, userId);
			}

			// Process third phenotype pair
			if (Variables.Y.equals(rbcPhenoTypeYn3 == null ? Variables.N : rbcPhenoTypeYn3)) {
				// Delete existing records with this phenotype code
				btPatientRbcPhenotypeRepository.deleteByPatientIdAndSpecimenNoAndRbcPhenotypeCode(patientId,
						specimenNoLong, rbcPhenoValue3);

				insertRbcPhenotypeRecord(patientId, specimenNo, rbcPhenoTypeYn3, wsNo, facilityId, userId);
			}

			// Process fourth phenotype pair
			if (Variables.Y.equals(rbcPhenoTypeYn4 == null ? Variables.N : rbcPhenoTypeYn4)) {
				insertRbcPhenotypeRecord(patientId, specimenNo, rbcPhenoTypeYn4, wsNo, facilityId, userId);
			}
	}

	/**
	 * Helper method to insert a single RBC phenotype record.
	 * 
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException          if an I/O error occurs
	 */
	private void insertRbcPhenotypeRecord(String patientId, String specimenNo, String rbcPhenotypeCode, String wsNo,
			String facilityId, String userId) throws InterruptedException, IOException {

		// Convert specimenNo from String to Long
		Long specimenNoLong;
			specimenNoLong = Long.parseLong(specimenNo);

		// Create and save the record
		BtPatientRbcPhenotype phenotype = new BtPatientRbcPhenotype();
		phenotype.setPatientId(patientId);
		phenotype.setSpecimenNo(specimenNoLong);
		phenotype.setRbcPhenotypeCode(rbcPhenotypeCode);
		phenotype.setDonorId(null);
		phenotype.setLastReportedDate(new Date());
		phenotype.setAddedById(userId);
		phenotype.setModifiedById(userId);
		phenotype.setAddedDate(new Date());
		phenotype.setModifiedDate(new Date());
		phenotype.setAddedAtWsNo(wsNo);
		phenotype.setModifiedAtWsNo(wsNo);
		phenotype.setAddedFacilityId(facilityId);
		phenotype.setModifiedFacilityId(facilityId);
		phenotype.setDataLifeCycleFlag(null); // Set default value if needed

		btPatientRbcPhenotypeRepository.save(phenotype);
	}

	/**
	 * Implementation of PL/SQL procedure BUT_COMPUTE_RED.
	 * 
	 * Checks review flags for a given specimen, facility, and patient.
	 * If any review flag is marked as 'Y' or if path review is not null,
	 * sets changeCol to 'Y'.
	 *
	 * @param specimenNo the specimen number
	 * @param facilityId the facility ID
	 * @param patientId  the patient ID
	 */
	@Override
	public void butComputeRed(String specimenNo, String facilityId, String patientId) throws IOException, InterruptedException{
		List<TestReviewFlagsDTO> testReviewFlags = rlTestCodeRepository.findTestReviewFlags(specimenNo, facilityId,
				patientId);
		String changeCol = Variables.N;
			// Check each test review flag
			for (TestReviewFlagsDTO flag : testReviewFlags) {
				if (Variables.Y.equals(flag.getTechReviewYn()) || Variables.Y.equals(flag.getCommentReviewYn())
						|| Variables.Y.equals(flag.getResultCommentReviewYn()) || Variables.Y.equals(flag.getDeltaCheckYn())
						|| Variables.Y.equals(flag.getDeltaCommCheckYn()) || Variables.Y.equals(flag.getDeltaOrgCheckYn())
						|| Variables.Y.equals(flag.getQltyReviewYn()) || Variables.Y.equals(flag.getSpecRuleReviewYn())
						|| flag.getPathReviewYn() != null) {

					changeCol = Variables.Y;
					break;
				}
			}
	}

	/**
	 * Checks if a user has access to patient charts for a given section.
	 * Implementation of PL/SQL procedure PAT_CHART_ACCESS.
	 * 
	 * @param sectionCode The section code
	 * @return 'Y' if user has access, 'N' otherwise
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException          if an I/O error occurs
	 */
	@Override
	public String checkPatientChartAccess(String sectionCode, String userId, String facilityId)
			throws InterruptedException, IOException {
			if (userId == null || facilityId == null) {
				log.warn("User ID or Facility ID is null");
				return Variables.N;
			}

			// Query the repository to get patient chart access
			String patChartAccess = rlUserDeptViewResultsRepository.findPatientChartAccess(sectionCode, facilityId,
					userId);

			// Return the result or 'N' if not found
			return (patChartAccess != null) ? patChartAccess : Variables.N;
	}

	/**
	 * Handles interface errors by checking error flags and codes in parameters.
	 * Implementation of PL/SQL procedure BL_INTERFACE_ERROR_HANDLER2.
	 * 
	 * @param facilityId The facility ID
	 * @param languageId The language ID for error messages
	 * @return Map containing alert status and message
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException          if an I/O error occurs
	 */
	@Override
	public Map<String, Object> blInterfaceErrorHandler2(String facilityId, String languageId){
		Map<String, Object> alert = new HashMap<>();
		alert.put("isAlert", false);

		try {
			Map<String, Object> map = resultReleaseServiceImpl.interfaceCheckInstall(facilityId);

			// Get error parameters
			String errorFlag = map.get("p_error_flag").toString();
			String errorCode = map.get("p_error_code").toString();
			String errorMsg = map.get("p_error_mesg").toString();

			// Handle error code case
			if (Variables.Y.equals(errorFlag) && errorCode != null && !errorCode.isEmpty()) {
				alert.put("isAlert", true);
				alert.put("message", errorCode);
				alert.put("code", errorCode);
				log.error("Interface error with code: {}", errorCode);
			}

			// Handle error message case
			if (Variables.Y.equals(errorFlag) && errorMsg != null && !errorMsg.isEmpty()) {
				alert.put("isAlert", true);
				alert.put("message", errorMsg);
				log.error("Interface error message: {}", errorMsg);

				// Add an error code for RL7124 if not already set
				if (!alert.containsKey("code")) {
					alert.put("code", "RL7124");
				}
			}} catch (Exception e) {
			log.error("Error in blInterfaceErrorHandler2: {}", e.getMessage(), e);
			alert.put("isAlert", true);
			// Get a generic error message from message repository
			String errorMessage = smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7124, languageId);
			alert.put("message", errorMessage != null ? errorMessage : "Error in interface error handler");
			alert.put("code", ErrorCodes.ERROR_RL7124);
		}

		return alert;
	}
}