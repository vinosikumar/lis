package com.result.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.dto.OrderLineFieldValuesDTO;
import com.result.model.OrderLineFieldValues;
import com.result.model.compositekeys.OrderLineFieldValuesId;

import jakarta.transaction.Transactional;

@Repository
public interface OrderLineFieldValuesRepository extends JpaRepository<OrderLineFieldValues, OrderLineFieldValuesId> {

	@Query("""
			    SELECT new com.result.dto.OrderLineFieldValuesDTO(
			        o.id.orderId, o.id.orderLineNum, o.orderLineFieldLevel,
			        o.id.orderLineSeqNum, o.orderLineFieldMnemonic, o.orderLineFieldType,
			        o.orderLineLabelText, o.orderLineFieldValue, o.orderLineDoseQtyValue,
			        o.orderLineDoseQtyUnit, o.acceptOption, o.addedById,
			        o.addedDate, o.addedAtWsNo, o.addedFacilityId,
			        o.modifiedById, o.modifiedDate, o.modifiedAtWsNo,
			        o.modifiedFacilityId
			    )
			    FROM OrderLineFieldValues o
			    WHERE o.id.orderId = :orderId
			    AND o.orderLineFieldMnemonic IN ('SPECIMEN_TYPE', 'NURSE_COLLECT_YN', 'COLLECTION_STAGE')
			    AND o.id.orderLineNum = 1
			    ORDER BY o.id.orderLineSeqNum
			""")
	List<OrderLineFieldValuesDTO> findOrderLineFieldValuesByOrderId(@Param("orderId") String orderId);

	@Modifying
	@Transactional
	@Query(value = """
    MERGE INTO OR_ORDER_LINE_FIELD_VALUES target
    USING DUAL
    ON (
        target.ORDER_ID = :orderId
        AND target.ORDER_LINE_NUM = :orderLineNum
        AND target.ORDER_LINE_FIELD_LEVEL = :orderLineFieldLevel
        AND target.ORDER_LINE_SEQ_NUM = :orderLineSeqNum
        AND target.ORDER_LINE_FIELD_MNEMONIC = :orderLineFieldMnemonic
        AND target.ORDER_LINE_FIELD_TYPE = :orderLineFieldType
    )
    WHEN MATCHED THEN
        UPDATE SET
            ORDER_LINE_LABEL_TEXT = :orderLineLabelText,
            ORDER_LINE_FIELD_VALUE = :orderLineFieldValue,
            ORDER_LINE_DOSE_QTY_VALUE = :orderLineDoseQtyValue,
            ORDER_LINE_DOSE_QTY_UNIT = :orderLineDoseQtyUnit,
            ACCEPT_OPTION = :acceptOption,
            MODIFIED_BY_ID = :modifiedById,
            MODIFIED_DATE = CURRENT_TIMESTAMP,
            MODIFIED_AT_WS_NO = :modifiedAtWsNo,
            MODIFIED_FACILITY_ID = :modifiedFacilityId
    WHEN NOT MATCHED THEN
        INSERT (
            ORDER_ID, ORDER_LINE_NUM, ORDER_LINE_FIELD_LEVEL, ORDER_LINE_SEQ_NUM,
            ORDER_LINE_FIELD_MNEMONIC, ORDER_LINE_FIELD_TYPE, ORDER_LINE_LABEL_TEXT,
            ORDER_LINE_FIELD_VALUE, ORDER_LINE_DOSE_QTY_VALUE, ORDER_LINE_DOSE_QTY_UNIT,
            ACCEPT_OPTION, ADDED_BY_ID, ADDED_DATE, ADDED_AT_WS_NO,
            ADDED_FACILITY_ID, MODIFIED_BY_ID, MODIFIED_DATE, MODIFIED_AT_WS_NO,
            MODIFIED_FACILITY_ID
        )
        VALUES (
            :orderId, :orderLineNum, :orderLineFieldLevel, :orderLineSeqNum,
            :orderLineFieldMnemonic, :orderLineFieldType, :orderLineLabelText,
            :orderLineFieldValue, :orderLineDoseQtyValue, :orderLineDoseQtyUnit,
            :acceptOption, :addedById, CURRENT_TIMESTAMP, :addedAtWsNo,
            :addedFacilityId, :modifiedById, CURRENT_TIMESTAMP, :modifiedAtWsNo,
            :modifiedFacilityId
        )
    """, nativeQuery = true)
	void insertOrderLineFieldValue(
			@Param("orderId") String orderId,
			@Param("orderLineNum") Integer orderLineNum,
			@Param("orderLineFieldLevel") String orderLineFieldLevel,
			@Param("orderLineSeqNum") Integer orderLineSeqNum,
			@Param("orderLineFieldMnemonic") String orderLineFieldMnemonic,
			@Param("orderLineFieldType") String orderLineFieldType,
			@Param("orderLineLabelText") String orderLineLabelText,
			@Param("orderLineFieldValue") String orderLineFieldValue,
			@Param("orderLineDoseQtyValue") Double orderLineDoseQtyValue,
			@Param("orderLineDoseQtyUnit") String orderLineDoseQtyUnit,
			@Param("acceptOption") String acceptOption,
			@Param("addedById") String addedById,
			@Param("addedAtWsNo") String addedAtWsNo,
			@Param("addedFacilityId") String addedFacilityId,
			@Param("modifiedById") String modifiedById,
			@Param("modifiedAtWsNo") String modifiedAtWsNo,
			@Param("modifiedFacilityId") String modifiedFacilityId
	);

}
