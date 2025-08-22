package com.result.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity class for BD_LAB_SCREEN_GROUP_DTL table.
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "BD_LAB_SCREEN_GROUP_DTL")
public class BdLabScreenGroupDtl {
    
    @Id
    @Column(name = "ID")
    private Long id;
    
    @Column(name = "UNIT_NO")
    private String unitNo;
    
    @Column(name = "PRODUCT_CODE")
    private String productCode;
    
    @Column(name = "PERFORMING_FACILITY_ID")
    private String performingFacilityId;
    
    @Column(name = "SECTION_CODE")
    private String sectionCode;
    
    @Column(name = "SPECIMEN_NO")
    private String specimenNo;
    
    @Column(name = "STATUS")
    private String status;
    
    @Column(name = "SAMPLE_TYPE")
    private String sampleType;
    
    @Column(name = "ADDED_DATE")
    private LocalDateTime addedDate;
    
    // Add other fields as needed
} 