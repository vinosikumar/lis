package com.registration.model;

import com.registration.model.compositekeys.RlOnlineInstrumentId;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "RL_ONLINE_INSTRUMENT")
public class RlOnlineInstrument {

    @EmbeddedId
    private RlOnlineInstrumentId id;

    @Column(name = "LONG_DESC", length = 40)
    private String longDesc;

    @Column(name = "SHORT_DESC", length = 15)
    private String shortDesc;

    @Column(name = "DOWNLOAD_YN", length = 1)
    private String downloadYn;

    @Column(name = "PROCESS_TYPE", length = 1)
    private String processType;

    @Column(name = "RELEASE_TYPE", length = 1)
    private String releaseType;

    @Column(name = "PROCEDURE_NAME", length = 30)
    private String procedureName;

    @Column(name = "PERFORM_SITE_CODE", length = 4)
    private String performSiteCode;

    @Column(name = "SPEC_LEN_SUPPORTED")
    private Long specLenSupported;

    @Column(name = "FIRST_LAST_YN", length = 1)
    private String firstLastYn;

    @Column(name = "DEBUG_YN", length = 1)
    private String debugYn;

    @Column(name = "RUN_YN", length = 1)
    private String runYn;

    @Column(name = "TIME_STAMP")
    @Temporal(TemporalType.TIMESTAMP)
    private Date timeStamp;

    @Column(name = "SHARED_INSTR_CODE", length = 8)
    private String sharedInstrCode;

    @Column(name = "SHARED_INST_CODE", length = 8)
    private String sharedInstCode;

    @Column(name = "RESULT_UPDATE_IND", length = 2)
    private String resultUpdateInd;

    @Column(name = "LEAD_TIME_FOR_RESULTS")
    private Long leadTimeForResults;

    @Column(name = "LEAD_TIME_UNITS", length = 3)
    private String leadTimeUnits;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;

    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
    private String modifiedFacilityId;

    @Column(name = "STATUS", length = 1)
    private String status;

    @Column(name = "VER_NO", length = 20)
    private String verNo;

    @Column(name = "PROFILE_BASED_YN", length = 1)
    private String profileBasedYn;
}
