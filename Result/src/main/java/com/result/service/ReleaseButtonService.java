package com.result.service;

import com.result.dto.*;

import java.io.IOException;
import java.text.ParseException;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessException;

public interface ReleaseButtonService {

    Map<String, Object> whenButtonPressed (SaveTransactionDTO saveTransactionDTO, String callingFunction) throws IOException, InterruptedException, ParseException;
    Map<String, Object> saveTransaction(SaveTransactionDTO saveTransactionDTO, String callingFunction) throws IOException, InterruptedException, ParseException;
    void rlFunction(ValidationRequestDTO validationRequestDTO) throws IOException, InterruptedException;
    public Map<String, Object> slrSaveTransaction(SaveTransactionDTO saveTransactionDTO, String callingFunction, String pHaadColor, String pHideDonarDtls) throws IOException, InterruptedException, ParseException ;
    public Map<String, Object> flrSaveTransaction(SaveTransactionDTO saveTransactionDTO, String callingFunction, String pHaadColor, String pHideDonarDtls) throws IOException, InterruptedException, ParseException;
    public void saveClinicalHistoryData(SaveTransactionDTO saveTransactionDTO) throws DataAccessException;

}
