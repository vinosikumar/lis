package com.registration.service.impl;

import com.registration.constant.Variables;
import com.registration.dto.SampleTaskDtlDTO;
import com.registration.dto.SampleTaskHdrDTO;
import com.registration.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.registration.model.SampleTaskHdr;
import com.registration.model.SampleTaskDtl;
import com.registration.model.GroupTaskDetail;
import com.registration.model.TaskMast;
import com.registration.model.RequestHeader;
import com.registration.repository.SampleTaskHdrRepository;
import com.registration.repository.SampleTaskDtlRepository;
import com.registration.repository.GroupTaskDetailRepository;
import com.registration.repository.TaskMastRepository;
import com.registration.repository.RlRequestHeaderRepository;
import com.registration.service.InsertSampleService;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;


/**
 * Service implementation for insertion operations related to sample tasks.
 * Contains Java implementation of database procedures.
 */
@Service
@RequiredArgsConstructor
public class InsertSampleServiceImpl implements InsertSampleService {

    private final SampleTaskHdrRepository sampleTaskHdrRepository;
    private final SampleTaskDtlRepository sampleTaskDtlRepository;
    private final GroupTaskDetailRepository groupTaskDetailRepository;
    private final TaskMastRepository taskMastRepository;
    private final RlRequestHeaderRepository requestHeaderRepository;
    private final PostFormsCommitServiceImpl postFormsCommitServiceImpl;

    /**
     * Java implementation of PL/SQL procedure 'insert_sample_task_hdr'.
     * Inserts a record into RL_SAMPLE_TASK_HDR table and calls insertSampleTaskDtl.
     * Original PL/SQL procedure: insert_sample_task_hdr
     */
    @Override
    @Transactional
    public void insertSampleTaskHdr(SampleTaskHdrDTO dto) {
        try {
            // Generate task sequence numbers
            int[] taskSeqs = generateTaskSeqNo(dto.getSampleId(), dto.getFacilityId(), dto.getSpecimenNo());
            int groupTaskSeq = taskSeqs[0];
            String groupAlphaSeq = String.valueOf(taskSeqs[1]);
            String regrossId = "$" + groupTaskSeq + "@" + groupTaskSeq + "#0";

            SampleTaskHdr sampleTaskHdr = new SampleTaskHdr();
            sampleTaskHdr.setSampleId(dto.getSampleId());
            sampleTaskHdr.setBlockSeqNo(dto.getBlockSeq());
            sampleTaskHdr.setGroupTaskCode(dto.getTaskCode());
            sampleTaskHdr.setTransSeqNo(dto.getTransSeq());
            sampleTaskHdr.setTaskIndicator(dto.getTaskInd());
            sampleTaskHdr.setTaskCompletedYn(dto.getTaskCompYn());
            sampleTaskHdr.setSlideLevelCode(dto.getSlideLvlCode());
            sampleTaskHdr.setAnatomySlideNo(dto.getAnatomySlideNo());
            sampleTaskHdr.setAddedById(dto.getCurrentUser());
            sampleTaskHdr.setOperatingFacilityId(dto.getFacilityId());
            sampleTaskHdr.setAddedAtWsNo(dto.getWorkstationNo());
            sampleTaskHdr.setSpecimenNo(Long.valueOf(dto.getSpecimenNo()));
            sampleTaskHdr.setGroupTaskSeqNo(groupTaskSeq);
            sampleTaskHdr.setAlphaGroupTaskSeqNo(groupAlphaSeq);
            sampleTaskHdr.setRegrossId(regrossId);
            sampleTaskHdr.setTaskCompletedYn("N");
            sampleTaskHdr.setCancelledYn("N");
            sampleTaskHdr.setDeletedYn("N");
            sampleTaskHdr.setAddedById(dto.getCurrentUser());
            sampleTaskHdr.setAddedDate(new Date());
            sampleTaskHdr.setModifiedById(dto.getCurrentUser());
            sampleTaskHdr.setModifiedDate(new Date());
            sampleTaskHdr.setAddedAtWsNo(dto.getWorkstationNo());
            sampleTaskHdr.setAddedFacilityId(dto.getFacilityId());
            sampleTaskHdr.setModifiedAtWsNo(dto.getWorkstationNo());
            sampleTaskHdr.setModifiedFacilityId(dto.getFacilityId());
            
            sampleTaskHdrRepository.save(sampleTaskHdr);

            // Create DTO for detail insertion
            SampleTaskDtlDTO dtlDto = SampleTaskDtlDTO.builder()
                .sampleId(dto.getSampleId())
                .taskCode(dto.getTaskCode())
                .groupTaskSeq(dto.getTransSeq())
                .blockSeq(dto.getBlockSeq())
                .taskInd(dto.getTaskInd())
                .taskCompYn(dto.getTaskCompYn())
                .slideLvlCode(dto.getSlideLvlCode())
                .currentUser(dto.getCurrentUser())
                .facilityId(dto.getFacilityId())
                .workstationNo(dto.getWorkstationNo())
                .specimenNo(Long.valueOf(dto.getSpecimenNo()))
                .build();

            // Insert into sample task detail
            insertSampleTaskDtl(dtlDto);
        } catch (Exception e) {
            throw new RuntimeException("Error inserting sample task header", e);
        }
    }

    /**
     * Java implementation of PL/SQL procedure 'gen_task_seqno'.
     * Generates task sequence numbers for a given sample ID.
     * Original PL/SQL procedure: gen_task_seqno
     * 
     * @param sampleId The sample ID
     * @return Array containing [groupTaskSeq, groupAlphaSeq]
     */
	private int[] generateTaskSeqNo(String sampleId, String facilityId, String specimenNo) {
		// Get the maximum group task sequence number for the sample
		int groupTaskSeq = 0;
		int vGroupAlphaSeq = 0;

		Integer maxGroupTaskSeq = sampleTaskHdrRepository.findMaxGroupTaskSeqNoBySampleId(sampleId, facilityId,
				specimenNo);
		if (maxGroupTaskSeq == null) {
			maxGroupTaskSeq = 1; // Default to 1 if no existing records
		}
		Map<String, Object> generateAlphaSequence = postFormsCommitServiceImpl
				.generateAlphaSequence(Math.toIntExact(maxGroupTaskSeq));
		if (generateAlphaSequence != null && !generateAlphaSequence.containsKey("vAlphaSeq")) {
			vGroupAlphaSeq = (int) generateAlphaSequence.get("vAlphaSeq");
		}
		return new int[] { groupTaskSeq, (int) vGroupAlphaSeq };
	}

    /**
     * Java implementation of PL/SQL procedure 'insert_sample_task_dtl'.
     * Inserts records into RL_SAMPLE_TASK_DTL table based on whether the task is a group task or not.
     * For group tasks, it creates detail records for each task in the group.
     * For non-group tasks, it creates a single detail record.
     * Original PL/SQL procedure: insert_sample_task_dtl
     */
    @Transactional
    public void insertSampleTaskDtl(SampleTaskDtlDTO dto) {
        // Get the task master record
        Optional<TaskMast> taskMastOpt = taskMastRepository.findByTaskCodeAndSectionCode(dto.getTaskCode(), "ND");
        if (taskMastOpt.isEmpty()) {
            throw new ResourceNotFoundException(HttpStatus.NOT_FOUND.toString(), "Task master record not found for task code: " + dto.getTaskCode());
        }
        
        TaskMast taskMast = taskMastOpt.get();
        String groupTaskYn = getSlideYn(taskMast.getGroupTaskYn());

        // Get max slide sequence number
        Optional<Integer> maxSlideSeqOpt = sampleTaskDtlRepository.findMaxSlideSeqNoBySpecimenNoAndFacilityIdAndSampleIdAndBlockSeqNo(
            dto.getSpecimenNo(), dto.getFacilityId(), dto.getSampleId(), dto.getBlockSeq());
        int maxSlideSeq = maxSlideSeqOpt.orElse(0);
        
        if ("Y".equals(groupTaskYn)) {
            // Handle group task
            List<GroupTaskDetail> groupTaskDetails = groupTaskDetailRepository.findByGroupTaskCodeAndSectionCode(dto.getTaskCode(), Variables.DEFAULT_SECTION_CODE);
            
            for (GroupTaskDetail detail : groupTaskDetails) {
                Optional<TaskMast> detailTaskMastOpt = taskMastRepository.findByTaskCodeAndSectionCode(detail.getTaskCode(), detail.getSectionCode());
                if (detailTaskMastOpt.isEmpty()) {
                    continue;
                }
                
                TaskMast detailTaskMast = detailTaskMastOpt.get();
                var slideYn = getSlideYn(detailTaskMast.getSlideYn());

                SampleTaskDtl sampleTaskDtl = new SampleTaskDtl();
                sampleTaskDtl.setOperatingFacilityId(dto.getFacilityId());
                sampleTaskDtl.setSpecimenNo(dto.getSpecimenNo());
                sampleTaskDtl.setSampleId(dto.getSampleId());
                sampleTaskDtl.setBlockSeqNo(dto.getBlockSeq());
                sampleTaskDtl.setGroupTaskCode(dto.getTaskCode());
                sampleTaskDtl.setTaskCode(detail.getTaskCode());
                sampleTaskDtl.setGroupTaskSeqNo(dto.getGroupTaskSeq());
                sampleTaskDtl.setTaskSeqNo(detail.getSeqNo());
                sampleTaskDtl.setTaskIndicator(dto.getTaskInd());
                sampleTaskDtl.setTaskOrderedBy(dto.getCurrentUser());
                sampleTaskDtl.setTaskOrderedAt(new Date());
                sampleTaskDtl.setTaskCompletedYn(dto.getTaskCompYn() != null ? dto.getTaskCompYn() : "N");
                sampleTaskDtl.setRegrossId("$" + dto.getGroupTaskSeq() + "@" + dto.getGroupTaskSeq() + "#0");
                sampleTaskDtl.setAddedById(dto.getCurrentUser());
                sampleTaskDtl.setAddedDate(new Date());
                sampleTaskDtl.setModifiedById(dto.getCurrentUser());
                sampleTaskDtl.setModifiedDate(new Date());
                sampleTaskDtl.setAddedAtWsNo(dto.getWorkstationNo());
                sampleTaskDtl.setAddedFacilityId(dto.getFacilityId());
                sampleTaskDtl.setModifiedAtWsNo(dto.getWorkstationNo());
                sampleTaskDtl.setModifiedFacilityId(dto.getFacilityId());
                
                if ("Y".equals(slideYn)) {
                    maxSlideSeq++;
                    sampleTaskDtl.setSlideSeqNo(maxSlideSeq);
                    sampleTaskDtl.setAlphaSlideSeqNo(String.valueOf(maxSlideSeq));
                    sampleTaskDtl.setSlideLevelCode(dto.getSlideLvlCode());
                }
                
                sampleTaskDtlRepository.save(sampleTaskDtl);
            }
        } else {
            // Handle non-group task
            var slideYn = getSlideYn(taskMast.getSlideYn());

            SampleTaskDtl sampleTaskDtl = new SampleTaskDtl();
            sampleTaskDtl.setOperatingFacilityId(dto.getFacilityId());
            sampleTaskDtl.setSpecimenNo(dto.getSpecimenNo());
            sampleTaskDtl.setSampleId(dto.getSampleId());
            sampleTaskDtl.setBlockSeqNo(dto.getBlockSeq());
            sampleTaskDtl.setGroupTaskCode(dto.getTaskCode());
            sampleTaskDtl.setTaskCode(dto.getTaskCode());
            sampleTaskDtl.setGroupTaskSeqNo(dto.getGroupTaskSeq());
            sampleTaskDtl.setTaskSeqNo(dto.getGroupTaskSeq());
            sampleTaskDtl.setTaskIndicator(dto.getTaskInd());
            sampleTaskDtl.setTaskOrderedBy(dto.getCurrentUser());
            sampleTaskDtl.setTaskOrderedAt(new Date());
            sampleTaskDtl.setTaskCompletedYn(dto.getTaskCompYn() != null ? dto.getTaskCompYn() : "N");
            sampleTaskDtl.setRegrossId("$" + dto.getGroupTaskSeq() + "@" + dto.getGroupTaskSeq() + "#0");
            sampleTaskDtl.setAddedById(dto.getCurrentUser());
            sampleTaskDtl.setAddedDate(new Date());
            sampleTaskDtl.setModifiedById(dto.getCurrentUser());
            sampleTaskDtl.setModifiedDate(new Date());
            sampleTaskDtl.setAddedAtWsNo(dto.getWorkstationNo());
            sampleTaskDtl.setAddedFacilityId(dto.getFacilityId());
            sampleTaskDtl.setModifiedAtWsNo(dto.getWorkstationNo());
            sampleTaskDtl.setModifiedFacilityId(dto.getFacilityId());

            if ("Y".equals(slideYn)) {
                maxSlideSeq++;
                sampleTaskDtl.setSlideSeqNo(maxSlideSeq);
                sampleTaskDtl.setAlphaSlideSeqNo(String.valueOf(maxSlideSeq));
            }

            sampleTaskDtlRepository.save(sampleTaskDtl);
        }
    }

    private static String getSlideYn(String taskMast) {
        return taskMast != null ? taskMast : "N";
    }

    /**
     * Java implementation of PL/SQL procedure 'get_transaction_seq'.
     * Gets the next transaction sequence number for a specimen and locks the record for update.
     * If no record exists or next_trans_seq_no is null, returns 1 as default value.
     * Original PL/SQL procedure: get_transaction_seq
     * 
     * @param specimenNo The specimen number
     * @param facilityId The operating facility ID
     * @return The next transaction sequence number
     * @throws RuntimeException if there's an error accessing the database
     */
    @Transactional
    public Long getTransactionSeq(Long specimenNo, String facilityId) {
        try {
            Optional<RequestHeader> requestHeaderOpt = requestHeaderRepository
                .findRequestHeaderForUpdate(specimenNo, facilityId);
            
            if (requestHeaderOpt.isEmpty()) {
                return 1L;
            }
            
            RequestHeader requestHeader = requestHeaderOpt.get();
            Integer nextTransSeqNo = requestHeader.getNextTransSeqNo();
            
            return nextTransSeqNo != null ? nextTransSeqNo.longValue() : 1L;
            
        } catch (Exception e) {
            throw new RuntimeException("Error getting transaction sequence number for specimen " + specimenNo, e);
        }
    }
} 