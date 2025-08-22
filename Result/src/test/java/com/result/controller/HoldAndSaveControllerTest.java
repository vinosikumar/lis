package com.result.controller;

import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.dto.*;
import com.result.exception.BusinessException;
import com.result.exception.GlobalExceptionHandler;
import com.result.exception.ResourceNotFoundException;
import com.result.service.HoldAndSaveService;
import com.result.service.LevelOneReviewService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ContextConfiguration(classes = {HoldAndSaveController.class, GlobalExceptionHandler.class})
@DisabledInAotMode
@ExtendWith(SpringExtension.class)
class HoldAndSaveControllerTest {
    @Autowired
    private GlobalExceptionHandler globalExceptionHandler;

    @Autowired
    private HoldAndSaveController holdAndSaveController;

    @MockBean
    private HoldAndSaveService holdAndSaveService;

    @MockBean
    private LevelOneReviewService levelOneReviewService;

    /**
     * Test {@link HoldAndSaveController#setHoldTabForSpecimen(HoldTabRequestDTO, String)}.
     * <p>
     * Method under test: {@link HoldAndSaveController#setHoldTabForSpecimen(HoldTabRequestDTO, String)}
     */
    @Test
    @DisplayName("Test setHoldTabForSpecimen(HoldTabRequestDTO, String)")
    @Tag("MaintainedByDiffblue")
    void testSetHoldTabForSpecimen() throws Exception {
        // Arrange
        when(holdAndSaveService.getHoldTheSpecimen(Mockito.<HoldTabRequestDTO>any(), Mockito.<String>any()))
                .thenThrow(new ResourceNotFoundException("An error occurred", "An error occurred"));

        HoldTabRequestDTO holdTabRequestDTO = new HoldTabRequestDTO();
        holdTabRequestDTO.setAddedAtWsId("42");
        holdTabRequestDTO.setBillYn("Bill Yn");
        holdTabRequestDTO.setCallingForm("Calling Form");
        holdTabRequestDTO.setCallingFunction("Calling Function");
        holdTabRequestDTO.setComments(new ArrayList<>());
        holdTabRequestDTO.setEpisodeType("Episode Type");
        holdTabRequestDTO.setFacilityId("42");
        holdTabRequestDTO.setFunctionId("42");
        holdTabRequestDTO.setHistologicalMarkerCode("Histological Marker Code");
        holdTabRequestDTO.setHistologicalMarkerDesc("Histological Marker Desc");
        holdTabRequestDTO.setImageDate("2020-03-01");
        holdTabRequestDTO.setInhibitResponse("Inhibit Response");
        holdTabRequestDTO.setInvestigationDetailsList(new ArrayList<>());
        holdTabRequestDTO.setLanguageId("en");
        holdTabRequestDTO.setLockedBy("Locked By");
        holdTabRequestDTO.setModifyAbnormalResultYn("Modify Abnormal Result Yn");
        holdTabRequestDTO.setNotifyRecords(new ArrayList<>());
        holdTabRequestDTO.setPBlInstalled("P Bl Installed");
        holdTabRequestDTO.setPatientId("42");
        holdTabRequestDTO.setPerformSiteCode("Perform Site Code");
        holdTabRequestDTO.setPrioritySpecimen(true);
        holdTabRequestDTO.setRemarkCode("Remark Code");
        holdTabRequestDTO.setRemarkText("Remark Text");
        holdTabRequestDTO.setSectionCode("Section Code");
        holdTabRequestDTO.setSourceCode("Source Code");
        holdTabRequestDTO.setSourceType("Source Type");
        holdTabRequestDTO.setSpecimenNo("Specimen No");
        holdTabRequestDTO.setUser("User");
        holdTabRequestDTO.setVersion("1.0.2");
        holdTabRequestDTO.setWorkCount("3");
        holdTabRequestDTO.setWorkGroupCode("Work Group Code");
        String content = (new ObjectMapper()).writeValueAsString(holdTabRequestDTO);
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/result-hold-save/specimen-hold")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content);

        // Act and Assert
        MockMvcBuilders.standaloneSetup(holdAndSaveController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"An error occurred\",\"message\":\"An error occurred\"}"));
    }

    /**
     * Test {@link HoldAndSaveController#setHoldTabForSpecimen(HoldTabRequestDTO, String)}.
     * <ul>
     *   <li>Given {@code null}.</li>
     *   <li>When {@link HoldTabRequestDTO#HoldTabRequestDTO()} SpecimenNo is {@code null}.</li>
     * </ul>
     * <p>
     * Method under test: {@link HoldAndSaveController#setHoldTabForSpecimen(HoldTabRequestDTO, String)}
     */
    @Test
    @DisplayName("Test setHoldTabForSpecimen(HoldTabRequestDTO, String); given 'null'; when HoldTabRequestDTO() SpecimenNo is 'null'")
    @Tag("MaintainedByDiffblue")
    void testSetHoldTabForSpecimen_givenNull_whenHoldTabRequestDTOSpecimenNoIsNull() throws Exception {
        // Arrange
        when(holdAndSaveService.getHoldTheSpecimen(Mockito.<HoldTabRequestDTO>any(), Mockito.<String>any()))
                .thenReturn(new HoldTabResponseDTO());

        HoldTabRequestDTO holdTabRequestDTO = new HoldTabRequestDTO();
        holdTabRequestDTO.setAddedAtWsId("42");
        holdTabRequestDTO.setBillYn("Bill Yn");
        holdTabRequestDTO.setCallingForm("Calling Form");
        holdTabRequestDTO.setCallingFunction("Calling Function");
        holdTabRequestDTO.setComments(new ArrayList<>());
        holdTabRequestDTO.setEpisodeType("Episode Type");
        holdTabRequestDTO.setFacilityId("42");
        holdTabRequestDTO.setFunctionId("42");
        holdTabRequestDTO.setHistologicalMarkerCode("Histological Marker Code");
        holdTabRequestDTO.setHistologicalMarkerDesc("Histological Marker Desc");
        holdTabRequestDTO.setImageDate("2020-03-01");
        holdTabRequestDTO.setInhibitResponse("Inhibit Response");
        holdTabRequestDTO.setInvestigationDetailsList(new ArrayList<>());
        holdTabRequestDTO.setLanguageId("en");
        holdTabRequestDTO.setLockedBy("Locked By");
        holdTabRequestDTO.setModifyAbnormalResultYn("Modify Abnormal Result Yn");
        holdTabRequestDTO.setNotifyRecords(new ArrayList<>());
        holdTabRequestDTO.setPBlInstalled("P Bl Installed");
        holdTabRequestDTO.setPatientId("42");
        holdTabRequestDTO.setPerformSiteCode("Perform Site Code");
        holdTabRequestDTO.setPrioritySpecimen(true);
        holdTabRequestDTO.setRemarkCode("Remark Code");
        holdTabRequestDTO.setRemarkText("Remark Text");
        holdTabRequestDTO.setSectionCode("Section Code");
        holdTabRequestDTO.setSourceCode("Source Code");
        holdTabRequestDTO.setSourceType("Source Type");
        holdTabRequestDTO.setSpecimenNo(null);
        holdTabRequestDTO.setUser("User");
        holdTabRequestDTO.setVersion("1.0.2");
        holdTabRequestDTO.setWorkCount("3");
        holdTabRequestDTO.setWorkGroupCode("Work Group Code");
        String content = (new ObjectMapper()).writeValueAsString(holdTabRequestDTO);
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/result-hold-save/specimen-hold")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content);

        // Act and Assert
        MockMvcBuilders.standaloneSetup(holdAndSaveController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"404 NOT_FOUND\",\"message\":\"Specimen Number cannot be null or blank.\"}"));
    }

    /**
     * Test {@link HoldAndSaveController#setHoldTabForSpecimen(HoldTabRequestDTO, String)}.
     * <ul>
     *   <li>Given empty string.</li>
     * </ul>
     * <p>
     * Method under test: {@link HoldAndSaveController#setHoldTabForSpecimen(HoldTabRequestDTO, String)}
     */
    @Test
    @DisplayName("Test setHoldTabForSpecimen(HoldTabRequestDTO, String); given empty string")
    @Tag("MaintainedByDiffblue")
    void testSetHoldTabForSpecimen_givenEmptyString() throws Exception {
        // Arrange
        when(holdAndSaveService.getHoldTheSpecimen(Mockito.<HoldTabRequestDTO>any(), Mockito.<String>any()))
                .thenReturn(new HoldTabResponseDTO());

        HoldTabRequestDTO holdTabRequestDTO = new HoldTabRequestDTO();
        holdTabRequestDTO.setAddedAtWsId("42");
        holdTabRequestDTO.setBillYn("Bill Yn");
        holdTabRequestDTO.setCallingForm("Calling Form");
        holdTabRequestDTO.setCallingFunction("Calling Function");
        holdTabRequestDTO.setComments(new ArrayList<>());
        holdTabRequestDTO.setEpisodeType("Episode Type");
        holdTabRequestDTO.setFacilityId("42");
        holdTabRequestDTO.setFunctionId("42");
        holdTabRequestDTO.setHistologicalMarkerCode("Histological Marker Code");
        holdTabRequestDTO.setHistologicalMarkerDesc("Histological Marker Desc");
        holdTabRequestDTO.setImageDate("2020-03-01");
        holdTabRequestDTO.setInhibitResponse("Inhibit Response");
        holdTabRequestDTO.setInvestigationDetailsList(new ArrayList<>());
        holdTabRequestDTO.setLanguageId("en");
        holdTabRequestDTO.setLockedBy("Locked By");
        holdTabRequestDTO.setModifyAbnormalResultYn("Modify Abnormal Result Yn");
        holdTabRequestDTO.setNotifyRecords(new ArrayList<>());
        holdTabRequestDTO.setPBlInstalled("P Bl Installed");
        holdTabRequestDTO.setPatientId("42");
        holdTabRequestDTO.setPerformSiteCode("Perform Site Code");
        holdTabRequestDTO.setPrioritySpecimen(true);
        holdTabRequestDTO.setRemarkCode("Remark Code");
        holdTabRequestDTO.setRemarkText("Remark Text");
        holdTabRequestDTO.setSectionCode("Section Code");
        holdTabRequestDTO.setSourceCode("Source Code");
        holdTabRequestDTO.setSourceType("Source Type");
        holdTabRequestDTO.setSpecimenNo("");
        holdTabRequestDTO.setUser("User");
        holdTabRequestDTO.setVersion("1.0.2");
        holdTabRequestDTO.setWorkCount("3");
        holdTabRequestDTO.setWorkGroupCode("Work Group Code");
        String content = (new ObjectMapper()).writeValueAsString(holdTabRequestDTO);
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/result-hold-save/specimen-hold")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content);

        // Act and Assert
        MockMvcBuilders.standaloneSetup(holdAndSaveController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"404 NOT_FOUND\",\"message\":\"Specimen Number cannot be null or blank.\"}"));
    }

    /**
     * Test {@link HoldAndSaveController#setHoldTabForSpecimen(HoldTabRequestDTO, String)}.
     * <ul>
     *   <li>Given {@code Specimen No}.</li>
     *   <li>Then status {@link StatusResultMatchers#isOk()}.</li>
     * </ul>
     * <p>
     * Method under test: {@link HoldAndSaveController#setHoldTabForSpecimen(HoldTabRequestDTO, String)}
     */
    @Test
    @DisplayName("Test setHoldTabForSpecimen(HoldTabRequestDTO, String); given 'Specimen No'; then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testSetHoldTabForSpecimen_givenSpecimenNo_thenStatusIsOk() throws Exception {
        // Arrange
        when(holdAndSaveService.getHoldTheSpecimen(Mockito.<HoldTabRequestDTO>any(), Mockito.<String>any()))
                .thenReturn(new HoldTabResponseDTO());

        HoldTabRequestDTO holdTabRequestDTO = new HoldTabRequestDTO();
        holdTabRequestDTO.setAddedAtWsId("42");
        holdTabRequestDTO.setBillYn("Bill Yn");
        holdTabRequestDTO.setCallingForm("Calling Form");
        holdTabRequestDTO.setCallingFunction("Calling Function");
        holdTabRequestDTO.setComments(new ArrayList<>());
        holdTabRequestDTO.setEpisodeType("Episode Type");
        holdTabRequestDTO.setFacilityId("42");
        holdTabRequestDTO.setFunctionId("42");
        holdTabRequestDTO.setHistologicalMarkerCode("Histological Marker Code");
        holdTabRequestDTO.setHistologicalMarkerDesc("Histological Marker Desc");
        holdTabRequestDTO.setImageDate("2020-03-01");
        holdTabRequestDTO.setInhibitResponse("Inhibit Response");
        holdTabRequestDTO.setInvestigationDetailsList(new ArrayList<>());
        holdTabRequestDTO.setLanguageId("en");
        holdTabRequestDTO.setLockedBy("Locked By");
        holdTabRequestDTO.setModifyAbnormalResultYn("Modify Abnormal Result Yn");
        holdTabRequestDTO.setNotifyRecords(new ArrayList<>());
        holdTabRequestDTO.setPBlInstalled("P Bl Installed");
        holdTabRequestDTO.setPatientId("42");
        holdTabRequestDTO.setPerformSiteCode("Perform Site Code");
        holdTabRequestDTO.setPrioritySpecimen(true);
        holdTabRequestDTO.setRemarkCode("Remark Code");
        holdTabRequestDTO.setRemarkText("Remark Text");
        holdTabRequestDTO.setSectionCode("Section Code");
        holdTabRequestDTO.setSourceCode("Source Code");
        holdTabRequestDTO.setSourceType("Source Type");
        holdTabRequestDTO.setSpecimenNo("Specimen No");
        holdTabRequestDTO.setUser("User");
        holdTabRequestDTO.setVersion("1.0.2");
        holdTabRequestDTO.setWorkCount("3");
        holdTabRequestDTO.setWorkGroupCode("Work Group Code");
        String content = (new ObjectMapper()).writeValueAsString(holdTabRequestDTO);
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/result-hold-save/specimen-hold")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content);

        // Act and Assert
        MockMvcBuilders.standaloneSetup(holdAndSaveController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"enableDisableButton\":null,\"total\":null,\"holdStatus\":null,\"enableDisableButtons\":null}"));
    }
    @DisplayName("setSaveResultSpecimen(HoldTabRequestDTO); given valid SpecimenNo; then status isOk()")
    @Tag("MaintainedByDiffblue")
    void setSaveResultSpecimen_givenValidSpecimenNo_thenStatusIsOk() throws Exception {
        when(levelOneReviewService.getWhenButtonPressed(Mockito.<HoldTabRequestDTO>any()))
                .thenReturn(new HoldTabResponseDTO());

        HoldTabRequestDTO holdTabRequestDTO = new HoldTabRequestDTO();
        holdTabRequestDTO.setSpecimenNo("ValidSpecimenNo");
        String content = (new ObjectMapper()).writeValueAsString(holdTabRequestDTO);
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/result-hold-save/specimen-save")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content);

        MockMvcBuilders.standaloneSetup(holdAndSaveController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"enableDisableButton\":null,\"total\":null,\"holdStatus\":null,\"enableDisableButtons\":null}"));
    }

    @DisplayName("setSaveResultSpecimen(HoldTabRequestDTO); given null SpecimenNo; then status isNotFound()")
    @Tag("MaintainedByDiffblue")
    void setSaveResultSpecimen_givenNullSpecimenNo_thenStatusIsNotFound() throws Exception {
        HoldTabRequestDTO holdTabRequestDTO = new HoldTabRequestDTO();
        holdTabRequestDTO.setSpecimenNo(null);
        String content = (new ObjectMapper()).writeValueAsString(holdTabRequestDTO);
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/result-hold-save/specimen-save")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content);

        MockMvcBuilders.standaloneSetup(holdAndSaveController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"404 NOT_FOUND\",\"message\":\"Specimen Number cannot be null or blank.\"}"));
    }

    @DisplayName("setSaveResultSpecimen(HoldTabRequestDTO); given empty SpecimenNo; then status isNotFound()")
    @Tag("MaintainedByDiffblue")
    void setSaveResultSpecimen_givenEmptySpecimenNo_thenStatusIsNotFound() throws Exception {
        HoldTabRequestDTO holdTabRequestDTO = new HoldTabRequestDTO();
        holdTabRequestDTO.setSpecimenNo("");
        String content = (new ObjectMapper()).writeValueAsString(holdTabRequestDTO);
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/result-hold-save/specimen-save")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content);

        MockMvcBuilders.standaloneSetup(holdAndSaveController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"errorCode\":\"404 NOT_FOUND\",\"message\":\"Specimen Number cannot be null or blank.\"}"));
    }

    /**
     * Test {@link HoldAndSaveController#handleCancelButtonFlow(CancelButtonFlowRequestDto)}.
     * <ul>
     *   <li>Given valid request with exit form.</li>
     *   <li>Then status {@link StatusResultMatchers#isOk()}.</li>
     * </ul>
     */
    @Test
    @DisplayName("Test handleCancelButtonFlow(CancelButtonFlowRequestDto); given valid request with exit form; then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testHandleCancelButtonFlow_givenValidRequestWithExitForm_thenStatusIsOk() throws Exception {
        // Arrange
        CancelButtonFlowRequestDto requestDto = new CancelButtonFlowRequestDto();
        requestDto.setFacilityId("FAC001");
        requestDto.setSpecimenNo("SPEC001");
        requestDto.setPatientId("PAT001");
        requestDto.setUserId("USER001");
        requestDto.setSectionCode("SEC001");
        requestDto.setCallingForm("EXIT_FORM");
        requestDto.setPerformSiteCode("SITE001");
        requestDto.setWorkGroupCode("WG001");
        requestDto.setFunctionName("FUNC001");
        requestDto.setPriority("HIGH");
        requestDto.setLanguageId("en");

        Map<String, Object> expectedResponse = new HashMap<>();
        when(holdAndSaveService.cancelButtonFlow(Mockito.any(CancelButtonFlowRequestDto.class)))
                .thenReturn(expectedResponse);

        String content = (new ObjectMapper()).writeValueAsString(requestDto);
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/result-hold-save/cancelButton")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content);

        // Act and Assert
        MockMvcBuilders.standaloneSetup(holdAndSaveController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"));
    }

    /**
     * Test {@link HoldAndSaveController#handleCancelButtonFlow(CancelButtonFlowRequestDto)}.
     * <ul>
     *   <li>Given valid request with TAT count.</li>
     *   <li>Then status {@link StatusResultMatchers#isOk()}.</li>
     * </ul>
     */
    @Test
    @DisplayName("Test handleCancelButtonFlow(CancelButtonFlowRequestDto); given valid request with TAT count; then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testHandleCancelButtonFlow_givenValidRequestWithTatCount_thenStatusIsOk() throws Exception {
        // Arrange
        CancelButtonFlowRequestDto requestDto = new CancelButtonFlowRequestDto();
        requestDto.setFacilityId("FAC001");
        requestDto.setSpecimenNo("SPEC001");
        requestDto.setPatientId("PAT001");
        requestDto.setUserId("USER001");
        requestDto.setSectionCode("SEC001");
        requestDto.setCallingForm("FORM001");
        requestDto.setPerformSiteCode("SITE001");
        requestDto.setWorkGroupCode("WG001");
        requestDto.setFunctionName("FUNC001");
        requestDto.setPriority("HIGH");
        requestDto.setLanguageId("en");

        Map<String, Object> expectedResponse = new HashMap<>();
        expectedResponse.put("showTatCount", true);
        when(holdAndSaveService.cancelButtonFlow(Mockito.any(CancelButtonFlowRequestDto.class)))
                .thenReturn(expectedResponse);

        String content = (new ObjectMapper()).writeValueAsString(requestDto);
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/result-hold-save/cancelButton")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content);

        // Act and Assert
        MockMvcBuilders.standaloneSetup(holdAndSaveController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.showTatCount").value(true));
    }

    /**
     * Test {@link HoldAndSaveController#handleCancelButtonFlow(CancelButtonFlowRequestDto)}.
     * <ul>
     *   <li>Given null request.</li>
     *   <li>Then status {@link StatusResultMatchers#isBadRequest()}.</li>
     * </ul>
     */
    @Test
    @DisplayName("Test handleCancelButtonFlow(CancelButtonFlowRequestDto); given null request; then status isBadRequest()")
    @Tag("MaintainedByDiffblue")
    void testHandleCancelButtonFlow_givenNullRequest_thenStatusIsBadRequest() throws Exception {
        // Arrange
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/result-hold-save/cancelButton")
                .contentType(MediaType.APPLICATION_JSON)
                .content("");

        // Act and Assert
        MockMvcBuilders.standaloneSetup(holdAndSaveController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    /**
     * Test {@link HoldAndSaveController#handleCancelButtonFlow(CancelButtonFlowRequestDto)}.
     * <ul>
     *   <li>Given service throws exception.</li>
     *   <li>Then status {@link StatusResultMatchers#isNotFound()}.</li>
     * </ul>
     */
    @Test
    @DisplayName("Test handleCancelButtonFlow(CancelButtonFlowRequestDto); given service throws exception; then status isNotFound()")
    @Tag("MaintainedByDiffblue")
    void testHandleCancelButtonFlow_givenServiceThrowsException_thenStatusIsNotFound() throws Exception {
        // Arrange
        CancelButtonFlowRequestDto requestDto = new CancelButtonFlowRequestDto();
        requestDto.setFacilityId("FAC001");
        requestDto.setSpecimenNo("SPEC001");
        requestDto.setPatientId("PAT001");
        requestDto.setUserId("USER001");
        requestDto.setSectionCode("SEC001");
        requestDto.setCallingForm("FORM001");
        requestDto.setPerformSiteCode("SITE001");
        requestDto.setWorkGroupCode("WG001");
        requestDto.setFunctionName("FUNC001");
        requestDto.setPriority("HIGH");
        requestDto.setLanguageId("en");

        when(holdAndSaveService.cancelButtonFlow(Mockito.any(CancelButtonFlowRequestDto.class)))
                .thenThrow(new BusinessException(HttpStatus.NOT_FOUND.toString(), "Service error"));

        String content = (new ObjectMapper()).writeValueAsString(requestDto);
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/result-hold-save/cancelButton")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content);

        // Act and Assert
        MockMvcBuilders.standaloneSetup(holdAndSaveController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errorCode").value(HttpStatus.NOT_FOUND.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Service error"));
    }

    /**
     * Test {@link HoldAndSaveController#setSaveResultSpecimen(HoldTabRequestDTO)}.
     * <ul>
     *   <li>Given valid specimen number.</li>
     *   <li>Then status {@link StatusResultMatchers#isOk()}.</li>
     * </ul>
     */
    @Test
    @DisplayName("Test setSaveResultSpecimen(HoldTabRequestDTO); given valid specimen number; then status isOk()")
    @Tag("MaintainedByDiffblue")
    void testSetSaveResultSpecimen_givenValidSpecimenNumber_thenStatusIsOk() throws Exception {
        // Arrange
        HoldTabRequestDTO requestDTO = createValidHoldTabRequestDTO();
        HoldTabResponseDTO expectedResponse = new HoldTabResponseDTO();

        // Set up EnableDisableButtonDTO
        EnableDisableButtonDTO enableDisableButton = new EnableDisableButtonDTO();
        enableDisableButton.setRealeaseButton(false);
        enableDisableButton.setRequestDetailsButton(false);
        enableDisableButton.setDigitalPathImageVisible(false);
        expectedResponse.setEnableDisableButton(enableDisableButton);

        // Set up LevelOneReviewSaveButtons
        LevelOneReviewSaveButtons buttons = new LevelOneReviewSaveButtons();
        buttons.setPbNearCrossTatCount(false);
        buttons.setNdModifiedInd(false);
        buttons.setPbMediaType(false);
        buttons.setPdModifyResult(false);
        buttons.setPbDraftCopy(false);
        buttons.setPbDraftCopyNavigate(false);
        buttons.setPerformSiteCode(false);
        buttons.setPerformSiteCodeNavigate(false);
        buttons.setPerformSiteCodeinsetAllowed(false);
        buttons.setPerformSiteCodeQueryAbleProperty(false);
        buttons.setPatientId(false);
        buttons.setLongName(false);
        buttons.setAgeYears(false);
        buttons.setAgeMonths(false);
        buttons.setAgeDays(false);
        buttons.setSex(false);
        buttons.setDobLegend(false);
        buttons.setPbPatDetails(false);
        buttons.setViewPrevResult(false);
        buttons.setPbPastNumericResult(false);
        buttons.setPbRequest(false);
        buttons.setPbUserPopMenu(false);
        buttons.setPbCompute(false);
        buttons.setPbDigitalPathImgEnable(false);
        buttons.setPbDigitalPathImgVisible(false);
        expectedResponse.setEnableDisableButtons(buttons);

        expectedResponse.setTotal("5");
        expectedResponse.setHoldStatus("HOLD");

        when(levelOneReviewService.getWhenButtonPressed(Mockito.any(HoldTabRequestDTO.class)))
                .thenReturn(expectedResponse);

        String content = (new ObjectMapper()).writeValueAsString(requestDTO);
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/result-hold-save/specimen-save")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content);

        // Act and Assert
        MockMvcBuilders.standaloneSetup(holdAndSaveController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.holdStatus").value("HOLD"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.total").value("5"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButton.realeaseButton").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButton.requestDetailsButton").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButton.digitalPathImageVisible").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.pbNearCrossTatCount").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.ndModifiedInd").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.pbMediaType").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.pdModifyResult").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.pbDraftCopy").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.pbDraftCopyNavigate").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.performSiteCode").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.performSiteCodeNavigate").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.performSiteCodeinsetAllowed").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.performSiteCodeQueryAbleProperty").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.patientId").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.longName").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.ageYears").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.ageMonths").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.ageDays").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.sex").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.dobLegend").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.pbPatDetails").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.viewPrevResult").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.pbPastNumericResult").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.pbRequest").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.pbUserPopMenu").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.pbCompute").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.pbDigitalPathImgEnable").value(false))
                .andExpect(MockMvcResultMatchers.jsonPath("$.enableDisableButtons.pbDigitalPathImgVisible").value(false));
    }

    /**
     * Test {@link HoldAndSaveController#setSaveResultSpecimen(HoldTabRequestDTO)}.
     * <ul>
     *   <li>Given null specimen number.</li>
     *   <li>Then status {@link StatusResultMatchers#isNotFound()}.</li>
     * </ul>
     */
    @Test
    @DisplayName("Test setSaveResultSpecimen(HoldTabRequestDTO); given null specimen number; then status isNotFound()")
    @Tag("MaintainedByDiffblue")
    void testSetSaveResultSpecimen_givenNullSpecimenNumber_thenStatusIsNotFound() throws Exception {
        // Arrange
        HoldTabRequestDTO requestDTO = createValidHoldTabRequestDTO();
        requestDTO.setSpecimenNo(null);

        String content = (new ObjectMapper()).writeValueAsString(requestDTO);
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/result-hold-save/specimen-save")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content);

        // Act and Assert
        MockMvcBuilders.standaloneSetup(holdAndSaveController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errorCode").value(HttpStatus.NOT_FOUND.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Specimen Number cannot be null or blank."));
    }

    /**
     * Test {@link HoldAndSaveController#setSaveResultSpecimen(HoldTabRequestDTO)}.
     * <ul>
     *   <li>Given empty specimen number.</li>
     *   <li>Then status {@link StatusResultMatchers#isNotFound()}.</li>
     * </ul>
     */
    @Test
    @DisplayName("Test setSaveResultSpecimen(HoldTabRequestDTO); given empty specimen number; then status isNotFound()")
    @Tag("MaintainedByDiffblue")
    void testSetSaveResultSpecimen_givenEmptySpecimenNumber_thenStatusIsNotFound() throws Exception {
        // Arrange
        HoldTabRequestDTO requestDTO = createValidHoldTabRequestDTO();
        requestDTO.setSpecimenNo("");

        String content = (new ObjectMapper()).writeValueAsString(requestDTO);
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/result-hold-save/specimen-save")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content);

        // Act and Assert
        MockMvcBuilders.standaloneSetup(holdAndSaveController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errorCode").value(HttpStatus.NOT_FOUND.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Specimen Number cannot be null or blank."));
    }

    /**
     * Test {@link HoldAndSaveController#setSaveResultSpecimen(HoldTabRequestDTO)}.
     * <ul>
     *   <li>Given service throws exception.</li>
     *   <li>Then status {@link StatusResultMatchers#isNotFound()}.</li>
     * </ul>
     */
    @Test
    @DisplayName("Test setSaveResultSpecimen(HoldTabRequestDTO); given service throws exception; then status isNotFound()")
    @Tag("MaintainedByDiffblue")
    void testSetSaveResultSpecimen_givenServiceThrowsException_thenStatusIsNotFound() throws Exception {
        // Arrange
        HoldTabRequestDTO requestDTO = createValidHoldTabRequestDTO();

        when(levelOneReviewService.getWhenButtonPressed(Mockito.any(HoldTabRequestDTO.class)))
                .thenThrow(new BusinessException(HttpStatus.NOT_FOUND.toString(), "Service error"));

        String content = (new ObjectMapper()).writeValueAsString(requestDTO);
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/result-hold-save/specimen-save")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content);

        // Act and Assert
        MockMvcBuilders.standaloneSetup(holdAndSaveController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isNotFound())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.errorCode").value(HttpStatus.NOT_FOUND.toString()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Service error"));
    }

    /**
     * Test {@link HoldAndSaveController#setSaveResultSpecimen(HoldTabRequestDTO)}.
     * <ul>
     *   <li>Given invalid request body.</li>
     *   <li>Then status {@link StatusResultMatchers#isBadRequest()}.</li>
     * </ul>
     */
    @Test
    @DisplayName("Test setSaveResultSpecimen(HoldTabRequestDTO); given invalid request body; then status isBadRequest()")
    @Tag("MaintainedByDiffblue")
    void testSetSaveResultSpecimen_givenInvalidRequestBody_thenStatusIsBadRequest() throws Exception {
        // Arrange
        String invalidJson = "{invalid json}";
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/result-hold-save/specimen-save")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson);

        // Act and Assert
        MockMvcBuilders.standaloneSetup(holdAndSaveController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    /**
     * Helper method to create a valid HoldTabRequestDTO for testing.
     */
    private HoldTabRequestDTO createValidHoldTabRequestDTO() {
        HoldTabRequestDTO dto = new HoldTabRequestDTO();
        dto.setSpecimenNo("SPEC001");
        dto.setPatientId("PAT001");
        dto.setUser("USER001");
        dto.setFacilityId("FAC001");
        dto.setSectionCode("SEC001");
        dto.setLanguageId("en");
        dto.setCallingForm("FORM001");
        dto.setPerformSiteCode("SITE001");
        dto.setWorkGroupCode("WG001");
        dto.setCallingFunction("FUNC001");
        dto.setInvestigationDetailsList(new ArrayList<>());
        dto.setComments(new ArrayList<>());
        dto.setNotifyRecords(new ArrayList<>());
        dto.setPrioritySpecimen(false);
        return dto;
    }

}
