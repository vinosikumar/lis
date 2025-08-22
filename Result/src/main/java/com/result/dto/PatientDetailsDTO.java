package com.result.dto;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatientDetailsDTO {

  private String patientId;
  private String patientName;
  private String gender;
  private String age;
  private String bloodGroup;
  private String rhesusCode;
  private String rhPhenotype;
  private String nationality;
  private String facility;
  private String episodeType;
  private String source;
  private String sourceCode;
  private String sourceType;
  private String sourceDesc;
  private String roomNo;
  private String bedNo;
  private String orderingDoctor;
  private Long visitTfrNo;
  private String attendingDoctor;
  private String referralHospital;
  private String referralPatientId;
  private String location;
  private String race;
  private boolean enableDisablePatientChart;
  private Map<String, Object> patientDetails;
  private String encounterId;
  private String encounterType;
  private String dateOfBirth;
  private String admissionDate;
  private String dischargeDate;
  private String specialty;
}