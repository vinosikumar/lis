package com.result.service;

import java.io.IOException;
import java.util.Map;

import com.emlis.common.dto.OrderDetailsDTO;
import com.result.dto.SectionControlDTO;
import com.result.dto.SpecimenDetailDTO;
import org.springframework.dao.DataAccessException;

public interface SpecimenScanService {
    void checkConfidentialAccess(Long specimenNo, String facilityId, String userId, String languageId)
            throws IOException, InterruptedException;

    String getSpecimenFoundInRev(Long specimenNo, String facilityId);

    int checkSpecimenToBeVerified(Long specimenNo, String facilityId);

    Map<String, Object> getSiteDescription(String facilityId, String languageId, String sectionCode,
            String performSiteCode, String userId) throws IOException, InterruptedException;

    SpecimenDetailDTO getSpecimenNo(Long specimenNo, String facilityId, String userId, String sectionCode,
                    String performSiteCode) throws IOException, InterruptedException;

    String checkSpecimenLock(String facilityId, String specimenNo);
    OrderDetailsDTO getOrderDetails(SpecimenDetailDTO orderDetailDTO) throws IOException, InterruptedException;
    String[] checkOrderStatusType(String statusCode);
    String getOrderCodesHdr(String orderStatusType);

    SpecimenDetailDTO flGetSpecimenNo(Long specimenNo, String facilityId, String userId, String sectionCode,
                                    String performSiteCode,String languageId);
    String checkSampleExist(Long specimenNo,String operatingFacilityId) throws DataAccessException;
    Map<String, Boolean> enableDisableButtons(String mode);
    SectionControlDTO getAutoGrossSample(String sectionId, String facilityId);

    String getSpecimenInNormalRev(Long specimenNo, String facilityId);

    Map<String, String> getBlRefferalDtls(String referalCode);
}
