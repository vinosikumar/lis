package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "SY_ACC_ENTITY_DOC_TYPE")
public class SyAccEntityDocType {

    @Column(name = "ACC_ENTITY_CODE")
    private String accEntityCode;

    @Id
    @Column(name = "DOC_TYPE_CODE", nullable = false)
    private String docTypeCode;

    @Column(name = "DOC_NUM_GEN_FLAG")
    private String docNumGenFlag;

    @Column(name = "DOC_PRINT_FLAG")
    private String docPrintFlag;

    @Column(name = "DOC_ENTRY_MODE")
    private String docEntryMode;

    @Column(name = "START_DOC_NO")
    private Long startDocNo;

    @Column(name = "NEXT_DOC_NO")
    private Long nextDocNo;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

    @Column(name = "STATUS")
    private String status;
}
