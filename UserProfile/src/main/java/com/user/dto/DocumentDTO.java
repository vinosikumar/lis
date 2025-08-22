package com.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocumentDTO {

    private String docNumGenFlag;
    private String accEntityCode;
    private String docTypeCode;
    private String docPrintFlag;
    private String docEntryMode;
    private Long startDocNo;
    private Long nextDocNo;
    private String addedById;
    private Date addedDate;
    private String addedAtWsNo;
    private String addedFacilityId;
    private String modifiedById;
    private Date modifiedDate;
    private String modifiedAtWsNo;
    private String modifiedFacilityId;
    private String status;
}
