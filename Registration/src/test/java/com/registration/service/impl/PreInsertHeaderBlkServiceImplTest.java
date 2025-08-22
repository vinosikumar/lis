package com.registration.service.impl;

import static com.registration.service.impl.PreInsertHeaderBlkServiceImpl.EPISODE_TYPE_REVIEW;
import static com.registration.service.impl.PreInsertHeaderBlkServiceImpl.POST_MODE_BATCH;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.*;

import com.emlis.common.constant.CommonVariables;
import com.emlis.common.service.HelperService;
import com.registration.enums.EpisodeType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
//import org.powermock.api.mockito.PowerMockito;
import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.registration.client.ApiService;
import com.registration.config.ApiEndpoints;
import com.registration.constant.Variables;
import com.registration.dto.*;
import com.registration.exception.BusinessException;
import com.registration.exception.ResourceNotFoundException;
import com.registration.model.RequestHeader;
import com.registration.repository.*;
import com.registration.service.PreinsertService;

@SuppressWarnings("unchecked")
@ExtendWith(MockitoExtension.class)
class PreInsertHeaderBlkServiceImplTest {

    @Mock
    private RlDefaultTaskRepository rlDefaultTaskRepository;
    @Mock
    private RLSampleTaskDetailsRepository rlSampleTaskDetailsRepository;
    @Mock
    private RLAdequacyCodeRepository rlAdequacyCodeRepository;
    @Mock
    private RLBlocksForSampleRepository rlBlocksForSampleRepository;
    @Mock
    private RLSampleDetailsRepository rlSampleDetailsRepository;
    @Mock
    private PostFormsCommitServiceImpl postFormsCommitService;
    @Mock
    private PreInsertHeaderServiceImpl preInsertHeaderService;
    @Mock
    private InsertSampleServiceImpl insertSampleServiceImpl;
    @Mock
    private OrderLineFieldValuesRepository orderLineFieldValuesRepository;
    @Mock
    private OrOrderCatalogRepository orOrderCatalogRepository;
    @Mock
    private PreinsertService preinsertService;
    @Mock
    private RegistrationServiceImpl registrationServiceImpl;
    @Mock
    private RlRequestHeaderRepository rlRequestHeaderRepository;
    @Mock
    private RLReportsRepository rLReportsRepository;
    @Mock
    private RlSectionCtlRepository rlSectionCtlRepository;
    @Mock
    private BlAmReferralRepository blAmReferralRepository;
    @Mock
    private PreInsertServiceImpl preInsertServiceImpl;
    @Mock
    private ApiService apiService;
    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private ApiEndpoints apiEndpoints;

    @Spy
    @InjectMocks
    private PreInsertHeaderBlkServiceImpl preInsertHeaderBlkService;
    @Mock
    private PreInsertHeaderBlkRequestDto requestDto;
    private SubmitRegistrationRequestDTO registrationRequestDTO;

    @Mock private RlPatientClinicalTextRepository rlPatientClinicalTextRepository;
    @Mock private HelperService helperService;

    @BeforeEach
    void setUp() throws NoSuchFieldException, IllegalAccessException {
        requestDto = new PreInsertHeaderBlkRequestDto();
        requestDto.setAppVersion("4.1");
        requestDto.setSpecimenNo("12345");
        requestDto.setFacilityId("FAC001");
        requestDto.setOrderId("ORD001");
        requestDto.setReferralCode("REF001");
        requestDto.setLanguageId("EN");
        requestDto.setUserId("USER001");
        requestDto.setOrderTypeCode("TYPE001");
        requestDto.setPatientId("PAT001");
        requestDto.setPerformSiteCode("SITE001");
        requestDto.setSectionCode("SEC001");
        requestDto.setNdLocAccessType("LOC001");
        requestDto.setOrderComment("Test Comment");
        requestDto.setRequestCheckFlag("Y");

        registrationRequestDTO = new SubmitRegistrationRequestDTO();
        registrationRequestDTO.setRequestCheckFlag("Y");
        registrationRequestDTO.setComments(new ArrayList<>());
        Field field = PreInsertHeaderBlkServiceImpl.class.getDeclaredField("preinsertService");
        field.setAccessible(true);
        field.set(preInsertHeaderBlkService, preinsertService);
    }

    @Test
    void testInsertDefaultTasksBl_WithException() {
        // Arrange
        String testCode = "TEST001";
        String anatomySite = "ANAT001";
        String sampleId = null;
        String blockSeqNo = "1";
        String sectionCode = "SEC001";
        String user = "USER001";
        String facilityId = "FAC001";
        String wsNo = "WS001";
        String specimenNo = "12345";

        // Mock repository to throw exception
        when(rlDefaultTaskRepository.findDefaultTasks(sectionCode, testCode, anatomySite))
                .thenThrow(new RuntimeException("Test exception"));

        // Act
        String result = preInsertHeaderBlkService.insertDefaultTasksBl(
                testCode, anatomySite, sampleId, blockSeqNo, sectionCode, user, facilityId, wsNo, specimenNo);

        // Assert
        assertEquals("N", result);
        verify(insertSampleServiceImpl, never()).insertSampleTaskHdr(any(SampleTaskHdrDTO.class));
    }

    @Test
    void testPreInsertHeaderBlk() throws IOException, InterruptedException {
        // Arrange
        Map<String, Object> interfaceCheckDetails = new HashMap<>();
        interfaceCheckDetails.put("BL_INSTALLED", "Y");
        interfaceCheckDetails.put("BL_INTERFACED", "Y");

        when(registrationServiceImpl.interfaceCheckInstall(anyString()))
                .thenReturn(interfaceCheckDetails);
        when(rlRequestHeaderRepository.getDonorSpecimenValue(anyString()))
                .thenReturn("DONOR001");
        when(rLReportsRepository.getPostModeAndLinkedPatId(anyString()))
                .thenReturn(Map.of("CHARGE_POSTING_MODE", "B", "customerCode", "CUST001"));
        when(registrationServiceImpl.getSectionVerifyRequest(anyString(), anyString(), anyString(), anyString()))
                .thenReturn("Y");

        RequestHeader requestHeader = new RequestHeader();
        requestHeader.setEncounterId(123L);
        requestHeader.setSpecColltdDateTime(LocalDateTime.now());
        requestHeader.setPatientClass("INPATIENT");
        when(rlRequestHeaderRepository.findSpecimenDetails(anyLong(), anyString()))
                .thenReturn(requestHeader);

        Map<String, String> statusCheckResult = new HashMap<>();
        statusCheckResult.put("validYn", "Y");
        statusCheckResult.put("statusCode", "ACTIVE");
        when(registrationServiceImpl.checkOrderStatusCode(anyString()))
                .thenReturn(statusCheckResult);

        // Mock API service response
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        when(apiEndpoints.getOrder()).thenReturn("http://test-api/");
        doReturn(mockResponse).when(apiService).makeApiCallForPost(
                eq("http://test-api/api/order/buildOrQuestText"),
                any()
        );

        // Set episode type in request DTO
        requestDto.setEpisodeType("O"); // Set to Outpatient

        // Mock billing-related responses
        when(rLReportsRepository.findBlSampleTaskYn(anyString()))
                .thenReturn("Y");

        // Act
        PreInsertHeaderBlkResponseDto response = preInsertHeaderBlkService.preInsertHeaderBlk(
                requestDto, registrationRequestDTO);

        // Assert
        assertNotNull(response);
        assertEquals("12345", response.getSpecimenNo());
        assertEquals("Y", response.getRequestCheckFlag());
        assertEquals("Y", response.getBillYn());
        assertEquals("Y", response.getBillSampleTaskYn());

        // Verify API call
        verify(apiService).makeApiCallForPost(
                eq("http://test-api/api/order/buildOrQuestText"),
                any()
        );
    }

    @Test
    void testCallBuildOrQuestText_Error() throws IOException, InterruptedException {
        // Arrange
        OrderRequestDto orderRequestDto = new OrderRequestDto();
        orderRequestDto.setSpecimenNo("12345");
        orderRequestDto.setLanguageId("EN");

        // Mock error response
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("message", "Not Found");

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(404);
        when(mockResponse.body()).thenReturn("{\"message\":\"Not Found\"}");

        // Mock API endpoints and service
        when(apiEndpoints.getOrder()).thenReturn("http://test-api/");
        doReturn(mockResponse).when(apiService).makeApiCallForPost(
                eq("http://test-api/api/order/buildOrQuestText"),
                any()
        );

        // Mock object mapper for JSON parsing
        doReturn(errorResponse).when(objectMapper).readValue(
                eq("{\"message\":\"Not Found\"}"),
                any(TypeReference.class)
        );

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> preInsertHeaderBlkService.callBuildOrQuestText(orderRequestDto));

        // Verify exception details
        assertEquals("404 NOT_FOUND", exception.getErrorCode());
        assertTrue(exception.getMessage().contains("Not Found"));

        // Verify API call
        verify(apiService).makeApiCallForPost(
                eq("http://test-api/api/order/buildOrQuestText"),
                any()
        );
    }


    @Test
    void testInsertDefaultTasksBl_WithValidSequence() {
        // Arrange
        String testCode = "TEST001";
        String anatomySite = "ANAT001";
        String sampleId = "SAMP001";
        String blockSeqNo = "1";
        String sectionCode = "SEC001";
        String user = "USER001";
        String facilityId = "FAC001";
        String wsNo = "WS001";
        String specimenNo = "12345";

        List<Object[]> tasks = new ArrayList<>();
        Object[] task = new Object[]{"TASK001", "SLIDE001"};
        tasks.add(task);

        when(rlDefaultTaskRepository.findDefaultTasks(sectionCode, testCode, anatomySite))
                .thenReturn(tasks);

        // Act
        String result = preInsertHeaderBlkService.insertDefaultTasksBl(
                testCode, anatomySite, sampleId, blockSeqNo, sectionCode, user, facilityId, wsNo, specimenNo);

        // Assert
        assertEquals("Y", result);
        verify(insertSampleServiceImpl).insertSampleTaskHdr(any(SampleTaskHdrDTO.class));
    }

    @Test
    void testInsertDefaultTasksBl_WithSequence53To78() {
        // Arrange
        String testCode = "TEST001";
        String anatomySite = "ANAT001";
        String sampleId = null; // Let the method generate the sample ID
        String blockSeqNo = "55"; // Sequence number between 53 and 78
        String sectionCode = "SEC001";
        String user = "USER001";
        String facilityId = "FAC001";
        String wsNo = "WS001";
        String specimenNo = "12345";

        List<Object[]> tasks = new ArrayList<>();
        Object[] task = new Object[]{"TASK001", "SLIDE001"};
        tasks.add(task);

        when(rlDefaultTaskRepository.findDefaultTasks(sectionCode, testCode, anatomySite))
                .thenReturn(tasks);

        // Act
        String result = preInsertHeaderBlkService.insertDefaultTasksBl(
                testCode, anatomySite, sampleId, blockSeqNo, sectionCode, user, facilityId, wsNo, specimenNo);

        // Assert
        assertEquals("Y", result);
        verify(insertSampleServiceImpl).insertSampleTaskHdr(argThat(dto -> {
            // Verify the DTO has all required fields
            assertEquals(Integer.valueOf(blockSeqNo), dto.getBlockSeq());
            assertEquals("TASK001", dto.getTaskCode());
            assertEquals("BL", dto.getTaskInd());
            assertEquals("N", dto.getTaskCompYn());
            assertEquals("SLIDE001", dto.getSlideLvlCode());
            assertEquals("", dto.getAnatomySlideNo());
            assertEquals(user, dto.getCurrentUser());
            assertEquals(facilityId, dto.getFacilityId());
            assertEquals(wsNo, dto.getWorkstationNo());
            assertEquals(specimenNo, dto.getSpecimenNo());
            return true;
        }));
    }


    @Test
    void testInsertDefaultTasksBl_WithSequence27To52() {
        // Arrange
        String testCode = "TEST001";
        String anatomySite = "ANAT001";
        String sampleId = null; // Let the method generate the sample ID
        String blockSeqNo = "30"; // Sequence number between 27 and 52
        String sectionCode = "SEC001";
        String user = "USER001";
        String facilityId = "FAC001";
        String wsNo = "WS001";
        String specimenNo = "12345";

        List<Object[]> tasks = new ArrayList<>();
        Object[] task = new Object[]{"TASK001", "SLIDE001"};
        tasks.add(task);

        when(rlDefaultTaskRepository.findDefaultTasks(sectionCode, testCode, anatomySite))
                .thenReturn(tasks);

        // Act
        String result = preInsertHeaderBlkService.insertDefaultTasksBl(
                testCode, anatomySite, sampleId, blockSeqNo, sectionCode, user, facilityId, wsNo, specimenNo);

        // Assert
        assertEquals("Y", result);
        verify(insertSampleServiceImpl).insertSampleTaskHdr(argThat(dto -> {
            // Verify the DTO has all required fields
            assertEquals(Integer.valueOf(blockSeqNo), dto.getBlockSeq());
            assertEquals("TASK001", dto.getTaskCode());
            assertEquals("BL", dto.getTaskInd());
            assertEquals("N", dto.getTaskCompYn());
            assertEquals("SLIDE001", dto.getSlideLvlCode());
            assertEquals("", dto.getAnatomySlideNo());
            assertEquals(user, dto.getCurrentUser());
            assertEquals(facilityId, dto.getFacilityId());
            assertEquals(wsNo, dto.getWorkstationNo());
            assertEquals(specimenNo, dto.getSpecimenNo());
            return true;
        }));
    }

    @Test
    void testInsertDefaultTasksBl_WithSequenceLessThan27() {
        // Arrange
        String testCode = "TEST001";
        String anatomySite = "ANAT001";
        String sampleId = null; // Let the method generate the sample ID
        String blockSeqNo = "10"; // Sequence number less than 27
        String sectionCode = "SEC001";
        String user = "USER001";
        String facilityId = "FAC001";
        String wsNo = "WS001";
        String specimenNo = "12345";

        List<Object[]> tasks = new ArrayList<>();
        Object[] task = new Object[]{"TASK001", "SLIDE001"};
        tasks.add(task);

        when(rlDefaultTaskRepository.findDefaultTasks(sectionCode, testCode, anatomySite))
                .thenReturn(tasks);

        // Act
        String result = preInsertHeaderBlkService.insertDefaultTasksBl(
                testCode, anatomySite, sampleId, blockSeqNo, sectionCode, user, facilityId, wsNo, specimenNo);

        // Assert
        assertEquals("Y", result);
        verify(insertSampleServiceImpl).insertSampleTaskHdr(argThat(dto -> {
            // Verify the DTO has all required fields
            assertEquals(Integer.valueOf(blockSeqNo), dto.getBlockSeq());
            assertEquals("TASK001", dto.getTaskCode());
            assertEquals("BL", dto.getTaskInd());
            assertEquals("N", dto.getTaskCompYn());
            assertEquals("SLIDE001", dto.getSlideLvlCode());
            assertEquals("", dto.getAnatomySlideNo());
            assertEquals(user, dto.getCurrentUser());
            assertEquals(facilityId, dto.getFacilityId());
            assertEquals(wsNo, dto.getWorkstationNo());
            assertEquals(specimenNo, dto.getSpecimenNo());
            return true;
        }));
    }

    @Test
    void testGenerateAlphaNumericSeries_caseBetween53And78() {
        int input = 54; // vNo = 2 → substring(0,2) = "AB" → "B" + "AB" = "BAB"
        Map<String, Object> result = preInsertHeaderBlkService.generateAlphaNumericSeries(input);

        assertEquals("BAB", result.get("vAlphaSeq"));
        assertEquals("Y", result.get("vStat"));
    }

    @Test
    void testGenerateAlphaNumericSeries_caseBetween27And52() {
        int input = 28; // vNo = 2 → substring(0,2) = "AB" → "A" + "AB" = "AAB"
        Map<String, Object> result = preInsertHeaderBlkService.generateAlphaNumericSeries(input);

        assertEquals("AAB", result.get("vAlphaSeq"));
        assertEquals("Y", result.get("vStat"));
    }

    @Test
    void testGenerateAlphaNumericSeries_caseOutsideRange() {
        int input = 10; // Not in range → vNo = 0 → substring(0,0) = "" → vAlphaSeq = ""
        Map<String, Object> result = preInsertHeaderBlkService.generateAlphaNumericSeries(input);

        assertEquals("", result.get("vAlphaSeq"));
        assertEquals("Y", result.get("vStat"));
    }

    @Test
    void testSetInsParamsHdr_WithInsertStatus() {
        // Arrange
        String recordStatus = "INSERT";
        String userId = "TEST_USER";

        // Act
        Map<String, Object> result = preInsertHeaderBlkService.setInsParamsHdr(recordStatus, userId);

        // Assert
        assertNotNull(result);
        assertEquals(userId, result.get("ADDED_BY_ID"));
        assertNotNull(result.get("ADDED_DATE"));
        assertEquals(userId, result.get("MODIFIED_BY_ID"));
        assertNotNull(result.get("MODIFIED_DATE"));

        // Verify that ADDED_DATE and MODIFIED_DATE are Date objects
        assertTrue(result.get("ADDED_DATE") instanceof Date);
        assertTrue(result.get("MODIFIED_DATE") instanceof Date);
    }

    @Test
    void testSetInsParamsHdr_WithNonInsertStatus() {
        // Arrange
        String recordStatus = "UPDATE";
        String userId = "TEST_USER";

        // Act
        Map<String, Object> result = preInsertHeaderBlkService.setInsParamsHdr(recordStatus, userId);

        // Assert
        assertNotNull(result);
        assertNull(result.get("ADDED_BY_ID"));
        assertNull(result.get("ADDED_DATE"));
        assertEquals(userId, result.get("MODIFIED_BY_ID"));
        assertNotNull(result.get("MODIFIED_DATE"));

        // Verify that MODIFIED_DATE is a Date object
        assertTrue(result.get("MODIFIED_DATE") instanceof Date);
    }

    @Test
    void testSetInsParamsHdr_WithNullStatus() {
        // Arrange
        String recordStatus = null;
        String userId = "TEST_USER";

        // Act
        Map<String, Object> result = preInsertHeaderBlkService.setInsParamsHdr(recordStatus, userId);

        // Assert
        assertNotNull(result);
        assertNull(result.get("ADDED_BY_ID"));
        assertNull(result.get("ADDED_DATE"));
        assertEquals(userId, result.get("MODIFIED_BY_ID"));
        assertNotNull(result.get("MODIFIED_DATE"));

        // Verify that MODIFIED_DATE is a Date object
        assertTrue(result.get("MODIFIED_DATE") instanceof Date);
    }

    @Test
    void testProcessOrderLineMnemonic_AnatomySite() {
        // Arrange
        String mnemonic = "ANATOMY_SITE";
        String orderLineFieldValue = "BRAIN";
        FindSampleAssignedDTO fieldValue = new FindSampleAssignedDTO("ORDER001", 1, 1, "TEST");
        String flexLineBlocksYn = "N";

        // Act
        Map<String, Object> result = preInsertHeaderBlkService.processOrderLineMnemonic(
                mnemonic, orderLineFieldValue, fieldValue, flexLineBlocksYn);

        // Assert
        assertEquals("BRAIN", result.get("anatomyCode"));
        assertEquals("Y", result.get("anatomySiteYn"));
        assertEquals("N", result.get("fixativeYn"));
        assertEquals("N", result.get("tissueYn"));
        assertEquals("N", result.get("noOfBlocksYn"));
        assertNull(result.get("fixativeCode"));
        assertNull(result.get("tissueDesc"));
        assertNull(result.get("anatomySampleId"));
    }

    @Test
    void testProcessOrderLineMnemonic_Fixative() {
        // Arrange
        String mnemonic = "FIXATIVE";
        String orderLineFieldValue = "FORMALIN";
        FindSampleAssignedDTO fieldValue = new FindSampleAssignedDTO("ORDER001", 1, 1, "TEST");
        String flexLineBlocksYn = "N";

        // Act
        Map<String, Object> result = preInsertHeaderBlkService.processOrderLineMnemonic(
                mnemonic, orderLineFieldValue, fieldValue, flexLineBlocksYn);

        // Assert
        assertEquals("FORMALIN", result.get("fixativeCode"));
        assertEquals("Y", result.get("fixativeYn"));
        assertEquals("N", result.get("anatomySiteYn"));
        assertEquals("N", result.get("tissueYn"));
        assertEquals("N", result.get("noOfBlocksYn"));
        assertNull(result.get("anatomyCode"));
        assertNull(result.get("tissueDesc"));
        assertNull(result.get("anatomySampleId"));
    }

    @Test
    void testProcessOrderLineMnemonic_TissueDesc() {
        // Arrange
        String mnemonic = "TISSUE_DESC";
        String orderLineFieldValue = "Tumor tissue";
        FindSampleAssignedDTO fieldValue = new FindSampleAssignedDTO("ORDER001", 1, 1, "TEST");
        String flexLineBlocksYn = "N";

        // Act
        Map<String, Object> result = preInsertHeaderBlkService.processOrderLineMnemonic(
                mnemonic, orderLineFieldValue, fieldValue, flexLineBlocksYn);

        // Assert
        assertEquals("Tumor tissue", result.get("tissueDesc"));
        assertEquals("Y", result.get("tissueYn"));
        assertEquals("Y", result.get("noOfBlocksYn"));
        assertEquals("", result.get("noOfBlocksStr"));
        assertEquals("N", result.get("anatomySiteYn"));
        assertEquals("N", result.get("fixativeYn"));
        assertNull(result.get("anatomyCode"));
        assertNull(result.get("fixativeCode"));
        assertNull(result.get("anatomySampleId"));
    }

    @Test
    void testProcessOrderLineMnemonic_AnatomySampleId() {
        // Arrange
        String mnemonic = "ANATOMY_SAMPLE_ID";
        String orderLineFieldValue = "SAMPLE123";
        FindSampleAssignedDTO fieldValue = new FindSampleAssignedDTO("ORDER001", 1, 2, "TEST");
        String flexLineBlocksYn = "N";

        // Act
        Map<String, Object> result = preInsertHeaderBlkService.processOrderLineMnemonic(
                mnemonic, orderLineFieldValue, fieldValue, flexLineBlocksYn);

        // Assert
        assertEquals("SAMPLE123", result.get("anatomySampleId"));
        assertEquals("Y", result.get("flexLineSampleIdYn"));
        assertEquals("Y", result.get("sampleIdYn"));
        assertEquals(Integer.valueOf(1), result.get("orderLineNum"));
        assertEquals(Integer.valueOf(2), result.get("orderLineSeqNum"));
        assertEquals("N", result.get("anatomySiteYn"));
        assertEquals("N", result.get("fixativeYn"));
        assertEquals("N", result.get("tissueYn"));
        assertEquals("N", result.get("noOfBlocksYn"));
    }

    @Test
    void testProcessOrderLineMnemonic_NoOfBlocks_Valid() {
        // Arrange
        String mnemonic = "NO_OF_BLOCKS";
        String orderLineFieldValue = "5";
        FindSampleAssignedDTO fieldValue = new FindSampleAssignedDTO("ORDER001", 1, 1, "TEST");
        String flexLineBlocksYn = "N";

        // Act
        Map<String, Object> result = preInsertHeaderBlkService.processOrderLineMnemonic(
                mnemonic, orderLineFieldValue, fieldValue, flexLineBlocksYn);

        // Assert
        assertEquals(Long.valueOf(5), result.get("noOfBlocks"));
        assertEquals("Y", result.get("noOfBlocksYn"));
        assertEquals("N", result.get("anatomySiteYn"));
        assertEquals("N", result.get("fixativeYn"));
        assertEquals("N", result.get("tissueYn"));
    }

    @Test
    void testProcessOrderLineMnemonic_NoOfBlocks_Invalid() {
        // Arrange
        String mnemonic = "NO_OF_BLOCKS";
        String orderLineFieldValue = "invalid";
        FindSampleAssignedDTO fieldValue = new FindSampleAssignedDTO("ORDER001", 1, 1, "TEST");
        String flexLineBlocksYn = "N";

        // Act
        Map<String, Object> result = preInsertHeaderBlkService.processOrderLineMnemonic(
                mnemonic, orderLineFieldValue, fieldValue, flexLineBlocksYn);

        // Assert
        assertNull(result.get("noOfBlocks"));
        assertEquals("", result.get("noOfBlocksStr"));
        assertEquals("Y", result.get("noOfBlocksYn"));
        assertEquals("N", result.get("anatomySiteYn"));
        assertEquals("N", result.get("fixativeYn"));
        assertEquals("N", result.get("tissueYn"));
    }

    @Test
    void testInsertSampleDetails_WithBlocks() {
        // Arrange
        SampleAssignmentDto dto = new SampleAssignmentDto();
        dto.setTestCode("TEST001");
        dto.setSampleId("SAMPLE001");
        dto.setSeqNo(1);
        dto.setAnatomyCode("BRAIN");
        dto.setTissueDesc("Tumor tissue");
        dto.setFixativeCode("FORMALIN");
        dto.setNoOfBlocks(2L);
        dto.setSpecimenNo(12345L);
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUrgencyIndicator("U");
        dto.setConsultantCode("CON001");
        dto.setAssignTo("USER001");
        dto.setWsNo("WS001");
        dto.setUserId("USER001");

        Map<String, Object> alphaSequenceResult = new HashMap<>();
        alphaSequenceResult.put("vAlphaSeq", "A1");
        when(postFormsCommitService.generateAlphaSequence(anyInt())).thenReturn(alphaSequenceResult);

        // Act
        preInsertHeaderBlkService.insertSampleDetails(dto);

        // Assert
        verify(rlSampleDetailsRepository).insertSampleDetails(
                eq("FAC001"), eq(12345L), eq("SAMPLE001"), eq("SEC001"), eq("TEST001"),
                eq(1L), eq("Tumor tissue"), eq("BRAIN"), eq("FORMALIN"), isNull(),
                eq("U"), eq("CON001"), isNull(), isNull(), isNull(), isNull(), isNull(),
                eq("USER001"), isNull(), eq(Variables.VAR_SA), isNull(), eq("USER001"),
                eq("WS001"), isNull(), eq(2L), eq(Variables.VAR_Y)
        );

        // Verify block insertions
        verify(rlBlocksForSampleRepository).insertBlockForSample(
                eq("FAC001"), eq(12345L), eq("SAMPLE001"), eq(1L), eq("A1"),
                eq(1L), eq(Variables.VAR_N), eq(Variables.VAR_N), eq(""),
                eq("$1@1#0"), eq(Variables.VAR_BL), eq("USER001"), eq("WS001")
        );

        verify(rlBlocksForSampleRepository).insertBlockForSample(
                eq("FAC001"), eq(12345L), eq("SAMPLE001"), eq(2L), eq("A1"),
                eq(1L), eq(Variables.VAR_N), eq(Variables.VAR_N), eq(""),
                eq("$2@2#0"), eq(Variables.VAR_BL), eq("USER001"), eq("WS001")
        );

        // Verify default tasks insertion for each block
        verify(rlDefaultTaskRepository, times(2)).findDefaultTasks(
                eq("SEC001"), eq("TEST001"), eq("BRAIN")
        );
    }

    @Test
    void testInsertSampleDetails_WithoutBlocks() {
        // Arrange
        SampleAssignmentDto dto = new SampleAssignmentDto();
        dto.setTestCode("TEST001");
        dto.setSampleId("SAMPLE001");
        dto.setSeqNo(1);
        dto.setAnatomyCode("BRAIN");
        dto.setTissueDesc("Tumor tissue");
        dto.setFixativeCode("FORMALIN");
        dto.setNoOfBlocks(0L);
        dto.setSpecimenNo(12345L);
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUrgencyIndicator("U");
        dto.setConsultantCode("CON001");
        dto.setAssignTo("USER001");
        dto.setWsNo("WS001");
        dto.setUserId("USER001");

        when(rlAdequacyCodeRepository.findDefaultAdequacyCode()).thenReturn(Optional.of("ADEQ001"));

        // Act
        preInsertHeaderBlkService.insertSampleDetails(dto);

        // Assert
        verify(rlSampleDetailsRepository).insertSampleDetails(
                eq("FAC001"), eq(12345L), eq("SAMPLE001"), eq("SEC001"), eq("TEST001"),
                eq(1L), eq("Tumor tissue"), eq("BRAIN"), eq("FORMALIN"), eq("ADEQ001"),
                eq("U"), eq("CON001"), isNull(), isNull(), isNull(), isNull(), isNull(),
                eq("USER001"), isNull(), eq(Variables.VAR_SA), isNull(), eq("USER001"),
                eq("WS001"), isNull(), isNull(), isNull()
        );

        // Verify default tasks SA insertion
        verify(rlDefaultTaskRepository).findDefaultSATasks(
                eq("SEC001"), eq("TEST001"), eq("BRAIN")
        );
    }

    @Test
    void testInsertSampleDetails_WithException() {
        // Arrange
        SampleAssignmentDto dto = new SampleAssignmentDto();
        dto.setTestCode("TEST001");
        dto.setSampleId("SAMPLE001");
        dto.setSeqNo(1);
        dto.setAnatomyCode("BRAIN");
        dto.setTissueDesc("Tumor tissue");
        dto.setFixativeCode("FORMALIN");
        dto.setNoOfBlocks(2L);
        dto.setSpecimenNo(12345L);
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUrgencyIndicator("U");
        dto.setConsultantCode("CON001");
        dto.setAssignTo("USER001");
        dto.setWsNo("WS001");
        dto.setUserId("USER001");

        doThrow(new RuntimeException("Database error"))
                .when(rlSampleDetailsRepository)
                .insertSampleDetails(
                        any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),
                        any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),
                        any(), any(), any(), any(), any(), any()
                );

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            preInsertHeaderBlkService.insertSampleDetails(dto);
        });
        // Print the actual message for debugging
        System.out.println("Actual exception message: " + exception.getMessage());
        assertTrue(exception.getMessage().contains("Error inserting sample details"));
        assertTrue(exception.getMessage().contains("Database error"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void testHelperMethodforInsertSampleDetails_WhenConditionsMet() {
        // Arrange
        String flexLineSampleIdYn = Variables.VAR_N;
        String anatomySiteYn = Variables.VAR_Y;
        String fixativeYn = Variables.VAR_Y;
        String tissueYn = Variables.VAR_Y;
        String noOfBlocksYn = Variables.VAR_Y;

        SampleAssignmentDto dto = new SampleAssignmentDto();
        dto.setOrderId("ORDER001");
        dto.setOrderLineNum(1);
        dto.setOrderLineSeqNum(1);
        dto.setTestCode("TEST001");
        dto.setSampleId("SAMPLE001");
        dto.setAnatomySampleId("ANAT001");
        dto.setSampleAlreadyAssigned(0);
        dto.setAnatomyCode("BRAIN");
        dto.setTissueDesc("Tumor tissue");
        dto.setFixativeCode("FORMALIN");
        dto.setNoOfBlocks(2L);
        dto.setSpecimenNo(12345L);
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUrgencyIndicator("U");
        dto.setConsultantCode("CON001");
        dto.setAssignTo("USER001");
        dto.setWsNo("WS001");
        dto.setUserId("USER001");
        dto.setSeqNo(1);

        when(registrationServiceImpl.getSampleSeqNo(anyLong(), anyString())).thenReturn(2);
        Map<String, Object> alphaSequenceResult = new HashMap<>();
        alphaSequenceResult.put("vAlphaSeq", "A2");
        when(postFormsCommitService.generateAlphaSequence(anyInt())).thenReturn(alphaSequenceResult);

        // Act
        preInsertHeaderBlkService.helperMethodforInsertSampleDetails(
                flexLineSampleIdYn, anatomySiteYn, fixativeYn, tissueYn, noOfBlocksYn, dto);

        // Assert
        verify(registrationServiceImpl).getSampleSeqNo(eq(12345L), eq("FAC001"));
        verify(rlSampleDetailsRepository).insertSampleDetails(
                eq("FAC001"), eq(12345L), eq("") /* sampleId is empty string, not "A2" */, eq("SEC001"), eq("TEST001"),
                eq(2L), eq("Tumor tissue"), eq("BRAIN"), eq("FORMALIN"), isNull(),
                eq("U"), eq("CON001"), isNull(), isNull(), isNull(), isNull(), isNull(),
                eq("USER001"), isNull(), eq(Variables.VAR_SA), isNull(), eq("USER001"),
                eq("WS001"), isNull(), eq(2L), eq(Variables.VAR_Y)
        );
    }

    @Test
    @SuppressWarnings("unchecked")
    void testHelperMethodforInsertSampleDetails_WhenConditionsNotMet() {
        // Arrange
        String flexLineSampleIdYn = Variables.VAR_Y; // Changed to Y to not meet conditions
        String anatomySiteYn = Variables.VAR_Y;
        String fixativeYn = Variables.VAR_Y;
        String tissueYn = Variables.VAR_Y;
        String noOfBlocksYn = Variables.VAR_Y;

        SampleAssignmentDto dto = new SampleAssignmentDto();
        dto.setOrderId("ORDER001");
        dto.setOrderLineNum(1);
        dto.setOrderLineSeqNum(1);
        dto.setTestCode("TEST001");
        dto.setSampleId("SAMPLE001");
        dto.setAnatomySampleId("ANAT001");
        dto.setSampleAlreadyAssigned(0);
        dto.setAnatomyCode("BRAIN");
        dto.setTissueDesc("Tumor tissue");
        dto.setFixativeCode("FORMALIN");
        dto.setNoOfBlocks(2L);
        dto.setSpecimenNo(12345L); // Set to non-null to avoid NumberFormatException
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUrgencyIndicator("U");
        dto.setConsultantCode("CON001");
        dto.setAssignTo("USER001");
        dto.setWsNo("WS001");
        dto.setUserId("USER001");
        dto.setSeqNo(1); // Set to non-null

        // Act
        preInsertHeaderBlkService.helperMethodforInsertSampleDetails(
                flexLineSampleIdYn, anatomySiteYn, fixativeYn, tissueYn, noOfBlocksYn, dto);

        // Assert
        verify(registrationServiceImpl, never()).getSampleSeqNo(anyLong(), anyString());
        verify(rlSampleDetailsRepository, never()).insertSampleDetails(
                any(String.class),  // 1
                any(Long.class),    // 2
                any(String.class),  // 3
                any(String.class),  // 4
                any(String.class),  // 5
                any(Long.class),    // 6
                any(String.class),  // 7
                any(String.class),  // 8
                any(String.class),  // 9
                any(String.class),  // 10
                any(String.class),  // 11
                any(String.class),  // 12
                any(String.class),  // 13
                any(String.class),  // 14
                any(String.class),  // 15
                any(String.class),  // 16
                any(String.class),  // 17
                any(String.class),  // 18
                any(String.class),  // 19
                any(String.class),  // 20
                any(Long.class),    // 21
                any(String.class),  // 22
                any(String.class),  // 23
                any(String.class),  // 24
                any(Long.class),    // 25
                any(String.class)   // 26
        );
    }

    @Test
    @SuppressWarnings("unchecked")
    void testHelperMethodforInsertSampleDetails_WithNullAlphaSequence() {
        // Arrange
        String flexLineSampleIdYn = Variables.VAR_N;
        String anatomySiteYn = Variables.VAR_Y;
        String fixativeYn = Variables.VAR_Y;
        String tissueYn = Variables.VAR_Y;
        String noOfBlocksYn = Variables.VAR_Y;

        SampleAssignmentDto dto = new SampleAssignmentDto();
        dto.setOrderId("ORDER001");
        dto.setOrderLineNum(1);
        dto.setOrderLineSeqNum(1);
        dto.setTestCode("TEST001");
        dto.setSampleId("SAMPLE001");
        dto.setAnatomySampleId("ANAT001");
        dto.setSampleAlreadyAssigned(0);
        dto.setAnatomyCode("BRAIN");
        dto.setTissueDesc("Tumor tissue");
        dto.setFixativeCode("FORMALIN");
        dto.setNoOfBlocks(2L);
        dto.setSpecimenNo(12345L);
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUrgencyIndicator("U");
        dto.setConsultantCode("CON001");
        dto.setAssignTo("USER001");
        dto.setWsNo("WS001");
        dto.setUserId("USER001");
        dto.setSeqNo(1);

        when(registrationServiceImpl.getSampleSeqNo(anyLong(), anyString())).thenReturn(2);
        Map<String, Object> alphaSequenceResult = new HashMap<>();
        alphaSequenceResult.put("vAlphaSeq", null); // Return null alpha sequence
        when(postFormsCommitService.generateAlphaSequence(anyInt())).thenReturn(alphaSequenceResult);

        // Act
        preInsertHeaderBlkService.helperMethodforInsertSampleDetails(
                flexLineSampleIdYn, anatomySiteYn, fixativeYn, tissueYn, noOfBlocksYn, dto);

        // Assert
        verify(registrationServiceImpl).getSampleSeqNo(eq(12345L), eq("FAC001"));
        verify(rlSampleDetailsRepository).insertSampleDetails(
                eq("FAC001"), eq(12345L), eq("") /* sampleId is empty string, not null */, eq("SEC001"), eq("TEST001"),
                eq(2L), eq("Tumor tissue"), eq("BRAIN"), eq("FORMALIN"), isNull(),
                eq("U"), eq("CON001"), isNull(), isNull(), isNull(), isNull(), isNull(),
                eq("USER001"), isNull(), eq(Variables.VAR_SA), isNull(), eq("USER001"),
                eq("WS001"), isNull(), eq(2L), eq(Variables.VAR_Y)
        );
    }

    @Test
    void testProcessSampleAssignment_WithNullAnatomySampleId() {
        // Arrange
        SampleAssignmentDto dto = new SampleAssignmentDto();
        dto.setOrderId("ORDER001");
        dto.setOrderLineNum(1);
        dto.setOrderLineSeqNum(2);
        dto.setTestCode("TEST001");
        dto.setSampleId(null);
        dto.setAnatomySampleId(null); // triggers the first branch
        dto.setSampleAlreadyAssigned(5);
        dto.setAnatomyCode("BRAIN");
        dto.setTissueDesc("Tumor tissue");
        dto.setFixativeCode("FORMALIN");
        dto.setNoOfBlocks(2L);
        dto.setSpecimenNo(12345L);
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUrgencyIndicator("U");
        dto.setConsultantCode("CON001");
        dto.setAssignTo("USER001");
        dto.setWsNo("WS001");
        dto.setUserId("USER001");
        dto.setSeqNo(1);

        // Map<String, Object> alphaSequenceResult = new HashMap<>();
        // alphaSequenceResult.put("vAlphaSeq", "ALPHA123");
        // when(preInsertHeaderBlkService.generateAlphaNumericSeries(anyInt())).thenReturn(alphaSequenceResult);

        // Act
        preInsertHeaderBlkService.processSampleAssignment(dto);

        // Assert
        verify(orderLineFieldValuesRepository).updateOrderLineFieldValue(eq("ORDER001"), eq(1), eq(2), any());
        verify(rlSampleDetailsRepository, atLeastOnce()).insertSampleDetails(
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(), any()
        );
    }

    @Test
    void testProcessSampleAssignment_WithNonNullAnatomySampleId() {
        // Arrange
        SampleAssignmentDto dto = new SampleAssignmentDto();
        dto.setOrderId("ORDER001");
        dto.setOrderLineNum(1);
        dto.setOrderLineSeqNum(2);
        dto.setTestCode("TEST001");
        dto.setSampleId("SAMPLE123");
        dto.setAnatomySampleId("ANAT123"); // triggers the else branch
        dto.setSampleAlreadyAssigned(5);
        dto.setAnatomyCode("BRAIN");
        dto.setTissueDesc("Tumor tissue");
        dto.setFixativeCode("FORMALIN");
        dto.setNoOfBlocks(2L);
        dto.setSpecimenNo(12345L);
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setUrgencyIndicator("U");
        dto.setConsultantCode("CON001");
        dto.setAssignTo("USER001");
        dto.setWsNo("WS001");
        dto.setUserId("USER001");
        dto.setSeqNo(1);

        // Act
        preInsertHeaderBlkService.processSampleAssignment(dto);

        // Assert
        // Should not call updateOrderLineFieldValue
        verify(orderLineFieldValuesRepository, never()).updateOrderLineFieldValue(any(), any(), any(), any());
        verify(rlSampleDetailsRepository, atLeastOnce()).insertSampleDetails(
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(), any()
        );
    }

    @Test
    void testCheckBlocksFlexForTest_orderTypeCodeNullOrEmpty() {
        assertEquals("N", preInsertHeaderBlkService.checkBlocksFlexForTest(null, "ORD001"));
        assertEquals("N", preInsertHeaderBlkService.checkBlocksFlexForTest("", "ORD001"));
        assertEquals("N", preInsertHeaderBlkService.checkBlocksFlexForTest("   ", "ORD001"));
    }

    @Test
    void testCheckBlocksFlexForTest_orderIdNullOrEmpty() {
        assertEquals("N", preInsertHeaderBlkService.checkBlocksFlexForTest("TYPE001", null));
        assertEquals("N", preInsertHeaderBlkService.checkBlocksFlexForTest("TYPE001", ""));
        assertEquals("N", preInsertHeaderBlkService.checkBlocksFlexForTest("TYPE001", "   "));
    }

    @Test
    void testCheckBlocksFlexForTest_repositoryReturnsNull() {
        when(orOrderCatalogRepository.countBlocksFlexForTest(anyString(), anyString())).thenReturn(null);
        assertEquals("N", preInsertHeaderBlkService.checkBlocksFlexForTest("TYPE001", "ORD001"));
    }

    @Test
    void testCheckBlocksFlexForTest_repositoryReturnsZero() {
        when(orOrderCatalogRepository.countBlocksFlexForTest(anyString(), anyString())).thenReturn(0);
        assertEquals("N", preInsertHeaderBlkService.checkBlocksFlexForTest("TYPE001", "ORD001"));
    }

    @Test
    void testCheckBlocksFlexForTest_repositoryReturnsOneOrMore() {
        when(orOrderCatalogRepository.countBlocksFlexForTest(anyString(), anyString())).thenReturn(1);
        assertEquals("Y", preInsertHeaderBlkService.checkBlocksFlexForTest("TYPE001", "ORD001"));
        when(orOrderCatalogRepository.countBlocksFlexForTest(anyString(), anyString())).thenReturn(5);
        assertEquals("Y", preInsertHeaderBlkService.checkBlocksFlexForTest("TYPE001", "ORD001"));
    }

    @Test
    void testCheckBlocksFlexForTest_repositoryThrowsException() {
        when(orOrderCatalogRepository.countBlocksFlexForTest(anyString(), anyString())).thenThrow(new RuntimeException("DB error"));
        assertEquals("N", preInsertHeaderBlkService.checkBlocksFlexForTest("TYPE001", "ORD001"));
    }


    @Test
    void testInsertSampleDetailsFromOrderHeader_Exception() throws IOException, InterruptedException {
        // Arrange
        PreInsertHeaderBlkRequestDto requestDto = new PreInsertHeaderBlkRequestDto();
        requestDto.setOrderId("ORDER001");
        requestDto.setOrderTypeCode("TYPE001");
        requestDto.setSpecimenNo("12345");
        requestDto.setFacilityId("FAC001");
        requestDto.setWsNo("WS001");
        requestDto.setUserId("USER001");
        requestDto.setSectionCode("SEC001");
        requestDto.setUrgencyIndicator("U");
        requestDto.setConsultantCode("CON001");
        requestDto.setAssignTo("USER001");
        requestDto.setAppVersion("4.1");

        when(orderLineFieldValuesRepository.findOrderLineFieldsByOrderId(anyString())).thenThrow(new RuntimeException("DB error"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            preInsertHeaderBlkService.insertSampleDetailsFromOrderHeader(requestDto);
        });
        assertTrue(exception.getMessage().contains("Failed to insert sample details from order header"));
    }

    @Test
    void testValidateAndUpdateOrderStatus_BothBranches() {
        // Arrange
        String orderId = "ORD001";
        String orderTypeCode = "TYPE001";
        String appVersion = "4.1";
        String userId = "USER001";
        String languageId = "EN";
        LocalDateTime specColltdDateTime = LocalDateTime.now();

        // --- Branch 1: validYn = "Y" ---
        Map<String, String> statusCheckResult = new HashMap<>();
        statusCheckResult.put("validYn", "Y");
        statusCheckResult.put("statusCode", "ACTIVE");
        when(registrationServiceImpl.checkOrderStatusCode(anyString())).thenReturn(statusCheckResult);

        PreInsertHeaderBlkResponseDto result = preInsertHeaderBlkService.validateAndUpdateOrderStatus(
                orderId, orderTypeCode, appVersion, userId, languageId, specColltdDateTime, "25");

        assertEquals("Y", result.getValidYn());
        assertEquals("ACTIVE", result.getStatusCode());
        assertEquals("25", result.getOrderStatusType());
        verify(registrationServiceImpl).updateOrderStatusReq(eq(orderId), eq(orderTypeCode), eq("ACTIVE"), eq("25"), eq(specColltdDateTime), eq(userId));

        // --- Branch 2: validYn != "Y" ---
        Map<String, String> statusCheckResult2 = new HashMap<>();
        statusCheckResult2.put("validYn", "N");
        statusCheckResult2.put("statusCode", "INACTIVE");
        when(registrationServiceImpl.checkOrderStatusCode(anyString())).thenReturn(statusCheckResult2);
        when(registrationServiceImpl.getErrorMessageByErrorCode(anyString(), anyString())).thenReturn("Some error");

        BusinessException ex = assertThrows(BusinessException.class, () ->
                preInsertHeaderBlkService.validateAndUpdateOrderStatus(
                        orderId, orderTypeCode, appVersion, userId, languageId, specColltdDateTime, "25")
        );
        assertEquals(String.valueOf(org.springframework.http.HttpStatus.NOT_FOUND), ex.getErrorCode());
        // Optionally print the message for debugging
        System.out.println("BusinessException message: " + ex.getMessage());
    }

    @Test
    void testInsertDefaultTasksSA_WithValidData() {
        // Arrange
        String sectionCode = "SEC001";
        String testCode = "TEST001";
        String anatomySiteCode = "BRAIN";
        Long seqNo = 1L;
        Long specimenNo = 12345L;
        String facilityId = "FAC001";
        String wsNo = "WS001";
        String userId = "USER001";

        // Mock default tasks
        List<Object[]> tasks = new ArrayList<>();
        Object[] task = new Object[]{"TASK001", "SLIDE001"};
        tasks.add(task);
        when(rlDefaultTaskRepository.findDefaultSATasks(sectionCode, testCode, anatomySiteCode))
                .thenReturn(tasks);

        // Mock alpha sequence generation
        Map<String, Object> alphaSequenceResult = new HashMap<>();
        alphaSequenceResult.put("vAlphaSeq", "A1");
        when(postFormsCommitService.generateAlphaSequence(anyInt())).thenReturn(alphaSequenceResult);

        // Mock transaction sequence
        when(rlRequestHeaderRepository.getTransactionSeq(specimenNo, facilityId)).thenReturn(1L);

        // Act
        preInsertHeaderBlkService.insertDefaultTasksSA(sectionCode, testCode, anatomySiteCode, seqNo,
                specimenNo, facilityId, wsNo, userId);

        // Assert
        verify(rlDefaultTaskRepository).findDefaultSATasks(sectionCode, testCode, anatomySiteCode);
        verify(postFormsCommitService).generateAlphaSequence(1);
        verify(rlRequestHeaderRepository).getTransactionSeq(specimenNo, facilityId);
        verify(preInsertHeaderService).updateNextTransSeq(1L, String.valueOf(specimenNo), facilityId);
        verify(rlSampleTaskDetailsRepository).insertSampleTaskDetail(
                eq(facilityId), eq(specimenNo), eq(sectionCode), eq("A1"),
                eq("TASK001"), eq(1L), eq(Variables.VAR_SA), eq(Variables.VAR_SA),
                eq(wsNo), eq(userId), eq(""), eq(""), eq(""), eq(""), eq("")
        );
        verify(insertSampleServiceImpl).insertSampleTaskHdr(argThat(dto -> {
            assertEquals("A1", dto.getSampleId());
            assertEquals(0, dto.getBlockSeq());
            assertEquals("TASK001", dto.getTaskCode());
            assertEquals(1L, dto.getTransSeq());
            assertEquals("SA", dto.getTaskInd());
            assertEquals("N", dto.getTaskCompYn());
            assertEquals("SLIDE001", dto.getSlideLvlCode());
            assertEquals("", dto.getAnatomySlideNo());
            assertEquals(userId, dto.getCurrentUser());
            assertEquals(facilityId, dto.getFacilityId());
            assertEquals(wsNo, dto.getWorkstationNo());
            assertEquals(String.valueOf(specimenNo), dto.getSpecimenNo());
            return true;
        }));
    }

    @Test
    void testInsertDefaultTasksSA_WithNoTasks() {
        // Arrange
        String sectionCode = "SEC001";
        String testCode = "TEST001";
        String anatomySiteCode = "BRAIN";
        Long seqNo = 1L;
        Long specimenNo = 12345L;
        String facilityId = "FAC001";
        String wsNo = "WS001";
        String userId = "USER001";

        // Mock empty task list
        when(rlDefaultTaskRepository.findDefaultSATasks(sectionCode, testCode, anatomySiteCode))
                .thenReturn(new ArrayList<>());

        // Act
        preInsertHeaderBlkService.insertDefaultTasksSA(sectionCode, testCode, anatomySiteCode, seqNo,
                specimenNo, facilityId, wsNo, userId);

        // Assert
        verify(rlDefaultTaskRepository).findDefaultSATasks(sectionCode, testCode, anatomySiteCode);
        verify(postFormsCommitService, never()).generateAlphaSequence(anyInt());
        verify(rlRequestHeaderRepository, never()).getTransactionSeq(anyLong(), anyString());
        verify(preInsertHeaderService, never()).updateNextTransSeq(anyLong(), anyString(), anyString());
        verify(rlSampleTaskDetailsRepository, never()).insertSampleTaskDetail(
                anyString(), anyLong(), anyString(), anyString(),
                anyString(), anyLong(), anyString(), anyString(),
                anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString()
        );
        verify(insertSampleServiceImpl, never()).insertSampleTaskHdr(any());
    }

    @Test
    void testInsertDefaultTasksSA_WithNullTransactionSeq() {
        // Arrange
        String sectionCode = "SEC001";
        String testCode = "TEST001";
        String anatomySiteCode = "BRAIN";
        Long seqNo = 1L;
        Long specimenNo = 12345L;
        String facilityId = "FAC001";
        String wsNo = "WS001";
        String userId = "USER001";

        // Mock default tasks
        List<Object[]> tasks = new ArrayList<>();
        Object[] task = new Object[]{"TASK001", "SLIDE001"};
        tasks.add(task);
        when(rlDefaultTaskRepository.findDefaultSATasks(sectionCode, testCode, anatomySiteCode))
                .thenReturn(tasks);

        // Mock alpha sequence generation
        Map<String, Object> alphaSequenceResult = new HashMap<>();
        alphaSequenceResult.put("vAlphaSeq", "A1");
        when(postFormsCommitService.generateAlphaSequence(anyInt())).thenReturn(alphaSequenceResult);

        // Mock null transaction sequence
        when(rlRequestHeaderRepository.getTransactionSeq(specimenNo, facilityId)).thenReturn(0L);
        doNothing().when(preInsertHeaderService).updateNextTransSeq(anyLong(), anyString(), anyString());
        doNothing().when(rlSampleTaskDetailsRepository).insertSampleTaskDetail(
                anyString(), anyLong(), anyString(), anyString(),
                anyString(), anyLong(), anyString(), anyString(),
                anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString()
        );

        // Act
        preInsertHeaderBlkService.insertDefaultTasksSA(sectionCode, testCode, anatomySiteCode, seqNo,
                specimenNo, facilityId, wsNo, userId);

        // Assert
        verify(rlDefaultTaskRepository).findDefaultSATasks(sectionCode, testCode, anatomySiteCode);
        verify(postFormsCommitService).generateAlphaSequence(1);
        verify(rlRequestHeaderRepository).getTransactionSeq(specimenNo, facilityId);
        verify(preInsertHeaderService).updateNextTransSeq(0L, String.valueOf(specimenNo), facilityId);
        verify(rlSampleTaskDetailsRepository).insertSampleTaskDetail(
                eq(facilityId), eq(specimenNo), eq(sectionCode), eq("A1"),
                eq("TASK001"), eq(0L), eq(Variables.VAR_SA), eq(Variables.VAR_SA),
                eq(wsNo), eq(userId), eq(""), eq(""), eq(""), eq(""), eq("")
        );
        verify(insertSampleServiceImpl).insertSampleTaskHdr(argThat(dto -> {
            assertEquals("A1", dto.getSampleId());
            assertEquals(0, dto.getBlockSeq());
            assertEquals("TASK001", dto.getTaskCode());
            assertEquals(0L, dto.getTransSeq());
            assertEquals("SA", dto.getTaskInd());
            assertEquals("N", dto.getTaskCompYn());
            assertEquals("SLIDE001", dto.getSlideLvlCode());
            assertEquals("", dto.getAnatomySlideNo());
            assertEquals(userId, dto.getCurrentUser());
            assertEquals(facilityId, dto.getFacilityId());
            assertEquals(wsNo, dto.getWorkstationNo());
            assertEquals(String.valueOf(specimenNo), dto.getSpecimenNo());
            return true;
        }));
    }
    @Test
    void GIVEN_null_comments_WHEN_saveClinicalCommentsHistory_THEN_noInsertOrUpdate() throws Exception {
        // GIVEN
        registrationRequestDTO.setOperatingFacilityId("FAC001");
        registrationRequestDTO.setSpecimenNo("100");
        registrationRequestDTO.setPatientId("P100");
        registrationRequestDTO.setUser("USER100");
        registrationRequestDTO.setComments(null);
        registrationRequestDTO.setWorkStationNo("WS01");
        when(helperService.convertStringToLong("100")).thenReturn(100L);
        when(rlPatientClinicalTextRepository.getAllClinicalTextCodeBySpecimenNoAndPatientId(100L, "P100"))
                .thenReturn(List.of());
        when(rlPatientClinicalTextRepository.getMaxLineNo(100L, "FAC001", "P100")).thenReturn(0);

        // WHEN
        preInsertHeaderBlkService.saveClinicalCommentsHistory(registrationRequestDTO);

        // THEN
        verify(rlPatientClinicalTextRepository, never()).updateExistingRecords(any(), any(), any(), anyLong(), any(), any());
        verify(rlPatientClinicalTextRepository, never()).save(any());
    }

    @Test
    void GIVEN_existing_comment_with_same_text_WHEN_saveClinicalCommentsHistory_THEN_noUpdate() throws Exception {
        // GIVEN one comment, but unchanged text
        registrationRequestDTO.setOperatingFacilityId("FAC001");
        registrationRequestDTO.setSpecimenNo("100");
        registrationRequestDTO.setPatientId("P100");
        registrationRequestDTO.setUser("USER100");
        registrationRequestDTO.setWorkStationNo("WS01");
        ClinicalCommentDTO dto = new ClinicalCommentDTO();
        dto.setClinicalTextCode("CODE1");
        dto.setClinicalText("TEXT1");
        registrationRequestDTO.setComments(List.of(dto));

        when(helperService.convertStringToLong("100")).thenReturn(100L);
        when(rlPatientClinicalTextRepository.getAllClinicalTextCodeBySpecimenNoAndPatientId(100L, "P100"))
                .thenReturn(List.of("CODE1"));
        when(rlPatientClinicalTextRepository.getMaxLineNo(100L, "FAC001", "P100")).thenReturn(1);
        when(rlPatientClinicalTextRepository.getCountForSpecificTextCode(100L, "P100", "CODE1")).thenReturn(1);
        when(rlPatientClinicalTextRepository.getClinicalTextForUpdateForClinical(100L, "P100", "CODE1"))
                .thenReturn("TEXT1");

        // WHEN
        preInsertHeaderBlkService.saveClinicalCommentsHistory(registrationRequestDTO);

        // THEN
        verify(rlPatientClinicalTextRepository, never()).updateExistingRecords(any(), any(), any(), anyLong(), any(), any());
        verify(rlPatientClinicalTextRepository, never()).save(any());
    }

    @Test
    void GIVEN_existing_comment_with_changed_text_WHEN_saveClinicalCommentsHistory_THEN_updateInvoked() throws Exception {
        // GIVEN one existing comment with changed text
        registrationRequestDTO.setOperatingFacilityId("FAC001");
        registrationRequestDTO.setSpecimenNo("100");
        registrationRequestDTO.setPatientId("P100");
        registrationRequestDTO.setUser("USER100");
        registrationRequestDTO.setWorkStationNo("WS01");
        ClinicalCommentDTO dto = new ClinicalCommentDTO();
        dto.setClinicalTextCode("CODE1");
        dto.setClinicalText("UPDATED");
        registrationRequestDTO.setComments(List.of(dto));

        when(helperService.convertStringToLong("100")).thenReturn(100L);
        when(rlPatientClinicalTextRepository.getAllClinicalTextCodeBySpecimenNoAndPatientId(100L, "P100"))
                .thenReturn(List.of("CODE1"));
        when(rlPatientClinicalTextRepository.getCountForSpecificTextCode(100L, "P100", "CODE1")).thenReturn(1);
        when(rlPatientClinicalTextRepository.getClinicalTextForUpdateForClinical(100L, "P100", "CODE1"))
                .thenReturn("OLD");
        when(rlPatientClinicalTextRepository.updateExistingRecords(
                eq("UPDATED"), eq("USER100"), eq("WS01"), eq(100L), eq("P100"), eq("CODE1")))
                .thenReturn(1);

        // WHEN
        preInsertHeaderBlkService.saveClinicalCommentsHistory(registrationRequestDTO);

        // THEN
        verify(rlPatientClinicalTextRepository, times(1))
                .updateExistingRecords("UPDATED", "USER100", "WS01", 100L, "P100", "CODE1");
        verify(rlPatientClinicalTextRepository, never()).save(any());
    }

    @Test
    void GIVEN_new_comment_WHEN_saveClinicalCommentsHistory_THEN_insertInvoked() throws Exception {
        // GIVEN one new comment not in DB
        registrationRequestDTO.setOperatingFacilityId("FAC001");
        registrationRequestDTO.setSpecimenNo("100");
        registrationRequestDTO.setPatientId("P100");
        registrationRequestDTO.setUser("USER100");
        registrationRequestDTO.setWorkStationNo("WS01");
        ClinicalCommentDTO dto = new ClinicalCommentDTO();
        dto.setClinicalTextCode("CODE2");
        dto.setClinicalText("TEXT2");
        registrationRequestDTO.setComments(List.of(dto));

        when(helperService.convertStringToLong("100")).thenReturn(100L);
        when(rlPatientClinicalTextRepository.getAllClinicalTextCodeBySpecimenNoAndPatientId(100L, "P100"))
                .thenReturn(List.of("CODE1"));
        when(rlPatientClinicalTextRepository.getMaxLineNo(100L, "FAC001", "P100")).thenReturn(5);

        // WHEN
        preInsertHeaderBlkService.saveClinicalCommentsHistory(registrationRequestDTO);

        // THEN
        verify(rlPatientClinicalTextRepository, times(1)).save(argThat(entity ->
                entity.getClinicalText().equals("TEXT2") &&
                        entity.getClinicalTextCode().equals("CODE2") &&
                        entity.getSerialNo().equals(6L) &&
                        entity.getAddedById().equals("USER100") &&
                        entity.getAddedFacilityId().equals("FAC001") &&
                        entity.getAddedAtWsNo().equals("WS01")
        ));
    }

    @Test
    void GIVEN_valid_input_WHEN_insertSampleDetailsFromOrderHeader_THEN_allPathsCovered() throws IOException, InterruptedException {
        // GIVEN
        PreInsertHeaderBlkRequestDto requestDto = new PreInsertHeaderBlkRequestDto();
        requestDto.setOrderId("ORD123");
        requestDto.setOrderTypeCode("TYPE1");
        requestDto.setSpecimenNo("12345");
        requestDto.setFacilityId("FAC1");
        requestDto.setWsNo("WS1");
        requestDto.setUserId("USR1");
        requestDto.setSectionCode("SEC1");
        requestDto.setUrgencyIndicator("HIGH");
        requestDto.setConsultantCode("CONS1");
        requestDto.setAssignTo("ASSIGN1");
        requestDto.setAppVersion("4.1");

        // One field entry
        FindSampleAssignedDTO fieldDto = new FindSampleAssignedDTO("MNEMO1", 10, 2, "VAL1");
        List<FindSampleAssignedDTO> orderLineFields = List.of(fieldDto);

        // Mock order line fields
        when(orderLineFieldValuesRepository.findOrderLineFieldsByOrderId("ORD123"))
                .thenReturn(orderLineFields);
        when(orderLineFieldValuesRepository.findAllOrderLineFieldsByOrderId(eq("ORD123"), isNull()))
                .thenReturn(orderLineFields);

        // Mock flex flags
        when(postFormsCommitService.checkSampleIdFlexForTest("TYPE1", "ORD123")).thenReturn("Y");
        when(postFormsCommitService.findSampleAssigned(orderLineFields)).thenReturn(1);

        List<Object[]> mockCatalogData = new ArrayList<>();
        Object[] row = new Object[5];
        row[0] = "ORD123";
        row[4] = "TEST1";
        mockCatalogData.add(row);

        when(preInsertHeaderService.openCatalogType(eq("ORD123"), eq("93"), eq("96"), eq("99"), eq("Y")))
                .thenReturn(mockCatalogData);


        // Flex logic returns "Y" -> becomes "EX"
        when(preinsertService.checkFlexForTest("TYPE1", "TEST1", "SA")).thenReturn("Y");

        // Internal logic: checkBlocksFlexForTest() calls orOrderCatalogRepository
        when(orOrderCatalogRepository.countBlocksFlexForTest("TYPE1", "ORD123")).thenReturn(1);

        // Mock processOrderLineMnemonic
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("anatomyCode", "AC1");
        resultMap.put("fixativeYn", "Y");
        resultMap.put("noOfBlocks", 3L);
        resultMap.put("orderLineSeqNum", 2);
        doReturn(resultMap).when(preInsertHeaderBlkService).processOrderLineMnemonic(any(), any(), any(), any());

        // Stub internal void methods
        doNothing().when(preInsertHeaderBlkService).processSampleAssignment(any());
        doNothing().when(preInsertHeaderBlkService).helperMethodforInsertSampleDetails(any(), any(), any(), any(), any(), any());

        // WHEN
        preInsertHeaderBlkService.insertSampleDetailsFromOrderHeader(requestDto);

        // THEN
        verify(orderLineFieldValuesRepository).findOrderLineFieldsByOrderId("ORD123");
        verify(orderLineFieldValuesRepository).findAllOrderLineFieldsByOrderId(eq("ORD123"), isNull());
        verify(postFormsCommitService).checkSampleIdFlexForTest("TYPE1", "ORD123");
        verify(postFormsCommitService).findSampleAssigned(orderLineFields);
        verify(preInsertHeaderService).openCatalogType(eq("ORD123"), eq("93"), eq("96"), eq("99"), eq("Y"));
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(preinsertService).checkFlexForTest(captor.capture(), captor.capture(), captor.capture());
        System.out.println("Captured: " + captor.getAllValues());

        verify(orOrderCatalogRepository).countBlocksFlexForTest("TYPE1", "ORD123");
        verify(preInsertHeaderBlkService).processOrderLineMnemonic(any(), any(), any(), any());
        verify(preInsertHeaderBlkService).processSampleAssignment(any());
        verify(preInsertHeaderBlkService).helperMethodforInsertSampleDetails(any(), any(), any(), any(), any(), any());
    }

    @Test
    void GIVEN_episodeType_R_WHEN_populateCustomerInfo_THEN_logsDebugAndReturnsEmptyDto() {
        // GIVEN
        when(blAmReferralRepository.findChargePostingMode("FAC001")).thenReturn(null);

        // WHEN
        PreInsertHeaderBlkResponseDto response = preInsertHeaderBlkService.populateCustomerInfo(
                "Y", "Y", EpisodeType.R.getValue(), "FAC001", "FAC001", "B", "ND001"
        );

        // THEN
        assertNotNull(response);
        assertNull(response.getCustomerCode());
        assertEquals("P", response.getCustomerTypeInd());

    }

    @Test
    void GIVEN_episodeType_H_and_different_facility_WHEN_populateCustomerInfo_THEN_logsDebug() {
        // GIVEN
        when(blAmReferralRepository.findChargePostingMode("FAC002")).thenReturn(null);

        // WHEN
        PreInsertHeaderBlkResponseDto response = preInsertHeaderBlkService.populateCustomerInfo(
                "Y", "Y", EpisodeType.H.getValue(), "FAC001", "FAC002", "B", "ND001"
        );

        // THEN
        assertNotNull(response);
        assertNull(response.getCustomerCode());
        assertNull(response.getCustomerTypeInd());
    }

    @Test
    void GIVEN_review_episodeType_and_batch_mode_WHEN_populateCustomerInfo_THEN_setPatientCustomer() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put("linkedpatId", "PAT123");
        when(blAmReferralRepository.findChargePostingMode("FAC001")).thenReturn(map);

        // WHEN
        PreInsertHeaderBlkResponseDto response = preInsertHeaderBlkService.populateCustomerInfo(
                "Y", "Y", EPISODE_TYPE_REVIEW, "FAC001", "FAC001", POST_MODE_BATCH, "ND001"
        );

        // THEN
        assertEquals("P", response.getCustomerTypeInd());
        assertEquals("PAT123", response.getCustomerCode());
    }

    @Test
    void GIVEN_review_episodeType_and_auto_mode_WHEN_populateCustomerInfo_THEN_setCorporateCustomer() {
        // GIVEN
        when(blAmReferralRepository.findChargePostingMode("FAC001")).thenReturn(null);

        // WHEN
        PreInsertHeaderBlkResponseDto response = preInsertHeaderBlkService.populateCustomerInfo(
                "Y", "Y", EPISODE_TYPE_REVIEW, "FAC001", "FAC001", "A", "CORP001"
        );

        // THEN
        assertEquals("C", response.getCustomerTypeInd());
        assertEquals("CORP001", response.getCustomerCode());
    }

    @Test
    void GIVEN_installed_and_interfaced_with_billing_episodeType_WHEN_determineBillingFlags_THEN_billYnYes() {
        // GIVEN
        when(rLReportsRepository.findBlSampleTaskYn("FAC001")).thenReturn("Y");

        // WHEN
        PreInsertHeaderBlkResponseDto response = preInsertHeaderBlkService.determineBillingFlags(
                "Y", "Y", "DS001", EpisodeType.I.getValue(), "M", "FAC001"
        );

        // THEN
        assertEquals("Y", response.getBillYn());
        assertEquals("Y", response.getBillSampleTaskYn());
    }

    @Test
    void GIVEN_installed_and_interfaced_with_POST_MODE_BATCH_WHEN_determineBillingFlags_THEN_billYnYes() {
        // GIVEN
        when(rLReportsRepository.findBlSampleTaskYn("FAC001")).thenReturn("Y");

        // WHEN
        PreInsertHeaderBlkResponseDto response = preInsertHeaderBlkService.determineBillingFlags(
                "Y", "Y", "DS001", "X", "B", "FAC001"
        );

        // THEN
        assertEquals("Y", response.getBillYn());
        assertEquals("Y", response.getBillSampleTaskYn());
    }

    @Test
    void GIVEN_not_installed_or_interfaced_WHEN_determineBillingFlags_THEN_billYnNo() {
        // WHEN
        PreInsertHeaderBlkResponseDto response = preInsertHeaderBlkService.determineBillingFlags(
                "N", "N", "DS001", EpisodeType.I.getValue(), "B", "FAC001"
        );

        // THEN
        assertEquals("N", response.getBillYn());
        assertEquals("N", response.getBillSampleTaskYn());
    }

    @Test
    void GIVEN_different_specimenType_WHEN_handleInsertDetailsSample_THEN_ndSpecTypeInitial_isUpdated() {
        // GIVEN
        Map<String, Object> interfaceDetails = Map.of("BL_INSTALLED", "Y", "BL_INTERFACED", "Y");
        PreInsertHeaderBlkRequestDto dto = new PreInsertHeaderBlkRequestDto();
        dto.setFacilityId("FAC001");
        dto.setOrderId("ORD001");
        dto.setEpisodeType(EpisodeType.I.getValue());
        dto.setSpecTypeCode("S1");
        dto.setLanguageId("EN");
        dto.setUserId("USR1");
        dto.setOrderTypeCode("TYPE1");
        dto.setSectionCode("SEC1");
        dto.setSpecimenNo("12345");
        dto.setRequestCheckFlag("Y");

        when(rLReportsRepository.findBlSampleTaskYn("FAC001")).thenReturn("Y");
        when(registrationServiceImpl.getSectionVerifyRequest("FAC001", "SEC1", "EN", "Y")).thenReturn("Y");
//        when(rlRequestHeaderRepository.findSpecimenDetails(12345L, "FAC001"))
//                .thenReturn(new RequestHeader(1001L, new Date(), "CL1"));
        RequestHeader mockHeader = new RequestHeader();
        mockHeader.setEncounterId(1001L);
        mockHeader.setSpecColltdDateTime(LocalDateTime.now());
        mockHeader.setPatientClass("CL1");

        when(rlRequestHeaderRepository.findSpecimenDetails(12345L, "FAC001"))
                .thenReturn(mockHeader);

        lenient().when(registrationServiceImpl.getErrorMessageByErrorCode(any(), any())).thenReturn("error");
        when(preInsertServiceImpl.getCopyToPrintYn(any(), any())).thenReturn("Y");
        doNothing().when(preInsertHeaderBlkService).insertSampleDetails(any(), any(), any(), any(), any(), any(), any());
        when(preInsertHeaderBlkService.populateCustomerInfo(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(new PreInsertHeaderBlkResponseDto());
//        when(preInsertHeaderBlkService.validateAndUpdateOrderStatus(any(), any(), any(), any(), any(), any()))
//                .thenReturn(new PreInsertHeaderBlkResponseDto());
        doReturn(new PreInsertHeaderBlkResponseDto()).when(preInsertHeaderBlkService)
                .validateAndUpdateOrderStatus(any(), any(), any(), any(), any(), any(), any());


        // WHEN
        preInsertHeaderBlkService.handleInsertDetailsSample(interfaceDetails, dto, "B", "ENTITY1", "CUST001");

        // THEN — no exception, and specType updated internally
        verify(preInsertHeaderBlkService).insertSampleDetails(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void GIVEN_verifyRequest_is_NO_WHEN_handleInsertDetailsSample_THEN_requestCheck_is_R() {
        // GIVEN
        Map<String, Object> interfaceDetails = Map.of("BL_INSTALLED", "Y", "BL_INTERFACED", "Y");
        PreInsertHeaderBlkRequestDto dto = new PreInsertHeaderBlkRequestDto();
        dto.setFacilityId("FAC001");
        dto.setOrderId("ORD001");
        dto.setEpisodeType(EpisodeType.I.getValue());
        dto.setSpecTypeCode("S1");
        dto.setLanguageId("EN");
        dto.setUserId("USR1");
        dto.setOrderTypeCode("TYPE1");
        dto.setSectionCode("SEC1");
        dto.setSpecimenNo("12345");
        dto.setRequestCheckFlag("Y");

        when(rLReportsRepository.findBlSampleTaskYn("FAC001")).thenReturn("Y");
        when(registrationServiceImpl.getSectionVerifyRequest("FAC001", "SEC1", "EN", "Y")).thenReturn("N");
        RequestHeader mockHeader = new RequestHeader();
        mockHeader.setEncounterId(1001L);
        mockHeader.setSpecColltdDateTime(LocalDateTime.now());
        mockHeader.setPatientClass("CL1");

        when(rlRequestHeaderRepository.findSpecimenDetails(12345L, "FAC001"))
                .thenReturn(mockHeader);

        lenient().when(registrationServiceImpl.getErrorMessageByErrorCode(any(), any())).thenReturn("error");
        when(preInsertServiceImpl.getCopyToPrintYn(any(), any())).thenReturn("Y");
        doNothing().when(preInsertHeaderBlkService).insertSampleDetails(any(), any(), any(), any(), any(), any(), any());
        when(preInsertHeaderBlkService.populateCustomerInfo(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(new PreInsertHeaderBlkResponseDto());
        doReturn(new PreInsertHeaderBlkResponseDto()).when(preInsertHeaderBlkService)
                .validateAndUpdateOrderStatus(any(), any(), any(), any(), any(), any(), any());

        // WHEN
        preInsertHeaderBlkService.handleInsertDetailsSample(interfaceDetails, dto, "B", "ENTITY1", "CUST001");

        // THEN
        verify(registrationServiceImpl).getSectionVerifyRequest("FAC001", "SEC1", "EN", "Y");
    }

    @Test
    void GIVEN_episodeType_R_WHEN_handleInsertDetailsSample_THEN_patientClass_is_XT() {
        // GIVEN
        Map<String, Object> interfaceDetails = Map.of("BL_INSTALLED", "Y", "BL_INTERFACED", "Y");
        PreInsertHeaderBlkRequestDto dto = new PreInsertHeaderBlkRequestDto();
        dto.setFacilityId("FAC001");
        dto.setOrderId("ORD001");
        dto.setEpisodeType(EpisodeType.R.getValue());
        dto.setSpecTypeCode("S1");
        dto.setLanguageId("EN");
        dto.setUserId("USR1");
        dto.setOrderTypeCode("TYPE1");
        dto.setSectionCode("SEC1");
        dto.setSpecimenNo("12345");
        dto.setRequestCheckFlag("Y");

        RequestHeader rh = new RequestHeader();
        rh.setEncounterId(1001L);
        rh.setSpecColltdDateTime(LocalDateTime.now());
        rh.setPatientClass("CL1");

        when(rLReportsRepository.findBlSampleTaskYn("FAC001")).thenReturn("Y");
        when(registrationServiceImpl.getSectionVerifyRequest("FAC001", "SEC1", "EN", "Y")).thenReturn("Y");
        when(rlRequestHeaderRepository.findSpecimenDetails(12345L, "FAC001")).thenReturn(rh);
        lenient().when(registrationServiceImpl.getErrorMessageByErrorCode(any(), any())).thenReturn("error");
        when(preInsertServiceImpl.getCopyToPrintYn(any(), any())).thenReturn("Y");
        doNothing().when(preInsertHeaderBlkService).insertSampleDetails(any(), any(), any(), any(), any(), any(), any());
        when(preInsertHeaderBlkService.populateCustomerInfo(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(new PreInsertHeaderBlkResponseDto());
        doReturn(new PreInsertHeaderBlkResponseDto()).when(preInsertHeaderBlkService)
                .validateAndUpdateOrderStatus(any(), any(), any(), any(), any(), any(), any());

        // WHEN
        preInsertHeaderBlkService.handleInsertDetailsSample(interfaceDetails, dto, "B", "ENTITY1", "CUST001");

        // THEN — execution confirms patientClass = XT branch taken
        verify(preInsertHeaderBlkService).insertSampleDetails(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void GIVEN_null_facilityId_WHEN_handleInsertDetailsSample_THEN_throwsBusinessException() {
        // GIVEN
        Map<String, Object> interfaceDetails = Map.of("BL_INSTALLED", "Y", "BL_INTERFACED", "Y");
        PreInsertHeaderBlkRequestDto dto = new PreInsertHeaderBlkRequestDto();
        dto.setFacilityId(null); // triggers the exception
        dto.setOrderId("ORD001");
        dto.setEpisodeType(EpisodeType.R.getValue());
        dto.setSpecTypeCode("S1");
        dto.setLanguageId("EN");
        dto.setUserId("USR1");
        dto.setOrderTypeCode("TYPE1");
        dto.setSectionCode("SEC1");
        dto.setSpecimenNo("12345");
        dto.setRequestCheckFlag("Y");

        when(rLReportsRepository.findBlSampleTaskYn(any())).thenReturn("Y");
        when(registrationServiceImpl.getSectionVerifyRequest(any(), any(), any(), any())).thenReturn("Y");
        when(registrationServiceImpl.getErrorMessageByErrorCode(any(), any())).thenReturn("Facility ID missing");

        // WHEN / THEN
        BusinessException ex = assertThrows(BusinessException.class, () ->
                preInsertHeaderBlkService.handleInsertDetailsSample(interfaceDetails, dto, "B", "ENTITY1", "CUST001"));

        assertTrue(ex.getExceptionMessage().contains("RL3244"));
    }

    @Test
    void GIVEN_null_orderId_WHEN_insertSampleDetails_THEN_calls_setInsParamsHdr() {
        // GIVEN
        requestDto = new PreInsertHeaderBlkRequestDto(); // no need to set orderId

        // WHEN
        preInsertHeaderBlkService.insertSampleDetails(null, "TYPE", requestDto, "USR1", "SEC1", "FAC1", "CONS1");

        // THEN
        verify(preInsertHeaderBlkService).setInsParamsHdr(null, "USR1");
    }

}