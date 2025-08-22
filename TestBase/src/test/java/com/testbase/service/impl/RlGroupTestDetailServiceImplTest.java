package com.testbase.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.testbase.dto.RlGroupTestDetailDTO;
import com.testbase.model.RlGroupTestDetail;
import com.testbase.repository.RlGroupTestDetailRepository;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.BeanUtils;

@ExtendWith(MockitoExtension.class)
class RlGroupTestDetailServiceImplTest {

    @Mock
    private RlGroupTestDetailRepository rlGroupTestDetailRepository;

    @InjectMocks
    private RlGroupTestDetailServiceImpl rlGroupTestDetailService;

    private RlGroupTestDetail rlGroupTestDetail;
    private RlGroupTestDetailDTO rlGroupTestDetailDTO;

    @BeforeEach
    void setUp() {
        rlGroupTestDetail = new RlGroupTestDetail();
        rlGroupTestDetail.setGroupTestCode("TEST_CODE");

        rlGroupTestDetailDTO = new RlGroupTestDetailDTO();
        BeanUtils.copyProperties(rlGroupTestDetail, rlGroupTestDetailDTO);
    }

    @Test
    void testCreateGroupTestDetail() {
        when(rlGroupTestDetailRepository.save(any(RlGroupTestDetail.class))).thenReturn(rlGroupTestDetail);

        RlGroupTestDetailDTO createdGroupTestDetail = rlGroupTestDetailService.createGroupTestDetail(rlGroupTestDetailDTO);

        assertNotNull(createdGroupTestDetail);
        assertEquals("TEST_CODE", createdGroupTestDetail.getGroupTestCode());
        verify(rlGroupTestDetailRepository, times(1)).save(any(RlGroupTestDetail.class));
    }

    @Test
    void testUpdateGroupTestDetail() {
        when(rlGroupTestDetailRepository.findById(anyString())).thenReturn(Optional.of(rlGroupTestDetail));
        when(rlGroupTestDetailRepository.save(any(RlGroupTestDetail.class))).thenReturn(rlGroupTestDetail);

        RlGroupTestDetailDTO updatedGroupTestDetail = rlGroupTestDetailService.updateGroupTestDetail(rlGroupTestDetailDTO);

        assertNotNull(updatedGroupTestDetail);
        assertEquals("TEST_CODE", updatedGroupTestDetail.getGroupTestCode());
        verify(rlGroupTestDetailRepository, times(1)).findById(anyString());
        verify(rlGroupTestDetailRepository, times(1)).save(any(RlGroupTestDetail.class));
    }

    @Test
    void testDeleteGroupTestDetail() {
        doNothing().when(rlGroupTestDetailRepository).deleteById(anyString());
        rlGroupTestDetailService.deleteGroupTestDetail("TEST_CODE");
        verify(rlGroupTestDetailRepository, times(1)).deleteById(anyString());
    }

    @Test
    void testGetGroupTestDetailById() {
        when(rlGroupTestDetailRepository.findById(anyString())).thenReturn(Optional.of(rlGroupTestDetail));

        RlGroupTestDetailDTO foundGroupTestDetail = rlGroupTestDetailService.getGroupTestDetailByGroupTestCode("TEST_CODE");

        assertNotNull(foundGroupTestDetail);
        assertEquals("TEST_CODE", foundGroupTestDetail.getGroupTestCode());
        verify(rlGroupTestDetailRepository, times(1)).findById(anyString());
    }

    @Test
    void testGetAllGroupTestDetails() {
        when(rlGroupTestDetailRepository.findAll()).thenReturn(List.of(rlGroupTestDetail));

        Iterable<RlGroupTestDetailDTO> groupTestDetails = rlGroupTestDetailService.getAllGroupTestDetails();

        assertNotNull(groupTestDetails);
        assertEquals(1, ((List<RlGroupTestDetailDTO>) groupTestDetails).size());
        verify(rlGroupTestDetailRepository, times(1)).findAll();
    }

    @Test
    void testUpdateGroupTestDetailNotFound() {
        when(rlGroupTestDetailRepository.findById(anyString())).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> rlGroupTestDetailService.updateGroupTestDetail(rlGroupTestDetailDTO));
        verify(rlGroupTestDetailRepository, times(0)).save(any(RlGroupTestDetail.class));
    }

    @Test
    void testGetGroupTestDetailByIdNotFound() {
        when(rlGroupTestDetailRepository.findById(anyString())).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> rlGroupTestDetailService.getGroupTestDetailByGroupTestCode("TEST_CODE"));
        verify(rlGroupTestDetailRepository, times(1)).findById(anyString());
    }
    @Test
    void testCreateGroupTestDetailWithNullInput() {
        assertThrows(IllegalArgumentException.class, () -> rlGroupTestDetailService.createGroupTestDetail(null));
    }

    @Test
    void testUpdateGroupTestDetailWithNullInput() {
        assertThrows(IllegalArgumentException.class, () -> rlGroupTestDetailService.updateGroupTestDetail(new RlGroupTestDetailDTO()));
    }

    @Test
    void testGetGroupTestDetailByGroupTestCodeWithNullInput() {
        assertThrows(IllegalArgumentException.class, () -> rlGroupTestDetailService.getGroupTestDetailByGroupTestCode(null));
    }

    @Test
    void testGetGroupTestDetailByGroupTestCodeWithEmptyString() {
        assertThrows(IllegalArgumentException.class, () -> rlGroupTestDetailService.getGroupTestDetailByGroupTestCode(""));
    }

    @Test
    void testDeleteGroupTestDetailWithNullInput() {
        assertThrows(IllegalArgumentException.class, () -> rlGroupTestDetailService.deleteGroupTestDetail(null));
    }

    @Test
    void testCreateGroupTestDetailWithEmptyGroupTestCode() {
        rlGroupTestDetailDTO.setGroupTestCode("");
        when(rlGroupTestDetailRepository.save(any(RlGroupTestDetail.class))).thenReturn(rlGroupTestDetail);

        RlGroupTestDetailDTO createdGroupTestDetail = rlGroupTestDetailService.createGroupTestDetail(rlGroupTestDetailDTO);

        assertNotNull(createdGroupTestDetail);
        assertEquals("TEST_CODE", createdGroupTestDetail.getGroupTestCode());
        verify(rlGroupTestDetailRepository, times(1)).save(any(RlGroupTestDetail.class));
    }

    @Test
    void testUpdateGroupTestDetailWithEmptyGroupTestCode() {
        rlGroupTestDetailDTO.setGroupTestCode("");
        when(rlGroupTestDetailRepository.findById(anyString())).thenReturn(Optional.of(rlGroupTestDetail));
        when(rlGroupTestDetailRepository.save(any(RlGroupTestDetail.class))).thenReturn(rlGroupTestDetail);

        RlGroupTestDetailDTO updatedGroupTestDetail = rlGroupTestDetailService.updateGroupTestDetail(rlGroupTestDetailDTO);

        assertNotNull(updatedGroupTestDetail);
        assertEquals("", updatedGroupTestDetail.getGroupTestCode());
        verify(rlGroupTestDetailRepository, times(1)).findById(anyString());
        verify(rlGroupTestDetailRepository, times(1)).save(any(RlGroupTestDetail.class));
    }
}