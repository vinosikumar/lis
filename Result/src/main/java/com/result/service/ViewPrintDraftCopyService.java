package com.result.service;

import com.result.dto.HoldTabRequestDTO;
import com.result.dto.LevelOneReviewSaveRequestDTO;

import java.io.IOException;
import java.text.ParseException;
import java.util.Map;

public interface ViewPrintDraftCopyService {

    String viewPrintDraftCopyDocument(HoldTabRequestDTO holdTabRequestDTO) throws IOException, InterruptedException, ParseException;
    String  saveWithoutRelViewDraft(LevelOneReviewSaveRequestDTO levelOneReviewSaveRequestDTO)
            throws IOException, InterruptedException, ParseException;
}
