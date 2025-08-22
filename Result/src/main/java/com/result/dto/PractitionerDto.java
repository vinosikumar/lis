package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PractitionerDto {
	private String attendPractitionerId;
	private String admitPractitionerId;
}
