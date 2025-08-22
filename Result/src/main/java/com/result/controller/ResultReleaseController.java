package com.result.controller;

import java.io.IOException;
import java.text.ParseException;
import java.util.Map;


import com.emlis.common.constant.CommonVariables;
import com.result.dto.OrderCatalogResponseDTO;
import com.result.dto.SaveTransactionDTO;
import com.result.dto.UpdateRecordForCompletion;
import com.result.exception.BusinessException;
import com.result.service.impl.ReleaseButtonServiceImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.result.service.ResultReleaseService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/result-release")
//@CrossOrigin(origins = { "*" }, maxAge = 4800, allowCredentials = "false")
@Slf4j
@RequiredArgsConstructor
public class ResultReleaseController {

	private final ResultReleaseService resultReleaseService;

	private final ReleaseButtonServiceImpl releaseButtonServiceImpl;

	@GetMapping("/description")
	public String getReferralLabDesc(@RequestParam String code) {
		return resultReleaseService.getReferralLabDesc(code);
	}

	//Todo : This controller is created for testing the procedure
//	@PostMapping("/releaseButton")
//	public String releaseButton() throws ParseException {
//		 Map<String, Object> testDetails = resultReleaseService.getTestDetails(
//			        "BUN",                   // lTestCode
//			        "1013000172",            // lSpecimenNo
//			        "Y",                     // lBilledYn
//			        "N",          // lMode
//			        "N",                     // lShouldBillYn
//			        "N",                     // lCancelledYn
//			        "TEST_ATTRIBUTE",        // lTestAttribute
//			        "Y",                     // vRelexYn
//			        "Y",                     // pBlInstalled
//			        "I",            // episodeType
//			        "DEFAULT_CHG_POST",      // pChgPostMode
//			        "123456",                // linkedpatId
//			        "149973",                // patientId
//			        "QF",          // facilityId
//			        "10000342",           // episodeNo
//			        "1",             // tfrVisitNo
//			        "2013-12-31 14:32:48.000",           // specRegDate
//			        "en",                    // languageId
//			        "12345_6",           // consultantCode
//			        "ORDER_CATALOG_001",     // orderCatLog
//			        "TEST_USER",             // user
//			        "1",                // wsNo
//			        "2"                // sectionId
//			    );
//
//			    System.out.println("Test Details: " + testDetails);
//		return null;
//	}

	/**
	 * Inserts an order into the system.
	 *
	 * @param pHdrLine       the header line information
	 * @param orderId        the ID of the order
	 * @param ordTypeCode    the order type code
	 * @param itemCode       the item code for the order
	 * @param requestNum     the request number
	 * @param requestLineNum the request line number
	 * @param pTechnician    the technician handling the order
	 * @param wsIp           the IP address of the workstation
	 * @param facilityId     the facility ID where the order is being placed
	 * @param lBilledyn      the billed indicator (Yes/No)
	 * @return a {@link ResponseEntity} containing the inserted order ID
	 */
	@GetMapping("/rl-ins-order")
	public ResponseEntity<Integer> insertOrder(
			@RequestParam String pHdrLine,
			@RequestParam String orderId,
			@RequestParam String ordTypeCode,
			@RequestParam String itemCode,
			@RequestParam String requestNum,
			@RequestParam String requestLineNum,
			@RequestParam String pTechnician,
			@RequestParam String wsIp,
			@RequestParam String facilityId,
			@RequestParam String lBilledyn) {

		if(wsIp == null){
			wsIp = CommonVariables.DEFAULT_WS_NO;
		}
		return  ResponseEntity.ok(resultReleaseService.rlInsertOrder(pHdrLine, orderId, ordTypeCode,
				itemCode,
				requestNum,
				requestLineNum,
				pTechnician,
				wsIp,
				facilityId,
				lBilledyn)
		);
	}

	@GetMapping("/update-line-status")
	public void updateOrderLineStatusCan(
			@RequestParam String orderId,
			@RequestParam String ordTypeCode,
			@RequestParam String testCode,
			@RequestParam String detailsCancelReason,
			@RequestParam String mordStatus,
			@RequestParam String userId,
			@RequestParam String facilityId) {
		resultReleaseService.updateOrderLineStatusCan(orderId, ordTypeCode, testCode,
				detailsCancelReason, mordStatus,
				userId, facilityId);
	}

	@GetMapping("/get-order-catalog")
	public ResponseEntity<OrderCatalogResponseDTO> getOrderCatalog(
			@RequestParam String moduleId,
			@RequestParam String itemCode,
			@RequestParam String episodeType) {
		return ResponseEntity.ok(resultReleaseService.createDtoForGetOrderCatalogDetails(moduleId, itemCode, episodeType));
	}

	@GetMapping("/blUpdate-catalog")
	public ResponseEntity<UpdateRecordForCompletion> blUpdateCatalog(
			@RequestParam String facilityId,
			@RequestParam String moduleId,
			@RequestParam String ordRegnNum,
			@RequestParam String ordRegnLineNum,
			@RequestParam String ordItemCode) {
		return ResponseEntity.ok(resultReleaseService.blUpdIntRecForChrgStage(facilityId, moduleId, ordRegnNum, ordRegnLineNum, ordItemCode));
	}

	/**
	 * Gets practitioner details for a given facility and user.
	 *
	 * @param facilityId The facility ID
	 * @param userId The user ID
	 * @return ResponseEntity containing practitioner details and status
	 */
	@GetMapping("/practitioner")
	public ResponseEntity<Map<String, Object>> getPractitioner(
			@RequestParam(required = true) String facilityId,
			@RequestParam(required = true) String userId) {

		validateRequestParams(facilityId, "facilityId");
		validateRequestParams(userId, "userId");
		Map<String, Object> practitionerDetails = resultReleaseService.getPractitioner(facilityId, userId);
		return ResponseEntity.ok(practitionerDetails);
	}

	/**
	 * Validates a request parameter to ensure it is not null or empty.
	 *
	 * @param paramValue The value of the parameter.
	 * @param paramName  The name of the parameter (for logging and error messages).
	 * @throws BusinessException If the parameter is null or empty.
	 */
    void validateRequestParams(String paramValue, String paramName) {
		if (paramValue == null || paramValue.trim().isEmpty()) {
			log.error("Validation failed: {} is missing or empty.", paramName);
			throw new BusinessException("ERROR_MISSING_PARAM", paramName + " cannot be null or empty.");
		}
	}

	@PostMapping("/flrSaveTransaction")
	public Map<String, Object> flrSaveTransaction(
			@RequestBody SaveTransactionDTO saveTransactionDTO,
			@RequestParam String callingFunction,
			@RequestParam String pHaadColor,
			@RequestParam String pHideDonarDtls,
			@RequestParam String workGroupCode
	) throws IOException, InterruptedException, ParseException {

		if(saveTransactionDTO.getWorkStationNo() == null){
			saveTransactionDTO.setWorkStationNo(CommonVariables.DEFAULT_WS_NO);
		}

		return releaseButtonServiceImpl.flrSaveTransaction(
				saveTransactionDTO, callingFunction, pHaadColor, pHideDonarDtls
		);

	}

}
