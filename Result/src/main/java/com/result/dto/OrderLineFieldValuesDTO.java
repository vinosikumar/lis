package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderLineFieldValuesDTO {

	private String orderId;
	private Integer orderLineNum;
	private String orderLineFieldLevel;
	private Integer orderLineSeqNum;
	private String orderLineFieldMnemonic;
	private String orderLineFieldType;
	private String orderLineLabelText;
	private String orderLineFieldValue;
	private Double orderLineDoseQtyValue;
	private String orderLineDoseQtyUnit;
	private String acceptOption;
	private String addedById;
	private Date addedDate;
	private String addedAtWsNo;
	private String addedFacilityId;
	private String modifiedById;
	private Date modifiedDate;
	private String modifiedAtWsNo;
	private String modifiedFacilityId;
}
