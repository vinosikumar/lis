package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientLookupRequestDTO {
  private String patientId;
  private String episodeType;
  private String episodeId;
  private String visitId;
  private String facilityId;
  private String performSiteCode;
  private String specimenNumber;
  private String languageId;
  private String applicationVersion;
  private String sectionCode;
  private String countryCode;
}
