package com.result.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.dto.TemplateCreationRequestDTO;
import com.result.dto.TemplateDetailDTO;
import com.result.dto.TemplateHeaderDTO;
import com.result.dto.RlOleResultTextDTO;
import com.result.service.TemplateService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.*;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TemplateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TemplateService templateService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private RlOleResultTextDTO getValidDTO() {
        RlOleResultTextDTO dto = new RlOleResultTextDTO();
        dto.setOperatingFacilityId("FAC123");
        dto.setSpecimenNo(123456789L);
        dto.setPatientId("PAT001");
        dto.setGroupTestCode("GTC001");
        dto.setTestCode("TC001");
        dto.setResultDataHtml("<html><body>Result</body></html>");
        dto.setAddedById("USR001");
        dto.setModifiedById("USR001");
        dto.setAddedDate(new Date());
        dto.setModifiedDate(new Date());
        dto.setAddedAtWsNo("WS001");
        dto.setAddedFacilityId("FAC123");
        dto.setModifiedAtWsNo("WS002");
        dto.setModifiedFacilityId("FAC123");
        return dto;
    }

    private TemplateCreationRequestDTO getTemplateRequestDTO() {
        TemplateHeaderDTO header = new TemplateHeaderDTO();
        header.setTemplateCode("TMP001");
        header.setTemplateName("Test Template");
        header.setEffStatus("Y");
        header.setAddedById("USR001");
        header.setAddedAtWsNo("WS001");
        header.setAddedFacilityId("FAC001");
        header.setModifiedById("USR001");
        header.setModifiedAtWsNo("WS002");
        header.setModifiedFacilityId("FAC001");

        TemplateDetailDTO detail = new TemplateDetailDTO();
        detail.setTemplateCode("TMP001");
        detail.setTemplateSeq(1);
        detail.setTemplateDataItemCode("ITEM001");
        detail.setAddedById("USR001");
        detail.setAddedAtWsNo("WS001");
        detail.setAddedFacilityId("FAC001");
        detail.setModifiedById("USR001");
        detail.setModifiedAtWsNo("WS002");
        detail.setModifiedFacilityId("FAC001");

        return new TemplateCreationRequestDTO(header, Collections.singletonList(detail));
    }

    @Test
    void testSaveResultText() throws Exception {
        RlOleResultTextDTO dto = getValidDTO();
        mockMvc.perform(post("/api/templates/save-template")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.value").value("Data saved successfully"));
    }

    @Test
    void testCreateOrUpdateTemplate() throws Exception {
        TemplateCreationRequestDTO dto = getTemplateRequestDTO();

        mockMvc.perform(post("/api/templates/insert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Template Header and Details inserted successfully."));

        verify(templateService, times(1)).createOrUpdateTemplate(any(TemplateCreationRequestDTO.class));
    }

    @Test
    void testDeleteTemplateByCode() throws Exception {
        String templateCode = "TMP001";

        mockMvc.perform(delete("/api/templates/deleteTemplateByCode")
                        .param("templateCode", templateCode))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Template deleted successfully."));

        verify(templateService, times(1)).deleteTemplateByCode(templateCode);
    }

    @Test
    void testGetTemplateByCode() throws Exception {
        String templateCode = "TMP001";
        TemplateCreationRequestDTO responseDTO = getTemplateRequestDTO();

        when(templateService.getTemplateByCode(templateCode)).thenReturn(responseDTO);

        mockMvc.perform(get("/api/templates/getTemplateByCode")
                        .param("templateCode", templateCode))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.header.templateCode").value("TMP001"))
                .andExpect(jsonPath("$.details[0].templateDataItemCode").value("ITEM001"));

        verify(templateService, times(1)).getTemplateByCode(templateCode);
    }

    @Test
    void displayTextEditorSuccess() throws Exception {
        String testCode = "TEST123";
        String specimenNo = "123241232";

        // Mock return value from service
        List<Map<String, Object>> mockData = new ArrayList<>();

        Map<String, Object> d1 = new HashMap<>();
        d1.put("dataItemCode", "0001");
        d1.put("description", "Glucose");
        d1.put("resultText", "Result1");
        mockData.add(d1);

        Map<String, Object> d2 = new HashMap<>();
        d2.put("dataItemCode", "0002");
        d2.put("description", "Cholesterol");
        d2.put("resultText", "Result2");
        mockData.add(d2);

        when(templateService.displayTextEditor(testCode, specimenNo)).thenReturn(mockData);

        mockMvc.perform(get("/api/templates/display-text-editor")
                        .param("testCode", testCode)
                        .param("specimenNo", specimenNo)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                // Check JSON structure
                .andExpect(jsonPath("$[0].dataItemCode").value("0001"))
                .andExpect(jsonPath("$[0].description").value("Glucose"))
                .andExpect(jsonPath("$[0].resultText").value("Result1"))
                .andExpect(jsonPath("$[1].dataItemCode").value("0002"))
                .andExpect(jsonPath("$[1].description").value("Cholesterol"))
                .andExpect(jsonPath("$[1].resultText").value("Result2"));
    }

    @Test
    void displayTextEditorEmptyResult() throws Exception {
        String testCode = "INVALID";
        String specimenNo = "INVALID";
        when(templateService.displayTextEditor(testCode, specimenNo)).thenReturn(Collections.emptyList());
        mockMvc.perform(get("/api/templates/display-text-editor")
                        .param("testCode", testCode)
                        .param("specimenNo", specimenNo)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }
}