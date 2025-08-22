
package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table (name = "RL_SECTION_CODE")

public class SectionCode {

    @Id
    @Column(name = "SECTION_CODE", nullable = false, length = 2)
    private String sectionCode;

    @Column(name = "LONG_NAME", length = 40)
    private String longName;

    @Column(name = "SHORT_NAME", length = 15)
    private String shortName;

    @Column(name = "SPECIMEN_PREFIX", precision = 22)
    private Integer specimenPrefix;

    @Column(name = "ORDER_TYPE_CODE", length = 4)
    private String orderTypeCode;

    @Column(name = "MODULE_ID", length = 2)
    private String moduleId;

    @Column(name = "USE_SAMPLE_ANATOMY_IND", length = 2)
    private String useSampleAnatomyInd;

    @Column(name = "DISCIPLINARY_IND", length = 2)
    private String disciplinaryInd;

    @Column(name = "SECTION_IND", length = 4)
    private String sectionInd;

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

    @Column(name = "STATUS", length = 1)
    private String status;


}
