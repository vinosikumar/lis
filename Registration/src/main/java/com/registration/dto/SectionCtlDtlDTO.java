package com.registration.dto;

import lombok.Data;

import java.util.Date;

/**
 * Data Transfer Object for RL_SECTION_CTL_DTL.
 */
@Data
public class SectionCtlDtlDTO {
    private Long specimenPrefix;
    private String operatingFacilityId;
    private String sectionCode;
    private String siteCode;
    private String orderTypeCode;
    private String labelGenDirectRegn;
    private Integer defaultSpecimenNo;
    private Integer nextSpecimenNo;
    private Date lastNumDateTime;
    private String contactPerson;
    private String telNum;
    private String addedById;
    private Date addedDate;
    private String addedAtWsNo;
    private String addedFacilityId;
    private String modifiedById;
    private Date modifiedDate;
    private String modifiedAtWsNo;
    private String modifiedFacilityId;
}