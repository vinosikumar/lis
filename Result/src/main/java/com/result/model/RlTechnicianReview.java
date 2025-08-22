package com.result.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

import com.result.model.compositekeys.RlTechnicianReviewId;

@Entity
@Table(name = "RL_TECHNICIAN_REVIEW")
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class RlTechnicianReview {

    @EmbeddedId
    private RlTechnicianReviewId id;

    @Column(name = "PATIENT_ID", nullable = false, length = 20)
    private String patientId;

    @Column(name = "URGENT_INDICATOR", nullable = false, length = 1)
    private String urgentIndicator;

    @Column(name = "SECTION_CODE", length = 2)
    private String sectionCode;

    @Column(name = "CATEGORY_CODE", length = 4)
    private String categoryCode;

    @Column(name = "CATEGORY_YEAR", length = 4)
    private String categoryYear;

    @Column(name = "CATEGORY_NUMBER", length = 15)
    private String categoryNumber;

    @Column(name = "ASSIGN_TO", length = 30)
    private String assignTo;

    @Column(name = "ASSIGN_DATE_TIME")
    private LocalDateTime assignDateTime;

    @Column(name = "PERFORM_SITE_CODE", length = 4)
    private String performSiteCode;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "ADDED_DATE")
    private LocalDateTime addedDate;

    @Column(name = "MODIFIED_DATE")
    private LocalDateTime modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", nullable = false, length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", nullable = false, length = 2)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", nullable = false, length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", nullable = false, length = 2)
    private String modifiedFacilityId;

    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;
}
