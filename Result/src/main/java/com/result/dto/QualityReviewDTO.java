package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class QualityReviewDTO {

    private Long qltyLowValue;
    private Long qltyHighValue;
    private Long lastResult;
    private Date lastResultDateTime;
    private String qualityStatus;

}
