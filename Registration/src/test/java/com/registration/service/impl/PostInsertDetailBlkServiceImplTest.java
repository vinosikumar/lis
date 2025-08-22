package com.registration.service.impl;

import com.emlis.common.constant.CommonVariables;
import com.registration.client.ApiService;
import com.registration.config.ApiEndpoints;
import com.registration.constant.Variables;
import com.registration.dto.SampleTaskHdrDTO;
import com.registration.dto.TaskDTO;
import com.registration.enums.YesOrNoValue;
import com.registration.model.SampleTaskDetails;
import com.registration.repository.*;
import com.registration.service.InsertSampleService;
import com.registration.service.PreInsertHeaderService;
import com.registration.service.RegistrationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.*;

import static org.mockito.Mockito.*;

class PostInsertDetailBlkServiceImplTest {

    @InjectMocks
    private PostInsertDetailBlkServiceImpl service;

    @Mock
    private RegistrationService registrationService;
    @Mock
    private RlDefaultTasksRepository rlDefaultTasksRepository;
    @Mock
    private RegistrationServiceImpl registrationServiceImpl;
    @Mock
    private SampleTaskDetailsRepository sampleTaskDetailsRepository;
    @Mock
    private InsertSampleService insertSampleService;
    @Mock
    private PreInsertHeaderService preInsertHeaderService;
    @Mock
    private RLSampleDetailsRepository rlSampleDetailsRepository;
    @Mock
    private ApiService apiService;
    @Mock
    private ApiEndpoints apiEndpoints;
    @Mock
    private SectionCodeRepository sectionCodeRepository;

    @Mock
    private HttpResponse<String> mockResponse;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testPostInsertDetailBlock_AT() throws IOException, InterruptedException {
        String patientId = "P1", specimenNo = "123", testCode = "T1", facilityId = "F1", userId = "U1", sectionCode = "SC";

        when(apiEndpoints.getPatient()).thenReturn("http://base-url");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn("Y");

        Map<String, Object> sectionMap = new HashMap<>();
        sectionMap.put("useSampleAnatomyInd", Variables.VAR_AT);
        when(sectionCodeRepository.findSectionCodeDetails(sectionCode)).thenReturn(Optional.of(sectionMap));

        List<TaskDTO> tasks = List.of(new TaskDTO("TASK1", "DESC"));
        when(rlDefaultTasksRepository.findTasksForTestCode(any(), any())).thenReturn(tasks);
        when(rlDefaultTasksRepository.findTasksForAllTestCodes(any())).thenReturn(Collections.emptyList());

        when(insertSampleService.getTransactionSeq(anyLong(), any())).thenReturn(1L);

        service.postinsertDetailBlock(patientId, specimenNo, testCode, facilityId, userId, sectionCode, CommonVariables.DEFAULT_WS_NO);

        verify(sampleTaskDetailsRepository).save(any(SampleTaskDetails.class));
        verify(insertSampleService).insertSampleTaskHdr(any(SampleTaskHdrDTO.class));
        verify(preInsertHeaderService).updateNextTransSeq(anyLong(), eq(specimenNo), eq(facilityId));
    }

    @Test
    void testPostInsertDetailBlock_NoTasksInserted() throws IOException, InterruptedException {
        String patientId = "P1", specimenNo = "124", testCode = "T2", facilityId = "F1", userId = "U1", sectionCode = "SC";

        when(apiEndpoints.getPatient()).thenReturn("http://base-url");
        when(apiService.makeApiCallForGet(anyString())).thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn("Y");

        when(sectionCodeRepository.findSectionCodeDetails(sectionCode)).thenReturn(Optional.empty());

        service.postinsertDetailBlock(patientId, specimenNo, testCode, facilityId, userId, sectionCode, CommonVariables.DEFAULT_WS_NO);

        verify(sampleTaskDetailsRepository, never()).save(any());
        verify(insertSampleService, never()).insertSampleTaskHdr(any());
    }

    @Test
    void testInsertRecIntoSample() {
        service.insertRecIntoSample("F1", 123L, "A", "SC", "U1", "WS1");
        verify(rlSampleDetailsRepository).insertSampleDetail("F1", 123L, "A", "SC", "U1", "WS1");
    }
}