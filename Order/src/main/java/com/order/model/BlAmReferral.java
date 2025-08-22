package com.order.model;

import com.order.model.compositekeys.BlAmReferralId;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.*;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "BL_AM_REFERRAL")
public class BlAmReferral {

    @EmbeddedId
    private BlAmReferralId id;

    @Column(name = "PHYSICIAN_ID", length = 15)
    private String physicianId;

    @Column(name = "BLNG_GRP_ID", length = 4)
    private String blngGrpId;

    @Column(name = "SETTLEMENT_IND", length = 1)
    private String settlementInd;

    @Column(name = "BLNG_CLASS_CODE", length = 2)
    private String blngClassCode;

    @Column(name = "CUST_CODE", length = 8)
    private String custCode;

    @Column(name = "CREDIT_DOC_REF_DESC", length = 15)
    private String creditDocRefDesc;

    @Column(name = "CREDIT_DOC_REF_START_DATE")
    private Date creditDocRefStartDate;

    @Column(name = "CREDIT_DOC_REF_DATE")
    private Date creditDocRefDate;

    @Column(name = "FINANCIAL_REMARKS", length = 40)
    private String financialRemarks;

    @Column(name = "BILL_TYPE_CODE", length = 2)
    private String billTypeCode;

    @Column(name = "CHARGE_POSTING_MODE", length = 1)
    private String chargePostingMode;

    @Column(name = "LINKED_PATIENT_ID", length = 20, unique = true)
    private String linkedPatientId;

    @Column(name = "ADDED_BY_ID", length = 30, nullable = false)
    private String addedById;

    @Column(name = "ADDED_DATE", nullable = false)
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID", length = 30, nullable = false)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE", nullable = false)
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
    private String modifiedFacilityId;

    @Column(name = "CUST_GROUP_CODE", length = 2)
    private String custGroupCode;
}
