package com.patient.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "CA_EXT_INT_PARAM", schema = "IBAEHIS")
public class CaExtIntParam {

	@Id
	@Column(name = "FACILITY_ID", length = 2, nullable = false)
	private String facilityId;

	@Column(name = "APP_SERVER_URL", length = 100)
	private String appServerUrl;

	@Column(name = "PAT_HIST_FUNC_URL", length = 400)
	private String patHistFuncUrl;
}