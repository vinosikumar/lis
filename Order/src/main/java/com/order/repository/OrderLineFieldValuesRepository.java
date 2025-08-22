package com.order.repository;

import com.order.dto.DepartmentInstructionsDTO;
import com.order.model.OrderLineFieldValues;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * The interface Order line field values repository.
 */
@Repository
public interface OrderLineFieldValuesRepository extends JpaRepository<OrderLineFieldValues, String> {

    /**
     * Gets total count.
     *
     * @param orderId the order id
     * @return the total count
     */
    @Query(value = "SELECT COUNT(1) AS TOTAL_COUNT FROM OR_ORDER_LINE_FIELD_VALUES A, OR_ORDER_LINE_HIS_VW B " +
            "WHERE A.ORDER_ID = :orderId " +
            "AND A.ORDER_ID = B.ORDER_ID " +
            "AND A.ORDER_LINE_NUM = B.ORDER_LINE_NUM " +
            "AND B.ORDER_LINE_STATUS IN (SELECT ORDER_STATUS_CODE FROM OR_ORDER_STATUS_CODE WHERE ORDER_STATUS_TYPE NOT IN ('93', '96', '99')) " +
            "AND A.ORDER_LINE_FIELD_MNEMONIC NOT IN ('BLOOD_CATEGORY_RQST', 'BLOOD_CATEGORY_RQST_QTY', 'BLOOD_CATEGORY_RQST_DATE', 'BLOOD_PROD_RQST', 'BLOOD_PROD_RQST_QTY', " +
            "'BLOOD_PROD_RQST_DATE', 'BLOOD_CATG_RQST_QTY', 'BLOOD_CATG_RQST_DATE', 'BLOOD_CATG_RQST', 'SPECIMEN_TYPE', 'NURSE_COLLECT_YN', 'REQUEST_COMMENT', 'REQUEST_COMMENT_DESC', " +
            "'PAT_PREPS_TEXT', 'DEPT_INSTRNS', 'SCHED_ADMIN_TIME', 'BLOOD_PROD_RQST_RMKS', 'BLOOD_CATG_RQST_RMKS', 'DISPATCH_REQD_YN')", nativeQuery = true)
    Long getTotalCount(@Param("orderId") String orderId);

    /**
     * Find order line field values list.
     *
     * @param orderId      the order id
     * @param orderLineNum the order line num
     * @return the list
     */
	@Query("SELECT new com.order.dto.DepartmentInstructionsDTO( " +
			"       o.orderLineFieldMnemonic, " +
			"       o.orderLineFieldValue, " +
			"       o.orderLineLabelText, " +
			"       LENGTH(o.orderLineFieldMnemonic), " +
			"       LENGTH(o.orderLineFieldValue), " +
			"       LENGTH(o.orderLineLabelText), " +
			"       o.orderLineNum) " +
			"FROM OrderLineFieldValues o " +
			"WHERE o.orderId = :orderId " +
			"AND o.orderLineNum = :orderLineNum " +
			"AND o.orderLineFieldMnemonic IN ('DEPT_INSTRNS')")
    List<DepartmentInstructionsDTO> findOrderLineFieldValues(
            @Param("orderId") String orderId,
            @Param("orderLineNum") int orderLineNum);

    /**
     * Gets l or dtl count.
     *
     * @param orderId the order id
     * @return the l or dtl count
     */
    @Query("""
        SELECT COUNT(a)
        FROM OrderLineFieldValues a
        WHERE a.orderId = :orderId
        AND a.orderLineNum IN (
            SELECT olh.orderLineNum
            FROM OrderLineHisVw olh
            WHERE olh.orderId = :orderId
            AND olh.orderLineStatus IN (
                SELECT osc.orderStatusCode
                FROM OrderStatusCode osc
                WHERE osc.orderStatusType NOT IN ('93', '96', '99')
            )
        )
        AND a.orderLineFieldMnemonic NOT IN (
            'BLOOD_CATEGORY_RQST',
            'BLOOD_CATEGORY_RQST_QTY',
            'BLOOD_CATEGORY_RQST_DATE',
            'BLOOD_PROD_RQST',
            'BLOOD_PROD_RQST_QTY',
            'BLOOD_PROD_RQST_DATE',
            'BLOOD_CATG_RQST_QTY',
            'BLOOD_CATG_RQST_DATE',
            'BLOOD_CATG_RQST',
            'SPECIMEN_TYPE',
            'NURSE_COLLECT_YN',
            'REQUEST_COMMENT',
            'REQUEST_COMMENT_DESC',
            'PAT_PREPS_TEXT',
            'DEPT_INSTRNS',
            'SCHED_ADMIN_TIME',
            'BLOOD_CATG_RQST_RMKS',
            'BLOOD_PROD_RQST_RMKS',
            'ANATOMY_SITE',
            'FIXATIVE',
            'TISSUE_DESC',
            'ANATOMY_SAMPLE_ID',
            'COLLECTION_STAGE',
            'DISPATCH_REQD_YN'
        )
        """)
    Integer getLOrDtlCount(@Param("orderId") String orderId);

    @Query("SELECT o.orderLineFieldMnemonic, o.orderLineFieldValue, o.orderLineLabelText, " +
        "LENGTH(o.orderLineFieldMnemonic) AS l1, LENGTH(o.orderLineFieldValue) AS l2, LENGTH(o.orderLineLabelText) AS l3, o.orderLineNum " +
        "FROM OrderLineFieldValues o " +
        "WHERE o.orderId = :orderId AND o.orderLineNum = :orderLineNum " +
        "AND o.orderLineFieldMnemonic IN ('DEPT_INSTRNS')")
    List<Object[]> findByOrderIdAndOrderLineNum(
        @Param("orderId") String orderId,
        @Param("orderLineNum") int orderLineNum);

    @Query(value =
        "SELECT SPECIMEN_DESC as specDesc, STATUS as status, NVL(no_of_coll_labels, 0) AS no_of_coll_labels "
            + "FROM RL_SPECIMEN_TYPE_CODE_LANG_VW "
            + "WHERE SPECIMEN_TYPE_CODE = :specimenTypeCode "
            + "AND language_id = :languageId", nativeQuery = true)
    Map<String, Object> findSpecimenDetails(@Param("specimenTypeCode") String specimenTypeCode,
       @Param("languageId") String languageId);
    
	@Query(value = """
			SELECT COUNT(1)
			FROM OR_ORDER_LINE_FIELD_VALUES A
			JOIN OR_ORDER_LINE_HIS_VW B
			ON A.ORDER_ID = B.ORDER_ID
			AND A.ORDER_LINE_NUM = B.ORDER_LINE_NUM
			WHERE A.ORDER_ID = :orderId
			AND B.ORDER_LINE_STATUS IN (
			    SELECT ORDER_STATUS_CODE
			    FROM OR_ORDER_STATUS_CODE
			    WHERE ORDER_STATUS_TYPE NOT IN ('93', '96', '99')
			)
			AND A.ORDER_LINE_FIELD_MNEMONIC NOT IN (
			    'BLOOD_CATEGORY_RQST', 'BLOOD_CATEGORY_RQST_QTY', 'BLOOD_CATEGORY_RQST_DATE',
			    'BLOOD_PROD_RQST', 'BLOOD_PROD_RQST_QTY', 'BLOOD_PROD_RQST_DATE',
			    'BLOOD_CATG_RQST_QTY', 'BLOOD_CATG_RQST_DATE', 'BLOOD_CATG_RQST',
			    'SPECIMEN_TYPE', 'NURSE_COLLECT_YN', 'REQUEST_COMMENT', 'REQUEST_COMMENT_DESC',
			    'PAT_PREPS_TEXT', 'DEPT_INSTRNS', 'SCHED_ADMIN_TIME', 'BLOOD_PROD_RQST_RMKS',
			    'BLOOD_CATG_RQST_RMKS', 'DISPATCH_REQD_YN'
			)
			""", nativeQuery = true)
	int checkIfCatalogExists(@Param("orderId") String orderId);

}
