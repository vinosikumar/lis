package com.result.model;

import java.time.LocalDateTime;

import com.result.model.compositekeys.RlSpecimenLockDetailsId;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "RL_SPECIMEN_LOCK_DETAILS")
public class RlSpecimenLockDetails {

	@EmbeddedId
	private RlSpecimenLockDetailsId rlSpecimenLockDetailsId;

	@Column(name = "PATIENT_ID", length = 20)
	private String patientId;

	@Column(name = "SECTION_CODE", length = 1)
	private String sectionCode;

	@Column(name = "FUNCTION_ID", length = 60)
	private String functionId;

	@Column(name = "LOCKED_BY_ID", length = 30)
	private String lockedById;

	@Column(name = "LOCKED_BY_WS_NO", length = 30)
	private String lockedByWsNo;

	@Column(name = "ADDED_BY_ID", length = 30)
	private String addedById;

	@Column(name = "ADDED_DATE")
	private LocalDateTime addedDate;

	@Column(name = "ADDED_AT_WS_NO", length = 30)
	private String addedAtWsNo;

	@Column(name = "ADDED_FACILITY_ID", length = 2)
	private String addedFacilityId;

	@Column(name = "MODIFIED_BY_ID", length = 30)
	private String modifiedById;

	@Column(name = "MODIFIED_DATE")
	private LocalDateTime modifiedDate;

	@Column(name = "MODIFIED_AT_WS_NO", length = 30)
	private String modifiedAtWsNo;

	@Column(name = "MODIFIED_FACILITY_ID", length = 2)
	private String modifiedFacilityId;

	@Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
	private String dateLifeCycleFlag;

}
