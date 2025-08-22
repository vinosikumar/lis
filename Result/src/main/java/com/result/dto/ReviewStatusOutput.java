package com.result.dto;

import lombok.Data;

@Data
public class ReviewStatusOutput {

    private String ndInsertTechnicalReviewYn;
    private String ndInsertAbnormalReviewYn;
    private String ndInsertNormalReviewYn;
    private String ndHmcYn;
    private int ndInsertAbn;
    private int ndInsertNor;
    private int ndInsertTech;
    private String printResultYn;
    private int insertSpecimenForPrint;
    private String orderId;
    private String orderTypeCode;
    private String encounterId;
}

