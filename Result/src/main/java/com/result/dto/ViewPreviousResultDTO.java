package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ViewPreviousResultDTO {

  private String group;
  private String test;
  private String numResult;
  private String failedInT;
  private String failedInD;
  private String failedInQ;
  private String failedInC;
  private String failedInS;
  private String failedInI;

}
