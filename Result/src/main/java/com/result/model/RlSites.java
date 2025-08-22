package com.result.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity class for RL_SITES table.
 */
@Entity
@Table(name = "RL_SITES")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RlSites {

    @Id
    @Column(name = "ID")
    private Long id;
    
    @Column(name = "FACILITY_ID")
    private String facilityId;
    
    @Column(name = "SITE_CODE")
    private String siteCode;
    
    @Column(name = "LONG_DESC")
    private String longDesc;
    
    @Column(name = "STATUS")
    private String status;
    
    // Add other fields as needed
} 