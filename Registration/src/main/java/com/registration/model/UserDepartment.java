package com.registration.model;

import com.registration.model.compositekeys.UserDepartmentId;
import jakarta.persistence.*;
import lombok.Data;
import java.util.Date;

@Entity
@Data
@Table(name = "RL_USER_DEPT")
public class UserDepartment {

    @EmbeddedId
    private UserDepartmentId id;

    @Column(name = "USER_PASSWORD", length = 20)
    private String userPassword;

    @Column(name = "SECTION_LOC_ACCESS_TYPE", length = 2)
    private String sectionLocAccessType;

    @Column(name = "NAME_ON_REPORT_YN", length = 1)
    private String nameOnReportYn;

    @Column(name = "DEFAULT_SECTION_YN", length = 1)
    private String defaultSectionYn;

    @Column(name = "VERIFY_STATUS_YN", length = 1)
    private String verifyStatusYn;

    @Column(name = "MODIFY_RESULT_YN", length = 1)
    private String modifyResultYn;

    @Column(name = "PRINTER_NAME", length = 20)
    private String printerName;

    @Column(name = "PRINT_DRAFT_REPORT_YN", length = 1)
    private String printDraftReportYn;

    @Column(name = "PRINT_FROM_QUERY_YN", length = 1)
    private String printFromQueryYn;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
    private String modifiedFacilityId;

    @Column(name = "STATUS", length = 1)
    private String status;

    @Column(name = "SIGNATURE_PATH", length = 100)
    private String signaturePath;

    @Column(name = "PAT_CHART_YN", length = 1, nullable = false)
    private String patChartYn = "Y";
}

