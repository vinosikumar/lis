package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TestCodeImageResponseDTO {

    private String testCode;
    private String testCodeDesc;
    private List<String> interfaceFileIds;

}