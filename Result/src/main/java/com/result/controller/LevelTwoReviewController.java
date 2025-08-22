package com.result.controller;

import com.emlis.common.constant.CommonVariables;
import com.result.constant.Variables;
import com.result.dto.InvestigationResultDTO;
import com.result.dto.ValidationRequestDTO;
import com.result.service.LevelOneReviewService;
import com.result.service.LevelTwoReviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.text.ParseException;
import java.util.List;

@RestController
@RequestMapping("/api/level-two-review")
//@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@Slf4j
@RequiredArgsConstructor
public class LevelTwoReviewController {
    private final LevelTwoReviewService levelTwoReviewService;

    @PostMapping("/compute")
    public List<InvestigationResultDTO> processComputeRequest(@RequestBody ValidationRequestDTO computeRequestDTO)
            throws IOException, InterruptedException, ParseException {

        if(computeRequestDTO.getWsNo() ==  null){
            computeRequestDTO.setWsNo(CommonVariables.DEFAULT_WS_NO);
        }
        return levelTwoReviewService.whenButtonPressed(computeRequestDTO);
    }
}
