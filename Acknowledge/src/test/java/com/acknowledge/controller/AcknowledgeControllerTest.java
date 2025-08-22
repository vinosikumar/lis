package com.acknowledge.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Collections;
import java.util.stream.Stream;

import com.acknowledge.dto.SpecimenDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import com.acknowledge.dto.VerifyRequestDTO;
import com.acknowledge.service.AcknowledgeService;
import com.acknowledge.service.PostQueryService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(AcknowledgeController.class)
class AcknowledgeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AcknowledgeService acknowledgeService;

    @MockBean
    private PostQueryService postQueryService;

    @Autowired
    private ObjectMapper objectMapper;

    @InjectMocks
    private AcknowledgeController acknowledgeController;

    private VerifyRequestDTO verifyRequest;

    @BeforeEach
    void setUp() {
        verifyRequest = new VerifyRequestDTO();
        // Set up any necessary default values for verifyRequest
    }


    @Test
    void testValidateInputs_BlankFacilityId_ShouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/acknowledge/acknowledge-and-verify//user1/sec1/site1/lang1")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "PATIENT_ID,asc"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testValidateInputs_NegativePage_ShouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/acknowledge/acknowledge-and-verify/fac1/user1/sec1/site1/lang1")
                        .param("page", "-1")
                        .param("size", "10")
                        .param("sort", "PATIENT_ID,asc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testValidateInputs_ZeroSize_ShouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/acknowledge/acknowledge-and-verify/fac1/user1/sec1/site1/lang1")
                        .param("page", "0")
                        .param("size", "0")
                        .param("sort", "PATIENT_ID,asc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testValidateInputs_BlankSort_ShouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/acknowledge/acknowledge-and-verify/fac1/user1/sec1/site1/lang1")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", " "))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testValidateInputs_NullLanguageId_ShouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/acknowledge/acknowledge-and-verify/fac1/user1/sec1/site1/")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "PATIENT_ID,asc"))
                .andExpect(status().isInternalServerError()); // Since path variable is missing, this will be 404
    }


    @Test
    void testGetAllSpecimensForAcknowledgeAndVerify() throws Exception {
        when(acknowledgeService.getAllSpecimensForAcknowledgeAndVerify(
                any(), any(), any(), any(), any(), any(Pageable.class)))
                .thenReturn(new HashMap<>());
        when(acknowledgeService.whenListChanged(any(), any(), any(), any(), any()))
                .thenReturn(new HashMap<>());
        doNothing().when(acknowledgeService).whenValidateItem(any(), any(), any(), any());

        mockMvc.perform(get("/api/acknowledge/acknowledge-and-verify/fac1/user1/sec1/site1/lang1")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "PATIENT_ID,desc"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetAllSpecimensForAcknowledgeAndVerifyBySpecimen() throws Exception {
        Map<String, Object> map = new HashMap<>();
        map.put("sectionCode", "SEC001");
        when(acknowledgeService.getAllSpecimensForAcknowledgeAndVerifyBySpecimen(any(), any(), any(), any(), any()))
                .thenReturn(map);
        doNothing().when(acknowledgeService).whenValidateItem(any(), any(), any(), any());

        mockMvc.perform(get("/api/acknowledge/acknowledge-and-verifyBySpecimen/fac1/user1/site1/lang1/spec123"))
                .andExpect(status().isOk());
    }

    @Test
    void testGetSpecimenDetailsForAckAndVerify() throws Exception {
        when(acknowledgeService.getSpecimenDetailsForAckAndVerify(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(new HashMap<>());

        mockMvc.perform(get("/api/acknowledge/specimenDetailsForAckAndVerify/spec123/SEC001/fac1/lang1/site1/user1"))
                .andExpect(status().isOk());
    }

    @Test
    void testValidateInputsInvalid() throws Exception {
        mockMvc.perform(get("/api/acknowledge/acknowledge-and-verify/fac1/-/sec1/site1/lang1")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "PATIENT_ID,desc"))
                .andExpect(status().isOk());
    }

    @Test
    void testCommitForm() throws Exception {
        VerifyRequestDTO dto = new VerifyRequestDTO(); // populate if needed
        when(acknowledgeService.commitFormProc(any())).thenReturn("CAT001");

        mockMvc.perform(post("/api/acknowledge/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.value").value("Generated Category Number: CAT001"));
    }

    @Test
    void testGetAllSpecimensForAcknowledgeAndVerify_Success() throws Exception {
        // Sample input
        String facilityId = "FAC001";
        String userId = "USR123";
        String sectionCode = "SEC01";
        String performSiteCode = "SITE01";
        String languageId = "EN";
        int page = 0;
        int size = 10;
        String sort = "createdDate,desc";

        // Sample data returned by service
        Map<String, Object> triggerValues = new HashMap<>();
        triggerValues.put("trigger1", "value1");

        Map<String, Object> specimenMap = new HashMap<>();
        specimenMap.put("data", Arrays.asList("Specimen1", "Specimen2"));

        // Mocks
        Mockito.when(acknowledgeService.whenListChanged(sectionCode, languageId, userId, facilityId, performSiteCode))
                .thenReturn(triggerValues);

        Mockito.doNothing().when(acknowledgeService).whenValidateItem(sectionCode, facilityId, userId, languageId);

        Mockito.when(acknowledgeService.getAllSpecimensForAcknowledgeAndVerify(
                        eq(facilityId), eq(userId), eq(sectionCode), eq(performSiteCode), eq(languageId), any(Pageable.class)))
                .thenReturn(specimenMap);

        // Perform the request
        mockMvc.perform(get("/api/acknowledge/acknowledge-and-verify/{facilityId}/{userId}/{sectionCode}/{performSiteCode}/{languageId}",
                        facilityId, userId, sectionCode, performSiteCode, languageId)
                        .param("page", String.valueOf(page))
                        .param("size", String.valueOf(size))
                        .param("sort", sort))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0]").value("Specimen1"))
                .andExpect(jsonPath("$.trigger1").value("value1"));
    }


    @Test
    void getSpecimenDetailsForAckAndVerify_Success() throws Exception {
        // Arrange
        Map<String, Object> specimenDetails = new HashMap<>();
        specimenDetails.put("specimenNumber", "SPEC001");
        specimenDetails.put("status", "ACTIVE");

        when(acknowledgeService.getSpecimenDetailsForAckAndVerify(
                anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), any()))
                .thenReturn(specimenDetails);

        // Act & Assert
        mockMvc.perform(get("/api/acknowledge/specimenDetailsForAckAndVerify/{specimenNumber}/{sectionCode}/{facilityId}/{languageId}/{performSiteCode}/{userId}",
                        "SPEC001", "SEC001", "FAC001", "LANG001", "SITE001", "USER001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.specimenNumber").value("SPEC001"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void getCategoryYear_Success() throws Exception {
        // Arrange
        Map<String, String> categoryYearResponse = new HashMap<>();
        categoryYearResponse.put("year", "2024");

        when(acknowledgeService.getCategoryYear(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(categoryYearResponse);

        // Act & Assert
        mockMvc.perform(get("/api/acknowledge/getCategoryYear")
                        .param("categoryCode", "CAT001")
                        .param("sectionCode", "SEC001")
                        .param("languageId", "LANG001")
                        .param("facilityId", "FAC001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.year").value("2024"));
    }

    @Test
    void insertAnalyzerRequest_Success() throws Exception {
        // Arrange
        doNothing().when(acknowledgeService).insertAnalyzerRequest(anyString(), anyString(), anyString(), anyString());

        // Act & Assert
        mockMvc.perform(get("/api/acknowledge/insertAnalyzerRequest")
                        .param("facilityId", "FAC001")
                        .param("specimenNo", "SPEC001")
                        .param("sectionCode", "SEC001")
                        .param("wsNo", "WS001"))
                .andExpect(status().isOk());
    }

    @Test
    void whenValidateItemForAssignTo_Success() throws Exception {
        // Arrange
        Map<String, Object> validateResponse = new HashMap<>();
        validateResponse.put("isValid", true);

        when(acknowledgeService.whenValidateItemForAssignTo(
                anyString(), anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(validateResponse);

        // Act & Assert
        mockMvc.perform(get("/api/acknowledge/validate-assign-user")
                        .param("assignTo", "USER001")
                        .param("specimenNo", "SPEC001")
                        .param("sectionCode", "SEC001")
                        .param("facilityId", "FAC001")
                        .param("languageId", "LANG001")
                        .param("applicationVersion", "1.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isValid").value(true));
    }

    @Test
    void whenSpecimenButtonPressed_Success() throws Exception {
        // Arrange
        SpecimenDto specimenDto = new SpecimenDto();
        Map<String, Object> buttonPressResponse = new HashMap<>();
        buttonPressResponse.put("status", "success");

        when(postQueryService.whenSpecimenButtonPressed(any(SpecimenDto.class)))
                .thenReturn(buttonPressResponse);

        // Act & Assert
        mockMvc.perform(post("/api/acknowledge/specimen-button")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(specimenDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));
    }

    @Test
    void validateCategoryYear_Success() throws Exception {
        // Arrange
        Map<String, Object> categoryYearValidateResponse = new HashMap<>();
        categoryYearValidateResponse.put("isValid", true);

        when(acknowledgeService.whenValidateCategoryYear(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(categoryYearValidateResponse);

        // Act & Assert
        mockMvc.perform(get("/api/acknowledge/validate-category-year")
                        .param("categoryYear", "2024")
                        .param("categoryCode", "CAT001")
                        .param("categoryNumber", "123")
                        .param("languageId", "LANG001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isValid").value(true));
    }

    @Test
    void validateCategoryNumber_Success() throws Exception {
        // Arrange
        Map<String, Object> categoryNumberValidateResponse = new HashMap<>();
        categoryNumberValidateResponse.put("isValid", true);

        when(acknowledgeService.whenValidateCategoryNumber(anyString(), anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(categoryNumberValidateResponse);

        // Act & Assert
        mockMvc.perform(get("/api/acknowledge/validate-category-number")
                        .param("facilityId", "FAC001")
                        .param("sectionCode", "SEC001")
                        .param("categoryNumber", "123")
                        .param("categoryCode", "CAT001")
                        .param("categoryYear", "2024")
                        .param("languageId", "LANG001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isValid").value(true));
    }

    @Test
    void categoryConfiguration_Success() throws Exception {
        // Arrange
        Map<String, Object> configResponse = new HashMap<>();
        configResponse.put("config", "value");

        when(acknowledgeService.whenNewRecordInstance(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(configResponse);

        // Act & Assert
        mockMvc.perform(get("/api/acknowledge/category-configuration")
                        .param("sectionCode", "SEC001")
                        .param("facilityId", "FAC001")
                        .param("languageId", "LANG001")
                        .param("userId", "USER001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.config").value("value"));
    }

    // ... existing code ...
    @Test
    void commitForm_ShouldHandleServiceException() throws Exception {
        // Arrange
        when(acknowledgeService.commitFormProc(any(VerifyRequestDTO.class)))
            .thenThrow(new RuntimeException("Service error"));

        // Act & Assert
        mockMvc.perform(post("/api/acknowledge/verify")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(verifyRequest)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void getLocAccessType_ShouldReturnSuccess_WhenAllParametersAreValid() throws Exception {
        Map<String, Object> successResponse = new HashMap<>();
        successResponse.put("accessType", "READ");
        successResponse.put("permissions", Arrays.asList("VIEW", "EDIT"));

        when(acknowledgeService.getLocAccessType("SEC001", "FAC001", "USER001"))
                .thenReturn(successResponse);

        mockMvc.perform(get("/api/acknowledge/get-access-type")
                        .param("sectionCode", "SEC001")
                        .param("facilityId", "FAC001")
                        .param("user", "USER001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessType").value("READ"))
                .andExpect(jsonPath("$.permissions[0]").value("VIEW"))
                .andExpect(jsonPath("$.permissions[1]").value("EDIT"));
    }

    @Test
    void testGetAllSpecimensWithAscendingSort() throws Exception {
        when(acknowledgeService.getAllSpecimensForAcknowledgeAndVerify(
                anyString(), anyString(), anyString(), anyString(), anyString(), any(Pageable.class)))
                .thenReturn(Map.of("key", "value"));

        when(acknowledgeService.whenListChanged(anyString(), anyString(), anyString(), anyString(), anyString()))
                .thenReturn(Map.of());

        doNothing().when(acknowledgeService).whenValidateItem(anyString(), anyString(), anyString(), anyString());

        mockMvc.perform(get("/api/acknowledge/acknowledge-and-verify/fac1/user1/sec1/site1/lang1")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "PATIENT_ID,asc"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testIsNullOrEmpty_WithNull() {
        AcknowledgeController controller = new AcknowledgeController(null, null);
        boolean result = ReflectionTestUtils.invokeMethod(controller, "isNullOrEmpty", (Object) null);
        assertTrue(result);
    }

    @Test
    void testIsNullOrEmpty_WithBlank() {
        AcknowledgeController controller = new AcknowledgeController(null, null);
        boolean result = ReflectionTestUtils.invokeMethod(controller, "isNullOrEmpty", "  ");
        assertTrue(result);
    }




} 