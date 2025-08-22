package com.first_review.controller;

import com.first_review.dto.ListOfResultCommentsDTO;
import com.first_review.dto.ResultCommentDTO;
import com.first_review.service.CommentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RequestMapping("/api/first-review")
@Slf4j
@RestController
@RequiredArgsConstructor
public class CommentResultController {

    private final CommentService commentService;

    @GetMapping("/result-comments")
    public ResponseEntity<List<ListOfResultCommentsDTO>> getListOfResultComments(@RequestParam String sectionCode,
                                                                                 @RequestParam String testCode,
                                                                                 @RequestParam String languageId,
                                                                                 @RequestParam String specimenNo,
                                                                                 @RequestParam(required = false) String searchKeyword) {
        return ResponseEntity.ok(commentService.getListOfResultComments(sectionCode, testCode, languageId, searchKeyword, specimenNo));
    }


    /**
     * API to handle close click action in the comment section.
     *
     * @param resultCommentDTO the comment details from the client
     * @return a map with updated comment details
     */
    @PostMapping("/comments/close")
    public ResponseEntity<Map<String, Object>> closeComment(@RequestBody ResultCommentDTO resultCommentDTO) throws IOException, InterruptedException {
        Map<String, Object> result = commentService.whenClickCloseInComment(resultCommentDTO);
        return ResponseEntity.ok(result);
    }

}
