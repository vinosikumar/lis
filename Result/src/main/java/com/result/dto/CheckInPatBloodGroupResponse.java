package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CheckInPatBloodGroupResponse {
	private String bloodGroup;
	private String rhesusCode;
	private String antibody;
	private String rhPhenoTypeCode;
	private String stat;
	private String rareBloodGroupYn;
}
