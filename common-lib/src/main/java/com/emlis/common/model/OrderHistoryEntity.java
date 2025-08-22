package com.emlis.common.model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Entity class representing the OR_ORDER_HIS_VW view.
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "OR_ORDER_HIS_VW")
public class OrderHistoryEntity {

    @Id
    @Column(name = "ORDER_ID")
    private String orderId;

    @Column(name = "ORDER_TYPE_CODE")
    private String orderTypeCode;

    @Column(name = "PATIENT_ID")
    private String patientId;

    @Column(name = "EPISODE_ID")
    private Long episodeId;

    @Column(name = "SOURCE_TYPE")
    private String sourceType;

    @Column(name = "SOURCE_CODE")
    private String sourceCode;

    @Column(name = "ORD_DATE_TIME")
    private Date ordDateTime;

    @Column(name = "RESULT_STATUS")
    private String resultStatus;

    @Column(name = "EPISODE_VISIT_NUM")
    private Long episodeVisitNum;

    @Column(name = "ORD_PRACT_ID")
    private String ordPractId;

    @Column(name = "PARENT_ORDER_ID")
    private String parentOrderId;

    @Column(name = "CAN_REASON")
    private String canReason;

    @Column(name = "PATIENT_CLASS")
    private String patientClass;

    @Column(name = "ENCOUNTER_ID")
    private Long encounterId;

    @Column(name = "ORDERING_FACILITY_ID")
    private String orderingFacilityId;

    @Column(name = "PERFORMING_FACILITY_ID")
    private String performingFacilityId;

    @Column(name = "CONT_ORDER_IND")
    private String contOrderInd;

    @Column(name = "PERFORMING_DEPTLOC_TYPE")
    private String performingDeptlocType;

    @Column(name = "PERFORMING_DEPTLOC_CODE")
    private String performingDeptlocCode;

    @Column(name = "PERFORMING_PRACT_ID")
    private String performingPractId;

    @Column(name = "PRIORITY")
    private String priority;

    @Column(name = "ORDER_STATUS")
    private String orderStatus;
}
