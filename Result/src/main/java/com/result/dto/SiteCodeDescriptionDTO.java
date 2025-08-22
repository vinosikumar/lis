package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for site code and description.
 * Used for DEFAULT_IF_ONE_SITE_CODE procedure implementation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SiteCodeDescriptionDTO {
    private String siteCode;
    private String siteDescription;
} 