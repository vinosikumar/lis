package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ListOfSpecimenResultDTO {
	
  private static final String DATE_TIME_PATTERN = "dd-MM-yyyy HH:mm:ss";

  @NotNull(message = "Specimen number cannot be null")
  private String specimenNo;
  
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DATE_TIME_PATTERN)
  private LocalDateTime regdDateTime;
  @NotNull(message = "Patient ID cannot be null")
  private String patientId;
  private String patientName;
  private String gender;
  private String episodeType;
  private String sourceCode;
  private String sourceDesc;
  private String unitNumber;
  private String categoryCode;
  private String categoryYear;
  private String categoryNumber;
  private String urgentIndicator;

}
