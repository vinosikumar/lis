package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SpecimenDetailsDTO {
  
  private static final String DATE_TIME_PATTERN = "dd-MM-yyyy HH:mm:ss";
  private String specimenNo;
  
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DATE_TIME_PATTERN)
  private LocalDateTime specimenRegistered;
  private String episodeType;
  private String assignTo;
  private String workGroupCode;
  private String workGroupDesc;
  private String categoryCode;
  private String categoryYear;
  private String categoryNumber;
  private String performSite;
  private String performLocation;
  private String unitNumber;
  private String priority;
  private String specimenType;
  private String specimenTypeDesc;
  private String histologicalMarkerCode;
  private String histologicalMarkerDesc;
  private String totDays;
  private String specModifyIndicator;
  private String priorityYn;
  private AlertBoxDTO alert;
  private Boolean orderCompletedAlert;
  private Object orderCancelledAlert;
  private String performSiteDesc;
  private String printDraftFlag;
  private String enablePatientMarkers;
  private String enableClinicalComments;
}
