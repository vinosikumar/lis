package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PrintPreferencesDto {

	private String printDischPatResultYn;
	private String printInpatientYn;
	private String printOutpatientYn;
	private String printReferralYn;
	private String printExternalYn;
	private String emailExternalYn;
}
