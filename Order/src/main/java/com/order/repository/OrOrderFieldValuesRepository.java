package com.order.repository;

import com.order.dto.OrderFieldValueDTO;
import com.order.model.OrOrderFieldValues;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * The interface Or order field values repository.
 */
@Repository
public interface OrOrderFieldValuesRepository extends JpaRepository<OrOrderFieldValues, String> {

	/**
	 * Gets l or hdr count.
	 *
	 * @param orderId the order id
	 * @return the l or hdr count
	 */
	@Query("""
			SELECT COUNT(o)
			FROM OrOrderFieldValues o
			WHERE o.orderId = :orderId
			AND o.orderFieldMnemonic NOT IN (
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
	Integer getLOrHdrCount(@Param("orderId") String orderId);

	@Query(value = "SELECT o.ORDER_FIELD_MNEMONIC, o.ORDER_FIELD_VALUE, o.ORDER_LABEL_TEXT, "
			+ "LENGTH(o.ORDER_FIELD_MNEMONIC), LENGTH(o.ORDER_FIELD_VALUE), LENGTH(o.ORDER_LABEL_TEXT), "
			+ "o.ORDER_SEQ_NUM " + "FROM OR_ORDER_FIELD_VALUES o " + "WHERE o.ORDER_ID = ?1 "
			+ "AND o.ORDER_FIELD_MNEMONIC NOT IN ('BLOOD_CATEGORY_RQST', 'BLOOD_CATEGORY_RQST_QTY', 'BLOOD_CATEGORY_RQST_DATE', "
			+ "'BLOOD_PROD_RQST', 'BLOOD_PROD_RQST_QTY', 'BLOOD_PROD_RQST_DATE', 'BLOOD_CATG_RQST_QTY', "
			+ "'BLOOD_CATG_RQST_DATE', 'BLOOD_CATG_RQST', 'SPECIMEN_TYPE', 'NURSE_COLLECT_YN', 'REQUEST_COMMENT', "
			+ "'REQUEST_COMMENT_DESC', 'BLOOD_CATG_RQST_RMKS', 'BLOOD_PROD_RQST_RMKS', 'ANATOMY_SITE', 'FIXATIVE', "
			+ "'TISSUE_DESC', 'ANATOMY_SAMPLE_ID', 'COLLECTION_STAGE', 'DISPATCH_REQD_YN') "
			+ "ORDER BY o.ORDER_SEQ_NUM", nativeQuery = true)
	List<Object[]> findFilteredOrderFieldValuesNative(String orderId);
	
	@Query(value = "SELECT A.ORDER_LINE_FIELD_MNEMONIC AS orderLineFieldMnemonic, " +
	        "A.ORDER_LINE_FIELD_VALUE AS orderLineFieldValue, " +
	        "A.ORDER_LINE_LABEL_TEXT AS orderLineLabelText, " +
	        "LENGTH(A.ORDER_LINE_FIELD_MNEMONIC) AS l1, " +
	        "LENGTH(A.ORDER_LINE_FIELD_VALUE) AS l2, " +
	        "LENGTH(A.ORDER_LINE_LABEL_TEXT) AS l3, " +
	        "A.ORDER_LINE_NUM AS orderLineNum, " +
	        "A.ORDER_LINE_SEQ_NUM AS orderLineSeqNum " +
	        "FROM OR_ORDER_LINE_FIELD_VALUES A " +
	        "WHERE A.ORDER_ID = :orderId " +
	        "AND A.ORDER_LINE_NUM IN ( " +
	        "    SELECT ORDER_LINE_NUM FROM OR_ORDER_LINE_HIS_VW " +
	        "    WHERE ORDER_ID = :orderId " +
	        "    AND ORDER_LINE_STATUS IN ( " +
	        "        SELECT ORDER_STATUS_CODE FROM OR_ORDER_STATUS_CODE " +
	        "        WHERE ORDER_STATUS_TYPE NOT IN ('93', '96', '99') " +
	        "    ) " +
	        ") " +
	        "AND A.ORDER_LINE_FIELD_MNEMONIC NOT IN (" +
	        "    'BLOOD_CATEGORY_RQST', 'BLOOD_CATEGORY_RQST_QTY', 'BLOOD_CATEGORY_RQST_DATE', " +
	        "    'BLOOD_PROD_RQST', 'BLOOD_PROD_RQST_QTY', 'BLOOD_PROD_RQST_DATE', " +
	        "    'BLOOD_CATG_RQST_QTY', 'BLOOD_CATG_RQST_DATE', 'BLOOD_CATG_RQST', " +
	        "    'SPECIMEN_TYPE', 'NURSE_COLLECT_YN', 'REQUEST_COMMENT', 'REQUEST_COMMENT_DESC', " +
	        "    'PAT_PREPS_TEXT', 'DEPT_INSTRNS', 'SCHED_ADMIN_TIME', " +
	        "    'BLOOD_CATG_RQST_RMKS', 'BLOOD_PROD_RQST_RMKS', 'ANATOMY_SITE', " +
	        "    'FIXATIVE', 'TISSUE_DESC', 'ANATOMY_SAMPLE_ID', 'COLLECTION_STAGE', 'DISPATCH_REQD_YN' " +
	        ") " +
	        "UNION " +
	        "SELECT NULL AS orderLineFieldMnemonic, NULL AS orderLineFieldValue, NULL AS orderLineLabelText, " +
	        "0 AS l1, 0 AS l2, 0 AS l3, ORDER_LINE_NUM AS orderLineNum, 1 AS orderLineSeqNum " +
	        "FROM OR_ORDER_LINE_HIS_VW " +
	        "WHERE ORDER_ID = :orderId " +
	        "AND ORDER_LINE_STATUS IN ( " +
	        "    SELECT ORDER_STATUS_CODE FROM OR_ORDER_STATUS_CODE " +
	        "    WHERE ORDER_STATUS_TYPE NOT IN ('93', '96', '99') " +
	        ") " +
	        "ORDER BY orderLineNum, orderLineSeqNum",
	        nativeQuery = true)
	List<Object[]> findFilteredOrderLineFieldValuesNative(@Param("orderId") String orderId);

	@Query(value = "SELECT ORDER_COMMENT FROM or_order_comments_his_vw WHERE ORDER_ID = ?1", nativeQuery = true)
	String findOrderCommentByOrderId(String orderId);

	@Query(value = """
			    SELECT BLNG_GRP_ID, BLNG_CLASS_CODE, BILL_TYPE_CODE, ORIG_DEPT_CODE
			    FROM BL_VISIT_FIN_DTLS
			    WHERE OPERATING_FACILITY_ID = :facilityId
			    AND EPISODE_ID = :episodeId
			    AND VISIT_ID = :visitNo
			    AND EPISODE_TYPE = 'O'
			    AND NVL(VISIT_STATUS, '0') != '9'
			""", nativeQuery = true)
	List<Object[]> findBillingDetails(
			@Param("facilityId") String facilityId,
			@Param("episodeId") Long episodeId,
			@Param("visitNo") Long visitNo
	);

	@Query(value = "SELECT o.ORDER_FIELD_MNEMONIC, o.ORDER_FIELD_VALUE, o.ORDER_LABEL_TEXT, " +
			"LENGTH(o.ORDER_FIELD_MNEMONIC) AS l_1, LENGTH(o.ORDER_FIELD_VALUE) AS l_2, " +
			"LENGTH(o.ORDER_LABEL_TEXT) AS l_3, o.ORDER_SEQ_NUM " +
			"FROM OR_ORDER_FIELD_VALUES o " +
			"WHERE o.ORDER_ID = :orderId " +
			"AND o.ORDER_FIELD_MNEMONIC NOT IN (" +
			"'BLOOD_CATEGORY_RQST', 'BLOOD_CATEGORY_RQST_QTY', 'BLOOD_CATEGORY_RQST_DATE', " +
			"'BLOOD_PROD_RQST', 'BLOOD_PROD_RQST_QTY', 'BLOOD_PROD_RQST_DATE', " +
			"'BLOOD_CATG_RQST_QTY', 'BLOOD_CATG_RQST_DATE', 'BLOOD_CATG_RQST', " +
			"'SPECIMEN_TYPE', 'NURSE_COLLECT_YN', 'REQUEST_COMMENT', " +
			"'REQUEST_COMMENT_DESC', 'BLOOD_CATG_RQST_RMKS', 'BLOOD_PROD_RQST_RMKS', " +
			"'ANATOMY_SITE', 'FIXATIVE', 'TISSUE_DESC', 'ANATOMY_SAMPLE_ID', " +
			"'COLLECTION_STAGE', 'DISPATCH_REQD_YN'" +
			") " +
			"UNION " +
			"SELECT ' ' AS ORDER_FIELD_MNEMONIC, ' ' AS ORDER_FIELD_VALUE, '' AS ORDER_LABEL_TEXT, " +
			"1 AS l_1, 1 AS l_2, 1 AS l_3, 99999 AS ORDER_SEQ_NUM " +
			"FROM DUAL " +
			"ORDER BY ORDER_SEQ_NUM",
			nativeQuery = true)
	List<Object[]> findFilteredOrderFieldValues(@Param("orderId") String orderId);

	@Query(value = "SELECT A.ORDER_LINE_FIELD_MNEMONIC, SUBSTR(A.ORDER_LINE_FIELD_VALUE, 1, 2000) AS ORDER_LINE_FIELD_VALUE, " +
			"A.ORDER_LINE_LABEL_TEXT, LENGTH(A.ORDER_LINE_FIELD_MNEMONIC) AS l_1, LENGTH(A.ORDER_LINE_FIELD_VALUE) AS l_2, " +
			"LENGTH(A.ORDER_LINE_LABEL_TEXT) AS l_3, A.ORDER_LINE_NUM " +
			"FROM OR_ORDER_LINE_FIELD_VALUES A, OR_ORDER_LINE_HIS_VW B " +
			"WHERE A.ORDER_ID = :orderId " +
			"AND A.ORDER_ID = B.ORDER_ID " +
			"AND A.ORDER_LINE_NUM = B.ORDER_LINE_NUM " +
			"AND B.ORDER_LINE_STATUS IN (SELECT ORDER_STATUS_CODE FROM OR_ORDER_STATUS_CODE " +
			"WHERE ORDER_STATUS_TYPE NOT IN ('93', '96', '99')) " +
			"AND A.ORDER_LINE_FIELD_MNEMONIC NOT IN (" +
			"'BLOOD_CATEGORY_RQST', 'BLOOD_CATEGORY_RQST_QTY', 'BLOOD_CATEGORY_RQST_DATE', " +
			"'BLOOD_PROD_RQST', 'BLOOD_PROD_RQST_QTY', 'BLOOD_PROD_RQST_DATE', " +
			"'BLOOD_CATG_RQST_QTY', 'BLOOD_CATG_RQST_DATE', 'BLOOD_CATG_RQST', " +
			"'SPECIMEN_TYPE', 'NURSE_COLLECT_YN', 'REQUEST_COMMENT', " +
			"'REQUEST_COMMENT_DESC', 'PAT_PREPS_TEXT', 'DEPT_INSTRNS', " +
			"'SCHED_ADMIN_TIME', 'BLOOD_CATG_RQST_RMKS', 'BLOOD_PROD_RQST_RMKS', " +
			"'ANATOMY_SITE', 'FIXATIVE', 'TISSUE_DESC', 'ANATOMY_SAMPLE_ID', " +
			"'COLLECTION_STAGE', 'DISPATCH_REQD_YN') " +
			"ORDER BY A.ORDER_LINE_NUM",
			nativeQuery = true)
	List<Object[]> findFilteredOrderLineFieldValues(@Param("orderId") String orderId);
}