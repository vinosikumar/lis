package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

    @Entity
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Table(name = "RL_DIFF_REF_HDR", schema = "IBAEHIS")
    public class RlDiffRefHdr {

        @Id
        @Column(name = "DIFF_TEST_CODE", nullable = false)
        private String diffTestCode;

        @Column(name = "NRBC_CODE")
        private String nrbcCode;

        @Column(name = "WBC_CODE")
        private String wbcCode;

        @Column(name = "TOXIN_CODE")
        private String toxinCode;

        @Column(name = "PLAT_CODE")
        private String platCode;

        @Column(name = "TOXIN_FUNCTION_YN")
        private String toxinFunctionYn;

        @Column(name = "PRINT_RESULT_FLAG")
        private String printResultFlag;

        @Column(name = "DISP_TESTS")
        private Integer dispTests;

        @Column(name = "IND_TESTS")
        private Integer indTests;

        @Column(name = "FILM_TESTS")
        private Integer filmTests;

        @Column(name = "MIN_CELL_COUNT")
        private Integer minCellCount;

        @Column(name = "MAX_CELL_COUNT")
        private Integer maxCellCount;

        @Column(name = "ACTUAL_CELL_COUNT")
        private Integer actualCellCount;

        @Column(name = "ADDED_BY_ID")
        private String addedById;

        @Column(name = "MODIFIED_BY_ID")
        private String modifiedById;

        @Column(name = "ADDED_DATE")
        private Date addedDate;

        @Column(name = "MODIFIED_DATE")
        private Date modifiedDate;

        @Column(name = "ADDED_AT_WS_NO", nullable = false)
        private String addedAtWsNo;

        @Column(name = "ADDED_FACILITY_ID", nullable = false)
        private String addedFacilityId;

        @Column(name = "MODIFIED_AT_WS_NO", nullable = false)
        private String modifiedAtWsNo;

        @Column(name = "MODIFIED_FACILITY_ID", nullable = false)
        private String modifiedFacilityId;

        @Column(name = "STATUS")
        private String status;
    }