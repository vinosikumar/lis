package com.first_review.service.impl;

import com.emlis.common.repository.AllowableCommentCodeRepository;
import com.emlis.common.repository.RlPatientClinicalTextRepository;
import com.first_review.constant.FirstReviewVariables;
import com.first_review.dto.ListOfResultCommentsDTO;
import com.first_review.dto.ResultCommentDTO;
import com.first_review.exception.ResourceNotFoundException;
import com.first_review.repository.PatientRbcPhenotypeRepository;
import com.first_review.service.CommentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final PatientRbcPhenotypeRepository patientRbcPhenotypeRepository;
    private final AllowableCommentCodeRepository allowableCommentCodeRepository;
    private final RlPatientClinicalTextRepository rlPatientClinicalTextRepository;

    /**
     * LOV - CNTRLBLK_RESULT_COMM_LOV2 Fetches a list of result comments for a
     * specific section code, test code, and language ID. The method retrieves the
     * result comments from the database using the specified parameters, processes
     * them, and maps them to a list of {@link ListOfResultCommentsDTO} objects. If
     * no data is found for the given test code, the method will return an empty
     * list.
     *
     * @return a list of {@link ListOfResultCommentsDTO} objects containing the
     *         result comments
     * @throws ResourceNotFoundException if any of the input parameters are null or
     *                                   empty
     */
    @Override
    public List<ListOfResultCommentsDTO> getListOfResultComments(String sectionCode, String testCode, String languageId,
                                                                 String searchKeyword, String specimenNo) {
        List<Object[]> resultComments = patientRbcPhenotypeRepository.getResultComments(sectionCode, testCode,
                languageId, searchKeyword);

        boolean isResultEmpty = ObjectUtils.isEmpty(resultComments);

        if (searchKeyword != null && isResultEmpty) {
            throw new ResourceNotFoundException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Invalid comment code");
        }

        if (isResultEmpty) {
            log.warn("No result comments found for sectionCode: {}, testCode: {}, languageId: {}", sectionCode,
                    testCode, languageId);

            return List.of();
        }

        return resultComments.stream().map(this::mapRowToResultCommentsDTO).toList();
    }

    /**
     *
     * WHEN-BUTTON-PRESSED FROM CLOSE BUTTON OF COMMENTS PAGE
     * Handles the logic when the close button is clicked in the comment screen.
     *
     * @param resultCommentDTO the DTO containing result comment data
     * @return a map containing the updated result comment fields
     * @throws IllegalArgumentException if resultCommentDTO is null
     */
    public Map<String, Object> whenClickCloseInComment(ResultCommentDTO resultCommentDTO) {
        Map<String, Object> resultcommentMap = setCommentScrToTbl(resultCommentDTO);
        log.debug("Exiting whenClickCloseInComment with output: {}", resultcommentMap);
        return resultcommentMap;
    }


    /**
     * PROCEDURE NAME: SET_COMMENT_SCR_TO_TBL
     * Maps the result comment details from the given DTO to a detail block map.
     *
     * @param resultCommentDTO the DTO containing result comment data
     * @return a map containing mapped result comment fields
     * @throws IllegalArgumentException if resultCommentDTO is null
     */
    private Map<String, Object> setCommentScrToTbl(ResultCommentDTO resultCommentDTO) {


        log.debug("Entering setCommentScrToTbl with input: {}", resultCommentDTO);

        Map<String, Object> detailBlkMap = new HashMap<>();
        detailBlkMap.put("resultCommentCode2", resultCommentDTO.getResultCommentCode2());
        detailBlkMap.put("resultCommentCode3", resultCommentDTO.getResultCommentCode3());
        detailBlkMap.put("resultCommentCode4", resultCommentDTO.getResultCommentCode4());
        detailBlkMap.put("resultCommentDesc2", resultCommentDTO.getResultCommentDesc2());
        detailBlkMap.put("resultCommentDesc3", resultCommentDTO.getResultCommentDesc3());
        detailBlkMap.put("resultCommentDesc4", resultCommentDTO.getResultCommentDesc4());

        log.debug("Exiting setCommentScrToTbl with output: {}", detailBlkMap);

        return detailBlkMap;
    }


    /**
     * Procedure : RESULT_COMMENT_CRITICAL_CHECK
     * Determines whether a result comment code for a given test is considered critical.
     * <p>
     * This method queries the {@code allowableCommentCodeRepository} to check if the provided
     * result comment code is marked as requiring notification (i.e., critical). Based on the
     * {@code notifyYn} value retrieved, it returns a corresponding indicator string.
     * </p>
     *
     * @param testCode           The code of the test for which the result comment is being checked.
     * @param pResultCommentCode The result comment code to evaluate.
     * @return {@code "CRITICAL_RANGE_YN_VA"} if the comment is marked for notification (i.e., critical),
     * otherwise {@code "NORMAL_VA"}.
     */
    @Override
    public String resultCommentCriticalCheck(String testCode, String pResultCommentCode) throws DataAccessException {
        String notifyYn = allowableCommentCodeRepository.findNotifyYnOrDefault(testCode, pResultCommentCode);
        return FirstReviewVariables.YES_FLAG.equals(notifyYn) ? FirstReviewVariables.CRITICAL_RANGE_YN_VA : FirstReviewVariables.NORMAL_VA;
    }

    /**
     * Checks if clinical comments exist for a specimen. Implementation of PL/SQL
     * procedure CHECK_CLINICAL_COMM_EXIST.
     *
     * @param specimenNo The specimen number
     * @param facilityId The facility ID
     * @param comment1   First comment text
     * @param comment2   Second comment text
     * @param comment3   Third comment text
     * @return 'Y' if comments exist, 'N' if not or in case of error
     * @throws DataAccessException
     */
    @Override
    public String checkClinicalCommExist(Long specimenNo, String facilityId, String comment1, String comment2,
                                         String comment3) throws DataAccessException {

        // First check if any of the provided comments are not null or empty
        if (StringUtils.hasText(comment1) || StringUtils.hasText(comment2)
                || StringUtils.hasText(comment3)) {

            return FirstReviewVariables.YES_FLAG;
        }

        // If no comments in parameters, check if records exist in the database
        boolean exists = rlPatientClinicalTextRepository.existsBySpecimenNoAndFacilityId(specimenNo, facilityId);

        return  exists ? FirstReviewVariables.YES_FLAG : FirstReviewVariables.NO_FLAG;
    }




    private ListOfResultCommentsDTO mapRowToResultCommentsDTO(Object[] row) {
        ListOfResultCommentsDTO resultCommentsDTO = new ListOfResultCommentsDTO();
        if (row != null) {
            resultCommentsDTO.setCode(safeToString(row, 0));
            resultCommentsDTO.setDescription(safeToString(row, 1));
            resultCommentsDTO.setMdroYn(safeToString(row, 2));
            resultCommentsDTO.setNotifyYn(safeToString(row, 3));
            resultCommentsDTO.setPromptCommentYn(safeToString(row, 4));
            resultCommentsDTO.setReviewYn(safeToString(row, 5));
        }
        return resultCommentsDTO;
    }

    private String safeToString(Object[] row, int index) {
        return (row != null && index < row.length && row[index] != null)
                ? row[index].toString()
                : null;
    }
}
