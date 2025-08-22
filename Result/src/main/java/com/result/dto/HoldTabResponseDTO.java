package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HoldTabResponseDTO {
	private EnableDisableButtonDTO enableDisableButton;
	private String total;
	private String holdStatus;
	public LevelOneReviewSaveButtons enableDisableButtons;
}
