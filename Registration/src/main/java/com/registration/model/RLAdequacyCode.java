package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "RL_ADEQUACY_CODE")
@Data
@NoArgsConstructor
public class RLAdequacyCode {

    @Id
    @Column(name = "ADEQUACY_CODE", length = 50)
    private String adequacyCode;

    @Column(name = "LONG_DESC", length = 255)
    private String longDesc;

    @Column(name = "SHORT_DESC", length = 100)
    private String shortDesc;

    @Column(name = "ADDED_BY_ID", length = 255)
    private String addedById;

    @Column(name = "ADDED_DATE")
    private LocalDateTime addedDate;

    @Column(name = "MODIFIED_BY_ID", length = 255)
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private LocalDateTime modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 50)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 255)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 50)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 255)
    private String modifiedFacilityId;

    @Column(name = "STATUS", length = 1)
    private String status;

    @Column(name = "DEFAULT_YN", length = 1)
    private String defaultYn;
}
