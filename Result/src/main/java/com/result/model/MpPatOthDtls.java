package com.result.model;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "MP_PAT_OTH_DTLS")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MpPatOthDtls {

	@Id
	@Column(name = "PATIENT_ID", length = 20, nullable = false)
	private String patientId;

	@Column(name = "EDUCATION_LEVEL", length = 2)
	private String educationLevel;

	@Column(name = "VETERANS_MILITARY_STATUS", length = 10)
	private String veteransMilitaryStatus;

	@Column(name = "LIVING_WILL_STATUS", length = 1)
	private String livingWillStatus;

	@Column(name = "ORGAN_DONOR_STATUS", length = 1)
	private String organDonorStatus;

	@Column(name = "REGN_INFORMANT", length = 20)
	private String regnInformant;

	@Column(name = "REGN_COMMENTS", length = 100)
	private String regnComments;

	@Column(name = "GENERAL_REMARKS", length = 500)
	private String generalRemarks;

	@Column(name = "REGN_LOC", length = 20)
	private String regnLoc;

	@Column(name = "REGN_COMPLETE_YN", length = 1, nullable = false)
	private String regnCompleteYn = "Y";

	@Column(name = "BLOOD_GRP", length = 4)
	private String bloodGrp;

	@Column(name = "RH_FACTOR", length = 6)
	private String rhFactor;

	@Column(name = "G6PD_MARKER", length = 15)
	private String g6pdMarker;

	@Column(name = "SICC_MARKER", length = 15)
	private String siccMarker;

	@Column(name = "ADOPTED_YN", length = 1)
	private String adoptedYn;

	@Column(name = "LIVING_DEPENDENCY", length = 2, nullable = false)
	private String livingDependency;

	@Column(name = "LIVING_ARRANGEMENT", length = 2, nullable = false)
	private String livingArrangement;

	@Column(name = "ADDL_FIELD1", length = 30)
	private String addlField1;

	@Column(name = "ADDL_FIELD2", length = 30)
	private String addlField2;

	@Column(name = "ADDL_FIELD3", length = 30)
	private String addlField3;

	@Column(name = "ADDL_FIELD4", length = 30)
	private String addlField4;

	@Column(name = "ADDL_FIELD5", length = 30)
	private String addlField5;

	@Column(name = "ADDED_BY_ID", length = 30, nullable = false)
	private String addedById;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "ADDED_DATE", nullable = false)
	private Date addedDate;

	@Column(name = "ADDED_AT_WS_NO", length = 30, nullable = false)
	private String addedAtWsNo;

	@Column(name = "ADDED_FACILITY_ID", length = 2, nullable = false)
	private String addedFacilityId;

	@Column(name = "MODIFIED_BY_ID", length = 30, nullable = false)
	private String modifiedById;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "MODIFIED_DATE", nullable = false)
	private Date modifiedDate;

	@Column(name = "MODIFIED_AT_WS_NO", length = 30, nullable = false)
	private String modifiedAtWsNo;

	@Column(name = "MODIFIED_FACILITY_ID", length = 2, nullable = false)
	private String modifiedFacilityId;
}
