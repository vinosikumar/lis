package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IntervalTestTempDTO {

  private String groupTestCode;
  private String testCode;
  private Long specimenNo;
  private LocalDateTime collectionDateTime;
}
