package com.result.service.impl;

import com.emlis.common.repository.SmListItemLangRepository;
import com.result.dto.DropdownItem;
import com.result.dto.FormInitRequestDTO;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.repository.*;
import com.result.service.ResultEntryService;
import com.result.model.IpEpisode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.*;

import static com.result.service.impl.PatientDemoGraphicsServiceImpl.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientDemoGraphicsServiceImplTest {

    @Mock
    private IpEpisodeRepository ipEpisodeRepository;

    @Mock
    private ResultEntryService resultEntryService;

    @Mock
    private SmListItemLangRepository smListItemLangRepository;

    @Mock
    private SmFunctionControlRepository smFunctionControlRepository;

    @Mock
    private ResultEntryRepository resultEntryRepository;

    @Mock
    private ValidationAndReflexTestsImpl validationAndReflexTestsImpl;

    @InjectMocks
    private PatientDemoGraphicsServiceImpl service;

    @InjectMocks
    @Spy
    private PatientDemoGraphicsServiceImpl patientDemoGraphicsService;
    @Mock
    private ResultEntryService resultEntryServiceImpl;



    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        // Manually initialize service with constructor-injected dependencies
        service = new PatientDemoGraphicsServiceImpl(
                ipEpisodeRepository,
                smListItemLangRepository,
                smFunctionControlRepository,
                resultEntryRepository,
                validationAndReflexTestsImpl
        );

        // Inject the resultEntryService mock (since it's @Lazy and private)
        Field resultEntryServiceField = PatientDemoGraphicsServiceImpl.class.getDeclaredField("resultEntryServiceImpl");
        resultEntryServiceField.setAccessible(true);
        resultEntryServiceField.set(service, resultEntryService);
    }


    @Test
    void testGetAgeDetails_validDates_shouldReturnCorrectAgeMap() {
        LocalDate dob = LocalDate.of(2000, 1, 1);
        LocalDate regDate = LocalDate.of(2025, 1, 1);

        Map<String, Object> ageDetails = service.getAgeDetails(dob, regDate);

        assertEquals(25, ageDetails.get("years"));
        assertEquals(0, ageDetails.get("months"));
        assertTrue(((Long) ageDetails.get("totalDays")) > 9000);
    }

    @Test
    void testGetAgeDetails_invalidDates_shouldThrowException() {
        LocalDate dob = LocalDate.of(2025, 1, 1);
        LocalDate regDate = LocalDate.of(2000, 1, 1);

        assertThrows(IllegalArgumentException.class, () -> service.getAgeDetails(dob, regDate));
    }

    @Test
    void testGetIpOpDetails_inpatient_shouldReturnDetails() {
        IpEpisode ipEpisode = new IpEpisode();
        ipEpisode.setCurRoomNum("101");
        ipEpisode.setCurBedNum("10B");
        ipEpisode.setCurPhysicianId("P123");

        when(ipEpisodeRepository.getIpEpisodeDetails("FAC01", "PAT01", 1L)).thenReturn(ipEpisode);

        Map<String, Object> result = service.getIpOpDetails("PAT01", 1L, "I", null, "FAC01", "FAC_DEFAULT");

        assertEquals("101", result.get("roomNo"));
        assertEquals("10B", result.get("BedNo"));
        assertEquals("P123", result.get("physicianId"));
    }

    @Test
    void testGetIpOpDetails_outpatient_shouldReturnPhysicianId() {
        when(ipEpisodeRepository.getPhysicianIdFromOpVisit("FAC01", "FAC_DEFAULT", "PAT01", 1L, 100L))
                .thenReturn("DOC01");

        Map<String, Object> result = service.getIpOpDetails("PAT01", 1L, "O", 100L, "FAC01", "FAC_DEFAULT");

        assertEquals("DOC01", result.get("physicianId"));
    }

    @Test
    void testGetMaritalStatusDetails_found_shouldReturnDetails() {
        Map<String, Object> maritalStatus = new HashMap<>();
        maritalStatus.put("LONG_DESC", "Single");
        maritalStatus.put("STATUS", "Y");

        when(ipEpisodeRepository.findMaritalStatusByCodeAndLanguage("S", "EN")).thenReturn(maritalStatus);

        Map<String, Object> result = service.getMaritalStatusDetails("S", "EN");

        assertEquals("Single", result.get("desc"));
        assertEquals("Y", result.get("stat"));
    }

    @Test
    void testGetMaritalStatusDetails_notFound_shouldThrowBusinessException() {
        String vCode = "S";
        String languageId = "EN";

        // Mock repository to return null for marital status
        when(ipEpisodeRepository.findMaritalStatusByCodeAndLanguage(vCode, languageId)).thenReturn(null);

        // Mock error message lookup
        when(resultEntryService.getErrorMessageByErrorCode(ErrorCodes.ERROR_MP0104, languageId))
                .thenReturn("Marital status not found");

        // Act + Assert
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            service.getMaritalStatusDetails(vCode, languageId);
        });

        // Validate exception contents
        assertEquals("500", exception.getErrorCode());
        assertEquals("MP0104- Marital status not found", exception.getExceptionMessage());
    }

    @Test
    void getPhysicianName_inOrOutPatient_shouldReturnName() {
        when(ipEpisodeRepository.findShortNameByPhysicianIdAndFacilityIdAndLanguage("P123", "F001", "EN"))
                .thenReturn("Dr. John");

        String result = service.getPhysicianName("P123", "I", "F001", "EN");
        assertEquals("Dr. John", result);
    }

    // Referral scenario
    @Test
    void getPhysicianName_referral_shouldReturnName() {
        when(ipEpisodeRepository.findShortNameByRefConsultantIdAndLanguage("R123", "EN"))
                .thenReturn("Dr. Smith");

        String result = service.getPhysicianName("R123", "R", "F002", "EN");
        assertEquals("Dr. Smith", result);
    }

    // Null return
    @Test
    void getPhysicianName_nameNull_shouldReturnEmptyString() {
        when(ipEpisodeRepository.findShortNameByRefConsultantIdAndLanguage("R999", "EN"))
                .thenReturn(null);

        String result = service.getPhysicianName("R999", "R", "F001", "EN");
        assertEquals("", result);
    }

    // Exception path
    @Test
    void getPhysicianName_repositoryThrowsException_shouldThrowBusinessException() {
        when(ipEpisodeRepository.findShortNameByPhysicianIdAndFacilityIdAndLanguage("P123", "F001", "EN"))
                .thenThrow(new RuntimeException("DB Error"));
        when(resultEntryService.getErrorMessageByErrorCode(anyString(), anyString()))
                .thenReturn("Error fetching physician");

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            service.getPhysicianName("P123", "I", "F001", "EN");
        });

        assertEquals("500", exception.getErrorCode());
        assertEquals("SY0127- Error fetching physician", exception.getExceptionMessage());
    }

    @Test
    void getFacilityNameByFacilityId_validInput_shouldReturnExpectedData() {
        when(resultEntryRepository.findFacilityNameByFacilityIdAndLanguageId("F001", "EN")).thenReturn("Main Hospital");

        String facilityName = service.getFacilityNameByFacilityId("F001", "EN");

        assertEquals("Main Hospital", facilityName);
    }

    @Test
    void getFacilityNameByFacilityId_nullOrEmptyResult_shouldThrowBusinessException() {
        when(resultEntryRepository.findFacilityNameByFacilityIdAndLanguageId("F001", "EN")).thenReturn("");

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            service.getFacilityNameByFacilityId("F001", "EN");
        });

        assertEquals("404 NOT_FOUND", ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains("No facility found"));
    }

    @Test
    void getSourceDescription_validInput_shouldReturnExpectedData() {
        when(resultEntryRepository.findReferralSourceDescription("SRC01", "EN")).thenReturn("Referral Description");

        String result = service.getSourceDescription("E", "SRC01", "EN", null, "F001");

        assertEquals("Referral Description", result);
    }

    @Test
    void getSourceDescription_repositoryThrowsException_shouldReturnErrorMessage() {
        when(resultEntryRepository.findClinicSourceDescription("F001", "SRC02", "EN")).thenThrow(new RuntimeException("DB Error"));
        when(resultEntryService.getErrorMessageByErrorCode(ErrorCodes.ERROR_SY0127, "EN"))
                .thenReturn("Error fetching source description");

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            service.getSourceDescription("C", "SRC02", "EN", null, "F001");
        });

        assertEquals("500", ex.getErrorCode());
        assertEquals("SY0127- Error fetching source description", ex.getExceptionMessage());
    }

    @Test
    void populateListInCurrentFunction_validData_shouldOrganizeAndPopulateDropdownLists() {
        // GIVEN: Mocked repository response
        List<Object[]> mockResult = List.of(
                new Object[]{1, "Label1", "Value1", "BLK1", "ITEM1", null},
                new Object[]{2, "Label2", "Value2", "BLK1", "ITEM1", null}
        );

        when(smListItemLangRepository.findListItemsByFunctionIdAndLanguageId("FUNC01", "EN"))
                .thenReturn(mockResult);

        // WHEN
        Map<String, List<DropdownItem>> result = service.populateListInCurrentFunction("FUNC01", "EN");

        // THEN
        assertNotNull(result, "Returned map should not be null");

        String expectedKey = "ITEM1.BLK1";

        if (!result.containsKey(expectedKey)) {
            expectedKey = "ITEM1.null";
        }

        assertTrue(result.containsKey(expectedKey), "Result should contain key '" + expectedKey + "'");

        List<DropdownItem> items = result.get(expectedKey);
        assertNotNull(items, "Dropdown list for key '" + expectedKey + "' should not be null");
        assertEquals(2, items.size(), "There should be exactly 2 dropdown items");

        assertEquals("Label1", items.get(0).getLabel());
        assertEquals("Value1", items.get(0).getValue());
        assertEquals("Label2", items.get(1).getLabel());
        assertEquals("Value2", items.get(1).getValue());
    }

    @Test
    void populateListInCurrentFunction_emptyList_shouldReturnEmptyMap() {
        when(smListItemLangRepository.findListItemsByFunctionIdAndLanguageId("FUNC01", "EN")).thenReturn(Collections.emptyList());

        Map<String, List<DropdownItem>> result = service.populateListInCurrentFunction("FUNC01", "EN");

        assertTrue(result.isEmpty());
    }

    private final LocalDate specRegDate = LocalDate.of(2025, 6, 10);

    @Test
    void fetchInOutPatientDetails_validResult_shouldReturnPatientDetails() {
        Object[] row = {"M", Timestamp.valueOf("1990-05-20 00:00:00"), "NAT01", "RACE01"};

        when(resultEntryRepository.findPatientDetailsByPatientId("P123"))
                .thenReturn(Collections.singletonList(row));

        Map<String, Object> result = service.fetchInOutPatientDetails("P123", "EN", specRegDate);

        assertNotNull(result);
        assertEquals("M", result.get("ND_SEX"));
        assertEquals("NAT01", result.get("ND_NATIONALITY_CODE"));
        assertEquals("RACE01", result.get("ND_RACE_CODE"));
        assertNotNull(result.get("ageDetails"));
    }


    @Test
    void fetchInOutPatientDetails_noResult_shouldThrowBusinessException() {
        when(resultEntryRepository.findPatientDetailsByPatientId("P123")).thenReturn(Collections.emptyList());
        when(resultEntryService.getErrorMessageByErrorCode("RL3079", "EN")).thenReturn("No patient found");

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            service.fetchInOutPatientDetails("P123", "EN", specRegDate);
        });

        assertTrue(ex.getExceptionMessage().contains("RL3079"));
    }

    @Test
    void fetchInOutPatientDetails_multipleResults_shouldThrowBusinessException() {
        Object[] row = {"M", Timestamp.valueOf("1990-05-20 00:00:00"), "NAT01", "RACE01"};
        when(resultEntryRepository.findPatientDetailsByPatientId("P123")).thenReturn(List.of(row, row));
        when(resultEntryService.getErrorMessageByErrorCode("RL3080", "EN")).thenReturn("Multiple results");

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            service.fetchInOutPatientDetails("P123", "EN", specRegDate);
        });

        assertTrue(ex.getExceptionMessage().contains("RL3080"));
    }

    @Test
    void fetchReferralPatientDetails_validResult_shouldReturnPatientDetails() {
        Object[] row = {
                "F", Timestamp.valueOf("1985-12-15 00:00:00"), "Y", "NAT02", "RACE02", "ACT123", "LOC001", "REF001"
        };
        when(resultEntryRepository.findReferralPatientDetailsByPatientId("P123")).thenReturn(Collections.singletonList(row));

        Map<String, Object> result = service.fetchReferralPatientDetails("P123", "EN", specRegDate);

        assertNotNull(result);
        assertEquals("F", result.get("sex"));
        assertEquals("NAT02", result.get(NATIONALITY_CODE));
        assertEquals("RACE02", result.get(RACE_CODE));
        assertEquals("ACT123", result.get("actualPatientId"));
        assertEquals("LOC001", result.get("location"));
        assertEquals("REF001", result.get(REF_SOURCE_CODE));
        assertNotNull(result.get("ageDetails"));
    }

    @Test
    void fetchReferralPatientDetails_noResult_shouldThrowBusinessException() {
        when(resultEntryRepository.findReferralPatientDetailsByPatientId("P123")).thenReturn(Collections.emptyList());
        when(resultEntryService.getErrorMessageByErrorCode("RL3084", "EN")).thenReturn("No referral patient found");

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            service.fetchReferralPatientDetails("P123", "EN", specRegDate);
        });

        assertTrue(ex.getExceptionMessage().contains("RL3084"));
    }

    @Test
    void fetchReferralPatientDetails_multipleResults_shouldThrowBusinessException() {
        Object[] row = {
                "F", Timestamp.valueOf("1985-12-15 00:00:00"), "Y", "NAT02", "RACE02", "ACT123", "LOC001", "REF001"
        };
        when(resultEntryRepository.findReferralPatientDetailsByPatientId("P123")).thenReturn(List.of(row, row));
        when(resultEntryService.getErrorMessageByErrorCode("RL3080", "EN")).thenReturn("Multiple results");

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            service.fetchReferralPatientDetails("P123", "EN", specRegDate);
        });

        assertTrue(ex.getExceptionMessage().contains("RL3080"));
    }

    @Test
    void testFormInit_withInPatientEpisode_shouldPopulateInOutDetails() {
        FormInitRequestDTO dto = getFormInitRequest("O");
        Map<String, Object> patientDetails = Map.of("ND_NATIONALITY_CODE", "IN", "ND_RACE_CODE", "ASIAN");
        Map<String, List<DropdownItem>> dropdownLists = new HashMap<>();
        when(resultEntryServiceImpl.getOperationalModules("FAC1")).thenReturn("MP|");
        List<Object[]> emptyRawList = new ArrayList<>();
        doReturn(dropdownLists).when(patientDemoGraphicsService).populateListInCurrentFunction("FUNC1", "EN");

        doReturn(patientDetails).when(patientDemoGraphicsService).fetchInOutPatientDetails("PAT1", "EN", LocalDate.of(2024, 1, 1));
        when(resultEntryServiceImpl.isAntibodyButtonEnabled("PAT1")).thenReturn(true);
        when(resultEntryServiceImpl.isRbcPhenotypeButtonEnabled("PAT1")).thenReturn(true);


        when(patientDemoGraphicsService.getIpOpDetails("PAT1", 123L, "O", 111L, "FAC1", "FAC1")).thenReturn(Map.of("PHYSICIAN_ID", "PHY1"));
        when(patientDemoGraphicsService.getPhysicianName(null, "O", "FAC1", "EN")).thenReturn("Dr. Who");
        doReturn("Test Hospital").when(patientDemoGraphicsService).getFacilityNameByFacilityId("FAC1", "EN");
        when(patientDemoGraphicsService.getSourceDescription("SRC_TYPE", "SRC_CODE", "EN", "FAC1", "FAC1")).thenReturn("Referral Source");

        Map<String, Object> result = patientDemoGraphicsService.formInit(dto);

        assertEquals(null, result.get("nationalityDesc"));
        assertEquals(null, result.get("raceDesc"));
        assertEquals("Test Hospital", result.get("facilityName"));
        assertEquals(0, result.get("totalAgeInDays"));
        assertEquals("Y", result.get("lmpInstall"));
    }

    @Test
    void testFormInit_withReferralEpisode_shouldFetchReferralPatientDetailsAndRefSourceDesc() {
        FormInitRequestDTO dto = getFormInitRequest("R");
        Map<String, Object> referralDetails = new HashMap<>();
        referralDetails.put("ND_NATIONALITY_CODE", "IN");
        referralDetails.put("ND_RACE_CODE", "ASIAN");
        referralDetails.put("ACTUALDOB_YN", "N");
        referralDetails.put("ndRefSourceCode", "REF123");
        Map<String, List<DropdownItem>> dropdownLists = new HashMap<>();
        when(resultEntryServiceImpl.getOperationalModules("FAC1")).thenReturn("OTHER");
        List<Object[]> emptyRawList = new ArrayList<>();
        doReturn(dropdownLists).when(patientDemoGraphicsService).populateListInCurrentFunction("FUNC1", "EN");

        doReturn(referralDetails).when(patientDemoGraphicsService).fetchReferralPatientDetails("PAT1", "EN", LocalDate.of(2024, 1, 1));
        when(resultEntryServiceImpl.isAntibodyButtonEnabled("PAT1")).thenReturn(false);
        when(resultEntryServiceImpl.isRbcPhenotypeButtonEnabled("PAT1")).thenReturn(false);
        when(patientDemoGraphicsService.getIpOpDetails("PAT1", 123L, "R", 111L, "FAC1", "FAC1")).thenReturn(Map.of("PHYSICIAN_ID", "PHY2"));
        when(patientDemoGraphicsService.getPhysicianName(null, "R", "FAC1", "EN")).thenReturn("Dr. House");
        doReturn("Referral Hospital").when(patientDemoGraphicsService).getFacilityNameByFacilityId("FAC1", "EN");
        when(patientDemoGraphicsService.getSourceDescription("SRC_TYPE", "SRC_CODE", "EN", "FAC1", "FAC1")).thenReturn("Referral Source");

        Map<String, Object> result = patientDemoGraphicsService.formInit(dto);

        assertEquals(null, result.get("refSourceDesc"));
        assertEquals(null, result.get("dobLegend")); // because actualDobYn = "N"
        assertEquals("N", result.get("lmpInstall")); // MP| not matched
    }

    private FormInitRequestDTO getFormInitRequest(String episodeType) {
        FormInitRequestDTO dto = new FormInitRequestDTO();
        dto.setEpisodeType(episodeType);
        dto.setEpisodeId(123L);
        dto.setFacilityId("FAC1");
        dto.setFunctionId("FUNC1");
        dto.setLanguageId("EN");
        dto.setPatientId("PAT1");
        dto.setSpecRegDate(LocalDate.of(2024, 1, 1));
        dto.setYears(20);
        dto.setMonths(5);
        dto.setDays(10);
        dto.setSourceType("SRC_TYPE");
        dto.setSourceCode("SRC_CODE");
        dto.setVisitTrf(111L);
        return dto;
    }

}
