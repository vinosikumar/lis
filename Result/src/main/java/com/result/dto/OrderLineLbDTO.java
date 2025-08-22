package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public interface OrderLineLbDTO {
    String getOrderId();
    Integer getPMaxNum();

    String getSpecimenType();
    String getCollLabelGenRule();
    String getCollLabelGenDateTime();
    String getSpecimenCollectYn();
    String getSpecimenCollectDateTime();
    String getSpecimenCollectedBy();
    String getSpecimenReqdYn();
    String getCollReqdYn();
    String getSpecimenCollectRemarks();

    String getDispatchReqdYn();
    String getSpecimenDispatchYn();
    String getSpecimenDispatchDateTime();
    String getSpecimenDispatchedBy();
    String getSpecimenDispatchMode();
    String getSpecimenDispatchRemarks();

    String getAddedById();
    String getAddedDate();
    String getAddedAtWsNo();
    String getAddedFacilityId();

    String getModifiedById();
    String getModifiedDate();
    String getModifiedAtWsNo();
    String getModifiedFacilityId();
}

