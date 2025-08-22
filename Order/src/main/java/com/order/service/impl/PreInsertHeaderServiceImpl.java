package com.order.service.impl;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.sql.Clob;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import com.order.dto.ClinicalTextDto;
import com.order.repository.OrOrderFieldValuesRepository;
import com.order.repository.OrOrderLineRepository;
import com.order.repository.OrderLineHisVwRepository;
import com.order.repository.TestCodeRepository;
import com.order.repository.ClinicalRecordRepository;
import com.order.repository.ClinicalSectionRepository;
import com.order.repository.ClinicalTextCodeRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.order.client.ApiService;
import com.order.config.ApiEndpoints;
import com.order.constant.Variables;
import com.order.dto.OrderCatalogItemDto;
import com.order.dto.OrderRequestDto;
import com.order.service.PreInsertHeaderService;

import lombok.RequiredArgsConstructor;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class PreInsertHeaderServiceImpl implements PreInsertHeaderService {

    private final OrderServiceImpl orderService;
    private final OrOrderFieldValuesRepository orOrderFieldValuesRepository;
    private final OrOrderLineRepository orOrderLineRepository;
    private final OrderLineHisVwRepository orderLineHisVwRepository;
    private final ClinicalRecordRepository clinicalRecordRepository;
    private final ClinicalSectionRepository clinicalSectionRepository;
    private final ClinicalTextCodeRepository clinicalTextCodeRepository;
    private final TestCodeRepository testCodeRepository;
    private final ApiService apiService;
    private final ObjectMapper objectMapper;
    private final ApiEndpoints apiEndpoints;

    //PROCEDURE NAME: RL_BUILD_OR_QUESTN_TEXT
    @Override
    @Transactional
    public void rlBuildOrQuestText(OrderRequestDto orderRequestDto) throws IOException, InterruptedException {
        log.info("Processing order with OrderId: {}, SpecimenNo: {}, PatientId: {}, SectionCode: {}, FacilityId: {}, OrderTypeCode: {}, UserId: {}, PerformSiteCode: {}, ApplicationVersion: {}, NdLocAccessType: {}, LanguageId: {}",
                orderRequestDto.getOrderId(), orderRequestDto.getSpecimenNo(), orderRequestDto.getPatientId(), orderRequestDto.getSectionCode(),
                orderRequestDto.getFacilityId(), orderRequestDto.getOrderTypeCode(), orderRequestDto.getUserId(), orderRequestDto.getPerformSiteCode(),
                orderRequestDto.getApplicationVersion(), orderRequestDto.getNdLocAccessType(), orderRequestDto.getLanguageId());

        List<Object[]> c1 = orOrderFieldValuesRepository.findFilteredOrderFieldValues(orderRequestDto.getOrderId());

        List<Object[]> c2 = orOrderFieldValuesRepository.findFilteredOrderLineFieldValues(orderRequestDto.getOrderId());

        List<Object[]> c3 = orderLineHisVwRepository.findValidOrderLines(orderRequestDto.getOrderId(), orderRequestDto.getOrderTypeCode());

        int lClinicalTextCode = 0;
        int lSerialNo = 0;
        int lTotLength = 0;
        int lCount = 0;
        String lOrderLabelText = "";
        String lLabelTextHead = "";
        String lLabelTextChng = "";
        String lTextCodeLdesc = Variables.VAR_ORDER_QUESTIONNAIRE;
        String lTextCodeSdesc = Variables.VAR_QUESTIONNAIRE;
        String lOrderCatalogCode = "";
        String lItemNarration = "";
        String lTestCode = "";
        String lTestLongDesc = "";
        int lOrderLineNum = 0;
        String lTestDesc = "";
        String lTestHead = "";
        int lTestHeadLength = 0;
        int lTestDescLength = 0;
        String lItemComments = "";
        int lItemCommentsLength = 0;
        String lOrderComments = "";
        int lOrderCommentsLength = 0;
        String lFirstTime = "Y";
        int lCatalogExists = 0;
        String wsNo = orderRequestDto.getWsId();
        //l1, l2, l3, l4
        String[] orderStatusTypeArray = new String[4];
        orderService.getOrderStatusType(orderRequestDto.getApplicationVersion(), Variables.VAR_REG, orderStatusTypeArray);
        String l1 = orderStatusTypeArray[0];
        String l2 = orderStatusTypeArray[1];
        String l3 = orderStatusTypeArray[2];
        String l4 = orderStatusTypeArray[3];
        lTotLength = 4001;

        lSerialNo = clinicalRecordRepository.findMaxSerialNo(orderRequestDto.getSpecimenNo(), orderRequestDto.getFacilityId());
        lCount = clinicalRecordRepository.countBySpecimenNoAndFacilityIdAndClinicalTextCode(orderRequestDto.getSpecimenNo(), orderRequestDto.getFacilityId());
        lOrderLabelText = "";

        lOrderComments = "";

		Map<String, Object> result1 = processOrderFieldValues(c1, orderRequestDto, wsNo, lClinicalTextCode, lSerialNo,
				lTotLength, lTextCodeSdesc, lTextCodeLdesc, orderRequestDto.getComments(),orderRequestDto.getOrderId());
		lClinicalTextCode = (int) result1.get("lClinicalTextCode");
		lSerialNo = (int) result1.get("lSerialNo");
		lTotLength = (int) result1.get("lTotLength");
		lOrderComments = (String) result1.get("lOrderComments");
        
        lOrderLabelText = "";
        lTotLength = 4000;

		Map<String, Object> resultMap = processOrderLineFieldValues(c2,lClinicalTextCode,lTotLength, orderRequestDto, l1, l2, l3, l4, wsNo , orderRequestDto.getUserId());
		lClinicalTextCode = (int) resultMap.get("lClinicalTextCode");
		lSerialNo = (int) resultMap.get("lSerialNo");
		lTotLength = (int) resultMap.get("lTotLength");
		lTestCode = (String) resultMap.get("lTestCode");
		lTestLongDesc = (String) resultMap.get("lTestLongDesc");

        lCatalogExists = orderLineHisVwRepository.countCatalogExists(orderRequestDto.getOrderId());

        if (lCatalogExists == 0) {

            lOrderLabelText = "";
            lTotLength = 4000;
            Map<String, Object> result3 = processValidOrderLines(c3,lClinicalTextCode, lTotLength,orderRequestDto, lOrderCatalogCode, lLabelTextChng, lTextCodeSdesc, lTextCodeLdesc, wsNo);
            lOrderLineNum = result3.get("lOrderLineNum") != null ? (int) result3.get("lOrderLineNum") : 0;
            lTestCode = result3.get("lTestCode") != null ? (String) result3.get("lTestCode") : null;
            lTestLongDesc = result3.get("lTestLongDesc") != null ? (String) result3.get("lTestLongDesc") : null;
            lClinicalTextCode = result3.get("lClinicalTextCode") != null ? (int) result3.get("lClinicalTextCode") : 0;
            lTotLength = result3.get("lTotLength") != null ? (int) result3.get("lTotLength") : 0;
            lSerialNo = result3.get("lSerialNo") != null ? (int) result3.get("lSerialNo") : 0;
        }
        insertClinicalText( orderRequestDto, lClinicalTextCode, lSerialNo,lTextCodeLdesc,
                lTextCodeSdesc, wsNo);


    }

	 void insertClinicalText(OrderRequestDto orderRequestDto, int lClinicalTextCode, int lSerialNo, String lTextCodeLdesc,
			String lTextCodeSdesc, String wsNo)
			throws IOException, InterruptedException, JsonProcessingException, JsonMappingException {
		int lCount;
		String performSiteDescription;
		if (orderRequestDto.getPerformSiteCode() != null) {
            lClinicalTextCode = lClinicalTextCode + 1;
            lCount = clinicalTextCodeRepository.countBySectionCodeAndClinicalTextCode(orderRequestDto.getSectionCode(), String.valueOf(lClinicalTextCode));

            if (lCount <= 0) {
                clinicalTextCodeRepository.insertIfNotExists(orderRequestDto.getSectionCode(), String.valueOf(lClinicalTextCode), lTextCodeSdesc, lTextCodeLdesc, orderRequestDto.getUserId(), wsNo, orderRequestDto.getFacilityId());
            }
            String baseUrl = apiEndpoints.getFacility() + "api/facility";

            String url = UriComponentsBuilder.fromHttpUrl(baseUrl)
                    .pathSegment(orderRequestDto.getFacilityId(), orderRequestDto.getLanguageId(), orderRequestDto.getSectionCode(), orderRequestDto.getPerformSiteCode(), orderRequestDto.getNdLocAccessType(), orderRequestDto.getUserId())
                    .toUriString();

            HttpResponse<String> response = apiService.makeApiCallForGet(url);
            Map<String, Object> responseMap = objectMapper.readValue(response.body(), Map.class);
            performSiteDescription = responseMap.get("performSiteDescription") != null ? (String) responseMap.get("performSiteDescription") : null;
        }
	}

    private String validateInsertClinicalText(String lOrderComments, String orderLabelText, String lLabelTextHead, String orderFieldValue) {
        log.debug("lOrderComments: {} orderLabelText: {} lLabelTextHead: {} orderFieldValue: {}", lOrderComments, orderLabelText, lLabelTextHead, orderFieldValue);
        if(!(lOrderComments == null) && !lOrderComments.isEmpty() && !(orderLabelText == null) && !orderLabelText.isEmpty()) {
            return lOrderComments + orderLabelText + lLabelTextHead + orderFieldValue;
        }
        return "";
    }

     String validateUpdateClinicalText(String lLabelTextChng, String orderComments, String orderLabelText, String lLabelTextHead, String orderFieldValue) {
        log.debug("lLabelTextChng: {} orderComments: {} orderLabelText: {} lLabelTextHead: {} orderFieldValue: {}", lLabelTextChng, orderComments, orderLabelText, lLabelTextHead, orderFieldValue);
        if(!(lLabelTextChng == null) && !lLabelTextChng.isEmpty() && !(orderComments == null) && !orderComments.isEmpty() && !(orderLabelText == null) && !orderLabelText.isEmpty() && !(lLabelTextHead == null) && !lLabelTextHead.isEmpty() && !(orderFieldValue == null) && !orderFieldValue.isEmpty()) {
            return lLabelTextChng + orderComments + orderLabelText + lLabelTextHead + orderFieldValue;
        }
        return "";
    }
    
    public Map<String, Object> processValidOrderLines(List<Object[]> c3,int lClinicalTextCode,  int lTotLength ,OrderRequestDto orderRequestDto, String lOrderCatalogCode, String lLabelTextChng, String lTextCodeSdesc, String lTextCodeLdesc, String wsNo) {

        Map<String, Object> resultMap = new HashMap<>();
        int lOrderLineNum = -1;
        int lTestHeadLength = 0, lTestDescLength = 0, lItemCommentsLength = 0, lHeadLength = 0;
        int lSerialNo = 1;

        String lTestCode = "", lTestLongDesc = "", lItemNarration = "", lTestDesc = "", lTestHead = "", lItemComments = "";
        long lCount;

        for (Object[] cnt : c3) {
            int orderLineNum = cnt[2] != null ? Integer.parseInt(cnt[2].toString()) : 0;
            String itemNarration = cnt[1] != null ? cnt[1].toString().trim() : " ";
            lOrderCatalogCode= cnt[0] !=null ? cnt[0].toString().trim() :   " ";
            lTestCode = orderService.getTestFromCatalog(lOrderCatalogCode);

            try {
            	Optional<String> findLong=testCodeRepository.findLongDescByTestCodeAndSectionCode(lTestCode, orderRequestDto.getSectionCode());
                if(findLong.isPresent())
                	lTestLongDesc = String.valueOf(findLong.get());
                else
					lTestLongDesc = "";
            } catch (Exception e) {
                lTestLongDesc = "";
                lItemNarration = "";
            }

            if (lOrderLineNum != orderLineNum) {
                lOrderLineNum = orderLineNum;
                lTestDesc = lTestLongDesc + "\n";
                lTestHead = Variables.VAR_TEST_HEAD;
                lTestHeadLength = 40;
                lTestDescLength = lTestCode.length();

                if (lItemNarration != null && !lItemNarration.isBlank()) {
                    lItemComments = Variables.VAR_TEST_COMMENTS + itemNarration;
                    lItemCommentsLength = lItemComments.length();
                    lItemComments += "\n";
                } else {
                    lItemComments = null;
                    lItemCommentsLength = 0;
                }
            } else {
                lTestDesc = "";
                lTestHead = "";
                lItemComments = "";
                lTestHeadLength = 0;
                lTestDescLength = 0;
                lItemCommentsLength = 0;
            }

            lTotLength += Optional.of(lHeadLength).orElse(0)
                    + 2
                    + Optional.of(lTestDescLength).orElse(0)
                    + Optional.of(lTestHeadLength).orElse(0)
                    + Optional.of(lItemCommentsLength).orElse(0);

            if (lTotLength > 4000) {
                lClinicalTextCode++;

                lCount = clinicalTextCodeRepository.countByClinicalTextCodeId_SectionCodeAndClinicalTextCodeId_ClinicalTextCode(
                        orderRequestDto.getSectionCode(), String.valueOf(lClinicalTextCode));

                if (lCount <= 0) {
                    clinicalTextCodeRepository.insertClinicalTextCode(orderRequestDto.getSectionCode(), String.valueOf(lClinicalTextCode),
                            lTextCodeSdesc, lTextCodeLdesc, lTextCodeLdesc, orderRequestDto.getUserId(), wsNo,
                            orderRequestDto.getFacilityId(), wsNo, orderRequestDto.getFacilityId());
                }

                clinicalTextCodeRepository.savePatientClinicalText(orderRequestDto.getFacilityId(),
                        orderRequestDto.getSpecimenNo(), orderRequestDto.getPatientId(), String.valueOf(lClinicalTextCode),
                        lTestDesc, lTestHead, lItemComments, String.valueOf(lSerialNo), orderRequestDto.getUserId(), wsNo);

                lTotLength = 0;
                lSerialNo++;
            } else {
            		String combinedText = Stream.of(lLabelTextChng, lTestDesc, lTestHead, lItemComments)
                            .filter(Objects::nonNull)
                            .collect(Collectors.joining());

            		String finalText = "\n" + combinedText;
                clinicalTextCodeRepository.appendClinicalText(
                        orderRequestDto.getSpecimenNo(),
                        orderRequestDto.getFacilityId(),
                        String.valueOf(lClinicalTextCode),
                        finalText,
                        StringUtils.defaultString(lTestDesc),
                        StringUtils.defaultString(lTestHead),
                        StringUtils.defaultString(lItemComments)
                );
            }
        }

        // Return final values in map
        resultMap.put("lOrderLineNum", lOrderLineNum);
        resultMap.put("lTestCode", lTestCode);
        resultMap.put("lTestLongDesc", lTestLongDesc);
        resultMap.put("lClinicalTextCode", lClinicalTextCode);
        resultMap.put("lTotLength", lTotLength);
        resultMap.put("lSerialNo", lSerialNo);
        return resultMap;
    }
    
    @Transactional
    public Map<String, Object> processOrderLineFieldValues(List<Object[]> c2,int lClinicalTextCode,int lTotLength, OrderRequestDto orderRequestDto, String l1, String l2, String l3, String l4, String wsNo, String user) {

        Map<String, Object> resultMap = new HashMap<>();

        int lSerialNo = 0;
        int lCount = 0;
        int lHeadLength = 0;
        String lOrderLabelText = "";
        String lLabelTextHead = "";
        String lLabelTextChng = "";
        String lTextCodeLdesc = Variables.VAR_ORDER_QUESTIONNAIRE;
        String lTextCodeSdesc = Variables.VAR_QUESTIONNAIRE;
        String lOrderCatalogCode = "";
        String lItemNarration = "";
        String lTestCode = "";
        String lTestLongDesc = "";
        int lOrderLineNum = 0;
        String lTestDesc = "";
        String lTestHead = "";
        int lTestHeadLength = 0;
        int lTestDescLength = 0;
        String lItemComments = "";
        int lItemCommentsLength = 0;

        for (Object[] cnt : c2) {
            String orderFieldValue = cnt[1] != null ? cnt[1].toString().trim() : " ";
            String orderLabelText = cnt[2] != null ? cnt[2].toString().trim() : "xx";

            int length2 = cnt[4] != null ? Integer.parseInt(cnt[4].toString()) : 0;
            int length3 = cnt[5] != null ? Integer.parseInt(cnt[5].toString()) : 0;
            Integer orderSeqNum = cnt[6] != null ? Integer.parseInt(cnt[6].toString()) : 0;

            int orderLineNum = cnt[6] != null ? ((Number) cnt[6]).intValue() : 0;
            List<String> orderStatusType = Stream.of(l1, l2, l3, l4)
            	    .filter(Objects::nonNull)
            	    .collect(Collectors.toList());

            List<OrderCatalogItemDto> catalogItems = orderLineHisVwRepository.findOrderCatalogItems(
                    orderRequestDto.getOrderId(), orderRequestDto.getOrderTypeCode(), orderSeqNum, orderStatusType);

                if(catalogItems!=null && !catalogItems.isEmpty() ) {
                    OrderCatalogItemDto firstItem = catalogItems.get(0);

                    lItemNarration = firstItem.getItemNarration();
                    lOrderCatalogCode = firstItem.getOrderCatalogCode();
                }
            lTestCode = orderService.getTestFromCatalog(lOrderCatalogCode);
            try {
                Optional<String> findLong=testCodeRepository.findLongDescByTestCodeAndSectionCode(lTestCode, orderRequestDto.getSectionCode());
                if(findLong.isPresent())
                    lTestLongDesc = String.valueOf(findLong.get());
                else
                    lTestLongDesc = "";
            } catch (Exception e) {
                lTestLongDesc = "";
                lItemNarration = "";
            }

            if (lOrderLineNum != orderLineNum) {
                lOrderLineNum = orderLineNum;
                lTestDesc = lTestLongDesc + "\n";
                lTestHead = Variables.VAR_TEST_HEAD;
                lTestHeadLength = 40;
                lTestDescLength = lTestCode.length();

                if (lItemNarration != null && !lItemNarration.isBlank()) {
                    lItemComments = Variables.VAR_TEST_COMMENTS + lItemNarration;
                    lItemCommentsLength = lItemComments.length();
                    lItemComments = lItemComments + "\n";
                } else {
                    lItemComments = null;
                    lItemCommentsLength = 0;
                }
            } else {
                lTestDesc = "";
                lTestHead = "";
                lItemComments = "";
                lTestHeadLength = 0;
                lTestDescLength = 0;
                lItemCommentsLength = 0;
            }

            if (!(lOrderLabelText == null ? Variables.VAR_LOWER_CASE_X : lOrderLabelText.trim())
                    .equals(orderLabelText == null ? Variables.VAR_LOWER_CASE_X : orderLabelText.trim())) {
                lOrderLabelText = orderLabelText;
                lLabelTextHead = " : ";
                lLabelTextChng = "\n";
                lHeadLength = 3;
            } else {
                lLabelTextHead = "";
                lHeadLength = 0;
                lLabelTextChng = "";
            }

            lTotLength += length2 + length3 + lHeadLength + 2 + lTestDescLength + lTestHeadLength + lItemCommentsLength;

            if (lTotLength > 4000) {
                lClinicalTextCode++;
                lCount = clinicalTextCodeRepository.countByClinicalTextCodeId_SectionCodeAndClinicalTextCodeId_ClinicalTextCode(
                        orderRequestDto.getSectionCode(), String.valueOf(lClinicalTextCode));
                if (lCount <= 0) {
                    clinicalTextCodeRepository.insertIfNotExists(orderRequestDto.getSectionCode(),
                            String.valueOf(lClinicalTextCode), lTextCodeSdesc, lTextCodeLdesc,
                            lTextCodeLdesc, wsNo, orderRequestDto.getFacilityId());
                }
                lTotLength=0;
            } else {
                String clinicalText=lLabelTextChng+lTestDesc+lTestHead+lItemComments+orderLabelText+lLabelTextHead+orderFieldValue;
                clinicalTextCodeRepository.updateClinicalText(orderRequestDto.getSpecimenNo(),
                        orderRequestDto.getFacilityId(), lClinicalTextCode, clinicalText, user,wsNo);
            }
        }

        // Return needed values in map
        resultMap.put("lClinicalTextCode", lClinicalTextCode);
        resultMap.put("lSerialNo", lSerialNo);
        resultMap.put("lTotLength", lTotLength);
        resultMap.put("lTestCode", lTestCode);
        resultMap.put("lTestLongDesc", lTestLongDesc);

        return resultMap;
    }
    
    @Transactional
	public Map<String, Object> processOrderFieldValues(List<Object[]> c1, OrderRequestDto orderRequestDto, String wsNo,
			int lClinicalTextCode, int lSerialNo, int lTotLength, String lTextCodeSdesc, String lTextCodeLdesc, List<ClinicalTextDto> comments ,String orderId) {
        Map<String, Object> resultMap = new HashMap<>();

        String lOrderLabelText = "";
        String lLabelTextHead = "";
        String lLabelTextChng = "";
        String lOrderComments = "";
        int lOrderCommentsLength = 0;
        String lFirstTime = Variables.VAR_Y;
        int lHeadLength = 0;
        int lCount = 0;

        for (Object[] cnt : c1) {
            String orderFieldValue = cnt[1] != null ? cnt[1].toString().trim() : " ";
            String orderLabelText = cnt[2] != null ? cnt[2].toString().trim() : " ";
            Integer length2 = cnt[4] != null ? Integer.parseInt(cnt[4].toString()) : 0;
            Integer length3 = cnt[5] != null ? Integer.parseInt(cnt[5].toString()) : 0;

            if (!((lOrderLabelText == null || lOrderLabelText.trim().isEmpty()) ? Variables.VAR_LOWER_CASE_X : lOrderLabelText.trim())
                    .equals((orderLabelText == null || orderLabelText.trim().isEmpty()) ? Variables.VAR_LOWER_CASE_XX : orderLabelText.trim()))
            {

                lOrderLabelText = orderLabelText;

                if (!lOrderLabelText.isBlank()) {
                    lLabelTextHead = " : ";
                }
                lLabelTextChng = "\n";
                lHeadLength = 3;

                if (Variables.VAR_Y.equals(lFirstTime)) {
                    try {
                        Clob clob = orOrderLineRepository.findClobByOrderId(orderId);
                        String orderComment = clob != null ? clob.getSubString(1, (int) clob.length()) : null;

                        lOrderComments = orderComment;
                    } catch (Exception e) {
                        String orderComment = orderRequestDto.getOrderComment();
                        lOrderComments = orderComment != null ? orderComment.substring(0, Math.min(orderComment.length(), 3200)) : "";
                    }

                    if (!(lOrderComments == null || lOrderComments.isEmpty())) {
                        try {
                            lOrderComments = Variables.VAR_CLINICAL_COMMENTS + lOrderComments;
                        } catch (Exception e) {
                            lOrderComments = Variables.VAR_CLINICAL_COMMENTS + lOrderComments.substring(0, Math.min(lOrderComments.length(), 3200));
                        }
                        lOrderCommentsLength = lOrderComments.length();
                        lOrderComments += "\n";
                    } else {
                        lOrderComments = "";
                        lOrderCommentsLength = lOrderComments.length();
                    }
                    lFirstTime = Variables.VAR_N;
                }
            } else {
                lLabelTextHead = "";
                lHeadLength = 0;
                lLabelTextChng = "";
                lOrderComments = "";
                lOrderCommentsLength = 0;
            }

            lTotLength +=
                    (length2 != null ? length2 : 0) +
                    (length3 != null ? length3 : 0) +
                    (lHeadLength != 0 ? lHeadLength : 0) +
                    2 +
                    (lOrderCommentsLength != 0 ? lOrderCommentsLength : 0);

            if (lTotLength > 4000) {
                lClinicalTextCode += 1;
                lCount = clinicalTextCodeRepository.countByClinicalTextCodeId_SectionCodeAndClinicalTextCodeId_ClinicalTextCode(
                        orderRequestDto.getSectionCode(),String.valueOf(lClinicalTextCode)
                );

                if(lCount <= 0) {
                    clinicalTextCodeRepository.insertClinicalTextCode(
                            orderRequestDto.getSectionCode(), String.valueOf(lClinicalTextCode),
                            lTextCodeSdesc, lTextCodeLdesc, lTextCodeLdesc,
                            orderRequestDto.getUserId(), wsNo,
                            orderRequestDto.getFacilityId(), wsNo,
                            orderRequestDto.getFacilityId()
                    );
                }

                lOrderComments = lOrderComments.substring(0, Math.min(lOrderComments.length(), 3200));
                if(comments!=null && !comments.isEmpty()) {
                    for (ClinicalTextDto dto : comments) {
                        String clinicalTextCode = dto.getClinicalTextCode();
                        String clinicalTextInsert = dto.getClinicalText();
                        if(clinicalTextInsert!=null && StringUtils.isNoneBlank(clinicalTextCode)) {
                            clinicalTextCodeRepository.insertClinicalTextRecord(
                                    orderRequestDto.getFacilityId(), orderRequestDto.getSpecimenNo(),
                                    orderRequestDto.getPatientId(), clinicalTextCode,
                                    clinicalTextInsert, lSerialNo, orderRequestDto.getUserId(), wsNo
                            );
                            lSerialNo += 1;
                        }
                    }
                }
                lTotLength = 0;
            } else {
                String clinicalText = validateUpdateClinicalText(
                        lLabelTextChng, lOrderComments,
                        orderLabelText, lLabelTextHead, orderFieldValue
                );
                clinicalTextCodeRepository.updateClinicalText(
                        orderRequestDto.getSpecimenNo(), orderRequestDto.getFacilityId(),
                        lClinicalTextCode, clinicalText,orderRequestDto.getUserId(),orderRequestDto.getWsId()
                        );
            }
        }

        // Populate final values into map
        resultMap.put("lClinicalTextCode", lClinicalTextCode);
        resultMap.put("lSerialNo", lSerialNo);
        resultMap.put("lTotLength", lTotLength);
        resultMap.put("lOrderComments", lOrderComments);

        return resultMap;
    }

}
