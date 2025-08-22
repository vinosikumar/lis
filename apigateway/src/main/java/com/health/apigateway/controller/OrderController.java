package com.health.apigateway.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.apigateway.apiadapter.APIAdapter;
import com.health.apigateway.config.ApiEndpoints;
import com.health.apigateway.exception.ErrorKeyWord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The type Order controller.
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/gateway")
public class OrderController {

    private final APIAdapter apiAdapter;

    private final ObjectMapper objectMapper;

    @Autowired
    private ApiEndpoints apiEndpoints;


    private Map<String, String> getExceptionMessage(String responseBody) throws JsonProcessingException {
        return objectMapper.readValue(responseBody, new TypeReference<>() {});
    }

    /**
     * Populate order tests response entity.
     *
     * @param requestBody the request body
     * @return the response entity
     * @throws IOException          the io exception
     * @throws InterruptedException the interrupted exception
     */
    @PostMapping("/populate-order-tests")
    public ResponseEntity<Map<String, Object>> populateOrderTests(@RequestBody Map<String, String> requestBody) throws IOException, InterruptedException {
        String uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
                .pathSegment("api", "order", "populate-order-tests")
                .toUriString();
        String request = objectMapper.writeValueAsString(requestBody);
        Map<String, String> headers = Map.of("Content-Type", "application/json");
        log.info("Entering the order service: {}",  uriBuilder);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(uriBuilder, "POST", request, headers);
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            Map<String, String> exceptionMessage = getExceptionMessage(httpResponse.body());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("ErrorCode", HttpStatus.NOT_FOUND.value());
            errorResponse.put("ErrorMessage", exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
            log.error("Returning error response: {}", errorResponse);
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(errorResponse);
        }
        log.info("Order response: " + httpResponse.body());
        ObjectMapper objectMapper = new ObjectMapper();
        List<Map<String, Object>> responseList = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Order response: {}", responseList);
        return ResponseEntity.ok(Map.of("value", responseList));
    }

    /**
     * Gets category fields.
     *
     * @param facilityId  the facility id
     * @param sectionCode the section code
     * @param languageId  the language id
     * @return the category fields
     * @throws IOException          the io exception
     * @throws InterruptedException the interrupted exception
     */
    @GetMapping("/categoryFields/{facilityId}/{sectionCode}/{languageId}")
    public ResponseEntity<String> getCategoryFields(@PathVariable String facilityId,
                                                    @PathVariable String sectionCode,
                                                    @PathVariable String languageId) throws IOException, InterruptedException {
        String urlTemplate = "%sapi/order/categoryFields/%s/%s/%s";
        String url = String.format(urlTemplate, apiEndpoints.getOrder(), facilityId, sectionCode, languageId);
        log.info("Enter into Order Service: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(httpResponse.body());
        }
        log.info("Order response: {}", httpResponse.body());
        return ResponseEntity.ok(httpResponse.body());
    }

    /**
     * Gets clinical comments.
     *
     * @param sectionCode the section code
     * @param languageId  the language id
     * @return the clinical comments
     * @throws IOException          the io exception
     * @throws InterruptedException the interrupted exception
     */
    @GetMapping("clinicalComments/{sectionCode}/{languageId}")
    public ResponseEntity<String> getClinicalComments(@PathVariable String sectionCode,
                                                    @PathVariable String languageId) throws IOException, InterruptedException {
        String urlTemplate = "%sapi/order/clinicalComments/%s/%s";
        String url = String.format(urlTemplate, apiEndpoints.getOrder(),  sectionCode, languageId);
        log.info("Enter into Order Service: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(httpResponse.body());
        }
        log.info("Order response: {} ", httpResponse.body());
        return ResponseEntity.ok(httpResponse.body());
    }

    /**
     * Gets user ids.
     *
     * @param facilityId         the facility id
     * @param sectionCode        the section code
     * @param applicationVersion the application version
     * @return the user ids
     * @throws IOException          the io exception
     * @throws InterruptedException the interrupted exception
     */
    @GetMapping("UsersList/{facilityId}/{sectionCode}/{applicationVersion}")
    public ResponseEntity<String> getUserIds(@PathVariable String facilityId,
                                             @PathVariable String sectionCode,
                                                      @PathVariable String applicationVersion) throws IOException, InterruptedException {
        String urlTemplate = "%sapi/order/UsersList/%s/%s/%s";
        String url = String.format(urlTemplate, apiEndpoints.getOrder(),  facilityId, sectionCode, applicationVersion);
        log.info("Enter into Order Service: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(httpResponse.body());
        }
        log.info("Order response: {}", httpResponse.body());
        return ResponseEntity.ok(httpResponse.body());
    }

    /**
     * Gets clinicalhistory.
     *
     * @param sectionCode the section code
     * @param languageId  the language id
     * @return the clinicalHistory
     * @throws IOException          the io exception
     * @throws InterruptedException the interrupted exception
     */
    @GetMapping("clinicalHistory/{sectionCode}/{languageId}")
    public ResponseEntity<String> getClinicalHistory(@PathVariable String sectionCode,
                                             @PathVariable String languageId) throws IOException, InterruptedException {
        String urlTemplate = "%sapi/order/clinicalHistory/%s/%s";
        String url = String.format(urlTemplate, apiEndpoints.getOrder(), sectionCode, languageId);
        log.info("Enter into Order Service: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(httpResponse.body());
        }
        log.info("Order response: {}", httpResponse.body());
        return ResponseEntity.ok(httpResponse.body());
    }

    /**
     * Validate order id response entity.
     *
     * @param specimenNo         the specimen no
     * @param languageId         the language id
     * @param applicationVersion the application version
     * @param facilityId         the facility id
     * @param orderId            the order id
     * @param orderTypeCode      the order type code
     * @return the response entity
     * @throws IOException          the io exception
     * @throws InterruptedException the interrupted exception
     */
    @GetMapping("validate-orderId/{facilityId}/{specimenNo}/{languageId}/{applicationVersion}/{orderId}/{orderTypeCode}")
        public ResponseEntity<String> validateOrderId(@PathVariable Long specimenNo,
                                                   @PathVariable String languageId,
                                                   @PathVariable String applicationVersion,
                                                   @PathVariable String facilityId,
                                                   @PathVariable String orderId,
                                                   @PathVariable String orderTypeCode) throws IOException, InterruptedException {
        String url = apiEndpoints.getOrder() + "api/order/validate-orderId/"
            + facilityId + "/"
            + specimenNo + "/"
            + languageId + "/"
            + applicationVersion + "/"
            + orderId + "/"
            + orderTypeCode;
        log.info("Enter into Order Service: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(httpResponse.body());
        }
        log.info("Order response: {}", httpResponse.body());
        return ResponseEntity.ok(httpResponse.body());
    }

    /**
     * Gets referred test codes and group indicators.
     *
     * @param facilityId      the facility id
     * @param sectionCode     the section code
     * @param languageId      the language id
     * @param performSiteCode the perform site code
     * @return the referred test codes and group indicators
     * @throws IOException          the io exception
     * @throws InterruptedException the interrupted exception
     */
    @GetMapping("referredTests/{facilityId}/{sectionCode}/{languageId}/{performSiteCode}")
    public ResponseEntity<String> getReferredTestCodesAndGroupIndicators(@PathVariable String facilityId,
                                               @PathVariable String sectionCode,
                                               @PathVariable String languageId,
                                               @PathVariable String performSiteCode) throws IOException, InterruptedException {
        String urlTemplate = "%sapi/order/referredTests/%s/%s/%s/%s";
        String url = String.format(urlTemplate, apiEndpoints.getOrder(),   facilityId, sectionCode, languageId, performSiteCode);
        log.info("Enter into Order Service: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(httpResponse.body());
        }
        log.info("Order response: {}", httpResponse.body());
        return ResponseEntity.ok(httpResponse.body());
    }

    /**
     * Gets test order comments.
     *
     * @param orderId       the order id
     * @param sectionCode   the section code
     * @param orderLineNum  the order line num
     * @return the test order comments
     * @throws IOException          the io exception
     * @throws InterruptedException the interrupted exception
     */
    @GetMapping("/dept-instructions/{orderId}/{testCode}/{sectionCode}/{orderLineNum}")
    public ResponseEntity<String> getTestOrderComments(@PathVariable String orderId,
                                                                         @PathVariable String testCode,
                                                                         @PathVariable String sectionCode,
                                                                         @PathVariable String orderLineNum) throws IOException, InterruptedException {
        String urlTemplate = "%sapi/order/dept-instructions/%s/%s/%s/%s";
        String url = String.format(urlTemplate, apiEndpoints.getOrder(),   orderId, testCode, sectionCode, orderLineNum);
        log.info("Enter into Order Service: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(httpResponse.body());
        }
        log.info("Order response: {}", httpResponse.body());
        return ResponseEntity.ok(httpResponse.body());
    }

    /**
     * Gets hospital orders.
     *
     * @param orderTypeCode      the order type code
     * @param facilityId         the facility id
     * @param applicationVersion the application version
     * @param sectionCode        the section code
     * @param userId             the user id
     * @param page               the page
     * @param size               the size
     * @param sort               the sort
     * @return the hospital orders
     * @throws IOException          the io exception
     * @throws InterruptedException the interrupted exception
     */
    @GetMapping("/hospitalOrdersList/{orderTypeCode}/{facilityId}/{applicationVersion}/{sectionCode}/{userId}/{performSiteCode}")
    public ResponseEntity<String> getHospitalOrders( @PathVariable String orderTypeCode,
                                                     @PathVariable String facilityId,
                                                     @PathVariable String applicationVersion,
                                                     @PathVariable String sectionCode,
                                                     @PathVariable String userId,
                                                     @PathVariable String performSiteCode,
                                                     @RequestParam(required = false) Integer page,
                                                     @RequestParam(required = false) Integer size,
                                                     @RequestParam(required = false) String sort,
                                                     @RequestParam(required = false) String searchKeyword,
                                                     @RequestParam(required = false) String priorityValue) throws IOException, InterruptedException {
        String queryParams = String.format("?page=%d&size=%d&sort=%s&searchKeyword=%s&priorityValue=%s", page, size, sort, searchKeyword, priorityValue  );
        String urlTemplate = "%sapi/order/hospitalOrdersList/%s/%s/%s/%s/%s/%s%s";

        String url = String.format(urlTemplate, apiEndpoints.getOrder(),   orderTypeCode, facilityId, applicationVersion,sectionCode, userId, performSiteCode, queryParams );
        log.info("Enter into Order Service: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(httpResponse.body());
        }
        log.info("Order response: {}", httpResponse.body());
        return ResponseEntity.ok(httpResponse.body());
    }

    /**
     * Gets test details.
     *
     * @param orderId       the order id
     * @param orderTypeCode the order type code
     * @param sectionCode   the section code
     * @param languageId    the language id
     * @return the test details
     * @throws IOException          the io exception
     * @throws InterruptedException the interrupted exception
     */
    @GetMapping("/testDetails/{orderId}/{orderTypeCode}/{sectionCode}/{languageId}/{facilityId}/{applicationVersion}")
    public ResponseEntity<String> getTestDetails(@PathVariable String orderId,
                                                 @PathVariable String orderTypeCode,
                                                 @PathVariable String sectionCode,
                                                 @PathVariable String languageId,
                                                 @PathVariable String facilityId,
                                                 @PathVariable String applicationVersion) throws IOException, InterruptedException {
        String urlTemplate = "%sapi/order/testDetails/%s/%s/%s/%s/%s/%s";
        String url = String.format(urlTemplate, apiEndpoints.getOrder(), orderId, orderTypeCode, sectionCode, languageId, facilityId, applicationVersion);
        log.info(" Enter into Order Service: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(httpResponse.body());
        }
        log.info("Order response: {}", httpResponse.body());
        return ResponseEntity.ok(httpResponse.body());
    }

    /**
     * Fetches registration details through a hospital order based on the provided parameters.
     *
     * @param facilityId         the ID of the facility (path variable)
     * @param specimenNo         the specimen number (path variable)
     * @param orderId            the order ID (path variable)
     * @param languageId         the language ID (path variable)
     * @param orderTypeCode      the order type code (path variable)
     * @param applicationVersion the application version (path variable)
     * @param sectionCode        the section code
     * @return a response entity containing a map of registration details
     * @throws IOException          the io exception
     * @throws InterruptedException the interrupted exception
     */
    @GetMapping("/hospitalOrdersDetails/{facilityId}/{specimenNo}/{orderId}/{languageId}/{orderTypeCode}/{applicationVersion}/{sectionCode}/{userId}/{ack}")
    public ResponseEntity<Map<String, Object>> fetchRegistrationDetailsThroughHospitalOrder(
        @PathVariable String facilityId, @PathVariable String specimenNo,
        @PathVariable String orderId, @PathVariable String languageId,
        @PathVariable String orderTypeCode, @PathVariable String applicationVersion,
        @PathVariable String sectionCode, @PathVariable String userId, @PathVariable Boolean ack) throws IOException, InterruptedException {

        String hospitalOrdersDetailsUrl =
            apiEndpoints.getOrder() + "api/order/hospitalOrdersDetails/"
                + facilityId + "/"
                + specimenNo + "/"
                + orderId + "/"
                + languageId + "/"
                + orderTypeCode + "/"
                + applicationVersion + "/"
                + sectionCode + "/"
                + userId + "/"
                + ack;

        HttpResponse<String> hospitalOrdersDetailsResponse = apiAdapter.forwardRequest(
            hospitalOrdersDetailsUrl, "GET", null, Map.of());

        if (hospitalOrdersDetailsResponse.statusCode() != HttpStatus.OK.value()) {
            log.error("Error from Order Service: {}", hospitalOrdersDetailsResponse.body());

            // Parse response body correctly
            Map<String, Object> errorResponse = objectMapper.readValue(
                hospitalOrdersDetailsResponse.body(), new TypeReference<>() {
                });
            String errorMessage = (String) errorResponse.get("message");

            // Construct proper response
            Map<String, Object> response = new HashMap<>();
            response.put("ErrorCode", hospitalOrdersDetailsResponse.statusCode());
            response.put("ErrorMessage", errorMessage);

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        // Parse the successful response
        Map<String, Object> hospitalOrdersDetailsMap = objectMapper.readValue(
            hospitalOrdersDetailsResponse.body(), new TypeReference<>() {
            });
        log.info("Order response {}", hospitalOrdersDetailsMap);
        return ResponseEntity.ok(hospitalOrdersDetailsMap);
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
     * @throws IOException          the io exception
     * @throws InterruptedException the interrupted exception
     */
    @GetMapping("/searchOrders")
    public ResponseEntity<Map<String, Object>> searchOrders(@RequestParam(required = false) String patientId,
                                                            @RequestParam(required = false) String doctorName,
                                                            @RequestParam(required = false) String priority,
                                                            @RequestParam(required = false) String specimenNumber,
                                                            @RequestParam int page,
                                                            @RequestParam int size) throws IOException, InterruptedException {
        String urlTemplate = "%sapi/order/search?patientId=%s&doctorName=%s&priority=%s&specimenNumber=%s&page=%d&size=%d";
        String url = String.format(urlTemplate,
                apiEndpoints.getOrder(),
                patientId != null ? patientId : "",
                doctorName != null ? doctorName : "",
                priority != null ? priority : "",
                specimenNumber != null ? specimenNumber : "",
                page,
                size);

        log.info("Forwarding request to Order Service URL: {}", url);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if(httpResponse.statusCode() != HttpStatus.OK.value()){
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new HashMap<>() {{
                    put("ErrorCode", httpResponse.statusCode());
                    put("ErrorMessage", httpResponse.body());
                }});
        }
        Map<String, Object> searchOrders = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        log.info("Order Service response: {}", searchOrders);
        return ResponseEntity.ok(searchOrders);
    }

    @GetMapping("/processRequestComment")
    public ResponseEntity<String> processRequestCommentGateway(@RequestParam String requestCommentCode,
                                                               @RequestParam String sectionCode,
                                                               @RequestParam String languageId) throws IOException, InterruptedException {
        String urlTemplate = "%sapi/order/processcomment?requestCommentCode=%s&sectionCode=%s&languageId=%s";
        String url = String.format(urlTemplate, apiEndpoints.getOrder(), requestCommentCode, sectionCode, languageId);
        log.info("Forwarding to Order Service for request comment processing: {}", url);

        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(httpResponse.body());
        }

        log.info("Order service response for request comment: {}", httpResponse.body());
        return ResponseEntity.ok(httpResponse.body());
    }

    @GetMapping("/processClinicalDesc")
    public ResponseEntity<String> processClinicalDescGateway(@RequestParam String clinicalTextCode,
                                                             @RequestParam String sectionCode,
                                                             @RequestParam String languageId) throws IOException, InterruptedException {
        String urlTemplate = "%sapi/order/processClinicalDesc?clinicalTextCode=%s&sectionCode=%s&languageId=%s";
        String url = String.format(urlTemplate, apiEndpoints.getOrder(), clinicalTextCode, sectionCode, languageId);
        log.info("Forwarding to Order Service for clinical description processing: {}", url);

        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(httpResponse.body());
        }

        log.info("Order service response for clinical description: {}", httpResponse.body());
        return ResponseEntity.ok(httpResponse.body());
    }

    @GetMapping("/process-order")
    public ResponseEntity<String> processOrderGateway(
        @RequestParam String orderId,
        @RequestParam String testCode,
        @RequestParam String orderTestYn,
        @RequestParam String specimenNo,
        @RequestParam String patientId,
        @RequestParam String ndSectionCode,
        @RequestParam Integer orderLineNo,
        @RequestParam String orderTypeCode
    ) throws IOException, InterruptedException {
        String urlTemplate = "%sapi/order/process?orderId=%s&testCode=%s&orderTestYn=%s&specimenNo=%s&patientId=%s&ndSectionCode=%s&orderLineNo=%d&orderTypeCode=%s";
        String url = String.format(urlTemplate, apiEndpoints.getOrder(), orderId, testCode, orderTestYn, specimenNo, patientId, ndSectionCode, orderLineNo, orderTypeCode);
        log.info("Forwarding to Order Service: {}", url);

        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());

        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            log.error("Error response from Order Service: {}", httpResponse.body());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(httpResponse.body());
        }

        log.info("Order Service response: {}", httpResponse.body());
        return ResponseEntity.ok(httpResponse.body());
    }

    @GetMapping("/check-specimenNo/{specimenNo}/{facilityId}/{languageId}")
    public ResponseEntity<String> checkSpecimenStatusGateway(@PathVariable Long specimenNo,
                                                             @PathVariable String facilityId,
                                                             @PathVariable String languageId) throws IOException, InterruptedException {
        String urlTemplate = "%sapi/order/check-status?specimenNo=%s&facilityId=%s&languageId=%s";
        String url = String.format(urlTemplate, apiEndpoints.getOrder(), specimenNo, facilityId, languageId);
        log.info("Forwarding to Order Service to check specimen status: {}", url);

        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());

        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(httpResponse.body());
        }

        log.info("Order service response for check status: {}", httpResponse.body());
        return ResponseEntity.ok(httpResponse.body());
    }

    @PostMapping("/validate-comment-code")
    public ResponseEntity<Map<String, Object>> gettingErrorCode(
            @RequestParam("orderId") String orderId,
            @RequestBody List<Map<String, Object>> orderClinicalComments,
            @RequestParam("sectionCode") String sectionCode,
            @RequestParam("languageId") String languageId) throws IOException, InterruptedException {

        String urlTemplate = "%sapi/order/validate-comment-code?orderId=%s&sectionCode=%s&languageId=%s";
        String url = String.format(urlTemplate, apiEndpoints.getOrder(), orderId, sectionCode, languageId);
        ObjectMapper objectMapper = new ObjectMapper();
        log.info("Forwarding request to Order Service: {}", url);

        // Ensure correct HTTP method - Use POST instead of GET since we are sending a body
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "POST", orderClinicalComments, Map.of());

        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            Map<String, Object> errorResponse = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }

        // Convert response JSON string to Map
        Map<String, Object> response = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});

        log.info("Order service response: {}", response);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/validate-clinical-text-code")
    public ResponseEntity<Map<String, Object>> gettingErrorCodeForDuplicationCode(
        @RequestParam("orderId") String orderId,
        @RequestBody List<Map<String, Object>> orderClinicalComments,
        @RequestParam("sectionCode") String sectionCode,
        @RequestParam("languageId") String languageId) throws IOException, InterruptedException {

        UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(
                apiEndpoints.getOrder())
            .pathSegment("api", "order", "validate-clinical-text-code")
            .queryParam("orderId", orderId)
            .queryParam("sectionCode", sectionCode)
            .queryParam("languageId", languageId);

        String url = uriBuilder.toUriString();

        ObjectMapper objectMapper = new ObjectMapper();

        log.info("Forwarding request to Order Service: {}", url);

        // Forward request using POST method
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "POST",
            orderClinicalComments, Map.of());

        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            Map<String, Object> errorResponse = objectMapper.readValue(httpResponse.body(),
                new TypeReference<>() {
                });
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }

        // Convert response JSON string to Map
        Map<String, Object> response = objectMapper.readValue(httpResponse.body(),
            new TypeReference<>() {
            });

        log.info("Order service response: {}", response);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/validate-interval-test")
    public ResponseEntity<Map<String, Object>> validateIntervalTestCode(@RequestParam("testCode") String testCode,
                                                           @RequestParam("orderId") String orderId,
                                                           @RequestParam("orderTypeCode") String orderTypeCode,
                                                           @RequestParam("languageId") String languageId) throws IOException, InterruptedException {
        String url = UriComponentsBuilder.fromHttpUrl(apiEndpoints.getOrder())
                .path("/api/order/validate-interval-test")
                .queryParam("testCode", testCode)
                .queryParam("orderId", orderId)
                .queryParam("orderTypeCode", orderTypeCode)
                .queryParam("languageId", languageId)
                .toUriString();
        log.info("Forwarding to Order Service for validate-interval-test: {}", url);

        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(url, "GET", null, Map.of());
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", httpResponse.body()));
        }

        log.info("Order service response for validate-interval-test: {}", httpResponse.body());
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> responseMap = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {
        });

        return ResponseEntity.ok(responseMap);
    }

    @PostMapping("/whenListChanged")
    public ResponseEntity<Map<String, Object>> whenListChanged(@RequestBody Map<String, String> requestBody) throws IOException, InterruptedException {
        String uriBuilder = UriComponentsBuilder.fromUriString(apiEndpoints.getOrder())
                .pathSegment("api", "order", "whenListChanged")
                .toUriString();

        String request = objectMapper.writeValueAsString(requestBody);
        Map<String, String> headers = Map.of("Content-Type", "application/json");
        log.info("Forwarding whenListChanged request to order service: {}", uriBuilder);
        HttpResponse<String> httpResponse = apiAdapter.forwardRequest(uriBuilder, "POST", request, headers);
        if (httpResponse.statusCode() != HttpStatus.OK.value()) {
            Map<String, String> exceptionMessage = getExceptionMessage(httpResponse.body());
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("ErrorCode", HttpStatus.NOT_FOUND.value());
            errorResponse.put("ErrorMessage", exceptionMessage.get(ErrorKeyWord.ERROR_MESSAGE));
            log.error("Returning error response: {}", errorResponse);
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(errorResponse);
        }

        log.info("Order service response: {}", httpResponse.body());
        ObjectMapper objectMapper = new ObjectMapper();
        Map<String, Object> response = objectMapper.readValue(httpResponse.body(), new TypeReference<>() {});
        return ResponseEntity.ok(response);
    }


}
