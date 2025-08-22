package com.registration.service.impl;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.registration.client.ApiService;
import com.registration.config.ApiEndpoints;
import com.registration.dto.SubmitRegistrationRequestDTO;
import com.registration.repository.BdLabScreenTestHdrRepository;
import com.registration.repository.BtLabScreenTestDtlRepository;
import com.registration.repository.OROrderRepository;
import com.registration.repository.RlRequestHeaderRepository;
import com.registration.service.InsertReflexTestService;
import com.registration.service.RegistrationService;

@ExtendWith(MockitoExtension.class)
class PostInsertHeaderBlkServiceImplTest {

    @Mock
    private BtLabScreenTestDtlRepository btLabScreenTestDtlRepository;

    @Mock
    private BdLabScreenTestHdrRepository bdLabScreenTestHdrRepository;

    @Mock
    private RegistrationService registrationService;

    @Mock
    private RlRequestHeaderRepository rlRequestHeaderRepository;

    @Mock
    private OROrderRepository orOrderRepository;

    @Mock
    private PreInsertDetailBlockImpl preInsertDetailBlockImpl;

    @Mock
    private ApiService apiService;

    @Mock
    private ApiEndpoints apiEndpoints;

    @Mock
    private InsertReflexTestService insertReflexTestService;

    @Mock
    private HttpResponse<String> httpResponse;

    @InjectMocks
    private PostInsertHeaderBlkServiceImpl postInsertHeaderBlkService;

    private SubmitRegistrationRequestDTO registrationRequest;
    private static final String TEST_SPECIMEN_NO = "SPEC123";
    private static final String TEST_FACILITY_ID = "FAC123";
    private static final String TEST_USER_ID = "USER123";
    private static final String TEST_ORDER_ID = "ORD123";
    private static final String TEST_MACHINE_NAME = "MACHINE123";

    @BeforeEach
    void setUp() {
        registrationRequest = new SubmitRegistrationRequestDTO();
        registrationRequest.setSpecimenNo(TEST_SPECIMEN_NO);
        registrationRequest.setOrderedFacilityId(TEST_FACILITY_ID);
        registrationRequest.setUser(TEST_USER_ID);
        registrationRequest.setOrderId(TEST_ORDER_ID);

    }

    @Test
    @DisplayName("Test handlePostInsert with BD module and donor specimen")
    void testHandlePostInsertWithBdModuleAndDonorSpecimen() throws IOException, InterruptedException {
        // Arrange
        Map<String, Object> screenDetails = new HashMap<>();
        screenDetails.put("unitNumber", "UNIT123");
        screenDetails.put("productCode", "PROD123");
        screenDetails.put("sampleType", "PT");

        when(rlRequestHeaderRepository.getDonorSpecimenValue(TEST_SPECIMEN_NO)).thenReturn("Y");
        when(registrationService.getScreenUnitDetails(TEST_SPECIMEN_NO, TEST_FACILITY_ID))
                .thenReturn(screenDetails);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        when(httpResponse.body()).thenReturn("N");
        when(registrationService.getOperationalModules(TEST_FACILITY_ID))
                .thenReturn("BD|");
        when(btLabScreenTestDtlRepository.countBdLabScreenTests("UNIT123", "PROD123", "PT"))
                .thenReturn(0);

        // Act
        postInsertHeaderBlkService.handlePostInsert(registrationRequest);

        // Assert
        verify(rlRequestHeaderRepository).getDonorSpecimenValue(TEST_SPECIMEN_NO);
        verify(registrationService).getScreenUnitDetails(TEST_SPECIMEN_NO, TEST_FACILITY_ID);
        verify(btLabScreenTestDtlRepository).countBdLabScreenTests("UNIT123", "PROD123", "PT");
        verify(bdLabScreenTestHdrRepository).findBdLabScreenTestHdrForUpdate("UNIT123", "PROD123", "PT");
        verify(bdLabScreenTestHdrRepository).updateBdLabScreenTestHdrStatus("UNIT123", "PROD123", "PT");
    }

    @Test
    @DisplayName("Test handlePostInsert with BT module and non-HMC")
    void testHandlePostInsertWithBtModuleAndNonHmc() throws IOException, InterruptedException {
        // Arrange
        Map<String, Object> screenDetails = new HashMap<>();
        screenDetails.put("unitNumber", "UNIT123");
        screenDetails.put("productCode", "PROD123");
        screenDetails.put("sampleType", "PT");

        when(rlRequestHeaderRepository.getDonorSpecimenValue(TEST_SPECIMEN_NO)).thenReturn("N");
        when(registrationService.getScreenUnitDetails(TEST_SPECIMEN_NO, TEST_FACILITY_ID))
                .thenReturn(screenDetails);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        when(httpResponse.body()).thenReturn("N");
        when(registrationService.getOperationalModules(TEST_FACILITY_ID))
                .thenReturn("BT|");
        when(btLabScreenTestDtlRepository.countBtLabScreenTests("UNIT123", "PROD123"))
                .thenReturn(0);

        // Act
        postInsertHeaderBlkService.handlePostInsert(registrationRequest);

        // Assert
        verify(rlRequestHeaderRepository).getDonorSpecimenValue(TEST_SPECIMEN_NO);
        verify(registrationService).getScreenUnitDetails(TEST_SPECIMEN_NO, TEST_FACILITY_ID);
        verify(btLabScreenTestDtlRepository).countBtLabScreenTests("UNIT123", "PROD123");
        verify(bdLabScreenTestHdrRepository).findBtLabScreenTestHdrForUpdate("UNIT123", "PROD123");
        verify(bdLabScreenTestHdrRepository).updateBtLabScreenTestHdrStatus("UNIT123", "PROD123");
    }

    @Test
    @DisplayName("Test handlePostInsert with category number update")
    void testHandlePostInsertWithCategoryNumber() throws IOException, InterruptedException {
        // Arrange
        Map<String, Object> screenDetails = new HashMap<>();
        screenDetails.put("unitNumber", "UNIT123");
        screenDetails.put("productCode", "PROD123");
        screenDetails.put("sampleType", "PT");

        registrationRequest.setCategoryCode("CAT");
        registrationRequest.setCategoryYear("2024");
        registrationRequest.setCategoryNumber("123");
        registrationRequest.setWorkStationNo(TEST_MACHINE_NAME);

        when(rlRequestHeaderRepository.getDonorSpecimenValue(TEST_SPECIMEN_NO)).thenReturn("N");
        when(registrationService.getScreenUnitDetails(TEST_SPECIMEN_NO, TEST_FACILITY_ID))
                .thenReturn(screenDetails);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        when(httpResponse.body()).thenReturn("N");
        when(registrationService.getOperationalModules(TEST_FACILITY_ID))
                .thenReturn("");

        // Act
        postInsertHeaderBlkService.handlePostInsert(registrationRequest);

        // Assert
        verify(orOrderRepository).updateOrderTable(
                TEST_ORDER_ID,
                "CAT/2024/123",
                TEST_USER_ID,
                TEST_MACHINE_NAME
        );

    }

    @Test
    @DisplayName("Test handlePostInsert with null category components")
    void testHandlePostInsertWithNullCategoryComponents() throws IOException, InterruptedException {
        // Arrange
        Map<String, Object> screenDetails = new HashMap<>();
        screenDetails.put("unitNumber", "UNIT123");
        screenDetails.put("productCode", "PROD123");
        screenDetails.put("sampleType", "PT");

        registrationRequest.setCategoryCode(null);
        registrationRequest.setCategoryYear(null);
        registrationRequest.setCategoryNumber(null);

        when(rlRequestHeaderRepository.getDonorSpecimenValue(TEST_SPECIMEN_NO)).thenReturn("N");
        when(registrationService.getScreenUnitDetails(TEST_SPECIMEN_NO, TEST_FACILITY_ID))
                .thenReturn(screenDetails);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        when(httpResponse.body()).thenReturn("N");
        when(registrationService.getOperationalModules(TEST_FACILITY_ID))
                .thenReturn("");

        // Act
        postInsertHeaderBlkService.handlePostInsert(registrationRequest);

        // Assert
        verify(orOrderRepository, never()).updateOrderTable(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Test handlePostInsert with partial category components")
    void testHandlePostInsertWithPartialCategoryComponents() throws IOException, InterruptedException {
        // Arrange
        Map<String, Object> screenDetails = new HashMap<>();
        screenDetails.put("unitNumber", "UNIT123");
        screenDetails.put("productCode", "PROD123");
        screenDetails.put("sampleType", "PT");

        registrationRequest.setCategoryCode("CAT");
        registrationRequest.setCategoryYear(null);
        registrationRequest.setCategoryNumber("123");
        registrationRequest.setWorkStationNo("MACHINE123");

        when(rlRequestHeaderRepository.getDonorSpecimenValue(TEST_SPECIMEN_NO)).thenReturn("N");
        when(registrationService.getScreenUnitDetails(TEST_SPECIMEN_NO, TEST_FACILITY_ID))
                .thenReturn(screenDetails);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        when(httpResponse.body()).thenReturn("N");
        when(registrationService.getOperationalModules(TEST_FACILITY_ID))
                .thenReturn("");

        // Act
        postInsertHeaderBlkService.handlePostInsert(registrationRequest);

        // Assert
        verify(orOrderRepository).updateOrderTable(
                TEST_ORDER_ID,
                "CAT/123",
                TEST_USER_ID,
                TEST_MACHINE_NAME
        );

    }

    @Test
    @DisplayName("Test handlePostInsert with existing BD lab screen tests")
    void testHandlePostInsertWithExistingBdLabScreenTests() throws IOException, InterruptedException {
        // Arrange
        Map<String, Object> screenDetails = new HashMap<>();
        screenDetails.put("unitNumber", "UNIT123");
        screenDetails.put("productCode", "PROD123");
        screenDetails.put("sampleType", "PT");

        when(rlRequestHeaderRepository.getDonorSpecimenValue(TEST_SPECIMEN_NO)).thenReturn("Y");
        when(registrationService.getScreenUnitDetails(TEST_SPECIMEN_NO, TEST_FACILITY_ID))
                .thenReturn(screenDetails);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        when(httpResponse.body()).thenReturn("N");
        when(registrationService.getOperationalModules(TEST_FACILITY_ID))
                .thenReturn("BD|");
        when(btLabScreenTestDtlRepository.countBdLabScreenTests("UNIT123", "PROD123", "PT"))
                .thenReturn(1);

        // Act
        postInsertHeaderBlkService.handlePostInsert(registrationRequest);

        // Assert
        verify(btLabScreenTestDtlRepository).countBdLabScreenTests("UNIT123", "PROD123", "PT");
        verify(bdLabScreenTestHdrRepository, never()).findBdLabScreenTestHdrForUpdate(anyString(), anyString(), anyString());
        verify(bdLabScreenTestHdrRepository, never()).updateBdLabScreenTestHdrStatus(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Test handlePostInsert with existing BT lab screen tests")
    void testHandlePostInsertWithExistingBtLabScreenTests() throws IOException, InterruptedException {
        // Arrange
        Map<String, Object> screenDetails = new HashMap<>();
        screenDetails.put("unitNumber", "UNIT123");
        screenDetails.put("productCode", "PROD123");
        screenDetails.put("sampleType", "PT");

        when(rlRequestHeaderRepository.getDonorSpecimenValue(TEST_SPECIMEN_NO)).thenReturn("N");
        when(registrationService.getScreenUnitDetails(TEST_SPECIMEN_NO, TEST_FACILITY_ID))
                .thenReturn(screenDetails);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        when(httpResponse.body()).thenReturn("N");
        when(registrationService.getOperationalModules(TEST_FACILITY_ID))
                .thenReturn("BT|");
        when(btLabScreenTestDtlRepository.countBtLabScreenTests("UNIT123", "PROD123"))
                .thenReturn(1);

        // Act
        postInsertHeaderBlkService.handlePostInsert(registrationRequest);

        // Assert
        verify(btLabScreenTestDtlRepository).countBtLabScreenTests("UNIT123", "PROD123");
        verify(bdLabScreenTestHdrRepository, never()).findBtLabScreenTestHdrForUpdate(anyString(), anyString());
        verify(bdLabScreenTestHdrRepository, never()).updateBtLabScreenTestHdrStatus(anyString(), anyString());
    }

    @Test
    @DisplayName("Test handlePostInsert with HMC status")
    void testHandlePostInsertWithHmcStatus() throws IOException, InterruptedException {
        // Arrange
        Map<String, Object> screenDetails = new HashMap<>();
        screenDetails.put("unitNumber", "UNIT123");
        screenDetails.put("productCode", "PROD123");
        screenDetails.put("sampleType", "PT");

        when(rlRequestHeaderRepository.getDonorSpecimenValue(TEST_SPECIMEN_NO)).thenReturn("N");
        when(registrationService.getScreenUnitDetails(TEST_SPECIMEN_NO, TEST_FACILITY_ID))
                .thenReturn(screenDetails);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        when(httpResponse.body()).thenReturn("Y");
        when(registrationService.getOperationalModules(TEST_FACILITY_ID))
                .thenReturn("BT|");

        // Act
        postInsertHeaderBlkService.handlePostInsert(registrationRequest);

        // Assert
        verify(btLabScreenTestDtlRepository, never()).countBtLabScreenTests(anyString(), anyString());
        verify(bdLabScreenTestHdrRepository, never()).findBtLabScreenTestHdrForUpdate(anyString(), anyString());
        verify(bdLabScreenTestHdrRepository, never()).updateBtLabScreenTestHdrStatus(anyString(), anyString());
    }

    @Test
    @DisplayName("Test handlePostInsert with missing screenDetails keys and no BD module")
    void testHandlePostInsertWithNullScreenDetailsAndNoBdMatch() throws IOException, InterruptedException {
        // Arrange
        Map<String, Object> screenDetails = new HashMap<>(); // No keys = triggers null/default logic

        when(rlRequestHeaderRepository.getDonorSpecimenValue(TEST_SPECIMEN_NO)).thenReturn("Y");
        when(registrationService.getScreenUnitDetails(TEST_SPECIMEN_NO, TEST_FACILITY_ID)).thenReturn(screenDetails);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        when(httpResponse.body()).thenReturn("N");
        when(registrationService.getOperationalModules(TEST_FACILITY_ID)).thenReturn("UNKNOWN|MODULE");

        // Act
        postInsertHeaderBlkService.handlePostInsert(registrationRequest);

        // Assert
        verify(rlRequestHeaderRepository).getDonorSpecimenValue(TEST_SPECIMEN_NO);
        verify(registrationService).getScreenUnitDetails(TEST_SPECIMEN_NO, TEST_FACILITY_ID);

        // Confirm BD block not called due to BD_MODULE not found
        verify(btLabScreenTestDtlRepository, never()).countBdLabScreenTests(any(), any(), any());
        verify(bdLabScreenTestHdrRepository, never()).updateBdLabScreenTestHdrStatus(any(), any(), any());
    }

    @Test
    @DisplayName("Test handlePostInsert skips BD block when donorSpecimenYn is not Y")
    void testHandlePostInsertSkipsBdWhenDonorSpecimenIsNotY() throws IOException, InterruptedException {
        // Arrange
        Map<String, Object> screenDetails = new HashMap<>();
        screenDetails.put("unitNumber", "UNIT123");
        screenDetails.put("productCode", "PROD123");
        screenDetails.put("sampleType", "PT");

        when(rlRequestHeaderRepository.getDonorSpecimenValue(TEST_SPECIMEN_NO)).thenReturn("N"); // not Y
        when(registrationService.getScreenUnitDetails(TEST_SPECIMEN_NO, TEST_FACILITY_ID))
                .thenReturn(screenDetails);
        when(apiService.makeApiCallForGet(anyString())).thenReturn(httpResponse);
        when(httpResponse.body()).thenReturn("N");
        when(registrationService.getOperationalModules(TEST_FACILITY_ID)).thenReturn("BD|"); // BD is present

        // Act
        postInsertHeaderBlkService.handlePostInsert(registrationRequest);

        // Assert: BD logic skipped due to donorSpecimenYn != Y
        verify(btLabScreenTestDtlRepository, never()).countBdLabScreenTests(any(), any(), any());
        verify(bdLabScreenTestHdrRepository, never()).updateBdLabScreenTestHdrStatus(any(), any(), any());
    }


} 