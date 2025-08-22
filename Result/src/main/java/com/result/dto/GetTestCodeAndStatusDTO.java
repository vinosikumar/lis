package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetTestCodeAndStatusDTO {

    private String testCode;
    private String status;

}