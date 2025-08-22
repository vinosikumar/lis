package com.result.model;

import com.result.model.compositekeys.SpecimenRuleValidationId;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "RL_SPECIMEN_RULE_VALIDATION")
public class SpecimenRuleValidation {

    @EmbeddedId
    private SpecimenRuleValidationId id;

    @Column(name = "SECTION_CODE", length = 2, nullable = false)
    private String sectionCode;

    @Column(name = "SPEC_RULE_COUNT", precision = 22)
    private Integer specRuleCount;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2)
    private String modifiedFacilityId;

}
