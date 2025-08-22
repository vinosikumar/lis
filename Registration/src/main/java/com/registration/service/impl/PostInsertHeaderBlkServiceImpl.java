package com.registration.service.impl;

import com.registration.client.ApiService;
import com.registration.config.ApiEndpoints;
import com.registration.dto.SubmitRegistrationRequestDTO;
import com.registration.repository.BdLabScreenTestHdrRepository;
import com.registration.repository.BtLabScreenTestDtlRepository;
import com.registration.repository.OROrderRepository;
import com.registration.repository.RlRequestHeaderRepository;
import com.registration.service.InsertReflexTestService;
import com.registration.service.PostInsertHeaderBlkService;
import com.registration.service.RegistrationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostInsertHeaderBlkServiceImpl  implements PostInsertHeaderBlkService {

    private final BtLabScreenTestDtlRepository btLabScreenTestDtlRepository;
    private final BdLabScreenTestHdrRepository bdLabScreenTestHdrRepository;
    private final RegistrationService registrationService;
    private final RlRequestHeaderRepository rlRequestHeaderRepository;
    private final OROrderRepository orOrderRepository;
    private final PreInsertDetailBlockImpl preInsertDetailBlockImpl;
    private final ApiService apiService;
    private final ApiEndpoints apiEndpoints;
    private final InsertReflexTestService insertReflexTestService;
    private static final String BD_MODULE = "BD|";
    private static final String BT_MODULE = "BT|";


    /**
     * Handles the post-insert operations for a submitted registration request.
     * <p>
     * This method performs the following operations:
     * <ul>
     *   <li>Retrieves donor specimen value from the repository.</li>
     *   <li>Fetches screen unit details based on specimen number and facility ID.</li>
     *   <li>Makes an API call to retrieve external patient data (HMC status).</li>
     *   <li>Updates the order table with the category number if applicable.</li>
     *   <li>Processes BD and BT module-specific operations.</li>
     * </ul>
     * </p>
     *
     * @param registrationRequestDTO The registration request containing specimen and facility details.
     * @throws IOException          If an error occurs while making an API call.
     * @throws InterruptedException If the API call is interrupted.
     */
    @Transactional
    public void handlePostInsert(SubmitRegistrationRequestDTO registrationRequestDTO) throws IOException, InterruptedException {

    	    String machineName = registrationRequestDTO.getWorkStationNo();
    	    // Retrieve donor specimen value from the repository
            String donorSpecimenYn = rlRequestHeaderRepository.getDonorSpecimenValue(registrationRequestDTO.getSpecimenNo());

            // Fetch screen unit details based on specimen number and facility ID
            Map<String, Object> screenDetails = registrationService.getScreenUnitDetails(registrationRequestDTO.getSpecimenNo(),
                    registrationRequestDTO.getOrderedFacilityId());

            String unitNo = screenDetails.get("unitNumber") != null ? screenDetails.get("unitNumber").toString() : null;
            String productCode = screenDetails.get("productCode") != null ? screenDetails.get("productCode").toString() : null;
            String sampleType = screenDetails.get("sampleType") != null ? screenDetails.get("sampleType").toString() : "PT";

            // Make an API call to retrieve HMC status
            HttpResponse<String> ndHmcYnResponse = apiService.makeApiCallForGet(
                    apiEndpoints.getPatient() + "api/external-patient/ndHmcYn");
            String hmcYn = ndHmcYnResponse.body();

            // Retrieve operational modules for the given facility ID
            String operationalModules = registrationService.getOperationalModules(registrationRequestDTO.getOrderedFacilityId());

            // Update category number in the order if applicable
            String categoryNumberStr = buildCategoryNumber(registrationRequestDTO.getCategoryCode(),
                    registrationRequestDTO.getCategoryYear(),
                    registrationRequestDTO.getCategoryNumber());
            if (categoryNumberStr != null) {
                orOrderRepository.updateOrderTable(registrationRequestDTO.getOrderId(), categoryNumberStr, registrationRequestDTO.getUser(), machineName);
            }

            // Handle BD module operations if conditions are met
            if (operationalModules.contains(BD_MODULE) && "Y".equals(donorSpecimenYn)) {
                handleBdLabScreenTests(unitNo, productCode, sampleType);
            }

            // Handle BT module operations if conditions are met
            if (operationalModules.contains(BT_MODULE) && !"Y".equals(hmcYn)) {
                handleBtLabScreenTests(unitNo, productCode);
            }

    }


    private String buildCategoryNumber(String categoryCode, String categoryYear, String categoryNumber) {
        StringBuilder builder = new StringBuilder();

        if (categoryCode != null) {
            builder.append(categoryCode).append('/');
        }

        if (categoryYear != null) {
            builder.append(categoryYear).append('/');
        }

        if (categoryNumber != null) {
            builder.append(categoryNumber);
        }

        return !builder.isEmpty() ? builder.toString() : null;
    }

    /**
     * Handles BD lab screen tests by checking if any existing tests are present for the given unit number, product code,
     * and sample type. If no tests are found, it updates the BD Lab Screen Test Header status.
     *
     * @param unitNo     The unit number associated with the lab test.
     * @param productCode The product code related to the lab test.
     * @param sampleType  The type of sample being tested.
     */
    public void handleBdLabScreenTests(String unitNo, String productCode, String sampleType) throws IOException {
        // Check if BD lab screen tests already exist for the given parameters
        int count = btLabScreenTestDtlRepository.countBdLabScreenTests(unitNo, productCode, sampleType);

        if (count == 0) {
            // Lock the BD lab screen test header record for update
            bdLabScreenTestHdrRepository.findBdLabScreenTestHdrForUpdate(unitNo, productCode, sampleType);

            // Update the BD lab screen test header status
            bdLabScreenTestHdrRepository.updateBdLabScreenTestHdrStatus(unitNo, productCode, sampleType);
        }
    }

    /**
     * Handles BT lab screen tests by checking if any existing tests are present for the given unit number and product code.
     * If no tests are found, it updates the BT Lab Screen Test Header status.
     *
     * @param unitNo      The unit number associated with the lab test.
     * @param productCode The product code related to the lab test.
     */
    public void handleBtLabScreenTests(String unitNo, String productCode) throws IOException {
        // Check if BT lab screen tests already exist for the given parameters
        int count = btLabScreenTestDtlRepository.countBtLabScreenTests(unitNo, productCode);

        if (count == 0) {
            // Lock the BT lab screen test header record for update
            bdLabScreenTestHdrRepository.findBtLabScreenTestHdrForUpdate(unitNo, productCode);

            // Update the BT lab screen test header status
            bdLabScreenTestHdrRepository.updateBtLabScreenTestHdrStatus(unitNo, productCode);
        }
    }
}
