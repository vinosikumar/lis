package com.patient.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.patient.client.ApiService;
import com.patient.config.ApiEndpoints;
import com.patient.dto.*;
import com.patient.exception.InvalidEpisodeTypeException;
import com.patient.model.ExternalPatient;
import com.patient.model.PersonAddress;
import com.patient.model.PersonContact;
import com.patient.repository.*;
import com.patient.service.PatientCountryAndLanguageService;
import com.patient.service.PatientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.sql.Timestamp;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExternalPatientServiceImplTest {

    @Mock
    private ExternalPatientRepository externalPatientRepository;
    @Mock
    private PersonAddressRepository personAddressRepository;
    @Mock
    private PersonContactRepository personContactRepository;
    @Mock
    private ReferralDetailRepository referralDetailRepository;
    @Mock
    private DescriptionRepository descriptionRepository;
    @Mock
    private PatientCountryAndLanguageRepository patientCountryAndLanguageRepository;
    @Mock
    private SpecimenTypeCodeRepository specimenTypeCodeRepository;
    @Mock
    private SmFunctionControlRepository smFunctionControlRepository;
    @Mock
    private RLParamRepository rlParamRepository;
    @Mock
    private OPClinicRepository opClinicRepository;
    @Mock
    private ReferralPatientRepository referralPatientRepository;
    @Mock
    private ApiService apiService;
    
    @Mock
    private ApiEndpoints apiEndpoints;


    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private PatientCountryAndLanguageService patientCountryAndLanguageService;
    @Mock
    private PatientService patientService;
    @Mock
    private ConsultDescriptionRepository consultDescriptionRepository;
    @Mock
    private SmMessageRepository smMessageRepository;
    @Mock
    private MPResAreaLangRepository mpResAreaLangRepository;
    @Mock
    private MPPostalLangRepository mpPostalLangRepository;
    @Mock
    private MPResTownLangRepository mpResTownLangRepository;
    @Mock
    private IpNursingUnitLangRepository ipNursingUnitLangRepository;

    @InjectMocks
    private ExternalPatientServiceImpl externalPatientService;

    private ExternalPatient externalPatient;
    private PersonAddress personAddress;
    private PersonContact personContact;

    @BeforeEach
    void setUp() {
        externalPatient = new ExternalPatient();
        externalPatient.setPersonId("1");
        externalPatient.setPersonName("John Doe");

        personAddress = new PersonAddress();
        personAddress.setPersonId("1");

        personContact = new PersonContact();
        personContact.setPersonId("1");
    }

    @Test
    void testGetAllExternalPersons() {
        // Test data setup
        String languageId = "en";
        String inActive = "N";
        String suspended = "N";
        String deceased = "N";
        String searchFilter = "test";
        Pageable pageable = PageRequest.of(0, 10, Sort.by("personId"));

        List<Object[]> mockResults = new ArrayList<>();
        Object[] mockResult = new Object[]{
                "P001", "John Doe", "John Doe", "M",
                Timestamp.valueOf("1990-01-01 00:00:00"),
                "HOSP", "Mr", "SP001", "Hospital",
                "ID001", "N", "N", "N"
        };
        mockResults.add(mockResult);

        when(externalPatientRepository.searchByCriteria(
                eq(searchFilter), eq(languageId), eq(inActive),
                eq(suspended), eq(deceased), anyString(), anyString(),
                anyInt(), anyInt()))
                .thenReturn(mockResults);
        when(externalPatientRepository.countExternalPatientsForFilter(
                eq(searchFilter), eq(inActive), eq(suspended), eq(deceased)))
                .thenReturn(1L);

        Map<String, Object> resultWithFilter = externalPatientService.getAllExternalPersons(
                languageId, inActive, suspended, deceased, searchFilter, pageable);

        assertNotNull(resultWithFilter);
        assertEquals(1L, resultWithFilter.get("totalElements"));
        assertEquals(1, resultWithFilter.get("totalPages"));
        assertEquals(0, resultWithFilter.get("pageNumber"));
        assertEquals(10, resultWithFilter.get("pageSize"));

        @SuppressWarnings("unchecked")
        List<ExternalPatientSearchDTO> contentWithFilter = (List<ExternalPatientSearchDTO>) resultWithFilter.get("content");
        assertNotNull(contentWithFilter);
        assertEquals(1, contentWithFilter.size());
        assertEquals("P001", contentWithFilter.get(0).getExtPatientId());
        assertEquals("John Doe", contentWithFilter.get(0).getPatientName());

        when(externalPatientRepository.findAllDetailsWithSortingAndPagination(
                eq(languageId), eq(inActive), eq(suspended), eq(deceased),
                anyString(), anyString(), anyInt(), anyInt()))
                .thenReturn(mockResults);
        when(externalPatientRepository.countExternalPatients(
                eq(inActive), eq(suspended), eq(deceased)))
                .thenReturn(1L);

        Map<String, Object> resultWithoutFilter = externalPatientService.getAllExternalPersons(
                languageId, inActive, suspended, deceased, null, pageable);

        assertNotNull(resultWithoutFilter);
        assertEquals(1L, resultWithoutFilter.get("totalElements"));
        assertEquals(1, resultWithoutFilter.get("totalPages"));
        assertEquals(0, resultWithoutFilter.get("pageNumber"));
        assertEquals(10, resultWithoutFilter.get("pageSize"));

        @SuppressWarnings("unchecked")
        List<ExternalPatientSearchDTO> contentWithoutFilter = (List<ExternalPatientSearchDTO>) resultWithoutFilter.get("content");
        assertNotNull(contentWithoutFilter);
        assertEquals(1, contentWithoutFilter.size());
        assertEquals("P001", contentWithoutFilter.get(0).getExtPatientId());
        assertEquals("John Doe", contentWithoutFilter.get(0).getPatientName());

        verify(externalPatientRepository).searchByCriteria(
                eq(searchFilter), eq(languageId), eq(inActive),
                eq(suspended), eq(deceased), anyString(), anyString(),
                anyInt(), anyInt());
        verify(externalPatientRepository).countExternalPatientsForFilter(
                eq(searchFilter), eq(inActive), eq(suspended), eq(deceased));
        verify(externalPatientRepository).findAllDetailsWithSortingAndPagination(
                eq(languageId), eq(inActive), eq(suspended), eq(deceased),
                anyString(), anyString(), anyInt(), anyInt());
        verify(externalPatientRepository).countExternalPatients(
                eq(inActive), eq(suspended), eq(deceased));
    }

    @Test
    void testSearchExternalPatients() {
        String personId = "P001";
        String contactNo = "1234567890";
        String personName = "John Doe";
        String languageId = "en";
        String inActive = "N";
        String suspended = "N";
        String deceased = "N";

        List<Object[]> mockResults = new ArrayList<>();
        Object[] mockResult = new Object[]{
                "P001", "John Doe", "John Doe", "M",
                Timestamp.valueOf("1990-01-01 00:00:00"),
                "HOSP", "Mr", "SP001", "Hospital",
                "ID001", "N", "N", "N"
        };
        mockResults.add(mockResult);

        when(externalPatientRepository.searchByCriteria(
                eq(personId), eq(contactNo), eq(personName),
                eq(languageId), eq(inActive), eq(suspended), eq(deceased)))
                .thenReturn(mockResults);

        List<ExternalPatientSearchDTO> result = externalPatientService.searchExternalPatients(
                personId, contactNo, personName, languageId, inActive, suspended, deceased);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("P001", result.get(0).getExtPatientId());
        assertEquals("John Doe", result.get(0).getPatientName());
        assertEquals("John Doe", result.get(0).getLocPatientName());
        assertEquals("M", result.get(0).getGender());
        assertEquals("HOSP", result.get(0).getSource());
        assertEquals("Mr", result.get(0).getPrefix());
        assertEquals("SP001", result.get(0).getSourcePatientId());
        assertEquals("Hospital", result.get(0).getDescription());
        assertEquals("ID001", result.get(0).getIdNo());
        assertEquals("N", result.get(0).getInActive());
        assertEquals("N", result.get(0).getSuspended());
        assertEquals("N", result.get(0).getDeceased());

        when(externalPatientRepository.searchByCriteria(
                eq(null), eq(null), eq(null),
                eq(languageId), eq(inActive), eq(suspended), eq(deceased)))
                .thenReturn(Collections.emptyList());

        List<ExternalPatientSearchDTO> emptyResult = externalPatientService.searchExternalPatients(
                null, null, null, languageId, inActive, suspended, deceased);

        assertNotNull(emptyResult);
        assertTrue(emptyResult.isEmpty());

        verify(externalPatientRepository).searchByCriteria(
                eq(personId), eq(contactNo), eq(personName),
                eq(languageId), eq(inActive), eq(suspended), eq(deceased));
        verify(externalPatientRepository).searchByCriteria(
                eq(null), eq(null), eq(null),
                eq(languageId), eq(inActive), eq(suspended), eq(deceased));
    }

    @Test
    void testSearchPatients() {
        Map<String, Object> searchCriteria = new HashMap<>();
        searchCriteria.put("personId", "P001");
        searchCriteria.put("personName", "John Doe");
        searchCriteria.put("status", "active");

        Pageable pageable = PageRequest.of(0, 10, Sort.by("personId"));

        List<ExternalPatient> mockPatients = new ArrayList<>();
        ExternalPatient patient = new ExternalPatient();
        patient.setPersonId("P001");
        patient.setPersonName("John Doe");
        patient.setPersonNameLocLang("John Doe");
        patient.setSex("M");
        patient.setDateOfBirth(java.sql.Date.valueOf("1990-01-01"));
        patient.setRefSourceCode("HOSP");
        patient.setSourcePerPrefix("Mr");
        patient.setSourcePersonId("SP001");
        patient.setNationalIdNo("ID001");
        patient.setActiveYn("Y");
        patient.setSuspendYn("N");
        patient.setDeceasedYn("N");
        mockPatients.add(patient);

        Page<ExternalPatient> mockPage = new PageImpl<>(mockPatients, pageable, 1);

        when(externalPatientRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(mockPage);

        Map<String, Object> result = externalPatientService.searchPatients(searchCriteria, pageable);

        assertNotNull(result);
        assertEquals(1, ((Number) result.get("totalElements")).intValue());
        assertEquals(0, ((Number) result.get("pageNumber")).intValue());
        assertEquals(10, ((Number) result.get("pageSize")).intValue());
        assertEquals(1, ((Number) result.get("totalPages")).intValue());

        @SuppressWarnings("unchecked")
        List<ExternalPatientSearchDTO> content = (List<ExternalPatientSearchDTO>) result.get("content");
        assertNotNull(content);
        assertEquals(1, content.size());
        assertEquals("P001", content.get(0).getExtPatientId());
        assertEquals("John Doe", content.get(0).getPatientName());
        assertEquals("John Doe", content.get(0).getLocPatientName());
        assertEquals("M", content.get(0).getGender());
        assertEquals("HOSP", content.get(0).getSource());
        assertEquals("Mr", content.get(0).getPrefix());
        assertEquals("SP001", content.get(0).getSourcePatientId());
        assertEquals("ID001", content.get(0).getIdNo());
        assertEquals("Y", content.get(0).getInActive());
        assertEquals("N", content.get(0).getSuspended());
        assertEquals("N", content.get(0).getDeceased());

        Map<String, Object> emptyCriteria = new HashMap<>();
        assertThrows(IllegalArgumentException.class, () -> {
            externalPatientService.searchPatients(emptyCriteria, pageable);
        });

        when(externalPatientRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(Page.empty(pageable));

        Map<String, Object> emptyResult = externalPatientService.searchPatients(searchCriteria, pageable);

        assertNotNull(emptyResult);
        assertEquals(0, ((Number) emptyResult.get("totalElements")).intValue());
        assertEquals(0, ((Number) emptyResult.get("pageNumber")).intValue());
        assertEquals(10, ((Number) emptyResult.get("pageSize")).intValue());
        assertEquals(0, ((Number) emptyResult.get("totalPages")).intValue());

        @SuppressWarnings("unchecked")
        List<ExternalPatientSearchDTO> emptyContent = (List<ExternalPatientSearchDTO>) emptyResult.get("content");
        assertNotNull(emptyContent);
        assertTrue(emptyContent.isEmpty());

        List<ExternalPatient> multiplePatients = new ArrayList<>();
        ExternalPatient patient2 = new ExternalPatient();
        patient2.setPersonId("P002");
        patient2.setPersonName("Jane Doe");
        patient2.setPersonNameLocLang("Jane Doe");
        patient2.setSex("F");
        patient2.setDateOfBirth(java.sql.Date.valueOf("1992-02-02"));
        patient2.setRefSourceCode("CLINIC");
        patient2.setSourcePerPrefix("Ms");
        patient2.setSourcePersonId("SP002");
        patient2.setNationalIdNo("ID002");
        patient2.setActiveYn("Y");
        patient2.setSuspendYn("N");
        patient2.setDeceasedYn("N");
        multiplePatients.add(patient);
        multiplePatients.add(patient2);

        Page<ExternalPatient> multiplePage = new PageImpl<>(multiplePatients, pageable, 2);
        when(externalPatientRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(multiplePage);

        Map<String, Object> multipleResult = externalPatientService.searchPatients(searchCriteria, pageable);

        assertNotNull(multipleResult);
        assertEquals(2, ((Number) multipleResult.get("totalElements")).intValue());
        assertEquals(0, ((Number) multipleResult.get("pageNumber")).intValue());
        assertEquals(10, ((Number) multipleResult.get("pageSize")).intValue());
        assertEquals(1, ((Number) multipleResult.get("totalPages")).intValue());

        @SuppressWarnings("unchecked")
        List<ExternalPatientSearchDTO> multipleContent = (List<ExternalPatientSearchDTO>) multipleResult.get("content");
        assertNotNull(multipleContent);
        assertEquals(2, multipleContent.size());
        assertEquals("P001", multipleContent.get(0).getExtPatientId());
        assertEquals("P002", multipleContent.get(1).getExtPatientId());

        verify(externalPatientRepository, times(3)).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void testFetchSpecimenData() {
        String languageId = "en";
        String testCode = "TEST001";
        String sourceExt = "Y";

        List<Object[]> mockSpecimenData = new ArrayList<>();
        mockSpecimenData.add(new Object[]{"SPEC001", "Blood Specimen"});
        mockSpecimenData.add(new Object[]{"SPEC002", "Urine Specimen"});
        mockSpecimenData.add(new Object[]{"SPEC003", "Tissue Specimen"});

        when(smFunctionControlRepository.findSourceExt()).thenReturn(sourceExt);

        when(specimenTypeCodeRepository.getSpecimenTypeCodeAndDesc(languageId, sourceExt, testCode))
                .thenReturn(mockSpecimenData);

        List<Map<String, String>> result = externalPatientService.fetchSpecimenData(languageId, testCode);

        assertNotNull(result);
        assertEquals(3, result.size());

        Map<String, String> firstSpecimen = result.get(0);
        assertEquals("SPEC001", firstSpecimen.get("specimenTypeCode"));
        assertEquals("Blood Specimen", firstSpecimen.get("specimenDesc"));

        Map<String, String> secondSpecimen = result.get(1);
        assertEquals("SPEC002", secondSpecimen.get("specimenTypeCode"));
        assertEquals("Urine Specimen", secondSpecimen.get("specimenDesc"));

        Map<String, String> thirdSpecimen = result.get(2);
        assertEquals("SPEC003", thirdSpecimen.get("specimenTypeCode"));
        assertEquals("Tissue Specimen", thirdSpecimen.get("specimenDesc"));

        verify(smFunctionControlRepository).findSourceExt();
        verify(specimenTypeCodeRepository).getSpecimenTypeCodeAndDesc(languageId, sourceExt, testCode);

        when(specimenTypeCodeRepository.getSpecimenTypeCodeAndDesc(languageId, sourceExt, testCode))
                .thenReturn(Collections.emptyList());

        List<Map<String, String>> emptyResult = externalPatientService.fetchSpecimenData(languageId, testCode);
        assertNotNull(emptyResult);
        assertTrue(emptyResult.isEmpty());

        when(smFunctionControlRepository.findSourceExt()).thenReturn(null);

        List<Map<String, String>> resultWithNullSourceExt = externalPatientService.fetchSpecimenData(languageId, testCode);
        assertNotNull(resultWithNullSourceExt);
        assertTrue(resultWithNullSourceExt.isEmpty());

        verify(specimenTypeCodeRepository).getSpecimenTypeCodeAndDesc(languageId, "N", testCode);
    }

     @Test
     void testGetPersonDetailsNotFound() {
         when(externalPatientRepository.findByPersonId(anyString())).thenReturn(Optional.empty());

         Map<String, Object> result = externalPatientService.getPersonDetails("1", "en");

         assertNotNull(result);
         assertTrue(result.containsKey("GeneralDetails"));
         assertTrue(result.containsKey("ContactDetails"));
         assertTrue(result.containsKey("NextOfKinDetails"));
         verify(externalPatientRepository, times(1)).findByPersonId(anyString());
     }

     @Test
     void testGetPhysicianDetails() {
         String facilityId = "F001";
         String orderedFacilityId = "OF001";
         String parameterFacilityId = "PF001";
         String languageId = "en";
         String sourceType = "W";
         String sourceCode = "SC001";
         String episodeType = "ET001";

         List<Object[]> mockPhysicianData = new ArrayList<>();
         mockPhysicianData.add(new Object[]{"PHY001", "Dr. John Smith", "Dr. John Smith - Cardiologist"});
         mockPhysicianData.add(new Object[]{"PHY002", "Dr. Sarah Johnson", "Dr. Sarah Johnson - Neurologist"});
         mockPhysicianData.add(new Object[]{"PHY003", "Dr. Michael Brown", "Dr. Michael Brown - Pediatrician"});

         when(opClinicRepository.findPhysRequired(orderedFacilityId, parameterFacilityId, sourceCode))
                 .thenReturn("Y");
         when(rlParamRepository.findRlParamDetails()).thenReturn("N");

         when(consultDescriptionRepository.findPhysiciansforSourceTypeWC(
                 facilityId, parameterFacilityId, languageId, sourceType, sourceCode, "Y", "N", episodeType, orderedFacilityId))
                 .thenReturn(mockPhysicianData);

         List<Map<String, Object>> result = externalPatientService.getPhysicianDetails(
                 facilityId, orderedFacilityId, parameterFacilityId, languageId, sourceType, sourceCode, episodeType
         );

         assertNotNull(result);
         assertEquals(3, result.size());

         Map<String, Object> firstPhysician = result.get(0);
         assertEquals("PHY001", firstPhysician.get("physicianId"));
         assertEquals("Dr. John Smith", firstPhysician.get("shortName"));
         assertEquals("Dr. John Smith - Cardiologist", firstPhysician.get("longName"));

         Map<String, Object> secondPhysician = result.get(1);
         assertEquals("PHY002", secondPhysician.get("physicianId"));
         assertEquals("Dr. Sarah Johnson", secondPhysician.get("shortName"));
         assertEquals("Dr. Sarah Johnson - Neurologist", secondPhysician.get("longName"));

         Map<String, Object> thirdPhysician = result.get(2);
         assertEquals("PHY003", thirdPhysician.get("physicianId"));
         assertEquals("Dr. Michael Brown", thirdPhysician.get("shortName"));
         assertEquals("Dr. Michael Brown - Pediatrician", thirdPhysician.get("longName"));

         verify(opClinicRepository).findPhysRequired(orderedFacilityId, parameterFacilityId, sourceCode);
         verify(rlParamRepository).findRlParamDetails();
         verify(consultDescriptionRepository).findPhysiciansforSourceTypeWC(
                 facilityId, parameterFacilityId, languageId, sourceType, sourceCode, "Y", "N", episodeType, orderedFacilityId
         );

         String sourceTypeC = "C";
         when(consultDescriptionRepository.findPhysiciansforSourceTypeWC(
                 facilityId, parameterFacilityId, languageId, sourceTypeC, sourceCode, "Y", "N", episodeType, orderedFacilityId))
                 .thenReturn(mockPhysicianData);

         List<Map<String, Object>> resultForSourceTypeC = externalPatientService.getPhysicianDetails(
                 facilityId, orderedFacilityId, parameterFacilityId, languageId, sourceTypeC, sourceCode, episodeType
         );

         assertNotNull(resultForSourceTypeC);
         assertEquals(3, resultForSourceTypeC.size());

         String otherSourceType = "E";
         when(consultDescriptionRepository.fetchPhysicianDetails(
                 facilityId, parameterFacilityId, languageId, otherSourceType, sourceCode, "Y", "N", episodeType, orderedFacilityId))
                 .thenReturn(mockPhysicianData);

         List<Map<String, Object>> resultForOtherSourceType = externalPatientService.getPhysicianDetails(
                 facilityId, orderedFacilityId, parameterFacilityId, languageId, otherSourceType, sourceCode, episodeType
         );

         assertNotNull(resultForOtherSourceType);
         assertEquals(3, resultForOtherSourceType.size());

         when(opClinicRepository.findPhysRequired(orderedFacilityId, parameterFacilityId, sourceCode))
                 .thenReturn(null);

         List<Map<String, Object>> resultWithNullPhysRequired = externalPatientService.getPhysicianDetails(
                 facilityId, orderedFacilityId, parameterFacilityId, languageId, sourceType, sourceCode, episodeType
         );

         assertNotNull(resultWithNullPhysRequired);
         verify(consultDescriptionRepository).findPhysiciansforSourceTypeWC(
                 facilityId, parameterFacilityId, languageId, sourceType, sourceCode, "N", "N", episodeType, orderedFacilityId
         );

         when(rlParamRepository.findRlParamDetails()).thenReturn(null);

         List<Map<String, Object>> resultWithNullNdHmcYn = externalPatientService.getPhysicianDetails(
                 facilityId, orderedFacilityId, parameterFacilityId, languageId, sourceType, sourceCode, episodeType
         );

         assertNotNull(resultWithNullNdHmcYn);
         verify(consultDescriptionRepository).findPhysiciansforSourceTypeWC(
                 facilityId, parameterFacilityId, languageId, sourceType, sourceCode, "Y", "N", episodeType, orderedFacilityId
         );
     }

     @Test
     void testValidateInputs() {
         assertDoesNotThrow(() ->
                 externalPatientService.getSourceCodeAndDescription("I", "F001", "en")
         );

         IllegalArgumentException e1 = assertThrows(IllegalArgumentException.class, () ->
                 externalPatientService.getSourceCodeAndDescription(null, "F001", "en")
         );
         assertEquals("Episode type must not be null or empty.", e1.getMessage());

         IllegalArgumentException e2 = assertThrows(IllegalArgumentException.class, () ->
                 externalPatientService.getSourceCodeAndDescription("", "F001", "en")
         );
         assertEquals("Episode type must not be null or empty.", e2.getMessage());

         IllegalArgumentException e3 = assertThrows(IllegalArgumentException.class, () ->
                 externalPatientService.getSourceCodeAndDescription("I", null, "en")
         );
         assertEquals("Facility ID must not be null or empty.", e3.getMessage());

         IllegalArgumentException e4 = assertThrows(IllegalArgumentException.class, () ->
                 externalPatientService.getSourceCodeAndDescription("I", "", "en")
         );
         assertEquals("Facility ID must not be null or empty.", e4.getMessage());

         IllegalArgumentException e5 = assertThrows(IllegalArgumentException.class, () ->
                 externalPatientService.getSourceCodeAndDescription("I", "F001", null)
         );
         assertEquals("Language ID must not be null or empty.", e5.getMessage());

         IllegalArgumentException e6 = assertThrows(IllegalArgumentException.class, () ->
                 externalPatientService.getSourceCodeAndDescription("I", "F001", "")
         );
         assertEquals("Language ID must not be null or empty.", e6.getMessage());

         IllegalArgumentException e7 = assertThrows(IllegalArgumentException.class, () ->
                 externalPatientService.getSourceCodeAndDescription(null, null, null)
         );
         assertEquals("Episode type must not be null or empty.", e7.getMessage());

         verify(ipNursingUnitLangRepository, times(1)).getSourceCodeAndDescription(
                 anyString(), anyString(), anyString(), anyString()
         );
     }

     @Test
     void testDetermineSourceType() {
         String facilityId = "F001";
         String languageId = "en";

         String episodeTypeI = "I";
         when(ipNursingUnitLangRepository.getSourceCodeAndDescription(
                 episodeTypeI, facilityId, languageId, "W"))
                 .thenReturn(Collections.emptyList());

         assertDoesNotThrow(() ->
                 externalPatientService.getSourceCodeAndDescription(episodeTypeI, facilityId, languageId)
         );

         String episodeTypeO = "O";
         when(ipNursingUnitLangRepository.getSourceCodeAndDescription(
                 episodeTypeO, facilityId, languageId, "C"))
                 .thenReturn(Collections.emptyList());

         assertDoesNotThrow(() ->
                 externalPatientService.getSourceCodeAndDescription(episodeTypeO, facilityId, languageId)
         );

         String episodeTypeH = "H";
         when(ipNursingUnitLangRepository.getSourceCodeAndDescription(
                 episodeTypeH, facilityId, languageId, "E"))
                 .thenReturn(Collections.emptyList());

         assertDoesNotThrow(() ->
                 externalPatientService.getSourceCodeAndDescription(episodeTypeH, facilityId, languageId)
         );

         String episodeTypeR = "R";
         when(ipNursingUnitLangRepository.getSourceCodeAndDescription(
                 episodeTypeR, facilityId, languageId, "E"))
                 .thenReturn(Collections.emptyList());

         assertDoesNotThrow(() ->
                 externalPatientService.getSourceCodeAndDescription(episodeTypeR, facilityId, languageId)
         );

         String invalidEpisodeType = "X";
         InvalidEpisodeTypeException exception = assertThrows(InvalidEpisodeTypeException.class, () ->
                 externalPatientService.getSourceCodeAndDescription(invalidEpisodeType, facilityId, languageId)
         );
         assertEquals("Invalid episode type: X", exception.getMessage());

         String episodeTypeLowerI = "i";
         when(ipNursingUnitLangRepository.getSourceCodeAndDescription(
                 episodeTypeLowerI, facilityId, languageId, "W"))
                 .thenReturn(Collections.emptyList());

         assertDoesNotThrow(() ->
                 externalPatientService.getSourceCodeAndDescription(episodeTypeLowerI, facilityId, languageId)
         );

         String episodeTypeLowerO = "o";
         when(ipNursingUnitLangRepository.getSourceCodeAndDescription(
                 episodeTypeLowerO, facilityId, languageId, "C"))
                 .thenReturn(Collections.emptyList());

         assertDoesNotThrow(() ->
                 externalPatientService.getSourceCodeAndDescription(episodeTypeLowerO, facilityId, languageId)
         );

         String episodeTypeLowerH = "h";
         when(ipNursingUnitLangRepository.getSourceCodeAndDescription(
                 episodeTypeLowerH, facilityId, languageId, "E"))
                 .thenReturn(Collections.emptyList());

         assertDoesNotThrow(() ->
                 externalPatientService.getSourceCodeAndDescription(episodeTypeLowerH, facilityId, languageId)
         );

         String episodeTypeLowerR = "r";
         when(ipNursingUnitLangRepository.getSourceCodeAndDescription(
                 episodeTypeLowerR, facilityId, languageId, "E"))
                 .thenReturn(Collections.emptyList());

         assertDoesNotThrow(() ->
                 externalPatientService.getSourceCodeAndDescription(episodeTypeLowerR, facilityId, languageId)
         );

         String specialCharEpisodeType = "I@";
         InvalidEpisodeTypeException specialCharException = assertThrows(InvalidEpisodeTypeException.class, () ->
                 externalPatientService.getSourceCodeAndDescription(specialCharEpisodeType, facilityId, languageId)
         );
         assertEquals("Invalid episode type: I@", specialCharException.getMessage());

         String numericEpisodeType = "1";
         InvalidEpisodeTypeException numericException = assertThrows(InvalidEpisodeTypeException.class, () ->
                 externalPatientService.getSourceCodeAndDescription(numericEpisodeType, facilityId, languageId)
         );
         assertEquals("Invalid episode type: 1", numericException.getMessage());

         verify(ipNursingUnitLangRepository, times(8)).getSourceCodeAndDescription(
                 anyString(), anyString(), anyString(), anyString()
         );
         verifyNoMoreInteractions(ipNursingUnitLangRepository);
     }

     @Test
     void testGetPersonDetails() throws IOException, InterruptedException {
         ReflectionTestUtils.setField(externalPatientService, "apiEndpoints", apiEndpoints);

         String personId = "PERSON_001";
         String languageId = "en";

         ExternalPatient mockPerson = new ExternalPatient();
         mockPerson.setPersonId(personId);
         mockPerson.setPersonName("John Doe");
         mockPerson.setPersonNameLocLang("John Doe Local");
         mockPerson.setSex("M");
         mockPerson.setDateOfBirth(new Date());
         mockPerson.setRefSourceCode("REF_001");
         mockPerson.setPerCatCode("CAT_001");
         mockPerson.setRaceCode("RACE_001");
         mockPerson.setNationalityCode("US");
         mockPerson.setRelgnCode("REL_001");
         mockPerson.setEthnicGrpCode("ETH_001");
         mockPerson.setMarStatusCode("MAR_001");
         mockPerson.setLanguageId("en");
         mockPerson.setActiveYn("Y");
         mockPerson.setSuspendYn("N");
         mockPerson.setInactActRemarks("Active patient");
         mockPerson.setStatusRemarks("Normal status");

         Timestamp addedDate = Timestamp.valueOf("2024-01-01 10:00:00.000");
         Timestamp modifiedDate = Timestamp.valueOf("2024-01-02 11:00:00.000");
         mockPerson.setAddedDate(addedDate);
         mockPerson.setModifiedDate(modifiedDate);

         mockPerson.setAddedFacilityId("FACILITY_001");
         mockPerson.setModifiedFacilityId("FACILITY_002");
         mockPerson.setRegionCode("REG_001");
         mockPerson.setResTownCode("TOWN_001");
         mockPerson.setResAreaCode("AREA_001");

         when(externalPatientRepository.findByPersonId(personId))
                 .thenReturn(Optional.of(mockPerson));

         PersonAddress mockAddress = new PersonAddress();
         mockAddress.setPersonId(personId);
         mockAddress.setPostal1Code("POSTAL_001");
         mockAddress.setCountry1Code("US");
         mockAddress.setResArea2Code("AREA_002");
         mockAddress.setResTown2Code("TOWN_002");
         mockAddress.setRegion2Code("REG_002");
         mockAddress.setPostal2Code("POSTAL_002");
         mockAddress.setCountry2Code("CA");

         when(personAddressRepository.findByPersonId(personId))
                 .thenReturn(Optional.of(mockAddress));

         PersonContact mockContact = new PersonContact();
         mockContact.setPersonId(personId);
         mockContact.setContact3ResAreaCode("AREA_003");
         mockContact.setContact3ResTownCode("TOWN_003");
         mockContact.setContact3ResRegionCode("REG_003");
         mockContact.setCountry3Code("UK");
         mockContact.setPostal3Code("POSTAL_003");
         mockContact.setContact1Relation("REL_001");
         mockContact.setContact1ResAreaCode("AREA_004");
         mockContact.setContact1ResTownCode("TOWN_004");
         mockContact.setContact1ResRegionCode("REG_004");
         mockContact.setPostal1Code("POSTAL_004");
         mockContact.setCountry1Code("AU");

         when(personContactRepository.findByPersonId(personId))
                 .thenReturn(Optional.of(mockContact));

         when(apiEndpoints.getFacility()).thenReturn("http://facility-service:8080/");

         when(apiService.makeApiCallForGet(anyString())).thenAnswer(invocation -> {
             String url = invocation.getArgument(0);
             HttpResponse<String> mockResponse = mock(HttpResponse.class);
             when(mockResponse.statusCode()).thenReturn(200);

             if (url.contains("facility-name/FACILITY_001")) {
                 when(mockResponse.body()).thenReturn("Main Hospital");
             } else if (url.contains("facility-name/FACILITY_002")) {
                 when(mockResponse.body()).thenReturn("Secondary Hospital");
             } else {
                 when(mockResponse.body()).thenReturn("Unknown Facility");
             }

             return mockResponse;
         });

         when(descriptionRepository.findReferralDescription("REF_001", languageId))
                 .thenReturn("Referral Description");
         when(descriptionRepository.findPatientCategoryDescription("CAT_001", languageId))
                 .thenReturn("Patient Category Description");
         when(descriptionRepository.findRaceDescription("RACE_001", languageId))
                 .thenReturn("Race Description");
         when(descriptionRepository.findReligionDescription("REL_001", languageId))
                 .thenReturn("Religion Description");
         when(descriptionRepository.findEthinicGroupDescription("ETH_001", languageId))
                 .thenReturn("Ethnic Group Description");
         when(descriptionRepository.findMaritalStatusDescription("MAR_001", languageId))
                 .thenReturn("Marital Status Description");
         when(descriptionRepository.findLanguageDescription("en", languageId))
                 .thenReturn("English");
         when(descriptionRepository.findAreaDescription("AREA_001", languageId))
                 .thenReturn("Area 1 Description");
         when(descriptionRepository.findTownDescription("TOWN_001", languageId))
                 .thenReturn("Town 1 Description");
         when(descriptionRepository.findRegionDescription("REG_001", languageId))
                 .thenReturn("Region 1 Description");
         when(descriptionRepository.findPostalDescription("POSTAL_001", languageId))
                 .thenReturn("Postal 1 Description");
         when(descriptionRepository.findCountryDescription("US", languageId))
                 .thenReturn("United States");
         when(descriptionRepository.findAreaDescription("AREA_002", languageId))
                 .thenReturn("Area 2 Description");
         when(descriptionRepository.findTownDescription("TOWN_002", languageId))
                 .thenReturn("Town 2 Description");
         when(descriptionRepository.findRegionDescription("REG_002", languageId))
                 .thenReturn("Region 2 Description");
         when(descriptionRepository.findPostalDescription("POSTAL_002", languageId))
                 .thenReturn("Postal 2 Description");
         when(descriptionRepository.findCountryDescription("CA", languageId))
                 .thenReturn("Canada");
         when(descriptionRepository.findAreaDescription("AREA_003", languageId))
                 .thenReturn("Area 3 Description");
         when(descriptionRepository.findTownDescription("TOWN_003", languageId))
                 .thenReturn("Town 3 Description");
         when(descriptionRepository.findRegionDescription("REG_003", languageId))
                 .thenReturn("Region 3 Description");
         when(descriptionRepository.findCountryDescription("UK", languageId))
                 .thenReturn("United Kingdom");
         when(descriptionRepository.findPostalDescription("POSTAL_003", languageId))
                 .thenReturn("Postal 3 Description");
         when(descriptionRepository.findRelationDescription("REL_001", languageId))
                 .thenReturn("Spouse");
         when(descriptionRepository.findAreaDescription("AREA_004", languageId))
                 .thenReturn("Area 4 Description");
         when(descriptionRepository.findTownDescription("TOWN_004", languageId))
                 .thenReturn("Town 4 Description");
         when(descriptionRepository.findRegionDescription("REG_004", languageId))
                 .thenReturn("Region 4 Description");
         when(descriptionRepository.findPostalDescription("POSTAL_004", languageId))
                 .thenReturn("Postal 4 Description");
         when(descriptionRepository.findCountryDescription("AU", languageId))
                 .thenReturn("Australia");

         when(patientCountryAndLanguageRepository.findLongDescriptionByCountryCodeAndLanguageId("US", languageId))
                 .thenReturn("American");

         when(patientService.calculateAndDisplayAge(any(Date.class))).thenReturn("25 years");

         Map<String, Object> result = externalPatientService.getPersonDetails(personId, languageId);

         assertNotNull(result);
         assertEquals(3, result.size());
         assertTrue(result.containsKey("GeneralDetails"));
         assertTrue(result.containsKey("ContactDetails"));
         assertTrue(result.containsKey("NextOfKinDetails"));

         ExternalPatientFetchDTO generalDetails = (ExternalPatientFetchDTO) result.get("GeneralDetails");
         assertNotNull(generalDetails);
         assertEquals(personId, generalDetails.getPersonId());
         assertEquals("John Doe", generalDetails.getPersonName());
         assertEquals("John Doe Local", generalDetails.getPersonNameLocLang());
         assertEquals("M", generalDetails.getSex());
         assertEquals("25 years", generalDetails.getAge());
         assertEquals("REF_001", generalDetails.getRefSourceCode());
         assertEquals("Referral Description", generalDetails.getRefSourceDesc());
         assertEquals("CAT_001", generalDetails.getPerCatCode());
         assertEquals("Patient Category Description", generalDetails.getPerCatDesc());
         assertEquals("RACE_001", generalDetails.getRaceCode());
         assertEquals("Race Description", generalDetails.getRaceDesc());
         assertEquals("US", generalDetails.getNationalityCode());
         assertEquals("American", generalDetails.getNationalityDesc());
         assertEquals("REL_001", generalDetails.getRelgnCode());
         assertEquals("Religion Description", generalDetails.getReligionDesc());
         assertEquals("ETH_001", generalDetails.getEthnicGrpCode());
         assertEquals("Ethnic Group Description", generalDetails.getEthnicGrpDesc());
         assertEquals("MAR_001", generalDetails.getMarStatusCode());
         assertEquals("Marital Status Description", generalDetails.getMarStatusDesc());
         assertEquals("en", generalDetails.getLanguageId());
         assertEquals("English", generalDetails.getLanguageDesc());
         assertEquals("A", generalDetails.getNdStatus()); // Active status
         assertEquals("A", generalDetails.getNdStatus1());
         assertEquals("Normal status", generalDetails.getNdRemarks()); // Not inactive, so uses statusRemarks

         PersonAddressFetchDTO contactDetails = (PersonAddressFetchDTO) result.get("ContactDetails");
         assertNotNull(contactDetails);
         assertEquals("REG_001", contactDetails.getRegionCode());
         assertEquals("Region 1 Description", contactDetails.getRegionDesc());
         assertEquals("TOWN_001", contactDetails.getResTownCode());
         assertEquals("Town 1 Description", contactDetails.getResTownDesc());
         assertEquals("AREA_001", contactDetails.getResAreaCode());
         assertEquals("Area 1 Description", contactDetails.getResAreaDesc());
         assertEquals("POSTAL_001", contactDetails.getPostal1Code());
         assertEquals("Postal 1 Description", contactDetails.getPostal1Desc());
         assertEquals("US", contactDetails.getCountry1Code());
         assertEquals("United States", contactDetails.getCountry1Desc());
         assertEquals("AREA_002", contactDetails.getResArea2Code());
         assertEquals("Area 2 Description", contactDetails.getResArea2Desc());
         assertEquals("TOWN_002", contactDetails.getResTown2Code());
         assertEquals("Town 2 Description", contactDetails.getResTown2Desc());
         assertEquals("REG_002", contactDetails.getRegion2Code());
         assertEquals("Region 2 Description", contactDetails.getRegion2Desc());
         assertEquals("POSTAL_002", contactDetails.getPostal2Code());
         assertEquals("Postal 2 Description", contactDetails.getPostal2Desc());
         assertEquals("CA", contactDetails.getCountry2Code());
         assertEquals("Canada", contactDetails.getCountry2Desc());

         PersonContactFetchDTO nextOfKinDetails = (PersonContactFetchDTO) result.get("NextOfKinDetails");
         assertNotNull(nextOfKinDetails);
         assertEquals("AREA_003", nextOfKinDetails.getContact3ResAreaCode());
         assertEquals("Area 3 Description", nextOfKinDetails.getContact3ResAreaDesc());
         assertEquals("TOWN_003", nextOfKinDetails.getContact3ResTownCode());
         assertEquals("Town 3 Description", nextOfKinDetails.getContact3ResTownDesc());
         assertEquals("REG_003", nextOfKinDetails.getContact3ResRegionCode());
         assertEquals("Region 3 Description", nextOfKinDetails.getContact3ResRegionDesc());
         assertEquals("UK", nextOfKinDetails.getCountry3Code());
         assertEquals("United Kingdom", nextOfKinDetails.getCountry3Desc());
         assertEquals("POSTAL_003", nextOfKinDetails.getPostal3Code());
         assertEquals("Postal 3 Description", nextOfKinDetails.getPostal3Desc());
         assertEquals("REL_001", nextOfKinDetails.getContact1Relation());
         assertEquals("Spouse", nextOfKinDetails.getContact1RelationDesc());
         assertEquals("AREA_004", nextOfKinDetails.getContact1ResAreaCode());
         assertEquals("Area 4 Description", nextOfKinDetails.getContact1ResAreaDesc());
         assertEquals("TOWN_004", nextOfKinDetails.getContact1ResTownCode());
         assertEquals("Town 4 Description", nextOfKinDetails.getContact1ResTownDesc());
         assertEquals("REG_004", nextOfKinDetails.getContact1ResRegionCode());
         assertEquals("Region 4 Description", nextOfKinDetails.getContact1ResRegionDesc());
         assertEquals("POSTAL_004", nextOfKinDetails.getPostal1Code());
         assertEquals("Postal 4 Description", nextOfKinDetails.getPostal1Desc());
         assertEquals("AU", nextOfKinDetails.getCountry1Code());
         assertEquals("Australia", nextOfKinDetails.getCountry1Desc());

         verify(externalPatientRepository, times(1)).findByPersonId(personId);
         verify(personAddressRepository, times(1)).findByPersonId(personId);
         verify(personContactRepository, times(1)).findByPersonId(personId);
         verify(apiService, times(2)).makeApiCallForGet(anyString()); // Two facility name calls
         verify(patientService, times(1)).calculateAndDisplayAge(any(Date.class));
         verify(descriptionRepository, times(1)).findReferralDescription(anyString(), anyString());
         verify(descriptionRepository, times(1)).findPatientCategoryDescription(anyString(), anyString());
         verify(descriptionRepository, times(1)).findRaceDescription(anyString(), anyString());
         verify(descriptionRepository, times(1)).findReligionDescription(anyString(), anyString());
         verify(descriptionRepository, times(1)).findEthinicGroupDescription(anyString(), anyString());
         verify(descriptionRepository, times(1)).findMaritalStatusDescription(anyString(), anyString());
         verify(descriptionRepository, times(1)).findLanguageDescription(anyString(), anyString());
         verify(descriptionRepository, times(4)).findAreaDescription(anyString(), anyString());
         verify(descriptionRepository, times(4)).findTownDescription(anyString(), anyString());
         verify(descriptionRepository, times(4)).findRegionDescription(anyString(), anyString());
         verify(descriptionRepository, times(4)).findPostalDescription(anyString(), anyString());
         verify(descriptionRepository, times(4)).findCountryDescription(anyString(), anyString());
         verify(descriptionRepository, times(1)).findRelationDescription(anyString(), anyString());
         verify(patientCountryAndLanguageRepository, times(1)).findLongDescriptionByCountryCodeAndLanguageId(anyString(), anyString());

     }

    @Test
    void testGetReferralPatientDetails() throws IOException, InterruptedException {
        // Arrange
        String patientId = "PAT001";
        String languageId = "en";
        String sourceType = "REF";
        String facilityId = "FAC001";
        String applicationVersion = "1.0";
        String specimenNumber = "SPEC001";
        String sectionCode = "SEC001";

        // Mock referral patient details
        List<Map<String, Object>> referralPatientList = List.of(Map.of(
                "short_name", "John Doe",
                "SEX", "M",
                "DATE_OF_BIRTH", new Date(90, 0, 15), // January 15, 1990
                "ref", "R",
                "REF_SOURCE_CODE", "SRC001",
                "ACTUAL_PATIENT_ID", "ACT001",
                "NATIONALITY_CODE", "USA"
        ));

        // Mock API responses
        HttpResponse<String> orderURLResponse = mock(HttpResponse.class);
        when(orderURLResponse.body()).thenReturn("{\"collectionDateTime\":\"2024-01-15T10:00:00\",\"receivedDateTime\":\"2024-01-15T11:00:00\",\"registerDateTime\":\"2024-01-15T12:00:00\"}");

        HttpResponse<String> episodeTypeResponse = mock(HttpResponse.class);
        when(episodeTypeResponse.body()).thenReturn("Referral Episode");

        HttpResponse<String> sourceTypeResponse = mock(HttpResponse.class);
        when(sourceTypeResponse.body()).thenReturn("External Referral");

        HttpResponse<String> facilityResponse = mock(HttpResponse.class);
        when(facilityResponse.body()).thenReturn("City General Hospital");

        HttpResponse<String> orderTypeCodeResponse = mock(HttpResponse.class);
        when(orderTypeCodeResponse.body()).thenReturn("{\"orderTypeCode\":\"OTC001\"}");

        HttpResponse<String> sourceDescriptionResponse = mock(HttpResponse.class);
        when(sourceDescriptionResponse.body()).thenReturn("{\"sourceDesciption\":\"External Hospital Referral\"}");

        // Mock repository calls
        when(referralPatientRepository.getReferralPatientDetails(patientId, languageId))
                .thenReturn(referralPatientList);

        // Mock API service calls
        when(apiService.makeApiCallForGet(anyString())).thenReturn(orderURLResponse)
                .thenReturn(episodeTypeResponse)
                .thenReturn(sourceTypeResponse)
                .thenReturn(facilityResponse)
                .thenReturn(orderTypeCodeResponse)
                .thenReturn(sourceDescriptionResponse);

        // Mock object mapper
        when(objectMapper.readValue(anyString(), eq(Map.class)))
                .thenReturn(Map.of("collectionDateTime", "2024-01-15T10:00:00", "receivedDateTime", "2024-01-15T11:00:00", "registerDateTime", "2024-01-15T12:00:00"))
                .thenReturn(Map.of("orderTypeCode", "OTC001"))
                .thenReturn(Map.of("sourceDesciption", "External Hospital Referral"));

        // Mock API endpoints
        when(apiEndpoints.getOrder()).thenReturn("http://order-service/");
        when(apiEndpoints.getFacility()).thenReturn("http://facility-service/");

        // Mock patient service
        when(patientService.calculateAndDisplayAge(any(Date.class))).thenReturn("34 years");

        // Mock patient country and language service
        when(patientCountryAndLanguageService.getNationality(anyString(), anyString())).thenReturn("American");

        // Manually inject apiEndpoints since it's @Autowired but not in constructor
        ReflectionTestUtils.setField(externalPatientService, "apiEndpoints", apiEndpoints);

        // Act
        Map<String, Object> result = externalPatientService.getReferralPatientDetails(
                patientId, languageId, sourceType, facilityId, applicationVersion, specimenNumber, sectionCode);

        // Assert
        assertNotNull(result);
        assertEquals(patientId, result.get("patientId"));
        assertEquals("John Doe", result.get("patientName"));
        assertEquals("M", result.get("patientSex"));
        assertEquals("R", result.get("episodeTypeShortName"));
        assertEquals("34 years", result.get("patientAge"));
        assertEquals("SRC001", result.get("sourceCode"));
        assertEquals("ACT001", result.get("referralId"));
        assertEquals("American", result.get("patientNationality"));
        assertEquals("2024-01-15T10:00:00", result.get("collectionDateTime"));
        assertEquals("2024-01-15T11:00:00", result.get("receivedDateTime"));
        assertEquals("2024-01-15T12:00:00", result.get("registerDateTime"));
        assertEquals("City General Hospital", result.get("orderingFacilityName"));
        assertEquals("External Referral", result.get("sourceType"));
        assertEquals("Referral Episode", result.get("episodeType"));
        assertEquals("OTC001", result.get("orderTypeCode"));
        assertEquals("External Hospital Referral", result.get("sourceDescription"));

        // Verify repository calls
        verify(referralPatientRepository).getReferralPatientDetails(patientId, languageId);

        // Verify API service calls
        verify(apiService, times(6)).makeApiCallForGet(anyString());

        // Verify patient service calls
        verify(patientService).calculateAndDisplayAge(any(Date.class));

        // Verify patient country and language service calls
        verify(patientCountryAndLanguageService).getNationality("USA", languageId);
    }

}
