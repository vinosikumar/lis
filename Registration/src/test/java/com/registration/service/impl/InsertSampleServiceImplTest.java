package com.registration.service.impl;

import com.registration.constant.Variables;
import com.registration.dto.SampleTaskDtlDTO;
import com.registration.dto.SampleTaskHdrDTO;
import com.registration.exception.ResourceNotFoundException;
import com.registration.model.*;
import com.registration.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InsertSampleServiceImplTest {

    @Mock private SampleTaskHdrRepository sampleTaskHdrRepository;
    @Mock private SampleTaskDtlRepository sampleTaskDtlRepository;
    @Mock private GroupTaskDetailRepository groupTaskDetailRepository;
    @Mock private TaskMastRepository taskMastRepository;
    @Mock private RlRequestHeaderRepository requestHeaderRepository;
    @Mock private PostFormsCommitServiceImpl postFormsCommitServiceImpl;

    @InjectMocks
    private InsertSampleServiceImpl insertSampleService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void insertSampleTaskHdr_success() {
        SampleTaskHdrDTO dto = SampleTaskHdrDTO.builder()
                .sampleId("S123")
                .blockSeq(1)
                .taskCode("TASK1")
                .transSeq(100L)
                .taskInd("IND")
                .taskCompYn("N")
                .slideLvlCode("L1")
                .anatomySlideNo("AS1")
                .currentUser("user1")
                .facilityId("FAC1")
                .workstationNo("WS1")
                .specimenNo("123")
                .build();

        when(sampleTaskHdrRepository.findMaxGroupTaskSeqNoBySampleId(any(), any(), any())).thenReturn(1);
        when(postFormsCommitServiceImpl.generateAlphaSequence(anyInt())).thenReturn(Map.of("vAlphaSeq", 1));
        when(taskMastRepository.findByTaskCodeAndSectionCode(any(), any())).thenReturn(Optional.of(new TaskMast()));
        when(sampleTaskDtlRepository.findMaxSlideSeqNoBySpecimenNoAndFacilityIdAndSampleIdAndBlockSeqNo(any(), any(), any(), anyInt())).thenReturn(Optional.of(0));

        insertSampleService.insertSampleTaskHdr(dto);

        verify(sampleTaskHdrRepository, times(1)).save(any(SampleTaskHdr.class));
        verify(sampleTaskDtlRepository, times(1)).save(any(SampleTaskDtl.class));
    }

    @Test
    void insertSampleTaskDtl_groupTask_success() {
        SampleTaskDtlDTO dto = SampleTaskDtlDTO.builder()
                .sampleId("S123")
                .taskCode("TASK1")
                .groupTaskSeq(100L)
                .blockSeq(1)
                .taskInd("IND")
                .taskCompYn("Y")
                .slideLvlCode("L1")
                .currentUser("user1")
                .facilityId("FAC1")
                .workstationNo("WS1")
                .specimenNo(123L)
                .build();

        TaskMast taskMast = new TaskMast();
        taskMast.setGroupTaskYn("Y");

        GroupTaskDetail gtd = new GroupTaskDetail();
        gtd.setTaskCode("SUBTASK");
        gtd.setSectionCode(Variables.DEFAULT_SECTION_CODE);
        gtd.setSeqNo(1L);

        TaskMast subTaskMast = new TaskMast();
        subTaskMast.setSlideYn("Y");

        when(taskMastRepository.findByTaskCodeAndSectionCode(any(), any())).thenReturn(Optional.of(taskMast)).thenReturn(Optional.of(subTaskMast));
        when(groupTaskDetailRepository.findByGroupTaskCodeAndSectionCode(any(), any())).thenReturn(List.of(gtd));
        when(sampleTaskDtlRepository.findMaxSlideSeqNoBySpecimenNoAndFacilityIdAndSampleIdAndBlockSeqNo(any(), any(), any(), anyInt())).thenReturn(Optional.of(0));

        insertSampleService.insertSampleTaskDtl(dto);

        verify(sampleTaskDtlRepository, times(1)).save(any(SampleTaskDtl.class));
    }

    @Test
    void insertSampleTaskDtl_nonGroupTask_success() {
        SampleTaskDtlDTO dto = SampleTaskDtlDTO.builder()
                .sampleId("S123")
                .taskCode("TASK1")
                .groupTaskSeq(100L)
                .blockSeq(1)
                .taskInd("IND")
                .taskCompYn("Y")
                .slideLvlCode("L1")
                .currentUser("user1")
                .facilityId("FAC1")
                .workstationNo("WS1")
                .specimenNo(123L)
                .build();

        TaskMast taskMast = new TaskMast();
        taskMast.setGroupTaskYn("N");
        taskMast.setSlideYn("Y");

        when(taskMastRepository.findByTaskCodeAndSectionCode(any(), any())).thenReturn(Optional.of(taskMast));
        when(sampleTaskDtlRepository.findMaxSlideSeqNoBySpecimenNoAndFacilityIdAndSampleIdAndBlockSeqNo(any(), any(), any(), anyInt())).thenReturn(Optional.of(0));

        insertSampleService.insertSampleTaskDtl(dto);

        verify(sampleTaskDtlRepository, times(1)).save(any(SampleTaskDtl.class));
    }

    @Test
    void getTransactionSeq_whenHeaderExists_returnsValue() {
        RequestHeader rh = new RequestHeader();
        rh.setNextTransSeqNo(99);

        when(requestHeaderRepository.findRequestHeaderForUpdate(123L, "FAC1"))
                .thenReturn(Optional.of(rh));

        Long result = insertSampleService.getTransactionSeq(123L, "FAC1");

        assertEquals(99L, result);
    }

    @Test
    void getTransactionSeq_whenHeaderMissing_returns1() {
        when(requestHeaderRepository.findRequestHeaderForUpdate(123L, "FAC1"))
                .thenReturn(Optional.empty());

        Long result = insertSampleService.getTransactionSeq(123L, "FAC1");

        assertEquals(1L, result);
    }

    @Test
    void insertSampleTaskDtl_missingTaskMaster_throwsException() {
        SampleTaskDtlDTO dto = SampleTaskDtlDTO.builder()
                .sampleId("S123")
                .taskCode("TASK1")
                .groupTaskSeq(100L)
                .blockSeq(1)
                .taskInd("IND")
                .taskCompYn("Y")
                .slideLvlCode("L1")
                .currentUser("user1")
                .facilityId("FAC1")
                .workstationNo("WS1")
                .specimenNo(123L)
                .build();

        when(taskMastRepository.findByTaskCodeAndSectionCode(any(), any())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> insertSampleService.insertSampleTaskDtl(dto));
    }
}