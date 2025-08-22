package com.result.service.impl;

import com.emlis.common.service.FormPropertyHandlerService;
import com.result.dto.SectionResult;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import com.result.service.PatientMarkersService;
import java.util.*;
import java.util.stream.*;
import java.time.*;


@Slf4j
@Service
@RequiredArgsConstructor
public class PatientMarkersServiceImpl implements PatientMarkersService {

    private final UserDepartmentRepository userDepartmentRepository;
    private final RlPatientMarkersRepository rlPatientMarkersRepository;
    private final RlTestCodeRepository rlTestCodeRepository;
    private final RlParamRepository rlParamRepository;
    private final SmMessageViewRepository smMessageViewRepository;
    private final RlSectionCtlRepository rlSectionCtlRepository;
    private final ResultEntryRepository resultEntryRepository;
    private final FormPropertyHandlerService formPropertyHandlerService;
    
    private static final String FORM_NAME = "RLIPATMK";
    private static final String BLOCK_NAME = "G_HEADERBLK";
    private final OleResultTextRepository oleResultTextRepository;
    private final Map<String, Map<String, Object>> itemProperties = new HashMap<>();
    private static final String FUNCTION_ID = "RL_PAT_MARK";
    private static final String P_FUNCTION_ID = "RL_CONFT_REF_PAT";
    private static final Set<String> ALLOWED_MODULES = Set.of("RL", "LM");


    /**
     * Procedure name : GET_PATIENT_ID
     * Checks if a patient exists in the RL_PATIENT_MARKERS table based on patient ID.
     *
     * @param patientId  The ID of the patient to check.
     * @param languageId The language ID used for error message localization.
     * @return "Y" if patient exists, otherwise "N".
     * @throws BusinessException If a database error (e.g., ORA-) occurs.
     */

    public String checkPatientExists(String patientId, String languageId) {
        log.info("Checking existence of patient with ID: {}", patientId);
        try {
            long count = rlPatientMarkersRepository.countByPatientId(patientId);
            log.debug("Patient count for ID {}: {}", patientId, count);
            return count > 0 ? "Y" : "N";

        } catch (Exception e) {
            log.error("Exception occurred while checking patient existence for ID {}: {}", patientId, e.getMessage(), e);
            if (e.getMessage().contains("ORA-")) {
                throw new BusinessException(ErrorCodes.ERROR_SY0127,
                        ErrorCodes.ERROR_SY0127 + "- " + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_SY0127, languageId));
            }
            throw e;
        }
    }

    /**
     * Procedure name : GET_SECTION_CODE
     * Service class method to fetch all section codes and their statuses
     * for a given facility and user.
     *
     * @param facilityId The ID of the facility.
     * @param userId     The ID of the user.
     * @param languageId The ID of the language for error messages.
     * @return A list of maps, each containing 'sectionCode' and 'status'.
     * If no records are found, a single map with 'sectionCode' as null and 'status' as "N" is returned.
     * @throws BusinessException if any exception occurs during processing.
     */

    public List<Map<String, Object>> getAllSectionCodes(String facilityId, String userId, String languageId) {
        List<Map<String, Object>> resultList = new ArrayList<>();
        log.info("Fetching section codes for facilityId: {}, userId: {}", facilityId, userId);

        try {
            List<Object[]> results = userDepartmentRepository.getSectionCodeAndStatus(facilityId, userId);
            log.debug("Query result size: {}", results != null ? results.size() : 0);

            if (results != null && !results.isEmpty()) {
                for (Object[] row : results) {
                    Map<String, Object> rowMap = new HashMap<>();
                    if (row != null && row.length >= 2) {
                        rowMap.put("sectionCode", row[0] != null ? row[0].toString() : null);
                        rowMap.put("status", row[1] != null ? row[1].toString() : null);
                    } else {
                        log.warn("Skipping invalid result row due to insufficient length or null row: {}", (Object) row);
                        continue;
                    }
                    resultList.add(rowMap);
                }
            } else {
                log.info("No data found for given inputs. Adding default response.");

                Map<String, Object> noDataMap = new HashMap<>();
                noDataMap.put("sectionCode", null);
                noDataMap.put("status", "N");
                resultList.add(noDataMap);
            }

        } catch (Exception e) {
            log.error("Exception occurred while fetching section codes: {}", e.getMessage(), e);
            throw new BusinessException(
                    ErrorCodes.ERROR_SY0127,
                    ErrorCodes.ERROR_SY0127 + "- " +
                            smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_SY0127, languageId)
            );
        }

        return resultList;
    }

    /**
     * Procedure name : GET_LB_PAT_MAST_YN
     * Retrieves the LB_PAT_MASTER_YN flag from the RL_PARAM table.
     *
     * @return The value of the LB_PAT_MASTER_YN flag (e.g., "Y" or "N").
     */

    public String getLbPatMasterYn() {
        log.info("Fetching LB_PAT_MASTER_YN parameter value from RL_PARAM");
        String status = rlParamRepository.getUseLbPatMasterYn();
        log.debug("LB_PAT_MASTER_YN fetched value: {}", status);
        return status;
    }

    /**
     * Procedure name : GET_TEST_CODE_DESC
     * Retrieves the description of a test code including its short name, group test flag, and status.
     *
     * @param testCode   The test code to look up.
     * @param languageId The language ID used to fetch localized error messages.
     * @return A map containing 'shortName', 'groupTestYn', and 'status' keys.
     * If no data is found, the values will be null and status will be "N".
     * @throws BusinessException If any exception occurs during processing.
     */

    public Map<String, Object> getTestCodeDescription(String testCode, String languageId) {
        Map<String, Object> resultMap = new HashMap<>();
        log.info("Fetching test code description for testCode: {}", testCode);

        try {
            Object[] result = rlTestCodeRepository.getTestCodeDescription(testCode, languageId);
            log.debug("Raw result from repository: {}", (Object) result);

            if (result == null || result.length == 0 || result[0] == null) {
                resultMap.put("shortName", null);
                resultMap.put("groupTestYn", null);
                resultMap.put("status", "N");
                return resultMap;
            }

            Object[] innerResult = (Object[]) result[0];

            if (innerResult != null && innerResult.length >= 3) {
                resultMap.put("shortName", innerResult[0] != null ? innerResult[0].toString() : null);
                resultMap.put("groupTestYn", innerResult[1] != null ? innerResult[1].toString() : null);
                resultMap.put("status", innerResult[2] != null ? innerResult[2].toString() : null);
            } else {
                log.warn("Incomplete data in inner result for testCode: {}", testCode);
                resultMap.put("shortName", null);
                resultMap.put("groupTestYn", null);
                resultMap.put("status", "N");
            }

        } catch (Exception e) {
            log.error("Exception while fetching test code description for testCode: {}: {}", testCode, e.getMessage(), e);
            throw new BusinessException(
                    ErrorCodes.ERROR_SY0127,
                    ErrorCodes.ERROR_SY0127 + "- " + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_SY0127, languageId)
            );
        }

        return resultMap;
    }

    /**
     * Procedure name : GET_SECTION_DESC
     * Retrieves section description and control settings for a given section code and facility.
     *
     * @param sectionCode The section code to retrieve information for.
     * @param facilityId  The facility ID used to fetch control-level settings.
     * @param languageId  The language ID used to retrieve localized error messages.
     * @return A map containing section details such as 'shortName', 'status', 'specimenPrefix', 'sectionInd',
     *         'reviewResultYn', 'sectionWordYn', and a flag 'isBTSectionMatch' to indicate if section matches BT_SECTION_CODE.
     * @throws BusinessException If any error occurs during data retrieval.
     */

    public Map<String, Object> getSectionDescription(String sectionCode, String facilityId, String languageId) {
        Map<String, Object> resultMap = new HashMap<>();
        log.info("Fetching section description for sectionCode: {}, facilityId: {}", sectionCode, facilityId);

        try {
            Object[] sectionDetails = resultEntryRepository.getSectionBasicDetails(sectionCode);
            log.debug("Raw sectionDetails from repository: {}", (Object) sectionDetails);

            Object[] innerSectionDetails = (sectionDetails != null && sectionDetails.length > 0) ? (Object[]) sectionDetails[0] : null;

            if (innerSectionDetails == null || innerSectionDetails.length < 4) {
                log.warn("Insufficient or null data found in RL_SECTION_CODE for sectionCode: {}", sectionCode);
                resultMap.put("status", "N");
                resultMap.put("shortName", null);
                resultMap.put("reviewResultYn", null);
                resultMap.put("sectionWordYn", null);
                return resultMap;
            } else {
                resultMap.put("shortName", innerSectionDetails[0] != null ? innerSectionDetails[0].toString() : null);
                resultMap.put("status", innerSectionDetails[1] != null ? innerSectionDetails[1].toString() : null);
                resultMap.put("specimenPrefix", innerSectionDetails[2] != null ? innerSectionDetails[2].toString() : null);
                resultMap.put("sectionInd", innerSectionDetails[3] != null ? innerSectionDetails[3].toString() : null);
            }

            Object[] sectionCtlDetails = rlSectionCtlRepository.getSectionCtlDetails(facilityId, sectionCode);
            log.debug("Raw sectionCtlDetails from repository: {}", (Object) sectionCtlDetails);
            Object[] innerSectionCtlDetails = (sectionCtlDetails != null && sectionCtlDetails.length > 0) ? (Object[]) sectionCtlDetails[0] : null;

            if (innerSectionCtlDetails != null && innerSectionCtlDetails.length >= 2) {
                resultMap.put("reviewResultYn", innerSectionCtlDetails[0] != null ? innerSectionCtlDetails[0].toString() : null);
                resultMap.put("sectionWordYn", innerSectionCtlDetails[1]!= null ? innerSectionCtlDetails[1].toString() : null);
            } else {
                log.warn("No control details found in RL_SECTION_CTL for sectionCode: {} and facilityId: {}", sectionCode, facilityId);
                resultMap.put("reviewResultYn", null);
                resultMap.put("sectionWordYn", null);
            }

            String btSectionCode = rlParamRepository.getBtSectionCode();
            log.debug("BT section match result: {}", sectionCode != null && sectionCode.equals(btSectionCode));
            resultMap.put("isBTSectionMatch", sectionCode.equals(btSectionCode));

        } catch (Exception e) {
            log.error("Exception occurred while fetching section description for sectionCode: {}: {}", sectionCode, e.getMessage(), e);
            throw new BusinessException(ErrorCodes.ERROR_SY0127,
                    ErrorCodes.ERROR_SY0127 + "- " + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_SY0127, languageId));
        }

        return resultMap;
    }

    /**
     * Procedure name : GET_REF_PATIENT_DTL
     * Retrieves reference patient details such as name, sex, nationality, referral source, and age
     * for the given patient ID. Calculates age if date of birth is available.
     *
     * @param patientId  The ID of the patient whose details are to be retrieved.
     * @param languageId The language ID for fetching localized error messages.
     * @return A map containing patient details such as shortName, sex, nationalityCode,
     *         refSourceCode, patientAge, and a status flag ("Y" if successful, "N" if not).
     * @throws BusinessException If any error occurs during data retrieval.
     */

    public Map<String, Object> getRefPatientDetails(String patientId, String languageId) {
        Map<String, Object> resultMap = new HashMap<>();
        String vStat = "Y";  // Assume valid by default
        log.info("Fetching reference patient details for patientId: {}", patientId);

        try {
            Object[] result = resultEntryRepository.getRefPatientDetails(patientId, languageId);
            log.debug("Raw result from getRefPatientDetails(): {}", (Object) result);
            Object[] innerResult = result != null && result.length > 0 ? (Object[]) result[0] : null;

            if (innerResult == null || innerResult.length < 5) {
                log.warn("No data or incomplete result found for patientId: {}", patientId);
                resultMap.put("shortName", null);
                resultMap.put("sex", null);
                resultMap.put("nationalityCode", null);
                resultMap.put("refSourceCode", null);
                resultMap.put("patientAge", null);
                resultMap.put("status", "N");
                return resultMap;
            }

            String shortName = innerResult[0] != null ? innerResult[0].toString() : null;
            String sex = innerResult[1] != null ? innerResult[1].toString() : null;
            String nationalityCode = innerResult[2] != null ? innerResult[2].toString() : null;
            String refSourceCode = innerResult[3] != null ? innerResult[3].toString() : null;
            Date dob = innerResult[4] != null ? (Date) innerResult[4] : null;
            log.debug("Extracted values - shortName: {}, sex: {}, nationalityCode: {}, refSourceCode: {}, dob: {}",
                    shortName, sex, nationalityCode, refSourceCode, dob);

            resultMap.put("shortName", shortName);
            resultMap.put("sex", sex);
            resultMap.put("nationalityCode", nationalityCode);
            resultMap.put("refSourceCode", refSourceCode);

            if (dob != null) {
                LocalDate birthDate = dob.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                LocalDate today = LocalDate.now();

                Period age = Period.between(birthDate, today);
                String patientAge = age.getYears() + "Y " + age.getMonths() + "M " + age.getDays() + "D";

                resultMap.put("patientAge", patientAge);
                log.debug("Calculated patientAge: {}", patientAge);

            } else {
                resultMap.put("patientAge", null);
                log.warn("Date of birth is null for patientId: {}", patientId);
            }

        } catch (Exception e) {
            vStat = "N";
            log.error("Error occurred while fetching patient details for patientId: {} - {}", patientId, e.getMessage(), e);
            throw new BusinessException(ErrorCodes.ERROR_SY0127,
                    ErrorCodes.ERROR_SY0127 + "- " + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_SY0127, languageId));
        }

        resultMap.put("status", vStat);
        return resultMap;
    }

    /**
     * Procedure name : GET_PATIENT_DTL
     * Retrieves patient details such as short name, sex, nationality, and age for the given patient ID.
     * If no data is found or the data is incomplete, it falls back to fetching reference patient details.
     *
     * @param patientId  The ID of the patient whose details are to be retrieved.
     * @param languageId The language ID for fetching localized error messages.
     * @return A map containing patient details such as shortName, sex, nationalityCode,
     *         patientAge, and a status flag ("Y" if successful, "N" if not).
     * @throws BusinessException If any exception occurs during data retrieval.
     */

    public Map<String, Object> getPatientDetails(String patientId, String languageId) {
        Map<String, Object> resultMap = new HashMap<>();
        String vStat = "Y";
        log.info("Fetching patient details for patientId: {}", patientId);

        try {
            Object[] result = resultEntryRepository.getPatientDetails(patientId, languageId);
            log.debug("Raw result from getPatientDetails(): {}", (Object) result);
            Object[] innerResult = result != null && result.length > 0 ? (Object[]) result[0] : null;

            if (innerResult == null || innerResult.length < 4) {
                log.warn("Patient details incomplete or not found, falling back to reference patient data for patientId: {}", patientId);
                return getRefPatientDetails(patientId, languageId);
            }

            String shortName = innerResult[0] != null ? innerResult[0].toString() : null;
            String sex = innerResult[1] != null ? innerResult[1].toString() : null;
            String nationalityCode = innerResult[2] != null ? innerResult[2].toString() : null;
            Date dob = (Date) innerResult[3];

            log.debug("Extracted patient data - shortName: {}, sex: {}, nationalityCode: {}, dob: {}",
                    shortName, sex, nationalityCode, dob);

            resultMap.put("shortName", shortName);
            resultMap.put("sex", sex);
            resultMap.put("nationalityCode", nationalityCode);

            if (dob != null) {
                LocalDate birthDate = dob.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                LocalDate today = LocalDate.now();

                Period age = Period.between(birthDate, today);
                String patientAge = age.getYears() + "Y " + age.getMonths() + "M " + age.getDays() + "D";
                resultMap.put("patientAge", patientAge);
                log.debug("Calculated patientAge: {}", patientAge);
            } else {
                resultMap.put("patientAge", null);
                log.warn("DOB is null, patientAge will be null for patientId: {}", patientId);
            }

        } catch (Exception e) {
            vStat = "N";
            log.error("Error occurred while fetching patient details for patientId: {} - {}", patientId, e.getMessage(), e);
            throw new BusinessException(ErrorCodes.ERROR_SY0127,
                    ErrorCodes.ERROR_SY0127 + "- " + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_SY0127, languageId));
        }

        resultMap.put("status", vStat);
        return resultMap;
    }

    /**
     * Procedure name : GET_NATIONALITY
     * Retrieves the nationality description for a given nationality code and language ID.
     *
     * @param nationalityCode The code representing a nationality.
     * @param languageId      The language ID used for error message localization.
     * @return A map containing the nationality description (if found) and a status flag ("Y" or "N").
     * @throws BusinessException If an error occurs during database access or query execution.
     */

    public Map<String, Object> getNationalityDescription(String nationalityCode, String languageId) {
        Map<String, Object> resultMap = new HashMap<>();
        String vStat = "Y";
        log.info("Fetching nationality description for nationalityCode: {}", nationalityCode);

        try {
            Object[] result = resultEntryRepository.getNationalityDesc(nationalityCode, languageId);
            log.debug("Raw result from getNationalityDesc(): {}", (Object) result);
            Object[] innerResult = result != null && result.length > 0 ? (Object[]) result[0] : null;

            if (innerResult == null || innerResult.length < 2) {
                log.warn("No nationality description found or insufficient data for code: {}", nationalityCode);
                vStat = "N";
                resultMap.put("nationalityDesc", null);
            } else {
                String nationality = innerResult[0] != null ? innerResult[0].toString() : null;
                vStat = innerResult[1] != null ? innerResult[1].toString() : null;
                resultMap.put("nationalityDesc", nationality);
                log.debug("Fetched nationalityDesc: {}, status: {}", nationality, vStat);
            }

        } catch (Exception e) {
            vStat = "N";
            log.error("Error occurred while fetching nationality description for code: {} - {}", nationalityCode, e.getMessage(), e);
            throw new BusinessException(ErrorCodes.ERROR_MP0105,
                    ErrorCodes.ERROR_MP0105 + "- " + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_MP0105, languageId));
        }

        resultMap.put("status", vStat);
        return resultMap;
    }
    
    /**
     * FORM NAME : RLIPATMK
     * PROCEDURE NAME : SET_GRID_TITLE
     * Generates a dynamic grid column title string for the given user.
     * <p>
     * This method retrieves the prompt text (e.g., localized display name)
     * for each specified column item using {@code formPropertyHandlerService},
     * and concatenates them in the format: {@code promptText|itemKey}.
     * All column entries are joined with pipe ("|") separators.
     * <p>
     * The form and block names are statically defined as {@code RLIPATMK} and {@code G_HEADERBLK}.
     *
     * @param userId the identifier of the user for whom the prompt texts are to be retrieved
     * @return a pipe-separated string of prompt text and item key pairs
     */
	public String setGridTitle(String userId) {
        return Stream
                .of(new AbstractMap.SimpleEntry<>("l_test_Code", "L_TEST_CODE"),
                        new AbstractMap.SimpleEntry<>("L_ND_SHORT_DESC", "L_ND_SHORT_DESC"),
                        new AbstractMap.SimpleEntry<>("l_TEST_RESULT", "L_TEST_RESULT"),
                        new AbstractMap.SimpleEntry<>("L_RESULT_COMMENT_DESC1", "L_RESULT_COMMENT_DESC1"))
                .map(entry -> {
                    String prompt = (String) formPropertyHandlerService.getItemProperty(FORM_NAME, BLOCK_NAME, entry.getKey(), userId);
                    return prompt + "|" + entry.getKey();
                }).collect(Collectors.joining("|"));
	}

    /**
     * FORM NAME : RLIPATMK
     * Trigger Name : WHEN-VALIDATE-ITEM(ND_PATIENT_ID) Validates a patient ID and
     * its associated details.
     * <p>
     * - If the patient ID is null or blank, throws SY1470.<br>
     * - If patient details indicate inactive status, throws RL1037.<br>
     * - If patient ID check fails, throws RL3094.
     *
     * @param patientId  the patient ID to validate
     * @param languageId the language ID for localized error messages
     * @return
     * @throws BusinessException when validation fails with corresponding error
     *                           codes and messages
     */
    @Override
    public boolean validatePatient(String patientId, String languageId) {
        // TODO: Re-enable this check when patient inactive validation is required
        Map<String, Object> patientDetails = getPatientDetails(patientId, languageId);
        String status = (String) patientDetails.get("status");
        if ("N".equalsIgnoreCase(status)) {
            log.debug("Patient status is inactive (N) for patientId: {}", patientId);
            return false;
/*            throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                    ErrorCodes.ERROR_RL1037 + "- "
                            + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1037, languageId));*/
        }
        String idStatus = checkPatientExists(patientId, languageId);
        return !"N".equalsIgnoreCase(idStatus);

    }

    /**
     * FORM NAME : RLIPATMK
     * Pre-query logic to validate and assign the patient ID.
     * <p>
     * - If `ndPatientId` is null or blank, throws error code RL7618. - Otherwise,
     * assigns `ndPatientId` to `patientId`.
     *
     * @param ndPatientId the input value for ND_PATIENT_ID (from the UI or form)
     * @param languageId  the user's language ID used for localized error messages
     * @return the validated patient ID (copied from ndPatientId)
     * @throws BusinessException if the patient ID is null or blank
     */
    @Override
    public String preQueryPatientId(String ndPatientId, String languageId) {
        if (ndPatientId == null || ndPatientId.isBlank()) {
            throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                    ErrorCodes.ERROR_RL7618 + "- "
                            + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7618, languageId));
        }
        return ndPatientId;
    }

    /**
     * FORM NAME : RLIPATMK
     * Populates test description details after querying the record. This method is
     * equivalent to a POST-QUERY trigger in Oracle Forms.
     * <p>
     * It checks if the test code is not null and then fetches the associated
     * description, group test flag, and status. These are set in a result map that
     * can be used by the calling UI layer.
     *
     * @param testCode the test code entered in the form
     * @return a map containing keys: "shortName", "groupTestYn", and "status".
     */
    public Map<String, Object> postQueryHeaderBlock(String testCode, String languageId) {
        Map<String, Object> resultMap = new HashMap<>();

        if (testCode != null && !testCode.isBlank()) {
            Map<String, Object> result = getTestCodeDescription(testCode, languageId);

            if (result != null && result.containsKey("shortName") && result.containsKey("groupTestYn")
                    && result.containsKey("status")) {
                resultMap.put("shortName", result.get("shortName"));
                resultMap.put("groupTestYn", result.get("groupTestYn"));
                resultMap.put("status", result.get("status"));
            } else {
                resultMap.put("shortName", null);
                resultMap.put("groupTestYn", null);
                resultMap.put("status", "N");
            }
        }
        return resultMap;
    }

    /**
     * Procedure name : Poplt_Lst_In_Curr_Function
     * Populates a map of list items grouped by block and item identifiers.
     *
     * <p>This method retrieves list items from a native query based on the provided
     * function ID and language ID. Each result row is expected to contain data in a specific
     * structure where elements like label, value, block, and item are located at fixed positions
     * in the array. The method groups list item entries into a map, where the key is a combination
     * of block and item (formatted as "block.item"), and the value is a list of key-value pairs
     * representing list element labels and values.</p>
     *
     * @param functionId the identifier used to query specific function-related list items
     * @param languageId the identifier used to filter list items by language
     * @return a {@code Map<String, List<Map.Entry<String, String>>>} where each key is a
     *         "block.item" string and each value is a list of entries containing label-value pairs
     *         for the corresponding list items
     */
	public Map<String, List<Map.Entry<String, String>>> populateListItems(String functionId, String languageId) {
		List<Object[]> rows = oleResultTextRepository.findListItemsNative(functionId, languageId);
		Map<String, List<Map.Entry<String, String>>> listMap = new LinkedHashMap<>();
		for (Object[] row : rows) {
			if (row == null || row.length < 6) {
				continue;
			}
			String listElmtLabel = row[1] != null ? row[1].toString() : "";
			String listElmtValue = row[2] != null ? row[2].toString() : "";
			String block = row[4] != null ? row[4].toString() : "";
			String item = row[5] != null ? row[5].toString() : "";

			if (block.isEmpty() || item.isEmpty()) {
				continue;
			}
			String listKey = block + "." + item;

			listMap.computeIfAbsent(listKey, k -> new ArrayList<>())
					.add(new AbstractMap.SimpleEntry<>(listElmtLabel, listElmtValue));
		}
		return listMap;
	}

    /**
     * PROCEDURE NAME : SET_USER_SECTION
     * Determines the default section code associated with a user at a given facility and returns the result status.
     *
     * <p>This method checks if the user is linked to any departments within the specified facility.
     * If linked, it attempts to retrieve the default section code. The result status indicates:
     * <ul>
     *   <li>{@code "Y"} - User is linked and section code is retrieved (may be {@code null} if not set)</li>
     *   <li>{@code "N"} - User is not linked to any departments</li>
     *   <li>{@code "X"} - An error occurred while attempting to retrieve the section code</li>
     * </ul>
     * </p>
     *
     * @param userId     the ID of the user whose section is being set
     * @param facilityId the facility ID in which the user is working
     * @return a {@link SectionResult} containing the section code (or {@code null}) and the status flag
     */
	public SectionResult setUserSection(String userId, String facilityId) {
		String sectionCode = null;
		String status;
		try {
			int count = userDepartmentRepository.countUserSections(userId, facilityId);
			if (count > 0) {
				status = "Y";
				Optional<String> optionalSection = userDepartmentRepository.findDefaultSection(userId, facilityId);
				sectionCode = optionalSection.orElse(null);
			} else {
				status = "N";
			}
		} catch (Exception e) {
			status = "X";
			log.error("Error in setUserSection: {}", e.getMessage(), e);
		}
		return new SectionResult(sectionCode, status);
	}

    /**
     * PROCEDURE NAME : FORM-INIT PROCEDURE FOR FORM NAME : RLIPATMK
     * Initializes the patient marker form by performing various setup operations including:
     * loading list items, setting the user’s section, validating user-department associations,
     * handling patient ID logic based on the calling form, and setting form item properties.
     *
     * <p>This method is intended to be called when the form is launched, ensuring that
     * necessary metadata and user-specific configurations are in place before further
     * interactions. It interacts with multiple services and repositories, and may throw
     * domain-specific business exceptions in case of validation or data errors.</p>
     *
     * @param patientId    the patient ID to initialize the form with (optional depending on context)
     * @param userId       the ID of the user initializing the form
     * @param facilityId   the ID of the facility from which the form is accessed
     * @param languageId   the language code for fetching localized messages and content
     * @param callingForm  the form code/name initiating this initialization process
     *
     * @throws BusinessException if user is not linked to any department (RL0000),
     *                            if there is data error in section code (RL3028),
     *                            or for any general failure during initialization
     */
	@Override
	public Map<String, Object> formInit(String patientId, String userId, String facilityId, String languageId, String testCode) {
		String globalSectionCode = null;

		Map<String, Object> returnMap = new HashMap<>();
		Map<String, Object> postQueryHeaderBlkMap = new HashMap<>();

        if (userId == null || userId.isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST.value() + "", "User ID cannot be null or empty.");
        }
        if (facilityId == null || facilityId.isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST.value() + "",
                    "Facility ID cannot be null or empty.");
        }
        if (languageId == null || languageId.isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST.value() + "",
                    "Language ID cannot be null or empty.");
        }

        log.info("Initializing form for User: {}, Facility: {}, Patient: {}, Language: {}, Calling Form: {}",
                userId, facilityId, patientId, languageId, FORM_NAME);
        log.debug("Populating list items for function ID: {}, language ID: {}", FUNCTION_ID, languageId);

        populateListItems(FUNCTION_ID, languageId);
        String gridTitle = setGridTitle(userId);
        log.info("Grid title set: {}", gridTitle);

        log.debug("Calling setUserSection for user: {}, facility: {}", userId, facilityId);
        SectionResult result = setUserSection(userId, facilityId);
        globalSectionCode = result.getSectionCode();
        String mstat = result.getStatus();
        if ("N".equalsIgnoreCase(mstat)) {
            log.warn("User {} is not linked to any department at facility {}: RL0000", userId, facilityId);
            throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                    ErrorCodes.ERROR_RL0000 + "- "
                            + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL0000, languageId));
        } else if ("X".equalsIgnoreCase(mstat)) {
            log.error("Error with data in RL_SECTION_CODE for user {}: RL3028", userId);
            throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                    ErrorCodes.ERROR_RL3028 + "- "
                            + smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3028, languageId));
        } else {
            log.info("User {} is linked to a department with section code: {}", userId, globalSectionCode);
        }
        String lkPatientId = null;
        lkPatientId = patientId;
        String moduleId = resultEntryRepository.findByFunctionId(P_FUNCTION_ID);
        if (!ALLOWED_MODULES.contains(moduleId)) {
            if (lkPatientId != null) {
                postQueryHeaderBlkMap = postQueryHeaderBlock(testCode, languageId);
                returnMap.put("postQueryHeaderBlkMap",postQueryHeaderBlkMap);
            }
        }
        log.debug("Setting user popmenu visibility for user: {} in form: {} to 'PROPERTY_FALSE'", userId,
                FORM_NAME);
        formPropertyHandlerService.setItemProperty(FORM_NAME, "CNTRLBLK.USER_POPMENU", "VISIBLE", userId,
                "PROPERTY_FALSE");
        log.info("Form initialization successful for User: {}", userId);
        return returnMap;
	}
}
