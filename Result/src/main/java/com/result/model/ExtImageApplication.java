package com.result.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Entity
@Table(name = "CA_EXT_IMAGE_APPL")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExtImageApplication {

	@Id
	@Column(name = "EXT_IMAGE_APPL_ID")
	private String extImageApplId;

	@Column(name = "EXT_IMAGE_APPL_NAME")
	private String extImageApplName;

	@Column(name = "BASE_URL")
	private String baseUrl;

	@Column(name = "DEFAULT_USER_ID")
	private String defaultUserId;

	@Column(name = "DEFAULT_USER_PASSWORD")
	private String defaultUserPassword;

	@Column(name = "RESULT_ENTRY")
	private String resultEntry;

	@Column(name = "EFF_DATE_FROM")
	private LocalDate effDateFrom;

	@Column(name = "EFF_DATE_TO")
	private LocalDate effDateTo;

	@Column(name = "EFF_STATUS")
	private String effStatus;

	@Column(name = "ADDED_BY_ID")
	private String addedById;

	@Column(name = "ADDED_DATE")
	private LocalDate addedDate;

	@Column(name = "ADDED_AT_WS_NO")
	private String addedAtWsNo;

	@Column(name = "ADDED_FACILITY_ID")
	private String addedFacilityId;

	@Column(name = "MODIFIED_BY_ID")
	private String modifiedById;

	@Column(name = "MODIFIED_DATE")
	private LocalDate modifiedDate;

	@Column(name = "MODIFIED_AT_WS_NO")
	private String modifiedAtWsNo;

	@Column(name = "MODIFIED_FACILITY_ID")
	private String modifiedFacilityId;

	@Column(name = "IMAGE_LINK_YN")
	private String imageLinkYn;

	@Column(name = "ORDER_CONTROL_YN")
	private String orderControlYn;

	@Column(name = "RESULT_IN_OR_YN")
	private String resultInOrYn;

	@Column(name = "ORDERABLE_LINK_MANDATORY_YN")
	private String orderableLinkMandatoryYn;

	@Column(name = "IMAGE_LINK_ICON_YN")
	private String imageLinkIconYn;

	@Column(name = "PARAM_DEF_STR")
	private String paramDefStr;
}
