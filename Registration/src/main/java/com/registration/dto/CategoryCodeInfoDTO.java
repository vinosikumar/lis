package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CategoryCodeInfoDTO {
    private Long nextCategoryNumber;
    private Long defaultCategoryNumber;
    private String resetNumInterval;
}