package com.result.repository;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.result.dto.GetTestCodeAndStatusDTO;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.result.dto.SpecimenPriorityDTO;
import com.result.model.RequestHeader;
import com.result.model.RlRequestHeader;

/**
 * Repository for RL_REQUEST_HEADER.
 */
@Repository
public interface RlRequestHeaderRepository extends JpaRepository<RequestHeader, Long> {

	@Query(value = " SELECT COUNT(*) " + "      FROM RL_REQUEST_HEADER " + "     WHERE PATIENT_ID = :patientId"
			+ "       AND SPECIMEN_NO != :specimenNumber" + "       AND SECTION_CODE IN ('P','C') "
			+ "       AND OPERATING_FACILITY_ID = :facilityId"
			+ "       AND :sectionCode IN ('P','C') ", nativeQuery = true)
	Integer previousSpecimen(@Param("patientId") String patientId, @Param("specimenNumber") String specimenNumber,
			@Param("facilityId") String facilityId, @Param("sectionCode") String sectionCode);

	@Query(value = """
			    SELECT CATEGORY_CODE as cateCode,
			    SPEC_REGD_DATE_TIME as specimenRegistered,
			    ORDER_TYPE_CODE as ordTypeCode,
			    ASSIGN_TO as assignTo,
			    ORDER_ID as orderId,
			    SPECIMEN_TYPE_CODE as specimenTypeCode,
			    URGENT_INDICATOR as urgentIndicator,
			    PATIENT_ID as patientId,
			    PRIORITY_YN as priorityYn,
			    EPISODE_NO as episodeNo,
			    TFR_VISIT_NO as tfrVisitNo,
			    BED_CLASS_CODE as bedClassCode,
			    SOURCE_TYPE as sourceType,
			    SOURCE_CODE as sourceCode,
			    CONSULTANT_CODE as consultantCode,
			    DONOR_SPECIMEN_YN as donorSpecYn,
			    ENCOUNTER_ID as encounterId
			    FROM RL_REQUEST_HEADER
			    WHERE SPECIMEN_NO = :specimenNo AND
			    OPERATING_FACILITY_ID = :facilityId
			""", nativeQuery = true)
	Map<String, Object> findSpecimenDetails(@Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId);

	@Query(value = """
			    SELECT RL_GET_DAY_IN_YEAR(
			        TO_DATE(
			            NVL(
			                (SELECT TO_CHAR(ORD_DATE_TIME, 'DD/MM/YYYY HH24:MI:SS')
			                 FROM OR_ORDER_HIS_VW
			                 WHERE ORDER_ID = :orderId
			                 AND ORDER_TYPE_CODE = :orderTypeCode),
			                :specRegDate
			            ),
			        'DD/MM/YYYY HH24:MI:SS')
			    ) FROM DUAL
			""", nativeQuery = true)
	String findTotalDaysBySpecRegDateAndOrdTypeCode(@Param("specRegDate") String specRegDate,
			@Param("orderTypeCode") String orderTypeCode, @Param("orderId") String orderId);

	@Query(value = """
			    SELECT CATEGORY_CODE as categoryCode,
			           CATEGORY_YEAR as categoryYear,
			           CATEGORY_NUMBER as categoryNumber
			    FROM RL_REQUEST_HEADER
			    WHERE SPECIMEN_NO = :specimenNo
			""", nativeQuery = true)
	Map<String, Object> getCategoryDetailsBySpecNumber(@Param("specimenNo") String specimenNo);

	@Query(value = "SELECT STATUS FROM RL_REQUEST_HEADER " + "WHERE PATIENT_ID = :patientId "
			+ "AND SPECIMEN_NO = :specimenNo " + "AND OPERATING_FACILITY_ID = :facilityId "
			+ "FOR UPDATE", nativeQuery = true)
	String getStatusForUpdate(@Param("patientId") String patientId, @Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId);

	@Query(value = "UPDATE RL_REQUEST_DETAIL r " + "SET r.MAX_DTL_LINE_NO = :lineNo, "
			+ "    r.RELEASED_BY_ID = :user, " + "    r.RELEASED_DATE = SYSTIMESTAMP, "
			+ "    r.MODIFIED_DATE = SYSTIMESTAMP, " + "    r.MODIFIED_BY_ID = :user, "
			+ "    r.resultPrintedDate = CASE WHEN r.resultPrintedDate IS NULL THEN CURRENT_TIMESTAMP ELSE r.RESULT_PRINTED_DATE = :resultPrintedDate "
			+ "WHERE r.PATIENT_ID = :patientId " + "AND r.SPECIMEN_NO = :specimenNo "
			+ "AND r.OPERATING_FACILITY_ID = :facilityId", nativeQuery = true)
	void updateRequestDetails(@Param("patientId") String patientId, @Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId, @Param("lineNo") int lineNo, @Param("user") String user,
			@Param("resultPrintedDate") String resultPrintedDate);

	@Query(value = "SELECT r.RELEASED_BY_ID as releasedById, r.RELEASED_DATE as releasedDate, r.RESULT_PRINTED_DATE as resultPrintedDate "
			+ "FROM RL_REQUEST_HEADER r " + "WHERE r.SPECIMEN_NO = :specimenNo "
			+ "AND r.OPERATING_FACILITY_ID = :facilityId", nativeQuery = true)
	Map<String, Object> findRequestHeaderDetails(@Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId);

	@Query(value = """
			    SELECT EPISODE_TYPE as episodeType,
			    SOURCE_TYPE as sourceType,
			    SOURCE_CODE as sourceCode,
			    URGENT_INDICATOR as urgentIndicator
			    FROM RL_REQUEST_HEADER
			    WHERE SPECIMEN_NO = :specimenNo AND
			    OPERATING_FACILITY_ID = :facilityId
			""", nativeQuery = true)
	Map<String, Object> findEpisodeType(String specimenNo, String facilityId);

	@Query("SELECT r FROM RlRequestHeader r WHERE r.specimenNo = :specimenNo AND r.operatingFacilityId = :facilityId")
	Optional<RlRequestHeader> findBySpecimenNoAndOperatingFacilityId(@Param("specimenNo") Long specimenNo,
			@Param("facilityId") String facilityId);

	@Query(value = """
			SELECT * FROM RL_REQUEST_HEADER
			WHERE ((COALESCE(STATUS,'O') IN ('O','H') AND :p_stage='O')
			or specimen_no in
			 (SELECT specimen_no from RL_TECHNICIAN_REVIEW where section_code= :pSectionCode AND :p_stage='R1')
			or specimen_no in
			(select specimen_no from RL_NORMAL_REVIEW where section_code= :pSectionCode AND :p_stage='R2')
			or specimen_no in
			 (select specimen_no from RL_ABNORMAL_REVIEW where section_code= :pSectionCode AND :p_stage='R3'))
			and section_code= :pSectionCode AND URGENT_INDICATOR=DECODE(:pUrgentIndicator,'A',URGENT_INDICATOR,:pUrgentIndicator)
			and nvl(CANCELLED_YN,'N')='N'
			and specimen_no =COALESCE(CAST(:vSpecNo AS NUMBER),specimen_no) order by URGENT_INDICATOR""", nativeQuery = true)
	List<RequestHeader> getListofRequestHeader(@Param("pSectionCode") String pSectionCode,
			@Param("pUrgentIndicator") String pUrgentIndicator, @Param("vSpecNo") String vSpecNo,
			@Param("p_stage") String pStage);

	@Query(value = """
		    SELECT b.specimen_no, test_code, NVL(group_test_yn, 'N') group_test_yn, RESULT_STATUS
 		    FROM rl_request_detail b
 		    WHERE b.SPECIMEN_NO = :specimenNo
 		      AND (
 		          (NVL(result_status, 'O') IN ('O', 'H', 'A')
 		           AND p_stage = 'O'
 		           AND specimen_no NOT IN (SELECT specimen_no FROM RL_TECHNICIAN_REVIEW WHERE section_code = :pSectionCode)
 		           AND specimen_no NOT IN (SELECT specimen_no FROM RL_NORMAL_REVIEW WHERE section_code = :pSectionCode)
 		           AND specimen_no NOT IN (SELECT specimen_no FROM RL_ABNORMAL_REVIEW WHERE section_code = :pSectionCode))
 		          OR specimen_no IN (SELECT specimen_no FROM RL_TECHNICIAN_REVIEW WHERE section_code = :pSectionCode AND p_stage = 'R1')
 		          OR specimen_no IN (SELECT specimen_no FROM RL_NORMAL_REVIEW WHERE section_code = :pSectionCode AND p_stage = 'R2')
 		          OR specimen_no IN (SELECT specimen_no FROM RL_ABNORMAL_REVIEW WHERE section_code = :pSectionCode AND p_stage = 'R3')
 		      )
 		      AND NVL(result_status, 'O') IN ('O', 'H', 'A')
 		      AND NVL(CANCELLED_YN, 'N') = 'N'
 		      AND test_code = COALESCE(:testCode, test_code)
 		""", nativeQuery = true)
	List<Map<String, Object>> findBySpecimenNoAndResultStatusAndTestCode(@Param("specimenNo") Long specimenNo,
																		 @Param("pSectionCode") String pSectionCode,
																		 @Param("testCode") String testCode);

	@Query(value = "   SELECT SPECIMEN_NO " +
			"      FROM RL_REQUEST_HEADER " +
			"     WHERE SPECIMEN_NO  = :specimenNo" +
			"       AND OPERATING_FACILITY_ID = :facilityId" +
			"       AND SECTION_CODE IN " +
			"                               (SELECT section_code " +
			"                                FROM RL_USER_DEPT " +
			"                                WHERE OPERATING_FACILITY_ID = :facilityId" +
			"                                AND user_id = :userId) ", nativeQuery = true)
	String getSpecimenNumberForWhodoneIt(@Param("specimenNo") String specimenNo,
										 @Param("facilityId") String facilityId,
										 @Param("userId")String userId);

	@Query("select r from RequestHeader r where r.specimenNo=:specimenNo and r.sectionCode=:sectionCode and r.patientId=:patientId and r.operatingFacilityId=:facilityId ")
	RequestHeader getFromRequestHeader(Long specimenNo, String sectionCode, String patientId, String facilityId);
	
	@Query(value = "SELECT ORDER_ID FROM RL_REQUEST_HEADER " + "WHERE SPECIMEN_NO = :specimenNo "
			+ "AND OPERATING_FACILITY_ID = :facilityId " + "AND SECTION_CODE = :sectionCode", nativeQuery = true)
	String findOrderId(@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId,
			@Param("sectionCode") String sectionCode);
			
	@Query(value = "SELECT * FROM RL_REQUEST_HEADER WHERE SPECIMEN_NO = :specimenNo AND OPERATING_FACILITY_ID = :facilityId", nativeQuery = true)
	Optional<RequestHeader> getSpecimenDetailsBySpecimenNo(@Param("specimenNo") String specimenNo , @Param("facilityId") String facilityId);

	Optional<RequestHeader> findById(Long specimenNo);
	
	@Query(value = "SELECT new com.result.dto.SpecimenPriorityDTO(" + "   CASE WHEN r.urgentIndicator = 'S' THEN '1' "
			+ "        WHEN r.urgentIndicator = 'U' THEN '2' " + "        WHEN r.urgentIndicator = 'R' THEN '3' "
			+ "        ELSE '0' END, r.specimenNo) " + "FROM RlRequestHeader r " + "WHERE r.requestCheck = 'R' "
			+ "  AND r.sectionCode = :sectionCode " + "  AND r.specimenNo > :rspNo " + "  AND r.specimenNo IN ("
			+ "    SELECT ow.specimenNo FROM RL_OUTSTANDING_WORK ow "
			+ "    WHERE ow.operatingFacility.id = :facilityId " + "      AND ow.specimenNo NOT IN ("
			+ "        SELECT tr.specimenNo FROM RlTechnicianReview tr WHERE tr.operatingFacility.id = :facilityId "
			+ "        UNION "
			+ "        SELECT ar.specimenNo FROM RlAbnormalReview ar WHERE ar.operatingFacility.id = :facilityId "
			+ "        UNION "
			+ "        SELECT nr.specimenNo FROM RlNormalReview nr WHERE nr.operatingFacility.id = :facilityId "
			+ "      ) " + "      AND ow.sectionCode = :sectionCode "
			+ "      AND NVL(ow.performSiteCode, '!!!!') = COALESCE(:performSiteCode, '!!!!')" + "  ) "
			+ "  AND r.specimenNo IN (" + "    SELECT tr.id.specimenNo FROM RlTestResult tr "
			+ "    JOIN RlOutstWorkGroupDtl owg ON tr.testCode = owg.testCode "
			+ "    WHERE tr.id.patientId = r.patientId " + "      AND tr.id.operatingFacility.id = :facilityId "
			+ "      AND owg.operatingFacility.id = :facilityId " + "      AND owg.outstWorkGroupCode = :workGroupCode "
			+ ") " + "ORDER BY 1, 2 " + "FETCH FIRST 1 ROWS ONLY", nativeQuery = true)
	Optional<SpecimenPriorityDTO> findNextSpecimen(@Param("sectionCode") String sectionCode,
			@Param("rspNo") String rspNo, @Param("facilityId") String facilityId,
			@Param("performSiteCode") String performSiteCode, @Param("workGroupCode") String workGroupCode);

	@Query("Select resultReleaseTypeInd from RlTestResult Where id.specimenNo= :specimenNo")
	String findReleaseTypeIndById(@Param("specimenNo") Long specimenNo);

	@Query("SELECT r.orderId FROM RequestHeader r WHERE r.specimenNo = :specimenNo")
	Optional<String> findOrderIdBySpecimenNo(@Param("specimenNo") Long specimenNo);
	
	@Query("SELECT r.orderTypeCode FROM RequestHeader r WHERE r.specimenNo = :specimenNo")
	Optional<String> findOrderTypeCodeBySpecimenNo(@Param("specimenNo") Long specimenNo);
	
	@Query(value = "UPDATE RL_REQUEST_HEADER  SET status = 'H' WHERE  specimen_no = :specimenNo AND operating_facility_id = :facilityId", nativeQuery = true)
	void updateStausBySpecimenNoAndOperatingFacilityId(@Param("specimenNo") Long specimenNo,
			@Param("facilityId") String facilityId);
	
	@Transactional
	@Query(value = "SELECT * FROM RL_REQUEST_HEADER WHERE specimen_no = :specimen_no AND operating_facility_id = :p_facility_id FOR UPDATE OF status", nativeQuery = true)
	Optional<RequestHeader> lockStatusForUpdate(@Param("specimen_no") Long specimenNo,
			@Param("p_facility_id") String facilityId);
	@Query(value = """
        SELECT SOURCE_CODE as sourceCode,
               SPEC_REGD_DATE_TIME as specRegdDateTime,
               PATIENT_ID as patientId,
               STATUS as status,
               EPISODE_TYPE as episodeType,
               REQUEST_COMMENT_CODE1 as requestCommentCode1,
               REQUEST_COMMENT_CODE2 as requestCommentCode2,
               REQUEST_COMMENT_CODE3 as requestCommentCode3,
               REQUEST_COMMENT_DESC1 as requestCommentDesc1,
               REQUEST_COMMENT_DESC2 as requestCommentDesc2,
               REQUEST_COMMENT_DESC3 as requestCommentDesc3,
               ORDER_ID as orderId,
               ORDER_TYPE_CODE as orderTypeCode,
               NVL(CANCELLED_YN, 'N') as cancelledYn,
               CATEGORY_CODE as categoryCode, 
               CATEGORY_NUMBER as categoryNumber,
               CATEGORY_YEAR as categoryYear
        FROM RL_REQUEST_HEADER
        WHERE SPECIMEN_NO = :specimenNo
          AND OPERATING_FACILITY_ID = :facilityId
          AND SECTION_CODE = :sectionCode
          AND NVL(perform_site_code, '!!!!') = 
              CASE 
                  WHEN :locAccessType IN ('SA', 'SS') THEN :performSiteCode
                  ELSE NVL(:performSiteCode, NVL(perform_site_code, '!!!!'))
              END
    """, nativeQuery = true)
	Map<String, Object> findRequestHeaderDetails(@Param("specimenNo") String specimenNo,
												 @Param("facilityId") String facilityId,
												 @Param("sectionCode") String sectionCode,
												 @Param("locAccessType") String locAccessType,
												 @Param("performSiteCode") String performSiteCode);

	
	@Query(value = "SELECT SECTION_LOC_ACCESS_TYPE FROM RL_USER_DEPT WHERE  OPERATING_FACILITY_ID = :facilityId AND USER_ID = :user AND SECTION_CODE = :sectionCode", nativeQuery = true)
	String findLocationAccessBySectionCodeAndUser(@Param("facilityId") String facilityId,
			@Param("user") String user, @Param("sectionCode") String sectionCode);
	@Query(value = "SELECT ANATOMY_USER_MARKER_CODE FROM RL_REQUEST_HEADER WHERE PATIENT_ID = :patientId AND SPECIMEN_NO = :specimenNo AND OPERATING_FACILITY_ID = :facilityId", nativeQuery = true)
	String findAnatomyUserMarkerCode(@Param("patientId") String patientId, @Param("specimenNo") Long specimenNo, @Param("facilityId") String facilityId);

	@Modifying
	@Transactional
	@Query(value = "UPDATE RL_REQUEST_HEADER SET ANATOMY_USER_MARKER_CODE = :anatomyUserMarkerCode, MODIFIED_DATE = SYSDATE, MODIFIED_BY_ID = :userId, MODIFIED_AT_WS_NO = :wsNo, MODIFIED_FACILITY_ID = :facilityId WHERE PATIENT_ID = :patientId AND SPECIMEN_NO = :specimenNo AND OPERATING_FACILITY_ID = :facilityId", nativeQuery = true)
	void updateAnatomyUserMarkerCode(@Param("anatomyUserMarkerCode") String anatomyUserMarkerCode, @Param("patientId") String patientId, @Param("specimenNo") Long specimenNo, @Param("facilityId") String facilityId, @Param("wsNo") String wsNo, @Param("userId") String userId);

	@Query("SELECT r FROM RlRequestHeader r WHERE r.specimenNo = :specimenNo AND r.sectionCode = :sectionCode AND r.patientId = :patientId AND r.operatingFacilityId = :facilityId")
	RlRequestHeader findBySpecimenNoAndSectionCodeAndPatientIdAndFacilityId(@Param("specimenNo") String specimenNo,
																			@Param("sectionCode") String sectionCode,
																			@Param("patientId") String patientId,
																			@Param("facilityId") String facilityId);


	@Query(value = """
    SELECT SPECIMEN_NO
    FROM RL_REQUEST_HEADER
    WHERE CATEGORY_NUMBER = :categoryNumber
    AND CATEGORY_YEAR = :categoryYear
    AND CATEGORY_CODE = :categoryCode
    AND OPERATING_FACILITY_ID = :facilityId
    """, nativeQuery = true)
	Optional<Long> findSpecimenNoByCategory(@Param("categoryNumber") String categoryNumber,
											@Param("categoryYear") String categoryYear,
											@Param("categoryCode") String categoryCode,
											@Param("facilityId") String facilityId);
	
	@Query("select r from RequestHeader r where r.specimenNo=:specimenNo ")
	RequestHeader getRequestHeaderBySpecimenNo(Long specimenNo);

	@Query("SELECT COALESCE(r.orderedFacilityId, r.operatingFacilityId) FROM RlRequestHeader r WHERE r.specimenNo = :specimenNo AND r.operatingFacilityId = :facility")
	String findOrdFacilityId(@Param("specimenNo") String specimenNo, @Param("facility") String facility);

	@Query(
			value = """
        SELECT
            TRUNC(((SYSDATE - r.spec_regd_date_time) * 24 * 60))
        FROM
            rl_request_header r
        WHERE
            r.specimen_no = :specimenNo
            AND r.operating_facility_id = :facilityId
            AND r.patient_id = :patientId
            AND r.section_code = :sectionCode
        """,
			nativeQuery = true
	)
	Object[] findSpecimenTat(
			@Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId,
			@Param("patientId") String patientId,
			@Param("sectionCode") String sectionCode
	);


	@Query(value = "SELECT STATUS, RESULTS_SENT_YN FROM RL_REQUEST_HEADER " +
			"WHERE PATIENT_ID = :patientId " +
			"AND SPECIMEN_NO = :specimenNo " +
			"AND OPERATING_FACILITY_ID = :facilityId " +
			"FOR UPDATE OF STATUS", nativeQuery = true)
	Object[] findRequestHeaderForUpdate(
			@Param("patientId") String patientId,
			@Param("specimenNo") Long specimenNo,
			@Param("facilityId") String facilityId);

	@Modifying
	@Transactional
	@Query(value = "UPDATE RL_REQUEST_HEADER " +
			"SET STATUS = 'R', " +
			"MAX_DTL_LINE_NO = :maxDtlLineNo, " +
			"MODIFIED_DATE = CURRENT_TIMESTAMP, " +
			"MODIFIED_BY_ID = :currentUser, " +
			"RELEASED_DATE = CURRENT_TIMESTAMP, " +
			"RELEASED_BY_ID = :currentUser, " +
			"RESULT_PRINTED_DATE = CASE WHEN RESULT_PRINTED_DATE IS NULL THEN CURRENT_TIMESTAMP ELSE RESULT_PRINTED_DATE END, " +
			"MODIFIED_AT_WS_NO = :wsNo, " +
			"MODIFIED_FACILITY_ID = :facilityId " +
			"WHERE PATIENT_ID = :patientId " +
			"AND SPECIMEN_NO = :specimenNo " +
			"AND OPERATING_FACILITY_ID = :facilityId", nativeQuery = true)
	int updateToResultedStatus(
			@Param("patientId") String patientId,
			@Param("specimenNo") Long specimenNo,
			@Param("facilityId") String facilityId,
			@Param("maxDtlLineNo") Long maxDtlLineNo,
			@Param("currentUser") String currentUser,
			@Param("wsNo") String wsNo);

	@Modifying
	@Transactional
	@Query(value = "UPDATE RL_REQUEST_HEADER " +
			"SET STATUS = 'O', " +
			"MAX_DTL_LINE_NO = :maxDtlLineNo, " +
			"RELEASED_DATE = CURRENT_TIMESTAMP, " +
			"RELEASED_BY_ID = :currentUser, " +
			"MODIFIED_DATE = CURRENT_TIMESTAMP, " +
			"MODIFIED_BY_ID = :currentUser, " +
			"MODIFIED_AT_WS_NO = :wsNo, " +
			"MODIFIED_FACILITY_ID = :facilityId " +
			"WHERE PATIENT_ID = :patientId " +
			"AND SPECIMEN_NO = :specimenNo " +
			"AND OPERATING_FACILITY_ID = :facilityId", nativeQuery = true)
	int updateToOtherStatus(
			@Param("patientId") String patientId,
			@Param("specimenNo") Long specimenNo,
			@Param("facilityId") String facilityId,
			@Param("maxDtlLineNo") Long maxDtlLineNo,
			@Param("currentUser") String currentUser,
			@Param("wsNo") String wsNo);

	@Query(value = "SELECT max_dtl_line_no " +
			"FROM RL_REQUEST_HEADER " +
			"WHERE SPECIMEN_NO = :specimenNo " +
			"AND OPERATING_FACILITY_ID = :facilityId " +
			"AND SECTION_CODE = :sectionCode " +
			"AND NVL(perform_site_code, '!!!!') = " +
			"CASE WHEN :locationAccessType IN ('SA', 'SS') THEN :performSiteCode " +
			"ELSE NVL(:performSiteCode, NVL(perform_site_code, '!!!!')) END",
			nativeQuery = true)
	Long findMaxDtlLineNo(
			@Param("specimenNo") Long specimenNo,
			@Param("facilityId") String facilityId,
			@Param("sectionCode") String sectionCode,
			@Param("locationAccessType") String locationAccessType,
			@Param("performSiteCode") String performSiteCode);
	
	@Query(value = """
	        SELECT COUNT(r)
	          FROM RlRequestHeader r
	         WHERE r.reportingPathologistId = :userId
	           AND r.reportingFacilityId IS NOT NULL
	           AND COALESCE(r.cancelled, '!') = 'N'
	           AND COALESCE(r.status,'!') NOT IN ('R','P')
	        """)
	    long countMultiFacilityRequests(@Param("userId") Long userId);

	/**
	 * Find a specimen by number and facility ID.
	 * Used for the CHECK_VALID_SPECIMEN procedure implementation.
	 *
	 * @param specimenNo The specimen number to find
	 * @param facilityId The facility ID
	 * @return Optional containing the found specimen number
	 */
	@Query("SELECT rh.specimenNo FROM RlRequestHeader rh " +
		   "WHERE rh.specimenNo = :specimenNo " +
		   "AND rh.operatingFacilityId = :facilityId")
	Optional<Long> findSpecimenByNumberAndFacility(
			@Param("specimenNo") Long specimenNo, 
			@Param("facilityId") String facilityId);

	@Query("SELECT r.donorSpecimen FROM RequestHeader r WHERE r.specimenNo = :specimenNo")
	String findDonorSpecimenBySpecimenNo(@Param("specimenNo") String specimenNo);

	@Query(value = """
			  SELECT SOURCE_CODE,SPEC_REGD_DATE_TIME,
			         PATIENT_ID,STATUS,EPISODE_TYPE,EPISODE_TYPE,
			         REQUEST_COMMENT_CODE1,REQUEST_COMMENT_CODE2,
			         REQUEST_COMMENT_CODE3,
			         REQUEST_COMMENT_DESC1,REQUEST_COMMENT_DESC2,
			         REQUEST_COMMENT_DESC3,
						ORDER_ID,
					ORDER_TYPE_CODE,
			  NVL(CANCELLED_YN,'N'),
			   CATEGORY_CODE,
			  CATEGORY_NUMBER,
			  CATEGORY_YEAR,
			  ANATOMY_USER_MARKER_CODE

			  FROM RL_REQUEST_HEADER
			  WHERE SPECIMEN_NO = :specimenNo
			    AND OPERATING_FACILITY_ID = :facilityId
			    AND SECTION_CODE = :sectionCode
			 AND nvl(:performSiteCode,'!!!!') = decode(:locAccessType,'SA',:performSiteCode,
			 								                                                       'SS',:performSiteCode,
			         nvl(:performSiteCode,nvl(:performSiteCode,'!!!!')))

			""", nativeQuery = true)
	List<Object[]> getSpecimenDetails(
			@Param("specimenNo") Long specimenNo,
			@Param("facilityId") String facilityId,
			@Param("sectionCode") String sectionCode,
			@Param("locAccessType") String locAccessType,
			@Param("performSiteCode") String performSiteCode);

	@Query(value = """
    SELECT r.CATEGORY_CODE,
           r.CATEGORY_YEAR,
           r.CATEGORY_NUMBER
    FROM RL_REQUEST_HEADER r
    WHERE r.SPECIMEN_NO = :specimenNo
      AND r.OPERATING_FACILITY_ID = :facilityId
    """, nativeQuery = true)
	Object[] findCategoryBySpecimenNo(
			@Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId
	);

	@Modifying
	@Transactional
	@Query(value = """
			UPDATE RL_REQUEST_HEADER
          SET STATUS = 'R',
						  max_dtl_line_no = :maxDtlLineNo,
				      RELEASED_BY_ID = :currentUser,
				      RELEASED_DATE = :resultPrintedDate,
				      MODIFIED_DATE = :resultPrintedDate,
				      MODIFIED_BY_ID = :currentUser,
				      result_printed_date =:resultPrintedDate
          WHERE PATIENT_ID = :patientId 
	  			AND   SPECIMEN_NO = :specimenNo
				  AND   OPERATING_FACILITY_ID = :facilityId
			""", nativeQuery = true)
	int updateToRHForResultedStatus(
			@Param("patientId") String patientId,
			@Param("specimenNo") Long specimenNo,
			@Param("facilityId") String facilityId,
			@Param("maxDtlLineNo") Long maxDtlLineNo,
			@Param("currentUser") String currentUser,
			@Param("resultPrintedDate") Date resultPrintedDate);

	@Modifying
	@Transactional
	@Query(value = """
			UPDATE RL_REQUEST_HEADER
          SET STATUS = 'O',
						  max_dtl_line_no = :maxDtlLineNo,
				      RELEASED_BY_ID = :currentUser,
				      RELEASED_DATE = :resultPrintedDate,
				      MODIFIED_DATE = :resultPrintedDate,
				      MODIFIED_BY_ID = :currentUser
          WHERE PATIENT_ID = :patientId 
	  			AND   SPECIMEN_NO = :specimenNo
				  AND   OPERATING_FACILITY_ID = :facilityId
			""", nativeQuery = true)
	int updateToRHForOtherStatus(
			@Param("patientId") String patientId,
			@Param("specimenNo") Long specimenNo,
			@Param("facilityId") String facilityId,
			@Param("maxDtlLineNo") Long maxDtlLineNo,
			@Param("currentUser") String currentUser,
			@Param("resultPrintedDate") Date resultPrintedDate);
	@Query(value = """
    SELECT * FROM RL_REQUEST_HEADER
    WHERE SPECIMEN_NO = :specimenNo
      AND OPERATING_FACILITY_ID = :facilityId
      AND SECTION_CODE = :sectionCode
      AND NVL(PERFORM_SITE_CODE, '!!!!') =
          CASE :locAccessType
            WHEN 'SA' THEN :performSiteCode
            WHEN 'SS' THEN :performSiteCode
            ELSE NVL(:performSiteCode, NVL(PERFORM_SITE_CODE, '!!!!'))
          END
    """,
			nativeQuery = true)
	Optional<RequestHeader> findRequestHeaderByCustomFilter(
			@Param("specimenNo") Long specimenNo,
			@Param("facilityId") String facilityId,
			@Param("sectionCode") String sectionCode,
			@Param("locAccessType") String locAccessType,
			@Param("performSiteCode") String performSiteCode
	);

	@Query("""
    SELECT COUNT(r) FROM RlRequestHeader r 
    WHERE r.operatingFacilityId = :operatingFacilityId 
      AND r.specimenNo = :specimenNo 
      AND r.reportingPathologistId = :userId 
      AND r.reportingFacilityId = :reportFaciId 
      AND r.reportingFacilityId IS NOT NULL 
      AND COALESCE(r.status, '!') NOT IN ('R', 'P')
""")
	long countByConditionsWithReportingFacilityId(
			@Param("operatingFacilityId") String operatingFacilityId,
			@Param("specimenNo") Long specimenNo,
			@Param("userId") String userId,
			@Param("reportFaciId") String reportFaciId
	);

	@Query("""
				SELECT COUNT(specimenNo)
						    FROM RlRequestHeader
						    WHERE operatingFacilityId = :facilityId
						    AND specimenNo=:specimenNo
			""")
	long countSpecimenNoByOperatingFacilityId(@Param("facilityId") String facilityId, @Param("specimenNo") Long specimenNo);


	@Query("""
    SELECT COUNT(r) FROM RlRequestHeader r
    WHERE r.operatingFacilityId = :operatingFacilityId 
      AND r.specimenNo = :specimenNo 
      AND COALESCE(r.reportingPathologistId, :userId) = :userId 
      AND COALESCE(r.reportingFacilityId, :facilityId) = :facilityId 
      AND COALESCE(r.status, '!') NOT IN ('R', 'P')
""")
	long countBySpecimenWithDefaults(
			@Param("operatingFacilityId") String operatingFacilityId,
			@Param("specimenNo") Long specimenNo,
			@Param("userId") String userId,
			@Param("facilityId") String facilityId
	);

	@Query("SELECT COALESCE(bill, 'N') as billYn FROM  RequestHeader where specimenNo =:specimenNo AND operatingFacilityId =:operatingFacilityId")
	String getBillYnStatus(Long specimenNo,String operatingFacilityId);

	@Query("SELECT r.status FROM RlRequestHeader r WHERE r.specimenNo = :specimenNo")
	Optional<String> findStatusBySpecimenNo(String specimenNo);

	@Modifying
	@Query(value = " UPDATE RL_REQUEST_HEADER SET PRIORITY_YN = :priority WHERE SPECIMEN_NO= :specimenNo ", nativeQuery = true)
	void updatePriorityStatus(@Param("priority") String priority,
							  @Param("specimenNo") String specimenNo);

	@Query("SELECT rtr.id.testCode " +
			"FROM RlTestResult rtr " +
			"JOIN RequestHeader rrh ON rtr.id.specimenNo = rrh.specimenNo " +
			"WHERE rtr.id.operatingFacilityId = :facilityId " +
			"AND rtr.id.specimenNo = :specimenNo " +
			"AND rtr.id.patientId = :patientId " +
			"AND (rtr.status IS NULL OR rtr.status <> 'R')")
	List<String> findTestCodesBySpecimenNoAndFacilityId(@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId, @Param("patientId") String patientId);

	@Query(value = """
        SELECT
            NVL (ordered_facility_id,
            operating_facility_id),
            TO_CHAR (encounter_id)
        FROM
            rl_request_header
        WHERE
            operating_facility_id = :operatingFacilityId
            AND specimen_no = :specimenNo
        """, nativeQuery = true)
	Object[] findOrderFacilityIdAndEncounterId(@Param("specimenNo") String specimenNo,
											   @Param("operatingFacilityId") String operatingFacilityId);



	@Query("SELECT rtr.id.testCode " +
			"FROM RlTestResult rtr " +
			"JOIN RequestHeader rrh ON rtr.id.specimenNo = rrh.specimenNo " +
			"WHERE rtr.id.operatingFacilityId = :facilityId " +
			"AND rtr.id.specimenNo = :specimenNo " +
			"AND rtr.id.patientId = :patientId")
	List<String> findTestCodesBySpecimenNoAndFacilityIdWhenModifyKeyIsEnable(@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId, @Param("patientId") String patientId);


	@Query("SELECT new com.result.dto.GetTestCodeAndStatusDTO(rtr.id.testCode, rtr.status) " +
			"FROM RlTestResult rtr " +
			"JOIN RlRequestHeader rrh ON rtr.id.specimenNo = rrh.specimenNo " +
			"WHERE rtr.id.specimenNo = :specimenNo " +
			"AND rtr.id.patientId = :patientId " +
			"AND rtr.id.operatingFacilityId = :facilityId")
	List<GetTestCodeAndStatusDTO> findTestCodesAndStatusBySpecimenNoAndFacilityId(@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId, @Param("patientId") String patientId);


}
