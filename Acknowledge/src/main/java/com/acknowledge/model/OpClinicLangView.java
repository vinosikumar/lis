package com.acknowledge.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.Date;

@Entity
@Data
@Table(name = "OP_CLINIC_LANG_VW")
public class OpClinicLangView {

    @Id
    @Column(name = "FACILITY_ID")
    private String facilityId;

    @Column(name = "WORKING_WEEK_2_DAY_2")
    private String workingWeek2Day2;

    @Column(name = "WORKING_WEEK_1_DAY_4")
    private String workingWeek1Day4;

    @Column(name = "WORKING_WEEK_3_DAY_4")
    private String workingWeek3Day4;

    @Column(name = "WORKING_WEEK_3_DAY_6")
    private String workingWeek3Day6;

    @Column(name = "LEVEL_OF_CARE_IND")
    private String levelOfCareInd;

    @Column(name = "CLINIC_TYPE")
    private String clinicType;

    @Column(name = "WORKING_WEEK_5_DAY_2")
    private String workingWeek5Day2;

    @Column(name = "WORKING_WEEK_APPL_DAY_5")
    private String workingWeekApplDay5;

    @Column(name = "RT_VISIT_TYPE_APPL_YN")
    private String rtVisitTypeApplYn;

    @Column(name = "WORKING_WEEK_5_DAY_7")
    private String workingWeek5Day7;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "QUEUE_NUM_BY_ROOM_YN")
    private String queueNumByRoomYn;

    @Column(name = "QUEUE_NUM_OTHER_RES_TYPE")
    private String queueNumOtherResType;

    @Column(name = "WORKING_WEEK_4_DAY_5")
    private String workingWeek4Day5;

    @Column(name = "WORKING_WEEK_2_DAY_7")
    private String workingWeek2Day7;

    @Column(name = "BASE_SLOT_SLAB_TIME")
    private Date baseSlotSlabTime;

    @Column(name = "EFF_DATE_FROM")
    private Date effDateFrom;

    @Column(name = "WORKING_WEEK_3_DAY_7")
    private String workingWeek3Day7;

    @Column(name = "MULTI_SPECIALITY_YN")
    private String multiSpecialityYn;

    @Column(name = "OP_APPL_YN")
    private String opApplYn;

    @Column(name = "DISP_IN_CA_QUEUE_AFTER")
    private String dispInCaQueueAfter;

    @Column(name = "EFF_STATUS")
    private String effStatus;

    @Column(name = "LANGUAGE_ID")
    private String languageId;

    @Column(name = "WORKING_WEEK_5_DAY_1")
    private String workingWeek5Day1;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "SPECIALITY_CODE")
    private String specialityCode;

    @Column(name = "WORKING_WEEK_4_DAY_1")
    private String workingWeek4Day1;

    @Column(name = "WORKING_WEEK_4_DAY_7")
    private String workingWeek4Day7;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "WORKING_DAY_7")
    private String workingDay7;

    @Column(name = "WORKING_WEEK_3_DAY_2")
    private String workingWeek3Day2;

    @Column(name = "WORKING_WEEK_2_DAY_4")
    private String workingWeek2Day4;

    @Column(name = "WORKING_WEEK_1_DAY_5")
    private String workingWeek1Day5;

    @Column(name = "MR_SECTION_TYPE")
    private String mrSectionType;

    @Column(name = "ALLOW_APPT_YN")
    private String allowApptYn;

    @Column(name = "WORKING_WEEK_5_DAY_3")
    private String workingWeek5Day3;

    @Column(name = "MR_LOCATION_CODE")
    private String mrLocationCode;

    @Column(name = "WORKING_DAY_3")
    private String workingDay3;

    @Column(name = "WORKING_WEEK_1_DAY_7")
    private String workingWeek1Day7;

    @Column(name = "ORDBY")
    private Long orderBy;

    @Column(name = "WORKING_WEEK_2_DAY_5")
    private String workingWeek2Day5;

    @Column(name = "WORKING_DAY_START_TIME")
    private Date workingDayStartTime;

    @Column(name = "WORKING_DAY_END_TIME")
    private Date workingDayEndTime;

    @Column(name = "EM_VISIT_TYPE_APPL_YN")
    private String emVisitTypeApplYn;

    @Column(name = "ALLOW_VISIT_REGN_YN")
    private String allowVisitRegnYn;

    @Column(name = "CARE_LOCN_TYPE_IND")
    private String careLocnTypeInd;

    @Column(name = "WORKING_WEEK_APPL_DAY_4")
    private String workingWeekApplDay4;

    @Column(name = "WORKING_DAY_5")
    private String workingDay5;

    @Column(name = "DEPT_CODE")
    private String deptCode;

    @Column(name = "SERVICE_CODE")
    private String serviceCode;

    @Column(name = "RECORD_VITAL_SIGNS_YN")
    private String recordVitalSignsYn;

    @Column(name = "RECORD_IMMU_YN")
    private String recordImmuYn;

    @Column(name = "RECORD_OUTCOME_YN")
    private String recordOutcomeYn;

    @Column(name = "SECTION_CODE")
    private String sectionCode;

    @Column(name = "EFF_DATE_TO")
    private Date effDateTo;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "CLINIC_CODE")
    private String clinicCode;

    @Column(name = "SHORT_DESC")
    private String shortDesc;

    @Column(name = "LONG_DESC")
    private String longDesc;

}

