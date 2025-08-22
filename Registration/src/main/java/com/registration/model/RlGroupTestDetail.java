package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "RL_GROUP_TEST_DETAIL")
public class RlGroupTestDetail {

    @Id
    @Column(name = "GROUP_TEST_CODE", length = 10, nullable = false)
    private String groupTestCode;

    @Column(name = "TEST_CODE", length = 10, nullable = false)
    private String testCode;

    @Column(name = "ADDED_BY_ID", length = 30, nullable = true)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 30, nullable = true)
    private String modifiedById;

    @Column(name = "ADDED_DATE", nullable = true)
    private LocalDate addedDate;

    @Column(name = "MODIFIED_DATE", nullable = true)
    private LocalDate modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
    private String modifiedFacilityId;
}
