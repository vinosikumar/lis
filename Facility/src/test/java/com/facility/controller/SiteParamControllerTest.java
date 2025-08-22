package com.facility.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.facility.dto.SiteParamDTO;
import com.facility.service.SiteParamService;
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
class SiteParamControllerTest {

    @Mock
    private SiteParamService siteParamService;

    @InjectMocks
    private SiteParamController siteParamController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private SiteParamDTO siteParamDTO;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(siteParamController).build();
        objectMapper = new ObjectMapper();
        
        // Initialize test data
        siteParamDTO = new SiteParamDTO();
        siteParamDTO.setSiteId("SITE001");
        siteParamDTO.setSiteName("Test Site");
        siteParamDTO.setAddrLine1Prompt("Address Line 1");
        siteParamDTO.setAddrLine1Order(1);
        siteParamDTO.setAddrLine1Appl("Y");
    }

    @Test
    void createSiteParam_ShouldReturnCreatedStatus() throws Exception {
        when(siteParamService.createSiteParam(any(SiteParamDTO.class))).thenReturn(siteParamDTO);

        mockMvc.perform(post("/api/site-params")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(siteParamDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.siteId").value("SITE001"))
                .andExpect(jsonPath("$.siteName").value("Test Site"));

        verify(siteParamService, times(1)).createSiteParam(any(SiteParamDTO.class));
    }

    @Test
    void updateSiteParam_ShouldReturnOkStatus() throws Exception {
        when(siteParamService.updateSiteParam(any(SiteParamDTO.class))).thenReturn(siteParamDTO);

        mockMvc.perform(put("/api/site-params")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(siteParamDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.siteId").value("SITE001"))
                .andExpect(jsonPath("$.siteName").value("Test Site"));

        verify(siteParamService, times(1)).updateSiteParam(any(SiteParamDTO.class));
    }

    @Test
    void deleteSiteParam_ShouldReturnNoContentStatus() throws Exception {
        doNothing().when(siteParamService).deleteSiteParam(anyString());

        mockMvc.perform(delete("/api/site-params/SITE001"))
                .andExpect(status().isNoContent());

        verify(siteParamService, times(1)).deleteSiteParam("SITE001");
    }

    @Test
    void getSiteParam_ShouldReturnOkStatus() throws Exception {
        when(siteParamService.getSiteParamById(anyString())).thenReturn(siteParamDTO);

        mockMvc.perform(get("/api/site-params/SITE001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.siteId").value("SITE001"))
                .andExpect(jsonPath("$.siteName").value("Test Site"));

        verify(siteParamService, times(1)).getSiteParamById("SITE001");
    }

    @Test
    void getAllSiteParams_ShouldReturnOkStatus() throws Exception {
        List<SiteParamDTO> siteParams = Arrays.asList(siteParamDTO);
        when(siteParamService.getAllSiteParams()).thenReturn(siteParams);

        mockMvc.perform(get("/api/site-params"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].siteId").value("SITE001"))
                .andExpect(jsonPath("$[0].siteName").value("Test Site"));

        verify(siteParamService, times(1)).getAllSiteParams();
    }

    @Test
    void getNewAgeSexRange_ShouldReturnOkStatus() throws Exception {
        when(siteParamService.getNewAgeSexRangeFun()).thenReturn(1);

        mockMvc.perform(get("/api/site-params/newAgeSexRange"))
                .andExpect(status().isOk())
                .andExpect(content().string("1"));

        verify(siteParamService, times(1)).getNewAgeSexRangeFun();
    }

    @Test
    void getCriticalValueCheck_ShouldReturnOkStatus() throws Exception {
        when(siteParamService.getCriticalValueCheck()).thenReturn("Y");

        mockMvc.perform(get("/api/site-params/criticalValueCheck"))
                .andExpect(status().isOk())
                .andExpect(content().string("Y"));

        verify(siteParamService, times(1)).getCriticalValueCheck();
    }

} 