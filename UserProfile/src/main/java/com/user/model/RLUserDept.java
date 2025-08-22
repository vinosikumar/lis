package com.user.model;

//import javax.persistence.*;
import java.util.Date;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "RL_USER_DEPT")
@NoArgsConstructor
@AllArgsConstructor
public class RLUserDept {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // Assuming there's a primary key auto-generated ID. If not, customize as per your schema.

    @Column(name = "OPERATING_FACILITY_ID")
    private String operatingFacilityId;

    @Column(name = "USER_ID")
    private String userId;

    @Column(name = "SECTION_CODE")
    private String sectionCode;

    @Column(name = "USER_PASSWORD")
    private String userPassword;

    @Column(name = "SECTION_LOC_ACCESS_TYPE")
    private String sectionLocAccessType;

    @Column(name = "NAME_ON_REPORT_YN")
    private String nameOnReportYn;

    @Column(name = "DEFAULT_SECTION_YN")
    private String defaultSectionYn;

    @Column(name = "VERIFY_STATUS_YN")
    private String verifyStatusYn;

    @Column(name = "MODIFY_RESULT_YN")
    private String modifyResultYn;

    @Column(name = "PRINTER_NAME")
    private String printerName;

    @Column(name = "PRINT_DRAFT_REPORT_YN")
    private String printDraftReportYn;

    @Column(name = "PRINT_FROM_QUERY_YN")
    private String printFromQueryYn;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Temporal(TemporalType.DATE)
    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

    @Column(name = "STATUS")
    private String status;

    @Column(name = "SIGNATURE_PATH")
    private String signaturePath;

    @Column(name = "PAT_CHART_YN")
    private String patChartYn;
}
