package com.result.service;

import java.io.IOException;
import java.util.Map;
import com.result.dto.SpecimenLockStatusDTO;
import com.result.dto.WorkGroupDescriptionDTO;
import com.result.dto.SiteCodeDescriptionDTO;

public interface ResultEntrySpecimenScan {
    
    /**
     * Checks the RBC phenotype status for a specimen
     *
     * @param specimenNo Specimen number
     * @param facilityId Facility ID
     * @return Status 'Y' if phenotype status is 'R' or 'P', otherwise 'N'
     * @throws InterruptedException if the operation is interrupted
     * @throws IOException if an I/O error occurs
     */
    String checkRbcPhenotypeStatus(Long specimenNo, String facilityId) 
        throws InterruptedException, IOException;

	/**
	 * Conversion of PL/SQL procedure CHECK_FOR_RBC_PHENO_TYPE_TEST
	 *
	 * @param resultCommentCode1 incoming VARCHAR2
	 * @return 'Y' if a row exists in BT_RBC_PHENOTYPE_CODE for that code, otherwise 'N'
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException if an I/O error occurs
	 */
	String checkForRbcPhenoTypeTest(String resultCommentCode1) 
		throws InterruptedException, IOException;

	/**
	 * Conversion of PL/SQL MULTIFACILITY_COUNT
	 *
	 * @param userId the application user ID (maps to PARAMETER.P_USER_ID)
	 * @return the number of non-cancelled, non-R/P-status requests 
	 *         for that pathologist across all facilities
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException if an I/O error occurs
	 */
	Long getMultiFacilityCount(Long userId) 
		throws InterruptedException, IOException;

	/**
	 * Checks if a specimen is locked and by whom.
	 * Implementation of PL/SQL procedure SPECIMEN_LOCK_CHECK_NEW.
	 *
	 * @param facilityId The facility ID
	 * @param specimenNo The specimen number
	 * @return DTO containing lock status and details
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException if an I/O error occurs
	 */
	SpecimenLockStatusDTO checkSpecimenLock(String facilityId, String specimenNo) 
		throws InterruptedException, IOException;
	
	/**
	 * Gets the BD sample type for a specific unit/product/facility/section combination.
	 * Implementation of PL/SQL procedure GET_BD_SAMPLE_TYPE.
	 *
	 * @param unitNo The unit number
	 * @param productCode The product code
	 * @param facilityId The facility ID
	 * @param sectionCode The section code
	 * @return The sample type or null if not found
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException if an I/O error occurs
	 */
	String getBdSampleType(String unitNo, String productCode, String facilityId, String sectionCode) 
		throws InterruptedException, IOException;
	
	/**
	 * Gets work group status.
	 * Implementation of PL/SQL procedure GET_WORKGROUP_DESC.
	 *
	 * @param facilityId The facility ID
	 * @param sectionCode The section code
	 * @param workGroupCode The work group code
	 * @param userId The user ID
	 * @param languageId The language ID
	 * @return Status string - 'N' if not found or error
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException if an I/O error occurs
	 */
	String getWorkGroupDesc(String facilityId, String sectionCode, 
	                         String workGroupCode, String userId, String languageId) 
		throws InterruptedException, IOException;
	                         
	/**
	 * Checks if a specimen is valid for a given facility.
	 * Implementation of PL/SQL procedure CHECK_VALID_SPECIMEN.
	 *
	 * @param specUnitNo The specimen unit number to check
	 * @param facilityId The facility ID
	 * @return Map containing the specimen number ("specimenNo") and status ("status") - 'Y' if valid, 'N' if not
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException if an I/O error occurs
	 */
	Map<String, Object> checkValidSpecimen(Long specUnitNo, String facilityId) 
		throws InterruptedException, IOException;

    /**
     * Checks if patient markers exist for a patient.
     * Implementation of PL/SQL procedure CHECK_PATIENT_MARKERS_EXIST.
     * 
     * @param patientId Patient ID
     * @return 'Y' if markers exist, 'N' if not or in case of error
     * @throws InterruptedException if the operation is interrupted
     * @throws IOException if an I/O error occurs
     */
    String checkPatientMarkersExist(String patientId) 
        throws InterruptedException, IOException;

    /**
     * Checks if clinical comments exist for a specimen.
     * Implementation of PL/SQL procedure CHECK_CLINICAL_COMM_EXIST.
     * 
     * @param specimenNo The specimen number
     * @param facilityId The facility ID
     * @param comment1 First comment text
     * @param comment2 Second comment text
     * @param comment3 Third comment text
     * @return 'Y' if clinical comments exist, 'N' otherwise
     * @throws InterruptedException if the operation is interrupted
     * @throws IOException if an I/O error occurs
     */
    String checkClinicalCommExist(Long specimenNo, String facilityId, 
                                String comment1, String comment2, String comment3) 
        throws InterruptedException, IOException;

    /**
     * Gets the default site code and description if user has access to only one site.
     * Implementation of PL/SQL procedure DEFAULT_IF_ONE_SITE_CODE.
     * 
     * @param facilityId The facility ID
     * @param sectionCode The section code
     * @param locAccessType The location access type
     * @param userId The user ID
     * @return DTO containing site code and description, or null if not found or error
     * @throws InterruptedException if the operation is interrupted
     * @throws IOException if an I/O error occurs
     */
    SiteCodeDescriptionDTO getDefaultSiteCode(String facilityId, String sectionCode, 
                                          String locAccessType, String userId) 
        throws InterruptedException, IOException;

	/**
	 * Inserts or updates patient RBC phenotype records.
	 * Implementation of PL/SQL procedure INS_PATIENT_RBC_PHENOTYPE.
	 * 
	 * @param patientId Patient ID
	 * @param specimenNo Specimen number
	 * @param rbcPhenoTypeYn First phenotype indicator (Y/N)
	 * @param rbcPhenoValue First phenotype value
	 * @param rbcPhenoTypeYn2 Second phenotype indicator (Y/N)
	 * @param rbcPhenoValue2 Second phenotype value
	 * @param rbcPhenoTypeYn3 Third phenotype indicator (Y/N)
	 * @param rbcPhenoValue3 Third phenotype value
	 * @param rbcPhenoTypeYn4 Fourth phenotype indicator (Y/N)
	 * @param rbcPhenoValue4 Fourth phenotype value
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException if an I/O error occurs
	 */
	void insertPatientRbcPhenotype(String patientId, String specimenNo, String rbcPhenoTypeYn, String rbcPhenoValue,
			String rbcPhenoTypeYn2, String rbcPhenoValue2, String rbcPhenoTypeYn3, String rbcPhenoValue3,
			String rbcPhenoTypeYn4, String rbcPhenoValue4, String wsNo, String facilityId, String userId)
			throws InterruptedException, IOException;

	/**
	 * Checks if a user has access to patient charts for a given section.
	 * Implementation of PL/SQL procedure PAT_CHART_ACCESS.
	 * 
	 * @param sectionCode The section code
	 * @return 'Y' if user has access, 'N' otherwise
	 * @throws InterruptedException if the operation is interrupted
	 * @throws IOException if an I/O error occurs
	 */
	String checkPatientChartAccess(String sectionCode, String userId, String facilityId)
			throws InterruptedException, IOException;

	/**
	* Handles interface errors by checking error flags and codes in parameters.
	* Implementation of PL/SQL procedure BL_INTERFACE_ERROR_HANDLER2.
	* 
	* @param facilityId The facility ID
	* @param languageId The language ID for error messages
	* @return Map containing alert status and message
	* @throws InterruptedException if the operation is interrupted
	* @throws IOException if an I/O error occurs
	*/
	Map<String, Object> blInterfaceErrorHandler2(String facilityId, String languageId)
			throws InterruptedException, IOException;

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
	void checkConfidentialAccess(Long specimenNo, String facilityId, String userId, String languageId)
			throws InterruptedException, IOException;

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
	void updateInsertBloodGroupNonHmc(String patientId, String bloodGroup, String rhesusValue, String antibodyValue,
			String rhPhenoTypeValue, String rareBloodGroupYn, String userId, String wsNo, String facilityId,
			String specimenNo, String testcode, String callingFunction) throws InterruptedException, IOException;
	void butComputeRed(String specimenNo, String facilityId, String patientId) throws IOException, InterruptedException;
} 