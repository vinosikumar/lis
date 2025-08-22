package com.registration.service;

import com.registration.dto.PreInsertDetailBlockDTO;
import com.registration.dto.SubmitRegistrationRequestDTO;
import com.registration.dto.TestCodesDTO;

import java.io.IOException;
import java.text.ParseException;
import java.util.Map;

public interface PreInsertDetailBlock {

    PreInsertDetailBlockDTO processPreInsert(SubmitRegistrationRequestDTO registrationRequestDTO, TestCodesDTO value, String languageId, int lineNo) throws IOException, InterruptedException, ParseException;
    Map<String, Object> checkTestOrdered(String testCode, String applicationVersion);
}
