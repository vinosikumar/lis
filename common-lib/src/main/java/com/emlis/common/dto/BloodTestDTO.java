package com.emlis.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BloodTestDTO {

    private String bloodGroupTest;
    private String rhesusTest;
    private String antibodyTest;
    private String btSectionCode;
    private String g6pdTest;
    private String siccTest;
    private String rhPhenoTypeTest;
    private String antibodyScrnTest;
    private String antibodyPosResult;
    private String hmcYn;
    private String rbcPhenoTypeTest;

}