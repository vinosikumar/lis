package com.result.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "RL_INFECTION_LIST_DTL")
public class RlInfectionListDtl {

	@Id
	@Column(name = "ID", nullable = false)
	private Long id;

	@Column(name = "PATIENT_ID", length = 20)
	private String patientId;

	@Column(name = "SPECIMEN_NO")
	private Long specimenNo;

	@Column(name = "ORGANISM_REPORT_DATE")
	private LocalDate organismReportDate;

	@Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
	private String dataLifeCycleFlag;

	@Column(name = "OPERATING_FACILITY_ID", length = 2, nullable = false)
	private String operatingFacilityId;

	@Column(name = "SEQUENCE_NO", nullable = false)
	private Long sequenceNo;

}
