package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_REPORTS")
public class RLReports {

    @Id
    @Column(name = "OPERATING_FACILITY_ID")
    private String operatingFacilityId;

    @Column(name = "REPORT_ID")
    private String reportId;

    @Column(name = "REPORT_EXEC_IND")
    private String reportExecInd;

    @Column(name = "REPORT_FORMAT")
    private String reportFormat;

    @Column(name = "PRINT_YN")
    private String printYn;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "LIS_MODULE_ID")
    private String lisModuleId;

    @Column(name = "SECTION_CODE")
    private String sectionCode;

}
