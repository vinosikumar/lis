package com.first_review.service;

import com.emlis.common.dto.OrderDetailsDTO;
import com.first_review.dto.SpecimenDetailDTO;

import java.io.IOException;

import org.springframework.dao.DataAccessException;


public interface SpecimenScanService {

    String checkIntervalSpecimen(String specimenNo, String facilityId);

    String checkPatientMarkersExist(String patientId) throws DataAccessException;

    boolean checkSampleExist(Long specimenNo,String operatingFacilityId) throws DataAccessException;

    String checkSpecimenLock(String facilityId, String specimenNo);

    OrderDetailsDTO getOrderDetails(SpecimenDetailDTO orderDetailDTO) throws IOException, InterruptedException;

}
