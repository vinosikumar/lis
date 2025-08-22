package com.first_review.service.impl;
import com.emlis.common.model.RlTestResult;
import com.emlis.common.repository.RlTestResultRepository;
import com.first_review.service.RlTestResultService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class RlTestResultServiceImpl implements RlTestResultService {

    private final RlTestResultRepository rlTestResultRepository;
    /**
     * @param specimenNo
     * @param testCode
     * @return
     */
    @Override
    public Map<String, Object> getTestDetailsForComments(String specimenNo, String testCode) {
        return setCommentSTblToScr(specimenNo,testCode);
    }

    private Map<String, Object> setCommentSTblToScr(String specimenNo, String testCode) throws DataAccessException {
        log.debug("Entering setCommentSTblToScr with specimenNo: {}, testCode: {}", specimenNo, testCode);

        RlTestResult testData = rlTestResultRepository.getTestDetailsForComments(specimenNo, testCode);
        if (testData == null) {
            log.warn("No test result data found for specimenNo: {}, testCode: {}", specimenNo, testCode);
            return Collections.emptyMap();
        }

        Map<String, Object> controlBlkMap = getResultCommentCodeMap(testData);

        log.debug("Exiting setCommentSTblToScr with output: {}", controlBlkMap);

        return controlBlkMap;
    }

    private  Map<String, Object> getResultCommentCodeMap(RlTestResult testData) {
        Map<String, Object> controlBlkMap = new HashMap<>(6);
        controlBlkMap.put("resultCommentCode2", testData.getResultCommentCode2());
        controlBlkMap.put("resultCommentCode3", testData.getResultCommentCode3());
        controlBlkMap.put("resultCommentCode4", testData.getResultCommentCode4());
        controlBlkMap.put("resultCommentDesc2", testData.getResultCommentDesc2());
        controlBlkMap.put("resultCommentDesc3", testData.getResultCommentDesc3()); // corrected from getResultCommentDesc2
        controlBlkMap.put("resultCommentDesc4", testData.getResultCommentDesc4());
        return controlBlkMap;
    }
}
