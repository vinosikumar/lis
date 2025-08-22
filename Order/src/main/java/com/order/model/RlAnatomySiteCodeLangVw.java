package com.order.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.Date;

@Entity
@Table(name = "RL_ANATOMY_SITE_CODE_LANG_VW")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RlAnatomySiteCodeLangVw {

	@Id
	@Column(name = "ANATOMY_SITE_CODE", length = 4, nullable = false)
	private String anatomySiteCode;

	@Column(name = "LANGUAGE_ID", length = 2, nullable = false)
	private String languageId;

	@Column(name = "ORDBY")
	private Integer orderBy;

	@Column(name = "LONG_DESC", length = 100)
	private String longDesc;

	@Column(name = "SHORT_DESC", length = 100)
	private String shortDesc;

	@Column(name = "ADDED_BY_ID", length = 30, nullable = false)
	private String addedById;

	@Column(name = "ADDED_DATE", nullable = false)
	@Temporal(TemporalType.TIMESTAMP)
	private Date addedDate;

	@Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
	private String addedAtWsNo;

	@Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
	private String addedFacilityId;

	@Column(name = "MODIFIED_BY_ID", length = 30, nullable = false)
	private String modifiedById;

	@Column(name = "MODIFIED_DATE", nullable = false)
	@Temporal(TemporalType.TIMESTAMP)
	private Date modifiedDate;

	@Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
	private String modifiedAtWsNo;

	@Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
	private String modifiedFacilityId;

	@Column(name = "STATUS", length = 1)
	private String status;
}
