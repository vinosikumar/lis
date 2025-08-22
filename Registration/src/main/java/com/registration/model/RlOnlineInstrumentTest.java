package com.registration.model;

import com.registration.model.compositekeys.RlOnlineInstrumentTestId;
import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Table(name = "RL_ONLINE_INSTRUMENT_TEST")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RlOnlineInstrumentTest {

    @EmbeddedId
    private RlOnlineInstrumentTestId id;

    @Column(name = "INST_TEST_CODE", length = 40, nullable = false)
    private String instTestCode;

    @Column(name = "RESULT_TYPE", length = 1)
    private String resultType;

    @Column(name = "DECIMAL_PART")
    private Integer decimalPart;

    @Column(name = "CORRECTION_FACTOR")
    private Integer correctionFactor;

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

    @Column(name = "AUTO_RELEASE_RESULT_YN", length = 1)
    private String autoReleaseResultYn;

    @Column(name = "USE_TEST_MASTER_FLAGS_YN", length = 1)
    private String useTestMasterFlagsYn;
}