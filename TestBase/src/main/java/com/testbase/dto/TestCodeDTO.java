package com.testbase.dto;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Date;

/**
 * DTO for RL_TEST_CODE.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TestCodeDTO {

    private String testCode;
    private String function;
    private String deriveResult;

}

