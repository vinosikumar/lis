package com.result.dto;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class HistoImageButtonDto {
    private Boolean digitalPathImageEnable;
    private Boolean digitalPathImageVisible;
}