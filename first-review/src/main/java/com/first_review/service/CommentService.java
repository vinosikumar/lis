package com.first_review.service;

import com.first_review.dto.ListOfResultCommentsDTO;
import com.first_review.dto.ResultCommentDTO;
import org.springframework.dao.DataAccessException;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface CommentService {

    List<ListOfResultCommentsDTO> getListOfResultComments(String sectionCode, String testCode, String languageId,
                                                          String searchKeyword, String specimenNo);

    Map<String, Object> whenClickCloseInComment(ResultCommentDTO resultCommentDTO);

    String resultCommentCriticalCheck(String testCode, String pResultCommentCode) throws DataAccessException;

    String checkClinicalCommExist(Long specimenNo, String facilityId,
                                  String comment1, String comment2, String comment3)
            throws InterruptedException, IOException;
}
