package com.registration.model;

import java.util.Date;

import com.registration.model.compositekeys.BdUnitTestDtlId;
import jakarta.persistence.*;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "BD_UNIT_TEST_DTL")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BdUnitTestDtl {
    
    @EmbeddedId
    private BdUnitTestDtlId id;
    
    @Column(name = "TEST_DESC")
    private String testDesc;
    
    @Column(name = "CANCELLED_YN", length = 1)
    private String cancelledYn;
    
    @Column(name = "CANCEL_CODE")
    private String cancelCode;
    
    @Column(name = "CANCEL_REASON")
    private String cancelReason;
    
    @Column(name = "SECTION_CODE")
    private String sectionCode;
    
    @Column(name = "PROCESS_DATE")
    @Temporal(TemporalType.DATE)
    private Date processDate;
    
    @Column(name = "ADDED_BY", length = 30)
    private String addedBy;
    
    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;
    
    @Column(name = "ADDED_FACILITY_ID", length = 2)
    private String addedFacilityId;
    
    @Column(name = "MODIFIED_BY", length = 30)
    private String modifiedBy;
    
    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;
    
    @Column(name = "MODIFIED_FACILITY_ID", length = 2)
    private String modifiedFacilityId;
}