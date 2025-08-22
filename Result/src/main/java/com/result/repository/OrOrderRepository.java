package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.result.model.OrOrder;

import jakarta.transaction.Transactional;

public interface OrOrderRepository extends JpaRepository<OrOrder, String> {

	@Query("SELECT o.orderStatus, o.contOrderInd, o.parentOrderId FROM OrOrder o WHERE o.orderId = :orderId AND o.orderTypeCode = :orderTypeCode")
	Object[] findOrderStatusAndDetails(@Param("orderId") String orderId, @Param("orderTypeCode") String orderTypeCode);

	@Modifying
	@Transactional
	@Query("UPDATE OrOrder o SET o.orderStatus = :ordStatusCode, o.resultStatus = :ordLineStatusCode, o.modifiedById = :user, o.modifiedDate = CURRENT_TIMESTAMP WHERE o.orderId = :orderId AND o.orderTypeCode = :orderTypeCode")
	int updateOrderStatus(@Param("orderId") String orderId, @Param("orderTypeCode") String orderTypeCode,
			@Param("ordStatusCode") String ordStatusCode, @Param("ordLineStatusCode") String ordLineStatusCode,
			@Param("user") String user);

	@Modifying
	@Transactional
	@Query(value = """
			    UPDATE OR_ORDER
			    SET ORDER_STATUS = :orderStatusCode,
			        result_status = :orderLineStatusCode,
			        can_reason = CASE WHEN :orderStatusType = '96' THEN :cancelReason ELSE NULL END,
			        modified_by_id = :user,
			        modified_date = SYSDATE
			    WHERE ORDER_ID = :parentOrderId
			      AND ORDER_TYPE_CODE = :orderTypeCode
			""", nativeQuery = true)
	void updateOrderWithReason(@Param("parentOrderId") String parentOrderId,
			@Param("orderTypeCode") String orderTypeCode, @Param("orderStatusCode") String orderStatusCode,
			@Param("orderLineStatusCode") String orderLineStatusCode, @Param("orderStatusType") String orderStatusType,
			@Param("cancelReason") String cancelReason, @Param("user") String user);

	@Query("SELECT o.ordPractId FROM OrOrder o WHERE o.orderId = :orderId AND o.orderTypeCode = :orderTypeCode and o.orderingFacilityId=:orderingFacilityId")
	String findOrdPractId(String orderId, String orderTypeCode, String orderingFacilityId);

	@Query(value = """
			    SELECT ORDER_CATEGORY, ORD_DATE_TIME, PRIORITY, ORD_AUTH_REQD_YN, ORD_APPR_REQD_YN,
			           CONT_ORDER_IND, PARENT_ORDER_ID, ORDER_SET_ID, ORD_COSIGN_REQD_YN, ORDERING_FACILITY_ID
			    FROM OR_ORDER
			    WHERE ORDER_ID = :orderId
			    AND ORDER_TYPE_CODE = :orderType
			""", nativeQuery = true)
	Object[] findOrderDetails(@Param("orderId") String orderId, @Param("orderType") String orderType);

	@Query(value = "SELECT * FROM OR_ORDER WHERE PATIENT_ID = :patientId AND ORDER_ID = :orderId AND ORDERING_FACILITY_ID = :facilityId", nativeQuery = true)
	OrOrder findByPatientIdAndOrderIdAndFacilityId(@Param("patientId") String patientId, @Param("orderId") String orderId, @Param("facilityId") String facilityId);

}
