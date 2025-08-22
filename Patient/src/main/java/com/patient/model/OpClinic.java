package com.patient.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Table(name = "OP_CLINIC")
@Data
public class OpClinic {

    @Id
    @Column(name = "FACILITY_ID")
    private String facilityId;

    @Column(name = "CLINIC_CODE")
    private String clinicCode;

    @Column(name = "CARE_LOCN_TYPE_IND")
    private String careLocnTypeInd;

    @Column(name = "CLINIC_TYPE")
    private String clinicType;

    @Column(name = "LONG_DESC")
    private String longDesc;

    @Column(name = "SHORT_DESC")
    private String shortDesc;

    @Column(name = "SPECIALIST_CLINIC_YN")
    private String specialistClinicYn;

    @Column(name = "WORKING_DAY_1")
    private String workingDay1;

    @Column(name = "WORKING_DAY_2")
    private String workingDay2;

    @Column(name = "WORKING_DAY_3")
    private String workingDay3;

    @Column(name = "WORKING_DAY_4")
    private String workingDay4;

    @Column(name = "WORKING_DAY_5")
    private String workingDay5;

    @Column(name = "WORKING_DAY_6")
    private String workingDay6;

    @Column(name = "WORKING_DAY_7")
    private String workingDay7;

    @Column(name = "WORKING_WEEK_APPL_DAY_1")
    private String workingWeekApplDay1;

    @Column(name = "WORKING_WEEK_1_DAY_1")
    private String workingWeek1Day1;

    @Column(name = "WORKING_WEEK_2_DAY_1")
    private String workingWeek2Day1;

    @Column(name = "WORKING_WEEK_3_DAY_1")
    private String workingWeek3Day1;

    @Column(name = "WORKING_WEEK_4_DAY_1")
    private String workingWeek4Day1;

    @Column(name = "WORKING_WEEK_5_DAY_1")
    private String workingWeek5Day1;

    @Column(name = "WORKING_WEEK_APPL_DAY_2")
    private String workingWeekApplDay2;

    @Column(name = "WORKING_WEEK_1_DAY_2")
    private String workingWeek1Day2;

    @Column(name = "WORKING_WEEK_2_DAY_2")
    private String workingWeek2Day2;

    @Column(name = "WORKING_WEEK_3_DAY_2")
    private String workingWeek3Day2;

    @Column(name = "WORKING_WEEK_4_DAY_2")
    private String workingWeek4Day2;

    @Column(name = "WORKING_WEEK_5_DAY_2")
    private String workingWeek5Day2;

    @Column(name = "WORKING_WEEK_APPL_DAY_3")
    private String workingWeekApplDay3;

    @Column(name = "WORKING_WEEK_1_DAY_3")
    private String workingWeek1Day3;

    @Column(name = "WORKING_WEEK_2_DAY_3")
    private String workingWeek2Day3;

    @Column(name = "WORKING_WEEK_3_DAY_3")
    private String workingWeek3Day3;

    @Column(name = "WORKING_WEEK_4_DAY_3")
    private String workingWeek4Day3;

    @Column(name = "WORKING_WEEK_5_DAY_3")
    private String workingWeek5Day3;

    @Column(name = "WORKING_WEEK_APPL_DAY_4")
    private String workingWeekApplDay4;

    @Column(name = "WORKING_WEEK_1_DAY_4")
    private String workingWeek1Day4;

    @Column(name = "WORKING_WEEK_2_DAY_4")
    private String workingWeek2Day4;

    @Column(name = "WORKING_WEEK_3_DAY_4")
    private String workingWeek3Day4;

    @Column(name = "WORKING_WEEK_4_DAY_4")
    private String workingWeek4Day4;

    @Column(name = "WORKING_WEEK_5_DAY_4")
    private String workingWeek5Day4;

    @Column(name = "WORKING_WEEK_APPL_DAY_5")
    private String workingWeekApplDay5;

    @Column(name = "WORKING_WEEK_1_DAY_5")
    private String workingWeek1Day5;

    @Column(name = "WORKING_WEEK_2_DAY_5")
    private String workingWeek2Day5;

    @Column(name = "WORKING_WEEK_3_DAY_5")
    private String workingWeek3Day5;

    @Column(name = "WORKING_WEEK_4_DAY_5")
    private String workingWeek4Day5;

    @Column(name = "WORKING_WEEK_5_DAY_5")
    private String workingWeek5Day5;

    @Column(name = "WORKING_WEEK_APPL_DAY_6")
    private String workingWeekApplDay6;

    @Column(name = "WORKING_WEEK_1_DAY_6")
    private String workingWeek1Day6;

    @Column(name = "WORKING_WEEK_2_DAY_6")
    private String workingWeek2Day6;

    @Column(name = "WORKING_WEEK_3_DAY_6")
    private String workingWeek3Day6;

    @Column(name = "WORKING_WEEK_4_DAY_6")
    private String workingWeek4Day6;

    @Column(name = "WORKING_WEEK_5_DAY_6")
    private String workingWeek5Day6;

    @Column(name = "WORKING_WEEK_APPL_DAY_7")
    private String workingWeekApplDay7;

    @Column(name = "WORKING_WEEK_1_DAY_7")
    private String workingWeek1Day7;

    @Column(name = "WORKING_WEEK_2_DAY_7")
    private String workingWeek2Day7;

    @Column(name = "WORKING_WEEK_3_DAY_7")
    private String workingWeek3Day7;

    @Column(name = "WORKING_WEEK_4_DAY_7")
    private String workingWeek4Day7;

    @Column(name = "WORKING_WEEK_5_DAY_7")
    private String workingWeek5Day7;

    @Column(name = "WORKING_DAY_START_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date workingDayStartTime;

    @Column(name = "WORKING_DAY_END_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date workingDayEndTime;

    @Column(name = "BASE_SLOT_SLAB_TIME")
    @Temporal(TemporalType.TIMESTAMP)
    private Date baseSlotSlabTime;

    @Column(name = "PRIMARY_RESOURCE_CLASS")
    private String primaryResourceClass;

    @Column(name = "MR_LOCATION_CODE")
    private String mrLocationCode;

    @Column(name = "MR_SECTION_TYPE")
    private String mrSectionType;

    @Column(name = "MR_SECTION_CODE")
    private String mrSectionCode;

    @Column(name = "ONLINE_MR_NOTFN_YN")
    private String onlineMrNotfnYn;

    @Column(name = "AGE_GROUP_CODE")
    private String ageGroupCode;

    @Column(name = "LEVEL_OF_CARE_IND")
    private String levelOfCareInd;

    @Column(name = "SPECIALITY_CODE")
    private String specialityCode;

    @Column(name = "DEPT_CODE")
    private String deptCode;

    @Column(name = "SECTION_CODE")
    private String sectionCode;

    @Column(name = "SERVICE_CODE")
    private String serviceCode;

    @Column(name = "PRACT_TYPE")
    private String practType;

    @Column(name = "OPEN_TO_ALL_PRACT_YN")
    private String openToAllPractYn;

    @Column(name = "IDENT_AT_CHECKIN")
    private String identAtCheckin;

    @Column(name = "ALLOW_APPT_YN")
    private String allowApptYn;

    @Column(name = "ALLOW_VISIT_REGN_YN")
    private String allowVisitRegnYn;

    @Column(name = "ALLOW_WALK_IN_YN")
    private String allowWalkInYn;

    @Column(name = "ALLOW_REFERRAL_YN")
    private String allowReferralYn;

    @Column(name = "ALLOW_NON_REFERRAL_YN")
    private String allowNonReferralYn;

    @Column(name = "ALLOW_UNASSIGN_IN_PRACTQ_YN")
    private String allowUnassignInPractqYn;

    @Column(name = "RECORD_VITAL_SIGNS_YN")
    private String recordVitalSignsYn;

    @Column(name = "RECORD_IMMU_YN")
    private String recordImmuYn;

    @Column(name = "RECORD_OUTCOME_YN")
    private String recordOutcomeYn;

    @Column(name = "FI_VISIT_TYPE_APPL_YN")
    private String fiVisitTypeApplYn;

    @Column(name = "FU_VISIT_TYPE_APPL_YN")
    private String fuVisitTypeApplYn;

    @Column(name = "RT_VISIT_TYPE_APPL_YN")
    private String rtVisitTypeApplYn;

    @Column(name = "SR_VISIT_TYPE_APPL_YN")
    private String srVisitTypeApplYn;

    @Column(name = "CS_VISIT_TYPE_APPL_YN")
    private String csVisitTypeApplYn;

    @Column(name = "EM_VISIT_TYPE_APPL_YN")
    private String emVisitTypeApplYn;

    @Column(name = "OP_APPL_YN")
    private String opApplYn;

    @Column(name = "DC_APPL_YN")
    private String dcApplYn;

    @Column(name = "IP_APPL_YN")
    private String ipApplYn;

    @Column(name = "EM_APPL_YN")
    private String emApplYn;

    @Column(name = "VITAL_SIGNS_BATTERY_ID")
    private String vitalSignsBatteryId;

    // New fields added as per your latest request
    @Column(name = "ALCN_CRITERIA")
    private String alcCriteria;

    @Column(name = "DISP_IN_CA_QUEUE_AFTER")
    private String dispInCaQueueAfter;

    @Column(name = "DFLT_FILE_TYPE_CODE")
    private String dfltFileTypeCode;

    @Column(name = "VISIT_SPECIALIST_CLINIC_YN")
    private String visitSpecialistClinicYn;

    @Column(name = "QUEUE_NUM_APPL_YN")
    private String queueNumApplYn;

    @Column(name = "QUEUE_NUM_BY_PRACT_YN")
    private String queueNumByPractYn;

    @Column(name = "QUEUE_NUM_BY_ROOM_YN")
    private String queueNumByRoomYn;

    @Column(name = "QUEUE_NUM_BY_OTHER_RES_YN")
    private String queueNumByOtherResYn;

    @Column(name = "QUEUE_NUM_OTHER_RES_CLASS")
    private String queueNumOtherResClass;

    @Column(name = "QUEUE_NUM_OTHER_RES_TYPE")
    private String queueNumOtherResType;

    @Column(name = "PHYSICAL_LOCATION")
    private String physicalLocation;

    @Column(name = "MAX_WALKIN_FOR_DAY_1")
    private Integer maxWalkinForDay1;

    @Column(name = "MAX_WALKIN_FOR_DAY_2")
    private Integer maxWalkinForDay2;

    @Column(name = "MAX_WALKIN_FOR_DAY_3")
    private Integer maxWalkinForDay3;

    @Column(name = "MAX_WALKIN_FOR_DAY_4")
    private Integer maxWalkinForDay4;

    @Column(name = "MAX_WALKIN_FOR_DAY_5")
    private Integer maxWalkinForDay5;

    @Column(name = "MAX_WALKIN_FOR_DAY_6")
    private Integer maxWalkinForDay6;

    @Column(name = "MAX_WALKIN_FOR_DAY_7")
    private Integer maxWalkinForDay7;

    @Column(name = "EFF_DATE_FROM")
    @Temporal(TemporalType.DATE)
    private Date effDateFrom;

    @Column(name = "EFF_DATE_TO")
    @Temporal(TemporalType.DATE)
    private Date effDateTo;

    @Column(name = "EFF_STATUS")
    private String effStatus;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

    @Column(name = "RD_APPL_YN")
    private String rdApplYn;

    @Column(name = "QMS_INTERFACED_YN")
    private String qmsInterfacedYn;

    @Column(name = "MULTI_SPECIALITY_YN")
    private String multiSpecialityYn;

    @Column(name = "CALC_WAIT_TIME_BASED_ON")
    private String calcWaitTimeBasedOn;

    @Column(name = "DIAG_RECORDING_MAND_YN")
    private String diagRecordingMandYn;

    @Column(name = "ALERT_REQ_BOOK_APPT_YN")
    private String alertReqBookApptYn;

    @Column(name = "POPUP_DESC_BOOK_APPT")
    private String popupDescBookAppt;

    @Column(name = "CONTACT_NO")
    private String contactNo;

    @Column(name = "CLINIC_TYPE_SUB")
    private String clinicTypeSub;

    @Column(name = "CATEGORY")
    private String category;

    @Column(name = "QUEUE_NO_MANDATE")
    private String queueNoMandate;

}
