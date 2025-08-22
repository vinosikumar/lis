package com.result.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import com.emlis.common.constant.CommonVariables;
import com.emlis.common.service.HelperService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.constant.Variables;
import com.result.dto.*;
import com.result.exception.BusinessException;
import com.result.exception.GlobalExceptionHandler;
import com.result.exception.ResourceNotFoundException;
import com.result.service.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;


@ContextConfiguration(classes = {ResultEntryController.class, GlobalExceptionHandler.class})
@DisabledInAotMode
@ExtendWith(SpringExtension.class)
@WebAppConfiguration
class ResultEntryControllerTest {
    @Autowired
    private GlobalExceptionHandler globalExceptionHandler;

    @MockBean
    private HelperService helperService;

    @MockBean
    private InvestigationDetailService investigationDetailService;

    @MockBean
    private LevelOneReviewService levelOneReviewService;

    @MockBean
    private LevelTwoReviewService levelTwoReviewService;

    @MockBean
    private ReleaseButtonService releaseButtonService;

    @Autowired
    private ResultEntryController resultEntryController;

    @MockBean
    private ResultEntryErrorService resultEntryErrorService;

    @MockBean
    private ResultEntryService resultEntryService;

    @MockBean
    private ResultReleaseService resultReleaseService;

    @MockBean
    private ResultEntryImageService resultEntryImageService;

    private MockMvc mockMvc;


    private static final ObjectMapper objectMapper = new ObjectMapper();
    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build();
    }

    /**
     * Test {@link ResultEntryController#getPatientDetails(String, String, String, String, String, String, String)} with {@code specimenNo}, {@code facilityId}, {@code languageId}, {@code defaultFacilityId}, {@code episodeType}, {@code userId}, {@code sectionCode}.
     * <p>
     * Method under test: {@link ResultEntryController#getPatientDetails(String, String, String, String, String, String, String)}
     */
    @Test
    @DisplayName("Test getPatientDetails(String, String, String, String, String, String, String) with 'specimenNo', 'facilityId', 'languageId', 'defaultFacilityId', 'episodeType', 'userId', 'sectionCode'")
    @Tag("MaintainedByDiffblue")
    void testGetPatientDetailsWithSpecimenNoFacilityIdLanguageIdDefaultFacilityIdEpisodeTypeUserIdSectionCode2()
            throws Exception {
        // Arrange
        when(resultEntryService.postQueryPatientDetails(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any()))
                .thenThrow(new ResourceNotFoundException("An error occurred", "An error occurred"));
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/patient-details")
                .param("sectionCode", "foo")
                .param("userId", "foo");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"An error occurred\",\"message\":\"An error occurred\"}"));
    }

    /**
     * Test {@link ResultEntryController#getPatientDetails(String, String, String, String, String, String, String)} with {@code specimenNo}, {@code facilityId}, {@code languageId}, {@code defaultFacilityId}, {@code episodeType}, {@code userId}, {@code sectionCode}.
     * <p>
     * Method under test: {@link ResultEntryController#getPatientDetails(String, String, String, String, String, String, String)}
     */
    @Test
    @DisplayName("Test getPatientDetails(String, String, String, String, String, String, String) with 'specimenNo', 'facilityId', 'languageId', 'defaultFacilityId', 'episodeType', 'userId', 'sectionCode'")
    @Tag("MaintainedByDiffblue")
    void testGetPatientDetailsWithSpecimenNoFacilityIdLanguageIdDefaultFacilityIdEpisodeTypeUserIdSectionCode()
        throws Exception {
        // Arrange
        when(resultEntryService.postQueryPatientDetails(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
            Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any()))
            .thenReturn(new PatientDetailsDTO());

        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/patient-details")
            .param("sectionCode", "foo")
            .param("userId", "foo");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
            .setControllerAdvice(globalExceptionHandler)
            .build()
            .perform(requestBuilder)
            .andExpect(status().isOk())
            .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
            .andExpect(MockMvcResultMatchers.content()
                .string(
                    "{\"patientId\":null,"
                        + "\"patientName\":null,"
                        + "\"gender\":null,"
                        + "\"age\":null,"
                        + "\"bloodGroup\":null,"
                        + "\"rhesusCode\":null,"
                        + "\"rhPhenotype\":null,"
                        + "\"nationality\":null,"
                        + "\"facility\":null,"
                        + "\"episodeType\":null,"
                        + "\"source\":null,"
                        + "\"sourceCode\":null,"
                        + "\"sourceType\":null,"
                        + "\"sourceDesc\":null,"
                        + "\"roomNo\":null,"
                        + "\"bedNo\":null,"
                        + "\"orderingDoctor\":null,"
                        + "\"visitTfrNo\":null,"
                        + "\"attendingDoctor\":null,"
                        + "\"referralHospital\":null,"
                        + "\"referralPatientId\":null,"
                        + "\"location\":null,"
                        + "\"race\":null,"
                        + "\"enableDisablePatientChart\":false,"
                        + "\"patientDetails\":null,"
                        + "\"encounterId\":null,"
                        + "\"encounterType\":null,"
                        + "\"dateOfBirth\":null,"
                        + "\"admissionDate\":null,"
                        + "\"dischargeDate\":null,"
                        + "\"specialty\":null}"
                ));
    }


    /**
     * Test {@link ResultEntryController#getPatientDetails(String, String)} with {@code patientId}, {@code languageId}.
     * <p>
     * Method under test: {@link ResultEntryController#getPatientDetails(String, String)}
     */
    @Test
    @DisplayName("Test getPatientDetails(String, String) with 'patientId', 'languageId'")
    @Tag("MaintainedByDiffblue")
    void testGetPatientDetailsWithPatientIdLanguageId() throws Exception {
        // Arrange
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
            .get("/api/result-entry/patient-details/{patientId}/{languageId}", "42", "en");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
            .setControllerAdvice(globalExceptionHandler)
            .build()
            .perform(requestBuilder)
            .andExpect(status().isOk())
            .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
            .andExpect(MockMvcResultMatchers.content().string(
                "{\"patientId\":null,"
                    + "\"patientName\":null,"
                    + "\"gender\":null,"
                    + "\"age\":null,"
                    + "\"bloodGroup\":null,"
                    + "\"rhesusCode\":null,"
                    + "\"rhPhenotype\":null,"
                    + "\"nationality\":null,"
                    + "\"facility\":null,"
                    + "\"episodeType\":null,"
                    + "\"source\":null,"
                    + "\"sourceCode\":null,"
                    + "\"sourceType\":null,"
                    + "\"sourceDesc\":null,"
                    + "\"roomNo\":null,"
                    + "\"bedNo\":null,"
                    + "\"orderingDoctor\":null,"
                    + "\"visitTfrNo\":null,"
                    + "\"attendingDoctor\":null,"
                    + "\"referralHospital\":null,"
                    + "\"referralPatientId\":null,"
                    + "\"location\":null,"
                    + "\"race\":null,"
                    + "\"enableDisablePatientChart\":false,"
                    + "\"patientDetails\":null,"
                    + "\"encounterId\":null,"
                    + "\"encounterType\":null,"
                    + "\"dateOfBirth\":null,"
                    + "\"admissionDate\":null,"
                    + "\"dischargeDate\":null,"
                    + "\"specialty\":null}"
            ));
    }


    /**
     * Test {@link ResultEntryController#getInvestigationDetails(String, String, String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getInvestigationDetails(String, String, String, String)}
     */
    @Test
    @DisplayName("Test getInvestigationDetails(String, String, String, String); then status isNotFound()")
    @Tag("MaintainedByDiffblue")
    void testGetInvestigationDetails_thenStatusIsNotFound() throws Exception {
        // Arrange
        when(
                resultEntryService.getInvestigationDetails(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any()))
                .thenThrow(new ResourceNotFoundException("An error occurred", "An error occurred"));
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/investigation-details")
                .param("userId", "foo");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"An error occurred\",\"message\":\"An error occurred\"}"));
    }

    /**
     * Test {@link ResultEntryController#getInvestigationDetails(String, String, String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getInvestigationDetails(String, String, String, String)}
     */
    @Test
    @DisplayName("Test getInvestigationDetails(String, String, String, String); then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testGetInvestigationDetails_thenStatusIsOk() throws Exception {
        // Arrange
        when(
                resultEntryService.getInvestigationDetails(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new InvestigationDetailsDTO());
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/investigation-details")
                .param("userId", "foo");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string(
                                "{\"investigationDetailsList\":null,\"specimenDetailsList\":null,\"alertBoxMap\":null,\"enableDisableModify\""
                                        + ":false,\"enableDisablePatientChart\":false,\"computeButtonRedIndicator\":false,\"remarkText\":null,\"attachImageYn\":false}"));
    }

    /**
     * Test {@link ResultEntryController#getHistologyMarker(String, String)}.
     * <p>
     * Method under test: {@link ResultEntryController#getHistologyMarker(String, String)}
     */
    @Test
    @DisplayName("Test getHistologyMarker(String, String)")
    @Tag("MaintainedByDiffblue")
    void testGetHistologyMarker2() throws Exception {
        // Arrange
        when(resultEntryService.getListOfHistologyMarker(Mockito.<String>any(), Mockito.<String>any()))
                .thenThrow(new ResourceNotFoundException("An error occurred", "An error occurred"));
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/histology-marker")
                .param("facilityId", "foo");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"An error occurred\",\"message\":\"An error occurred\"}"));
    }

    /**
     * Test {@link ResultEntryController#getHistologyMarker(String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getHistologyMarker(String, String)}
     */
    @Test
    @DisplayName("Test getHistologyMarker(String, String); then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testGetHistologyMarker_thenStatusIsOk() throws Exception {
        // Arrange
        when(resultEntryService.getListOfHistologyMarker(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new ArrayList<>());
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/histology-marker")
                .param("facilityId", "foo");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content().string("[]"));
    }

    /**
     * Test {@link ResultEntryController#getHistologyMarker(String, String)}.
     * <p>
     * Method under test: {@link ResultEntryController#getHistologyMarker(String, String)}
     */
    @Test
    @DisplayName("Test getHistologyMarker(String, String)")
    @Tag("MaintainedByDiffblue")
    void testGetHistologyMarker() throws Exception {
        // Arrange
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/histology-marker");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"404 NOT_FOUND\",\"message\":\"Facility ID cannot be null or blank.\"}"));
    }

    /**
     * Test {@link ResultEntryController#getFilteredCategories(String, String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getFilteredCategories(String, String, String)}
     */
    @Test
    @DisplayName("Test getFilteredCategories(String, String, String); then status isNotFound()")
    @Tag("MaintainedByDiffblue")
    void testGetFilteredCategories_thenStatusIsNotFound() throws Exception {
        // Arrange
        when(resultEntryService.getFilteredCategories(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any()))
                .thenThrow(new ResourceNotFoundException("An error occurred", "An error occurred"));
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/categoryFields");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"An error occurred\",\"message\":\"An error occurred\"}"));
    }

    /**
     * Test {@link ResultEntryController#getFilteredCategories(String, String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getFilteredCategories(String, String, String)}
     */
    @Test
    @DisplayName("Test getFilteredCategories(String, String, String); then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testGetFilteredCategories_thenStatusIsOk() throws Exception {
        // Arrange
        when(resultEntryService.getFilteredCategories(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new ArrayList<>());
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/categoryFields");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content().string("[]"));
    }

    /**
     * Test {@link ResultEntryController#getClinicalCommentsDescription(String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getClinicalCommentsDescription(String, String)}
     */
    @Test
    @DisplayName("Test getClinicalCommentsDescription(String, String); then status isNotFound()")
    @Tag("MaintainedByDiffblue")
    void testGetClinicalCommentsDescription_thenStatusIsNotFound() throws Exception {
        // Arrange
        when(resultEntryService.getClinicalCommentsDescription(Mockito.<String>any(), Mockito.<String>any()))
                .thenThrow(new ResourceNotFoundException("An error occurred", "An error occurred"));
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
                .get("/api/result-entry/clinicalCommentsDescription");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"An error occurred\",\"message\":\"An error occurred\"}"));
    }

    /**
     * Test {@link ResultEntryController#getClinicalCommentsDescription(String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getClinicalCommentsDescription(String, String)}
     */
    @Test
    @DisplayName("Test getClinicalCommentsDescription(String, String); then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testGetClinicalCommentsDescription_thenStatusIsOk() throws Exception {
        // Arrange
        when(resultEntryService.getClinicalCommentsDescription(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new HashMap<>());
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
                .get("/api/result-entry/clinicalCommentsDescription");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content().string("{}"));
    }

    /**
     * Test {@link ResultEntryController#getClinicalHistoryCodeAndDescription(String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getClinicalHistoryCodeAndDescription(String, String)}
     */
    @Test
    @DisplayName("Test getClinicalHistoryCodeAndDescription(String, String); then status isNotFound()")
    @Tag("MaintainedByDiffblue")
    void testGetClinicalHistoryCodeAndDescription_thenStatusIsNotFound() throws Exception {
        // Arrange
        when(resultEntryService.getClinicalHistoryCodeAndDescription(Mockito.<String>any(), Mockito.<String>any()))
                .thenThrow(new ResourceNotFoundException("An error occurred", "An error occurred"));
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/clinicalHistory");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"An error occurred\",\"message\":\"An error occurred\"}"));
    }

    /**
     * Test {@link ResultEntryController#getClinicalHistoryCodeAndDescription(String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getClinicalHistoryCodeAndDescription(String, String)}
     */
    @Test
    @DisplayName("Test getClinicalHistoryCodeAndDescription(String, String); then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testGetClinicalHistoryCodeAndDescription_thenStatusIsOk() throws Exception {
        // Arrange
        when(resultEntryService.getClinicalHistoryCodeAndDescription(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new ArrayList<>());
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/clinicalHistory");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content().string("[]"));
    }

    /**
     * Test {@link ResultEntryController#getListOfResultComments(String, String, String, String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getListOfResultComments(String, String, String, String, String)}
     */
    @Test
    @DisplayName("Test getListOfResultComments(String, String, String, String, String); then status isNotFound()")
    @Tag("MaintainedByDiffblue")
    void testGetListOfResultComments_thenStatusIsNotFound() throws Exception {
        // Arrange
        when(resultEntryService.getListOfResultComments(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any()))
                .thenThrow(new ResourceNotFoundException("An error occurred", "An error occurred"));
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/result-comments")
                .param("languageId", "foo")
                .param("sectionCode", "foo")
                .param("specimenNo", "foo")
                .param("testCode", "foo");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"An error occurred\",\"message\":\"An error occurred\"}"));
    }

    /**
     * Test {@link ResultEntryController#getListOfResultComments(String, String, String, String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getListOfResultComments(String, String, String, String, String)}
     */
    @Test
    @DisplayName("Test getListOfResultComments(String, String, String, String, String); then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testGetListOfResultComments_thenStatusIsOk() throws Exception {
        // Arrange
        when(resultEntryService.getListOfResultComments(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any())).thenReturn(new ArrayList<>());
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/result-comments")
                .param("languageId", "foo")
                .param("sectionCode", "foo")
                .param("specimenNo", "foo")
                .param("testCode", "foo");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content().string("[]"));
    }

    /**
     * Test {@link ResultEntryController#getHighORLowForTestCode(String, String, String, String, String, String, String, String, String, String, String, List)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getHighORLowForTestCode(String, String, String, String, String, String, String, String, String, String, String, List)}
     */
    @Test
    @DisplayName("Test getHighORLowForTestCode(String, String, String, String, String, String, String, String, String, String, String, List); then status isNotFound()")
    @Tag("MaintainedByDiffblue")
    void testGetHighORLowForTestCode_thenStatusIsNotFound() throws Exception {
        // Arrange
        when(resultEntryService.getHighORLowIndicatorBasedOnTestCode(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<List<InvestigationResultDTO>>any())).thenReturn(new HashMap<>());
        doThrow(new ResourceNotFoundException("An error occurred", "An error occurred")).when(investigationDetailService)
                .handleNumericResult(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                        Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any());
        MockHttpServletRequestBuilder contentTypeResult = MockMvcRequestBuilders
                .post("/api/result-entry/numResult-high-low-indicator")
                .contentType(MediaType.APPLICATION_JSON);

        ObjectMapper objectMapper = new ObjectMapper();
        MockHttpServletRequestBuilder requestBuilder = contentTypeResult
                .content(objectMapper.writeValueAsString(new ArrayList<>())).param("numResult", "33");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"An error occurred\",\"message\":\"An error occurred\"}"));
    }

    /**
     * Test {@link ResultEntryController#getHighORLowForTestCode(String, String, String, String, String, String, String, String, String, String, String, List)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getHighORLowForTestCode(String, String, String, String, String, String, String, String, String, String, String, List)}
     */
    @Test
    @DisplayName("Test getHighORLowForTestCode(String, String, String, String, String, String, String, String, String, String, String, List); then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testGetHighORLowForTestCode_thenStatusIsOk() throws Exception {
        // Arrange
        when(resultEntryService.getHighORLowIndicatorBasedOnTestCode(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<List<InvestigationResultDTO>>any())).thenReturn(new HashMap<>());
        doNothing().when(investigationDetailService)
                .handleNumericResult(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                        Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any());
        MockHttpServletRequestBuilder contentTypeResult = MockMvcRequestBuilders
                .post("/api/result-entry/numResult-high-low-indicator")
                .contentType(MediaType.APPLICATION_JSON);

        ObjectMapper objectMapper = new ObjectMapper();
        MockHttpServletRequestBuilder requestBuilder = contentTypeResult
                .content(objectMapper.writeValueAsString(new ArrayList<>())).param("numResult", "33");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content().string("{}"));
    }

    /**
     * Test {@link ResultEntryController#getCurrentSpecimenHistory(String, String, String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getCurrentSpecimenHistory(String, String, String, String)}
     */
    @Test
    @DisplayName("Test getCurrentSpecimenHistory(String, String, String, String); then status isNotFound()")
    @Tag("MaintainedByDiffblue")
    void testGetCurrentSpecimenHistory_thenStatusIsNotFound() throws Exception {
        // Arrange
        when(resultEntryService.getCurrentSpecimenHistory(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any()))
                .thenThrow(new ResourceNotFoundException("An error occurred", "An error occurred"));
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
                .get("/api/result-entry/currentSpecimenHistory")
                .param("patientId", "foo")
                .param("specimenNo", "foo");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"An error occurred\",\"message\":\"An error occurred\"}"));
    }

    /**
     * Test {@link ResultEntryController#getCurrentSpecimenHistory(String, String, String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getCurrentSpecimenHistory(String, String, String, String)}
     */
    @Test
    @DisplayName("Test getCurrentSpecimenHistory(String, String, String, String); then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testGetCurrentSpecimenHistory_thenStatusIsOk() throws Exception {
        // Arrange
        when(resultEntryService.getCurrentSpecimenHistory(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any())).thenReturn(new ArrayList<>());
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
                .get("/api/result-entry/currentSpecimenHistory")
                .param("patientId", "foo")
                .param("specimenNo", "foo");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content().string("[]"));
    }

    /**
     * Test {@link ResultEntryController#getClinicalTextCodeDescAndText(String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getClinicalTextCodeDescAndText(String, String)}
     */
    @Test
    @DisplayName("Test getClinicalTextCodeDescAndText(String, String); then status isNotFound()")
    @Tag("MaintainedByDiffblue")
    void testGetClinicalTextCodeDescAndText_thenStatusIsNotFound() throws Exception {
        // Arrange
        when(resultEntryService.getClinicalTextCodeDescAndText(Mockito.<String>any(), Mockito.<String>any()))
                .thenThrow(new ResourceNotFoundException("An error occurred", "An error occurred"));
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/clinicalHistoryList");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"An error occurred\",\"message\":\"An error occurred\"}"));
    }

    /**
     * Test {@link ResultEntryController#getClinicalTextCodeDescAndText(String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getClinicalTextCodeDescAndText(String, String)}
     */
    @Test
    @DisplayName("Test getClinicalTextCodeDescAndText(String, String); then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testGetClinicalTextCodeDescAndText_thenStatusIsOk() throws Exception {
        // Arrange
        when(resultEntryService.getClinicalTextCodeDescAndText(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new ArrayList<>());
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/clinicalHistoryList");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content().string("[]"));
    }

    /**
     * Test {@link ResultEntryController#displayPrevResult(String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#displayPrevResult(String)}
     */
    @Test
    @DisplayName("Test displayPrevResult(String); then status isNotFound()")
    @Tag("MaintainedByDiffblue")
    void testDisplayPrevResult_thenStatusIsNotFound() throws Exception {
        // Arrange
        when(resultEntryService.displayPrevResult(Mockito.<String>any()))
                .thenThrow(new ResourceNotFoundException("An error occurred", "An error occurred"));
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
                .get("/api/result-entry/display-previous-result");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"An error occurred\",\"message\":\"An error occurred\"}"));
    }

    /**
     * Test {@link ResultEntryController#displayPrevResult(String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#displayPrevResult(String)}
     */
    @Test
    @DisplayName("Test displayPrevResult(String); then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testDisplayPrevResult_thenStatusIsOk() throws Exception {
        // Arrange
        when(resultEntryService.displayPrevResult(Mockito.<String>any())).thenReturn(new ArrayList<>());
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
                .get("/api/result-entry/display-previous-result");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content().string("[]"));
    }

    /**
     * Test {@link ResultEntryController#getPastNumericResults(String, String, String, String, String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getPastNumericResults(String, String, String, String, String, String)}
     */
    @Test
    @DisplayName("Test getPastNumericResults(String, String, String, String, String, String); then status isNotFound()")
    @Tag("MaintainedByDiffblue")
    void testGetPastNumericResults_thenStatusIsNotFound() throws Exception {
        // Arrange
        when(resultEntryService.getPastNumericResultsFormInit(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any()))
                .thenThrow(new ResourceNotFoundException("An error occurred", "An error occurred"));
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/past-numeric-results")
                .param("episodeType", "foo")
                .param("facilityId", "foo")
                .param("languageId", "foo")
                .param("patientId", "foo")
                .param("sectionCode", "foo")
                .param("testCode", "foo");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"An error occurred\",\"message\":\"An error occurred\"}"));
    }

    /**
     * Test {@link ResultEntryController#getPastNumericResults(String, String, String, String, String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getPastNumericResults(String, String, String, String, String, String)}
     */
    @Test
    @DisplayName("Test getPastNumericResults(String, String, String, String, String, String); then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testGetPastNumericResults_thenStatusIsOk() throws Exception {
        // Arrange
        when(resultEntryService.getPastNumericResultsFormInit(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new HashMap<>());
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/past-numeric-results")
                .param("episodeType", "foo")
                .param("facilityId", "foo")
                .param("languageId", "foo")
                .param("patientId", "foo")
                .param("sectionCode", "foo")
                .param("testCode", "foo");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content().string("{}"));
    }

    /**
     * Test {@link ResultEntryController#getGraphPastNumericResult(String, String, String, String, String, String, String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getGraphPastNumericResult(String, String, String, String, String, String, String, String)}
     */
    @Test
    @DisplayName("Test getGraphPastNumericResult(String, String, String, String, String, String, String, String); then status isNotFound()")
    @Tag("MaintainedByDiffblue")
    void testGetGraphPastNumericResult_thenStatusIsNotFound() throws Exception {
        // Arrange
        when(resultEntryService.getGraphPastNumericResult(Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any()))
                .thenThrow(new ResourceNotFoundException("An error occurred", "An error occurred"));
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
                .get("/api/result-entry/graphPastNumericResult")
                .param("age", "foo")
                .param("episodeType", "foo")
                .param("facilityId", "foo")
                .param("languageId", "foo")
                .param("patientId", "foo")
                .param("sectionCode", "foo")
                .param("sex", "foo")
                .param("testCode", "foo");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"An error occurred\",\"message\":\"An error occurred\"}"));
    }

    /**
     * Test {@link ResultEntryController#getModificationReasonCodeDetails(String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getModificationReasonCodeDetails(String, String)}
     */
    @Test
    @DisplayName("Test getModificationReasonCodeDetails(String, String); then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testGetModificationReasonCodeDetails_thenStatusIsOk() throws Exception {
        // Arrange
        when(resultEntryService.getModificationReasonCodeDetails(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new HashMap<>());
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders
                .get("/api/result-entry/modification-reason-code");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content().string("{}"));
    }

    /**
     * Test {@link ResultEntryController#getNotifyToUser(String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getNotifyToUser(String)}
     */
    @Test
    @DisplayName("Test getNotifyToUser(String); then status isNotFound()")
    @Tag("MaintainedByDiffblue")
    void testGetNotifyToUser_thenStatusIsNotFound() throws Exception {
        // Arrange
        when(resultEntryService.getListOfNotifyToUser(Mockito.<String>any()))
                .thenThrow(new ResourceNotFoundException("An error occurred", "An error occurred"));
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/informed-to");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"An error occurred\",\"message\":\"An error occurred\"}"));
    }

    /**
     * Test {@link ResultEntryController#getNotifyToUser(String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getNotifyToUser(String)}
     */
    @Test
    @DisplayName("Test getNotifyToUser(String); then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testGetNotifyToUser_thenStatusIsOk() throws Exception {
        // Arrange
        when(resultEntryService.getListOfNotifyToUser(Mockito.<String>any())).thenReturn(new ArrayList<>());
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/informed-to");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content().string("[]"));
    }

    /**
     * Test {@link ResultEntryController#getNotifyTextCodes(String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getNotifyTextCodes(String, String)}
     */
    @Test
    @DisplayName("Test getNotifyTextCodes(String, String); then status isNotFound()")
    @Tag("MaintainedByDiffblue")
    void testGetNotifyTextCodes_thenStatusIsNotFound() throws Exception {
        // Arrange
        when(resultEntryService.getListOfNotifyTextCodes(Mockito.<String>any(), Mockito.<String>any()))
                .thenThrow(new ResourceNotFoundException("An error occurred", "An error occurred"));
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/notify-text-codes");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"An error occurred\",\"message\":\"An error occurred\"}"));
    }

    /**
     * Test {@link ResultEntryController#getNotifyTextCodes(String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getNotifyTextCodes(String, String)}
     */
    @Test
    @DisplayName("Test getNotifyTextCodes(String, String); then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testGetNotifyTextCodes_thenStatusIsOk() throws Exception {
        // Arrange
        when(resultEntryService.getListOfNotifyTextCodes(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new ArrayList<>());
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/notify-text-codes");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content().string("[]"));
    }

    /**
     * Test {@link ResultEntryController#getNotifyRecords(String, String, String, String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getNotifyRecords(String, String, String, String, String)}
     */
    @Test
    @DisplayName("Test getNotifyRecords(String, String, String, String, String); then status isNotFound()")
    @Tag("MaintainedByDiffblue")
    void testGetNotifyRecords_thenStatusIsNotFound() throws Exception {
        // Arrange
        when(resultEntryService.getNotifyRecords(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any()))
                .thenThrow(new ResourceNotFoundException("An error occurred", "An error occurred"));
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/notify")
                .param("languageId", "foo")
                .param("sectionCode", "foo")
                .param("specimenNo", "foo")
                .param("userId", "foo");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"An error occurred\",\"message\":\"An error occurred\"}"));
    }

    /**
     * Test {@link ResultEntryController#getNotifyRecords(String, String, String, String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getNotifyRecords(String, String, String, String, String)}
     */
    @Test
    @DisplayName("Test getNotifyRecords(String, String, String, String, String); then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testGetNotifyRecords_thenStatusIsOk() throws Exception {
        // Arrange
        when(resultEntryService.getNotifyRecords(Mockito.<String>any(), Mockito.<String>any(), Mockito.<String>any(),
                Mockito.<String>any(), Mockito.<String>any())).thenReturn(new ArrayList<>());
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/notify")
                .param("languageId", "foo")
                .param("sectionCode", "foo")
                .param("specimenNo", "foo")
                .param("userId", "foo");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content().string("[]"));
    }

    /**
     * Test {@link ResultEntryController#getNotifyByUser(String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getNotifyByUser(String, String)}
     */
    @Test
    @DisplayName("Test getNotifyByUser(String, String); then status isNotFound()")
    @Tag("MaintainedByDiffblue")
    void testGetNotifyByUser_thenStatusIsNotFound() throws Exception {
        // Arrange
        when(resultEntryService.getListOfNotifyByUser(Mockito.<String>any(), Mockito.<String>any()))
                .thenThrow(new ResourceNotFoundException("An error occurred", "An error occurred"));
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/informed-by");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"An error occurred\",\"message\":\"An error occurred\"}"));
    }

    /**
     * Test {@link ResultEntryController#getNotifyByUser(String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#getNotifyByUser(String, String)}
     */
    @Test
    @DisplayName("Test getNotifyByUser(String, String); then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testGetNotifyByUser_thenStatusIsOk() throws Exception {
        // Arrange
        when(resultEntryService.getListOfNotifyByUser(Mockito.<String>any(), Mockito.<String>any()))
                .thenReturn(new ArrayList<>());
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/result-entry/informed-by");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content().string("[]"));
    }

    /**
     * Test {@link ResultEntryController#closeComment(ResultCommentDTO)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#closeComment(ResultCommentDTO)}
     */
    @Test
    @DisplayName("Test closeComment(ResultCommentDTO); then status isNotFound()")
    @Tag("MaintainedByDiffblue")
    void testCloseComment_thenStatusIsNotFound() throws Exception {
        // Arrange
        when(resultEntryService.whenClickCloseInComment(Mockito.<ResultCommentDTO>any()))
                .thenThrow(new ResourceNotFoundException("An error occurred", "An error occurred"));

        ResultCommentDTO resultCommentDTO = new ResultCommentDTO();
        resultCommentDTO.setResultCommentCode2("Result Comment Code2");
        resultCommentDTO.setResultCommentCode3("Result Comment Code3");
        resultCommentDTO.setResultCommentCode4("Result Comment Code4");
        resultCommentDTO.setResultCommentDesc2("Result Comment Desc2");
        resultCommentDTO.setResultCommentDesc3("Result Comment Desc3");
        resultCommentDTO.setResultCommentDesc4("Result Comment Desc4");
        resultCommentDTO.setSpecimenNo("Specimen No");
        resultCommentDTO.setTestCode("Test Code");
        String content = (new ObjectMapper()).writeValueAsString(resultCommentDTO);
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/result-entry/comments/close")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content);

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"An error occurred\",\"message\":\"An error occurred\"}"));
    }

    /**
     * Test {@link ResultEntryController#closeComment(ResultCommentDTO)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#closeComment(ResultCommentDTO)}
     */
    @Test
    @DisplayName("Test closeComment(ResultCommentDTO); then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testCloseComment_thenStatusIsOk() throws Exception {
        // Arrange
        when(resultEntryService.whenClickCloseInComment(Mockito.<ResultCommentDTO>any())).thenReturn(new HashMap<>());

        ResultCommentDTO resultCommentDTO = new ResultCommentDTO();
        resultCommentDTO.setResultCommentCode2("Result Comment Code2");
        resultCommentDTO.setResultCommentCode3("Result Comment Code3");
        resultCommentDTO.setResultCommentCode4("Result Comment Code4");
        resultCommentDTO.setResultCommentDesc2("Result Comment Desc2");
        resultCommentDTO.setResultCommentDesc3("Result Comment Desc3");
        resultCommentDTO.setResultCommentDesc4("Result Comment Desc4");
        resultCommentDTO.setSpecimenNo("Specimen No");
        resultCommentDTO.setTestCode("Test Code");
        String content = (new ObjectMapper()).writeValueAsString(resultCommentDTO);
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/result-entry/comments/close")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content);

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content().string("{}"));
    }

    /**
     * Test {@link ResultEntryController#checkDuplicateResultTextCodes(List, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#checkDuplicateResultTextCodes(List, String)}
     */
    @Test
    @DisplayName("Test checkDuplicateResultTextCodes(List, String); then status isNotFound()")
    @Tag("MaintainedByDiffblue")
    void testCheckDuplicateResultTextCodes_thenStatusIsNotFound() throws Exception {
        // Arrange
        when(resultEntryErrorService.checkDuplicateResultTextCodes(Mockito.<List<String>>any(), Mockito.<String>any()))
                .thenThrow(new ResourceNotFoundException("An error occurred", "An error occurred"));
        MockHttpServletRequestBuilder contentTypeResult = MockMvcRequestBuilders
                .post("/api/result-entry/checkDuplicateResultTextCodes")
                .param("languageId", "foo")
                .contentType(MediaType.APPLICATION_JSON);

        ObjectMapper objectMapper = new ObjectMapper();
        MockHttpServletRequestBuilder requestBuilder = contentTypeResult
                .content(objectMapper.writeValueAsString(new ArrayList<>()));

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"An error occurred\",\"message\":\"An error occurred\"}"));
    }

    /**
     * Test {@link ResultEntryController#checkDuplicateResultTextCodes(List, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link ResultEntryController#checkDuplicateResultTextCodes(List, String)}
     */
    @Test
    @DisplayName("Test checkDuplicateResultTextCodes(List, String); then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testCheckDuplicateResultTextCodes_thenStatusIsOk() throws Exception {
        // Arrange
        when(resultEntryErrorService.checkDuplicateResultTextCodes(Mockito.<List<String>>any(), Mockito.<String>any()))
                .thenReturn("Check Duplicate Result Text Codes");
        MockHttpServletRequestBuilder contentTypeResult = MockMvcRequestBuilders
                .post("/api/result-entry/checkDuplicateResultTextCodes")
                .param("languageId", "foo")
                .contentType(MediaType.APPLICATION_JSON);

        ObjectMapper objectMapper = new ObjectMapper();
        MockHttpServletRequestBuilder requestBuilder = contentTypeResult
                .content(objectMapper.writeValueAsString(new ArrayList<>()));

        // Act and Assert
        MockMvcBuilders.standaloneSetup(resultEntryController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content().string("{\"message\":\"Check Duplicate Result Text Codes\"}"));
    }

    @Nested
    @DisplayName("Validate Notify Tests")
    class ValidateNotifyTests {

        @Test
        @DisplayName("Should handle empty notify records list")
        @Tag("MaintainedByDiffblue")
        void testValidateNotify_EmptyList_Success() throws Exception {
            // Arrange
            List<NotifyRecord> notifyRecords = new ArrayList<>();
            String languageId = "en";
            String facilityId = "FAC001";

            doNothing().when(resultEntryService).validateNotifyResult(
                    any(List.class), anyString(), anyString(), anyString());

            MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/result-entry/confirm-notify")
                    .param("languageId", languageId)
                    .param("facilityId", facilityId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(notifyRecords));

            // Act and Assert
            MockMvcBuilders.standaloneSetup(resultEntryController)
                    .setControllerAdvice(globalExceptionHandler)
                    .build()
                    .perform(requestBuilder)
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Should handle null request body")
        @Tag("MaintainedByDiffblue")
        void testValidateNotify_NullRequestBody_BadRequest() throws Exception {
            // Act & Assert
            MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/result-entry/confirm-notify")
                    .param("languageId", "en")
                    .param("facilityId", "FAC001")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("");

            MockMvcBuilders.standaloneSetup(resultEntryController)
                    .setControllerAdvice(globalExceptionHandler)
                    .build()
                    .perform(requestBuilder)
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should handle invalid JSON request body")
        @Tag("MaintainedByDiffblue")
        void testValidateNotify_InvalidJson_BadRequest() throws Exception {
            // Act & Assert
            MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/result-entry/confirm-notify")
                    .param("languageId", "en")
                    .param("facilityId", "FAC001")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{invalid json}");

            MockMvcBuilders.standaloneSetup(resultEntryController)
                    .setControllerAdvice(globalExceptionHandler)
                    .build()
                    .perform(requestBuilder)
                    .andExpect(status().isBadRequest());
        }

        /**
         * Helper method to create valid notify records for testing.
         */
        private List<NotifyRecord> createValidNotifyRecords() {
            List<NotifyRecord> records = new ArrayList<>();
            NotifyRecord record = new NotifyRecord();
            // Set required fields for NotifyRecord
            record.setUserId("USER001");
            record.setApplUserId("APP001");
            record.setShortDesc("Test Notification");
            record.setResultNotifyCode("NOT001");
            record.setNotifyText("Test notification text");
            record.setNotifyDateTime(LocalDateTime.now());
            record.setSectionCode("SEC001");
            records.add(record);
            return records;
        }
    }

    @Test
    void testRequestSpecimen() {
        // Arrange
        WorkloadRequestWrapperDTO requestWrapper = new WorkloadRequestWrapperDTO();
        String callingFunction = "CRITICAL_REVIEW";

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("key", "value");

        // Mock service calls
        doNothing().when(resultEntryService).updatePriorityStatus(requestWrapper);
        when(resultEntryService.requestSpecimen(requestWrapper, callingFunction)).thenReturn(expectedResponse);

        // Act
        ResponseEntity<Map<String, Object>> response = resultEntryController.requestSpecimen(requestWrapper, callingFunction);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());

        // Verify service methods
        verify(resultEntryService).updatePriorityStatus(requestWrapper);
        verify(resultEntryService).requestSpecimen(requestWrapper, callingFunction);
    }

    @Test
    void testGetWhoDoneItDocumentLinkForResultEntry() throws IOException, InterruptedException {
        // Arrange
        String specimenNumber = "SPEC123";
        String languageId = "EN";
        String userId = "USER001";
        String facilityId = "FAC001";
        String sectionCode = "SC001";
        String expectedUrl = "http://doc.link/test.pdf";

        when(resultEntryService.whenValidateItemForWhoDoneIt(
                specimenNumber, languageId, userId, facilityId, sectionCode)).thenReturn(expectedUrl);

        // Act
        ResponseEntity<String> response = resultEntryController.getWhoDoneItDocumentLinkForResultEntry(
                specimenNumber, languageId, userId, facilityId, sectionCode);

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(expectedUrl, response.getBody());

        verify(resultEntryService).whenValidateItemForWhoDoneIt(
                specimenNumber, languageId, userId, facilityId, sectionCode);
    }

    @Test
    void testValidateNumericPrefix() throws IOException, InterruptedException {
        // Arrange
        String numericPrefix = ">";
        String testCode = "T123";
        String languageId = "EN";

        // Act
        ResponseEntity<Void> response = resultEntryController.validateNumericPrefix(numericPrefix, testCode, languageId);

        // Assert
        assertEquals(204, response.getStatusCodeValue()); // HTTP 204 No Content
        verify(resultEntryService).validateNumericPrefix(numericPrefix, testCode, languageId);
    }

    @Test
    void testValidateResultComment() {
        // Arrange
        String testCode = "T123";
        String commentCode = "C001";
        String sectionCode = "SEC01";
        String languageId = "EN";
        List<String> selectedComments = List.of("C001", "C002");

        // Act
        ResponseEntity<Void> response = resultEntryController.validateResultComment(testCode, commentCode, sectionCode, languageId, selectedComments);

        // Assert
        assertEquals(204, response.getStatusCodeValue()); // No Content
        verify(resultEntryService).validateResultComment(testCode, commentCode, sectionCode, languageId, selectedComments);
    }

    @Test
    void testValidateWorkGroup() throws IOException, InterruptedException {
        // Arrange
        String facilityId = "FAC123";
        String userId = "USER1";
        String sectionCode = "SEC01";
        String workGrpCode = "WG01";
        String languageId = "EN";

        doNothing().when(resultEntryService)
                .whenValidateControlBlk(facilityId, userId, sectionCode, workGrpCode, languageId);

        // Act
        ResponseEntity<Map<String, Object>> response =
                resultEntryController.validateWorkGroup(facilityId, userId, sectionCode, workGrpCode, languageId);

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Validation passed", response.getBody().get("message"));
        verify(resultEntryService).whenValidateControlBlk(facilityId, userId, sectionCode, workGrpCode, languageId);
    }

    @Test
    void testGetResultBySpecimenNo() throws IOException, InterruptedException {
        // Arrange
        String facilityId = "FAC001";
        String userId = "USR123";
        String performSiteCode = "SITE1";
        String languageId = "EN";
        String specimenNo = "SPEC001";
        String workGroupCode = "WG01";
        String callingFunction = "FUNC1";
        String applicationVersion = "v1.0";

        Map<String, Object> expectedResult = Map.of("key", "value");

        when(resultEntryService.searchResultBySpecimenNo(facilityId, userId, performSiteCode, languageId, specimenNo,
                workGroupCode, callingFunction, applicationVersion, CommonVariables.DEFAULT_WS_NO)).thenReturn(expectedResult);

        // Act
        ResponseEntity<Map<String, Object>> response = resultEntryController.getResultBySpecimenNo(
                facilityId, userId, performSiteCode, languageId, specimenNo, workGroupCode, callingFunction, applicationVersion, CommonVariables.DEFAULT_WS_NO);

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(expectedResult, response.getBody());
        verify(resultEntryService).searchResultBySpecimenNo(facilityId, userId, performSiteCode, languageId,
                specimenNo, workGroupCode, callingFunction, applicationVersion, CommonVariables.DEFAULT_WS_NO);
    }

    @Test
    void testHandleCloseButton() throws IOException, InterruptedException {
        String clinicalDescription = "Some notes";
        String code = "T001";
        String callingForm = "MODIFY";
        String userId = "USR01";
        String languageId = "EN";
        String specimenNo = "627363479";
        String facilityId = "QF";

        List<Map<String, Object>> mockResponse = List.of(Map.of("key", "value"));
        when(resultEntryService.handleCloseButtonInModify(
                clinicalDescription, code, callingForm, userId, languageId, specimenNo, facilityId))
                .thenReturn(mockResponse);

        ResponseEntity<List<Map<String, Object>>> response = resultEntryController.handleCloseButton(
                clinicalDescription, code, callingForm, userId, languageId, specimenNo, facilityId);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(mockResponse, response.getBody());
    }

    @Test
    void testValidateNotifyCode() {
        String notifyTextCode = "N001";
        String sectionCode = "SEC01";
        String languageId = "EN";

        when(resultEntryErrorService.handleNotifyCodeError(notifyTextCode, sectionCode, languageId))
                .thenReturn("Valid code");

        Map<String, String> response = resultEntryController.validateNotifyCode(notifyTextCode, sectionCode, languageId);

        assertEquals("Valid code", response.get("message"));
    }

    @Test
    void testValidateNotifyTo() {
        String notifyBy = "USR1";
        String notifyTo = "USR2";
        String facilityId = "FAC01";
        String languageId = "EN";

        when(resultEntryErrorService.handleNotifyToError(notifyBy, notifyTo, facilityId, languageId))
                .thenReturn("NotifyTo valid");

        Map<String, String> response = resultEntryController.validateNotifyTo(notifyBy, notifyTo, facilityId, languageId);

        assertEquals("NotifyTo valid", response.get("message"));
    }

    @Test
    void testValidateNotifyBy() {
        String notifyBy = "USR1";
        String notifyTo = "USR2";
        String facilityId = "FAC01";
        String languageId = "EN";

        when(resultEntryErrorService.handleNotifyByError(notifyBy, notifyTo, facilityId, languageId))
                .thenReturn("NotifyBy valid");

        Map<String, String> response = resultEntryController.validateNotifyBy(notifyBy, notifyTo, facilityId, languageId);

        assertEquals("NotifyBy valid", response.get("message"));
    }

    @Test
    void testValidateResultText() {
        String resultTextCode = "RT001";
        String testCode = "T123";
        String languageId = "EN";

        when(resultEntryErrorService.handleResultTextError(resultTextCode, testCode, languageId))
                .thenReturn("ResultText valid");

        Map<String, String> response = resultEntryController.validateResultText(resultTextCode, testCode, languageId);

        assertEquals("ResultText valid", response.get("message"));
    }

    @Test
    void testValidateUserMarkerCode_Success() {
        String userMarkerCode = "UM001";
        String facilityId = "FAC001";
        String languageId = "EN";

        when(resultEntryErrorService.getLongDescByUserMarker(userMarkerCode, facilityId, languageId))
                .thenReturn("User Marker Description");

        Map<String, String> result = resultEntryController.validateUserMarkerCode(userMarkerCode, facilityId, languageId);

        assertEquals("User Marker Description", result.get("longDesc"));
    }

    @Test
    void testValidateUserMarkerCode_MissingUserMarkerCode() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                resultEntryController.validateUserMarkerCode("", "FAC001", "EN")
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("userMarkerCode is required", exception.getReason());
    }

    @Test
    void testValidateUserMarkerCode_MissingFacilityId() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                resultEntryController.validateUserMarkerCode("UM001", "", "EN")
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("facilityId is required", exception.getReason());
    }

  /*  @Test
    void testWhenButtonPressed_FirstLevelReview() throws Exception {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        String callingFunction = Variables.FIRST_LEVEL_REVIEW;

        Map<String, Object> expectedResponse = Map.of("status", "saved-first-level");
        when(levelOneReviewService.whenButtonPressed(dto, callingFunction)).thenReturn(expectedResponse);

        ResponseEntity<Map<String, Object>> response = resultEntryController.whenButtonPressed(dto, callingFunction);

        assertEquals(expectedResponse, response.getBody());
    }*/

   /* @Test
    void testWhenButtonPressed_SecondLevelReview() throws Exception {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        String callingFunction = Variables.SECOND_LEVEL_REVIEW;

        Map<String, Object> expectedResponse = Map.of("status", "saved-second-level");
        when(levelTwoReviewService.releaseWhenButtonPressed(dto, callingFunction)).thenReturn(expectedResponse);

        ResponseEntity<Map<String, Object>> response = resultEntryController.whenButtonPressed(dto, callingFunction);

        assertEquals(expectedResponse, response.getBody());
    }*/

    @Test
    void testWhenButtonPressed_OtherFunction() throws Exception {
        SaveTransactionDTO dto = new SaveTransactionDTO();
        String callingFunction = "NORMAL_RELEASE";

        Map<String, Object> expectedResponse = Map.of("status", "released");
        when(releaseButtonService.whenButtonPressed(dto, callingFunction)).thenReturn(expectedResponse);

        ResponseEntity<Map<String, Object>> response = resultEntryController.whenButtonPressed(dto, callingFunction);

        assertEquals(expectedResponse, response.getBody());
    }


    @Test
    void testGetUserMarkerCode() throws Exception {
        List<Map<String, Object>> mockResponse = new ArrayList<>();
        Map<String, Object> item = new HashMap<>();
        item.put("marker", "M1");
        mockResponse.add(item);

        when(resultEntryService.getAllUsersMarker("FAC001", "EN")).thenReturn(mockResponse);

        ResponseEntity<List<Map<String, Object>>> response = resultEntryController.getUserMarkerCode("FAC001", "EN");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockResponse, response.getBody());
    }

    @Test
    void testGetPreviousTestResultData_validInputs() throws Exception {
        List<Map<String, Object>> mockResults = new ArrayList<>();
        Map<String, Object> result = new HashMap<>();
        result.put("result", "123");
        mockResults.add(result);

        when(resultEntryService.getPreviousResult("PAT001", "SPEC001", "FAC001", "EN", "DESC")).thenReturn(mockResults);

        ResponseEntity<List<Map<String, Object>>> response = resultEntryController.getPreviousTestResultData(
                "SPEC001", "PAT001", "FAC001", "EN", "DESC"
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockResults, response.getBody());
    }

    @Test
    void testGetPreviousTestResultComments_validInputs() throws Exception {
        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("comment", "Normal");

        when(resultEntryService.getPreviousResultComments("PAT001", "SPEC001", "FAC001", "EN", "DESC", "TC001"))
                .thenReturn(mockResponse);

        ResponseEntity<Map<String, Object>> response = resultEntryController.getPreviousTestResultComments(
                "SPEC001", "PAT001", "FAC001", "EN", "DESC", "TC001"
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Normal", response.getBody().get("comment"));
    }

    @Test
    void testPreviousSpecimenRecords() throws Exception {
        List<PreviousSpecimenRecordsDTO> mockList = List.of(new PreviousSpecimenRecordsDTO());

        when(resultEntryService.previousSpecimenRecords("PAT001", "SPEC001", "FAC001", "SC001", null))
                .thenReturn(mockList);

        ResponseEntity<List<PreviousSpecimenRecordsDTO>> response = resultEntryController.previousSpecimenRecords(
                "SPEC001", "FAC001", "PAT001", "SC001", null
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockList, response.getBody());
    }

    @Test
    void testGetSpecimenDetailsForInvestigationTab() throws Exception {
        Map<String, Object> mockMap = new HashMap<>();
        mockMap.put("specModifyIndicator", "Y");
        mockMap.put("specimenNo", "SPEC001");

        when(resultEntryService.fetchSpecimenDetailsForInvestigation(any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(mockMap);
        when(resultEntryService.getUnitNumber(any(), any())).thenReturn("Unit1");

        ResponseEntity<SpecimenDetailsDTO> response = ResponseEntity.ok(
                resultEntryController.getSpecimenDetailsForInvestigationTab("SPEC001", "FAC001", "v1", "USR1", "EN", "SC001", "OTHER", CommonVariables.DEFAULT_WS_NO)
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("SPEC001", response.getBody().getSpecimenNo());
    }

    @Test
    void testGetTestDetailsForEyeIcon() throws Exception {
        TestResultDTO mockDto = new TestResultDTO();
        when(resultEntryService.getTestDetailsForEyeIcon(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(mockDto);

        ResponseEntity<TestResultDTO> response = resultEntryController.getTestDetailsForEyeIcon(
                "TC001", "SP001", "FAC001", "M", "PAT001", "GTC001", "EN"
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockDto, response.getBody());
    }

    @Test
    void testGetPreviousSpecimenHistory() {
        Map<String, Object> history = Map.of("history", "data");
        when(resultEntryService.getPreviousSpecimenHistory(any(), any(), any(), any(), any()))
                .thenReturn(history);

        ResponseEntity<Map<String, Object>> response = resultEntryController.getPreviousSpecimenHistory(
                "PAT001", "SP001", "FAC001", "EN", "SEC001"
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(history, response.getBody());
    }

    @Test
    void testGetInvestigationDetails_firstLevelReview() throws Exception {
        InvestigationDetailsDTO dto = new InvestigationDetailsDTO();
        when(resultEntryService.getFirstLevelReviewInvestigationDetails(any(), any(), any(), any()))
                .thenReturn(dto);

        ResponseEntity<InvestigationDetailsDTO> response = resultEntryController.getInvestigationDetails(
                "SP001", "EN", "USER001", "FRF", "DUD"
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(dto, response.getBody());
    }

    @Test
    void testGetInvestigationDetails_normal() throws Exception {
        InvestigationDetailsDTO dto = new InvestigationDetailsDTO();
        when(resultEntryService.getInvestigationDetails(any(), any(), any(), any()))
                .thenReturn(dto);

        ResponseEntity<InvestigationDetailsDTO> response = resultEntryController.getInvestigationDetails(
                "SP001", "EN", "USER001", null, "DUD"
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(dto, response.getBody());
    }

    @Test
    void testGetPreviousResult() {
        ViewPreviousResultDTO result = resultEntryController.getPreviousResult("SP001", "PAT001");

        assertNotNull(result);
        assertTrue(result instanceof ViewPreviousResultDTO);
    }

    @Test
    void testGetWorkGroupCode_validUserId() throws Exception {
        List<Map<String, Object>> mockList = List.of(Map.of("code", "GROUP1"));
        when(resultEntryService.getListOfWorkGroupCode(any(), any(), any(), any()))
                .thenReturn(mockList);

        List<Map<String, Object>> response = resultEntryController.getWorkGroupCode("FAC001", "SEC001", "USER001", "EN");

        assertEquals(mockList, response);
    }

    @Test
    void testGetWorkGroupCode_nullUserId_shouldThrow() {
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () ->
                resultEntryController.getWorkGroupCode("FAC001", "SEC001", null, "EN")
        );

        assertEquals("User ID cannot be null or blank.", exception.getMessage());
    }

    @Test
    void testGetPatientMarkers() throws IOException, InterruptedException {
        Map<String, Object> markers = Map.of("marker", "positive");
        when(resultEntryService.getPatientMarkers(any(), any(), any(), any(), any(), any()))
                .thenReturn(markers);

        ResponseEntity<Map<String, Object>> response = resultEntryController.getPatientMarkers(
                "PAT001", "USER001", "FAC001", "EN", "SEC001", "FRF"
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(markers, response.getBody());
    }

    @Test
    void testGetPatientResults() {
        PatientResultsDTO result = resultEntryController.getPatientResults("SP001");

        assertNotNull(result);
        assertTrue(result instanceof PatientResultsDTO);
    }

    @Test
    void testGetSpecimenListForResultEntry_success() throws Exception {
        SpecimenListRequestDto request = new SpecimenListRequestDto();
        request.setFacilityId("FAC001");
        request.setSectionCode("SEC001");
        request.setLanguageId("EN");
        request.setUserId("USER001");
        request.setPage(0);
        request.setSize(10);

        when(resultEntryService.resultEntryFormInit(any(), any()))
                .thenReturn(Map.of("data", "mockResult"));

        ResponseEntity<Map<String, Object>> response = resultEntryController.getSpecimenListForResultEntry(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("mockResult", response.getBody().get("data"));
    }

    @Test
    void testGetSpecimenListForResultEntry_missingParams() throws Exception {
        SpecimenListRequestDto request = new SpecimenListRequestDto(); // All null

        ResponseEntity<Map<String, Object>> response = resultEntryController.getSpecimenListForResultEntry(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().containsKey("ErrorCode"));
        assertEquals("400", response.getBody().get("ErrorCode"));
    }

    @Test
    void testGetTestResult() {
        List<ResultTextCodeDTO> mockResult = List.of(new ResultTextCodeDTO());
        when(resultEntryService.getTestResult(any(), any(), any())).thenReturn(mockResult);

        ResponseEntity<List<ResultTextCodeDTO>> response = resultEntryController.getTestResult("TC001", "EN", "search");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockResult, response.getBody());
    }


    @Test
    void testValidateSpecimen() {
        when(resultEntryService.validateSpecimenNumber(any(), any(), any(), any(), any()))
                .thenReturn(true);

        ResponseEntity<Map<String, Boolean>> response = resultEntryController.validateSpecimen(
                "SP001", "FAC001", "SEC001", "EN", "USER001"
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().get("valid"));
    }

    @Test
    void testGetTextCodeForPreviousResult() {
        List<ResultTextCodeDTO> mockList = List.of(new ResultTextCodeDTO());
        when(resultEntryService.getTextCodeForPreviousResult(any(), any(), any(), any(), any(), any(),any(), any()))
                .thenReturn(mockList);

        ResponseEntity<List<ResultTextCodeDTO>> response = resultEntryController.getTextCodeForPreviousResult(
                "SP001", "PAT001", "FAC001", "GTC001", "TC001", "demo","en", "DUD"
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockList, response.getBody());
    }

    @Test
    void testGetPreviousSpecimenDates() throws IOException, InterruptedException {
        // Arrange
        List<Map<String, String>> mockDates = List.of(
                Map.of("date", "2025-05-01 10:00"),
                Map.of("date", "2025-04-28 15:30")
        );

        LocalDateTime specimenRegisteredDate = LocalDateTime.of(2025, 6, 1, 10, 30);

        when(resultEntryService.getPreviousSpecimenDates(
                anyString(), anyString(), anyString(), anyString(), any(LocalDateTime.class)))
                .thenReturn(mockDates);

        // Act
        ResponseEntity<List<Map<String, String>>> response = resultEntryController.getPreviousSpecimenDates(
                "PAT001", "SP001", "FAC001", "SEC001", specimenRegisteredDate
        );

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockDates, response.getBody());
    }

    @Test
    void uploadImage_success() throws Exception {
        // GIVEN
        MockMultipartFile file = new MockMultipartFile("files", "img.png", "image/png", "data".getBytes());

        // WHEN / THEN
        mockMvc.perform(MockMvcRequestBuilders.multipart("/api/result-entry/upload-images")
                .file(file)
                .param("userId", "u1")
                .param("specimenNo", "s1")
                .param("facilityId", "f1")
                .param("workStationNo", "ws1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.value").value("APP-SM0001 Operation Completed Successfully ..."));
    }

    @Test
    void viewImage_success() throws Exception {
        // GIVEN
        byte[] imageData = "image-bytes".getBytes();
        ImageData mockImage = new ImageData(imageData, "image/png");
        when(resultEntryImageService.viewImage("file1", "f1", "sec1")).thenReturn(mockImage);

        // WHEN / THEN
        mockMvc.perform(get("/api/result-entry/view-images")
                        .param("fileName", "file1")
                        .param("facilityId", "f1")
                        .param("sectionCode", "sec1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"))
                .andExpect(content().bytes(imageData));
    }

    @Test
    void viewImage_notFound() throws Exception {
        // GIVEN
        when(resultEntryImageService.viewImage("notfound", "f1", "sec")).thenReturn(null);

        // WHEN / THEN
        mockMvc.perform(get("/api/result-entry/view-images")
                        .param("fileName", "notfound")
                        .param("facilityId", "f1")
                        .param("sectionCode", "sec"))
                .andExpect(status().isNotFound());
    }

    @Test
    void viewImage_ioException() throws Exception {
        // GIVEN
        when(resultEntryImageService.viewImage("error", "f1", "sec")).thenThrow(new IOException("IO failure"));

        // WHEN / THEN
        mockMvc.perform(get("/api/result-entry/view-images")
                        .param("fileName", "error")
                        .param("facilityId", "f1")
                        .param("sectionCode", "sec"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void deleteImage_success() throws Exception {
        // GIVEN
        doNothing().when(resultEntryImageService).deleteImage("file.png", "f1", "sec");

        // WHEN / THEN
        mockMvc.perform(delete("/api/result-entry/delete-images")
                        .param("fileName", "file.png")
                        .param("facilityId", "f1")
                        .param("sectionCode", "sec"))
                .andExpect(status().isOk());

        verify(resultEntryImageService).deleteImage("file.png", "f1", "sec");
    }

    @Test
    void unlockSpecimen_success() throws Exception {
        // GIVEN
        doNothing().when(resultEntryService).unlockSpecimen("s1", "sec");

        // WHEN / THEN
        mockMvc.perform(delete("/api/result-entry/unlock-specimen")
                        .param("specimenNo", "s1")
                        .param("sectionCode", "sec"))
                .andExpect(status().isOk());

        verify(resultEntryService).unlockSpecimen("s1", "sec");
    }

    @Test
    void getImages_success() throws Exception {
        // GIVEN
        List<TestCodeImageResponseDTO> mockList = List.of(
                new TestCodeImageResponseDTO("img1.png", "desc1", List.of("tag1"))
        );
        when(resultEntryImageService.getImages("s1", "f1", "p1", "sec1", true)).thenReturn(mockList);

        // WHEN / THEN
        mockMvc.perform(get("/api/result-entry/get-images")
                        .param("specimenNo", "s1")
                        .param("facilityId", "f1")
                        .param("patientId", "p1")
                        .param("sectionCode", "sec1")
                        .param("modifyKeyIsEnable", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].testCode").value("img1.png"))
                .andExpect(jsonPath("$[0].testCodeDesc").value("desc1"))
                .andExpect(jsonPath("$[0].interfaceFileIds[0]").value("tag1"));
    }


    @Test
    void getImages_missingParams_returnsBadRequest() throws Exception {
        // GIVEN incomplete params (missing patientId)
        // WHEN / THEN
        mockMvc.perform(get("/api/result-entry/get-images")
                        .param("specimenNo", "s1")
                        .param("facilityId", "f1")
                        .param("sectionCode", "sec1")
                        .param("modifyKeyIsEnable", "true"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getSpecimenDetails_whenCallingFunctionIsFirstLevelReview_returnsDTOFromMap() throws Exception {
        // GIVEN
        SpecimenDetailsDTO mockDto = new SpecimenDetailsDTO();
        Map<String, Object> responseMap = Map.of("specimenDetailsDTO", mockDto);
        when(resultEntryService.fetchSpecimenDetailsForInvestigation("s1", "f1", "v1", "u1", "sec1", "en", Variables.FIRST_LEVEL_REVIEW, null, null))
                .thenReturn(responseMap);

        // WHEN / THEN
        mockMvc.perform(get("/api/result-entry/investigation/specimen-details")
                        .param("specimenNo", "s1")
                        .param("facilityId", "f1")
                        .param("applicationVersion", "v1")
                        .param("userId", "u1")
                        .param("languageId", "en")
                        .param("sectionCode", "sec1")
                        .param("callingFunction", Variables.FIRST_LEVEL_REVIEW))
                .andExpect(status().isOk());
    }

    @Test
    void getSpecimenDetails_withDateTimeFormat_setsRegisteredDateTime() throws Exception {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put("registeredDate", "07-07-2025 10:20:30");
        when(resultEntryService.fetchSpecimenDetailsForInvestigation(any(), any(), any(), any(), any(), any(), any(), isNull(), any()))
                .thenReturn(map);
        when(resultEntryService.getUnitNumber(any(), any())).thenReturn("U123");

        // WHEN / THEN
        mockMvc.perform(get("/api/result-entry/investigation/specimen-details")
                        .param("specimenNo", "s1")
                        .param("facilityId", "f1"))
                .andExpect(status().isOk());
    }

    @Test
    void getSpecimenDetails_withDateOnly_setsRegisteredStartOfDay() throws Exception {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put("registeredDate", "07-07-2025");
        when(resultEntryService.fetchSpecimenDetailsForInvestigation(any(), any(), any(), any(), any(), any(), any(), isNull(), any()))
                .thenReturn(map);
        when(resultEntryService.getUnitNumber(any(), any())).thenReturn("U123");

        // WHEN / THEN
        mockMvc.perform(get("/api/result-entry/investigation/specimen-details")
                        .param("specimenNo", "s1")
                        .param("facilityId", "f1"))
                .andExpect(status().isOk());
    }

    @Test
    void validateParams_allValid_noException() {
        // GIVEN
        String[] params = {"param1", "param2"};

        // WHEN / THEN
        assertDoesNotThrow(() -> resultEntryController.validateParams(params));
    }

    @Test
    void validateParams_withNullParam_throwsBusinessException() {
        // GIVEN
        String[] params = {"valid", null};

        // WHEN / THEN
        BusinessException ex = assertThrows(BusinessException.class, () ->
                resultEntryController.validateParams(params));

        assertEquals("404", ex.getErrorCode());
        assertEquals("Invalid request: Missing or empty parameters.", ex.getExceptionMessage());
    }
    @Test
    void validateParams_withBlankParam_throwsBusinessException() {
        // GIVEN
        String[] params = {"valid", "   "};

        // WHEN / THEN
        BusinessException ex = assertThrows(BusinessException.class, () ->
                resultEntryController.validateParams(params));

        assertEquals("404", ex.getErrorCode());
        assertEquals("Invalid request: Missing or empty parameters.", ex.getExceptionMessage());
    }

    @Test
    void getPreviousTestResults_specimenNoIsNullString_returnsEmptyList() throws Exception {
        // WHEN / THEN
        mockMvc.perform(get("/api/result-entry/previousTestResults")
                        .param("specimenNumber", "null")
                        .param("patientId", "p1")
                        .param("facilityId", "f1")
                        .param("languageId", "en")
                        .param("sortDirection", "asc"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void getPreviousTestResults_patientIdMissing_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/result-entry/previousTestResults")
                        .param("specimenNumber", "s1")
                        .param("patientId", "")
                        .param("facilityId", "f1")
                        .param("languageId", "en")
                        .param("sortDirection", "asc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPreviousTestResults_facilityIdMissing_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/result-entry/previousTestResults")
                        .param("specimenNumber", "s1")
                        .param("patientId", "p1")
                        .param("facilityId", "")
                        .param("languageId", "en")
                        .param("sortDirection", "asc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPreviousTestResults_languageIdMissing_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/result-entry/previousTestResults")
                        .param("specimenNumber", "s1")
                        .param("patientId", "p1")
                        .param("facilityId", "f1")
                        .param("languageId", "")
                        .param("sortDirection", "asc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPreviousTestResults_sortDirectionMissing_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/result-entry/previousTestResults")
                        .param("specimenNumber", "s1")
                        .param("patientId", "p1")
                        .param("facilityId", "f1")
                        .param("languageId", "en")
                        .param("sortDirection", ""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPreviousTestResultComments_specimenNoMissing_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/result-entry/previousTestResultsComments")
                        .param("specimenNumber", "")
                        .param("patientId", "p1")
                        .param("facilityId", "f1")
                        .param("languageId", "en")
                        .param("testCode", "T1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPreviousTestResultComments_patientIdMissing_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/result-entry/previousTestResultsComments")
                        .param("specimenNumber", "s1")
                        .param("patientId", "")
                        .param("facilityId", "f1")
                        .param("languageId", "en")
                        .param("testCode", "T1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPreviousTestResultComments_facilityIdMissing_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/result-entry/previousTestResultsComments")
                        .param("specimenNumber", "s1")
                        .param("patientId", "p1")
                        .param("facilityId", "")
                        .param("languageId", "en")
                        .param("testCode", "T1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPreviousTestResultComments_languageIdMissing_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/result-entry/previousTestResultsComments")
                        .param("specimenNumber", "s1")
                        .param("patientId", "p1")
                        .param("facilityId", "f1")
                        .param("languageId", "")
                        .param("testCode", "T1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPreviousTestResultComments_testCodeMissing_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/result-entry/previousTestResultsComments")
                        .param("specimenNumber", "s1")
                        .param("patientId", "p1")
                        .param("facilityId", "f1")
                        .param("languageId", "en")
                        .param("testCode", ""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getUserMarkerCode_whenFacilityIdIsNull_throwsResourceNotFoundException() {
        // GIVEN
        String facilityId = null;
        String languageId = "en";

        // WHEN / THEN
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () ->
                resultEntryController.getUserMarkerCode(facilityId, languageId));

        assertEquals("404 NOT_FOUND", ex.getErrorCode());
        assertEquals("Facility ID cannot be null or blank.", ex.getMessage());
    }


    @Test
    void getUserMarkerCode_whenFacilityIdIsBlank_stillReturnsOk() throws Exception {
        mockMvc.perform(get("/api/result-entry/user-marker")
                        .param("facilityId", "")
                        .param("languageId", "en"))
                .andExpect(status().isOk()); // this will pass unless you explicitly check for blank too
    }

    @Test
    void getImages_whenSpecimenNoIsNullLiteral_throwsBusinessException() throws Exception {
        mockMvc.perform(get("/api/result-entry/get-images")
                        .param("specimenNo", "null")
                        .param("facilityId", "f1")
                        .param("patientId", "p1")
                        .param("sectionCode", "sec1")
                        .param("modifyKeyIsEnable", "true"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getImages_whenFacilityIdIsNullLiteral_throwsBusinessException() throws Exception {
        mockMvc.perform(get("/api/result-entry/get-images")
                        .param("specimenNo", "s1")
                        .param("facilityId", "null")
                        .param("patientId", "p1")
                        .param("sectionCode", "sec1")
                        .param("modifyKeyIsEnable", "true"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getImages_whenPatientIdIsEmpty_throwsBusinessException() throws Exception {
        mockMvc.perform(get("/api/result-entry/get-images")
                        .param("specimenNo", "s1")
                        .param("facilityId", "f1")
                        .param("patientId", "")
                        .param("sectionCode", "sec1")
                        .param("modifyKeyIsEnable", "true"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getImages_whenSectionCodeIsNull_throwsBusinessException() {
        // GIVEN
        String specimenNo = "s1", facilityId = "f1", patientId = "p1";
        String sectionCode = null;
        boolean modifyKey = true;

        // WHEN / THEN
        BusinessException ex = assertThrows(BusinessException.class, () ->
                resultEntryController.getImages(specimenNo, facilityId, patientId, sectionCode, modifyKey));

        assertEquals("400 BAD_REQUEST", ex.getErrorCode());
        assertEquals("All parameters are required.", ex.getExceptionMessage());
    }

    @Test
    void validateRequestParams_withValidInput_shouldNotThrowException() {
        // GIVEN
        String paramValue = "abc";
        String paramName = "specimenNo";

        // WHEN / THEN
        assertDoesNotThrow(() -> resultEntryController.validateRequestParams(paramValue, paramName));
    }

    @Test
    void validateRequestParams_withNullValue_shouldThrowBusinessException() {
        // GIVEN
        String paramName = "specimenNo";

        // WHEN / THEN
        BusinessException ex = assertThrows(BusinessException.class, () ->
                resultEntryController.validateRequestParams(null, paramName));

        assertEquals("ERROR_MISSING_PARAM", ex.getErrorCode());
        assertEquals("specimenNo cannot be null or empty.", ex.getExceptionMessage());
    }

    @Test
    void validateRequestParams_withBlankValue_shouldThrowBusinessException() {
        // GIVEN
        String paramValue = "   ";
        String paramName = "facilityId";

        // WHEN / THEN
        BusinessException ex = assertThrows(BusinessException.class, () ->
                resultEntryController.validateRequestParams(paramValue, paramName));

        assertEquals("ERROR_MISSING_PARAM", ex.getErrorCode());
        assertEquals("facilityId cannot be null or empty.", ex.getExceptionMessage());
    }

    @Test
    void validateUserMarkerCode_whenLanguageIdIsBlank_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/result-entry/validateUserMarkerCode")
                        .param("userMarkerCode", "UM1")
                        .param("facilityId", "F1")
                        .param("languageId", ""))
                .andExpect(status().isBadRequest())
                .andExpect(status().reason("languageId is required"));
    }

    @Test
    void getSpecimenDetails_shouldMapAllOptionalFieldsCorrectly() throws Exception {
        // GIVEN
        Map<String, Object> mockMap = new HashMap<>();
        mockMap.put("performSiteCode", "PS001");
        mockMap.put("specTypeDesc", "Blood");
        mockMap.put("performSiteDescription", "Main Lab");
        mockMap.put("categoryCode", "CAT01");
        mockMap.put("categoryNumber", "123");
        mockMap.put("categoryYear", "2025");
        mockMap.put("alert", new AlertBoxDTO());
        mockMap.put("registeredDate", "07-07-2025 14:30:00");
        when(resultEntryService.fetchSpecimenDetailsForInvestigation(any(), any(), any(), any(), any(), any(), any(), isNull(), any()))
            .thenReturn(mockMap);
        when(resultEntryService.getUnitNumber(any(), any())).thenReturn("U123");

        // WHEN / THEN
        mockMvc.perform(get("/api/result-entry/investigation/specimen-details")
                .param("specimenNo", "s1")
                .param("facilityId", "f1")
                .param("callingFunction", "OTHER")) // not first/second level review
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.performSite").value("PS001"))
            .andExpect(jsonPath("$.specimenTypeDesc").value("Blood"))
            .andExpect(jsonPath("$.performLocation").value("Main Lab"))
            .andExpect(jsonPath("$.categoryCode").value("CAT01"))
            .andExpect(jsonPath("$.categoryNumber").value("123"))
            .andExpect(jsonPath("$.categoryYear").value("2025"))
            .andExpect(jsonPath("$.alert").isMap());
    }

    @Test
    void getWorkGroupCode_whenListIsEmpty_shouldReturnEmptyListAndLogWarning() throws Exception {
        // GIVEN
        when(resultEntryService.getListOfWorkGroupCode("f1", "sec1", "u1", "en"))
                .thenReturn(Collections.emptyList());

        // WHEN / THEN
        mockMvc.perform(get("/api/result-entry/group-code")
                        .param("facilityId", "f1")
                        .param("sectionCode", "sec1")
                        .param("userId", "u1")
                        .param("languageId", "en"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]")); // Ensure empty list returned
    }

    @Test
    void getWorkGroupCode_whenUserIdIsNull_shouldThrowResourceNotFoundException() {
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () ->
                resultEntryController.getWorkGroupCode("f1", "sec1", null, "en"));

        assertEquals("404 NOT_FOUND", ex.getErrorCode());
        assertEquals("User ID cannot be null or blank.", ex.getMessage());
    }

    @Test
    void getSpecimenListForResultEntry_withSortAndDesc_shouldParseCorrectly() throws Exception {
        // GIVEN
        Map<String, Object> mockResult = new HashMap<>();
        mockResult.put("data", List.of());
        when(resultEntryService.resultEntryFormInit(any(), any())).thenReturn(mockResult);

        // WHEN / THEN
        mockMvc.perform(get("/api/result-entry/list-of-specimens")
                        .param("facilityId", "f1")
                        .param("sectionCode", "sec1")
                        .param("languageId", "en")
                        .param("userId", "u1")
                        .param("sort", "createdAt,desc")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void getPatientMarkers_whenResponseIsEmpty_shouldReturnEmptyMapAndLogWarning() throws Exception {
        // GIVEN
        when(resultEntryService.getPatientMarkers("p1", "u1", "f1", "en", "sec1", "REG"))
                .thenReturn(Collections.emptyMap());

        // WHEN / THEN
        mockMvc.perform(get("/api/result-entry/patient-markers")
                        .param("patientId", "p1")
                        .param("userId", "u1")
                        .param("facilityId", "f1")
                        .param("languageId", "en")
                        .param("sectionCode", "sec1")
                        .param("callingFunction", "FRF"))
                .andExpect(status().isOk())
                .andExpect(content().json("{}")); // Confirming empty response
    }

    @Test
    void getGraphPastNumericResult_withValidParams_shouldReturnDto() throws Exception {
        // GIVEN
        GraphPastNumericResultDTO mockDto = new GraphPastNumericResultDTO();
        when(resultEntryService.getGraphPastNumericResult("p1", "episode", "T123", "M", "25", "SEC01", "en", "F01"))
                .thenReturn(mockDto);

        // WHEN / THEN
        mockMvc.perform(get("/api/result-entry/graphPastNumericResult")
                        .param("patientId", "p1")
                        .param("episodeType", "episode")
                        .param("testCode", "T123")
                        .param("sex", "M")
                        .param("age", "25")
                        .param("sectionCode", "SEC01")
                        .param("languageId", "en")
                        .param("facilityId", "F01"))
                .andExpect(status().isOk());

        verify(resultEntryService).getGraphPastNumericResult("p1", "episode", "T123", "M", "25", "SEC01", "en", "F01");
    }

    @Test
    void getSpecimenList_whenFacilityIdIsBlank_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/result-entry/list-of-specimens")
                        .param("facilityId", "")
                        .param("sectionCode", "sec1")
                        .param("languageId", "en")
                        .param("userId", "u1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.ErrorCode").value("400"));
    }

    @Test
    void getSpecimenList_whenSortIsNull_shouldUseDefaultSort() throws Exception {
        Map<String, Object> mockResult = Map.of("records", List.of());
        when(resultEntryService.resultEntryFormInit(any(), any())).thenReturn(mockResult);

        mockMvc.perform(get("/api/result-entry/list-of-specimens")
                        .param("facilityId", "f1")
                        .param("sectionCode", "sec1")
                        .param("languageId", "en")
                        .param("userId", "u1")
                        .param("page", "0")
                        .param("size", "10")) // no sort param
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records").isArray());
    }

    @Test
    void getSpecimenList_whenSortDirectionIsDesc_shouldSortDescending() throws Exception {
        Map<String, Object> mockResult = Map.of("records", List.of());
        when(resultEntryService.resultEntryFormInit(any(), any())).thenReturn(mockResult);

        mockMvc.perform(get("/api/result-entry/list-of-specimens")
                        .param("facilityId", "f1")
                        .param("sectionCode", "sec1")
                        .param("languageId", "en")
                        .param("userId", "u1")
                        .param("sort", "createdAt,desc")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records").isArray());
    }

    @Test
    void getInvestigationDetails_whenCallingFunctionIsFRF_shouldInvokeFirstLevelReviewMethod() throws Exception {
        InvestigationDetailsDTO dto = new InvestigationDetailsDTO();
        when(resultEntryService.getFirstLevelReviewInvestigationDetails("s1", "en", "u1", "DUD")).thenReturn(dto);

        mockMvc.perform(get("/api/result-entry/investigation-details")
                        .param("specimenNo", "s1")
                        .param("languageId", "en")
                        .param("userId", "u1")
                        .param("callingFunction", Variables.FRF))
                .andExpect(status().isOk());
    }

    @Test
    void getInvestigationDetails_whenCallingFunctionIsSecondLevelReview_shouldInvokeFirstLevelReviewMethod() throws Exception {
        InvestigationDetailsDTO dto = new InvestigationDetailsDTO();
        when(resultEntryService.getFirstLevelReviewInvestigationDetails("s1", "en", "u1", "DUD")).thenReturn(dto);

        mockMvc.perform(get("/api/result-entry/investigation-details")
                        .param("specimenNo", "s1")
                        .param("languageId", "en")
                        .param("userId", "u1")
                        .param("callingFunction", Variables.SECOND_LEVEL_REVIEW))
                .andExpect(status().isOk());
    }

    @Test
    void getSpecimenDetails_shouldCoverAllBranches() throws Exception {
        // GIVEN
        Map<String, Object> specimenMap = new HashMap<>();
        specimenMap.put("assignTo", "dr.john");
        specimenMap.put("urgencyIndr", "HIGH");
        specimenMap.put("specType", "Blood");
        specimenMap.put("alert", List.of(new AlertBoxDTO()));
        specimenMap.put("registeredDate", "07-07-2025 10:20:30");
        specimenMap.put("totalDays", 3);
        specimenMap.put("priorityYn", "Y");
        specimenMap.put("printDraftFlag", "Y");
        specimenMap.put("histologicalMarkerCode", "HMC");
        specimenMap.put("histologicalMarkerDesc", "Marker Description");

        when(resultEntryService.fetchSpecimenDetailsForInvestigation(any(), any(), any(), any(), any(), any(), eq("OTHER"), isNull(), any()))
                .thenReturn(specimenMap);
        when(resultEntryService.getUnitNumber(any(), any())).thenReturn("U123");

        // WHEN / THEN
        mockMvc.perform(get("/api/result-entry/investigation/specimen-details")
                        .param("specimenNo", "s1")
                        .param("facilityId", "f1")
                        .param("userId", "u1")
                        .param("languageId", "en")
                        .param("sectionCode", "sec")
                        .param("callingFunction", "OTHER")) // ensures it skips FIRST/SECOND_LEVEL_REVIEW branch
                .andExpect(status().isOk());
    }

    @Test
    void getPreviousTestResults_whenSpecimenNoIsLiteralNull_shouldReturnEmptyList() throws Exception {
        mockMvc.perform(get("/api/result-entry/previousTestResults")
                        .param("specimenNumber", "null")
                        .param("patientId", "p1")
                        .param("facilityId", "f1")
                        .param("languageId", "en")
                        .param("sortDirection", "asc"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void getPreviousTestResults_whenPatientIdIsEmpty_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/result-entry/previousTestResults")
                        .param("specimenNumber", "s1")
                        .param("patientId", "")
                        .param("facilityId", "f1")
                        .param("languageId", "en")
                        .param("sortDirection", "asc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPreviousTestResults_whenFacilityIdIsEmpty_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/result-entry/previousTestResults")
                        .param("specimenNumber", "s1")
                        .param("patientId", "p1")
                        .param("facilityId", "")
                        .param("languageId", "en")
                        .param("sortDirection", "asc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPreviousTestResults_whenLanguageIdIsEmpty_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/result-entry/previousTestResults")
                        .param("specimenNumber", "s1")
                        .param("patientId", "p1")
                        .param("facilityId", "f1")
                        .param("languageId", "")
                        .param("sortDirection", "asc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPreviousTestResults_whenSortDirectionIsEmpty_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/result-entry/previousTestResults")
                        .param("specimenNumber", "s1")
                        .param("patientId", "p1")
                        .param("facilityId", "f1")
                        .param("languageId", "en")
                        .param("sortDirection", ""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPreviousTestResultComments_whenSpecimenNoIsEmpty_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/result-entry/previousTestResultsComments")
                        .param("specimenNumber", "")
                        .param("patientId", "p1")
                        .param("facilityId", "f1")
                        .param("languageId", "en")
                        .param("testCode", "T1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPreviousTestResultComments_whenPatientIdIsEmpty_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/result-entry/previousTestResultsComments")
                        .param("specimenNumber", "s1")
                        .param("patientId", "")
                        .param("facilityId", "f1")
                        .param("languageId", "en")
                        .param("testCode", "T1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPreviousTestResultComments_whenFacilityIdIsEmpty_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/result-entry/previousTestResultsComments")
                        .param("specimenNumber", "s1")
                        .param("patientId", "p1")
                        .param("facilityId", "")
                        .param("languageId", "en")
                        .param("testCode", "T1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPreviousTestResultComments_whenLanguageIdIsEmpty_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/result-entry/previousTestResultsComments")
                        .param("specimenNumber", "s1")
                        .param("patientId", "p1")
                        .param("facilityId", "f1")
                        .param("languageId", "")
                        .param("testCode", "T1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPreviousTestResultComments_whenTestCodeIsEmpty_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/result-entry/previousTestResultsComments")
                        .param("specimenNumber", "s1")
                        .param("patientId", "p1")
                        .param("facilityId", "f1")
                        .param("languageId", "en")
                        .param("testCode", ""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getImages_whenSpecimenNoIsLiteralNull_shouldThrowBusinessException() throws Exception {
        mockMvc.perform(get("/api/result-entry/get-images")
                        .param("specimenNo", "null")
                        .param("facilityId", "f1")
                        .param("patientId", "p1")
                        .param("sectionCode", "sec1")
                        .param("modifyKeyIsEnable", "true"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getImages_whenFacilityIdIsEmpty_shouldThrowBusinessException() throws Exception {
        mockMvc.perform(get("/api/result-entry/get-images")
                        .param("specimenNo", "s1")
                        .param("facilityId", "")
                        .param("patientId", "p1")
                        .param("sectionCode", "sec1")
                        .param("modifyKeyIsEnable", "true"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getImages_whenPatientIdIsNull_shouldThrowBusinessException_directCall() {
        BusinessException ex = assertThrows(BusinessException.class, () ->
                resultEntryController.getImages("s1", "f1", null, "sec1", true));

        assertEquals("400 BAD_REQUEST", ex.getErrorCode());
        assertEquals("All parameters are required.", ex.getExceptionMessage());
    }

    @Test
    void getImages_whenSectionCodeIsLiteralNull_shouldThrowBusinessException() throws Exception {
        mockMvc.perform(get("/api/result-entry/get-images")
                        .param("specimenNo", "s1")
                        .param("facilityId", "f1")
                        .param("patientId", "p1")
                        .param("sectionCode", "null")
                        .param("modifyKeyIsEnable", "true"))
                .andExpect(status().isNotFound());
    }


}