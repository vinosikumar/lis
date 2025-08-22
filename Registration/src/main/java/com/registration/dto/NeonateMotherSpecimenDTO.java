package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class NeonateMotherSpecimenDTO {

  private String operatingFacilityId;
  private String orderId;
  private String orderTypeCode;
  private Long specimenNo;
  private Long nnSpecimenNo;
  private String patientId;
  private Date specimenCollectDateTime;
  private String cancelledYn;
  private String nnSpecimenNoYn;

}
