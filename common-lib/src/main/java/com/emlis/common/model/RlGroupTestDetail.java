package com.emlis.common.model;

import com.emlis.common.model.compositekeys.RlGroupTestDetailId;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "RL_GROUP_TEST_DETAIL")
public class RlGroupTestDetail {

	@EmbeddedId
	private RlGroupTestDetailId id;

	@Column(name = "ADDED_BY_ID", length = 255)
	private String addedById;

	@Column(name = "MODIFIED_BY_ID", length = 255)
	private String modifiedById;

	@Column(name = "ADDED_DATE")
	private Date addedDate;

	@Column(name = "MODIFIED_DATE")
	private Date modifiedDate;

	@Column(name = "ADDED_AT_WS_NO", length = 255, nullable = false)
	private String addedAtWsNo;

	@Column(name = "ADDED_FACILITY_ID", length = 255, nullable = false)
	private String addedFacilityId;

	@Column(name = "MODIFIED_AT_WS_NO", length = 255, nullable = false)
	private String modifiedAtWsNo;

	@Column(name = "MODIFIED_FACILITY_ID", length = 255, nullable = false)
	private String modifiedFacilityId;
	
}
