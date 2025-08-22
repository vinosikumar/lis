package com.registration.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.util.Date;

@Entity
@Table(name = "RL_CATEGORY_CODE")
@AllArgsConstructor
@NoArgsConstructor
public class RlCategoryCode {

    @Id
    @Column(name = "CATEGORY_CODE", length = 4, nullable = false)
    private String categoryCode;

    @Column(name = "LONG_DESC", length = 40)
    private String longDesc;

    @Column(name = "SHORT_DESC", length = 15)
    private String shortDesc;

    @Column(name = "OPERATING_FACILITY_ID", length = 2)
    private String operatingFacilityId;

    @Column(name = "SECTION_CODE", length = 2)
    private String sectionCode;

    @Column(name = "NEXT_CATEGORY_NUMBER", precision = 10, scale = 0)
    private Long nextCategoryNumber;

    @Column(name = "DEF_CATEGORY_NUMBER", precision = 10, scale = 0)
    private Long defCategoryNumber;

    @Column(name = "PRINT_SPEC_LABEL_YN", length = 1)
    private String printSpecLabelYn;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2)
    private String modifiedFacilityId;

    @Column(name = "STATUS", length = 1)
    private String status;

    @Column(name = "LINK_CATEGORY_YN", length = 1)
    private String linkCategoryYn;

    @Column(name = "RESET_NUM_INTERVAL", length = 3)
    private String resetNumInterval;


}
