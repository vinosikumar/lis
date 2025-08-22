package com.result.service;

import com.result.dto.InvestigationResultDTO;
import com.result.dto.SaveTransactionDTO;
import com.result.dto.ValidationRequestDTO;
import com.result.exception.BusinessException;

import java.io.IOException;
import java.text.ParseException;
import java.util.List;
import java.util.Map;

public interface LevelTwoReviewService {
    List<InvestigationResultDTO> whenButtonPressed(ValidationRequestDTO validationRequestDTO) throws IOException, InterruptedException, ParseException;

	Map<String, Object> releaseWhenButtonPressed(SaveTransactionDTO flrSaveTransactionDTO, String callingFunction)
			throws IOException, InterruptedException, ParseException, BusinessException;
}
