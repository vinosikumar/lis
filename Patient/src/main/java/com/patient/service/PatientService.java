package com.patient.service;

import com.patient.dto.*;
import com.patient.model.Patient;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Service interface for managing {@link Patient} entities.
 * This interface defines the operations that can be performed on patient records, such as
 * creating, updating, retrieving, deleting, and listing patients.
 * The implementation of this interface handles the business logic related to patient management.
 */
public interface PatientService {


    /**
     * Handles HTTP GET requests to retrieve the details of a patient by their unique ID.
     *
     * @param patientId  the unique identifier of the patient whose details are to be retrieved.
     * @param languageId the language id
     * @return a map containing key-value pairs representing the details of the patient. For example, it might include keys such as "name", "age", and "address".
     */
    Map<String, Object> fetchInOutPatientDetails(String patientId, String languageId);


    /**
     * Gets consult description.
     *
     * @param facilityId  the facility id
     * @param physicianId the physician id
     * @param languageId  the language id
     * @param episodeType the episode type
     * @return the consult description
     */
    Map<String, Object> getConsultDescription(String facilityId, String physicianId, String languageId, String episodeType);

    /**
     * Gets episode type.
     *
     * @param patientClass the patient class
     * @param orderId      the order id
     * @return the episode type
     */
    Map<String, Object> getEpisodeType(String patientClass, String orderId);

    /**
     * Process referral details map.
     *
     * @param moduleId        the module id
     * @param referralCode    the referral code
     * @param languageId      the language id
     * @param sourcePatientId the source patient id
     * @return the map
     */
    Map<String, Object> processReferralDetails(String moduleId, String referralCode, String languageId, String sourcePatientId);

    /**
     * Save external patient.
     *
     * @param request the request
     */
    void saveExternalPatient(ExternalPatientDTO request,String languageId);

    /**
     * Save person address.
     *
     * @param personAddressDTO the person address dto
     */
    void savePersonAddress(PersonAddressDTO personAddressDTO);

    /**
     * Save person contact kin.
     *
     * @param personContact1DTO the person contact 1 dto
     */
    void savePersonContactKin(PersonContact1DTO personContact1DTO);

    /**
     * Save person contact employee.
     *
     * @param personContact2DTO the person contact 2 dto
     */
    void savePersonContactEmployee(PersonContact2DTO personContact2DTO);

    /**
     * Gets birth place details.
     *
     * @param languageId the language id
     * @return the birth place details
     */
    Map<String, Object> getBirthPlaceDetails(String languageId);

    /**
     * Gets active languages.
     *
     * @return the active languages
     */
    Map<String, Object> getActiveLanguages();

    /**
     * Gets martial status.
     *
     * @param languageId the language id
     * @return the martial status
     */
    Map<String, Object> getMartialStatus(String languageId);

    /**
     * Gets category code.
     *
     * @param languageId the language id
     * @return the category code
     */
    Map<String, Object> getCategoryCode(String languageId);

    /**
     * Gets country code.
     *
     * @param languageId the language id
     * @return the country code
     */
    Map<String, Object> getCountryCode(String languageId);

    /**
     * Gets race code.
     *
     * @param languageId the language id
     * @return the race code
     */
    Map<String, Object> getRaceCode(String languageId);

    /**
     * Gets religion code.
     *
     * @param languageId the language id
     * @return the religion code
     */
    Map<String, Object> getReligionCode(String languageId);

    /**
     * Gets ethnic code.
     *
     * @param languageId the language id
     * @return the ethnic code
     */
    Map<String, Object> getEthnicCode(String languageId);

    /**
     * Gets area code.
     *
     * @param languageId the language id
     * @return the area code
     */
    Map<String, Object> getAreaCode(String languageId);

    /**
     * Gets town code.
     *
     * @param languageId the language id
     * @return the town code
     */
    Map<String, Object> getTownCode(String languageId);

    /**
     * Gets region code.
     *
     * @param languageId the language id
     * @return the region code
     */
    Map<String, Object> getRegionCode(String languageId);

    /**
     * Gets postal code.
     *
     * @param languageId the language id
     * @return the postal code
     */
    Map<String, Object> getPostalCode(String languageId);

    /**
     * Gets relationship code.
     *
     * @param languageId the language id
     * @return the relationship code
     */
    Map<String, Object> getRelationshipCode(String languageId);

    /**
     * Gets occupation class code.
     *
     * @param languageId the language id
     * @return the occupation class code
     */
    Map<String, Object> getOccupationClassCode(String languageId);

    /**
     * Gets occupation code.
     *
     * @param languageId the language id
     * @return the occupation code
     */
    Map<String, Object> getOccupationCode(String languageId);

    /**
     * Gets referral list.
     *
     * @param languageId the language id
     * @param moduleId   the module id
     * @return the referral list
     */
    List<Map<String, Object>> getReferralList(String languageId, String moduleId);

    /**
     * Gets name prefix.
     *
     * @return the name prefix
     */
    Map<String, Object> getNamePrefix();

    /**
     * Calculate and display age string.
     *
     * @param dateOfBirth the date of birth
     * @return the string
     */
    String calculateAndDisplayAge(Date dateOfBirth);

    /**
     * Generate patient id string.
     *
     * @param request the request
     * @return the string
     */
    String generatePatientId(PatientIdRequest request);

    /**
     * Gets site or facility.
     *
     * @param patSerGrpCode the pat ser grp code
     * @param facilityId    the facility id
     * @return the site or facility
     */
    String getSiteOrFacility(String patSerGrpCode, String facilityId);

    /**
     * Gets encounters by facility id and patient id.
     *
     * @param facilityId the facility id
     * @param patientId  the patient id
     * @param languageId the language id
     * @param pageable   the pageable
     * @return the encounters by facility id and patient id
     */
    Map<String, Object> getEncountersByFacilityIdAndPatientId(String facilityId, String patientId, String languageId, Pageable pageable);

    /**
     * When select as referral map.
     *
     * @param patientId          the patient id
     * @param episodeType        the episode type
     * @param episodeId          the episode id
     * @param visitId            the visit id
     * @param facilityId         the facility id
     * @param performSiteCode    the perform site code
     * @param languageId         the language id
     * @param specimenNumber     the specimen number
     * @param applicationVersion the application version
     * @return the map
     * @throws IOException          the io exception
     * @throws InterruptedException the interrupted exception
     */
    Map<String, Object> whenSelectAsReferral(String patientId, String episodeType, String episodeId, String visitId, String facilityId, String performSiteCode, String languageId, String specimenNumber, String applicationVersion, String sectionCode) throws IOException, InterruptedException;

    /**
     * Gets perform site code description list.
     *
     * @param facilityId  the facility id
     * @param languageId  the language id
     * @param userId      the user id
     * @param sectionCode the section code
     * @return the perform site code description list
     * @throws IOException          the io exception
     * @throws InterruptedException the interrupted exception
     */
    List<Map<String, Object>> getPerformSiteCodeDescriptionList(String facilityId, String languageId, String userId, String sectionCode) throws IOException, InterruptedException;

    /**
     * Gets filtered encounters by doctor name.
     *
     * @param facilityId the facility id
     * @param patientId  the patient id
     * @param languageId the language id
     * @param doctorName the doctor name
     * @param pageable   the pageable
     * @return the filtered encounters by doctor name
     */
    Map<String, Object> getFilteredEncountersByDoctorName(String facilityId, String patientId, String languageId, String doctorName, Pageable pageable);


    /**
     * Gets order list by encounter.
     *
     * @param patientId          the patient id
     * @param facilityId         the facility id
     * @param applicationVersion the application version
     * @param orderTypeCode      the order type code
     * @param page               the page
     * @param size               the size
     * @param sort               the sort
     * @return the order list by encounter
     * @throws IOException          the io exception
     * @throws InterruptedException the interrupted exception
     */
    Map<String, Object> getOrderListByEncounter(String patientId, String facilityId, String applicationVersion, String orderTypeCode, int page, int size, String sort) throws IOException, InterruptedException;



    /**
     * Order details linking map.
     *
     * @param specimenNo         the specimen no
     * @param orderId            the order id
     * @param languageId         the language id
     * @param orderTypeCode      the order type code
     * @param applicationVersion the application version
     * @param facilityId         the facility id
     * @param sectionCode        the section code
     * @return the map
     * @throws IOException          the io exception
     * @throws InterruptedException the interrupted exception
     */
    Map<String, Object> orderDetailsLinking(String specimenNo, String orderId, String languageId, String orderTypeCode, String applicationVersion, String facilityId, String sectionCode, String userId) throws IOException, InterruptedException;

    /**
     * Gets orders by doctor name.
     *
     * @param doctorName         the doctor name
     * @param patientId          the patient id
     * @param facilityId         the facility id
     * @param applicationVersion the application version
     * @param orderTypeCode      the order type code
     * @param page               the page
     * @param size               the size
     * @param sort               the sort
     * @return the orders by doctor name
     * @throws IOException          the io exception
     * @throws InterruptedException the interrupted exception
     */
    Map<String, Object> getOrdersByDoctorName(String doctorName, String patientId, String facilityId, String applicationVersion, String orderTypeCode, int page, int size, String sort) throws IOException, InterruptedException;


    /**
     * Gets patient name.
     *
     * @param patientId   the patient id
     * @param languageId  the language id
     * @param episodeType the episode type
     * @return the patient name
     */
    String getPatientName(String patientId, String languageId, String episodeType);

    /**
     * Gets referral patient details.
     *
     * @param patientId  the patient id
     * @param languageId the language id
     * @return the referral patient details
     */
    Map<String, Object> getReferralPatientDetails(String patientId, String languageId);

    /**
     * Gets ward for ack and verify.
     *
     * @param facilityId the facility id
     * @param sourceCode the source code
     * @param languageId the language id
     * @return the ward for ack and verify
     */
    String getWardForAckAndVerify(String facilityId, String sourceCode, String languageId);

    /**
     * Gets clinic description for ack and verify.
     *
     * @param facilityId the facility id
     * @param sourceCode the source code
     * @param languageId the language id
     * @return the clinic description for ack and verify
     */
    String getClinicDescriptionForAckAndVerify(String facilityId, String sourceCode, String languageId);

    /**
     * Gets source description for ack and verify.
     *
     * @param episodeType the episode type
     * @param facilityId  the facility id
     * @param sourceCode  the source code
     * @param languageId  the language id
     * @return the source description for ack and verify
     */
    Map<String, Object> getSourceDescriptionForAckAndVerify(String episodeType, String facilityId, String sourceCode, String languageId);

    /**
     * Gets referral description for ack and verify.
     *
     * @param sourceCode the source code
     * @param languageId the language id
     * @return the referral description for ack and verify
     */
    String getReferralDescriptionForAckAndVerify(String sourceCode, String languageId);

    /**
     * Gets site description for ack and verify.
     *
     * @param performSiteCode    the perform site code
     * @param sectionCode        the section code
     * @param facilityId         the facility id
     * @param languageId         the language id
     * @param locationAccessType the location access type
     * @param userId             the user id
     * @return the site description for ack and verify
     */
    Map<String, Object> getSiteDescriptionForAckAndVerify(String performSiteCode, String sectionCode, String facilityId, String languageId, String userId)throws IOException, InterruptedException;

    /**
     * Gets encounter by episode id.
     *
     * @param facilityId  the facility id
     * @param patientId   the patient id
     * @param languageId  the language id
     * @param episodeId   the episode id
     * @param pageable    the pageable
     * @param sectionCode the section code
     * @return the encounter by episode id
     */
    Map<String, Object> getEncounterByEpisodeId(String facilityId, String patientId, String languageId, String episodeId, Pageable pageable, String sectionCode);

    /**
     * Process result block map.
     *
     * @param specimenNo        the specimen no
     * @param facilityId        the facility id
     * @param languageId        the language id
     * @param defaultFacilityId the default facility id
     * @return the map
     */
    Map<String, Object> processResultBlock(String specimenNo, String facilityId, String languageId, String defaultFacilityId, String userId, String sectionCode);

    /**
     * Gets clinical comments description.
     *
     * @param specimenNo the specimen no
     * @return the clinical comments description
     */
    Map<String, Object> getClinicalCommentsDescription (String specimenNo, String facilityId);

	Map<String, Object> getTotalDaysFromDob(String patientId);

    String getTotalDaysFromDOB(String patientId);

    String getBtSectionCode();
    BloodTestDTO getBloodRhesusAntibody();
    
    Map<String, Object> getPatientChart(String patientId, String respId, String facilityId, String encounterId,
			String episodeType, String loginUser, String wsNo, String specimenNo, String langId, String sectionCode);

    String getTotalDaysOfFromDOB(String patientId) throws IOException,InterruptedException;

    String getErrorMessageByErrorCode(String errorCode, String languageId);

    Map<String, Object> getAllPatientDetails(String patientId, String languageId, String episodeType);

    String findPatientName(String patientId, String languageId, String episodeType);

    Map<String, String> getConsultantDescription(String vConsultCode, String vSourceCode, String episodeType, String facilityId, String languageId);

    void insertBloodRhesDonorTest(String facilityId, String languageId, String sectionCode, String specimenNumber, String patientId, String userId,String wsNo) throws IOException, InterruptedException ;

    }
