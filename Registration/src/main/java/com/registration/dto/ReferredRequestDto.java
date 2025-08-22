package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReferredRequestDto {
    private String referredLabCode;
    private String units;
    private Integer leadTime;
}