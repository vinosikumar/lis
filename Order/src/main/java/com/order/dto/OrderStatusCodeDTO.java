package com.order.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for OrOrderStatusCode.
 */
@Data
public class OrderStatusCodeDTO {
    private String orderStatusCode;
    private String longDesc;
    private String shortDesc;
    private String orderStatusType;
    private String addedById;
    private LocalDateTime addedDate;
    private String addedAtWsNo;
    private String addedFacilityId;
    private String modifiedById;
    private LocalDateTime modifiedDate;
    private String modifiedAtWsNo;
    private String modifiedFacilityId;

}
