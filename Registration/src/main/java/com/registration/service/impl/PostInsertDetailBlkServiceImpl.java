package com.registration.service.impl;


import com.registration.client.ApiService;
import com.registration.config.ApiEndpoints;
import com.registration.constant.Variables;
import com.registration.dto.SampleTaskHdrDTO;
import com.registration.dto.TaskDTO;
import com.registration.enums.YesOrNoValue;
import com.registration.model.SampleTaskDetails;
import com.registration.repository.RLSampleDetailsRepository;
import com.registration.repository.RlDefaultTasksRepository;
import com.registration.repository.SampleTaskDetailsRepository;
import com.registration.repository.SectionCodeRepository;
import com.registration.service.InsertSampleService;
import com.registration.service.PostInsertDetailBlkService;
import com.registration.service.PreInsertHeaderService;
import com.registration.service.RegistrationService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;


import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.*;

import static com.registration.constant.Variables.VAR_AT;
import static com.registration.constant.Variables.VAR_SA;

@Slf4j
@Service
@RequiredArgsConstructor
public class PostInsertDetailBlkServiceImpl implements PostInsertDetailBlkService {
    private final RegistrationService registrationService;
    private final RlDefaultTasksRepository rlDefaultTasksRepository;
    private final RegistrationServiceImpl registrationServiceImpl;
    private final SampleTaskDetailsRepository sampleTaskDetailsRepository;
    private final InsertSampleService insertSampleService;
    private final PreInsertHeaderService preInsertHeaderService;
    private final RLSampleDetailsRepository rlSampleDetailsRepository;
    private final ApiService apiService;
    private final ApiEndpoints apiEndpoints;
    private final SectionCodeRepository sectionCodeRepository;

    public void postinsertDetailBlock(String patientId, String specimenNo, String testCode, String facilityId, String userId, String sectionCode, String workStationNumber) throws IOException, InterruptedException {
        String lDefaultExists = "N";
        Map<String, Object> sectionDescMap = new HashMap<>();
        String ndHmcYnUrl = UriComponentsBuilder.fromUriString(apiEndpoints.getPatient())
                        .pathSegment("api", "external-patient", "ndHmcYn").toUriString();
        HttpResponse<String> ndHmcYnResponse = apiService.makeApiCallForGet(ndHmcYnUrl);
        String ndHmcYn = ndHmcYnResponse.body();

        Optional<Map<String, Object>> optionalMap = sectionCodeRepository.findSectionCodeDetails(sectionCode);
        if (optionalMap.isPresent()) {
            sectionDescMap = optionalMap.get();
        }
        String ndUseSampleAnatomyInd = sectionDescMap.containsKey("useSampleAnatomyInd") ? String.valueOf(sectionDescMap.getOrDefault("useSampleAnatomyInd", null)) : null;

        registrationService.updateProcedureCoding(patientId, Long.valueOf(specimenNo), testCode, facilityId, "Q", ndHmcYn);

        if (VAR_AT.equals(ndUseSampleAnatomyInd) || VAR_SA.equals(ndUseSampleAnatomyInd)) {
            insertDefaultTaskAll(testCode, specimenNo, sectionCode, facilityId, userId, lDefaultExists, workStationNumber);
        }
    }

    /**
     * Procedure : INSERT_DEFAULT_TASKS_ALL
     * Inserts default tasks for a given test code, specimen number, section code, facility ID, and user ID.
     * This method retrieves tasks specific to the provided test code as well as tasks for all test codes
     * and combines them into a unique set of tasks.
     * The method retrieves:
     * - Tasks specific to the test code and anatomy sites.
     * - Tasks applicable for all test codes and anatomy sites.
     * The two lists of tasks are combined into a `Set` to ensure uniqueness and prevent duplicate tasks.
     *
     * @param testCode      The test code for which tasks are to be retrieved.
     * @param specimenNo     The specimen number associated with the tasks.
     * @param sectionCode  The section code for the tasks.
     * @param facilityId     The facility ID where the tasks will be inserted.
     * @param userId         The ID of the user performing the operation.
     */
    @Transactional
    public void insertDefaultTaskAll(String testCode, String specimenNo, String sectionCode, String facilityId, String userId, String lDefaultExists, String workStationNumber){
        Long transSeq;
        List<TaskDTO> tasksForTestCode = rlDefaultTasksRepository.findTasksForTestCode(sectionCode, testCode); /* any task specific to test code and for all anatomy sites */
        List<TaskDTO> tasksForAllTestCodes = rlDefaultTasksRepository.findTasksForAllTestCodes(sectionCode); /* any task for all test codes and anatomy sites */
        Set<TaskDTO> uniqueResults = new HashSet<>(tasksForTestCode);
        uniqueResults.addAll(tasksForAllTestCodes);
        for(TaskDTO task : uniqueResults){
            lDefaultExists = YesOrNoValue.YES.getValue();

            transSeq = insertSampleService.getTransactionSeq(Long.valueOf(specimenNo), facilityId);
            preInsertHeaderService.updateNextTransSeq(transSeq, specimenNo, facilityId);

            SampleTaskDetails taskDetails = new SampleTaskDetails();
            taskDetails.setOperatingFacilityId(facilityId);
            taskDetails.setSpecimenNo(Long.valueOf(specimenNo));
            taskDetails.setSectionCode(sectionCode);
            taskDetails.setSampleId(Variables.VAR_A);
            taskDetails.setGroupTaskCode(task.getTaskCode());
            taskDetails.setTransSeqNo(transSeq);
            taskDetails.setTaskIndicator(Variables.VAR_SP);
            taskDetails.setAffectedInd(Variables.VAR_SA);
            taskDetails.setAddedAtWsNo(workStationNumber);
            taskDetails.setAddedFacilityId(facilityId);
            taskDetails.setModifiedAtWsNo(workStationNumber);
            taskDetails.setModifiedFacilityId(facilityId);
            taskDetails.setAddedById(userId);
            taskDetails.setAddedDate(new Date());
            taskDetails.setModifiedById(userId);
            taskDetails.setModifiedDate(new Date());
            sampleTaskDetailsRepository.save(taskDetails);
            int count = sampleTaskDetailsRepository.countBySpecimenNoAndFacilityId(specimenNo, facilityId);
            if("Y".equals(lDefaultExists) && count == 0){
                insertRecIntoSample(facilityId,  Long.valueOf(specimenNo), "A", sectionCode, userId, workStationNumber);
            }
            insertSampleService.insertSampleTaskHdr(SampleTaskHdrDTO.builder()
                    .sampleId(Variables.VAR_A)
                    .taskCode(task.getTaskCode())
                    .transSeq(transSeq)
                    .taskInd(Variables.VAR_SP)
                    .taskCompYn("")
                    .slideLvlCode("")
                    .anatomySlideNo("")
                    .currentUser(userId)
                    .facilityId(facilityId)
                    .workstationNo(workStationNumber)
                    .build());

        }
    }

    /**
     * Inserts a record into the sample details table for the given sample ID.
     * This is an implementation of the insert_rec_into_sample procedure from RLTREQST_fmb.xml.
     *
     * @param facilityId the unique identifier of the facility
     * @param specimenNo the specimen number
     * @param sampleId the unique identifier of the sample
     * @param sectionCode the section code
     * @param userId the user identifier
     * @param wsNo the workstation number
     */
    public void insertRecIntoSample(String facilityId, Long specimenNo, String sampleId, String sectionCode, String userId, String wsNo) {
        rlSampleDetailsRepository.insertSampleDetail(facilityId, specimenNo, sampleId, sectionCode, userId, wsNo);
    }

}
