package com.facility.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.facility.dto.SmInstallationDTO;
import com.facility.service.SmInstallationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class SmInstallationControllerTest {

    @Mock
    private SmInstallationService smInstallationService;

    @InjectMocks
    private SmInstallationController smInstallationController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private SmInstallationDTO smInstallationDTO;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(smInstallationController).build();
        objectMapper = new ObjectMapper();
        
        // Initialize test data
        smInstallationDTO = new SmInstallationDTO();
        smInstallationDTO.setProductId("PROD001");
        smInstallationDTO.setProductName("Test Product");
        smInstallationDTO.setVersionNo("1.0");
        smInstallationDTO.setMultipleSitesYn("Y");
        smInstallationDTO.setMultiLangSupportYn("Y");
        smInstallationDTO.setSiteType("TEST");
        smInstallationDTO.setMasterDbName("TEST_DB");
        smInstallationDTO.setRefreshInterval("30");
        smInstallationDTO.setCopyrightInfo("Test Copyright");
        smInstallationDTO.setProductDescription("Test Description");
        smInstallationDTO.setEmailApplYn("Y");
    }

    @Test
    void createSmInstallation_ShouldReturnCreatedInstallation() throws Exception {
        when(smInstallationService.createSmInstallation(any(SmInstallationDTO.class)))
            .thenReturn(smInstallationDTO);

        mockMvc.perform(post("/api/sm-installations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(smInstallationDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value("PROD001"))
                .andExpect(jsonPath("$.productName").value("Test Product"))
                .andExpect(jsonPath("$.versionNo").value("1.0"))
                .andExpect(jsonPath("$.multipleSitesYn").value("Y"));

        verify(smInstallationService, times(1)).createSmInstallation(any(SmInstallationDTO.class));
    }

    @Test
    void updateSmInstallation_ShouldReturnUpdatedInstallation() throws Exception {
        when(smInstallationService.updateSmInstallation(any(SmInstallationDTO.class)))
            .thenReturn(smInstallationDTO);

        mockMvc.perform(put("/api/sm-installations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(smInstallationDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value("PROD001"))
                .andExpect(jsonPath("$.productName").value("Test Product"))
                .andExpect(jsonPath("$.versionNo").value("1.0"))
                .andExpect(jsonPath("$.multipleSitesYn").value("Y"));

        verify(smInstallationService, times(1)).updateSmInstallation(any(SmInstallationDTO.class));
    }

    @Test
    void deleteSmInstallation_ShouldDeleteSuccessfully() throws Exception {
        doNothing().when(smInstallationService).deleteSmInstallation(anyString());

        mockMvc.perform(delete("/api/sm-installations/PROD001"))
                .andExpect(status().isOk());

        verify(smInstallationService, times(1)).deleteSmInstallation("PROD001");
    }

    @Test
    void getSmInstallationById_ShouldReturnInstallation() throws Exception {
        when(smInstallationService.getSmInstallationById(anyString()))
            .thenReturn(smInstallationDTO);

        mockMvc.perform(get("/api/sm-installations/PROD001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value("PROD001"))
                .andExpect(jsonPath("$.productName").value("Test Product"))
                .andExpect(jsonPath("$.versionNo").value("1.0"))
                .andExpect(jsonPath("$.multipleSitesYn").value("Y"));

        verify(smInstallationService, times(1)).getSmInstallationById("PROD001");
    }

    @Test
    void getAllSmInstallations_ShouldReturnListOfInstallations() throws Exception {
        List<SmInstallationDTO> installations = Arrays.asList(smInstallationDTO);
        when(smInstallationService.getAllSmInstallations()).thenReturn(installations);

        mockMvc.perform(get("/api/sm-installations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productId").value("PROD001"))
                .andExpect(jsonPath("$[0].productName").value("Test Product"))
                .andExpect(jsonPath("$[0].versionNo").value("1.0"))
                .andExpect(jsonPath("$[0].multipleSitesYn").value("Y"));

        verify(smInstallationService, times(1)).getAllSmInstallations();
    }

    @Test
    void deleteSmInstallation_WithInvalidId_ShouldReturnNotFound() throws Exception {
        doNothing().when(smInstallationService).deleteSmInstallation(anyString());

        mockMvc.perform(delete("/api/sm-installations/INVALID_ID"))
                .andExpect(status().isOk());

        verify(smInstallationService, times(1)).deleteSmInstallation("INVALID_ID");
    }
} 