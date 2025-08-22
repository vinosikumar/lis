package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDetailsViewDTO {
    private String categoryCode;
    private String categoryYear;
    private String categoryNumber;
    private String urgentIndicator;

}
