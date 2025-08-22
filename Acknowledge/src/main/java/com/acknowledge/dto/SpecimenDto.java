package com.acknowledge.dto;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * Data Transfer Object for specimen information used in acknowledgment workflow.
 * This class represents the headerblk and related information from the original PL/SQL procedure.
 */
@Data
public class SpecimenDto {
    // Basic specimen information
    private String specimenNo;
    private String patientId;
    private LocalDateTime specRegdDateTime;
    private String ndSpecRegdDateTime; // Formatted date string
    
    // Patient information
    private Date dateOfBirth;
    private Integer ndAgeYrs;    // Age in years
    private Integer ndAgeMths;   // Age in months
    private Integer ndAgeDays;   // Age in days

    // Record status
    private String recordStatus; // NEW, INSERT, etc.
    
    // Section and category information
    private String sectionCode;
    private String ndSectCode;
    private String categoryCode;
    private String categoryYear;
    private String categoryNumber;
    private String ndCategoryCode;
    private String ndCategoryYear;

    // Status and type information
    private String episodeType;
    private String cancelledYn;
    private String requestCheck;
    
    // Language and facility information
    private String languageId;
    private String facilityId;

    // Source information
    private String sourceCode;
    
    // Perform site information
    private String performSiteCode;
    private String ndPerformSiteDesc;
    
    // Order information
    private String orderId;
    private String orderTypeCode;
    
    // DOB information
    private String ndActualDobYn;
    private String ndDobLegend;
    
    // Assignment information
    private String assignTo;
    
    // Test information
    private List<TestCodeDto> testCode;
    
    private String userId;
    
    private String urgentIndicator;
} 