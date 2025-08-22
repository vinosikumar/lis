package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResultTextCodeDTO {

    private String description;
    private String code;
    private String text;
    private String diagnosis;
    private String cancerRegister;
    private String hideTextYn;
    private String url;
    public ResultTextCodeDTO(String url) {
        this.url = url;
    }
}
