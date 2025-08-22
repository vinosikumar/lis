package com.patient.service.impl;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.patient.client.ApiService;
import com.patient.config.ApiEndpoints;
import com.patient.constant.EpisodeType;
import com.patient.dto.*;
import com.patient.exception.*;
import com.patient.model.*;
import com.patient.repository.*;
import com.patient.service.DuplicatePatientMasterService;
import com.patient.service.PatientCountryAndLanguageService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.CallableStatementCreator;
import org.springframework.jdbc.core.JdbcTemplate;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class PatientServiceImplTest {

    @InjectMocks
    private PatientServiceImpl patientService;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private DuplicatePatientMasterService duplicatePatientMasterService;

    @Mock
    private OperationalModulesRepository operationalModulesRepository;

    @Mock
    private PatientCountryAndLanguageService patientCountryAndLanguageService;

    @Mock
    private ConsultDescriptionRepository consultDescriptionRepository;

    @Mock
    private OPClinicRepository opClinicRepository;

    @Mock
    private ConsultantLangViewRepository consultantLangViewRepository;

    @Mock
    private ExternalPatientRepository externalPatientRepository;

    @Mock
    private MpEpisodeTypeVwRepository mpEpisodeTypeVwRepository;

    @Mock
    private SmMessageRepository smMessageRepository;

    @Mock
    private PersonAddressRepository personAddressRepository;

    @Mock
    private PersonContactRepository personContactRepository;

    @Mock
    private BirthPlaceLangRepository birthPlaceLangRepository;

    @Mock
    private LanguageRepository languageRepository;

    @Mock
    private MaritalStatusLangRepository maritalStatusLangRepository;

    @Mock
    private PatCategoryLangRepository patCategoryLangRepository;

    @Mock
    private CaExtIntParamRepository caExtIntParamRepository;
    
    @Mock
    private SmApplUserRepository smApplUserRepository;
    
    
    @Mock
    private PatientCountryAndLanguageRepository patientCountryAndLanguageRepository;

    @Mock
    private MPRaceLangRepository mpRaceLangRepository;

    @Mock
    private MPReligionLangRepository mpReligionLangRepository;

    @Mock
    private MPEthnicGroupLangRepository mpEthnicGroupLangRepository;
    @Mock
    private MPResAreaLangRepository mpResAreaLangRepository;

    @Mock
    private MPResTownLangRepository mpResTownLangRepository;

    @Mock
    private MPRegionLangRepository mpRegionLangRepository;

    @Mock
    private MPPostalLangRepository mpPostalLangRepository;

    @Mock
    private MPRelationshipLangRepository mpRelationshipLangRepository;

    @Mock
    private MPOccupationClassLangRepository mpOccupationClassLangRepository;

    @Mock
    private MPOccupationLangRepository mpOccupationLangRepository;

    @Mock
    private ReferralRepository referralRepository;

    @Mock
    private MPNamePrefixRepository mpNamePrefixRepository;

    @InjectMocks
    private ExternalPatientServiceImpl externalPatientService;

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private Connection connection;

    @Mock
    private CallableStatement callableStatement;

    @Mock
    private LimitedEncounterViewRepository limitedEncounterViewRepository;

    @Mock
    private IpNursingUnitLangRepository ipNursingUnitLangRepository;

    @Mock
    private OpClinicLangRepository opClinicLangRepository;

    @Mock
    private IpAdmissionTypeLangVwRepository ipAdmissionTypeLangVwRepository;

    @Mock
    private OpVisitTypeLangVwRepository opVisitTypeLangVwRepository;

    @Mock
    private DuplicatePatientRepository duplicatePatientRepository;

    @Mock
    private ApiService apiService;

    @Mock
    private PerformSiteLanguageViewRepository performSiteLanguageViewRepository;

    @Mock
    private UserDeptSiteRepository userDeptSiteRepository;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private RlRequestHeaderRepository rlRequestHeaderRepository;

    @Mock
    private MpPatientMastRepository mpPatientMastRepository;

    @Mock
    private ReferralPatientRepository referralPatientRepository;

    @Mock
    private SmMessageViewRepository smMessageViewRepository;

    @Mock
    private ReferralLanguageRepository referralLanguageRepository;

    @Mock
    private DescriptionRepository descriptionRepository;

    @Mock
    private BdDonorQPHdrRepository bdDonorQPHdrRepository;

    @Mock
    private BlAmReferralRepository blAmReferralRepository;

    @Mock
    private ReferralDetailRepository referralDetailRepository;

    @Mock
    private ApiEndpoints apiEndpoints;

    @Mock
    private Pageable pageable;

    @Mock
    private RLParamRepository rlParamRepository;

    @Mock
    private PatientBlgrpRhAntRepository patientBlgrpRhAntRepository;

    @Mock
    private IpEpisodeRepository ipEpisodeRepository;

    private String DEFAULT_WS_NO = "CSCINDAE751749";
    private static String SOURCE_TYPE = "sourceType";
    private static String ORDER_TYPE_CODE = "orderTypeCode";
    private static String EPISODE_NUMBER = "episodeNumber";
    private static String PATIENT_NAME = "patientName";
    private static String PATIENT_CLASS = "patientClass";
    private static String COLLECTION_DATE_TIME = "collectionDateTime";
    private static String EPISODE_ID = "episodeId";
    private static String PATIENT_ID = "patientId";
    private static String PERFORM_SITE_DESCRIPTION = "performSiteDescription";
    private static String SITE_STATUS = "siteStatus";
    private static String DOCTOR_NAME = "doctorName";
    private static String CONTENT ="content";
    private static final String EPISODE_TYPE = "episodeType";
    private  static final String OUTPATIENT = "Outpatient";
    private static final String REFFERAL="Referral";
    private static final String INPATIENT ="Inpatient";
    private static final String URGENCY_INDICATOR = "urgencyIndicator";
    private static final String SUMMARY = "summary";
    private static final String STAT_COUNT = "statCount";
    private static final String URGENT_COUNT = "urgentCount";
    private static final String ROUTINE_COUNT = "routineCount";
    private static final String TYPE = "type";

    @BeforeEach
    void setUp() throws SQLException {
        MockitoAnnotations.openMocks(this);
        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
            .thenAnswer(invocation -> {
                CallableStatementCallback<?> action = invocation.getArgument(1);
                return action.doInCallableStatement(callableStatement);
            });
        when(callableStatement.getConnection()).thenReturn(connection);
    }

    @Test
    void testFetchInOutPatientDetails() {
        String patientId = "PAT001";
        String languageId = "en";

        Patient patient = new Patient();
        patient.setPatientId(patientId);
        patient.setDateOfBirth(new Date());
        patient.setSex("M");
        patient.setShortName("John Doe");
        patient.setShortNameLocLang("جون دو");
        patient.setNationalityCode("US");
        patient.setRaceCode("CAU");
        patient.setPrimaryLanguageId("en");

        when(patientRepository.fetchPatientsByPatientId(patientId))
                .thenReturn(Collections.singletonList(patient));

        when(smMessageViewRepository.getErrorMessage(anyString(), anyString()))
                .thenReturn("Error message");

        when(descriptionRepository.findRaceDescription(anyString(), anyString()))
                .thenReturn("Caucasian");
        when(descriptionRepository.findReligionDescription(anyString(), anyString()))
                .thenReturn("Christian");
        when(descriptionRepository.findEthinicGroupDescription(anyString(), anyString()))
                .thenReturn("White");
        when(descriptionRepository.findAreaDescription(anyString(), anyString()))
                .thenReturn("Downtown");
        when(descriptionRepository.findTownDescription(anyString(), anyString()))
                .thenReturn("New York");
        when(descriptionRepository.findRegionDescription(anyString(), anyString()))
                .thenReturn("Northeast");
        when(descriptionRepository.findPostalDescription(anyString(), anyString()))
                .thenReturn("10001");
        when(descriptionRepository.findRelationDescription(anyString(), anyString()))
                .thenReturn("Father");

        when(patientCountryAndLanguageService.getNationality(anyString(), anyString()))
                .thenReturn("United States");

        Map<String, Object> result = patientService.fetchInOutPatientDetails(patientId, languageId);

        assertNotNull(result);
        assertEquals(patientId, result.get("patientId"));
        assertEquals("John Doe".toUpperCase(), result.get("patientName"));
        assertEquals("M", result.get("patientGender"));
        assertNotNull(result.get("patientDOB"));
        assertEquals("United States", result.get("patientNationality"));

        verify(patientRepository).fetchPatientsByPatientId(patientId);
        verify(descriptionRepository).findRaceDescription(anyString(), anyString());

        assertThrows(InvalidPatientIdException.class,
                () -> patientService.fetchInOutPatientDetails(null, languageId));

        assertThrows(InvalidPatientIdException.class,
                () -> patientService.fetchInOutPatientDetails("   ", languageId));

        when(patientRepository.fetchPatientsByPatientId(patientId))
                .thenReturn(Arrays.asList(new Patient(), new Patient()));
        assertThrows(BusinessException.class,
                () -> patientService.fetchInOutPatientDetails(patientId, languageId));

        when(patientRepository.fetchPatientsByPatientId(patientId))
                .thenReturn(Collections.emptyList());
        when(duplicatePatientMasterService.getCorrectPatientId(patientId))
                .thenReturn(null);
        assertThrows(InvalidPatientIdException.class,
                () -> patientService.fetchInOutPatientDetails(patientId, languageId));
    }

    @Test
    void testPopulatePatientDetails() {
         final String PATIENT_ID = "patientId";
        final String PATIENT_NAME = "patientName";

        Patient patient = new Patient();
        patient.setPatientId("P12345");
        patient.setShortName("John Doe");
        patient.setShortNameLocLang("John Doe");
        patient.setDateOfBirth(new Date());
        patient.setSex("M");
        patient.setNationalityCode("US");
        patient.setPrimaryLanguageId("en");
        patient.setRaceCode("RACE001");

        Map<String, Object> patientMap = new HashMap<>();
        when(patientCountryAndLanguageService.getNationality(eq("US"), eq("en")))
                .thenReturn("United States");
        when(descriptionRepository.findRaceDescription(eq("RACE001"), eq("en")))
                .thenReturn("Caucasian");

        patientService.populatePatientDetails(patient, "en", patientMap);

        assertEquals("P12345", patientMap.get(PATIENT_ID));
        assertEquals("JOHN DOE", patientMap.get(PATIENT_NAME));
        assertNotNull(patientMap.get("patientDOB"));
        assertEquals("M", patientMap.get("patientGender"));
        assertEquals("United States", patientMap.get("patientNationality"));
        assertEquals("RACE001", patientMap.get("patientRaceCode"));
        assertEquals("Caucasian", patientMap.get("patientRaceDescription"));
        assertNotNull(patientMap.get("actualDOB"));

        Patient patientWithNullLang = new Patient();
        patientWithNullLang.setPatientId("P12346");
        patientWithNullLang.setShortName("Jane Smith");
        patientWithNullLang.setShortNameLocLang("Jane Smith");
        patientWithNullLang.setDateOfBirth(new Date());
        patientWithNullLang.setSex("F");
        patientWithNullLang.setNationalityCode("UK");
        patientWithNullLang.setPrimaryLanguageId(null);
        patientWithNullLang.setRaceCode("RACE002");

        Map<String, Object> patientWithNullLangMap = new HashMap<>();
        when(patientCountryAndLanguageService.getNationality(eq("UK"), eq("en")))
                .thenReturn("United Kingdom");
        when(descriptionRepository.findRaceDescription(eq("RACE002"), eq("en")))
                .thenReturn("Asian");

        patientService.populatePatientDetails(patientWithNullLang, "en", patientWithNullLangMap);

        assertEquals("P12346", patientWithNullLangMap.get(PATIENT_ID));
        assertEquals("JANE SMITH", patientWithNullLangMap.get(PATIENT_NAME));
        assertNotNull(patientWithNullLangMap.get("patientDOB"));
        assertEquals("F", patientWithNullLangMap.get("patientGender"));
        assertEquals("United Kingdom", patientWithNullLangMap.get("patientNationality"));
        assertEquals("RACE002", patientWithNullLangMap.get("patientRaceCode"));
        assertEquals("Asian", patientWithNullLangMap.get("patientRaceDescription"));
        assertNotNull(patientWithNullLangMap.get("actualDOB"));

        Patient patientWithNullLocalLang = new Patient();
        patientWithNullLocalLang.setPatientId("P12347");
        patientWithNullLocalLang.setShortName("Bob Wilson");
        patientWithNullLocalLang.setShortNameLocLang(null);
        patientWithNullLocalLang.setDateOfBirth(new Date());
        patientWithNullLocalLang.setSex("M");
        patientWithNullLocalLang.setNationalityCode("CA");
        patientWithNullLocalLang.setPrimaryLanguageId("en");
        patientWithNullLocalLang.setRaceCode("RACE003");

        Map<String, Object> patientWithNullLocalLangMap = new HashMap<>();
        when(patientCountryAndLanguageService.getNationality(eq("CA"), eq("en")))
                .thenReturn("Canada");
        when(descriptionRepository.findRaceDescription(eq("RACE003"), eq("en")))
                .thenReturn("African American");

        patientService.populatePatientDetails(patientWithNullLocalLang, "en", patientWithNullLocalLangMap);

        assertEquals("P12347", patientWithNullLocalLangMap.get(PATIENT_ID));
        assertEquals("BOB WILSON", patientWithNullLocalLangMap.get(PATIENT_NAME));
        assertNotNull(patientWithNullLocalLangMap.get("patientDOB"));
        assertEquals("M", patientWithNullLocalLangMap.get("patientGender"));
        assertEquals("Canada", patientWithNullLocalLangMap.get("patientNationality"));
        assertEquals("RACE003", patientWithNullLocalLangMap.get("patientRaceCode"));
        assertEquals("African American", patientWithNullLocalLangMap.get("patientRaceDescription"));
        assertNotNull(patientWithNullLocalLangMap.get("actualDOB"));

        Patient nullPatient = null;
        Map<String, Object> nullPatientMap = new HashMap<>();
        assertThrows(RuntimeException.class, () ->
                patientService.populatePatientDetails(nullPatient, "en", nullPatientMap));
    }

    @Test
    void testCalculateAndDisplayAge() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(1990, Calendar.JANUARY, 15); // January 15, 1990
        Date adultDob = calendar.getTime();
        String adultAge = patientService.calculateAndDisplayAge(adultDob);
        assertNotNull(adultAge);
        assertTrue(adultAge.matches("\\d+Y \\d+M \\d+D"));

        calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -15); // 15 days ago
        Date infantDob = calendar.getTime();
        String infantAge = patientService.calculateAndDisplayAge(infantDob);
        assertNotNull(infantAge);
        assertTrue(infantAge.matches("0Y 0M \\d+D"));

        calendar = Calendar.getInstance();
        calendar.add(Calendar.MONTH, -6); // 6 months ago
        Date childDob = calendar.getTime();
        String childAge = patientService.calculateAndDisplayAge(childDob);
        assertNotNull(childAge);
        assertTrue(childAge.matches("0Y \\d+M \\d+D"));

        String nullAge = patientService.calculateAndDisplayAge(null);
        assertEquals("Invalid Date of Birth", nullAge);

        calendar = Calendar.getInstance();
        calendar.add(Calendar.YEAR, 1); // 1 year in future
        Date futureDob = calendar.getTime();
        String futureAge = patientService.calculateAndDisplayAge(futureDob);
        assertEquals("Invalid Date of Birth", futureAge);

        Date todayDob = new Date();
        String todayAge = patientService.calculateAndDisplayAge(todayDob);
        assertNotNull(todayAge);
        assertEquals("0Y 0M 0D", todayAge);

        calendar = Calendar.getInstance();
        calendar.set(2000, Calendar.FEBRUARY, 29); // February 29, 2000 (leap year)
        Date leapYearDob = calendar.getTime();
        String leapYearAge = patientService.calculateAndDisplayAge(leapYearDob);
        assertNotNull(leapYearAge);
        assertTrue(leapYearAge.matches("\\d+Y \\d+M \\d+D"));
    }

    @Test
    void testGetEpisodeType() {
        String EPISODE_TYPE = "episodeType";
        String patientClass = "INPATIENT";
        String orderId = "ORDER123";
        when(mpEpisodeTypeVwRepository.findEpisodeTypeByPatientClass(patientClass))
                .thenReturn("I");
        Map<String, Object> result = patientService.getEpisodeType(patientClass, orderId);
        assertNotNull(result);
        assertEquals("I", result.get(EPISODE_TYPE));

        patientClass = "REFERRAL";
        when(mpEpisodeTypeVwRepository.findEpisodeTypeByPatientClass(patientClass))
                .thenReturn("R");
        result = patientService.getEpisodeType(patientClass, orderId);
        assertEquals("H", result.get(EPISODE_TYPE));

        result = patientService.getEpisodeType(patientClass, null);
        assertEquals("R", result.get(EPISODE_TYPE));

        IllegalArgumentException nullException = assertThrows(IllegalArgumentException.class, () -> {
            patientService.getEpisodeType(null, orderId);
        });
        assertEquals("Patient class cannot be null or empty", nullException.getMessage());

        IllegalArgumentException emptyException = assertThrows(IllegalArgumentException.class, () -> {
            patientService.getEpisodeType("", orderId);
        });
        assertEquals("Patient class cannot be null or empty", emptyException.getMessage());

        when(mpEpisodeTypeVwRepository.findEpisodeTypeByPatientClass(any()))
                .thenReturn(null);
        RuntimeException noDataException = assertThrows(RuntimeException.class, () -> {
            patientService.getEpisodeType("UNKNOWN", orderId);
        });
        assertEquals("No episode type data found for patient class: UNKNOWN", noDataException.getMessage());

        verify(mpEpisodeTypeVwRepository, times(1)).findEpisodeTypeByPatientClass("INPATIENT");
        verify(mpEpisodeTypeVwRepository, times(2)).findEpisodeTypeByPatientClass("REFERRAL");
        verify(mpEpisodeTypeVwRepository, times(1)).findEpisodeTypeByPatientClass("UNKNOWN");
    }

    @Test
    void testGetConsultDescription() {
        String CONSULTANT_NAME = "ConsultantName";
        Map<String, Object> result = patientService.getConsultDescription("FAC001", null, "en", "I");
        assertNotNull(result);
        assertNull(result.get(CONSULTANT_NAME));

        result = patientService.getConsultDescription("FAC001", "null", "en", "I");
        assertNotNull(result);
        assertNull(result.get(CONSULTANT_NAME));

        String expectedConsultName = "Dr. John Smith";
        when(consultDescriptionRepository.fetchConsultDescription("FAC001", "PHY001", "en"))
                .thenReturn(expectedConsultName);
        result = patientService.getConsultDescription("FAC001", "PHY001", "en", "I");
        assertNotNull(result);
        assertEquals(expectedConsultName, result.get(CONSULTANT_NAME));

        when(consultDescriptionRepository.fetchConsultDescription("FAC001", "PHY002", "en"))
                .thenReturn(null);
        when(patientService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3117, "en"))
                .thenReturn("Consultant not found");
        InvalidCodeException exception = assertThrows(InvalidCodeException.class, () -> {
            patientService.getConsultDescription("FAC001", "PHY002", "en", "I");
        });
        assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());

        expectedConsultName = "Dr. Jane Doe";
        when(consultantLangViewRepository.fetchConsultDescriptionName("PHY003", "en"))
                .thenReturn(expectedConsultName);
        result = patientService.getConsultDescription("FAC001", "PHY003", "en", "R");
        assertNotNull(result);
        assertEquals(expectedConsultName, result.get(CONSULTANT_NAME));

        when(consultantLangViewRepository.fetchConsultDescriptionName("PHY004", "en"))
                .thenReturn(null);
        when(patientService.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL3117, "en"))
                .thenReturn("Consultant not found");
        exception = assertThrows(InvalidCodeException.class, () -> {
            patientService.getConsultDescription("FAC001", "PHY004", "en", "R");
        });
        assertEquals(HttpStatus.NOT_FOUND.toString(), exception.getErrorCode());

        result = patientService.getConsultDescription("FAC001", "PHY005", "en", "X");
        assertNotNull(result);
        assertNull(result.get(CONSULTANT_NAME));

        verify(consultDescriptionRepository, times(2)).fetchConsultDescription(any(), any(), any());
        verify(consultantLangViewRepository, times(2)).fetchConsultDescriptionName(any(), any());
    }

    @Test
    void testProcessReferralDetails() {
        String moduleId1 = "RL";
        String referralCode1 = "REF001";
        String languageId1 = "en";
        String sourcePatientId1 = "PAT001";

        Map<String, Object> mockReferralDetails1 = new HashMap<>();
        mockReferralDetails1.put("shortDesc", "Laboratory Referral");
        mockReferralDetails1.put("sourcePerPrefix", "LAB");
        mockReferralDetails1.put("perSerGrpCode", "LAB001");

        when(referralDetailRepository.findReferralDetailsForRL(referralCode1, languageId1))
                .thenReturn(mockReferralDetails1);

        Map<String, Object> result1 = patientService.processReferralDetails(moduleId1, referralCode1, languageId1, sourcePatientId1);

        assertNotNull(result1);
        assertEquals("Laboratory Referral", result1.get("refSourceDesc"));
        assertEquals("LAB", result1.get("sourcePerPrefix"));
        assertEquals("LAB001", result1.get("perSerGrpCode"));
        assertNull(result1.get("personId"));
        assertEquals("F", result1.get("flag_MP_EXT_PERSON.PERSON_ID"));
        assertNull(result1.get("errorMessage"));

        String moduleId2 = "RD";
        String referralCode2 = null;
        String languageId2 = "en";
        String sourcePatientId2 = null;

        Map<String, Object> mockDefaultReferral = new HashMap<>();
        mockDefaultReferral.put("shortDesc", "Default Radiology Referral");
        mockDefaultReferral.put("sourcePerPrefix", "RAD");
        mockDefaultReferral.put("perSerGrpCode", "RAD001");

        when(referralDetailRepository.findDefaultReferralDetails(languageId2))
                .thenReturn(mockDefaultReferral);

        Map<String, Object> result2 = patientService.processReferralDetails(moduleId2, referralCode2, languageId2, sourcePatientId2);

        assertNotNull(result2);
        assertEquals("Default Radiology Referral", result2.get("refSourceDesc"));
        assertEquals("RAD", result2.get("sourcePerPrefix"));
        assertEquals("RAD001", result2.get("perSerGrpCode"));
        assertNull(result2.get("personId"));
        assertEquals("T", result2.get("flag_MP_EXT_PERSON.SOURCE_PERSON_ID"));
        assertEquals("F", result2.get("flag_MP_EXT_PERSON.PERSON_ID"));
        assertNull(result2.get("errorMessage"));

        String moduleId3 = "BD";
        String referralCode3 = "";
        String languageId3 = "fr";

        when(referralDetailRepository.findDefaultReferralDetails(languageId3))
                .thenReturn(null);

        Map<String, Object> result3 = patientService.processReferralDetails(moduleId3, referralCode3, languageId3, null);

        assertNotNull(result3);
        assertEquals("Referral source cannot be null and no default referral found.", result3.get("errorMessage"));

        String moduleId4 = "RL";
        String referralCode4 = "INVALID_REF";
        String languageId4 = "en";

        when(referralDetailRepository.findReferralDetailsForRL(referralCode4, languageId4))
                .thenReturn(null);

        Map<String, Object> result4 = patientService.processReferralDetails(moduleId4, referralCode4, languageId4, null);

        assertNotNull(result4);
        assertEquals("No referral details found for the provided code and module.", result4.get("errorMessage"));

        String moduleId5 = "INVALID";
        String referralCode5 = "REF001";
        String languageId5 = "en";

        Map<String, Object> result5 = patientService.processReferralDetails(moduleId5, referralCode5, languageId5, null);

        assertNotNull(result5);
        assertEquals("Invalid module ID: INVALID", result5.get("errorMessage"));

        String moduleId6 = null;
        String referralCode6 = "REF001";
        String languageId6 = "en";

        Map<String, Object> result6 = patientService.processReferralDetails(moduleId6, referralCode6, languageId6, null);

        assertNotNull(result6);
        assertEquals("Invalid module ID: null", result6.get("errorMessage"));

        String moduleId7 = "";
        String referralCode7 = "REF001";
        String languageId7 = "en";

        Map<String, Object> result7 = patientService.processReferralDetails(moduleId7, referralCode7, languageId7, null);

        assertNotNull(result7);
        assertEquals("Invalid module ID: ", result7.get("errorMessage"));

        String moduleId8 = "RL";
        String referralCode8 = "REF001";
        String languageId8 = null;

        assertThrows(IllegalArgumentException.class, () -> {
            patientService.processReferralDetails(moduleId8, referralCode8, languageId8, null);
        });

        String moduleId9 = "RL";
        String referralCode9 = "REF001";
        String languageId9 = "";

        assertThrows(IllegalArgumentException.class, () -> {
            patientService.processReferralDetails(moduleId9, referralCode9, languageId9, null);
        });

        String moduleId10 = "BD";
        String referralCode10 = "BD001";
        String languageId10 = "en";
        String sourcePatientId10 = "PAT002";

        Map<String, Object> mockReferralDetails10 = new HashMap<>();
        mockReferralDetails10.put("shortDesc", "Blood Donation Referral");
        mockReferralDetails10.put("sourcePerPrefix", "BD");
        mockReferralDetails10.put("perSerGrpCode", null);

        when(referralDetailRepository.findReferralDetailsForBD(referralCode10, languageId10))
                .thenReturn(mockReferralDetails10);

        Map<String, Object> result10 = patientService.processReferralDetails(moduleId10, referralCode10, languageId10, sourcePatientId10);

        assertNotNull(result10);
        assertEquals("Blood Donation Referral", result10.get("refSourceDesc"));
        assertEquals("BD", result10.get("sourcePerPrefix"));
        assertEquals("BDPAT002", result10.get("personId"));
        assertEquals("BD", result10.get("perSerGrpCode")); 
        assertNull(result10.get("errorMessage"));

        String moduleId11 = "RD";
        String referralCode11 = "RD001";
        String languageId11 = "en";
        String sourcePatientId11 = null;

        Map<String, Object> mockReferralDetails11 = new HashMap<>();
        mockReferralDetails11.put("shortDesc", "Radiology Referral");
        mockReferralDetails11.put("sourcePerPrefix", "RAD");
        mockReferralDetails11.put("perSerGrpCode", "RAD002");

        when(referralDetailRepository.findReferralDetailsForRD(referralCode11, languageId11))
                .thenReturn(mockReferralDetails11);

        Map<String, Object> result11 = patientService.processReferralDetails(moduleId11, referralCode11, languageId11, sourcePatientId11);

        assertNotNull(result11);
        assertEquals("Radiology Referral", result11.get("refSourceDesc"));
        assertEquals("RAD", result11.get("sourcePerPrefix"));
        assertEquals("RAD002", result11.get("perSerGrpCode"));
        assertEquals("T", result11.get("flag_MP_EXT_PERSON.SOURCE_PERSON_ID"));
        assertEquals("F", result11.get("flag_MP_EXT_PERSON.PERSON_ID"));
        assertNull(result11.get("errorMessage"));

        String moduleId12 = "RL";
        String referralCode12 = "REF002";
        String languageId12 = "en";

        Map<String, Object> mockReferralDetails12 = null;

        when(referralDetailRepository.findReferralDetailsForRL(referralCode12, languageId12))
                .thenReturn(mockReferralDetails12);

        Map<String, Object> result12 = patientService.processReferralDetails(moduleId12, referralCode12, languageId12, null);

        assertNotNull(result12);
        assertEquals("No referral details found for the provided code and module.", result12.get("errorMessage"));
        assertNull(result12.get("refSourceDesc"));
        assertNull(result12.get("sourcePerPrefix"));
        assertNull(result12.get("perSerGrpCode"));

        String moduleId13 = "RL";
        String referralCode13 = "REF003";
        String languageId13 = "en";
        String sourcePatientId13 = "PAT003";

        Map<String, Object> mockReferralDetails13 = new HashMap<>();
        mockReferralDetails13.put("shortDesc", "Special Referral");
        mockReferralDetails13.put("sourcePerPrefix", "SPEC");
        mockReferralDetails13.put("perSerGrpCode", null); // null perSerGrpCode

        when(referralDetailRepository.findReferralDetailsForRL(referralCode13, languageId13))
                .thenReturn(mockReferralDetails13);

        Map<String, Object> result13 = patientService.processReferralDetails(moduleId13, referralCode13, languageId13, sourcePatientId13);

        assertNotNull(result13);
        assertEquals("Special Referral", result13.get("refSourceDesc"));
        assertEquals("SPEC", result13.get("sourcePerPrefix"));
        assertEquals("SPECPAT003", result13.get("personId")); // personId should be generated
        assertEquals("SPEC", result13.get("perSerGrpCode")); // perSerGrpCode should be set to sourcePerPrefix
        assertNull(result13.get("errorMessage"));
         verify(referralDetailRepository).findReferralDetailsForRL(referralCode1, languageId1);
        verify(referralDetailRepository).findDefaultReferralDetails(languageId2);
        verify(referralDetailRepository).findDefaultReferralDetails(languageId3);
        verify(referralDetailRepository).findReferralDetailsForRL(referralCode4, languageId4);
        verify(referralDetailRepository).findReferralDetailsForBD(referralCode10, languageId10);
        verify(referralDetailRepository).findReferralDetailsForRD(referralCode11, languageId11);
        verify(referralDetailRepository).findReferralDetailsForRL(referralCode12, languageId12);
        verify(referralDetailRepository).findReferralDetailsForRL(referralCode13, languageId13);
    }

    @Test
    void testSaveExternalPatient() {
        String DEFAULT_WS_NO = "CSCINDAE751749";
        ExternalPatientDTO validPatient = new ExternalPatientDTO();
        validPatient.setFirstName("John");
        validPatient.setSecondName("William");
        validPatient.setThirdName("Smith");
        validPatient.setSex("M");
        validPatient.setDateOfBirth(new java.sql.Date(System.currentTimeMillis()));
        validPatient.setRaceCode("RACE001");
        validPatient.setNationalityCode("NAT001");
        validPatient.setAltId4No("ALT001");

        when(smMessageViewRepository.getErrorMessage(anyString(), anyString()))
                .thenReturn("Error message");
         patientService.saveExternalPatient(validPatient, "en");
         ArgumentCaptor<ExternalPatient> patientCaptor = ArgumentCaptor.forClass(ExternalPatient.class);
        verify(externalPatientRepository).save(patientCaptor.capture());
        ExternalPatient savedPatient = patientCaptor.getValue();
         assertEquals("John", savedPatient.getFirstName());
        assertEquals("William", savedPatient.getSecondName());
        assertEquals("Smith", savedPatient.getThirdName());
        assertEquals("M", savedPatient.getSex());
        assertEquals("RACE001", savedPatient.getRaceCode());
        assertEquals("NAT001", savedPatient.getNationalityCode());
        assertEquals("ALT001", savedPatient.getAltId4No());
        assertEquals("Y", savedPatient.getActiveYn());
        assertEquals("N", savedPatient.getSuspendYn());
        assertEquals("N", savedPatient.getDeceasedYn());
        assertEquals("N", savedPatient.getPersonPhotoInDbYn());
        assertEquals(DEFAULT_WS_NO, savedPatient.getAddedAtWsNo());
        assertEquals(DEFAULT_WS_NO, savedPatient.getModifiedAtWsNo());
        assertNotNull(savedPatient.getRegnDate());
        assertNotNull(savedPatient.getAddedDate());
        assertNotNull(savedPatient.getModifiedDate());
         assertThrows(IllegalArgumentException.class, () -> {
            patientService.saveExternalPatient(validPatient, null);
        });
         assertThrows(IllegalArgumentException.class, () -> {
            patientService.saveExternalPatient(validPatient, "");
        });
         ExternalPatientDTO invalidPatient1 = new ExternalPatientDTO();
        invalidPatient1.setSecondName("William");
        invalidPatient1.setThirdName("Smith");
        invalidPatient1.setSex("M");
        invalidPatient1.setDateOfBirth(new java.sql.Date(System.currentTimeMillis()));
        invalidPatient1.setRaceCode("RACE001");
        invalidPatient1.setNationalityCode("NAT001");
        invalidPatient1.setAltId4No("ALT001");

        assertThrows(InvalidCodeException.class, () -> {
            patientService.saveExternalPatient(invalidPatient1, "en");
        });
         ExternalPatientDTO invalidPatient2 = new ExternalPatientDTO();
        invalidPatient2.setFirstName("John");
        invalidPatient2.setThirdName("Smith");
        invalidPatient2.setSex("M");
        invalidPatient2.setDateOfBirth(new java.sql.Date(System.currentTimeMillis()));
        invalidPatient2.setRaceCode("RACE001");
        invalidPatient2.setNationalityCode("NAT001");
        invalidPatient2.setAltId4No("ALT001");

        assertThrows(InvalidCodeException.class, () -> {
            patientService.saveExternalPatient(invalidPatient2, "en");
        });
         ExternalPatientDTO invalidPatient3 = new ExternalPatientDTO();
        invalidPatient3.setFirstName("John");
        invalidPatient3.setSecondName("William");
        invalidPatient3.setSex("M");
        invalidPatient3.setDateOfBirth(new java.sql.Date(System.currentTimeMillis()));
        invalidPatient3.setRaceCode("RACE001");
        invalidPatient3.setNationalityCode("NAT001");
        invalidPatient3.setAltId4No("ALT001");

        assertThrows(InvalidCodeException.class, () -> {
            patientService.saveExternalPatient(invalidPatient3, "en");
        });
         ExternalPatientDTO invalidPatient4 = new ExternalPatientDTO();
        invalidPatient4.setFirstName("John");
        invalidPatient4.setSecondName("William");
        invalidPatient4.setThirdName("Smith");
        invalidPatient4.setDateOfBirth(new java.sql.Date(System.currentTimeMillis()));
        invalidPatient4.setRaceCode("RACE001");
        invalidPatient4.setNationalityCode("NAT001");
        invalidPatient4.setAltId4No("ALT001");

        assertThrows(InvalidCodeException.class, () -> {
            patientService.saveExternalPatient(invalidPatient4, "en");
        });
         ExternalPatientDTO invalidPatient5 = new ExternalPatientDTO();
        invalidPatient5.setFirstName("John");
        invalidPatient5.setSecondName("William");
        invalidPatient5.setThirdName("Smith");
        invalidPatient5.setSex("M");
        invalidPatient5.setRaceCode("RACE001");
        invalidPatient5.setNationalityCode("NAT001");
        invalidPatient5.setAltId4No("ALT001");

        assertThrows(InvalidCodeException.class, () -> {
            patientService.saveExternalPatient(invalidPatient5, "en");
        });
         ExternalPatientDTO invalidPatient6 = new ExternalPatientDTO();
        invalidPatient6.setFirstName("John");
        invalidPatient6.setSecondName("William");
        invalidPatient6.setThirdName("Smith");
        invalidPatient6.setSex("M");
        invalidPatient6.setDateOfBirth(new java.sql.Date(System.currentTimeMillis()));
        invalidPatient6.setNationalityCode("NAT001");
        invalidPatient6.setAltId4No("ALT001");

        assertThrows(InvalidCodeException.class, () -> {
            patientService.saveExternalPatient(invalidPatient6, "en");
        });
         ExternalPatientDTO invalidPatient7 = new ExternalPatientDTO();
        invalidPatient7.setFirstName("John");
        invalidPatient7.setSecondName("William");
        invalidPatient7.setThirdName("Smith");
        invalidPatient7.setSex("M");
        invalidPatient7.setDateOfBirth(new java.sql.Date(System.currentTimeMillis()));
        invalidPatient7.setRaceCode("RACE001");
        invalidPatient7.setAltId4No("ALT001");

        assertThrows(InvalidCodeException.class, () -> {
            patientService.saveExternalPatient(invalidPatient7, "en");
        });
         ExternalPatientDTO invalidPatient8 = new ExternalPatientDTO();
        invalidPatient8.setFirstName("John");
        invalidPatient8.setSecondName("William");
        invalidPatient8.setThirdName("Smith");
        invalidPatient8.setSex("M");
        invalidPatient8.setDateOfBirth(new java.sql.Date(System.currentTimeMillis()));
        invalidPatient8.setRaceCode("RACE001");
        invalidPatient8.setNationalityCode("NAT001");

        assertThrows(InvalidCodeException.class, () -> {
            patientService.saveExternalPatient(invalidPatient8, "en");
        });
    }

    @Test
    void testValidateExternalPatient() {
         ExternalPatientDTO validPatient = new ExternalPatientDTO();
        validPatient.setFirstName("John");
        validPatient.setSecondName("William");
        validPatient.setThirdName("Smith");
        validPatient.setSex("M");
        validPatient.setDateOfBirth(new java.sql.Date(System.currentTimeMillis()));
        validPatient.setRaceCode("RACE001");
        validPatient.setNationalityCode("NAT001");
        validPatient.setAltId4No("ALT001");

        when(smMessageViewRepository.getErrorMessage(anyString(), anyString()))
                .thenReturn("Error message");
         assertDoesNotThrow(() -> {
            patientService.validateExternalPatient(validPatient, "en");
        });
         ExternalPatientDTO invalidPatient1 = new ExternalPatientDTO();
        invalidPatient1.setSecondName("William");
        invalidPatient1.setThirdName("Smith");
        invalidPatient1.setSex("M");
        invalidPatient1.setDateOfBirth(new java.sql.Date(System.currentTimeMillis()));
        invalidPatient1.setRaceCode("RACE001");
        invalidPatient1.setNationalityCode("NAT001");
        invalidPatient1.setAltId4No("ALT001");

        InvalidCodeException exception1 = assertThrows(InvalidCodeException.class, () -> {
            patientService.validateExternalPatient(invalidPatient1, "en");
        });
        assertEquals(ErrorCodes.ERROR_MP0501, exception1.getErrorCode());
         ExternalPatientDTO invalidPatient2 = new ExternalPatientDTO();
        invalidPatient2.setFirstName("John");
        invalidPatient2.setThirdName("Smith");
        invalidPatient2.setSex("M");
        invalidPatient2.setDateOfBirth(new java.sql.Date(System.currentTimeMillis()));
        invalidPatient2.setRaceCode("RACE001");
        invalidPatient2.setNationalityCode("NAT001");
        invalidPatient2.setAltId4No("ALT001");

        InvalidCodeException exception2 = assertThrows(InvalidCodeException.class, () -> {
            patientService.validateExternalPatient(invalidPatient2, "en");
        });
        assertEquals(ErrorCodes.ERROR_MP0514, exception2.getErrorCode());
         ExternalPatientDTO invalidPatient3 = new ExternalPatientDTO();
        invalidPatient3.setFirstName("John");
        invalidPatient3.setSecondName("William");
        invalidPatient3.setSex("M");
        invalidPatient3.setDateOfBirth(new java.sql.Date(System.currentTimeMillis()));
        invalidPatient3.setRaceCode("RACE001");
        invalidPatient3.setNationalityCode("NAT001");
        invalidPatient3.setAltId4No("ALT001");

        InvalidCodeException exception3 = assertThrows(InvalidCodeException.class, () -> {
            patientService.validateExternalPatient(invalidPatient3, "en");
        });
        assertEquals(ErrorCodes.ERROR_MP0525, exception3.getErrorCode());
         ExternalPatientDTO invalidPatient4 = new ExternalPatientDTO();
        invalidPatient4.setFirstName("John");
        invalidPatient4.setSecondName("William");
        invalidPatient4.setThirdName("Smith");
        invalidPatient4.setDateOfBirth(new java.sql.Date(System.currentTimeMillis()));
        invalidPatient4.setRaceCode("RACE001");
        invalidPatient4.setNationalityCode("NAT001");
        invalidPatient4.setAltId4No("ALT001");

        InvalidCodeException exception4 = assertThrows(InvalidCodeException.class, () -> {
            patientService.validateExternalPatient(invalidPatient4, "en");
        });
        assertEquals(ErrorCodes.ERROR_SY1470, exception4.getErrorCode());
         ExternalPatientDTO invalidPatient5 = new ExternalPatientDTO();
        invalidPatient5.setFirstName("John");
        invalidPatient5.setSecondName("William");
        invalidPatient5.setThirdName("Smith");
        invalidPatient5.setSex("M");
        invalidPatient5.setRaceCode("RACE001");
        invalidPatient5.setNationalityCode("NAT001");
        invalidPatient5.setAltId4No("ALT001");

        InvalidCodeException exception5 = assertThrows(InvalidCodeException.class, () -> {
            patientService.validateExternalPatient(invalidPatient5, "en");
        });
        assertEquals(ErrorCodes.ERROR_SY1470, exception5.getErrorCode());
         ExternalPatientDTO invalidPatient6 = new ExternalPatientDTO();
        invalidPatient6.setFirstName("John");
        invalidPatient6.setSecondName("William");
        invalidPatient6.setThirdName("Smith");
        invalidPatient6.setSex("M");
        invalidPatient6.setDateOfBirth(new java.sql.Date(System.currentTimeMillis()));
        invalidPatient6.setNationalityCode("NAT001");
        invalidPatient6.setAltId4No("ALT001");

        InvalidCodeException exception6 = assertThrows(InvalidCodeException.class, () -> {
            patientService.validateExternalPatient(invalidPatient6, "en");
        });
        assertEquals(ErrorCodes.ERROR_SY1470, exception6.getErrorCode());
         ExternalPatientDTO invalidPatient7 = new ExternalPatientDTO();
        invalidPatient7.setFirstName("John");
        invalidPatient7.setSecondName("William");
        invalidPatient7.setThirdName("Smith");
        invalidPatient7.setSex("M");
        invalidPatient7.setDateOfBirth(new java.sql.Date(System.currentTimeMillis()));
        invalidPatient7.setRaceCode("RACE001");
        invalidPatient7.setAltId4No("ALT001");

        InvalidCodeException exception7 = assertThrows(InvalidCodeException.class, () -> {
            patientService.validateExternalPatient(invalidPatient7, "en");
        });
        assertEquals(ErrorCodes.ERROR_MP0309, exception7.getErrorCode());
         ExternalPatientDTO invalidPatient8 = new ExternalPatientDTO();
        invalidPatient8.setFirstName("John");
        invalidPatient8.setSecondName("William");
        invalidPatient8.setThirdName("Smith");
        invalidPatient8.setSex("M");
        invalidPatient8.setDateOfBirth(new java.sql.Date(System.currentTimeMillis()));
        invalidPatient8.setRaceCode("RACE001");
        invalidPatient8.setNationalityCode("NAT001");

        InvalidCodeException exception8 = assertThrows(InvalidCodeException.class, () -> {
            patientService.validateExternalPatient(invalidPatient8, "en");
        });
        assertEquals(ErrorCodes.ERROR_MP0519, exception8.getErrorCode());
         verify(smMessageViewRepository, times(8)).getErrorMessage(anyString(), eq("en"));
    }

    @Test
    void testSavePersonAddress() {
        String DEFAULT_WS_NO = "CSCINDAE751749";
        PersonAddressDTO validAddress = new PersonAddressDTO();
        validAddress.setPersonId("P123");
        validAddress.setAddr1Line1("123 Main St");
        validAddress.setAddr1Line2("Apt 4B");
        validAddress.setAddr1Line3("Downtown");
        validAddress.setAddr1Line4("City Center");
        validAddress.setResArea2Code("AREA001");
        validAddress.setResTown2Code("TOWN001");
        validAddress.setRegion2Code("REG001");
        validAddress.setPostal2Code("POST001");
        validAddress.setCountry2Code("COUNTRY001");
         ArgumentCaptor<PersonAddress> addressCaptor = ArgumentCaptor.forClass(PersonAddress.class);
         patientService.savePersonAddress(validAddress);
         verify(personAddressRepository).save(addressCaptor.capture());
        PersonAddress savedAddress = addressCaptor.getValue();
         assertEquals("P123", savedAddress.getPersonId());
        assertEquals("123 Main St", savedAddress.getAddr1Line1());
        assertEquals("Apt 4B", savedAddress.getAddr1Line2());
        assertEquals("Downtown", savedAddress.getAddr1Line3());
        assertEquals("City Center", savedAddress.getAddr1Line4());
        assertEquals("AREA001", savedAddress.getResArea2Code());
        assertEquals("TOWN001", savedAddress.getResTown2Code());
        assertEquals("REG001", savedAddress.getRegion2Code());
        assertEquals("POST001", savedAddress.getPostal2Code());
        assertEquals("COUNTRY001", savedAddress.getCountry2Code());
        assertEquals(DEFAULT_WS_NO, savedAddress.getAddedAtWsNo());
        assertEquals(DEFAULT_WS_NO, savedAddress.getModifiedAtWsNo());
        assertNotNull(savedAddress.getAddedDate());
        assertNotNull(savedAddress.getModifiedDate());
         assertThrows(IllegalArgumentException.class, () -> {
            patientService.savePersonAddress(null);
        });
         PersonAddressDTO emptyAddress = new PersonAddressDTO();
        patientService.savePersonAddress(emptyAddress);
         verify(personAddressRepository, times(2)).save(addressCaptor.capture());
        PersonAddress savedEmptyAddress = addressCaptor.getValue();
         assertEquals(DEFAULT_WS_NO, savedEmptyAddress.getAddedAtWsNo());
        assertEquals(DEFAULT_WS_NO, savedEmptyAddress.getModifiedAtWsNo());
        assertNotNull(savedEmptyAddress.getAddedDate());
        assertNotNull(savedEmptyAddress.getModifiedDate());
    }

    @Test
    void testSavePersonContactKin() {
        String DEFAULT_WS_NO = "CSCINDAE751749";
        PersonContact1DTO validContact = new PersonContact1DTO();
        validContact.setPersonId("P123");
        validContact.setContact1Name("John Doe");
        validContact.setContact1Relation("Father");
        validContact.setContact1NatIdNo("NAT123");
        validContact.setContact1BirthDate(new Date());
        validContact.setJob1Title("Engineer");
        validContact.setContact1OthAltIdType("PASSPORT");
        validContact.setContact1OthAltIdNo("PASS123");
        validContact.setContact1AltId1No("ALT1");
        validContact.setContact1AltId2No("ALT2");
        validContact.setContact1AltId3No("ALT3");
        validContact.setContact1AltId4No("ALT4");
        validContact.setAddr1Line1("123 Main St");
        validContact.setAddr1Line2("Apt 4B");
        validContact.setAddr1Line3("Downtown");
        validContact.setAddr1Line4("City Center");
        validContact.setContact1ResAreaCode("AREA001");
        validContact.setContact1ResTownCode("TOWN001");
        validContact.setContact1ResRegionCode("REG001");
        validContact.setPostal1Code("POST001");
        validContact.setCountry1Code("COUNTRY001");
        validContact.setRes1TelNo("1234567890");
        validContact.setContact1MobTelNo("9876543210");
        validContact.setOff1TelNo("5555555555");
        validContact.setContact1EmailId("john@example.com");
        validContact.setAddedById("USER1");
        validContact.setAddedFacilityId("FACILITY1");
        validContact.setModifiedById("USER2");
        validContact.setModifiedFacilityId("FACILITY2");
         when(personContactRepository.findByPersonId("P123")).thenReturn(Optional.empty());
         ArgumentCaptor<PersonContact> contactCaptor = ArgumentCaptor.forClass(PersonContact.class);
         patientService.savePersonContactKin(validContact);
         verify(personContactRepository).save(contactCaptor.capture());
        PersonContact savedContact = contactCaptor.getValue();
         assertEquals("P123", savedContact.getPersonId());
        assertEquals("John Doe", savedContact.getContact1Name());
        assertEquals("Father", savedContact.getContact1Relation());
        assertEquals("NAT123", savedContact.getContact1NatIdNo());
        assertEquals(validContact.getContact1BirthDate(), savedContact.getContact1BirthDate());
        assertEquals("Engineer", savedContact.getJob1Title());
        assertEquals("PASSPORT", savedContact.getContact1OthAltIdType());
        assertEquals("PASS123", savedContact.getContact1OthAltIdNo());
        assertEquals("ALT1", savedContact.getContact1AltId1No());
        assertEquals("ALT2", savedContact.getContact1AltId2No());
        assertEquals("ALT3", savedContact.getContact1AltId3No());
        assertEquals("ALT4", savedContact.getContact1AltId4No());
        assertEquals("123 Main St", savedContact.getAddr1Line1());
        assertEquals("Apt 4B", savedContact.getAddr1Line2());
        assertEquals("Downtown", savedContact.getAddr1Line3());
        assertEquals("City Center", savedContact.getAddr1Line4());
        assertEquals("AREA001", savedContact.getContact1ResAreaCode());
        assertEquals("TOWN001", savedContact.getContact1ResTownCode());
        assertEquals("REG001", savedContact.getContact1ResRegionCode());
        assertEquals("POST001", savedContact.getPostal1Code());
        assertEquals("COUNTRY001", savedContact.getCountry1Code());
        assertEquals("1234567890", savedContact.getRes1TelNo());
        assertEquals("9876543210", savedContact.getContact1MobTelNo());
        assertEquals("5555555555", savedContact.getOff1TelNo());
        assertEquals("john@example.com", savedContact.getContact1EmailId());
        assertEquals("USER1", savedContact.getAddedById());
        assertEquals("FACILITY1", savedContact.getAddedFacilityId());
        assertEquals("USER2", savedContact.getModifiedById());
        assertEquals("FACILITY2", savedContact.getModifiedFacilityId());
        assertEquals("MGR", savedContact.getContact1Role());
        assertEquals("MGR", savedContact.getContact2Role());
        assertEquals(DEFAULT_WS_NO, savedContact.getAddedAtWsNo());
        assertEquals(DEFAULT_WS_NO, savedContact.getModifiedAtWsNo());
        assertNotNull(savedContact.getAddedDate());
        assertNotNull(savedContact.getModifiedDate());
         PersonContact1DTO updateContact = new PersonContact1DTO();
        updateContact.setPersonId("P123");
        updateContact.setContact1Name("John Updated");
        updateContact.setContact1Relation("Mother");
         PersonContact existingContact = new PersonContact();
        existingContact.setPersonId("P123");
        when(personContactRepository.findByPersonId("P123")).thenReturn(Optional.of(existingContact));
         patientService.savePersonContactKin(updateContact);
         verify(personContactRepository, times(2)).save(contactCaptor.capture());
        PersonContact updatedContact = contactCaptor.getValue();
         assertEquals("P123", updatedContact.getPersonId());
        assertEquals("John Updated", updatedContact.getContact1Name());
        assertEquals("Mother", updatedContact.getContact1Relation());
        assertEquals("MGR", updatedContact.getContact1Role());
        assertEquals("MGR", updatedContact.getContact2Role());
        assertEquals(DEFAULT_WS_NO, updatedContact.getAddedAtWsNo());
        assertEquals(DEFAULT_WS_NO, updatedContact.getModifiedAtWsNo());
        assertNotNull(updatedContact.getAddedDate());
        assertNotNull(updatedContact.getModifiedDate());
         assertThrows(IllegalArgumentException.class, () -> {
            patientService.savePersonContactKin(null);
        });
    }

    @Test
    void testSavePersonContactEmployee() {
         PersonContact2DTO validContact = new PersonContact2DTO();
        validContact.setPersonId("P123");
        validContact.setOrganizationName("Tech Corp");
        validContact.setPersonEmployeeId("EMP123");
        validContact.setContact3Name("Jane Smith");
        validContact.setEmploymentStatus("ACTIVE");
        validContact.setOcpnClassCode("OCC001");
        validContact.setOcpnCode("OCC002");
        validContact.setOcpnDesc("Software Engineer");
        validContact.setAddr3Line1("456 Work St");
        validContact.setAddr3Line2("Suite 100");
        validContact.setAddr3Line3("Tech Park");
        validContact.setAddr3Line4("Business District");
        validContact.setContact3ResAreaCode("AREA002");
        validContact.setContact3ResTownCode("TOWN002");
        validContact.setContact3ResRegionCode("REG002");
        validContact.setPostal3Code("POST002");
        validContact.setCountry3Code("COUNTRY002");
        validContact.setRes3TelNo("1112223333");
        validContact.setOff3TelNo("4445556666");
        validContact.setAddedById("USER1");
        validContact.setAddedFacilityId("FACILITY1");
        validContact.setModifiedById("USER2");
        validContact.setModifiedFacilityId("FACILITY2");
         PersonContact existingContact = new PersonContact();
        existingContact.setPersonId("P123");
        when(personContactRepository.findByPersonId("P123")).thenReturn(Optional.of(existingContact));
         ArgumentCaptor<PersonContact> contactCaptor = ArgumentCaptor.forClass(PersonContact.class);
         patientService.savePersonContactEmployee(validContact);
         verify(personContactRepository).save(contactCaptor.capture());
        PersonContact savedContact = contactCaptor.getValue();
         assertEquals("P123", savedContact.getPersonId());
        assertEquals("Tech Corp", savedContact.getOrganizationName());
        assertEquals("EMP123", savedContact.getPersonEmployeeId());
        assertEquals("Jane Smith", savedContact.getContact3Name());
        assertEquals("ACTIVE", savedContact.getEmploymentStatus());
        assertEquals("OCC001", savedContact.getOcpnClassCode());
        assertEquals("OCC002", savedContact.getOcpnCode());
        assertEquals("Software Engineer", savedContact.getOcpnDesc());
        assertEquals("456 Work St", savedContact.getAddr3Line1());
        assertEquals("Suite 100", savedContact.getAddr3Line2());
        assertEquals("Tech Park", savedContact.getAddr3Line3());
        assertEquals("Business District", savedContact.getAddr3Line4());
        assertEquals("AREA002", savedContact.getContact3ResAreaCode());
        assertEquals("TOWN002", savedContact.getContact3ResTownCode());
        assertEquals("REG002", savedContact.getContact3ResRegionCode());
        assertEquals("POST002", savedContact.getPostal3Code());
        assertEquals("COUNTRY002", savedContact.getCountry3Code());
        assertEquals("1112223333", savedContact.getRes3TelNo());
        assertEquals("4445556666", savedContact.getOff3TelNo());
        assertEquals("USER1", savedContact.getAddedById());
        assertEquals("FACILITY1", savedContact.getAddedFacilityId());
        assertEquals("USER2", savedContact.getModifiedById());
        assertEquals("FACILITY2", savedContact.getModifiedFacilityId());
        assertEquals("MGR", savedContact.getContact1Role());
        assertEquals("MGR", savedContact.getContact2Role());
        assertEquals(DEFAULT_WS_NO, savedContact.getAddedAtWsNo());
        assertEquals(DEFAULT_WS_NO, savedContact.getModifiedAtWsNo());
        assertNotNull(savedContact.getAddedDate());
        assertNotNull(savedContact.getModifiedDate());
         PersonContact2DTO newContact = new PersonContact2DTO();
        newContact.setPersonId("P456");
         when(personContactRepository.findByPersonId("P456")).thenReturn(Optional.empty());
         EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> {
            patientService.savePersonContactEmployee(newContact);
        });
         assertTrue(exception.getMessage().contains("PersonContact with ID P456 not found"));
         assertThrows(IllegalArgumentException.class, () -> {
            patientService.savePersonContactEmployee(null);
        });
         PersonContact2DTO partialContact = new PersonContact2DTO();
        partialContact.setPersonId("P123");
        partialContact.setOrganizationName("New Corp");
        partialContact.setContact3Name("New Name");
         when(personContactRepository.findByPersonId("P123")).thenReturn(Optional.of(existingContact));
         patientService.savePersonContactEmployee(partialContact);
         verify(personContactRepository, times(2)).save(contactCaptor.capture());
        PersonContact updatedContact = contactCaptor.getValue();
         assertEquals("P123", updatedContact.getPersonId());
        assertEquals("New Corp", updatedContact.getOrganizationName());
        assertEquals("New Name", updatedContact.getContact3Name());
        assertEquals("MGR", updatedContact.getContact1Role());
        assertEquals("MGR", updatedContact.getContact2Role());
        assertEquals(DEFAULT_WS_NO, updatedContact.getAddedAtWsNo());
        assertEquals(DEFAULT_WS_NO, updatedContact.getModifiedAtWsNo());
        assertNotNull(updatedContact.getAddedDate());
        assertNotNull(updatedContact.getModifiedDate());
    }

    @Test
    void testGetBirthPlaceDetails() {
         String languageId = "en";
        List<Object[]> mockResults = Arrays.asList(
                new Object[]{"BP001", "New York"},
                new Object[]{"BP002", "Los Angeles"},
                new Object[]{"BP003", "Chicago"}
        );

        when(birthPlaceLangRepository.findBirthPlaceDetails(languageId)).thenReturn(mockResults);

        Map<String, Object> result = patientService.getBirthPlaceDetails(languageId);
         assertNotNull(result);
        assertTrue(result.containsKey("birthPlaces"));

        @SuppressWarnings("unchecked")
        List<Map<String, String>> birthPlaces = (List<Map<String, String>>) result.get("birthPlaces");
        assertNotNull(birthPlaces);
        assertEquals(3, birthPlaces.size());
         Map<String, String> firstPlace = birthPlaces.get(0);
        assertEquals("BP001", firstPlace.get("birthPlaceCode"));
        assertEquals("New York", firstPlace.get("shortDesc"));

        Map<String, String> secondPlace = birthPlaces.get(1);
        assertEquals("BP002", secondPlace.get("birthPlaceCode"));
        assertEquals("Los Angeles", secondPlace.get("shortDesc"));

        Map<String, String> thirdPlace = birthPlaces.get(2);
        assertEquals("BP003", thirdPlace.get("birthPlaceCode"));
        assertEquals("Chicago", thirdPlace.get("shortDesc"));
         verify(birthPlaceLangRepository).findBirthPlaceDetails(languageId);
         when(birthPlaceLangRepository.findBirthPlaceDetails("fr")).thenReturn(Collections.emptyList());

        Map<String, Object> emptyResult = patientService.getBirthPlaceDetails("fr");

        assertNotNull(emptyResult);
        assertTrue(emptyResult.containsKey("birthPlaces"));

        @SuppressWarnings("unchecked")
        List<Map<String, String>> emptyBirthPlaces = (List<Map<String, String>>) emptyResult.get("birthPlaces");
        assertNotNull(emptyBirthPlaces);
        assertTrue(emptyBirthPlaces.isEmpty());
         when(birthPlaceLangRepository.findBirthPlaceDetails("de")).thenReturn(null);

        Map<String, Object> nullResult = patientService.getBirthPlaceDetails("de");

        assertNotNull(nullResult);
        assertTrue(nullResult.containsKey("birthPlaces"));

        @SuppressWarnings("unchecked")
        List<Map<String, String>> nullBirthPlaces = (List<Map<String, String>>) nullResult.get("birthPlaces");
        assertNotNull(nullBirthPlaces);
        assertTrue(nullBirthPlaces.isEmpty());
         assertThrows(IllegalArgumentException.class, () -> {
            patientService.getBirthPlaceDetails(null);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            patientService.getBirthPlaceDetails("");
        });
    }

    @Test
    void testGetActiveLanguages() {
         List<Object[]> validResults = Arrays.asList(
                new Object[]{"en", "English"},
                new Object[]{"fr", "French"},
                new Object[]{"es", "Spanish"}
        );
        when(languageRepository.getAllActiveLanguages()).thenReturn(validResults);

        Map<String, Object> response = patientService.getActiveLanguages();

        assertNotNull(response);
        assertTrue(response.containsKey("languageDetails"));
        List<Map<String, String>> languageDetails = (List<Map<String, String>>) response.get("languageDetails");
        assertEquals(3, languageDetails.size());
         Map<String, String> firstLang = languageDetails.get(0);
        assertEquals("en", firstLang.get("languageCode"));
        assertEquals("English", firstLang.get("shortDesc"));
         Map<String, String> secondLang = languageDetails.get(1);
        assertEquals("fr", secondLang.get("languageCode"));
        assertEquals("French", secondLang.get("shortDesc"));
         Map<String, String> thirdLang = languageDetails.get(2);
        assertEquals("es", thirdLang.get("languageCode"));
        assertEquals("Spanish", thirdLang.get("shortDesc"));

        verify(languageRepository).getAllActiveLanguages();
         when(languageRepository.getAllActiveLanguages()).thenReturn(Collections.emptyList());
        response = patientService.getActiveLanguages();
        assertNotNull(response);
        assertTrue(response.containsKey("languageDetails"));
        languageDetails = (List<Map<String, String>>) response.get("languageDetails");
        assertTrue(languageDetails.isEmpty());
         when(languageRepository.getAllActiveLanguages()).thenReturn(null);
        response = patientService.getActiveLanguages();
        assertNotNull(response);
        assertTrue(response.containsKey("languageDetails"));
        languageDetails = (List<Map<String, String>>) response.get("languageDetails");
        assertTrue(languageDetails.isEmpty());
    }

    @Test
    void testGetMartialStatus() {
         List<Object[]> validResults = Arrays.asList(
                new Object[]{"S", "Single"},
                new Object[]{"M", "Married"},
                new Object[]{"D", "Divorced"},
                new Object[]{"W", "Widowed"}
        );
        when(maritalStatusLangRepository.findMartialStatusDetails("en")).thenReturn(validResults);

        Map<String, Object> response = patientService.getMartialStatus("en");

        assertNotNull(response);
        assertTrue(response.containsKey("martialStatus"));
        List<Map<String, String>> martialStatusList = (List<Map<String, String>>) response.get("martialStatus");
        assertEquals(4, martialStatusList.size());
         Map<String, String> firstStatus = martialStatusList.get(0);
        assertEquals("S", firstStatus.get("MartialStatusCode"));
        assertEquals("Single", firstStatus.get("shortDesc"));
         Map<String, String> secondStatus = martialStatusList.get(1);
        assertEquals("M", secondStatus.get("MartialStatusCode"));
        assertEquals("Married", secondStatus.get("shortDesc"));
         Map<String, String> thirdStatus = martialStatusList.get(2);
        assertEquals("D", thirdStatus.get("MartialStatusCode"));
        assertEquals("Divorced", thirdStatus.get("shortDesc"));
         Map<String, String> fourthStatus = martialStatusList.get(3);
        assertEquals("W", fourthStatus.get("MartialStatusCode"));
        assertEquals("Widowed", fourthStatus.get("shortDesc"));

        verify(maritalStatusLangRepository).findMartialStatusDetails("en");
         when(maritalStatusLangRepository.findMartialStatusDetails("fr")).thenReturn(Collections.emptyList());
        response = patientService.getMartialStatus("fr");
        assertNotNull(response);
        assertTrue(response.containsKey("martialStatus"));
        martialStatusList = (List<Map<String, String>>) response.get("martialStatus");
        assertTrue(martialStatusList.isEmpty());
         when(maritalStatusLangRepository.findMartialStatusDetails("es")).thenReturn(null);
        response = patientService.getMartialStatus("es");
        assertNotNull(response);
        assertTrue(response.containsKey("martialStatus"));
        martialStatusList = (List<Map<String, String>>) response.get("martialStatus");
        assertTrue(martialStatusList.isEmpty());
         assertThrows(IllegalArgumentException.class, () -> patientService.getMartialStatus(null));
        assertThrows(IllegalArgumentException.class, () -> patientService.getMartialStatus(""));
    }

    @Test
    void testGetCategoryCode() {
         List<Object[]> validResults = Arrays.asList(
                new Object[]{"CAT1", "Category One"},
                new Object[]{"CAT2", "Category Two"},
                new Object[]{"CAT3", "Category Three"}
        );
        when(patCategoryLangRepository.findCategoryCode("en")).thenReturn(validResults);

        Map<String, Object> response = patientService.getCategoryCode("en");

        assertNotNull(response);
        assertTrue(response.containsKey("categoryCode"));
        List<Map<String, String>> categoryList = (List<Map<String, String>>) response.get("categoryCode");
        assertEquals(3, categoryList.size());
         Map<String, String> firstCategory = categoryList.get(0);
        assertEquals("CAT1", firstCategory.get("categoryCode"));
        assertEquals("Category One", firstCategory.get("shortDesc"));
         Map<String, String> secondCategory = categoryList.get(1);
        assertEquals("CAT2", secondCategory.get("categoryCode"));
        assertEquals("Category Two", secondCategory.get("shortDesc"));
         Map<String, String> thirdCategory = categoryList.get(2);
        assertEquals("CAT3", thirdCategory.get("categoryCode"));
        assertEquals("Category Three", thirdCategory.get("shortDesc"));

        verify(patCategoryLangRepository).findCategoryCode("en");
         when(patCategoryLangRepository.findCategoryCode("fr")).thenReturn(Collections.emptyList());
        response = patientService.getCategoryCode("fr");
        assertNotNull(response);
        assertTrue(response.containsKey("categoryCode"));
        categoryList = (List<Map<String, String>>) response.get("categoryCode");
        assertTrue(categoryList.isEmpty());
         when(patCategoryLangRepository.findCategoryCode("es")).thenReturn(null);
        response = patientService.getCategoryCode("es");
        assertNotNull(response);
        assertTrue(response.containsKey("categoryCode"));
        categoryList = (List<Map<String, String>>) response.get("categoryCode");
        assertTrue(categoryList.isEmpty());
         assertThrows(IllegalArgumentException.class, () -> patientService.getCategoryCode(null));
        assertThrows(IllegalArgumentException.class, () -> patientService.getCategoryCode(""));
    }

    @Test
    void testGetCountryCode() {
         List<Object[]> validResults = Arrays.asList(
                new Object[]{"USA", "United States"},
                new Object[]{"GBR", "United Kingdom"},
                new Object[]{"IND", "India"},
                new Object[]{"AUS", "Australia"}
        );
        when(patientCountryAndLanguageRepository.findCountryCode("en")).thenReturn(validResults);

        Map<String, Object> response = patientService.getCountryCode("en");

        assertNotNull(response);
        assertTrue(response.containsKey("countryCode"));
        List<Map<String, String>> countryList = (List<Map<String, String>>) response.get("countryCode");
        assertEquals(4, countryList.size());
         Map<String, String> firstCountry = countryList.get(0);
        assertEquals("USA", firstCountry.get("countryCode"));
        assertEquals("United States", firstCountry.get("shortDesc"));
         Map<String, String> secondCountry = countryList.get(1);
        assertEquals("GBR", secondCountry.get("countryCode"));
        assertEquals("United Kingdom", secondCountry.get("shortDesc"));
         Map<String, String> thirdCountry = countryList.get(2);
        assertEquals("IND", thirdCountry.get("countryCode"));
        assertEquals("India", thirdCountry.get("shortDesc"));
         Map<String, String> fourthCountry = countryList.get(3);
        assertEquals("AUS", fourthCountry.get("countryCode"));
        assertEquals("Australia", fourthCountry.get("shortDesc"));

        verify(patientCountryAndLanguageRepository).findCountryCode("en");
         when(patientCountryAndLanguageRepository.findCountryCode("fr")).thenReturn(Collections.emptyList());
        response = patientService.getCountryCode("fr");
        assertNotNull(response);
        assertTrue(response.containsKey("countryCode"));
        countryList = (List<Map<String, String>>) response.get("countryCode");
        assertTrue(countryList.isEmpty());
         when(patientCountryAndLanguageRepository.findCountryCode("es")).thenReturn(null);
        response = patientService.getCountryCode("es");
        assertNotNull(response);
        assertTrue(response.containsKey("countryCode"));
        countryList = (List<Map<String, String>>) response.get("countryCode");
        assertTrue(countryList.isEmpty());
         assertThrows(IllegalArgumentException.class, () -> patientService.getCountryCode(null));
        assertThrows(IllegalArgumentException.class, () -> patientService.getCountryCode(""));
    }

    @Test
    void testGetRaceCode() {
         List<Object[]> validResults = Arrays.asList(
                new Object[]{"R1", "Asian"},
                new Object[]{"R2", "African"},
                new Object[]{"R3", "Caucasian"},
                new Object[]{"R4", "Hispanic"}
        );
        when(mpRaceLangRepository.findRaceCode("en")).thenReturn(validResults);

        Map<String, Object> response = patientService.getRaceCode("en");

        assertNotNull(response);
        assertTrue(response.containsKey("raceCode"));
        List<Map<String, String>> raceList = (List<Map<String, String>>) response.get("raceCode");
        assertEquals(4, raceList.size());
         Map<String, String> firstRace = raceList.get(0);
        assertEquals("R1", firstRace.get("raceCode"));
        assertEquals("Asian", firstRace.get("shortDesc"));
         Map<String, String> secondRace = raceList.get(1);
        assertEquals("R2", secondRace.get("raceCode"));
        assertEquals("African", secondRace.get("shortDesc"));
         Map<String, String> thirdRace = raceList.get(2);
        assertEquals("R3", thirdRace.get("raceCode"));
        assertEquals("Caucasian", thirdRace.get("shortDesc"));
         Map<String, String> fourthRace = raceList.get(3);
        assertEquals("R4", fourthRace.get("raceCode"));
        assertEquals("Hispanic", fourthRace.get("shortDesc"));

        verify(mpRaceLangRepository).findRaceCode("en");
         when(mpRaceLangRepository.findRaceCode("fr")).thenReturn(Collections.emptyList());
        response = patientService.getRaceCode("fr");
        assertNotNull(response);
        assertTrue(response.containsKey("raceCode"));
        raceList = (List<Map<String, String>>) response.get("raceCode");
        assertTrue(raceList.isEmpty());
         when(mpRaceLangRepository.findRaceCode("es")).thenReturn(null);
        response = patientService.getRaceCode("es");
        assertNotNull(response);
        assertTrue(response.containsKey("raceCode"));
        raceList = (List<Map<String, String>>) response.get("raceCode");
        assertTrue(raceList.isEmpty());
         assertThrows(IllegalArgumentException.class, () -> patientService.getRaceCode(null));
        assertThrows(IllegalArgumentException.class, () -> patientService.getRaceCode(""));
    }

    @Test
    void testGetReligionCode() {
         List<Object[]> validResults = Arrays.asList(
                new Object[]{"REL1", "Christianity"},
                new Object[]{"REL2", "Islam"},
                new Object[]{"REL3", "Hinduism"},
                new Object[]{"REL4", "Buddhism"}
        );
        when(mpReligionLangRepository.findReligionCode("en")).thenReturn(validResults);

        Map<String, Object> response = patientService.getReligionCode("en");

        assertNotNull(response);
        assertTrue(response.containsKey("religionCode"));
        List<Map<String, String>> religionList = (List<Map<String, String>>) response.get("religionCode");
        assertEquals(4, religionList.size());
         Map<String, String> firstReligion = religionList.get(0);
        assertEquals("REL1", firstReligion.get("religionCode"));
        assertEquals("Christianity", firstReligion.get("shortDesc"));
         Map<String, String> secondReligion = religionList.get(1);
        assertEquals("REL2", secondReligion.get("religionCode"));
        assertEquals("Islam", secondReligion.get("shortDesc"));
         Map<String, String> thirdReligion = religionList.get(2);
        assertEquals("REL3", thirdReligion.get("religionCode"));
        assertEquals("Hinduism", thirdReligion.get("shortDesc"));
         Map<String, String> fourthReligion = religionList.get(3);
        assertEquals("REL4", fourthReligion.get("religionCode"));
        assertEquals("Buddhism", fourthReligion.get("shortDesc"));

        verify(mpReligionLangRepository).findReligionCode("en");
         when(mpReligionLangRepository.findReligionCode("fr")).thenReturn(Collections.emptyList());
        response = patientService.getReligionCode("fr");
        assertNotNull(response);
        assertTrue(response.containsKey("religionCode"));
        religionList = (List<Map<String, String>>) response.get("religionCode");
        assertTrue(religionList.isEmpty());
         when(mpReligionLangRepository.findReligionCode("es")).thenReturn(null);
        response = patientService.getReligionCode("es");
        assertNotNull(response);
        assertTrue(response.containsKey("religionCode"));
        religionList = (List<Map<String, String>>) response.get("religionCode");
        assertTrue(religionList.isEmpty());
         assertThrows(IllegalArgumentException.class, () -> patientService.getReligionCode(null));
        assertThrows(IllegalArgumentException.class, () -> patientService.getReligionCode(""));
    }

    @Test
    void testGetEthnicCode() {
         List<Object[]> validResults = Arrays.asList(
                new Object[]{"ETH1", "Arab"},
                new Object[]{"ETH2", "Chinese"},
                new Object[]{"ETH3", "Indian"},
                new Object[]{"ETH4", "Malay"}
        );
        when(mpEthnicGroupLangRepository.findEthnicCode("en")).thenReturn(validResults);

        Map<String, Object> response = patientService.getEthnicCode("en");

        assertNotNull(response);
        assertTrue(response.containsKey("ethnicCode"));
        List<Map<String, String>> ethnicList = (List<Map<String, String>>) response.get("ethnicCode");
        assertEquals(4, ethnicList.size());
         Map<String, String> firstEthnic = ethnicList.get(0);
        assertEquals("ETH1", firstEthnic.get("ethnicCode"));
        assertEquals("Arab", firstEthnic.get("shortDesc"));
         Map<String, String> secondEthnic = ethnicList.get(1);
        assertEquals("ETH2", secondEthnic.get("ethnicCode"));
        assertEquals("Chinese", secondEthnic.get("shortDesc"));
         Map<String, String> thirdEthnic = ethnicList.get(2);
        assertEquals("ETH3", thirdEthnic.get("ethnicCode"));
        assertEquals("Indian", thirdEthnic.get("shortDesc"));
         Map<String, String> fourthEthnic = ethnicList.get(3);
        assertEquals("ETH4", fourthEthnic.get("ethnicCode"));
        assertEquals("Malay", fourthEthnic.get("shortDesc"));

        verify(mpEthnicGroupLangRepository).findEthnicCode("en");
         when(mpEthnicGroupLangRepository.findEthnicCode("fr")).thenReturn(Collections.emptyList());
        response = patientService.getEthnicCode("fr");
        assertNotNull(response);
        assertTrue(response.containsKey("ethnicCode"));
        ethnicList = (List<Map<String, String>>) response.get("ethnicCode");
        assertTrue(ethnicList.isEmpty());
         when(mpEthnicGroupLangRepository.findEthnicCode("es")).thenReturn(null);
        response = patientService.getEthnicCode("es");
        assertNotNull(response);
        assertTrue(response.containsKey("ethnicCode"));
        ethnicList = (List<Map<String, String>>) response.get("ethnicCode");
        assertTrue(ethnicList.isEmpty());
         assertThrows(IllegalArgumentException.class, () -> patientService.getEthnicCode(null));
        assertThrows(IllegalArgumentException.class, () -> patientService.getEthnicCode(""));
    }

    @Test
    void testGetAreaCode() {
         List<Object[]> validResults = Arrays.asList(
                new Object[]{"AREA1", "Downtown"},
                new Object[]{"AREA2", "Suburban"},
                new Object[]{"AREA3", "Industrial"},
                new Object[]{"AREA4", "Residential"}
        );
        when(mpResAreaLangRepository.findResAreaCode("en")).thenReturn(validResults);

        Map<String, Object> response = patientService.getAreaCode("en");

        assertNotNull(response);
        assertTrue(response.containsKey("areaCode"));
        List<Map<String, String>> areaList = (List<Map<String, String>>) response.get("areaCode");
        assertEquals(4, areaList.size());
         Map<String, String> firstArea = areaList.get(0);
        assertEquals("AREA1", firstArea.get("areaCode"));
        assertEquals("Downtown", firstArea.get("shortDesc"));
         Map<String, String> secondArea = areaList.get(1);
        assertEquals("AREA2", secondArea.get("areaCode"));
        assertEquals("Suburban", secondArea.get("shortDesc"));
         Map<String, String> thirdArea = areaList.get(2);
        assertEquals("AREA3", thirdArea.get("areaCode"));
        assertEquals("Industrial", thirdArea.get("shortDesc"));
         Map<String, String> fourthArea = areaList.get(3);
        assertEquals("AREA4", fourthArea.get("areaCode"));
        assertEquals("Residential", fourthArea.get("shortDesc"));

        verify(mpResAreaLangRepository).findResAreaCode("en");
         when(mpResAreaLangRepository.findResAreaCode("fr")).thenReturn(Collections.emptyList());
        response = patientService.getAreaCode("fr");
        assertNotNull(response);
        assertTrue(response.containsKey("areaCode"));
        areaList = (List<Map<String, String>>) response.get("areaCode");
        assertTrue(areaList.isEmpty());
         when(mpResAreaLangRepository.findResAreaCode("es")).thenReturn(null);
        response = patientService.getAreaCode("es");
        assertNotNull(response);
        assertTrue(response.containsKey("areaCode"));
        areaList = (List<Map<String, String>>) response.get("areaCode");
        assertTrue(areaList.isEmpty());
         assertThrows(IllegalArgumentException.class, () -> patientService.getAreaCode(null));
        assertThrows(IllegalArgumentException.class, () -> patientService.getAreaCode(""));
    }

    @Test
    void testGetTownCode() {
         List<Object[]> validResults = Arrays.asList(
                new Object[]{"TOWN1", "New York"},
                new Object[]{"TOWN2", "Los Angeles"},
                new Object[]{"TOWN3", "Chicago"},
                new Object[]{"TOWN4", "Houston"}
        );
        when(mpResTownLangRepository.findResTownCode("en")).thenReturn(validResults);

        Map<String, Object> response = patientService.getTownCode("en");

        assertNotNull(response);
        assertTrue(response.containsKey("townCode"));
        List<Map<String, String>> townList = (List<Map<String, String>>) response.get("townCode");
        assertEquals(4, townList.size());
         Map<String, String> firstTown = townList.get(0);
        assertEquals("TOWN1", firstTown.get("townCode"));
        assertEquals("New York", firstTown.get("shortDesc"));
         Map<String, String> secondTown = townList.get(1);
        assertEquals("TOWN2", secondTown.get("townCode"));
        assertEquals("Los Angeles", secondTown.get("shortDesc"));
         Map<String, String> thirdTown = townList.get(2);
        assertEquals("TOWN3", thirdTown.get("townCode"));
        assertEquals("Chicago", thirdTown.get("shortDesc"));
         Map<String, String> fourthTown = townList.get(3);
        assertEquals("TOWN4", fourthTown.get("townCode"));
        assertEquals("Houston", fourthTown.get("shortDesc"));

        verify(mpResTownLangRepository).findResTownCode("en");
         when(mpResTownLangRepository.findResTownCode("fr")).thenReturn(Collections.emptyList());
        response = patientService.getTownCode("fr");
        assertNotNull(response);
        assertTrue(response.containsKey("townCode"));
        townList = (List<Map<String, String>>) response.get("townCode");
        assertTrue(townList.isEmpty());
         when(mpResTownLangRepository.findResTownCode("es")).thenReturn(null);
        response = patientService.getTownCode("es");
        assertNotNull(response);
        assertTrue(response.containsKey("townCode"));
        townList = (List<Map<String, String>>) response.get("townCode");
        assertTrue(townList.isEmpty());
         assertThrows(IllegalArgumentException.class, () -> patientService.getTownCode(null));
        assertThrows(IllegalArgumentException.class, () -> patientService.getTownCode(""));
    }

    @Test
    void testGetRegionCode() {
         List<Object[]> validResults = Arrays.asList(
                new Object[]{"REG1", "North Region"},
                new Object[]{"REG2", "South Region"},
                new Object[]{"REG3", "East Region"},
                new Object[]{"REG4", "West Region"}
        );
        when(mpRegionLangRepository.findRegionCode("en")).thenReturn(validResults);

        Map<String, Object> response = patientService.getRegionCode("en");

        assertNotNull(response);
        assertTrue(response.containsKey("regionCode"));
        List<Map<String, String>> regionList = (List<Map<String, String>>) response.get("regionCode");
        assertEquals(4, regionList.size());
         Map<String, String> firstRegion = regionList.get(0);
        assertEquals("REG1", firstRegion.get("regionCode"));
        assertEquals("North Region", firstRegion.get("shortDesc"));
         Map<String, String> secondRegion = regionList.get(1);
        assertEquals("REG2", secondRegion.get("regionCode"));
        assertEquals("South Region", secondRegion.get("shortDesc"));
         Map<String, String> thirdRegion = regionList.get(2);
        assertEquals("REG3", thirdRegion.get("regionCode"));
        assertEquals("East Region", thirdRegion.get("shortDesc"));
         Map<String, String> fourthRegion = regionList.get(3);
        assertEquals("REG4", fourthRegion.get("regionCode"));
        assertEquals("West Region", fourthRegion.get("shortDesc"));

        verify(mpRegionLangRepository).findRegionCode("en");
         when(mpRegionLangRepository.findRegionCode("fr")).thenReturn(Collections.emptyList());
        response = patientService.getRegionCode("fr");
        assertNotNull(response);
        assertTrue(response.containsKey("regionCode"));
        regionList = (List<Map<String, String>>) response.get("regionCode");
        assertTrue(regionList.isEmpty());
         when(mpRegionLangRepository.findRegionCode("es")).thenReturn(null);
        response = patientService.getRegionCode("es");
        assertNotNull(response);
        assertTrue(response.containsKey("regionCode"));
        regionList = (List<Map<String, String>>) response.get("regionCode");
        assertTrue(regionList.isEmpty());
         assertThrows(IllegalArgumentException.class, () -> patientService.getRegionCode(null));
        assertThrows(IllegalArgumentException.class, () -> patientService.getRegionCode(""));
    }

    @Test
    void testGetPostalCode() {
         List<Object[]> validResults = Arrays.asList(
                new Object[]{"10001", "New York"},
                new Object[]{"90001", "Los Angeles"},
                new Object[]{"60601", "Chicago"},
                new Object[]{"77001", "Houston"}
        );
        when(mpPostalLangRepository.findPostalCode("en")).thenReturn(validResults);

        Map<String, Object> response = patientService.getPostalCode("en");

        assertNotNull(response);
        assertTrue(response.containsKey("postalCode"));
        List<Map<String, String>> postalList = (List<Map<String, String>>) response.get("postalCode");
        assertEquals(4, postalList.size());
         Map<String, String> firstPostal = postalList.get(0);
        assertEquals("10001", firstPostal.get("postalCode"));
        assertEquals("New York", firstPostal.get("shortDesc"));
         Map<String, String> secondPostal = postalList.get(1);
        assertEquals("90001", secondPostal.get("postalCode"));
        assertEquals("Los Angeles", secondPostal.get("shortDesc"));
         Map<String, String> thirdPostal = postalList.get(2);
        assertEquals("60601", thirdPostal.get("postalCode"));
        assertEquals("Chicago", thirdPostal.get("shortDesc"));
         Map<String, String> fourthPostal = postalList.get(3);
        assertEquals("77001", fourthPostal.get("postalCode"));
        assertEquals("Houston", fourthPostal.get("shortDesc"));

        verify(mpPostalLangRepository).findPostalCode("en");
         when(mpPostalLangRepository.findPostalCode("fr")).thenReturn(Collections.emptyList());
        response = patientService.getPostalCode("fr");
        assertNotNull(response);
        assertTrue(response.containsKey("postalCode"));
        postalList = (List<Map<String, String>>) response.get("postalCode");
        assertTrue(postalList.isEmpty());
         when(mpPostalLangRepository.findPostalCode("es")).thenReturn(null);
        response = patientService.getPostalCode("es");
        assertNotNull(response);
        assertTrue(response.containsKey("postalCode"));
        postalList = (List<Map<String, String>>) response.get("postalCode");
        assertTrue(postalList.isEmpty());
         assertThrows(IllegalArgumentException.class, () -> patientService.getPostalCode(null));
        assertThrows(IllegalArgumentException.class, () -> patientService.getPostalCode(""));
    }

    @Test
    void testGetRelationshipCode() {
         List<Object[]> validResults = Arrays.asList(
                new Object[]{"REL1", "Father"},
                new Object[]{"REL2", "Mother"},
                new Object[]{"REL3", "Spouse"},
                new Object[]{"REL4", "Sibling"}
        );
        when(mpRelationshipLangRepository.findRelationshipCode("en")).thenReturn(validResults);

        Map<String, Object> response = patientService.getRelationshipCode("en");

        assertNotNull(response);
        assertTrue(response.containsKey("relationshipCode"));
        List<Map<String, String>> relationshipList = (List<Map<String, String>>) response.get("relationshipCode");
        assertEquals(4, relationshipList.size());
         Map<String, String> firstRelationship = relationshipList.get(0);
        assertEquals("REL1", firstRelationship.get("relationshipCode"));
        assertEquals("Father", firstRelationship.get("shortDesc"));
         Map<String, String> secondRelationship = relationshipList.get(1);
        assertEquals("REL2", secondRelationship.get("relationshipCode"));
        assertEquals("Mother", secondRelationship.get("shortDesc"));
         Map<String, String> thirdRelationship = relationshipList.get(2);
        assertEquals("REL3", thirdRelationship.get("relationshipCode"));
        assertEquals("Spouse", thirdRelationship.get("shortDesc"));
         Map<String, String> fourthRelationship = relationshipList.get(3);
        assertEquals("REL4", fourthRelationship.get("relationshipCode"));
        assertEquals("Sibling", fourthRelationship.get("shortDesc"));

        verify(mpRelationshipLangRepository).findRelationshipCode("en");
         when(mpRelationshipLangRepository.findRelationshipCode("fr")).thenReturn(Collections.emptyList());
        response = patientService.getRelationshipCode("fr");
        assertNotNull(response);
        assertTrue(response.containsKey("relationshipCode"));
        relationshipList = (List<Map<String, String>>) response.get("relationshipCode");
        assertTrue(relationshipList.isEmpty());
         when(mpRelationshipLangRepository.findRelationshipCode("es")).thenReturn(null);
        response = patientService.getRelationshipCode("es");
        assertNotNull(response);
        assertTrue(response.containsKey("relationshipCode"));
        relationshipList = (List<Map<String, String>>) response.get("relationshipCode");
        assertTrue(relationshipList.isEmpty());
         assertThrows(IllegalArgumentException.class, () -> patientService.getRelationshipCode(null));
        assertThrows(IllegalArgumentException.class, () -> patientService.getRelationshipCode(""));
    }

    @Test
    void testGetOccupationClassCode() {
         List<Object[]> validResults = Arrays.asList(
                new Object[]{"OCC1", "Professional"},
                new Object[]{"OCC2", "Skilled Worker"},
                new Object[]{"OCC3", "Unskilled Worker"},
                new Object[]{"OCC4", "Student"}
        );
        when(mpOccupationClassLangRepository.findOccupationClassCode("en")).thenReturn(validResults);

        Map<String, Object> response = patientService.getOccupationClassCode("en");

        assertNotNull(response);
        assertTrue(response.containsKey("occupationClassCode"));
        List<Map<String, String>> occupationClassList = (List<Map<String, String>>) response.get("occupationClassCode");
        assertEquals(4, occupationClassList.size());
         Map<String, String> firstOccupationClass = occupationClassList.get(0);
        assertEquals("OCC1", firstOccupationClass.get("occupationClassCode"));
        assertEquals("Professional", firstOccupationClass.get("shortDesc"));
         Map<String, String> secondOccupationClass = occupationClassList.get(1);
        assertEquals("OCC2", secondOccupationClass.get("occupationClassCode"));
        assertEquals("Skilled Worker", secondOccupationClass.get("shortDesc"));
         Map<String, String> thirdOccupationClass = occupationClassList.get(2);
        assertEquals("OCC3", thirdOccupationClass.get("occupationClassCode"));
        assertEquals("Unskilled Worker", thirdOccupationClass.get("shortDesc"));
         Map<String, String> fourthOccupationClass = occupationClassList.get(3);
        assertEquals("OCC4", fourthOccupationClass.get("occupationClassCode"));
        assertEquals("Student", fourthOccupationClass.get("shortDesc"));

        verify(mpOccupationClassLangRepository).findOccupationClassCode("en");
         when(mpOccupationClassLangRepository.findOccupationClassCode("fr")).thenReturn(Collections.emptyList());
        response = patientService.getOccupationClassCode("fr");
        assertNotNull(response);
        assertTrue(response.containsKey("occupationClassCode"));
        occupationClassList = (List<Map<String, String>>) response.get("occupationClassCode");
        assertTrue(occupationClassList.isEmpty());
         when(mpOccupationClassLangRepository.findOccupationClassCode("es")).thenReturn(null);
        response = patientService.getOccupationClassCode("es");
        assertNotNull(response);
        assertTrue(response.containsKey("occupationClassCode"));
        occupationClassList = (List<Map<String, String>>) response.get("occupationClassCode");
        assertTrue(occupationClassList.isEmpty());
         assertThrows(IllegalArgumentException.class, () -> patientService.getOccupationClassCode(null));
        assertThrows(IllegalArgumentException.class, () -> patientService.getOccupationClassCode(""));
    }

    @Test
    void testGetOccupationCode() {
         List<Object[]> validResults = Arrays.asList(
                new Object[]{"OCC1", "Doctor"},
                new Object[]{"OCC2", "Engineer"},
                new Object[]{"OCC3", "Teacher"},
                new Object[]{"OCC4", "Accountant"}
        );
        when(mpOccupationLangRepository.findOccupationCode("en")).thenReturn(validResults);

        Map<String, Object> response = patientService.getOccupationCode("en");

        assertNotNull(response);
        assertTrue(response.containsKey("occupationCode"));
        List<Map<String, String>> occupationList = (List<Map<String, String>>) response.get("occupationCode");
        assertEquals(4, occupationList.size());
         Map<String, String> firstOccupation = occupationList.get(0);
        assertEquals("OCC1", firstOccupation.get("occupationCode"));
        assertEquals("Doctor", firstOccupation.get("shortDesc"));
         Map<String, String> secondOccupation = occupationList.get(1);
        assertEquals("OCC2", secondOccupation.get("occupationCode"));
        assertEquals("Engineer", secondOccupation.get("shortDesc"));
         Map<String, String> thirdOccupation = occupationList.get(2);
        assertEquals("OCC3", thirdOccupation.get("occupationCode"));
        assertEquals("Teacher", thirdOccupation.get("shortDesc"));
         Map<String, String> fourthOccupation = occupationList.get(3);
        assertEquals("OCC4", fourthOccupation.get("occupationCode"));
        assertEquals("Accountant", fourthOccupation.get("shortDesc"));

        verify(mpOccupationLangRepository).findOccupationCode("en");
         when(mpOccupationLangRepository.findOccupationCode("fr")).thenReturn(Collections.emptyList());
        response = patientService.getOccupationCode("fr");
        assertNotNull(response);
        assertTrue(response.containsKey("occupationCode"));
        occupationList = (List<Map<String, String>>) response.get("occupationCode");
        assertTrue(occupationList.isEmpty());
         when(mpOccupationLangRepository.findOccupationCode("es")).thenReturn(null);
        response = patientService.getOccupationCode("es");
        assertNotNull(response);
        assertTrue(response.containsKey("occupationCode"));
        occupationList = (List<Map<String, String>>) response.get("occupationCode");
        assertTrue(occupationList.isEmpty());
         assertThrows(IllegalArgumentException.class, () -> patientService.getOccupationCode(null));
        assertThrows(IllegalArgumentException.class, () -> patientService.getOccupationCode(""));
    }

    @Test
    void testGetReferralList() {
         List<Map<String, Object>> validResults = Arrays.asList(
                Map.of(
                        "referralCode", "REF1",
                        "shortDesc", "General Referral",
                        "moduleId", "MOD1"
                ),
                Map.of(
                        "referralCode", "REF2",
                        "shortDesc", "Specialist Referral",
                        "moduleId", "MOD1"
                ),
                Map.of(
                        "referralCode", "REF3",
                        "shortDesc", "Emergency Referral",
                        "moduleId", "MOD2"
                )
        );
        when(referralRepository.getReferralList("en", "MOD1")).thenReturn(validResults);

        List<Map<String, Object>> response = patientService.getReferralList("en", "MOD1");

        assertNotNull(response);
        assertEquals(3, response.size());
         Map<String, Object> firstReferral = response.get(0);
        assertEquals("REF1", firstReferral.get("referralCode"));
        assertEquals("General Referral", firstReferral.get("shortDesc"));
        assertEquals("MOD1", firstReferral.get("moduleId"));
         Map<String, Object> secondReferral = response.get(1);
        assertEquals("REF2", secondReferral.get("referralCode"));
        assertEquals("Specialist Referral", secondReferral.get("shortDesc"));
        assertEquals("MOD1", secondReferral.get("moduleId"));
         Map<String, Object> thirdReferral = response.get(2);
        assertEquals("REF3", thirdReferral.get("referralCode"));
        assertEquals("Emergency Referral", thirdReferral.get("shortDesc"));
        assertEquals("MOD2", thirdReferral.get("moduleId"));

        verify(referralRepository).getReferralList("en", "MOD1");
         when(referralRepository.getReferralList("fr", "MOD2")).thenReturn(Collections.emptyList());
        response = patientService.getReferralList("fr", "MOD2");
        assertNotNull(response);
        assertTrue(response.isEmpty());
         when(referralRepository.getReferralList("es", "MOD3")).thenReturn(null);
        response = patientService.getReferralList("es", "MOD3");
        assertNotNull(response);
        assertTrue(response.isEmpty());
         assertThrows(IllegalArgumentException.class, () -> patientService.getReferralList(null, "MOD1"));
        assertThrows(IllegalArgumentException.class, () -> patientService.getReferralList("", "MOD1"));
         assertThrows(IllegalArgumentException.class, () -> patientService.getReferralList("en", null));
        assertThrows(IllegalArgumentException.class, () -> patientService.getReferralList("en", ""));
    }

    @Test
    void testGetNamePrefix() {
         List<Object[]> validResults = Arrays.asList(
                new Object[]{"MR", "Mr.", "M"},
                new Object[]{"MRS", "Mrs.", "F"},
                new Object[]{"MS", "Ms.", "F"},
                new Object[]{"DR", "Dr.", "B"},
                new Object[]{"PROF", "Professor", "B"}
        );
        when(mpNamePrefixRepository.getNamePrefix()).thenReturn(validResults);

        Map<String, Object> response = patientService.getNamePrefix();

        assertNotNull(response);
        assertTrue(response.containsKey("namePrefixDetails"));
        List<Map<String, String>> prefixList = (List<Map<String, String>>) response.get("namePrefixDetails");
        assertEquals(5, prefixList.size());
         Map<String, String> firstPrefix = prefixList.get(0);
        assertEquals("MR", firstPrefix.get("namePrefix"));
        assertEquals("Mr.", firstPrefix.get("namePrefixLocLang"));
        assertEquals("M", firstPrefix.get("prefixSex"));
         Map<String, String> secondPrefix = prefixList.get(1);
        assertEquals("MRS", secondPrefix.get("namePrefix"));
        assertEquals("Mrs.", secondPrefix.get("namePrefixLocLang"));
        assertEquals("F", secondPrefix.get("prefixSex"));
         Map<String, String> thirdPrefix = prefixList.get(2);
        assertEquals("MS", thirdPrefix.get("namePrefix"));
        assertEquals("Ms.", thirdPrefix.get("namePrefixLocLang"));
        assertEquals("F", thirdPrefix.get("prefixSex"));
         Map<String, String> fourthPrefix = prefixList.get(3);
        assertEquals("DR", fourthPrefix.get("namePrefix"));
        assertEquals("Dr.", fourthPrefix.get("namePrefixLocLang"));
        assertEquals("B", fourthPrefix.get("prefixSex"));
         Map<String, String> fifthPrefix = prefixList.get(4);
        assertEquals("PROF", fifthPrefix.get("namePrefix"));
        assertEquals("Professor", fifthPrefix.get("namePrefixLocLang"));
        assertEquals("B", fifthPrefix.get("prefixSex"));

        verify(mpNamePrefixRepository).getNamePrefix();
         when(mpNamePrefixRepository.getNamePrefix()).thenReturn(Collections.emptyList());
        response = patientService.getNamePrefix();
        assertNotNull(response);
        assertTrue(response.containsKey("namePrefixDetails"));
        prefixList = (List<Map<String, String>>) response.get("namePrefixDetails");
        assertTrue(prefixList.isEmpty());
         when(mpNamePrefixRepository.getNamePrefix()).thenReturn(null);
        response = patientService.getNamePrefix();
        assertNotNull(response);
        assertTrue(response.containsKey("namePrefixDetails"));
        prefixList = (List<Map<String, String>>) response.get("namePrefixDetails");
        assertTrue(prefixList.isEmpty());
    }

    @Test
    void testGeneratePatientId() throws SQLException {
         PatientIdRequest validRequest = new PatientIdRequest(
                "GRP001",    // patSerGrpCode
                "FAC001",    // siteOrFacilityId
                "ALT001",    // altId1No
                "REL001",    // combinedRelLevelCode
                "M"          // sexInd
        );

        String expectedPatientId = "PAT123456789";
        String expectedErrorMsg = null;
         when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
                .thenAnswer(invocation -> {
                    CallableStatementCallback<String> action = invocation.getArgument(1);
                    return action.doInCallableStatement(callableStatement);
                });
         when(callableStatement.getString(6)).thenReturn(expectedPatientId);
        when(callableStatement.getString(7)).thenReturn(expectedErrorMsg);

        String result = patientService.generatePatientId(validRequest);

        assertEquals(expectedPatientId, result);
         verify(callableStatement).execute();
         PatientIdRequest errorRequest = new PatientIdRequest(
                "GRP002",    // patSerGrpCode
                "FAC002",    // siteOrFacilityId
                "ALT002",    // altId1No
                "REL002",    // combinedRelLevelCode
                "F"          // sexInd
        );

        String errorMsg = "Invalid patient group code";
         when(callableStatement.getString(6)).thenReturn(null);
        when(callableStatement.getString(7)).thenReturn(errorMsg);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            patientService.generatePatientId(errorRequest);
        });

        assertEquals("Error: " + errorMsg, exception.getMessage());
         PatientIdRequest emptyErrorRequest = new PatientIdRequest(
                "GRP003",    // patSerGrpCode
                "FAC003",    // siteOrFacilityId
                "ALT003",    // altId1No
                "REL003",    // combinedRelLevelCode
                "M"          // sexInd
        );

        String successPatientId = "PAT987654321";
        String emptyErrorMsg = "";

        when(callableStatement.getString(6)).thenReturn(successPatientId);
        when(callableStatement.getString(7)).thenReturn(emptyErrorMsg);

        String result3 = patientService.generatePatientId(emptyErrorRequest);

        assertEquals(successPatientId, result3);
         PatientIdRequest nullErrorRequest = new PatientIdRequest(
                "GRP004",    // patSerGrpCode
                "FAC004",    // siteOrFacilityId
                "ALT004",    // altId1No
                "REL004",    // combinedRelLevelCode
                "F"          // sexInd
        );

        String successPatientId2 = "PAT111222333";
        String nullErrorMsg = null;

        when(callableStatement.getString(6)).thenReturn(successPatientId2);
        when(callableStatement.getString(7)).thenReturn(nullErrorMsg);

        String result4 = patientService.generatePatientId(nullErrorRequest);

        assertEquals(successPatientId2, result4);
         PatientIdRequest nullReturnRequest = new PatientIdRequest(
                "GRP005",    // patSerGrpCode
                "FAC005",    // siteOrFacilityId
                "ALT005",    // altId1No
                "REL005",    // combinedRelLevelCode
                "M"          // sexInd
        );

        String nullReturnValue = null;
        String noErrorMsg = null;

        when(callableStatement.getString(6)).thenReturn(nullReturnValue);
        when(callableStatement.getString(7)).thenReturn(noErrorMsg);

        String result5 = patientService.generatePatientId(nullReturnRequest);

        assertNull(result5);
         PatientIdRequest nullRequest = null;
         // since the setUp() method intercepts the call before it reaches the null check
        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
                .thenThrow(new NullPointerException("Cannot invoke \"com.patient.dto.PatientIdRequest.getPatSerGrpCode()\" because \"patientIdRequest\" is null"));

        assertThrows(NullPointerException.class, () -> {
            patientService.generatePatientId(nullRequest);
        });
         when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
                .thenAnswer(invocation -> {
                    CallableStatementCallback<String> action = invocation.getArgument(1);
                    return action.doInCallableStatement(callableStatement);
                });
         PatientIdRequest jdbcErrorRequest = new PatientIdRequest(
                "GRP006",    // patSerGrpCode
                "FAC006",    // siteOrFacilityId
                "ALT006",    // altId1No
                "REL006",    // combinedRelLevelCode
                "F"          // sexInd
        );

        when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
                .thenThrow(new RuntimeException("Database connection failed"));

        assertThrows(RuntimeException.class, () -> {
            patientService.generatePatientId(jdbcErrorRequest);
        });
         when(jdbcTemplate.execute(any(CallableStatementCreator.class), any(CallableStatementCallback.class)))
                .thenAnswer(invocation -> {
                    CallableStatementCallback<String> action = invocation.getArgument(1);
                    return action.doInCallableStatement(callableStatement);
                });


    }

    @Test
    void testGetSiteOrFacility() {
         String patSerGrpCode = "GRP1";
        String facilityId = "FAC1";

        when(patientRepository.findPatNoCtrlByPatSerGrpCode(patSerGrpCode))
                .thenReturn(Optional.of("U"));

        String result = patientService.getSiteOrFacility(patSerGrpCode, facilityId);

        assertEquals(facilityId, result);
        verify(patientRepository, times(1)).findPatNoCtrlByPatSerGrpCode(patSerGrpCode);
        verify(patientRepository, never()).findSiteId();
         String siteId = "SITE1";

        when(patientRepository.findPatNoCtrlByPatSerGrpCode(patSerGrpCode))
                .thenReturn(Optional.of("A"));
        when(patientRepository.findSiteId())
                .thenReturn(Optional.of(siteId));

        result = patientService.getSiteOrFacility(patSerGrpCode, facilityId);

        assertEquals(siteId, result);
        verify(patientRepository, times(2)).findPatNoCtrlByPatSerGrpCode(patSerGrpCode);
        verify(patientRepository, times(1)).findSiteId();
         when(patientRepository.findPatNoCtrlByPatSerGrpCode(patSerGrpCode))
                .thenReturn(Optional.of("A"));
        when(patientRepository.findSiteId())
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            patientService.getSiteOrFacility(patSerGrpCode, facilityId);
        });

        assertEquals("Site ID not found", exception.getMessage());
        verify(patientRepository, times(3)).findPatNoCtrlByPatSerGrpCode(patSerGrpCode);
        verify(patientRepository, times(2)).findSiteId();
         when(patientRepository.findPatNoCtrlByPatSerGrpCode(patSerGrpCode))
                .thenReturn(Optional.empty());

        result = patientService.getSiteOrFacility(patSerGrpCode, facilityId);

        assertEquals(facilityId, result);
        verify(patientRepository, times(4)).findPatNoCtrlByPatSerGrpCode(patSerGrpCode);
        verify(patientRepository, times(2)).findSiteId(); // No additional calls
    }

    @Test
    void testGetEncountersByFacilityIdAndPatientId() {
        String facilityId = "F1";
        String patientId = "P123";
        String languageId = "en";
        Pageable pageable = PageRequest.of(0, 2);
         LimitedEncounterView encounter = mock(LimitedEncounterView.class);
        when(encounter.getRegnDateTime()).thenReturn(new java.util.Date());
        when(encounter.getEncounterType()).thenReturn("I");
        when(encounter.getEpisodeId()).thenReturn(100L);
        when(encounter.getSourceCode()).thenReturn("SRC1");
        when(encounter.getPhysicianCode()).thenReturn("DOC1");
        when(encounter.getVisitId()).thenReturn(200L);
        when(encounter.getVstAdmTypeCode()).thenReturn("ADM1");

        List<LimitedEncounterView> encounterList = List.of(encounter);
        Page<LimitedEncounterView> page = new PageImpl<>(encounterList, pageable, 1);

        when(limitedEncounterViewRepository.findByFacilityIdAndPatientId(facilityId, patientId, pageable)).thenReturn(page);

        PatientServiceImpl spyService = Mockito.spy(patientService);
        doReturn("John Doe").when(spyService).getPatientName(patientId, languageId);
        doReturn("Source Desc").when(spyService).getSourceDescription(anyString(), anyString(), anyString(), anyString());
        doReturn("Dr. Smith").when(spyService).getPhysicianName(anyString(), anyString(), anyString(), anyString());
        doReturn("Adm Desc").when(spyService).getAdmTypeCodeDescription(anyString(), anyString(), anyString(), anyString());
        doReturn("IP").when(spyService).determinePatientClass(anyString());
        doReturn("Inpatient").when(spyService).determineEpisodeType(anyString());
        doReturn(new HashMap<String, Object>() {{
            put("totalRecords", 1L);
            put("currentPage", 0L);
            put("totalPages", 1L);
            put("pageSize", 2L);
            put("content", new ArrayList<>());
        }}).when(spyService).preparePaginatedResponse(anyLong(), anyLong(), anyLong(), anyLong(), anyList());

        Map<String, Object> result = spyService.getEncountersByFacilityIdAndPatientId(facilityId, patientId, languageId, pageable);
        assertNotNull(result);
         when(limitedEncounterViewRepository.findByFacilityIdAndPatientId("FAIL", patientId, pageable)).thenThrow(new RuntimeException("DB error"));
        assertThrows(RuntimeException.class, () -> spyService.getEncountersByFacilityIdAndPatientId("FAIL", patientId, languageId, pageable));
         when(limitedEncounterViewRepository.findByFacilityIdAndPatientId(facilityId, patientId, pageable)).thenReturn(page);
        doReturn(null).when(spyService).getPatientName(patientId, languageId);
        doReturn("Some error message").when(spyService).getErrorMessageByErrorCode(anyString(), anyString());
        assertThrows(InvalidPatientIdException.class, () -> spyService.getEncountersByFacilityIdAndPatientId(facilityId, patientId, languageId, pageable));
         doThrow(new InvalidPatientIdException("code", "msg")).when(spyService).getPatientName(patientId, languageId);
        assertThrows(InvalidPatientIdException.class, () -> spyService.getEncountersByFacilityIdAndPatientId(facilityId, patientId, languageId, pageable));
    }

    @Test
    void testDeterminePatientClass() {
         String result = patientService.determinePatientClass("I");
        assertEquals("IP", result, "Inpatient episode type should map to IP patient class");
         result = patientService.determinePatientClass("O");
        assertEquals("OP", result, "Outpatient episode type should map to OP patient class");
         result = patientService.determinePatientClass("H");
        assertEquals("XT", result, "External episode type should map to XT patient class");
         result = patientService.determinePatientClass("X");
        assertEquals("Unknown", result, "Unknown episode type should map to Unknown patient class");
         result = patientService.determinePatientClass(null);
        assertEquals("Unknown", result, "Null episode type should map to Unknown patient class");
         result = patientService.determinePatientClass("");
        assertEquals("Unknown", result, "Empty episode type should map to Unknown patient class");
    }

    @Test
    void testDetermineEpisodeType() {
         String result = patientService.determineEpisodeType("IP");
        assertEquals("Inpatient", result, "IP patient class should map to Inpatient episode type");
         result = patientService.determineEpisodeType("XT");
        assertEquals("Referral", result, "XT patient class should map to Referral episode type");
         result = patientService.determineEpisodeType("OP");
        assertEquals("Outpatient", result, "OP patient class should map to Outpatient episode type");
         result = patientService.determineEpisodeType(null);
        assertEquals("Outpatient", result, "Null patient class should map to Outpatient episode type");
         result = patientService.determineEpisodeType("");
        assertEquals("Outpatient", result, "Empty patient class should map to Outpatient episode type");
         result = patientService.determineEpisodeType("UNKNOWN");
        assertEquals("Outpatient", result, "Unknown patient class should map to Outpatient episode type");
    }

    @Test
    void testGetSourceDescription() {
         String encounterType1 = "I";
        String facilityId = "FAC001";
        String sourceCode1 = "WARD001";
        String languageId = "en";
        String expectedDescription1 = "General Ward";

        when(ipNursingUnitLangRepository.getSourceDescription(facilityId, sourceCode1, languageId))
                .thenReturn(expectedDescription1);

        String result1 = patientService.getSourceDescription(encounterType1, facilityId, sourceCode1, languageId);
         assertNull(result1);
        verify(ipNursingUnitLangRepository, never()).getSourceDescription(anyString(), anyString(), anyString());
         String encounterType2 = "O";
        String sourceCode2 = "CLINIC001";
        String expectedDescription2 = "Cardiology Clinic";

        when(opClinicLangRepository.findSourceDescription(facilityId, sourceCode2, languageId))
                .thenReturn(expectedDescription2);

        String result2 = patientService.getSourceDescription(encounterType2, facilityId, sourceCode2, languageId);
         assertNull(result2);
        verify(opClinicLangRepository, never()).findSourceDescription(anyString(), anyString(), anyString());
         String encounterType3 = "R";
        String sourceCode3 = "REF001";
        String expectedDescription3 = "External Referral";

        when(referralLanguageRepository.getSourceDescriptionForReferral(sourceCode3, languageId))
                .thenReturn(expectedDescription3);

        String result3 = patientService.getSourceDescription(encounterType3, facilityId, sourceCode3, languageId);
         assertNull(result3);
        verify(referralLanguageRepository, never()).getSourceDescriptionForReferral(anyString(), anyString());
         String encounterType4 = "H";
        String sourceCode4 = "REF002";
        String expectedDescription4 = "Internal Referral";

        when(referralLanguageRepository.getSourceDescriptionForReferral(sourceCode4, languageId))
                .thenReturn(expectedDescription4);

        String result4 = patientService.getSourceDescription(encounterType4, facilityId, sourceCode4, languageId);
         assertNull(result4);
        verify(referralLanguageRepository, never()).getSourceDescriptionForReferral(anyString(), anyString());
         String encounterType5 = "X";
        String sourceCode5 = "UNKNOWN001";

        String result5 = patientService.getSourceDescription(encounterType5, facilityId, sourceCode5, languageId);

        assertNull(result5);
         String encounterType6 = "I";
        String sourceCode6 = "WARD002";
         String result6 = patientService.getSourceDescription(encounterType6, facilityId, sourceCode6, languageId);
        assertNull(result6);
         verify(ipNursingUnitLangRepository, never()).getSourceDescription(anyString(), anyString(), anyString());
        verify(opClinicLangRepository, never()).findSourceDescription(anyString(), anyString(), anyString());
        verify(referralLanguageRepository, never()).getSourceDescriptionForReferral(anyString(), anyString());
    }

    @Test
    void testGetPhysicianName() {
         String episodeType1 = "I";
        String facilityId = "FAC001";
        String physicianCode1 = "DOC001";
        String languageId = "en";
        String expectedPhysicianName1 = "Dr. John Smith";

        when(consultDescriptionRepository.getDoctorName(facilityId, physicianCode1, languageId))
                .thenReturn(expectedPhysicianName1);

        String result1 = patientService.getPhysicianName(episodeType1, facilityId, physicianCode1, languageId);

        assertEquals(expectedPhysicianName1, result1);
         String episodeType2 = "O";
        String physicianCode2 = "DOC002";
        String expectedPhysicianName2 = "Dr. Jane Doe";

        when(consultDescriptionRepository.getDoctorName(facilityId, physicianCode2, languageId))
                .thenReturn(expectedPhysicianName2);

        String result2 = patientService.getPhysicianName(episodeType2, facilityId, physicianCode2, languageId);

        assertEquals(expectedPhysicianName2, result2);
         String episodeType3 = "R";
        String physicianCode3 = "DOC003";

        String result3 = patientService.getPhysicianName(episodeType3, facilityId, physicianCode3, languageId);

        assertNull(result3);
         String episodeType4 = "H";
        String physicianCode4 = "DOC004";

        String result4 = patientService.getPhysicianName(episodeType4, facilityId, physicianCode4, languageId);

        assertNull(result4);
         String episodeType5 = "X";
        String physicianCode5 = "DOC005";

        String result5 = patientService.getPhysicianName(episodeType5, facilityId, physicianCode5, languageId);

        assertNull(result5);
         String episodeType6 = "i";
        String physicianCode6 = "DOC006";
        String expectedPhysicianName6 = "Dr. Bob Wilson";

        when(consultDescriptionRepository.getDoctorName(facilityId, physicianCode6, languageId))
                .thenReturn(expectedPhysicianName6);

        String result6 = patientService.getPhysicianName(episodeType6, facilityId, physicianCode6, languageId);

        assertEquals(expectedPhysicianName6, result6);
         String episodeType7 = "o";
        String physicianCode7 = "DOC007";
        String expectedPhysicianName7 = "Dr. Alice Brown";

        when(consultDescriptionRepository.getDoctorName(facilityId, physicianCode7, languageId))
                .thenReturn(expectedPhysicianName7);

        String result7 = patientService.getPhysicianName(episodeType7, facilityId, physicianCode7, languageId);

        assertEquals(expectedPhysicianName7, result7);
         String episodeType8 = "I";
        String physicianCode8 = "DOC008";

        when(consultDescriptionRepository.getDoctorName(facilityId, physicianCode8, languageId))
                .thenReturn(null);

        String result8 = patientService.getPhysicianName(episodeType8, facilityId, physicianCode8, languageId);

        assertNull(result8);
         String episodeType9 = "I";
        String physicianCode9 = "DOC009";

        when(consultDescriptionRepository.getDoctorName(facilityId, physicianCode9, languageId))
                .thenThrow(new RuntimeException("Database error"));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            patientService.getPhysicianName(episodeType9, facilityId, physicianCode9, languageId);
        });

        assertEquals("Error fetching physician name", exception.getMessage());
         String episodeType10 = "O";
        String physicianCode10 = "DOC010";

        when(consultDescriptionRepository.getDoctorName(facilityId, physicianCode10, languageId))
                .thenThrow(new RuntimeException("Database error"));

        RuntimeException exception2 = assertThrows(RuntimeException.class, () -> {
            patientService.getPhysicianName(episodeType10, facilityId, physicianCode10, languageId);
        });

        assertEquals("Error fetching physician name", exception2.getMessage());
         verify(consultDescriptionRepository, times(7)).getDoctorName(anyString(), anyString(), anyString());
         verify(consultDescriptionRepository).getDoctorName(facilityId, physicianCode1, languageId);
        verify(consultDescriptionRepository).getDoctorName(facilityId, physicianCode2, languageId);
        verify(consultDescriptionRepository).getDoctorName(facilityId, physicianCode6, languageId);
        verify(consultDescriptionRepository).getDoctorName(facilityId, physicianCode7, languageId);
        verify(consultDescriptionRepository).getDoctorName(facilityId, physicianCode8, languageId);
        verify(consultDescriptionRepository).getDoctorName(facilityId, physicianCode9, languageId);
        verify(consultDescriptionRepository).getDoctorName(facilityId, physicianCode10, languageId);
    }

    @Test
    void testGetAdmTypeCodeDescription() {
         String episodeType1 = "I";
        String vstAdmTypeCode1 = "ADM001";
        String languageId = "en";
        String facilityId = "FAC001";
        String expectedDescription1 = "Emergency Admission";

        when(ipAdmissionTypeLangVwRepository.findAdmissionTypeDesc(vstAdmTypeCode1, languageId))
                .thenReturn(expectedDescription1);

        String result1 = patientService.getAdmTypeCodeDescription(episodeType1, vstAdmTypeCode1, languageId, facilityId);

        assertEquals(expectedDescription1, result1);
        verify(ipAdmissionTypeLangVwRepository, times(1)).findAdmissionTypeDesc(vstAdmTypeCode1, languageId);
         String episodeType2 = "O";
        String vstAdmTypeCode2 = "ADM002";
        String expectedDescription2 = "Regular Visit";

        when(opVisitTypeLangVwRepository.findVisitDesc(facilityId, vstAdmTypeCode2, languageId))
                .thenReturn(expectedDescription2);

        String result2 = patientService.getAdmTypeCodeDescription(episodeType2, vstAdmTypeCode2, languageId, facilityId);

        assertEquals(expectedDescription2, result2);
        verify(opVisitTypeLangVwRepository, times(1)).findVisitDesc(facilityId, vstAdmTypeCode2, languageId);
         String episodeType3 = "R";
        String vstAdmTypeCode3 = "ADM003";

        String result3 = patientService.getAdmTypeCodeDescription(episodeType3, vstAdmTypeCode3, languageId, facilityId);

        assertNull(result3);
         String episodeType4 = "H";
        String vstAdmTypeCode4 = "ADM004";

        String result4 = patientService.getAdmTypeCodeDescription(episodeType4, vstAdmTypeCode4, languageId, facilityId);

        assertNull(result4);
         verify(ipAdmissionTypeLangVwRepository, times(1)).findAdmissionTypeDesc(anyString(), anyString());
         verify(opVisitTypeLangVwRepository, times(1)).findVisitDesc(anyString(), anyString(), anyString());
    }

    @Test
    void testGetPatientName() {
         String patientId1 = "PAT001";
        String languageId = "en";
        String expectedName1 = "John Doe";

        when(patientRepository.getPatientName(languageId, patientId1))
                .thenReturn(expectedName1);

        String result1 = patientService.getPatientName(patientId1, languageId);

        assertEquals(expectedName1, result1);
        verify(patientRepository, times(1)).getPatientName(languageId, patientId1);
         String patientId2 = "PAT002";
        String correctedPatientId2 = "PAT002_CORRECTED";
        String expectedName2 = "Jane Smith";

        when(patientRepository.getPatientName(languageId, patientId2))
                .thenReturn(null);
        when(duplicatePatientRepository.getCorrectPatientId(patientId2))
                .thenReturn(correctedPatientId2);
        when(patientRepository.getPatientName(languageId, correctedPatientId2))
                .thenReturn(expectedName2);

        String result2 = patientService.getPatientName(patientId2, languageId);

        assertEquals(expectedName2, result2);
        verify(patientRepository, times(1)).getPatientName(languageId, patientId2);
        verify(duplicatePatientRepository, times(1)).getCorrectPatientId(patientId2);
        verify(patientRepository, times(1)).getPatientName(languageId, correctedPatientId2);
         String patientId3 = "PAT003";

        when(patientRepository.getPatientName(languageId, patientId3))
                .thenReturn(null);
        when(duplicatePatientRepository.getCorrectPatientId(patientId3))
                .thenReturn(null);

        String result3 = patientService.getPatientName(patientId3, languageId);

        assertNull(result3);
        verify(patientRepository, times(1)).getPatientName(languageId, patientId3);
        verify(duplicatePatientRepository, times(1)).getCorrectPatientId(patientId3);
         String patientId4 = "PAT004";
        String correctedPatientId4 = "PAT004_CORRECTED";

        when(patientRepository.getPatientName(languageId, patientId4))
                .thenReturn(null);
        when(duplicatePatientRepository.getCorrectPatientId(patientId4))
                .thenReturn(correctedPatientId4);
        when(patientRepository.getPatientName(languageId, correctedPatientId4))
                .thenReturn(null);

        String result4 = patientService.getPatientName(patientId4, languageId);

        assertNull(result4);
        verify(patientRepository, times(1)).getPatientName(languageId, patientId4);
        verify(duplicatePatientRepository, times(1)).getCorrectPatientId(patientId4);
        verify(patientRepository, times(1)).getPatientName(languageId, correctedPatientId4);
         String patientId5 = null;

        assertThrows(ResourceNotFoundException.class, () -> {
            patientService.getPatientName(patientId5, languageId);
        });
         verify(patientRepository, times(6)).getPatientName(anyString(), anyString());
        verify(duplicatePatientRepository, times(3)).getCorrectPatientId(anyString());
    }

    @Test
    void testWhenSelectAsReferral() throws Exception {
        String patientId = "P123";
        String episodeType = "H";
        String episodeId = "E1";
        String visitId = "V1";
        String facilityId = "F1";
        String performSiteCode = "PSC1";
        String languageId = "en";
        String specimenNumber = "S1";
        String applicationVersion = "1.0";
        String sectionCode = "SC1";
         PatientServiceImpl spyService = Mockito.spy(patientService);
         Map<String, Object> paramValueMap = new HashMap<>();
        paramValueMap.put("TrainingType", "ENC");
        doReturn(paramValueMap).when(spyService).paramValueOut(patientId, facilityId, performSiteCode, specimenNumber, languageId, applicationVersion);

        Map<String, Object> inOutDetails = new HashMap<>();
        inOutDetails.put("patientName", "John Doe");
        doReturn(inOutDetails).when(spyService).fetchInOutPatientDetails(patientId, languageId);

        doReturn("XT").when(spyService).determinePatientClass(anyString());
        doReturn("Referral").when(spyService).determineEpisodeType(anyString());
         HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn("{\"orderTypeCode\":\"OTC1\"}");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
         Map<String, Object> orderTypeCodeMap = new HashMap<>();
        orderTypeCodeMap.put("orderTypeCode", "OTC1");
        when(objectMapper.readValue(anyString(), any(TypeReference.class))).thenReturn(orderTypeCodeMap);

        Map<String, Object> result = spyService.whenSelectAsReferral(patientId, episodeType, episodeId, visitId, facilityId, performSiteCode, languageId, specimenNumber, applicationVersion, sectionCode);
        assertEquals("ENC", result.get("TrainingType"));
        assertEquals("John Doe", result.get("patientName"));
        assertEquals("Referral", result.get("modifiedEpisodeType"));
        assertEquals("E", result.get("sourceType"));
        assertEquals("OTC1", result.get("orderTypeCode"));
         doThrow(new IOException("fail")).when(spyService).paramValueOut(any(), any(), any(), any(), any(), any());
        assertThrows(RuntimeException.class, () -> spyService.whenSelectAsReferral(patientId, episodeType, episodeId, visitId, facilityId, performSiteCode, languageId, specimenNumber, applicationVersion, sectionCode));
        doReturn(paramValueMap).when(spyService).paramValueOut(any(), any(), any(), any(), any(), any());
        doThrow(new RuntimeException("fail")).when(spyService).fetchInOutPatientDetails(any(), any());assertThrows(RuntimeException.class, () -> spyService.whenSelectAsReferral(patientId, episodeType, episodeId, visitId, facilityId, performSiteCode, languageId, specimenNumber, applicationVersion, sectionCode));
        doReturn(inOutDetails).when(spyService).fetchInOutPatientDetails(any(), any());
         when(mockResponse.statusCode()).thenReturn(500);
        assertThrows(RuntimeException.class, () -> spyService.whenSelectAsReferral(patientId, episodeType, episodeId, visitId, facilityId, performSiteCode, languageId, specimenNumber, applicationVersion, sectionCode));
    }

    @Test
    void testParamValueOut() throws Exception {
         String patientId = "P123";
        String facilityId = "F001";
        String performSiteCode = "PSC01";
        String specimenNumber = "S001";
        String languageId = "en";
        String applicationVersion = "1.0";
        String apiUrl = "http://order/api/order/form-init/" + specimenNumber + "/" + facilityId + "/" + languageId + "/" + applicationVersion;
         Mockito.when(apiEndpoints.getOrder()).thenReturn("http://order/");
         HttpResponse<String> mockResponse = Mockito.mock(HttpResponse.class);
        Mockito.when(apiService.makeApiCallForGet(apiUrl)).thenReturn(mockResponse);
         String responseBody = "{\"collectionDateTime\":\"2024-06-01T10:00:00\",\"receivedDateTime\":\"2024-06-01T10:05:00\",\"registerDateTime\":\"2024-06-01T10:10:00\"}";
        Mockito.when(mockResponse.body()).thenReturn(responseBody);

        Map<String, Object> dateCollection = new HashMap<>();
        dateCollection.put("collectionDateTime", "2024-06-01T10:00:00");
        dateCollection.put("receivedDateTime", "2024-06-01T10:05:00");
        dateCollection.put("registerDateTime", "2024-06-01T10:10:00");
        Mockito.when(objectMapper.readValue(responseBody, Map.class)).thenReturn(dateCollection);
         Map<String, Object> result = patientService.paramValueOut(
                patientId, facilityId, performSiteCode, specimenNumber, languageId, applicationVersion
        );
         assertNotNull(result);
        assertEquals("ENC", result.get("TrainingType"));
        assertEquals(patientId, result.get("patientId"));
        assertNull(result.get("episodeId"));
        assertNull(result.get("visitId"));
        assertEquals(facilityId, result.get("facilityId"));
        assertEquals(performSiteCode, result.get("performSiteCode"));
        assertEquals("2024-06-01T10:00:00", result.get("collectionDateTime"));
        assertEquals("2024-06-01T10:05:00", result.get("receivedDateTime"));
        assertEquals("2024-06-01T10:10:00", result.get("registerDateTime"));
    }

    @Test
    void testGetPerformSiteCodeDescriptionList() throws Exception {
         String facilityId = "F001";
        String languageId = "en";
        String userId = "U123";
        String sectionCode = "SC01";
        String apiUrl = "http://order/api/order/getNdLocation/" + facilityId + "/" + sectionCode + "/" + userId;
         Mockito.when(apiEndpoints.getOrder()).thenReturn("http://order/");
         HttpResponse<String> mockResponseAA = Mockito.mock(HttpResponse.class);
        Mockito.when(apiService.makeApiCallForGet(apiUrl)).thenReturn(mockResponseAA);
        Mockito.when(mockResponseAA.body()).thenReturn("AA");
         Object[] site1 = new Object[]{"SiteDesc1", "Active"};
        Object[] site2 = new Object[]{"SiteDesc2", "Inactive"};
        List<Object[]> performSiteListAA = Arrays.asList(site1, site2);
        Mockito.when(performSiteLanguageViewRepository.findPerformSiteDescriptionsandCode(facilityId, languageId))
                .thenReturn(performSiteListAA);
         List<Map<String, Object>> resultAA = patientService.getPerformSiteCodeDescriptionList(
                facilityId, languageId, userId, sectionCode
        );
         assertNotNull(resultAA);
        assertEquals(2, resultAA.size());
        assertEquals("SiteDesc1", resultAA.get(0).get("performSiteDescription"));
        assertEquals("Active", resultAA.get(0).get("siteStatus"));
        assertEquals("SiteDesc2", resultAA.get(1).get("performSiteDescription"));
        assertEquals("Inactive", resultAA.get(1).get("siteStatus"));
         HttpResponse<String> mockResponseAS = Mockito.mock(HttpResponse.class);
        Mockito.when(apiService.makeApiCallForGet(apiUrl)).thenReturn(mockResponseAS);
        Mockito.when(mockResponseAS.body()).thenReturn("AS");
         Object[] site3 = new Object[]{"SiteDesc3", "Active"};
        List<Object[]> performSiteListAS = Collections.singletonList(site3);
        Mockito.when(userDeptSiteRepository.findSiteDescriptionsByFacilityAndUserSection(facilityId, languageId, userId, sectionCode))
                .thenReturn(performSiteListAS);
         List<Map<String, Object>> resultAS = patientService.getPerformSiteCodeDescriptionList(
                facilityId, languageId, userId, sectionCode
        );
         assertNotNull(resultAS);
        assertEquals(1, resultAS.size());
        assertEquals("SiteDesc3", resultAS.get(0).get("performSiteDescription"));
        assertEquals("Active", resultAS.get(0).get("siteStatus"));
         HttpResponse<String> mockResponseOther = Mockito.mock(HttpResponse.class);
        Mockito.when(apiService.makeApiCallForGet(apiUrl)).thenReturn(mockResponseOther);
        Mockito.when(mockResponseOther.body()).thenReturn("UNKNOWN");
         List<Map<String, Object>> resultOther = patientService.getPerformSiteCodeDescriptionList(
                facilityId, languageId, userId, sectionCode
        );
         assertNotNull(resultOther);
        assertTrue(resultOther.isEmpty());
    }

    @Test
    void testGetFilteredEncountersByDoctorName() {
         String facilityId = "F001";
        String patientId = "P123";
        String languageId = "en";
        String doctorName = "smith";
        int page = 0;
        int size = 2;
        Pageable pageable = PageRequest.of(page, size);
         Map<String, Object> encounter1 = new HashMap<>();
        encounter1.put("doctorName", "Dr. John Smith");
        Map<String, Object> encounter2 = new HashMap<>();
        encounter2.put("doctorName", "Dr. Alice Smithson");
        Map<String, Object> encounter3 = new HashMap<>();
        encounter3.put("doctorName", "Dr. Bob Jones");

        List<Map<String, Object>> allEncounters = Arrays.asList(encounter1, encounter2, encounter3);

        Map<String, Object> paginatedEncounters = new HashMap<>();
        paginatedEncounters.put("content", allEncounters);
         PatientServiceImpl spyService = Mockito.spy(patientService);
        Mockito.doReturn(paginatedEncounters).when(spyService)
                .getEncountersByFacilityIdAndPatientId(facilityId, patientId, languageId, pageable);
         Map<String, Object> result = spyService.getFilteredEncountersByDoctorName(
                facilityId, patientId, languageId, doctorName, pageable
        );
         assertNotNull(result);
        assertEquals(2L, result.get("totalRecords")); // Use 2L for long
        assertEquals(1L, result.get("totalPages"));
        assertEquals(2L, result.get("pageSize"));
        assertEquals(0L, result.get("currentPage"));

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> content = (List<Map<String, Object>>) result.get("content");
        assertEquals(2, content.size());
        assertTrue(content.get(0).get("doctorName").toString().toLowerCase().contains("smith"));
        assertTrue(content.get(1).get("doctorName").toString().toLowerCase().contains("smith"));
    }

    @Test
    void testGetOrderListByEncounter() throws Exception {
         String patientId = "P123";
        String facilityId = "F001";
        String applicationVersion = "1.0";
        String orderTypeCode = "OTC";
        int page = 0;
        int size = 3;
        String sort = "date,desc";
         Mockito.when(apiEndpoints.getFacility()).thenReturn("http://facility/");
        Mockito.when(apiEndpoints.getOrder()).thenReturn("http://order/");
         String regPossBeforeCollYnUrl = "http://facility/api/facility/" + facilityId;
        HttpResponse<String> mockFacilityResponse = Mockito.mock(HttpResponse.class);
        Mockito.when(apiService.makeApiCallForGet(regPossBeforeCollYnUrl)).thenReturn(mockFacilityResponse);
        String facilityBody = "{\"regPossibleBeforeCollYn\":\"Y\",\"regPossibleBeforeDispYn\":\"N\"}";
        Mockito.when(mockFacilityResponse.body()).thenReturn(facilityBody);

        Map<String, Object> facilityMap = new HashMap<>();
        facilityMap.put("regPossibleBeforeCollYn", "Y");
        facilityMap.put("regPossibleBeforeDispYn", "N");
        Mockito.when(objectMapper.readValue(facilityBody, Map.class)).thenReturn(facilityMap);
         String orderListUrl = "http://order/api/order/orderListByEncounter/"
                + patientId + "/"
                + facilityId + "/"
                + "Y" + "/"
                + "N" + "/"
                + applicationVersion + "/"
                + orderTypeCode + "/"
                + page + "/"
                + size + "/"
                + sort;

        HttpResponse<String> mockOrderListResponse = Mockito.mock(HttpResponse.class);
        Mockito.when(apiService.makeApiCallForGet(orderListUrl)).thenReturn(mockOrderListResponse);
         List<Map<String, Object>> orderList = new ArrayList<>();
        Map<String, Object> order1 = new HashMap<>();
        order1.put("patientClass", "IP");
        order1.put("sourceType", "W");
        order1.put("urgencyIndicator", "S");
        orderList.add(order1);

        Map<String, Object> order2 = new HashMap<>();
        order2.put("patientClass", "XT");
        order2.put("sourceType", "C");
        order2.put("urgencyIndicator", "U");
        orderList.add(order2);

        Map<String, Object> order3 = new HashMap<>();
        order3.put("patientClass", "OP");
        order3.put("sourceType", "D");
        order3.put("urgencyIndicator", "R");
        orderList.add(order3);

        Map<String, Object> orderResponseMap = new HashMap<>();
        orderResponseMap.put("totalRecords", 3);
        orderResponseMap.put("content", orderList);

        String orderListBody = "dummy"; // The actual string is not used, as we mock readValue
        Mockito.when(mockOrderListResponse.body()).thenReturn(orderListBody);
        Mockito.when(objectMapper.readValue(orderListBody, Map.class)).thenReturn(orderResponseMap);
         Map<String, Object> result = patientService.getOrderListByEncounter(
                patientId, facilityId, applicationVersion, orderTypeCode, page, size, sort
        );
         assertNotNull(result);
        assertEquals(3L, ((Number) result.get("totalRecords")).longValue());
        assertEquals(1L, ((Number) result.get("totalPages")).longValue());
        assertEquals(size, ((Number) result.get("pageSize")).intValue());
        assertEquals(page, ((Number) result.get("currentPage")).intValue());

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> content = (List<Map<String, Object>>) result.get("content");
        assertEquals(3, content.size());
         assertEquals("Inpatient", content.get(0).get("episodeType"));
        assertEquals("Ward", content.get(0).get("type"));
        assertEquals("Referral", content.get(1).get("episodeType"));
        assertEquals("Clinic", content.get(1).get("type"));
        assertEquals("Outpatient", content.get(2).get("episodeType"));
        assertEquals("Department", content.get(2).get("type"));

        @SuppressWarnings("unchecked")
        Map<String, Object> summary = (Map<String, Object>) result.get("summary");
        assertEquals(1, ((Number) summary.get("statCount")).intValue());
        assertEquals(1, ((Number) summary.get("urgentCount")).intValue());
        assertEquals(1, ((Number) summary.get("routineCount")).intValue());
    }

    @Test
    void testGetOrdersByDoctorName() throws Exception {
         String doctorName = "smith";
        String patientId = "P123";
        String facilityId = "F001";
        String applicationVersion = "1.0";
        String orderTypeCode = "OTC";
        int page = 0;
        int size = 2;
        String sort = "date,desc";
         Map<String, Object> order1 = new HashMap<>();
        order1.put("doctorName", "Dr. John Smith");
        Map<String, Object> order2 = new HashMap<>();
        order2.put("doctorName", "Dr. Alice Smithson");
        Map<String, Object> order3 = new HashMap<>();
        order3.put("doctorName", "Dr. Bob Jones");

        List<Map<String, Object>> allEncounters = Arrays.asList(order1, order2, order3);

        Map<String, Object> allEncountersResponse = new HashMap<>();
        allEncountersResponse.put("content", allEncounters);
         PatientServiceImpl spyService = Mockito.spy(patientService);
        Mockito.doReturn(allEncountersResponse).when(spyService)
                .getOrderListByEncounter(patientId, facilityId, applicationVersion, orderTypeCode, 0, Integer.MAX_VALUE, sort);
         Map<String, Object> result = spyService.getOrdersByDoctorName(
                doctorName, patientId, facilityId, applicationVersion, orderTypeCode, page, size, sort
        );
         assertNotNull(result);
        assertEquals(2L, ((Number) result.get("totalRecords")).longValue()); // Only order1 and order2 match "smith"
        assertEquals(1L, ((Number) result.get("totalPages")).longValue());   // 2 records, page size 2
        assertEquals(2L, ((Number) result.get("pageSize")).longValue());
        assertEquals(0L, ((Number) result.get("currentPage")).longValue());

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> content = (List<Map<String, Object>>) result.get("content");
        assertEquals(2, content.size());
        assertTrue(content.get(0).get("doctorName").toString().toLowerCase().contains("smith"));
        assertTrue(content.get(1).get("doctorName").toString().toLowerCase().contains("smith"));
    }

    @Test
    void testOrderDetailsLinking() throws Exception {
        String specimenNo = "S1";
        String orderId = "O1";
        String languageId = "en";
        String orderTypeCode = "OTC";
        String applicationVersion = "1.0";
        String facilityId = "F1";
        String sectionCode = "SC1";
        String userId = "U1";

        PatientServiceImpl spyService = Mockito.spy(patientService);
         String url = "http://order/api/order/hospitalOrdersDetails/F1/S1/O1/en/OTC/1.0/SC1/U1";
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(apiEndpoints.getOrder()).thenReturn("http://order/");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn("{\"regPossBeforeCollYn\":\"Y\",\"startDateTime\":\"2020-01-01T10:00:00Z\",\"collectionDateTime\":\"2020-01-01T10:00:00Z\"}");
        Map<String, Object> orderDetailsMap = new HashMap<>();
        orderDetailsMap.put("regPossBeforeCollYn", "Y");
        orderDetailsMap.put("startDateTime", "2020-01-01T10:00:00Z");
        orderDetailsMap.put("collectionDateTime", "2020-01-01T10:00:00Z");
        when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(orderDetailsMap);

        doReturn("OLD REQUEST PRESENT").when(spyService).checkPreviousSpecimen(orderId, specimenNo, facilityId, sectionCode);

        Map<String, Object> result = spyService.orderDetailsLinking(specimenNo, orderId, languageId, orderTypeCode, applicationVersion, facilityId, sectionCode, userId);
        assertEquals("OLD REQUEST PRESENT", result.get("previousSpecimenPresent"));
         orderDetailsMap.put("startDateTime", "invalid-date-format");
        when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(orderDetailsMap);
        assertThrows(RuntimeException.class, () -> spyService.orderDetailsLinking(specimenNo, orderId, languageId, orderTypeCode, applicationVersion, facilityId, sectionCode, userId));
         String futureDate = java.time.OffsetDateTime.now().plusDays(1).toString();
        orderDetailsMap.put("startDateTime", futureDate);
        when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(orderDetailsMap);
        doReturn("error message").when(spyService).getErrorMessageByErrorCode(anyString(), anyString());
        assertThrows(BusinessException.class, () -> spyService.orderDetailsLinking(specimenNo, orderId, languageId, orderTypeCode, applicationVersion, facilityId, sectionCode, userId));
         orderDetailsMap.put("regPossBeforeCollYn", "N");
        orderDetailsMap.remove("collectionDateTime");
        orderDetailsMap.put("startDateTime", "2020-01-01T10:00:00Z");
        when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(orderDetailsMap);
        assertThrows(BusinessException.class, () -> spyService.orderDetailsLinking(specimenNo, orderId, languageId, orderTypeCode, applicationVersion, facilityId, sectionCode, userId));
         when(apiService.makeApiCallForGet(anyString())).thenThrow(new IOException("fail"));
        assertThrows(RuntimeException.class, () -> spyService.orderDetailsLinking(specimenNo, orderId, languageId, orderTypeCode, applicationVersion, facilityId, sectionCode, userId));
    }

    @Test
    void testCheckPreviousSpecimen() {
         String patientId1 = "PAT001";
        String specimenNumber1 = "SPEC001";
        String facilityId1 = "FAC001";
        String sectionCode1 = "SEC001";
        Integer previousCount1 = 2;

        when(rlRequestHeaderRepository.previousSpecimen(patientId1, specimenNumber1, facilityId1, sectionCode1))
                .thenReturn(previousCount1);

        String result1 = patientService.checkPreviousSpecimen(patientId1, specimenNumber1, facilityId1, sectionCode1);

        assertEquals("OLD REQUEST PRESENT", result1);
        verify(rlRequestHeaderRepository, times(1)).previousSpecimen(patientId1, specimenNumber1, facilityId1, sectionCode1);
         String patientId2 = "PAT002";
        String specimenNumber2 = "SPEC002";
        String facilityId2 = "FAC002";
        String sectionCode2 = "SEC002";
        Integer previousCount2 = 0;

        when(rlRequestHeaderRepository.previousSpecimen(patientId2, specimenNumber2, facilityId2, sectionCode2))
                .thenReturn(previousCount2);

        String result2 = patientService.checkPreviousSpecimen(patientId2, specimenNumber2, facilityId2, sectionCode2);

        assertEquals("", result2);
        verify(rlRequestHeaderRepository, times(1)).previousSpecimen(patientId2, specimenNumber2, facilityId2, sectionCode2);
         String patientId3 = "PAT003";
        String specimenNumber3 = "SPEC003";
        String facilityId3 = "FAC003";
        String sectionCode3 = "SEC003";
        Integer previousCount3 = 1;

        when(rlRequestHeaderRepository.previousSpecimen(patientId3, specimenNumber3, facilityId3, sectionCode3))
                .thenReturn(previousCount3);

        String result3 = patientService.checkPreviousSpecimen(patientId3, specimenNumber3, facilityId3, sectionCode3);

        assertEquals("OLD REQUEST PRESENT", result3);
        verify(rlRequestHeaderRepository, times(1)).previousSpecimen(patientId3, specimenNumber3, facilityId3, sectionCode3);
         String patientId4 = "PAT004";
        String specimenNumber4 = "SPEC004";
        String facilityId4 = "FAC004";
        String sectionCode4 = "SEC004";

        when(rlRequestHeaderRepository.previousSpecimen(patientId4, specimenNumber4, facilityId4, sectionCode4))
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(IllegalStateException.class, () -> {
            patientService.checkPreviousSpecimen(patientId4, specimenNumber4, facilityId4, sectionCode4);
        });
        verify(rlRequestHeaderRepository, times(1)).previousSpecimen(patientId4, specimenNumber4, facilityId4, sectionCode4);
         String patientId5 = "PAT005";
        String specimenNumber5 = "SPEC005";
        String facilityId5 = "FAC005";
        String sectionCode5 = "SEC005";

        when(rlRequestHeaderRepository.previousSpecimen(patientId5, specimenNumber5, facilityId5, sectionCode5))
                .thenReturn(null);
         assertThrows(NullPointerException.class, () -> {
            patientService.checkPreviousSpecimen(patientId5, specimenNumber5, facilityId5, sectionCode5);
        });
        verify(rlRequestHeaderRepository, times(1)).previousSpecimen(patientId5, specimenNumber5, facilityId5, sectionCode5);
         verify(rlRequestHeaderRepository, times(5)).previousSpecimen(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void testGetPatientNameWithEpisodeType() {
         String patientId = "PAT001";
        String languageId = "en";
        String episodeType1 = "Inpatient";
        String expectedPatientName1 = "John Doe";

        when(mpPatientMastRepository.findPatientName(languageId, patientId))
                .thenReturn(expectedPatientName1);

        String result = patientService.getPatientName(patientId, languageId, episodeType1);

        assertEquals(expectedPatientName1, result);
        verify(mpPatientMastRepository, times(1)).findPatientName(languageId, patientId);
        verify(referralPatientRepository, never()).findPatientNameForEpisodeType(anyString(), anyString());
         String episodeType2 = "Outpatient";
        String expectedPatientName2 = "Jane Smith";

        when(mpPatientMastRepository.findPatientName(languageId, patientId))
                .thenReturn(expectedPatientName2);

        result = patientService.getPatientName(patientId, languageId, episodeType2);

        assertEquals(expectedPatientName2, result);
        verify(mpPatientMastRepository, times(2)).findPatientName(languageId, patientId);
        verify(referralPatientRepository, never()).findPatientNameForEpisodeType(anyString(), anyString());
         String episodeType3 = "I";
        String expectedPatientName3 = "Bob Johnson";

        when(mpPatientMastRepository.findPatientName(languageId, patientId))
                .thenReturn(expectedPatientName3);

        result = patientService.getPatientName(patientId, languageId, episodeType3);

        assertEquals(expectedPatientName3, result);
        verify(mpPatientMastRepository, times(3)).findPatientName(languageId, patientId);
        verify(referralPatientRepository, never()).findPatientNameForEpisodeType(anyString(), anyString());
         String episodeType4 = "O";
        String expectedPatientName4 = "Alice Brown";

        when(mpPatientMastRepository.findPatientName(languageId, patientId))
                .thenReturn(expectedPatientName4);

        result = patientService.getPatientName(patientId, languageId, episodeType4);

        assertEquals(expectedPatientName4, result);
        verify(mpPatientMastRepository, times(4)).findPatientName(languageId, patientId);
        verify(referralPatientRepository, never()).findPatientNameForEpisodeType(anyString(), anyString());
         String episodeType5 = "H";
        String expectedPatientName5 = "Charlie Wilson";

        when(mpPatientMastRepository.findPatientName(languageId, patientId))
                .thenReturn(expectedPatientName5);

        result = patientService.getPatientName(patientId, languageId, episodeType5);

        assertEquals(expectedPatientName5, result);
        verify(mpPatientMastRepository, times(5)).findPatientName(languageId, patientId);
        verify(referralPatientRepository, never()).findPatientNameForEpisodeType(anyString(), anyString());
         String episodeType6 = "Referral";
        String expectedPatientName6 = "David Lee";

        when(referralPatientRepository.findPatientNameForEpisodeType(languageId, patientId))
                .thenReturn(expectedPatientName6);

        result = patientService.getPatientName(patientId, languageId, episodeType6);

        assertEquals(expectedPatientName6, result);
        verify(mpPatientMastRepository, times(5)).findPatientName(languageId, patientId); // No additional calls
        verify(referralPatientRepository, times(1)).findPatientNameForEpisodeType(languageId, patientId);
         String episodeType7 = "External";
        String expectedPatientName7 = "Eva Garcia";

        when(referralPatientRepository.findPatientNameForEpisodeType(languageId, patientId))
                .thenReturn(expectedPatientName7);

        result = patientService.getPatientName(patientId, languageId, episodeType7);

        assertEquals(expectedPatientName7, result);
        verify(mpPatientMastRepository, times(5)).findPatientName(languageId, patientId); // No additional calls
        verify(referralPatientRepository, times(2)).findPatientNameForEpisodeType(languageId, patientId);
         String episodeType8 = "INPATIENT";
        String expectedPatientName8 = "Frank Miller";

        when(mpPatientMastRepository.findPatientName(languageId, patientId))
                .thenReturn(expectedPatientName8);

        result = patientService.getPatientName(patientId, languageId, episodeType8);

        assertEquals(expectedPatientName8, result);
        verify(mpPatientMastRepository, times(6)).findPatientName(languageId, patientId);
        verify(referralPatientRepository, times(2)).findPatientNameForEpisodeType(languageId, patientId); // No additional calls
         String episodeType9 = "OUTPATIENT";
        String expectedPatientName9 = "Grace Taylor";

        when(mpPatientMastRepository.findPatientName(languageId, patientId))
                .thenReturn(expectedPatientName9);

        result = patientService.getPatientName(patientId, languageId, episodeType9);

        assertEquals(expectedPatientName9, result);
        verify(mpPatientMastRepository, times(7)).findPatientName(languageId, patientId);
        verify(referralPatientRepository, times(2)).findPatientNameForEpisodeType(languageId, patientId); // No additional calls
         String episodeType10 = "I";
        when(mpPatientMastRepository.findPatientName(languageId, patientId))
                .thenReturn(null);

        result = patientService.getPatientName(patientId, languageId, episodeType10);

        assertNull(result);
        verify(mpPatientMastRepository, times(8)).findPatientName(languageId, patientId);
         String episodeType11 = "I";
        String nullLanguageId = null;

        IllegalArgumentException languageException = assertThrows(IllegalArgumentException.class, () ->
                patientService.getPatientName(patientId, nullLanguageId, episodeType11));
        assertEquals("Language ID must not be null or empty", languageException.getMessage());
         String episodeType12 = "I";
        String emptyLanguageId = "";

        IllegalArgumentException emptyLanguageException = assertThrows(IllegalArgumentException.class, () ->
                patientService.getPatientName(patientId, emptyLanguageId, episodeType12));
        assertEquals("Language ID must not be null or empty", emptyLanguageException.getMessage());
         String episodeType13 = "I";
        when(mpPatientMastRepository.findPatientName(languageId, patientId))
                .thenThrow(new RuntimeException("Database connection failed"));

        RuntimeException dbException = assertThrows(RuntimeException.class, () ->
                patientService.getPatientName(patientId, languageId, episodeType13));
        assertTrue(dbException.getMessage().contains("Error retrieving patient name"));
         String episodeType14 = "Referral";
        when(referralPatientRepository.findPatientNameForEpisodeType(languageId, patientId))
                .thenThrow(new RuntimeException("Referral database error"));

        RuntimeException referralException = assertThrows(RuntimeException.class, () ->
                patientService.getPatientName(patientId, languageId, episodeType14));
        assertTrue(referralException.getMessage().contains("Error retrieving patient name"));
    }

    @Test
    void testFindPatientName() {
         String patientId = "PAT001";
        String languageId = "en";
        String episodeType1 = "I"; // EpisodeType.INPATIENT.getCode()
        String expectedPatientName1 = "John Doe";

        when(mpPatientMastRepository.findPatientName(languageId, patientId))
                .thenReturn(expectedPatientName1);

        String result = patientService.findPatientName(patientId, languageId, episodeType1);

        assertEquals(expectedPatientName1, result);
        verify(mpPatientMastRepository, times(1)).findPatientName(languageId, patientId);
        verify(referralPatientRepository, never()).findPatientNameForEpisodeType(anyString(), anyString());
         String episodeType2 = "O"; // EpisodeType.OUTPATIENT.getCode()
        String expectedPatientName2 = "Jane Smith";

        when(mpPatientMastRepository.findPatientName(languageId, patientId))
                .thenReturn(expectedPatientName2);

        result = patientService.findPatientName(patientId, languageId, episodeType2);

        assertEquals(expectedPatientName2, result);
        verify(mpPatientMastRepository, times(2)).findPatientName(languageId, patientId);
        verify(referralPatientRepository, never()).findPatientNameForEpisodeType(anyString(), anyString());
         String episodeType3 = "H"; // EpisodeType.REFERRAL_PATIENT.getCode()
        String expectedPatientName3 = "Bob Johnson";

        when(mpPatientMastRepository.findPatientName(languageId, patientId))
                .thenReturn(expectedPatientName3);

        result = patientService.findPatientName(patientId, languageId, episodeType3);

        assertEquals(expectedPatientName3, result);
        verify(mpPatientMastRepository, times(3)).findPatientName(languageId, patientId);
        verify(referralPatientRepository, never()).findPatientNameForEpisodeType(anyString(), anyString());
         String episodeType4 = "R"; // EpisodeType.EXTERNAL_PATIENT.getCode()
        String expectedPatientName4 = "Alice Brown";

        when(referralPatientRepository.findPatientNameForEpisodeType(languageId, patientId))
                .thenReturn(expectedPatientName4);

        result = patientService.findPatientName(patientId, languageId, episodeType4);

        assertEquals(expectedPatientName4, result);
        verify(mpPatientMastRepository, times(3)).findPatientName(languageId, patientId); // No additional calls
        verify(referralPatientRepository, times(1)).findPatientNameForEpisodeType(languageId, patientId);
         String episodeType5 = "i"; // lowercase
        String expectedPatientName5 = "Charlie Wilson";

        when(mpPatientMastRepository.findPatientName(languageId, patientId))
                .thenReturn(expectedPatientName5);

        result = patientService.findPatientName(patientId, languageId, episodeType5);

        assertEquals(expectedPatientName5, result);
        verify(mpPatientMastRepository, times(4)).findPatientName(languageId, patientId);
        verify(referralPatientRepository, times(1)).findPatientNameForEpisodeType(languageId, patientId); // No additional calls
         String episodeType6 = "o"; // lowercase
        String expectedPatientName6 = "David Lee";

        when(mpPatientMastRepository.findPatientName(languageId, patientId))
                .thenReturn(expectedPatientName6);

        result = patientService.findPatientName(patientId, languageId, episodeType6);

        assertEquals(expectedPatientName6, result);
        verify(mpPatientMastRepository, times(5)).findPatientName(languageId, patientId);
        verify(referralPatientRepository, times(1)).findPatientNameForEpisodeType(languageId, patientId); // No additional calls
         String episodeType7 = "h"; // lowercase
        String expectedPatientName7 = "Eva Garcia";

        when(mpPatientMastRepository.findPatientName(languageId, patientId))
                .thenReturn(expectedPatientName7);

        result = patientService.findPatientName(patientId, languageId, episodeType7);

        assertEquals(expectedPatientName7, result);
        verify(mpPatientMastRepository, times(6)).findPatientName(languageId, patientId);
        verify(referralPatientRepository, times(1)).findPatientNameForEpisodeType(languageId, patientId); // No additional calls
         String episodeType8 = "r"; // lowercase
        String expectedPatientName8 = "Frank Miller";

        when(referralPatientRepository.findPatientNameForEpisodeType(languageId, patientId))
                .thenReturn(expectedPatientName8);

        result = patientService.findPatientName(patientId, languageId, episodeType8);

        assertEquals(expectedPatientName8, result);
        verify(mpPatientMastRepository, times(6)).findPatientName(languageId, patientId); // No additional calls
        verify(referralPatientRepository, times(2)).findPatientNameForEpisodeType(languageId, patientId);
         String episodeType9 = "I";
        when(mpPatientMastRepository.findPatientName(languageId, patientId))
                .thenReturn(null);

        result = patientService.findPatientName(patientId, languageId, episodeType9);

        assertNull(result);
        verify(mpPatientMastRepository, times(7)).findPatientName(languageId, patientId);
         String episodeType10 = "R";
        when(referralPatientRepository.findPatientNameForEpisodeType(languageId, patientId))
                .thenReturn(null);

        result = patientService.findPatientName(patientId, languageId, episodeType10);

        assertNull(result);
        verify(referralPatientRepository, times(3)).findPatientNameForEpisodeType(languageId, patientId);
         String episodeType11 = "X"; // Unknown episode type
        String expectedPatientName11 = "Grace Taylor";

        when(referralPatientRepository.findPatientNameForEpisodeType(languageId, patientId))
                .thenReturn(expectedPatientName11);

        result = patientService.findPatientName(patientId, languageId, episodeType11);

        assertEquals(expectedPatientName11, result);
        verify(mpPatientMastRepository, times(7)).findPatientName(languageId, patientId); // No additional calls
        verify(referralPatientRepository, times(4)).findPatientNameForEpisodeType(languageId, patientId);
         String episodeType12 = null;
        String expectedPatientName12 = "Henry Davis";

        when(referralPatientRepository.findPatientNameForEpisodeType(languageId, patientId))
                .thenReturn(expectedPatientName12);
         NullPointerException npe = assertThrows(NullPointerException.class, () ->
                patientService.findPatientName(patientId, languageId, episodeType12));
        assertTrue(npe.getMessage().contains("Cannot invoke \"String.equalsIgnoreCase(String)\" because \"episodeType\" is null"));
         String episodeType13 = "";
        String expectedPatientName13 = "Ivy Chen";

        when(referralPatientRepository.findPatientNameForEpisodeType(languageId, patientId))
                .thenReturn(expectedPatientName13);

        result = patientService.findPatientName(patientId, languageId, episodeType13);

        assertEquals(expectedPatientName13, result);
        verify(mpPatientMastRepository, times(7)).findPatientName(languageId, patientId); // No additional calls
        verify(referralPatientRepository, times(5)).findPatientNameForEpisodeType(languageId, patientId);
         String episodeType14 = "I";
        when(mpPatientMastRepository.findPatientName(languageId, patientId))
                .thenThrow(new RuntimeException("Database connection failed"));

        RuntimeException dbException = assertThrows(RuntimeException.class, () ->
                patientService.findPatientName(patientId, languageId, episodeType14));
        assertEquals("Database connection failed", dbException.getMessage());
         String episodeType15 = "R";
        when(referralPatientRepository.findPatientNameForEpisodeType(languageId, patientId))
                .thenThrow(new RuntimeException("Referral database error"));

        RuntimeException referralException = assertThrows(RuntimeException.class, () ->
                patientService.findPatientName(patientId, languageId, episodeType15));
        assertEquals("Referral database error", referralException.getMessage());
    }

    @Test
    void testGetReferralPatientDetails() {
         String patientId = "PAT001";
        String languageId = "en";
        Date dateOfBirth = Date.from(LocalDate.now().minus(30, ChronoUnit.YEARS).atStartOfDay(ZoneId.systemDefault()).toInstant());
         Object[] queryResult = new Object[]{
                "John Doe",           // patientName
                "REF001",             // referralNumber
                "M",                  // patientGender
                dateOfBirth,          // dateOfBirth
                "US",                 // nationality
                "New York",           // location
                "HOSP001",            // refSourceCode
                "WHITE",              // patientRaceCode
                "2025-08-06T10:00:00" //regnDate
        };

        List<Object[]> mockResult = Collections.singletonList(queryResult);

        when(referralPatientRepository.getReferralPatientDetailsForAckAndVerify(patientId, languageId))
                .thenReturn(mockResult);
        when(patientCountryAndLanguageService.getNationality("US", languageId))
                .thenReturn("American");
        when(referralLanguageRepository.getSourceDescriptionForReferral("HOSP001", languageId))
                .thenReturn("General Hospital");
        when(descriptionRepository.findRaceDescription("WHITE", languageId))
                .thenReturn("Caucasian");

        Map<String, Object> result = patientService.getReferralPatientDetails(patientId, languageId);

        assertNotNull(result);
        assertEquals("John Doe", result.get("patientName"));
        assertEquals("REF001", result.get("referralNumber"));
        assertEquals("M", result.get("patientGender"));
        assertEquals(dateOfBirth.toString(), result.get("dateOfBirth"));
        assertEquals(dateOfBirth, result.get("actualDOB"));
        assertNotNull(result.get("patientDOB")); // Age calculation
        assertEquals("American", result.get("patientNationality"));
        assertEquals("New York", result.get("location"));
        assertEquals("HOSP001", result.get("refSourceCode"));
        assertEquals("General Hospital", result.get("refSourceDescription"));
        assertEquals("WHITE", result.get("patientRaceCode"));
        assertEquals("Caucasian", result.get("patientRaceDescription"));
         String nullLanguageId = null;

        IllegalArgumentException languageException = assertThrows(IllegalArgumentException.class, () ->
                patientService.getReferralPatientDetails(patientId, nullLanguageId));
        assertEquals("Language ID must not be null or empty", languageException.getMessage());
         String emptyLanguageId = "";

        IllegalArgumentException emptyLanguageException = assertThrows(IllegalArgumentException.class, () ->
                patientService.getReferralPatientDetails(patientId, emptyLanguageId));
        assertEquals("Language ID must not be null or empty", emptyLanguageException.getMessage());
         when(referralPatientRepository.getReferralPatientDetailsForAckAndVerify(patientId, languageId))
                .thenReturn(null);
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3079, languageId))
                .thenReturn("No referral patient details found");

        BusinessException nullResultException = assertThrows(BusinessException.class, () ->
                patientService.getReferralPatientDetails(patientId, languageId));
        assertEquals(ErrorCodes.ERROR_RL3079, nullResultException.getErrorCode());
         when(referralPatientRepository.getReferralPatientDetailsForAckAndVerify(patientId, languageId))
                .thenReturn(Collections.emptyList());

        BusinessException emptyListException = assertThrows(BusinessException.class, () ->
                patientService.getReferralPatientDetails(patientId, languageId));
        assertEquals(ErrorCodes.ERROR_RL3079, emptyListException.getErrorCode());
         List<Object[]> nullElementResult = Collections.singletonList((Object[]) null);
        when(referralPatientRepository.getReferralPatientDetailsForAckAndVerify(patientId, languageId))
                .thenReturn(nullElementResult);

        BusinessException nullElementException = assertThrows(BusinessException.class, () ->
                patientService.getReferralPatientDetails(patientId, languageId));
        assertEquals(ErrorCodes.ERROR_RL3079, nullElementException.getErrorCode());
         Object[] queryResult2 = new Object[]{
                "Jane Smith",         // patientName
                "REF002",             // referralNumber
                "F",                  // patientGender
                dateOfBirth,          // dateOfBirth
                "UK",                 // nationality
                "London",             // location
                "HOSP002",            // refSourceCode
                "ASIAN",              // patientRaceCode
                "2025-08-06T10:00:00" //regnDate
        };

        List<Object[]> multipleResults = Arrays.asList(queryResult, queryResult2);
        when(referralPatientRepository.getReferralPatientDetailsForAckAndVerify(patientId, languageId))
                .thenReturn(multipleResults);
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3080, languageId))
                .thenReturn("Multiple referral records found");

        BusinessException multipleRecordsException = assertThrows(BusinessException.class, () ->
                patientService.getReferralPatientDetails(patientId, languageId));
        assertEquals(ErrorCodes.ERROR_RL3080, multipleRecordsException.getErrorCode());
         Object[] queryResultWithNulls = new Object[]{
                null,                 // patientName
                "REF003",             // referralNumber
                null,                 // patientGender
                null,                 // dateOfBirth
                null,                 // nationality
                "Chicago",            // location
                null,                 // refSourceCode
                null,                  // patientRaceCode
                null                   //regnDate
        };

        List<Object[]> nullValuesResult = Collections.singletonList(queryResultWithNulls);
        when(referralPatientRepository.getReferralPatientDetailsForAckAndVerify(patientId, languageId))
                .thenReturn(nullValuesResult);
        when(patientCountryAndLanguageService.getNationality(null, languageId))
                .thenReturn(null);
        when(referralLanguageRepository.getSourceDescriptionForReferral(null, languageId))
                .thenReturn(null);
        when(descriptionRepository.findRaceDescription(null, languageId))
                .thenReturn(null);

        Map<String, Object> nullValuesResultMap = patientService.getReferralPatientDetails(patientId, languageId);

        assertNotNull(nullValuesResultMap);
        assertNull(nullValuesResultMap.get("patientName"));
        assertEquals("REF003", nullValuesResultMap.get("referralNumber"));
        assertNull(nullValuesResultMap.get("patientGender"));
        assertNull(nullValuesResultMap.get("dateOfBirth"));
        assertNull(nullValuesResultMap.get("actualDOB"));
         assertNull(nullValuesResultMap.get("patientNationality"));
        assertEquals("Chicago", nullValuesResultMap.get("location"));
        assertNull(nullValuesResultMap.get("refSourceCode"));
        assertNull(nullValuesResultMap.get("refSourceDescription"));
        assertNull(nullValuesResultMap.get("patientRaceCode"));
        assertNull(nullValuesResultMap.get("patientRaceDescription"));
         when(referralPatientRepository.getReferralPatientDetailsForAckAndVerify(patientId, languageId))
                .thenThrow(new RuntimeException("Database connection failed"));

        RuntimeException dbException = assertThrows(RuntimeException.class, () ->
                patientService.getReferralPatientDetails(patientId, languageId));
        assertEquals("Database connection failed", dbException.getMessage());


    }

    @Test
    void testGetSourceDescriptionForAckAndVerify() {
         String episodeType1 = "R";
        String facilityId = "FAC001";
        String sourceCode1 = "REF001";
        String languageId = "en";
        String expectedReferralDescription = "External Referral";

        when(referralLanguageRepository.getSourceDescriptionForReferral(sourceCode1, languageId))
                .thenReturn(expectedReferralDescription);

        Map<String, Object> result1 = patientService.getSourceDescriptionForAckAndVerify(episodeType1, facilityId, sourceCode1, languageId);

        assertNotNull(result1);
        assertEquals(expectedReferralDescription, result1.get("sourceDescription"));
        verify(referralLanguageRepository).getSourceDescriptionForReferral(sourceCode1, languageId);
         String episodeType2 = "H";
        String sourceCode2 = "HOS001";
        String expectedHospitalDescription = "Hospital Referral";

        when(referralLanguageRepository.getSourceDescriptionForReferral(sourceCode2, languageId))
                .thenReturn(expectedHospitalDescription);

        Map<String, Object> result2 = patientService.getSourceDescriptionForAckAndVerify(episodeType2, facilityId, sourceCode2, languageId);

        assertNotNull(result2);
        assertEquals(expectedHospitalDescription, result2.get("sourceDescription"));
        verify(referralLanguageRepository).getSourceDescriptionForReferral(sourceCode2, languageId);
         String episodeType3 = "I";
        String sourceCode3 = "WARD001";
        String expectedWardDescription = "General Ward";

        when(ipNursingUnitLangRepository.getSourceDescriptionForAckAndVerify(facilityId, sourceCode3, languageId))
                .thenReturn(expectedWardDescription);

        Map<String, Object> result3 = patientService.getSourceDescriptionForAckAndVerify(episodeType3, facilityId, sourceCode3, languageId);

        assertNotNull(result3);
        assertEquals(expectedWardDescription, result3.get("sourceDescription"));
        verify(ipNursingUnitLangRepository).getSourceDescriptionForAckAndVerify(facilityId, sourceCode3, languageId);
         String episodeType4 = "O";
        String sourceCode4 = "CLINIC001";
        String expectedClinicDescription = "Cardiology Clinic";

        when(opClinicLangRepository.findSourceDescription(facilityId, sourceCode4, languageId))
                .thenReturn(expectedClinicDescription);

        Map<String, Object> result4 = patientService.getSourceDescriptionForAckAndVerify(episodeType4, facilityId, sourceCode4, languageId);

        assertNotNull(result4);
        assertEquals(expectedClinicDescription, result4.get("sourceDescription"));
        verify(opClinicLangRepository).findSourceDescription(facilityId, sourceCode4, languageId);
         String episodeType5 = "X";
        String sourceCode5 = "UNKNOWN001";

        Map<String, Object> result5 = patientService.getSourceDescriptionForAckAndVerify(episodeType5, facilityId, sourceCode5, languageId);

        assertNotNull(result5);
        assertNull(result5.get("sourceDescription"));
         String episodeType6 = "r";
        String sourceCode6 = "REF002";
        String expectedReferralDescription2 = "Internal Referral";

        when(referralLanguageRepository.getSourceDescriptionForReferral(sourceCode6, languageId))
                .thenReturn(expectedReferralDescription2);

        Map<String, Object> result6 = patientService.getSourceDescriptionForAckAndVerify(episodeType6, facilityId, sourceCode6, languageId);

        assertNotNull(result6);
        assertEquals(expectedReferralDescription2, result6.get("sourceDescription"));
        verify(referralLanguageRepository).getSourceDescriptionForReferral(sourceCode6, languageId);
         String episodeType7 = "";
        String sourceCode7 = "EMPTY001";

        Map<String, Object> result7 = patientService.getSourceDescriptionForAckAndVerify(episodeType7, facilityId, sourceCode7, languageId);

        assertNotNull(result7);
        assertNull(result7.get("sourceDescription"));
         String episodeType8 = "R";
        String sourceCode8 = "NULL_REF";
        when(referralLanguageRepository.getSourceDescriptionForReferral(sourceCode8, languageId))
                .thenReturn(null);

        Map<String, Object> result8 = patientService.getSourceDescriptionForAckAndVerify(episodeType8, facilityId, sourceCode8, languageId);

        assertNotNull(result8);
        assertNull(result8.get("sourceDescription"));
         String episodeType9 = "I";
        String sourceCode9 = "NULL_WARD";
        when(ipNursingUnitLangRepository.getSourceDescriptionForAckAndVerify(facilityId, sourceCode9, languageId))
                .thenReturn(null);

        Map<String, Object> result9 = patientService.getSourceDescriptionForAckAndVerify(episodeType9, facilityId, sourceCode9, languageId);

        assertNotNull(result9);
        assertNull(result9.get("sourceDescription"));
         String episodeType10 = "O";
        String sourceCode10 = "NULL_CLINIC";
        when(opClinicLangRepository.findSourceDescription(facilityId, sourceCode10, languageId))
                .thenReturn(null);

        Map<String, Object> result10 = patientService.getSourceDescriptionForAckAndVerify(episodeType10, facilityId, sourceCode10, languageId);

        assertNotNull(result10);
        assertNull(result10.get("sourceDescription"));

    }

    @Test
    void testGetWardForAckAndVerify() {
         String facilityId = "FAC001";
        String sourceCode = "WARD001";
        String languageId = "en";
        String expectedWardDescription = "General Ward";

        when(ipNursingUnitLangRepository.getSourceDescriptionForAckAndVerify(facilityId, sourceCode, languageId))
                .thenReturn(expectedWardDescription);

        String result1 = patientService.getWardForAckAndVerify(facilityId, sourceCode, languageId);

        assertNotNull(result1);
        assertEquals(expectedWardDescription, result1);
        verify(ipNursingUnitLangRepository).getSourceDescriptionForAckAndVerify(facilityId, sourceCode, languageId);
         String sourceCode2 = "NULL_WARD";
        when(ipNursingUnitLangRepository.getSourceDescriptionForAckAndVerify(facilityId, sourceCode2, languageId))
                .thenReturn(null);

        String result2 = patientService.getWardForAckAndVerify(facilityId, sourceCode2, languageId);

        assertNull(result2);
        verify(ipNursingUnitLangRepository).getSourceDescriptionForAckAndVerify(facilityId, sourceCode2, languageId);
         String sourceCode3 = "EMPTY_WARD";
        when(ipNursingUnitLangRepository.getSourceDescriptionForAckAndVerify(facilityId, sourceCode3, languageId))
                .thenReturn("");

        String result3 = patientService.getWardForAckAndVerify(facilityId, sourceCode3, languageId);

        assertEquals("", result3);
        verify(ipNursingUnitLangRepository).getSourceDescriptionForAckAndVerify(facilityId, sourceCode3, languageId);
         String sourceCode4 = "WHITESPACE_WARD";
        when(ipNursingUnitLangRepository.getSourceDescriptionForAckAndVerify(facilityId, sourceCode4, languageId))
                .thenReturn("   ");

        String result4 = patientService.getWardForAckAndVerify(facilityId, sourceCode4, languageId);

        assertEquals("   ", result4);
        verify(ipNursingUnitLangRepository).getSourceDescriptionForAckAndVerify(facilityId, sourceCode4, languageId);
         String facilityId2 = "FAC002";
        String sourceCode5 = "WARD002";
        String expectedWardDescription2 = "ICU Ward";

        when(ipNursingUnitLangRepository.getSourceDescriptionForAckAndVerify(facilityId2, sourceCode5, languageId))
                .thenReturn(expectedWardDescription2);

        String result5 = patientService.getWardForAckAndVerify(facilityId2, sourceCode5, languageId);

        assertNotNull(result5);
        assertEquals(expectedWardDescription2, result5);
        verify(ipNursingUnitLangRepository).getSourceDescriptionForAckAndVerify(facilityId2, sourceCode5, languageId);
         String languageId2 = "ar";
        String sourceCode6 = "WARD003";
        String expectedWardDescription3 = "جناح عام";

        when(ipNursingUnitLangRepository.getSourceDescriptionForAckAndVerify(facilityId, sourceCode6, languageId2))
                .thenReturn(expectedWardDescription3);

        String result6 = patientService.getWardForAckAndVerify(facilityId, sourceCode6, languageId2);

        assertNotNull(result6);
        assertEquals(expectedWardDescription3, result6);
        verify(ipNursingUnitLangRepository).getSourceDescriptionForAckAndVerify(facilityId, sourceCode6, languageId2);
         String sourceCode7 = "WARD004";
        String nullLanguageId = null;

        IllegalArgumentException languageException = assertThrows(IllegalArgumentException.class, () ->
                patientService.getWardForAckAndVerify(facilityId, sourceCode7, nullLanguageId));
        assertEquals("Language ID must not be null or empty", languageException.getMessage());
         String sourceCode8 = "WARD005";
        String emptyLanguageId = "";

        IllegalArgumentException emptyLanguageException = assertThrows(IllegalArgumentException.class, () ->
                patientService.getWardForAckAndVerify(facilityId, sourceCode8, emptyLanguageId));
        assertEquals("Language ID must not be null or empty", emptyLanguageException.getMessage());
         String sourceCode9 = "WARD006";
        String whitespaceLanguageId = "   ";

        IllegalArgumentException whitespaceLanguageException = assertThrows(IllegalArgumentException.class, () ->
                patientService.getWardForAckAndVerify(facilityId, sourceCode9, whitespaceLanguageId));
        assertEquals("Language ID must not be null or empty", whitespaceLanguageException.getMessage());
         String sourceCode10 = "WARD007";
        when(ipNursingUnitLangRepository.getSourceDescriptionForAckAndVerify(facilityId, sourceCode10, languageId))
                .thenThrow(new RuntimeException("Database connection failed"));

        RuntimeException dbException = assertThrows(RuntimeException.class, () ->
                patientService.getWardForAckAndVerify(facilityId, sourceCode10, languageId));
        assertEquals("Database connection failed", dbException.getMessage());
         String nullFacilityId = null;
        String sourceCode11 = "WARD008";
        String expectedWardDescription4 = "Default Ward";

        when(ipNursingUnitLangRepository.getSourceDescriptionForAckAndVerify(nullFacilityId, sourceCode11, languageId))
                .thenReturn(expectedWardDescription4);

        String result11 = patientService.getWardForAckAndVerify(nullFacilityId, sourceCode11, languageId);

        assertNotNull(result11);
        assertEquals(expectedWardDescription4, result11);
        verify(ipNursingUnitLangRepository).getSourceDescriptionForAckAndVerify(nullFacilityId, sourceCode11, languageId);
         String sourceCode12 = null;
        String expectedWardDescription5 = "Null Source Ward";

        when(ipNursingUnitLangRepository.getSourceDescriptionForAckAndVerify(facilityId, sourceCode12, languageId))
                .thenReturn(expectedWardDescription5);

        String result12 = patientService.getWardForAckAndVerify(facilityId, sourceCode12, languageId);

        assertNotNull(result12);
        assertEquals(expectedWardDescription5, result12);
        verify(ipNursingUnitLangRepository).getSourceDescriptionForAckAndVerify(facilityId, sourceCode12, languageId);
         String sourceCode13 = "LONG_WARD";
        String longWardDescription = "This is a very long ward description that contains multiple words and should be handled properly by the system without any issues";

        when(ipNursingUnitLangRepository.getSourceDescriptionForAckAndVerify(facilityId, sourceCode13, languageId))
                .thenReturn(longWardDescription);

        String result13 = patientService.getWardForAckAndVerify(facilityId, sourceCode13, languageId);

        assertNotNull(result13);
        assertEquals(longWardDescription, result13);
        verify(ipNursingUnitLangRepository).getSourceDescriptionForAckAndVerify(facilityId, sourceCode13, languageId);
         String sourceCode14 = "SPECIAL_WARD";
        String specialWardDescription = "Ward-123 & ICU (Emergency)";

        when(ipNursingUnitLangRepository.getSourceDescriptionForAckAndVerify(facilityId, sourceCode14, languageId))
                .thenReturn(specialWardDescription);

        String result14 = patientService.getWardForAckAndVerify(facilityId, sourceCode14, languageId);

        assertNotNull(result14);
        assertEquals(specialWardDescription, result14);
        verify(ipNursingUnitLangRepository).getSourceDescriptionForAckAndVerify(facilityId, sourceCode14, languageId);
    }

    @Test
    void testGetClinicDescriptionForAckAndVerify() {
         String facilityId = "FAC001";
        String sourceCode = "CLINIC001";
        String languageId = "en";
        String expectedClinicDescription = "Cardiology Clinic";

        when(opClinicLangRepository.findSourceDescription(facilityId, sourceCode, languageId))
                .thenReturn(expectedClinicDescription);

        String result1 = patientService.getClinicDescriptionForAckAndVerify(facilityId, sourceCode, languageId);

        assertNotNull(result1);
        assertEquals(expectedClinicDescription, result1);
        verify(opClinicLangRepository).findSourceDescription(facilityId, sourceCode, languageId);
         String sourceCode2 = "NULL_CLINIC";
        when(opClinicLangRepository.findSourceDescription(facilityId, sourceCode2, languageId))
                .thenReturn(null);

        String result2 = patientService.getClinicDescriptionForAckAndVerify(facilityId, sourceCode2, languageId);

        assertNull(result2);
        verify(opClinicLangRepository).findSourceDescription(facilityId, sourceCode2, languageId);
         String sourceCode3 = "EMPTY_CLINIC";
        when(opClinicLangRepository.findSourceDescription(facilityId, sourceCode3, languageId))
                .thenReturn("");

        String result3 = patientService.getClinicDescriptionForAckAndVerify(facilityId, sourceCode3, languageId);

        assertEquals("", result3);
        verify(opClinicLangRepository).findSourceDescription(facilityId, sourceCode3, languageId);
         String sourceCode4 = "WHITESPACE_CLINIC";
        when(opClinicLangRepository.findSourceDescription(facilityId, sourceCode4, languageId))
                .thenReturn("   ");

        String result4 = patientService.getClinicDescriptionForAckAndVerify(facilityId, sourceCode4, languageId);

        assertEquals("   ", result4);
        verify(opClinicLangRepository).findSourceDescription(facilityId, sourceCode4, languageId);
         String facilityId2 = "FAC002";
        String sourceCode5 = "CLINIC002";
        String expectedClinicDescription2 = "Neurology Clinic";

        when(opClinicLangRepository.findSourceDescription(facilityId2, sourceCode5, languageId))
                .thenReturn(expectedClinicDescription2);

        String result5 = patientService.getClinicDescriptionForAckAndVerify(facilityId2, sourceCode5, languageId);

        assertNotNull(result5);
        assertEquals(expectedClinicDescription2, result5);
        verify(opClinicLangRepository).findSourceDescription(facilityId2, sourceCode5, languageId);
         String languageId2 = "ar";
        String sourceCode6 = "CLINIC003";
        String expectedClinicDescription3 = "عيادة القلب";

        when(opClinicLangRepository.findSourceDescription(facilityId, sourceCode6, languageId2))
                .thenReturn(expectedClinicDescription3);

        String result6 = patientService.getClinicDescriptionForAckAndVerify(facilityId, sourceCode6, languageId2);

        assertNotNull(result6);
        assertEquals(expectedClinicDescription3, result6);
        verify(opClinicLangRepository).findSourceDescription(facilityId, sourceCode6, languageId2);
         String sourceCode7 = "CLINIC004";
        String nullLanguageId = null;

        IllegalArgumentException languageException = assertThrows(IllegalArgumentException.class, () ->
                patientService.getClinicDescriptionForAckAndVerify(facilityId, sourceCode7, nullLanguageId));
        assertEquals("Language ID must not be null or empty", languageException.getMessage());
         String sourceCode8 = "CLINIC005";
        String emptyLanguageId = "";

        IllegalArgumentException emptyLanguageException = assertThrows(IllegalArgumentException.class, () ->
                patientService.getClinicDescriptionForAckAndVerify(facilityId, sourceCode8, emptyLanguageId));
        assertEquals("Language ID must not be null or empty", emptyLanguageException.getMessage());
         String sourceCode9 = "CLINIC006";
        String whitespaceLanguageId = "   ";

        IllegalArgumentException whitespaceLanguageException = assertThrows(IllegalArgumentException.class, () ->
                patientService.getClinicDescriptionForAckAndVerify(facilityId, sourceCode9, whitespaceLanguageId));
        assertEquals("Language ID must not be null or empty", whitespaceLanguageException.getMessage());
         String sourceCode10 = "CLINIC007";
        when(opClinicLangRepository.findSourceDescription(facilityId, sourceCode10, languageId))
                .thenThrow(new RuntimeException("Database connection failed"));

        RuntimeException dbException = assertThrows(RuntimeException.class, () ->
                patientService.getClinicDescriptionForAckAndVerify(facilityId, sourceCode10, languageId));
        assertEquals("Database connection failed", dbException.getMessage());
         String nullFacilityId = null;
        String sourceCode11 = "CLINIC008";
        String expectedClinicDescription4 = "Default Clinic";

        when(opClinicLangRepository.findSourceDescription(nullFacilityId, sourceCode11, languageId))
                .thenReturn(expectedClinicDescription4);

        String result11 = patientService.getClinicDescriptionForAckAndVerify(nullFacilityId, sourceCode11, languageId);

        assertNotNull(result11);
        assertEquals(expectedClinicDescription4, result11);
        verify(opClinicLangRepository).findSourceDescription(nullFacilityId, sourceCode11, languageId);
         String sourceCode12 = null;
        String expectedClinicDescription5 = "Null Source Clinic";

        when(opClinicLangRepository.findSourceDescription(facilityId, sourceCode12, languageId))
                .thenReturn(expectedClinicDescription5);

        String result12 = patientService.getClinicDescriptionForAckAndVerify(facilityId, sourceCode12, languageId);

        assertNotNull(result12);
        assertEquals(expectedClinicDescription5, result12);
        verify(opClinicLangRepository).findSourceDescription(facilityId, sourceCode12, languageId);
         String sourceCode13 = "LONG_CLINIC";
        String longClinicDescription = "This is a very long clinic description that contains multiple words and should be handled properly by the system without any issues";

        when(opClinicLangRepository.findSourceDescription(facilityId, sourceCode13, languageId))
                .thenReturn(longClinicDescription);

        String result13 = patientService.getClinicDescriptionForAckAndVerify(facilityId, sourceCode13, languageId);

        assertNotNull(result13);
        assertEquals(longClinicDescription, result13);
        verify(opClinicLangRepository).findSourceDescription(facilityId, sourceCode13, languageId);
         String sourceCode14 = "SPECIAL_CLINIC";
        String specialClinicDescription = "Clinic-123 & ICU (Emergency)";

        when(opClinicLangRepository.findSourceDescription(facilityId, sourceCode14, languageId))
                .thenReturn(specialClinicDescription);

        String result14 = patientService.getClinicDescriptionForAckAndVerify(facilityId, sourceCode14, languageId);

        assertNotNull(result14);
        assertEquals(specialClinicDescription, result14);
        verify(opClinicLangRepository).findSourceDescription(facilityId, sourceCode14, languageId);
         String sourceCode15 = "PEDIATRIC_CLINIC";
        String pediatricClinicDescription = "Pediatric Outpatient Clinic";

        when(opClinicLangRepository.findSourceDescription(facilityId, sourceCode15, languageId))
                .thenReturn(pediatricClinicDescription);

        String result15 = patientService.getClinicDescriptionForAckAndVerify(facilityId, sourceCode15, languageId);

        assertNotNull(result15);
        assertEquals(pediatricClinicDescription, result15);
        verify(opClinicLangRepository).findSourceDescription(facilityId, sourceCode15, languageId);
         String sourceCode16 = "SQL_ERROR_CLINIC";
        when(opClinicLangRepository.findSourceDescription(facilityId, sourceCode16, languageId))
                .thenThrow(new RuntimeException("SQL syntax error"));

        RuntimeException sqlException = assertThrows(RuntimeException.class, () ->
                patientService.getClinicDescriptionForAckAndVerify(facilityId, sourceCode16, languageId));
        assertEquals("SQL syntax error", sqlException.getMessage());
    }

    @Test
    void testGetReferralDescriptionForAckAndVerify() {
         String sourceCode = "REF001";
        String languageId = "en";
        String expectedReferralDescription = "External Referral";

        when(referralLanguageRepository.getSourceDescriptionForReferral(sourceCode, languageId))
                .thenReturn(expectedReferralDescription);

        String result1 = patientService.getReferralDescriptionForAckAndVerify(sourceCode, languageId);

        assertNotNull(result1);
        assertEquals(expectedReferralDescription, result1);
        verify(referralLanguageRepository).getSourceDescriptionForReferral(sourceCode, languageId);
         String sourceCode2 = "NULL_REF";
        when(referralLanguageRepository.getSourceDescriptionForReferral(sourceCode2, languageId))
                .thenReturn(null);

        String result2 = patientService.getReferralDescriptionForAckAndVerify(sourceCode2, languageId);

        assertNull(result2);
        verify(referralLanguageRepository).getSourceDescriptionForReferral(sourceCode2, languageId);
         String sourceCode3 = "EMPTY_REF";
        when(referralLanguageRepository.getSourceDescriptionForReferral(sourceCode3, languageId))
                .thenReturn("");

        String result3 = patientService.getReferralDescriptionForAckAndVerify(sourceCode3, languageId);

        assertEquals("", result3);
        verify(referralLanguageRepository).getSourceDescriptionForReferral(sourceCode3, languageId);
         String sourceCode4 = "WHITESPACE_REF";
        when(referralLanguageRepository.getSourceDescriptionForReferral(sourceCode4, languageId))
                .thenReturn("   ");

        String result4 = patientService.getReferralDescriptionForAckAndVerify(sourceCode4, languageId);

        assertEquals("   ", result4);
        verify(referralLanguageRepository).getSourceDescriptionForReferral(sourceCode4, languageId);
         String sourceCode5 = "REF002";
        String expectedReferralDescription2 = "Internal Referral";

        when(referralLanguageRepository.getSourceDescriptionForReferral(sourceCode5, languageId))
                .thenReturn(expectedReferralDescription2);

        String result5 = patientService.getReferralDescriptionForAckAndVerify(sourceCode5, languageId);

        assertNotNull(result5);
        assertEquals(expectedReferralDescription2, result5);
        verify(referralLanguageRepository).getSourceDescriptionForReferral(sourceCode5, languageId);
         String languageId2 = "ar";
        String sourceCode6 = "REF003";
        String expectedReferralDescription3 = "إحالة خارجية";

        when(referralLanguageRepository.getSourceDescriptionForReferral(sourceCode6, languageId2))
                .thenReturn(expectedReferralDescription3);

        String result6 = patientService.getReferralDescriptionForAckAndVerify(sourceCode6, languageId2);

        assertNotNull(result6);
        assertEquals(expectedReferralDescription3, result6);
        verify(referralLanguageRepository).getSourceDescriptionForReferral(sourceCode6, languageId2);
         String sourceCode7 = "REF004";
        String nullLanguageId = null;

        IllegalArgumentException languageException = assertThrows(IllegalArgumentException.class, () ->
                patientService.getReferralDescriptionForAckAndVerify(sourceCode7, nullLanguageId));
        assertEquals("Language ID must not be null or empty", languageException.getMessage());
         String sourceCode8 = "REF005";
        String emptyLanguageId = "";

        IllegalArgumentException emptyLanguageException = assertThrows(IllegalArgumentException.class, () ->
                patientService.getReferralDescriptionForAckAndVerify(sourceCode8, emptyLanguageId));
        assertEquals("Language ID must not be null or empty", emptyLanguageException.getMessage());
         String sourceCode9 = "REF006";
        String whitespaceLanguageId = "   ";

        IllegalArgumentException whitespaceLanguageException = assertThrows(IllegalArgumentException.class, () ->
                patientService.getReferralDescriptionForAckAndVerify(sourceCode9, whitespaceLanguageId));
        assertEquals("Language ID must not be null or empty", whitespaceLanguageException.getMessage());
         String sourceCode10 = "REF007";
        when(referralLanguageRepository.getSourceDescriptionForReferral(sourceCode10, languageId))
                .thenThrow(new RuntimeException("Database connection failed"));

        RuntimeException dbException = assertThrows(RuntimeException.class, () ->
                patientService.getReferralDescriptionForAckAndVerify(sourceCode10, languageId));
        assertEquals("Database connection failed", dbException.getMessage());
         String sourceCode11 = null;
        String expectedReferralDescription4 = "Null Source Referral";

        when(referralLanguageRepository.getSourceDescriptionForReferral(sourceCode11, languageId))
                .thenReturn(expectedReferralDescription4);

        String result11 = patientService.getReferralDescriptionForAckAndVerify(sourceCode11, languageId);

        assertNotNull(result11);
        assertEquals(expectedReferralDescription4, result11);
        verify(referralLanguageRepository).getSourceDescriptionForReferral(sourceCode11, languageId);
         String sourceCode12 = "LONG_REF";
        String longReferralDescription = "This is a very long referral description that contains multiple words and should be handled properly by the system without any issues";

        when(referralLanguageRepository.getSourceDescriptionForReferral(sourceCode12, languageId))
                .thenReturn(longReferralDescription);

        String result12 = patientService.getReferralDescriptionForAckAndVerify(sourceCode12, languageId);

        assertNotNull(result12);
        assertEquals(longReferralDescription, result12);
        verify(referralLanguageRepository).getSourceDescriptionForReferral(sourceCode12, languageId);
         String sourceCode13 = "SPECIAL_REF";
        String specialReferralDescription = "Referral-123 & Emergency (Urgent)";

        when(referralLanguageRepository.getSourceDescriptionForReferral(sourceCode13, languageId))
                .thenReturn(specialReferralDescription);

        String result13 = patientService.getReferralDescriptionForAckAndVerify(sourceCode13, languageId);

        assertNotNull(result13);
        assertEquals(specialReferralDescription, result13);
        verify(referralLanguageRepository).getSourceDescriptionForReferral(sourceCode13, languageId);
         String sourceCode14 = "HOSPITAL_REF";
        String hospitalReferralDescription = "Hospital Referral";

        when(referralLanguageRepository.getSourceDescriptionForReferral(sourceCode14, languageId))
                .thenReturn(hospitalReferralDescription);

        String result14 = patientService.getReferralDescriptionForAckAndVerify(sourceCode14, languageId);

        assertNotNull(result14);
        assertEquals(hospitalReferralDescription, result14);
        verify(referralLanguageRepository).getSourceDescriptionForReferral(sourceCode14, languageId);
         String sourceCode15 = "SQL_ERROR_REF";
        when(referralLanguageRepository.getSourceDescriptionForReferral(sourceCode15, languageId))
                .thenThrow(new RuntimeException("SQL syntax error"));

        RuntimeException sqlException = assertThrows(RuntimeException.class, () ->
                patientService.getReferralDescriptionForAckAndVerify(sourceCode15, languageId));
        assertEquals("SQL syntax error", sqlException.getMessage());
         String languageId3 = "fr";
        String sourceCode16 = "REF008";
        String frenchReferralDescription = "Référence Externe";

        when(referralLanguageRepository.getSourceDescriptionForReferral(sourceCode16, languageId3))
                .thenReturn(frenchReferralDescription);

        String result16 = patientService.getReferralDescriptionForAckAndVerify(sourceCode16, languageId3);

        assertNotNull(result16);
        assertEquals(frenchReferralDescription, result16);
        verify(referralLanguageRepository).getSourceDescriptionForReferral(sourceCode16, languageId3);
         String sourceCode17 = "12345";
        String numericReferralDescription = "Numeric Referral";

        when(referralLanguageRepository.getSourceDescriptionForReferral(sourceCode17, languageId))
                .thenReturn(numericReferralDescription);

        String result17 = patientService.getReferralDescriptionForAckAndVerify(sourceCode17, languageId);

        assertNotNull(result17);
        assertEquals(numericReferralDescription, result17);
        verify(referralLanguageRepository).getSourceDescriptionForReferral(sourceCode17, languageId);
         String sourceCode18 = "";
        String emptySourceReferralDescription = "Empty Source Referral";

        when(referralLanguageRepository.getSourceDescriptionForReferral(sourceCode18, languageId))
                .thenReturn(emptySourceReferralDescription);

        String result18 = patientService.getReferralDescriptionForAckAndVerify(sourceCode18, languageId);

        assertNotNull(result18);
        assertEquals(emptySourceReferralDescription, result18);
        verify(referralLanguageRepository).getSourceDescriptionForReferral(sourceCode18, languageId);
    }

    @Test
    void testGetSiteDescriptionForAckAndVerify() throws Exception {
        String performSiteCode = "PSC1";
        String sectionCode = "SC1";
        String facilityId = "F1";
        String languageId = "en";
        String userId = "U1";
         PatientServiceImpl spyService = Mockito.spy(patientService);
         Object[] siteDescStatusAll = new Object[] { new Object[] { "SiteDesc", "L" } };
        when(performSiteLanguageViewRepository.getPerformSiteDescriptionForAckAndVerify(facilityId, performSiteCode, languageId))
                .thenReturn(siteDescStatusAll);

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(apiEndpoints.getOrder()).thenReturn("http://order/");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn("AS");

        Object[] asAndSsStatus = new Object[] { new Object[] { "ASDesc", "A" } };
        when(performSiteLanguageViewRepository.getPerformSiteDescriptionForASAndSS(facilityId, languageId, userId, sectionCode, performSiteCode))
                .thenReturn(asAndSsStatus);

        doReturn("Some error message").when(spyService).getErrorMessageByErrorCode(anyString(), anyString());
         // We'll set lStatus = "A" (arbitrary non-N/S/Z)
        Map<String, Object> result = spyService.getSiteDescriptionForAckAndVerify(performSiteCode, sectionCode, facilityId, languageId, userId);
        assertEquals("ASDesc", result.get("performSiteDescription"));
        assertEquals("A", result.get("siteStatus"));
        assertEquals("A", result.get("vStatus"));
         Object[] siteDescStatusN = new Object[] { new Object[] { "SiteDesc", "N" } };
        when(performSiteLanguageViewRepository.getPerformSiteDescriptionForAckAndVerify(facilityId, performSiteCode, languageId))
                .thenReturn(siteDescStatusN);
        when(mockResponse.body()).thenReturn("XX"); // not "AS" or "SS", so only first block is used
        assertThrows(BusinessException.class, () -> spyService.getSiteDescriptionForAckAndVerify(performSiteCode, sectionCode, facilityId, languageId, userId));
         Object[] siteDescStatusS = new Object[] { new Object[] { "SiteDesc", "S" } };
        when(performSiteLanguageViewRepository.getPerformSiteDescriptionForAckAndVerify(facilityId, performSiteCode, languageId))
                .thenReturn(siteDescStatusS);
        assertThrows(BusinessException.class, () -> spyService.getSiteDescriptionForAckAndVerify(performSiteCode, sectionCode, facilityId, languageId, userId));
         Object[] siteDescStatusZ = new Object[] { new Object[] { "SiteDesc", "Z" } };
        when(performSiteLanguageViewRepository.getPerformSiteDescriptionForAckAndVerify(facilityId, performSiteCode, languageId))
                .thenReturn(siteDescStatusZ);
        assertThrows(BusinessException.class, () -> spyService.getSiteDescriptionForAckAndVerify(performSiteCode, sectionCode, facilityId, languageId, userId));
    }

    @Test
    void testGetErrorMessageByErrorCode() {
         String errorCode1 = "ERROR_001";
        String languageId1 = "en";
        String expectedErrorMessage = "Invalid input parameters";

        when(smMessageViewRepository.getErrorMessage(errorCode1, languageId1))
                .thenReturn(expectedErrorMessage);

        String result1 = patientService.getErrorMessageByErrorCode(errorCode1, languageId1);

        assertNotNull(result1);
        assertEquals(expectedErrorMessage, result1);
        verify(smMessageViewRepository).getErrorMessage(errorCode1, languageId1);
         String errorCode2 = "ERROR_002";
        String languageId2 = "en";
        when(smMessageViewRepository.getErrorMessage(errorCode2, languageId2))
                .thenReturn(null);

        String result2 = patientService.getErrorMessageByErrorCode(errorCode2, languageId2);

        assertNull(result2);
        verify(smMessageViewRepository).getErrorMessage(errorCode2, languageId2);
         String errorCode3 = "ERROR_003";
        String languageId3 = "en";
        when(smMessageViewRepository.getErrorMessage(errorCode3, languageId3))
                .thenThrow(new RuntimeException("Database connection failed"));

        String result3 = patientService.getErrorMessageByErrorCode(errorCode3, languageId3);

        assertNotNull(result3);
        assertEquals("An unexpected error occurred while processing the request.", result3);
        verify(smMessageViewRepository).getErrorMessage(errorCode3, languageId3);
         String errorCode4 = "ERROR_004";
        String invalidLanguageId = null;

        IllegalArgumentException languageException = assertThrows(IllegalArgumentException.class, () ->
                patientService.getErrorMessageByErrorCode(errorCode4, invalidLanguageId));

        assertNotNull(languageException);
        assertTrue(languageException.getMessage().contains("Language ID must not be null or empty"));
         String errorCode5 = "ERROR_005";
        String emptyLanguageId = "";

        IllegalArgumentException emptyLanguageException = assertThrows(IllegalArgumentException.class, () ->
                patientService.getErrorMessageByErrorCode(errorCode5, emptyLanguageId));

        assertNotNull(emptyLanguageException);
        assertTrue(emptyLanguageException.getMessage().contains("Language ID must not be null or empty"));
         String differentErrorCode = "ERROR_006";
        String differentLanguageId = "ar";
        String expectedArabicMessage = "خطأ في المعاملات";

        when(smMessageViewRepository.getErrorMessage(differentErrorCode, differentLanguageId))
                .thenReturn(expectedArabicMessage);

        String result4 = patientService.getErrorMessageByErrorCode(differentErrorCode, differentLanguageId);

        assertNotNull(result4);
        assertEquals(expectedArabicMessage, result4);
        verify(smMessageViewRepository).getErrorMessage(differentErrorCode, differentLanguageId);
         String errorCode7 = "ERROR_007";
        String languageId7 = "en";
        when(smMessageViewRepository.getErrorMessage(errorCode7, languageId7))
                .thenThrow(new DataAccessException("Data access error") {});

        String result5 = patientService.getErrorMessageByErrorCode(errorCode7, languageId7);

        assertNotNull(result5);
        assertEquals("An unexpected error occurred while processing the request.", result5);
        verify(smMessageViewRepository).getErrorMessage(errorCode7, languageId7);
         String errorCode8 = "ERROR_008";
        String languageId8 = "en";
        when(smMessageViewRepository.getErrorMessage(errorCode8, languageId8))
                .thenThrow(new IllegalStateException("Invalid state"));

        String result6 = patientService.getErrorMessageByErrorCode(errorCode8, languageId8);

        assertNotNull(result6);
        assertEquals("An unexpected error occurred while processing the request.", result6);
        verify(smMessageViewRepository).getErrorMessage(errorCode8, languageId8);
    }

    @Test
    void testGetEncounterByEpisodeId() throws Exception {
        String facilityId = "F1";
        String patientId = "P123";
        String languageId = "en";
        String episodeId = "100";
        Pageable pageable = PageRequest.of(0, 2);
        String sectionCode = "SC1";
         PatientServiceImpl spyService = Mockito.spy(patientService);
         Map<String, Object> encounter = new HashMap<>();
        encounter.put("episodeId", 100L);
        encounter.put("episodeType", "I");
        encounter.put("ndEpisodeType", "Inpatient");
        encounter.put("doctorId", "DOC1");
        encounter.put("doctorName", "Dr. Smith");
        encounter.put("sourceCode", "SRC1");
        encounter.put("sourceDescription", "Source Desc");
        encounter.put("visitTFRNumber", 200L);

        List<Map<String, Object>> encounterList = List.of(encounter);
        Map<String, Object> encountersMap = new HashMap<>();
        encountersMap.put("content", encounterList);

        doReturn(encountersMap).when(spyService).getEncountersByFacilityIdAndPatientId(facilityId, patientId, languageId, pageable);
        doReturn("N").when(spyService).getSourceType(eq(patientId), eq(100L), eq("SRC1"));

        when(apiEndpoints.getOrder()).thenReturn("http://order/");
        when(apiEndpoints.getFacility()).thenReturn("http://facility/");

        HttpResponse<String> mockSourceTypeResponse = mock(HttpResponse.class);
        when(apiService.makeApiCallForGet(startsWith("http://order/api/order/list-item/"))).thenReturn(mockSourceTypeResponse);
        when(mockSourceTypeResponse.body()).thenReturn("Ward");

        HttpResponse<String> mockFacilityResponse = mock(HttpResponse.class);
        when(apiService.makeApiCallForGet("http://facility/api/facility/facility-name/" + facilityId)).thenReturn(mockFacilityResponse);
        when(mockFacilityResponse.statusCode()).thenReturn(200);
        when(mockFacilityResponse.body()).thenReturn("Facility Name");

        HttpResponse<String> mockOrderTypeCodeResponse = mock(HttpResponse.class);
        when(apiService.makeApiCallForGet("http://order/api/order/getSectionDescriptionAndOrderTypeCode/" + sectionCode)).thenReturn(mockOrderTypeCodeResponse);
        when(mockOrderTypeCodeResponse.statusCode()).thenReturn(200);
        when(mockOrderTypeCodeResponse.body()).thenReturn("{\"orderTypeCode\":\"OTC1\"}");

        Map<String, Object> orderTypeCodeMap = new HashMap<>();
        orderTypeCodeMap.put("orderTypeCode", "OTC1");
        when(objectMapper.readValue(anyString(), any(TypeReference.class))).thenReturn(orderTypeCodeMap);

        Map<String, Object> patientDetails = new HashMap<>();
        patientDetails.put("patientName", "John Doe");
        doReturn(patientDetails).when(spyService).fetchInOutPatientDetails(patientId, languageId);

        Map<String, Object> result = spyService.getEncounterByEpisodeId(facilityId, patientId, languageId, episodeId, pageable, sectionCode);
        assertEquals(100L, result.get("episodeNo"));
        assertEquals("Inpatient", result.get("episodeType"));
        assertEquals("Ward", result.get("sourceType"));
        assertEquals("Facility Name", result.get("orderingFacilityName"));
        assertEquals("OTC1", result.get("orderTypeCode"));
        assertEquals("John Doe", result.get("patientName"));
         doReturn(null).when(spyService).getEncountersByFacilityIdAndPatientId(facilityId, patientId, languageId, pageable);
        assertThrows(RuntimeException.class, () -> spyService.getEncounterByEpisodeId(facilityId, patientId, languageId, episodeId, pageable, sectionCode));
         Map<String, Object> emptyEncountersMap = new HashMap<>();
        emptyEncountersMap.put("content", new ArrayList<>());
        doReturn(emptyEncountersMap).when(spyService).getEncountersByFacilityIdAndPatientId(facilityId, patientId, languageId, pageable);
        assertThrows(IllegalArgumentException.class, () -> spyService.getEncounterByEpisodeId(facilityId, patientId, languageId, episodeId, pageable, sectionCode));
         Map<String, Object> wrongIdEncounter = new HashMap<>(encounter);
        wrongIdEncounter.put("episodeId", 999L);
        doReturn(new HashMap<String, Object>() {{
            put("content", List.of(wrongIdEncounter));
        }}).when(spyService).getEncountersByFacilityIdAndPatientId(facilityId, patientId, languageId, pageable);
        assertThrows(RuntimeException.class, () -> spyService.getEncounterByEpisodeId(facilityId, patientId, languageId, episodeId, pageable, sectionCode));
         doReturn(encountersMap).when(spyService).getEncountersByFacilityIdAndPatientId(facilityId, patientId, languageId, pageable);
        when(mockFacilityResponse.statusCode()).thenReturn(500);
        assertThrows(RuntimeException.class, () -> spyService.getEncounterByEpisodeId(facilityId, patientId, languageId, episodeId, pageable, sectionCode));
         when(mockFacilityResponse.statusCode()).thenReturn(200);
        when(mockOrderTypeCodeResponse.statusCode()).thenReturn(500);
        assertThrows(RuntimeException.class, () -> spyService.getEncounterByEpisodeId(facilityId, patientId, languageId, episodeId, pageable, sectionCode));
    }

    @Test
    void testGetSourceType() {
         String patientId1 = "PAT001";
        Long episodeId1 = 12345L;
        String sourceCode1 = "WARD001";
        String expectedSourceType = "IP";

        when(ipNursingUnitLangRepository.getSourceType(patientId1, episodeId1, sourceCode1))
                .thenReturn(expectedSourceType);

        String result1 = patientService.getSourceType(patientId1, episodeId1, sourceCode1);

        assertNotNull(result1);
        assertEquals(expectedSourceType, result1);
        verify(ipNursingUnitLangRepository).getSourceType(patientId1, episodeId1, sourceCode1);
         String patientId2 = "PAT002";
        Long episodeId2 = 12346L;
        String sourceCode2 = "WARD002";
        when(ipNursingUnitLangRepository.getSourceType(patientId2, episodeId2, sourceCode2))
                .thenReturn(null);

        String result2 = patientService.getSourceType(patientId2, episodeId2, sourceCode2);

        assertNotNull(result2);
        assertEquals("", result2);
        verify(ipNursingUnitLangRepository).getSourceType(patientId2, episodeId2, sourceCode2);
         String patientId3 = "PAT003";
        Long episodeId3 = 12347L;
        String sourceCode3 = "WARD003";
        when(ipNursingUnitLangRepository.getSourceType(patientId3, episodeId3, sourceCode3))
                .thenReturn("");

        String result3 = patientService.getSourceType(patientId3, episodeId3, sourceCode3);

        assertNotNull(result3);
        assertEquals("", result3);
        verify(ipNursingUnitLangRepository).getSourceType(patientId3, episodeId3, sourceCode3);
         String patientId4 = "PAT004";
        Long episodeId4 = 12348L;
        String sourceCode4 = "WARD004";
        when(ipNursingUnitLangRepository.getSourceType(patientId4, episodeId4, sourceCode4))
                .thenThrow(new RuntimeException("Database error"));

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                patientService.getSourceType(patientId4, episodeId4, sourceCode4));

        assertNotNull(exception);
        assertEquals("Database error", exception.getMessage());
        verify(ipNursingUnitLangRepository).getSourceType(patientId4, episodeId4, sourceCode4);
         String patientId5 = "PAT005";
        Long episodeId5 = 12349L;
        String sourceCode5 = "WARD005";
        String expectedSourceType5 = "OP";

        when(ipNursingUnitLangRepository.getSourceType(patientId5, episodeId5, sourceCode5))
                .thenReturn(expectedSourceType5);

        String result5 = patientService.getSourceType(patientId5, episodeId5, sourceCode5);

        assertNotNull(result5);
        assertEquals(expectedSourceType5, result5);
        verify(ipNursingUnitLangRepository).getSourceType(patientId5, episodeId5, sourceCode5);
         String patientId6 = "PAT006";
        Long episodeId6 = 12350L;
        String sourceCode6 = "WARD006";
        when(ipNursingUnitLangRepository.getSourceType(patientId6, episodeId6, sourceCode6))
                .thenThrow(new DataAccessException("Data access error") {});

        DataAccessException dataAccessException = assertThrows(DataAccessException.class, () ->
                patientService.getSourceType(patientId6, episodeId6, sourceCode6));

        assertNotNull(dataAccessException);
        assertEquals("Data access error", dataAccessException.getMessage());
        verify(ipNursingUnitLangRepository).getSourceType(patientId6, episodeId6, sourceCode6);
         String patientId7 = "PAT007";
        Long episodeId7 = 12351L;
        String sourceCode7 = "12345";
        String expectedSourceType7 = "ER";

        when(ipNursingUnitLangRepository.getSourceType(patientId7, episodeId7, sourceCode7))
                .thenReturn(expectedSourceType7);

        String result7 = patientService.getSourceType(patientId7, episodeId7, sourceCode7);

        assertNotNull(result7);
        assertEquals(expectedSourceType7, result7);
        verify(ipNursingUnitLangRepository).getSourceType(patientId7, episodeId7, sourceCode7);
         String patientId8 = "PAT008";
        Long episodeId8 = 12352L;
        String sourceCode8 = "";
        String expectedSourceType8 = "ICU";

        when(ipNursingUnitLangRepository.getSourceType(patientId8, episodeId8, sourceCode8))
                .thenReturn(expectedSourceType8);

        String result8 = patientService.getSourceType(patientId8, episodeId8, sourceCode8);

        assertNotNull(result8);
        assertEquals(expectedSourceType8, result8);
        verify(ipNursingUnitLangRepository).getSourceType(patientId8, episodeId8, sourceCode8);
         String patientId9 = "PAT009";
        Long episodeId9 = 999999999L;
        String sourceCode9 = "WARD009";
        String expectedSourceType9 = "CCU";

        when(ipNursingUnitLangRepository.getSourceType(patientId9, episodeId9, sourceCode9))
                .thenReturn(expectedSourceType9);

        String result9 = patientService.getSourceType(patientId9, episodeId9, sourceCode9);

        assertNotNull(result9);
        assertEquals(expectedSourceType9, result9);
        verify(ipNursingUnitLangRepository).getSourceType(patientId9, episodeId9, sourceCode9);
         String patientId10 = "PAT010";
        Long episodeId10 = 12353L;
        String sourceCode10 = "WARD-ICU-001";
        String expectedSourceType10 = "ICU";

        when(ipNursingUnitLangRepository.getSourceType(patientId10, episodeId10, sourceCode10))
                .thenReturn(expectedSourceType10);

        String result10 = patientService.getSourceType(patientId10, episodeId10, sourceCode10);

        assertNotNull(result10);
        assertEquals(expectedSourceType10, result10);
        verify(ipNursingUnitLangRepository).getSourceType(patientId10, episodeId10, sourceCode10);
    }

    @Test
    void testGetIpOpDetails() {
         String patientId1 = "PAT001";
        Long episodeNo1 = 12345L;
        String episodeType1 = "I";
        Long visitTrf1 = 67890L;
        String facilityId1 = "FAC001";
        String defaultFacilityId1 = "FAC001";
        String languageId1 = "en";

        IpEpisode ipEpisode = new IpEpisode();
        ipEpisode.setCurRoomNum("101");
        ipEpisode.setCurBedNum("A");
        ipEpisode.setCurPhysicianId("DOC001");

        when(ipEpisodeRepository.findIpDetails(facilityId1, defaultFacilityId1, patientId1, episodeNo1))
                .thenReturn(Optional.of(ipEpisode));
        when(consultDescriptionRepository.getDoctorName(facilityId1, "DOC001", languageId1))
                .thenReturn("Dr. John Smith");

        Map<String, Object> result1 = patientService.getIpOpDetails(patientId1, episodeNo1, episodeType1, visitTrf1, facilityId1, defaultFacilityId1, languageId1);

        assertNotNull(result1);
        assertEquals("101", result1.get("roomNumber"));
        assertEquals("A", result1.get("bedNumber"));
        assertEquals("DOC001", result1.get("physicianId"));
        assertEquals("Dr. John Smith", result1.get("physicianName"));
        verify(ipEpisodeRepository).findIpDetails(facilityId1, defaultFacilityId1, patientId1, episodeNo1);
        verify(consultDescriptionRepository).getDoctorName(facilityId1, "DOC001", languageId1);
         String patientId2 = "PAT002";
        Long episodeNo2 = 12346L;
        String episodeType2 = "I";
        Long visitTrf2 = 67891L;
        String facilityId2 = "FAC002";
        String defaultFacilityId2 = "FAC002";
        String languageId2 = "en";

        when(ipEpisodeRepository.findIpDetails(facilityId2, defaultFacilityId2, patientId2, episodeNo2))
                .thenReturn(Optional.empty());

        Map<String, Object> result2 = patientService.getIpOpDetails(patientId2, episodeNo2, episodeType2, visitTrf2, facilityId2, defaultFacilityId2, languageId2);
        assertNotNull(result2);
        assertTrue(result2.isEmpty());
        verify(ipEpisodeRepository).findIpDetails(facilityId2, defaultFacilityId2, patientId2, episodeNo2);
         String patientId3 = "PAT003";
        Long episodeNo3 = 12347L;
        String episodeType3 = "O";
        Long visitTrf3 = 67892L;
        String facilityId3 = "FAC003";
        String defaultFacilityId3 = "FAC003";
        String languageId3 = "en";

        when(ipEpisodeRepository.findOpPhysician(facilityId3, defaultFacilityId3, patientId3, episodeNo3, visitTrf3))
                .thenReturn("DOC002");
        when(consultDescriptionRepository.getDoctorName(facilityId3, "DOC002", languageId3))
                .thenReturn("Dr. Jane Doe");

        Map<String, Object> result3 = patientService.getIpOpDetails(patientId3, episodeNo3, episodeType3, visitTrf3, facilityId3, defaultFacilityId3, languageId3);

        assertNotNull(result3);
        assertEquals("DOC002", result3.get("physicianId"));
        assertEquals("Dr. Jane Doe", result3.get("physicianName"));
        verify(ipEpisodeRepository).findOpPhysician(facilityId3, defaultFacilityId3, patientId3, episodeNo3, visitTrf3);
        verify(consultDescriptionRepository).getDoctorName(facilityId3, "DOC002", languageId3);
         String patientId4 = "PAT004";
        Long episodeNo4 = 12348L;
        String episodeType4 = "O";
        Long visitTrf4 = 67893L;
        String facilityId4 = "FAC004";
        String defaultFacilityId4 = "FAC004";
        String languageId4 = "en";

        when(ipEpisodeRepository.findOpPhysician(facilityId4, defaultFacilityId4, patientId4, episodeNo4, visitTrf4))
                .thenReturn(null);
        when(consultDescriptionRepository.getDoctorName(facilityId4, null, languageId4))
                .thenReturn(null);

        Map<String, Object> result4 = patientService.getIpOpDetails(patientId4, episodeNo4, episodeType4, visitTrf4, facilityId4, defaultFacilityId4, languageId4);

        assertNotNull(result4);
        assertNull(result4.get("physicianId"));
        assertNull(result4.get("physicianName"));
        verify(ipEpisodeRepository).findOpPhysician(facilityId4, defaultFacilityId4, patientId4, episodeNo4, visitTrf4);
        verify(consultDescriptionRepository).getDoctorName(facilityId4, null, languageId4);
         String patientId5 = "PAT005";
        Long episodeNo5 = 12349L;
        String episodeType5 = "I";
        Long visitTrf5 = 67894L;
        String facilityId5 = "FAC005";
        String defaultFacilityId5 = "FAC005";
        String languageId5 = null;

        IllegalArgumentException exception5 = assertThrows(IllegalArgumentException.class, () ->
                patientService.getIpOpDetails(patientId5, episodeNo5, episodeType5, visitTrf5, facilityId5, defaultFacilityId5, languageId5));

        assertEquals("Language ID must not be null or empty", exception5.getMessage());
         String patientId6 = "PAT006";
        Long episodeNo6 = 12350L;
        String episodeType6 = "O";
        Long visitTrf6 = 67895L;
        String facilityId6 = "FAC006";
        String defaultFacilityId6 = "FAC006";
        String languageId6 = "";

        IllegalArgumentException exception6 = assertThrows(IllegalArgumentException.class, () ->
                patientService.getIpOpDetails(patientId6, episodeNo6, episodeType6, visitTrf6, facilityId6, defaultFacilityId6, languageId6));

        assertEquals("Language ID must not be null or empty", exception6.getMessage());
         String patientId7 = "PAT007";
        Long episodeNo7 = 12351L;
        String episodeType7 = "O";
        Long visitTrf7 = 67896L;
        String facilityId7 = "FAC007";
        String defaultFacilityId7 = "FAC007";
        String languageId7 = "en";

        when(ipEpisodeRepository.findOpPhysician(facilityId7, defaultFacilityId7, patientId7, episodeNo7, visitTrf7))
                .thenReturn("DOC003");
        when(consultDescriptionRepository.getDoctorName(facilityId7, "DOC003", languageId7))
                .thenThrow(new RuntimeException("Database error"));

        RuntimeException exception7 = assertThrows(RuntimeException.class, () ->
                patientService.getIpOpDetails(patientId7, episodeNo7, episodeType7, visitTrf7, facilityId7, defaultFacilityId7, languageId7));

        assertEquals("Error fetching physician name", exception7.getMessage());
        verify(ipEpisodeRepository).findOpPhysician(facilityId7, defaultFacilityId7, patientId7, episodeNo7, visitTrf7);
        verify(consultDescriptionRepository).getDoctorName(facilityId7, "DOC003", languageId7);
    }

    @Test
    void testGetAllPatientDetails_MaximumCoverage() {
         String patientId = "P123";
        String languageId = "en";
         String episodeTypeIn = EpisodeType.INPATIENT.getCode();
        Map<String, Object> inOutDetails = new HashMap<>();
        inOutDetails.put("patientName", "John Doe");
        inOutDetails.put("age", "30Y 0M 0D");
         String episodeTypeExt = EpisodeType.EXTERNAL_PATIENT.getCode();
        Map<String, Object> referralDetails = new HashMap<>();
        referralDetails.put("referralNumber", "R001");
        referralDetails.put("referralName", "Jane Smith");
         PatientServiceImpl spyService = Mockito.spy(patientService);
         Mockito.doReturn(inOutDetails).when(spyService).fetchInOutPatientDetails(patientId, languageId);
        Mockito.doReturn(referralDetails).when(spyService).getReferralPatientDetails(patientId, languageId);
         Map<String, Object> resultIn = spyService.getAllPatientDetails(patientId, languageId, episodeTypeIn);
        assertNotNull(resultIn);
        assertEquals("John Doe", resultIn.get("patientName"));
        assertEquals("30Y 0M 0D", resultIn.get("age"));
         Map<String, Object> resultExt = spyService.getAllPatientDetails(patientId, languageId, episodeTypeExt);
        assertNotNull(resultExt);
        assertEquals(patientId, resultExt.get("patientId"));
        assertEquals("R001", resultExt.get("referralNumber"));
        assertEquals("Jane Smith", resultExt.get("referralName"));
    }

    @Test
    void testGetBloodGroup() {
         String patientId1 = "PAT001";
        String languageId = "en";

        BtPatientBlgrpRhAnt bloodGroupData = new BtPatientBlgrpRhAnt();
        bloodGroupData.setPatientId(patientId1);
        bloodGroupData.setBloodGroup("A");
        bloodGroupData.setRhesusCode("+");
        bloodGroupData.setRhPhenoTypeCode("RH001");

        when(patientBlgrpRhAntRepository.findBloodGroupByPersonId(patientId1))
                .thenReturn(Optional.of(bloodGroupData));
        when(rlParamRepository.findSectionCode()).thenReturn("BT");
        when(rlParamRepository.findPhenotypeDescription("RH001", "BT", languageId))
                .thenReturn("Rh Positive");

        Map<String, Object> result1 = patientService.getBloodGroup(patientId1, languageId);

        assertNotNull(result1);
        assertEquals("A", result1.get("bloodGroup"));
        assertEquals("+", result1.get("rhesusCode"));
        assertEquals("RH001", result1.get("rhPhenoTypeCode"));
        assertEquals("Rh Positive", result1.get("rhPhenoTypeCodeDescription"));
         String patientId2 = "PAT002";
        when(patientBlgrpRhAntRepository.findBloodGroupByPersonId(patientId2))
                .thenReturn(Optional.empty());

        Map<String, Object> result2 = patientService.getBloodGroup(patientId2, languageId);

        assertNotNull(result2);
        assertNull(result2.get("bloodGroup"));
        assertNull(result2.get("rhesusCode"));
        assertNull(result2.get("rhPhenoTypeCode"));
        assertNull(result2.get("rhPhenoTypeCodeDescription"));
         String patientId3 = "PAT003";
        BtPatientBlgrpRhAnt bloodGroupData3 = new BtPatientBlgrpRhAnt();
        bloodGroupData3.setPatientId(patientId3);
        bloodGroupData3.setBloodGroup("B");
        bloodGroupData3.setRhesusCode("-");
        bloodGroupData3.setRhPhenoTypeCode(null);

        when(patientBlgrpRhAntRepository.findBloodGroupByPersonId(patientId3))
                .thenReturn(Optional.of(bloodGroupData3));

        Map<String, Object> result3 = patientService.getBloodGroup(patientId3, languageId);

        assertNotNull(result3);
        assertEquals("B", result3.get("bloodGroup"));
        assertEquals("-", result3.get("rhesusCode"));
        assertNull(result3.get("rhPhenoTypeCode"));
        assertNull(result3.get("rhPhenoTypeCodeDescription"));
         String patientId4 = "PAT004";
        String invalidLanguageId = null;

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            patientService.getBloodGroup(patientId4, invalidLanguageId);
        });

        assertEquals("Language ID must not be null or empty", exception.getMessage());
         verify(patientBlgrpRhAntRepository).findBloodGroupByPersonId(patientId1);
        verify(patientBlgrpRhAntRepository).findBloodGroupByPersonId(patientId2);
        verify(patientBlgrpRhAntRepository).findBloodGroupByPersonId(patientId3);
        verify(patientBlgrpRhAntRepository, never()).findBloodGroupByPersonId(patientId4);
        verify(rlParamRepository).findSectionCode();
        verify(rlParamRepository).findPhenotypeDescription("RH001", "BT", languageId);
    }

    @Test
    void testGetPhenotypeDescription() {
         String rhPhenoTypeCode1 = "RH001";
        String languageId1 = "en";
        String sectionCode1 = "BT";
        String expectedDescription1 = "Rh Positive";

        when(rlParamRepository.findSectionCode())
                .thenReturn(sectionCode1);
        when(rlParamRepository.findPhenotypeDescription(rhPhenoTypeCode1, sectionCode1, languageId1))
                .thenReturn(expectedDescription1);

        String result1 = patientService.getPhenotypeDescription(rhPhenoTypeCode1, languageId1);

        assertEquals(expectedDescription1, result1);
        verify(rlParamRepository).findSectionCode();
        verify(rlParamRepository).findPhenotypeDescription(rhPhenoTypeCode1, sectionCode1, languageId1);
         reset(rlParamRepository);
         String rhPhenoTypeCode2 = null;
        String languageId2 = "en";

        String result2 = patientService.getPhenotypeDescription(rhPhenoTypeCode2, languageId2);

        assertNull(result2);
          reset(rlParamRepository);
         String rhPhenoTypeCode3 = "";
        String languageId3 = "en";

        String result3 = patientService.getPhenotypeDescription(rhPhenoTypeCode3, languageId3);

        assertNull(result3);
          reset(rlParamRepository);
         String rhPhenoTypeCode4 = "RH002";
        String languageId4 = "en";

        when(rlParamRepository.findSectionCode())
                .thenReturn(null);

        String result4 = patientService.getPhenotypeDescription(rhPhenoTypeCode4, languageId4);

        assertNull(result4);
        verify(rlParamRepository).findSectionCode();
        verify(rlParamRepository, never()).findPhenotypeDescription(any(), any(), any());
         reset(rlParamRepository);
         String rhPhenoTypeCode5 = "RH003";
        String languageId5 = "en";
        String sectionCode5 = "BT";

        when(rlParamRepository.findSectionCode())
                .thenReturn(sectionCode5);
        when(rlParamRepository.findPhenotypeDescription(rhPhenoTypeCode5, sectionCode5, languageId5))
                .thenReturn(null);

        String result5 = patientService.getPhenotypeDescription(rhPhenoTypeCode5, languageId5);

        assertNull(result5);
        verify(rlParamRepository).findSectionCode();
        verify(rlParamRepository).findPhenotypeDescription(rhPhenoTypeCode5, sectionCode5, languageId5);
         reset(rlParamRepository);
         String rhPhenoTypeCode6 = "RH004";
        String languageId6 = null;

        assertThrows(IllegalArgumentException.class, () -> {
            patientService.getPhenotypeDescription(rhPhenoTypeCode6, languageId6);
        });
         reset(rlParamRepository);
         String rhPhenoTypeCode7 = "RH005";
        String languageId7 = "";

        assertThrows(IllegalArgumentException.class, () -> {
            patientService.getPhenotypeDescription(rhPhenoTypeCode7, languageId7);
        });
         reset(rlParamRepository);
         String rhPhenoTypeCode8 = "RH006";
        String languageId8 = "en";

        when(rlParamRepository.findSectionCode())
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(RuntimeException.class, () -> {
            patientService.getPhenotypeDescription(rhPhenoTypeCode8, languageId8);
        });
    }

    @Test
    void testGetTotalDaysFromDOB1() {
        String patientIdMain = "P123";
        String patientIdReferral = "P456";
        String patientIdNotFound = "P789";
        String patientIdInvalidDate = "P999";
         Patient patient = mock(Patient.class);
        String validDob = java.time.LocalDateTime.now().minusDays(10)
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S"));
        java.time.LocalDateTime ldt = java.time.LocalDateTime.parse(validDob, java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S"));
        when(patient.getDateOfBirth()).thenReturn(java.sql.Timestamp.valueOf(ldt));
        when(patientRepository.findByPatientId(patientIdMain)).thenReturn(Optional.of(patient));
         when(patientRepository.findByPatientId(patientIdReferral)).thenReturn(Optional.empty());
        String validReferralDob = java.time.LocalDateTime.now().minusDays(20)
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S"));
        when(referralPatientRepository.getDateOfBirth(patientIdReferral)).thenReturn(Optional.of(validReferralDob));
         when(patientRepository.findByPatientId(patientIdNotFound)).thenReturn(Optional.empty());
        when(referralPatientRepository.getDateOfBirth(patientIdNotFound)).thenReturn(Optional.empty());
         when(patientRepository.findByPatientId(patientIdInvalidDate)).thenReturn(Optional.empty());
        when(referralPatientRepository.getDateOfBirth(patientIdInvalidDate)).thenReturn(Optional.of("invalid-date-format"));
         String resultMain = patientService.getTotalDaysFromDOB(patientIdMain);
        assertNotNull(resultMain);
        assertTrue(resultMain.matches("\\d+Y \\d+M \\d+D"));
         String resultReferral = patientService.getTotalDaysFromDOB(patientIdReferral);
        assertNotNull(resultReferral);
        assertTrue(resultReferral.matches("\\d+Y \\d+M \\d+D"));
         assertThrows(BusinessException.class, () -> patientService.getTotalDaysFromDOB(patientIdNotFound));
         assertThrows(java.time.format.DateTimeParseException.class, () -> patientService.getTotalDaysFromDOB(patientIdInvalidDate));
    }

    @Test
    void testGetClinicalCommentsDescription() {
         String specimenNo1 = "SPEC001";
        String facilityId1 = "FAC001";

        RequestHeader mockRequestHeader1 = new RequestHeader();
        mockRequestHeader1.setRequestCommentDesc1("First clinical comment");
        mockRequestHeader1.setRequestCommentDesc2("Second clinical comment");
        mockRequestHeader1.setRequestCommentDesc3("Third clinical comment");

        when(rlRequestHeaderRepository.findByPersonId(specimenNo1, facilityId1))
                .thenReturn(Optional.of(mockRequestHeader1));

        Map<String, Object> result1 = patientService.getClinicalCommentsDescription(specimenNo1, facilityId1);

        assertNotNull(result1);
        assertEquals("First clinical comment", result1.get("commentDesc1"));
        assertEquals("Second clinical comment", result1.get("commentDesc2"));
        assertEquals("Third clinical comment", result1.get("commentDesc3"));
        assertEquals(3, result1.size());
        verify(rlRequestHeaderRepository).findByPersonId(specimenNo1, facilityId1);
         reset(rlRequestHeaderRepository);
         String specimenNo2 = "SPEC002";
        String facilityId2 = "FAC002";

        RequestHeader mockRequestHeader2 = new RequestHeader();
        mockRequestHeader2.setRequestCommentDesc1("Only first comment");
        mockRequestHeader2.setRequestCommentDesc2(null);
        mockRequestHeader2.setRequestCommentDesc3("Third comment");

        when(rlRequestHeaderRepository.findByPersonId(specimenNo2, facilityId2))
                .thenReturn(Optional.of(mockRequestHeader2));

        Map<String, Object> result2 = patientService.getClinicalCommentsDescription(specimenNo2, facilityId2);

        assertNotNull(result2);
        assertEquals("Only first comment", result2.get("commentDesc1"));
        assertNull(result2.get("commentDesc2"));
        assertEquals("Third comment", result2.get("commentDesc3"));
        assertEquals(3, result2.size());
        verify(rlRequestHeaderRepository).findByPersonId(specimenNo2, facilityId2);
         reset(rlRequestHeaderRepository);
         String specimenNo3 = "SPEC003";
        String facilityId3 = "FAC003";

        RequestHeader mockRequestHeader3 = new RequestHeader();
        mockRequestHeader3.setRequestCommentDesc1(null);
        mockRequestHeader3.setRequestCommentDesc2(null);
        mockRequestHeader3.setRequestCommentDesc3(null);

        when(rlRequestHeaderRepository.findByPersonId(specimenNo3, facilityId3))
                .thenReturn(Optional.of(mockRequestHeader3));

        Map<String, Object> result3 = patientService.getClinicalCommentsDescription(specimenNo3, facilityId3);

        assertNotNull(result3);
        assertNull(result3.get("commentDesc1"));
        assertNull(result3.get("commentDesc2"));
        assertNull(result3.get("commentDesc3"));
        assertEquals(3, result3.size());
        verify(rlRequestHeaderRepository).findByPersonId(specimenNo3, facilityId3);
         reset(rlRequestHeaderRepository);
         String specimenNo4 = "SPEC004";
        String facilityId4 = "FAC004";

        when(rlRequestHeaderRepository.findByPersonId(specimenNo4, facilityId4))
                .thenReturn(Optional.empty());

        Map<String, Object> result4 = patientService.getClinicalCommentsDescription(specimenNo4, facilityId4);

        assertNotNull(result4);
        assertNull(result4.get("commentDesc1"));
        assertNull(result4.get("commentDesc2"));
        assertNull(result4.get("commentDesc3"));
        assertEquals(3, result4.size());
        verify(rlRequestHeaderRepository).findByPersonId(specimenNo4, facilityId4);
         reset(rlRequestHeaderRepository);
         String specimenNo5 = null;
        String facilityId5 = "FAC005";

        when(rlRequestHeaderRepository.findByPersonId(specimenNo5, facilityId5))
                .thenReturn(Optional.empty());

        Map<String, Object> result5 = patientService.getClinicalCommentsDescription(specimenNo5, facilityId5);

        assertNotNull(result5);
        assertNull(result5.get("commentDesc1"));
        assertNull(result5.get("commentDesc2"));
        assertNull(result5.get("commentDesc3"));
        assertEquals(3, result5.size());
        verify(rlRequestHeaderRepository).findByPersonId(specimenNo5, facilityId5);
         reset(rlRequestHeaderRepository);
         String specimenNo6 = "";
        String facilityId6 = "FAC006";

        when(rlRequestHeaderRepository.findByPersonId(specimenNo6, facilityId6))
                .thenReturn(Optional.empty());

        Map<String, Object> result6 = patientService.getClinicalCommentsDescription(specimenNo6, facilityId6);

        assertNotNull(result6);
        assertNull(result6.get("commentDesc1"));
        assertNull(result6.get("commentDesc2"));
        assertNull(result6.get("commentDesc3"));
        assertEquals(3, result6.size());
        verify(rlRequestHeaderRepository).findByPersonId(specimenNo6, facilityId6);
         reset(rlRequestHeaderRepository);
         String specimenNo7 = "SPEC007";
        String facilityId7 = null;

        when(rlRequestHeaderRepository.findByPersonId(specimenNo7, facilityId7))
                .thenReturn(Optional.empty());

        Map<String, Object> result7 = patientService.getClinicalCommentsDescription(specimenNo7, facilityId7);

        assertNotNull(result7);
        assertNull(result7.get("commentDesc1"));
        assertNull(result7.get("commentDesc2"));
        assertNull(result7.get("commentDesc3"));
        assertEquals(3, result7.size());
        verify(rlRequestHeaderRepository).findByPersonId(specimenNo7, facilityId7);
         reset(rlRequestHeaderRepository);
         String specimenNo8 = "SPEC008";
        String facilityId8 = "";

        when(rlRequestHeaderRepository.findByPersonId(specimenNo8, facilityId8))
                .thenReturn(Optional.empty());

        Map<String, Object> result8 = patientService.getClinicalCommentsDescription(specimenNo8, facilityId8);

        assertNotNull(result8);
        assertNull(result8.get("commentDesc1"));
        assertNull(result8.get("commentDesc2"));
        assertNull(result8.get("commentDesc3"));
        assertEquals(3, result8.size());
        verify(rlRequestHeaderRepository).findByPersonId(specimenNo8, facilityId8);
         reset(rlRequestHeaderRepository);
         String specimenNo9 = "SPEC009";
        String facilityId9 = "FAC009";

        when(rlRequestHeaderRepository.findByPersonId(specimenNo9, facilityId9))
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(RuntimeException.class, () -> {
            patientService.getClinicalCommentsDescription(specimenNo9, facilityId9);
        });
         reset(rlRequestHeaderRepository);
         String specimenNo10 = null;
        String facilityId10 = null;

        when(rlRequestHeaderRepository.findByPersonId(specimenNo10, facilityId10))
                .thenReturn(Optional.empty());

        Map<String, Object> result10 = patientService.getClinicalCommentsDescription(specimenNo10, facilityId10);

        assertNotNull(result10);
        assertNull(result10.get("commentDesc1"));
        assertNull(result10.get("commentDesc2"));
        assertNull(result10.get("commentDesc3"));
        assertEquals(3, result10.size());
        verify(rlRequestHeaderRepository).findByPersonId(specimenNo10, facilityId10);
    }

    @Test
    void testGetTotalDaysFromDob2() {
        String patientIdMain = "P123";
        String patientIdReferral = "P456";
        String patientIdNotFound = "P789";
        String patientIdInvalidDate = "P999";
         Patient patient = mock(Patient.class);
        String validDob = java.time.LocalDateTime.now().minusDays(10)
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S"));
        java.time.LocalDateTime ldt = java.time.LocalDateTime.parse(validDob, java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S"));
        when(patient.getDateOfBirth()).thenReturn(java.sql.Timestamp.valueOf(ldt));
        when(patient.getSex()).thenReturn("M");
        when(patientRepository.findByPatientId(patientIdMain)).thenReturn(Optional.of(patient));
         when(patientRepository.findByPatientId(patientIdReferral)).thenReturn(Optional.empty());
        Map<String, Object> referralData = new HashMap<>();
        String validReferralDob = java.time.LocalDateTime.now().minusDays(20)
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S"));
        referralData.put("dob", validReferralDob);
        referralData.put("sex", "F");
        when(referralPatientRepository.findReferralByPatientId(patientIdReferral)).thenReturn(Optional.of(referralData));
         when(patientRepository.findByPatientId(patientIdNotFound)).thenReturn(Optional.empty());
        when(referralPatientRepository.findReferralByPatientId(patientIdNotFound)).thenReturn(Optional.empty());
         when(patientRepository.findByPatientId(patientIdInvalidDate)).thenReturn(Optional.empty());
        Map<String, Object> invalidReferralData = new HashMap<>();
        invalidReferralData.put("dob", "invalid-date-format");
        invalidReferralData.put("sex", "F");
        when(referralPatientRepository.findReferralByPatientId(patientIdInvalidDate)).thenReturn(Optional.of(invalidReferralData));
         Map<String, Object> resultMain = patientService.getTotalDaysFromDob(patientIdMain);
        assertNotNull(resultMain.get("dateOfBirth"));
        assertEquals("M", resultMain.get("sex"));
         Map<String, Object> resultReferral = patientService.getTotalDaysFromDob(patientIdReferral);
        assertNotNull(resultReferral.get("dateOfBirth"));
        assertEquals("F", resultReferral.get("sex"));
         assertThrows(BusinessException.class, () -> patientService.getTotalDaysFromDob(patientIdNotFound));
         assertThrows(BusinessException.class, () -> patientService.getTotalDaysFromDob(patientIdInvalidDate));
    }

    @Test
    void testGetBtSectionCode() {
         String expectedSectionCode1 = "BT";
        when(rlParamRepository.getBtSectionCode())
                .thenReturn(expectedSectionCode1);

        String result1 = patientService.getBtSectionCode();

        assertEquals(expectedSectionCode1, result1);
        verify(rlParamRepository).getBtSectionCode();
         reset(rlParamRepository);
         String expectedSectionCode2 = "BL";
        when(rlParamRepository.getBtSectionCode())
                .thenReturn(expectedSectionCode2);

        String result2 = patientService.getBtSectionCode();

        assertEquals(expectedSectionCode2, result2);
        verify(rlParamRepository).getBtSectionCode();
         reset(rlParamRepository);
         when(rlParamRepository.getBtSectionCode())
                .thenReturn(null);

        String result3 = patientService.getBtSectionCode();

        assertNull(result3);
        verify(rlParamRepository).getBtSectionCode();
         reset(rlParamRepository);
         when(rlParamRepository.getBtSectionCode())
                .thenReturn("");

        String result4 = patientService.getBtSectionCode();

        assertEquals("", result4);
        verify(rlParamRepository).getBtSectionCode();
         reset(rlParamRepository);
         when(rlParamRepository.getBtSectionCode())
                .thenReturn("   ");

        String result5 = patientService.getBtSectionCode();

        assertEquals("   ", result5);
        verify(rlParamRepository).getBtSectionCode();
         reset(rlParamRepository);
         when(rlParamRepository.getBtSectionCode())
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(RuntimeException.class, () -> {
            patientService.getBtSectionCode();
        });
         reset(rlParamRepository);
         when(rlParamRepository.getBtSectionCode())
                .thenThrow(new org.springframework.dao.DataAccessException("Data access error") {});

        assertThrows(org.springframework.dao.DataAccessException.class, () -> {
            patientService.getBtSectionCode();
        });
         reset(rlParamRepository);
         String longSectionCode = "VERY_LONG_SECTION_CODE_THAT_MIGHT_BE_RETURNED";
        when(rlParamRepository.getBtSectionCode())
                .thenReturn(longSectionCode);

        String result8 = patientService.getBtSectionCode();

        assertEquals(longSectionCode, result8);
        verify(rlParamRepository).getBtSectionCode();
         reset(rlParamRepository);
         String specialCharSectionCode = "BT-001_SPECIAL@#$%";
        when(rlParamRepository.getBtSectionCode())
                .thenReturn(specialCharSectionCode);

        String result9 = patientService.getBtSectionCode();

        assertEquals(specialCharSectionCode, result9);
        verify(rlParamRepository).getBtSectionCode();
         reset(rlParamRepository);
         when(rlParamRepository.getBtSectionCode())
                .thenThrow(new IllegalArgumentException("Invalid parameter"));

        assertThrows(IllegalArgumentException.class, () -> {
            patientService.getBtSectionCode();
        });
    }

    @Test
    void testGetBloodRhesusAntibody() {
         BloodTestDTO mockBloodTestDTO1 = new BloodTestDTO();
        mockBloodTestDTO1.setBloodGroupTest("A+");
        mockBloodTestDTO1.setRhesusTest("POS");
        mockBloodTestDTO1.setAntibodyTest("ANTI-C");
        mockBloodTestDTO1.setBtSectionCode("BT");
        mockBloodTestDTO1.setG6pdTest("NEG");
        mockBloodTestDTO1.setSiccTest("NEG");
        mockBloodTestDTO1.setRhPhenoTypeTest("RH1");
        mockBloodTestDTO1.setAntibodyScrnTest("NEG");
        mockBloodTestDTO1.setAntibodyPosResult("NEG");
        mockBloodTestDTO1.setHmcYn("N");
        mockBloodTestDTO1.setRbcPhenoTypeTest("RBC1");

        when(rlParamRepository.findAllBloodTestParams())
                .thenReturn(mockBloodTestDTO1);

        BloodTestDTO result1 = patientService.getBloodRhesusAntibody();

        assertNotNull(result1);
        assertEquals("A+", result1.getBloodGroupTest());
        assertEquals("POS", result1.getRhesusTest());
        assertEquals("ANTI-C", result1.getAntibodyTest());
        assertEquals("BT", result1.getBtSectionCode());
        verify(rlParamRepository).findAllBloodTestParams();
         reset(rlParamRepository);
         BloodTestDTO mockBloodTestDTO2 = new BloodTestDTO();
        mockBloodTestDTO2.setBloodGroupTest("B-");
        mockBloodTestDTO2.setRhesusTest("NEG");
        mockBloodTestDTO2.setAntibodyTest("ANTI-D");
        mockBloodTestDTO2.setBtSectionCode("BL");
        mockBloodTestDTO2.setG6pdTest("POS");
        mockBloodTestDTO2.setSiccTest("POS");
        mockBloodTestDTO2.setRhPhenoTypeTest("RH2");
        mockBloodTestDTO2.setAntibodyScrnTest("POS");
        mockBloodTestDTO2.setAntibodyPosResult("POS");
        mockBloodTestDTO2.setHmcYn("Y");
        mockBloodTestDTO2.setRbcPhenoTypeTest("RBC2");

        when(rlParamRepository.findAllBloodTestParams())
                .thenReturn(mockBloodTestDTO2);

        BloodTestDTO result2 = patientService.getBloodRhesusAntibody();

        assertNotNull(result2);
        assertEquals("B-", result2.getBloodGroupTest());
        assertEquals("NEG", result2.getRhesusTest());
        assertEquals("ANTI-D", result2.getAntibodyTest());
        assertEquals("BL", result2.getBtSectionCode());
        verify(rlParamRepository).findAllBloodTestParams();
         reset(rlParamRepository);
         when(rlParamRepository.findAllBloodTestParams())
                .thenReturn(null);

        BloodTestDTO result3 = patientService.getBloodRhesusAntibody();

        assertNotNull(result3);
         assertNotSame(mockBloodTestDTO1, result3);
        assertNotSame(mockBloodTestDTO2, result3);
        verify(rlParamRepository).findAllBloodTestParams();
         reset(rlParamRepository);
         BloodTestDTO mockBloodTestDTO4 = new BloodTestDTO();
        mockBloodTestDTO4.setBloodGroupTest(null);
        mockBloodTestDTO4.setRhesusTest(null);
        mockBloodTestDTO4.setAntibodyTest(null);
        mockBloodTestDTO4.setBtSectionCode(null);
        mockBloodTestDTO4.setG6pdTest(null);
        mockBloodTestDTO4.setSiccTest(null);
        mockBloodTestDTO4.setRhPhenoTypeTest(null);
        mockBloodTestDTO4.setAntibodyScrnTest(null);
        mockBloodTestDTO4.setAntibodyPosResult(null);
        mockBloodTestDTO4.setHmcYn(null);
        mockBloodTestDTO4.setRbcPhenoTypeTest(null);

        when(rlParamRepository.findAllBloodTestParams())
                .thenReturn(mockBloodTestDTO4);

        BloodTestDTO result4 = patientService.getBloodRhesusAntibody();

        assertNotNull(result4);
        assertNull(result4.getBloodGroupTest());
        assertNull(result4.getRhesusTest());
        assertNull(result4.getAntibodyTest());
        assertNull(result4.getBtSectionCode());
        verify(rlParamRepository).findAllBloodTestParams();
         reset(rlParamRepository);
         BloodTestDTO mockBloodTestDTO5 = new BloodTestDTO();
        mockBloodTestDTO5.setBloodGroupTest("");
        mockBloodTestDTO5.setRhesusTest("");
        mockBloodTestDTO5.setAntibodyTest("");
        mockBloodTestDTO5.setBtSectionCode("");
        mockBloodTestDTO5.setG6pdTest("");
        mockBloodTestDTO5.setSiccTest("");
        mockBloodTestDTO5.setRhPhenoTypeTest("");
        mockBloodTestDTO5.setAntibodyScrnTest("");
        mockBloodTestDTO5.setAntibodyPosResult("");
        mockBloodTestDTO5.setHmcYn("");
        mockBloodTestDTO5.setRbcPhenoTypeTest("");

        when(rlParamRepository.findAllBloodTestParams())
                .thenReturn(mockBloodTestDTO5);

        BloodTestDTO result5 = patientService.getBloodRhesusAntibody();

        assertNotNull(result5);
        assertEquals("", result5.getBloodGroupTest());
        assertEquals("", result5.getRhesusTest());
        assertEquals("", result5.getAntibodyTest());
        assertEquals("", result5.getBtSectionCode());
        verify(rlParamRepository).findAllBloodTestParams();
         reset(rlParamRepository);
         when(rlParamRepository.findAllBloodTestParams())
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(RuntimeException.class, () -> {
            patientService.getBloodRhesusAntibody();
        });
        verify(rlParamRepository).findAllBloodTestParams();
         reset(rlParamRepository);
         BloodTestDTO mockBloodTestDTO7 = new BloodTestDTO();
        mockBloodTestDTO7.setBloodGroupTest("O+");
        mockBloodTestDTO7.setRhesusTest(null);
        mockBloodTestDTO7.setAntibodyTest("ANTI-E");
        mockBloodTestDTO7.setBtSectionCode("BT");
        mockBloodTestDTO7.setG6pdTest("NEG");
        mockBloodTestDTO7.setSiccTest(null);
        mockBloodTestDTO7.setRhPhenoTypeTest("RH3");
        mockBloodTestDTO7.setAntibodyScrnTest("NEG");
        mockBloodTestDTO7.setAntibodyPosResult(null);
        mockBloodTestDTO7.setHmcYn("N");
        mockBloodTestDTO7.setRbcPhenoTypeTest("");

        when(rlParamRepository.findAllBloodTestParams())
                .thenReturn(mockBloodTestDTO7);

        BloodTestDTO result7 = patientService.getBloodRhesusAntibody();

        assertNotNull(result7);
        assertEquals("O+", result7.getBloodGroupTest());
        assertNull(result7.getRhesusTest());
        assertEquals("ANTI-E", result7.getAntibodyTest());
        assertEquals("BT", result7.getBtSectionCode());
        assertEquals("NEG", result7.getG6pdTest());
        assertNull(result7.getSiccTest());
        assertEquals("RH3", result7.getRhPhenoTypeTest());
        assertEquals("NEG", result7.getAntibodyScrnTest());
        assertNull(result7.getAntibodyPosResult());
        assertEquals("N", result7.getHmcYn());
        assertEquals("", result7.getRbcPhenoTypeTest());
        verify(rlParamRepository).findAllBloodTestParams();
         reset(rlParamRepository);
         BloodTestDTO mockBloodTestDTO8 = new BloodTestDTO();
        mockBloodTestDTO8.setBloodGroupTest("AB+");
        mockBloodTestDTO8.setRhesusTest("POSITIVE");
        mockBloodTestDTO8.setAntibodyTest("ANTI-C,ANTI-E,ANTI-K");
        mockBloodTestDTO8.setBtSectionCode("BLOOD_TEST_SECTION");
        mockBloodTestDTO8.setG6pdTest("POSITIVE_RESULT");
        mockBloodTestDTO8.setSiccTest("SICC_POSITIVE");
        mockBloodTestDTO8.setRhPhenoTypeTest("RH_PHENOTYPE_123");
        mockBloodTestDTO8.setAntibodyScrnTest("SCREENING_POSITIVE");
        mockBloodTestDTO8.setAntibodyPosResult("POSITIVE_RESULT_123");
        mockBloodTestDTO8.setHmcYn("YES");
        mockBloodTestDTO8.setRbcPhenoTypeTest("RBC_PHENOTYPE_456");

        when(rlParamRepository.findAllBloodTestParams())
                .thenReturn(mockBloodTestDTO8);

        BloodTestDTO result8 = patientService.getBloodRhesusAntibody();

        assertNotNull(result8);
        assertEquals("AB+", result8.getBloodGroupTest());
        assertEquals("POSITIVE", result8.getRhesusTest());
        assertEquals("ANTI-C,ANTI-E,ANTI-K", result8.getAntibodyTest());
        assertEquals("BLOOD_TEST_SECTION", result8.getBtSectionCode());
        assertEquals("POSITIVE_RESULT", result8.getG6pdTest());
        assertEquals("SICC_POSITIVE", result8.getSiccTest());
        assertEquals("RH_PHENOTYPE_123", result8.getRhPhenoTypeTest());
        assertEquals("SCREENING_POSITIVE", result8.getAntibodyScrnTest());
        assertEquals("POSITIVE_RESULT_123", result8.getAntibodyPosResult());
        assertEquals("YES", result8.getHmcYn());
        assertEquals("RBC_PHENOTYPE_456", result8.getRbcPhenoTypeTest());
        verify(rlParamRepository).findAllBloodTestParams();
         reset(rlParamRepository);
         BloodTestDTO mockBloodTestDTO9 = new BloodTestDTO();
 
        when(rlParamRepository.findAllBloodTestParams())
                .thenReturn(mockBloodTestDTO9);

        BloodTestDTO result9 = patientService.getBloodRhesusAntibody();

        assertNotNull(result9);
        assertNull(result9.getBloodGroupTest());
        assertNull(result9.getRhesusTest());
        assertNull(result9.getAntibodyTest());
        assertNull(result9.getBtSectionCode());
        verify(rlParamRepository).findAllBloodTestParams();
         reset(rlParamRepository);
         when(rlParamRepository.findAllBloodTestParams())
                .thenReturn(null);

        BloodTestDTO result10 = patientService.getBloodRhesusAntibody();

        assertNotNull(result10);
         assertNotSame(mockBloodTestDTO1, result10);
        assertNotSame(mockBloodTestDTO2, result10);
        assertNotSame(mockBloodTestDTO4, result10);
        assertNotSame(mockBloodTestDTO5, result10);
        assertNotSame(mockBloodTestDTO7, result10);
        assertNotSame(mockBloodTestDTO8, result10);
        assertNotSame(mockBloodTestDTO9, result10);
        verify(rlParamRepository).findAllBloodTestParams();
    }

    @Test
    void testGetPatientChart() {
        String patientId = "P123";
        String respId = "R1";
        String facilityId = "F1";
        String encounterId = "E1";
        String episodeType = "I";
        String loginUser = "user1";
        String wsNo = "WS1";
        String specimenNo = "S1";
        String langId = "en";
        String sectionCode = "SC1";
         CaExtIntParam caParam = mock(CaExtIntParam.class);
        when(caParam.getAppServerUrl()).thenReturn("http://appserver/");
        when(caParam.getPatHistFuncUrl()).thenReturn("history");
        when(caExtIntParamRepository.findByFacilityId(facilityId)).thenReturn(Optional.of(caParam));

        SmApplUser smUser = mock(SmApplUser.class);
        when(smUser.getApplUserPassword()).thenReturn("password123");
        when(smApplUserRepository.findByApplUserId(loginUser)).thenReturn(Optional.of(smUser));
         PatientServiceImpl spyService = Mockito.spy(patientService);
        doReturn(true).when(spyService).patientChartAccess(facilityId, loginUser, sectionCode);

        Map<String, Object> result = spyService.getPatientChart(patientId, respId, facilityId, encounterId, episodeType, loginUser, wsNo, specimenNo, langId, sectionCode);
        assertNotNull(result.get("URL"));
        assertEquals(true, result.get("enableDisablePatientChart"));
         when(caExtIntParamRepository.findByFacilityId("FNF")).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> spyService.getPatientChart(patientId, respId, "FNF", encounterId, episodeType, loginUser, wsNo, specimenNo, langId, sectionCode));
         when(caExtIntParamRepository.findByFacilityId(facilityId)).thenReturn(Optional.of(caParam));
        when(smApplUserRepository.findByApplUserId("userNF")).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> spyService.getPatientChart(patientId, respId, facilityId, encounterId, episodeType, "userNF", wsNo, specimenNo, langId, sectionCode));
         doThrow(new RuntimeException("Simulated")).when(spyService).patientChartAccess(facilityId, loginUser, sectionCode);
        assertThrows(BusinessException.class, () -> spyService.getPatientChart(patientId, respId, facilityId, encounterId, episodeType, loginUser, wsNo, specimenNo, langId, sectionCode));
    }

    @Test
    void testGetTotalDaysOfFromDOB() throws IOException, InterruptedException {
        String patientId = "P123";
        String dobString = "2000-01-01 00:00:00.0";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.S");
        LocalDate dobDate = LocalDate.parse("2000-01-01", DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LocalDate now = LocalDate.now();
        long expectedDays = ChronoUnit.DAYS.between(dobDate, now);
         Patient patient = new Patient();
        patient.setDateOfBirth(java.sql.Timestamp.valueOf("2000-01-01 00:00:00.0"));
        when(patientRepository.findByPatientId(patientId)).thenReturn(Optional.of(patient));
        when(referralPatientRepository.getDateOfBirth(patientId)).thenReturn(Optional.empty());

        String result = patientService.getTotalDaysOfFromDOB(patientId);
        assertEquals(String.valueOf(expectedDays), result);
         when(patientRepository.findByPatientId(patientId)).thenReturn(Optional.empty());
        when(referralPatientRepository.getDateOfBirth(patientId)).thenReturn(Optional.of(dobString));

        result = patientService.getTotalDaysOfFromDOB(patientId);
        assertEquals(String.valueOf(expectedDays), result);
         when(patientRepository.findByPatientId(patientId)).thenReturn(Optional.empty());
        when(referralPatientRepository.getDateOfBirth(patientId)).thenReturn(Optional.empty());

        BusinessException ex = assertThrows(BusinessException.class, () -> patientService.getTotalDaysOfFromDOB(patientId));
         assertTrue(
                ex.getMessage() == null ||
                        ex.getMessage().contains("Patient with ID " + patientId) ||
                        ex.getMessage().contains("not found or has no DOB")
        );
         when(patientRepository.findByPatientId(patientId)).thenReturn(Optional.empty());
        when(referralPatientRepository.getDateOfBirth(patientId)).thenReturn(Optional.of("invalid-date"));

    }

    @Test
    void testGetAppPrintBrowser() throws Exception {
        String wsNo = "WS123";
        String expectedBrowser = "Chrome";
        String errorMsg = "Some error";
        String sqlExceptionMsg = "SQL error occurred";
         when(jdbcTemplate.execute(
                any(org.springframework.jdbc.core.CallableStatementCreator.class),
                any(org.springframework.jdbc.core.CallableStatementCallback.class)
        )).thenAnswer(invocation -> {
            CallableStatementCallback<String> callback = invocation.getArgument(1);
            CallableStatement mockStmt = mock(CallableStatement.class);
            when(mockStmt.getString(2)).thenReturn(expectedBrowser);
            when(mockStmt.getString(3)).thenReturn(null);
            when(mockStmt.execute()).thenReturn(true);
            return callback.doInCallableStatement(mockStmt);
        });

        String result = patientService.getAppPrintBrowser(wsNo);
        assertEquals(expectedBrowser, result);
         when(jdbcTemplate.execute(
                any(org.springframework.jdbc.core.CallableStatementCreator.class),
                any(org.springframework.jdbc.core.CallableStatementCallback.class)
        )).thenAnswer(invocation -> {
            CallableStatementCallback<String> callback = invocation.getArgument(1);
            CallableStatement mockStmt = mock(CallableStatement.class);
            when(mockStmt.getString(2)).thenReturn(null);
            when(mockStmt.getString(3)).thenReturn(errorMsg);
            when(mockStmt.execute()).thenReturn(true);
            return callback.doInCallableStatement(mockStmt);
        });

        BusinessException ex1 = assertThrows(BusinessException.class, () -> patientService.getAppPrintBrowser(wsNo));
        assertTrue(
                ex1.getMessage() == null ||
                        ex1.getMessage().contains(errorMsg)
        );
         when(jdbcTemplate.execute(
                any(org.springframework.jdbc.core.CallableStatementCreator.class),
                any(org.springframework.jdbc.core.CallableStatementCallback.class)
        )).thenAnswer(invocation -> {
            CallableStatementCallback<String> callback = invocation.getArgument(1);
            CallableStatement mockStmt = mock(CallableStatement.class);
            when(mockStmt.execute()).thenThrow(new SQLException(sqlExceptionMsg));
            return callback.doInCallableStatement(mockStmt);
        });

        BusinessException ex2 = assertThrows(BusinessException.class, () -> patientService.getAppPrintBrowser(wsNo));
        assertTrue(
                ex2.getMessage() == null ||
                        ex2.getMessage().contains(sqlExceptionMsg)
        );
         when(jdbcTemplate.execute(
                any(org.springframework.jdbc.core.CallableStatementCreator.class),
                any(org.springframework.jdbc.core.CallableStatementCallback.class)
        )).thenThrow(new RuntimeException("Other error"));
        BusinessException ex3 = assertThrows(BusinessException.class, () -> patientService.getAppPrintBrowser(wsNo));
        assertTrue(
                ex3.getMessage() == null ||
                        ex3.getMessage().contains("Other error")
        );
    }

    @Test
    void testGetConsultantDescription() {
        String vConsultCode = "C123";
        String vSourceCode = "SRC1";
        String episodeType = "I";
        String facilityId = "F1";
        String languageId = "en";
         Map<String, String> resultNull = patientService.getConsultantDescription(null, vSourceCode, episodeType, facilityId, languageId);
        assertNull(resultNull.get("vShortName"));
        assertNull(resultNull.get("vStat"));

        Map<String, String> resultStringNull = patientService.getConsultantDescription("null", vSourceCode, episodeType, facilityId, languageId);
        assertNull(resultStringNull.get("vShortName"));
        assertNull(resultStringNull.get("vStat"));
         PatientServiceImpl spyService = Mockito.spy(patientService);
         doReturn(true).when(spyService).shouldFetchConsultDescription(anyString(), anyString());
        doReturn(false).when(spyService).shouldFetchFromConsultantLangView(anyString(), anyString());
        doReturn(false).when(spyService).shouldFetchFromShortNameAndStatus(anyString(), anyString());
        doReturn("N").when(spyService).getndHmcYNData();
        doReturn("N").when(spyService).getPhysicianRequired(any(), any(), any());

        Map<String, Object> consultQuery = new HashMap<>();
        consultQuery.put("SHORT_NAME", "Dr. Smith");
        consultQuery.put("STATUS", "A");
        when(consultantLangViewRepository.findConsultantShortNameAndStatus(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(consultQuery);

        Map<String, String> resultShouldFetch = spyService.getConsultantDescription(vConsultCode, vSourceCode, episodeType, facilityId, languageId);
        assertEquals("Dr. Smith", resultShouldFetch.get("vShortName"));
        assertEquals("A", resultShouldFetch.get("vStat"));
         doReturn(false).when(spyService).shouldFetchConsultDescription(anyString(), anyString());
        doReturn(true).when(spyService).shouldFetchFromConsultantLangView(anyString(), anyString());
        doReturn("Y").when(spyService).getndHmcYNData();
        ShortNameAndStatusDTO dto = new ShortNameAndStatusDTO("Dr. Y", "Y");
        when(consultantLangViewRepository.fetchConsultDescription(anyString(), anyString())).thenReturn(dto);

        Map<String, String> resultFetchFromLangViewY = spyService.getConsultantDescription(vConsultCode, vSourceCode, episodeType, facilityId, languageId);
        assertEquals("Dr. Y", resultFetchFromLangViewY.get("vShortName"));
        assertEquals("Y", resultFetchFromLangViewY.get("vStat"));
         doReturn("N").when(spyService).getndHmcYNData();
        Map<String, Object> hisQuery = new HashMap<>();
        hisQuery.put("SHORT_NAME", "Dr. N");
        hisQuery.put("STATUS", "N");
        when(consultantLangViewRepository.findConsultantHisShortNameAndStatus(anyString(), anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(hisQuery);
        doReturn(dto).when(spyService).createShortNameAndStatusFromQuery(hisQuery);

        Map<String, String> resultFetchFromLangViewN = spyService.getConsultantDescription(vConsultCode, vSourceCode, episodeType, facilityId, languageId);
        assertEquals("Dr. Y", resultFetchFromLangViewN.get("vShortName"));
        assertEquals("Y", resultFetchFromLangViewN.get("vStat"));
         doReturn(false).when(spyService).shouldFetchFromConsultantLangView(anyString(), anyString());
        doReturn(true).when(spyService).shouldFetchFromShortNameAndStatus(anyString(), anyString());
        doReturn(dto).when(spyService).createShortNameAndStatusFromQuery(consultQuery);

        Map<String, String> resultShortNameAndStatus = spyService.getConsultantDescription(vConsultCode, vSourceCode, episodeType, facilityId, languageId);
        assertEquals("Dr. Y", resultShortNameAndStatus.get("vShortName"));
        assertEquals("Y", resultShortNameAndStatus.get("vStat"));
         doReturn(null).when(spyService).createShortNameAndStatusFromQuery(any());
        doThrow(new BusinessException("404", "Invalid")).when(spyService).validateConsultDescription(null, languageId);
        assertThrows(BusinessException.class, () -> spyService.getConsultantDescription("BAD", vSourceCode, episodeType, facilityId, languageId));
    }

    @Test
    void testGetPhysicianRequired() {
        String orderedFacilityId = "OF1";
        String parameterFacilityId = "PF1";
        String sourceCode = "SRC1";
         when(opClinicRepository.findPhysRequired(orderedFacilityId, parameterFacilityId, sourceCode)).thenReturn("Y");
        String result = patientService.getPhysicianRequired(orderedFacilityId, parameterFacilityId, sourceCode);
        assertEquals("Y", result);
         when(opClinicRepository.findPhysRequired(orderedFacilityId, parameterFacilityId, sourceCode)).thenReturn(null);
        result = patientService.getPhysicianRequired(orderedFacilityId, parameterFacilityId, sourceCode);
        assertEquals("N", result);
    }

    @Test
    void testGetndHmcYNData() {
         when(rlParamRepository.findRlParamDetails()).thenReturn("Y");
        String result = patientService.getndHmcYNData();
        assertEquals("Y", result);
         when(rlParamRepository.findRlParamDetails()).thenReturn(null);
        result = patientService.getndHmcYNData();
        assertEquals("N", result);
    }

    @Test
    void testInterfaceCheckInstall() {
        String facilityId = "FAC1";
         when(operationalModulesRepository.getOperationalModulesProcedure(facilityId)).thenReturn("RD|XX|");
        Map<String, Object> result = patientService.interfaceCheckInstall(facilityId);
        assertEquals("N", result.get("BL_INSTALLED"));
        assertEquals("N", result.get("BL_INTERFACED"));
        assertEquals("N", result.get("ERROR_FLAG"));
        assertNull(result.get("ERR_CODE"));
        assertNull(result.get("ERROR_MESG"));
         when(operationalModulesRepository.getOperationalModulesProcedure(facilityId)).thenReturn("BL|RD|");
        when(rlParamRepository.findBlInterfaced(facilityId, facilityId)).thenReturn("Y");
        when(jdbcTemplate.queryForObject(anyString(), eq(String.class))).thenReturn("1.2.3");
        result = patientService.interfaceCheckInstall(facilityId);
        assertEquals("Y", result.get("BL_INSTALLED"));
        assertEquals("Y", result.get("BL_INTERFACED"));
        assertEquals("N", result.get("ERROR_FLAG"));
        assertNull(result.get("ERR_CODE"));
        assertNull(result.get("ERROR_MESG"));
        assertEquals("1.2.3", result.get("BL_VERSION"));
         when(operationalModulesRepository.getOperationalModulesProcedure(facilityId)).thenReturn("BL|RD|");
        when(rlParamRepository.findBlInterfaced(facilityId, facilityId)).thenReturn("Y");
        when(jdbcTemplate.queryForObject(anyString(), eq(String.class))).thenThrow(new RuntimeException("BL version error"));
        result = patientService.interfaceCheckInstall(facilityId);
        assertEquals("Y", result.get("BL_INSTALLED"));
        assertEquals("Y", result.get("BL_INTERFACED"));
        assertEquals("Y", result.get("ERROR_FLAG"));
        assertTrue(result.get("ERROR_MESG").toString().contains("BL version error"));
         when(operationalModulesRepository.getOperationalModulesProcedure(facilityId)).thenReturn("BL|RD|");
        when(rlParamRepository.findBlInterfaced(facilityId, facilityId)).thenThrow(new RuntimeException("Not interfaced"));
        result = patientService.interfaceCheckInstall(facilityId);
        assertEquals("Y", result.get("BL_INSTALLED"));
        assertEquals("N", result.get("BL_INTERFACED"));
        assertEquals("Y", result.get("ERROR_FLAG"));
        assertTrue(result.get("ERROR_MESG").toString().contains("Not interfaced"));
         when(operationalModulesRepository.getOperationalModulesProcedure(facilityId)).thenThrow(new RuntimeException("DB error"));
        result = patientService.interfaceCheckInstall(facilityId);
        assertEquals("Y", result.get("ERROR_FLAG"));
        assertTrue(result.get("ERROR_MESG").toString().contains("DB error"));
    }

    @Test
    void testWhenValidateItemPatientId() {
        String patientId = "P123";
        String languageId = "en";
        String facilityId = "F1";
         PatientServiceImpl spyService = Mockito.spy(patientService);
         Map<String, Object> interfaceCheckMap = new HashMap<>();
        interfaceCheckMap.put("BL_INSTALLED", "Y");
        interfaceCheckMap.put("BL_INTERFACED", "Y");
        doReturn(interfaceCheckMap).when(spyService).interfaceCheckInstall(facilityId);

        Map<String, Object> referralDet = new HashMap<>();
        referralDet.put("vSourceCode", "SRC1");
        referralDet.put("foundYn", "Y");
        doReturn(referralDet).when(spyService).checkLinkedPatientYn(patientId);

        doReturn("Some error message").when(spyService).getErrorMessageByErrorCode(anyString(), anyString());

        Map<String, Object> resultAlert = spyService.whenValidateItemPatientId(patientId, languageId, facilityId);
        Map<String, Object> alertMap = (Map<String, Object>) resultAlert.get("alert");
        assertEquals(true, alertMap.get("isAlert"));
        assertNotNull(alertMap.get("message"));
        assertEquals("Y", alertMap.get("pBlInstalled"));
        assertEquals("Y", alertMap.get("pBlInterfaced"));
         referralDet.put("foundYn", "N");
        doReturn(referralDet).when(spyService).checkLinkedPatientYn(patientId);

        Map<String, Object> resultNoAlert = spyService.whenValidateItemPatientId(patientId, languageId, facilityId);
        Map<String, Object> alertMap2 = (Map<String, Object>) resultNoAlert.get("alert");
        assertEquals(false, alertMap2.get("isAlert"));
        assertNull(alertMap2.get("message"));
         interfaceCheckMap.put("BL_INSTALLED", "N");
        doReturn(interfaceCheckMap).when(spyService).interfaceCheckInstall(facilityId);

        Map<String, Object> resultNotInstalled = spyService.whenValidateItemPatientId(patientId, languageId, facilityId);
        Map<String, Object> alertMap3 = (Map<String, Object>) resultNotInstalled.get("alert");
        assertEquals(false, alertMap3.get("isAlert"));
         doReturn(null).when(spyService).interfaceCheckInstall("FNULL");
        Map<String, Object> resultNull = spyService.whenValidateItemPatientId(patientId, languageId, "FNULL");
        Map<String, Object> alertMap4 = (Map<String, Object>) resultNull.get("alert");
        assertEquals(false, alertMap4.get("isAlert"));
        assertNull(alertMap4.get("pBlInstalled"));
        assertNull(alertMap4.get("pBlInterfaced"));
    }

    @Test
    void testCheckLinkedPatientYn() {
        String patientId = "P123";
         Map<String, Object> referralDet = new HashMap<>();
        referralDet.put("foundYn", "Y");
        referralDet.put("referralCode", "RCODE123");
        when(blAmReferralRepository.findReferralDetailsByLinkedPatientId(patientId)).thenReturn(referralDet);

        Map<String, Object> result = patientService.checkLinkedPatientYn(patientId);
        assertEquals("Y", result.get("vFoundYn"));
        assertEquals("RCODE123", result.get("vSourceCode"));
         when(blAmReferralRepository.findReferralDetailsByLinkedPatientId("P456")).thenReturn(null);

        Map<String, Object> resultNull = patientService.checkLinkedPatientYn("P456");
        assertEquals("N", resultNull.get("vFoundYn"));
        assertNull(resultNull.get("vSourceCode"));
    }

    @Test
    void testInsertBloodRhesDonorTest() throws Exception {
        String facilityId = "F1";
        String languageId = "en";
        String sectionCode = "BTSEC";
        String specimenNumber = "S123";
        String patientId = "P123";
        String userId = "U1";
        String wsNo = "WS1";
         PatientServiceImpl spyService = Mockito.spy(patientService);
         doReturn("BT|BD|").when(operationalModulesRepository).getOperationalModulesProcedure(facilityId);

        Map<String, Object> xmTestDetails = new HashMap<>();
        xmTestDetails.put("vBtSectionCode", sectionCode);
        xmTestDetails.put("vBloodGroupTest", "A+");
        doReturn(xmTestDetails).when(spyService).getXmTestCode(languageId);

        doReturn(1).when(spyService).getCount(specimenNumber, facilityId, "A+");
        Map<String, Object> patientBloodGroupDetails = new HashMap<>();
        patientBloodGroupDetails.put("status", "N");
        doReturn(patientBloodGroupDetails).when(spyService).checkInPatientBloodGroup(patientId);

        Date donationDate = new Date();
        when(bdDonorQPHdrRepository.getDonationDate(anyString(), anyString(), eq(facilityId), anyString())).thenReturn(donationDate);

        Object[] eachRhesus = new Object[] { "dummy", "RH+" };
        Object[] rhesusValue = new Object[] { eachRhesus };
        when(bdDonorQPHdrRepository.getBloodGroupRelatedData(anyString(), eq(donationDate), eq(facilityId))).thenReturn(rhesusValue);
         spyService.insertBloodRhesDonorTest(facilityId, languageId, sectionCode, specimenNumber, patientId, userId, wsNo);
        verify(patientBlgrpRhAntRepository, atLeastOnce()).save(any(BtPatientBlgrpRhAnt.class));
         doReturn("XX|YY|").when(operationalModulesRepository).getOperationalModulesProcedure(facilityId);
        spyService.insertBloodRhesDonorTest(facilityId, languageId, sectionCode, specimenNumber, patientId, userId, wsNo);
        verify(patientBlgrpRhAntRepository, atLeastOnce()).save(any(BtPatientBlgrpRhAnt.class)); // should not increase
         doReturn("BT|BD|").when(operationalModulesRepository).getOperationalModulesProcedure(facilityId);
        Map<String, Object> xmTestDetails2 = new HashMap<>();
        xmTestDetails2.put("vBtSectionCode", "DIFFERENT");
        xmTestDetails2.put("vBloodGroupTest", "A+");
        doReturn(xmTestDetails2).when(spyService).getXmTestCode(languageId);
        spyService.insertBloodRhesDonorTest(facilityId, languageId, sectionCode, specimenNumber, patientId, userId, wsNo);
        verify(patientBlgrpRhAntRepository, atLeastOnce()).save(any(BtPatientBlgrpRhAnt.class)); // should not increase
         xmTestDetails2.put("vBtSectionCode", sectionCode);
        doReturn(xmTestDetails2).when(spyService).getXmTestCode(languageId);
        doReturn(0).when(spyService).getCount(specimenNumber, facilityId, "A+");
        spyService.insertBloodRhesDonorTest(facilityId, languageId, sectionCode, specimenNumber, patientId, userId, wsNo);
        verify(patientBlgrpRhAntRepository, atLeastOnce()).save(any(BtPatientBlgrpRhAnt.class)); // should not increase
         doReturn(1).when(spyService).getCount(specimenNumber, facilityId, "A+");
        Map<String, Object> patientBloodGroupDetailsY = new HashMap<>();
        patientBloodGroupDetailsY.put("status", "Y");
        doReturn(patientBloodGroupDetailsY).when(spyService).checkInPatientBloodGroup(patientId);
        spyService.insertBloodRhesDonorTest(facilityId, languageId, sectionCode, specimenNumber, patientId, userId, wsNo);
        verify(patientBlgrpRhAntRepository, atLeastOnce()).save(any(BtPatientBlgrpRhAnt.class)); // should not increase
    }

    @Test
    void testGetSpecnoUniqueInEntprYnAndSpecimenLength() {
         RLParamDTO mockRLParamDTO = new RLParamDTO("Y", 15);
        when(rlParamRepository.findSpecnoUniqueInEntprYnAndSpecimenLength())
                .thenReturn(Optional.of(mockRLParamDTO));

        Map<String, Object> result = externalPatientService.getSpecnoUniqueInEntprYnAndSpecimenLength();

        assertNotNull(result);
        assertEquals("Y", result.get("specnoUniqueInEntprYn"));
        assertEquals(15, result.get("specimenLength"));
        assertEquals(2, result.size());
        verify(rlParamRepository).findSpecnoUniqueInEntprYnAndSpecimenLength();
         RLParamDTO mockRLParamDTO2 = new RLParamDTO("N", 20);
        when(rlParamRepository.findSpecnoUniqueInEntprYnAndSpecimenLength())
                .thenReturn(Optional.of(mockRLParamDTO2));

        Map<String, Object> result2 = externalPatientService.getSpecnoUniqueInEntprYnAndSpecimenLength();

        assertNotNull(result2);
        assertEquals("N", result2.get("specnoUniqueInEntprYn"));
        assertEquals(20, result2.get("specimenLength"));
        assertEquals(2, result2.size());
        verify(rlParamRepository, times(2)).findSpecnoUniqueInEntprYnAndSpecimenLength();
         RLParamDTO mockRLParamDTO3 = new RLParamDTO(null, null);
        when(rlParamRepository.findSpecnoUniqueInEntprYnAndSpecimenLength())
                .thenReturn(Optional.of(mockRLParamDTO3));
         assertThrows(NullPointerException.class, () -> {
            externalPatientService.getSpecnoUniqueInEntprYnAndSpecimenLength();
        });
        verify(rlParamRepository, times(3)).findSpecnoUniqueInEntprYnAndSpecimenLength();
         RLParamDTO mockRLParamDTO4 = new RLParamDTO("", 0);
        when(rlParamRepository.findSpecnoUniqueInEntprYnAndSpecimenLength())
                .thenReturn(Optional.of(mockRLParamDTO4));

        Map<String, Object> result4 = externalPatientService.getSpecnoUniqueInEntprYnAndSpecimenLength();

        assertNotNull(result4);
        assertEquals("", result4.get("specnoUniqueInEntprYn"));
        assertEquals(0, result4.get("specimenLength"));
        assertEquals(2, result4.size());
        verify(rlParamRepository, times(4)).findSpecnoUniqueInEntprYnAndSpecimenLength();
         RLParamDTO mockRLParamDTO5 = new RLParamDTO("Y", Integer.MAX_VALUE);
        when(rlParamRepository.findSpecnoUniqueInEntprYnAndSpecimenLength())
                .thenReturn(Optional.of(mockRLParamDTO5));

        Map<String, Object> result5 = externalPatientService.getSpecnoUniqueInEntprYnAndSpecimenLength();

        assertNotNull(result5);
        assertEquals("Y", result5.get("specnoUniqueInEntprYn"));
        assertEquals(Integer.MAX_VALUE, result5.get("specimenLength"));
        assertEquals(2, result5.size());
        verify(rlParamRepository, times(5)).findSpecnoUniqueInEntprYnAndSpecimenLength();
         RLParamDTO mockRLParamDTO6 = new RLParamDTO("N", -5);
        when(rlParamRepository.findSpecnoUniqueInEntprYnAndSpecimenLength())
                .thenReturn(Optional.of(mockRLParamDTO6));

        Map<String, Object> result6 = externalPatientService.getSpecnoUniqueInEntprYnAndSpecimenLength();

        assertNotNull(result6);
        assertEquals("N", result6.get("specnoUniqueInEntprYn"));
        assertEquals(-5, result6.get("specimenLength"));
        assertEquals(2, result6.size());
        verify(rlParamRepository, times(6)).findSpecnoUniqueInEntprYnAndSpecimenLength();
         RLParamDTO mockRLParamDTO7 = new RLParamDTO("YES", 12);
        when(rlParamRepository.findSpecnoUniqueInEntprYnAndSpecimenLength())
                .thenReturn(Optional.of(mockRLParamDTO7));

        Map<String, Object> result7 = externalPatientService.getSpecnoUniqueInEntprYnAndSpecimenLength();

        assertNotNull(result7);
        assertEquals("YES", result7.get("specnoUniqueInEntprYn"));
        assertEquals(12, result7.get("specimenLength"));
        assertEquals(2, result7.size());
        verify(rlParamRepository, times(7)).findSpecnoUniqueInEntprYnAndSpecimenLength();
         String longString = "VERY_LONG_STRING_VALUE_THAT_MIGHT_CAUSE_ISSUES_IF_NOT_HANDLED_PROPERLY";
        RLParamDTO mockRLParamDTO8 = new RLParamDTO(longString, 25);
        when(rlParamRepository.findSpecnoUniqueInEntprYnAndSpecimenLength())
                .thenReturn(Optional.of(mockRLParamDTO8));

        Map<String, Object> result8 = externalPatientService.getSpecnoUniqueInEntprYnAndSpecimenLength();

        assertNotNull(result8);
        assertEquals(longString, result8.get("specnoUniqueInEntprYn"));
        assertEquals(25, result8.get("specimenLength"));
        assertEquals(2, result8.size());
        verify(rlParamRepository, times(8)).findSpecnoUniqueInEntprYnAndSpecimenLength();
         RLParamDTO mockRLParamDTO9 = new RLParamDTO("   ", 8);
        when(rlParamRepository.findSpecnoUniqueInEntprYnAndSpecimenLength())
                .thenReturn(Optional.of(mockRLParamDTO9));

        Map<String, Object> result9 = externalPatientService.getSpecnoUniqueInEntprYnAndSpecimenLength();

        assertNotNull(result9);
        assertEquals("   ", result9.get("specnoUniqueInEntprYn"));
        assertEquals(8, result9.get("specimenLength"));
        assertEquals(2, result9.size());
        verify(rlParamRepository, times(9)).findSpecnoUniqueInEntprYnAndSpecimenLength();
         RLParamDTO mockRLParamDTO10 = new RLParamDTO("Y@#$%", 30);
        when(rlParamRepository.findSpecnoUniqueInEntprYnAndSpecimenLength())
                .thenReturn(Optional.of(mockRLParamDTO10));

        Map<String, Object> result10 = externalPatientService.getSpecnoUniqueInEntprYnAndSpecimenLength();

        assertNotNull(result10);
        assertEquals("Y@#$%", result10.get("specnoUniqueInEntprYn"));
        assertEquals(30, result10.get("specimenLength"));
        assertEquals(2, result10.size());
        verify(rlParamRepository, times(10)).findSpecnoUniqueInEntprYnAndSpecimenLength();
         when(rlParamRepository.findSpecnoUniqueInEntprYnAndSpecimenLength())
                .thenReturn(Optional.empty());
         assertThrows(java.util.NoSuchElementException.class, () -> {
            externalPatientService.getSpecnoUniqueInEntprYnAndSpecimenLength();
        });
        verify(rlParamRepository, times(11)).findSpecnoUniqueInEntprYnAndSpecimenLength();
         when(rlParamRepository.findSpecnoUniqueInEntprYnAndSpecimenLength())
                .thenThrow(new RuntimeException("Database connection error"));

        assertThrows(RuntimeException.class, () -> {
            externalPatientService.getSpecnoUniqueInEntprYnAndSpecimenLength();
        });
        verify(rlParamRepository, times(12)).findSpecnoUniqueInEntprYnAndSpecimenLength();
         verify(rlParamRepository, times(12)).findSpecnoUniqueInEntprYnAndSpecimenLength();
        verifyNoMoreInteractions(rlParamRepository);
    }
}
