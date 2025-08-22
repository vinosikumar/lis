package com.testbase.service.impl;

import com.testbase.exception.BusinessException;
import com.testbase.repository.TestCodeRepository;
import com.testbase.service.ProcessDateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProcessDateServiceImpl implements ProcessDateService {

    private final TestCodeRepository testCodeRepository;

    private static final String DATE_FORMAT = "yyyy-MM-dd";

    @Override
    public String getProcessDateYn(String testCode) {
        try {
            String processDateYn = testCodeRepository.findProcessDateYnByTestCode(testCode);


            if (processDateYn == null || processDateYn.equalsIgnoreCase("N")) {
                return null;
            }

            if (processDateYn.equalsIgnoreCase("Y")) {
                LocalDate currentDate = LocalDate.now();
                return currentDate.format(DateTimeFormatter.ofPattern(DATE_FORMAT));
            }

            return "N";

        } catch (Exception e) {
            log.error("Error fetching processDateYn for testCode: {} - {}", testCode, e.getMessage());
            throw new BusinessException("FETCH_ERROR", "Failed to fetch processDateYn for testCode: " + testCode);

        }
    }

}
