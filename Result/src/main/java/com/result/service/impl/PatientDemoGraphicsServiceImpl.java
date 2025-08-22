package com.result.service.impl;

import java.sql.Timestamp;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

import org.hibernate.validator.internal.util.stereotypes.Lazy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.emlis.common.repository.SmListItemLangRepository;
import com.result.dto.DropdownItem;
import com.result.dto.FormInitRequestDTO;
import com.result.dto.SmListItemDto;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.repository.*;
import com.result.service.*;
import com.result.model.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service implementation class for managing Patient Demographics data.
 * <p>
 * This class provides functionalities to retrieve and handle patient
 * demographic information, including details such as patient name, date of
 * birth, gender, nationality, and other personal attributes.
 * </p>
 *
 * <p>
 * Typically, this service is used by higher-level components (e.g.,
 * controllers) to fetch patient details from the database or other external
 * systems in a structured and reliable manner.
 * </p>
 *
 * <p>
 * <b>Usage:</b>
 * </p>
 * 
 * <pre>{@code
 * PatientDemoGraphicsDto dto = patientDemoGraphicsServiceImpl.getPatientDetails(patientId);
 * }</pre>
 *
 * @see PatientDemoGraphicsService
 * @since 2025
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PatientDemoGraphicsServiceImpl implements PatientDemoGraphicsService {

	private final IpEpisodeRepository ipEpisodeRepository;

	@org.springframework.context.annotation.Lazy
	@Autowired
	private ResultEntryService resultEntryServiceImpl;
	private final SmListItemLangRepository smListItemLangRepository;
	private final SmFunctionControlRepository smFunctionControlRepository;
	private final ResultEntryRepository resultEntryRepository;
	private final ValidationAndReflexTestsImpl validationAndReflexTestsImpl;
	public static final String PHYSICIAN_ID = "physicianId";
	public static final String ACTUALDOB_YN = "actualDobYn";
	public static final String PB_RBC_PHENOTYPE = "PB_RBC_PHENOTYPE_visible";
	public static final String REF_SOURCE_CODE = "ndRefSourceCode";
	public static final String RACE_CODE = "raceCode";
	public static final String NATIONALITY_CODE = "nationalityCode";
	private final Map<String, List<DropdownItem>> dropdownLists = new HashMap<>();

	/**
	 * PROCEDURE NAME : DISP_AGE
	 *
	 * Calculates the age details of a patient based on the given date of birth (DOB) and specimen registration date.
	 *
	 * <p>The method computes the difference in years, months, and days between the two dates.
	 * It also returns the total number of days between the DOB and the specimen registration date.
	 *
	 * <p>Note: If the DOB is after the specimen registration date or if either is null, an exception is thrown.
	 *
	 * @param dob          the date of birth of the patient
	 * @param specRegDate  the specimen registration date
	 * @return a map containing:
	 *         <ul>
	 *           <li><b>years</b>: number of full years</li>
	 *           <li><b>months</b>: number of remaining months</li>
	 *           <li><b>days</b>: estimated days (if only days are relevant)</li>
	 *           <li><b>totalDays</b>: total number of days between the two dates</li>
	 *         </ul>
	 * @throws IllegalArgumentException if either date is null or DOB is after the specimen registration date
	 */
	@Override
	public Map<String, Object> getAgeDetails(LocalDate dob, LocalDate specRegDate) {
		if (dob == null || specRegDate == null || dob.isAfter(specRegDate)) {
			throw new IllegalArgumentException("Invalid dates provided");
		}
		long totalMonths = Math.abs(ChronoUnit.MONTHS.between(dob.withDayOfMonth(1), specRegDate.withDayOfMonth(1)));
		long years = totalMonths > 0 ? totalMonths / 12 : 0;
		long months = totalMonths - (years * 12);
		long days;
		if (years == 0 && months == 0) {
			days = ChronoUnit.DAYS.between(dob, specRegDate);
		} else {
			days = (long) ((totalMonths - Math.floor(totalMonths)) * 31);
		}
		long totalDays = ChronoUnit.DAYS.between(dob, specRegDate);
		Map<String, Object> ageDetails = new HashMap<>();
		ageDetails.put("years", (int) years);
		ageDetails.put("months", (int) months);
		ageDetails.put("days", (int) days);
		ageDetails.put("totalDays", totalDays);
		return ageDetails;
	}

	/**
	 * PROCEDURE NAME : get_ip_op_dtl
	 * Retrieves inpatient or outpatient details for a patient based on the episode type.
	 *
	 * <p>This method checks if the episode type is inpatient ("I") or outpatient ("O"), and accordingly
	 * fetches room number, bed number, and physician ID using the appropriate repository methods.
	 *
	 * @param patientId            the ID of the patient
	 * @param episodeId            the episode ID associated with the patient's visit
	 * @param epType               the type of episode ("I" for inpatient, "O" for outpatient)
	 * @param visitTrf             the transfer number associated with the visit
	 * @param orderedFacilityId    the ID of the facility that ordered the episode
	 * @param defaultFacilityId    the default facility ID to use if orderedFacilityId is null
	 * @return a map containing keys like "roomNo", "BedNo", and "physicianId" based on the episode type
	 */
	@Override
	public Map<String, Object> getIpOpDetails(String patientId, Long episodeId, String epType, Long visitTrf,
			String orderedFacilityId, String defaultFacilityId) {
		String facilityId = orderedFacilityId != null ? orderedFacilityId : defaultFacilityId;
		Map<String, Object> result = new HashMap<>();
		if ("I".equalsIgnoreCase(epType)) {
			IpEpisode ipDetails = ipEpisodeRepository.getIpEpisodeDetails(facilityId, patientId, episodeId);
			if (ipDetails != null) {
				result.put("roomNo", ipDetails.getCurRoomNum());
				result.put("BedNo", ipDetails.getCurBedNum());
				result.put(PHYSICIAN_ID, ipDetails.getCurPhysicianId());
			}
		} else if ("O".equalsIgnoreCase(epType)) {
			String physicianId = ipEpisodeRepository.getPhysicianIdFromOpVisit(orderedFacilityId, defaultFacilityId,
					patientId, episodeId, visitTrf);
			result.put(PHYSICIAN_ID, physicianId);
		}
		return result;
	}

	/**
	 * PROCEDURE NAME : GET_MAR_STATUS
	 *
	 * Retrieves the marital status details based on the provided marital status code and language ID.
	 *
	 * <p>If the marital status record is found, the method returns its description and status.
	 * If not found, it throws a {@link BusinessException} with a localized error message.
	 *
	 * @param vCode       the marital status code to look up
	 * @param languageId  the language identifier used for localization
	 * @return a map containing:
	 *         <ul>
	 *           <li><b>desc</b>: the localized long description of the marital status</li>
	 *           <li><b>stat</b>: the status value (e.g., "Y" for active, "N" for inactive)</li>
	 *         </ul>
	 * @throws BusinessException if the marital status code is not found in the repository
	 */
	@Override
	public Map<String, Object> getMaritalStatusDetails(String vCode, String languageId) {
		Map<String, Object> result = new HashMap<>();

		Map<String, Object> maritalStatusOpt = ipEpisodeRepository.findMaritalStatusByCodeAndLanguage(vCode,
				languageId);

		if (maritalStatusOpt != null) {
			result.put("desc", maritalStatusOpt.get("LONG_DESC"));
			result.put("stat", maritalStatusOpt.get("STATUS"));
		} else {
			result.put("stat", "N");
			String errorMessage = resultEntryServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_MP0104,
					languageId);
			errorMessage = ErrorCodes.ERROR_MP0104 + "- " + errorMessage;
			throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
		}
		return result;
	}

	/**
	 * PROCEDURE NAME : GET_PHYSICIAN_NAME
	 *
	 * Retrieves the short name of a physician based on the episode type and identifiers.
	 *
	 * <p>This method fetches the physician's name using the provided physician ID, episode type,
	 * facility ID, and language ID. It distinguishes between inpatient/outpatient and external episodes
	 * to determine which repository method to call.
	 *
	 * @param physicianId the ID of the physician or referral consultant
	 * @param episodeType the type of episode ("I" for inpatient, "O" for outpatient, others for external)
	 * @param facilityId  the facility ID to scope the physician search
	 * @param languageId  the language ID for localized name retrieval
	 * @return the short name of the physician, or an empty string if not found
	 * @throws BusinessException if an error occurs during repository access
	 */
	@Override
	public String getPhysicianName(String physicianId, String episodeType, String facilityId, String languageId) {
		try {
			String name;
			if ("I".equalsIgnoreCase(episodeType) || "O".equalsIgnoreCase(episodeType)) {
				name = ipEpisodeRepository.findShortNameByPhysicianIdAndFacilityIdAndLanguage(physicianId, facilityId,
						languageId);
			} else {
				name = ipEpisodeRepository.findShortNameByRefConsultantIdAndLanguage(physicianId, languageId);
			}
			if (name == null) {
				return "";
			}
			return name;
		} catch (Exception e) {
			String errorMessage = resultEntryServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_SY0127,
					languageId);
			errorMessage = ErrorCodes.ERROR_SY0127 + "- " + errorMessage;
			throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
		}
	}

	@Override
	public Map<String, Object> formInit(FormInitRequestDTO formInitRequestDTO) {

		int totalAgeInDays = 0;
		String actualDobYn = null;
		String dobLegend = null;
		String lmpInstall = null;
		String nationalityCode = null;
		String raceCode = null;
		String nationalityDesc = null;
		String raceDesc = null;
		String physicianId = null;
		Map<String, Object> returnMap = new HashMap<>();
		Map<String, Object> referralPatientDetails = new HashMap<>();
		String operationalModules = resultEntryServiceImpl.getOperationalModules(formInitRequestDTO.getFacilityId());
		Map<String, List<DropdownItem>> populatedCurrentFunction = populateListInCurrentFunction(
				formInitRequestDTO.getFunctionId(), formInitRequestDTO.getLanguageId());

		log.info("populatedCurrentFunction : {}", populatedCurrentFunction);

		int btRbcPhenotype = smFunctionControlRepository.countBtRbcPhenotypeFunctionality();
		Map<String, Object> uiProperties = new HashMap<>();
		String episodeType = formInitRequestDTO.getEpisodeType();
		Long episodeId = formInitRequestDTO.getEpisodeId();
		String patientId = formInitRequestDTO.getPatientId();
		LocalDate specRegDate = formInitRequestDTO.getSpecRegDate();
		String languageId = formInitRequestDTO.getLanguageId();
		int years = formInitRequestDTO.getYears();
		int months = formInitRequestDTO.getMonths();
		int days = formInitRequestDTO.getDays();
		String refSourceDesc = null;
		Long visitTrf = formInitRequestDTO.getVisitTrf();
		String facilityId = formInitRequestDTO.getFacilityId();
		if (btRbcPhenotype > 0) {
			uiProperties.put(PB_RBC_PHENOTYPE, true);
			uiProperties.put("PB_RBC_PHENOTYPE_enabled", true);
		} else {
			uiProperties.put(PB_RBC_PHENOTYPE, false);
		}

		/*
		 * Post Query starting here
		 */
		if (episodeType != null) {
			if (episodeType.equals("O") || episodeType.equals("I") || episodeType.equals("H")) {
				Map<String, Object> patientInOutDetails = fetchInOutPatientDetails(patientId, languageId, specRegDate);
				nationalityCode = (String) patientInOutDetails.get("ND_NATIONALITY_CODE");
				raceCode = (String) patientInOutDetails.get("ND_RACE_CODE");
				returnMap.put("patientInOutDetails", patientInOutDetails);
			} else if (episodeType.equals("R")) {
				referralPatientDetails = fetchReferralPatientDetails(patientId, languageId, specRegDate);
				if (referralPatientDetails != null) {
					returnMap.put("referralPatientDetails", referralPatientDetails);
					raceCode = (String) referralPatientDetails.get(RACE_CODE);
					nationalityCode = (String) referralPatientDetails.get(NATIONALITY_CODE);
					actualDobYn = (String) referralPatientDetails.get(ACTUALDOB_YN);
					returnMap.put(ACTUALDOB_YN, actualDobYn);
					if (referralPatientDetails.containsKey(REF_SOURCE_CODE)) {
						String refSourceCode = (String) referralPatientDetails.get(REF_SOURCE_CODE);
						if (refSourceCode != null) {
							refSourceDesc = resultEntryRepository.findReferralDescription(refSourceCode, languageId);
							returnMap.put("refSourceDesc", refSourceDesc);
						}
					}
				}
			}
		}

		boolean buttonCheck = resultEntryServiceImpl.isAntibodyButtonEnabled(patientId);
		if (buttonCheck) {
			uiProperties.put("PB_ANTIBODY_visible", true);
		} else {
			uiProperties.put("PB_ANTIBODY_visible", false);
		}

		boolean isRbcPhenotypeButtonCheck = resultEntryServiceImpl.isRbcPhenotypeButtonEnabled(patientId);
		if (isRbcPhenotypeButtonCheck) {
			uiProperties.put(PB_RBC_PHENOTYPE, true);
		} else {
			uiProperties.put(PB_RBC_PHENOTYPE, false);
		}
		totalAgeInDays = validationAndReflexTestsImpl.calculateAgeInDays(years, months, days);

		if (actualDobYn != null && actualDobYn.equals("N")) {
			dobLegend = "*";
		}

		if (operationalModules.equals("MP|")) {
			lmpInstall = "Y";
		} else {
			lmpInstall = "N";
		}
		if (nationalityCode != null) {
			nationalityDesc = resultEntryRepository.findNationalityDescription(nationalityCode, languageId);
		}

		if (raceCode != null) {
			raceDesc = resultEntryRepository.findRaceDescription(raceCode, languageId);
		}
		Map<String, Object> ipOpDetails = getIpOpDetails(patientId, episodeId, episodeType, visitTrf, facilityId,
				facilityId);
		physicianId = (String) ipOpDetails.get(PHYSICIAN_ID);
		String physicianName = getPhysicianName(physicianId, episodeType, facilityId, languageId);
		String vfacilityName = getFacilityNameByFacilityId(facilityId, languageId);

		returnMap.put("uiProperties", uiProperties);
		returnMap.put("totalAgeInDays", totalAgeInDays);

		returnMap.put("dobLegend", dobLegend);
		returnMap.put("lmpInstall", lmpInstall);
		returnMap.put(NATIONALITY_CODE, nationalityCode);
		returnMap.put(RACE_CODE, raceCode);
		returnMap.put("nationalityDesc", nationalityDesc);
		returnMap.put("raceDesc", raceDesc);
		returnMap.put("facilityName", vfacilityName);
		returnMap.put("sourceDescription", getSourceDescription(formInitRequestDTO.getSourceType(), formInitRequestDTO.getSourceCode(),
				languageId, facilityId, facilityId));
		return returnMap;
	}

	/**
	 * PROCEDURE NAME : RLLKPADT.GET_ORDERED_FACILITY_NAME
	 *
	 * Retrieves the name of a facility based on the provided facility ID and language ID.
	 *
	 * <p>This method queries the repository to find a localized name for the facility.
	 * If no name is found, a warning is logged and a {@link BusinessException} is thrown.
	 *
	 * @param facilityId the unique identifier of the facility
	 * @param languageId the language code used to fetch the localized name
	 * @return the localized name of the facility
	 * @throws BusinessException if no facility name is found for the provided ID
	 */
	@Override
	public String getFacilityNameByFacilityId(String facilityId, String languageId) {
		String facilityName = resultEntryRepository.findFacilityNameByFacilityIdAndLanguageId(facilityId, languageId);

		if (facilityName == null || facilityName.trim().isEmpty()) {
			log.warn("No facility name found for facilityId: {}", facilityId);
			throw new BusinessException(HttpStatus.NOT_FOUND.toString(),
					"No facility found for the provided facility ID.");
		}
		return facilityName;
	}

	/**
	 * PROCEDURE NAME : GET_SOURCE_DESC
	 *
	 * Retrieves the source description based on the source type, code, and language,
	 * along with facility context if applicable.
	 *
	 * <p>Depending on the provided type:
	 * <ul>
	 *     <li><strong>"E"</strong> – Fetches a referral source description.</li>
	 *     <li><strong>"C"</strong> – Fetches a clinic source description using the appropriate facility ID.</li>
	 *     <li><strong>"W"</strong> – Fetches a ward source description using the appropriate facility ID.</li>
	 * </ul>
	 *
	 * @param type the type of source ("E" for referral, "C" for clinic, "W" for ward)
	 * @param code the source code
	 * @param languageId the language identifier for localization
	 * @param orderedFacilityId the ordered facility ID, used when available
	 * @param parameterFacilityId fallback facility ID if the ordered one is not provided
	 * @return the localized description of the source
	 * @throws BusinessException if any error occurs during lookup or repository interaction
	 */
	@Override
	public String getSourceDescription(String type, String code, String languageId, String orderedFacilityId,
			String parameterFacilityId) {
		String sourceDesc = null;
		String facilityId = (orderedFacilityId != null) ? orderedFacilityId : parameterFacilityId;

		try {
			if ("E".equalsIgnoreCase(type)) {
				sourceDesc = resultEntryRepository.findReferralSourceDescription(code, languageId);

			} else if ("C".equalsIgnoreCase(type)) {
				sourceDesc = resultEntryRepository.findClinicSourceDescription(facilityId, code, languageId);

			} else if ("W".equalsIgnoreCase(type)) {
				sourceDesc = resultEntryRepository.findWardSourceDescription(facilityId, code, languageId);
			}
		} catch (Exception e) {
			String errorMessage = resultEntryServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_SY0127,
					languageId);
			errorMessage = ErrorCodes.ERROR_SY0127 + "- " + errorMessage;
			throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
		}
		return sourceDesc;
	}


	/**
	 * PROCEDURE NAME : Poplt_Lst_In_Curr_Function
	 *
	 * Populates dropdown lists for the given function ID and language ID.
	 * Fetches list items, organizes them into dropdown groups, and returns them.
	 *
	 * @param functionId the ID of the current function
	 * @param languageId the language code for localization
	 * @return a map of list identifiers to their corresponding dropdown items
	 */
	@Override
	public Map<String, List<DropdownItem>> populateListInCurrentFunction(String functionId, String languageId) {
		List<Object[]> rawList = smListItemLangRepository.findListItemsByFunctionIdAndLanguageId(functionId,
				languageId);

		List<SmListItemDto> listItems = rawList.stream()
				.map(obj -> new SmListItemDto((obj[0] != null) ? ((Number) obj[0]).intValue() : null, (String) obj[1],
						(String) obj[2], (String) obj[3], (String) obj[4], (String) obj[5]))
				.toList();

		String currentListId = "";
		int listSerialNo = 1;

		for (SmListItemDto item : listItems) {
			String lvList = item.getBlk() + "." + item.getItem();

			if (!lvList.equals(currentListId)) {
				currentListId = lvList;
				listSerialNo = 1;
				clearList(lvList);
			}

			addListElement(lvList, listSerialNo, item.getListElmtLabel(), item.getListElmtValue());
			listSerialNo++;
		}
		return dropdownLists;
	}

	private void clearList(String listId) {
		dropdownLists.put(listId, new ArrayList<>());
	}

	private void addListElement(String listId, int serialNo, String label, String value) {
		DropdownItem item = new DropdownItem(serialNo, label, value);
		dropdownLists.get(listId).add(item);
	}

	/**
	 * PROCEDURE NAME : FETCH_IN_OUT_PATIENT_DTL
	 * Retrieves demographic and age-related details for a patient based on their ID.
	 * Validates result size, extracts patient information, and calculates age.
	 *
	 * @param patientId   the unique ID of the patient
	 * @param languageId  the language ID used for error messages
	 * @param specRegDate the date of registration or reference for age calculation
	 * @return a map containing patient details including sex, DOB, nationality, race, and age details
	 * @throws BusinessException if no records or multiple records are found
	 */
	@Override
	public Map<String, Object> fetchInOutPatientDetails(String patientId, String languageId, LocalDate specRegDate) {
		List<Object[]> results = resultEntryRepository.findPatientDetailsByPatientId(patientId);

		if (results.isEmpty()) {
			String errorMessage = resultEntryServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3079,
					languageId);
			errorMessage = ErrorCodes.ERROR_RL3079 + "- " + errorMessage;
			log.error("No results found for the given criteria. Throwing error: {}", errorMessage);
			throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
		} else if (results.size() > 1) {
			String errorMessage = resultEntryServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3080,
					languageId);
			errorMessage = ErrorCodes.ERROR_RL3080 + "- " + errorMessage;
			log.error("Multiple results found when only one was expected. Throwing error: {}", errorMessage);
			throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
		}

		Object[] row = results.get(0);
		Map<String, Object> patientDetails = new HashMap<>();
		if (row != null) {
			patientDetails.put("ND_SEX", row[0]);
			patientDetails.put("ND_DATE_OF_BIRTH", row[1]);
			patientDetails.put("ND_NATIONALITY_CODE", row[2]);
			patientDetails.put("ND_RACE_CODE", row[3]);
			Timestamp timestamp = (Timestamp) row[1];
			LocalDate dob = timestamp.toLocalDateTime().toLocalDate();
			patientDetails.put("ageDetails", getAgeDetails(dob, specRegDate));
		}
		return patientDetails;
	}

	/* PROCEDURE NAME : FETCH_REFERRAL_PATIENT_DTL */
	@Override
	public Map<String, Object> fetchReferralPatientDetails(String patientId, String languageId, LocalDate specRegDate) {
		List<Object[]> results = resultEntryRepository.findReferralPatientDetailsByPatientId(patientId);
		if (results.isEmpty()) {
			String errorMessage = resultEntryServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3084,
					languageId);
			errorMessage = ErrorCodes.ERROR_RL3084 + "- " + errorMessage;
			log.error("No results found for the given criteria. Throwing error: {}", errorMessage);
			throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
		}
		if (results.size() > 1) {
			String errorMessage = resultEntryServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3080,
					languageId);
			errorMessage = ErrorCodes.ERROR_RL3080 + "- " + errorMessage;
			log.error("Multiple results found when only one was expected. Throwing error: {}", errorMessage);
			throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), errorMessage);
		}
		Object[] row = results.get(0);
		Map<String, Object> patientDetails = new HashMap<>();
		if (row != null) {
			patientDetails.put("sex", row[0]);
			patientDetails.put("dob", row[1]);
			patientDetails.put(ACTUALDOB_YN, row[2]);
			patientDetails.put(NATIONALITY_CODE, row[3]);
			patientDetails.put(RACE_CODE, row[4]);
			patientDetails.put("actualPatientId", row[5]);
			patientDetails.put("location", row[6]);
			patientDetails.put(REF_SOURCE_CODE, row[7]);
			Timestamp timestamp = (Timestamp) row[1];
			LocalDate dob = timestamp.toLocalDateTime().toLocalDate();

			patientDetails.put("ageDetails", getAgeDetails(dob, specRegDate));
		}
		return patientDetails;
	}

}
