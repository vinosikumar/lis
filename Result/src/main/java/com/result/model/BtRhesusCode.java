package com.result.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "BT_RHESUS_CODE_MAST")
public class BtRhesusCode {

	@Id
	@Column(name = "RHESUS_CODE", length = 4)
	private String rhesusCode;
	@Column(name = "LONG_DESC", length = 40)
	private String longDesc;
	@Column(name = "SHORT_DESC", length = 15)
	private String shortDesc;
	@Column(name = "ADDED_BY_ID", length = 30)
	private String addedById;
	@Column(name = "ADDED_DATE")
	private LocalDateTime addedByDate;
	@Column(name = "MODIFIED_BY_ID", length = 30)
	private String modifiedById;
	@Column(name = "MODIFIED_DATE")
	private LocalDateTime modifiedDate;
	@Column(name = "ADDED_AT_WS_NO", length = 30)
	private String addedAtWsNo;
	@Column(name = "ADDED_FACILITY_ID", length = 2)
	private String addedfacilityId;
	@Column(name = "MODIFIED_AT_WS_NO", length = 30)
	private String modifiedAtWsNo;
	@Column(name = "MODIFIED_FACILITY_ID", length = 2)
	private String modifiedFacilityId;
	@Column(name = "STATUS", length = 1)
	private String status;

}
