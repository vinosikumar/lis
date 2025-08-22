package com.order.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.order.client.ApiService;
import com.order.config.ApiEndpoints;
import com.order.constant.Variables;
import com.order.dto.OrderHistoryDTO;
import com.order.dto.ValidationContext;
import com.order.exception.BusinessException;
import com.order.exception.ErrorCodes;
import com.order.model.OrderHistoryEntity;
import com.order.repository.OrderHistoryRepository;
import com.order.repository.RlRequestHeaderRepository;
import com.order.repository.SmMessageViewRepository;
import com.order.service.OrOrderLineLbService;
import com.order.service.OrderHistoryService;
import com.order.service.OrderLineHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.util.*;

/**
 * Service implementation for managing order history records.
 * This service provides methods for retrieving, saving, and managing
 * order history data.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderHistoryServiceImpl implements OrderHistoryService {

    private final OrderHistoryRepository orderHistoryRepository;
    private final OrderLineHistoryService orderLineHistoryService;
    private final OrOrderLineLbService orOrderLineLbService;
    @Lazy
    @Autowired
    private OrderServiceImpl orderService;
    private final ApiService apiService;
    private final ApiEndpoints apiEndpoints;
    private final ObjectMapper objectMapper;
    private final SmMessageViewRepository smMessageViewRepository;
    private final RlRequestHeaderRepository rlRequestHeaderRepository;

    /**
     * Retrieves all order history records.
     * This method fetches all order history entities from the repository and
     * converts them to DTOs for external use.
     *
     * @return A list of OrderHistoryDTO objects representing all order history records.
     */
    @Override
    public List<OrderHistoryDTO> getAllOrderHistories() {
        List<OrderHistoryEntity> entities = orderHistoryRepository.findAll();
        List<OrderHistoryDTO> dtos = new ArrayList<>();
        try {
            for (OrderHistoryEntity entity : entities) {
                OrderHistoryDTO dto = new OrderHistoryDTO();
                BeanUtils.copyProperties(dto, entity);
                dtos.add(dto);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return dtos;
    }

    /**
     * Retrieves a specific order history record by order ID.
     * This method fetches an order history entity by its ID and converts it
     * to a DTO for external use.
     *
     * @param orderId The ID of the order history record to retrieve.
     * @return An OrderHistoryDTO object representing the order history record, or null if not found.
     */
    @Override
    public OrderHistoryDTO getOrderHistoryById(String orderId) {
        OrderHistoryEntity entity = orderHistoryRepository.findById(orderId).orElse(null);
        OrderHistoryDTO dto = new OrderHistoryDTO();
        try {
            if (entity != null) {
                BeanUtils.copyProperties(dto, entity);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return dto;
    }

    /**
     * Saves a new order history record.
     * This method converts the provided DTO to an entity and saves it to the repository.
     *
     * @param orderHistoryDTO The DTO containing the order history data to save.
     */
    @Override
    public void saveOrderHistory(OrderHistoryDTO orderHistoryDTO) {
        if(orderHistoryDTO==null){
            throw new IllegalArgumentException("orderHistoryDTO cannot be null ");
        }
        OrderHistoryEntity entity = new OrderHistoryEntity();
        try {
            BeanUtils.copyProperties(entity, orderHistoryDTO);
            orderHistoryRepository.save(entity);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Retrieves the order history for a given order based on multiple parameters.
     * <p>
     * This method calls the repository to fetch the order history based on the provided order ID, type, application version,
     * and other parameters like L1, L2, L3, L4, and flags for mirror and registration possibilities.
     * </p>
     * Referred Procedure - GET_ORDER_DETAILS
     *
     * @param mirrorNdRegPossBeforeCollYn flag indicating whether mirror and registration are possible before collection
     * @param mirrorNdRegPossBeforeDispYn flag indicating whether mirror and registration are possible before dispensing
     * @return the order history entity for the specified order
     */

    @Override
    public OrderHistoryEntity findOrderHistory(String orderId, String orderTypeCode, String applicationVersion, String l1, String l2, String l3, String l4, String mirrorNdRegPossBeforeCollYn, String mirrorNdRegPossBeforeDispYn) {
        return orderHistoryRepository.findOrderHistory(orderId, orderTypeCode, applicationVersion, l1, l2, l3, l4, "Y", "Y");
    }

    /**
     * For acknowledgment scenarios, Retrieves the order history for a given order based on multiple parameters.
     * <p>
     * This method calls the repository to fetch the order history based on the provided order ID, type, application version,
     * and flags for mirror and registration possibilities.
     *
     * @param mirrorNdRegPossBeforeCollYn flag indicating whether mirror and registration are possible before collection
     * @param mirrorNdRegPossBeforeDispYn flag indicating whether mirror and registration are possible before dispensing
     * @return the order history entity for the specified order
     */
    @Override
    public OrderHistoryEntity findOrderHistoryAck(String orderId, String orderTypeCode, String applicationVersion, String mirrorNdRegPossBeforeCollYn, String mirrorNdRegPossBeforeDispYn) {
        return orderHistoryRepository.findOrderHistoryAck(orderId, orderTypeCode, applicationVersion, "Y", "Y");
    }

    /**
     * Validates an item order based on various parameters and retrieves related order details.
     * WHEN-VALIDATE-ITEM - > HEADERBLK - > ORDER_ID
     *
     * @param orderId            The unique identifier of the order.
     * @param facilityId         The identifier of the facility associated with the order.
     * @param specimenNo         The specimen number associated with the order.
     * @param languageId         The language identifier for localized responses.
     * @param sectionCode        The section code where the order is being processed.
     * @param applicationVersion The version of the application making the request.
     * @param userId             The identifier of the user making the request.
     * @param ack                Acknowledgment flag for processing order existence.
     * @return A map containing order validation results, patient details, facility information, and other related data.
     * @throws IOException        If an error occurs during API communication.
     * @throws InterruptedException If the thread is interrupted while waiting for a response.
     */
    @Override
    public Map<String, Object> whenValidateItemOrderId(String orderId, String facilityId, Long specimenNo, String languageId,
                                                       String sectionCode, String applicationVersion, String userId, Boolean ack, String workStationNo) throws IOException, InterruptedException {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> alert = createInitialAlert();
        String previousSpecimen = null;
        String calculatedAge = null;
        ValidationContext context = new ValidationContext();
        context.setOrderId(orderId);

        if (orderId != null) {
            HttpResponse<String> response = apiService.makeApiCallForGet(
                    UriComponentsBuilder.fromHttpUrl(apiEndpoints.getFacility())
                            .path("api/facility/{facilityId}")
                            .buildAndExpand(facilityId)
                            .toUriString()
            );
            Map<String, Object> paramForFacilityMap = objectMapper.readValue(response.body(), Map.class);

            Optional<String> orderIdOptional = orderHistoryRepository.getOrderIdByPassingFacility(facilityId, specimenNo.toString());
            context.setOrderId(orderIdOptional.get());

            Map<String, Object> checkAndChangeDepartment = orderService.checkAndChangeDepartment(specimenNo);
            context.setOrderTypeCode(checkAndChangeDepartment.get("orderTypeCode").toString());

            Map<String, Object> orderDetailMap = orderService.getOrderDetails(
                    paramForFacilityMap, specimenNo, context.getOrderId(), languageId,
                    context.getOrderTypeCode(), applicationVersion, context.getOrderExistsYn()
            );

            context.setPatientId((String) orderDetailMap.get("patientId"));
            context.setConsultantCode((String) orderDetailMap.get("consultantCode"));
            context.setEpisodeNumber((String) orderDetailMap.get("episodeNo"));
            context.setOrderedFacilityId((String) orderDetailMap.get("orderingFacilityId"));
            context.setPerformSiteCode((String) orderDetailMap.get("performSiteCode"));
            context.setPatientClass((String) orderDetailMap.get("patientClass"));
            context.setVStartDateTime((LocalDateTime) orderDetailMap.get("startDateTime"));
            context.setOrderStatus((String) orderDetailMap.get("orderStatus"));
            context.setOrderExistsYn((String) orderDetailMap.get("orderExistsYn"));
        }

        validateOrderExistence(context, languageId, alert);
        validateOrderStatus(context, languageId, alert);
        alert = processGttOrder(context.getOrderId(), context.getOrderTypeCode(), specimenNo, facilityId, alert, languageId);

        String patientDetailUrl = UriComponentsBuilder.fromHttpUrl(apiEndpoints.getPatient())
                .path("api/patient/patient-details/{patientId}/{patientClass}/{orderId}/{facilityId}/{consultantCode}/{languageId}")
                .buildAndExpand(context.getPatientId(), context.getPatientClass(), context.getOrderId(), facilityId, context.getConsultantCode(), languageId)
                .toUriString();

        HttpResponse<String> patientDetailResponse = apiService.makeApiCallForGet(patientDetailUrl);
        Map patientDetailMap = objectMapper.readValue(patientDetailResponse.body(), Map.class);

        context.setEpisodeType(Optional.ofNullable(patientDetailMap.get("episodeTypeShort"))
                .map(Object::toString)
                .orElse(null));

        Map<String, Object> servicePatientId = orderService.getPatientId(
                context.getEpisodeType(), context.getEpisodeNumber(), context.getPatientId(),
                facilityId, languageId
        );
        context.setPatientId((String) servicePatientId.get("patientId"));

        orderService.validateEpisodeNo(
                context.getOrderId(), context.getPatientClass(),
                Long.valueOf(context.getEpisodeNumber()),
                facilityId, context.getPatientId(), languageId, workStationNo
        );

        String patientDetail = UriComponentsBuilder.fromHttpUrl(apiEndpoints.getPatient())
                .path("api/patient/patient-details/{patientId}/{patientClass}/{orderId}/{facilityId}/{consultantCode}/{languageId}")
                .buildAndExpand(context.getPatientId(), context.getPatientClass(), context.getOrderId(), facilityId, context.getConsultantCode(), languageId)
                .toUriString();

        HttpResponse<String> patientDetailResponse1 = apiService.makeApiCallForGet(patientDetail);
        Map<String, Object> patientMap = objectMapper.readValue(patientDetailResponse1.body(), Map.class);
        Date patientDob = (Date) patientMap.get("PatientDOB");

        previousSpecimen = orderService.checkPreviousSpecimen(
                context.getPatientId(), String.valueOf(specimenNo), facilityId, "B"
        );

        calculatedAge = calculateAndDisplayAge(patientDob);

        String facilityApiCall = UriComponentsBuilder.fromHttpUrl(apiEndpoints.getFacility())
                .path("api/facility/facility-name/{facilityId}")
                .buildAndExpand(facilityId)
                .toUriString();

        HttpResponse<String> facilityResponse = apiService.makeApiCallForGet(facilityApiCall);
        String facilityName = facilityId != null ? facilityResponse.body() : null;

        processPerformSiteDetails(context, facilityId, sectionCode, userId, languageId);

        String orderDate = context.getOrderId() != null
                ? orderHistoryRepository.findFormattedOrderDate(context.getOrderId(), context.getOrderTypeCode())
                : null;

        String assignTo = rlRequestHeaderRepository.findAssignedTo(
                String.valueOf(specimenNo), facilityId
        );

        if (assignTo.equals("Y")) {
            userId = rlRequestHeaderRepository.findAssignedUser(
                    facilityId, sectionCode, String.valueOf(specimenNo), context.getOrderId()
            );
            assignTo = userId;
        }
        result.put("alert",alert);
        return result;
    }

    /**
     * Validates the existence of an order based on the given context and applies business rules accordingly.
     *
     * <p>This method checks the order existence flag and throws a {@link BusinessException} if the order is
     * canceled ("C") or rejected ("R"). If the order does not exist ("N"), it verifies whether the order is
     * registered and throws an exception if an error occurs. Additionally, it ensures that the order's start
     * date is not set too far in the future.</p>
     *
     * @param context    The validation context containing order-related details.
     * @param languageId The language identifier used to fetch localized error messages.
     * @param alert      A map to store alert-related data, though it is not updated in this method.
     * @throws BusinessException If the order is canceled, rejected, unregistered, or has an invalid start date.
     */
     void validateOrderExistence(ValidationContext context, String languageId, Map<String, Object> alert) {
        if (context.getOrderExistsYn().equals(Variables.VAR_C)) {
            throw new BusinessException(
                    ErrorCodes.ERROR_RL7039,
                    ErrorCodes.ERROR_RL7039 + "- " +
                            smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7039, languageId)
            );
        } else if (context.getOrderExistsYn().equals(Variables.VAR_N)) {
            String lErrorText = orderService.orderRegisteredYn(
                    context.getOrderedFacilityId(), context.getOrderId(), context.getOrderTypeCode(), 1, null, null
            );

            if (lErrorText != null) {
                throw new BusinessException(
                        lErrorText,
                        lErrorText + "- " +
                                smMessageViewRepository.getErrorMessage(lErrorText, languageId)
                );
            }
        } else if (context.getOrderExistsYn().equals(Variables.VAR_R)) {
            throw new BusinessException(
                    ErrorCodes.ERROR_RL7083,
                    ErrorCodes.ERROR_RL7083 + "- " +
                            smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7083, languageId)
            );
        } else if (context.getVStartDateTime() != null &&
                context.getVStartDateTime().isAfter(LocalDate.now().plusDays(1).atStartOfDay())) {
        	log.info("StartDate : {}, Twommorow Date : {}", context.getVStartDateTime(),
                    LocalDate.now().plusDays(1).atStartOfDay());
            throw new BusinessException(
                    ErrorCodes.ERROR_RL7041,
                    ErrorCodes.ERROR_RL7041 + "- " +
                            smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7041, languageId)
            );
        }
    }

    /**
     * Validates the order status and updates the alert map or throws exceptions based on the validation result.
     *
     * <p>This method checks if the order status is valid. If it is invalid, a {@link BusinessException} is thrown.
     * It then retrieves the order type and applies further validation rules, updating the alert map or
     * throwing an exception depending on the retrieved order type.</p>
     *
     * @param context    The validation context containing the order status.
     * @param languageId The language identifier used to fetch localized error messages.
     * @param alert      A map to store alert-related data, updated if necessary.
     * @throws BusinessException If the order status is invalid or matches certain predefined conditions.
     */
    private void validateOrderStatus(ValidationContext context, String languageId, Map<String, Object> alert) {
        String vOrderStatusType = null;
        String vValidYn = orderService.checkOrderStatusType(context.getOrderStatus());

        if (vValidYn.equals(Variables.VAR_N)) {
            throw new BusinessException(
                    ErrorCodes.ERROR_RL3244,
                    ErrorCodes.ERROR_RL3244 + "- " +
                            smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3244, languageId)
            );
        }

        String vType = orderService.getOrderCodesHdr(vOrderStatusType);

        if (vType.equals(Variables.VAR_X)) {
            alert.put(Variables.VAR_ALERT, true);
            alert.put(Variables.VAR_MESSAGE, smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7161, languageId));
        } else if (vType.equals(Variables.VAR_R)) {
            throw new BusinessException(
                    ErrorCodes.ERROR_RL7042,
                    ErrorCodes.ERROR_RL7042 + "- " +
                            smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7042, languageId)
            );
        } else if (vType.equals(Variables.VAR_C)) {
            throw new BusinessException(
                    ErrorCodes.ERROR_RL3245,
                    ErrorCodes.ERROR_RL3245 + "- " +
                            smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL3245, languageId)
            );
        }
    }

    /**
     * Processes a GTT order by checking its validity and updating the alert map accordingly.
     *
     * <p>This method verifies if a GTT order exists for the given order type, specimen number,
     * and facility. If the order validation status (`vStat`) is {@code "Y"}, an alert is triggered
     * with an appropriate error message.</p>
     *
     * @param orderId       The unique identifier of the order.
     * @param orderTypeCode The code representing the type of order.
     * @param specimenNo    The specimen number associated with the order.
     * @param facilityId    The unique identifier of the facility.
     * @param alert         A map that stores alert-related data, updated when an error is detected.
     * @param languageId    The language identifier for retrieving error messages.
     */
    private Map<String,Object> processGttOrder(

            String orderId,
            String orderTypeCode,
            Long specimenNo,
            String facilityId,
            Map<String, Object> alert,
            String languageId
    ) {
        if (orderId != null) {
            Map<String, String> checkGttOrder = orderService.checkGttOrder(
                    orderTypeCode, specimenNo, orderId, facilityId
            );
            String vStat = checkGttOrder.get("vStat");
            String lErrorText = checkGttOrder.get("errorText");

            if (vStat.equals(Variables.VAR_Y)) {
                if (lErrorText.contains("|")) {
                    alert.put(Variables.VAR_ALERT, true);
                    alert.put(Variables.VAR_MESSAGE, smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7117, languageId));
                } else {
                    alert.put(Variables.VAR_ALERT, true);
                    alert.put(Variables.VAR_MESSAGE, smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL7118, languageId));
                }
            }
        }
        return alert;
    }

    /**
     * Processes the site details for a given facility and performs validation based on the site status.
     *
     * <p>This method retrieves the location access type for the given facility and constructs an API URL
     * to fetch perform site details. It then processes the response and throws a {@link BusinessException}
     * if the validation status (`vStat`) is not valid.</p>
     *
     * @param context     The validation context containing perform site details.
     * @param facilityId  The unique identifier of the facility.
     * @param sectionCode The code representing the section within the facility.
     * @param userId      The ID of the user making the request.
     * @param languageId  The language identifier for error messages.
     * @throws IOException          If an I/O exception occurs during API call processing.
     * @throws InterruptedException If the thread is interrupted while waiting for the response.
     * @throws BusinessException    If the perform site validation fails with an error status.
     */
    private void processPerformSiteDetails(
            ValidationContext context,
            String facilityId,
            String sectionCode,
            String userId,
            String languageId
    ) throws IOException, InterruptedException {
        if (context.getPerformSiteCode() != null) {
            String locationAccessType = orderService.getLocationAccessType(
                    facilityId, sectionCode, userId
            );

            String apiUrl = UriComponentsBuilder.fromHttpUrl(apiEndpoints.getFacility())
                    .path("api/facility/{facilityId}/{languageId}/{sectionCode}/{performSiteCode}/{locationAccessType}/{userId}")
                    .buildAndExpand(facilityId, languageId, sectionCode, context.getPerformSiteCode(), locationAccessType, userId)
                    .toUriString();

            HttpResponse<String> httpResponse = apiService.makeApiCallForGet(apiUrl);
            Map<String, Object> getPerformSiteDescription = objectMapper.readValue(httpResponse.body(), Map.class);
            String vStat = (String) getPerformSiteDescription.get("vStat");
            String performSiteDescription = (String) getPerformSiteDescription.get("performSiteDescription");

            if (vStat.equals(Variables.VAR_N)) {
                throw new BusinessException(
                        ErrorCodes.ERROR_RL6028,
                        ErrorCodes.ERROR_RL6028 + "- " +
                                smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL6028, languageId)
                );
            } else if (vStat.equals(Variables.VAR_S)) {
                throw new BusinessException(
                        ErrorCodes.ERROR_RL6029,
                        ErrorCodes.ERROR_RL6029 + "- " +
                                smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL6029, languageId)
                );
            } else if (vStat.equals(Variables.VAR_Z)) {
                throw new BusinessException(
                        ErrorCodes.ERROR_RL6033,
                        ErrorCodes.ERROR_RL6033 + "- " +
                                smMessageViewRepository.getErrorMessage(ErrorCodes.ERROR_RL6033, languageId)
                );
            }
        }
    }

    /**
     * Creates and returns an initial alert map with a default alert status.
     *
     * @return A map containing the initial alert status set to {@code false}.
     */
    private Map<String, Object> createInitialAlert() {
        Map<String, Object> alert = new HashMap<>();
        alert.put(Variables.VAR_ALERT, false);
        return alert;
    }

    /**
     * Calculates and returns the age based on the given date of birth.
     * <p>
     * The method computes the difference between the given date of birth and the current date,
     * returning the age in the format "X Years Y Months Z Days". If the input date is null or in the future,
     * a warning is logged, and an "Invalid Date of Birth" message is returned.
     * </p>
     *
     * @param dateOfBirth the date of birth of the individual
     * @return a string representing the calculated age in the format "XY YM ZD",
     * or "Invalid Date of Birth" if the input is null or in the future
     */
    public String calculateAndDisplayAge(Date dateOfBirth) {
        if (dateOfBirth == null) {
            log.warn("Date of birth is null, cannot calculate age.");
            return "Invalid Date of Birth";
        }
        log.info("Calculating age for date of birth: {}", dateOfBirth);

        LocalDate localDateOfBirth = dateOfBirth.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate today = LocalDate.now();

        if (localDateOfBirth.isAfter(today)) {
            log.warn("Date of birth {} is in the future, invalid input.", dateOfBirth);
            return "Invalid Date of Birth";
        }

        Period period = Period.between(localDateOfBirth, today);
        int years = period.getYears();
        int months = period.getMonths();
        int days = period.getDays();

        if (years == 0 && months == 0) {
            long totalDays = today.toEpochDay() - localDateOfBirth.toEpochDay();
            days = (int) totalDays;
        }

        String age = years + "Y " + months + "M " + days + "D";
        log.info("Calculated age: {}", age);
        return age;

    }
}
