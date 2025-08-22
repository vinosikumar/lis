package com.user.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "RL_SECTION_CODE")
public class Section {

    @Id
    @Column(name = "SECTION_CODE")
    private String sectionCode;

    @Column(name = "LONG_NAME")
    private String longName;

    @Column(name = "SHORT_NAME")
    private String shortName;

    @Column(name = "SPECIMEN_PREFIX")
    private Integer specimenPrefix;

    @Column(name = "ORDER_TYPE_CODE")
    private String orderTypeCode;

    @Column(name = "MODULE_ID")
    private String moduleId;

    @Column(name = "USE_SAMPLE_ANATOMY_IND")
    private String useSampleAnatomyInd;

    @Column(name = "DISCIPLINARY_IND")
    private String disciplinaryInd;

    @Column(name = "SECTION_IND")
    private String sectionInd;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", nullable = false)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", nullable = false)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", nullable = false)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", nullable = false)
    private String modifiedFacilityId;

    @Column(name = "STATUS")
    private String status;
}
