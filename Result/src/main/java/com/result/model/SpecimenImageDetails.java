package com.result.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Builder;
import lombok.Data;

@Data
@Entity
@Builder
@Table(name = "RL_SPECIMEN_IMAGE_DTLS")
public class SpecimenImageDetails {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID", nullable = false)
	private Long id;

	@Column(name = "OPERATING_FACILITY_ID", length = 2)
	private String operatingFacilityId;

	@Column(name = "SPECIMEN_NO", length = 20)
	private String specimenNo;

	@Column(name = "TEST_CODE", length = 30)
	private String testCode;

	@Column(name = "SAMPLE_ID", length = 5)
	private String sampleId;

	@Column(name = "ANATOMY_SITE_CODE", length = 4)
	private String anatomySiteCode;

	@Column(name = "TISSUE_DESC_CODE", length = 4)
	private String tissueDescCode;

	@Column(name = "INTERFACE_FILE_ID", length = 100)
	private String interfaceFileId;

	@Column(name = "ADDED_BY_ID", length = 30)
	private String addedById;

	@Column(name = "ADDED_DATE")
	private LocalDateTime addedDate;

	@Column(name = "ADDED_FACILITY_ID", length = 2)
	private String addedFacilityId;

	@Column(name = "ADDED_AT_WS_NO", length = 30)
	private String addedAtWsNo;

	@Column(name = "MODIFIED_BY_ID", length = 30)
	private String modifiedById;

	@Column(name = "MODIFIED_DATE")
	private LocalDateTime modifiedDate;

	@Column(name = "MODIFIED_FACILITY_ID", length = 2)
	private String modifiedFacilityId;

	@Column(name = "MODIFIED_AT_WS_NO", length = 30)
	private String modifiedAtWsNo;

	@Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
	private String dataLifeCycleFlag;
}
