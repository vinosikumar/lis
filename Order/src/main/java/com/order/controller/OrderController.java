package com.order.controller;

import com.emlis.common.constant.CommonVariables;
import com.order.dto.*;
import com.order.exception.BusinessException;
import com.order.exception.ErrorCodeException;
import com.order.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * The type Order controller.
 */
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
@Slf4j
//@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
public class OrderController {

    private final OrderService orderService;
    private final PreInsertHeaderService preInsertHeaderService;

    /**
     * Gets order data.
     *
     * @param specimenNo         the specimen no
     * @param languageId         the language id
     * @param applicationVersion the application version
     * @param facilityId         the facility id
     * @param orderId            the order id
     * @param orderTypeCode      the order type code
     * @return the order data
     * @throws IOException          the io exception
     * @throws InterruptedException the interrupted exception
     */
    @GetMapping("validate-orderId/{facilityId}/{specimenNo}/{languageId}/{applicationVersion}/{orderId}/{orderTypeCode}/{workStationNo}")
    public Map<String, Object> getOrderData(
            @PathVariable Long specimenNo,
            @PathVariable String languageId,
            @PathVariable String applicationVersion,
            @PathVariable String facilityId,
            @PathVariable String orderId,
            @PathVariable String orderTypeCode,
            @PathVariable String workStationNo) throws IOException, InterruptedException {

        if (specimenNo == null) {
            log.warn("Invalid specimenNo received: {}", specimenNo);
            throw new IllegalArgumentException("Specimen number cannot be null.");
        }

        workStationNo = setDefaultWSNoIfNeeded(workStationNo);

        validatePathVariable(languageId, "Language Id");
        validatePathVariable(applicationVersion, "applicationVersion");
        validatePathVariable(facilityId, "Facility ID");
        validatePathVariable(orderId, "orderId");
        validatePathVariable(orderTypeCode, "Order Type Code");


        log.info("Validating orderId: {}, facilityId: {}, specimenNo: {}", orderId, facilityId, specimenNo);
        Boolean ack = false;
        Map<String, Object> OrderIdValidation = orderService.validateOrderId(facilityId, specimenNo, orderId, languageId, orderTypeCode, applicationVersion, ack, workStationNo);
        log.info("Validation successful for orderId: {}", orderId);
        return OrderIdValidation;
    }

    /**
     * Validates order data for acknowledgment scenarios and returns the corresponding order information.
     * This endpoint checks order details using acknowledgment-specific logic based on the order ID, facility ID,
     * specimen number, language ID, application version, and order type code.
     *
     * @param specimenNo         The unique identifier for the specimen.
     * @param languageId         The language ID for localization.
     * @param applicationVersion The application version of the client making the request.
     * @param facilityId         The ID of the facility associated with the order.
     * @param orderId            The order ID to be validated.
     * @param orderTypeCode      The order type code to be validated.
     * @return A map containing order data if validation is successful for acknowledgment.
     * @throws IOException          If an I/O error occurs during API calls.
     * @throws InterruptedException If the operation is interrupted during processing.
     */
    @GetMapping("validate-orderId-ack/{facilityId}/{specimenNo}/{languageId}/{applicationVersion}/{orderId}/{orderTypeCode}/{workStationNo}")
    public Map<String, Object> getOrderDataAck(
            @PathVariable Long specimenNo,
            @PathVariable String languageId,
            @PathVariable String applicationVersion,
            @PathVariable String facilityId,
            @PathVariable String orderId,
            @PathVariable String orderTypeCode,
            @PathVariable String workStationNo) throws IOException, InterruptedException {

        if (specimenNo == null) {
            log.warn("Invalid specimenNo received: {}", specimenNo);
            throw new IllegalArgumentException("Specimen number cannot be null.");
        }

        workStationNo = setDefaultWSNoIfNeeded(workStationNo);

        validatePathVariable(languageId, "Language Id");
        validatePathVariable(applicationVersion, "applicationVersion");
        validatePathVariable(facilityId, "Facility ID");
        validatePathVariable(orderId, "orderId");
        validatePathVariable(orderTypeCode, "Order Type Code");


        log.info("Validating orderId: {}, facilityId: {}, specimenNo: {}", orderId, facilityId, specimenNo);
        Boolean ack = true;
        Map<String, Object> OrderIdValidation = orderService.validateOrderId(facilityId, specimenNo, orderId, languageId, orderTypeCode, applicationVersion, ack, workStationNo);
        log.info("Validation successful for orderId: {}", orderId);
        return OrderIdValidation;
    }

    /**
     * Retrieves a list of filtered categories based on the provided facility ID, section code, and language ID.
     *
     * @param facilityId  the ID of the facility
     * @param sectionCode the code of the section
     * @param languageId  the ID of the language
     * @return a list of filtered category strings
     */

    @GetMapping("/categoryFields/{facilityId}/{sectionCode}/{languageId}")
    public List<Map<String, String>> getFilteredCategories(
            @PathVariable("facilityId") String facilityId,
            @PathVariable("sectionCode") String sectionCode,
            @PathVariable("languageId") String languageId) {


        validatePathVariable(facilityId, "Facility ID");
        validatePathVariable(sectionCode, "Section Code");
        validatePathVariable(languageId, "Language Id");

        log.info("Fetching filtered categories for facilityId: {}, sectionCode: {}, languageId: {}", facilityId, sectionCode, languageId);

        // Call service method to get filtered categories
        List<Map<String, String>> filteredCategories = orderService.getFilteredCategories(facilityId, sectionCode, languageId);
        log.info("Filtered categories fetched successfully for facilityId: {}", facilityId);
        return filteredCategories;

    }

    /**
     * Retrieves clinical comments for the given section code and language ID.
     *
     * @param sectionCode the code of the section
     * @param languageId  the ID of the language
     * @return a ResponseEntity containing a map of clinical comments, where the key is the comment ID
     * and the value is the comment description
     */

    @GetMapping("clinicalComments/{sectionCode}/{languageId}")
    public ResponseEntity<Map<String, String>> getCommentsDescription(
            @PathVariable("sectionCode") String sectionCode,
            @PathVariable("languageId") String languageId) {

        validatePathVariable(sectionCode, "Section Code");
        validatePathVariable(languageId, "Language Id");
        log.debug("Fetching clinical comments for sectionCode: {}, languageId: {}", sectionCode, languageId);

        Map<String, String> comments = orderService.getClinicalComments(sectionCode, languageId);
        log.info("Successfully fetched clinical comments for sectionCode: {}", sectionCode);
        return ResponseEntity.ok(comments);

    }

    /**
     * Retrieves clinical text codes and their descriptions based on the section code and language ID.
     *
     * @param sectionCode the code of the clinical section.
     * @param languageId  the ID of the language.
     * @return a map containing clinical text codes and their corresponding descriptions.
     */
    @GetMapping("clinicalHistory/{sectionCode}/{languageId}")
    public Map<String, List<String>> getClinicalTextCodeAndDesc(@PathVariable("sectionCode") String sectionCode,
                                                          @PathVariable("languageId") String languageId) {

        validatePathVariable(sectionCode, "Section Code");
        validatePathVariable(languageId, "Language Id");

        log.info("Fetching clinical history for sectionCode: {}, languageId: {}", sectionCode, languageId);
        Map<String, List<String>> result = orderService.getClinicalTextCodeAndDescription(sectionCode, languageId);
        log.debug("Clinical history fetched successfully for sectionCode: {}, languageId: {}", sectionCode, languageId);
        return result;
    }

    /**
     * Handles HTTP GET requests to retrieve a list of user IDs based on the provided parameters.
     *
     * @param facilityId         the identifier of the facility.
     * @param sectionCode        the code of the section for which users are being retrieved.
     * @param applicationVersion the version of the application in use.
     * @return a {@link List} of {@link String} objects representing the user IDs.
     */
    @GetMapping("UsersList/{facilityId}/{sectionCode}/{applicationVersion}")
    public List<String> getUserIds(@PathVariable("facilityId") String facilityId,
                                   @PathVariable("sectionCode") String sectionCode,
                                   @PathVariable("applicationVersion") String applicationVersion) {

        validatePathVariable(facilityId, "Facility Id");
        validatePathVariable(sectionCode, "Section Code");
        validatePathVariable(applicationVersion, "Application Version");

        log.info("Fetching user IDs for facilityId: {}, sectionCode: {}, applicationVersion: {}", facilityId, sectionCode, applicationVersion);
        List<String> listOfUserIds = orderService.getAssignToUsers(facilityId, sectionCode, applicationVersion);
        log.debug("User IDs fetched successfully for facilityId: {}, sectionCode: {}, applicationVersion: {}", facilityId, sectionCode, applicationVersion);
        return listOfUserIds;
    }

    /**
     * Handles HTTP POST requests to populate order tests based on the provided request body.
     *
     * @param requestBody a {@link Map} containing the required parameters:
     *                    - "orderId": the identifier of the order.
     *                    - "orderTypeCode": the code representing the type of the order.
     *                    - "sectionCode": the code of the section associated with the order.
     *                    - "languageId": the identifier of the language for the test details.
     * @return a {@link ResponseEntity} containing a {@link List} of {@link Map} objects with the order test details.
     */
    @PostMapping("/populate-order-tests")
    public ResponseEntity<List<Map<String, Object>>> populateOrderTests(@RequestBody Map<String, String> requestBody) throws IOException, InterruptedException {
        String orderId = requestBody.get("orderId");
        String orderTypeCode = requestBody.get("orderTypeCode");
        String sectioncode = requestBody.get("sectionCode");
        String languageId = requestBody.get("languageId");
        String facilityId = requestBody.get("facilityId");
        String applicationVersion = requestBody.get("applicationVersion");
        log.debug("Populating order tests for orderId: {}, orderTypeCode: {}, sectionCode: {}, languageId: {}", orderId, orderTypeCode, sectioncode, languageId);
        List<Map<String, Object>> result = orderService.populateOrderTests(orderId, orderTypeCode, sectioncode, languageId, facilityId, applicationVersion);
        log.debug("Order tests populated successfully for orderId: {}", orderId);
        return ResponseEntity.ok(result);
    }

    /**
     * Handles HTTP GET requests to retrieve a list of referred test codes based on the provided parameters.
     *
     * @param facilityId      the identifier of the facility.
     * @param sectionCode     the code of the section where the tests are performed.
     * @param languageId      the identifier of the language for test descriptions.
     * @param performSiteCode the code of the performance site, which can be null if not provided.
     * @return a {@link List} of {@link Map} objects containing the referred test codes and their details.
     */
    @GetMapping("referredTests/{facilityId}/{sectionCode}/{languageId}/{performSiteCode}")
    public List<Map<String, Object>> getTestCodes(@PathVariable("facilityId") String facilityId,
                                                  @PathVariable("sectionCode") String sectionCode,
                                                  @PathVariable("languageId") String languageId,
                                                  @PathVariable("performSiteCode") String performSiteCode) {

        validatePathVariable(facilityId, "Facility Id");
        validatePathVariable(sectionCode, "Section Code");
        validatePathVariable(languageId, "Language Id");

        performSiteCode = performSiteCode.equalsIgnoreCase("null") ? null : performSiteCode;
        log.info("Fetching test codes for facilityId: {}, sectionCode: {}, languageId: {}, performSiteCode: {}", facilityId, sectionCode, languageId, performSiteCode);
        List<Map<String, Object>> result = orderService.getTestCodes(facilityId, sectionCode, languageId, performSiteCode);
        log.debug("Test codes fetched successfully for facilityId: {}, sectionCode: {}, languageId: {}", facilityId, sectionCode, languageId);
        return result;
    }

    /**
     * Handles HTTP GET requests to retrieve department instructions for a specific order and patient.
     *
     * @param orderId       the identifier of the order.
     * @param sectionCode   the code of the section where the order is placed.
     * @param orderLineNo   the line number of the order.
     * @return a {@link ResponseEntity} containing the department instructions as a {@link String}.
     */
    @GetMapping("/dept-instructions/{orderId}/{testCode}/{sectionCode}/{orderLineNo}")
    public ResponseEntity<Map<String, Object>> getDeptInstructions(
            @PathVariable("orderId") String orderId,
            @PathVariable("testCode") String testCode,
            @PathVariable("sectionCode") String sectionCode,
            @PathVariable("orderLineNo") int orderLineNo) {

        validatePathVariable(orderId, "Order Id");
        validatePathVariable(testCode, "Patient Id");
        validatePathVariable(sectionCode, "Section Code");

        if (orderLineNo < 0) {
            log.warn("Invalid orderLineNo received: {}", orderLineNo);
            throw new IllegalArgumentException("Order Line Number cannot be negative.");
        }

        Map<String, Object> comments = orderService.processDeptInstructions(orderId, testCode, sectionCode, orderLineNo);
        log.debug("Department Instruction comments fetched successfully.");
        return ResponseEntity.ok(comments);

    }


    /**
     * Handles HTTP GET requests to initialize the form by retrieving necessary data.
     *
     * @return a {@link ResponseEntity} containing a {@link Map} with the initialized form data.
     */
    @GetMapping("/form-init/{specimenNo}/{facilityId}/{languageId}/{applicationVersion}/{callingForm}")
    public ResponseEntity<Map<String, Object>> formInit(
            @PathVariable String specimenNo,
            @PathVariable String facilityId,
            @PathVariable String languageId,
            @PathVariable String applicationVersion,
            @PathVariable String callingForm,@RequestParam(required = false) String workStationNo) throws IOException, InterruptedException {

        workStationNo = setDefaultWSNoIfNeeded(workStationNo);

        log.info("Initializing form with specimenNo={}, facilityId={}, languageId={}, applicationVersion={}",
                specimenNo, facilityId, languageId, applicationVersion);

        validatePathVariable(facilityId, "Facility Id");
        validatePathVariable(languageId, "Language Id");
        validatePathVariable(applicationVersion, "Application Version");

        if (specimenNo.equalsIgnoreCase("null")) {
            specimenNo = null;
        }

        Boolean ack = false;
        Map<String, Object> result = orderService.formInit(specimenNo, facilityId, languageId, applicationVersion, ack, callingForm,workStationNo);
        log.debug("Form initialized successfully for specimenNo: {}", specimenNo);
        return ResponseEntity.ok(result);
    }

    /**
     * Validates and processes a specimen unit logon request.
     *
     * <p>This method handles HTTP GET requests for specimen unit logon validation. It validates
     * the provided path variables, processes the request through the {@code orderService}, and
     * returns the response as a map of key-value pairs.
     *
     * @param specimenNo The specimen number to be validated. If "null" (case-insensitive), it is set to {@code null}.
     * @param facilityId The facility identifier, which must be validated.
     * @param calledFromSpecimenNoOrClose Indicator specifying whether the call is made from the specimen number or close.
     * @param languageId The language identifier, which must be validated.
     * @param applicationVersion The application version, which must be validated.
     * @param callingForm The name of the form making the request.
     * @return A {@link ResponseEntity} containing a {@code Map<String, Object>} with the validation result.
     * @throws IOException If an input-output error occurs during processing.
     * @throws InterruptedException If the thread executing the request is interrupted.
     */
    @GetMapping("/specimen-unit-logon-validation")
    public ResponseEntity<Map<String, Object>> specimenUnitLogonValidation(
            @RequestParam String specimenNo,
            @RequestParam String facilityId,
            @RequestParam String calledFromSpecimenNoOrClose,
            @RequestParam String languageId,
            @RequestParam String applicationVersion,
            @RequestParam String callingForm,
            @RequestParam(required = false) String workstationNo) throws IOException, InterruptedException {

        if(!StringUtils.hasText(workstationNo)) {
            workstationNo = CommonVariables.DEFAULT_WS_NO;
        }

        validatePathVariable(facilityId, "Facility Id");
        validatePathVariable(languageId, "Language Id");
        validatePathVariable(applicationVersion, "Application Version");

        Map<String, Object> result = orderService.specimenUnitLogonValidation(specimenNo, facilityId, calledFromSpecimenNoOrClose, languageId, applicationVersion, callingForm,workstationNo);
        return ResponseEntity.ok(result);
    }

    /**
     * For acknowledgment scenarios, Handles HTTP GET requests to initialize the form by retrieving necessary data.
     *
     * @return a {@link ResponseEntity} containing a {@link Map} with the initialized form data.
     */
    @GetMapping("/form-init-ack/{specimenNo}/{facilityId}/{languageId}/{applicationVersion}/{callingForm}")
    public ResponseEntity<Map<String, Object>> formInitAck(
            @PathVariable String specimenNo,
            @PathVariable String facilityId,
            @PathVariable String languageId,
            @PathVariable String applicationVersion,
            @PathVariable String callingForm,@RequestParam(required = false) String workStationNo) throws IOException, InterruptedException {

        workStationNo = setDefaultWSNoIfNeeded(workStationNo);

        log.info("ack Initializing form with specimenNo={}, facilityId={}, languageId={}, applicationVersion={}",
                specimenNo, facilityId, languageId, applicationVersion);

        validatePathVariable(facilityId, "Facility Id");
        validatePathVariable(languageId, "Language Id");
        validatePathVariable(applicationVersion, "Application Version");

        if (specimenNo.equalsIgnoreCase("null")) {
            specimenNo = null;
        }
        Boolean ack = true;
        Map<String, Object> result = orderService.formInit(specimenNo, facilityId, languageId, applicationVersion, ack, callingForm,workStationNo);
        log.debug("Form initialized successfully for specimenNo: {}", specimenNo);
        return ResponseEntity.ok(result);
    }

    /**
     * Handles HTTP GET requests to retrieve the location access type for a specific user
     * based on the facility ID and section code.
     *
     * @param facilityId  the identifier of the facility.
     * @param sectionCode the code of the section within the facility.
     * @param userId      the identifier of the user.
     * @return a {@link ResponseEntity} containing the location access type as a {@link String}.
     */
    @GetMapping("/getNdLocation/{facilityId}/{sectionCode}/{userId}")
    public ResponseEntity<String> getlocaiton(@PathVariable String facilityId,
                                              @PathVariable String sectionCode,
                                              @PathVariable String userId) {
        validatePathVariable(facilityId, "Facility Id");
        validatePathVariable(sectionCode, "Section Code");
        validatePathVariable(userId, "User Id");

        log.info("Fetching location access type with facilityId={}, sectionCode={}, userId={}",
                facilityId, sectionCode, userId);

        log.info("Fetching location access type for facilityId: {}, sectionCode: {}, userId: {}", facilityId, sectionCode, userId);
        String type = orderService.getLocationAccessType(facilityId, sectionCode, userId);
        log.debug("Location access type fetched successfully for facilityId: {}, sectionCode: {}, userId: {}", facilityId, sectionCode, userId);
        return ResponseEntity.ok(type);
    }

    /**
     * Handles HTTP GET requests to populate data from a service based on the provided parameters.
     * This endpoint retrieves specific data related to a list item in a particular language.
     *
     * @param functionId       the identifier of the function being queried.
     * @param languageId       the identifier of the language for the list item.
     * @param listElementValue the value of the list element to query.
     * @param item             the specific item to populate data for.
     * @return a {@link ResponseEntity} containing the retrieved data as a {@link String}.
     */
    @GetMapping("/list-item/{functionId}/{languageId}/{listElementValue}/{item}")
    public ResponseEntity<String> populateFromSMListItemLang(@PathVariable String functionId,
                                                             @PathVariable String languageId,
                                                             @PathVariable String listElementValue,
                                                             @PathVariable String item) {

        validatePathVariable(functionId, "functionId");
        validatePathVariable(languageId, "language Id");
        validatePathVariable(listElementValue, "listElementValue");
        validatePathVariable(item, "Item");

        log.info("Populating from SM List Item for functionId: {}, languageId: {}, listElementValue: {}, item: {}",
                functionId, languageId, listElementValue, item);

        String data = orderService.populateFromSMListItemLang(functionId, languageId, listElementValue, item);
        log.debug("SM List Item populated successfully for functionId: {}", functionId);
        return ResponseEntity.ok(data);
    }

    /**
     * Endpoint to fetch the list of hospital orders based on provided parameters.
     *
     * @param orderTypeCode      the order type code
     * @param facilityId         the facility ID
     * @param applicationVersion the application version
     * @param sectionCode        the section code
     * @param userId             the user id
     * @param performSiteCode    the perform site code
     * @param page               the page
     * @param size               the size
     * @param sort               the sort
     * @return a ResponseEntity containing a list of OrderHistoryEntity
     * @throws IOException          if an error occurs during the API call
     * @throws InterruptedException if the API call is interrupted
     */
    @GetMapping("/hospitalOrdersList/{orderTypeCode}/{facilityId}/{applicationVersion}/{sectionCode}/{userId}/{performSiteCode}")
    public ResponseEntity<Map<String, Object>> getHospitalOrders(
            @PathVariable String orderTypeCode,
            @PathVariable String facilityId,
            @PathVariable String applicationVersion,
            @PathVariable String sectionCode,
            @PathVariable String userId,
            @PathVariable String performSiteCode,
            @RequestParam int page,
            @RequestParam int size,
            @RequestParam String sort,
            @RequestParam(required = false) String searchKeyword,
            @RequestParam(required = false) String priorityValue,
            @RequestParam(required = false) String languageId) throws IOException, InterruptedException {

        log.info("Fetching hospital orders: orderTypeCode = {}, facilityId = {}, applicationVersion = {}, page = {}, size = {}, sort = {}, languageId = {}",
                orderTypeCode, facilityId, applicationVersion, page, size, sort, languageId);

        validatePathVariable(orderTypeCode, "Order Type Code");
        validatePathVariable(facilityId, "Facility Id");
        validatePathVariable(applicationVersion, "Application Version");
        validatePathVariable(sectionCode, "Section Code");
        validatePathVariable(userId, "User Id");

        if (page < 0) {
            log.warn("Invalid page number: {}", page);
            throw new IllegalArgumentException("Page number cannot be negative.");
        }
        if (size <= 0) {
            log.warn("Invalid size value: {}", size);
            throw new IllegalArgumentException("Size must be greater than zero.");
        }
        validatePathVariable(sort, "Sort parameter");

        // Parse sort parameters
        String[] sortParams = sort.split(",");
        String sortBy = sortParams[0];
        Sort.Direction direction = Sort.Direction.ASC;

        // Check if direction is specified
        if (sortParams.length > 1) {
            String directionStr = sortParams[1].toUpperCase();
            if ("DESC".equals(directionStr)) {
                direction = Sort.Direction.DESC;
            } else if ("ASC".equals(directionStr)) {
                direction = Sort.Direction.ASC;
            } else {
                log.warn("Invalid sort direction: {}, defaulting to ASC", directionStr);
            }
        }

        // Create a unique sort key for each request to avoid caching issues
        String uniqueSortKey = sortBy + "_" + System.nanoTime();

        // Create pageable with sort
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        if (performSiteCode.equalsIgnoreCase("null")) {
            performSiteCode = null;
        }

        // Set default priority if not provided
        if (priorityValue == null || priorityValue.isEmpty()) {
            priorityValue = "A"; // 'A' means all priorities
        }

        if (searchKeyword != null && !searchKeyword.isEmpty()) {
            // Define a regex pattern to check for special characters
            Pattern specialCharPattern = Pattern.compile("[^a-zA-Z0-9]");

            if (specialCharPattern.matcher(searchKeyword).find()) {
                throw new BusinessException("400", "Search keyword contains special characters.");
            } else {
                searchKeyword = URLDecoder.decode(searchKeyword, StandardCharsets.UTF_8);
            }
        }

        Map<String, Object> hospitalOrders = orderService.hospitalOrders(orderTypeCode, facilityId, applicationVersion, sectionCode, userId, performSiteCode, searchKeyword, priorityValue, pageable,languageId);
        log.info("Hospital orders fetched successfully. Total orders: {}", hospitalOrders.size());
        return ResponseEntity.ok(hospitalOrders);
    }

    /**
     * Retrieves test details for a specific order based on the provided parameters.
     *
     * @param orderId       the ID of the order
     * @param orderTypeCode the type code of the order
     * @param sectionCode   the section code for the order
     * @param languageId    the ID of the language for localization
     * @return ResponseEntity containing the test details as a map
     */
    @GetMapping("/testDetails/{orderId}/{orderTypeCode}/{sectionCode}/{languageId}/{facilityId}/{applicationVersion}")
    public ResponseEntity<List<Map<String, Object>>> getTestDetails(
            @PathVariable String orderId,
            @PathVariable String orderTypeCode,
            @PathVariable String sectionCode,
            @PathVariable String languageId,
            @PathVariable String facilityId,
            @PathVariable String applicationVersion) throws IOException, InterruptedException {

        validatePathVariable(orderId, "Order Id");
        validatePathVariable(orderTypeCode, "Order Type Code");
        validatePathVariable(sectionCode, "Section Code");
        validatePathVariable(languageId, "Language Id");
        validatePathVariable(facilityId, "Facility ID");
        validatePathVariable(applicationVersion, "Application Version");

        log.debug("Fetching test details for orderId: {}, orderTypeCode: {}, sectionCode: {}, languageId: {}",
                orderId, orderTypeCode, sectionCode, languageId);

        // Fetch test details
        List<Map<String, Object>> testDetailsForHospitalOrders = orderService.fetchTestDetails(orderId, orderTypeCode, sectionCode, languageId, facilityId, applicationVersion);

        log.info("Test details fetched successfully for orderId: {}", orderId);
        return ResponseEntity.ok(testDetailsForHospitalOrders);

    }

    /**
     * Fetches registration details through a hospital order based on the provided parameters.
     *
     * @param facilityId         the ID of the facility (path variable)
     * @param orderId            the order ID (path variable)
     * @param languageId         the language ID (path variable)
     * @param orderTypeCode      the order type code (path variable)
     * @param applicationVersion the application version (path variable)
     * @return a response entity containing a map of registration details
     * @throws IOException          if an I/O exception occurs
     * @throws InterruptedException if the operation is interrupted
     */
    @GetMapping("/hospitalOrdersDetails/{facilityId}/{specimenNo}/{orderId}/{languageId}/{orderTypeCode}/{applicationVersion}/{sectionCode}/{userId}/{ack}/{workStationNo}")
    public ResponseEntity<Map<String, Object>> fetchRegistrationDetailsThroughHospitalOrder(
            @PathVariable String facilityId,
            @PathVariable String specimenNo,
            @PathVariable String orderId,
            @PathVariable String languageId,
            @PathVariable String orderTypeCode,
            @PathVariable String applicationVersion,
            @PathVariable String sectionCode,
            @PathVariable String userId,
            @PathVariable Boolean ack,
            @PathVariable String workStationNo
    ) throws IOException, InterruptedException {

        validatePathVariable(facilityId, "Facility ID");
        Long specimenNoValue = specimenNo.equals("null") ? null : Long.parseLong(specimenNo);
        validatePathVariable(orderId, "orderId");
        validatePathVariable(languageId, "Language Id");
        validatePathVariable(orderTypeCode, "Order Type Code");
        validatePathVariable(applicationVersion, "applicationVersion");
        validatePathVariable(sectionCode, "Section Code");
        validatePathVariable(userId,"User Id");

        log.debug("Fetching registration details for orderId: {}, specimenNo: {}, facilityId: {}, languageId: {}, orderTypeCode: {}, applicationVersion: {}, sectionCode: {}",
                orderId, specimenNo, facilityId, languageId, orderTypeCode, applicationVersion, sectionCode);
        Map<String, Object> registrationDetails = new HashMap<>();

        if(workStationNo==null){
            workStationNo = CommonVariables.DEFAULT_WS_NO;
        }

        if(ack){
            registrationDetails = orderService.populateSpecimenDetailsForAck(facilityId, Long.valueOf(specimenNo), languageId, applicationVersion,orderId);
        } else {
            registrationDetails = orderService.fetchRegistrationDetailsThroughHospitalOrder(
                    specimenNoValue, orderId, languageId, orderTypeCode, applicationVersion, facilityId, sectionCode, ack, userId, workStationNo
            );
        }
        log.info("Registration details fetched successfully for orderId: {}", orderId);
        return ResponseEntity.ok(registrationDetails);
    }

    /**
     * Update next specimen no.
     *
     * @param specimenNo  the specimen no
     * @param facilityId  the facility id
     * @param sectionCode the section code
     * @param flag        the flag
     */
    @PutMapping("/updateNexSpecimen/{specimenNo}/{facilityId}/{sectionCode}/{flag}")
    public void updateNextSpecimenNo(@PathVariable("specimenNo") String specimenNo, @PathVariable("facilityId") String facilityId, @PathVariable("sectionCode") String sectionCode, @PathVariable("flag") boolean flag) {

        validatePathVariable(specimenNo, "Specimen Number");
        validatePathVariable(facilityId, "Facility ID");
        validatePathVariable(sectionCode, "Section Code");
        log.info("Updating next specimen number for specimenNo: {}, facilityId: {}, sectionCode: {}, flag: {}",
                specimenNo, facilityId, sectionCode, flag);
        orderService.updateNextSpecimenNo(specimenNo, facilityId, sectionCode, flag);
    }

    /**
     * Check cancel code for suspend map.
     *
     * @return the map
     */
    @GetMapping("/checkCancelCode")
    public Map<String, Object> checkCancelCodeForSuspend() {
        log.debug("Checking cancel code for suspend.");
        Map<String, Object> cancelCodeDetails = orderService.checkCancelCodeForSuspend();
        log.debug("Cancel code for suspend fetched successfully.");
        return cancelCodeDetails;
    }

    /**
     * Gets source description.
     *
     * @param sourceType  the source type
     * @param sourceCode  the source code
     * @param episodeType the episode type
     * @param languageId  the language id
     * @param facilityId  the facility id
     * @return the source description
     */
    @GetMapping("/source-description/{sourceType}/{sourceCode}/{episodeType}/{languageId}/{facilityId}")
    public ResponseEntity<Map<String, Object>> getSourceDescription(
            @PathVariable String sourceType,
            @PathVariable String sourceCode,
            @PathVariable String episodeType,
            @PathVariable String languageId,
            @PathVariable String facilityId) {
        validatePathVariable(sourceType, "Source Type");
        validatePathVariable(sourceCode, "Source Code");
        validatePathVariable(episodeType, "Episode Type");
        validatePathVariable(languageId, "Language Id");
        validatePathVariable(facilityId, "Facility ID");

        log.debug("Fetching source description for sourceType: {}, sourceCode: {}, episodeType: {}, languageId: {}, facilityId: {}",
                sourceType, sourceCode, episodeType, languageId, facilityId);

        Map<String, Object> sourceDescription = orderService.getSourceDescription(
                sourceType, sourceCode, episodeType, languageId, facilityId
        );
        log.info("Source description fetched successfully for sourceType: {}", sourceType);
        return ResponseEntity.ok(sourceDescription);

    }

    /**
     * Search orders response entity.
     *
     * @param patientId      the patient id
     * @param doctorName     the doctor name
     * @param priority       the priority
     * @param specimenNumber the specimen number
     * @param page           the page
     * @param size           the size
     * @return the response entity
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchOrders(
            @RequestParam(required = false) String patientId,
            @RequestParam(required = false) String doctorName,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String specimenNumber,
            @RequestParam int page,
            @RequestParam int size) {
        log.info("Search orders request received with parameters: patientId={}, doctorName={}, priority={}, specimenNumber={}, page={}, size={}",
                patientId, doctorName, priority, specimenNumber, page, size);

        if (page < 0) {
            log.warn("Invalid page number: {}", page);
            throw new IllegalArgumentException("Page number cannot be negative.");
        }

        if (size <= 0) {
            log.warn("Invalid page size: {}", size);
            throw new IllegalArgumentException("Page size must be greater than zero.");
        }
        Pageable pageable = PageRequest.of(page, size);

        log.debug("Fetching orders with pageable parameters: page={}, size={}", page, size);
        Map<String, Object> orders = orderService.searchOrders(patientId, doctorName, priority, specimenNumber, pageable);
        log.info("Search completed. Number of orders found: {}", orders.size());
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/generateYn/{facilityId}/{sectionCode}/{applicationVersion}")
    public ResponseEntity<Map<String, Object>> getSpecimenGenerateYn(
            @PathVariable String facilityId,
            @PathVariable String sectionCode,
            @PathVariable String applicationVersion) throws IOException, InterruptedException {
        Map<String, Object> result = orderService.getSpecimenGenerateYn(facilityId, sectionCode, applicationVersion);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/check-accession/{specimenNo}")
    public ResponseEntity<String> checkIfAccessionExists(@PathVariable String specimenNo) {
        String result = orderService.checkIfAccessionExists(specimenNo);
        return ResponseEntity.status(HttpStatus.OK).body(result);
    }

    /**
     * Gets order list by encounter.
     *
     * @param patientId           the patient id
     * @param facilityId          the facility id
     * @param regPossBeforeCollYn the reg poss before coll yn
     * @param regPossBeforeDispYn the reg poss before disp yn
     * @param applicationVersion  the application version
     * @param orderTypeCode       the order type code
     * @param page                the page
     * @param size                the size
     * @param sort                the sort
     * @return the order list by encounter
     */

    @GetMapping("/orderListByEncounter/{patientId}/{facilityId}/{regPossBeforeCollYn}/{regPossBeforeDispYn}/{applicationVersion}/{orderTypeCode}/{page}/{size}/{sort}")
    public Map<String, Object> getOrderListByEncounter(@PathVariable String patientId, @PathVariable String facilityId, @PathVariable String regPossBeforeCollYn, @PathVariable String regPossBeforeDispYn, @PathVariable String applicationVersion,
                                                             @PathVariable String orderTypeCode,
                                                             @PathVariable int page, @PathVariable int size, @PathVariable String sort) {
        log.info("Received request for orderListByEncounter with parameters: patientId={}, facilityId={}, regPossBeforeCollYn={}, regPossBeforeDispYn={}, applicationVersion={}, orderTypeCode={}, page={}, size={}, sort={}",
                patientId, facilityId, regPossBeforeCollYn, regPossBeforeDispYn, applicationVersion, orderTypeCode, page, size, sort);

        validatePathVariable(patientId, "Patient Id");
        validatePathVariable(facilityId, "Facility ID");
        validatePathVariable(regPossBeforeCollYn, "RegPossBeforeCollYn");
        validatePathVariable(regPossBeforeDispYn, "regPossBeforeDispYn");
        validatePathVariable(applicationVersion, "Application Version");
        validatePathVariable(orderTypeCode, "Order Type Code");

        if (page < 0) {
            log.warn("Invalid page number: {}", page);
            throw new IllegalArgumentException("Page number cannot be negative.");
        }
        if (size <= 0) {
            log.warn("Invalid size value: {}", size);
            throw new IllegalArgumentException("Size must be greater than zero.");
        }
        validatePathVariable(sort, "Sort parameter");


        log.debug("Parsing sort parameter: {}", sort);
        String[] sortParams = sort.split(",");
        String sortBy = sortParams[0];
        Sort.Direction direction = (sortParams.length > 1 && sortParams[1].equalsIgnoreCase("desc"))
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        log.debug("Sorting by: {}, Direction: {}", sortBy, direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        Map<String, Object> result = orderService.getOrderListByEncounter(patientId, facilityId, regPossBeforeCollYn, regPossBeforeDispYn, applicationVersion, orderTypeCode, pageable);
        log.info("Successfully fetched {} records for OrderList By Encounter.", result.size());
        return result;
    }

    /**
     * Validates that the provided value for a path variable is not null or blank.
     *
     * @param value        The value to be validated.
     * @param variableName The name of the variable, used for error message.
     * @throws IllegalArgumentException If the value is null or blank.
     */

    private void validatePathVariable(String value, String variableName) {
        if (value == null || value.isBlank()) {
            log.warn("Invalid {} received", value);
            throw new IllegalArgumentException(variableName + " cannot be null or blank.");
        }
    }

    @GetMapping("/getSectionDescriptionAndOrderTypeCode/{sectionCode}")
    public Map<String, Object> getOrderTypeCode(@PathVariable String sectionCode) {
        return orderService.getOrderTypeCode(sectionCode);
    }

	@GetMapping("/form-init-investigation")
	public ResponseEntity<Map<String, Object>> formInitForInvestigation(
			@RequestParam(required = false) String specimenNo, @RequestParam(required = false) String facilityId,
			@RequestParam(required = false) String languageId,
			@RequestParam(required = false) String applicationVersion) throws IOException, InterruptedException {

		log.info("Initializing form with specimenNo={}, facilityId={}, languageId={}, applicationVersion={}",
				specimenNo, facilityId, languageId, applicationVersion);

		if (specimenNo.equalsIgnoreCase("null")) {
			specimenNo = null;
		}

		if (facilityId == null || facilityId.isBlank()) {
			throw new IllegalArgumentException("facilityId cannot be null or blank.");
		}

		if (languageId == null || languageId.isBlank()) {
			throw new IllegalArgumentException("languageId cannot be null or blank.");
		}

		if (applicationVersion == null || applicationVersion.isBlank()) {
			throw new IllegalArgumentException("applicationVersion cannot be null or blank.");
		}

		Boolean ack = false;
		Map<String, Object> result = orderService.formInitForInvestigation(specimenNo, facilityId, languageId,
				applicationVersion, ack);
		log.debug("Form initialized successfully for specimenNo: {}", specimenNo);
		return ResponseEntity.ok(result);
	}

	@GetMapping("validate-orderId-investigation")
	public Map<String, Object> getOrderDataForInvestigation(@RequestParam(required = false) String facilityId,
			@RequestParam(required = false) Long specimenNo, @RequestParam(required = false) String languageId,
			@RequestParam(required = false) String applicationVersion, @RequestParam(required = false) String orderId,
			@RequestParam(required = false) String orderTypeCode) throws IOException, InterruptedException {

		if (specimenNo == null) {
			log.warn("Invalid specimenNo received: {}", specimenNo);
			throw new IllegalArgumentException("Specimen number cannot be null.");
		}

		if (facilityId == null || facilityId.isBlank()) {
			throw new IllegalArgumentException("facilityId cannot be null or blank.");
		}

		if (languageId == null || languageId.isBlank()) {
			throw new IllegalArgumentException("languageId cannot be null or blank.");
		}

		if (applicationVersion == null || applicationVersion.isBlank()) {
			throw new IllegalArgumentException("applicationVersion cannot be null or blank.");
		}

		if (orderId == null || orderId.isBlank()) {
			throw new IllegalArgumentException("orderId cannot be null or blank.");
		}

		if (orderTypeCode == null || orderTypeCode.isBlank()) {
			throw new IllegalArgumentException("orderTypeCode cannot be null or blank.");
		}

		log.info("Validating orderId: {}, facilityId: {}, specimenNo: {}", orderId, facilityId, specimenNo);
		Boolean ack = false;
		Map<String, Object> orderIdValidation = orderService.validateOrderIdInvestigation(facilityId, specimenNo,
				orderId, languageId, orderTypeCode, applicationVersion, ack);
		log.info("Validation successful for orderId: {}", orderId);
		return orderIdValidation;
	}

    @GetMapping("/getSectionInd")
    public ResponseEntity<String> getSectionInd(@RequestParam String sectionCode) {
        validatePathVariable(sectionCode, "sectionCode");
        String result = orderService.getSectionInd(sectionCode);
        return ResponseEntity.status(HttpStatus.OK).body(result);
    }

    @GetMapping("/previousSpecimenHistory")
    public ResponseEntity<Map<String, Object>> getOrderClinicalHistory(
            @RequestParam(required = false) String patientId,
            @RequestParam(required = false) Long specimenNo,
            @RequestParam(required = false) String facilityId,
            @RequestParam(required = false) String languageId,
            @RequestParam(required = false) String sectionCode) {
        log.debug("Received request for clinical history with specimenId: {}, patientId: {}, languageId: {}, sectionCode: {}",
                specimenNo, patientId, languageId, sectionCode);

        validatePathVariable(patientId, "Patient ID");
        if (specimenNo == null) {
            log.warn("Invalid specimenNo received: {}", specimenNo);
            throw new IllegalArgumentException("Specimen number cannot be null.");
        }
        validatePathVariable(facilityId, "Facility ID");
        validatePathVariable(languageId, "Language Id");
        validatePathVariable(sectionCode, "Section Code");

        Map<String, Object> clinicalHistory = orderService.populateClinicalHistory(patientId, specimenNo, facilityId, languageId, sectionCode);
        return ResponseEntity.ok(clinicalHistory);
    }

    @GetMapping("/clinicalHistory")
    public ResponseEntity<List<Map<String, Object>>> getClinicalHistoryCodeAndDescription(
            @RequestParam(required = false) String specimenNo,
            @RequestParam(required = false) String patientId) {

        validatePathVariable(specimenNo, "Specimen No");
        validatePathVariable(patientId, "Patient Id");

        log.info("Fetching clinical history for specimenNo: {}", specimenNo);
        List<Map<String, Object>> clinicalHistory = orderService.getClinicalHistoryCodeAndDescription(specimenNo,patientId);

        log.info("Successfully fetched clinical history for specimenNo: {}", specimenNo);
        return ResponseEntity.ok(clinicalHistory);
    }


    @GetMapping("/currentSpecimenHistory")
    public ResponseEntity<List<Map<String, Object>>> getCurrentSpecimenHistory(
            @RequestParam Long specimenNo,
            @RequestParam String patientId,
            @RequestParam(required = false) String languageId,
            @RequestParam(required = false) String sectionCode) {

        if (specimenNo == null) {
            log.warn("Invalid specimenNo received: {}", specimenNo);
            throw new IllegalArgumentException("Specimen number cannot be null.");
        }
        validatePathVariable(patientId, "Patient Id");
        validatePathVariable(languageId, "languageId");
        validatePathVariable(sectionCode, "Section Code");


        log.info("Fetching current clinical history for specimenNo: {}", specimenNo);
        List<Map<String, Object>> clinicalHistory = orderService.getOrderClinicalHistory(specimenNo,patientId,languageId,sectionCode);

        if (clinicalHistory.isEmpty()) {
            log.warn("No clinical history found for specimenNo: {}", specimenNo);
            return ResponseEntity.noContent().build();
        }

        log.info("Successfully fetched clinical history for specimenNo: {}", specimenNo);
        return ResponseEntity.ok(clinicalHistory);
    }

    @GetMapping("/clinicalHistoryList")
    public ResponseEntity<List<Map<String, String>>> getClinicalTextCodeDescAndText(
            @RequestParam(required = false) String sectionCode,
            @RequestParam(required = false) String languageId) {

        validatePathVariable(sectionCode, "Section Code");
        validatePathVariable(languageId, "languageId");

        log.info("Received request to fetch clinical text codes, descriptions, and texts for Section Code: {}, Language ID: {}", sectionCode, languageId);

        List<Map<String, String>> response = orderService.getClinicalTextCodeDescAndText(sectionCode, languageId);

        log.info("Returning {} clinical text records", response.size());
        return ResponseEntity.ok(response);
    }

	@GetMapping("/getOrderdetails-investigationTab")
	public ResponseEntity<Map<String, Object>> getOrderDetails(@RequestParam(required = false) Long specimenNo,
			@RequestParam(required = false) String facilityId, @RequestParam(required = false) String orderId,
			@RequestParam(required = false) String applicationVersion,
			@RequestParam(required = false) String languageId, @RequestParam(required = false) String orderTypeCode) throws IOException, InterruptedException {

		Boolean ack = true;
		log.info("Received request to fetch clinical text codes, descriptions, and texts for Language ID: {}, Specimen No: {}", languageId, specimenNo);

		Map<String, Object> response = orderService.getOrderDetailsToInvestionTab(specimenNo, facilityId, orderId,
				languageId, orderTypeCode, applicationVersion, ack);
		log.info("Returning {} clinical text records", response.size());
		return ResponseEntity.ok(response);
	}

    @GetMapping("section-desc/{sectionCode}/{facilityId}")
    public Map<String, Object> getSectionDesc(
            @PathVariable String sectionCode,
            @PathVariable String facilityId) throws IOException, InterruptedException {
        return orderService.getSectionDesc(sectionCode, facilityId);
    }

	@GetMapping("/getSpecimenLock/{facilityId}/{sectionCode}")
	public ResponseEntity<String> getSpecimenLockStatus(@PathVariable(required = true) String facilityId,
			@PathVariable(required = true) String sectionCode) throws IOException {
		String result = null;
		if (facilityId != null) {
			result = orderService.getSpecimenLockYn(facilityId, sectionCode);
		} else {
			log.info("Facility Id and Section Code is null");
			throw new IllegalArgumentException("faclityId and Section Code cannot be null");
		}
		return ResponseEntity.status(HttpStatus.OK).body(result);
	}

    @GetMapping("/specimen-details-result")
    public ResponseEntity<Map<String, Object>> populateSpecimenDetails(
            @RequestParam String facilityId,
            @RequestParam Long specimenNo,
            @RequestParam String languageId,
            @RequestParam String applicationVersion) throws IOException, InterruptedException {
            log.info("Received request to populate specimen details with Facility ID: {}, Specimen No: {}, Language ID: {}, Application Version: {}",
                    facilityId, specimenNo, languageId, applicationVersion);

            Map<String, Object> specimenDetails = orderService.populateSpecimenDetailsForRequest(facilityId, specimenNo, languageId, applicationVersion);

            return ResponseEntity.ok(specimenDetails);

    }

    @GetMapping("/processcomment")
    public ResponseEntity<String> processRequestComment(
        @RequestParam String requestCommentCode,
        @RequestParam String sectionCode,
        @RequestParam String languageId) {

        log.info("Processing request comment with RequestCommentCode: {}, SectionCode: {}, LanguageId: {}",
            requestCommentCode, sectionCode, languageId);
        validatePathVariable(requestCommentCode, "RequestCommentCode");
        validatePathVariable(languageId, "Language Id");
        validatePathVariable(sectionCode, "Section Code");

        String vStat = orderService.processRequestComment(requestCommentCode, sectionCode, languageId);

        return ResponseEntity.ok(vStat);
    }


    @GetMapping("/processClinicalDesc")
    public ResponseEntity<ClinicalDescriptionDTO> processClinicalDesc(
        @RequestParam String clinicalTextCode,
        @RequestParam String sectionCode,
        @RequestParam String languageId) {

        log.info("Processing clinical description with ClinicalTextCode: {}, SectionCode: {}, LanguageId: {}",
            clinicalTextCode, sectionCode, languageId);

        validatePathVariable(clinicalTextCode, "Clinical TextCode");
        validatePathVariable(languageId, "Language Id");
        validatePathVariable(sectionCode, "Section Code");

            ClinicalDescriptionDTO dto = orderService.checkClinicalDescAndHandleError(clinicalTextCode, sectionCode, languageId);
            return ResponseEntity.ok(dto);
    }


    @GetMapping ("/process-order")
    public ResponseEntity<String> processOrder(
        @RequestParam String orderId,
        @RequestParam String testCode,
        @RequestParam String orderTestYn,
        @RequestParam String specimenNo,
        @RequestParam String patientId,
        @RequestParam String ndSectionCode,
        @RequestParam Integer orderLineNo,
        @RequestParam String orderTypeCode
    ) {
        String result = orderService.processOrder(orderId, testCode, orderTestYn, specimenNo, patientId, ndSectionCode, orderLineNo, orderTypeCode);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/check-status")
    public ResponseEntity<String> checkSpecimenStatus(
        @RequestParam("specimenNo") Long specimenNo,
        @RequestParam("facilityId") String facilityId,
        @RequestParam("languageId") String languageId) {

            String result = orderService.checkSpecimenStatus(specimenNo, facilityId, languageId);
            return ResponseEntity.ok(result);
    }

    @GetMapping("/validate-interval-test")
    public ResponseEntity<Map<String, Object>> validateIntervalTestCode(@RequestParam("testCode") String testCode,
                                                                        @RequestParam("orderId") String orderId,
                                                                        @RequestParam("orderTypeCode") String orderTypeCode,
                                                                        @RequestParam("languageId") String languageId,
                                                                        @RequestParam(value = "numericResult", required = false) String numericResult,
                                                                        @RequestParam(value = "numericPrefix", required = false) String numericPrefix,
                                                                        @RequestParam String sectionCode) throws IOException, InterruptedException {
        Map<String, Object> result = orderService.validateIntervalTestCode(testCode, orderId, orderTypeCode, languageId, numericResult, numericPrefix, sectionCode);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/validate-comment-code")
    public ResponseEntity<Map<String, Object>> validateCommentsCode(
        @RequestParam("orderId") String orderId,
        @RequestBody List<Map<String, Object>> orderClinicalComments,
        @RequestParam("sectionCode") String sectionCode,
        @RequestParam("languageId") String languageId) {

        log.info("Validate comment code with orderId: {}, SectionCode: {}, LanguageId: {}", orderId,
            sectionCode, languageId);

        validatePathVariable(orderId, "orderId");
        validatePathVariable(sectionCode, "sectionCode");
        validatePathVariable(languageId, "languageId");

        Map<String, Object> returnMap = orderService.validateCommentsCode(orderId,
            orderClinicalComments, sectionCode,
            languageId);
        return ResponseEntity.ok(returnMap);
    }

    @PostMapping("/validate-clinical-text-code")
    public ResponseEntity<Map<String, Object>> gettingErrorCodeForDuplicationCode(
        @RequestParam("orderId") String orderId,
        @RequestBody List<Map<String, Object>> orderClinicalComments,
        @RequestParam("sectionCode") String sectionCode,
        @RequestParam("languageId") String languageId) {

        log.info("Validate clinical textcode with orderId: {}, SectionCode: {}, LanguageId: {}",
            orderId, sectionCode, languageId);

        validatePathVariable(orderId, "orderId");
        validatePathVariable(sectionCode, "sectionCode");
        validatePathVariable(languageId, "languageId");

        Map<String, Object> returnMap = orderService.validateClinicalTextCode(orderId,
            orderClinicalComments,
            sectionCode, languageId);
        return ResponseEntity.ok(returnMap);
    }

    @PostMapping("/whenListChanged")
    public ResponseEntity<Map<String, Object>> whenListChanged(@RequestBody WhenListChangedDTO request) throws IOException, InterruptedException {
        log.info("Received whenListChanged request: {}", request);
        if(request.getWorkStationNo()==null){
            request.setWorkStationNo(CommonVariables.DEFAULT_WS_NO);
        }
        Map<String, Object> response = orderService.whenListChanged(request);
        log.info("whenListChanged response: {}", response);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/bl-interface-details")
    public void insertBlInterfaceDetails(@RequestBody BlInterfaceDetailsDTO blInterfaceDetailsDto) throws ParseException {
        if(blInterfaceDetailsDto.getWsNo()==null){
            blInterfaceDetailsDto.setWsNo(CommonVariables.DEFAULT_WS_NO);
        }
        orderService.blInterfaceDetailsInsert(blInterfaceDetailsDto);
    }
    
    @PostMapping("/buildOrQuestText")
    public ResponseEntity<Void> buildOrQuestText(@RequestBody OrderRequestDto orderRequestDto) throws IOException, InterruptedException {
        log.info("Received buildOrQuestText request: {}", orderRequestDto);
        if(orderRequestDto.getWsId()==null){
            orderRequestDto.setWsId(CommonVariables.DEFAULT_WS_NO);
        }
        preInsertHeaderService.rlBuildOrQuestText(orderRequestDto);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/ordercomments")
    public ResponseEntity<Map<String, Object>> getOrderComments(
            @RequestParam String orderId,
            @RequestParam String specimenNo,
            @RequestParam String patientId,
            @RequestParam String sectionId,
            @RequestParam String orderTypeCode,
            @RequestParam String languageId) {

        validatePathVariable(orderId, "orderId");
        validatePathVariable(specimenNo, "specimenNo");
        validatePathVariable(patientId, "patientId");
        validatePathVariable(sectionId, "sectionId");
        validatePathVariable(orderTypeCode, "orderTypeCode");
        validatePathVariable(languageId, "languageId");

        Map<String, Object> response = orderService.rlBuildOrQuestnTextRegn(
                orderId, specimenNo, patientId, sectionId, orderTypeCode, languageId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/fetch-order-date")
    public ResponseEntity<List<Map<String, Object>>> populateOrderTestsAck(
            @RequestParam(value = "specimenNo", required = false) Long specimenNo,
            @RequestParam(value = "sectionCode", required = false) String sectionCode,
            @RequestParam(value = "languageId", required = false) String languageId,
            @RequestParam(value = "orderId", required = false) String orderId) {
        List<Map<String, Object>> response = orderService.populateOrderTestsAck(specimenNo, sectionCode, languageId, orderId);
        return ResponseEntity.ok(response);
    }

    /**
     * Validates clinical text using query parameters.
     *
     * @param clinicalTextCode clinical text code
     * @param specimenNo       specimen number
     * @param facilityId       facility ID
     * @param languageId       language ID
     * @param sectionCode      section code
     * @return map with status and description
     */
    @GetMapping("/validate/clinicalCode")
    public ResponseEntity<Map<String, Object>> validateClinicalText(
            @RequestParam String clinicalTextCode,
            @RequestParam String specimenNo,
            @RequestParam String facilityId,
            @RequestParam String languageId,
            @RequestParam String sectionCode) throws IOException, InterruptedException {

        Map<String, Object> response = orderService.whenValidateItemForClinicalText(
                clinicalTextCode,
                specimenNo,
                facilityId,
                languageId,
                sectionCode
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/getEpisodeType")
    public ResponseEntity<Map<String, Object>> getPatientClass(
            @RequestParam String orderId,
            @RequestParam String orderTypeCode,
            @RequestParam String applicationVersion,
            @RequestParam String facilityId) throws IOException, InterruptedException {

        Map<String, Object> result = orderService.getPatientClass(orderId, orderTypeCode, applicationVersion, facilityId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/enableDisableRequestSlip")
    public ResponseEntity<Map<String, Object>> enableDisableRequestSlip(
            @RequestParam String facilityId,
            @RequestParam String sectionCode) throws IOException, InterruptedException {
        return ResponseEntity.ok(orderService.enableDisableRequestSlip(facilityId, sectionCode));
    }

    @GetMapping("/validate-test-code/numeric-result")
    public ResponseEntity<Map<String,Object>> validateNumericResult(
            @RequestParam String testCode,
            @RequestParam(value = "numericResult", required = false) String numericResult,
            @RequestParam(value = "numericPrefix", required = false) String numericPrefix,
            @RequestParam String sectionCode,
            @RequestParam String languageId) {
        return ResponseEntity.ok(orderService.validateNumResult(testCode, numericPrefix,numericResult,sectionCode,languageId,null,null));
    }

    @PostMapping("/check-duplicate-comment")
    public void checkDuplicateCommentCodes(
            @RequestBody List<Map<String, Object>> requestCommentCode,
            @RequestParam(required = false) String orderId,
            @RequestParam(required = false) String sectionCode,
            @RequestParam(required = false) String languageId) {
        orderService.checkDuplicateCommentCodes(requestCommentCode, orderId, sectionCode, languageId);
    }
    @PostMapping("/check-status-comment")
    public void checkCommentCodeStatus(
            @RequestBody List<Map<String, Object>> requestCommentCode,
            @RequestParam(required = false) String orderId,
            @RequestParam(required = false) String sectionCode,
            @RequestParam(required = false) String languageId) {
        orderService.checkCommentCodeStatus(requestCommentCode, orderId, sectionCode, languageId);
    }

    private String setDefaultWSNoIfNeeded(String workStationNo) {
        if(!StringUtils.hasText(workStationNo)) {
            return CommonVariables.DEFAULT_WS_NO;
        }
        return workStationNo;
    }
}
