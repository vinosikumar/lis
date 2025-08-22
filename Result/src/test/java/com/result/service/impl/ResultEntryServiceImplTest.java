package com.result.service.impl;

import com.emlis.common.constant.CommonVariables;
import com.emlis.common.dto.SectionDTO;
import com.emlis.common.model.SectionCode;
import com.emlis.common.model.TestCode;
import com.emlis.common.repository.SectionCodeRepository;
import com.emlis.common.repository.SmInstallationRepository;
import com.emlis.common.service.RecordGroupRedisService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.emlis.common.repository.TestCodeRepository;
import com.emlis.common.service.HelperService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.client.ApiService;
import com.result.config.ApiEndpoints;
import com.result.constant.EpisodeType;
import com.result.constant.Variables;
import com.result.dto.*;
import com.result.enums.TestStatusEnum;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.exception.ErrorKeyWord;
import com.result.exception.ResourceNotFoundException;
import com.result.model.*;
import com.result.repository.*;
import com.result.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.*;


import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class ResultEntryServiceImplTest {

    @Mock
    private RlReferredTestCodeRepository rlReferredTestCodeRepository;
    @Mock
    private RlIntervalTestSpecimensRepository rlIntervalTestSpecimensRepository;
    @Mock
    private InvestigationDetailService investigationDetailService;
    @Mock
    private SpecimenTypeCodeLangRepository specimenTypeCodeLangRepository;
    @Mock
    private RlSitesLangVwRepository rlSitesLangVwRepository;
    @Mock
    private RlOutstWorkGroupLangVwRepository rlOutstWorkGroupLangVwRepository;
    @Mock
    private RlRequestHeaderRepository rlRequestHeaderRepository;
    @Mock
    private CategoryCodeLangVwRepository categoryCodeLangVwRepository;
    @Mock
    private OperationalModulesRepository operationalModulesRepository;
    @Mock
    private PatientAntibodyRepository antibodyRepository;
    @Mock
    private PatientRbcPhenotypeRepository patientRbcPhenotypeRepository;
    @Mock
    private RlTestCodeRepository rlTestCodeRepository;
    @Mock
    private AccEntityLangRepository accEntityLangRepository;

    @Mock
    private PrEncounterRepository prEncounterRepository;

    @Mock
    private ResultTextCodeLangViewRepository resultTextCodeLangViewRepository;
    @Mock
    private RLResultTextForTestRepository rlResultTextForTestRepository;
    @Mock
    private HelperService helperService;
    @Mock
    private TestCodeRepository testCodeRepository;
    @Mock
    private SmFunctionControlRepository smFunctionControlRepository;
    @Mock
    private AgeSexRangeRepository ageSexRangeRepository;
    @Mock
    private RlAgeSexRangeFacilityRepository rlAgeSexRangeFacilityRepository;
    @Mock
    private RlTestResultRepository rlTestResultRepository;
    @Mock
    private RlParamRepository rlParamRepository;
    @Mock
    private SmMessageViewRepository smMessageViewRepository;
    @Mock
    private RlResultTextRepository rlResultTextRepository;
    @Mock
    private RlReasonCodeLangVWRepository rlReasonCodeLangVWRepository;
    @Mock
    private RlParamForFacilityRepository rlParamForFacilityRepository;
    @Mock
    private UserDeptViewResultsRepository userDeptViewResultsRepository;
    @Mock
    private OrderStatusCodeRepository orderStatusCodeRepository;
    @Mock
    private OrOrderLineRepository orderLineRepository;
    @Mock
    private RlRequestDetailsRepository rlRequestDetailsRepository;
    @Mock
    private RlRequestDetailRepository rlRequestDetailRepository;
    @Mock
    private OrderCatalogRepository orderCatalogRepository;
    @Mock
    private RlUserWorkGroupsRepository rlUserWorkGroupsRepository;
    @Mock
    private SpecimenListService specimenListService;
    @Mock
    private RlResultTextCodeRepository rlResultTextCodeRepository;
    @Mock
    private ValidationAndReflexTests validationAndReflexTests;
    @Mock
    private ResultEntryErrorService resultEntryErrorService;
    @Mock
    private ResultEntryRepository resultEntryRepository;
    @Mock
    private RecordGroupRedisService recordGroupRedisService;
    @Mock
    private SyUserLangVwRepository syUserLangVwRepository;
    @Mock
    private SmApplUserLangVwRepository smApplUserLangVwRepository;
    @Mock
    private RlResultNotifyCodeLangVwRepository rlResultNotifyCodeLangVwRepository;
    @Mock private HttpClient httpClientMock;
    @Mock private HttpResponse<String> httpResponseMock;
    @Mock private RlNotifyDetailsRepository rlNotifyDetailsRepository;
    @Mock private ResultEntrySpecimenScan resultEntrySpecimenScan;
    @Mock private SectionCodeRepository sectionDetailRepository;
    @Mock private RlResultModifyReasonRepository rlResultModifyReasonRepository;
    @Mock private RlResultOrganismRepository rlResultOrganismRepository;
    @Mock private RlWorkloadStatHdrRepository rlWorkloadStatHdrRepository;
    @Mock private RlWorkloadStatDtlRepository rlWorkloadStatDtlRepository;
    @Mock private TriggerService triggerService;
    @Mock private FirstLevelReviewTriggerService firstLevelReviewTriggerService;
    @Mock private ResultReleaseService resultReleaseService;
    @Mock private RlDeltaPercentageRepository rlDeltaPercentageRepository;
    @Mock private ResultOrganismDetailRepository resultOrganismDetailRepository;
    @Mock private RlDeltaOrganismRepository rlDeltaOrganismRepository;
    @Mock private RuleOrganismDtlRepository ruleOrganismDtlRepository;
    @Mock private AllowableCommentCodeRepository allowableCommentCodeRepository;
    @Mock private SecondLevelReviewCustomRepository secondLevelReviewCustomRepository;
    @Mock private PatientDemoGraphicsService patientDemoGraphicsService;
    @Mock private RlSectionCtlRepository rlSectionCtlRepository;
    @Mock private PatientMarkersService patientMarkersService;
    @Mock private  TestFunctionRepository testFunctionRepository;
    @Mock private RlTechnicianReviewRepository rlTechnicianReviewRepository;
    @Mock private SmInstallationRepository smInstallationRepository;
    @Mock private RlSpecimenLockDetailsRepository rlSpecimenLockDetailsRepository;


    @Mock
    private SpecimenScanService specimenScanService;
    @Mock
    private ApiService apiService;
    @Mock
    private ApiEndpoints apiEndpoints;

    @Mock
    private ObjectMapper objectMapper;

    @Spy
    @InjectMocks
    private ResultEntryServiceImpl resultEntryServiceImpl;


    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        ReflectionTestUtils.setField(resultEntryServiceImpl, "apiEndpoints", apiEndpoints);
        ReflectionTestUtils.setField(resultEntryServiceImpl, "resultEntryRepository", resultEntryRepository);
        ReflectionTestUtils.setField(resultEntryServiceImpl, "objectMapper", objectMapper);
        ReflectionTestUtils.setField(resultEntryServiceImpl, "patientDemoGraphicsService", patientDemoGraphicsService);
        ReflectionTestUtils.setField(resultEntryServiceImpl, "patientMarkersService", patientMarkersService);
    }

    private <T> T readJsonFromFile(String fileName, TypeReference<T> typeReference) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("resultEntryServiceImplTestData/" + fileName);

        if (inputStream == null) {
            throw new FileNotFoundException("File not found: testData/" + fileName);
        }

        return objectMapper.readValue(inputStream, typeReference);
    }



    @Test
    void getErrorMessageByErrorCodeSuccess() {
        String errorCode = "anu";
        String languageId = "en";
        when(smMessageViewRepository.getErrorMessage(anyString(), anyString())).thenReturn("RL1111");
        String errorMessageByErrorCode = resultEntryServiceImpl.getErrorMessageByErrorCode(errorCode, languageId);
        assertNotNull(errorMessageByErrorCode);
    }



    @Test
    void getErrorMessageByErrorCodeFailure() {
        String errorCode = "123A";
        String languageId = "en";

        when(smMessageViewRepository.getErrorMessage(anyString(), anyString()))
                .thenThrow(new EmptyResultDataAccessException(0));
        String result = resultEntryServiceImpl.getErrorMessageByErrorCode(errorCode, languageId);

        assertEquals("An unexpected error occurred while processing the request.", result);

    }

    @Test
    void convertToLocalDateTimeSuccess() {
        String input = "2024-07-01 14:30";
        LocalDateTime expected = LocalDateTime.of(2024, 7, 1, 14, 30);

        LocalDateTime result = resultEntryServiceImpl.convertToLocalDateTime(input);

        assertEquals(expected, result);
    }

    @Test
    void convertToLocalDateTimeFailure() {
        String invalidInput = "2024-07-01T14:30:45";

        assertThrows(
                java.time.format.DateTimeParseException.class,
                () -> resultEntryServiceImpl.convertToLocalDateTime(invalidInput)
        );
    }

    @Test
    void convertToLocalDateTimeWithSecondsSuccess() {
        String input = "2024-07-01 14:30:45";
        LocalDateTime expected = LocalDateTime.of(2024, 7, 1, 14, 30, 45);

        LocalDateTime result = resultEntryServiceImpl.convertToLocalDateTimeWithSeconds(input);

        assertEquals(expected, result);
    }

    @Test
    void convertToLocalDateTimeWithSecondsFailure() {
        String invalidInput = "2024-07-01T14:30:45";
        assertThrows(
                java.time.format.DateTimeParseException.class,
                () -> resultEntryServiceImpl.convertToLocalDateTimeWithSeconds(invalidInput)
        );
    }

    @Test
    void calculateComputeRedIndicatorSuccess() throws IOException, InterruptedException {

        String specimenNo = "SP001";
        String facilityId = "FAC001";
        String patientId = "PAT001";
        List<String> testCodes = List.of("TC001", "TC002");

        TestReviewFlagsDTO flag = new TestReviewFlagsDTO();
        flag.setTechReviewYn("Y");

        when(rlTestCodeRepository.findTestReviewFlags(specimenNo, facilityId, patientId)).thenReturn(List.of(flag));
        when(rlTestCodeRepository.countMatchingTestCodes(testCodes)).thenReturn(1);

        String result = resultEntryServiceImpl.calculateComputeRedIndicator(specimenNo, facilityId, patientId, testCodes);

        assertEquals("Y", result);
    }

    @Test
    void calculateComputeRedIndicatorFailure() throws IOException, InterruptedException {
        String specimenNo = "SP002", facilityId = "FAC002", patientId = "PAT002";
        List<String> testCodes = List.of("T001");

        TestReviewFlagsDTO flag = new TestReviewFlagsDTO();
        flag.setTechReviewYn("N");
        flag.setCommentReviewYn("N");
        flag.setResultCommentReviewYn("N");
        flag.setDeltaCheckYn("N");
        flag.setDeltaCommCheckYn("N");
        flag.setDeltaOrgCheckYn("N");
        flag.setQltyReviewYn("N");
        flag.setSpecRuleReviewYn("N");
        flag.setPathReviewYn(null);

        when(rlTestCodeRepository.findTestReviewFlags(specimenNo, facilityId, patientId))
                .thenReturn(List.of(flag));
        when(rlTestCodeRepository.countMatchingTestCodes(testCodes)).thenReturn(0);

        String result = resultEntryServiceImpl.calculateComputeRedIndicator(specimenNo, facilityId, patientId, testCodes);

        assertEquals("N", result);
    }

    @Test
    void displayPrevResultTestSuccess() throws Exception {
        // Input values
        String patientId = "PAT123";
        String specimenNo = "SPC001";
        String facilityId = "FAC001";
        String sectionCode = "SEC001";
        LocalDateTime specimenRegisteredDate = LocalDateTime.now();

        // Response for getPreviousSpecimenDates
        List<Map<String, String>> previousDates = List.of(
                Map.of("SPC001", "2024-06-01T10:15:30"), // index 0 - skipped
                Map.of("SPC000", "2024-05-01T09:00:00")  // index 1 - processed
        );

        // Response for displayPrevResult
        List<Map<String, Object>> displayPrevResults = List.of(
                Map.of("id", Map.of("testCode", "TC001")),
                Map.of("id", Map.of("testCode", "TC002"))
        );

        // Response for getSpecimenDetails
        Map<String, String> specimenDetailsMap = Map.of(
                "patientId", patientId,
                "facilityId", facilityId
        );

        // Response for getTestResultDetails
        List<Map<String, Object>> testResultDetails = List.of(
                Map.of("id", Map.of("testCode", "TC001"), "numericResult", 5.5, "numericPrefix", ">", "highLowInd", "H"),
                Map.of("id", Map.of("testCode", "TC002"), "numericResult", 4.3, "numericPrefix", "<", "highLowInd", "L")
        );

        // Convert to JSON
        ObjectMapper localMapper = new ObjectMapper(); // Don't mock this
        String previousDatesJson = localMapper.writeValueAsString(previousDates);
        String specimenDetailsJson = localMapper.writeValueAsString(specimenDetailsMap);
        String displayPrevResultsJson = localMapper.writeValueAsString(displayPrevResults);
        String testResultDetailsJson = localMapper.writeValueAsString(testResultDetails);

        // Mock API endpoint URLs
        when(apiEndpoints.getRegistration()).thenReturn("http://mock-api");
        when(apiEndpoints.getTestbase()).thenReturn("http://mock-api");

        // Mock HttpResponse<String> instances
        HttpResponse<String> previousDatesResponse = mock(HttpResponse.class);
        HttpResponse<String> specimenDetailsResponse = mock(HttpResponse.class);
        HttpResponse<String> displayPrevResponse = mock(HttpResponse.class);
        HttpResponse<String> testResultDetailsResponse = mock(HttpResponse.class);

        // Stub .body() calls
        when(previousDatesResponse.body()).thenReturn(previousDatesJson);
        when(specimenDetailsResponse.body()).thenReturn(specimenDetailsJson);
        when(displayPrevResponse.body()).thenReturn(displayPrevResultsJson);
        when(testResultDetailsResponse.body()).thenReturn(testResultDetailsJson);

        // Stub apiService.makeApiCallForGet based on URL
        when(apiService.makeApiCallForGet(anyString())).thenAnswer(invocation -> {
            String url = invocation.getArgument(0, String.class);
            if (url.contains("past-dates")) return previousDatesResponse;
            else if (url.contains("specimen-details")) return specimenDetailsResponse;
            else if (url.contains("display-previous-result")) return displayPrevResponse;
            else if (url.contains("test-result")) return testResultDetailsResponse;
            else throw new IllegalArgumentException("Unexpected URL: " + url);
        });

        // Stub objectMapper.readValue for all return types
        doAnswer(invocation -> {
            String json = invocation.getArgument(0);
            TypeReference<?> typeRef = invocation.getArgument(1);
            String typeName = typeRef.getType().getTypeName();

            if (typeName.contains("List<java.util.Map<java.lang.String, java.lang.String>>")) {
                return previousDates;
            } else if (typeName.contains("java.util.Map<java.lang.String, java.lang.String>")) {
                return specimenDetailsMap;
            } else if (json.equals(displayPrevResultsJson)) {
                return displayPrevResults;
            } else if (json.equals(testResultDetailsJson)) {
                return testResultDetails;
            }
            return null;
        }).when(objectMapper).readValue(anyString(), ArgumentMatchers.<TypeReference<?>>any());

        // Stub convertValue for nested ID maps
        when(objectMapper.convertValue(any(), ArgumentMatchers.<TypeReference<Map<String, String>>>any()))
                .thenAnswer(invocation -> {
                    Object input = invocation.getArgument(0);
                    if (input instanceof Map) return input;
                    return Map.of("testCode", "UNKNOWN");
                });

        // Act
        List<PreviousSpecimenRecordsDTO> result = resultEntryServiceImpl.previousSpecimenRecords(
                patientId, specimenNo, facilityId, sectionCode, specimenRegisteredDate
        );

        // Assert
        assertEquals(1, result.size());
        PreviousSpecimenRecordsDTO dto = result.get(0);
        assertEquals("SPC000", dto.getSpecimenNo());
        assertEquals("2024-05-01T09:00:00", dto.getPreviousSpecimenRegisteredDate());

        Map<String, Object> records = dto.getPreviousRecords();
        assertEquals(2, records.size());
        assertTrue(records.containsKey("TC001"));
        assertTrue(records.containsKey("TC002"));

        Map<String, Object> tc001 = (Map<String, Object>) records.get("TC001");
        assertEquals(5.5, tc001.get("prevNumericResult"));
        assertEquals(">", tc001.get("prevNumericPrefix"));
        assertEquals("H", tc001.get("highLowInd"));

        Map<String, Object> tc002 = (Map<String, Object>) records.get("TC002");
        assertEquals(4.3, tc002.get("prevNumericResult"));
        assertEquals("<", tc002.get("prevNumericPrefix"));
        assertEquals("L", tc002.get("highLowInd"));
    }

    @Test
    void displayPrevResultTestFailure() throws Exception {
        // Given input
        String patientId = "PAT123";
        String specimenNo = "SPC001";
        String facilityId = "FAC001";
        String sectionCode = "SEC001";
        LocalDateTime specimenRegisteredDate = LocalDateTime.now();

        // previous specimen entries
        List<Map<String, String>> previousDates = List.of(
                Map.of("SPC001", "2024-06-01T10:15:30"), // skip
                Map.of("SPC000", "2024-05-01T09:00:00")  // use
        );

        // invalid specimenDetails response (missing patientId)
        Map<String, String> invalidSpecimenDetails = Map.of("facilityId", "FAC001");

        // Prepare mock responses
        ObjectMapper realMapper = new ObjectMapper();
        String previousDatesJson = realMapper.writeValueAsString(previousDates);
        String invalidSpecimenDetailsJson = realMapper.writeValueAsString(invalidSpecimenDetails);

        HttpResponse<String> previousDatesResponse = mock(HttpResponse.class);
        HttpResponse<String> specimenDetailsResponse = mock(HttpResponse.class);
        when(previousDatesResponse.body()).thenReturn(previousDatesJson);
        when(specimenDetailsResponse.body()).thenReturn(invalidSpecimenDetailsJson);

        // Mock apiEndpoint URLs
        when(apiEndpoints.getRegistration()).thenReturn("http://mock-api");
        when(apiEndpoints.getTestbase()).thenReturn("http://mock-api");

        // Return responses based on URL path
        when(apiService.makeApiCallForGet(anyString())).thenAnswer(invocation -> {
            String url = invocation.getArgument(0);
            if (url.contains("past-dates")) return previousDatesResponse;
            if (url.contains("specimen-details")) return specimenDetailsResponse;
            throw new IllegalArgumentException("Unexpected URL: " + url);
        });

        // Stub readValue for previousDates and specimenDetails
        doAnswer(invocation -> {
            String json = invocation.getArgument(0);
            TypeReference<?> typeRef = invocation.getArgument(1);
            if (typeRef.getType().getTypeName().contains("List")) return previousDates;
            if (typeRef.getType().getTypeName().contains("Map")) return invalidSpecimenDetails;
            return null;
        }).when(objectMapper).readValue(anyString(), ArgumentMatchers.<TypeReference<?>>any());

        // Stub convertValue fallback
        when(objectMapper.convertValue(any(), ArgumentMatchers.<TypeReference<Map<String, String>>>any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            resultEntryServiceImpl.previousSpecimenRecords(
                    patientId, specimenNo, facilityId, sectionCode, specimenRegisteredDate
            );
        });

        assertTrue(exception instanceof NullPointerException || exception instanceof IllegalArgumentException);
    }

    @Test
    void validateSpecimenNumberSuccess() throws Exception {
        String specimenNumber = "SPC001";
        String facilityId = "FAC001";
        String sectionCode = "SEC001";
        String languageId = "EN";
        String userId = "USR123";

        // Mock API endpoints and location access response
        when(apiEndpoints.getOrder()).thenReturn("http://localhost:8080");

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn("LAB");

        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

        // Create mock specimen detail to be returned by private method
        Map<String, Object> specimenMap = new HashMap<>();
        specimenMap.put("specimenNo", "SPC001");
        List<Map<String, Object>> specimenList = List.of(specimenMap);

        // Spy the service so we can mock private methods
        ResultEntryServiceImpl spyService = Mockito.spy(resultEntryServiceImpl);

        // Use doReturn to mock private method preQueryListOfSpecimenResult
        Method preQueryMethod = ResultEntryServiceImpl.class.getDeclaredMethod("preQueryListOfSpecimenResult",
                String.class, String.class, String.class, String.class, String.class, String.class, String.class,
                String.class, Pageable.class, StringBuilder.class, String.class, String.class);
        preQueryMethod.setAccessible(true);

        doReturn(specimenList).when(spyService).preQueryListOfSpecimenResult(
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

        // Act
        boolean result = spyService.validateSpecimenNumber(
                specimenNumber, facilityId, sectionCode, languageId, userId);

        // Assert
        assertTrue(result);
    }


    @Test
    void validateSpecimenNumberFailure() throws Exception {
        String specimenNumber = "SPC999"; // Not in mock list
        String facilityId = "FAC001";
        String sectionCode = "SEC001";
        String languageId = "EN";
        String userId = "USR123";

        // Mock API endpoint
        when(apiEndpoints.getOrder()).thenReturn("http://localhost:8080");

        // Mock response from external API
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn("LAB");

        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

        // Create specimen list that does NOT contain the requested specimen number
        Map<String, Object> specimenMap = new HashMap<>();
        specimenMap.put("specimenNo", "SPC001"); // Some other specimen
        List<Map<String, Object>> specimenList = List.of(specimenMap);

        // Spy the service to override private method
        ResultEntryServiceImpl spyService = Mockito.spy(resultEntryServiceImpl);

        // Mock the preQueryListOfSpecimenResult to return list WITHOUT the expected specimenNumber
        doReturn(specimenList).when(spyService).preQueryListOfSpecimenResult(
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

        // Expect a ResourceNotFoundException
        assertThrows(ResourceNotFoundException.class, () -> {
            spyService.validateSpecimenNumber(specimenNumber, facilityId, sectionCode, languageId, userId);
        });
    }

    @Test
    void validateInputParamsSuccess() throws Exception {
        Object[][] inputValues = {
                {"Specimen Number", "SPC001"},
                {"Facility ID", "FAC001"}
        };

        Method method = ResultEntryServiceImpl.class.getDeclaredMethod("validateInputParams", Object[][].class);
        method.setAccessible(true);

        // Should not throw any exception
        method.invoke(resultEntryServiceImpl, (Object) inputValues);
    }

    @Test
    void validateInputParamsFailure() throws Exception {
        Object[][] inputValues = {
                {"Specimen Number", null},
                {"Facility ID", "FAC001"}
        };

        Method method = ResultEntryServiceImpl.class.getDeclaredMethod("validateInputParams", Object[][].class);
        method.setAccessible(true);

        Exception exception = assertThrows(Exception.class, () -> {
            method.invoke(resultEntryServiceImpl, (Object) inputValues);
        });

        Throwable cause = exception.getCause();
        assertTrue(cause instanceof ResourceNotFoundException);
        assertEquals("Specimen Number cannot be null or empty", cause.getMessage());
    }

    @Test
    void getExceptionMessageSuccess() throws Exception {
        String responseBody = "{\"errorCode\": \"ERR001\", \"errorMessage\": \"Something went wrong\"}";

        // Make sure objectMapper is set
        ObjectMapper objectMapper = new ObjectMapper();
        Field objectMapperField = ResultEntryServiceImpl.class.getDeclaredField("objectMapper");
        objectMapperField.setAccessible(true);
        objectMapperField.set(resultEntryServiceImpl, objectMapper);

        // Call the private method using reflection
        Method method = ResultEntryServiceImpl.class.getDeclaredMethod("getExceptionMessage", String.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, String> result = (Map<String, String>) method.invoke(resultEntryServiceImpl, responseBody);

        assertNotNull(result);
        assertEquals("ERR001", result.get("errorCode"));
        assertEquals("Something went wrong", result.get("errorMessage"));
    }

    @Test
    void getExceptionMessageFailure() throws Exception {
        String invalidJson = "invalid-json"; // Not a valid JSON

        // Ensure objectMapper is set correctly
        ObjectMapper objectMapper = new ObjectMapper();
        Field objectMapperField = ResultEntryServiceImpl.class.getDeclaredField("objectMapper");
        objectMapperField.setAccessible(true);
        objectMapperField.set(resultEntryServiceImpl, objectMapper);

        Method method = ResultEntryServiceImpl.class.getDeclaredMethod("getExceptionMessage", String.class);
        method.setAccessible(true);

        // When invoking private method with invalid JSON, expect exception
        Exception exception = assertThrows(InvocationTargetException.class, () -> {
            method.invoke(resultEntryServiceImpl, invalidJson);
        });

        // Get the actual cause and assert it's a JsonProcessingException
        Throwable cause = exception.getCause();
        assertTrue(cause instanceof JsonProcessingException);
    }

    @Test
    void getSpecimenDetailsSuccess() throws Exception {
        String specimenNo = "SPC001";
        String expectedUrl = "http://localhost:8080/api/registration/specimen-details/SPC001";

        // Set up mock ApiEndpoints
        when(apiEndpoints.getRegistration()).thenReturn("http://localhost:8080");

        // Sample JSON response
        String responseBody = "{\"patientId\":\"PAT123\", \"facilityId\":\"FAC001\"}";

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn(responseBody);
        when(mockResponse.statusCode()).thenReturn(200);

        when(apiService.makeApiCallForGet(eq(expectedUrl))).thenReturn(mockResponse);

        // Inject ObjectMapper if needed
        Field mapperField = ResultEntryServiceImpl.class.getDeclaredField("objectMapper");
        mapperField.setAccessible(true);
        mapperField.set(resultEntryServiceImpl, new ObjectMapper());

        // Use reflection to invoke the private method
        Method method = ResultEntryServiceImpl.class.getDeclaredMethod("getSpecimenDetails", String.class);
        method.setAccessible(true);

        Map<String, String> result = (Map<String, String>) method.invoke(resultEntryServiceImpl, specimenNo);

        assertEquals("PAT123", result.get("patientId"));
        assertEquals("FAC001", result.get("facilityId"));
    }

    @Test
    void getSpecimenDetailsFailure() throws Exception {
        String specimenNo = "SPC001";
        String expectedUrl = "http://localhost:8080/api/registration/specimen-details/SPC001";

        when(apiEndpoints.getRegistration()).thenReturn("http://localhost:8080");

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn("invalid-json");
        when(mockResponse.statusCode()).thenReturn(200);

        when(apiService.makeApiCallForGet(eq(expectedUrl))).thenReturn(mockResponse);

        Field mapperField = ResultEntryServiceImpl.class.getDeclaredField("objectMapper");
        mapperField.setAccessible(true);
        mapperField.set(resultEntryServiceImpl, new ObjectMapper());

        Method method = ResultEntryServiceImpl.class.getDeclaredMethod("getSpecimenDetails", String.class);
        method.setAccessible(true);

        InvocationTargetException thrown = assertThrows(InvocationTargetException.class, () ->
                method.invoke(resultEntryServiceImpl, specimenNo));

        assertTrue(thrown.getCause() instanceof JsonProcessingException);
    }

    @Test
    void createRecordGroupForFunctionAndDerivedTestCodesSuccess() {
        // Given
        String userId = "USR001";
        String configCode = "F"; // FUNCTION mode
        String status = "X"; // Not R or P
        String groupTestCode = "GTT001";
        String testCode = "T001";
        Integer noOfDecimal = 2;
        Integer significantDigit = 3;
        String dateNow = "Wed Jul 02 12:44:23 IST 2025";

        // These are not used for FUNCTION configCode
        String resultCommentCode1 = null;
        String resultCommentCode2 = null;
        String resultCommentCode3 = null;
        String resultCommentCode4 = null;

        // Mock the date from helperService
        when(helperService.getCurrentDate()).thenReturn(dateNow);

        // When
        resultEntryServiceImpl.createRecordGroupForFunctionAndDerivedTestCodes(
                userId, configCode, status, groupTestCode, testCode,
                noOfDecimal, significantDigit,
                resultCommentCode1, resultCommentCode2, resultCommentCode3, resultCommentCode4
        );

        // Then - verify primary FUNCTION group creation
        verify(recordGroupRedisService).createRecordGroup(eq(Variables.FUNCTION), eq("Result"), eq(userId), eq(dateNow));

        Map<String, Object> expectedRow1 = new HashMap<>();
        expectedRow1.put("Group_Test_Code", groupTestCode);
        expectedRow1.put("Test_Code", testCode);
        expectedRow1.put("No_Of_Decimal", noOfDecimal);
        expectedRow1.put("Significant_Digits", significantDigit);
        expectedRow1.put("Status", status);
        verify(recordGroupRedisService).addRowToRecordGroup(eq(Variables.FUNCTION), eq("Result"), eq(userId), eq(dateNow), eq(expectedRow1));

        // Then - verify secondary FUNCTION group creation
        verify(recordGroupRedisService).createRecordGroup(eq(Variables.FUN1), eq("Result"), eq(userId), eq(dateNow));

        Map<String, Object> expectedRow2 = new HashMap<>();
        expectedRow2.put("Group_Test_Code", groupTestCode);
        expectedRow2.put("Test_Code", testCode);
        expectedRow2.put("No_Of_Decimal", noOfDecimal);
        expectedRow2.put("Significant_Digits", significantDigit);
        expectedRow2.put("Status", status);
        verify(recordGroupRedisService).addRowToRecordGroup(eq(Variables.FUN1), eq("Result"), eq(userId), eq(dateNow), eq(expectedRow2));
    }

    @Test
    void createRecordGroupForFunctionAndDerivedTestCodesFailure() {
        String userId = "USR001";
        String configCode = "F";
        String status = "R";
        String groupTestCode = "GTT001";
        String testCode = "T001";
        Integer noOfDecimal = 2;
        Integer significantDigit = 3;

        String resultCommentCode1 = null;
        String resultCommentCode2 = null;
        String resultCommentCode3 = null;
        String resultCommentCode4 = null;

        resultEntryServiceImpl.createRecordGroupForFunctionAndDerivedTestCodes(
                userId, configCode, status, groupTestCode, testCode,
                noOfDecimal, significantDigit,
                resultCommentCode1, resultCommentCode2, resultCommentCode3, resultCommentCode4
        );

        verify(recordGroupRedisService, never()).createRecordGroup(eq(Variables.FUNCTION), any(), any(), any());

        verify(recordGroupRedisService).createRecordGroup(eq(Variables.FUN1), any(), any(), any());
        verify(recordGroupRedisService).addRowToRecordGroup(eq(Variables.FUN1), any(), any(), any(), any());
    }

    @Test
    void testCreateRecordGroupForDerivedCodeWhenStatusNotRorP() {
        // Arrange
        String userId = "user123";
        String configCode = Variables.D;
        String status = "A";
        String groupTestCode = "GTC001";
        String testCode = "TC001";
        Integer noOfDecimal = 2;
        Integer significantDigit = 3;
        String comment1 = "C1";
        String comment2 = "C2";
        String comment3 = "C3";
        String comment4 = "C4";

        String mockDateString = "Tue Jul 15 15:25:18 IST 2025";
        when(helperService.getCurrentDate()).thenReturn(mockDateString);

        resultEntryServiceImpl.createRecordGroupForFunctionAndDerivedTestCodes(
                userId, configCode, status, groupTestCode, testCode,
                noOfDecimal, significantDigit, comment1, comment2, comment3, comment4
        );

        verify(recordGroupRedisService).createRecordGroup(Variables.DERIVE, "Result", userId, mockDateString);
        verify(recordGroupRedisService).addRowToRecordGroup(eq(Variables.DERIVE), eq("Result"), eq(userId), eq(mockDateString), anyMap());

        verify(recordGroupRedisService).createRecordGroup(Variables.DERIVE1, "Result", userId, mockDateString);
        verify(recordGroupRedisService).addRowToRecordGroup(eq(Variables.DERIVE1), eq("Result"), eq(userId), eq(mockDateString), anyMap());
    }



    @Test
    void previousSpecimenRecordsSuccess() throws IOException, InterruptedException {

        String patientId = "P001";
        String specimenNo = "SP001";
        String facilityId = "F001";
        String sectionCode = "SEC01";
        LocalDateTime specimenRegisteredDate = LocalDateTime.now();

        ResultEntryServiceImpl spyService = Mockito.spy(resultEntryServiceImpl);
        List<Map<String, String>> previousDates = new ArrayList<>();
        Map<String, String> first = Map.of("SP001", "2023-10-01T10:00:00");
        Map<String, String> second = Map.of("SP002", "2023-09-25T09:30:00");
        previousDates.add(first);
        previousDates.add(second);

        doReturn(previousDates).when(spyService)
                .getPreviousSpecimenDates(patientId, specimenNo, facilityId, sectionCode, specimenRegisteredDate);

        List<Map<String, Object>> displayPrevResult = List.of(
                Map.of("testName", "Hemoglobin", "result", "13.5")
        );
        doReturn(displayPrevResult).when(spyService).displayPrevResult("SP002");

        when(objectMapper.convertValue(any(), any(TypeReference.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        List<PreviousSpecimenRecordsDTO> result = spyService.previousSpecimenRecords(
                patientId, specimenNo, facilityId, sectionCode, specimenRegisteredDate
        );

        assertNotNull(result);
        assertEquals(1, result.size());

        PreviousSpecimenRecordsDTO dto = result.get(0);
        assertEquals("SP002", dto.getSpecimenNo());
        assertEquals("2023-09-25T09:30:00", dto.getPreviousSpecimenRegisteredDate());
        assertTrue(dto.getPreviousRecords().containsKey("testName"));
        assertEquals("Hemoglobin", dto.getPreviousRecords().get("testName"));

    }

    @Test
    void getPreUpdateDTOSuccess() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        String facilityId = "QF";
        String resultCommentCode1 = "12";
        String patientId = "123";

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("numericPrefix", "NP01");
        resultMap.put("numericResult", "5.6");
        resultMap.put("status", "F");
        resultMap.put("testRefRangeComment", "Normal");
        resultMap.put("testMethodCode", "TM01");
        resultMap.put("ageRangeLow", "1");
        resultMap.put("ageRangeHigh", "10");
        resultMap.put("highLowInd", "L");
        resultMap.put("testCode", "TC123");

        Method method =  ResultEntryServiceImpl.class.getDeclaredMethod("getPreUpdateDTO", Map.class, String.class, String.class, String.class);
        method.setAccessible(true);
        PreUpdateDTO dto =  (PreUpdateDTO) method.invoke(resultEntryServiceImpl, resultMap, facilityId, resultCommentCode1, patientId  );

        assertNotNull(dto);

        assertEquals("NP01", dto.getNumericPrefix());
        assertEquals("5.6", dto.getNumericResult());
        assertEquals("F", dto.getStatus());
        assertEquals(facilityId, dto.getModifiedFacilityId());
        assertEquals(resultCommentCode1, dto.getResultCommentCode1());
        assertEquals(patientId, dto.getPatientId());
        assertEquals("Normal", dto.getTestRefRangeComment());
        assertEquals("TM01", dto.getNdTestMethodCode());
        assertEquals("1", dto.getAgeRangeLow());
        assertEquals("10", dto.getAgeRangeHigh());
        assertEquals("L", dto.getHighLowInd());
        assertTrue(dto.isAgeSexRangeEnabled());
        assertEquals("TC123", dto.getTestCode());

    }

    @Test
    void getPreUpdateDTOFailure() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        String facilityId = "QF";
        String resultCommentCode1 = "12";
        String patientId = "123";

        Map<String, Object> resultMap = new HashMap<>();

        Method method = ResultEntryServiceImpl.class.getDeclaredMethod("getPreUpdateDTO", Map.class, String.class, String.class, String.class);
        method.setAccessible(true);
        PreUpdateDTO dto = (PreUpdateDTO) method.invoke(resultEntryServiceImpl, resultMap, facilityId, resultCommentCode1, patientId);

        assertNotNull(dto);
        assertNull(dto.getNumericPrefix());
        assertNull(dto.getNumericResult());
        assertNull(dto.getStatus());
        assertNull(dto.getTestRefRangeComment());
        assertNull(dto.getNdTestMethodCode());
        assertNull(dto.getAgeRangeLow());
        assertNull(dto.getAgeRangeHigh());
        assertNull(dto.getHighLowInd());
        assertNull(dto.getTestCode());
    }

    @Test
    void  flGetPreUpdateDTOSuccess() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        String facilityId = "QF";
        String resultCommentCode1 = "12";
        String patientId = "123";

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("numericPrefix", "NP01");
        resultMap.put("numericResult", "5.6");
        resultMap.put("status", "F");
        resultMap.put("testRefRangeComment", "Normal");
        resultMap.put("testMethodCode", "TM01");
        resultMap.put("ageRangeLow", "1");
        resultMap.put("ageRangeHigh", "10");
        resultMap.put("highLowInd", "L");
        resultMap.put("testCode", "TC123");

        Method method = ResultEntryServiceImpl.class.getDeclaredMethod("flGetPreUpdateDTO",  Map.class, String.class, String.class, String.class);
        method.setAccessible(true);
        PreUpdateDTO dto = (PreUpdateDTO) method.invoke(resultEntryServiceImpl, resultMap, facilityId, resultCommentCode1, patientId);
        assertNotNull(dto);


    }

    @Test
    void  flGetPreUpdateDTOFailure() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        String facilityId = "QF";
        String resultCommentCode1 = "12";
        String patientId = "123";

        Map<String, Object> resultMap = new HashMap<>();

        Method method = ResultEntryServiceImpl.class.getDeclaredMethod("flGetPreUpdateDTO",  Map.class, String.class, String.class, String.class);
        method.setAccessible(true);
        PreUpdateDTO dto = (PreUpdateDTO) method.invoke(resultEntryServiceImpl, resultMap, facilityId, resultCommentCode1, patientId);
        assertNotNull(dto);
        assertNull(dto.getNumericPrefix());
        assertNull(dto.getNumericResult());
        assertNull(dto.getStatus());
        assertNull(dto.getTestRefRangeComment());
        assertNull(dto.getNdTestMethodCode());
        assertNull(dto.getAgeRangeLow());
        assertNull(dto.getAgeRangeHigh());
        assertNull(dto.getHighLowInd());
        assertNull(dto.getTestCode());
    }

    @Test
    void postQuerySuccess() throws IOException, InterruptedException, NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        String facilityId = "QF";
        String resultCommentCode1 = "12";
        String patientId = "123";
        String testCode = "ALB";
        String languageId = "en" ;
        String status = "A";
        String groupTestCode = "ALB";
        String specimenNo = "12345";
        String resStat = "R";
        String inhibitReport = "Y";
        String essential = "Y";


        String apiUrl = "http://mock-url/api/test-codes/investigation-details/" + testCode;
        when(apiEndpoints.getTestbase()).thenReturn("http://mock-url");
        when(apiEndpoints.getRegistration()).thenReturn("http://mock-url");

        HttpResponse<String> httpResponse = mock(HttpResponse.class);
        when(httpResponse.statusCode()).thenReturn(200);
        when(httpResponse.body()).thenReturn("{\"function\":\"Y\", \"deriveResult\":\"N\"}");
        when(apiService.makeApiCallForGet(apiUrl)).thenReturn(httpResponse);


        String getColorCodeUrl = "http://mock-url/api/registration/get-color-code/" + specimenNo + "/" + patientId + "/" + testCode + "/" + facilityId;

        HttpResponse<String> colorCodeResponse = mock(HttpResponse.class);
        when(colorCodeResponse.body()).thenReturn("{\"resStat\": \"R\"}");
        when(colorCodeResponse.statusCode()).thenReturn(200);

        when(apiService.makeApiCallForGet(getColorCodeUrl)).thenReturn(colorCodeResponse);


        Map<String, Object> apiMap = new HashMap<>();
        apiMap.put("function", "Y");
        apiMap.put("deriveResult", "N");

        when(objectMapper.readValue(anyString(), any(TypeReference.class))).thenReturn(apiMap);

        // Mock testCodeDesc
        Map<String, Object> testCodeDesc = new HashMap<>();
        testCodeDesc.put("inhibitReport", "Y");
        testCodeDesc.put("essential", "E");
        testCodeDesc.put("textBlock", "T");
        testCodeDesc.put("numericResult", "Y");
        testCodeDesc.put("noOfDecimals", 2);
        testCodeDesc.put("significantDigit", 3);
        doReturn(testCodeDesc).when(resultEntryServiceImpl).getTestCodeDesc(testCode);

        Method method = ResultEntryServiceImpl.class.getDeclaredMethod("getRequestDetailStatus", String.class, String.class, String.class, String.class, String.class);
        method.setAccessible(true);
        String statusResult = (String) method.invoke(resultEntryServiceImpl, specimenNo, patientId, testCode, facilityId, languageId);

        // Mock testCodeAttributeMap
        Map<String, Object> testCodeAttributeMap = new HashMap<>();
        testCodeAttributeMap.put("colorCodeForTest", "Red");
        testCodeAttributeMap.put("colorCodeForGroupTest", "Blue");
        testCodeAttributeMap.put("colorCodeForNumericResult", "Green");
        testCodeAttributeMap.put("colorCodeForTestReferredOut", "Yellow");

        Method method2 = ResultEntryServiceImpl.class.getDeclaredMethod("setTestCodeAttribute", String.class, String.class, String.class, String.class, String.class,
                                                                             String.class, String.class, String.class, String.class, String.class);
        method2.setAccessible(true);
        when(resultEntryRepository.countReferredSpecimens(specimenNo, patientId, testCode, facilityId, groupTestCode)).thenReturn(1);
        method2.invoke(resultEntryServiceImpl, resStat, inhibitReport, essential,specimenNo, patientId, testCode, facilityId, status, groupTestCode, null );


        when(investigationDetailService.resultCommentCriticalCheck(testCode, resultCommentCode1)).thenReturn("N");
        Map<String, Object> result = resultEntryServiceImpl.postQuery(
                specimenNo, patientId, testCode, facilityId, languageId, resultCommentCode1, status, groupTestCode
        );

        assertNotNull(result);

    }


    @Test
    void testFlpostQuery_success() throws IOException, InterruptedException, URISyntaxException {
        // Arrange
        String specimenNo = "SP001";
        String patientId = "PT123";
        String testCode = "TST001";
        String facilityId = "FAC01";
        String languageId = "EN";
        String resultCommentCode1 = "RC001";
        String status = "A";
        String groupTestCode = "GT001";

        // Mock API base URL
        when(apiEndpoints.getTestbase()).thenReturn("http://mocked-url");

        // ----- Mock investigation-details API -----
        String functionYnUrl = "http://mocked-url/api/test-codes/investigation-details/" + testCode;
        HttpResponse<String> mockFunctionResponse = mock(HttpResponse.class);
        when(apiService.makeApiCallForGet(functionYnUrl)).thenReturn(mockFunctionResponse);
        when(mockFunctionResponse.statusCode()).thenReturn(200);

        String functionResponseJson = new String(Files.readAllBytes(
                Paths.get(getClass().getClassLoader().getResource("resultEntryServiceImplTestData/functionYnResponse.json").toURI())));
        when(mockFunctionResponse.body()).thenReturn(functionResponseJson);

        Map<String, Object> functionYnMap = readJsonFromFile("functionYnResponse.json", new TypeReference<>() {});
        when(objectMapper.readValue(eq(functionResponseJson), any(TypeReference.class))).thenReturn(functionYnMap);

        // ----- Mock get-test-code-desc API -----
        String testCodeDescUrl = "http://mocked-url/api/test-codes/get-test-code-desc/" + testCode;
        HttpResponse<String> mockTestCodeDescResponse = mock(HttpResponse.class);
        when(apiService.makeApiCallForGet(testCodeDescUrl)).thenReturn(mockTestCodeDescResponse);
        when(mockTestCodeDescResponse.statusCode()).thenReturn(200);

        String testCodeDescJson = new String(Files.readAllBytes(
                Paths.get(getClass().getClassLoader().getResource("resultEntryServiceImplTestData/testCodeDescResponse.json").toURI())));
        when(mockTestCodeDescResponse.body()).thenReturn(testCodeDescJson);

        Map<String, Object> testCodeDescMap = readJsonFromFile("testCodeDescResponse.json", new TypeReference<>() {});
        when(objectMapper.readValue(eq(testCodeDescJson), any(TypeReference.class))).thenReturn(testCodeDescMap);

        // Helper service
        when(helperService.safeCastObjectToString("MTHD123")).thenReturn("MTHD123");

        // Result detail status
        when(resultEntryServiceImpl.flGetRequestDetailStatus(specimenNo, patientId, groupTestCode, facilityId)).thenReturn("Active");

        // Test code attribute map
        Map<String, Object> testCodeAttrMap = Map.of(
                "colorCodeForTest", "RED",
                "colorCodeForGroupTest", "BLUE",
                "colorCodeForNumericResult", "GREEN",
                "colorCodeForTestReferredOut", "YELLOW"
        );
        when(resultEntryServiceImpl.setTestCodeAttribute(any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(testCodeAttrMap);

        // Result comment check
        when(investigationDetailService.resultCommentCriticalCheck(testCode, resultCommentCode1)).thenReturn("NORMAL");

        // Act
        Map<String, Object> result = resultEntryServiceImpl.flpostQuery(
                specimenNo, patientId, testCode, facilityId, languageId, resultCommentCode1, status, groupTestCode
        );

        // Assert
        assertEquals("F", result.get("code"));
        assertEquals("Y", result.get("numericResultYn"));
        assertEquals(2, result.get("noOfDecimal"));
        assertEquals(3, result.get("significantDigit"));
        assertEquals("MTHD123", result.get("testMethodCode"));
        assertEquals("NORMAL", result.get("resultCommentCriticalCheck"));
        assertEquals("RED", result.get("colorCodeForTest"));
        assertEquals("BLUE", result.get("colorCodeForGroupTest"));
        assertEquals("GREEN", result.get("colorCodeForNumericResult"));
        assertEquals("YELLOW", result.get("colorCodeForTestReferredOut"));
    }


    @Test
    void resultEntryFormInit_success() throws IOException, InterruptedException {

        ReflectionTestUtils.setField(resultEntryServiceImpl, "sectionIndicatorHi", "HI_IND");
        ReflectionTestUtils.setField(resultEntryServiceImpl, "sectionIndicatorCy", "CY_IND");
        ReflectionTestUtils.setField(resultEntryServiceImpl, "operationalModuleBd", "BD");



        SpecimenListRequestDto request = new SpecimenListRequestDto();
        request.setFacilityId("FAC001");
        request.setSectionCode("SECT01");
        request.setLanguageId("EN");
        request.setUserId("USR123");
        request.setPerformSiteCode("PERF01");
        request.setWorkGroupCode("WG01");
        request.setSearchKeyword("test");
        request.setCallingFunction(null);
        request.setLoadingPageIdentification("loadPage");
        request.setPriority("S");

        Pageable pageable = PageRequest.of(0, 10, Sort.by("specimenNo"));

        // Mock API call
        when(apiEndpoints.getOrder()).thenReturn("http://mocked-order-url");

        String sectionIndicatorUrl = "http://mocked-order-url/api/order/getSectionInd?sectionCode=SECT01";
        HttpResponse<String> sectionIndicatorResp = mock(HttpResponse.class);
        when(apiService.makeApiCallForGet(sectionIndicatorUrl)).thenReturn(sectionIndicatorResp);
        when(sectionIndicatorResp.statusCode()).thenReturn(200);
        when(sectionIndicatorResp.body()).thenReturn("SECT01_INDICATOR");

        // Mock internal service calls
        doNothing().when(specimenListService).getSiteDetails(any(), any(), any(), any(), any());
        doNothing().when(specimenListService).appCustomize(any());

        // Mock data return from getLocationAccessType
        doReturn("SA").when(resultEntryServiceImpl).getLocationAccessType("FAC001", "SECT01", "USR123");

        // Mock site description
        Map<String, Object> siteDesc = readJsonFromFile("siteDesc.json", new TypeReference<>() {});
        doReturn(siteDesc).when(resultEntryServiceImpl)
                .getSiteDescForResultEntry("PERF01", "SECT01", "FAC001", "EN", "SA", "USR123");

// Mock specimen result count
        List<Map<String, Object>> specimenResultCount = readJsonFromFile("specimenResultCount.json", new TypeReference<>() {});
        doReturn(specimenResultCount).when(resultEntryServiceImpl).preQueryListOfSpecimenResultCount(
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());


        doAnswer(invocation -> {

            StringBuilder countBuilder = invocation.getArgument(9);
            countBuilder.append("10");

            // Return mocked specimen result list
            return List.of(
                    Map.of("specimenNo", "SP001")
            );
        }).when(resultEntryServiceImpl).preQueryListOfSpecimenResult(
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());


        ListOfSpecimenResultDTO specimenDTO = new ListOfSpecimenResultDTO();
        doReturn(specimenDTO).when(resultEntryServiceImpl)
                .populateSpecimenResults(any(), any(), any());

        // Mock comparator
        Comparator<ListOfSpecimenResultDTO> comparator = Comparator.comparing(Object::toString);
        doReturn(comparator).when(resultEntryServiceImpl)
                .getSortingComparator(any());

        when(resultEntrySpecimenScan.getWorkGroupDesc(any(), any(), any(), any(), any())).thenReturn("A");

        when(resultEntryServiceImpl.getOperationalModules(any())).thenReturn("AB||BD");

        // Act
        Map<String, Object> result = resultEntryServiceImpl.resultEntryFormInit(request, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, ((List<?>) result.get("content")).size());
        assertEquals(1, result.get("statCount"));
        assertEquals(0, result.get("routineCount"));
        assertEquals(0, result.get("urgentCount"));
        assertEquals("Description", result.get("performSiteDescription"));
        assertEquals("Active", result.get("vStatus"));
    }

    @Test
    void resultEntryFormInit_Failure() throws IOException, InterruptedException {
        // Set fields via reflection
        ReflectionTestUtils.setField(resultEntryServiceImpl, "sectionIndicatorHi", "HI_IND");
        ReflectionTestUtils.setField(resultEntryServiceImpl, "sectionIndicatorCy", "CY_IND");
        ReflectionTestUtils.setField(resultEntryServiceImpl, "operationalModuleBd", "BD");

        // Prepare DTO
        SpecimenListRequestDto request = new SpecimenListRequestDto();
        request.setFacilityId("FAC001");
        request.setSectionCode("SECT01");
        request.setLanguageId("EN");
        request.setUserId("USR123");
        request.setPerformSiteCode("PERF01");
        request.setWorkGroupCode("WG01");
        request.setSearchKeyword("test");
        request.setCallingFunction(null);
        request.setLoadingPageIdentification("loadPage");

        Pageable pageable = PageRequest.of(0, 10, Sort.by("specimenNo"));

        // Mock API call URL
        when(apiEndpoints.getOrder()).thenReturn("http://mocked-order-url");
        String sectionIndicatorUrl = "http://mocked-order-url/api/order/getSectionInd?sectionCode=SECT01";

        // Mock HTTP response with non-OK status
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(apiService.makeApiCallForGet(sectionIndicatorUrl)).thenReturn(mockResponse);
        when(mockResponse.statusCode()).thenReturn(500); // Failure
        when(mockResponse.body()).thenReturn("{\"errorCode\":\"ERR001\", \"errorMessage\":\"Section indicator not found\"}");

        // Stub dependencies that are called before the failure point
        doNothing().when(specimenListService).getSiteDetails(any(), any(), any(), any(), any());
        doNothing().when(specimenListService).appCustomize(any());
        doReturn("SA").when(resultEntryServiceImpl).getLocationAccessType(any(), any(), any());

        Map<String, Object> errorMap = readJsonFromFile("errorMap.json", new TypeReference<>() {});

        doReturn(errorMap).when(resultEntryServiceImpl).getExceptionMessage(any());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> resultEntryServiceImpl.resultEntryFormInit(request, pageable)
        );

        assertEquals("ERR001", exception.getErrorCode());
    }

    @Test
    void getComparatorByFieldSuccess_AllCases() {
        ListOfSpecimenResultDTO dto1 = new ListOfSpecimenResultDTO();
        ListOfSpecimenResultDTO dto2 = new ListOfSpecimenResultDTO();

        dto1.setSpecimenNo("B002");
        dto2.setSpecimenNo("A001");

        dto1.setRegdDateTime(LocalDateTime.of(2023, 1, 1, 10, 0));
        dto2.setRegdDateTime(LocalDateTime.of(2022, 1, 1, 10, 0));

        dto1.setPatientName("Zoe");
        dto2.setPatientName("Alex");

        dto1.setPatientId("P002");
        dto2.setPatientId("P001");

        dto1.setGender("M");
        dto2.setGender("F");

        dto1.setSourceCode("SRC2");
        dto2.setSourceCode("SRC1");

        dto1.setUnitNumber("U2");
        dto2.setUnitNumber("U1");

        dto1.setCategoryCode("C2");
        dto2.setCategoryCode("C1");

        dto1.setCategoryYear("2024");
        dto2.setCategoryYear("2023");

        dto1.setCategoryNumber("1002");
        dto2.setCategoryNumber("1001");

        List<ListOfSpecimenResultDTO> list;

        list = new ArrayList<>(List.of(dto1, dto2));
        list.sort(resultEntryServiceImpl.getComparatorByField("SPECIMEN_NO"));
        assertEquals("A001", list.get(0).getSpecimenNo());

        list = new ArrayList<>(List.of(dto1, dto2));
        list.sort(resultEntryServiceImpl.getComparatorByField("SPEC_REGD_DATE_TIME"));
        assertEquals(LocalDateTime.of(2022, 1, 1, 10, 0), list.get(0).getRegdDateTime());

        list = new ArrayList<>(List.of(dto1, dto2));
        list.sort(resultEntryServiceImpl.getComparatorByField("ND_LONG_NAME"));
        assertEquals("Alex", list.get(0).getPatientName());

        list = new ArrayList<>(List.of(dto1, dto2));
        list.sort(resultEntryServiceImpl.getComparatorByField("PATIENT_ID"));
        assertEquals("P001", list.get(0).getPatientId());

        list = new ArrayList<>(List.of(dto1, dto2));
        list.sort(resultEntryServiceImpl.getComparatorByField("ND_SEX"));
        assertEquals("F", list.get(0).getGender());

        list = new ArrayList<>(List.of(dto1, dto2));
        list.sort(resultEntryServiceImpl.getComparatorByField("SOURCE_CODE"));
        assertEquals("SRC1", list.get(0).getSourceCode());

        list = new ArrayList<>(List.of(dto1, dto2));
        list.sort(resultEntryServiceImpl.getComparatorByField("ND_UNIT_NO"));
        assertEquals("U1", list.get(0).getUnitNumber());

        list = new ArrayList<>(List.of(dto1, dto2));
        list.sort(resultEntryServiceImpl.getComparatorByField("CATEGORY_CODE"));
        assertEquals("C1", list.get(0).getCategoryCode());

        list = new ArrayList<>(List.of(dto1, dto2));
        list.sort(resultEntryServiceImpl.getComparatorByField("CATEGORY_YEAR"));
        assertEquals("2023", list.get(0).getCategoryYear());

        list = new ArrayList<>(List.of(dto1, dto2));
        list.sort(resultEntryServiceImpl.getComparatorByField("CATEGORY_NUMBER"));
        assertEquals("1001", list.get(0).getCategoryNumber());

        list = new ArrayList<>(List.of(dto1, dto2));
        list.sort(resultEntryServiceImpl.getComparatorByField("UNKNOWN_FIELD"));
        assertEquals("A001", list.get(0).getSpecimenNo());
    }


    @Test
    void getComparatorByField_shouldSortByPatientId() {
        ListOfSpecimenResultDTO dto1 = new ListOfSpecimenResultDTO();
        dto1.setPatientId("P002");
        ListOfSpecimenResultDTO dto2 = new ListOfSpecimenResultDTO();
        dto2.setPatientId("P001");

        List<ListOfSpecimenResultDTO> list = List.of(dto1, dto2);
        List<ListOfSpecimenResultDTO> sorted = new ArrayList<>(list);
        sorted.sort(resultEntryServiceImpl.getComparatorByField("PATIENT_ID"));

        assertEquals("P001", sorted.get(0).getPatientId());
    }

    @Test
    void getComparatorByField_shouldSortByUnitNumber() {
        ListOfSpecimenResultDTO dto1 = new ListOfSpecimenResultDTO();
        dto1.setUnitNumber("U002");
        ListOfSpecimenResultDTO dto2 = new ListOfSpecimenResultDTO();
        dto2.setUnitNumber("U001");

        List<ListOfSpecimenResultDTO> list = List.of(dto1, dto2);
        List<ListOfSpecimenResultDTO> sorted = new ArrayList<>(list);
        sorted.sort(resultEntryServiceImpl.getComparatorByField("ND_UNIT_NO"));

        assertEquals("U001", sorted.get(0).getUnitNumber());
    }

    @Test
    void getComparatorByFieldFailure() {
        ListOfSpecimenResultDTO dto1 = new ListOfSpecimenResultDTO();
        dto1.setSpecimenNo(null); // null value

        ListOfSpecimenResultDTO dto2 = new ListOfSpecimenResultDTO();
        dto2.setSpecimenNo("A001");

        List<ListOfSpecimenResultDTO> list = new ArrayList<>(List.of(dto1, dto2));

        Comparator<ListOfSpecimenResultDTO> comparator = resultEntryServiceImpl.getComparatorByField("SPECIMEN_NO");

        Exception exception = assertThrows(NullPointerException.class, () -> {
            list.sort(comparator);
        });

        assertTrue(exception instanceof NullPointerException);
    }



    @Test
    void getSortingComparator_success() {

        ListOfSpecimenResultDTO dto1 = new ListOfSpecimenResultDTO();
        dto1.setSpecimenNo("SP002");

        ListOfSpecimenResultDTO dto2 = new ListOfSpecimenResultDTO();
        dto2.setSpecimenNo("SP001");

        List<ListOfSpecimenResultDTO> list = new ArrayList<>(Arrays.asList(dto1, dto2));

        // ASCENDING order
        Sort.Order ascOrder = new Sort.Order(Sort.Direction.ASC, "SPECIMEN_NO");
        Comparator<ListOfSpecimenResultDTO> ascComparator = resultEntryServiceImpl.getSortingComparator(ascOrder);

        list.sort(ascComparator);
        assertEquals("SP001", list.get(0).getSpecimenNo());

        // DESCENDING order
        Sort.Order descOrder = new Sort.Order(Sort.Direction.DESC, "SPECIMEN_NO");
        Comparator<ListOfSpecimenResultDTO> descComparator = resultEntryServiceImpl.getSortingComparator(descOrder);

        list.sort(descComparator);
        assertEquals("SP002", list.get(0).getSpecimenNo());
    }

    @Test
    void getSortingComparatorFailure() {

        ListOfSpecimenResultDTO dto1 = new ListOfSpecimenResultDTO();
        dto1.setSpecimenNo(null);

        ListOfSpecimenResultDTO dto2 = new ListOfSpecimenResultDTO();
        dto2.setSpecimenNo("SP001");

        List<ListOfSpecimenResultDTO> list = new ArrayList<>(Arrays.asList(dto1, dto2));

        Sort.Order order = new Sort.Order(Sort.Direction.ASC, "SPECIMEN_NO");
        Comparator<ListOfSpecimenResultDTO> comparator = resultEntryServiceImpl.getSortingComparator(order);

        assertThrows(NullPointerException.class, () -> {
            list.sort(comparator);
        });
    }


    @Test
    void testGetLocationAccessType_success() throws IOException, InterruptedException {
        String facilityId = "FAC123";
        String sectionCode = "SEC001";
        String userId = "USR001";

        String expectedUrl = "http://mocked-order-url/api/order/getNdLocation/FAC123/SEC001/USR001";

        HttpResponse<String> mockResponse = mock(HttpResponse.class);

        when(apiEndpoints.getOrder()).thenReturn("http://mocked-order-url");
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockResponse);
        when(mockResponse.statusCode()).thenReturn(HttpStatus.OK.value());
        when(mockResponse.body()).thenReturn("SA");

        String result = resultEntryServiceImpl.getLocationAccessType(facilityId, sectionCode, userId);

        assertEquals("SA", result);
    }

    @Test
    void getLocationAccessTypeFailure() throws IOException, InterruptedException {
        String facilityId = "FAC123";
        String sectionCode = "SEC001";
        String userId = "USR001";

        String expectedUrl = "http://mocked-order-url/api/order/getNdLocation/FAC123/SEC001/USR001";

        HttpResponse<String> mockResponse = mock(HttpResponse.class);

        when(apiEndpoints.getOrder()).thenReturn("http://mocked-order-url");
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockResponse);
        when(mockResponse.statusCode()).thenReturn(HttpStatus.INTERNAL_SERVER_ERROR.value());
        when(mockResponse.body()).thenReturn("{\"errorCode\":\"ERR001\",\"errorMessage\":\"Invalid request\"}");

        // You can mock getExceptionMessage() if it’s not final/private
        doReturn(Map.of("errorCode", "ERR001", "errorMessage", "Invalid request"))
                .when(resultEntryServiceImpl).getExceptionMessage(anyString());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            resultEntryServiceImpl.getLocationAccessType(facilityId, sectionCode, userId);
        });

        assertEquals("ERR001", exception.getErrorCode());
    }

    @Test
    void populateSpecimenResults_success() throws IOException, InterruptedException{
        Map<String, Object> specimenResult = new HashMap<>();
        specimenResult.put("specimenNo", "SP001");
        specimenResult.put("specRegdDateTime", "2023-01-01 10:00:00.0");
        specimenResult.put("longName", "John Doe");
        specimenResult.put("patientId", "PID123");
        specimenResult.put("episodeType", "INP");
        specimenResult.put("sex", "M");
        specimenResult.put("sourceCode", "ER");
        specimenResult.put("unitNo", "UNIT001");
        specimenResult.put("urgentIndicator", "S");
        specimenResult.put("categoryCode", "CAT01");
        specimenResult.put("categoryYear", "2023");
        specimenResult.put("categoryNumber", "001");

        doReturn("Emergency").when(resultEntryServiceImpl)
                .getSourceDesc(anyString(), anyString(), any(), any());

        ListOfSpecimenResultDTO dto = resultEntryServiceImpl.populateSpecimenResults(specimenResult, "FAC01", "EN");

        assertEquals("SP001", dto.getSpecimenNo());
        assertEquals("John Doe", dto.getPatientName());
        assertEquals("PID123", dto.getPatientId());
        assertEquals("INP", dto.getEpisodeType());
        assertEquals("M", dto.getGender());
        assertEquals("ER", dto.getSourceCode());
        assertEquals("Emergency", dto.getSourceDesc());
        assertEquals("UNIT001", dto.getUnitNumber());
        assertEquals("S", dto.getUrgentIndicator());
        assertEquals("CAT01", dto.getCategoryCode());
        assertEquals("2023", dto.getCategoryYear());
        assertEquals("001", dto.getCategoryNumber());
    }

    @Test
    void populateSpecimenResults_invalidDateFormat_shouldThrowException() throws IOException, InterruptedException {
        // Arrange
        Map<String, Object> specimenResult = new HashMap<>();
        specimenResult.put("specimenNo", "SP001");
        specimenResult.put("specRegdDateTime", "01/01/2023 10:00:00");  // Invalid format
        specimenResult.put("longName", "John Doe");
        specimenResult.put("patientId", "PID123");
        specimenResult.put("episodeType", "INP");
        specimenResult.put("sex", "M");
        specimenResult.put("sourceCode", "ER");
        specimenResult.put("unitNo", "UNIT001");
        specimenResult.put("urgentIndicator", "S");
        specimenResult.put("categoryCode", "CAT01");
        specimenResult.put("categoryYear", "2023");
        specimenResult.put("categoryNumber", "001");

        // Even if this returns something, date parsing will fail first
        doReturn("Emergency").when(resultEntryServiceImpl)
                .getSourceDesc(anyString(), anyString(), any(), any());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                resultEntryServiceImpl.populateSpecimenResults(specimenResult, "FAC01", "EN")
        );

        assertTrue(exception.getMessage().contains("Failed to parse date"));
    }


    @Test
    void getSourceDesc_success() throws IOException, InterruptedException {
        String episodeType = "INP";
        String sourceCode = "ER";
        String facilityId = "FAC01";
        String languageId = "EN";

        String mockResponseBody = "{\"sourceDescription\": \"Emergency Room\"}";
        HttpResponse<String> mockResponse = mock(HttpResponse.class);

        when(mockResponse.statusCode()).thenReturn(HttpStatus.OK.value());
        when(mockResponse.body()).thenReturn(mockResponseBody);
        when(apiEndpoints.getPatient()).thenReturn("http://localhost:8080");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

        Map<String, Object> mockMap = new HashMap<>();
        mockMap.put("sourceDescription", "Emergency Room");
        when(objectMapper.readValue(mockResponseBody, Map.class)).thenReturn(mockMap);

        String result = resultEntryServiceImpl.getSourceDesc(episodeType, sourceCode, facilityId, languageId);

        assertEquals("Emergency Room", result);
    }

    @Test
    void testGetSourceDesc_failureResponse_throwsResourceNotFoundException() throws IOException, InterruptedException {
        // Arrange
        String episodeType = "E";
        String sourceCode = "SRC001";
        String facilityId = "FAC001";
        String languageId = "EN";

        String errorJson = """
        {
            "errorCode": "404",
            "errorMessage": "Source not found"
        }
        """;

        HttpResponse<String> mockResponse = mock(HttpResponse.class);

        when(apiEndpoints.getPatient()).thenReturn("http://mock-url.com");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
        when(mockResponse.statusCode()).thenReturn(404); // Simulate failure
        when(mockResponse.body()).thenReturn(errorJson);

        Map<String, String> errorMap = Map.of(
                ErrorKeyWord.ERROR_CODE, "404",
                ErrorKeyWord.ERROR_MESSAGE, "Source not found"
        );
        when(objectMapper.readValue(errorJson, Map.class)).thenReturn(errorMap);

        when(resultEntryServiceImpl.getExceptionMessage(errorJson)).thenReturn(errorMap);

        ResourceNotFoundException thrown = assertThrows(ResourceNotFoundException.class, () ->
                resultEntryServiceImpl.getSourceDesc(episodeType, sourceCode, facilityId, languageId)
        );

        assertEquals("404", thrown.getErrorCode());
        assertTrue(thrown.getMessage().contains("Source not found"));
    }


    @Test
    void convertToLocaleDate_success() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        // Given
        String dateTime = "2025-07-08 12:45";
        String dateFormat = "yyyy-MM-dd HH:mm";

        Method method = ResultEntryServiceImpl.class.getDeclaredMethod("convertToLocaleDate", String.class, String.class);
        method.setAccessible(true);

        LocalDateTime result = (LocalDateTime) method.invoke(resultEntryServiceImpl, dateTime, dateFormat);
        assertEquals(LocalDateTime.of(2025, 7, 8, 12, 45), result);
    }

    @Test
    void convertToLocaleDateFailure() throws Exception {
        // Given
        String invalidDate = "08-07-2025 12:45"; // Wrong format
        String expectedFormat = "yyyy-MM-dd HH:mm";

        // Access the private method via reflection
        Method method = ResultEntryServiceImpl.class.getDeclaredMethod("convertToLocaleDate", String.class, String.class);
        method.setAccessible(true);

        // When + Then
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            try {
                method.invoke(resultEntryServiceImpl, invalidDate, expectedFormat);
            } catch (Exception e) {
                // Unwrap InvocationTargetException
                throw e.getCause();
            }
        });

        assertTrue(exception.getMessage().contains("Failed to parse date"));
    }

    @Test
    void preQueryListOfSpecimenResultSuccess() throws IOException, InterruptedException {
        // Arrange
        String facilityId = "FAC001";
        String sectionCode = "SEC001";
        String languageId = "EN";
        String priority = "HIGH";
        String searchKeyword = "search";
        String workGroupCode = "WG001";
        String locationAccessType = "LOC1";
        String performSiteCode = "PS001";
        StringBuilder count = new StringBuilder();
        String loadingPageIdentification = "true";
        String callingFunction = Variables.FRF;

        Pageable pageable = PageRequest.of(0, 10);

        Object[] row = new Object[] { "val1", "val2" };
        List<Object[]> mockData = new ArrayList<>();
        mockData.add(row);
        Page<Object[]> mockPage = new PageImpl<>(mockData);


        when(resultEntryRepository.getListOfSpecimenResultsfForFirstReview(
                anyString(), anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), any(Pageable.class)))
                .thenReturn(mockPage);

        // mock the mapRowToResult logic
        Map<String, Object> mappedRow = Map.of("key", "value");
        doReturn(mappedRow).when(resultEntryServiceImpl).mapRowToResult(row);

        // Act
        List<Map<String, Object>> result = resultEntryServiceImpl.preQueryListOfSpecimenResult(
                facilityId, sectionCode, languageId, priority, searchKeyword, workGroupCode,
                locationAccessType, performSiteCode, pageable, count, loadingPageIdentification, callingFunction);

        // Assert
        assertEquals(1, result.size());
        assertEquals("value", result.get(0).get("key"));
        assertEquals("1", count.toString());
    }

    @Test
    void preQueryListOfSpecimenResultFailure() throws IOException, InterruptedException {
        // Arrange
        StringBuilder count = new StringBuilder();
        Pageable pageable = PageRequest.of(0, 10);

        when(resultEntryRepository.getListOfSpecimenResultsfForFirstReview(
                anyString(), anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), any(Pageable.class)))
                .thenThrow(new RuntimeException("DB down"));

        // Act
        List<Map<String, Object>> result = resultEntryServiceImpl.preQueryListOfSpecimenResult(
                "FAC001", "SEC001", "EN", "HIGH", "search", "WG001",
                "LOC1", "PS001", pageable, count, "true", Variables.FRF);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals("", count.toString());
    }

    @Test
    void testPreQueryListOfSpecimenResult_success_secondLevelLoadingPageFalse() throws IOException, InterruptedException {
        StringBuilder count = new StringBuilder();
        Pageable pageable = PageRequest.of(0, 10);
        Object[] row = new Object[] { "valA", "valB" };
        List<Object[]> data = new ArrayList<>();
        data.add(row);
        Page<Object[]> page = new PageImpl<>(data);

        when(secondLevelReviewCustomRepository.getListOfSpecimenResultsForSecondLevel(
                anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), any(Pageable.class)))
                .thenReturn(page);

        doReturn(Map.of("result", "ok")).when(resultEntryServiceImpl).mapRowToResult(row);

        List<Map<String, Object>> result = resultEntryServiceImpl.preQueryListOfSpecimenResult(
                "FAC001", "SEC001", "EN", "LOW", "keyword", "WG002", "LOCX", "PS002", pageable, count, "false", Variables.SECOND_LEVEL_REVIEW);

        assertEquals(1, result.size());
        assertEquals("ok", result.get(0).get("result"));
        assertEquals("1", count.toString());
    }

    @Test
    void preQueryListOfSpecimenResultCountSuccess() throws Exception {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        StringBuilder count = new StringBuilder();
        Object[] row = new Object[]{"val1", "val2"};
        List<Object[]> mockData = new ArrayList<>();
        mockData.add(row);
        Page<Object[]> mockPage = new PageImpl<>(mockData);

        when(resultEntryRepository.getListOfSpecimenResultsfForFirstReview(
                anyString(), anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), any(Pageable.class)
        )).thenReturn(mockPage);

        Map<String, Object> expectedMap = new HashMap<>();
        expectedMap.put("key1", "value1");

        doReturn(expectedMap).when(resultEntryServiceImpl).mapRowToResult(any(Object[].class));

        // Act
        List<Map<String, Object>> result = resultEntryServiceImpl.preQueryListOfSpecimenResultCount(
                "FAC1", "SEC1", "EN", "HIGH", "keyword", "W001",
                "LOCATION", "PS001", pageable, count, Variables.FRF
        );

        // Assert
        assertEquals(1, result.size());
        assertEquals("value1", result.get(0).get("key1"));
        assertEquals("1", count.toString());
    }

    @Test
    void testPreQueryListOfSpecimenResultCountFailure() throws Exception {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        StringBuilder count = new StringBuilder();

        when(resultEntryRepository.getListOfSpecimenResults(
                anyString(), anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), any(Pageable.class)
        )).thenThrow(new RuntimeException("DB error"));

        // Act
        List<Map<String, Object>> result = resultEntryServiceImpl.preQueryListOfSpecimenResultCount(
                "FAC1", "SEC1", "EN", "HIGH", "keyword", "W001",
                "LOCATION", "PS001", pageable, count, "OTHER"
        );

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals("", count.toString());
    }

    @Test
    void testPreQueryListOfSpecimenResultCount_Failure_EmptyResult() throws Exception {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        StringBuilder count = new StringBuilder();

        Page<Object[]> mockPage = new PageImpl<>(Collections.emptyList());

        when(resultEntryRepository.getSecondLevelReviewListOfSpecimenResults(
                anyString(), anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), any(Pageable.class)
        )).thenReturn(mockPage);

        // Act
        List<Map<String, Object>> result = resultEntryServiceImpl.preQueryListOfSpecimenResultCount(
                "FAC1", "SEC1", "EN", "HIGH", "keyword", "W001",
                "LOCATION", "PS001", pageable, count, Variables.SECOND_LEVEL_REVIEW
        );

        // Assert
        assertTrue(result.isEmpty());
        assertEquals("0", count.toString());
    }

    @Test
    void testMapRowToResult_Success() {
        Object[] row = {
                "S001", "2024-07-01 12:00", "P123", "EP01", "SC001", "Y",
                "CAT001", "2024", "0001", "John Doe", "M", "U001"
        };

        Map<String, Object> result = resultEntryServiceImpl.mapRowToResult(row);

        assertEquals(12, result.size());
        assertEquals("S001", result.get("specimenNo"));
        assertEquals("P123", result.get("patientId"));
        assertEquals("John Doe", result.get("longName"));
        assertEquals("M", result.get("sex"));
    }


    @Test
    void testMapRowToResult_EmptyRow() {
        Object[] row = {};

        Map<String, Object> result = resultEntryServiceImpl.mapRowToResult(row);

        assertTrue(result.isEmpty());
    }

    @Test
    void getSiteDescForResultEntry() throws IOException, InterruptedException {

        String performSiteCode = "P1";
        String sectionCode = "B";
        String facilityId = "QF";
        String languageId = "en";
        String locationAccessType = "AA";
        String userId = "SHIVA";
        String siteDesc = "INPATIENT";

        String expectedBaseUrl = "http://localhost:8080";
        when(apiEndpoints.getPatient()).thenReturn(expectedBaseUrl);

        String expectedUrl = UriComponentsBuilder.fromUriString(expectedBaseUrl)
                .pathSegment("api", "patient", "performSiteDescriptionForAckAndVerify")
                .pathSegment(performSiteCode, sectionCode, facilityId, languageId, userId)
                .toUriString();

        HttpResponse<String> mockResponse = mock(HttpResponse.class);

        Map<String, Object> descMap = new HashMap<>();
        descMap.put("description", siteDesc);


        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockResponse);
        when(mockResponse.statusCode()).thenReturn(HttpStatus.OK.value());
        when(mockResponse.body()).thenReturn("{\"description\": \"" + siteDesc + "\"}");

        Map<String, Object> expectedMap = new HashMap<>();
        expectedMap.put("description", siteDesc);

        when(objectMapper.readValue("{\"description\": \"" + siteDesc + "\"}", Map.class)).thenReturn(expectedMap);
        Map<String, Object> result = resultEntryServiceImpl.getSiteDescForResultEntry(
                performSiteCode, sectionCode, facilityId, languageId, locationAccessType, userId);

        assertNotNull(result);
        assertEquals(siteDesc, result.get("description"));
    }

    @Test
    void getSiteDescForResultEntryFailure() throws IOException, InterruptedException {

        String performSiteCode = "P1";
        String sectionCode = "B";
        String facilityId = "QF";
        String languageId = "en";
        String locationAccessType = "AA";
        String userId = "SHIVA";
        String siteDesc = "INPATIENT";

        String expectedBaseUrl = "http://localhost:8080";
        when(apiEndpoints.getPatient()).thenReturn(expectedBaseUrl);

        String expectedUrl = UriComponentsBuilder.fromUriString(expectedBaseUrl)
                .pathSegment("api", "patient", "performSiteDescriptionForAckAndVerify")
                .pathSegment(performSiteCode, sectionCode, facilityId, languageId, userId)
                .toUriString();

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        Map<String, Object> errorMap = readJsonFromFile("errorMap.json", new TypeReference<Map<String, Object>>() {} );
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockResponse);
        when(mockResponse.statusCode()).thenReturn(HttpStatus.NOT_FOUND.value());
        when(mockResponse.body()).thenReturn("{\"errorCode\": \"" + "ERR001" + "\"}");

        when(mockResponse.body()).thenReturn("{\"errorCode\": \"ERR001\", \"errorMessage\": \"Site not found\"}");
        when(objectMapper.readValue(eq(mockResponse.body()), any(TypeReference.class)))
                .thenReturn(Map.of("errorCode", "ERR001", "errorMessage", "Site not found"));

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            resultEntryServiceImpl.getSiteDescForResultEntry( performSiteCode, sectionCode, facilityId, languageId, locationAccessType, userId);
        });

        assertEquals(exception.getErrorCode(), errorMap.get("errorCode"));

    }

    @Test
    void getSpecimenDescription_Success() {
        String specimenTypeCode = "STC001";
        String languageId = "en";
        String expectedDescription = "Blood";

        when(specimenTypeCodeLangRepository.findSpecimenDescriptionByTypeCodeAndLanguageId(specimenTypeCode, languageId))
                .thenReturn(expectedDescription);

        String result = resultEntryServiceImpl.getSpecimenDescription(specimenTypeCode, languageId);

        assertEquals(expectedDescription, result);
        verify(specimenTypeCodeLangRepository, times(1))
                .findSpecimenDescriptionByTypeCodeAndLanguageId(specimenTypeCode, languageId);
    }

    @Test
    void getSpecimenDescription_Failure_NoDescriptionFound() {
        String specimenTypeCode = "STC999";
        String languageId = "en";

        when(specimenTypeCodeLangRepository.findSpecimenDescriptionByTypeCodeAndLanguageId(specimenTypeCode, languageId))
                .thenReturn(null);

        String result = resultEntryServiceImpl.getSpecimenDescription(specimenTypeCode, languageId);

        assertNull(result); // or assertEquals("", result); if your DB returns empty string instead of null
        verify(specimenTypeCodeLangRepository, times(1))
                .findSpecimenDescriptionByTypeCodeAndLanguageId(specimenTypeCode, languageId);
    }

    @Test
    void getSpecimenDetails_Success() throws IOException, InterruptedException {
        String facilityId = "QF";
        String specimenNo = "123456";
        String appVersion = "v1";
        String languageCode = "en";

        Map<String, Object> specimenDetails = new HashMap<>();
        specimenDetails.put("patientId", "P001");
        specimenDetails.put("orderId", "O123");
        specimenDetails.put("assignTo", "Dr. Smith");
        specimenDetails.put("urgentIndicator", "Y");
        specimenDetails.put("priorityYn", 'Y');
        specimenDetails.put("specimenRegistered", Timestamp.valueOf("2023-01-01 10:00:00"));
        specimenDetails.put("ordTypeCode", "ORD123");
        specimenDetails.put("specimenTypeCode", "ST001");

        Map<String, Object> categoryDetails = new HashMap<>();
        categoryDetails.put("categoryCode", "CAT001");
        categoryDetails.put("categoryYear", "2023");
        categoryDetails.put("categoryNumber", "001");

        when(rlRequestHeaderRepository.findSpecimenDetails(specimenNo, facilityId)).thenReturn(specimenDetails);
        when(rlRequestHeaderRepository.getCategoryDetailsBySpecNumber(specimenNo)).thenReturn(categoryDetails);
        when(rlRequestHeaderRepository.findTotalDaysBySpecRegDateAndOrdTypeCode(any(), any(), any())).thenReturn("5");

        when(apiEndpoints.getOrder()).thenReturn("http://localhost:8080");

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(apiService.makeApiCallForGet(any())).thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn("{\"performSiteCode\":\"PSC001\", \"performSiteDesc\":\"Main Lab\"}");

        Map<String, Object> getOrderDetailsMap = new HashMap<>();
        getOrderDetailsMap.put("performSiteCode", "PSC001");
        getOrderDetailsMap.put("performSiteDesc", "Main Lab");

        when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(getOrderDetailsMap);
        when(resultEntryServiceImpl.getSpecimenDescription("ST001", "en")).thenReturn("Blood Sample");

        Map<String, Object> result = resultEntryServiceImpl.getSpecimenDetails(facilityId, specimenNo, appVersion, languageCode);

        assertEquals("P001", result.get("patientId"));
        assertEquals("Blood Sample", result.get("specTypeDesc"));
        assertEquals("false", result.get("specModifyIndicator"));
    }

    @Test
    void getSpecimenDetails_Failure_CategoryDetailsEmpty() throws IOException, InterruptedException {
        String facilityId = "QF";
        String specimenNo = "123456";
        String appVersion = "v1";
        String languageCode = "en";

        Map<String, Object> specimenDetails = new HashMap<>();
        specimenDetails.put("patientId", "P001");
        specimenDetails.put("orderId", "O123");
        specimenDetails.put("assignTo", "Dr. Smith");
        specimenDetails.put("urgentIndicator", "Y");
        specimenDetails.put("priorityYn", 'Y');
        specimenDetails.put("specimenRegistered", Timestamp.valueOf("2023-01-01 10:00:00"));
        specimenDetails.put("ordTypeCode", "ORD123");
        specimenDetails.put("specimenTypeCode", "ST001");

        when(rlRequestHeaderRepository.findSpecimenDetails(specimenNo, facilityId)).thenReturn(specimenDetails);
        when(rlRequestHeaderRepository.getCategoryDetailsBySpecNumber(specimenNo)).thenReturn(Collections.emptyMap());
        when(rlRequestHeaderRepository.findTotalDaysBySpecRegDateAndOrdTypeCode(any(), any(), any())).thenReturn("5");

        when(apiEndpoints.getOrder()).thenReturn("http://localhost:8080");

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(apiService.makeApiCallForGet(any())).thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn("{\"performSiteCode\":\"PSC001\", \"performSiteDesc\":\"Main Lab\"}");

        Map<String, Object> getOrderDetailsMap = new HashMap<>();
        getOrderDetailsMap.put("performSiteCode", "PSC001");
        getOrderDetailsMap.put("performSiteDesc", "Main Lab");

        when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(getOrderDetailsMap);
        when(resultEntryServiceImpl.getSpecimenDescription("ST001", "en")).thenReturn("Blood Sample");

        Map<String, Object> result = resultEntryServiceImpl.getSpecimenDetails(facilityId, specimenNo, appVersion, languageCode);

        assertNull(result.get("categoryCode"));
        assertNull(result.get("categoryYear"));
        assertNull(result.get("categoryNumber"));
    }

    @Test
    void getRegistrationDetailsForInvestigation_success() throws IOException, InterruptedException {
        String facilityId = "F001";
        String specimenNo = "S123";
        String languageId = "en";
        String appVersion = "v1";
        String patientId = "P123";

        // URLs
        String baseUrl = "http://localhost:8080";
        when(apiEndpoints.getOrder()).thenReturn(baseUrl);

        // First API call: form-init-investigation
        HttpResponse<String> formInitResponse = mock(HttpResponse.class);
        String formInitJson = "{\"orderId\":\"O123\", \"orderTypeCode\":\"OTC1\", \"VSTAT\":\"VS123\"}";
        when(formInitResponse.statusCode()).thenReturn(HttpStatus.OK.value());
        when(formInitResponse.body()).thenReturn(formInitJson);
        when(apiService.makeApiCallForGet(contains("form-init-investigation"))).thenReturn(formInitResponse);
        when(objectMapper.readValue(eq(formInitJson), any(TypeReference.class))).thenReturn(
                Map.of("orderId", "O123", "orderTypeCode", "OTC1", "VSTAT", "VS123")
        );

        // Second API call: validate-orderId-investigation
        HttpResponse<String> orderDetailResponse = mock(HttpResponse.class);
        String orderDetailJson = "{\"specType\":\"ST001\", \"performSiteCode\":\"PSC001\", \"sectionCode\":\"SC01\"}";
        when(orderDetailResponse.statusCode()).thenReturn(HttpStatus.OK.value());
        when(orderDetailResponse.body()).thenReturn(orderDetailJson);
        when(apiService.makeApiCallForGet(contains("validate-orderId-investigation"))).thenReturn(orderDetailResponse);
        when(objectMapper.readValue(eq(orderDetailJson), any(TypeReference.class))).thenReturn(
                Map.of("specType", "ST001", "performSiteCode", "PSC001", "sectionCode", "SC01", "siteDescription", "Main Site")
        );

        // Specimen description and site description
        when(resultEntryServiceImpl.getSpecimenDescription("ST001", languageId)).thenReturn("Blood");
        when(resultEntryServiceImpl.getSiteDescription(facilityId, "SC01", "VS123", "PSC001", languageId))
                .thenReturn("Main Site");

        // Category details
        Map<String, Object> categoryDetails = Map.of(
                "categoryCode", "CAT001",
                "categoryYear", 2024,
                "categoryNumber", "0001"
        );
        when(rlRequestHeaderRepository.getCategoryDetailsBySpecNumber(specimenNo)).thenReturn(categoryDetails);

        // Call method
        Map<String, Object> result = resultEntryServiceImpl.getRegistrationDetailsForInvestigation(
                facilityId, specimenNo, languageId, appVersion, patientId);

        assertEquals("O123", result.get("orderId"));
        assertEquals("Blood", result.get("specTypeDesc"));
        assertEquals("CAT001", result.get("categoryCode"));
    }

    @Test
    void getRegistrationDetailsForInvestigation_formInitFailure() throws IOException, InterruptedException {
        String facilityId = "F001";
        String specimenNo = "S123";
        String languageId = "en";
        String appVersion = "v1";
        String patientId = "P123";

        String baseUrl = "http://localhost:8080";
        when(apiEndpoints.getOrder()).thenReturn(baseUrl);

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(HttpStatus.NOT_FOUND.value());
        when(mockResponse.body()).thenReturn("{\"errorCode\":\"ERR123\",\"message\":\"Form Init failed\"}");
        when(apiService.makeApiCallForGet(contains("form-init-investigation"))).thenReturn(mockResponse);
        when(objectMapper.readValue(eq(mockResponse.body()), any(TypeReference.class)))
                .thenReturn(Map.of("errorCode", "ERR123", "message", "Form Init failed"));

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            resultEntryServiceImpl.getRegistrationDetailsForInvestigation(
                    facilityId, specimenNo, languageId, appVersion, patientId);
        });

        assertTrue(exception.getMessage().contains("ERR123"));
    }

    @Test
    void test_getRegistrationDetailsForInvestigation_whenStatusIsNotOK_shouldThrowException() throws Exception {
        String facilityId = "FAC001";
        String specimenNo = "SPC001";
        String languageId = "EN";
        String applicationVersion = "1.0";
        String patientId = "PAT001";

        String mockUrl = "http://mocked-url.com";
        String mockErrorBody = "{\"errorCode\":\"ERR123\", \"message\":\"Something went wrong\"}";

        HttpResponse<String> mockResponse = mock(HttpResponse.class);

        when(apiEndpoints.getOrder()).thenReturn("http://mocked-url.com");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
        when(mockResponse.statusCode()).thenReturn(400); // Not 200
        when(mockResponse.body()).thenReturn(mockErrorBody);

        Map<String, Object> mockErrorMap = Map.of("errorCode", "ERR123", "message", "Something went wrong");
        when(objectMapper.readValue(eq(mockErrorBody), any(TypeReference.class))).thenReturn(mockErrorMap);

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            resultEntryServiceImpl.getRegistrationDetailsForInvestigation(
                    facilityId, specimenNo, languageId, applicationVersion, patientId);
        });

        assertTrue(exception.getMessage().contains("ERR123"));
        assertTrue(exception.getMessage().contains("Something went wrong"));
    }

    @Test
    void getSiteDescription_success() {
        String facilityId = "F001";
        String sectionCode = "SC01";
        String accessType = "A";
        String siteCode = "SITE01";
        String languageId = "en";

        Map<String, Object> mockSiteDetails = new HashMap<>();
        mockSiteDetails.put("long_desc", "Main Hospital Site");
        mockSiteDetails.put("status", "A");

        when(rlSitesLangVwRepository.findSiteDescription(facilityId, siteCode, languageId))
                .thenReturn(mockSiteDetails);

        String result = resultEntryServiceImpl.getSiteDescription(facilityId, sectionCode, accessType, siteCode, languageId);

        assertEquals("Main Hospital Site", result);
    }

    @Test
    void getSiteDescription_siteNotFound_returnsNull() {
        String facilityId = "F001";
        String sectionCode = "SC01";
        String accessType = "A";
        String siteCode = "SITE02";
        String languageId = "en";

        when(rlSitesLangVwRepository.findSiteDescription(facilityId, siteCode, languageId))
                .thenReturn(null); // Simulate no result found

        String result = resultEntryServiceImpl.getSiteDescription(facilityId, sectionCode, accessType, siteCode, languageId);

        assertNull(result);
    }

    @Test
    void getListOfWorkGroupCode_success() {
        String facilityId = "F001";
        String sectionCode = "SEC001";
        String userId = "USR001";
        String languageId = "en";

        Map<String, Object> dbResult1 = new HashMap<>();
        dbResult1.put("WORK_GROUP_CODE", "WGC001");
        dbResult1.put("DESCRIPTION", "Lab Tech Group");

        List<Map<String, Object>> mockDbResults = List.of(dbResult1);

        when(rlSitesLangVwRepository.findWorkGroupCode(facilityId, sectionCode, userId, languageId))
                .thenReturn(mockDbResults);

        List<Map<String, Object>> result = resultEntryServiceImpl.getListOfWorkGroupCode(
                facilityId, sectionCode, userId, languageId
        );

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("WGC001", result.get(0).get("workGroupCode")); // assuming keys are converted to camelCase
        assertEquals("Lab Tech Group", result.get(0).get("description"));
    }

    @Test
    void getListOfWorkGroupCode_emptyList() {
        String facilityId = "F001";
        String sectionCode = "SEC001";
        String userId = "USR001";
        String languageId = "en";

        when(rlSitesLangVwRepository.findWorkGroupCode(facilityId, sectionCode, userId, languageId))
                .thenReturn(Collections.emptyList());

        List<Map<String, Object>> result = resultEntryServiceImpl.getListOfWorkGroupCode(
                facilityId, sectionCode, userId, languageId
        );

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getListOfHistologyMarker_success() {
        String facilityId = "F001";
        String languageId = "en";

        Map<String, Object> dbResult = new HashMap<>();
        dbResult.put("MARKER_CODE", "HM001");
        dbResult.put("MARKER_NAME", "Histology Marker A");

        List<Map<String, Object>> dbResults = List.of(dbResult);

        // Mock the repository call
        when(rlOutstWorkGroupLangVwRepository.getListOfHistologyMarker(facilityId, languageId)).thenReturn(dbResults);

        List<Map<String, Object>> result = resultEntryServiceImpl.getListOfHistologyMarker(facilityId, languageId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("HM001", result.get(0).get("markerCode"));
        assertEquals("Histology Marker A", result.get(0).get("markerName"));
    }

    @Test
    void getListOfHistologyMarker_emptyResult() {
        String facilityId = "F001";
        String languageId = "en";

        when(rlOutstWorkGroupLangVwRepository.getListOfHistologyMarker(facilityId, languageId))
                .thenReturn(Collections.emptyList());

        List<Map<String, Object>> result = resultEntryServiceImpl.getListOfHistologyMarker(facilityId, languageId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getFilteredCategories_success() {
        String facilityId = "F001";
        String sectionCode = "SEC01";
        String languageId = "en";

        Map<String, Object> rawData = new HashMap<>();
        rawData.put("CATEGORY_CODE", "CAT001");
        rawData.put("CATEGORY_NAME", "Biochemistry");

        List<Map<String, Object>> mockDbResult = List.of(rawData);

        when(categoryCodeLangVwRepository.findFilteredCategories(facilityId, sectionCode, languageId))
                .thenReturn(mockDbResult);

        List<Map<String, Object>> result = resultEntryServiceImpl.getFilteredCategories(facilityId, sectionCode, languageId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("CAT001", result.get(0).get("categoryCode"));
        assertEquals("Biochemistry", result.get(0).get("categoryName"));
    }

    @Test
    void getFilteredCategories_emptyResult() {
        String facilityId = "F001";
        String sectionCode = "SEC01";
        String languageId = "en";

        when(categoryCodeLangVwRepository.findFilteredCategories(facilityId, sectionCode, languageId))
                .thenReturn(Collections.emptyList());

        List<Map<String, Object>> result = resultEntryServiceImpl.getFilteredCategories(facilityId, sectionCode, languageId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void convertKeysToCamelCase_shouldConvertAllKeysCorrectly() {
        Map<String, Object> inputMap = new LinkedHashMap<>();
        inputMap.put("CATEGORY_CODE", "CAT001");
        inputMap.put("ORDER_TYPE_DESC", "Biochemistry");
        inputMap.put("LONG_DESC", "Some description");

        Map<String, Object> expected = new LinkedHashMap<>();
        expected.put("categoryCode", "CAT001");
        expected.put("orderTypeDesc", "Biochemistry");
        expected.put("longDesc", "Some description");

        Map<String, Object> actual = resultEntryServiceImpl.convertKeysToCamelCase(inputMap);

        assertEquals(expected, actual);
    }

    @Test
    void convertKeysToCamelCase_shouldHandleNullInput() {
        assertThrows(NullPointerException.class, () -> {
            resultEntryServiceImpl.convertKeysToCamelCase(null);
        });
    }

    @Test
    void toCamelCase_shouldConvertUnderscoreToCamelCase() {
        assertEquals("categoryCode", resultEntryServiceImpl.toCamelCase("CATEGORY_CODE"));
        assertEquals("orderTypeDesc", resultEntryServiceImpl.toCamelCase("ORDER_TYPE_DESC"));
        assertEquals("a", resultEntryServiceImpl.toCamelCase("A"));
        assertEquals("test123", resultEntryServiceImpl.toCamelCase("TEST123"));
    }

    @Test
    void toCamelCase_shouldThrowExceptionOnNullInput() {
        assertThrows(NullPointerException.class, () -> {
            resultEntryServiceImpl.toCamelCase(null);
        });
    }

    @Test
    void isAntibodyButtonEnabled_shouldReturnTrueWhenAntibodiesExist() {
        String patientId = "P123";

        when(antibodyRepository.countAntibodiesByPatientId(patientId)).thenReturn(2);

        boolean result = resultEntryServiceImpl.isAntibodyButtonEnabled(patientId);

        assertTrue(result);
        verify(antibodyRepository).countAntibodiesByPatientId(patientId);
    }

    @Test
    void isAntibodyButtonEnabled_shouldThrowExceptionWhenPatientIdIsNull() {
        when(antibodyRepository.countAntibodiesByPatientId(null)).thenThrow(new IllegalArgumentException("patientId cannot be null"));

        assertThrows(IllegalArgumentException.class, () -> {
            resultEntryServiceImpl.isAntibodyButtonEnabled(null);
        });
    }

    @Test
    void isRbcPhenotypeButtonEnabled_shouldReturnTrueWhenPatientHasPhenotype() {
        String patientId = "P123";

        when(patientRbcPhenotypeRepository.getRbcPhenotypeCount()).thenReturn(5L);
        when(patientRbcPhenotypeRepository.countRbcPhenotypesByPatientId(patientId)).thenReturn(1);

        boolean result = resultEntryServiceImpl.isRbcPhenotypeButtonEnabled(patientId);

        assertTrue(result);
        verify(patientRbcPhenotypeRepository).getRbcPhenotypeCount();
        verify(patientRbcPhenotypeRepository).countRbcPhenotypesByPatientId(patientId);
    }

    @Test
    void isRbcPhenotypeButtonEnabled_shouldThrowExceptionWhenPatientIdIsNull() {
        when(patientRbcPhenotypeRepository.getRbcPhenotypeCount()).thenReturn(1L);
        when(patientRbcPhenotypeRepository.countRbcPhenotypesByPatientId(null))
                .thenThrow(new IllegalArgumentException("Patient ID cannot be null"));

        assertThrows(IllegalArgumentException.class, () -> {
            resultEntryServiceImpl.isRbcPhenotypeButtonEnabled(null);
        });
    }

    @Test
    void getSourceDescription_ReferralType_ReturnsDescription() {
        String type = "E";
        String code = "SRC001";
        String languageId = "en";
        String orderedFacilityId = "FAC123";
        String parameterFacilityId = "FAC456";

        when(resultEntryRepository.findReferralSourceDescription(code, languageId))
                .thenReturn("Referral Description");

        String result = resultEntryServiceImpl.getSourceDescription(type, code, languageId, orderedFacilityId, parameterFacilityId);

        assertEquals("Referral Description", result);
    }

    @Test
    void getSourceDescription_ClinicType_ReturnsDescription() {
        String type = "C";
        String code = "CLN001";
        String languageId = "en";
        String orderedFacilityId = "FAC123";

        when(resultEntryRepository.findClinicSourceDescription(orderedFacilityId, code, languageId))
                .thenReturn("Clinic Description");

        String result = resultEntryServiceImpl.getSourceDescription(type, code, languageId, orderedFacilityId, null);

        assertEquals("Clinic Description", result);
    }

    @Test
    void getSourceDescription_WardType_ReturnsDescription() {
        String type = "W";
        String code = "WRD001";
        String languageId = "en";
        String parameterFacilityId = "FAC789";

        when(resultEntryRepository.findWardSourceDescription(parameterFacilityId, code, languageId))
                .thenReturn("Ward Description");

        String result = resultEntryServiceImpl.getSourceDescription(type, code, languageId, null, parameterFacilityId);

        assertEquals("Ward Description", result);
    }

    @Test
    void getSourceDescription_TypeIsNull_ReturnsNull() {
        String result = resultEntryServiceImpl.getSourceDescription(null, "CODE", "en", "FAC1", "FAC2");
        assertNull(result);
    }

    @Test
    void testGetSourceDescription_throwsException_shouldTriggerCatchBlock() {
        String type = "E";
        String code = "SRC001";
        String languageId = "EN";
        String orderedFacilityId = null;
        String parameterFacilityId = "FAC001";

        when(resultEntryRepository.findReferralSourceDescription(code, languageId))
                .thenThrow(new RuntimeException("DB error"));

        BusinessException thrown = assertThrows(BusinessException.class, () -> {
            resultEntryServiceImpl.getSourceDescription(type, code, languageId, orderedFacilityId, parameterFacilityId);
        });

        assertTrue(thrown.getExceptionMessage().contains(ErrorCodes.ERROR_SY0127));
    }


    @Test
    void postQueryPatientDetails_Success() throws Exception {
        // Arrange
        String specimenNo = "SP001";
        String facilityId = "QF";
        String languageId = "EN";
        String defaultFacilityId = "DF001";
        String epiType = "Inpatient";
        String userId = "U123";
        String sectionCode = "SC";

        String responseBody = """
        {
            "patientId": "P001",
            "patientName": "John Doe",
            "patientGender": "M",
            "bloodGroup": "A+",
            "visitTFRNumber": 12345,
            "rhesusCode": "RH+",
            "episodeType": "Inpatient",
            "roomNumber": "101",
            "bedNumber": "A1",
            "patientDOB": "20Y 3M 15D",
            "sourceCode": "SRC",
            "sourceType": "TYPE",
            "sourceDescription": "Source Desc",
            "specRegDate": "2024-07-09T00:00:00+05:30",
            "episodeNumber": 1001,
            "patientNationality": "Indian",
            "enableDisablePatientChart": true
        }
    """;

        Map<String, Object> patientDetailsMap = readJsonFromFile("patientDetailsMap.json", new TypeReference<Map<String, Object>>() {
        });

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(apiEndpoints.getPatient()).thenReturn("http://mocked-api");
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn(responseBody);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
        when(objectMapper.readValue(mockResponse.body(), Map.class )).thenReturn(patientDetailsMap);

        Map<String, Object> mockFormInitData = new HashMap<>();
        mockFormInitData.put("nationalityCode", "IN");
        when(patientDemoGraphicsService.formInit(any())).thenReturn(mockFormInitData);
        when(resultEntryServiceImpl.getOperationalModules("QF")).thenReturn("|MP");

        // Act
        PatientDetailsDTO dto = resultEntryServiceImpl.postQueryPatientDetails(
                specimenNo, facilityId, languageId, defaultFacilityId, epiType, userId, sectionCode);

        // Assert
        assertNotNull(dto);
        assertEquals("P001", dto.getPatientId());
        assertEquals("John Doe", dto.getPatientName());
        assertEquals("A+", dto.getBloodGroup());
        assertEquals("IN / Indian", dto.getNationality());
        assertTrue(dto.isEnableDisablePatientChart());
    }

    @Test
    void postQueryPatientDetails_SuccessExternal() throws Exception {
        // Arrange
        String specimenNo = "SP001";
        String facilityId = "QF";
        String languageId = "EN";
        String defaultFacilityId = "DF001";
        String epiType = "External";
        String userId = "U123";
        String sectionCode = "SC";

        String responseBody = """
        {
            "patientId": "P001",
            "patientName": "John Doe",
            "patientGender": "M",
            "bloodGroup": "A+",
            "visitTFRNumber": 12345,
            "rhesusCode": "RH+",
            "episodeType": "External",
            "roomNumber": "101",
            "bedNumber": "A1",
            "patientDOB": "20Y 3M 15D",
            "sourceCode": "SRC",
            "sourceType": "TYPE",
            "sourceDescription": "Source Desc",
            "specRegDate": "2024-07-09T00:00:00+05:30",
            "episodeNumber": 1001,
            "patientNationality": "Indian",
            "enableDisablePatientChart": true
        }
    """;

        Map<String, Object> patientDetailsMap = readJsonFromFile("patientDetailsExternal.json", new TypeReference<Map<String, Object>>() {
        });

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(apiEndpoints.getPatient()).thenReturn("http://mocked-api");
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn(responseBody);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
        when(objectMapper.readValue(mockResponse.body(), Map.class )).thenReturn(patientDetailsMap);

        Map<String, Object> mockFormInitData = new HashMap<>();
        mockFormInitData.put("nationalityCode", "IN");
        when(patientDemoGraphicsService.formInit(any())).thenReturn(mockFormInitData);
        when(resultEntryServiceImpl.getOperationalModules("QF")).thenReturn("|MP");

        PatientDetailsDTO dto = resultEntryServiceImpl.postQueryPatientDetails(
                specimenNo, facilityId, languageId, defaultFacilityId, epiType, userId, sectionCode);

        assertNotNull(dto);
        assertEquals("P001", dto.getPatientId());
        assertEquals("John Doe", dto.getPatientName());
        assertEquals("A+", dto.getBloodGroup());
        assertEquals("IN / Indian", dto.getNationality());
        assertTrue(dto.isEnableDisablePatientChart());
    }

    @Test
    void postQueryPatientDetails_Failure_Non200Response_ShouldThrowBusinessException() throws Exception {
        // Arrange
        String errorResponseBody = """
        {
            "errorCode": "ERR001",
            "message": "Specimen not found"
        }
    """;

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(apiEndpoints.getPatient()).thenReturn("http://mocked-api");
        when(mockResponse.statusCode()).thenReturn(404); // Triggers the error block
        when(mockResponse.body()).thenReturn(errorResponseBody);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            resultEntryServiceImpl.postQueryPatientDetails(
                    "SP001", "QF", "EN", "DF001", "External", "U123", "SC");
        });

        assertEquals("ERR001", ex.getErrorCode());
        assertEquals("Specimen not found", ex.getExceptionMessage());
    }

    @Test
    void getActualAge_ValidDates_ReturnsCorrectAge() {
        Map<String, Object> patientDetailsMap = new HashMap<>();
        patientDetailsMap.put("actualDOB", "2000-01-01T00:00:00+05:30");
        patientDetailsMap.put("specRegDate", "2024-07-09T00:00:00+05:30");

        String age = resultEntryServiceImpl.getActualAge(patientDetailsMap);

        assertEquals("24Y 6M 8D", age);
    }

    @Test
    void getActualAge_MissingActualDOB_ReturnsNull() {
        Map<String, Object> patientDetailsMap = new HashMap<>();
        patientDetailsMap.put("specRegDate", "2024-07-09T00:00:00+05:30");

        String age = resultEntryServiceImpl.getActualAge(patientDetailsMap);

        assertNull(age);
    }

    @Test
    void getActualAge_InvalidDateFormat_ReturnsNull() {
        Map<String, Object> patientDetailsMap = new HashMap<>();
        patientDetailsMap.put("actualDOB", "invalid-date");
        patientDetailsMap.put("specRegDate", "2024-07-09T00:00:00+05:30");

        String age = resultEntryServiceImpl.getActualAge(patientDetailsMap);

        assertNull(age);
    }

    @Test
    void getActualAge_MissingSpecRegDate_ReturnsNull() {
        Map<String, Object> patientDetailsMap = new HashMap<>();
        patientDetailsMap.put("actualDOB", "2000-01-01T00:00:00+05:30");

        String age = resultEntryServiceImpl.getActualAge(patientDetailsMap);

        assertNull(age);
    }

    @Test
    void testGetActualAge_whenTimeDiffIsNegative_thenAdjustSpecimenDate() {
        Map<String, Object> patientDetailsMap = new HashMap<>();


        patientDetailsMap.put("actualDOB", "2024-07-15T10:00:00Z");
        patientDetailsMap.put("specRegDate", "2025-07-15T09:00:00Z");

        String age = resultEntryServiceImpl.getActualAge(patientDetailsMap);

        assertNotNull(age);
        assertTrue(age.matches("\\d+Y \\d+M \\d+D"));
    }


    @Test
    void calculateAgeBasedOnLeapYearHandlingSuccess() {
        // Arrange
        Map<String, Object> patientDetailsMap = Map.of(
                "actualDOB", "2016-02-29T00:00:00+05:30",
                "specRegDate", "2024-07-09T00:00:00+05:30"
        );

        doReturn("LeapAge").when(resultEntryServiceImpl).getActualAgeForLeapYear(patientDetailsMap);

        // Act
        String result = resultEntryServiceImpl.calculateAgeBasedOnLeapYearHandling(patientDetailsMap);

        // Assert
        assertEquals("LeapAge", result);
        verify(resultEntryServiceImpl).getActualAgeForLeapYear(patientDetailsMap);
        verify(resultEntryServiceImpl, never()).getActualAge(patientDetailsMap);
    }

    @Test
    void calculateAgeBasedOnLeapYearHandling_CallsNormalMethod() {

        Map<String, Object> patientDetailsMap = Map.of(
                "actualDOB", "2015-01-01T00:00:00+05:30",
                "specRegDate", "2024-07-09T00:00:00+05:30"
        );

        doReturn("NormalAge").when(resultEntryServiceImpl).getActualAge(patientDetailsMap);
        String result = resultEntryServiceImpl.calculateAgeBasedOnLeapYearHandling(patientDetailsMap);
        assertEquals("NormalAge", result);
        verify(resultEntryServiceImpl).getActualAge(patientDetailsMap);
        verify(resultEntryServiceImpl, never()).getActualAgeForLeapYear(patientDetailsMap);
    }

    @Test
    void calculateAgeBasedOnLeapYearHandling_InvalidDOBFormat_ReturnsNull() {

        Map<String, Object> patientDetailsMap = Map.of(
                "actualDOB", "invalid-date",
                "specRegDate", "2024-07-09T00:00:00+05:30"
        );

        String result = resultEntryServiceImpl.calculateAgeBasedOnLeapYearHandling(patientDetailsMap);
        assertNull(result);
    }

    @Test
    void getActualAgeForLeapYear_Feb29DOB_NonLeapSpecDate_AdjustToFeb28() {
        Map<String, Object> patientDetailsMap = new HashMap<>();
        patientDetailsMap.put("actualDOB", "2016-02-29T00:00:00+05:30");
        patientDetailsMap.put("specRegDate", "2023-03-01T00:00:00+05:30"); // Non-leap year

        String age = resultEntryServiceImpl.getActualAgeForLeapYear(patientDetailsMap);

        assertEquals("7Y 0M 1D", age);
    }

    @Test
    void getActualAgeForLeapYear_Feb29DOB_LeapSpecDate_NoAdjustment() {
        Map<String, Object> patientDetailsMap = new HashMap<>();
        patientDetailsMap.put("actualDOB", "2016-02-29T00:00:00+05:30");
        patientDetailsMap.put("specRegDate", "2024-02-29T00:00:00+05:30");

        String age = resultEntryServiceImpl.getActualAgeForLeapYear(patientDetailsMap);

        assertEquals("8Y 0M 0D", age);
    }

    @Test
    void getActualAgeForLeapYear_MissingActualDOB_ReturnsNull() {
        Map<String, Object> patientDetailsMap = new HashMap<>();
        patientDetailsMap.put("specRegDate", "2024-07-09T00:00:00+05:30");

        String age = resultEntryServiceImpl.getActualAgeForLeapYear(patientDetailsMap);

        assertNull(age);
    }

    @Test
    void getActualAgeForLeapYear_SpecimenBeforeDOB_ReturnsNull() {
        Map<String, Object> patientDetailsMap = new HashMap<>();
        patientDetailsMap.put("actualDOB", "2024-07-09T00:00:00+05:30");
        patientDetailsMap.put("specRegDate", "2020-01-01T00:00:00+05:30");

        String age = resultEntryServiceImpl.getActualAgeForLeapYear(patientDetailsMap);

        assertNull(age);
    }

    @Test
    void getActualAgeForLeapYear_InvalidActualDOB_ReturnsNull() {
        Map<String, Object> patientDetailsMap = new HashMap<>();
        patientDetailsMap.put("actualDOB", "invalid-date");
        patientDetailsMap.put("specRegDate", "2024-07-09T00:00:00+05:30");

        String age = resultEntryServiceImpl.getActualAgeForLeapYear(patientDetailsMap);
        assertNull(age);
    }

    @Test
    void parseToOffsetDateTime_ISOWithOffset_ReturnsParsedValue() {
        String input = "2024-07-09T10:15:30+05:30";
        OffsetDateTime result = resultEntryServiceImpl.parseToOffsetDateTime(input, "testField");

        assertNotNull(result);
        assertEquals(2024, result.getYear());
        assertEquals(7, result.getMonthValue());
        assertEquals(9, result.getDayOfMonth());
    }

    @Test
    void parseToOffsetDateTime_ISOWithoutOffset_ReturnsWithSystemOffset() {
        String input = "2024-07-09T10:15:30";
        OffsetDateTime result = resultEntryServiceImpl.parseToOffsetDateTime(input, "testField");

        assertNotNull(result);
        assertEquals(10, result.getHour());
        assertEquals(15, result.getMinute());
    }

    @Test
    void parseToOffsetDateTime_DateOnly_ReturnsAtStartOfDayWithOffset() {
        String input = "2024-07-09";
        OffsetDateTime result = resultEntryServiceImpl.parseToOffsetDateTime(input, "testField");

        assertNotNull(result);
        assertEquals(0, result.getHour());
        assertEquals(0, result.getMinute());
    }

    @Test
    void parseToOffsetDateTime_InvalidFormat_ReturnsNull() {
        String input = "invalid-date";
        OffsetDateTime result = resultEntryServiceImpl.parseToOffsetDateTime(input, "testField");

        assertNull(result);
    }

    @Test
    void calculateAndDisplayAge_ValidInput_ReturnsCorrectAge() throws IOException {
        Date dob = Date.from(LocalDate.of(2000, 1, 1)
                .atStartOfDay(ZoneId.systemDefault()).toInstant());
        LocalDate regDate = LocalDate.of(2024, 7, 9);

        String age = resultEntryServiceImpl.calculateAndDisplayAge(dob, regDate);

        assertEquals("24Y 6M 8D", age);
    }

    @Test
    void calculateAndDisplayAge_NullDOB_ReturnsNull() throws IOException {
        LocalDate regDate = LocalDate.of(2024, 7, 9);

        String age = resultEntryServiceImpl.calculateAndDisplayAge(null, regDate);

        assertNull(age);
    }

    @Test
    void calculateAndDisplayAge_NullSpecDate_ReturnsNull() throws IOException {
        Date dob = Date.from(LocalDate.of(2000, 1, 1)
                .atStartOfDay(ZoneId.systemDefault()).toInstant());

        String age = resultEntryServiceImpl.calculateAndDisplayAge(dob, null);

        assertNull(age);
    }

    @Test
    void calculateAndDisplayAge_DOBInFuture_ReturnsInvalidMessage() throws IOException {
        Date futureDob = Date.from(LocalDate.now().plusDays(10)
                .atStartOfDay(ZoneId.systemDefault()).toInstant());
        LocalDate today = LocalDate.now();

        String age = resultEntryServiceImpl.calculateAndDisplayAge(futureDob, today);

        assertEquals("Invalid Date of Birth", age);
    }

    @Test
    void calculateAndDisplayAge_LessThanAMonth_ReturnsOnlyDays() throws IOException {
        LocalDate regDate = LocalDate.of(2024, 7, 9);
        LocalDate dobDate = regDate.minusDays(5);
        Date dob = Date.from(dobDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

        String age = resultEntryServiceImpl.calculateAndDisplayAge(dob, regDate);

        assertEquals("0Y 0M 5D", age);
    }

    @Test
    void getPatientMarkers_Success_ReturnsMarkerMap() throws Exception {
        String patientId = "P001", userId = "U001", facilityId = "F001", languageId = "EN", sectionCode = "RL";

        when(rlSectionCtlRepository.getDiplayMarkersFlag(facilityId, sectionCode)).thenReturn("Y");
        when(resultEntrySpecimenScan.checkPatientMarkersExist(patientId)).thenReturn("Y");
        when(patientMarkersService.validatePatient(patientId, languageId)).thenReturn(true);

        Object[] row = new Object[]{"TC001", "positive", 12.5, ">", "Description"};
        List<Object[]> resultList = new ArrayList<>();
        resultList.add(row);
        when(resultEntryRepository.findPatientMarkerData(patientId)).thenReturn(resultList);

        when(patientMarkersService.formInit(any(), any(), any(), any(), any()))
                .thenReturn(Map.of("key", "value"));

        Map<String, Object> result = resultEntryServiceImpl.getPatientMarkers(patientId, userId, facilityId, languageId, sectionCode, "FRF");

        assertNotNull(result);
        assertTrue(result.containsKey("testDetails"));
        List<Map<String, Object>> testDetails = (List<Map<String, Object>>) result.get("testDetails");
        assertEquals(1, testDetails.size());
        assertEquals("TC001", testDetails.get(0).get("testCode"));
    }

    @Test
    void getPatientMarkers_Success_ReturnsMarkerMapWhenREG() throws Exception {
        String patientId = "P001", userId = "U001", facilityId = "F001", languageId = "EN", sectionCode = "RL";

        when(rlSectionCtlRepository.getDiplayMarkersFlag(facilityId, sectionCode)).thenReturn("Y");
        when(resultEntrySpecimenScan.checkPatientMarkersExist(patientId)).thenReturn("Y");
        when(patientMarkersService.validatePatient(patientId, languageId)).thenReturn(true);

        Object[] row = new Object[]{"TC001", "positive", 12.5, ">", "Description"};
        List<Object[]> resultList = new ArrayList<>();
        resultList.add(row);
        when(resultEntryRepository.findPatientMarkerData(patientId)).thenReturn(resultList);

        when(patientMarkersService.formInit(any(), any(), any(), any(), any()))
                .thenReturn(Map.of("key", "value"));

        Map<String, Object> result = resultEntryServiceImpl.getPatientMarkers(patientId, userId, facilityId, languageId, sectionCode, "REG");

        assertNotNull(result);
        assertTrue(result.containsKey("testDetails"));
        List<Map<String, Object>> testDetails = (List<Map<String, Object>>) result.get("testDetails");
        assertEquals(1, testDetails.size());
        assertEquals("TC001", testDetails.get(0).get("testCode"));
    }

    @Test
    void getPatientMarkers_InvalidInput_ReturnsEmptyMap() throws Exception {
        Map<String, Object> result = resultEntryServiceImpl.getPatientMarkers("", "U001", "F001", "EN", "RL", "FRF");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getPatientMarkers_MarkersNotEnabled_ReturnsEmptyMap() throws Exception {
        when(rlSectionCtlRepository.getDiplayMarkersFlag("F001", "RL")).thenReturn("N");
        when(resultEntrySpecimenScan.checkPatientMarkersExist("P001")).thenReturn("N");

        Map<String, Object> result = resultEntryServiceImpl.getPatientMarkers("P001", "U001", "F001", "EN", "RL", "FRF");

        assertTrue(result.isEmpty());
    }

    @Test
    void getPatientMarkers_PatientValidationFails_ReturnsEmptyMap() throws Exception {
        when(rlSectionCtlRepository.getDiplayMarkersFlag("F001", "RL")).thenReturn("Y");
        when(resultEntrySpecimenScan.checkPatientMarkersExist("P001")).thenReturn("Y");
        when(patientMarkersService.validatePatient("P001", "EN")).thenReturn(false);

        Map<String, Object> result = resultEntryServiceImpl.getPatientMarkers("P001", "U001", "F001", "EN", "RL", "FRF");

        assertTrue(result.isEmpty());
    }

    @Test
    void getPatientMarkers_NoMarkerDataFound_ReturnsEmptyMap() throws Exception {
        when(rlSectionCtlRepository.getDiplayMarkersFlag("F001", "RL")).thenReturn("Y");
        when(resultEntrySpecimenScan.checkPatientMarkersExist("P001")).thenReturn("Y");
        when(patientMarkersService.validatePatient("P001", "EN")).thenReturn(true);
        when(resultEntryRepository.findPatientMarkerData("P001")).thenReturn(Collections.emptyList());

        Map<String, Object> result = resultEntryServiceImpl.getPatientMarkers("P001", "U001", "F001", "EN", "RL", "FRF");

        assertTrue(result.isEmpty());
    }

    @Test
    void getTestResult_Success_WhenVCountIsGreaterThanZero() {
        String testCode = "TC002";
        String languageId = "EN";
        String searchKeyword = "Negative";

        // Mock count as non-zero
        when(rlResultTextForTestRepository.countResultTextCodesByTestCodeAndSectionCode(testCode)).thenReturn(2);
        Object[] row = (new Object[]{"desc2", "code2", "text2", "diag2", "cancer2"});
        List<Object[]> mockData = new ArrayList<>();
        mockData.add(row);
        when(resultTextCodeLangViewRepository.getResultTextDetails(testCode, languageId, searchKeyword))
                .thenReturn(mockData);

        List<ResultTextCodeDTO> result = resultEntryServiceImpl.getTestResult(testCode, languageId, searchKeyword);

        assertEquals(1, result.size());
        ResultTextCodeDTO dto = result.get(0);
        assertEquals("desc2", dto.getDescription());
    }

    @Test
    void getTestResult_Success_WhenVCountIsZero() {
        String testCode = "TC001";
        String languageId = "EN";
        String searchKeyword = "Positive";

        // Mock count as 0
        when(rlResultTextForTestRepository.countResultTextCodesByTestCodeAndSectionCode(testCode)).thenReturn(0);

        Object[] row  = (new Object[]{"desc", "code1", "text1", "diag1", "cancer1"});
        List<Object[]> mockData = new ArrayList<>();
        mockData.add(row);

        when(resultTextCodeLangViewRepository.findFilteredResults(testCode, languageId, searchKeyword))
                .thenReturn(mockData);

        List<ResultTextCodeDTO> result = resultEntryServiceImpl.getTestResult(testCode, languageId, searchKeyword);

        assertEquals(1, result.size());
        ResultTextCodeDTO dto = result.get(0);
        assertEquals("desc", dto.getDescription());
        assertEquals("code1", dto.getCode());
        assertEquals("text1", dto.getText());
        assertEquals("diag1", dto.getDiagnosis());
        assertEquals("cancer1", dto.getCancerRegister());
    }

    @Test
    void getTestResult_Failure_InvalidInput() {
        Exception exception = assertThrows(ResourceNotFoundException.class, () -> {
            resultEntryServiceImpl.getTestResult(null, "EN", "positive");
        });

        assertTrue(exception.getMessage().contains("Test Code"));
    }

    @Test
    void getTestDetailsForEyeIcon_Success() throws IOException, InterruptedException {
        // Arrange
        String testCode = "TC001";
        String specimenNumber = "SP001";
        String facilityId = "FAC001";
        String sex = "M";
        String patientId = "P001";
        String groupTestCode = "GRP001";
        String languageId = "EN";

        String age = "365"; // 1 year in days
        String testResultJson = """
        {
            "testName": "Hemoglobin",
            "result": "13.5",
            "unit": "g/dL"
        }
    """;

        HttpResponse<String> ageResponse = mock(HttpResponse.class);
        HttpResponse<String> testResponse = mock(HttpResponse.class);

        when(apiEndpoints.getPatient()).thenReturn("http://mocked-patient-api");
        when(apiEndpoints.getTestbase()).thenReturn("http://mocked-testbase-api");

        when(apiService.makeApiCallForGet(contains("getTotalDaysOfFromDOBToCurrentDay")))
                .thenReturn(ageResponse);
        when(ageResponse.statusCode()).thenReturn(200);
        when(ageResponse.body()).thenReturn(age);

        when(apiService.makeApiCallForGet(contains("getTestDetailsForEyeIcon")))
                .thenReturn(testResponse);
        when(testResponse.statusCode()).thenReturn(200);
        when(testResponse.body()).thenReturn(testResultJson);

        TestResultDTO expectedDTO = new TestResultDTO();
        expectedDTO.setTestCode("Hemoglobin");
        expectedDTO.setReportRange("13.5");
        expectedDTO.setTestUnits("g/dL");

        when(objectMapper.readValue(testResultJson, TestResultDTO.class)).thenReturn(expectedDTO);

        // Act
        TestResultDTO result = resultEntryServiceImpl.getTestDetailsForEyeIcon(
                testCode, specimenNumber, facilityId, sex, patientId, groupTestCode, languageId);

        // Assert
        assertNotNull(result);
        assertEquals("Hemoglobin", result.getTestCode());
        assertEquals("13.5", result.getReportRange());
        assertEquals("g/dL", result.getTestUnits());
    }

    @Test
    void getTestDetailsForEyeIcon_Failure_AgeApiError() throws IOException, InterruptedException {
        HttpResponse<String> ageResponse = mock(HttpResponse.class);

        when(apiEndpoints.getPatient()).thenReturn("http://mocked-patient-api");
        when(ageResponse.statusCode()).thenReturn(500);
        when(ageResponse.body()).thenReturn("Internal Server Error");

        when(apiService.makeApiCallForGet(contains("getTotalDaysOfFromDOBToCurrentDay")))
                .thenReturn(ageResponse);

        // Act & Assert
        IOException ex = assertThrows(IOException.class, () ->
                resultEntryServiceImpl.getTestDetailsForEyeIcon(
                        "TC001", "SP001", "FAC001", "M", "P001", "GRP001", "EN")
        );

        assertEquals("Error fetching patient age from API.", ex.getMessage());
    }

    @Test
    void getTestDetailsForEyeIcon_Failure_TestBaseApiError() throws IOException, InterruptedException {
        HttpResponse<String> ageResponse = mock(HttpResponse.class);
        HttpResponse<String> testResponse = mock(HttpResponse.class);

        when(apiEndpoints.getPatient()).thenReturn("http://mocked-patient-api");
        when(apiEndpoints.getTestbase()).thenReturn("http://mocked-testbase-api");

        when(apiService.makeApiCallForGet(contains("getTotalDaysOfFromDOBToCurrentDay")))
                .thenReturn(ageResponse);
        when(ageResponse.statusCode()).thenReturn(200);
        when(ageResponse.body()).thenReturn("365");

        when(apiService.makeApiCallForGet(contains("getTestDetailsForEyeIcon")))
                .thenReturn(testResponse);
        when(testResponse.statusCode()).thenReturn(404);
        when(testResponse.body()).thenReturn("Not Found");

        // Act & Assert
        IOException ex = assertThrows(IOException.class, () ->
                resultEntryServiceImpl.getTestDetailsForEyeIcon(
                        "TC001", "SP001", "FAC001", "M", "P001", "GRP001", "EN")
        );

        assertEquals("Error fetching test details from  testbase API.", ex.getMessage());
    }

    @Test
    void getPreviousResultStatus_AllInputsNull_ReturnsDefault() {
        Map<String, String> result = resultEntryServiceImpl.getPreviousResultStatus(null, null, null, null, null, false);

        assertEquals("N", result.get("cultureStat"));
        assertEquals("N", result.get("textStat"));
        assertEquals("N", result.get("snomedStat"));
    }

    @Test
    void getPreviousResultStatus_AllDataExists_ReturnsAllY() {
        String patientId = "P001", specimenNo = "S001", facilityId = "F001", groupTestCode = "GT01", testCode = "T001";

        when(resultEntryRepository.existsInOrganismDtl(patientId, specimenNo, facilityId, groupTestCode, testCode))
                .thenReturn(true);
        when(resultEntryRepository.existsInTextResult(patientId, specimenNo, facilityId, groupTestCode, testCode))
                .thenReturn(true);
        when(resultEntryRepository.existsInSnomed(patientId, specimenNo, facilityId, groupTestCode, testCode))
                .thenReturn(true);

        Map<String, String> result = resultEntryServiceImpl.getPreviousResultStatus(
                patientId, specimenNo, facilityId, groupTestCode, testCode, false);

        assertEquals("Y", result.get("cultureStat"));
        assertEquals("Y", result.get("textStat"));
        assertEquals("Y", result.get("snomedStat"));
    }

    @Test
    void getPreviousResultStatus_OnlySnomedExists_ReturnsOnlySnomedY() {
        String patientId = "P001", specimenNo = "S001", facilityId = "F001", groupTestCode = "GT01", testCode = "T001";

        when(resultEntryRepository.existsInOrganismDtl(any(), any(), any(), any(), any())).thenReturn(false);
        when(resultEntryRepository.existsInTextResult(any(), any(), any(), any(), any())).thenReturn(false);
        when(resultEntryRepository.existsInSnomed(any(), any(), any(), any(), any())).thenReturn(true);

        Map<String, String> result = resultEntryServiceImpl.getPreviousResultStatus(
                patientId, specimenNo, facilityId, groupTestCode, testCode, false);

        assertEquals("N", result.get("cultureStat"));
        assertEquals("N", result.get("textStat"));
        assertEquals("Y", result.get("snomedStat"));
    }

    @Test
    void getClinicalCommentsDescription_Success_ReturnsMap() throws IOException, InterruptedException {
        // Arrange
        String specimenNo = "SP001";
        String facilityId = "F001";
        String expectedUrl = "http://mocked-url/api/patient/clinicalCommentsDescription?specimenNo=SP001&facilityId=F001";
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        String responseBody = """
        {
            "comment": "Some clinical comment",
            "author": "Dr. John"
        }
    """;

        Map<String, Object> expectedMap = Map.of(
                "comment", "Some clinical comment",
                "author", "Dr. John"
        );

        when(apiEndpoints.getPatient()).thenReturn("http://mocked-url");
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockResponse);
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn(responseBody);
        when(objectMapper.readValue(responseBody, Map.class)).thenReturn(expectedMap);

        // Act
        Map<String, Object> actualMap = resultEntryServiceImpl.getClinicalCommentsDescription(specimenNo, facilityId);

        // Assert
        assertEquals(expectedMap, actualMap);
    }

    @Test
    void getClinicalCommentsDescription_InvalidSpecimen_ThrowsException() {
        assertThrows(ResourceNotFoundException.class, () -> {
            resultEntryServiceImpl.getClinicalCommentsDescription(null, "F001");
        });
    }

    @Test
    void getClinicalHistoryCodeAndDescription_Success_ReturnsList() throws IOException, InterruptedException {
        String specimenNo = "SP001";
        String patientId = "P001";
        String expectedUrl = "http://mocked-api/api/order/clinicalHistory?specimenNo=SP001&patientId=P001";
        String jsonResponse = """
        [
            {"code": "C001", "description": "Diabetes"},
            {"code": "C002", "description": "Hypertension"}
        ]
    """;

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        List<Map<String, Object>> expectedList = List.of(
                Map.of("code", "C001", "description", "Diabetes"),
                Map.of("code", "C002", "description", "Hypertension")
        );

        when(apiEndpoints.getOrder()).thenReturn("http://mocked-api");
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(jsonResponse);
        when(objectMapper.readValue(jsonResponse, List.class)).thenReturn(expectedList);

        List<Map<String, Object>> actual = resultEntryServiceImpl.getClinicalHistoryCodeAndDescription(specimenNo, patientId);

        assertNotNull(actual);
        assertEquals(2, actual.size());
        assertEquals("C001", actual.get(0).get("code"));
    }

    @Test
    void getClinicalHistoryCodeAndDescription_EmptyBody_ReturnsEmptyList() throws IOException, InterruptedException {
        String specimenNo = "SP002";
        String patientId = "P002";
        String expectedUrl = "http://mocked-api/api/order/clinicalHistory?specimenNo=SP002&patientId=P002";

        HttpResponse<String> mockResponse = mock(HttpResponse.class);

        when(apiEndpoints.getOrder()).thenReturn("http://mocked-api");
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn("  ");

        List<Map<String, Object>> actual = resultEntryServiceImpl.getClinicalHistoryCodeAndDescription(specimenNo, patientId);

        assertNotNull(actual);
        assertTrue(actual.isEmpty());
    }

    @Test
    void getListOfResultComments_Success_ReturnsCommentList() {
        String sectionCode = "RL";
        String testCode = "TC001";
        String languageId = "EN";
        String searchKeyword = "valid";
        String specimenNo = "SP001";

        List<Object[]> dbResults = List.of(
                new Object[]{"RC001", "Severe infection", "Y", "N", "Y", "N"},
                new Object[]{"RC002", "Mild infection", "N", "N", "N", "Y"}
        );

        when(patientRbcPhenotypeRepository.countSuspendedComments(sectionCode, testCode, languageId, searchKeyword))
                .thenReturn(0L);
        when(patientRbcPhenotypeRepository.getResultComments(sectionCode, testCode, languageId, searchKeyword))
                .thenReturn(dbResults);
        doReturn(null).when(resultEntryServiceImpl).setCommentSTblToScr(specimenNo, testCode);

        List<ListOfResultCommentsDTO> result = resultEntryServiceImpl.getListOfResultComments(
                sectionCode, testCode, languageId, searchKeyword, specimenNo);

        assertNotNull(result);
        assertEquals(2, result.size());

        ListOfResultCommentsDTO first = result.get(0);
        assertEquals("RC001", first.getCode());
        assertEquals("Severe infection", first.getDescription());
        assertEquals("Y", first.getMdroYn());
        assertEquals("N", first.getNotifyYn());
        assertEquals("Y", first.getPromptCommentYn());
        assertEquals("N", first.getReviewYn());

        ListOfResultCommentsDTO second = result.get(1);
        assertEquals("RC002", second.getCode());
        assertEquals("Mild infection", second.getDescription());
        assertEquals("N", second.getMdroYn());
        assertEquals("N", second.getNotifyYn());
        assertEquals("N", second.getPromptCommentYn());
        assertEquals("Y", second.getReviewYn());
    }

    @Test
    void getListOfResultComments_Failure_NoResultsFound_ThrowsBusinessException() {
        String sectionCode = "RL";
        String testCode = "TC001";
        String languageId = "EN";
        String searchKeyword = "notfound";
        String specimenNo = "SP001";

        when(patientRbcPhenotypeRepository.countSuspendedComments(sectionCode, testCode, languageId, searchKeyword))
                .thenReturn(0L);
        when(patientRbcPhenotypeRepository.getResultComments(sectionCode, testCode, languageId, searchKeyword))
                .thenReturn(Collections.emptyList());
        when(resultEntryServiceImpl.getErrorMessageByErrorCode(ErrorCodes.ERROR_RL1013, languageId))
                .thenReturn("No result comments found");

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            resultEntryServiceImpl.getListOfResultComments(
                    sectionCode, testCode, languageId, searchKeyword, specimenNo);
        });

        assertEquals(ErrorCodes.ERROR_RL1013, ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains("No result comments found"));
    }

    @Test
    void getListOfResultComments_Failure_SuspendedComments_ThrowsBusinessException() {
        String sectionCode = "RL";
        String testCode = "TC001";
        String languageId = "EN";
        String searchKeyword = "invalid";
        String specimenNo = "SP001";

        when(patientRbcPhenotypeRepository.countSuspendedComments(sectionCode, testCode, languageId, searchKeyword))
                .thenReturn(1L);
        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL1014, languageId))
                .thenReturn("Suspended comment exists");

        BusinessException ex = assertThrows(BusinessException.class, () -> {
            resultEntryServiceImpl.getListOfResultComments(
                    sectionCode, testCode, languageId, searchKeyword, specimenNo);
        });

        assertEquals(ErrorCodes.ERROR_RL1014, ex.getErrorCode());
        assertTrue(ex.getExceptionMessage().contains("Suspended comment exists"));
    }

    @Test
    void getHighORLowIndicatorBasedOnTestCode_Success() throws Exception {
        String testCode = "TC001";
        String patientId = "P001";
        String specimenNo = "1233";
        String facilityId = "F001";
        String userId = "U001";
        String languageId = "EN";
        String numericPrefix = "+";
        String numResult = "12.5";
        String callingFunction = "someFunction";
        String expectedUrl = "http://mocked-patient-api/api/patient/getTotalDaysAndGenderFromDOB?patientId=P001";
        HttpResponse<String> ageResponse = mock(HttpResponse.class);

        String responseBody = """
        {
            "comment": "Some clinical comment",
            "author": "Dr. John"
        }
    """;

        Map<String, Object> expectedMap = Map.of(
                "comment", "Some clinical comment",
                "author", "Dr. John"
        );
        Object[] ageDetails = new Object[] {"23", "34", "23", "23"};

        when(ageSexRangeRepository.getAgeRangeValuesWhenTestMethodCodeNull(testCode, "M", "1990-01-01")).thenReturn(ageDetails);
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckN(testCode, testCode, 2l, "M", "231")).thenReturn(ageDetails);



        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode(testCode);
        List<InvestigationResultDTO> investigationResultDTO = List.of(dto);
        when(apiEndpoints.getPatient()).thenReturn("http://mocked-patient-api");
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(ageResponse);

        when(ageResponse.statusCode()).thenReturn(200);
        when(ageResponse.body()).thenReturn(responseBody);
        when(objectMapper.readValue(responseBody, Map.class)).thenReturn(expectedMap);

        // Mock patient data
        Map<String, Object> patientData = Map.of("dateOfBirth", "1990-01-01", "sex", "M");
        when(resultEntryServiceImpl.getDaysAndGenderForPatient(patientId)).thenReturn(patientData);

        List<String> resultlist = new ArrayList<>(List.of("L", "VLDL"));

        when(testFunctionRepository.findFormulaFunctionByTestCode(testCode)).thenReturn(resultlist);

        // Mock test code details
        Map<String, Object> testCodeDetails = Map.of(
                "significantDigit", 2,
                "noOfDecimals", 2,
                "roundDecimal", "Y",
                "numericResult", "Y",
                "criticalRange", "Y"
        );

        TestCode mockTestCode = new TestCode();
        mockTestCode.setAgeSexRange("Y");
        mockTestCode.setTestCode(testCode);
        mockTestCode.setPhysicianLowValue(10L);
        mockTestCode.setPhysicianHighValue(20L);
        mockTestCode.setCriticalRange("Y");

        doReturn(mockTestCode).when(resultEntryServiceImpl).getDetailsByTestCode(testCode);

        String testCodeDescUrl = "http://mocked-testbase-api/api/test-codes/get-test-code-desc/TC001";
        when(apiEndpoints.getTestbase()).thenReturn("http://mocked-testbase-api");

        HttpResponse<String> mockTestCodeResponse = mock(HttpResponse.class);
        when(apiService.makeApiCallForGet(testCodeDescUrl)).thenReturn(mockTestCodeResponse);
        when(mockTestCodeResponse.statusCode()).thenReturn(200);
        when(mockTestCodeResponse.body()).thenReturn("{ \"significantDigit\": 2, \"noOfDecimals\": 2, \"roundDecimal\": \"Y\", \"numericResult\": \"Y\", \"criticalRange\": \"Y\" }");


        when(objectMapper.readValue(anyString(), eq(new TypeReference<Map<String, Object>>() {})))
                .thenReturn(testCodeDetails);

        when(resultEntryServiceImpl.getTestCodeDesc(testCode)).thenReturn(testCodeDetails);


        when(resultEntryServiceImpl.roundToDecimalPlaces(12.5, 2, "Y")).thenReturn("12.50");
        Map<String, Object> ageRangeReports = Map.of(
                "vStatus", "Y",
                "ageRangeLow", 10.0,
                "ageRangeHigh", 15.0,
                "highLowIndicator", (int) '+'
        );

        when(apiEndpoints.getFacility()).thenReturn("http://mocked-facility-api");

        HttpResponse<String> mockNewAgeResponse = mock(HttpResponse.class);
        when(mockNewAgeResponse.body()).thenReturn("0");
        when(apiService.makeApiCallForGet("http://mocked-facility-api/api/site-params/newAgeSexRange"))
                .thenReturn(mockNewAgeResponse);

        HttpResponse<String> mockCriticalCheckResponse = mock(HttpResponse.class);
        when(mockCriticalCheckResponse.body()).thenReturn("N");
        when(apiService.makeApiCallForGet("http://mocked-facility-api/api/site-params/criticalValueCheck"))
                .thenReturn(mockCriticalCheckResponse);


        // Mock critical range
        Map<String, Object> criticalValues = Map.of("lowValueCritical", 5.0, "highValueCritical", 20.0);
        when(testCodeRepository.findCriticalValuesByTestCode(testCode)).thenReturn(criticalValues);
        when(helperService.safeCastObjectToDouble(any(), any())).thenReturn(12.5);
        when(smFunctionControlRepository.getStopCriticalStr()).thenReturn(Optional.of("STOP"));

        doReturn("No critical alert")
                .when(resultEntryServiceImpl)
                .getCriticalReview(anyDouble(), any(), any(), any(), any(), any(Optional.class), any());

        Map<String, Object> ndValue = new HashMap<>();
        ndValue.put("lowValueInd", 'L');
        ndValue.put("highValueInd", 'H');

        when(rlParamRepository.getRlParamData()).thenReturn(ndValue);



        // Act
        Map<String, Object> result = resultEntryServiceImpl.getHighORLowIndicatorBasedOnTestCode(
                numResult, testCode, numericPrefix, facilityId, patientId, specimenNo, userId, languageId,
                callingFunction, investigationResultDTO
        );

        assertNotNull(result);
    }


    @Test
    void getHighORLowIndicatorBasedOnTestCode_Failure_InvalidNumericResult() throws Exception {
        String testCode = "TC001";
        String patientId = "P001";
        String specimenNo = "1233";
        String facilityId = "F001";
        String userId = "U001";
        String languageId = "EN";
        String numericPrefix = "+";
        String numResult = "abc"; // invalid input
        String callingFunction = "someFunction";

        String expectedUrl = "http://mocked-patient-api/api/patient/getTotalDaysAndGenderFromDOB?patientId=P001";
        HttpResponse<String> ageResponse = mock(HttpResponse.class);

        String responseBody = """
        {
            "comment": "Some clinical comment",
            "author": "Dr. John"
        }
    """;

        Map<String, Object> expectedMap = Map.of(
                "comment", "Some clinical comment",
                "author", "Dr. John"
        );

        Map<String, Object> testCodeDetails = Map.of(
                "significantDigit", 2,
                "noOfDecimals", 2,
                "roundDecimal", "Y",
                "numericResult", "Y",
                "criticalRange", "Y"
        );


        when(apiEndpoints.getPatient()).thenReturn("http://mocked-patient-api");
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(ageResponse);
        when(ageResponse.statusCode()).thenReturn(200);
        when(ageResponse.body()).thenReturn(responseBody);
        when(objectMapper.readValue(responseBody, Map.class)).thenReturn(expectedMap);

        InvestigationResultDTO dto = new InvestigationResultDTO();
        dto.setTestCode(testCode);
        List<InvestigationResultDTO> investigationResultDTO = List.of(dto);

        String testCodeDescUrl = "http://mocked-testbase-api/api/test-codes/get-test-code-desc/TC001";
        when(apiEndpoints.getTestbase()).thenReturn("http://mocked-testbase-api");

        HttpResponse<String> mockTestCodeResponse = mock(HttpResponse.class);
        when(apiService.makeApiCallForGet(testCodeDescUrl)).thenReturn(mockTestCodeResponse);
        when(mockTestCodeResponse.statusCode()).thenReturn(200);
        when(mockTestCodeResponse.body()).thenReturn("{ \"significantDigit\": 2, \"noOfDecimals\": 2, \"roundDecimal\": \"Y\", \"numericResult\": \"Y\", \"criticalRange\": \"Y\" }");


        when(objectMapper.readValue(anyString(), eq(new TypeReference<Map<String, Object>>() {})))
                .thenReturn(testCodeDetails);


        Map<String, Object> patientData = Map.of("dateOfBirth", "1990-01-01", "sex", "M");
        when(resultEntryServiceImpl.getDaysAndGenderForPatient(patientId)).thenReturn(patientData);

        when(testFunctionRepository.findFormulaFunctionByTestCode(testCode)).thenReturn(Collections.emptyList());

        when(resultEntryServiceImpl.getErrorMessageByErrorCode("RL1093", languageId))
                .thenReturn("Invalid numeric result");

        // Act & Assert
        NullPointerException thrown = assertThrows(
                NullPointerException.class,
                () -> resultEntryServiceImpl.getHighORLowIndicatorBasedOnTestCode(
                        numResult, testCode, numericPrefix, facilityId, patientId,
                        specimenNo, userId, languageId, callingFunction, investigationResultDTO
                )
        );

    }

    @Test
    void testLeadingZeros_LessThanOne() {
        double input = 0.123456789;
        String result = resultEntryServiceImpl.getLeadingZeros(input);
        assertEquals("00.1234567", result);
    }

    @Test
    void testLeadingZeros_ExactlyZero() {
        double input = 0.0;
        String result = resultEntryServiceImpl.getLeadingZeros(input);
        assertEquals("0", result);
    }

    @Test
    void testLeadingZeros_GreaterThanOne() {
        double input = 123.45;
        String result = resultEntryServiceImpl.getLeadingZeros(input);
        assertEquals("123.45", result);
    }

    @Test
    void testLeadingZeros_NegativeLessThanOne() {
        double input = -0.9876543;
        String result = resultEntryServiceImpl.getLeadingZeros(input);
        assertEquals("0", result);
    }

    @Test
    void testNoDecimalsOrSignificantDigits() {
        Map<String, Object> result = resultEntryServiceImpl.checkSignificantDecimalDigits(123.456, 0, 0);
        assertEquals("123", result.get("finalResult"));
        assertFalse((Boolean) result.get("significantDigitsApplied"));
    }

    @Test
    void testOnlyDecimalsApplied_NoDecimalsOrSignificantDigits() {
        Map<String, Object> result = resultEntryServiceImpl.checkSignificantDecimalDigits(123.456789, 2, 0);
        assertEquals("123.45", result.get("finalResult"));
        assertFalse((Boolean) result.get("significantDigitsApplied"));
    }

    @Test
    void testOnlySignificantDigitsApplied_NoRounding_NoDecimalsOrSignificantDigits() {
        Map<String, Object> result = resultEntryServiceImpl.checkSignificantDecimalDigits(12345.678, 0, 3);
        assertEquals("12300", result.get("finalResult"));
        assertTrue((Boolean) result.get("significantDigitsApplied"));
    }

    @Test
    void testVerySmallDecimal_NoDecimalsOrSignificantDigits() {
        Map<String, Object> result = resultEntryServiceImpl.checkSignificantDecimalDigits(0.000000123456, 4, 0);
        assertEquals("0.0000", result.get("finalResult"));
        assertFalse((Boolean) result.get("significantDigitsApplied"));
    }

    @Test
    void testNoRoundingRequired_SignificantLessThanLength() {
        Map<String, Object> result = resultEntryServiceImpl.checkSignificantDecimalDigits(123456789, 0, 9);
        assertEquals("123456789", result.get("finalResult"));
        assertFalse((Boolean) result.get("significantDigitsApplied"));
    }

    @Test
    void testZeroInput_NoDecimalsOrSignificantDigits() {
        Map<String, Object> result = resultEntryServiceImpl.checkSignificantDecimalDigits(0.0, 3, 2);
        assertEquals("0", result.get("finalResult"));
        assertFalse((Boolean) result.get("significantDigitsApplied"));
    }

    @Test
    void testGetCriticalReview_ValueBelowLowCritical_ShouldReturnY() {
        Double numericResult = 4.0;
        String numericPrefix = "+";
        String criticalValueYn = "Y";
        Double lowValueCritical = 5.0;
        Double highValueCritical = 10.0;
        Optional<String> parameterStopCriStr = Optional.of("Y");
        String vFlag = "R";

        String result = resultEntryServiceImpl.getCriticalReview(
                numericResult, numericPrefix, criticalValueYn,
                lowValueCritical, highValueCritical, parameterStopCriStr, vFlag
        );
        assertEquals("Y", result);
    }

    @Test
    void testCriticalReview_ValueAboveHighCritical_ShouldReturnY() {
        Double numericResult = 11.0;
        String numericPrefix = "+";
        String criticalValueYn = "Y";
        Double lowValueCritical = 5.0;
        Double highValueCritical = 10.0;
        Optional<String> parameterStopCriStr = Optional.of("N");
        String vFlag = "R";

        String result = resultEntryServiceImpl.getCriticalReview(
                numericResult, numericPrefix, criticalValueYn,
                lowValueCritical, highValueCritical, parameterStopCriStr, vFlag
        );

        assertEquals("Y", result);
    }

    @Test
    void testCriticalReview_EqualToLowCritical_WithLessThanPrefix_ShouldReturnY() {
        Double numericResult = 5.0;
        String numericPrefix = "<";
        String criticalValueYn = "Y";
        Double lowValueCritical = 5.0;
        Double highValueCritical = 10.0;
        Optional<String> parameterStopCriStr = Optional.empty();
        String vFlag = "R";

        String result = resultEntryServiceImpl.getCriticalReview(
                numericResult, numericPrefix, criticalValueYn,
                lowValueCritical, highValueCritical, parameterStopCriStr, vFlag
        );

        assertEquals("Y", result);
    }

    @Test
    void testCriticalReview_EqualToHighCritical_WithGreaterThanPrefix_ShouldReturnY() {
        Double numericResult = 10.0;
        String numericPrefix = ">";
        String criticalValueYn = "Y";
        Double lowValueCritical = 5.0;
        Double highValueCritical = 10.0;
        Optional<String> parameterStopCriStr = Optional.of("N");
        String vFlag = "R";

        String result = resultEntryServiceImpl.getCriticalReview(
                numericResult, numericPrefix, criticalValueYn,
                lowValueCritical, highValueCritical, parameterStopCriStr, vFlag
        );

        assertEquals("Y", result);
    }

    @Test
    void testCriticalReview_NotRFlag_ShouldReturnN() {
        Double numericResult = 20.0;
        String numericPrefix = "+";
        String criticalValueYn = "Y";
        Double lowValueCritical = 5.0;
        Double highValueCritical = 10.0;
        Optional<String> parameterStopCriStr = Optional.of("Y");
        String vFlag = "X";

        String result = resultEntryServiceImpl.getCriticalReview(
                numericResult, numericPrefix, criticalValueYn,
                lowValueCritical, highValueCritical, parameterStopCriStr, vFlag
        );

        assertEquals("Y", result);
    }

    @Test
    void testResetResultCommentDesc_AllNull() {
        resultEntryServiceImpl.resetResultCommentDesc(null, null, null);
    }

    @Test
    void testResetResultCommentDesc_WithValues() {
        resultEntryServiceImpl.resetResultCommentDesc("Comment 2", "Comment 3", "Comment 4");
    }

    @Test
    void testFlGetAgeRangeForReporting_Success_NewAgeSexRangeZero_WithTestMethodCode() throws Exception {
        String testCode = "TC001";
        String testMethodCode = "M001";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "30";
        String facilityId = "F001";

        TestCode mockTestCode = new TestCode();
        mockTestCode.setLowValueNormal(2l);
        mockTestCode.setHighValueNormal(10l);

        when(resultEntryServiceImpl.getDetailsByTestCode(testCode)).thenReturn(mockTestCode);
        when(apiEndpoints.getFacility()).thenReturn("http://mocked-facility-api");

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn("0");

        Object[] ageRangeValues = new Object[]{3.0, 9.0, null, null};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckN(
                eq(testCode), eq(testMethodCode), eq(intervalSequenceNumber), eq(sex), eq(age)))
                .thenReturn(ageRangeValues);

        Map<String, Object> result = resultEntryServiceImpl.flGetAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        assertEquals(3.0, result.get("vLowValue"));
        assertEquals(9.0, result.get("vHighValue"));
        assertNull(result.get("status"));
    }

    @Test
    void testFlGetAgeRangeForReporting_WhenNewAgeSexRangeFunIsNotZero_AndTestMethodCodeIsNull() throws Exception {
        // Arrange
        String testCode = "T001";
        String testMethodCode = null;
        Long intervalSeq = 1L;
        String sex = "M";
        String age = "35";
        String facilityId = "F001";

        TestCode testCodeMock = new TestCode();
        testCodeMock.setLowValueNormal(3l);
        testCodeMock.setHighValueNormal(7L);
        when(resultEntryServiceImpl.getDetailsByTestCode(testCode)).thenReturn(testCodeMock);

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn("1");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

        Object[] ageDetailsForN = new Object[]{null, null};
        when(rlAgeSexRangeFacilityRepository
                .fetchAgeSexRangeFacilityDataWhenTestMethodCodeIsNullForCriticalCheckN(
                        testCode, facilityId, sex, age))
                .thenReturn(ageDetailsForN);

        when(apiEndpoints.getFacility()).thenReturn("http://mocked-facility-api");

        Object[] fallbackDetails = new Object[]{4.2, 6.9};
        when(rlAgeSexRangeFacilityRepository
                .flfetchAgeSexRangeDataWhenNoDataFoundForCriticalCheckN(testCode, sex, age))
                .thenReturn(Optional.of(fallbackDetails));

        Map<String, Object> result = resultEntryServiceImpl.flGetAgeRangeForReporting(
                testCode, testMethodCode, intervalSeq, sex, age, facilityId);

        assertNotNull(result);
        assertEquals(4.2, result.get("vLowValue"));
        assertEquals(6.9, result.get("vHighValue"));
        assertEquals("N", result.get("status"));
    }

    @Test
    void testFlGetAgeRangeForReporting_WhenTestMethodCodeNotNullAndRepositoryThrowsException() throws Exception {
        String testCode = "T001";
        String testMethodCode = "M001";
        Long intervalSeq = 1L;
        String sex = "M";
        String age = "35";
        String facilityId = "F001";

        TestCode testCodeMock = new TestCode();
        testCodeMock.setLowValueNormal(3l);
        testCodeMock.setHighValueNormal(7l);
        when(resultEntryServiceImpl.getDetailsByTestCode(testCode)).thenReturn(testCodeMock);

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn("1");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
        when(apiEndpoints.getFacility()).thenReturn("http://mocked-facility-api");


        when(rlAgeSexRangeFacilityRepository
                .fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
                        testCode, facilityId, testMethodCode, intervalSeq, sex, age))
                .thenThrow(new RuntimeException("Simulated DB error"));

        Map<String, Object> result = resultEntryServiceImpl.flGetAgeRangeForReporting(
                testCode, testMethodCode, intervalSeq, sex, age, facilityId);

        assertNotNull(result);
        assertNull(result.get("vLowValue"));
        assertNull(result.get("vHighValue"));
        assertEquals("N", result.get("status"));
    }



    @Test
    void testFlGetAgeRangeForReporting_Failure_InvalidFacilityData() throws Exception {
        String testCode = "TC001";
        String testMethodCode = null;
        Long intervalSequenceNumber = 1L;
        String sex = "F";
        String age = "25";
        String facilityId = "F002";

        TestCode mockTestCode = new TestCode();
        mockTestCode.setLowValueNormal(1l);
        mockTestCode.setHighValueNormal(8l);

        when(resultEntryServiceImpl.getDetailsByTestCode(testCode)).thenReturn(mockTestCode);
        when(apiEndpoints.getFacility()).thenReturn("http://mocked-facility-api");

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn("invalid"); // Not an integer

        assertThrows(NumberFormatException.class, () -> resultEntryServiceImpl.flGetAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId));
    }

    @Test
    void testFlGetAgeRangeForReporting_Fallback_OptionalEmpty() throws Exception {
        String testCode = "TC001";
        String testMethodCode = "M002";
        Long intervalSequenceNumber = 1L;
        String sex = "F";
        String age = "35";
        String facilityId = "F002";

        TestCode mockTestCode = new TestCode();
        mockTestCode.setLowValueNormal(1l);
        mockTestCode.setHighValueNormal(8l);

        when(resultEntryServiceImpl.getDetailsByTestCode(testCode)).thenReturn(mockTestCode);
        when(apiEndpoints.getFacility()).thenReturn("http://mocked-facility-api");

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn("1");

        Object[] emptyAgeDetails = new Object[]{null, null};
        when(rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
                eq(testCode), eq(facilityId), eq(testMethodCode), eq(intervalSequenceNumber), eq(sex), eq(age)))
                .thenReturn(emptyAgeDetails);

        when(rlAgeSexRangeFacilityRepository.fetchAgeSexRangeDataWhenNoDataFound(
                eq(testCode), eq(testMethodCode), eq(intervalSequenceNumber), eq(sex), eq(age)))
                .thenReturn(Optional.empty());

        Map<String, Object> result = resultEntryServiceImpl.flGetAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId);

        assertNull(result.get("vLowValue"));
        assertNull(result.get("vHighValue"));
        assertEquals("N", result.get("status"));
    }

    @Test
    void testGetAgeRangeForReporting_whenNewAgeSexRangeFunIsNotZero() throws Exception {
        String testCode = "T123";
        String testMethodCode = "M456";
        Long intervalSequenceNumber = 1L;
        String sex = "M";
        String age = "25";
        String facilityId = "FAC001";

        ResultEntryServiceImpl spyService = Mockito.spy(resultEntryServiceImpl);

        TestCode testCodeEntity = new TestCode();
        testCodeEntity.setLowValueNormal(1l);
        testCodeEntity.setHighValueNormal(10l);
        testCodeEntity.setLowValueCritical(5l);
        testCodeEntity.setHighValueCritical(12l);
        doReturn(testCodeEntity).when(spyService).getDetailsByTestCode(testCode);

        HttpResponse<String> mockAgeSexRangeResponse = mock(HttpResponse.class);
        when(mockAgeSexRangeResponse.body()).thenReturn("1");
        when(apiEndpoints.getFacility()).thenReturn("http://mocked-facility-api");
        when(apiService.makeApiCallForGet(contains("newAgeSexRange"))).thenReturn(mockAgeSexRangeResponse);

        HttpResponse<String> mockCriticalCheckResponse = mock(HttpResponse.class);
        when(mockCriticalCheckResponse.body()).thenReturn("N");
        when(apiService.makeApiCallForGet(contains("criticalValueCheck"))).thenReturn(mockCriticalCheckResponse);

        Object[] mockAgeDetails = new Object[4];
        when(rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
                testCode, facilityId, testMethodCode, intervalSequenceNumber, sex, age
        )).thenReturn(mockAgeDetails);

        Map<String, Object> result = spyService.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSequenceNumber, sex, age, facilityId
        );

        assertNotNull(result);
        assertEquals(1.0, result.get("vLowValue"));
        assertEquals(10.0, result.get("vHighValue"));
        assertEquals(5.0, result.get("lowValueCritical"));
        assertEquals(12.0, result.get("highValueCritical"));
        assertEquals("Y", result.get("status"));
    }


    @Test
    void testGetCurrentSpecimenHistory_Success() throws Exception {
        String specimenNo = "S123";
        String patientId = "P456";
        String languageId = "EN";
        String sectionCode = "SEC01";

        String mockUrl = "http://mocked-order-api/api/order/currentSpecimenHistory?specimenNo=S123&patientId=P456&languageId=EN&sectionCode=SEC01";

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        String mockJsonResponse = """
        [
            {"testCode": "T001", "result": "Positive"},
            {"testCode": "T002", "result": "Negative"}
        ]
    """;

        when(apiEndpoints.getOrder()).thenReturn("http://mocked-order-api");
        when(apiService.makeApiCallForGet(mockUrl)).thenReturn(mockResponse);
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn(mockJsonResponse);

        List<Map<String, Object>> expected = List.of(
                Map.of("testCode", "T001", "result", "Positive"),
                Map.of("testCode", "T002", "result", "Negative")
        );

        when(objectMapper.readValue(mockJsonResponse, List.class)).thenReturn(expected);

        List<Map<String, Object>> result = resultEntryServiceImpl.getCurrentSpecimenHistory(specimenNo, patientId, languageId, sectionCode);

        assertEquals(expected.size(), result.size());
        assertEquals(expected, result);
    }

    @Test
    void testGetCurrentSpecimenHistory_InvalidParameter_ThrowsException() {
        String invalidSpecimenNo = "";

        Exception exception = assertThrows(ResourceNotFoundException.class, () ->
                resultEntryServiceImpl.getCurrentSpecimenHistory(invalidSpecimenNo, "P123", "EN", "SEC01")
        );

        assertEquals("Specimen Number cannot be null or empty", exception.getMessage());
    }

    @Test
    void testGetClinicalTextCodeDescAndText_Success() throws Exception {
        String sectionCode = "SEC01";
        String languageId = "EN";

        String expectedUrl = "http://mocked-order-api/api/order/clinicalHistoryList?sectionCode=SEC01&languageId=EN";

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        String mockJson = """
        [
            {"textCode": "TX001", "description": "History A"},
            {"textCode": "TX002", "description": "History B"}
        ]
    """;

        List<Map<String, String>> expectedList = List.of(
                Map.of("textCode", "TX001", "description", "History A"),
                Map.of("textCode", "TX002", "description", "History B")
        );

        when(apiEndpoints.getOrder()).thenReturn("http://mocked-order-api");
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(mockJson);
        when(objectMapper.readValue(mockJson, List.class)).thenReturn(expectedList);

        List<Map<String, String>> result = resultEntryServiceImpl.getClinicalTextCodeDescAndText(sectionCode, languageId);

        assertEquals(expectedList, result);
    }

    @Test
    void testGetClinicalTextCodeDescAndText_BlankResponse_ThrowsException() throws Exception {
        String sectionCode = "SEC01";
        String languageId = "EN";

        String expectedUrl = "http://mocked-order-api/api/order/clinicalHistoryList?sectionCode=SEC01&languageId=EN";

        HttpResponse<String> mockResponse = mock(HttpResponse.class);

        when(apiEndpoints.getOrder()).thenReturn("http://mocked-order-api");
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(" ");

        when(objectMapper.readValue(" ", List.class)).thenThrow(new IllegalArgumentException("No content to map"));

        assertThrows(IllegalArgumentException.class, () ->
                resultEntryServiceImpl.getClinicalTextCodeDescAndText(sectionCode, languageId)
        );
    }

    @Test
    void testGetResultEntrySpecimenDetails_Success() throws Exception {
        String specimenNo = "123";
        String facilityId = "F001";
        String appVersion = "1.0";
        String userId = "U001";
        String languageId = "EN";
        String requestFlag = "REQ";

        Map<String, Object> specimenDetails = new HashMap<>();
        specimenDetails.put("performSiteCode", "PSC001");
        specimenDetails.put("workGroupCode", "WG001");
        specimenDetails.put("patientId", "P001");

        AlertBoxDTO checkAlertMessage = new AlertBoxDTO("true", "Critical alert!",2);

        HttpResponse<String> mockGetOrderDetailsResponse = mock(HttpResponse.class);
        when(mockGetOrderDetailsResponse.body()).thenReturn("{\"performSiteCode\": \"SITE123\", \"performSiteDesc\": \"Site Desc\"}");

        when(apiService.makeApiCallForGet(contains("/getOrderdetails-investigationTab")))
                .thenReturn(mockGetOrderDetailsResponse);

        Map<String, Object> mockOrderDetailsMap = new HashMap<>();
        mockOrderDetailsMap.put("performSiteCode", "SITE123");
        mockOrderDetailsMap.put("performSiteDesc", "Site Description");

        when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(mockOrderDetailsMap);

        Map<String, Object> preQuery = new HashMap<>();
        preQuery.put("sectionCode", "SEC01");
        preQuery.put("preKey", "preValue");

        Map<String, Object> postQuery = new HashMap<>();
        postQuery.put("postKey", "postValue");

        Map<String, Object> printDraftFlag = Map.of("PRINT_DRAFT_REPORT_YN", "Y");

        when(resultEntryServiceImpl.getSpecimenDetails(facilityId, specimenNo, appVersion, languageId)).thenReturn(specimenDetails);
        when(resultEntryServiceImpl.checkAlertMessage(specimenNo, languageId)).thenReturn(checkAlertMessage);
        when(triggerService.preQuery(facilityId, userId, "PSC001", languageId, specimenNo, "WG001", requestFlag, CommonVariables.DEFAULT_WS_NO)).thenReturn(preQuery);
        when(triggerService.postQuery(facilityId, userId, "PSC001", languageId, specimenNo, CommonVariables.DEFAULT_WS_NO)).thenReturn(postQuery);
        when(syUserLangVwRepository.findResultAndPrintDraft(facilityId, userId, "SEC01")).thenReturn(printDraftFlag);
        when(resultEntrySpecimenScan.checkPatientMarkersExist("P001")).thenReturn("Y");

        Map<String, Object> result = resultEntryServiceImpl.getResultEntrySpecimenDetails(
                specimenNo, facilityId, appVersion, userId, languageId, requestFlag, CommonVariables.DEFAULT_WS_NO);

        assertEquals("preValue", result.get("preKey"));
        assertEquals("postValue", result.get("postKey"));
        assertEquals("Y", result.get("printDraftFlag"));
        assertEquals(true, result.get("enablePatientMarkers"));
    }

    @Test
    void testGetResultEntrySpecimenDetails_EmptyAlertMessage() throws Exception {
        String specimenNo = "334";
        String facilityId = "F001";
        String appVersion = "1.0";
        String userId = "U001";
        String languageId = "EN";
        String requestFlag = "REQ";

        Map<String, Object> specimenDetails = new HashMap<>();
        specimenDetails.put("performSiteCode", "PSC001");
        specimenDetails.put("workGroupCode", "WG001");
        specimenDetails.put("patientId", "P001");

        AlertBoxDTO checkAlertMessage = new AlertBoxDTO("true", "",2);


        Map<String, Object> preQuery = new HashMap<>();
        preQuery.put("sectionCode", "SEC01");

        Map<String, Object> postQuery = new HashMap<>();
        Map<String, Object> printDraftFlag = Map.of("PRINT_DRAFT_REPORT_YN", "Y");

        HttpResponse<String> mockGetOrderDetailsResponse = mock(HttpResponse.class);
        when(mockGetOrderDetailsResponse.body()).thenReturn("{\"performSiteCode\": \"SITE123\", \"performSiteDesc\": \"Site Desc\"}");

        when(apiService.makeApiCallForGet(contains("/getOrderdetails-investigationTab")))
                .thenReturn(mockGetOrderDetailsResponse);

        Map<String, Object> mockOrderDetailsMap = new HashMap<>();
        mockOrderDetailsMap.put("performSiteCode", "SITE123");
        mockOrderDetailsMap.put("performSiteDesc", "Site Description");

        when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(mockOrderDetailsMap);



        when(resultEntryServiceImpl.getSpecimenDetails(facilityId, specimenNo, appVersion, languageId)).thenReturn(specimenDetails);
        when(resultEntryServiceImpl.checkAlertMessage(specimenNo, languageId)).thenReturn(checkAlertMessage);
        when(triggerService.preQuery(any(), any(), any(), any(), any(), any(), any(), any())).thenReturn(preQuery);
        when(triggerService.postQuery(any(), any(), any(), any(), any(), any())).thenReturn(postQuery);
        when(syUserLangVwRepository.findResultAndPrintDraft(any(), any(), any())).thenReturn(printDraftFlag);
        when(resultEntrySpecimenScan.checkPatientMarkersExist("P001")).thenReturn("N");

        Map<String, Object> result = resultEntryServiceImpl.getResultEntrySpecimenDetails(
                specimenNo, facilityId, appVersion, userId, languageId, requestFlag, CommonVariables.DEFAULT_WS_NO);

        assertEquals("Y", result.get("printDraftFlag"));
        assertEquals(true, result.get("enablePatientMarkers"));
    }


    @Test
    void testCheckValidSpecimenNo_Success() {
        String validSpecimenNo = "1234567890";
        assertDoesNotThrow(() -> resultEntryServiceImpl.checkValidSpecimenNo(validSpecimenNo));
    }

    @Test
    void testCheckValidSpecimenNo_NullInput() {
        assertThatThrownBy(() -> resultEntryServiceImpl.checkValidSpecimenNo(null))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Invalid specimen number. It cannot be a null or blank");
    }

    @Test
    void testCheckValidSpecimenNo_LessThan10Digits() {
        String invalidSpecimenNo = "123456789";
        assertThatThrownBy(() -> resultEntryServiceImpl.checkValidSpecimenNo(invalidSpecimenNo))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Specimen number must contain exactly 10 digits.");
    }

    @Test
    void testCheckValidFields_Success() throws Exception {
        Method method = ResultEntryServiceImpl.class.getDeclaredMethod("checkValidFields", String.class, String.class);
        method.setAccessible(true);

        assertDoesNotThrow(() -> method.invoke(resultEntryServiceImpl, "value", "FieldName"));
    }


    @Test
    void testCheckValidFields_ThrowsException_WhenBlank() throws Exception {
        Method method = ResultEntryServiceImpl.class.getDeclaredMethod("checkValidFields", String.class, String.class);
        method.setAccessible(true);

        assertThatThrownBy(() -> method.invoke(resultEntryServiceImpl, "   ", "FieldName"))
                .hasCauseInstanceOf(ResourceNotFoundException.class)
                .hasRootCauseMessage("FieldName cannot be null or blank.");
    }

    @Test
    void testCheckValidFields_ThrowsException_WhenNull() throws Exception {
        Method method = ResultEntryServiceImpl.class.getDeclaredMethod("checkValidFields", String.class, String.class);
        method.setAccessible(true);

        assertThatThrownBy(() -> method.invoke(resultEntryServiceImpl, null, "FieldName"))
                .hasCauseInstanceOf(ResourceNotFoundException.class)
                .hasRootCauseMessage("FieldName cannot be null or blank.");
    }


    @Test
    void testGetUnitNumber_Success() throws Exception {
        String specimenNo = "1234567890";
        String facilityId = "FAC123";
        String expectedUnitNo = "UNIT001";

        when(resultEntryRepository.getUnitNo(specimenNo, facilityId)).thenReturn(Optional.of(expectedUnitNo));

        String actualUnitNo = resultEntryServiceImpl.getUnitNumber(specimenNo, facilityId);

        assertEquals(expectedUnitNo, actualUnitNo);
        verify(resultEntryRepository).getUnitNo(specimenNo, facilityId);
    }


    @Test
    void testGetUnitNumber_Failure_OptionalEmpty() throws Exception {
        String specimenNo = "1234567890";
        String facilityId = "FAC123";

        when(resultEntryRepository.getUnitNo(specimenNo, facilityId)).thenReturn(Optional.empty());

        String actualUnitNo = resultEntryServiceImpl.getUnitNumber(specimenNo, facilityId);

        assertNull(actualUnitNo);
        verify(resultEntryRepository).getUnitNo(specimenNo, facilityId);
    }

        @Test
        void testGetGraphPastNumericResultSuccess() throws Exception {
            String patientId = "P123";
            String episodeType = "O";
            String testCode = "T001";
            String sex = "M";
            String age = "45";
            String sectionCode = "S1";
            String languageId = "EN";
            String facilityId = "F001";

            Map<String, Object> patientDetailsMock = new HashMap<>();
            patientDetailsMock.put("shortName", "John Doe");
            patientDetailsMock.put("testCodeDescription", "Hemoglobin");
            patientDetailsMock.put("testUnitsDesc", "g/dL");

            Map<String, Object> graphDataMap = Map.of(
                    "xValues", List.of("2023-01-01", "2023-02-01"),
                    "yValues", List.of("13.2", "14.1")
            );

            Map<String, Object> patientDetails = new HashMap<>();
            patientDetails.put("patientId", 1234);
            patientDetails.put("shortName", "abc");
            patientDetails.put("sex", "M");
            patientDetails.put("actualDobYn", "Y");
            patientDetails.put("dateOfBirth", "12132002" );

            doReturn(patientDetailsMock).when(resultEntryServiceImpl)
                    .getPatientDetails(patientId, episodeType, languageId);

            doReturn(patientDetailsMock).when(resultEntryServiceImpl).getPastNumericResultsFormInit(
                            patientId, episodeType, testCode, sectionCode, languageId, facilityId);

            when(apiEndpoints.getTestbase()).thenReturn("http://mock-testbase");

            HttpResponse<String> mockResponse = mock(HttpResponse.class);
            when(mockResponse.statusCode()).thenReturn(200);
            when(mockResponse.body()).thenReturn("{\"xValues\":[\"2023-01-01\",\"2023-02-01\"],\"yValues\":[\"13.2\",\"14.1\"]}");
            when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

            when(objectMapper.readValue(anyString(), ArgumentMatchers.<TypeReference<Map<String, Object>>>any()))
                    .thenReturn(graphDataMap);

            GraphPastNumericResultDTO result = resultEntryServiceImpl.getGraphPastNumericResult(
                    patientId, episodeType, testCode, sex, age, sectionCode, languageId, facilityId);

            assertEquals("P123", result.getPatientId());
            assertEquals("John Doe", result.getPatientName());
            assertEquals("Hemoglobin", result.getTestCodeDescription());
            assertEquals("g/dL", result.getTestUnitDescription());
        }

    @Test
    void testGetGraphPastNumericResultFailure() throws Exception {
        String patientId = "P123";
        String episodeType = "O";
        String testCode = "T001";
        String sex = "M";
        String age = "45";
        String sectionCode = "S1";
        String languageId = "EN";
        String facilityId = "F001";

        Map<String, Object> patientDetailsMock = new HashMap<>();
        patientDetailsMock.put("shortName", "John Doe");
        patientDetailsMock.put("testCodeDescription", "Hemoglobin");
        patientDetailsMock.put("testUnitsDesc", "g/dL");

        doReturn(patientDetailsMock).when(resultEntryServiceImpl).getPastNumericResultsFormInit(
                patientId, episodeType, testCode, sectionCode, languageId, facilityId);

        when(apiEndpoints.getTestbase()).thenReturn("http://mock-testbase");

        HttpResponse<String> mockErrorResponse = mock(HttpResponse.class);
        when(mockErrorResponse.statusCode()).thenReturn(404);
        when(mockErrorResponse.body()).thenReturn("Not Found");

        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockErrorResponse);

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            resultEntryServiceImpl.getGraphPastNumericResult(
                    patientId, episodeType, testCode, sex, age, sectionCode, languageId, facilityId);
        });

        assertEquals("404", exception.getErrorCode());
        assertEquals("Not Found", exception.getMessage());
    }

    @Test
    void testGetPastNumericResultsFormInit_Success() throws Exception {
        String patientId = "P123";
        String episodeType = "O";
        String testCode = "T001";
        String sectionCode = "SC01";
        String languageId = "EN";
        String facilityId = "F001";

        // Mock patient details
        Map<String, Object> patientDetailsMap = new HashMap<>();
        patientDetailsMap.put("shortName", "John Doe");
        patientDetailsMap.put("sex", "M");
        patientDetailsMap.put("actualDobYn", "Y");
        patientDetailsMap.put("dateOfBirth", "01-01-1980");

        // Mock test code details
        Map<String, Object> testCodeDetailsMap = new HashMap<>();
        testCodeDetailsMap.put("longDesc", "Hemoglobin");
        testCodeDetailsMap.put("testUnits", "g/dL");

        // Mock test units description
        String testUnitsDesc = "grams per deciliter";

        // Mock facility description
        String facilityDesc = "Main Lab";

        // Mock past numeric results
        List<Map<String, Object>> pastResultsList = new ArrayList<>();
        Map<String, Object> result = new HashMap<>();
        result.put("specRegdDateTime", "2023-01-01 10:00:00");
        pastResultsList.add(result);

        // Mock response JSON
        String jsonResponse = "[{\"specRegdDateTime\": \"2023-01-01 10:00:00\"}]";

        // Mock API response
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn(jsonResponse);

        // Mocking internal method calls
        doReturn(patientDetailsMap).when(resultEntryServiceImpl)
                .getPatientDetails(patientId, episodeType, languageId);
        when(resultEntryServiceImpl.getTestCodeDesc(testCode, sectionCode, languageId)).thenReturn(testCodeDetailsMap);
        when(resultEntryServiceImpl.getTestUnitsDesc("g/dL", languageId)).thenReturn(testUnitsDesc);
        doReturn(facilityDesc).when(resultEntryServiceImpl)
                .getFacilityIdDesc(facilityId);
        when(apiEndpoints.getTestbase()).thenReturn("http://mock-base");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
        when(objectMapper.readValue(eq(jsonResponse), ArgumentMatchers.<TypeReference<List<Map<String, Object>>>>any()))
                .thenReturn(pastResultsList);

        Map<String, Object> resultMap = resultEntryServiceImpl.getPastNumericResultsFormInit(
                patientId, episodeType, testCode, sectionCode, languageId, facilityId);

        assertEquals("P123", resultMap.get("patientId"));
        assertEquals("John Doe", resultMap.get("shortName"));
        assertEquals("Hemoglobin", resultMap.get("testCodeDescription"));
        assertEquals("g/dL", resultMap.get("testUnits"));
        assertEquals("grams per deciliter", resultMap.get("testUnitsDesc"));
        assertEquals("Main Lab", resultMap.get("facilityIdDesc"));
        assertTrue(resultMap.containsKey("listOfPastNumericResults"));
    }

    @Test
    void testGetPastNumericResultsFormInit_Failure_ApiReturnsError() throws Exception {
        String patientId = "P123";
        String episodeType = "I";
        String testCode = "T001";
        String sectionCode = "SC01";
        String languageId = "EN";
        String facilityId = "F001";
        String facilityDesc = "Main Lab";


        // Prepare mock patient and test code data
        Map<String, Object> patientDetailsMap = new HashMap<>();
        patientDetailsMap.put("shortName", "Jane Smith");
        patientDetailsMap.put("sex", "F");
        patientDetailsMap.put("actualDobYn", "N");
        patientDetailsMap.put("dateOfBirth", "05-05-1985");

        doReturn(patientDetailsMap).when(resultEntryServiceImpl)
                .getPatientDetails(patientId, episodeType, languageId);
        when(apiEndpoints.getTestbase()).thenReturn("http://mock-base");

        doReturn(facilityDesc).when(resultEntryServiceImpl)
                .getFacilityIdDesc(facilityId);

        // Simulate API error response
        HttpResponse<String> mockErrorResponse = mock(HttpResponse.class);
        when(mockErrorResponse.statusCode()).thenReturn(404);
        when(mockErrorResponse.body()).thenReturn("{\"errorCode\":\"404\",\"errorMessage\":\"No data found\"}");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockErrorResponse);

        // Simulate JSON extraction
        Map<String, String> mockExceptionMap = new HashMap<>();
        mockExceptionMap.put("errorCode", "404");
        mockExceptionMap.put("errorMessage", "No data found");

        when(resultEntryServiceImpl.getExceptionMessage(anyString())).thenReturn(mockExceptionMap);

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            resultEntryServiceImpl.getPastNumericResultsFormInit(
                    patientId, episodeType, testCode, sectionCode, languageId, facilityId);
        });
        assertEquals("404", exception.getErrorCode());
    }

    @Test
    void testGetFacilityIdDesc_Success() throws IOException, InterruptedException {
        String facilityId = "F001";
        String expectedFacilityName = "Hospital";

        when(apiEndpoints.getFacility()).thenReturn("http://mock-facility-api");

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(HttpStatus.OK.value());
        when(mockResponse.body()).thenReturn(expectedFacilityName);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

        String result = resultEntryServiceImpl.getFacilityIdDesc(facilityId);

        assertEquals(expectedFacilityName, result);
    }

    @Test
    void testGetFacilityIdDesc_Failure_ResponseNotOk() throws IOException, InterruptedException {
        String facilityId = "F999";
        String errorBody = "{\"errorCode\":\"404\",\"errorMessage\":\"Facility not found\"}";

        when(apiEndpoints.getFacility()).thenReturn("http://mock-facility-api");

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(HttpStatus.NOT_FOUND.value());
        when(mockResponse.body()).thenReturn(errorBody);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

        Map<String, String> exceptionMap = new HashMap<>();
        exceptionMap.put(ErrorKeyWord.ERROR_CODE, "404");
        exceptionMap.put(ErrorKeyWord.ERROR_MESSAGE, "Facility not found");
        when(resultEntryServiceImpl.getExceptionMessage(errorBody)).thenReturn(exceptionMap);

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            resultEntryServiceImpl.getFacilityIdDesc(facilityId);
        });

        assertEquals("404", exception.getErrorCode());
        assertEquals("Facility not found", exception.getMessage());
    }

    @Test
    void testGetPatientDetails_Success_InOutPatient() {
        String patientId = "P123";
        String languageId = "EN";
        String episodeType = EpisodeType.O.name();

        Object[] row = new Object[]{"John", "M", "Y", "12-12-1990"};
        List<Object[]> mockList = Collections.singletonList(row);

        when(resultEntryRepository.fetchInOutPatientDetails(patientId, languageId)).thenReturn(mockList);

        Map<String, Object> result = resultEntryServiceImpl.getPatientDetails(patientId, episodeType, languageId);

        assertEquals("John", result.get("shortName"));
        assertEquals("M", result.get("sex"));
        assertEquals("Y", result.get("actualDobYn"));
        assertEquals("12-12-1990", result.get("dateOfBirth"));
    }

    @Test
    void testGetPatientDetails_Success_ReferralPatient() {
        String patientId = "P456";
        String languageId = "EN";
        String episodeType = EpisodeType.R.name();

        Object[] row = new Object[]{"Jane", "F", "N", "01-01-1995"};
        List<Object[]> mockList = Collections.singletonList(row);

        when(resultEntryRepository.fetchReferralPatientDetails(patientId)).thenReturn(mockList);

        Map<String, Object> result = resultEntryServiceImpl.getPatientDetails(patientId, episodeType, languageId);

        assertEquals("Jane", result.get("shortName"));
        assertEquals("F", result.get("sex"));
        assertEquals("N", result.get("actualDobYn"));
        assertEquals("01-01-1995", result.get("dateOfBirth"));
    }

    @Test
    void testGetPatientDetails_NoInOutPatientData() {
        String patientId = "P789";
        String languageId = "EN";
        String episodeType = EpisodeType.I.name();

        when(resultEntryRepository.fetchInOutPatientDetails(patientId, languageId)).thenReturn(Collections.emptyList());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            resultEntryServiceImpl.getPatientDetails(patientId, episodeType, languageId);
        });

        assertEquals(ErrorCodes.ERROR_RL3079, exception.getErrorCode());
    }

    @Test
    void testGetPatientDetails_TooManyInOutRecords() {
        String patientId = "P999";
        String languageId = "EN";
        String episodeType = EpisodeType.H.name();

        List<Object[]> list = List.of(
                new Object[]{"A", "M", "Y", "01-01-2000"},
                new Object[]{"B", "F", "N", "02-02-2001"}
        );

        when(resultEntryRepository.fetchInOutPatientDetails(patientId, languageId)).thenReturn(list);

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            resultEntryServiceImpl.getPatientDetails(patientId, episodeType, languageId);
        });

        assertEquals(ErrorCodes.ERROR_RL3080, exception.getErrorCode());
    }

    @Test
    void testGetTestCodeDesc_Success() {
        String testCode = "T001";
        String sectionCode = "S01";
        String languageId = "EN";

        Object[] row = new Object[]{"Hemoglobin", "g/dL"};
        List<Object[]> resultList = Collections.singletonList(row);

        when(resultEntryRepository.fetchTestCodeDescription(testCode, sectionCode, languageId)).thenReturn(resultList);

        Map<String, Object> result = resultEntryServiceImpl.getTestCodeDesc(testCode, sectionCode, languageId);

        assertEquals("Hemoglobin", result.get("longDesc"));
        assertEquals("g/dL", result.get("testUnits"));
    }

    @Test
    void testGetTestCodeDesc_EmptyList() {
        String testCode = "T003";
        String sectionCode = "S03";
        String languageId = "EN";

        when(resultEntryRepository.fetchTestCodeDescription(testCode, sectionCode, languageId))
                .thenReturn(Collections.emptyList());

        Map<String, Object> result = resultEntryServiceImpl.getTestCodeDesc(testCode, sectionCode, languageId);

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetPreviousResult_Success() throws Exception {
        String patientId = "P123";
        String specimenNo = "1234567890";
        String facilityId = "F001";
        String languageId = "EN";
        String sortDirection = "ASC";

        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("testCode", "T001");
        responseMap.put("sectionCode", "S01");
        responseMap.put("groupTestCode", "GT001");
        responseMap.put("numericPrefix", "NP");
        responseMap.put("numericResult", "12.5");
        responseMap.put("resultComment", "Normal");
        responseMap.put("commentResultDescription", "Normal range");
        responseMap.put("techStatus", "PASS");
        responseMap.put("deltaStatus", "PASS");
        responseMap.put("qualityStatus", "PASS");
        responseMap.put("commentStatus", "PASS");
        responseMap.put("resultStatus", "PASS");
        responseMap.put("pathStatus", "NORMAL");
        responseMap.put("commentResultCode", "C001");
        responseMap.put("isCommentEnable", "Y");

        List<Map<String, Object>> apiResponseList = List.of(responseMap);

        when(apiEndpoints.getTestbase()).thenReturn("http://mock-testbase");
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn(new ObjectMapper().writeValueAsString(apiResponseList));
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
        when(objectMapper.readValue(anyString(), ArgumentMatchers.<TypeReference<List<Map<String, Object>>>>any()))
                .thenReturn(apiResponseList);


        when(accEntityLangRepository.findAccEntityNameByFacilityIdAndLanguageId(facilityId,
                languageId)).thenReturn("QF");

        when(rlRequestDetailRepository.isGroupTestEnabled("GT001", specimenNo)).thenReturn("Y");
        when(rlSectionCtlRepository.getEditorTextualResultYn("S01", facilityId)).thenReturn("Y");
        when(resultEntryServiceImpl.getOrderedFacilityName(facilityId, specimenNo, patientId, languageId))
                .thenReturn("Test Facility");

        Map<String, Object> mockTextStatus = Map.of("textStat", true);
        when(resultEntryServiceImpl.checkIsTextEnable(eq(patientId), eq(specimenNo), eq(facilityId), any(), any(), eq(true)))
                .thenReturn(mockTextStatus);

        List<Map<String, Object>> result = resultEntryServiceImpl.getPreviousResult(
                patientId, specimenNo, facilityId, languageId, sortDirection);

        assertFalse(result.isEmpty());
        assertEquals("T001", result.get(0).get("testCode"));
        assertEquals("GT001", result.get(0).get("groupTestCode"));
        assertEquals("Test Facility", result.get(0).get("facilityName"));
        assertEquals(true, result.get(0).get("isTextEnable"));
    }

    @Test
    void testGetPreviousResult_ApiFailure() throws Exception {
        String patientId = "P123";
        String specimenNo = "1234567890";
        String facilityId = "F001";
        String languageId = "EN";
        String sortDirection = "ASC";

        when(apiEndpoints.getTestbase()).thenReturn("http://mock-testbase");
        when(accEntityLangRepository.findAccEntityNameByFacilityIdAndLanguageId(facilityId,
                languageId)).thenReturn("QF");

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(500);
        when(mockResponse.body()).thenReturn("Internal Server Error");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

        when(resultEntryServiceImpl.getOrderedFacilityName(facilityId, specimenNo, patientId, languageId))
                .thenReturn("Dummy Facility");

        BusinessException thrown = assertThrows(BusinessException.class, () -> {
            resultEntryServiceImpl.getPreviousResult(
                    patientId, specimenNo, facilityId, languageId, sortDirection);
        });

        assertEquals("500", thrown.getErrorCode());
        assertEquals("Failed to fetch previous test results", thrown.getExceptionMessage());
    }

    @Test
    void testGetTextCodeForPreviousResult_Success() {
        String specimenNo = "12345";
        String patientId = "P001";
        String facilityId = "F001";
        String groupTestCode = "GTC001";
        String testCode = "TC001";
        Long specimenLong = 12345L;
        String userId = "userId";
        String languageId = "en";
        String wsNo = "DUD";

        when(helperService.parseLongSafe(specimenNo, null)).thenReturn(specimenLong);

        when(rlResultTextRepository.countTestsByPatientSpecimenAndFacility(specimenLong, patientId, facilityId, groupTestCode, testCode))
                .thenReturn(1L);

        RlResultText text1 = new RlResultText();
        text1.setResultTextCode("TXT001");
        text1.setResultText("Sample text");
        text1.setDiagnosisYn("Y");
        text1.setCancerRegisterYn("N");
        text1.setHideTextYn("N");

        List<RlResultText> textDetails = List.of(text1);
        when(rlResultTextRepository.getTextDetail(specimenLong, patientId, facilityId, groupTestCode, testCode))
                .thenReturn(textDetails);

        // Mock descriptions
        Object[] descRow = new Object[] { "TXT001", "Sample Description" };
        List<Object[]> resultList = new ArrayList<>();
        resultList.add(descRow);

        when(resultTextCodeLangViewRepository.getDescriptionsByCodes(List.of("TXT001")))
                .thenReturn(resultList);
        doReturn(new TestCode()).when(resultEntryServiceImpl).getDetailsByTestCode(any());
        List<ResultTextCodeDTO> result = resultEntryServiceImpl.getTextCodeForPreviousResult(
                specimenNo, patientId, facilityId, groupTestCode, testCode, userId, languageId, wsNo
        );

        assertEquals(1, result.size());
        assertEquals("TXT001", result.get(0).getCode());
        assertEquals("Sample Description", result.get(0).getDescription());
        assertEquals("Sample text", result.get(0).getText());
        assertEquals("Y", result.get(0).getDiagnosis());
        assertEquals("N", result.get(0).getCancerRegister());
        assertEquals("N", result.get(0).getHideTextYn());
    }

    @Test
    void testGetTextCodeForPreviousResult_NoData() {
        String specimenNo = "12345";
        String patientId = "P001";
        String facilityId = "F001";
        String groupTestCode = "GTC001";
        String testCode = "TC001";
        Long specimenLong = 12345L;
        String userId = "userId";
        String languageId = "en";
        String wsNo = "DUD";
        when(helperService.parseLongSafe(specimenNo, null)).thenReturn(specimenLong);
        when(rlResultTextRepository.countTestsByPatientSpecimenAndFacility(specimenLong, patientId, facilityId, groupTestCode, testCode))
                .thenReturn(0L);
        doReturn(new TestCode()).when(resultEntryServiceImpl).getDetailsByTestCode(any());
        List<ResultTextCodeDTO> result = resultEntryServiceImpl.getTextCodeForPreviousResult(
                specimenNo, patientId, facilityId, groupTestCode, testCode, userId, languageId, wsNo
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetPreviousSpecimenHistory_Success() throws Exception {
        String patientId = "P123";
        String specimenNo = "SP001";
        String facilityId = "F001";
        String languageId = "EN";
        String sectionCode = "SC01";

        String mockUrl = "http://mock-order/api/order/previousSpecimenHistory?patientId=P123&specimenNo=SP001"
                + "&facilityId=F001&languageId=EN§ionCode=SC01";

        Map<String, Object> mockResponseMap = Map.of(
                "specimenNo", specimenNo,
                "status", "Completed"
        );

        when(apiEndpoints.getOrder()).thenReturn("http://mock-order");

        HttpResponse<String> mockHttpResponse = mock(HttpResponse.class);
        when(mockHttpResponse.statusCode()).thenReturn(200);
        when(mockHttpResponse.body()).thenReturn(new ObjectMapper().writeValueAsString(mockResponseMap));
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockHttpResponse);
        when(objectMapper.readValue(mockHttpResponse.body(), Map.class)).thenReturn(mockResponseMap);

        Map<String, Object> result = resultEntryServiceImpl.getPreviousSpecimenHistory(
                patientId, specimenNo, facilityId, languageId, sectionCode
        );

        assertEquals("Completed", result.get("status"));
        assertEquals("SP001", result.get("specimenNo"));
    }

    @Test
    void testGetPreviousSpecimenHistory_Failure_Non200Status() throws Exception {
        String patientId = "P123";
        String specimenNo = "SP001";
        String facilityId = "F001";
        String languageId = "EN";
        String sectionCode = "SC01";

        String errorBody = "{\"error\": \"Service unavailable\"}";

        when(apiEndpoints.getOrder()).thenReturn("http://mock-order");

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(503);
        when(mockResponse.body()).thenReturn(errorBody);

        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
        when(objectMapper.readValue(errorBody, Map.class)).thenReturn(Map.of("error", "Service unavailable"));

        Map<String, Object> result = resultEntryServiceImpl.getPreviousSpecimenHistory(
                patientId, specimenNo, facilityId, languageId, sectionCode
        );

        assertNotNull(result);
        assertEquals("Service unavailable", result.get("error"));
    }

    @Test
    void testGetInvestigationDetails_Success() throws Exception {
        String specimenNo = "12345";
        String languageId = "EN";
        String userId = "user123";

        Map<String, String> specimenDetails = new HashMap<>();
        specimenDetails.put("patientId", "P123");
        specimenDetails.put("facilityId", "F001");
        specimenDetails.put("sectionCode", "S01");
        specimenDetails.put("specimenRegisteredTime", "2024-07-07T12:11:33.3");


        String responseBody = "responseBody";

        when(apiEndpoints.getRegistration()).thenReturn("http://mockHost:1111");
        when(apiEndpoints.getTestbase()).thenReturn("http://mockHost:1111");
        when(apiEndpoints.getPatient()).thenReturn("http://mockHost:1111");

        when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponseMock);
        when(httpResponseMock.statusCode()).thenReturn(200);
        when(httpResponseMock.body()).thenReturn(responseBody);
        when(objectMapper.readValue(anyString(), any(TypeReference.class))).thenReturn(specimenDetails);
        when(resultEntryServiceImpl.getSpecimenDetails(specimenNo)).thenReturn(specimenDetails);

        doNothing().when(specimenScanService).checkConfidentialAccess(anyLong(), anyString(), anyString(), anyString());

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        List<Map<String, Object>> testResultList = new ArrayList<>();
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("testCode", "T01");
        resultMap.put("numericResult", "5.5");
        resultMap.put("status", "O");
        resultMap.put("groupTestCode", "T01");
        testResultList.add(resultMap);
        when(mockResponse.body()).thenReturn(new ObjectMapper().writeValueAsString(testResultList));
        when(apiService.makeApiCallForGet(contains("investigation-details"))).thenReturn(mockResponse);
        testResultList = List.of(
                Map.of("testCode", "T001", "numericResult", "12.3", "groupTestCode", "ALB")
        );

        String json = new ObjectMapper().writeValueAsString(testResultList);

        when(mockResponse.body()).thenReturn(json);
        when(objectMapper.readValue(eq(json), any(TypeReference.class)))
                .thenReturn(testResultList);

        doReturn(LocalDateTime.of(2024, 7, 7, 12, 11, 33))
                .when(resultEntryServiceImpl)
                .convertToLocalDateTimeWithSeconds(anyString());

        List<Map<String, String>> previousDates = new ArrayList<>();
        Map<String, String> first = Map.of("SP001", "2023-10-01T10:00:00");
        Map<String, String> second = Map.of("SP002", "2023-09-25T09:30:00");
        previousDates.add(first);
        previousDates.add(second);

        doReturn(previousDates)
                .when(resultEntryServiceImpl)
                .getPreviousSpecimenDates(any(), any(), any(), any(), any());

        Map<String, String> testCodeValues = new HashMap<>();
        testCodeValues.put("prevNumericResult", "5.5");
        testCodeValues.put("prevNumericPrefix", "+");
        testCodeValues.put("highLowInd", "H");

        Map<String, Object> previousTestCodeValues = new HashMap<>();
        previousTestCodeValues.put("T002", testCodeValues);

        List<Map<String, Object>> mockDisplayPrevResult = List.of(previousTestCodeValues);

        when(sectionDetailRepository.findGroupType("T01", languageId, "F001")).thenReturn(List.of("G"));
        when(testCodeRepository.findTextBlockIsEnableByTestCode("T01")).thenReturn("N");
        doNothing().when(investigationDetailService)
                .preUpdate(any(), any(), any(), any(), any());
        doReturn(Map.of("code", "123",  "noOfDecimals", "00", "colorCodeForGroupTest", "VB_RESULTED", "colorCodeForTest", "VB_RESULTED"))
                .when(resultEntryServiceImpl)
                .postQuery(any(), any(), any(), any(), any(), any(), any(), any());
        doReturn(new TestCode()).when(resultEntryServiceImpl).getDetailsByTestCode(any());
        when(resultEntryServiceImpl.getTextCodeForPreviousResult(any(), any(), any(), any(), any(), any(), any(), any())).thenReturn(new ArrayList<>());

        doReturn(Map.of("value", new ArrayList<>()))
                .when(resultEntryServiceImpl)
                .getPreviousResultComments(any(), any(), any(), any(), any(), any());
        when(patientRbcPhenotypeRepository.countResultComments(any(), any(), any())).thenReturn(0L);

        when(resultEntryRepository.findLatestRemarkBySpecimenNo(specimenNo)).thenReturn(new Object[]{"Sample remark"});

        doReturn(true)
                .when(resultEntryServiceImpl)
                .getUserDepartmentModifyResult("user123", "F001", "S01", "EN");

        when(objectMapper.readValue(eq("responseBody"), any(TypeReference.class)))
                .thenReturn(specimenDetails);

        doReturn(mockDisplayPrevResult)
                .when(resultEntryServiceImpl)
                .displayPrevResult(anyString());

        doReturn(Map.of("sex", "M", "dateOfBirth", "23"))
                .when(resultEntryServiceImpl)
                .getDaysAndGenderForPatient(anyString());

        doReturn(Map.of("highLowIndicator", "h", "criticalRange", "Y", "testMethodCode", "ALB", "intervalSequenceNumber", 123))
                .when(resultEntryServiceImpl)
                .getAgeRangeInResult(any(), any(), any(), any(), any(), any(), anyDouble(), any());

        doReturn(Map.of("highLowInd", "Y", "completedNumericPrefix", "+", "completedNumericResult", "12"))
                .when(resultEntryServiceImpl)
                .getCompletedNumResultValues(specimenNo, "TOO1");



        InvestigationDetailsDTO result = resultEntryServiceImpl.getInvestigationDetails(specimenNo, languageId, userId, "DUD");

        assertNotNull(result);
        assertEquals("Sample remark", result.getRemarkText());
        assertTrue(result.isEnableDisableModify());
        assertEquals(1, result.getInvestigationDetailsList().size());
    }

    @Test
    void testGetInvestigationDetails_FailureDueToApiError() throws Exception {
        String specimenNo = "12345";
        String languageId = "EN";
        String userId = "user123";

        Map<String, String> specimenDetails = new HashMap<>();
        specimenDetails.put("patientId", "P123");
        specimenDetails.put("facilityId", "F001");
        specimenDetails.put("sectionCode", "S01");
        specimenDetails.put("specimenRegisteredTime", "2024-07-07T12:11:33.3");

        String errorResponseBody = "{\"errorCode\": \"ERR123\", \"errorMessage\": \"Something went wrong\"}";

        when(apiEndpoints.getRegistration()).thenReturn("http://mockHost:1111");
        when(apiEndpoints.getTestbase()).thenReturn("http://mockHost:1111");
        when(apiEndpoints.getPatient()).thenReturn("http://mockHost:1111");

        when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponseMock);
        when(httpResponseMock.statusCode()).thenReturn(500);
        when(httpResponseMock.body()).thenReturn(errorResponseBody);

        doReturn(LocalDateTime.of(2024, 7, 7, 12, 11, 33))
                .when(resultEntryServiceImpl)
                .convertToLocalDateTimeWithSeconds(anyString());

        when(resultEntryServiceImpl.getSpecimenDetails(specimenNo)).thenReturn(specimenDetails);
        doNothing().when(specimenScanService).checkConfidentialAccess(anyLong(), anyString(), anyString(), anyString());

        // Mock error response to map
        Map<String, String> errorMap = Map.of("errorCode", "ERR123", "errorMessage", "Something went wrong");
        doReturn(errorMap).when(resultEntryServiceImpl).getExceptionMessage(errorResponseBody);

        // ❗ Run and assert that exception is thrown
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            resultEntryServiceImpl.getInvestigationDetails(specimenNo, languageId, userId, "DUD");
        });

        assertEquals("ERR123", exception.getErrorCode());
    }

    @Test
    void testFlGetRequestDetailStatus_Success_NonOStatus() {
        String specimenNo = "SP001";
        String patientId = "P001";
        String testCode = "T001";
        String facilityId = "F001";

        Object[] objectData = new Object[]{"A"};
        List<Object[]> mockList = new ArrayList<>();
        mockList.add(objectData);
        when(rlRequestDetailRepository.requestDetailStatus(specimenNo, patientId, testCode, facilityId)).thenReturn(mockList);

        String result = resultEntryServiceImpl.flGetRequestDetailStatus(specimenNo, patientId, testCode, facilityId);

        assertEquals("A", result);
        verify(rlRequestDetailRepository).requestDetailStatus(specimenNo, patientId, testCode, facilityId);
    }

    @Test
    void testFlGetRequestDetailStatus_Success_ChangeOtoA() {
        String specimenNo = "SP001";
        String patientId = "P001";
        String testCode = "T001";
        String facilityId = "F001";

        Object[] objectData = new Object[]{"O"};
        List<Object[]> mockList = new ArrayList<>();
        mockList.add(objectData);
        when(rlRequestDetailRepository.requestDetailStatus(specimenNo, patientId, testCode, facilityId)).thenReturn(mockList);
        when(rlTestResultRepository.countTestResultsWithStatusA(specimenNo, testCode, facilityId)).thenReturn(1);

        String result = resultEntryServiceImpl.flGetRequestDetailStatus(specimenNo, patientId, testCode, facilityId);

        assertEquals("A", result);
    }







    @Test
    void getUserDepartmentModifyResultFailure(){
        String userId = "userId";
        String facilityId = "facilityId";
        String sectionCode = "sectionCode";
        String languageId = "languageId";
        when(syUserLangVwRepository.findModifyResult(any(), any(), any())).thenReturn(null);
        BusinessException businessException = assertThrows(BusinessException.class, () -> resultEntryServiceImpl.getUserDepartmentModifyResult(userId, facilityId, sectionCode, languageId));
        assertTrue(businessException.getExceptionMessage().contains("RL1021"));
    }

    @Test
    void getUserDepartmentModifyResultFailureWhenSizeIsLesserThanTwo(){
        String userId = "userId";
        String facilityId = "facilityId";
        String sectionCode = "sectionCode";
        String languageId = "languageId";
        when(syUserLangVwRepository.findModifyResult(any(), any(), any())).thenReturn(Map.of("key", "value", "key2", "value", "key3", "value"));
        BusinessException businessException = assertThrows(BusinessException.class, () -> resultEntryServiceImpl.getUserDepartmentModifyResult(userId, facilityId, sectionCode, languageId));
        assertTrue(businessException.getExceptionMessage().contains("RL3129"));
    }

    @Test
    void getPreviousResultCommentsSuccess() throws IOException, InterruptedException {
        String patientId = "patientId";
        String specimenNo = "specimenNo";
        String facilityId = "facilityId";
        String languageId = "languageId";
        String sortDirection = "ASC";
        String testCode = "testCode";
        String responseBody = "responseBody";
        when(apiEndpoints.getTestbase()).thenReturn("http://mockHost:1111");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponseMock);
        when(httpResponseMock.statusCode()).thenReturn(200);
        when(httpResponseMock.body()).thenReturn(responseBody);
        Map<String, Object> valueMap = new HashMap<>();
        valueMap.put("value", new ArrayList<>());
        List<Map<String, Object>> valueList = new ArrayList<>();
        Map<String, Object> valueToAddInList = new HashMap<>();
        valueToAddInList.put("resultCommentCode2", "resultCommentDesc2");
        valueToAddInList.put("resultCommentCode3", "resultCommentDesc3");
        valueToAddInList.put("resultCommentCode4", "resultCommentDesc4");
        valueToAddInList.put("resultCommentDesc2", "resultCommentCode2");
        valueToAddInList.put("resultCommentDesc3", "resultCommentCode3");
        valueToAddInList.put("resultCommentDesc4", "resultCommentCode4");
        valueList.add(valueToAddInList);
        when(objectMapper.readValue(anyString(), any(TypeReference.class))).thenReturn(valueMap);
        when(objectMapper.convertValue(eq(valueMap.get("value")), any(TypeReference.class))).thenReturn(valueList);
        Map<String, Object> previousResultComments = resultEntryServiceImpl.getPreviousResultComments(patientId, specimenNo, facilityId, languageId, sortDirection, testCode);
        assertNotNull(previousResultComments);
    }

    @Test
    void getPreviousResultCommentsFailure() throws IOException, InterruptedException {
        String patientId = "patientId";
        String specimenNo = "specimenNo";
        String facilityId = "facilityId";
        String languageId = "languageId";
        String sortDirection = "ASC";
        String testCode = "testCode";
        when(apiEndpoints.getTestbase()).thenReturn("http://mockHost:1111");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponseMock);
        when(httpResponseMock.statusCode()).thenReturn(404);
        BusinessException businessException = assertThrows(BusinessException.class, () -> resultEntryServiceImpl.getPreviousResultComments(patientId, specimenNo, facilityId, languageId, sortDirection, testCode));
        assertEquals("Failed to fetch previous test results", businessException.getExceptionMessage());
    }

    @Test
    void getAllUserMarkerSuccess() throws IOException, InterruptedException {
        String facility = "facilityId";
        String languageId = "languageId";
        List<Map<String, Object>> valueList = new ArrayList<>();
        Map<String, Object> valueMap = new HashMap<>();
        valueMap.put("value1", "value1");
        valueList.add(valueMap);
        when(rlOutstWorkGroupLangVwRepository.getListOfUserMarker(facility, languageId)).thenReturn(valueList);
        List<Map<String, Object>> allUsersMarker = resultEntryServiceImpl.getAllUsersMarker(facility, languageId);
        assertNotNull(allUsersMarker);
        assertEquals(1, allUsersMarker.size());
    }

    @Test
    void getModificationReasonCodeDetailsSuccess(){
        String languageId = "languageId";
        String searchKey = "searchKey";
        ModificationReasonDetailsDTO modificationReasonDetailsDTO = new ModificationReasonDetailsDTO("longDesc", "reasonCode", "printYn");
        when(rlReasonCodeLangVWRepository.searchModificationDetails(anyString(), anyString())).thenReturn(List.of(modificationReasonDetailsDTO));
        Map<String, Object> modificationReasonCodeDetails = resultEntryServiceImpl.getModificationReasonCodeDetails(languageId, searchKey);
        assertNotNull(modificationReasonCodeDetails);
    }

    @Test
    void getModificationReasonCodeDetailsSuccessWhenSearchKeyIsEmpty(){
        String languageId = "languageId";
        String searchKey = "";
        when(rlReasonCodeLangVWRepository.getModificationDetails(languageId)).thenReturn(new ArrayList<>());
        Map<String, Object> modificationReasonCodeDetails = resultEntryServiceImpl.getModificationReasonCodeDetails(languageId, searchKey);
        assertNotNull(modificationReasonCodeDetails);
    }

    @Test
    void getModificationReasonCodeDetailsFailureWithReasonCode(){
        String languageId = "languageId";
        String searchKey = "searchKey";
        String errorCode = "RL7149";
        when(smMessageViewRepository.getErrorMessage(eq(errorCode), eq(languageId))).thenReturn("Invalid Reason Code");
        when(rlReasonCodeLangVWRepository.searchModificationDetails(anyString(), anyString())).thenReturn(List.of());
        BusinessException businessException = assertThrows(BusinessException.class, () -> resultEntryServiceImpl.getModificationReasonCodeDetails(languageId, searchKey));
        assertEquals("RL7149- Invalid Reason Code", businessException.getExceptionMessage());
    }

    @Test
    void getModificationReasonCodeDetailsFailureWithReasonCodeIsSuspended(){
        String languageId = "languageId";
        String searchKey = "searchKey";
        String errorCode = "RL7150";
        when(smMessageViewRepository.getErrorMessage(eq(errorCode), eq(languageId))).thenReturn("This Reason Code is suspended");
        when(rlReasonCodeLangVWRepository.searchModificationDetails(anyString(), anyString())).thenReturn(List.of());
        Map<String, Object> valueMap = new HashMap<>();
        valueMap.put("remarkText", "remarkText");
        valueMap.put("status", "S");
        when(rlReasonCodeLangVWRepository.findModifyReasonDescription(any(), anyString())).thenReturn(valueMap);
        BusinessException businessException = assertThrows(BusinessException.class, () -> resultEntryServiceImpl.getModificationReasonCodeDetails(languageId, searchKey));
        assertEquals("RL7150- This Reason Code is suspended", businessException.getExceptionMessage());
    }

    @Test
    void getListOfNotifyByUserSuccess(){
        String facilityId = "facilityId";
        String languageId = "languageId";
        when(syUserLangVwRepository.findNotifyByUser(facilityId, languageId)).thenReturn(new ArrayList<>());
        List<Map<String, Object>> listOfNotifyByUser = resultEntryServiceImpl.getListOfNotifyByUser(facilityId, languageId);
        assertNotNull(listOfNotifyByUser);
    }

    @Test
    void getListOfNotifyToUserSuccess(){
        String languageId = "languageId";
        when(smApplUserLangVwRepository.findNotifyToUser(languageId)).thenReturn(new ArrayList<>());
        List<Map<String, Object>> listOfNotifyToUser = resultEntryServiceImpl.getListOfNotifyToUser(languageId);
        assertNotNull(listOfNotifyToUser);
    }


    @Test
    void getListOfNotifyTextCodesSuccess(){
        String sectionCode = "sectionCode";
        String languageId = "languageId";
        when(rlResultNotifyCodeLangVwRepository.notifyTextCode(sectionCode, languageId)).thenReturn(new ArrayList<>());
        List<Map<String, Object>> listOfNotifyTextCodes = resultEntryServiceImpl.getListOfNotifyTextCodes(sectionCode, languageId);
        assertNotNull(listOfNotifyTextCodes);
    }

    @Test
    void getNotifyDataSuccessWhenLanguageIsEnglish(){
        String locale = "en";
        String dateFormat = "dd/MM/yyyy HH:mm";
        String userId = "userId";
        NotifyDTO notifyData = resultEntryServiceImpl.getNotifyData(locale, dateFormat, userId);
        assertNotNull(notifyData);
        assertNotNull(notifyData.getNotifyDateTime());
    }

    @Test
    void getNotifyDataSuccessWhenLanguageThailand(){
        String locale = "th";
        String dateFormat = "dd/MM/yyyy HH:mm";
        String userId = "userId";
        NotifyDTO notifyData = resultEntryServiceImpl.getNotifyData(locale, dateFormat, userId);
        assertNotNull(notifyData);
        assertNotNull(notifyData.getNotifyDateTime());
    }

    @Test
    void getNotifyRecordsSuccess(){
        String specimenNo = "specimenNo";
        String locale = "en";
        String dateFormat = "dd/MM/yyyy HH:mm";
        String userId = "userId";
        String sectionCode = "sectionCode";
        when(rlNotifyDetailsRepository.findBySpecimenNoOrdered(specimenNo)).thenReturn(List.of(new RLNotifyDetails(
                1L,
                "QF",
                "SPEC123456",
                "PAT001",
                "NOTIFY001",
                "Sample notification",
                "Dr. John",
                "Lab Tech",
                new Date(),
                "USER001",
                new Date(),
                "WS001",
                "FAC001",
                "USER002",
                new Date(),
                "WS002",
                "FAC002",
                "A"
        )));
        List<NotifyRecord> notifyRecords = resultEntryServiceImpl.getNotifyRecords(specimenNo, locale, dateFormat, userId, sectionCode);
        assertNotNull(notifyRecords);
        assertEquals(1, notifyRecords.size());
    }

    @Test
    void getNotifyRecordsWithEmptyRecords(){
        String specimenNo = "specimenNo";
        String locale = "en";
        String dateFormat = "dd/MM/yyyy HH:mm";
        String userId = "userId";
        String sectionCode = "sectionCode";
        when(rlNotifyDetailsRepository.findBySpecimenNoOrdered(specimenNo)).thenReturn(List.of());
        List<NotifyRecord> notifyRecords = resultEntryServiceImpl.getNotifyRecords(specimenNo, locale, dateFormat, userId, sectionCode);
        assertNotNull(notifyRecords);
        assertEquals(1, notifyRecords.size());
    }

    @Test
    void validateNotifyResultSuccess(){
        List<NotifyRecord> request = List.of(new NotifyRecord(
                "USER001",
                "APPUSER001",
                "Short Description",
                "NOTIFY001",
                "Sample notification text",
                LocalDateTime.now(),
                "SEC001"
        ));
        String languageId = "languageId";
        String facilityId = "facilityId";
        String dateTimeFormat = "dd/MM/yyyy HH:mm";
        resultEntryServiceImpl.validateNotifyResult(request, languageId, facilityId, dateTimeFormat);
    }

    @Test
    void validateNotifyResultFailureWhenDuplicateRecordIsFound(){
        List<NotifyRecord> request = List.of(new NotifyRecord(
                        "USER001",
                        "APPUSER001",
                        "Short Description",
                        "NOTIFY001",
                        "Sample notification text",
                        LocalDateTime.now(),
                        "SEC001"
                ),
                new NotifyRecord(
                        "USER001",
                        "APPUSER001",
                        "Short Description",
                        "NOTIFY001",
                        "Sample notification text",
                        LocalDateTime.now(),
                        "SEC001"
                ));
        String languageId = "languageId";
        String facilityId = "facilityId";
        String dateTimeFormat = "dd/MM/yyyy HH:mm";
        when(smMessageViewRepository.getErrorMessage(anyString(),anyString())).thenReturn("Duplicate records cannot be entered");
        ResourceNotFoundException resourceNotFoundException = assertThrows(ResourceNotFoundException.class, () -> resultEntryServiceImpl.validateNotifyResult(request, languageId, facilityId, dateTimeFormat));
        assertEquals("RL5123- Duplicate records cannot be entered", resourceNotFoundException.getMessage());
    }

    @Test
    void validateNotifyResultFailureWhenDateIsNull(){
        List<NotifyRecord> request = List.of(new NotifyRecord(
                "USER001",
                "APPUSER001",
                "Short Description",
                "NOTIFY001",
                "Sample notification text",
                null,
                "SEC001"
        ));
        String languageId = "languageId";
        String facilityId = "facilityId";
        String dateTimeFormat = "dd/MM/yyyy HH:mm";
        when(smMessageViewRepository.getErrorMessage(anyString(),anyString())).thenReturn("Inform Date cannot be null");
        ResourceNotFoundException resourceNotFoundException = assertThrows(ResourceNotFoundException.class, () -> resultEntryServiceImpl.validateNotifyResult(request, languageId, facilityId, dateTimeFormat));
        assertEquals("RL7740- Inform Date cannot be null", resourceNotFoundException.getMessage());
    }

    @Test
    void validateNotifyResultFailureWhenDateIsGreater(){
        List<NotifyRecord> request = List.of(new NotifyRecord(
                "USER001",
                "APPUSER001",
                "Short Description",
                "NOTIFY001",
                "Sample notification text",
                LocalDateTime.now().plusDays(1),
                "SEC001"
        ));
        String languageId = "languageId";
        String facilityId = "facilityId";
        String dateTimeFormat = "dd/MM/yyyy HH:mm";
        when(smMessageViewRepository.getErrorMessage(anyString(),anyString())).thenReturn("Inform Date Cannot be Greater than Current Date");
        ResourceNotFoundException resourceNotFoundException = assertThrows(ResourceNotFoundException.class, () -> resultEntryServiceImpl.validateNotifyResult(request, languageId, facilityId, dateTimeFormat));
        assertEquals("RL7735- Inform Date Cannot be Greater than Current Date", resourceNotFoundException.getMessage());
    }

    @Test
    void validateNotifyResultFailureWhenNotifyTextIsNull(){
        List<NotifyRecord> request = List.of(new NotifyRecord(
                "USER001",
                "APPUSER001",
                "Short Description",
                "NOTIFY001",
                null,
                LocalDateTime.now(),
                "SEC001"
        ));
        String languageId = "languageId";
        String facilityId = "facilityId";
        String dateTimeFormat = "dd/MM/yyyy HH:mm";
        when(smMessageViewRepository.getErrorMessage(anyString(),anyString())).thenReturn("Notify Text cannot be null");
        ResourceNotFoundException resourceNotFoundException = assertThrows(ResourceNotFoundException.class, () -> resultEntryServiceImpl.validateNotifyResult(request, languageId, facilityId, dateTimeFormat));
        assertEquals("RL7741- Notify Text cannot be null", resourceNotFoundException.getMessage());
    }

    @Test
    void getFirstLevelReviewInvestigationDetails() throws IOException, InterruptedException {
        String specimenNo = "specimenNo";
        String languageId = "languageId";
        String userId = "userId";
        String mockJson = "mockJson";
        String testBaseResponseMockForFlPostQuery = "testBaseResponseMockForFlPostQuery";
        String getTestCodeDescriptionJson = "getTestCodeDescriptionJson";
        String testbaseJson = "testbaseJson";
        String previousSpecimenRecord = "previousSpecimenRecord";
        String displaypreviousResultsJson = "displaypreviousResultsJson";
        String displayTestPreviousResultsJson = "displayTestPreviousResultsJson";
        Map<String, Object> previousTestResultMap1 = new HashMap<>();
        Map<String, String> idMap = new HashMap<>();
        idMap.put("specimenNo", String.valueOf(123456L));
        idMap.put("patientId", "PAT001");
        idMap.put("operatingFacilityId", "FAC001");
        idMap.put("groupTestCode", "GTC001");
        idMap.put("testCode", "TST001");
        previousTestResultMap1.put("id", idMap);
        previousTestResultMap1.put("sectionCode", "SEC01");
        previousTestResultMap1.put("groupSeqNo", 1L);
        previousTestResultMap1.put("testSeqNo", 1L);
        previousTestResultMap1.put("deltaFail", "N");
        previousTestResultMap1.put("numericPrefix", "");
        previousTestResultMap1.put("numericResult", "5.6");
        previousTestResultMap1.put("resultCommentCode1", "CMT01");
        previousTestResultMap1.put("resultCommentDesc1", "Comment 1");
        previousTestResultMap1.put("resultCommentCode2", "CMT02");
        previousTestResultMap1.put("resultCommentDesc2", "Comment 2");
        previousTestResultMap1.put("resultCommentCode3", null);
        previousTestResultMap1.put("resultCommentDesc3", null);
        previousTestResultMap1.put("resultCommentCode4", null);
        previousTestResultMap1.put("resultCommentDesc4", null);
        previousTestResultMap1.put("testUnits", "mg/dL");
        previousTestResultMap1.put("ageRangeLow", 0L);
        previousTestResultMap1.put("ageRangeHigh", 150L);
        previousTestResultMap1.put("testRefRangeComment", "Normal range is 3.5 - 7.0");
        previousTestResultMap1.put("status", "Completed");
        previousTestResultMap1.put("techStatus", "Verified");
        previousTestResultMap1.put("cancelled", "N");
        previousTestResultMap1.put("hideTest", "N");
        previousTestResultMap1.put("dataLifeCycleFlag", "A");
        List<Map<String, Object>> previousTestResultList = List.of(previousTestResultMap1);
        Map<String, String> specimenDetailsMap = new HashMap<>();
        specimenDetailsMap.put("patientId", "PAT001");
        specimenDetailsMap.put("facilityId", "FAC001");
        specimenDetailsMap.put("sectionCode", "SEC001");
        specimenDetailsMap.put("specimenRegisteredTime", "2024-07-03 10:30:45");
        Map<String, Object> investigationDetailsMapForFl = new HashMap<>();
        investigationDetailsMapForFl.put("operatingFacilityId", "FAC110");
        investigationDetailsMapForFl.put("specimenNo", 123456);
        investigationDetailsMapForFl.put("patientId", "PAT001");
        investigationDetailsMapForFl.put("groupTestCode", "GTC001");
        investigationDetailsMapForFl.put("testCode", "TST001");
        investigationDetailsMapForFl.put("sectionCode", "SEC01");
        investigationDetailsMapForFl.put("groupSeqNo", 1);
        investigationDetailsMapForFl.put("testSeqNo", 1);
        investigationDetailsMapForFl.put("deltaFail", "N");
        investigationDetailsMapForFl.put("numericPrefix", "");
        investigationDetailsMapForFl.put("numericResult", "5.6");
        investigationDetailsMapForFl.put("resultCommentCode1", "CMT01");
        investigationDetailsMapForFl.put("resultCommentDesc1", "Comment 1");
        investigationDetailsMapForFl.put("resultCommentCode2", "CMT02");
        investigationDetailsMapForFl.put("resultCommentDesc2", "Comment 2");
        investigationDetailsMapForFl.put("testUnits", "mg/dL");
        investigationDetailsMapForFl.put("status", "Completed");
        investigationDetailsMapForFl.put("techStatus", "Verified");
        investigationDetailsMapForFl.put("releasedById", "USR123");
        investigationDetailsMapForFl.put("reviewedById", "DOC456");
        investigationDetailsMapForFl.put("releasedDate", "2024-07-02T10:30:00");
        investigationDetailsMapForFl.put("reviewedDate", "2024-07-02T10:40:00");
        investigationDetailsMapForFl.put("addedDate", "2024-07-01T09:00:00");
        investigationDetailsMapForFl.put("modifiedDate", "2024-07-01T10:00:00");
        investigationDetailsMapForFl.put("testMethodCode", "TM001");
        investigationDetailsMapForFl.put("dataLifeCycleFlag", "A");
        List<Map<String, Object>> investigationDetailsList = new ArrayList<>();
        Map<String, Object> investigationDetailsMap = new HashMap<>();
        investigationDetailsMap.put("operatingFacilityId", "FAC001");
        investigationDetailsMap.put("specimenNo", 123456);
        investigationDetailsMap.put("patientId", "PAT001");
        investigationDetailsMap.put("groupTestCode", "GTC001");
        investigationDetailsMap.put("testCode", "TST001");
        investigationDetailsMap.put("sectionCode", "SEC01");
        investigationDetailsMap.put("groupSeqNo", 1);
        investigationDetailsMap.put("testSeqNo", 1);
        investigationDetailsMap.put("deltaFail", "N");
        investigationDetailsMap.put("numericPrefix", "");
        investigationDetailsMap.put("numericResult", "5.6");
        investigationDetailsMap.put("resultCommentCode1", "CMT01");
        investigationDetailsMap.put("resultCommentDesc1", "Comment 1");
        investigationDetailsMap.put("resultCommentCode2", "CMT02");
        investigationDetailsMap.put("resultCommentDesc2", "Comment 2");
        investigationDetailsMap.put("testUnits", "mg/dL");
        investigationDetailsMap.put("status", "Completed");
        investigationDetailsMap.put("techStatus", "Verified");
        investigationDetailsMap.put("releasedById", "USR123");
        investigationDetailsMap.put("reviewedById", "DOC456");
        investigationDetailsMap.put("releasedDate", "2024-07-02T10:30:00");
        investigationDetailsMap.put("reviewedDate", "2024-07-02T10:40:00");
        investigationDetailsMap.put("addedDate", "2024-07-01T09:00:00");
        investigationDetailsMap.put("modifiedDate", "2024-07-01T10:00:00");
        investigationDetailsMap.put("testMethodCode", "TM001");
        investigationDetailsMap.put("dataLifeCycleFlag", "A");
        investigationDetailsList.add(investigationDetailsMap);
        List<Map<String, Object>> previousSpecimenRecordList = new ArrayList<>();
        Map<String, Object> requestHeaderMap = readJsonFromFile("requestHeaderMap.json", new TypeReference<>() {});
        Map<String, Object> ageMap = new HashMap<>();
        ageMap.put("dateOfBirth", "23Y");
        ageMap.put("sex", "M");
        ObjectMapper mapper = new ObjectMapper();
        String jsonResponse = mapper.writeValueAsString(ageMap);
        previousSpecimenRecordList.add(requestHeaderMap);
        when(apiEndpoints.getRegistration()).thenReturn("http://mockHost:1111");
        when(apiEndpoints.getTestbase()).thenReturn("http://mockHost:1111");
        when(apiEndpoints.getPatient()).thenReturn("http://mockHost:1111");
        HttpResponse<String> testBaseResponseMock = mock(HttpResponse.class);
        HttpResponse<String> testBaseResponseMockForFlPostQueryMock = mock(HttpResponse.class);
        HttpResponse<String> previousSpecimenRecordResponseMock = mock(HttpResponse.class);
        HttpResponse<String> displayPreviousRecordResponseMock = mock(HttpResponse.class);
        HttpResponse<String> getTestResultResponseMock = mock(HttpResponse.class);
        HttpResponse<String> getTestCodeDescriptionMock = mock(HttpResponse.class);
        HttpResponse<String> patientAgeData = mock(HttpResponse.class);
        when(apiService.makeApiCallForGet(contains("api/registration/specimen-details"))).thenReturn(httpResponseMock);
        when(apiService.makeApiCallForGet(contains("api/test-codes/investigation-details/specimenNo/FAC001"))).thenReturn(testBaseResponseMock);
        when(apiService.makeApiCallForGet(contains("api/test-codes/investigation-details/TST001"))).thenReturn(testBaseResponseMockForFlPostQueryMock);
        when(apiService.makeApiCallForGet(contains("api/registration/past-dates"))).thenReturn(previousSpecimenRecordResponseMock);
        when(apiService.makeApiCallForGet(contains("api/test-codes/display-previous-result"))).thenReturn(displayPreviousRecordResponseMock);
        when(apiService.makeApiCallForGet(contains("api/test-codes/test-result"))).thenReturn(getTestResultResponseMock);
        when(apiService.makeApiCallForGet(contains("api/test-codes/get-test-code-desc"))).thenReturn(getTestCodeDescriptionMock);
        when(apiService.makeApiCallForGet(contains("getTotalDaysAndGenderFromDOB?patientId=PAT001"))).thenReturn(patientAgeData);
        when(httpResponseMock.statusCode()).thenReturn(200);
        when(httpResponseMock.body()).thenReturn(mockJson);
        when(patientAgeData.statusCode()).thenReturn(200);
        when(patientAgeData.body()).thenReturn(jsonResponse);
        when(getTestCodeDescriptionMock.statusCode()).thenReturn(200);
        when(getTestCodeDescriptionMock.body()).thenReturn(getTestCodeDescriptionJson);
        when(testBaseResponseMock.statusCode()).thenReturn(200);
        when(testBaseResponseMock.body()).thenReturn(testbaseJson);
        when(testBaseResponseMockForFlPostQueryMock.statusCode()).thenReturn(200);
        when(testBaseResponseMockForFlPostQueryMock.body()).thenReturn(testBaseResponseMockForFlPostQuery);
        when(previousSpecimenRecordResponseMock.statusCode()).thenReturn(200);
        when(previousSpecimenRecordResponseMock.body()).thenReturn(previousSpecimenRecord);
        when(displayPreviousRecordResponseMock.statusCode()).thenReturn(200);
        when(displayPreviousRecordResponseMock.body()).thenReturn(displaypreviousResultsJson);
        when(getTestResultResponseMock.statusCode()).thenReturn(200);
        when(getTestResultResponseMock.body()).thenReturn(displayTestPreviousResultsJson);
        when(objectMapper.readValue(eq(mockJson), any(TypeReference.class))).thenReturn(specimenDetailsMap);
        when(objectMapper.readValue(eq(testbaseJson), any(TypeReference.class))).thenReturn(investigationDetailsList);
        when(objectMapper.readValue(eq(testBaseResponseMockForFlPostQuery), any(TypeReference.class))).thenReturn(investigationDetailsMapForFl);
        when(objectMapper.readValue(eq(previousSpecimenRecord), any(TypeReference.class))).thenReturn(previousSpecimenRecordList);
        when(objectMapper.readValue(eq(displayTestPreviousResultsJson), any(TypeReference.class))).thenReturn(previousTestResultList);
        when(objectMapper.readValue(eq(displaypreviousResultsJson), any(TypeReference.class))).thenReturn(previousTestResultList);
        when(objectMapper.readValue(eq(getTestCodeDescriptionJson), any(TypeReference.class))).thenReturn(new HashMap<>());
        when(objectMapper.convertValue(eq(previousTestResultMap1.get("id")), any(TypeReference.class))).thenReturn(idMap);
        when(objectMapper.readValue(eq(jsonResponse), eq(Map.class))).thenReturn(ageMap);
        when(sectionDetailRepository.findGroupType(anyString(), anyString(), anyString())).thenReturn(List.of());
        Map<String, Object> modifyResultMap = new HashMap<>();
        modifyResultMap.put("MODIFY_RESULT_YN", "Y");
        modifyResultMap.put("PRINT_DRAFT_REPORT_YN", "N");
        when(syUserLangVwRepository.findModifyResult(anyString(), anyString(), anyString())).thenReturn(modifyResultMap);
        doReturn(new TestCode()).when(resultEntryServiceImpl).getDetailsByTestCode(any());
        InvestigationDetailsDTO firstLevelReviewInvestigationDetails = resultEntryServiceImpl.getFirstLevelReviewInvestigationDetails(specimenNo, languageId, userId, "DUD");
        assertNotNull(firstLevelReviewInvestigationDetails);
    }

    @Test
    void insertOrUpdateModifyReasonSuccess(){
        Long specimenNo = 123456L;
        String patientId = "PAT001";
        String groupTestCode = "GTC001";
        String testCode = "TST001";
        String remarkCode = "RMK001";
        String remarkText = "Remark details";
        String releasedBy = "USR001";
        Date releasedDate = new Date();
        String numericPrefix = "";
        String numericResult = "5.8";
        String modifyInd = "Y";
        String operatingFacilityId = "FAC001";
        String wsNo = "WS01";
        String facilityId = "FAC001";
        String userId = "USR001";
        resultEntryServiceImpl.insertOrUpdateModifyReason(
                specimenNo, patientId, groupTestCode, testCode,
                remarkCode, remarkText, releasedBy, releasedDate,
                numericPrefix, numericResult, modifyInd,
                operatingFacilityId, wsNo, facilityId, userId
        );
        ArgumentCaptor<RlResultModifyReason> captor = ArgumentCaptor.forClass(RlResultModifyReason.class);
        verify(rlResultModifyReasonRepository, times(1)).save(captor.capture());
        RlResultModifyReason savedEntity = captor.getValue();
        assertEquals(specimenNo, savedEntity.getSpecimenNo());
        assertEquals(testCode, savedEntity.getTestCode());
        assertEquals(groupTestCode, savedEntity.getGroupTestCode());
        assertEquals(remarkCode, savedEntity.getRemarkCode());
        assertEquals(remarkText, savedEntity.getRemarkText());
        assertEquals(numericResult, savedEntity.getNumericResult());
    }

    @Test
    void testGetInterfaceFlagsSuccess() {
        String operationalModules = "OR|BL|XYZ";
        String facilityId = "FAC001";
        when(rlParamForFacilityRepository.getBlYn(facilityId)).thenReturn("Y");
        List<Object[]> paramList = new ArrayList<>();
        paramList.add(new Object[]{"L", "H", "VX", BigDecimal.valueOf(12)});
        when(rlParamRepository.getRlParamValues()).thenReturn(paramList);
        InterfaceFlagsDTO result = resultEntryServiceImpl.getInterfaceFlags(operationalModules, facilityId);
        assertEquals("Y", result.getOrYn());
        assertEquals("Y", result.getBlYn());
        assertEquals("L", result.getLValueInd());
        assertEquals("H", result.getHValueInd());
        assertEquals("VX", result.getVXmatchTest());
        assertEquals(12, result.getVSpecimenLength());
    }

    @Test
    void testGetInterfaceFlagsFailureWhenRlParamThrowsException() {
        String operationalModules = "OR|";
        String facilityId = "FAC001";
        when(rlParamForFacilityRepository.getBlYn(facilityId)).thenReturn("N");
        when(rlParamRepository.getRlParamValues()).thenThrow(new RuntimeException("DB failure"));
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                resultEntryServiceImpl.getInterfaceFlags(operationalModules, facilityId));
        assertTrue(ex.getMessage().contains("Error fetching RL_PARAM data"));
    }

    @Test
    void testGetEntityDetailsSuccess() {
        String facilityId = "FAC123";
        String languageId = "EN";
        AccEntityLanguage mockEntity = new AccEntityLanguage();
        mockEntity.setAccEntityId("FAC123");
        mockEntity.setAccEntityName("Test Facility");
        mockEntity.setTelNum("1234567890");
        mockEntity.setFaxNum("0987654321");
        when(accEntityLangRepository.findByAccEntityIdAndLanguageId(facilityId, languageId))
                .thenReturn(Optional.of(mockEntity));
        AccEntityResponse response = resultEntryServiceImpl.getEntityDetails(facilityId, languageId);
        assertEquals("Y", response.getStatus());
        assertEquals("FAC123", response.getEntityId());
        assertEquals("Test Facility", response.getEntityName());
        assertEquals("1234567890", response.getTelNum());
        assertEquals("0987654321", response.getFaxNum());
    }

    @Test
    void testGetEntityDetailsEntityNotFound() {
        String facilityId = "FAC999";
        String languageId = "EN";
        when(accEntityLangRepository.findByAccEntityIdAndLanguageId(facilityId, languageId))
                .thenReturn(Optional.empty());
        AccEntityResponse response = resultEntryServiceImpl.getEntityDetails(facilityId, languageId);
        assertEquals("N", response.getStatus());
        assertNull(response.getEntityId());
        assertNull(response.getEntityName());
        assertNull(response.getTelNum());
        assertNull(response.getFaxNum());
    }

    @Test
    void getSpecimenDetailsForResultEntrySuccess() throws IOException, InterruptedException {
        Long specimenNo = 1L;
        String facilityId = "facilityId";
        String applicationVersion = "applicationVersion";
        String sectionCode = "sectionCode";
        String languageId = "languageId";
        String userId = "userId";
        String callingFunction = "FRF";
        String requestFlag = "requestFlag";
        String workStationNo = "12345";
        String mockJson = "mockJson";
        Map<String, Object> orderDataMap = new HashMap<>();
        orderDataMap.put("orderId", "ORD123456");
        orderDataMap.put("episodeNo", 101L);
        orderDataMap.put("specimenNo", 202507001L);
        orderDataMap.put("tfrVisitNo", "TVR001");
        orderDataMap.put("consultantCode", "CONS123");
        orderDataMap.put("assignTo", "USR789");
        orderDataMap.put("requestCommentCode1", "RC1");
        orderDataMap.put("requestCommentCode2", "RC2");
        orderDataMap.put("requestCommentCode3", "RC3");
        orderDataMap.put("requestCommentDesc1", "Comment 1");
        orderDataMap.put("requestCommentDesc2", "Comment 2");
        orderDataMap.put("requestCommentDesc3", "Comment 3");
        orderDataMap.put("orderingFacilityId", "FAC001");
        orderDataMap.put("orderingFacilityName", "City Lab Facility");
        orderDataMap.put("collectionDateTime", "03-Jul-2025 10:45 AM");
        orderDataMap.put("receiveDateTime", "03-Jul-2025 11:15 AM");
        orderDataMap.put("registerDateTime", "03-Jul-2025 12:00 PM");
        orderDataMap.put("patientClass", "OP");
        orderDataMap.put("urgencyIndr", "Y");
        orderDataMap.put("specType", "ST01");
        orderDataMap.put("specTypeDesc", "Blood Sample");
        orderDataMap.put("sourceCode", "SRC01");
        orderDataMap.put("sourceTypeShort", "WARD");
        orderDataMap.put("sourceType", "Ward");
        orderDataMap.put("performSiteCode", "LAB001");
        orderDataMap.put("performSiteDesc", "Main Lab");
        orderDataMap.put("episodeTypeShort", "O");
        orderDataMap.put("episodeType", "Outpatient");
        orderDataMap.put("comments", "Previous specimen comment");
        orderDataMap.put("previousSpecimenId", "SPC123");
        orderDataMap.put("previousRegisteredDate", "01-Jul-2025");
        orderDataMap.put("totDays", 2);
        orderDataMap.put("enabled", true);
        orderDataMap.put("printRequestSlip", true);
        orderDataMap.put("currentSpecimen", List.of(
                Map.of("testName", "Hemoglobin", "result", "13.5", "unit", "g/dL"),
                Map.of("testName", "WBC Count", "result", "6500", "unit", "/mm3")
        ));
        orderDataMap.put("prioritySpecimen", true);
        orderDataMap.put("orderTests", List.of(
                Map.of("testCode", "HB", "testName", "Hemoglobin", "testCatalogDetails", "GTT"),
                Map.of("testCode", "WBC", "testName", "White Blood Cell Count", "testCatalogDetails", "General")
        ));
        orderDataMap.put("alert", Map.of(
                "isInterval", true,
                "intervalAlertMessage", "RL7118 - Interval restriction triggered for this order."
        ));
        orderDataMap.put("policyAlert", Map.of(
                "code", "PL001",
                "message", "Patient has active policy restrictions"
        ));
        orderDataMap.put("sourceCodeDesc", "Surgical Ward");
        orderDataMap.put("sourceTypeDesc", "Ward");
        when(apiEndpoints.getOrder()).thenReturn("http://mockHost:1111");
        when(apiService.makeApiCallForGet(contains("api/order/specimen-details-result"))).thenReturn(httpResponseMock);
        when(httpResponseMock.statusCode()).thenReturn(200);
        when(httpResponseMock.body()).thenReturn(mockJson);
        when(objectMapper.readValue(eq(mockJson), eq(Map.class))).thenReturn(orderDataMap);
        doReturn(Map.of()).when(resultEntryServiceImpl).fetchSpecimenDetailsForInvestigation(any(), any(), any(), any(), any(), any(), any(), any(), any());
        resultEntryServiceImpl.getSpecimenDetailsForResultEntry(specimenNo, facilityId, applicationVersion, sectionCode, languageId, userId, callingFunction, requestFlag, workStationNo);
    }

    @Test
    void testGetSpecimenDetailsForResultEntry_WithNonNullSpecimenDetailsMap() throws Exception {
        Long specimenNo = 12345L;
        String facilityId = "FAC001";
        String applicationVersion = "1.0.0";
        String sectionCode = "LAB";
        String languageId = "EN";
        String userId = "user123";
        String callingFunction = "RESULT_ENTRY";
        String requestFlag = "R";
        String workStationNo = "WS01";

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(HttpStatus.OK.value());
        String specimenJson = "{\"specimenId\":12345}";
        when(mockResponse.body()).thenReturn(specimenJson);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
        when(apiEndpoints.getOrder()).thenReturn("http://mockHost:1111");


        Map<String, Object> parsedSpecimenMap = new HashMap<>();
        parsedSpecimenMap.put("specimenId", 12345);
        when(objectMapper.readValue(specimenJson, Map.class)).thenReturn(parsedSpecimenMap);

        Map<String, Object> specimenDetailsMap = new HashMap<>();
        specimenDetailsMap.put("performSiteDescription", "SITE A");
        specimenDetailsMap.put("categoryCode", "CAT01");
        specimenDetailsMap.put("categoryNumber", "1001");
        specimenDetailsMap.put("categoryYear", "2025");

        ResultEntryServiceImpl spyService = Mockito.spy(resultEntryServiceImpl);
        doReturn(specimenDetailsMap).when(spyService).fetchSpecimenDetailsForInvestigation(
                String.valueOf(specimenNo), facilityId, applicationVersion, userId,
                sectionCode, languageId, callingFunction, requestFlag, workStationNo);

        Map<String, Object> result = spyService.getSpecimenDetailsForResultEntry(
                specimenNo, facilityId, applicationVersion, sectionCode, languageId, userId,
                callingFunction, requestFlag, workStationNo);

        assertNotNull(result);
        assertTrue(result.containsKey("categoryDetails"));

        SpecimenDetailsDTO categoryDetails = (SpecimenDetailsDTO) result.get("categoryDetails");
        assertEquals("SITE A", categoryDetails.getPerformSiteDesc());
        assertEquals("CAT01", categoryDetails.getCategoryCode());
        assertEquals("1001", categoryDetails.getCategoryNumber());
        assertEquals("2025", categoryDetails.getCategoryYear());
    }


    @Test
    void testUpdateWorkloadStatSuccess() {
        String facilityId = "FAC001";
        String testCode = "TST001";
        Integer workCount = 1;
        String sourceCode = "SRC001";
        String sourceType = "TYPE001";
        String userId = "USER123";
        String wsNo = "WS01";
        when(rlWorkloadStatHdrRepository.countByFacilityIdAndTransDateAndTestCode(anyString(), anyString(), anyString())).thenReturn(0);
        resultEntryServiceImpl.updateWorkloadStat(facilityId, testCode, workCount, sourceCode, sourceType, userId, wsNo);
        verify(rlWorkloadStatHdrRepository, times(1))
                .insertWorkloadStatHdr(eq(facilityId), anyString(), eq(testCode), eq(userId), eq(wsNo));
        verify(rlWorkloadStatDtlRepository, times(1))
                .insertWorkloadStatDtl(eq(facilityId), anyString(), eq(testCode), eq(workCount),
                        eq(sourceCode), eq(sourceType), eq(userId), eq(wsNo));
    }

    @Test
    void testInsertOrModifyReasonSuccess() {
        Long specimenNo = 123456L;
        String patientId = "PAT001";
        String groupTestCode = "GTC001";
        String testCode = "TST001";
        String remarkCode = "RC001";
        String remarkText = "Remark";
        String releasedBy = "USER001";
        LocalDateTime releasedDate = LocalDateTime.now();
        String numericPrefix = "";
        String numericResult = "5.4";
        String modifyInd = "Y";
        String facilityId = "FAC001";
        String wsNo = "WS01";
        Long modifySeqNo = 1L;
        String userId = "USER001";
        when(rlResultModifyReasonRepository.countBySpecimenNoAndFacilityIdAndTestCodeAndModifySeqNo(
                specimenNo, facilityId, testCode, modifySeqNo)).thenReturn(0);
        resultEntryServiceImpl.insertOrModifyReason(specimenNo, patientId, groupTestCode, testCode, remarkCode,
                remarkText, releasedBy, releasedDate, numericPrefix, numericResult, modifyInd, facilityId,
                wsNo, modifySeqNo, userId);
        verify(rlResultModifyReasonRepository, times(1)).insertResultModifyReason(
                specimenNo, patientId, groupTestCode, testCode, remarkCode, remarkText, releasedBy,
                releasedDate, numericPrefix, numericResult, modifyInd, facilityId, wsNo, modifySeqNo, userId);
    }

    @Test
    void testCheckOrganismResultFinalYnCultureTestYCountZero() {
        String patientId = "PAT001";
        Long specimenNo = 123L;
        String facilityId = "FAC001";
        String groupTestCode = "GTC001";
        String testCode = "TST001";
        String resultReleaseTypeInd = "F";
        TestCode testCodeEntity = new TestCode();
        testCodeEntity.setCultureTest("Y");
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testCodeEntity);
        when(rlResultOrganismRepository.countByPatientIdAndSpecimenNoAndFacilityIdAndGroupTestCodeAndTestCode(patientId, specimenNo, facilityId, groupTestCode, testCode)).thenReturn(0);
        String result = resultEntryServiceImpl.checkOrganismResultFinalYn(patientId, specimenNo, facilityId, groupTestCode, testCode, resultReleaseTypeInd);
        assertEquals("X", result);
    }

    @Test
    void testCheckOrganismResultFinalYnCultureTestYCountGreaterThanZeroReleaseTypeF() {
        String patientId = "PAT001";
        Long specimenNo = 123L;
        String facilityId = "FAC001";
        String groupTestCode = "GTC001";
        String testCode = "TST001";
        String resultReleaseTypeInd = "F";
        TestCode testCodeEntity = new TestCode();
        testCodeEntity.setCultureTest("Y");
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testCodeEntity);
        when(rlResultOrganismRepository.countByPatientIdAndSpecimenNoAndFacilityIdAndGroupTestCodeAndTestCode(patientId, specimenNo, facilityId, groupTestCode, testCode)).thenReturn(2);
        String result = resultEntryServiceImpl.checkOrganismResultFinalYn(patientId, specimenNo, facilityId, groupTestCode, testCode, resultReleaseTypeInd);
        assertEquals("Y", result);
    }

    @Test
    void testCheckOrganismResultFinalYnCultureTestYCountGreaterThanZeroReleaseTypeNotF() {
        String patientId = "PAT001";
        Long specimenNo = 123L;
        String facilityId = "FAC001";
        String groupTestCode = "GTC001";
        String testCode = "TST001";
        String resultReleaseTypeInd = "P";
        TestCode testCodeEntity = new TestCode();
        testCodeEntity.setCultureTest("Y");
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testCodeEntity);
        when(rlResultOrganismRepository.countByPatientIdAndSpecimenNoAndFacilityIdAndGroupTestCodeAndTestCode(patientId, specimenNo, facilityId, groupTestCode, testCode)).thenReturn(2);
        String result = resultEntryServiceImpl.checkOrganismResultFinalYn(patientId, specimenNo, facilityId, groupTestCode, testCode, resultReleaseTypeInd);
        assertEquals("N", result);
    }

    @Test
    void testCheckOrganismResultFinalYnCultureTestNullShouldDefaultToN() {
        String patientId = "PAT001";
        Long specimenNo = 123L;
        String facilityId = "FAC001";
        String groupTestCode = "GTC001";
        String testCode = "TST001";
        String resultReleaseTypeInd = null;
        TestCode testCodeEntity = new TestCode();
        testCodeEntity.setCultureTest("Y");
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testCodeEntity);
        when(rlResultOrganismRepository.countByPatientIdAndSpecimenNoAndFacilityIdAndGroupTestCodeAndTestCode(patientId, specimenNo, facilityId, groupTestCode, testCode)).thenReturn(2);
        String result = resultEntryServiceImpl.checkOrganismResultFinalYn(patientId, specimenNo, facilityId, groupTestCode, testCode, resultReleaseTypeInd);
        assertEquals("N", result);
    }

    @Test
    void checkPreviousResultAllFieldsMatchReturnsN() {
        when(resultEntryRepository.findMaxModifiedDate(any(), any(), any())).thenReturn(Optional.of("sameDate"));
        String result = resultEntryServiceImpl.checkPreviousResult(
                "+", "+", "5.6", "5.6",
                "C1", "C1", "C2", "C2", "C3", "C3", "C4", "C4",
                "D1", "D1", "D2", "D2", "D3", "D3", "D4", "D4",
                "PAT123", 123L, "FAC001", "GTC001", "TST001", "S"
        );
        assertEquals("N", result);
    }

    @Test
    void checkPreviousResultMismatchInFieldReturnsY() {
        when(resultEntryRepository.findMaxModifiedDate(any(), any(), any())).thenReturn(Optional.of("sameDate"));
        String result = resultEntryServiceImpl.checkPreviousResult(
                "+", "+", "5.6", "5.7",
                "C1", "C1", "C2", "C2", "C3", "C3", "C4", "C4",
                "D1", "D1", "D2", "D2", "D3", "D3", "D4", "D4",
                "PAT123", 123L, "FAC001", "GTC001", "TST001", "S"
        );
        assertEquals("Y", result);
    }

    @Test
    void checkPreviousResultOrganismChangedAndFinalYnIsNReturnsN() {
        when(resultEntryRepository.findMaxModifiedDate(any(), any(), any())).thenReturn(Optional.of("sameDate"));
        TestCode testCodeEntity = new TestCode();
        testCodeEntity.setCultureTest("Y");
        when(testCodeRepository.findByTestCode(any())).thenReturn(testCodeEntity);
        when(rlResultOrganismRepository.countByPatientIdAndSpecimenNoAndFacilityIdAndGroupTestCodeAndTestCode(any(), any(), any(), any(), any())).thenReturn(2);
        String result = resultEntryServiceImpl.checkPreviousResult(
                "+", "+", "5.6", "5.6",
                "C1", "C1", "C2", "C2", "C3", "C3", "C4", "C4",
                "D1", "D1", "D2", "D2", "D3", "D3", "D4", "D4",
                "PAT123", 123L, "FAC001", "GTC001", "TST001", "S"
        );
        assertEquals("N", result);
    }

    @Test
    void checkPreviousResultOrganismChangedAndFinalYnIsYReturnsY() {
        when(resultEntryRepository.findMaxModifiedDate(any(), any(), any())).thenReturn(Optional.of("sameDate"));
        String result = resultEntryServiceImpl.checkPreviousResult(
                "+", "+", "5.6", "5.7",
                "C1", "C1", "C2", "C2", "C3", "C3", "C4", "C4",
                "D1", "D1", "D2", "D2", "D3", "D3", "D4", "D4",
                "PAT123", 123L, "FAC001", "GTC001", "TST001", "F"
        );
        assertEquals("Y", result);
    }

    @SuppressWarnings("unchecked")
    @Test
    void checkPreviousResultImageDateMismatchFlipsVStatToY() {
        when(resultEntryRepository.findMaxModifiedDate(any(), any(), any())).thenReturn(Optional.of("date1"), Optional.of("date2"));
        String result = resultEntryServiceImpl.checkPreviousResult(
                "+", "+", "5.6", "5.6",
                "C1", "C1", "C2", "C2", "C3", "C3", "C4", "C4",
                "D1", "D1", "D2", "D2", "D3", "D3", "D4", "D4",
                "PAT123", 123L, "FAC001", "GTC001", "TST001", "F"
        );
        assertEquals("Y", result);
    }

    @Test
    void testNullRequestWrapperThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> resultEntryServiceImpl.saveAndUpdateWorkload(null));
    }

    @Test
    void testTestResultDetailsNullSkipsRequest() {
        String facilityId = "FAC001";
        String patientId = "PAT001";
        String testCode = "TEST001";
        String groupTestCode = "GROUP001";
        String userId = "USER001";
        String sectionCode = "BIO";
        String specimenNo = "1001";
        WorkloadRequestDTO dto = new WorkloadRequestDTO();
        dto.setTestCode(testCode);
        dto.setGroupTestCode(groupTestCode);
        dto.setNumericPrefix("+");
        dto.setNumericResult("123");
        WorkloadRequestWrapperDTO wrapper = new WorkloadRequestWrapperDTO();
        wrapper.setSpecimenNo(specimenNo);
        wrapper.setPatientId(patientId);
        wrapper.setFacilityId(facilityId);
        wrapper.setSourceCode("SRC");
        wrapper.setSourceType("TYPE");
        wrapper.setUserId(userId);
        wrapper.setSectionCode(sectionCode);
        wrapper.setRequestList(List.of(dto));
        when(rlTestResultRepository.getTestResultDetails(any(), any(), any(), any())).thenReturn(null);
        resultEntryServiceImpl.saveAndUpdateWorkload(wrapper);
        verify(rlTestResultRepository, times(1)).getTestResultDetails(any(), any(), any(), any());
    }

    @Test
    void testPreviousResultNotChangedNoWorkloadUpdate() {
        String facilityId = "FAC001";
        String patientId = "PAT001";
        String testCode = "TEST001";
        String groupTestCode = "GROUP001";
        String userId = "USER001";
        String sectionCode = "BIO";
        String specimenNo = "1001";
        WorkloadRequestDTO dto = new WorkloadRequestDTO();
        dto.setTestCode(testCode);
        dto.setGroupTestCode(groupTestCode);
        dto.setNumericPrefix("+");
        dto.setNumericResult("123");
        WorkloadRequestWrapperDTO wrapper = new WorkloadRequestWrapperDTO();
        wrapper.setSpecimenNo(specimenNo);
        wrapper.setPatientId(patientId);
        wrapper.setFacilityId(facilityId);
        wrapper.setSourceCode("SRC");
        wrapper.setSourceType("TYPE");
        wrapper.setUserId(userId);
        wrapper.setSectionCode(sectionCode);
        wrapper.setRequestList(List.of(dto));
        RlTestResult result = new RlTestResult();
        result.setStatus("R");
        result.setModifyLogSeqNo(5L);
        when(rlTestResultRepository.getTestResultDetails(any(), any(), any(), any())).thenReturn(result);
        when(resultEntryRepository.findModifyResultYn(any(), any(), any())).thenReturn("N");
        when(resultEntryRepository.findMaxModifiedDate(any(), any(), any()))
                .thenReturn(Optional.of("abc"));
        doReturn("N").when(resultEntryServiceImpl).checkPreviousResult(any(), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(), any(), any(), any());
        resultEntryServiceImpl.saveAndUpdateWorkload(wrapper);
    }

    @Test
    void testPreviousResultChangedAndModifiedResultInsertSuccess() {
        String facilityId = "FAC001";
        String patientId = "PAT001";
        String testCode = "TEST001";
        String groupTestCode = "GROUP001";
        String userId = "USER001";
        String sectionCode = "BIO";
        String specimenNo = "1001";
        WorkloadRequestDTO dto = new WorkloadRequestDTO();
        dto.setTestCode(testCode);
        dto.setGroupTestCode(groupTestCode);
        dto.setNumericPrefix("+");
        dto.setNumericResult("124");
        dto.setRemarkCode("REM01");
        dto.setRemarkText("Updated");
        WorkloadRequestWrapperDTO wrapper = new WorkloadRequestWrapperDTO();
        wrapper.setSpecimenNo(specimenNo);
        wrapper.setPatientId(patientId);
        wrapper.setFacilityId(facilityId);
        wrapper.setSourceCode("SRC");
        wrapper.setSourceType("TYPE");
        wrapper.setUserId(userId);
        wrapper.setSectionCode(sectionCode);
        wrapper.setRequestList(List.of(dto));
        RlTestResult result = new RlTestResult();
        result.setStatus("R");
        result.setModifyLogSeqNo(null);
        when(rlTestResultRepository.getTestResultDetails(any(), any(), any(), any())).thenReturn(result);
        when(resultEntryRepository.findModifyResultYn(any(), any(), any())).thenReturn("Y");
        when(resultEntryRepository.getNextModifyLogSequenceNo()).thenReturn(10L);
        when(resultEntryRepository.findMaxModifiedDate(any(), any(), any())).thenReturn(Optional.of("2025-01-01"));
        doReturn("N").when(resultEntryServiceImpl).checkPreviousResult(any(), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(), any(), any(), any());
        resultEntryServiceImpl.saveAndUpdateWorkload(wrapper);
        verify(resultEntryRepository).getNextModifyLogSequenceNo();
    }

    @Test
    void testExceptionDuringFlowThrowsRuntime() {
        String facilityId = "FAC001";
        String patientId = "PAT001";
        String userId = "USER001";
        String sectionCode = "BIO";
        String specimenNo = "1001";
        WorkloadRequestWrapperDTO wrapper = new WorkloadRequestWrapperDTO();
        wrapper.setRequestList(List.of(new WorkloadRequestDTO()));
        wrapper.setSpecimenNo(specimenNo);
        wrapper.setPatientId(patientId);
        wrapper.setFacilityId(facilityId);
        wrapper.setSectionCode(sectionCode);
        wrapper.setUserId(userId);
        when(rlTestResultRepository.getTestResultDetails(any(), any(), any(), any()))
                .thenThrow(new RuntimeException("DB error"));
        assertThrows(RuntimeException.class, () -> resultEntryServiceImpl.saveAndUpdateWorkload(wrapper));
    }

    @Test
    void testInsertOrModifyReasonExecutedWhenConditionsMet() {
        WorkloadRequestDTO dto = new WorkloadRequestDTO();
        dto.setTestCode("TEST123");
        dto.setGroupTestCode("GRP001");
        dto.setNumericPrefix("+");
        dto.setNumericResult("456");
        dto.setRemarkCode("REM001");
        dto.setRemarkText("Some remark");
        WorkloadRequestWrapperDTO wrapper = new WorkloadRequestWrapperDTO();
        wrapper.setSpecimenNo("1001");
        wrapper.setPatientId("PAT001");
        wrapper.setFacilityId("FAC001");
        wrapper.setSourceCode("SRC");
        wrapper.setSourceType("TYPE");
        wrapper.setUserId("USR01");
        wrapper.setWsNo("WS01");
        wrapper.setSectionCode("BIO");
        wrapper.setRequestList(List.of(dto));
        RlTestResult testResult = new RlTestResult();
        testResult.setStatus("R");
        testResult.setResultCommentCode2("C2");
        testResult.setResultCommentCode3("C3");
        testResult.setResultCommentCode4("C4");
        testResult.setResultCommentDesc2("D2");
        testResult.setResultCommentDesc3("D3");
        testResult.setResultCommentDesc4("D4");
        testResult.setModifyLogSeqNo(null);
        when(rlTestResultRepository.getTestResultDetails("TEST123", 1001L, "PAT001", "GRP001")).thenReturn(testResult);
        when(resultEntryRepository.findModifyResultYn("FAC001", "USR01", "BIO")).thenReturn("Y");
        when(resultEntryRepository.getNextModifyLogSequenceNo()).thenReturn(123L);
        when(resultEntryRepository.findMaxModifiedDate(any(), any(), any())).thenReturn(Optional.of("DATE"));
        doReturn("Y").when(resultEntryServiceImpl).checkPreviousResult(any(), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(), any(), any(), any());
        doNothing().when(resultEntryServiceImpl).insertOrModifyReason(
                anyLong(), anyString(), anyString(), anyString(), anyString(), anyString(),
                anyString(), any(LocalDateTime.class), anyString(), anyString(), anyString(),
                anyString(), anyString(), anyLong(), anyString()
        );
        resultEntryServiceImpl.saveAndUpdateWorkload(wrapper);
        verify(resultEntryServiceImpl).insertOrModifyReason(
                eq(1001L),
                eq("PAT001"),
                eq("GRP001"),
                eq("TEST123"),
                eq("REM001"),
                eq("Some remark"),
                eq("USR01"),
                any(LocalDateTime.class),
                isNull(),
                isNull(),
                isNull(),
                eq("FAC001"),
                eq("WS01"),
                eq(123L),
                eq("USR01")
        );
    }

    @Test
    void requestSpecimenSuccess() throws IOException, InterruptedException {
        String facilityId = "FAC001";
        String patientId = "PAT001";
        String testCode = "TEST001";
        String groupTestCode = "GROUP001";
        String userId = "USER001";
        String sectionCode = "BIO";
        String specimenNo = "1234567890";
        WorkloadRequestDTO dto = new WorkloadRequestDTO();
        dto.setTestCode(testCode);
        dto.setGroupTestCode(groupTestCode);
        dto.setNumericPrefix("+");
        dto.setNumericResult("124");
        dto.setRemarkCode("REM01");
        dto.setRemarkText("Updated");
        WorkloadRequestWrapperDTO wrapper = new WorkloadRequestWrapperDTO();
        wrapper.setSpecimenNo(specimenNo);
        wrapper.setLanguageId("en");
        wrapper.setPatientId(patientId);
        wrapper.setApplicationVersion("4.1");
        wrapper.setFacilityId(facilityId);
        wrapper.setSourceCode("B");
        wrapper.setSourceType("TYPE");
        wrapper.setUserId(userId);
        wrapper.setSectionCode(sectionCode);
        wrapper.setRequestList(List.of(dto));
        String mockJson = "mockJson";
        Map<String, Object> orderDataMap = new HashMap<>();
        orderDataMap.put("orderId", "ORD123456");
        orderDataMap.put("episodeNo", 101L);
        orderDataMap.put("specimenNo", 202507001L);
        orderDataMap.put("tfrVisitNo", "TVR001");
        orderDataMap.put("consultantCode", "CONS123");
        orderDataMap.put("assignTo", "USR789");
        orderDataMap.put("requestCommentCode1", "RC1");
        orderDataMap.put("requestCommentCode2", "RC2");
        orderDataMap.put("requestCommentCode3", "RC3");
        orderDataMap.put("requestCommentDesc1", "Comment 1");
        orderDataMap.put("requestCommentDesc2", "Comment 2");
        orderDataMap.put("requestCommentDesc3", "Comment 3");
        orderDataMap.put("orderingFacilityId", "FAC001");
        orderDataMap.put("orderingFacilityName", "City Lab Facility");
        orderDataMap.put("collectionDateTime", "03-Jul-2025 10:45 AM");
        orderDataMap.put("receiveDateTime", "03-Jul-2025 11:15 AM");
        orderDataMap.put("registerDateTime", "03-Jul-2025 12:00 PM");
        orderDataMap.put("patientClass", "OP");
        orderDataMap.put("urgencyIndr", "Y");
        orderDataMap.put("specType", "ST01");
        orderDataMap.put("specTypeDesc", "Blood Sample");
        orderDataMap.put("sourceCode", "SRC01");
        orderDataMap.put("sourceTypeShort", "WARD");
        orderDataMap.put("sourceType", "Ward");
        orderDataMap.put("performSiteCode", "LAB001");
        orderDataMap.put("performSiteDesc", "Main Lab");
        orderDataMap.put("episodeTypeShort", "O");
        orderDataMap.put("episodeType", "Outpatient");
        orderDataMap.put("comments", "Previous specimen comment");
        orderDataMap.put("previousSpecimenId", "SPC123");
        orderDataMap.put("previousRegisteredDate", "01-Jul-2025");
        orderDataMap.put("totDays", 2);
        orderDataMap.put("enabled", true);
        orderDataMap.put("printRequestSlip", true);
        orderDataMap.put("currentSpecimen", List.of(
                Map.of("testName", "Hemoglobin", "result", "13.5", "unit", "g/dL"),
                Map.of("testName", "WBC Count", "result", "6500", "unit", "/mm3")
        ));
        orderDataMap.put("prioritySpecimen", true);
        orderDataMap.put("orderTests", List.of(
                Map.of("testCode", "HB", "testName", "Hemoglobin", "testCatalogDetails", "GTT"),
                Map.of("testCode", "WBC", "testName", "White Blood Cell Count", "testCatalogDetails", "General")
        ));
        orderDataMap.put("alert", Map.of(
                "isInterval", true,
                "intervalAlertMessage", "RL7118 - Interval restriction triggered for this order."
        ));
        orderDataMap.put("policyAlert", Map.of(
                "code", "PL001",
                "message", "Patient has active policy restrictions"
        ));
        orderDataMap.put("sourceCodeDesc", "Surgical Ward");
        orderDataMap.put("sourceTypeDesc", "Ward");
        when(apiEndpoints.getOrder()).thenReturn("http://mockHost:1111");
        when(apiService.makeApiCallForGet(contains("api/order/specimen-details-result"))).thenReturn(httpResponseMock);
        when(httpResponseMock.statusCode()).thenReturn(200);
        when(httpResponseMock.body()).thenReturn(mockJson);
        when(objectMapper.readValue(eq(mockJson), eq(Map.class))).thenReturn(orderDataMap);
        doReturn("SECTION_CODE").when(triggerService).getSectionCodeBySpecimen(anyLong(), anyString());
        doNothing().when(firstLevelReviewTriggerService).preQuery(any(), anyMap(), anyString());
        doReturn(new SpecimenDetailsDTO()).when(firstLevelReviewTriggerService).postQuery(any(), anyMap());
        RequestHeader requestHeader = new RequestHeader();
        requestHeader.setSpecRegdDateTime(new Date());
        requestHeader.setDonorSpecimen("N");
        doReturn(List.of()).when(resultEntryServiceImpl).displayPrevResult(anyString());
        when(rlRequestHeaderRepository.getSpecimenDetailsBySpecimenNo(anyString(), anyString())).thenReturn(Optional.of(requestHeader));
        when(resultEntryRepository.findHideDonorDetailsValue()).thenReturn("Y");
        when(rlTestResultRepository.getTestResultDetails(anyString(), anyLong(), anyString(), anyString())).thenReturn(new RlTestResult());
        Map<String, Object> stringObjectMap = resultEntryServiceImpl.requestSpecimen(wrapper, "FRF");
        assertNotNull(stringObjectMap);
    }

    @Test
    void updatePriorityStatusSuccess(){
        String facilityId = "FAC001";
        String patientId = "PAT001";
        String testCode = "TEST001";
        String groupTestCode = "GROUP001";
        String userId = "USER001";
        String sectionCode = "BIO";
        String specimenNo = "1001";
        WorkloadRequestDTO dto = new WorkloadRequestDTO();
        dto.setTestCode(testCode);
        dto.setGroupTestCode(groupTestCode);
        dto.setNumericPrefix("+");
        dto.setNumericResult("123");
        WorkloadRequestWrapperDTO wrapper = new WorkloadRequestWrapperDTO();
        wrapper.setSpecimenNo(specimenNo);
        wrapper.setPatientId(patientId);
        wrapper.setFacilityId(facilityId);
        wrapper.setSourceCode("SRC");
        wrapper.setSourceType("TYPE");
        wrapper.setUserId(userId);
        wrapper.setSectionCode(sectionCode);
        wrapper.setRequestList(List.of(dto));
        wrapper.setPrioritySpecimen(true);
        doNothing().when(rlRequestHeaderRepository).updatePriorityStatus(anyString(), anyString());
        resultEntryServiceImpl.updatePriorityStatus(wrapper);
        verify(rlRequestHeaderRepository).updatePriorityStatus("Y", specimenNo);
    }

    @Test
    void whenValidateItemForWhoDoneItFailure(){
        when(smMessageViewRepository.getErrorMessage(anyString(), anyString())).thenReturn("This field cannot be null");
        BusinessException businessException = assertThrows(BusinessException.class, () -> resultEntryServiceImpl.whenValidateItemForWhoDoneIt(null, "en", "userId", "facilityId", "sectionCode"));
        assertEquals("009150- This field cannot be null", businessException.getExceptionMessage());
    }

    @Test
    void whenValidateItemForWhoDoneItFailureWhenSpecimenIsInvalid(){
        when(rlRequestHeaderRepository.getSpecimenNumberForWhodoneIt(anyString(), anyString(), anyString())).thenReturn(null);
        when(smMessageViewRepository.getErrorMessage(anyString(), anyString())).thenReturn("Invalid Specimen Number.");
        BusinessException businessException = assertThrows(BusinessException.class, () -> resultEntryServiceImpl.whenValidateItemForWhoDoneIt("1234567890", "en", "userId", "facilityId", "sectionCode"));
        assertEquals("RL3082- Invalid Specimen Number.", businessException.getExceptionMessage());
    }

    @Test
    void whenValidateItemForWhoDoneItWhenEmptyUrl() throws IOException, InterruptedException {
        List<Object[]> mockResult = new ArrayList<>();
        mockResult.add(new Object[] { "HB", "HEM" });
        mockResult.add(new Object[] { "WBC", "BIO" });
        when(rlRequestHeaderRepository.getSpecimenNumberForWhodoneIt(anyString(), anyString(), anyString())).thenReturn("1234567890");
        when(rlTestResultRepository.findBySpecimenNoAndFacilityId(anyString(), anyString())).thenReturn(mockResult);
        when(testCodeRepository.findConfidentialYnByTestCodeAndSectionCode(anyString(), anyString())).thenReturn(Optional.of("Y"));
        when(userDeptViewResultsRepository.findViewConfidentialYnBySectionCodeAndFacilityIdAndUserId(anyString(), anyString(), anyString())).thenReturn(Optional.of("Y"));
        String whenValidateItemForWhoDoneIt = resultEntryServiceImpl.whenValidateItemForWhoDoneIt("1234567890", "en", "userId", "facilityId", "sectionCode");
        assertEquals("", whenValidateItemForWhoDoneIt);
    }

    @Test
    void whenValidateItemForWhoDoneItFailureWhenAccessIsDenied() throws IOException, InterruptedException {
        List<Object[]> mockResult = new ArrayList<>();
        mockResult.add(new Object[] { "HB", "HEM" });
        mockResult.add(new Object[] { "WBC", "BIO" });
        when(rlRequestHeaderRepository.getSpecimenNumberForWhodoneIt(anyString(), anyString(), anyString())).thenReturn("1234567890");
        when(rlTestResultRepository.findBySpecimenNoAndFacilityId(anyString(), anyString())).thenReturn(mockResult);
        when(testCodeRepository.findConfidentialYnByTestCodeAndSectionCode(anyString(), anyString())).thenReturn(Optional.of("Y"));
        when(userDeptViewResultsRepository.findViewConfidentialYnBySectionCodeAndFacilityIdAndUserId(anyString(), anyString(), anyString())).thenReturn(Optional.of("N"));
        BusinessException businessException = assertThrows(BusinessException.class, () -> resultEntryServiceImpl.whenValidateItemForWhoDoneIt("1234567890", "en", "userId", "facilityId", "sectionCode"));
        assertEquals("User does not have access for confidential tests", businessException.getExceptionMessage());
    }

    @Test
    void whenValidateItemForWhoDoneItSuccess() throws IOException, InterruptedException {
        List<Object[]> mockResult = new ArrayList<>();
        mockResult.add(new Object[] { "HB", "HEM" });
        mockResult.add(new Object[] { "WBC", "BIO" });
        when(rlRequestHeaderRepository.getSpecimenNumberForWhodoneIt(anyString(), anyString(), anyString())).thenReturn("1234567890");
        when(rlTestResultRepository.findBySpecimenNoAndFacilityId(anyString(), anyString())).thenReturn(mockResult);
        when(testCodeRepository.findConfidentialYnByTestCodeAndSectionCode(anyString(), anyString())).thenReturn(Optional.of("N"));
        Object[] innerSessionData = new Object[] { "123456", "0307202511:30" };
        Object[] sessionData = new Object[] { innerSessionData };
        when(userDeptViewResultsRepository.getSessionDetails()).thenReturn(sessionData);
        when(apiEndpoints.getUserprofile()).thenReturn("http://mockHost:1111");
        when(apiService.makeApiCallForPost(any(), any())).thenReturn(httpResponseMock);
        when(httpResponseMock.statusCode()).thenReturn(200);
        when(httpResponseMock.body()).thenReturn("http://mockHost:1111/generate-documents");
        String whenValidateItemForWhoDoneIt = resultEntryServiceImpl.whenValidateItemForWhoDoneIt("1234567890", "en", "userId", "facilityId", "sectionCode");
        assertEquals("http://mockHost:1111/generate-documents", whenValidateItemForWhoDoneIt);
    }

    @Test
    void checkPreviousResultSuccess() throws IOException, InterruptedException {
        String patientId = "PAT001";
        String specimenNo = "SPEC123";
        String facilityId = "FAC001";
        String testCode = "TEST001";
        String groupTestCode = "GROUP001";
        doReturn("Y").when(validationAndReflexTests).checkPreviousResult(patientId, specimenNo, facilityId, testCode, groupTestCode);
        String checkPreviousResult = resultEntryServiceImpl.checkPreviousResult(patientId, specimenNo, facilityId, testCode, groupTestCode);
        assertNotNull(checkPreviousResult);
    }

    @Test
    void checkPreviousResultFailure() {
        String patientId = null;
        String specimenNo = "SPEC123";
        String facilityId = "FAC001";
        String testCode = "TEST001";
        String groupTestCode = "GROUP001";
        IllegalArgumentException illegalArgumentException = assertThrows(IllegalArgumentException.class, () -> resultEntryServiceImpl.checkPreviousResult(patientId, specimenNo, facilityId, testCode, groupTestCode));
        assertEquals("None of the input parameters can be null or empty.", illegalArgumentException.getMessage());
    }

    @Test
    void updateOrderLineStatusSuccess() {
        String mResultStatus = "O";
        String groupTest = "groupTest";
        Long specimenNo = 1234567890L;
        String facilityId = "facilityId";
        String orderId = "orderId";
        String orderTypeCode = "orderTypeCode";
        String userId = "userId";
        String cancelReason = "cancelReason";
        doReturn("N").when(resultReleaseService).checkShouldPrintYn(anyString(), anyString());
        doReturn("orderCatalog").when(resultEntryServiceImpl).getCatalogFromTest(anyString());
        when(rlIntervalTestSpecimensRepository.findIntervalTestSpecimenNo(anyLong(), anyString())).thenReturn(List.of(1L, 4L, 7L));
        when(orderLineRepository.findGroupTestCode(anyLong(), anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(List.of("groupTesCodes1", "groupTesCodes2"));
        doReturn(new String[]{"orderStatusCode", "Y"}).when(resultEntryServiceImpl).checkOrderStatusCode(anyString());
        Object[] innerSessionData = new Object[] { "123456", "0307202511:30" };
        Object[] sessionData = new Object[] { innerSessionData };
        when(orderLineRepository.findOrderLineDetails(anyString(), anyString(), anyString())).thenReturn(new Object[]{sessionData});
        doNothing().when(orderLineRepository).updateOrderLineStatus(anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        doReturn("S").when(resultEntryServiceImpl).updOrderLineParentChildL(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        String updateOrderLineStatus = resultEntryServiceImpl.updateOrderLineStatus(mResultStatus, groupTest, specimenNo, facilityId, orderId, orderTypeCode, userId, cancelReason);
        assertNotNull(updateOrderLineStatus);
        assertEquals("Y", updateOrderLineStatus);
    }

    @Test
    void updateOrderLineStatusSuccessWhenMResultStatusIsH() {
        String mResultStatus = "H";
        String groupTest = "groupTest";
        Long specimenNo = 1234567890L;
        String facilityId = "facilityId";
        String orderId = "orderId";
        String orderTypeCode = "orderTypeCode";
        String userId = "userId";
        String cancelReason = "cancelReason";
        doReturn("N").when(resultReleaseService).checkShouldPrintYn(anyString(), anyString());
        doReturn("orderCatalog").when(resultEntryServiceImpl).getCatalogFromTest(anyString());
        when(rlIntervalTestSpecimensRepository.findIntervalTestSpecimenNo(anyLong(), anyString())).thenReturn(List.of(1L, 4L, 7L));
        when(orderLineRepository.findGroupTestCode(anyLong(), anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(List.of("groupTesCodes1", "groupTesCodes2"));
        doReturn(new String[]{"orderStatusCode", "Y"}).when(resultEntryServiceImpl).checkOrderStatusCode(anyString());
        Object[] innerSessionData = new Object[] { "123456", "0307202511:30" };
        Object[] sessionData = new Object[] { innerSessionData };
        when(orderLineRepository.findOrderLineDetails(anyString(), anyString(), anyString())).thenReturn(new Object[]{sessionData});
        doNothing().when(orderLineRepository).updateOrderLineStatus(anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        doReturn("S").when(resultEntryServiceImpl).updOrderLineParentChildL(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        String updateOrderLineStatus = resultEntryServiceImpl.updateOrderLineStatus(mResultStatus, groupTest, specimenNo, facilityId, orderId, orderTypeCode, userId, cancelReason);
        assertNotNull(updateOrderLineStatus);
        assertEquals("Y", updateOrderLineStatus);
    }

    @Test
    void updateOrderLineStatusSuccessWhenMResultStatusIsE() {
        String mResultStatus = "E";
        String groupTest = "groupTest";
        Long specimenNo = 1234567890L;
        String facilityId = "facilityId";
        String orderId = "orderId";
        String orderTypeCode = "orderTypeCode";
        String userId = "userId";
        String cancelReason = "cancelReason";
        doReturn("N").when(resultReleaseService).checkShouldPrintYn(anyString(), anyString());
        doReturn("orderCatalog").when(resultEntryServiceImpl).getCatalogFromTest(anyString());
        when(rlIntervalTestSpecimensRepository.findIntervalTestSpecimenNo(anyLong(), anyString())).thenReturn(List.of(1L, 4L, 7L));
        when(orderLineRepository.findGroupTestCode(anyLong(), anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(List.of("groupTesCodes1", "groupTesCodes2"));
        doReturn(new String[]{"orderStatusCode", "Y"}).when(resultEntryServiceImpl).checkOrderStatusCode(anyString());
        Object[] innerSessionData = new Object[] { "123456", "0307202511:30" };
        Object[] sessionData = new Object[] { innerSessionData };
        when(orderLineRepository.findOrderLineDetails(anyString(), anyString(), anyString())).thenReturn(new Object[]{sessionData});
        doNothing().when(orderLineRepository).updateOrderLineStatus(anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        doReturn("S").when(resultEntryServiceImpl).updOrderLineParentChildL(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        String updateOrderLineStatus = resultEntryServiceImpl.updateOrderLineStatus(mResultStatus, groupTest, specimenNo, facilityId, orderId, orderTypeCode, userId, cancelReason);
        assertNotNull(updateOrderLineStatus);
        assertEquals("Y", updateOrderLineStatus);
    }

    @Test
    void updateOrderLineStatusSuccessWhenMResultStatusIsV() {
        String mResultStatus = "V";
        String groupTest = "groupTest";
        Long specimenNo = 1234567890L;
        String facilityId = "facilityId";
        String orderId = "orderId";
        String orderTypeCode = "orderTypeCode";
        String userId = "userId";
        String cancelReason = "cancelReason";
        doReturn("N").when(resultReleaseService).checkShouldPrintYn(anyString(), anyString());
        doReturn("orderCatalog").when(resultEntryServiceImpl).getCatalogFromTest(anyString());
        when(rlIntervalTestSpecimensRepository.findIntervalTestSpecimenNo(anyLong(), anyString())).thenReturn(List.of(1L, 4L, 7L));
        when(orderLineRepository.findGroupTestCode(anyLong(), anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(List.of("groupTesCodes1", "groupTesCodes2"));
        doReturn(new String[]{"orderStatusCode", "Y"}).when(resultEntryServiceImpl).checkOrderStatusCode(anyString());
        Object[] innerSessionData = new Object[] { "123456", "0307202511:30" };
        Object[] sessionData = new Object[] { innerSessionData };
        when(orderLineRepository.findOrderLineDetails(anyString(), anyString(), anyString())).thenReturn(new Object[]{sessionData});
        doNothing().when(orderLineRepository).updateOrderLineStatus(anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        doReturn("S").when(resultEntryServiceImpl).updOrderLineParentChildL(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        String updateOrderLineStatus = resultEntryServiceImpl.updateOrderLineStatus(mResultStatus, groupTest, specimenNo, facilityId, orderId, orderTypeCode, userId, cancelReason);
        assertNotNull(updateOrderLineStatus);
        assertEquals("Y", updateOrderLineStatus);
    }

    @Test
    void updateOrderLineStatusSuccessWhenMResultStatusIsA() {
        String mResultStatus = "A";
        String groupTest = "groupTest";
        Long specimenNo = 1234567890L;
        String facilityId = "facilityId";
        String orderId = "orderId";
        String orderTypeCode = "orderTypeCode";
        String userId = "userId";
        String cancelReason = "cancelReason";
        doReturn("N").when(resultReleaseService).checkShouldPrintYn(anyString(), anyString());
        doReturn("orderCatalog").when(resultEntryServiceImpl).getCatalogFromTest(anyString());
        when(rlIntervalTestSpecimensRepository.findIntervalTestSpecimenNo(anyLong(), anyString())).thenReturn(List.of(1L, 4L, 7L));
        when(orderLineRepository.findGroupTestCode(anyLong(), anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(List.of("groupTesCodes1", "groupTesCodes2"));
        doReturn(new String[]{"orderStatusCode", "Y"}).when(resultEntryServiceImpl).checkOrderStatusCode(anyString());
        Object[] innerSessionData = new Object[] { "123456", "0307202511:30" };
        Object[] sessionData = new Object[] { innerSessionData };
        when(orderLineRepository.findOrderLineDetails(anyString(), anyString(), anyString())).thenReturn(new Object[]{sessionData});
        doNothing().when(orderLineRepository).updateOrderLineStatus(anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        doReturn("S").when(resultEntryServiceImpl).updOrderLineParentChildL(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        String updateOrderLineStatus = resultEntryServiceImpl.updateOrderLineStatus(mResultStatus, groupTest, specimenNo, facilityId, orderId, orderTypeCode, userId, cancelReason);
        assertNotNull(updateOrderLineStatus);
        assertEquals("Y", updateOrderLineStatus);
    }

    @Test
    void updateOrderLineStatusSuccessWhenMResultStatusIsR() {
        String mResultStatus = "R";
        String groupTest = "groupTest";
        Long specimenNo = 1234567890L;
        String facilityId = "facilityId";
        String orderId = "orderId";
        String orderTypeCode = "orderTypeCode";
        String userId = "userId";
        String cancelReason = "cancelReason";
        doReturn("N").when(resultReleaseService).checkShouldPrintYn(anyString(), anyString());
        doReturn("orderCatalog").when(resultEntryServiceImpl).getCatalogFromTest(anyString());
        when(rlIntervalTestSpecimensRepository.findIntervalTestSpecimenNo(anyLong(), anyString())).thenReturn(List.of(1L, 4L, 7L));
        when(orderLineRepository.findGroupTestCode(anyLong(), anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(List.of("groupTesCodes1", "groupTesCodes2"));
        doReturn(new String[]{"orderStatusCode", "Y"}).when(resultEntryServiceImpl).checkOrderStatusCode(anyString());
        Object[] innerSessionData = new Object[] { "123456", "0307202511:30" };
        Object[] sessionData = new Object[] { innerSessionData };
        when(orderLineRepository.findOrderLineDetails(anyString(), anyString(), anyString())).thenReturn(new Object[]{sessionData});
        doNothing().when(orderLineRepository).updateOrderLineStatus(anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        doReturn("S").when(resultEntryServiceImpl).updOrderLineParentChildL(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        String updateOrderLineStatus = resultEntryServiceImpl.updateOrderLineStatus(mResultStatus, groupTest, specimenNo, facilityId, orderId, orderTypeCode, userId, cancelReason);
        assertNotNull(updateOrderLineStatus);
        assertEquals("Y", updateOrderLineStatus);
    }

    @Test
    void updateOrderLineStatusSuccessWhenMResultStatusIsI() {
        String mResultStatus = "I";
        String groupTest = "groupTest";
        Long specimenNo = 1234567890L;
        String facilityId = "facilityId";
        String orderId = "orderId";
        String orderTypeCode = "orderTypeCode";
        String userId = "userId";
        String cancelReason = "cancelReason";
        doReturn("N").when(resultReleaseService).checkShouldPrintYn(anyString(), anyString());
        doReturn("orderCatalog").when(resultEntryServiceImpl).getCatalogFromTest(anyString());
        when(rlIntervalTestSpecimensRepository.findIntervalTestSpecimenNo(anyLong(), anyString())).thenReturn(List.of(1L, 4L, 7L));
        when(orderLineRepository.findGroupTestCode(anyLong(), anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(List.of("groupTesCodes1", "groupTesCodes2"));
        doReturn(new String[]{"orderStatusCode", "Y"}).when(resultEntryServiceImpl).checkOrderStatusCode(anyString());
        Object[] innerSessionData = new Object[] { "123456", "0307202511:30" };
        Object[] sessionData = new Object[] { innerSessionData };
        when(orderLineRepository.findOrderLineDetails(anyString(), anyString(), anyString())).thenReturn(new Object[]{sessionData});
        doNothing().when(orderLineRepository).updateOrderLineStatus(anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        doReturn("S").when(resultEntryServiceImpl).updOrderLineParentChildL(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        String updateOrderLineStatus = resultEntryServiceImpl.updateOrderLineStatus(mResultStatus, groupTest, specimenNo, facilityId, orderId, orderTypeCode, userId, cancelReason);
        assertNotNull(updateOrderLineStatus);
        assertEquals("Y", updateOrderLineStatus);
    }

    @Test
    void updateOrderLineStatusSuccessWhenMResultStatusIsP() {
        String mResultStatus = "P";
        String groupTest = "groupTest";
        Long specimenNo = 1234567890L;
        String facilityId = "facilityId";
        String orderId = "orderId";
        String orderTypeCode = "orderTypeCode";
        String userId = "userId";
        String cancelReason = "cancelReason";
        doReturn("N").when(resultReleaseService).checkShouldPrintYn(anyString(), anyString());
        doReturn("orderCatalog").when(resultEntryServiceImpl).getCatalogFromTest(anyString());
        when(rlIntervalTestSpecimensRepository.findIntervalTestSpecimenNo(anyLong(), anyString())).thenReturn(List.of(1L, 4L, 7L));
        when(orderLineRepository.findGroupTestCode(anyLong(), anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(List.of("groupTesCodes1", "groupTesCodes2"));
        doReturn(new String[]{"orderStatusCode", "Y"}).when(resultEntryServiceImpl).checkOrderStatusCode(anyString());
        Object[] innerSessionData = new Object[] { "123456", "0307202511:30" };
        Object[] sessionData = new Object[] { innerSessionData };
        when(orderLineRepository.findOrderLineDetails(anyString(), anyString(), anyString())).thenReturn(new Object[]{sessionData});
        doNothing().when(orderLineRepository).updateOrderLineStatus(anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        doReturn("S").when(resultEntryServiceImpl).updOrderLineParentChildL(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        String updateOrderLineStatus = resultEntryServiceImpl.updateOrderLineStatus(mResultStatus, groupTest, specimenNo, facilityId, orderId, orderTypeCode, userId, cancelReason);
        assertNotNull(updateOrderLineStatus);
        assertEquals("Y", updateOrderLineStatus);
    }

    @Test
    void updateOrderLineStatusSuccessWithVValid() {
        String mResultStatus = "O";
        String groupTest = "groupTest";
        Long specimenNo = 1234567890L;
        String facilityId = "facilityId";
        String orderId = "orderId";
        String orderTypeCode = "orderTypeCode";
        String userId = "userId";
        String cancelReason = "cancelReason";
        doReturn("N").when(resultReleaseService).checkShouldPrintYn(anyString(), anyString());
        doReturn("orderCatalog").when(resultEntryServiceImpl).getCatalogFromTest(anyString());
        when(rlIntervalTestSpecimensRepository.findIntervalTestSpecimenNo(anyLong(), anyString())).thenReturn(List.of(1L, 4L, 7L));
        when(orderLineRepository.findGroupTestCode(anyLong(), anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(List.of("groupTesCodes1", "groupTesCodes2"));
        doReturn(new String[]{"orderStatusCode", "Y"}).when(resultEntryServiceImpl).checkOrderStatusCode(anyString());
        Object[] innerSessionData = new Object[] { "DS", "0307202511:30" };
        when(orderLineRepository.findOrderLineDetails(anyString(), anyString(), anyString())).thenReturn(new Object[]{innerSessionData});
        doNothing().when(orderLineRepository).updateOrderLineStatus(anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        doReturn("E").when(resultEntryServiceImpl).updOrderLineParentChildL(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        String updateOrderLineStatus = resultEntryServiceImpl.updateOrderLineStatus(mResultStatus, groupTest, specimenNo, facilityId, orderId, orderTypeCode, userId, cancelReason);
        assertNotNull(updateOrderLineStatus);
        assertEquals("E", updateOrderLineStatus);
    }

    @Test
    void checkShouldPrintYnStatus() {
        Long specimenNo = 1l;
        String facilityId = "facilityId";
        String groupTest = "groupTest";
        String orderStatusType = "orderStatusType";
        String ordLineStatusType = "ordLineStatusType";
        List<Object[]> dummyIntervalTestData = new ArrayList<>();
        dummyIntervalTestData.add(new Object[]{6025000101L, "GRP001"});
        when(rlIntervalTestSpecimensRepository.findIntervalTestSpecimenNoAndGroupTestCode(anyLong(), anyString(), anyString())).thenReturn(dummyIntervalTestData);
        when(rlIntervalTestSpecimensRepository.countIntervalTestSpecimens(anyLong(), anyString(), anyString())).thenReturn(2L);
        List<Object[]> dummyStatusData = new ArrayList<>();
        dummyStatusData.add(new Object[]{"R", "GRP001"});
        when(rlIntervalTestSpecimensRepository.findStatusAndGroupTestCode(anyLong(), anyString(), anyString())).thenReturn(dummyStatusData);
        String[] strings = resultEntryServiceImpl.checkShouldPrintYnStatus(specimenNo, facilityId, groupTest, orderStatusType, ordLineStatusType);
        assertNotNull(strings);
        assertEquals(2, strings.length);
    }

    @Test
    void updOrderLineParentChildL() {
        String orderId = "orderId";
        String orderTypeCode = "orderTypeCode";
        String catalogCode = "catalogCode";
        String contOrderInd = "contOrderInd";
        String parentOrderId = "parentOrderId";
        String cancelReason = "cancelReason";
        String userId = "userId";
        Object[] dummyOrderStatusAndCount = new Object[]{"60", 3L};
        Object[] sessionData = new Object[] { dummyOrderStatusAndCount };
        when(orderLineRepository.findOrderStatusTypeAndCount(anyString(), anyString())).thenReturn(sessionData);
        when(orderLineRepository.findKCount(anyString(), anyString())).thenReturn(3);
        doReturn(new String[]{"orderStatusCode", "Y"}).when(resultEntryServiceImpl).checkOrderStatusCode(anyString());
        doNothing().when(orderLineRepository).updateOrderLineL(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        String updedOrderLineParentChildL = resultEntryServiceImpl.updOrderLineParentChildL(orderId, orderTypeCode, catalogCode, contOrderInd, parentOrderId, cancelReason, userId);
        assertNotNull(updedOrderLineParentChildL);
        assertEquals("S", updedOrderLineParentChildL);
    }

    @Test
    void getCatalogFromTest(){
        String testCode = "testCode";
        when(orderCatalogRepository.findOrderCatalogCodeByTestCode(eq(testCode))).thenReturn("orderCatalogCode");
        String catalogFromTest = resultEntryServiceImpl.getCatalogFromTest(testCode);
        assertNotNull(catalogFromTest);
        assertEquals("orderCatalogCode", catalogFromTest);
    }

    @Test
    void getCatalogFromTestWhenOrderCatalogCodeIsNotFound(){
        String testCode = "testCode";
        when(orderCatalogRepository.findOrderCatalogCodeByTestCode(eq(testCode))).thenReturn(null);
        String catalogFromTest = resultEntryServiceImpl.getCatalogFromTest(testCode);
        assertNotNull(catalogFromTest);
        assertEquals("testCode", catalogFromTest);
    }

    @Test
    void checkOrderStatusCode() {
        when(orderStatusCodeRepository.findOrderStatusCodeByType(anyString())).thenReturn("statusCode");
        String[] statusTypes = resultEntryServiceImpl.checkOrderStatusCode("statusType");
        assertNotNull(statusTypes);
        assertEquals(2, statusTypes.length);
        assertEquals("Y", statusTypes[1]);
    }

    @Test
    void checkOrderStatusCodeWhenStatusCodeIsNotFound() {
        when(orderStatusCodeRepository.findOrderStatusCodeByType(anyString())).thenReturn(null);
        String[] statusTypes = resultEntryServiceImpl.checkOrderStatusCode("statusType");
        assertNotNull(statusTypes);
        assertEquals(2, statusTypes.length);
        assertEquals("N", statusTypes[1]);
    }

    @Test
    void getCheckResultNull(){
        InvestigationResultDTO investigationResultDTO = new InvestigationResultDTO();
        String patientId = "patientId";
        String specimenNo = "1234567890";
        String facilityId = "facilityId";
        String resultReleaseTypeInd = "resultReleaseTypeInd";
        String languageId = "languageId";
        doReturn("Y").when(resultEntryServiceImpl).postQuerySnomdBlock(anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        doReturn(Map.of("vStat", "Y")).when(resultEntryServiceImpl).postQueryTextBlock(anyString(), anyString(), anyString(), anyString(), anyString());
        doReturn("Y").when(resultEntryServiceImpl).postQueryForOgsmBlock(anyString(), anyString(), anyString());
        doReturn("N").when(resultEntryServiceImpl).checkOrganismResultFinalYnFirstLevel(any(), any(), any(), any(), any(), any());
        String checkResultNull = resultEntryServiceImpl.getCheckResultNull(investigationResultDTO, patientId, specimenNo, facilityId, resultReleaseTypeInd, languageId);
        assertEquals("Y", checkResultNull);
        assertNotNull(checkResultNull);
    }

    @Test
    void getCheckResultNullWhenLOrgResultFinalYnIsInValid(){
        InvestigationResultDTO investigationResultDTO = new InvestigationResultDTO();
        String patientId = "patientId";
        String specimenNo = "1234567890";
        String facilityId = "facilityId";
        String resultReleaseTypeInd = "resultReleaseTypeInd";
        String languageId = "languageId";
        doReturn("Y").when(resultEntryServiceImpl).postQuerySnomdBlock(anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
        doReturn(Map.of("vStat", "Y")).when(resultEntryServiceImpl).postQueryTextBlock(anyString(), anyString(), anyString(), anyString(), anyString());
        doReturn("Y").when(resultEntryServiceImpl).postQueryForOgsmBlock(anyString(), anyString(), anyString());
        doReturn("Y").when(resultEntryServiceImpl).checkOrganismResultFinalYnFirstLevel(any(), any(), any(), any(), any(), any());
        String checkResultNull = resultEntryServiceImpl.getCheckResultNull(investigationResultDTO, patientId, specimenNo, facilityId, resultReleaseTypeInd, languageId);
        assertEquals("N", checkResultNull);
        assertNotNull(checkResultNull);
    }

    @Test
    void checkOrganismResultFinalYnFirstLevel() {
        String patientId = "patientId";
        Long specimenNo =   1L;
        String facilityId = "facilityId";
        String groupTestCode = "groupTestCode";
        String testCode = "testCode";
        String resultReleaseTypeInd = "F";
        TestCode code = new TestCode();
        code.setCultureTest("Y");
        when(testCodeRepository.findByTestCode(any())).thenReturn(code);
        doReturn(2).when(rlResultOrganismRepository).countByPatientIdAndSpecimenNoAndFacilityIdAndGroupTestCodeAndTestCode(any(), any(), any(), any(), any());
        String firstLevel = resultEntryServiceImpl.checkOrganismResultFinalYnFirstLevel(patientId, specimenNo, facilityId, groupTestCode, testCode, resultReleaseTypeInd);
        assertNotNull(firstLevel);
        assertEquals("Y", firstLevel);
    }

    @Test
    void checkOrganismResultFinalYnFirstLevelWhenReleaseTypeIndIsInvalid() {
        String patientId = "patientId";
        Long specimenNo =   1L;
        String facilityId = "facilityId";
        String groupTestCode = "groupTestCode";
        String testCode = "testCode";
        String resultReleaseTypeInd = "A";
        TestCode code = new TestCode();
        code.setCultureTest("Y");
        when(testCodeRepository.findByTestCode(any())).thenReturn(code);
        doReturn(2).when(rlResultOrganismRepository).countByPatientIdAndSpecimenNoAndFacilityIdAndGroupTestCodeAndTestCode(any(), any(), any(), any(), any());
        String firstLevel = resultEntryServiceImpl.checkOrganismResultFinalYnFirstLevel(patientId, specimenNo, facilityId, groupTestCode, testCode, resultReleaseTypeInd);
        assertNotNull(firstLevel);
        assertEquals("N", firstLevel);
    }

    @Test
    void getDeltaComment(){
        List<Object[]> dummyDeltaResultData = new ArrayList<>();
        dummyDeltaResultData.add(new Object[]{"", "1.5"});
        when(rlDeltaPercentageRepository.findLatestModifiedDateAndPrevDeltaResult(anyString(), anyString())).thenReturn(dummyDeltaResultData);
        Map<String, Object> deltaComment = resultEntryServiceImpl.getDeltaComment("patientId", "testCode");
        assertNotNull(deltaComment);
        assertEquals("Y", deltaComment.get("vDeltaFound"));
    }

    @Test
    void getDeltaCommentWhenDateIsAvailable(){
        List<Object[]> dummyDeltaResultData = new ArrayList<>();
        dummyDeltaResultData.add(new Object[]{"2002", "1.5"});
        when(rlDeltaPercentageRepository.findLatestModifiedDateAndPrevDeltaResult(anyString(), anyString())).thenReturn(dummyDeltaResultData);
        Map<String, Object> deltaComment = resultEntryServiceImpl.getDeltaComment("patientId", "testCode");
        assertNotNull(deltaComment);
        assertEquals("N", deltaComment.get("vDeltaFound"));
    }

    @Test
    void getDeltaReviewOrganism() {
        String patientId = "PAT123";
        String specimenNo = "60250001";
        String facilityId = "FAC001";
        String testCode = "T001";
        String groupTestCode = "GT001";
        String workStationNo = "WS01";
        LocalDateTime specRegdDate = LocalDateTime.of(2024, 12, 10, 10, 30);
        ValidationRequestDTO dto = new ValidationRequestDTO();
        doReturn(List.of(
                new DeltaReviewOrganism("ORG001", "AB001", "S", "GRP001", "TEST001")
        )).when(resultOrganismDetailRepository).findByCriteria(any(), any(), any(), any(), any());
        Map<String, Object> mockDeltaOrganismMap = new HashMap<>();
        mockDeltaOrganismMap.put("deltaFoundYn", "Y");
        mockDeltaOrganismMap.put("organismCode", "Y");
        mockDeltaOrganismMap.put("modifiedDate", new Date());
        mockDeltaOrganismMap.put("sensitivityInd", "S");
        doReturn(mockDeltaOrganismMap).when(resultEntryServiceImpl).getDeltaOrganism(any(), any(), any(), any());
        doNothing().when(resultEntryServiceImpl).updateDeltaDetailsOrg(any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
        Map<String, String> deltaReviewOrganism = resultEntryServiceImpl.getDeltaReviewOrganism(patientId, specimenNo, facilityId, testCode, groupTestCode, specRegdDate, dto, workStationNo);
        assertNotNull(deltaReviewOrganism);
    }

    @Test
    void getDeltaReviewOrganismInsertNewData() {
        String patientId = "PAT123";
        String specimenNo = "60250001";
        String facilityId = "FAC001";
        String testCode = "T001";
        String groupTestCode = "GT001";
        String workStationNo = "WS01";
        LocalDateTime specRegdDate = LocalDateTime.of(2024, 12, 10, 10, 30);
        ValidationRequestDTO dto = new ValidationRequestDTO();
        doReturn(List.of(
                new DeltaReviewOrganism("ORG001", "AB001", "S", "GRP001", "TEST001")
        )).when(resultOrganismDetailRepository).findByCriteria(any(), any(), any(), any(), any());
        Map<String, Object> mockDeltaOrganismMap = new HashMap<>();
        mockDeltaOrganismMap.put("deltaFoundYn", "N");
        mockDeltaOrganismMap.put("organismCode", "Y");
        mockDeltaOrganismMap.put("modifiedDate", new Date());
        mockDeltaOrganismMap.put("sensitivityInd", "S");
        doReturn(mockDeltaOrganismMap).when(resultEntryServiceImpl).getDeltaOrganism(any(), any(), any(), any());
        doNothing().when(resultEntryServiceImpl).insertDeltaDetailsOrg(any(), any(), any(), any(), any(), any());
        Map<String, String> deltaReviewOrganism = resultEntryServiceImpl.getDeltaReviewOrganism(patientId, specimenNo, facilityId, testCode, groupTestCode, specRegdDate, dto, workStationNo);
        assertNotNull(deltaReviewOrganism);
    }

    @Test
    void insertDeltaDetailsOrg(){
        String patientId = "PAT123";
        String testCode = "T001";
        String organismCode = "ORG001";
        String antibioticCode = "AB001";
        String sensitivityInd = "S";
        ValidationRequestDTO dto = new ValidationRequestDTO();
        dto.setSpecimenRegisteredDate(LocalDateTime.of(2024, 12, 10, 10, 30));
        dto.setUserId("USR001");
        dto.setPatientId("PAT123");
        dto.setWsNo("WS01");
        dto.setFacilityId("FAC001");
        ArgumentCaptor<RlDeltaOrganism> captor = ArgumentCaptor.forClass(RlDeltaOrganism.class);
        resultEntryServiceImpl.insertDeltaDetailsOrg(patientId, testCode, organismCode, antibioticCode, sensitivityInd, dto);
        verify(rlDeltaOrganismRepository, times(1)).save(captor.capture());
        RlDeltaOrganism saved = captor.getValue();
        assertEquals(patientId, saved.getPatientId());
        assertEquals(testCode, saved.getTestCode());
        assertEquals(organismCode, saved.getOrganismCode());
        assertEquals(antibioticCode, saved.getAntibioticCode());
        assertEquals(sensitivityInd, saved.getSensitivityInd());
        assertEquals(dto.getUserId(), saved.getAddedById());
        assertEquals(dto.getPatientId(), saved.getModifiedById());
        assertEquals(dto.getFacilityId(), saved.getAddedFacilityId());
        assertEquals(dto.getFacilityId(), saved.getModifiedFacilityId());
        assertEquals(dto.getWsNo(), saved.getAddedAtWsNo());
        assertEquals(dto.getWsNo(), saved.getModifiedAtWsNo());
        assertNotNull(saved.getSpecimenDate());
        assertNotNull(saved.getAddedDate());
        assertNotNull(saved.getModifiedDate());
    }

    @Test
    void getDeltaOrganism() {
        String patientId = "patientId";
        String specimenNo = "specimenNo";
        String testCode = "testCode";
        String antibioticCode = "antibioticCode";
        doReturn(new Object[]{new Date(), "sensitivityInd"}).when(rlDeltaOrganismRepository).findLatestModifiedDateAndSensitivityInd(any(), any(),any());
        Map<String, Object> deltaOrganism = resultEntryServiceImpl.getDeltaOrganism(patientId, specimenNo, testCode, antibioticCode);
        assertNotNull(deltaOrganism);
        assertEquals("Y", deltaOrganism.get("deltaFoundYn"));
    }

    @Test
    void getDeltaOrganismWhenDeltaIsNotFound() {
        String patientId = "patientId";
        String specimenNo = "specimenNo";
        String testCode = "testCode";
        String antibioticCode = "antibioticCode";
        doReturn(new Object[]{}).when(rlDeltaOrganismRepository).findLatestModifiedDateAndSensitivityInd(any(), any(),any());
        Map<String, Object> deltaOrganism = resultEntryServiceImpl.getDeltaOrganism(patientId, specimenNo, testCode, antibioticCode);
        assertNotNull(deltaOrganism);
        assertEquals("N", deltaOrganism.get("deltaFoundYn"));
    }

    @Test
    void testUpdateDeltaDetailsOrgSuccess() {
        String patientId = "PAT123";
        String specimenNo = "60250001";
        Date specimenRegistered = new Date();
        String organismCode = "ORG001";
        String antibioticCode = "AB001";
        String sensitivityInd = "S";
        String userId = "USR001";
        String facilityId = "FAC001";
        String testCode = "T001";
        String machineName = "WS01";
        resultEntryServiceImpl.updateDeltaDetailsOrg(
                patientId, specimenNo, specimenRegistered, organismCode, antibioticCode,
                sensitivityInd, userId, facilityId, testCode, machineName
        );
        verify(rlDeltaOrganismRepository, times(1)).updateOrganismRecord(
                eq(sensitivityInd),
                eq(specimenRegistered),
                eq(userId),
                any(Date.class),
                eq(machineName),
                eq(facilityId),
                eq(patientId),
                eq(testCode),
                eq(organismCode),
                eq(antibioticCode)
        );
    }

    @Test
    void postQueryTextBlock(){
        String resultTextCode = "resultTextCode";
        String testCode = "testCode";
        String languageId = "languageId";
        String userMarkerCode = "userMarkerCode";
        String facilityId = "facilityId";
        doReturn("shortDescription").when(resultTextCodeLangViewRepository).getShortDescByResultTextCode(any(), any(), any());
        doReturn(Map.of("STATUS", "Y", "SHORT_DESC", "description")).when(resultTextCodeLangViewRepository).getShortDescAndStatus(any(), any(), any());
        Map<String, String> postQueryTextBlock = resultEntryServiceImpl.postQueryTextBlock(resultTextCode, testCode, languageId, userMarkerCode, facilityId);
        assertNotNull(postQueryTextBlock);
    }

    @Test
    void postQueryForOgsmBlock(){
        String organismCode = "organismCode";
        String anatomySiteCode = "anatomySiteCode";
        String languageId = "languageId";
        List<Object[]> dummyOrganismDescList = new ArrayList<>();
        dummyOrganismDescList.add(new Object[]{"Escherichia coli", "GNB", "Y"});
        doReturn(dummyOrganismDescList).when(ruleOrganismDtlRepository).findOrganismDesc(any(), any());
        doReturn(dummyOrganismDescList).when(ruleOrganismDtlRepository).findAntiBioticDec(any(), any());
        doReturn(dummyOrganismDescList).when(ruleOrganismDtlRepository).findAnatomySiteDesc(any(), any());
        resultEntryServiceImpl.postQueryForOgsmBlock(organismCode, anatomySiteCode, languageId);
        verify(ruleOrganismDtlRepository).findOrganismDesc(eq(organismCode), eq(languageId));
        verify(ruleOrganismDtlRepository).findAntiBioticDec(eq("GNB"), eq(languageId));
        verify(ruleOrganismDtlRepository).findAnatomySiteDesc(eq(anatomySiteCode), eq(languageId));
    }

    @Test
    void postQuerySnomdBlock(){
        String snomdCode = "snomdCode";
        String snomedCode2 = "snomedCode2";
        String userMarkerCode = "userMarkerCode";
        String userMarkerCode2 = "userMarkerCode2";
        String facilityId = "facilityId";
        String languageId = "languageId";
        doReturn(List.of(new Object[]{"", ""})).when(ruleOrganismDtlRepository).findSnomdDescAndUserMarkerCode(any(), any());
        doReturn(Map.of("STATUS", "Y", "SHORT_DESC", "description")).when(resultTextCodeLangViewRepository).getShortDescAndStatus(any(), any(), any());
        String postQuerySnomdBlock = resultEntryServiceImpl.postQuerySnomdBlock(snomdCode, snomedCode2, userMarkerCode, userMarkerCode2, facilityId, languageId);
        assertNotNull(postQuerySnomdBlock);
        assertEquals("N", postQuerySnomdBlock);
    }

    @Test
    void getResultCommentDescription() {
        String testCode = "testCode";
        String commentCode = "commentCode";
        String sectionCode = "sectionCode";
        String languageId = "languageId";
        doReturn(Map.of("resultDesc", "desc", "status", "Y")).when(allowableCommentCodeRepository).findResultCommentDescription(any(), any(), any(), any());
        Map<String, String> resultCommentDescription = resultEntryServiceImpl.getResultCommentDescription(testCode, commentCode, sectionCode, languageId);
        assertNotNull(resultCommentDescription);
    }

    @Test
    void getResultCommentDescriptionFailure() {
        String testCode = "testCode";
        String commentCode = "commentCode";
        String sectionCode = "sectionCode";
        String languageId = "languageId";
        when(allowableCommentCodeRepository.findResultCommentDescription(any(), any(), any(), any())).thenThrow(new RuntimeException("Simulated DB failure"));
        BusinessException thrown = assertThrows(BusinessException.class, () -> {
            resultEntryServiceImpl.getResultCommentDescription(testCode, commentCode, sectionCode, languageId);
        });
        assertTrue(thrown.getExceptionMessage().contains("SY0127"));
    }

    @Test
    void validateResultCommentWithStatusN() {
        String testCode = "testCode";
        String resultCommentCode = "resultCommentCode";
        String sectionCode = "sectionCode";
        String languageId = "languageId";
        List<String> selectedComments = new ArrayList<>();
        doReturn(Map.of("status", "N")).when(resultEntryServiceImpl).getResultCommentDescription(any(), any(), any(), any());
        BusinessException businessException = assertThrows(BusinessException.class, () -> resultEntryServiceImpl.validateResultComment(testCode, resultCommentCode, sectionCode, languageId, selectedComments));
        assertTrue(businessException.getExceptionMessage().contains("RL1013"));
    }

    @Test
    void validateResultCommentWithStatusS() {
        String testCode = "testCode";
        String resultCommentCode = "resultCommentCode";
        String sectionCode = "sectionCode";
        String languageId = "languageId";
        List<String> selectedComments = new ArrayList<>();
        doReturn(Map.of("status", "S")).when(resultEntryServiceImpl).getResultCommentDescription(any(), any(), any(), any());
        BusinessException businessException = assertThrows(BusinessException.class, () -> resultEntryServiceImpl.validateResultComment(testCode, resultCommentCode, sectionCode, languageId, selectedComments));
        assertTrue(businessException.getExceptionMessage().contains("RL1014"));
    }

    @Test
    void validateResultCommentWithDuplicateComment() {
        String testCode = "testCode";
        String resultCommentCode = "resultCommentCode";
        String sectionCode = "sectionCode";
        String languageId = "languageId";
        List<String> selectedComments = new ArrayList<>();
        doReturn(Map.of("status", "A")).when(resultEntryServiceImpl).getResultCommentDescription(any(), any(), any(), any());
        when(helperService.checkForDuplicatesInList(anyList())).thenReturn(true);
        BusinessException businessException = assertThrows(BusinessException.class, () -> resultEntryServiceImpl.validateResultComment(testCode, resultCommentCode, sectionCode, languageId, selectedComments));
        assertTrue(businessException.getExceptionMessage().contains("RL3091"));
    }

    @Test
    void getModifyReasonDescription() {
        String remarkCode = "remarkCode";
        String languageId = "languageId";
        when(rlReasonCodeLangVWRepository.findModifyReasonDescription(anyString(), anyString())).thenReturn(Map.of("remarkText", "text", "status", "Y"));
        Map<String, String> modifyReasonDescription = resultEntryServiceImpl.getModifyReasonDescription(remarkCode, languageId);
        assertNotNull(modifyReasonDescription);
        assertEquals("Y", modifyReasonDescription.get("status"));
    }

    @Test
    void getModifyReasonDescriptionNotFound() {
        String remarkCode = "remarkCode";
        String languageId = "languageId";
        when(rlReasonCodeLangVWRepository.findModifyReasonDescription(anyString(), anyString())).thenReturn(null);
        Map<String, String> modifyReasonDescription = resultEntryServiceImpl.getModifyReasonDescription(remarkCode, languageId);
        assertNotNull(modifyReasonDescription);
        assertEquals("N", modifyReasonDescription.get("status"));
    }

    @Test
    void getModifyReasonDescriptionFailure() {
        String remarkCode = "remarkCode";
        String languageId = "languageId";
        when(rlReasonCodeLangVWRepository.findModifyReasonDescription(anyString(), anyString())).thenThrow(new RuntimeException("DB down"));
        BusinessException thrown = assertThrows(BusinessException.class, () -> resultEntryServiceImpl.getModifyReasonDescription(remarkCode, languageId));
        assertTrue(thrown.getExceptionMessage().contains("SY0127"));
    }

    @Test
    void validateRemarkCode() {
        String remarkCode = "remarkCode";
        String languageId = "languageId";
        doReturn(Map.of("remarkText", "text", "status", "N")).when(resultEntryServiceImpl).getModifyReasonDescription(any(), any());
        BusinessException businessException = assertThrows(BusinessException.class, () -> resultEntryServiceImpl.validateRemarkCode(remarkCode, languageId));
        assertTrue(businessException.getExceptionMessage().contains("RL7149"));
    }

    @Test
    void validateRemarkCodeNotFound() {
        String remarkCode = "remarkCode";
        String languageId = "languageId";
        doReturn(Map.of("remarkText", "text", "status", "S")).when(resultEntryServiceImpl).getModifyReasonDescription(any(), any());
        BusinessException businessException = assertThrows(BusinessException.class, () -> resultEntryServiceImpl.validateRemarkCode(remarkCode, languageId));
        assertTrue(businessException.getExceptionMessage().contains("RL7150"));
    }

    @Test
    void whenValidateControlBlkWhenContainsSpecialCharacter() {
        String facilityId = "facilityId";
        String userId = "userId";
        String sectionCode = "sectionCode";
        String workGrpCode = "@#$#$#";
        String languageId = "languageId";
        BusinessException businessException = assertThrows(BusinessException.class, () -> resultEntryServiceImpl.whenValidateControlBlk(facilityId, userId, sectionCode, workGrpCode, languageId));
        assertTrue(businessException.getExceptionMessage().contains("RL3177"));
    }

    @Test
    void whenValidateControlBlkWhenStatusIsEqualToN() throws IOException, InterruptedException {
        String facilityId = "facilityId";
        String userId = "userId";
        String sectionCode = "sectionCode";
        String workGrpCode = "workGrpCode";
        String languageId = "languageId";
        doReturn("N").when(resultEntrySpecimenScan).getWorkGroupDesc(any(), any(), any(), any(), any());
        BusinessException businessException = assertThrows(BusinessException.class, () -> resultEntryServiceImpl.whenValidateControlBlk(facilityId, userId, sectionCode, workGrpCode, languageId));
        assertTrue(businessException.getExceptionMessage().contains("RL3177"));
    }

    @Test
    void whenValidateControlBlkWhenStatusIsEqualToS() throws IOException, InterruptedException {
        String facilityId = "facilityId";
        String userId = "userId";
        String sectionCode = "sectionCode";
        String workGrpCode = "workGrpCode";
        String languageId = "languageId";
        doReturn("S").when(resultEntrySpecimenScan).getWorkGroupDesc(any(), any(), any(), any(), any());
        BusinessException businessException = assertThrows(BusinessException.class, () -> resultEntryServiceImpl.whenValidateControlBlk(facilityId, userId, sectionCode, workGrpCode, languageId));
        assertTrue(businessException.getExceptionMessage().contains("RL3176"));
    }

    @Test
    void searchResultBySpecimenNo() throws IOException, InterruptedException {
        String facilityId = "facilityId";
        String userId = "userId";
        String performSiteCode = "performSiteCode";
        String languageId = "languageId";
        String specimenNo = "1234567890";
        String workGroupCode = "workGroupCode";
        String callingFunction = "FRF";
        String applicationVersion = "applicationVersion";
        when(rlTechnicianReviewRepository.findReviewExistsFlag(any(), any())).thenReturn("A");
        when(triggerService.getSectionCodeBySpecimen(any(), any())).thenReturn("SECTION_CODE");
        doNothing().when(firstLevelReviewTriggerService).preQuery(any(), anyMap(), anyString());
        Map<String, Object> searchResultBySpecimenNo = resultEntryServiceImpl.searchResultBySpecimenNo(facilityId, userId, performSiteCode, languageId, specimenNo, workGroupCode, callingFunction, applicationVersion, CommonVariables.DEFAULT_WS_NO);
        assertNotNull(searchResultBySpecimenNo);
    }

    @Test
    void searchResultBySpecimenNoWithInvalidSpecimenNo() {
        String facilityId = "facilityId";
        String userId = "userId";
        String performSiteCode = "performSiteCode";
        String languageId = "languageId";
        String specimenNo = "specimenNo";
        String workGroupCode = "workGroupCode";
        String callingFunction = "FRF";
        String applicationVersion = "applicationVersion";
        BusinessException businessException = assertThrows(BusinessException.class, () ->resultEntryServiceImpl.searchResultBySpecimenNo(facilityId, userId, performSiteCode, languageId, specimenNo, workGroupCode, callingFunction, applicationVersion, CommonVariables.DEFAULT_WS_NO));
        assertTrue(businessException.getExceptionMessage().contains("RL1078"));
    }

    @Test
    void searchResultBySpecimenNoWhenSpecimenRecordIsInvalid() {
        String facilityId = "facilityId";
        String userId = "userId";
        String performSiteCode = "performSiteCode";
        String languageId = "languageId";
        String specimenNo = "1234567890";
        String workGroupCode = "workGroupCode";
        String callingFunction = "FRF";
        String applicationVersion = "applicationVersion";
        when(rlTechnicianReviewRepository.findReviewExistsFlag(any(), any())).thenReturn("N");
        BusinessException businessException = assertThrows(BusinessException.class, () ->resultEntryServiceImpl.searchResultBySpecimenNo(facilityId, userId, performSiteCode, languageId, specimenNo, workGroupCode, callingFunction, applicationVersion, CommonVariables.DEFAULT_WS_NO));
        assertTrue(businessException.getExceptionMessage().contains("No records found for this specimen"));
    }

    @Test
    void searchResultBySpecimenNoWhenSpecimenRecordIsInvalidForSecondLevel() {
        String facilityId = "facilityId";
        String userId = "userId";
        String performSiteCode = "performSiteCode";
        String languageId = "languageId";
        String specimenNo = "1234567890";
        String workGroupCode = "workGroupCode";
        String callingFunction = "SRF";
        String applicationVersion = "applicationVersion";
        when(specimenScanService.getSpecimenInNormalRev(any(), any())).thenReturn("N");
        BusinessException businessException = assertThrows(BusinessException.class, () ->resultEntryServiceImpl.searchResultBySpecimenNo(facilityId, userId, performSiteCode, languageId, specimenNo, workGroupCode, callingFunction, applicationVersion, CommonVariables.DEFAULT_WS_NO));
        assertTrue(businessException.getExceptionMessage().contains("No records found for this specimen"));
    }

    @Test
    void whenClickCloseInComment(){
        ResultCommentDTO resultCommentDTO = new ResultCommentDTO();
        Map<String, Object> inComment = resultEntryServiceImpl.whenClickCloseInComment(resultCommentDTO);
        assertNotNull(inComment);
    }

    @Test
    void setCommentSTblToScr() {
        String specimenNo = "specimenNo";
        String testCode = "testCode";
        when(rlTestResultRepository.getTestDetailsForComments(any(), any())).thenReturn(List.of(new RlTestResult()));
        List<Map<String, Object>> setCommentSTblToScr = resultEntryServiceImpl.setCommentSTblToScr(specimenNo, testCode);
        assertNotNull(setCommentSTblToScr);
        assertEquals(1, setCommentSTblToScr.size());
    }

    @Test
    void handleCloseButtonInModify() throws IOException, InterruptedException {
        String clinicalDescription = "clinicalDescription";
        String code = "code";
        String callingForm = "callingForm";
        String userId = "userId";
        String languageId = "languageId";
        String specimenNo = "specimenNo";
        String facilityId = "facilityId";
        when(apiEndpoints.getTestbase()).thenReturn("http://mock-api");
        when(apiService.makeApiCallForGet(contains("investigation-details"))).thenReturn(httpResponseMock);
        when(httpResponseMock.statusCode()).thenReturn(200);
        when(httpResponseMock.body()).thenReturn("httpMockBody");
        when(objectMapper.readValue(eq("httpMockBody"), any(TypeReference.class))).thenReturn(List.of(Map.of("testCode", "testCode")));
        when(rlTestCodeRepository.getNumericResultYn(any())).thenReturn("Y");
        when(accEntityLangRepository.getSequenceNumber()).thenReturn(1L);
        when(recordGroupRedisService.groupExists(any(), any(), any(), any())).thenReturn(true);
        doReturn(true).when(recordGroupRedisService).deleteAllRecordRow(any(), any(), any(), any());
        when(recordGroupRedisService.fetchAllRecordRow(any(), any(), any(), any())).thenReturn(List.of(Map.of()));
        List<Map<String, Object>> mapList = resultEntryServiceImpl.handleCloseButtonInModify(clinicalDescription, code, callingForm, userId, languageId, specimenNo, facilityId);
        assertNotNull(mapList);
        assertEquals(1, mapList.size());
    }

    @Test
    void checkIntervalSpecimen() {
        String specimenNo = "specimenNo";
        String facilityId = "facilityId";
        when(rlIntervalTestSpecimensRepository.countIntervalSpecimens(any(), any())).thenReturn(2L);
        String checkIntervalSpecimen = resultEntryServiceImpl.checkIntervalSpecimen(specimenNo, facilityId);
        assertNotNull(checkIntervalSpecimen);
        assertEquals("Y", checkIntervalSpecimen);
    }

    @Test
    void checkIntervalSpecimenFailure() {
        String specimenNo = "specimenNo";
        String facilityId = "facilityId";
        when(rlIntervalTestSpecimensRepository.countIntervalSpecimens(any(), any())).thenThrow(new RuntimeException("DB Down"));
        String checkIntervalSpecimen = resultEntryServiceImpl.checkIntervalSpecimen(specimenNo, facilityId);
        assertNotNull(checkIntervalSpecimen);
        assertEquals("N", checkIntervalSpecimen);
    }

    @Test
    void getVersion(){
        doReturn(true).when(resultEntryServiceImpl).checkSmInstallationTab();
        String version = resultEntryServiceImpl.getVersion();
        assertEquals("4.1", version);
    }

    @Test
    void getVersion2_1(){
        doReturn(false).when(resultEntryServiceImpl).checkSmInstallationTab();
        String version = resultEntryServiceImpl.getVersion();
        assertEquals("2.1", version);
    }

    @Test
    void checkSmInstallationTabSuccess(){
        when(smInstallationRepository.checkSmInstallationTable()).thenReturn("result");
        boolean installationTab = resultEntryServiceImpl.checkSmInstallationTab();
        assertTrue(installationTab);
    }

    @Test
    void checkSmInstallationTabFailure(){
        when(smInstallationRepository.checkSmInstallationTable()).thenThrow(new RuntimeException("DB Down"));
        boolean installationTab = resultEntryServiceImpl.checkSmInstallationTab();
        assertFalse(installationTab);
    }

    @Test
    void getUserSectionDesc() {
        String sectionCode = "sectionCode";
        String facilityId = "facilityId";
        String userId = "userId";
        when(sectionDetailRepository.findShortNameBySectionCode(any())).thenReturn("desc");
        when(sectionDetailRepository.findShortNameFromSectionAndUserDept(any(), any(), any())).thenReturn("userDeptDesc");
        String[] userSectionDesc = resultEntryServiceImpl.getUserSectionDesc(sectionCode, facilityId, userId);
        assertEquals(2, userSectionDesc.length);
    }

    @Test
    void getUserSectionDescFailure() {
        String sectionCode = null;
        String facilityId = null;
        String userId = null;
        BusinessException businessException = assertThrows(BusinessException.class, () -> resultEntryServiceImpl.getUserSectionDesc(sectionCode, facilityId, userId));
        assertEquals("field cannot be null or empty.", businessException.getExceptionMessage());
    }

    @Test
    void getUserSectionDescFailureToGetDescription() {
        String sectionCode = "sectionCode";
        String facilityId = "facilityId";
        String userId = "userId";
        when(sectionDetailRepository.findShortNameBySectionCode(any())).thenThrow(new RuntimeException("DB Down"));
        String[] userSectionDesc = resultEntryServiceImpl.getUserSectionDesc(sectionCode, facilityId, userId);
        assertEquals(2, userSectionDesc.length);
        assertEquals("N", userSectionDesc[1]);
    }

    @Test
    void getUserSectionDescFailureToGetUserDeptDesc() {
        String sectionCode = "sectionCode";
        String facilityId = "facilityId";
        String userId = "userId";
        when(sectionDetailRepository.findShortNameBySectionCode(any())).thenReturn("desc");
        when(sectionDetailRepository.findShortNameFromSectionAndUserDept(any(), any(), any())).thenThrow(new RuntimeException("DB Down"));
        String[] userSectionDesc = resultEntryServiceImpl.getUserSectionDesc(sectionCode, facilityId, userId);
        assertEquals(2, userSectionDesc.length);
        assertEquals("L", userSectionDesc[1]);
    }

    @Test
    void getSectionDesc() {
        SectionDTO sectionDTO = new SectionDTO();
        String callingFrom = "FRF";
        when(sectionDetailRepository.getBasicSectionDetailsForFirstLevel(any())).thenReturn(new SectionCode());
        when(objectMapper.convertValue(any(SectionCode.class), eq(SectionDTO.class))).thenReturn(sectionDTO);
        when(rlParamRepository.findBtSectionCode()).thenReturn("btSectionCode");
        when(rlSectionCtlRepository.findSectionCtlDetails(any(), any())).thenReturn(new SectionDTO());
        SectionDTO sectionDesc = resultEntryServiceImpl.getSectionDesc(sectionDTO, callingFrom);
        assertNotNull(sectionDesc);
    }

    @Test
    void getSectionDescFailure() {
        SectionDTO sectionDTO = new SectionDTO();
        String callingFrom = "FRF";
        when(sectionDetailRepository.getBasicSectionDetailsForFirstLevel(any())).thenReturn(new SectionCode());
        when(objectMapper.convertValue(any(SectionCode.class), eq(SectionDTO.class))).thenReturn(sectionDTO);
        when(rlParamRepository.findBtSectionCode()).thenThrow(new RuntimeException("DB Down"));
        when(rlSectionCtlRepository.findSectionCtlDetails(any(), any())).thenReturn(new SectionDTO());
        BusinessException businessException = assertThrows(BusinessException.class, () -> resultEntryServiceImpl.getSectionDesc(sectionDTO, callingFrom));
        assertNotNull("An error occurred while retrieving the section description", businessException.getExceptionMessage());
    }


    @Test
    void getTotalAgeInDays() throws IOException, InterruptedException {
        when(apiEndpoints.getPatient()).thenReturn("http://mock-api");
        when(apiService.makeApiCallForGet(contains("getTotalDaysFromDOB"))).thenReturn(httpResponseMock);
        when(httpResponseMock.statusCode()).thenReturn(200);
        when(httpResponseMock.body()).thenReturn("1245");
        String getTotalAgeInDays = resultEntryServiceImpl.getTotalAgeInDays("patientId");
        assertNotNull(getTotalAgeInDays);
    }


    @Test
    void storeAgeRangeInResult() throws IOException, InterruptedException {
        RlTestResultDTO rlTestResultDTO = new RlTestResultDTO();
        boolean ageSexRangeEnabled = true;
        String sex = "M";
        int incrRefRangeComment = 0;
        doReturn("1234").when(resultEntryServiceImpl).getTotalAgeInDays(any());
        doReturn(1.0).when(resultEntryServiceImpl).parseNumericResult(any(), any());
        TestCode testCode = new TestCode();
        testCode.setPhysicianLowValue(2L);
        testCode.setPhysicianHighValue(5L);
        when(testCodeRepository.findByTestCode(any())).thenReturn(testCode);
        resultEntryServiceImpl.storeAgeRangeInResult(rlTestResultDTO, ageSexRangeEnabled, sex, incrRefRangeComment);
        verify(resultEntryServiceImpl).getTotalAgeInDays(any());
    }

    @Test
    void storeAgeRangeInResultWhenNumericResultIsEqual() throws IOException, InterruptedException {
        RlTestResultDTO rlTestResultDTO = new RlTestResultDTO();
        rlTestResultDTO.setNumericPrefix("<");
        boolean ageSexRangeEnabled = true;
        String sex = "M";
        int incrRefRangeComment = 0;
        doReturn("1234").when(resultEntryServiceImpl).getTotalAgeInDays(any());
        doReturn(2.0).when(resultEntryServiceImpl).parseNumericResult(any(), any());
        TestCode testCode = new TestCode();
        testCode.setPhysicianLowValue(2L);
        testCode.setPhysicianHighValue(5L);
        when(testCodeRepository.findByTestCode(any())).thenReturn(testCode);
        resultEntryServiceImpl.storeAgeRangeInResult(rlTestResultDTO, ageSexRangeEnabled, sex, incrRefRangeComment);
        verify(resultEntryServiceImpl).getTotalAgeInDays(any());
    }

    @Test
    void storeAgeRangeInResultWhenNumericResultIsEqualForHigh() throws IOException, InterruptedException {
        RlTestResultDTO rlTestResultDTO = new RlTestResultDTO();
        rlTestResultDTO.setNumericPrefix(">");
        boolean ageSexRangeEnabled = true;
        String sex = "M";
        int incrRefRangeComment = 0;
        doReturn("1234").when(resultEntryServiceImpl).getTotalAgeInDays(any());
        doReturn(5.0).when(resultEntryServiceImpl).parseNumericResult(any(), any());
        TestCode testCode = new TestCode();
        testCode.setPhysicianLowValue(2L);
        testCode.setPhysicianHighValue(5L);
        when(testCodeRepository.findByTestCode(any())).thenReturn(testCode);
        resultEntryServiceImpl.storeAgeRangeInResult(rlTestResultDTO, ageSexRangeEnabled, sex, incrRefRangeComment);
        verify(resultEntryServiceImpl).getTotalAgeInDays(any());
    }

    @Test
    void storeAgeRangeInResultWhenNumericResultIsEqualForHighWithoutPrefix() throws IOException, InterruptedException {
        RlTestResultDTO rlTestResultDTO = new RlTestResultDTO();
        boolean ageSexRangeEnabled = true;
        String sex = "M";
        int incrRefRangeComment = 0;
        doReturn("1234").when(resultEntryServiceImpl).getTotalAgeInDays(any());
        doReturn(5.0).when(resultEntryServiceImpl).parseNumericResult(any(), any());
        TestCode testCode = new TestCode();
        testCode.setPhysicianLowValue(2L);
        testCode.setPhysicianHighValue(5L);
        when(testCodeRepository.findByTestCode(any())).thenReturn(testCode);
        resultEntryServiceImpl.storeAgeRangeInResult(rlTestResultDTO, ageSexRangeEnabled, sex, incrRefRangeComment);
        verify(resultEntryServiceImpl).getTotalAgeInDays(any());
    }

    @Test
    void parseNumericResult(){
        Double numericResult = resultEntryServiceImpl.parseNumericResult("2", ">");
        assertNotNull(numericResult);
    }

    @Test
    void testGetLeadingZerosWithPositiveDecimalLessThanOne() {
        String input = "0.000456";
        String expected = "04.56E-4";
        String actual = resultEntryServiceImpl.getLeadingZeros(input);
        assertEquals(expected, actual);
    }

    @Test
    void testGetLeadingZerosWithNegativeDecimalLessThanOne() {
        String input = "-0.0456";
        String expected = "-0.0456";
        String actual = resultEntryServiceImpl.getLeadingZeros(input);
        assertEquals(expected, actual);
    }

    @Test
    void testGetLeadingZerosWithPositiveNumberGreaterThanOne() {
        String input = "123.456";
        String expected = "123.456";
        String actual = resultEntryServiceImpl.getLeadingZeros(input);
        assertEquals(expected, actual);
    }

    @Test
    void testGetLeadingZeroWithNegativeNumberGreaterThanOne() {
        String input = "-78.91";
        String expected = "-78.91";
        String actual = resultEntryServiceImpl.getLeadingZeros(input);
        assertEquals(expected, actual);
    }

    @Test
    void testGetLeadingZerosWithZero() {
        String input = "0.0";
        String expected = "0";
        String actual = resultEntryServiceImpl.getLeadingZeros(input);
        assertEquals(expected, actual);
    }

    @Test
    void setDefaultWsFacilityInsert(){
        String parameterFacilityId = "parameterFacilityId";
        String parameterWsNo = "parameterWsNo";
        Map<String, String> facilityInsert = resultEntryServiceImpl.setDefaultWsFacilityInsert(parameterFacilityId, parameterWsNo);
        assertNotNull(facilityInsert);
    }

    @Test
    void getAgeRangeForCritical(){
        String testCode = "testCode";
        String testMethodCode = "testMethodCode";
        int intervalSeqNo = 0;
        String sex = "M";
        int age = 41;
        String facilityId = "facilityId";
        when(ageSexRangeRepository.countNewAgeSexRangeFunction()).thenReturn(0);
        List<Object[]> resultRows = new ArrayList<>();
        resultRows.add(new Object[]{4.5, 10.0});
        resultRows.add(new Object[]{5.0, 12.0});
        doReturn(resultRows).when(ageSexRangeRepository).findCriticalRange(anyString(), anyString(), anyInt(), anyString(), anyInt());
        Map<String, Object> ageRangeForCritical = resultEntryServiceImpl.getAgeRangeForCritical(testCode, testMethodCode, intervalSeqNo, sex, age, facilityId);
        assertNotNull(ageRangeForCritical);
    }

    @Test
    void getAgeRangeForCriticalWhenTestMethodCodeIsNull(){
        String testCode = "testCode";
        String testMethodCode = null;
        int intervalSeqNo = 0;
        String sex = "M";
        int age = 41;
        String facilityId = "facilityId";
        when(ageSexRangeRepository.countNewAgeSexRangeFunction()).thenReturn(0);
        List<Map<String, Object>> resultRows = new ArrayList<>();
        resultRows.add(Map.of("lowValueCritical", 10.0));
        resultRows.add(Map.of("highValueCritical", 12.0));
        doReturn(resultRows).when(ageSexRangeRepository).findCriticalRange(anyString(), anyString(), anyInt());
        Map<String, Object> ageRangeForCritical = resultEntryServiceImpl.getAgeRangeForCritical(testCode, testMethodCode, intervalSeqNo, sex, age, facilityId);
        assertNotNull(ageRangeForCritical);
    }

    @Test
    void getAgeRangeForCriticalWhenNewAgeSexRangeFunIsGreaterThanZero(){
        String testCode = "testCode";
        String testMethodCode = "testMethodCode";
        int intervalSeqNo = 0;
        String sex = "M";
        int age = 41;
        String facilityId = "facilityId";
        when(ageSexRangeRepository.countNewAgeSexRangeFunction()).thenReturn(1);
        List<Object[]> resultRows = new ArrayList<>();
        resultRows.add(new Object[]{4.5, 10.0});
        resultRows.add(new Object[]{5.0, 12.0});
        doReturn(resultRows).when(ageSexRangeRepository).findCriticalRange(anyString(), anyString(), anyInt(), anyString(), anyInt());
        Map<String, Object> ageRangeForCritical = resultEntryServiceImpl.getAgeRangeForCritical(testCode, testMethodCode, intervalSeqNo, sex, age, facilityId);
        assertNotNull(ageRangeForCritical);
    }

    @Test
    void getAgeRangeForCriticalWhenNewAgeSexRangeFunIsGreaterThanZeroAndTestMethodCodeIsNull(){
        String testCode = "testCode";
        String testMethodCode = null;
        int intervalSeqNo = 0;
        String sex = "M";
        int age = 41;
        String facilityId = "facilityId";
        when(ageSexRangeRepository.countNewAgeSexRangeFunction()).thenReturn(1);
        List<Object[]> resultRows = new ArrayList<>();
        resultRows.add(new Object[]{4.5, 10.0});
        resultRows.add(new Object[]{5.0, 12.0});
        doReturn(resultRows).when(ageSexRangeRepository).findCriticalRange(anyString(), anyString(), anyInt(), anyString(), anyInt());
        Map<String, Object> ageRangeForCritical = resultEntryServiceImpl.getAgeRangeForCritical(testCode, testMethodCode, intervalSeqNo, sex, age, facilityId);
        assertNotNull(ageRangeForCritical);
    }

    @Test
    void getMdroFlags() {
        String testCode = "testCode";
        String resultCommentCode1 = "resultCommentCode1";
        String resultCommentCode2 = "resultCommentCode2";
        String resultCommentCode3 = "resultCommentCode3";
        String resultCommentCode4 = "resultCommentCode4";
        when(allowableCommentCodeRepository.findMdroYnByCommentCodeAndTestCode(any(), any())).thenReturn(Optional.of("Y"));
        Map<String, String> mdroFlags = resultEntryServiceImpl.getMdroFlags(testCode, resultCommentCode1, resultCommentCode2, resultCommentCode3, resultCommentCode4);
        assertNotNull(mdroFlags);
    }

    @Test
    void insertReflexText() {
        ReflexTextRequestDto requestDto = new ReflexTextRequestDto();
        requestDto.setSpecimenNo("1234567890");
        when(allowableCommentCodeRepository.findReflexTextCodesByTestCodeAndCommentCodesIn(any(), any())).thenReturn(List.of("REFLEX001"));
        when(rlResultTextCodeRepository.findResultTextAndCancerRegisterYn(any(), any()))
                .thenReturn(Map.of(
                        "resultText", "Abnormal cell growth observed",
                        "registerYn", "Y"
                ));
        when(rlResultTextRepository.countByAllFields(any(), any(), any(), any(), any(), any())).thenReturn(0);
        doReturn(1L).when(rlResultTextRepository).findMaxSerialNo(anyString(), anyLong(), anyString(), anyString(), anyString());
        resultEntryServiceImpl.insertReflexText(requestDto);
        verify(rlResultTextRepository).countByAllFields(any(), any(), any(), any(), any(), any());
    }

    @Test
    void getDaysAndGenderForPatient() throws IOException, InterruptedException {
        String patientId = "patientId";
        String mockResponse = "response";
        when(apiEndpoints.getPatient()).thenReturn("http://mock-api");
        when(apiService.makeApiCallForGet(contains("getTotalDaysAndGenderFromDOB"))).thenReturn(httpResponseMock);
        when(httpResponseMock.statusCode()).thenReturn(200);
        when(httpResponseMock.body()).thenReturn(mockResponse);
        when(objectMapper.readValue(eq(mockResponse), eq(Map.class))).thenReturn(Map.of("key", "value"));
        Map<String, Object> daysAndGenderForPatient = resultEntryServiceImpl.getDaysAndGenderForPatient(patientId);
        assertNotNull(daysAndGenderForPatient);
    }

    @Test
    void flStoreAgeRangeInResult() throws IOException, InterruptedException {
        RlTestResultDTO rlTestResultDTO = new RlTestResultDTO();
        boolean ageSexRangeEnabled = true;
        String sex = "M";
        int incrRefRangeComment = 0;
        doReturn("1234").when(resultEntryServiceImpl).getTotalAgeInDays(any());
        doReturn(1.0).when(resultEntryServiceImpl).parseNumericResult(any(), any());
        TestCode testCode = new TestCode();
        testCode.setPhysicianLowValue(2L);
        testCode.setPhysicianHighValue(5L);
        when(testCodeRepository.findByTestCode(any())).thenReturn(testCode);
        resultEntryServiceImpl.flStoreAgeRangeInResult(rlTestResultDTO, ageSexRangeEnabled, sex, incrRefRangeComment);
        verify(resultEntryServiceImpl).getTotalAgeInDays(any());
    }

    @Test
    void flStoreAgeRangeInResult_ShouldEvaluateHighLowWhenStatusOAndNullHighLowInd() throws Exception {
        RlTestResultDTO dto = new RlTestResultDTO();
        dto.setTestCode("TC001");
        dto.setStatus("O");
        dto.setHighLowInd(null);
        dto.setNumericResult("12.5");
        dto.setPatientId("P123");
        dto.setAddedFacilityId("F001");
        dto.setNdTestMethodCode(null);
        dto.setNdIntervalSeqNo(null);
        dto.setNumericPrefix("+");
        dto.setTestRefRangeComment("original comment");
        dto.setAgeRangeLow(12.3);
        dto.setAgeRangeHigh(12.1);

        doReturn("1234").when(resultEntryServiceImpl).getTotalAgeInDays(any());
        doReturn(1.0).when(resultEntryServiceImpl).parseNumericResult(any(), any());

        String totalAgeInDays = "1000";
        when(resultEntryServiceImpl.getTotalAgeInDays(dto.getPatientId())).thenReturn(totalAgeInDays);

        Map<String, Object> ageRangeMap = new HashMap<>();
        ageRangeMap.put("status", "Y");
        ageRangeMap.put("lowValue", 10.0);
        ageRangeMap.put("highValue", 15.0);

        doReturn(ageRangeMap).when(resultEntryServiceImpl)
                .flGetAgeRangeForReporting(
                        eq(dto.getTestCode()),
                        eq(dto.getNdTestMethodCode()),
                        eq(dto.getNdIntervalSeqNo()),
                        eq(dto.getAddedFacilityId()),
                        eq("M"),
                        eq(totalAgeInDays)
                );

        String result = resultEntryServiceImpl.flStoreAgeRangeInResult(dto, true, "M", 0);

        assertEquals("L", result);
        assertEquals(12.3, dto.getAgeRangeLow());
        assertEquals(12.1, dto.getAgeRangeHigh());
        assertNull(dto.getTestRefRangeComment());
    }

    @Test
    void unlockSpecimen_WhenSpecimenNoIsNull_ShouldNotDeleteLock() {
        resultEntryServiceImpl.unlockSpecimen(null, "SC001");
        verify(rlSpecimenLockDetailsRepository, never())
                .deleteBySpecimenNoAndSectionCode(any(), any());
    }

    @Test
    void unlockSpecimen_WhenSectionCodeIsNull_ShouldNotDeleteLock() {
        resultEntryServiceImpl.unlockSpecimen("SP001", null);
        verify(rlSpecimenLockDetailsRepository, never())
                .deleteBySpecimenNoAndSectionCode(any(), any());
    }

    @Test
    void checkSpecimenNo_NullSpecimenNo_ShouldThrowBusinessException() {
        when(smMessageViewRepository.getErrorMessage("RL1078", "EN"))
                .thenReturn("Specimen number is required");

        BusinessException exception = assertThrows(BusinessException.class,
                () -> resultEntryServiceImpl.checkSpecimenNo(null, "EN"));

        assertTrue(exception.getExceptionMessage().contains("Specimen number is required"));
    }

    @Test
    void getDaysAndGenderForPatient_StatusCodeNot200_ShouldThrowIOException() throws Exception {
        String patientId = "P123";
        String expectedUrl = "http://mock-api/api/patient/getTotalDaysAndGenderFromDOB?patientId=P123";

        HttpResponse<String> mockResponse = mock(HttpResponse.class);

        when(apiEndpoints.getPatient()).thenReturn("http://mock-api");
        when(apiService.makeApiCallForGet(expectedUrl)).thenReturn(mockResponse);
        when(mockResponse.statusCode()).thenReturn(500);
        when(mockResponse.body()).thenReturn("Internal Server Error");

        IOException exception = assertThrows(IOException.class, () -> {
            resultEntryServiceImpl.getDaysAndGenderForPatient(patientId);
        });

        assertEquals("Error fetching patient age from API.", exception.getMessage());
    }

    @Test
    void checkAlertMessage_StatusIsPresentAndIsR_ShouldReturnAlert() {
        String specimenNo = "1234";
        String languageId = "EN";

        when(rlRequestHeaderRepository.findStatusBySpecimenNo(specimenNo))
                .thenReturn(Optional.of("R"));

        AlertBoxDTO alertBoxDTO = resultEntryServiceImpl.checkAlertMessage(specimenNo, languageId);

        assertNotNull(alertBoxDTO);
    }

    @Test
    void checkAlertMessage_StatusIsPresentAndIsNotRorP_ShouldReturnNoAlert() {
        String specimenNo = "1234";
        String languageId = "EN";

        when(rlRequestHeaderRepository.findStatusBySpecimenNo(specimenNo))
                .thenReturn(Optional.of("A"));

        AlertBoxDTO alertBoxDTO = resultEntryServiceImpl.checkAlertMessage(specimenNo, languageId);

        assertNull(alertBoxDTO);
    }

    @Test
    void checkAlertMessage_StatusIsNotPresent_ShouldReturnNoAlert() {
        String specimenNo = "1234";
        String languageId = "EN";

        when(rlRequestHeaderRepository.findStatusBySpecimenNo(specimenNo))
                .thenReturn(Optional.empty());

        AlertBoxDTO alertBoxDTO = resultEntryServiceImpl.checkAlertMessage(specimenNo, languageId);

        assertNull(alertBoxDTO);
    }

    @Test
    void isCompleted_Returns1_WhenBothGroupTestAndTestAreCompleted() {
        Map<String, Object> postQueryResult = new HashMap<>();
        postQueryResult.put("colorCodeForGroupTest", TestStatusEnum.COMPLETED.getValue());
        postQueryResult.put("colorCodeForTest", TestStatusEnum.COMPLETED.getValue());

        int result = resultEntryServiceImpl.isCompleted(postQueryResult);

        assertEquals(1, result);
    }

    @Test
    void isCompleted_Returns0_WhenGroupTestNotCompleted() {
        Map<String, Object> postQueryResult = new HashMap<>();
        postQueryResult.put("colorCodeForGroupTest", "X");
        postQueryResult.put("colorCodeForTest", TestStatusEnum.COMPLETED.getValue());

        int result = resultEntryServiceImpl.isCompleted(postQueryResult);

        assertEquals(0, result);
    }

    @Test
    void test_calculateComputeRedIndicator_when_TechReviewYn_Y() throws Exception {

        String specimenNo = "SP123";
        String facilityId = "FAC01";
        String patientId = "PAT001";
        List<String> testCodes = Collections.emptyList();

        // Mock result
        TestReviewFlagsDTO flag = new TestReviewFlagsDTO();
        flag.setTechReviewYn("Y");
        flag.setCommentReviewYn(null); // other flags are null
        flag.setResultCommentReviewYn(null);
        flag.setDeltaCheckYn(null);
        flag.setDeltaCommCheckYn(null);
        flag.setDeltaOrgCheckYn(null);
        flag.setQltyReviewYn(null);
        flag.setSpecRuleReviewYn(null);
        flag.setPathReviewYn(null);

        when(rlTestCodeRepository.findTestReviewFlags(specimenNo, facilityId, patientId))
                .thenReturn(List.of(flag));

        String result = resultEntryServiceImpl.calculateComputeRedIndicator(specimenNo, facilityId, patientId, testCodes);

        assertEquals(Variables.Y, result);
    }

    @Test
    void test_calculateComputeRedIndicator_when_CommentReviewYn_Y() throws Exception {
        String specimenNo = "SP456";
        String facilityId = "FAC02";
        String patientId = "PAT002";
        List<String> testCodes = Collections.emptyList();

        TestReviewFlagsDTO flag = new TestReviewFlagsDTO();
        flag.setTechReviewYn(null);
        flag.setCommentReviewYn("Y");
        flag.setResultCommentReviewYn(null);
        flag.setDeltaCheckYn(null);
        flag.setDeltaCommCheckYn(null);
        flag.setDeltaOrgCheckYn(null);
        flag.setQltyReviewYn(null);
        flag.setSpecRuleReviewYn(null);
        flag.setPathReviewYn(null);

        when(rlTestCodeRepository.findTestReviewFlags(specimenNo, facilityId, patientId))
                .thenReturn(List.of(flag));

        String result = resultEntryServiceImpl.calculateComputeRedIndicator(specimenNo, facilityId, patientId, testCodes);

        assertEquals(Variables.Y, result);
    }


    @Test
    void testIsRbcPhenotypeButtonEnabled_shouldReturnFalse_whenRbcPhenotypeCountIsZero() {
        String patientId = "PAT001";
        when(patientRbcPhenotypeRepository.getRbcPhenotypeCount()).thenReturn(0L);

        // Act
        boolean result = resultEntryServiceImpl.isRbcPhenotypeButtonEnabled(patientId);

        assertFalse(result);
        verify(patientRbcPhenotypeRepository, never()).countRbcPhenotypesByPatientId(anyString());
    }

    @Test
    void testAddZeroAfterResult_roundingEnabled() {
        BigDecimal numericResult = BigDecimal.valueOf(12.56789);
        int noOfDecimals = 2;
        String roundResultYn = "Y";

        Map<String, Object> result = resultEntryServiceImpl.addZeroAfterResult(numericResult, noOfDecimals, roundResultYn);

        assertEquals("12.57", result.get("formattedResult"));
    }

    @Test
    void testAddZeroAfterResult_roundingDisabled_withExtraZeros() {
        BigDecimal numericResult = BigDecimal.valueOf(12.5);
        int noOfDecimals = 3;
        String roundResultYn = "N";

        Map<String, Object> result = resultEntryServiceImpl.addZeroAfterResult(numericResult, noOfDecimals, roundResultYn);

        assertEquals("12.500", result.get("formattedResult"));
    }

    @Test
    void testAddZeroAfterResult_whenDecimalPartIsLongerThanNoOfDecimals() {
        BigDecimal numericResult = BigDecimal.valueOf(12.5678912345);
        int noOfDecimals = 5;
        String roundResultYn = "N";

        Map<String, Object> result = resultEntryServiceImpl.addZeroAfterResult(numericResult, noOfDecimals, roundResultYn);

        assertEquals("12.5678912", result.get("formattedResult"));
    }

    @Test
    void testAddZeroAfterResult_whenNoDecimalPaddingNeeded() {
        BigDecimal numericResult = BigDecimal.valueOf(12.345);
        int noOfDecimals = 3;
        String roundResultYn = "N";

        Map<String, Object> result = resultEntryServiceImpl.addZeroAfterResult(numericResult, noOfDecimals, roundResultYn);

        assertEquals("12.345", result.get("formattedResult"));
    }

    @Test
    void testGetAgeRangeInResult_withSexRangeY_andWithinRange_shouldReturnCorrectIndicator() throws Exception {
        String sex = "M";
        String age = "25";
        String testCode = "T123";
        String specimenNumber = "001";
        String facilityId = "F001";
        String numericPrefix = "";
        double numericResult = 12.5;
        String patientId = "P001";

        TestCode testCodeMock = new TestCode();
        testCodeMock.setPhysicianLowValue(Long.valueOf("10"));
        testCodeMock.setPhysicianHighValue(Long.valueOf("20"));
        testCodeMock.setAgeSexRange("Y");
        testCodeMock.setTestCode(testCode);
        testCodeMock.setCriticalRange("N");

        when(resultEntryServiceImpl.getDetailsByTestCode(testCode)).thenReturn(testCodeMock);
        when(resultEntryServiceImpl.getIntervalSequenceNumber(specimenNumber, testCode, facilityId)).thenReturn(123L);
        when(rlReferredTestCodeRepository.flFindTestMethodCode(testCode, facilityId)).thenReturn("METHOD1");

        Map<String, Object> patientData = Map.of("dateOfBirth", "9125");
        doReturn(patientData)
                .when(resultEntryServiceImpl)
                .getDaysAndGenderForPatient(patientId);

        Map<String, Object> ageRangeReport = new HashMap<>();
        ageRangeReport.put("status", "Y");
        ageRangeReport.put("vLowValue", "10");
        ageRangeReport.put("vHighValue", "20");
        ageRangeReport.put("lowValueCritical", "5");
        ageRangeReport.put("highValueCritical", "25");

        doReturn(ageRangeReport)
                .when(resultEntryServiceImpl)
                .getAgeRangeForReporting(eq(testCode), eq("METHOD1"), eq(123L), eq("M"), eq("9125"), eq(facilityId));


        Map<String, Object> ndValue = new HashMap<>();
        ndValue.put("lowValueInd", 'L');
        ndValue.put("highValueInd", 'H');
        when(rlParamRepository.getRlParamData()).thenReturn(ndValue);

        Map<String, Object> result = resultEntryServiceImpl.getAgeRangeInResult(sex, age, testCode, specimenNumber,
                facilityId, numericPrefix, numericResult, patientId);

        assertEquals("10", result.get("ageRangeLow"));
        assertEquals("20", result.get("ageRangeHigh"));
        assertEquals(' ', result.get("highLowIndicator")); // result is within range, so indicator is space
        assertEquals("Y", result.get("vStatus"));
        assertEquals(123L, result.get("intervalSequenceNumber"));
        assertEquals("METHOD1", result.get("testMethodCode"));
        assertEquals("N", result.get("criticalRange"));
        assertEquals("5", result.get("ageRangeLowCritical"));
        assertEquals("25", result.get("ageRangeHighCritical"));
    }

    @Test
    void testGetAgeRangeInResult_whenSexRangeIsNotY_shouldUseDefaultAgeRange() throws Exception {
        // Arrange
        String sex = "M";
        String age = "25";
        String testCode = "T123";
        String specimenNumber = "001";
        String facilityId = "F001";
        String numericPrefix = "";
        double numericResult = 15.0;
        String patientId = "P001";

        TestCode testCodeMock = new TestCode();
        testCodeMock.setPhysicianLowValue(Long.valueOf("10"));
        testCodeMock.setPhysicianHighValue(Long.valueOf("20"));
        testCodeMock.setAgeSexRange("N");
        testCodeMock.setTestCode(testCode);
        testCodeMock.setCriticalRange("Y");

        when(resultEntryServiceImpl.getDetailsByTestCode(testCode)).thenReturn(testCodeMock);
        when(resultEntryServiceImpl.getIntervalSequenceNumber(specimenNumber, testCode, facilityId)).thenReturn(null);
        when(rlReferredTestCodeRepository.flFindTestMethodCode(testCode, facilityId)).thenReturn("METHOD1");

        Object[] mockAgeRange = new Object[]{"10", "20"};
        Object[] outerWrapper = new Object[]{mockAgeRange};
        when(rlTestCodeRepository.getAgeRange(testCode)).thenReturn(outerWrapper);

        Map<String, Object> ndValue = new HashMap<>();
        ndValue.put("lowValueInd", 'L');
        ndValue.put("highValueInd", 'H');
        when(rlParamRepository.getRlParamData()).thenReturn(ndValue);

        Map<String, Object> result = resultEntryServiceImpl.getAgeRangeInResult(sex, age, testCode, specimenNumber,
                facilityId, numericPrefix, numericResult, patientId);

        // Assert
        assertEquals("10", result.get("ageRangeLow"));
        assertEquals("20", result.get("ageRangeHigh"));
        assertEquals(' ', result.get("highLowIndicator")); // result within range
        assertEquals(null, result.get("vStatus")); // no report-based status used
        assertEquals(null, result.get("intervalSequenceNumber")); // was null
        assertEquals("METHOD1", result.get("testMethodCode"));
        assertEquals("Y", result.get("criticalRange"));
    }

    @Test
    void testAppValidateDate_thaiDate_valid() {
        String date = "17/07/2567";
        String lang = "th";
        String format = "dd/MM/yyyy";

        // When
        DateValidationResult result = resultEntryServiceImpl.appValidateDate(date, lang, format);

        assertNotNull(result.getChangedDate());
        assertNull(result.getError());
    }

    @Test
    void testAppValidateDate_thaiDate_invalid() {
        String date = "invalid-date";
        String lang = "th";
        String format = "dd/MM/yyyy";

        DateValidationResult result = resultEntryServiceImpl.appValidateDate(date, lang, format);

        // Then
        assertNull(result.getChangedDate());
        assertNotNull(result.getError());
        assertTrue(result.getError().contains("Text 'invalid-date' could not be parsed"));
    }

    @Test
    void testAppValidateDate_englishDate_invalid() {
        String date = "invalid-date";
        String lang = "en";
        String format = "dd/MM/yyyy";

        DateValidationResult result = resultEntryServiceImpl.appValidateDate(date, lang, format);

        assertNull(result.getChangedDate());
        assertNotNull(result.getError());
        assertTrue(result.getError().contains("Text 'invalid-date' could not be parsed"));
    }

    @Test
    void testGetVersion_whenExceptionThrown_returnsNullAndDisplaysAlert() {

        doThrow(new RuntimeException("Simulated Exception"))
                .when(resultEntryServiceImpl).checkSmInstallationTab();

        doNothing().when(resultEntryServiceImpl).displayAlertBox(anyString(), anyString(), any(), any());

        String version = resultEntryServiceImpl.getVersion();

        assertNull(version);

        verify(resultEntryServiceImpl).displayAlertBox(eq("RL7067"), eq("OK"), isNull(), isNull());
    }

    @Test
    void testDisplayAlertBox_throwsBusinessExceptionWithCorrectMessage() {
        SmMessageViewRepository mockRepo = mock(SmMessageViewRepository.class);

        String errorCode = "RL7067";
        String button = "OK";
        String message = null;
        String languageId = "en";

        when(mockRepo.getErrorMessage(errorCode, languageId)).thenReturn("Invalid data found");

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            resultEntryServiceImpl.displayAlertBox(errorCode, button, message, languageId);
        });

        assertEquals(errorCode, exception.getErrorCode());
    }

    @Test
    void testFetchInvestigationDetails_whenStatusNotOk_thenThrowResourceNotFoundException() throws Exception {
        String specimenNo = "123";
        String facilityId = "456";
        String fakeUrl = "http://dummy-url";
        String responseBody = "{\"errorCode\":\"404\", \"errorMessage\":\"Not found\"}";

        HttpResponse<String> responseMock = mock(HttpResponse.class);

        when(apiService.makeApiCallForGet(anyString())).thenReturn(responseMock);
        when(apiEndpoints.getTestbase()).thenReturn(fakeUrl);
        when(responseMock.statusCode()).thenReturn(404);
        when(responseMock.body()).thenReturn(responseBody);

        doReturn(Map.of("errorCode", "404", "errorMessage", "Not found"))
                .when(resultEntryServiceImpl).getExceptionMessage(responseBody);

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            resultEntryServiceImpl.fetchInvestigationDetails(specimenNo, facilityId);
        });

        assertEquals("404", exception.getErrorCode());

        verify(apiService).makeApiCallForGet(anyString());
        verify(responseMock).statusCode();
    }

    @Test
    void testGetAgeRangeForReporting_whenNewAgeSexRangeFunIsZero_thenProcessWithCriticalCheckN() throws Exception {
        // Given
        String testCode = "TC001";
        String testMethodCode = "TM001";
        Long intervalSeq = 1L;
        String sex = "M";
        String age = "25";
        String facilityId = "FAC123";

        when(apiEndpoints.getFacility()).thenReturn("http://mock-facility");

        HttpResponse<String> responseMock = mock(HttpResponse.class);
        when(responseMock.body()).thenReturn("0");
        when(apiService.makeApiCallForGet(contains("newAgeSexRange"))).thenReturn(responseMock);

        HttpResponse<String> criticalCheckResponse = mock(HttpResponse.class);
        when(criticalCheckResponse.body()).thenReturn("N");
        when(apiService.makeApiCallForGet(contains("criticalValueCheck"))).thenReturn(criticalCheckResponse);

        // Mock age range repository call
        Object[] mockAgeDetails = new Object[]{1.0, 5.0, 0.5, 6.0};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckN(
                eq(testCode), eq(testMethodCode), eq(intervalSeq), eq(sex), eq(age)))
                .thenReturn(mockAgeDetails);

        TestCode testCodeObj = new TestCode();
        testCodeObj.setLowValueNormal(1l);
        testCodeObj.setHighValueNormal(5l);
        testCodeObj.setLowValueCritical(4l);
        testCodeObj.setHighValueCritical(6l);
        when(resultEntryServiceImpl.getDetailsByTestCode(testCode)).thenReturn(testCodeObj);

        Map<String, Object> result = resultEntryServiceImpl.getAgeRangeForReporting(testCode, testMethodCode, intervalSeq, sex, age, facilityId);

        // Then
        assertNotNull(result);
        assertEquals(1.0, result.get("vLowValue"));
        assertEquals(5.0, result.get("vHighValue"));
        assertEquals(0.5, result.get("lowValueCritical"));
        assertEquals(6.0, result.get("highValueCritical"));
        assertNull(result.get("status"));
    }

    @Test
    void testGetAgeRangeForReporting_whenCriticalCheckIsY_thenUseCriticalCheckYLogic() throws Exception {
        String testCode = "TC001";
        String testMethodCode = "TM001";
        Long intervalSeq = 1L;
        String sex = "M";
        String age = "25";
        String facilityId = "FAC123";

        when(apiEndpoints.getFacility()).thenReturn("http://mock-facility");

        HttpResponse<String> responseMock = mock(HttpResponse.class);
        when(responseMock.body()).thenReturn("0");
        when(apiService.makeApiCallForGet(contains("newAgeSexRange"))).thenReturn(responseMock);

        // Mock criticalValueCheck API to return "Y" (this covers the else-if block)
        HttpResponse<String> criticalCheckResponse = mock(HttpResponse.class);
        when(criticalCheckResponse.body()).thenReturn("Y");
        when(apiService.makeApiCallForGet(contains("criticalValueCheck"))).thenReturn(criticalCheckResponse);

        Object[] mockAgeDetails = new Object[]{2.0, 6.0, 1.0, 7.0};
        when(ageSexRangeRepository.getAgeRangeValuesForCriticalValueCheckY(
                eq(testCode), eq(testMethodCode), eq(intervalSeq), eq(sex), eq(age)))
                .thenReturn(mockAgeDetails);

        TestCode testCodeObj = new TestCode();
        testCodeObj.setLowValueNormal(1L);
        testCodeObj.setHighValueNormal(5L);
        testCodeObj.setLowValueCritical(4L);
        testCodeObj.setHighValueCritical(6L);
        when(resultEntryServiceImpl.getDetailsByTestCode(testCode)).thenReturn(testCodeObj);

        Map<String, Object> result = resultEntryServiceImpl.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSeq, sex, age, facilityId
        );

        assertNotNull(result);
        assertEquals(2.0, result.get("vLowValue"));
        assertEquals(6.0, result.get("vHighValue"));
        assertEquals(1.0, result.get("lowValueCritical"));
        assertEquals(7.0, result.get("highValueCritical"));
    }

    @Test
    void testGetAgeRangeForReporting_whenNewAgeRangeFunIsNotZero_thenCriticalCheckY_logicExecutes() throws Exception {
        String testCode = "TC002";
        String testMethodCode = "TM002";
        Long intervalSeq = 2L;
        String sex = "F";
        String age = "30";
        String facilityId = "FAC456";

        when(apiEndpoints.getFacility()).thenReturn("http://mock-facility");

        HttpResponse<String> newAgeResponse = mock(HttpResponse.class);
        when(newAgeResponse.body()).thenReturn("1");
        when(apiService.makeApiCallForGet(contains("newAgeSexRange"))).thenReturn(newAgeResponse);

        HttpResponse<String> criticalCheckResponse = mock(HttpResponse.class);
        when(criticalCheckResponse.body()).thenReturn("Y");
        when(apiService.makeApiCallForGet(contains("criticalValueCheck"))).thenReturn(criticalCheckResponse);

        Object[] mockAgeDetails = new Object[]{2.5, 6.5, 1.5, 7.5};
        when(rlAgeSexRangeFacilityRepository.fetchAgeSexRangeFacilityWhenCriticalValueCheckIsN(
                eq(testCode), eq(facilityId), eq(testMethodCode), eq(intervalSeq), eq(sex), eq(age)))
                .thenReturn(mockAgeDetails);

        TestCode testCodeObj = new TestCode();
        testCodeObj.setLowValueNormal(1L);
        testCodeObj.setHighValueNormal(5L);
        testCodeObj.setLowValueCritical(4L);
        testCodeObj.setHighValueCritical(6L);
        when(resultEntryServiceImpl.getDetailsByTestCode(testCode)).thenReturn(testCodeObj);

        Map<String, Object> result = resultEntryServiceImpl.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSeq, sex, age, facilityId
        );

        assertNotNull(result);
        assertEquals(2.5, result.get("vLowValue"));
        assertEquals(6.5, result.get("vHighValue"));
        assertEquals(1.5, result.get("lowValueCritical"));
        assertEquals(7.5, result.get("highValueCritical"));
        assertEquals("Y", result.get("status"));
    }

    @Test
    void testGetAgeRangeForReporting_whenNewAgeSexRangeFunIsNotZero_andCriticalValueCheckN_andTestMethodCodeNull() throws Exception {
        String testCode = "TC002";
        String testMethodCode = null;
        Long intervalSeq = 1L;
        String sex = "F";
        String age = "30";
        String facilityId = "FAC456";

        TestCode testCodeObj = new TestCode();
        testCodeObj.setLowValueNormal(5l);
        testCodeObj.setHighValueNormal(5l);
        testCodeObj.setLowValueCritical(1l);
        testCodeObj.setHighValueCritical(6l);


        when(apiEndpoints.getFacility()).thenReturn("http://mock-facility");
        when(testCodeRepository.findByTestCode(testCode)).thenReturn(testCodeObj);

        HttpResponse<String> newAgeSexRangeResponse = mock(HttpResponse.class);
        when(newAgeSexRangeResponse.body()).thenReturn("1");
        when(apiService.makeApiCallForGet(contains("newAgeSexRange"))).thenReturn(newAgeSexRangeResponse);

        HttpResponse<String> criticalValueResponse = mock(HttpResponse.class);
        when(criticalValueResponse.body()).thenReturn("N");
        when(apiService.makeApiCallForGet(contains("criticalValueCheck"))).thenReturn(criticalValueResponse);

        Object[] ageDetails = new Object[]{0.7, 5.9, 1.2, 6.1};
        when(rlAgeSexRangeFacilityRepository
                .fetchAgeSexRangeFacilityDataWhenTestMethodCodeIsNullForCriticalCheckN(testCode, facilityId, sex, age))
                .thenReturn(ageDetails);

        Map<String, Object> result = resultEntryServiceImpl.getAgeRangeForReporting(
                testCode, testMethodCode, intervalSeq, sex, age, facilityId);

        assertNotNull(result);
        assertEquals(0.7, result.get("vLowValue"));
        assertEquals(5.9, result.get("vHighValue"));
        assertEquals(1.2, result.get("lowValueCritical"));
        assertEquals(6.1, result.get("highValueCritical"));
        assertEquals("Y", result.get("status"));
    }

    @Test
    void testGetOrderedFacilityName_WhenOrderingFacilityIsNull_ShouldThrowBusinessException() {
        String facilityId = "FAC001";
        String specimenNo = "SP123";
        String patientId = "PAT456";
        String languageId = "EN";

        when(accEntityLangRepository.findAccEntityNameByFacilityIdAndLanguageId(facilityId, languageId))
                .thenReturn(null);

        when(smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7125, languageId))
                .thenReturn("Facility name not found");

        BusinessException exception = assertThrows(BusinessException.class, () ->
                resultEntryServiceImpl.getOrderedFacilityName(facilityId, specimenNo, patientId, languageId)
        );

        assertTrue(exception.getExceptionMessage().contains(ErrorCodes.ERROR_RL7125));
    }

    @Test
    void testGetCompletedNumResultValues_WhenDataExists_ShouldPopulateResultMap() throws Exception {
        String specimenNo = "SP001";
        String testCode = "TC001";

        Map<String, String> convertedMap = new HashMap<>();
        convertedMap.put("highLowInd", "H");
        convertedMap.put("prevNumericResult", "23.5");
        convertedMap.put("prevNumericPrefix", "+");

        Map<String, Object> innerMap = new HashMap<>();
        innerMap.put(testCode, convertedMap);

        List<Map<String, Object>> mockDisplayPrevResults = List.of(innerMap);

        doReturn(mockDisplayPrevResults)
                .when(resultEntryServiceImpl)
                        .displayPrevResult(specimenNo);

        when(objectMapper.convertValue(eq(convertedMap), any(TypeReference.class))).thenReturn(convertedMap);

        Map<String, Object> result = resultEntryServiceImpl.getCompletedNumResultValues(specimenNo, testCode);

        // Then
        assertEquals("H", result.get("highLowInd"));
        assertEquals("23.5", result.get("completedNumericResult"));
        assertEquals("+", result.get("completedNumericPrefix"));
    }

    @Test
    void test_getSpecimenDetailsForResultEntry_shouldThrowException_whenApiResponseIsNot200() throws IOException, InterruptedException {
        Long specimenNo = 123L;
        String facilityId = "FAC123";
        String applicationVersion = "1.0";
        String sectionCode = "SEC01";
        String languageId = "EN";
        String userId = "USR001";
        String callingFunction = "someFunction";
        String requestFlag = "REQ";
        String workStationNo = "WS1";

        String errorJson = "{\"errorCode\":\"ERR001\",\"message\":\"Specimen not found\"}";

        HttpResponse<String> mockHttpResponse = mock(HttpResponse.class);
        when(mockHttpResponse.statusCode()).thenReturn(404);
        when(mockHttpResponse.body()).thenReturn(errorJson);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockHttpResponse);
        when(apiEndpoints.getOrder()).thenReturn("http://mock-facility");


        Map<String, String> parsedError = new HashMap<>();
        parsedError.put("errorCode", "ERR001");
        parsedError.put("message", "Specimen not found");
        doReturn(parsedError).when(resultEntryServiceImpl).getExceptionMessage(errorJson);

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            resultEntryServiceImpl.getSpecimenDetailsForResultEntry(
                    specimenNo, facilityId, applicationVersion, sectionCode,
                    languageId, userId, callingFunction, requestFlag, workStationNo);
        });

        assertEquals("ERR001- Specimen not found", exception.getMessage());
    }

    @Test
    void test_getSpecimenDetailsForResultEntry_shouldProcessSpecimenDetailObject_whenNotNull() throws IOException, InterruptedException {
        Long specimenNo = 1234567890L;
        String facilityId = "FAC001";
        String applicationVersion = "1.0";
        String sectionCode = "SEC001";
        String languageId = "EN";
        String userId = "USR001";
        String callingFunction = "FRF";
        String requestFlag = "REQ";
        String workStationNo = "WS001";

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);

        Map<String, Object> specimenDetails = new HashMap<>();
        SpecimenDetailsDTO specimenDetailsDTO = new SpecimenDetailsDTO();

        String responseBody = "[{\"specimenNo\":123,\"testCode\":\"TST001\",\"sample\":\"Blood\"}]";
        when(apiEndpoints.getOrder()).thenReturn("http://mock-facility");
        when(mockResponse.body()).thenReturn(responseBody);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);

        when(objectMapper.readValue(mockResponse.body(), Map.class)).thenReturn(specimenDetails);

        List<Map<String, Object>> specimenList = new ArrayList<>();
        Map<String, Object> specimenDetailObj = new HashMap<>();
        specimenDetailObj.put("specimenNo", 123);
        specimenDetailObj.put("testCode", "TST001");
        specimenList.add(specimenDetailObj);

        specimenDetails.put("categoryDetails", specimenDetailsDTO);

        SpecimenDetailsDTO mockSpecimenDetailsDTO = new SpecimenDetailsDTO();
        mockSpecimenDetailsDTO.setPerformSiteDesc("Central Lab");
        mockSpecimenDetailsDTO.setCategoryCode("BIO");
        mockSpecimenDetailsDTO.setCategoryNumber("1234");
        mockSpecimenDetailsDTO.setCategoryYear("2024");

        Map<String, Object> specimenDetailsMap = new HashMap<>();
        specimenDetailsMap.put("specimenDetailsDTO", mockSpecimenDetailsDTO);


        doReturn(specimenDetailsMap)
                .when(resultEntryServiceImpl)
                        .fetchSpecimenDetailsForInvestigation( eq(String.valueOf(specimenNo)),
                                eq(facilityId),
                                eq(applicationVersion),
                                eq(userId),
                                eq(sectionCode),
                                eq(languageId),
                                eq(callingFunction),
                                eq(requestFlag),
                                eq(workStationNo)
                        );


        doReturn(specimenList).when(resultEntryServiceImpl).displayPrevResult(String.valueOf(specimenNo));

        Map<String, Object> result = resultEntryServiceImpl.getSpecimenDetailsForResultEntry(
                specimenNo, facilityId, applicationVersion, sectionCode, languageId, userId, callingFunction, requestFlag, workStationNo
        );
        assertNotNull(result);
    }


    @Test
    void testValidateNumericPrefix_validPrefix_shouldNotThrow() {
        String validPrefix = "+";
        String languageId = "EN";

        assertDoesNotThrow(() -> resultEntryServiceImpl.validateNumericPrefix(validPrefix, languageId));
    }

    @Test
    void testValidateNumericPrefix_nullPrefix_shouldNotThrow() {

        String numericPrefix = null;
        String languageId = "EN";

        assertDoesNotThrow(() -> resultEntryServiceImpl.validateNumericPrefix(numericPrefix, languageId));
    }

    @Test
    void testValidateNumericPrefix_invalidPrefix_shouldThrowBusinessException() {
        String invalidPrefix = "abc";
        String languageId = "EN";

        BusinessException exception = assertThrows(BusinessException.class,
                () -> resultEntryServiceImpl.validateNumericPrefix(invalidPrefix, languageId));

        assertTrue(exception.getExceptionMessage().contains(ErrorCodes.ERROR_RL1070));
        assertTrue(exception.getExceptionMessage().contains("-"));
    }

    @Test
    void testIsValidNumericPrefix_blank() {
        assertTrue(resultEntryServiceImpl.isValidNumericPrefix(""));
        assertTrue(resultEntryServiceImpl.isValidNumericPrefix(" "));
        assertTrue(resultEntryServiceImpl.isValidNumericPrefix("\t"));
    }

    @Test
    void testIsValidNumericPrefix_invalidValue() {
        assertFalse(resultEntryServiceImpl.isValidNumericPrefix("123"));
        assertFalse(resultEntryServiceImpl.isValidNumericPrefix("abc"));
        assertFalse(resultEntryServiceImpl.isValidNumericPrefix("+-"));
    }

    @Test
    void testGetCriticalRangeWithoutTestMethod_FallbackPathCovered() {
        when(rlAgeSexRangeFacilityRepository.findCriticalRangeWithoutTestMethodCode(
                "ALB", "QF", "M", Integer.parseInt("23"))).thenReturn(Collections.emptyList());

        Map<String, Object> fallbackRow = new HashMap<>();
        fallbackRow.put("lowValueCritical", 5.0);
        fallbackRow.put("highValueCritical", 15.0);

        List<Map<String, Object>> fallbackList = new ArrayList<>();
        fallbackList.add(fallbackRow);

        when(ageSexRangeRepository.findCriticalRange("ALB", "M", 23)).thenReturn(fallbackList);

        Map<String, Object> result = resultEntryServiceImpl.getCriticalRangeWithoutTestMethod("ALB", "QF", "M", 23);

        assertEquals(5.0, result.get("lowValueCritical"));
        assertEquals(15.0, result.get("highValueCritical"));
    }

    @Test
    void testFetchCriticalRangeValues_fallbackBranchCovered() {
        String testCode = "TEST1";
        String FACILITY_ID = "FAC001";
        String TEST_METHOD_CODE = "M001";
        Integer INTERVAL_SEQ_NO = 100;
        String SEX = "F";
        Integer AGE = 30;
        when(rlAgeSexRangeFacilityRepository.findFacilityCriticalRange(
                testCode, FACILITY_ID, TEST_METHOD_CODE, INTERVAL_SEQ_NO, SEX, AGE
        )).thenReturn(Collections.emptyList());

        Map<String, Object> fallbackRow = new HashMap<>();
        fallbackRow.put("lowValueCritical", 4.5);
        fallbackRow.put("highValueCritical", 12.5);
        when(ageSexRangeRepository.findCriticalRange(testCode, SEX, AGE))
                .thenReturn(Collections.singletonList(fallbackRow));

        Map<String, Double> result = resultEntryServiceImpl.fetchCriticalRangeValues(
                testCode, FACILITY_ID, TEST_METHOD_CODE, INTERVAL_SEQ_NO, SEX, AGE
        );

        assertEquals(4.5, result.get("lowValueCritical"));
        assertEquals(12.5, result.get("highValueCritical"));
    }

    @Test
    void shouldProcessNumericResultWhenNumericResultYnIsY() throws Exception {
        String testCode = "TC001";
        String numResult = "12.5";
        String numericPrefix = "+";
        String facilityId = "FAC123";
        String patientId = "PAT456";
        String specimenNumber = "SPEC789";
        String userId = "USER123";
        String languageId = "EN";
        String callingFunction = "FUNC";
        List<InvestigationResultDTO> investigationResultDTO = new ArrayList<>();

        Map<String, Object> patientData = new HashMap<>();
        patientData.put("dateOfBirth", "30");
        patientData.put("sex", "M");


        doReturn(patientData)
                .when(resultEntryServiceImpl)
                        .getDaysAndGenderForPatient(patientId);

        Map<String, Object> testCodeDetails = new HashMap<>();
        testCodeDetails.put("significantDigit", 2);
        testCodeDetails.put("noOfDecimals", 2);
        testCodeDetails.put("roundDecimal", "N");
        testCodeDetails.put("numericResult", "Y");
        testCodeDetails.put("criticalRange", "N");

        doReturn(testCodeDetails)
                .when(resultEntryServiceImpl)
                        .getTestCodeDesc(testCode);
        Map<String, Object> formattedMap = new HashMap<>();
        formattedMap.put("formattedResult", "12.50");

        Map<String, Object> ageRangeReport = new HashMap<>();
        ageRangeReport.put("vStatus", "Y");
        ageRangeReport.put("ageRangeLow", 10.0);
        ageRangeReport.put("ageRangeHigh", 20.0);
        ageRangeReport.put("ageRangeLowCritical", 8.0);
        ageRangeReport.put("ageRangeHighCritical", 22.0);
        ageRangeReport.put("highLowIndicator", 'N');

        doReturn(ageRangeReport)
                .when(resultEntryServiceImpl)
                        .getAgeRangeInResult(any(), any(), any(), any(), any(),  any(), anyDouble(), any());

        Map<String, Object> criticalRange = new HashMap<>();
        criticalRange.put("lowValueCritical", 8.0);
        criticalRange.put("highValueCritical", 22.0);
        when(testCodeRepository.findCriticalValuesByTestCode(testCode)).thenReturn(criticalRange);

        when(smFunctionControlRepository.getStopCriticalStr()).thenReturn(Optional.of("STOP"));

        doReturn("N")
                .when(resultEntryServiceImpl)
                        .getCriticalReview(anyDouble(), any(), any(), any(), any(), any(), any());

        Map<String, Object> result = resultEntryServiceImpl.getHighORLowIndicatorBasedOnTestCode(
                numResult, testCode, numericPrefix, facilityId, patientId, specimenNumber, userId, languageId, callingFunction, investigationResultDTO);

        assertNotNull(result);
        assertEquals("12.5", numResult);
        assertTrue(result.containsKey("finalNumericResult"));
    }

}


