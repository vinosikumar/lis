package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeltaCommentsDTO {

    private Date modifiedDate;
    private String code1;
    private String code2;
    private String code3;
    private String code4;

}
