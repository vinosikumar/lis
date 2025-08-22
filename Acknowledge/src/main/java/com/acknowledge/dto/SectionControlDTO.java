package com.acknowledge.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SectionControlDTO {

  private Integer maxRequests;
  private Integer currentRequests;
  private String allowDuplicateTestsInRegn;
  private String categoryUsedYn;
  private String autoGenCategoryYn;
  private String specGenYn;

}
