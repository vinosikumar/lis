package com.result.model;


import com.result.model.compositekeys.OnlineReportsId;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_ONLINE_REPORTS")
public class OnlineReports {

	@EmbeddedId
	private OnlineReportsId id;

	@Column(name = "PRINT_REQD_YN")
	private String printReqdYn;

	@Column(name = "ADDED_BY_ID")
	private String addedById;

	@Column(name = "ADDED_DATE")
	private java.util.Date addedDate;

	@Column(name = "MODIFIED_BY_ID")
	private String modifiedById;

	@Column(name = "MODIFIED_DATE")
	private java.util.Date modifiedDate;

	@Column(name = "ADDED_AT_WS_NO")
	private String addedAtWsNo;

	@Column(name = "ADDED_FACILITY_ID")
	private String addedFacilityId;

	@Column(name = "MODIFIED_AT_WS_NO")
	private String modifiedAtWsNo;

	@Column(name = "MODIFIED_FACILITY_ID")
	private String modifiedFacilityId;
}