package com.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SpecimenGenerateDTO {

  private String specimenGenerateYn;
  private String categoryUsedYn;
  private String printReqSlipYn;
  private String printPrevResultYn;
  private String autoGenCategoryYn;
  private String printSpecLabelAlways;

}
