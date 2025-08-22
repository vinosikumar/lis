package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity class representing the RL_REQUEST_HEADER table.
 * <p>
 * This table is used to manage patient and specimen-related requests.
 * </p>
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_REQUEST_HEADER")
@Builder
public class RequestHeader {

    @Id
    @Column(name = "SPECIMEN_NO")
    private Long specimenNo;

    @Column(name = "OPERATING_FACILITY_ID")
    private String operatingFacilityId;

    @Column(name = "PATIENT_ID")
    private String patientId;

    @Column(name = "SECTION_CODE")
    private String sectionCode;

    @Column(name = "ENCOUNTER_ID")
    private Long encounterId;

    @Column(name = "PATIENT_CLASS")
    private String patientClass;

    @Column(name = "EPISODE_TYPE")
    private String episodeType;

    @Column(name = "EPISODE_NO")
    private Integer episodeNo;

    @Column(name = "TFR_VISIT_NO")
    private Integer tfrVisitNo;

    @Column(name = "SOURCE_TYPE")
    private String sourceType;

    @Column(name = "SOURCE_CODE")
    private String sourceCode;

    @Column(name = "CONSULTANT_CODE")
    private String consultantCode;

    @Column(name = "WARD_CODE")
    private String wardCode;

    @Column(name = "ROOM_NUM")
    private String roomNum;

    @Column(name = "BED_NUM")
    private String bedNum;

    @Column(name = "SPEC_COLLTD_DATE_TIME")
    private LocalDateTime specColltdDateTime;

    @Column(name = "SPEC_RECD_DATE_TIME")
    private LocalDateTime specRecdDateTime;

    @Column(name = "SPEC_REGD_DATE_TIME")
    private LocalDateTime specRegdDateTime;

    @Column(name = "SPECIMEN_TYPE_CODE")
    private String specimenTypeCode;

    @Column(name = "ENTIRE_SPEC_CANCEL_YN")
    private String entireSpecCancel;

    @Column(name = "URGENT_INDICATOR")
    private String urgentIndicator;

    @Column(name = "REQUEST_COMMENT_CODE1")
    private String requestCommentCode1;

    @Column(name = "REQUEST_COMMENT_DESC1")
    private String requestCommentDesc1;

    @Column(name = "REQUEST_COMMENT_CODE2")
    private String requestCommentCode2;

    @Column(name = "REQUEST_COMMENT_DESC2")
    private String requestCommentDesc2;

    @Column(name = "REQUEST_COMMENT_CODE3")
    private String requestCommentCode3;

    @Column(name = "REQUEST_COMMENT_DESC3")
    private String requestCommentDesc3;

    @Column(name = "TEL_NUM")
    private String telNum;

    @Column(name = "EXTRA_COPIES_TO")
    private String extraCopiesTo;

    @Column(name = "NO_OF_SLIDES")
    private Integer noOfSlides;

    @Column(name = "REQUEST_CHECK")
    private String requestCheck;

    @Column(name = "REF_SPECIMEN_NO")
    private Integer refSpecimenNo;

    @Column(name = "ORDER_TYPE_CODE")
    private String orderTypeCode;

    @Column(name = "ORDER_ID")
    private String orderId;

    @Column(name = "ORDERED_FACILITY_ID")
    private String orderedFacilityId;

    @Column(name = "MAX_DTL_LINE_NO")
    private Integer maxDtlLineNo;

    @Column(name = "BED_CLASS_CODE")
    private String bedClassCode;

    @Column(name = "BILL_YN")
    private String bill;

    @Column(name = "BILL_SAMPLE_TASK_YN")
    private String billSampleTask;

    @Column(name = "CHRG_PAT_OR_EXTL")
    private String chrgPatOrExtl;

    @Column(name = "CANCELLED_YN")
    private String cancelled;

    @Column(name = "CANCELLED_REASON")
    private String cancelledReason;

    @Column(name = "CANCEL_CODE")
    private String cancelCode;

    @Column(name = "INVOICED_YN")
    private String invoiced;

    @Column(name = "DOC_TYPE_CODE")
    private String docTypeCode;

    @Column(name = "DOC_NUM")
    private Integer docNum;

    @Column(name = "AMOUNT_PAID")
    private Integer amountPaid;

    @Column(name = "VERIFIED_BY_ID")
    private String verifiedById;

    @Column(name = "VERIFIED_DATE")
    private LocalDateTime verifiedDate;

    @Column(name = "RESULTS_SENT_YN")
    private String resultsSent;

    @Column(name = "RELEASED_BY_ID")
    private String releasedById;

    @Column(name = "RELEASED_DATE")
    private LocalDateTime releasedDate;

    @Column(name = "RESULT_PRINTED_DATE")
    private LocalDateTime resultPrintedDate;

    @Column(name = "ASSIGN_TO")
    private String assignTo;

    @Column(name = "ASSIGN_DATE_TIME")
    private LocalDateTime assignDateTime;

    @Column(name = "CATEGORY_CODE")
    private String categoryCode;

    @Column(name = "CATEGORY_YEAR")
    private String categoryYear;

    @Column(name = "CATEGORY_NUMBER")
    private String categoryNumber;

    @Column(name = "PERFORM_SITE_CODE")
    private String performSiteCode;

    @Column(name = "ORDERING_DOCTOR_NAME")
    private String orderingDoctorName;

    @Column(name = "DONOR_SPECIMEN_YN")
    private String donorSpecimen;

    @Column(name = "CAN_DATE_TIME")
    private LocalDateTime canDateTime;

    @Column(name = "CANCELLED_BY_ID")
    private String cancelledById;

    @Column(name = "NEXT_TRANS_SEQ_NO")
    private Integer nextTransSeqNo;

    @Column(name = "CUSTOMER_TYPE_IND")
    private String customerTypeInd;

    @Column(name = "CUSTOMER_CODE")
    private String customerCode;

    @Column(name = "DISPOSED_YN")
    private String disposed;

    @Column(name = "DISPOSED_BY")
    private String disposedBy;

    @Column(name = "DISPOSED_DATE")
    private LocalDateTime disposedDate;

    @Column(name = "EXT_ORDER_YN")
    private String extOrder;

    @Column(name = "EXT_ORDER_ID")
    private String extOrderId;

    @Column(name = "EXT_ORDER_TYPE_CODE")
    private String extOrderTypeCode;

    @Column(name = "SPECIMEN_TYPE_CODE_INITIAL")
    private String specimenTypeCodeInitial;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "ADDED_DATE")
    private LocalDateTime addedDate;

    @Column(name = "MODIFIED_DATE")
    private LocalDateTime modifiedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

    @Column(name = "STATUS")
    private String status;

    @Column(name = "ANATOMY_USER_MARKER_CODE")
    private String anatomyUserMarkerCode;

    @Column(name = "CATEGORY_LINK")
    private String categoryLink;

    @Column(name = "PRIORITY_YN")
    private String priority;

    @Column(name = "REPORTING_FACILITY_ID")
    private String reportingFacilityId;

    @Column(name = "REPORTING_PATHOLOGIST_ID")
    private String reportingPathologistId;

    @Column(name = "ASSIGN_PATHO_REMARKS")
    private String assignPathoRemarks;

    @Column(name = "ASSIGN_DATE")
    private LocalDateTime assignDate;

    @Column(name = "ASSIGN_BY_ID")
    private String assignById;

    @Column(name = "DATA_LIFE_CYCLE_FLAG")
    private String dataLifeCycleFlag;
}

