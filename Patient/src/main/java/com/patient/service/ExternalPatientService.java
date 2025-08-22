package com.patient.service;

import com.patient.dto.ExternalPatientSearchDTO;
import com.patient.dto.RLParamDTO;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Pageable;

/**
 * Service interface for managing external patient data and operations.
 * This interface provides methods for searching, retrieving, and managing external patient records.
 * The implementations handle integration with external sources and the mapping of external patient data.
 */
public interface ExternalPatientService {


    /**
     * Retrieves a list of external persons based on the provided filter criteria.
     *
     * @param languageId The language identifier used to localize the data.
     * @param inActive   Filter criterion to include inactive persons ("true" or "false").
     * @param suspended  Filter criterion to include suspended persons ("true" or "false").
     * @param deceased   Filter criterion to include deceased persons ("true" or "false").
     * @param searchFilter 
     * @return A list of ExternalPatientSearchDTO objects representing external persons that match the filter criteria.
     */
    Map<String, Object>getAllExternalPersons(String languageId, String inActive, String suspended, String deceased, String searchFilter, Pageable pageable);
    /**
     * Searches for external patients based on the provided filter criteria.
     *
     * @param personId   The unique identifier of the person.
     * @param contactNo  The contact number of the person.
     * @param personName The name of the person.
     * @param languageId The language identifier used to localize the data.
     * @param inActive   Filter criterion to include inactive persons ("true" or "false").
     * @param suspended  Filter criterion to include suspended persons ("true" or "false").
     * @param deceased   Filter criterion to include deceased persons ("true" or "false").
     * @return A list of ExternalPatientSearchDTO objects representing external patients
     * that match the provided search criteria.
     */
    List<ExternalPatientSearchDTO> searchExternalPatients(String personId, String contactNo, String personName, String languageId, String inActive, String suspended, String deceased);

    /**
     * Searches for external patients based on the provided search criteria.
     *
     * @param searchCriteria A map containing key-value pairs representing the fields and their
     *                       corresponding values to filter patients. The keys should match the
     *                       attributes of the patient data (e.g., "personId", "contactNo",
     *                       "personName", "languageId", "inActive", "suspended", "deceased").
     * @return A list of ExternalPatientSearchDTO objects representing external patients
     * that match the provided search criteria.
     */
    Map<String, Object> searchPatients(Map<String, Object> searchCriteria, Pageable pageable);

    /**
     * Retrieves detailed information of a person based on the given person ID and language ID.
     *
     * @param personId   The unique identifier of the person whose details are to be retrieved.
     * @param languageId The language identifier used to localize the retrieved data.
     * @return A map containing key-value pairs representing the details of the person.
     * The actual keys and values may vary depending on the implementation.
     */
    Map<String, Object> getPersonDetails(String personId, String languageId);

    /**
     * Retrieves referral patient details based on the provided parameters.
     *
     * @param patientId  The unique identifier of the patient.
     * @param languageId The language preference identifier for the response.
     * @param sourceType The type of source requesting the referral details.
     * @param facilityId The identifier of the facility associated with the referral.
     * @return A map containing the referral patient details.
     * @throws IOException          If an I/O error occurs during the data retrieval process.
     * @throws InterruptedException If the operation is interrupted during execution.
     */
    Map<String, Object> getReferralPatientDetails(String patientId, String languageId, String sourceType, String facilityId, String applicationVersion, String specimenNumber, String sectionCode) throws IOException, InterruptedException;

    /**
     * Fetches specimen data including codes and descriptions based on the provided language and test code.
     *
     * @param languageId The language preference identifier for the response.
     * @param testCode   The code of the test for which specimen data is requested.
     * @return A list of maps containing specimen data, where each map represents a code-description pair.
     */
    List<Map<String, String>> fetchSpecimenData(String languageId, String testCode);

    /**
     * Retrieves physician details based on the provided facility and other parameters.
     *
     * @param facilityId          The identifier of the facility requesting physician details.
     * @param orderedFacilityId   The identifier of the ordered facility.
     * @param parameterFacilityId The identifier of the parameter facility.
     * @param languageId          The language preference identifier for the response.
     * @param sourceType          The type of source requesting the details.
     * @param sourceCode          The code identifying the source.
     * @param episodeType         The type of episode for which physician details are requested.
     * @return A list of object arrays where each array represents a physician's details.
     * @throws Exception If an error occurs during the retrieval process.
     */
    List<Map<String, Object>> getPhysicianDetails(String facilityId,  String orderedFacilityId,  String parameterFacilityId, String languageId,
                                       String sourceType, String sourceCode,
                                       String episodeType)throws Exception;

    String getndHmcYNData();

    Map<String, Object> getSpecnoUniqueInEntprYnAndSpecimenLength();
    Map<String, String> getSourceCodeAndDescription(String episodeType, String facilityId, String languageId);

}