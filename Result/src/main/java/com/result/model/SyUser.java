package com.result.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.Date;

@Entity
@Table(name = "SY_USER")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SyUser {

	@Id
	@Column(name = "FACILITY_ID", length = 2, nullable = false)
	private String facilityId;

	@Column(name = "USER_ID", length = 30, nullable = false)
	private String userId;

	@Column(name = "USERNAME", length = 255, nullable = false)
	private String username;

	@Column(name = "PASSWORD", length = 255)
	private String password;

	@Column(name = "PIN_NO", length = 255)
	private String pinNo;

	@Column(name = "FUNC_ROLE", length = 255)
	private String funcRole;

	@Column(name = "FUNC_ROLE_ID", length = 255)
	private String funcRoleId;

	@Temporal(TemporalType.DATE)
	@Column(name = "EFF_DATE_FROM")
	private Date effDateFrom;

	@Temporal(TemporalType.DATE)
	@Column(name = "EFF_DATE_TO")
	private Date effDateTo;

	@Column(name = "DEPT_CODE", length = 1)
	private String deptCode;

	@Column(name = "SECT_CODE", length = 1)
	private String sectCode;

	@Column(name = "PC_ID", length = 255)
	private String pcId;

	@Column(name = "CONTACT_NUM", length = 255)
	private String contactNum;

	@Column(name = "REMARKS", length = 255)
	private String remarks;

	@Column(name = "ADDED_BY_ID", length = 255, nullable = false)
	private String addedById;

	@Temporal(TemporalType.DATE)
	@Column(name = "ADDED_DATE", nullable = false)
	private Date addedDate;

	@Column(name = "MODIFIED_BY_ID", length = 255, nullable = false)
	private String modifiedById;

	@Temporal(TemporalType.DATE)
	@Column(name = "MODIFIED_DATE", nullable = false)
	private Date modifiedDate;

	@Column(name = "STATUS", length = 255, nullable = false)
	private String status;
}
