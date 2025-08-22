package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO class representing the lock status of a specimen.
 * Maps to the OUT parameters of PL/SQL procedure SPECIMEN_LOCK_CHECK_NEW.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpecimenLockStatusDTO {
    
    /**
     * The ID of the user who has locked the specimen.
     * Maps to OUT parameter p_user_id.
     */
    private String userId;
    
    /**
     * The workstation number where the specimen is locked.
     * Maps to OUT parameter p_ws_no.
     */
    private String wsNo;
    
    /**
     * The patient ID associated with the specimen.
     * Maps to OUT parameter p_patient_id.
     */
    private String patientId;
    
    /**
     * The status of the lock.
     * 'L' = Locked, 'N' = Not locked.
     * Maps to OUT parameter p_stat.
     */
    private String status;
} 