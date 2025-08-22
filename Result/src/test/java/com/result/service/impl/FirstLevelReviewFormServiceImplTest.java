package com.result.service.impl;

import com.result.constant.Variables;
import com.result.dto.SequenceTypesProjection;
import com.result.repository.BdParamDonorRepository;
import com.result.repository.BtParamSceenPatinetRepository;
import com.result.repository.RlParamRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FirstLevelReviewFormServiceImplTest {

    private RlParamRepository rlParamRepository;
    private BtParamSceenPatinetRepository btParamSceenPatinetRepository;
    private BdParamDonorRepository bdParamDonorRepository;
    private FirstLevelReviewFormServiceImpl service;

    @BeforeEach
    void setUp() {
        rlParamRepository = mock(RlParamRepository.class);
        btParamSceenPatinetRepository = mock(BtParamSceenPatinetRepository.class);
        bdParamDonorRepository = mock(BdParamDonorRepository.class);
        service = new FirstLevelReviewFormServiceImpl(rlParamRepository, btParamSceenPatinetRepository, bdParamDonorRepository);
    }

    @Test
    void testGetHistoSeqType_shouldReturnSequenceTypes() {
        SequenceTypesProjection projection = mock(SequenceTypesProjection.class);
        when(rlParamRepository.getHistoSequenceTypes()).thenReturn(projection);

        SequenceTypesProjection result = service.getHistoSeqType();
        assertNotNull(result);
        assertEquals(projection, result);
    }

    @Test
    void testGetScreenPatientId_whenNotBTModule_shouldReturnDefault() {
        Map<String, Object> result = service.getScreenPatientId("HA|LAB|");

        assertEquals(Variables.N, result.get("btYn"));
        assertEquals("~", result.get("screenPatientId"));
    }

    @Test
    void testGetScreenPatientId_whenBTModulePresent_shouldReturnFromRepo() {
        Object[] mockData = {"Y", "SP123"};
        when(btParamSceenPatinetRepository.getScreenPatientId()).thenReturn(mockData);

        Map<String, Object> result = service.getScreenPatientId("BT|LAB|");

        assertEquals("Y", result.get("confBloodTypeReqYn"));
        assertEquals("SP123", result.get("screenPatientId"));
    }

    @Test
    void testGetScreenPatientId_whenBTModulePresent_butRepoReturnsNull_shouldReturnDefault() {
        when(btParamSceenPatinetRepository.getScreenPatientId()).thenReturn(null);

        Map<String, Object> result = service.getScreenPatientId("BT|LAB|");

        assertEquals(Variables.N, result.get("confBloodTypeReqYn"));
        assertEquals("~", result.get("screenPatientId"));
    }

    @Test
    void testGetScreenPatientId_whenBTModulePresent_butExceptionOccurs_shouldReturnDefault() {
        when(btParamSceenPatinetRepository.getScreenPatientId()).thenThrow(new RuntimeException("DB error"));

        Map<String, Object> result = service.getScreenPatientId("BT|");

        assertEquals(Variables.N, result.get("confBloodTypeReqYn"));
        assertEquals("~", result.get("screenPatientId"));
    }

    @Test
    void testGetScreenDonorId_whenContainsBD_shouldReturnFromRepo() {
        when(bdParamDonorRepository.getScreenDonorId()).thenReturn("DON123");

        String result = service.getScreenDonorId("BD|LAB|");
        assertEquals("DON123", result);
    }

    @Test
    void testGetScreenDonorId_whenContainsBD_andRepoReturnsNull_shouldReturnDefault() {
        when(bdParamDonorRepository.getScreenDonorId()).thenReturn(null);

        String result = service.getScreenDonorId("BD|");
        assertEquals("~", result);
    }

    @Test
    void testGetScreenDonorId_whenNotContainsBD_shouldReturnDefault() {
        String result = service.getScreenDonorId("HA|LAB|");
        assertEquals("~", result);
    }
}
