package com.result.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.result.dto.OrderLineLbDTO;
import com.result.model.OrOrderLine;
import com.result.model.compositekeys.OrderLineId;

import jakarta.transaction.Transactional;

/**
 * The interface Or order line repository.
 */
public interface OrOrderLineRepository extends JpaRepository<OrOrderLine, OrderLineId> {

    /**
     * Gets order line values.
     *
     * @param orderTypeCode    the order type code
     * @param orderCatalogCode the order catalog code
     * @param orderId          the order id
     * @return the order line values
     */
    @Query(value = "SELECT ORDER_LINE_STATUS, accession_num, cont_order_ind, parent_order_id " +
            "   FROM OR_ORDER_LINE " +
            "   WHERE ORDER_ID = :orderId " +
            "   AND ORDER_TYPE_CODE = :orderTypeCode " +
            "   AND ORDER_CATALOG_CODE = :orderCatalogCode" +
            "   AND ORDER_LINE_STATUS NOT IN (SELECT ORDER_STATUS_CODE FROM OR_ORDER_STATUS_CODE " +
            "   WHERE ORDER_STATUS_TYPE IN ('93','96','99'))", nativeQuery = true)
    OrOrderLine getOrderLineValues(@Param("orderTypeCode")String orderTypeCode,
                                   @Param("orderCatalogCode")String orderCatalogCode,
                                   @Param("orderId") String orderId);

    /**
     * Update order line.
     *
     * @param vSpecimenNo    the v specimen no
     * @param mordStatus     the mord status
     * @param vOrderId       the v order id
     * @param vOrderTypeCode the v order type code
     * @param vOrderCatalog  the v order catalog
     */
    @Modifying
    @Transactional
    @Query(value = """
            UPDATE OR_ORDER_LINE
            SET 
                accession_num = TO_CHAR(:vSpecimenNo),
                ORDER_LINE_STATUS = :mordStatus,
                result_line_status = :mordStatus,
                modified_by_id = :userId,
                modified_date = :modifiedDate
            WHERE 
                ORDER_ID = :vOrderId
                AND ORDER_TYPE_CODE = :vOrderTypeCode
                AND ORDER_CATALOG_CODE = :vOrderCatalog
                AND ORDER_LINE_STATUS NOT IN (
                    SELECT ORDER_STATUS_CODE 
                    FROM OR_ORDER_STATUS_CODE
                    WHERE ORDER_STATUS_TYPE IN ('93', '96', '99')
                )
            """, nativeQuery = true)
    void updateOrderLine(
            @Param("vSpecimenNo") String vSpecimenNo,
            @Param("mordStatus") String mordStatus,
            @Param("vOrderId") String vOrderId,
            @Param("vOrderTypeCode") String vOrderTypeCode,
            @Param("vOrderCatalog") String vOrderCatalog,
            @Param("userId") String userId,
            @Param("modifiedDate") LocalDateTime modifiedDate
    );

    /**
     * Update order line status.
     *
     * @param mordStatus     the mord status
     * @param vOrderId       the v order id
     * @param vOrderTypeCode the v order type code
     * @param vOrderCatalog  the v order catalog
     */
    @Modifying
    @Transactional
    @Query(value = """
            UPDATE OR_ORDER_LINE
            SET 
                ORDER_LINE_STATUS = :mordStatus,
                result_line_status = :mordStatus,
                modified_by_id = :userId,
                modified_date = :modifiedDate
            WHERE 
                ORDER_ID = :vOrderId
                AND ORDER_TYPE_CODE = :vOrderTypeCode
                AND ORDER_CATALOG_CODE = :vOrderCatalog
                AND ORDER_LINE_STATUS NOT IN (
                    SELECT ORDER_STATUS_CODE 
                    FROM OR_ORDER_STATUS_CODE
                    WHERE ORDER_STATUS_TYPE IN ('93', '96', '99')
                )
            """, nativeQuery = true)
    void updateOrderLineStatus(
            @Param("mordStatus") String mordStatus,
            @Param("vOrderId") String vOrderId,
            @Param("vOrderTypeCode") String vOrderTypeCode,
            @Param("vOrderCatalog") String vOrderCatalog,
            @Param("userId") String userId,
            @Param("modifiedDate") LocalDateTime modifiedDate
    );
    
	@Query(value = """
			    SELECT COUNT(*)
			    FROM OR_ORDER_LINE o
			    WHERE o.ORDER_ID = :orderId
			      AND order_catalog_code = :orderCatalogCode
			       AND o.ORDER_LINE_STATUS NOT IN (
			          SELECT ORDER_STATUS_CODE
			          FROM OR_ORDER_STATUS_CODE
			          WHERE ORDER_STATUS_TYPE IN ('99', '93', '95', '96', '97')
			      )
			""", nativeQuery = true)
	long countValidOrderLines(@Param("orderId") String orderId, @Param("orderCatalogCode") String orderTypeCode);

	@Query(value = """
			    SELECT COUNT(*)
			    FROM OR_ORDER_LINE o
			    WHERE o.ORDER_ID = :orderId
			      AND o.order_type_code = :orderTypeCode
			       AND o.ORDER_LINE_STATUS NOT IN (
			          SELECT ORDER_STATUS_CODE
			          FROM OR_ORDER_STATUS_CODE
			          WHERE ORDER_STATUS_TYPE IN ('99', '93', '95', '96', '97')
			      )
			""", nativeQuery = true)
	long countValidOrderLineItems(@Param("orderId") String orderId, @Param("orderTypeCode") String orderTypeCode);

	@Query(value = """
        SELECT COUNT(1)
        FROM OR_ORDER_LINE o
        WHERE  o.ORDER_ID = :orderId
			AND o.ORDER_TYPE_CODE = :orderTypeCode
			AND o.ORDER_LINE_STATUS NOT IN (
              SELECT ORDER_STATUS_CODE
              FROM OR_ORDER_STATUS_CODE
              WHERE ORDER_STATUS_TYPE IN ('96','99')
          )
        """, nativeQuery = true)
	long getValidOrderLineCount(@Param("orderId") String orderId, @Param("orderTypeCode") String orderTypeCode);

	@Query(value = """
		    SELECT COUNT(*)
		    FROM OR_ORDER_LINE o 
		    WHERE o.ORDER_ID = :orderId 
		      AND o.ORDER_TYPE_CODE = :orderTypeCode 
		      AND o.ORDER_LINE_STATUS IN (
		          SELECT ORDER_STATUS_CODE 
		          FROM OR_ORDER_STATUS_CODE 
		          WHERE ORDER_STATUS_TYPE = '60'
		      )
		""", nativeQuery = true)
	long getResultedCount(@Param("orderId") String orderId, @Param("orderTypeCode") String orderTypeCode);

	@Query(value = """
		    SELECT COUNT(*) 
		    FROM OR_ORDER_LINE o 
		    WHERE o.ORDER_ID = :orderId 
		      AND o.ORDER_TYPE_CODE = :orderTypeCode 
		      AND o.ORDER_LINE_STATUS IN (
		          SELECT ORDER_STATUS_CODE 
		          FROM OR_ORDER_STATUS_CODE 
		          WHERE ORDER_STATUS_TYPE = '55'
		      )
		""", nativeQuery = true)
	long getPartialCount(@Param("orderId") String orderId, @Param("orderTypeCode") String orderTypeCode);

	@Query(value = """
		    SELECT COUNT(*) 
		    FROM OR_ORDER_LINE o 
		    WHERE o.ORDER_ID = :orderId 
		      AND o.ORDER_TYPE_CODE = :orderTypeCode 
		      AND o.ORDER_LINE_STATUS IN (
		          SELECT ORDER_STATUS_CODE 
		          FROM OR_ORDER_STATUS_CODE 
		          WHERE ORDER_STATUS_TYPE = '54'
		      )
		""", nativeQuery = true)
	long getPreliminaryCount(@Param("orderId") String orderId, @Param("orderTypeCode") String orderTypeCode);
	
	@Query(value = """
		    SELECT COUNT(*)
		    FROM OR_ORDER_LINE o
		    WHERE o.ORDER_ID = :orderId
		    AND o.orderCatalogCode = :catCode
		    AND o.orderLineStatus NOT IN (
		        SELECT s.orderStatusCode FROM OrOrderStatusCode s
		        WHERE s.orderStatusType IN ('96', '99')
		    )
		""", nativeQuery = true)
	long countValidOrderLinesForType96(@Param("orderId") String orderId, @Param("catCode") String catCode);
	
	@Query(value = "SELECT COALESCE(MAX(order_line_num), 0) FROM OR_ORDER_LINE WHERE order_id = :orderId AND order_type_code = :orderType", nativeQuery = true)
	Integer findMaxOrderLineNum(@Param("orderId") String orderId, @Param("orderType") String orderType);
	
	@Query(value = """
		    SELECT TO_CHAR(START_DATE_TIME, 'YYYY-MM-DD HH24:MI:SS')
		    FROM OR_ORDER_LINE
		    WHERE ORDER_ID = :orderId
		    AND ORDER_LINE_NUM = 1
		""", nativeQuery = true)
	String findStartDateTime(@Param("orderId") String orderId);
	
	@Query(value = """
			    SELECT SPECIMEN_TYPE, NVL(SPECIMEN_COLLECT_YN, 'N')
			    FROM OR_ORDER_LINE_LB
			    WHERE ORDER_ID = :orderId
			    AND ORDER_LINE_NUM = 1
			""", nativeQuery = true)
	Optional<Object[]> findSpecimenDetails(@Param("orderId") String orderId);

	@Modifying
	@Transactional
	@Query(value = """
    MERGE INTO OR_ORDER_LINE_LB target
    USING DUAL
    ON (
        target.ORDER_ID = :orderId
        AND target.ORDER_LINE_NUM = :orderLineNum
    )
    WHEN MATCHED THEN
        UPDATE SET
            SPECIMEN_TYPE = :specimenType,
            COLL_LABEL_GEN_RULE = :collLabelGenRule,
            COLL_LABEL_GEN_DATE_TIME = :collLabelGenDateTime,
            SPECIMEN_COLLECT_YN = :specimenCollectYn,
            SPECIMEN_COLLECT_DATE_TIME = :specimenCollectDateTime,
            SPECIMEN_COLLECTED_BY = :specimenCollectedBy,
            SPECIMEN_REQD_YN = :specimenReqdYn,
            COLL_REQD_YN = :collReqdYn,
            SPECIMEN_COLLECT_REMARKS = :specimenCollectRemarks,
            DISPATCH_REQD_YN = :dispatchReqdYn,
            SPECIMEN_DISPATCH_YN = :specimenDispatchYn,
            SPECIMEN_DISPATCH_DATE_TIME = :specimenDispatchDateTime,
            SPECIMEN_DISPATCHED_BY = :specimenDispatchedBy,
            SPECIMEN_DISPATCH_MODE = :specimenDispatchMode,
            SPECIMEN_DISPATCH_REMARKS = :specimenDispatchRemarks,
            MODIFIED_BY_ID = :modifiedById,
            MODIFIED_DATE = SYSDATE,
            MODIFIED_AT_WS_NO = :modifiedAtWsNo,
            MODIFIED_FACILITY_ID = :modifiedFacilityId
    WHEN NOT MATCHED THEN
        INSERT (
            ORDER_ID, ORDER_LINE_NUM, SPECIMEN_TYPE, COLL_LABEL_GEN_RULE,
            COLL_LABEL_GEN_DATE_TIME, SPECIMEN_COLLECT_YN, SPECIMEN_COLLECT_DATE_TIME,
            SPECIMEN_COLLECTED_BY, SPECIMEN_REQD_YN, COLL_REQD_YN, SPECIMEN_COLLECT_REMARKS,
            DISPATCH_REQD_YN, SPECIMEN_DISPATCH_YN, SPECIMEN_DISPATCH_DATE_TIME,
            SPECIMEN_DISPATCHED_BY, SPECIMEN_DISPATCH_MODE, SPECIMEN_DISPATCH_REMARKS,
            ADDED_BY_ID, ADDED_DATE, ADDED_AT_WS_NO, ADDED_FACILITY_ID, 
            MODIFIED_BY_ID, MODIFIED_DATE, MODIFIED_AT_WS_NO, MODIFIED_FACILITY_ID
        ) VALUES (
            :orderId, :orderLineNum, :specimenType, :collLabelGenRule, 
            :collLabelGenDateTime, :specimenCollectYn, :specimenCollectDateTime, 
            :specimenCollectedBy, :specimenReqdYn, :collReqdYn, :specimenCollectRemarks, 
            :dispatchReqdYn, :specimenDispatchYn, :specimenDispatchDateTime, 
            :specimenDispatchedBy, :specimenDispatchMode, :specimenDispatchRemarks, 
            :addedById, SYSDATE, :addedAtWsNo, :addedFacilityId, 
            :modifiedById, SYSDATE, :modifiedAtWsNo, :modifiedFacilityId
        )
    """, nativeQuery = true)
	void insertOrderLineLb(@Param("orderId") String orderId, @Param("orderLineNum") Integer orderLineNum,
			@Param("specimenType") String specimenType, @Param("collLabelGenRule") String collLabelGenRule,
			@Param("collLabelGenDateTime") LocalDateTime collLabelGenDateTime,
			@Param("specimenCollectYn") String specimenCollectYn,
			@Param("specimenCollectDateTime") LocalDateTime specimenCollectDateTime,
			@Param("specimenCollectedBy") String specimenCollectedBy, @Param("specimenReqdYn") String specimenReqdYn,
			@Param("collReqdYn") String collReqdYn, @Param("specimenCollectRemarks") String specimenCollectRemarks,
			@Param("dispatchReqdYn") String dispatchReqdYn, @Param("specimenDispatchYn") String specimenDispatchYn,
			@Param("specimenDispatchDateTime") LocalDateTime specimenDispatchDateTime,
			@Param("specimenDispatchedBy") String specimenDispatchedBy,
			@Param("specimenDispatchMode") String specimenDispatchMode,
			@Param("specimenDispatchRemarks") String specimenDispatchRemarks, @Param("addedById") String addedById,
			@Param("addedAtWsNo") String addedAtWsNo, @Param("addedFacilityId") String addedFacilityId,
			@Param("modifiedById") String modifiedById, @Param("modifiedAtWsNo") String modifiedAtWsNo,
			@Param("modifiedFacilityId") String modifiedFacilityId);
	
	//OrderLineLbDTO
	@Query(value = """
    SELECT 
        ORDER_ID AS orderId,
        :pMaxNum AS pMaxNum,

        SPECIMEN_TYPE AS specimenType,
        COLL_LABEL_GEN_RULE AS collLabelGenRule,
        COLL_LABEL_GEN_DATE_TIME AS collLabelGenDateTime,
        SPECIMEN_COLLECT_YN AS specimenCollectYn,
        SPECIMEN_COLLECT_DATE_TIME AS specimenCollectDateTime,
        SPECIMEN_COLLECTED_BY AS specimenCollectedBy,
        specimen_reqd_yn AS specimenReqdYn,
        coll_reqd_yn AS collReqdYn,
        specimen_collect_remarks AS specimenCollectRemarks,

        dispatch_reqd_yn AS dispatchReqdYn,
        specimen_dispatch_yn AS specimenDispatchYn,
        specimen_dispatch_date_time AS specimenDispatchDateTime,
        specimen_dispatched_by AS specimenDispatchedBy,
        specimen_dispatch_mode AS specimenDispatchMode,
        specimen_dispatch_remarks AS specimenDispatchRemarks,

        :user AS addedById,
        TO_CHAR(SYSDATE, 'YYYY-MM-DD HH24:MI:SS') AS addedDate,
        :p_ws_no AS addedAtWsNo,
        :p_facility_id AS addedFacilityId,

        :user AS modifiedById,
        TO_CHAR(SYSDATE, 'YYYY-MM-DD HH24:MI:SS') AS modifiedDate,
        :p_ws_no AS modifiedAtWsNo,
        :p_facility_id AS modifiedFacilityId

    FROM OR_ORDER_LINE_LB
    WHERE ORDER_ID = :pOrderId
      AND ORDER_LINE_NUM = 1
""", nativeQuery = true)
	OrderLineLbDTO fetchOrderLineLbData(@Param("pOrderId") String orderId,
										@Param("p_ws_no") String wsNo,
										@Param("p_facility_id") String facilityId,@Param("user") String user,@Param("pMaxNum") Integer pMaxNum);



	@Modifying
	@Transactional
	@Query(value = "INSERT INTO OR_ORDER_LINE " +
			"(ORDER_ID, ORDER_LINE_NUM, ORDER_CATALOG_CODE, " +
			"CATALOG_SYNONYM_DC, CATALOG_DESC, CATALOG_SYNONYM_AD, CATALOG_SYNONYM, " +
			"ORDER_CATALOG_NATURE, ORDER_TYPE_CODE, ORDER_CATEGORY, ORD_DATE_TIME, " +
			"PRIORITY, ORD_AUTH_REQD_YN, ORD_AUTH_REASON, ORD_APPR_REQD_YN, " +
			"ORD_COSIGN_REQD_YN, ORD_CONSENT_REQD_YN, START_DATE_TIME, ORDER_QTY, " +
			"APPT_REQD_YN, RESULT_APPLICABLE_YN, RESULT_AUTH_REQD_YN, CONT_ORDER_IND, " +
			"PARENT_ORDER_ID, ORDER_SET_ID, ORD_PRACT_ID, ACCESSION_NUM, ACCESSION_LINE_NUM, " +
			"ORDER_LINE_STATUS, RESULT_LINE_STATUS, LINE_FIELDS_DISPLAY_TEXT, BILL_YN, " +
			"ADDED_BY_ID, ADDED_DATE, ADDED_AT_WS_NO, ADDED_FACILITY_ID, " +
			"MODIFIED_BY_ID, MODIFIED_DATE, MODIFIED_AT_WS_NO, MODIFIED_FACILITY_ID) " +
			"VALUES " +
			"(:orderId, :orderLineNum, :orderCatalogCode, " +
			":catalogSynonymDc, :catalogDesc, :catalogSynonymAd, :catalogSynonym, " +
			":orderCatalogNature, :orderTypeCode, :orderCategory, :ordDateTime, " +
			":priority, :ordAuthReqdYn, :ordAuthReason, :ordApprReqdYn, " +
			":ordCosignReqdYn, :ordConsentReqdYn, :startDateTime, 1, " +
			":apptReqdYn, :resultApplicableYn, :resultAuthReqdYn, :contOrderInd, " +
			":parentOrderId, :orderSetId, :ordPractId, :accessionNum, :accessionLineNum, " +
			":orderLineStatus, :resultLineStatus, :lineFieldsDisplayText, :billYn, " +
			":addedById, CURRENT_TIMESTAMP, :addedAtWsNo, :addedFacilityId, " +
			":modifiedById, CURRENT_TIMESTAMP, :modifiedAtWsNo, :modifiedFacilityId)",
			nativeQuery = true)
	void insertOrderLine(
			@Param("orderId") String orderId,
			@Param("orderLineNum") Integer orderLineNum,
			@Param("orderCatalogCode") String orderCatalogCode,
			@Param("catalogSynonymDc") String catalogSynonymDc,
			@Param("catalogDesc") String catalogDesc,
			@Param("catalogSynonymAd") String catalogSynonymAd,
			@Param("catalogSynonym") String catalogSynonym,
			@Param("orderCatalogNature") String orderCatalogNature,
			@Param("orderTypeCode") String orderTypeCode,
			@Param("orderCategory") String orderCategory,
			@Param("ordDateTime") LocalDateTime ordDateTime,
			@Param("priority") String priority,
			@Param("ordAuthReqdYn") String ordAuthReqdYn,
			@Param("ordAuthReason") String ordAuthReason,
			@Param("ordApprReqdYn") String ordApprReqdYn,
			@Param("ordCosignReqdYn") String ordCosignReqdYn,
			@Param("ordConsentReqdYn") String ordConsentReqdYn,
			@Param("startDateTime") LocalDateTime startDateTime,
			@Param("apptReqdYn") String apptReqdYn,
			@Param("resultApplicableYn") String resultApplicableYn,
			@Param("resultAuthReqdYn") String resultAuthReqdYn,
			@Param("contOrderInd") String contOrderInd,
			@Param("parentOrderId") String parentOrderId,
			@Param("orderSetId") String orderSetId,
			@Param("ordPractId") String ordPractId,
			@Param("accessionNum") String accessionNum,
			@Param("accessionLineNum") Integer accessionLineNum,
			@Param("orderLineStatus") String orderLineStatus,
			@Param("resultLineStatus") String resultLineStatus,
			@Param("lineFieldsDisplayText") String lineFieldsDisplayText,
			@Param("billYn") String billYn,
			@Param("addedById") String addedById,
			@Param("addedAtWsNo") String addedAtWsNo,
			@Param("addedFacilityId") String addedFacilityId,
			@Param("modifiedById") String modifiedById,
			@Param("modifiedAtWsNo") String modifiedAtWsNo,
			@Param("modifiedFacilityId") String modifiedFacilityId
	);

	@Query(value = "SELECT COALESCE(MAX(ORDER_LINE_NUM), 0) FROM OR_ORDER_LINE " +
            "WHERE ORDER_ID = :orderId AND ORDER_TYPE_CODE = :orderTypeCode", nativeQuery = true)
	Integer findMaxOrderLineNum(@Param("orderId") Long orderId, @Param("orderTypeCode") String orderTypeCode);
	
	@Query(value = """
			    SELECT ORDER_LINE_STATUS, CONT_ORDER_IND, PARENT_ORDER_ID
			    FROM OR_ORDER_LINE
			    WHERE ORDER_ID = :orderId
			    AND ORDER_TYPE_CODE = :orderTypeCode
			    AND ORDER_CATALOG_CODE = :orderCatalog
			    AND ORDER_LINE_STATUS NOT IN (
			        SELECT ORDER_STATUS_CODE FROM OR_ORDER_STATUS_CODE
			        WHERE ORDER_STATUS_TYPE IN ('93', '96', '99')
			    )
			    FOR UPDATE
			""", nativeQuery = true)
	Optional<Object[]> findOrderLineForUpdate(@Param("orderId") String orderId,
			@Param("orderTypeCode") String orderTypeCode, @Param("orderCatalog") String orderCatalog);
	
	@Modifying
	@Query(value = """
			    UPDATE OR_ORDER_LINE
			    SET ORDER_LINE_STATUS = :mordStatus,
			        RESULT_LINE_STATUS = :mordLineStatus,
			        CAN_LINE_REASON = :cancelReason,
			        CAN_DATE_TIME = CASE
			            WHEN :cancelReason IS NULL THEN NULL
			            ELSE SYSDATE
			        END,
			        CAN_PRACT_ID = CASE
			            WHEN :cancelReason IS NULL THEN NULL
			            ELSE :reqHdrConsultantCode
			        END,
			        MODIFIED_BY_ID = :userId,
			        MODIFIED_DATE = SYSDATE
			    WHERE ORDER_ID = :orderId
			    AND ORDER_TYPE_CODE = :orderTypeCode
			    AND ORDER_CATALOG_CODE = :orderCatalog
			    AND ORDER_LINE_STATUS NOT IN (
			        SELECT ORDER_STATUS_CODE
			        FROM OR_ORDER_STATUS_CODE
			        WHERE ORDER_STATUS_TYPE IN ('93', '96', '99')
			    )
			""", nativeQuery = true)
	void updateOrderLineStatus(@Param("mordStatus") String mordStatus, @Param("mordLineStatus") String mordLineStatus,
			@Param("cancelReason") String cancelReason, @Param("reqHdrConsultantCode") String reqHdrConsultantCode,
			@Param("orderId") String orderId, @Param("orderTypeCode") String orderTypeCode,
			@Param("orderCatalog") String orderCatalog, @Param("userId") String userId);
	
	@Query(value = """
			    SELECT
			        SUBSTR(:mordStatus, 1, INSTR(:mordStatus, '#') - 1) AS mord_status,
			        SUBSTR(:mordStatus, INSTR(:mordStatus, '#') + 1) AS mord_line_status
			    FROM DUAL
			""", nativeQuery = true)
	Map<String, Object> extractMordStatus(@Param("mordStatus") String mordStatus);

	@Query(value = """
        SELECT MAX(order_status_type), COUNT(1) 
        FROM OR_ORDER_STATUS_CODE 
        WHERE order_status_type NOT IN ('99', '93', '95', '96', '97') 
          AND order_status_code IN (
              SELECT order_line_status 
              FROM OR_ORDER_LINE 
              WHERE parent_order_id = :parentOrderId 
                AND order_catalog_code = :catalogCode
          )
    """, nativeQuery = true)
	Object[] findOrderStatusTypeAndCount(@Param("parentOrderId") String parentOrderId,
										 @Param("catalogCode") String catalogCode);

	@Query(value = """
        SELECT COUNT(1) 
        FROM OR_ORDER_STATUS_CODE 
        WHERE order_status_type = '60' 
          AND order_status_type NOT IN ('99', '93', '95', '96', '97') 
          AND order_status_code IN (
              SELECT order_line_status 
              FROM OR_ORDER_LINE 
              WHERE parent_order_id = :parentOrderId 
                AND order_catalog_code = :catalogCode
          )
    """, nativeQuery = true)
	int findKCount(@Param("parentOrderId") String parentOrderId,
				   @Param("catalogCode") String catalogCode);

	@Query(value = """
        SELECT ORDER_LINE_STATUS 
        FROM OR_ORDER_LINE 
        WHERE ORDER_ID = :parentOrderId 
          AND ORDER_TYPE_CODE = :orderTypeCode 
          AND ORDER_CATALOG_CODE = :catalogCode 
          AND ORDER_LINE_STATUS NOT IN (
              SELECT ORDER_STATUS_CODE 
              FROM OR_ORDER_STATUS_CODE 
              WHERE ORDER_STATUS_TYPE IN ('93','96','99')
          ) 
        FOR UPDATE
    """, nativeQuery = true)
	String findOrderLineStatusForUpdate(@Param("parentOrderId") String parentOrderId,
										@Param("orderTypeCode") String orderTypeCode,
										@Param("catalogCode") String catalogCode);

	@Modifying
	@Transactional
	@Query(value = """
        UPDATE OR_ORDER_LINE 
        SET ORDER_LINE_STATUS = :orderLineStatus, 
            result_line_status = :resultLineStatus, 
            can_line_reason = :cancelReason, 
            can_date_time = CASE WHEN :cancelReason IS NULL THEN NULL ELSE SYSDATE END, 
            modified_by_id = :userId, 
            modified_date = SYSDATE 
        WHERE ORDER_ID = :parentOrderId 
          AND ORDER_TYPE_CODE = :orderTypeCode 
          AND ORDER_CATALOG_CODE = :catalogCode 
          AND ORDER_LINE_STATUS NOT IN (
              SELECT ORDER_STATUS_CODE 
              FROM OR_ORDER_STATUS_CODE 
              WHERE ORDER_STATUS_TYPE IN ('93','96','99')
          )
    """, nativeQuery = true)
	void updateOrderLineL(@Param("orderLineStatus") String orderLineStatus,
						 @Param("resultLineStatus") String resultLineStatus,
						 @Param("cancelReason") String cancelReason,
						 @Param("parentOrderId") String parentOrderId,
						 @Param("orderTypeCode") String orderTypeCode,
						 @Param("catalogCode") String catalogCode,
						 @Param("userId") String userId);

	@Query(value = """
        SELECT group_test_code 
        FROM RL_INTERVAL_TEST_SPECIMENS A
        WHERE A.interval_test_specimen_no = :dNo
          AND operating_facility_id = :facilityId
          AND (A.test_code = :groupTest OR A.group_test_code = :groupTest)
          AND (order_id, order_type_code) IN (
                SELECT order_id, order_type_code 
                FROM OR_ORDER_LINE
                WHERE order_id = :orderId
                  AND order_type_code = :orderTypeCode
                  AND order_catalog_code = :orderCatalog
           )
          AND NVL(A.cancelled_yn, 'N') <> 'Y'
    """, nativeQuery = true)
	List<String> findGroupTestCode(@Param("dNo") Long dNo,
								   @Param("facilityId") String facilityId,
								   @Param("groupTest") String groupTest,
								   @Param("orderId") String orderId,
								   @Param("orderTypeCode") String orderTypeCode,
								   @Param("orderCatalog") String orderCatalog);

	 @Modifying
	 @Transactional
	 @Query(value = """
         UPDATE OR_ORDER_LINE
         SET ORDER_LINE_STATUS = :ordStatusCode,
             result_line_status = :ordLineStatusCode,
             modified_by_id = :userId,
             modified_date = SYSDATE
         WHERE ORDER_ID = :orderId
           AND ORDER_TYPE_CODE = :orderTypeCode
           AND ORDER_CATALOG_CODE = :orderCatalog
           AND ORDER_LINE_STATUS NOT IN (
               SELECT ORDER_STATUS_CODE 
               FROM OR_ORDER_STATUS_CODE
               WHERE ORDER_STATUS_TYPE IN ('93','96','99')
           )
     """, nativeQuery = true)
	 void updateOrderLineStatus(@Param("ordStatusCode") String ordStatusCode,
	 						  @Param("ordLineStatusCode") String ordLineStatusCode,
	 						  @Param("userId") String userId,
	 						  @Param("orderId") String orderId,
	 						  @Param("orderTypeCode") String orderTypeCode,
	 						  @Param("orderCatalog") String orderCatalog);

	@Query(value = "SELECT cont_order_ind, PARENT_ORDER_ID FROM OR_ORDER_LINE " +
            "WHERE ORDER_ID = :orderId AND ORDER_TYPE_CODE = :orderTypeCode AND ORDER_CATALOG_CODE = :orderCatalog ", nativeQuery = true)
	Object[] findOrderLineDetails(@Param("orderId") String orderId,
								  @Param("orderTypeCode") String orderTypeCode,
								  @Param("orderCatalog") String orderCatalog);
	
	@Modifying
	@Query(value = "UPDATE OR_ORDER_LINE SET STATUS_HIPERLINK_YN = :v_status_link_yn " +
	               "WHERE ORDER_ID = :ORDER_ID AND ORDER_TYPE_CODE = :ORDER_TYPE_CODE " +
	               "AND ORDER_CATALOG_CODE = (SELECT ORDER_CATALOG_CODE FROM RL_TEST_CODE " +
	               "WHERE TEST_CODE = :DETAILBLK_TEST_CODE)", nativeQuery = true)
	void updateOrderLineStatusHyperLink(@Param("v_status_link_yn") String vStatusLinkYn,
	                           @Param("ORDER_ID") String orderId,
	                           @Param("ORDER_TYPE_CODE") String orderTypeCode,
	                           @Param("DETAILBLK_TEST_CODE") String detailBlkTestCode);
}