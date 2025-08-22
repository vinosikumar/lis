package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO class for work group description and status.
 * Maps to the OUT parameters of PL/SQL procedure GET_WORKGROUP_DESC.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkGroupDescriptionDTO {
    
    /**
     * The description of the work group.
     * Maps to :ND_WORKGROUP_DESC from the original procedure.
     */
    private String workGroupDescription;
    
    /**
     * The status of the work group.
     * 'X' = default if no status is found
     * 'N' = No data found
     * Maps to V_STAT from the original procedure.
     */
    private String status;
} 