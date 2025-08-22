package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import javax.validation.constraints.NotBlank;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SpecimenListRequestDto {

    @NotBlank
    private String facilityId;

    @NotBlank
    private String sectionCode;

    @NotBlank
    private String languageId;

    @NotBlank
    private String userId;

    @NotBlank
    private String callingFunction;

    private String performSiteCode;
    private String workGroupCode;
    private String priority;
    private String searchKeyword;
    private String sort;
    private String malariaTestCode;
    private String mpcTestCode;
    private String episodeType;
    private Date specRegDate;
    private String urgIndicator;
    private String patientId;
    private String specimenNo;
    private int page;
    private int size;
    private String locationAccess;
    private String loadingPageIdentification;
}

