package com.first_review.model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_CLINICAL_TEXT_CODE_LANG_VW")
public class ClinicalSection {

    @Id
    @Column(name = "SECTION_CODE")
    private String sectionCode;

    @Column(name = "CLINICAL_TEXT_CODE")
    private String clinicalTextCode;

    @Column(name = "LANGUAGE_ID")
    private String languageId;

    @Column(name = "ORDBY")
    private Long ordBy;

    @Column(name = "LONG_DESC")
    private String longDesc;

    @Column(name = "SHORT_DESC")
    private String shortDesc;

    @Column(name = "CLINICAL_TEXT")
    private String clinicalText;

    @Column(name = "PROTECTED_YN")
    private String protectedYn;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

    @Column(name = "STATUS")
    private String status;
}
