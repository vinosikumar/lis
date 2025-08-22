package com.emlis.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SectionDTO {

  private String shortName;
  private String reviewResult;
  private String sectionCode;
  private String status;
  private String specimenPrefix;
  private String sectionWord;
  private String sectionInd;
  private String reportEntireSpec;
  private String facilityId;
  private boolean showBbCommButton;
}


