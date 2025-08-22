package com.patient.service.impl;



import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


import com.patient.dto.*;
import com.patient.exception.BusinessException;
import com.patient.exception.ErrorCodes;
import com.patient.exception.InvalidEpisodeTypeException;
import com.patient.repository.ConsultDescriptionRepository;
import com.patient.repository.DescriptionRepository;
import com.patient.repository.ExternalPatientRepository;
import com.patient.repository.IpNursingUnitLangRepository;
import com.patient.repository.MPPostalLangRepository;
import com.patient.repository.MPResAreaLangRepository;
import com.patient.repository.MPResTownLangRepository;
import com.patient.repository.OPClinicRepository;
import com.patient.repository.PatientCountryAndLanguageRepository;
import com.patient.repository.PersonAddressRepository;
import com.patient.repository.PersonContactRepository;
import com.patient.repository.RLParamRepository;
import com.patient.repository.ReferralDetailRepository;
import com.patient.repository.ReferralPatientRepository;
import com.patient.repository.SmFunctionControlRepository;
import com.patient.repository.SmMessageRepository;
import com.patient.repository.SpecimenTypeCodeRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.patient.client.ApiService;
import com.patient.config.ApiEndpoints;
import com.patient.exception.ResourceNotFoundException;
import com.patient.model.ExternalPatient;
import com.patient.model.PersonAddress;
import com.patient.model.PersonContact;

import com.patient.service.ExternalPatientService;
import com.patient.service.PatientCountryAndLanguageService;
import com.patient.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TimeZone;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Order;


/**
 * Service implementation for managing external patient information.
 * This class provides methods for retrieving and managing external patient data, such as searching patients,
 * fetching patient details, and mapping raw data or entities to DTOs.
 * <p>
 * This implementation interacts with multiple repositories, such as `ExternalPatientRepository`,
 * `PersonAddressRepository`, and others, to perform various operations related to patients.
 * The service also handles the mapping of references and descriptions for better localization support.
 * <p>
 * The main functionality includes:
 * - Retrieving a list of all external patients.
 * - Searching external patients based on specific criteria.
 * - Fetching detailed person information, including general, address, and contact details.
 * - Mapping raw results from repositories to DTO objects for better service encapsulation.
 * - Providing additional translations and descriptions for fields based on language preferences.
 * <p>
 * The service ensures logical evaluations of patient status and descriptions, and provides null-safe operations
 * for optional fields.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ExternalPatientServiceImpl implements ExternalPatientService {

    private final ExternalPatientRepository externalPatientRepository;
    private final PersonAddressRepository personAddressRepository;
    private final PersonContactRepository personContactRepository;
    private final ReferralDetailRepository referralDetailRepository;
    private final DescriptionRepository descriptionRepository;
    private final PatientCountryAndLanguageRepository patientCountryAndLanguageRepository;
    private final SpecimenTypeCodeRepository specimenTypeCodeRepository;
    private final SmFunctionControlRepository smFunctionControlRepository;
    private final RLParamRepository rlParamRepository;
    private final OPClinicRepository opClinicRepository;
    private final ReferralPatientRepository referralPatientRepository;
    private final ApiService apiService;
    private final ObjectMapper objectMapper;
    private final PatientCountryAndLanguageService patientCountryAndLanguageService;
    private final PatientService patientService;
    private final ConsultDescriptionRepository consultDescriptionRepository;
    private final SmMessageRepository smMessageRepository;
    private final MPResAreaLangRepository mpResAreaLangRepository;
    private final MPPostalLangRepository mpPostalLangRepository;
    private final MPResTownLangRepository mpResTownLangRepository;
    private final IpNursingUnitLangRepository ipNursingUnitLangRepository;
    @Autowired
    private ApiEndpoints apiEndpoints;


    /**
     * Retrieves a list of external persons based on specified filters.
     *
     * @param languageId The language identifier to filter descriptions.
     * @param inActive   The active status filter for external persons.
     * @param suspended  The suspended status filter for external persons.
     * @param deceased   The deceased status filter for external persons.
     * @return A list of ExternalPatientSearchDTO objects representing external persons matching the specified filters.
     */
    @Override
    public Map<String, Object> getAllExternalPersons(String languageId, String inActive, String suspended,
                                                     String deceased, String searchFilter, Pageable pageable) {
        // Log input parameters
        log.debug("Fetching all external persons with criteria: languageId={}, inActive={}, suspended={}, deceased={}, searchFilter={}",
                languageId, inActive, suspended, deceased, searchFilter);
        String column = null;
        String direction = null;
        long totalElements;
        int totalPage;
        Map<String, Object> externalPatientDetailsMap = new HashMap<>();

        for (Order order : pageable.getSort()) {
            column = order.getProperty();
            direction = order.getDirection().name();
        }
        List<Object[]> rawResults = null;
        int offset = pageable.getPageNumber() * pageable.getPageSize();

        if (searchFilter != null && !searchFilter.isEmpty()) {
            // Fetch raw results from the repository with filter
            rawResults = externalPatientRepository.searchByCriteria(searchFilter, languageId, inActive, suspended, deceased,
                    column,direction,offset,pageable.getPageSize());
            totalElements = externalPatientRepository.countExternalPatientsForFilter(searchFilter,inActive, suspended, deceased);
            totalPage = (int) Math.ceil((double) totalElements / pageable.getPageSize());

            // Map raw results to DTOs
            List<ExternalPatientSearchDTO> searchResults = rawResults.stream().map(this::mapToDTO)
                    .collect(Collectors.toList());

            // Create a map to hold the paginated response
            externalPatientDetailsMap.put("totalElements", totalElements);
            externalPatientDetailsMap.put("totalPages", totalPage);
            externalPatientDetailsMap.put("pageNumber", pageable.getPageNumber());
            externalPatientDetailsMap.put("content", searchResults);
            externalPatientDetailsMap.put("pageSize", pageable.getPageSize());
        } else {
            // Fetch raw results from the repository
            List<Object[]>rawResultsWithPagination = externalPatientRepository.findAllDetailsWithSortingAndPagination(languageId, inActive, suspended, deceased, column,direction,offset,pageable.getPageSize());
            List<ExternalPatientSearchDTO> searchResults = rawResultsWithPagination.stream().map(this::mapToDTO).collect(Collectors.toList());

            totalElements = externalPatientRepository.countExternalPatients(inActive, suspended, deceased);
            totalPage = (int) Math.ceil((double) totalElements / pageable.getPageSize());

            externalPatientDetailsMap.put("totalElements", totalElements);
            externalPatientDetailsMap.put("totalPages", totalPage);
            externalPatientDetailsMap.put("pageNumber", pageable.getPageNumber());
            externalPatientDetailsMap.put("content", searchResults);
            externalPatientDetailsMap.put("pageSize", pageable.getPageSize());
            return externalPatientDetailsMap;
        }

        // Log the number of results found
        log.debug("Number of external patients found: {}", totalElements);

        // Log the final response
        log.debug("Paginated result map: {}", externalPatientDetailsMap);

        return externalPatientDetailsMap;
    }

    /**
     * Searches for external patients based on the provided filters and criteria.
     *
     * @param personId   The identifier of the person to be searched. Can be partial or null.
     * @param contactNo  The contact number of the person to filter results. Can be partial or null.
     * @param personName The name of the person to filter results. Can be partial or null.
     * @param languageId The language identifier to filter descriptions. Can be null for default language.
     * @param inActive   Indicates if filtering is needed based on the inactive status of the person. Can be null.
     * @param suspended  Indicates if filtering is needed based on the suspended status of the person. Can be null.
     * @param deceased   Indicates if filtering is needed based on the deceased status of the person. Can be null.
     * @return A list of ExternalPatientSearchDTO objects that match the specified search criteria.
     */
    @Override
    public List<ExternalPatientSearchDTO> searchExternalPatients(String personId, String contactNo, String personName,
                                                                 String languageId, String inActive, String suspended, String deceased) {
        // Log input parameters for debugging purposes
        log.debug("Searching external patients with criteria: personId={}, contactNo={}, personName={}, languageId={}, inActive={}, suspended={}, deceased={}",
                personId, contactNo, personName, languageId, inActive, suspended, deceased);

        // Fetch raw results from repository based on the search criteria
        List<Object[]> rawResults = externalPatientRepository.searchByCriteria(personId, contactNo, personName, languageId, inActive, suspended, deceased);

        // Log the number of results found
        log.debug("Number of external patients found: {}", rawResults.size());

        // If no results are found, log and return an empty list
        if (rawResults.isEmpty()) {
            log.warn("No external patients found with the provided criteria.");
            return Collections.emptyList();
        }

        // Map raw results to DTOs
        List<ExternalPatientSearchDTO> searchResults = rawResults.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());

        // Log the mapped DTOs for debug purposes (adjust based on the size of the list)
        log.debug("Mapped search results: {}", searchResults);

        return searchResults;
    }


    /**
     * Maps the given array of objects into an ExternalPatientSearchDTO instance.
     * Each value in the array corresponds to a specific field in the DTO. If a value
     * is null, the respective field in the DTO will be set to null.
     *
     * @param result An array of objects containing the data to populate the ExternalPatientSearchDTO.
     *               The array should have the following indices:
     *               0 - extPatientId (String)
     *               1 - patientName (String)
     *               2 - locPatientName (String)
     *               3 - gender (String)
     *               4 - dateOfBirth (Date)
     *               5 - source (String)
     *               6 - prefix (String)
     *               7 - sourcePatientId (String)
     *               8 - description (String)
     *               9 - idNo (String)
     *               10 - inActive (String)
     *               11 - suspended (String)
     *               12 - deceased (String)
     * @return An instance of ExternalPatientSearchDTO populated with values from the input array.
     */
    private ExternalPatientSearchDTO mapToDTO(Object[] result) {
        return new ExternalPatientSearchDTO(
                result[0] != null ? result[0].toString() : null,
                result[1] != null ? result[1].toString() : null,
                result[2] != null ? result[2].toString() : null,
                result[3] != null ? result[3].toString() : null,
                result[4] != null ? java.sql.Date.valueOf(((Timestamp) result[4]).toLocalDateTime().toLocalDate()) : null,
                result[5] != null ? result[5].toString() : null,
                result[6] != null ? result[6].toString() : null,
                result[7] != null ? result[7].toString() : null,
                result[8] != null ? result[8].toString() : null,
                result[9] != null ? result[9].toString() : null,
                result[10] != null ? result[10].toString() : null,
                result[11] != null ? result[11].toString() : null,
                result[12] != null ? result[12].toString() : null
        );
    }


    /**
     * Searches for patients based on the provided search criteria.
     * The method applies the search constraints using the specified criteria
     * and maps the retrieved results to a list of ExternalPatientSearchDTO objects.
     *
     * @param searchCriteria A map of key-value pairs representing the search filters and criteria.
     *                       Keys are field names (e.g., "personId", "name", "status"),
     *                       and values are their corresponding filter values.
     * @return A list of ExternalPatientSearchDTO objects matching the search criteria.
     */
    @Override
    public Map<String, Object> searchPatients(Map<String, Object> searchCriteria, Pageable pageable) {
        log.debug("Searching external patients with criteria: {}", searchCriteria);

        // Validate input criteria
        if (searchCriteria == null || searchCriteria.isEmpty()) {
            log.warn("Search criteria is empty.");
            throw new IllegalArgumentException("Search criteria must not be empty.");
        }

        // Build the specification based on the search criteria
        Specification<ExternalPatient> specification = ExternalPatientSpecification.buildSpecification(searchCriteria);

        // Fetch the results from the repository
        Page<ExternalPatient> rawResults = externalPatientRepository.findAll(specification, pageable);

        // Log the number of patients found
        log.debug("Number of external patients found: {}", rawResults.getTotalElements());

        // If no results are found, log and return an empty map
        if (rawResults.isEmpty()) {
            log.warn("No external patients found with the provided criteria.");
            Map<String, Object> emptyResult = new HashMap<>();
            emptyResult.put("totalElements", 0);
            emptyResult.put("pageNumber", pageable.getPageNumber());
            emptyResult.put("pageSize", pageable.getPageSize());
            emptyResult.put("content", Collections.emptyList());
            emptyResult.put("totalPages", 0);
            return emptyResult;
        }

        // Map raw results to DTOs and return the results
        List<ExternalPatientSearchDTO> searchResults = rawResults.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        Map<String, Object> hospitalOrdersMap = new HashMap<>();
        hospitalOrdersMap.put("totalElements", rawResults.getTotalElements());
        hospitalOrdersMap.put("pageNumber", pageable.getPageNumber());
        hospitalOrdersMap.put("pageSize", pageable.getPageSize());
        hospitalOrdersMap.put("content", searchResults);
        hospitalOrdersMap.put("totalPages", rawResults.getTotalPages());
        // Log the final response
        log.debug("Paginated result map: {}", hospitalOrdersMap);
        return hospitalOrdersMap;
    }

    /**
     * Converts an ExternalPatient entity into an ExternalPatientSearchDTO object.
     *
     * @param entity The ExternalPatient entity to be converted. Must contain all necessary fields
     *               that map to the properties of ExternalPatientSearchDTO.
     * @return A fully populated ExternalPatientSearchDTO object constructed from the provided entity.
     */
    private ExternalPatientSearchDTO convertToDTO(ExternalPatient entity) {
        String description = fetchDescription(entity.getRefSourceCode(), "");
        return new ExternalPatientSearchDTO(
                entity.getPersonId(),
                entity.getPersonName(),
                entity.getPersonNameLocLang(),
                entity.getSex(),
                entity.getDateOfBirth(),
                entity.getRefSourceCode(),
                entity.getSourcePerPrefix(),
                entity.getSourcePersonId(),
                description,
                entity.getNationalIdNo(),
                entity.getActiveYn(),
                entity.getSuspendYn(),
                entity.getDeceasedYn()
        );
    }

    /**
     * Fetches the description for a given reference source code and language identifier.
     * If the reference source code is null or empty, the method returns null.
     * If no description is found, it returns a default message "Description not available".
     *
     * @param refSourceCode The reference source code for which the description is to be retrieved.
     *                      This value should uniquely identify the source of the description.
     * @param languageId    The language identifier used to filter the description.
     *                      Can be null to consider default language.
     * @return The description associated with the given reference source code and language identifier.
     * Returns "Description not available" if no description is found.
     */
    private String fetchDescription(String refSourceCode, String languageId) {

        // Log input parameters
        log.debug("Fetching description for refSourceCode={}, languageId={}", refSourceCode, languageId);

        if (refSourceCode == null || refSourceCode.isEmpty()) {
            log.warn("refSourceCode is null or empty, returning null");
            return null;
        }

        if (languageId == null || languageId.isEmpty()) {
            log.warn("languageId is null or empty, returning null");
            return null;
        }

        // Fetch description from repository
        return externalPatientRepository.findDescriptionByRefSourceCodeAndLanguage(refSourceCode, languageId)
                .orElse("Description not available");
    }

    /**
     * Retrieves detailed information about a person, including general details,
     * contact information, and next of kin details. The details are localized
     * based on the specified language ID.
     *
     * @param personId   the unique identifier for the person whose details are to be retrieved
     * @param languageId the preferred language for localized descriptions; if null, defaults to "en"
     * @return a map containing the person's general details, contact details, and next of kin details,
     * categorized under "GeneralDetails", "ContactDetails", and other relevant keys
     */
    public Map<String, Object> getPersonDetails(String personId, String languageId) {
        Map<String, Object> response = new HashMap<>();

        Optional<ExternalPatient> personDetails = externalPatientRepository.findByPersonId(personId);
        Optional<PersonAddress> contactDetails = personAddressRepository.findByPersonId(personId);
        Optional<PersonContact> nextOfKinDetails = personContactRepository.findByPersonId(personId);

        ExternalPatientFetchDTO personDTO = new ExternalPatientFetchDTO();

        // Map ExternalPatient to ExternalPatientFetchDTO
        if (personDetails.isPresent()) {
            ExternalPatient person = personDetails.get();

            BeanUtils.copyProperties(person, personDTO); // Copies matching fields
            if (person.getRefSourceCode() != null) {
                String refSourceDesc = descriptionRepository.findReferralDescription(person.getRefSourceCode(), languageId == null ? "en" : languageId);
                personDTO.setRefSourceDesc(refSourceDesc);
            }
            if (person.getPerCatCode() != null) {
                String perCatDesc = descriptionRepository.findPatientCategoryDescription(person.getPerCatCode(), languageId == null ? "en" : languageId);
                personDTO.setPerCatDesc(perCatDesc);
            }
            if (person.getRaceCode() != null) {
                String raceDesc = descriptionRepository.findRaceDescription(person.getRaceCode(), languageId == null ? "en" : languageId);
                personDTO.setRaceDesc(raceDesc);
            }
            if (person.getNationalityCode() != null) {
                String nationalityDesc = patientCountryAndLanguageRepository.findLongDescriptionByCountryCodeAndLanguageId(person.getNationalityCode(), languageId == null ? "en" : languageId);
                personDTO.setNationalityDesc(nationalityDesc);
            }
            if (person.getRelgnCode() != null) {
                String regnDesc = descriptionRepository.findReligionDescription(person.getRelgnCode(), languageId == null ? "en" : languageId);
                personDTO.setReligionDesc(regnDesc);
            }
            if (person.getEthnicGrpCode() != null) {
                String ethinicDesc = descriptionRepository.findEthinicGroupDescription(person.getEthnicGrpCode(), languageId == null ? "en" : languageId);
                personDTO.setEthnicGrpDesc(ethinicDesc);
            }
            if (person.getMarStatusCode() != null) {
                String maritalDesc = descriptionRepository.findMaritalStatusDescription(person.getMarStatusCode(), languageId == null ? "en" : languageId);
                personDTO.setMarStatusDesc(maritalDesc);
            }
            if (person.getLanguageId() != null) {
                String langDesc = descriptionRepository.findLanguageDescription(person.getLanguageId(), languageId == null ? "en" : languageId);
                personDTO.setLanguageDesc(langDesc);
            }
            if(person.getDateOfBirth() != null){
                personDTO.setAge(patientService.calculateAndDisplayAge(person.getDateOfBirth()));
            }

            // Replace null values with defaults
            String activeYnValue = person.getActiveYn() != null ? person.getActiveYn() : "N";
            String suspendYnValue = person.getSuspendYn() != null ? person.getSuspendYn() : "N";

            // Evaluate ndStatus based on conditions
            if ("Y".equals(activeYnValue) && "N".equals(suspendYnValue)) {
                personDTO.setNdStatus("A");
            } else if ("N".equals(activeYnValue) && "N".equals(suspendYnValue)) {
                personDTO.setNdStatus("I");
            } else if ("Y".equals(suspendYnValue)) {
                personDTO.setNdStatus("S");
            }
            // Assign ndStatus1
            personDTO.setNdStatus1(personDTO.getNdStatus());
            personDTO.setAddedDate(convertToLocaleDate(person.getAddedDate().toString(), languageId));
            personDTO.setAddedFacilityIdDesc(getFacilityNameByFacilityId(person.getAddedFacilityId()));
            personDTO.setModifiedFacilityIdDesc(getFacilityNameByFacilityId(person.getModifiedFacilityId()));
            personDTO.setModifiedDate(convertToLocaleDate(person.getModifiedDate().toString(), languageId));
            // Evaluate ndRemarks based on ndStatus
            if ("I".equals(personDTO.getNdStatus())) {
                personDTO.setNdRemarks(person.getInactActRemarks());
            } else {
                personDTO.setNdRemarks(person.getStatusRemarks());
            }
            response.put("GeneralDetails", personDTO);

        } else {
            response.put("GeneralDetails", personDTO);
        }

        PersonAddressFetchDTO addressDTO = new PersonAddressFetchDTO();

        if (contactDetails.isPresent()) {
            PersonAddress address = contactDetails.get();
            BeanUtils.copyProperties(address, addressDTO);

            personDetails.ifPresent(person -> {
                addressDTO.setRegionCode(person.getRegionCode());
                addressDTO.setResTownCode(person.getResTownCode());
                addressDTO.setResAreaCode(person.getResAreaCode());
            });

            if (addressDTO.getResAreaCode() != null) {
                String areaDesc = descriptionRepository.findAreaDescription(addressDTO.getResAreaCode(), languageId == null ? "en" : languageId);
                addressDTO.setResAreaDesc(areaDesc);
            }

            if (addressDTO.getResTownCode() != null) {
                String townDesc = descriptionRepository.findTownDescription(addressDTO.getResTownCode(), languageId == null ? "en" : languageId);
                addressDTO.setResTownDesc(townDesc);
            }

            if (addressDTO.getRegionCode() != null) {
                String regionDesc = descriptionRepository.findRegionDescription(addressDTO.getRegionCode(), languageId == null ? "en" : languageId);
                addressDTO.setRegionDesc(regionDesc);
            }

            if (address.getPostal1Code() != null) {
                String postal1Desc = descriptionRepository.findPostalDescription(addressDTO.getPostal1Code(), languageId == null ? "en" : languageId);
                addressDTO.setPostal1Desc(postal1Desc);
            }
            if (address.getCountry1Code() != null) {
                String country1Desc = descriptionRepository.findCountryDescription(addressDTO.getCountry1Code(), languageId == null ? "en" : languageId);
                addressDTO.setCountry1Desc(country1Desc);
            }

            if (address.getResArea2Code() != null) {
                String area2Desc = descriptionRepository.findAreaDescription(addressDTO.getResArea2Code(), languageId == null ? "en" : languageId);
                addressDTO.setResArea2Desc(area2Desc);
            }

            if (address.getResTown2Code() != null) {
                String town2Desc = descriptionRepository.findTownDescription(addressDTO.getResTown2Code(), languageId == null ? "en" : languageId);
                addressDTO.setResTown2Desc(town2Desc);
            }

            if (address.getRegion2Code() != null) {
                String region2Desc = descriptionRepository.findRegionDescription(addressDTO.getRegion2Code(), languageId == null ? "en" : languageId);
                addressDTO.setRegion2Desc(region2Desc);
            }

            if (address.getPostal2Code() != null) {
                String postal2Desc = descriptionRepository.findPostalDescription(addressDTO.getPostal2Code(), languageId == null ? "en" : languageId);
                addressDTO.setPostal2Desc(postal2Desc);
            }

            if (address.getCountry2Code() != null) {
                String country1Desc = descriptionRepository.findCountryDescription(addressDTO.getCountry2Code(), languageId == null ? "en" : languageId);
                addressDTO.setCountry2Desc(country1Desc);
            }
            response.put("ContactDetails", addressDTO);

        } else {
            response.put("ContactDetails", addressDTO);
        }

        PersonContactFetchDTO nextOfKinDTO = new PersonContactFetchDTO();

        if (nextOfKinDetails.isPresent()) {
            PersonContact nextOfKin = nextOfKinDetails.get();
            BeanUtils.copyProperties(nextOfKin, nextOfKinDTO);

            if (nextOfKin.getContact3ResAreaCode() != null) {
                String contact3ResAreaDesc = descriptionRepository.findAreaDescription(nextOfKinDTO.getContact3ResAreaCode(), languageId == null ? "en" : languageId);
                nextOfKinDTO.setContact3ResAreaDesc(contact3ResAreaDesc);
            }
            if (nextOfKin.getContact3ResTownCode() != null) {
                String contact3ResTownDesc = descriptionRepository.findTownDescription(nextOfKinDTO.getContact3ResTownCode(), languageId == null ? "en" : languageId);
                nextOfKinDTO.setContact3ResTownDesc(contact3ResTownDesc);
            }
            if (nextOfKin.getContact3ResRegionCode() != null) {
                String contact3ResRegionDesc = descriptionRepository.findRegionDescription(nextOfKinDTO.getContact3ResRegionCode(), languageId == null ? "en" : languageId);
                nextOfKinDTO.setContact3ResRegionDesc(contact3ResRegionDesc);
            }
            if (nextOfKin.getCountry3Code() != null) {
                String country3Desc = descriptionRepository.findCountryDescription(nextOfKinDTO.getCountry3Code(),  languageId == null ? "en" : languageId);
                nextOfKinDTO.setCountry3Desc(country3Desc);
            }
            if (nextOfKin.getPostal3Code() != null) {
                String postal3Desc = descriptionRepository.findPostalDescription(nextOfKinDTO.getPostal3Code(),  languageId == null ? "en" : languageId);
                nextOfKinDTO.setPostal3Desc(postal3Desc);
            }
            if (nextOfKin.getContact1Relation() != null) {
                String contact1RelationDesc = descriptionRepository.findRelationDescription(nextOfKinDTO.getContact1Relation(), languageId == null ? "en" : languageId);
                nextOfKinDTO.setContact1RelationDesc(contact1RelationDesc);
            }
            if (nextOfKin.getContact1ResAreaCode() != null) {
                String contact1ResAreaDesc = descriptionRepository.findAreaDescription(nextOfKinDTO.getContact1ResAreaCode(), languageId == null ? "en" : languageId);
                nextOfKinDTO.setContact1ResAreaDesc(contact1ResAreaDesc);
            }
            if (nextOfKin.getContact1ResTownCode() != null) {
                String contact1ResTownDesc = descriptionRepository.findTownDescription(nextOfKinDTO.getContact1ResTownCode(), languageId == null ? "en" : languageId);
                nextOfKinDTO.setContact1ResTownDesc(contact1ResTownDesc);
            }
            if (nextOfKin.getContact1ResRegionCode() != null) {
                String contact1ResRegionDesc = descriptionRepository.findRegionDescription(nextOfKinDTO.getContact1ResRegionCode(), languageId == null ? "en" : languageId);
                nextOfKinDTO.setContact1ResRegionDesc(contact1ResRegionDesc);
            }
            if (nextOfKin.getPostal1Code() != null) {
                String postal1Desc = descriptionRepository.findPostalDescription(nextOfKinDTO.getPostal1Code(), languageId == null ? "en" : languageId);
                nextOfKinDTO.setPostal1Desc(postal1Desc);
            }
            if (nextOfKin.getCountry1Code() != null) {
                String country1Desc = descriptionRepository.findCountryDescription(nextOfKinDTO.getCountry1Code(), languageId == null ? "en" : languageId);
                nextOfKinDTO.setCountry1Desc(country1Desc);
            }
            response.put("NextOfKinDetails", nextOfKinDTO );
        } else {
            response.put("NextOfKinDetails", nextOfKinDTO );
        }
        return response;
    }

    /**
     * Retrieves and transforms referral patient details for a given patient ID and associated parameters.
     * <p>
     * Referred Procedure : fetch_referral_patient_details
     * <p>This method performs the following steps:
     * <ul>
     *   <li>Fetches referral patient details from the repository.</li>
     *   <li>Retrieves date collection data via an API call to "form-init".</li>
     *   <li>Fetches source description via another API call.</li>
     *   <li>Combines the above data into a transformed result map containing details such as patient name,
     *       sex, age, referral details, and source description.</li>
     * </ul>
     *
     * @param patientId  the ID of the patient whose details are to be retrieved.
     * @param languageId the language ID to retrieve localized information (e.g., nationality).
     * @param sourceType the type of the source for the referral.
     * @param facilityId the ID of the facility requesting the referral details.
     * @return a map containing transformed referral patient details including name, age, sex, referral information, and source description.
     * @throws RuntimeException if any error occurs during data retrieval or processing.
     */

    @Override
    public Map<String, Object> getReferralPatientDetails(String patientId, String languageId, String sourceType, String facilityId, String applicationVersion, String specimenNumber, String sectionCode) throws IOException, InterruptedException {
        log.debug("Fetching referral patient details for patientId={}, languageId={}, sourceType={}, facilityId={}",
                patientId, languageId, sourceType, facilityId);

        Map<String, Object> transformedResult = new HashMap<>();

        try {
            // Fetch referral patient details
            log.debug("Fetching referral patient details from repository.");
            List<Map<String, Object>> referralPatientList = referralPatientRepository.getReferralPatientDetails(patientId, languageId);

            if (referralPatientList.size() > 1) {
                log.error("Multiple referral records found for patientId: {}", patientId);
                throw new BusinessException(ErrorCodes.ERROR_RL3080, ErrorCodes.ERROR_RL3080 + "- " + patientService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3080,languageId));
            }

            Map<String, Object> referralPatientDetails = referralPatientList.get(0);
            log.debug("Retrieved referral patient details: {}", referralPatientDetails);

            // Fetch form-init data
            HttpResponse<String> orderURL = apiService.makeApiCallForGet(apiEndpoints.getOrder() + "api/order/form-init/"+ specimenNumber +"/" +facilityId +"/"+ languageId +"/"+applicationVersion);
            Map<String, Object> dateCollection = objectMapper.readValue(orderURL.body(), Map.class);
            log.debug("Form-init data retrieved: {}", dateCollection);

            // Populate transformed result
            transformedResult.put("patientId", patientId);
            transformedResult.put("patientName", referralPatientDetails.getOrDefault("short_name", " "));
            transformedResult.put("patientSex", referralPatientDetails.getOrDefault("SEX", " "));
            transformedResult.put("episodeTypeShortName", referralPatientDetails.getOrDefault("ref", ""));

            // Fetch DATE_OF_BIRTH from the map
            Object dateOfBirth = referralPatientDetails.get("DATE_OF_BIRTH");

            if (dateOfBirth != null) {
                if (dateOfBirth instanceof Date) {
                    // Calculate age only if DATE_OF_BIRTH is not null and is of type Date
                    transformedResult.put("patientAge", patientService.calculateAndDisplayAge((Date) dateOfBirth));
                } else {
                    log.warn("DATE_OF_BIRTH is not of type Date for patientId={}", patientId);
                    transformedResult.put("patientAge", null); // Handle incorrect type gracefully
                }
            } else {
                log.warn("DATE_OF_BIRTH is null for patientId={}", patientId);
                transformedResult.put("patientAge", null); // Explicitly set age as null
            }

            String listDataUrl = String.format(
                    "%sapi/order/list-item/%s/%s/%s/%s", apiEndpoints.getOrder(),
                    "RL_SPEC_REG", languageId, referralPatientDetails.getOrDefault("ref", null), "EPISODE_TYPE");

            log.debug("Making API call to: {}", listDataUrl);
            HttpResponse<String> episodeTypeDescResponse = apiService.makeApiCallForGet(listDataUrl);

            String listDataUrlForSourceTypeDescription = String.format(
                    "%sapi/order/list-item/%s/%s/%s/%s", apiEndpoints.getOrder(),
                    "RL_SPEC_REG", languageId, sourceType, "SOURCE_TYPE");

            String sourceTypeDescription = apiService.makeApiCallForGet(listDataUrlForSourceTypeDescription).body();


            HttpResponse<String> facilityURL = apiService.makeApiCallForGet(apiEndpoints.getFacility() + "api/facility/facility-name/" +facilityId );
            String facilityDescription = facilityURL.body();

            HttpResponse<String> orderURLForOrderTypeCode = apiService.makeApiCallForGet(apiEndpoints.getOrder() + "api/order/getSectionDescriptionAndOrderTypeCode/"+ sectionCode);
            Map<String, Object> orderTypeCodeMap = objectMapper.readValue(orderURLForOrderTypeCode.body(), Map.class);


            transformedResult.put("sourceCode", referralPatientDetails.getOrDefault("REF_SOURCE_CODE", " "));
            transformedResult.put("referralId", referralPatientDetails.getOrDefault("ACTUAL_PATIENT_ID", " "));
            transformedResult.put("patientNationality", patientCountryAndLanguageService.getNationality(
                    referralPatientDetails.getOrDefault("NATIONALITY_CODE", " ").toString(), languageId));
            transformedResult.put("collectionDateTime", dateCollection.getOrDefault("collectionDateTime", " "));
            transformedResult.put("receivedDateTime", dateCollection.getOrDefault("receivedDateTime", " "));
            transformedResult.put("registerDateTime", dateCollection.getOrDefault("registerDateTime", " "));
            transformedResult.put("orderingFacilityName", facilityDescription);
            transformedResult.put("sourceType", sourceTypeDescription);
            transformedResult.put("episodeType", episodeTypeDescResponse.body().toString());
            transformedResult.put("orderTypeCode",orderTypeCodeMap.get("orderTypeCode"));
            // Fetch source description
            log.debug("Making API call to fetch source description.");
            String sourceCode = referralPatientDetails.getOrDefault("REF_SOURCE_CODE", "null").toString();
            String episodeType = referralPatientDetails.getOrDefault("ref", "null").toString();
            String url = apiEndpoints.getOrder() + "api/order/source-description/" + sourceType + "/" + sourceCode + "/" + episodeType + "/" + languageId + "/" + facilityId;
            HttpResponse<String> response = apiService.makeApiCallForGet(url);
            Map<String, Object> sourceDescriptionMap = objectMapper.readValue(response.body(), Map.class);
            log.debug("Source description data retrieved: {}", sourceDescriptionMap);

            // Add source description to result
            transformedResult.put("sourceDescription", sourceDescriptionMap.getOrDefault("sourceDesciption", " "));

        } catch (IOException | InterruptedException e) {
            log.error("Error fetching referral patient details for patientId={}, languageId={}, sourceType={}, facilityId={}: {}",
                    patientId, languageId, sourceType, facilityId, e.getMessage(), e);
            throw new RuntimeException("Failed to fetch referral patient details", e);
        }

        log.debug("Successfully transformed referral patient details.");

        log.debug("Exiting getReferralPatientDetails()");
        return transformedResult;
    }

    /**
     * Fetches specimen type code and description based on the provided language ID, source extension, and test code.
     * Referred Procedure(LOV) - HEADERBLK_SPECIMEN_TY_LOV3
     *
     * @param languageId The language ID used to filter specimen data.
     * @param testCode   The test code used to filter specimen data.
     * @return A list of maps containing specimen type code and description.
     */

    public List<Map<String, String>> fetchSpecimenData(String languageId, String testCode) {

        log.debug("Fetching source extension...");
        String sourceExt = getSourceExtension();
        log.debug("Source extension fetched: {}", sourceExt);

        log.info("Querying specimen data for languageId: {}, testCode: {}", languageId, testCode);
        List<Object[]> results = specimenTypeCodeRepository.getSpecimenTypeCodeAndDesc(languageId, sourceExt, testCode);

        if (results.isEmpty()) {
            log.warn("No specimen data found for languageId: {}, testCode: {}", languageId, testCode);
        } else {
            log.debug("Specimen data fetched: {}", results);
        }

        return results.stream()
                .map(record -> Map.of(
                        "specimenTypeCode", record[0] != null ? record[0].toString() : "",
                        "specimenDesc", record[1] != null ? record[1].toString() : ""
                ))
                .collect(Collectors.toList());
    }


    /**
     * Retrieves the source extension from the SM_FUNCTION_CONTROL repository.
     * If not found, defaults to "N".
     *
     * @return The source extension value, either from the repository or "N" if not found.
     */


    private String getSourceExtension() {

        log.debug("Fetching source extension from the repository...");
        String sourceExtension = smFunctionControlRepository.findSourceExt();

        if (sourceExtension == null) {
            sourceExtension = "N";
            log.warn("Source extension is null, defaulting to 'N'.");
        } else {
            log.debug("Source extension fetched: {}", sourceExtension);
        }

        return sourceExtension;
    }


    /**
     * Fetches physician details based on the provided parameters.
     * Depending on the source type, either the `findPhysiciansforSourceTypeWC` or `fetchPhysicianDetails` repository method is called.
     *
     * @param facilityId          the facility ID to filter the physicians
     * @param orderedFacilityId   the ordered facility ID for physician retrieval
     * @param parameterFacilityId the parameter facility ID for fallback
     * @param languageId          the language ID to filter physicians based on language
     * @param sourceType          the source type (W, C, etc.) to determine which method to call
     * @param sourceCode          the source code related to the physicians
     * @param episodeType         the episode type used in filtering the physicians
     * @return List<Object [ ]>       a list of physician details as an array of objects
     * @throws Exception throws exception if any error occurs during data retrieval
     */
    public List<Map<String, Object>> getPhysicianDetails(String facilityId, String orderedFacilityId, String parameterFacilityId,
                                                         String languageId, String sourceType, String sourceCode,
                                                         String episodeType) {
        List<Object[]> physicianDetails = new ArrayList<>();
        List<Map<String, Object>> formattedPhysicianDetailsList = new ArrayList<>(); // Change here to a List of Maps


        log.debug("Entering getPhysicianDetails with parameters: facilityId={}, orderedFacilityId={}, parameterFacilityId={}, languageId={}, sourceType={}, sourceCode={}, episodeType={}",
                facilityId, orderedFacilityId, parameterFacilityId, languageId, sourceType, sourceCode, episodeType);

        // Retrieve required data
        String mPhysReqd = getPhysicianRequired(orderedFacilityId, parameterFacilityId, sourceCode);
        String ndHmcYn = getndHmcYNData();

        // Check if sourceType is W or C and call appropriate method
        if ("W".equalsIgnoreCase(sourceType) || "C".equalsIgnoreCase(sourceType)) {
            log.debug("Calling findPhysiciansforSourceTypeWC for sourceType: {}", sourceType);

            physicianDetails = consultDescriptionRepository.findPhysiciansforSourceTypeWC(facilityId, parameterFacilityId, languageId,
                    sourceType, sourceCode, mPhysReqd, ndHmcYn, episodeType, orderedFacilityId);
        } else {
            log.debug("Calling fetchPhysicianDetails for sourceType: {}", sourceType);

            physicianDetails = consultDescriptionRepository.fetchPhysicianDetails(facilityId, parameterFacilityId, languageId,
                    sourceType, sourceCode, mPhysReqd, ndHmcYn, episodeType, orderedFacilityId);
        }

        // Loop through each entry in physicianDetails and format the data
        for (Object formattedData : physicianDetails) {
            Map<String, Object> formattedPhysicianDetails = new HashMap<>();
            formattedPhysicianDetails.put("physicianId", ((Object[]) formattedData)[0]);
            formattedPhysicianDetails.put("shortName", ((Object[]) formattedData)[1]);
            formattedPhysicianDetails.put("longName", ((Object[]) formattedData).length > 2 ? ((Object[]) formattedData)[2] : null);

            formattedPhysicianDetailsList.add(formattedPhysicianDetails); // Add to the list
        }

        log.debug("Successfully retrieved physician details for sourceType: {}", sourceType);


        return formattedPhysicianDetailsList;
    }


    /**
     * Referred Procedure -  GET_XM_TEST_CODE
     * Helper method to get the "ndHmcYn" value.
     * This method fetches the value from the repository and handles potential errors.
     *
     * @return String   the "ndHmcYn" value
     */
    public String getndHmcYNData() {
        String ndHmcYN = null;

        log.debug("Entering getndHmcYNData method to retrieve ndHmcYn value");

        // Retrieve the ndHmcYn value from the repository
        ndHmcYN = rlParamRepository.findRlParamDetails();

        if (ndHmcYN == null) {
            log.warn("ndHmcYn value is null, defaulting to 'N'");
            ndHmcYN = "N";  // Set a default value if no value is found
        } else {
            log.debug("Successfully retrieved ndHmcYn value: {}", ndHmcYN);
        }
        return ndHmcYN;
    }


    /**
     * Refered procedure - GET_PHYSICIAN_REQUIRED
     * Helper method to retrieve the "PhysicianRequired" value from the repository.
     * This method handles potential errors and logs the process.
     *
     * @param orderedFacilityId   the ordered facility ID
     * @param parameterFacilityId the parameter facility ID
     * @param sourceCode          the source code
     * @return String             the "PhysicianRequired" value
     */
    private String getPhysicianRequired(String orderedFacilityId, String parameterFacilityId, String sourceCode) {
        String physicianRequired = null;

        log.debug("Entering getPhysicianRequired method with parameters: orderedFacilityId={}, parameterFacilityId={}, sourceCode={}",
                orderedFacilityId, parameterFacilityId, sourceCode);

        // Retrieve the physicianRequired value from the repository
        physicianRequired = opClinicRepository.findPhysRequired(orderedFacilityId, parameterFacilityId, sourceCode);

        // Check for null value and log accordingly
        if (physicianRequired == null) {
            log.warn("PhysicianRequired value is null for orderedFacilityId: {}, parameterFacilityId: {}, sourceCode: {}",
                    orderedFacilityId, parameterFacilityId, sourceCode);
            physicianRequired = "N";  // Default to "N" if no value is found
        } else {
            log.debug("Successfully retrieved PhysicianRequired value: {}", physicianRequired);
        }

        return physicianRequired;
    }

    /**
     * Retrieves a map of source codes and their descriptions based on episode type, facility ID, and language ID.
     *
     * The `sourceType` is determined based on the provided `episodeType`:
     * - "I" corresponds to "W".
     * - "O" corresponds to "C".
     * - "H" or "R" corresponds to "E".
     *
     * @param episodeType The type of episode (e.g., "I", "O", "H", "R").
     * @param facilityId  The ID of the facility.
     * @param languageId  The ID of the language.
     * @return A map where the keys are source codes and the values are their descriptions.
     * @throws IllegalArgumentException if any required parameter is null or empty.
     */

    public Map<String, String> getSourceCodeAndDescription(String episodeType, String facilityId, String languageId) {
        validateInputs(episodeType, facilityId, languageId);

        String sourceType = determineSourceType(episodeType);

        log.debug("Fetching source codes for episodeType: {}, facilityId: {}, languageId: {}, sourceType: {}",
                episodeType, facilityId, languageId, sourceType);

        List<Object[]> results = ipNursingUnitLangRepository.getSourceCodeAndDescription(
                episodeType, facilityId, languageId, sourceType
        );

        log.debug("Retrieved {} results from the repository.", results.size());

        return results.stream()
                .collect(Collectors.toMap(
                        row -> row[0] != null ? (String) row[0] : "null",
                        row -> row[1] != null ? (String) row[1] : null
                ));
    }

    /**
     * Validates the input parameters.
     *
     * @param episodeType The episode type.
     * @param facilityId  The facility ID.
     * @param languageId  The language ID.
     * @throws IllegalArgumentException if any parameter is null or empty.
     */
    private void validateInputs(String episodeType, String facilityId, String languageId) {
        if (episodeType == null || episodeType.isBlank()) {
            throw new IllegalArgumentException("Episode type must not be null or empty.");
        }
        if (facilityId == null || facilityId.isBlank()) {
            throw new IllegalArgumentException("Facility ID must not be null or empty.");
        }
        if (languageId == null || languageId.isBlank()) {
            throw new IllegalArgumentException("Language ID must not be null or empty.");
        }
    }

    /**
     * Determines the source type based on the episode type.
     *
     * @param episodeType The type of episode.
     * @return The corresponding source type.
     */
    private String determineSourceType(String episodeType) {
        return switch (episodeType.toUpperCase()) {
            case "I" -> "W";
            case "O" -> "C";
            case "H", "R" -> "E";
            default ->
                    throw new InvalidEpisodeTypeException(HttpStatus.NOT_FOUND.toString(), "Invalid episode type: " + episodeType);
        };
    }

    @Override
    public Map<String, Object> getSpecnoUniqueInEntprYnAndSpecimenLength() {
        RLParamDTO specnoUniqueInEntprYnAndSpecimenLength = rlParamRepository.findSpecnoUniqueInEntprYnAndSpecimenLength().get();
        return Map.of(
                "specnoUniqueInEntprYn", specnoUniqueInEntprYnAndSpecimenLength.getSpecNoUniqueInEntprYn(),
                "specimenLength", specnoUniqueInEntprYnAndSpecimenLength.getSpecimenLength()
        );
    }

    /**
     * Converts a given date string to a formatted date based on the specified locale.
     *
     * @param pDate   the input date string in the format "yyyy-MM-dd HH:mm:ss.S".
     * @param pLocale the locale code (e.g., "th" for Thai, default is UTC if not specified).
     * @return a string representing the formatted date according to the specified locale.
     * @throws IllegalArgumentException if an error occurs during date parsing or formatting.
     */
    private String convertToLocaleDate(String pDate, String pLocale) {
        log.info("Entering into convertToLocaleDate() Method with parameters: pDate={}, pLocale={}", pDate, pLocale);
        String pDateFormat = "dd/MM/yyyy HH:mm";
        DateTimeFormatter customFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S");
        String formattedDate = null;

        if(pDate != null){
            LocalDateTime localDateTime = LocalDateTime.parse(pDate, customFormatter);
            Date date = java.sql.Timestamp.valueOf(localDateTime);
            SimpleDateFormat sdf;
            if ("th".equalsIgnoreCase(pLocale)) {
                log.debug("Locale is 'th'. Using Thai locale for date formatting.");
                sdf = new SimpleDateFormat(pDateFormat, new Locale("th", "TH"));
            } else {
                log.debug("Locale is not 'th'. Using default UTC timezone for date formatting.");
                sdf = new SimpleDateFormat(pDateFormat);
                sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
            }
            formattedDate = sdf.format(date);
        } else {
            log.warn("Parameter pDate is null. Returning null.");
        }

        log.info("Exiting convertToLocaleDate() with formattedDate={}", formattedDate);
        return formattedDate;
    }

    public String getFacilityNameByFacilityId(String facilityId) {
        String facilityNameUrl = apiEndpoints.getFacility() + "api/facility/facility-name/" + facilityId;
        try {
            HttpResponse<String> facilityNameResponse = apiService.makeApiCallForGet(facilityNameUrl);
            return facilityNameResponse.statusCode() == HttpStatus.OK.value() ? facilityNameResponse.body() : "";
        } catch (IOException | InterruptedException e) {
            System.err.println("Error occurred while fetching facility name: " + e.getMessage());
            return "";
        }
    }





}
