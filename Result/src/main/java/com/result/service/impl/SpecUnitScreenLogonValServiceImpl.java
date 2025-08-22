package com.result.service.impl;

import com.emlis.common.dto.SectionDTO;
import com.emlis.common.repository.SectionCodeRepository;
import com.emlis.common.service.RecordGroupRedisService;
import com.result.constant.Variables;
import com.result.dto.FlPreQueryDto;
import com.result.dto.ProductCodeDescDto;
import com.result.dto.SiteCodeDescriptionDTO;
import com.result.dto.SpecimenProjection;
import com.result.exception.BusinessException;
import com.result.exception.ErrorCodes;
import com.result.model.RlTechnicianReview;
import com.result.repository.*;
import com.result.service.HoldAndSaveService;
import com.result.service.ResultEntryService;
import com.result.service.ResultEntrySpecimenScan;
import com.result.service.SpecUnitScreenLogonValService;
import com.result.utils.DateUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

@Service
@RequiredArgsConstructor
@Slf4j
public class SpecUnitScreenLogonValServiceImpl implements SpecUnitScreenLogonValService {

    private final BtProductMastRepository btProductMastRepository;
    private final BdLabScreenGroupDtlRepository bdLabScreenGroupDtlRepository;
    private final BtLabScreenGroupDtlRepository btLabScreenGroupDtlRepository;
    private final UserDepartmentRepository userDepartmentRepository;
    private final RlTechnicianReviewRepository rlTechnicianReviewRepository;
    private final RecordGroupRedisService recordGroupRedisService;
    private final ResultEntrySpecimenScan resultEntrySpecimenScan;
    @Autowired
    @Lazy
    public ResultEntryService resultEntryService;
    @Autowired
    @Lazy
    public HoldAndSaveService holdAndSaveService;
    private static final String SINGLE_SECTION_CODE= "singleSectionCode";
    private static final String PRODUCT_COUNT = "productCount";
    private static final String SECTION_COUNT = "sectionCount";




    /**
     * Populate_Product_For_Selection FROM SPEC_UNIT_SCREEN_LOGON_VAL_PKG
     * @param flPreQueryDto
     * @Param result map
     */
    void populateProductForSelection(FlPreQueryDto flPreQueryDto, Map<String, Object> result) {
        String currentDate = DateUtils.getCurrentDate();
        String userId = flPreQueryDto.getUserId();
        String unitNo = flPreQueryDto.getSpecimenOrUnitNo();
        String facilityId = flPreQueryDto.getFacilityId();
        boolean groupExists = recordGroupRedisService.groupExists(Variables.UNIT_PROD_RG,Variables.FLR,flPreQueryDto.getUserId(), currentDate);
        if(groupExists) {
            recordGroupRedisService.deleteAllRecordRow(Variables.UNIT_PROD_RG,Variables.FLR,userId,currentDate);
        }
        List<ProductCodeDescDto> productCodeDescDtos = new ArrayList<>();
        try {
            productCodeDescDtos = btProductMastRepository.findDistinctProductDescriptionsBTLab(unitNo, facilityId);
            result.put(Variables.GV_BT_BD_INDICATOR, Variables.BT);
            if (productCodeDescDtos.isEmpty()) {
                productCodeDescDtos = btProductMastRepository.findDistinctProductDescriptionsBdLab(unitNo, facilityId);
                result.put(Variables.GV_BT_BD_INDICATOR, Variables.BD);
            }
        } catch (Exception e) {
            throwBusinessException(ErrorCodes.ERROR_RL7072, flPreQueryDto.getLanguageId());
        }
        int size = productCodeDescDtos.size();
        if (size == 0) {
            log.error("Result is Empty for Populate_Product_For_Selection so throwing RL7136");
            throwBusinessException(ErrorCodes.ERROR_RL7136, flPreQueryDto.getLanguageId());
        }
        //Inserting records to redis
        recordGroupRedisService.createRecordGroup(Variables.UNIT_PROD_RG,Variables.FLR,userId,currentDate);
        recordGroupRedisService.addMultipleRowsToRecordGroup(Variables.UNIT_PROD_RG,Variables.FLR,userId,currentDate,convertDtoListToObjectArrayList(productCodeDescDtos));

        if(size >1) {
            result.put("unitProductCodeVisible", Boolean.TRUE);
            result.put("unitProductCodeEnable",Boolean.TRUE);
            result.put("unitProductCodeNavigable",Boolean.TRUE);
        }
        if(size == 1) {
            result.put("singleProductCode", productCodeDescDtos.get(0).getProductCode());
        }
        result.put(PRODUCT_COUNT, size);
    }

    /**
     * Procedure Populate_Section_For_Selection
     * @param unitNo
     * @param performingFacilityId
     * @param result
     * @param iSpecUnitFlag
     */
    void populateSectionForSelection(String unitNo, String performingFacilityId, String userId, Map<String, Object> result, String iSpecUnitFlag, String languageId) {
        List<String> bdSectionCodes = bdLabScreenGroupDtlRepository.findDistinctSectionCodes(unitNo,performingFacilityId);
        List<String> btSectionCodes = btLabScreenGroupDtlRepository.findDistinctSectionCodes(unitNo,performingFacilityId);
        String currentDate = DateUtils.getCurrentDate();
        String gvBtIndicator = (String) result.get(Variables.GV_BT_BD_INDICATOR);
        String sKeyOperation = (String) result.get(Variables.S_KEY_OPERATION);
        boolean groupExists = recordGroupRedisService.groupExists(Variables.UNIT_SEC_RG,Variables.FLR,userId, currentDate);
        if(groupExists) {
            recordGroupRedisService.deleteAllRecordRow(Variables.UNIT_PROD_RG,Variables.FLR,userId,currentDate);
        }
        List<Map<String,Object>> sectionCOdeShortNameMap = new ArrayList<>();
        try {

            if (Variables.BT.equals(gvBtIndicator)) {
                sectionCOdeShortNameMap = btProductMastRepository.findBtSectionCodesAsMap(unitNo, performingFacilityId, userId);
            } else {
                sectionCOdeShortNameMap = btProductMastRepository.findBdSectionCodesAsMap(unitNo, performingFacilityId, userId);
            }
        } catch (Exception e) {
            throwBusinessException(ErrorCodes.ERROR_RL7072, languageId);
        }
        int size = sectionCOdeShortNameMap.size();

        if(size > 1) {
            result.put("unitSectionCodeVisible", Boolean.TRUE);
            result.put("unitSectionCodeEnable",Boolean.TRUE);
            result.put("unitSectionCodeNavigable",Boolean.TRUE);

            if(!Variables.K.equals(sKeyOperation)) {
                if(Variables.BD.equals(gvBtIndicator)) {
                    if (!bdSectionCodes.isEmpty()) {
                        result.put(SINGLE_SECTION_CODE, bdSectionCodes.get(0));
                    } else {
                        String sectionCode = checkUnitTechRevBd(unitNo, performingFacilityId, userId);
                        if (sectionCode != null) {
                            result.put(SINGLE_SECTION_CODE, sectionCode);
                        }
                    }
                } else {
                    if(!btSectionCodes.isEmpty()) {
                        result.put(SINGLE_SECTION_CODE, btSectionCodes.get(0));
                    } else {
                        String sectionCode = checkUnitTechRevBt(unitNo,performingFacilityId,userId);
                        if(sectionCode != null) {
                            result.put(SINGLE_SECTION_CODE,sectionCode);
                        }
                    }
                }
            }

        }

        if(size == 1) {
            result.put(SINGLE_SECTION_CODE,sectionCOdeShortNameMap.get(0).get("sectionCode"));
        }
        result.put(SECTION_COUNT, size);
        if(Variables.U.equals(iSpecUnitFlag)) {
            result.put("errorText", ErrorCodes.ERROR_RL7136);
        }

    }

    /**
     * Updates the section code and related metadata in the provided result map
     * based on the given section and operating facility details.
     * <p>
     * This method simulates the logic of a stored procedure named <b>Change_ND_Sect_Code</b>.
     * It checks for validity of the section code, updates section information if the
     * new section code differs, fetches relevant descriptions and access types, and
     * populates the result map accordingly.
     * </p>
     *
     * @param sectionCode         The current section code to be validated or used as fallback.
     * @param operatingFacilityId The ID of the operating facility associated with the section.
     * @param ndSectionCode       The new section code to be applied. If null or blank, an exception is thrown.
     * @param result              A map where various section-related attributes will be populated as output.
     *
     * @throws IOException              If an I/O error occurs during external service communication.
     * @throws InterruptedException     If the thread executing is interrupted during service calls.
     * @throws BusinessException        If business rule validations fail (e.g., section is inactive or locked).
     *
     */
    private void changeNdSectCode (String sectionCode,String operatingFacilityId,String userId, String ndSectionCode,Map<String,Object> result, String languageId) throws IOException, InterruptedException {
        if(!StringUtils.hasText(ndSectionCode)){
            throwBusinessException(ErrorCodes.ERROR_009150, languageId);
        }

        String[] sectionDesc = resultEntryService.getUserSectionDesc(sectionCode,operatingFacilityId,userId);
        String vStat = sectionDesc[1];

        if(Variables.N.equals(vStat)) {
            throwBusinessException(ErrorCodes.ERROR_RL1000,languageId);
        }
        if(Variables.L.equals(vStat)) {
            throwBusinessException(ErrorCodes.ERROR_RL1075,languageId);
        }

        if(!sectionCode.equals(ndSectionCode)) {
            ndSectionCode = sectionCode;
           SectionDTO sectionDTO = getSectionDesc(ndSectionCode,operatingFacilityId);
           result.put("shortDesc", sectionDTO.getShortName());
           result.put("reviewResult", sectionDTO.getReviewResult());
           result.put("specimenPrefix", sectionDTO.getSpecimenPrefix());
           result.put("status", sectionDTO.getStatus());
           result.put("useSectionWordYN", sectionDTO.getSectionWord());
           result.put("ndSectionCode", sectionCode);
           Map<String,Object> categoryUsed = holdAndSaveService.getCategoryUsed(operatingFacilityId,ndSectionCode);
           result.putAll(categoryUsed);
        }
        String locAccessType = getLocAccessType(operatingFacilityId, userId, ndSectionCode,languageId);
        SiteCodeDescriptionDTO siteCodeDescriptionDTO = resultEntrySpecimenScan.getDefaultSiteCode(operatingFacilityId,sectionCode,locAccessType,userId);
        result.put("performSiteCode", siteCodeDescriptionDTO.getSiteCode());
        result.put("siteDescription", siteCodeDescriptionDTO.getSiteDescription());
        result.put("locAccessType", locAccessType);
    }

    /**
     * Procedure Specimen_Unit_Logon_Validation
     * @param preQueryDto
     * @return
     */
    @Override
    public void specimenUnitLogonValidation(FlPreQueryDto preQueryDto,Map<String,Object> result) throws IOException, InterruptedException {
        String performingFacilityId = preQueryDto.getFacilityId();
        String unitNo = preQueryDto.getSpecimenOrUnitNo();

        String operationModules = resultEntryService.getOperationalModules(performingFacilityId);
        populateProductForSelection(preQueryDto,result);
        int productCount = getIntValueFromObj(result.get(PRODUCT_COUNT));
        if(productCount > 0) {
            populateSectionForSelection(unitNo,performingFacilityId,preQueryDto.getUserId(),result,Variables.U,preQueryDto.getLanguageId());
            int sectionCount = getIntValueFromObj(result.get(SECTION_COUNT));
            if(sectionCount == 1 && productCount == 1) {
                populateQueryDetails(result,unitNo,performingFacilityId,preQueryDto.getUserId(),preQueryDto.getUnitSectionCode(),preQueryDto.getSectionCode(),preQueryDto.getLanguageId());
            }
        }

    }

    /**
     * Procedure Populate_Query_Details
     * @param result
     * @param unitNo
     * @param facilityId
     */
    @Override
    public void populateQueryDetails(Map<String,Object> result,String unitNo,String facilityId,String userId,String unitSectionCode,String sectionCode,String languageId) throws IOException, InterruptedException {
        String productCode = (String) result.get("singleProductCode");
        changeNdSectCode(sectionCode,facilityId,unitSectionCode,userId,result,languageId);
        String gvBtBdIndicator = (String) result.get(Variables.GV_BT_BD_INDICATOR);
        if(Variables.BT.equals(gvBtBdIndicator)) {
           String specimenNo = getDistinctSpecimenNoBt(unitNo,productCode,facilityId,sectionCode,languageId);
           result.put("specimenNo", specimenNo);
        } else {
            String sampleType = resultEntrySpecimenScan.getBdSampleType(unitNo,productCode,facilityId,sectionCode);
            List<SpecimenProjection> specimenProjections = bdLabScreenGroupDtlRepository.findDistinctSpecimens(unitNo,productCode,facilityId,sectionCode,sampleType);
            if(!specimenProjections.isEmpty()) {
                result.put("specimenNo", specimenProjections.get(0).getSpecimenNo());
            }
        }

        //Need to write pre query and post query
    }


    private String checkUnitTechFun(String unitNo,String facilityId,String userId, BiFunction<String,String,List<Long>> unitTechFun) {
        List<Long> specimenNos = unitTechFun.apply(unitNo,facilityId);
        List<String> sectionCodes = userDepartmentRepository.getSectionCodeByFacilityIdAndUserId(facilityId,userId);
        RlTechnicianReview rlTechnicianReview = rlTechnicianReviewRepository.findFirstById_SpecimenNoInAndId_OperatingFacilityIdAndSectionCodeInOrderBySectionCode(specimenNos,facilityId,sectionCodes);
        return  rlTechnicianReview != null ? rlTechnicianReview.getSectionCode() : null;
    }

    /**
     *Procedure CHECK_UNIT_TECH_REV_BT
     */
    String checkUnitTechRevBt(String unitNo, String facilityId, String userId) {
        return checkUnitTechFun(unitNo,facilityId,userId,btLabScreenGroupDtlRepository::getSpecimenNoByUnitNoAndPerformingFacilityId);
    }

    /**
     *Procedure CHECK_UNIT_TECH_REV_BD
     */
    String checkUnitTechRevBd(String unitNo, String facilityId, String userId) {
        return  checkUnitTechFun(unitNo,facilityId,userId,bdLabScreenGroupDtlRepository::getSpecimenNoByUnitNoAndPerformingFacilityId);
    }


    private List<Map<String,Object>> convertDtoListToObjectArrayList(List<ProductCodeDescDto> dtoList) {
       return dtoList.stream()
                .map(dto -> {
                    Map<String, Object> map = new HashMap<>(2);
                    map.put("productDesc", dto.getProductDesc());
                    map.put("productCode", dto.getProductCode());
                    return map;
                })
                .toList();
    }


    /**
     * Procedure GET_SEC_DESC for First Level Review
     */
    public SectionDTO getSectionDesc(String sectionCode, String facilityId) {
        return resultEntryService.getSectionDesc(SectionDTO.builder().sectionCode(sectionCode).facilityId(facilityId).build(),Variables.FIRST_LEVEL_REVIEW);
    }

    private int getIntValueFromObj(Object value) {
        return Integer.parseInt((String) value);
    }

    private String getLocAccessType (String facilityId, String userId,String languageId, String sectionCode) {
        return userDepartmentRepository.findSectionLocAccessType(
                facilityId,
                userId,
                sectionCode);
    }

    private String getDistinctSpecimenNoBt( String unitNo,
                                            String productCode,
                                            String facilityId,
                                            String sectionCode,String languageId) {
        try {
           String specimenNo = btLabScreenGroupDtlRepository.getDistinctSpecimenNo(unitNo,productCode,facilityId,sectionCode);
           if(!StringUtils.hasText(specimenNo)) {
               throwBusinessException(ErrorCodes.ERROR_RL7136,languageId);
           }
           return specimenNo;
        } catch (Exception e) {
            throwBusinessException(ErrorCodes.ERROR_RL7124, languageId);
        }
        return null;
    }

    private String[] getSpecimenNoForUnit(
            String specimenNo,
            String operatingFacilityId,
            BiFunction<String, String, List<String>> fetchUnitNosFunc,
            String logContext
    ) {
        try {
            List<String> unitNos = fetchUnitNosFunc.apply(specimenNo, operatingFacilityId);
            if (unitNos.isEmpty()) {
                return new String[]{null, Variables.N};
            }
            return new String[]{unitNos.get(0), Variables.Y};
        } catch (Exception e) {
            log.error("There is an Exception occurred while calling {}: {}", logContext, e.getMessage());
            return new String[]{null, Variables.N};
        }
    }

    @Override
    public String[] getSpecimenNoForUnitBt(String specimenNo, String operatingFacilityId) {
        return getSpecimenNoForUnit(
                specimenNo,
                operatingFacilityId,
                btLabScreenGroupDtlRepository::getUnitNoBySpecimenNoAndFacilityId,
                "get_specimen_no_for_unit_bt"
        );
    }


    @Override
    public String[] getSpecimenNoForUnit(String specimenNo, String operatingFacilityId) {
        return getSpecimenNoForUnit(
                specimenNo,
                operatingFacilityId,
                bdLabScreenGroupDtlRepository::getUnitNoBySpecimenNoAndFacilityId,
                "get_specimen_no_for_unit_bd"
        );
    }

    private void throwBusinessException(String errorCode,String languageId) {
        throw new BusinessException(errorCode,
                errorCode + "- "+ resultEntryService.getErrorMessageByErrorCode(errorCode, languageId));
    }

}


