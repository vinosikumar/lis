package com.result.model;


import java.util.Date;

import com.result.model.compositekeys.PrEncounterId;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "PR_ENCOUNTER")
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class PrEncounter {

	@EmbeddedId
	private PrEncounterId id;

	@Column(name = "PATIENT_ID", nullable = false, length = 20)
	private String patientId;

	@Column(name = "PATIENT_CLASS", nullable = false, length = 2)
	private String patientClass;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "VISIT_ADM_DATE_TIME", nullable = false)
	private Date visitAdmDateTime;

	@Column(name = "VISIT_ADM_TYPE_FACILITY_ID", nullable = false, length = 2)
	private String visitAdmTypeFacilityId;

	@Column(name = "VISIT_ADM_TYPE", nullable = false, length = 2)
	private String visitAdmType;

	@Column(name = "VISIT_ADM_TYPE_IND", nullable = false, length = 1)
	private String visitAdmTypeInd;

	@Column(name = "ASSIGN_CARE_LOCN_TYPE", nullable = false, length = 1)
	private String assignCareLocnType;

	@Column(name = "ASSIGN_CARE_LOCN_CODE", nullable = false, length = 4)
	private String assignCareLocnCode;

	@Column(name = "ASSIGN_ROOM_TYPE", length = 1)
	private String assignRoomType;

	@Column(name = "ASSIGN_ROOM_NUM", length = 10)
	private String assignRoomNum;

	@Column(name = "ASSIGN_BED_NUM", length = 8)
	private String assignBedNum;

	@Column(name = "ATTEND_PRACTITIONER_ID", length = 15)
	private String attendPractitionerId;

	@Column(name = "REFERRAL_ID", length = 14)
	private String referralId;

	@Column(name = "APPT_CASE_YN", nullable = false, length = 1, columnDefinition = "CHAR(1) DEFAULT 'N'")
	private String apptCaseYn;

	@Column(name = "APPT_ID", length = 8)
	private String apptId;

	@Column(name = "INVITATION_NO")
	private Long invitationNo;

	@Column(name = "BOOKING_CASE_YN", nullable = false, length = 1, columnDefinition = "CHAR(1) DEFAULT 'N'")
	private String bookingCaseYn;

	@Column(name = "BOOKING_REF_NO", length = 12)
	private String bookingRefNo;

	@Column(name = "SERVICE_CODE", length = 4)
	private String serviceCode;

	@Column(name = "SUBSERVICE_CODE", length = 4)
	private String subserviceCode;

	@Column(name = "ANCILLARY_YN", nullable = false, length = 1, columnDefinition = "CHAR(1) DEFAULT 'N'")
	private String ancillaryYn;

	@Column(name = "SPECIALTY_CODE", length = 4)
	private String specialtyCode;

	@Column(name = "PATIENT_TYPE", length = 4)
	private String patientType;

	@Column(name = "CIRCUMSTANCE_OF_INJURY_CODE", length = 4)
	private String circumstanceOfInjuryCode;

	@Column(name = "AMBULATORY_STATUS", length = 2)
	private String ambulatoryStatus;

	@Column(name = "COURTESY_CODE", length = 2)
	private String courtesyCode;

	@Column(name = "CHIEF_COMPLAINT", length = 200)
	private String chiefComplaint;

	@Column(name = "PATIENT_CONDITION", length = 1)
	private String patientCondition;

	@Column(name = "NEW_OP_EPISODE_YN", length = 1)
	private String newOpEpisodeYn;

	@Column(name = "EPISODE_ID")
	private Long episodeId;

	@Column(name = "OP_EPISODE_VISIT_NUM")
	private Integer opEpisodeVisitNum;

	@Column(name = "ADMIT_PRACTITIONER_ID", length = 15)
	private String admitPractitionerId;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DISCHARGE_DATE_TIME")
	private Date dischargeDateTime;

	@Column(name = "DISP_AUTH_PRACTITIONER_ID", length = 15)
	private String dispAuthPractitionerId;

	@Column(name = "DISPOSITION_TYPE", length = 2)
	private String dispositionType;

	@Column(name = "RECALL_YN", length = 1)
	private String recallYn;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "RECALL_DATE")
	private Date recallDate;

	@Column(name = "DISP_FACILITY_ID", length = 2)
	private String dispFacilityId;

	@Column(name = "DISP_REFERRAL_ID", length = 14)
	private String dispReferralId;

	@Column(name = "MDS_COMPLETE_YN", length = 1)
	private String mdsCompleteYn;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "FISCAL_YEAR")
	private Date fiscalYear;

	@Column(name = "FISCAL_PERIOD")
	private Integer fiscalPeriod;

	@Column(name = "SHIFT_ID", length = 4)
	private String shiftId;

	@Column(name = "BACKDATED_YN", nullable = false, length = 1, columnDefinition = "CHAR(1) DEFAULT 'N'")
	private String backdatedYn;

	@Column(name = "VISIT_STATUS", length = 2)
	private String visitStatus;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "VISIT_STATUS_SET_ON_DATE")
	private Date visitStatusSetOnDate;

	@Column(name = "VISIT_STATUS_SET_BY_USER", length = 30)
	private String visitStatusSetByUser;

	@Column(name = "VISIT_STATUS_SET_REASON", length = 60)
	private String visitStatusSetReason;

	@Column(name = "ADT_STATUS", length = 2)
	private String adtStatus;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "ADT_STATUS_SET_ON_DATE")
	private Date adtStatusSetOnDate;

	@Column(name = "ADT_STATUS_SET_BY_USER", length = 30)
	private String adtStatusSetByUser;

	@Column(name = "ADT_STATUS_SET_REASON", length = 200)
	private String adtStatusSetReason;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "LEAVE_EXPIRY_DATE_TIME")
	private Date leaveExpiryDateTime;

	@Column(name = "OTH_ADT_STATUS", length = 2)
	private String othAdtStatus;

	@Column(name = "IP_LEAVE_STATUS", length = 2)
	private String ipLeaveStatus;

	@Column(name = "CONTACT_REASON_CODE", length = 8)
	private String contactReasonCode;

	@Column(name = "RECALL_REASON", length = 200)
	private String recallReason;

	@Column(name = "RECALL_REASON_CODE", length = 8)
	private String recallReasonCode;

	@Column(name = "REFERRED_YN", length = 1)
	private String referredYn;

	@Column(name = "PRN_VISIT_YN", length = 1)
	private String prnVisitYn;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "PRN_VISIT_BEFORE")
	private Date prnVisitBefore;

	@Column(name = "AE_EPISODE_YN", nullable = false, length = 1, columnDefinition = "CHAR(1) DEFAULT 'N'")
	private String aeEpisodeYn;

	@Column(name = "REVISE_REASON_CODE", length = 8)
	private String reviseReasonCode;

	@Column(name = "CANCEL_REASON_CODE", length = 8)
	private String cancelReasonCode;

	@Column(name = "TEAM_ID", length = 6)
	private String teamId;

	@Column(name = "CREDIT_AUTH_USER_ID", length = 30)
	private String creditAuthUserId;

	@Column(name = "CREDIT_AUTH_REMARKS", length = 50)
	private String creditAuthRemarks;

	@Column(name = "ADMISSION_NO")
	private Long admissionNo;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DECEASED_DATE_TIME")
	private Date deceasedDateTime;

	@Column(name = "SECURITY_LEVEL", length = 1)
	private String securityLevel;

	@Column(name = "PROTECTION_IND", length = 1)
	private String protectionInd;

	@Column(name = "ASSIGN_BED_CLASS_CODE", length = 2)
	private String assignBedClassCode;

	@Column(name = "DISCH_PRACTITIONER_ID", length = 15)
	private String dischPractitionerId;

	@Column(name = "MLC_YN", nullable = false, length = 1, columnDefinition = "CHAR(1) DEFAULT 'N'")
	private String mlcYn;

	@Column(name = "POL_REP_NO", length = 100)
	private String polRepNo;

	@Column(name = "POL_STN_ID", length = 100)
	private String polStnId;

	@Column(name = "POL_ID", length = 30)
	private String polId;

	@Column(name = "INFORMED_TO", length = 2)
	private String informedTo;

	@Column(name = "INFORMED_NAME", length = 200)
	private String informedName;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "INFORMED_DATE_TIME")
	private Date informedDateTime;

	@Column(name = "POST_MORTEM_REQ_YN", length = 1)
	private String postMortemReqYn;

	@Column(name = "PAT_CURR_LOCN_TYPE", length = 1)
	private String patCurrLocnType;

	@Column(name = "PAT_CURR_LOCN_CODE", length = 10)
	private String patCurrLocnCode;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "PAT_TRN_TIME")
	private Date patTrnTime;

	@Column(name = "OSCC_YN", nullable = false, length = 1, columnDefinition = "CHAR(1) DEFAULT 'N'")
	private String osccYn;

	@Column(name = "MARKED_BY_ID", length = 30)
	private String markedById;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "MARKED_DATE")
	private Date markedDate;

	@Column(name = "CLOSED_BY_ID", length = 30)
	private String closedById;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "CLOSED_DATE")
	private Date closedDate;

	@Column(name = "PATIENT_PRIORITY_NO")
	private Integer patientPriorityNo;

	@Column(name = "ASSIGN_BED_TYPE_CODE", length = 2)
	private String assignBedTypeCode;

	@Column(name = "DC_UNIT_CODE", length = 4)
	private String dcUnitCode;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "BED_ALLOCATION_DATE_TIME")
	private Date bedAllocationDateTime;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "MARK_ARRIVAL_DATE_TIME")
	private Date markArrivalDateTime;

	@Column(name = "PRIORITY_ZONE", length = 1)
	private String priorityZone;

	@Column(name = "TREATMENT_AREA_CODE", length = 2)
	private String treatmentAreaCode;

	@Column(name = "BROUGHT_DEAD_YN", nullable = false, length = 1, columnDefinition = "CHAR(1) DEFAULT 'N'")
	private String broughtDeadYn;

	@Column(name = "DISASTER_YN", nullable = false, length = 1, columnDefinition = "CHAR(1) DEFAULT 'N'")
	private String disasterYn;

	@Column(name = "DISASTER_TOWN_CODE", length = 6)
	private String disasterTownCode;

	@Column(name = "PREV_ASSIGN_CARE_LOCN_CODE", length = 4)
	private String prevAssignCareLocnCode;

	@Column(name = "PREV_ASSIGN_ROOM_NUM", length = 10)
	private String prevAssignRoomNum;

	@Column(name = "PREV_SUBSERVICE_CODE", length = 4)
	private String prevSubserviceCode;

	@Column(name = "PREV_ATTEND_PRACTITIONER_ID", length = 15)
	private String prevAttendPractitionerId;

	@Column(name = "PREV_VISIT_ADM_TYPE", length = 2)
	private String prevVisitAdmType;

	@Column(name = "PREV_VISIT_ADM_TYPE_IND", length = 1)
	private String prevVisitAdmTypeInd;

	@Column(name = "FILE_NO", length = 20)
	private String fileNo;

	@Column(name = "MOVEMENT_REASON_CODE", length = 8)
	private String movementReasonCode;

	@Column(name = "QUEUE_ID", length = 10)
	private String queueId;

	@Column(name = "OTHER_RES_CLASS", length = 1)
	private String otherResClass;

	@Column(name = "OTHER_RESOURCE_ID", length = 15)
	private String otherResourceId;

	@Column(name = "PM_YN", nullable = false, length = 1, columnDefinition = "CHAR(1) DEFAULT 'N'")
	private String pmYn;

	@Column(name = "MEDICAL_YN", nullable = false, length = 1, columnDefinition = "CHAR(1) DEFAULT 'N'")
	private String medicalYn;

	@Column(name = "SURGICAL_YN", nullable = false, length = 1, columnDefinition = "CHAR(1) DEFAULT 'N'")
	private String surgicalYn;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "BODY_RELEASE_DATE_TIME")
	private Date bodyReleaseDateTime;

	@Column(name = "DISASTER_TYPE_CODE", length = 4)
	private String disasterTypeCode;

	@Column(name = "HIGH_RISK_YN", nullable = false, length = 1, columnDefinition = "CHAR(1) DEFAULT 'N'")
	private String highRiskYn;

	@Column(name = "TRAUMA_YN", nullable = false, length = 1, columnDefinition = "CHAR(1) DEFAULT 'N'")
	private String traumaYn;

	@Column(name = "MECH_INJURY_CATG_CODE", length = 10)
	private String mechInjuryCatgCode;

	@Column(name = "MECH_INJURY_SUBCATG_CODE", length = 10)
	private String mechInjurySubcatgCode;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "EXP_DISCHARGE_DATE_TIME")
	private Date expDischargeDateTime;

	@Column(name = "HOSP_MAIN", length = 5)
	private String hospMain;

	@Column(name = "HOSP_SUB", length = 5)
	private String hospSub;

	@Column(name = "CARD_ID", length = 13)
	private String cardId;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "EXPIRY_DATE")
	private Date expiryDate;

	@Column(name = "PRIVL_TYPE_CODE", length = 5)
	private String privilTypeCode;

	@Column(name = "ROOM_TEL_EXT_NUM", length = 6)
	private String roomTelExtNum;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DATE_TIME_OF_ACCIDENT")
	private Date dateTimeOfAccident;

	@Column(name = "PLACE_OF_ACCIDENT", length = 100)
	private String placeOfAccident;

	@Column(name = "MV_ACCIDENT_YN", nullable = false, length = 1, columnDefinition = "CHAR(1) DEFAULT 'N'")
	private String mvAccidentYn;

	@Column(name = "RESERVED_NURS_UNIT_CODE", length = 4)
	private String reservedNursUnitCode;

	@Column(name = "RESERVED_ROOM_NO", length = 10)
	private String reservedRoomNo;

	@Column(name = "RESERVED_BED_NO", length = 8)
	private String reservedBedNo;

	@Column(name = "CANCEL_DISCH_PRACTITIONER_ID", length = 15)
	private String cancelDischPractitionerId;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "CANCEL_DISCH_DATE")
	private Date cancelDischDate;

	@Column(name = "ADDED_BY_ID", nullable = false, length = 30, columnDefinition = "VARCHAR2(30) DEFAULT USER")
	private String addedById;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "ADDED_DATE", nullable = false, columnDefinition = "DATE DEFAULT SYSDATE")
	private Date addedDate;

	@Column(name = "ADDED_AT_WS_NO", nullable = false, length = 30)
	private String addedAtWsNo;

	@Column(name = "ADDED_FACILITY_ID", nullable = false, length = 2)
	private String addedFacilityId;

	@Column(name = "MODIFIED_BY_ID", nullable = false, length = 30, columnDefinition = "VARCHAR2(30) DEFAULT USER")
	private String modifiedById;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "MODIFIED_DATE", nullable = false, columnDefinition = "DATE DEFAULT SYSDATE")
	private Date modifiedDate;

	@Column(name = "MODIFIED_AT_WS_NO", nullable = false, length = 30)
	private String modifiedAtWsNo;

	@Column(name = "MODIFIED_FACILITY_ID", nullable = false, length = 2)
	private String modifiedFacilityId;

	@Column(name = "CANCEL_CHECKOUT_REASON_CODE", length = 8)
	private String cancelCheckoutReasonCode;

	@Column(name = "CANCEL_CHECKOUT_BY_ID", length = 30)
	private String cancelCheckoutById;

	@Column(name = "CANCEL_CHECKOUT_REMARKS", length = 250)
	private String cancelCheckoutRemarks;

	@Column(name = "PREV_VISIT_STATUS", length = 2)
	private String prevVisitStatus;

	@Column(name = "PREV_PRACTITIONER_ID", length = 15)
	private String prevPractitionerId;

	@Column(name = "PREV_BROUGHT_DEAD_YN", nullable = false, length = 1, columnDefinition = "CHAR(1) DEFAULT 'N'")
	private String prevBroughtDeadYn;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "PREV_DECEASED_DATE_TIME")
	private Date prevDeceasedDateTime;

	@Column(name = "PREV_MLC_YN", nullable = false, length = 1, columnDefinition = "CHAR(1) DEFAULT 'N'")
	private String prevMlcYn;

	@Column(name = "PREV_PM_YN", nullable = false, length = 1, columnDefinition = "CHAR(1) DEFAULT 'N'")
	private String prevPmYn;

	@Column(name = "DISCHARGE_STATUS_CODE", length = 2)
	private String dischargeStatusCode;

	@Column(name = "COMPLAINT_CODE", length = 8)
	private String complaintCode;

	@Column(name = "ENC_MODIFIED_YN", length = 1)
	private String encModifiedYn;

	@Column(name = "ADMISSION_REMARKS", length = 250)
	private String admissionRemarks;

	@Column(name = "LATE_DISC_REASON_CODE", length = 8)
	private String lateDiscReasonCode;

	@Column(name = "OTHER_LATE_DISC_REASON", length = 200)
	private String otherLateDiscReason;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "INJURY_DATE")
	private Date injuryDate;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "TRMT_START_DATE")
	private Date trmtStartDate;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "TRMT_END_DATE")
	private Date trmtEndDate;

	@Column(name = "WEIGHT_ON_ADMISSION", length = 7)
	private String weightOnAdmission;

	@Column(name = "WEIGHT_ON_ADMISSION_UNIT", length = 1)
	private String weightOnAdmissionUnit;

	@Column(name = "VEHICLE_INVOLVED1_CODE", length = 4)
	private String vehicleInvolved1Code;

	@Column(name = "VEHICLE_INVOLVED2_CODE", length = 4)
	private String vehicleInvolved2Code;

	@Column(name = "PAT_POSITION_CODE", length = 4)
	private String patPositionCode;

	@Column(name = "PROTECTIVE_DEVICE_CODE", length = 4)
	private String protectiveDeviceCode;

	@Column(name = "VEHICLE_REG_NO1", length = 15)
	private String vehicleRegNo1;

	@Column(name = "VEHICLE_REG_NO2", length = 15)
	private String vehicleRegNo2;

	@Column(name = "FORM60_YN", length = 1)
	private String form60Yn;

	@Column(name = "REFERRED_LOCN_CODE", length = 10)
	private String referredLocnCode;

	@Column(name = "TRANSPORT_MODE", length = 10)
	private String transportMode;

	@Column(name = "ARRIVAL_CODE", length = 2)
	private String arrivalCode;

	@Column(name = "ACCOMPANIED_BY_CODE", length = 10)
	private String accompaniedByCode;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "PRE_DIS_INITIATED_DATE_TIME")
	private Date preDisInitiatedDateTime;

	@Column(name = "PRE_DIS_INITIATED_USER", length = 30)
	private String preDisInitiatedUser;

	@Column(name = "DID_YN", nullable = false, length = 1, columnDefinition = "CHAR(1) DEFAULT 'N'")
	private String didYn;

	@Column(name = "PREV_DID_YN", nullable = false, length = 1, columnDefinition = "CHAR(1) DEFAULT 'N'")
	private String prevDidYn;

	@Column(name = "RECALLED_ENC_ID")
	private Long recalledEncId;

	@Column(name = "ADMISSION_FORM_CODES", length = 35)
	private String admissionFormCodes;

	@Column(name = "O_AND_G_YN", nullable = false, length = 1, columnDefinition = "CHAR(1) DEFAULT 'N'")
	private String oAndGYn;

	@Column(name = "NON_EMERG_YN", nullable = false, length = 1, columnDefinition = "CHAR(1) DEFAULT 'N'")
	private String nonEmergYn;

	@Column(name = "OTHER_REASON_REMARKS", length = 100)
	private String otherReasonRemarks;

	@Column(name = "REVISE_VISIT_REMARKS", length = 100)
	private String reviseVisitRemarks;

	@Column(name = "CANCEL_VISIT_REMARKS", length = 100)
	private String cancelVisitRemarks;

	@Column(name = "HEIGHT_ON_ADMISSION", length = 7)
	private String heightOnAdmission;

	@Column(name = "BMI", length = 10)
	private String bmi;

	@Column(name = "DISCHARGE_TO", length = 50)
	private String dischargeTo;

	@Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
	private String dataLifeCycleFlag;

	@Column(name = "ADMISSION_APPROVAL_DETAILS", length = 100)
	private String admissionApprovalDetails;

	@Column(name = "MLC_DEATH_YN", nullable = false, length = 1, columnDefinition = "CHAR(1) DEFAULT 'N'")
	private String mlcDeathYn;

	@Column(name = "MLC_NO_OUTSIDE_DTLS", length = 100)
	private String mlcNoOutsideDtls;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "MLC_CAPTURE_DATE")
	private Date mlcCaptureDate;

	@Column(name = "MLC_REMARKS", length = 500)
	private String mlcRemarks;

	@Column(name = "DEATH_REG_FORM_ACCESSION_NUM", length = 24)
	private String deathRegFormAccessionNum;

	@Column(name = "C4C_YN", length = 1)
	private String c4cYn;

	@Column(name = "CASE_TYPE", length = 4)
	private String caseType;

	@Column(name = "DISASTER_CATEGORY_CODE", length = 2)
	private String disasterCategoryCode;

	@Column(name = "SECONDARY_TRIAGE_QUEUE_NO")
	private Long secondaryTriageQueueNo;
}
