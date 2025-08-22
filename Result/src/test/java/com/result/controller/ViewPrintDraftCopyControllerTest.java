package com.result.controller;

import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.dto.HoldTabRequestDTO;
import com.result.dto.LevelOneReviewSaveRequestDTO;
import com.result.exception.GlobalExceptionHandler;
import com.result.service.ViewPrintDraftCopyService;

import java.util.ArrayList;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ContextConfiguration(classes = {ViewPrintDraftCopyController.class, GlobalExceptionHandler.class})
@DisabledInAotMode
@ExtendWith(SpringExtension.class)
class ViewPrintDraftCopyControllerTest {
    @Autowired
    private GlobalExceptionHandler globalExceptionHandler;

    @MockBean
    private ObjectMapper objectMapper;

    @Autowired
    private ViewPrintDraftCopyController viewPrintDraftCopyController;

    @MockBean
    private ViewPrintDraftCopyService viewPrintDraftCopyService;

    /**
     * Test {@link ViewPrintDraftCopyController#viewPrintDraftCopyDocument(HoldTabRequestDTO)}.
     * <ul>
     *   <li>Given {@code null}.</li>
     *   <li>When {@link HoldTabRequestDTO#HoldTabRequestDTO()} AddedAtWsId is {@code null}.</li>
     * </ul>
     * <p>
     * Method under test: {@link ViewPrintDraftCopyController#viewPrintDraftCopyDocument(HoldTabRequestDTO)}
     */
    @Test
    @DisplayName("Test viewPrintDraftCopyDocument(HoldTabRequestDTO); given 'null'; when HoldTabRequestDTO() AddedAtWsId is 'null'")
    @Tag("MaintainedByDiffblue")
    void testViewPrintDraftCopyDocument_givenNull_whenHoldTabRequestDTOAddedAtWsIdIsNull() throws Exception {
        // Arrange
        when(viewPrintDraftCopyService.viewPrintDraftCopyDocument(Mockito.<HoldTabRequestDTO>any()))
                .thenReturn("View Print Draft Copy Document");

        HoldTabRequestDTO holdTabRequestDTO = new HoldTabRequestDTO();
        holdTabRequestDTO.setAddedAtWsId(null);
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
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/result-entry/viewPrintDraft")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content);

        // Act and Assert
        MockMvcBuilders.standaloneSetup(viewPrintDraftCopyController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
                .andExpect(MockMvcResultMatchers.content().string("View Print Draft Copy Document"));
    }

    /**
     * Test {@link ViewPrintDraftCopyController#viewPrintDraftCopyDocument(HoldTabRequestDTO)}.
     * <ul>
     *   <li>Then content string {@code Save Without Rel View Draft}.</li>
     * </ul>
     * <p>
     * Method under test: {@link ViewPrintDraftCopyController#viewPrintDraftCopyDocument(HoldTabRequestDTO)}
     */
    @Test
    @DisplayName("Test viewPrintDraftCopyDocument(HoldTabRequestDTO); then content string 'Save Without Rel View Draft'")
    @Tag("MaintainedByDiffblue")
    void testViewPrintDraftCopyDocument_thenContentStringSaveWithoutRelViewDraft() throws Exception {
        // Arrange
        when(viewPrintDraftCopyService.saveWithoutRelViewDraft(Mockito.<LevelOneReviewSaveRequestDTO>any()))
                .thenReturn("Save Without Rel View Draft");
        when(viewPrintDraftCopyService.viewPrintDraftCopyDocument(Mockito.<HoldTabRequestDTO>any()))
                .thenReturn("View Print Draft Copy Document");

        LevelOneReviewSaveRequestDTO levelOneReviewSaveRequestDTO = new LevelOneReviewSaveRequestDTO();
        levelOneReviewSaveRequestDTO.setAddedAtWsId("42");
        levelOneReviewSaveRequestDTO.setBilledYn("Billed Yn");
        levelOneReviewSaveRequestDTO.setCallingForm("Calling Form");
        levelOneReviewSaveRequestDTO.setEpisodeType("Episode Type");
        levelOneReviewSaveRequestDTO.setFacilityId("42");
        levelOneReviewSaveRequestDTO.setImageDate("2020-03-01");
        levelOneReviewSaveRequestDTO.setInhibitResponse("Inhibit Response");
        levelOneReviewSaveRequestDTO.setInvestigationDetailsList(new ArrayList<>());
        levelOneReviewSaveRequestDTO.setLanguageId("en");
        levelOneReviewSaveRequestDTO.setLockedBy("Locked By");
        levelOneReviewSaveRequestDTO.setModifyAbnormalResultYn("Modify Abnormal Result Yn");
        levelOneReviewSaveRequestDTO.setPatientId("42");
        levelOneReviewSaveRequestDTO.setPblInstalled("Pbl Installed");
        levelOneReviewSaveRequestDTO.setRemarkText("Remark Text");
        levelOneReviewSaveRequestDTO.setSectionCode("Section Code");
        levelOneReviewSaveRequestDTO.setSourceCode("Source Code");
        levelOneReviewSaveRequestDTO.setSourceType("Source Type");
        levelOneReviewSaveRequestDTO.setSpecimenNo("Specimen No");
        levelOneReviewSaveRequestDTO.setTestMethodCode("Test Method Code");
        levelOneReviewSaveRequestDTO.setUser("User");
        levelOneReviewSaveRequestDTO.setWorkCount("3");
        when(objectMapper.convertValue(Mockito.<Object>any(), Mockito.<Class<LevelOneReviewSaveRequestDTO>>any()))
                .thenReturn(levelOneReviewSaveRequestDTO);

        HoldTabRequestDTO holdTabRequestDTO = new HoldTabRequestDTO();
        holdTabRequestDTO.setAddedAtWsId("42");
        holdTabRequestDTO.setBillYn("Bill Yn");
        holdTabRequestDTO.setCallingForm("Calling Form");
        holdTabRequestDTO.setCallingFunction("FRF");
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
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/result-entry/viewPrintDraft")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content);

        // Act and Assert
        MockMvcBuilders.standaloneSetup(viewPrintDraftCopyController)
                .setControllerAdvice(globalExceptionHandler)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("text/plain;charset=ISO-8859-1"))
                .andExpect(MockMvcResultMatchers.content().string("Save Without Rel View Draft"));
    }
}
