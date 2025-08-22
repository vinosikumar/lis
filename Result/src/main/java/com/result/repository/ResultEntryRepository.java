package com.result.repository;

import java.util.List;
import java.util.Optional;

import com.result.model.RequestHeader;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ResultEntryRepository extends JpaRepository<RequestHeader, String> {

	@Query(value = """
			SELECT * FROM (
			    SELECT
			        r.SPECIMEN_NO,
			        r.SPEC_REGD_DATE_TIME,
			        r.PATIENT_ID,
			        r.EPISODE_TYPE,
			        r.SOURCE_CODE,
			        r.URGENT_INDICATOR,
			        r.CATEGORY_CODE,
			        r.CATEGORY_YEAR,
			        r.CATEGORY_NUMBER,
			        pm.SHORT_NAME AS ND_LONG_NAME,
			        CASE
			            WHEN pm.SEX = 'F' THEN 'Female'
			            WHEN pm.SEX = 'M' THEN 'Male'
			            ELSE 'UNKNOWN'
			        END AS ND_SEX,
			        NVL(
			            (SELECT MAX(UNIT_NO)	
			             FROM BD_LAB_SCREEN_GROUP_DTL b
			             WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
			               AND b.PERFORMING_FACILITY_ID = :facilityId),
			            (SELECT MAX(UNIT_NO)
			             FROM BT_LAB_SCREEN_GROUP_DTL bt
			             WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
			               AND bt.PERFORMING_FACILITY_ID = :facilityId)
			        ) AS ND_UNIT_NO
			    FROM RL_REQUEST_HEADER r
			    LEFT JOIN ( SELECT PATIENT_ID, SHORT_NAME, SEX FROM RL_PATIENT_MAST UNION SELECT PATIENT_ID, SHORT_NAME, SEX FROM MP_PATIENT_MAST ) pm
			      ON r.PATIENT_ID = pm.PATIENT_ID
			    WHERE r.OPERATING_FACILITY_ID = :facilityId
			      AND r.SECTION_CODE = :sectionCode
			      AND (:priority IS NULL OR :priority IN ('A') OR r.URGENT_INDICATOR = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', r.URGENT_INDICATOR))
			      AND (:searchKeyword IS NULL
			           OR r.PATIENT_ID LIKE '%' || :searchKeyword || '%'
			           OR EXISTS (
			               SELECT 1
			               FROM BD_LAB_SCREEN_GROUP_DTL b
			               WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND UPPER(b.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
			                 AND b.PERFORMING_FACILITY_ID = :facilityId
			           )
			           OR EXISTS (
			               SELECT 1
			               FROM BT_LAB_SCREEN_GROUP_DTL bt
			               WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND UPPER(bt.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
			                 AND bt.PERFORMING_FACILITY_ID = :facilityId
			           ))
			      AND (:workGroupCode IS NULL
			           OR r.SPECIMEN_NO IN (
			               SELECT a.SPECIMEN_NO
			               FROM RL_TEST_RESULT a
			               JOIN RL_OUTST_WORK_GROUP_DTL b
			                 ON a.TEST_CODE = b.TEST_CODE
			                AND a.OPERATING_FACILITY_ID = b.OPERATING_FACILITY_ID
			               WHERE a.PATIENT_ID = r.PATIENT_ID
			                 AND a.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND NVL(a.CANCELLED_YN, 'N') <> 'Y'
			                 AND a.OPERATING_FACILITY_ID = :facilityId
			                 AND b.OUTST_WORK_GROUP_CODE = :workGroupCode
			           ))
			      AND (:locationAccessType NOT IN ('SA', 'SS') OR NVL(r.PERFORM_SITE_CODE, '!!!!') = :performSiteCode)
			      AND (
			           (:performSiteCode IS NULL)
			           OR (:performSiteCode IS NOT NULL AND r.PERFORM_SITE_CODE = :performSiteCode)
			      )
			      AND r.SPECIMEN_NO IN (
			          SELECT SPECIMEN_NO
			          FROM RL_OUTSTANDING_WORK
			          WHERE OPERATING_FACILITY_ID = :facilityId
			            AND SECTION_CODE = :sectionCode
			            AND SPECIMEN_NO NOT IN (
			                SELECT SPECIMEN_NO FROM RL_TECHNICIAN_REVIEW WHERE OPERATING_FACILITY_ID = :facilityId
			                UNION
			                SELECT SPECIMEN_NO FROM RL_ABNORMAL_REVIEW WHERE OPERATING_FACILITY_ID = :facilityId
			                UNION
			                SELECT SPECIMEN_NO FROM RL_NORMAL_REVIEW WHERE OPERATING_FACILITY_ID = :facilityId
			            )
			      )
			) sorted_result
			ORDER BY
			    CASE
			      WHEN sorted_result.URGENT_INDICATOR IS NULL OR sorted_result.URGENT_INDICATOR = '' THEN 4
			      WHEN sorted_result.URGENT_INDICATOR = 'S' THEN 1
			      WHEN sorted_result.URGENT_INDICATOR = 'U' THEN 2
			      WHEN sorted_result.URGENT_INDICATOR = 'R' THEN 3
			      ELSE 4
			    END ASC
			""", nativeQuery = true, countQuery = """
			SELECT COUNT(*) FROM (
			    SELECT
			        r.SPECIMEN_NO,
			        r.SPEC_REGD_DATE_TIME,
			        r.PATIENT_ID,
			        r.EPISODE_TYPE,
			        r.SOURCE_CODE,
			        r.URGENT_INDICATOR,
			        r.CATEGORY_CODE,
			        r.CATEGORY_YEAR,
			        r.CATEGORY_NUMBER,
			        pm.SHORT_NAME AS ND_LONG_NAME,
			        CASE
			            WHEN pm.SEX = 'F' THEN 'Female'
			            WHEN pm.SEX = 'M' THEN 'Male'
			            ELSE 'UNKNOWN'
			        END AS ND_SEX,
			        NVL(
			            (SELECT MAX(UNIT_NO)
			             FROM BD_LAB_SCREEN_GROUP_DTL b
			             WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
			               AND b.PERFORMING_FACILITY_ID = :facilityId),
			            (SELECT MAX(UNIT_NO)
			             FROM BT_LAB_SCREEN_GROUP_DTL bt
			             WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
			               AND bt.PERFORMING_FACILITY_ID = :facilityId)
			        ) AS ND_UNIT_NO
			    FROM RL_REQUEST_HEADER r
			    LEFT JOIN ( SELECT PATIENT_ID, SHORT_NAME, SEX FROM RL_PATIENT_MAST UNION SELECT PATIENT_ID, SHORT_NAME, SEX FROM MP_PATIENT_MAST ) pm
			      ON r.PATIENT_ID = pm.PATIENT_ID
			    WHERE r.OPERATING_FACILITY_ID = :facilityId
			      AND r.SECTION_CODE = :sectionCode
			      AND (:priority IS NULL OR :priority IN ('A') OR r.URGENT_INDICATOR = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', r.URGENT_INDICATOR))
			      AND (:searchKeyword IS NULL
			           OR r.PATIENT_ID LIKE '%' || :searchKeyword || '%'
			           OR EXISTS (
			               SELECT 1
			               FROM BD_LAB_SCREEN_GROUP_DTL b
			               WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND UPPER(b.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
			                 AND b.PERFORMING_FACILITY_ID = :facilityId
			           )
			           OR EXISTS (
			               SELECT 1
			               FROM BT_LAB_SCREEN_GROUP_DTL bt
			               WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND UPPER(bt.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
			                 AND bt.PERFORMING_FACILITY_ID = :facilityId
			           ))
			      AND (:workGroupCode IS NULL
			           OR r.SPECIMEN_NO IN (
			               SELECT a.SPECIMEN_NO
			               FROM RL_TEST_RESULT a
			               JOIN RL_OUTST_WORK_GROUP_DTL b
			                 ON a.TEST_CODE = b.TEST_CODE
			                AND a.OPERATING_FACILITY_ID = b.OPERATING_FACILITY_ID
			               WHERE a.PATIENT_ID = r.PATIENT_ID
			                 AND a.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND NVL(a.CANCELLED_YN, 'N') <> 'Y'
			                 AND a.OPERATING_FACILITY_ID = :facilityId
			                 AND b.OUTST_WORK_GROUP_CODE = :workGroupCode
			           ))
			      AND (:locationAccessType NOT IN ('SA', 'SS') OR NVL(r.PERFORM_SITE_CODE, '!!!!') = :performSiteCode)
			      AND (
			           (:performSiteCode IS NULL)
			           OR (:performSiteCode IS NOT NULL AND r.PERFORM_SITE_CODE = :performSiteCode)
			      )
			      AND r.SPECIMEN_NO IN (
			          SELECT SPECIMEN_NO
			          FROM RL_OUTSTANDING_WORK
			          WHERE OPERATING_FACILITY_ID = :facilityId
			            AND SECTION_CODE = :sectionCode
			            AND SPECIMEN_NO NOT IN (
			                SELECT SPECIMEN_NO FROM RL_TECHNICIAN_REVIEW WHERE OPERATING_FACILITY_ID = :facilityId
			                UNION
			                SELECT SPECIMEN_NO FROM RL_ABNORMAL_REVIEW WHERE OPERATING_FACILITY_ID = :facilityId
			                UNION
			                SELECT SPECIMEN_NO FROM RL_NORMAL_REVIEW WHERE OPERATING_FACILITY_ID = :facilityId
			            )
			      )
			)
			""")
	Page<Object[]> 	getListOfSpecimenResults(@Param("facilityId") String facilityId,
											   @Param("sectionCode") String sectionCode, @Param("priority") String priority,
											   @Param("searchKeyword") String searchKeyword, @Param("workGroupCode") String workGroupCode,
											   @Param("locationAccessType") String locationAccessType, @Param("performSiteCode") String performSiteCode,
											   Pageable pageable);


	@Query(value = """
    SELECT
        COALESCE(r.URGENT_INDICATOR, 'DEFAULT') AS urgentIndicator,
        COUNT(*) AS count
    FROM RL_REQUEST_HEADER r
    LEFT JOIN (
        SELECT PATIENT_ID, SHORT_NAME, SEX FROM RL_PATIENT_MAST
        UNION
        SELECT PATIENT_ID, SHORT_NAME, SEX FROM MP_PATIENT_MAST
    ) pm ON r.PATIENT_ID = pm.PATIENT_ID
    WHERE r.OPERATING_FACILITY_ID = :facilityId
      AND r.SECTION_CODE = :sectionCode
      AND (
           :priority IS NULL OR :priority IN ('A') 
           OR r.URGENT_INDICATOR = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', r.URGENT_INDICATOR)
      )
      AND (
          :searchKeyword IS NULL
          OR r.PATIENT_ID LIKE '%' || :searchKeyword || '%'
          OR EXISTS (
              SELECT 1
              FROM BD_LAB_SCREEN_GROUP_DTL b
              WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
                AND UPPER(b.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
                AND b.PERFORMING_FACILITY_ID = :facilityId
          )
          OR EXISTS (
              SELECT 1
              FROM BT_LAB_SCREEN_GROUP_DTL bt
              WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
                AND UPPER(bt.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
                AND bt.PERFORMING_FACILITY_ID = :facilityId
          )
      )
      AND (
          :workGroupCode IS NULL
          OR r.SPECIMEN_NO IN (
              SELECT a.SPECIMEN_NO
              FROM RL_TEST_RESULT a
              JOIN RL_OUTST_WORK_GROUP_DTL b
                ON a.TEST_CODE = b.TEST_CODE
               AND a.OPERATING_FACILITY_ID = b.OPERATING_FACILITY_ID
              WHERE a.PATIENT_ID = r.PATIENT_ID
                AND a.SPECIMEN_NO = r.SPECIMEN_NO
                AND NVL(a.CANCELLED_YN, 'N') <> 'Y'
                AND a.OPERATING_FACILITY_ID = :facilityId
                AND b.OUTST_WORK_GROUP_CODE = :workGroupCode
          )
      )
      AND (
          :locationAccessType NOT IN ('SA', 'SS') 
          OR NVL(r.PERFORM_SITE_CODE, '!!!!') = :performSiteCode
      )
      AND (
           :performSiteCode IS NULL
           OR r.PERFORM_SITE_CODE = :performSiteCode
      )
      AND r.SPECIMEN_NO IN (
          SELECT SPECIMEN_NO
          FROM RL_OUTSTANDING_WORK
          WHERE OPERATING_FACILITY_ID = :facilityId
            AND SECTION_CODE = :sectionCode
            AND SPECIMEN_NO NOT IN (
                SELECT SPECIMEN_NO FROM RL_TECHNICIAN_REVIEW WHERE OPERATING_FACILITY_ID = :facilityId
                UNION
                SELECT SPECIMEN_NO FROM RL_ABNORMAL_REVIEW WHERE OPERATING_FACILITY_ID = :facilityId
                UNION
                SELECT SPECIMEN_NO FROM RL_NORMAL_REVIEW WHERE OPERATING_FACILITY_ID = :facilityId
            )
      )
    GROUP BY COALESCE(r.URGENT_INDICATOR, 'DEFAULT')
""", nativeQuery = true)
	List<Object[]> getSpecimenUrgentCountsForOutstandingReview(
			@Param("facilityId") String facilityId,
			@Param("sectionCode") String sectionCode,
			@Param("priority") String priority,
			@Param("searchKeyword") String searchKeyword,
			@Param("workGroupCode") String workGroupCode,
			@Param("locationAccessType") String locationAccessType,
			@Param("performSiteCode") String performSiteCode
	);

	@Query(value = """
    SELECT
        COALESCE(r.URGENT_INDICATOR, 'DEFAULT') AS urgentIndicator,
        COUNT(*) AS count
    FROM RL_REQUEST_HEADER r
    LEFT JOIN MP_PATIENT_MAST pm ON r.PATIENT_ID = pm.PATIENT_ID
    WHERE r.OPERATING_FACILITY_ID = :facilityId
      AND r.SECTION_CODE = :sectionCode
      AND (:priority IS NULL OR :priority = 'A' OR r.URGENT_INDICATOR = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', r.URGENT_INDICATOR))
      AND (
          :searchKeyword IS NULL
          OR r.PATIENT_ID LIKE '%' || :searchKeyword || '%'
          OR EXISTS (
              SELECT 1
              FROM BD_LAB_SCREEN_GROUP_DTL b
              WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
                AND UPPER(b.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
                AND b.PERFORMING_FACILITY_ID = :facilityId
          )
          OR EXISTS (
              SELECT 1
              FROM BT_LAB_SCREEN_GROUP_DTL bt
              WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
                AND UPPER(bt.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
                AND bt.PERFORMING_FACILITY_ID = :facilityId
          )
      )
      AND (
          :workGroupCode IS NULL
          OR r.SPECIMEN_NO IN (
              SELECT a.specimen_no
              FROM rl_test_result a
              JOIN rl_outst_work_group_dtl b
                ON b.test_code = a.test_code
                AND a.operating_facility_id = b.operating_facility_id
              WHERE NVL(a.CANCELLED_YN, 'N') <> 'Y'
                AND a.operating_facility_id = :facilityId
                AND b.outst_work_group_code = :workGroupCode
          )
      )
      AND r.SPECIMEN_NO IN (
          SELECT specimen_no FROM rl_normal_review
          WHERE operating_facility_id = :facilityId
            AND section_code = :sectionCode
            AND NVL(perform_site_code, '!!!!') = DECODE(:locationAccessType, 'SA', '', 'SS', '', 'AA', :performSiteCode)
          UNION
          SELECT specimen_no FROM rl_normal_review
          WHERE operating_facility_id = :facilityId
            AND section_code = :sectionCode
            AND :locationAccessType = 'AS'
            AND NVL(perform_site_code, '!!!!') IN (
              SELECT site_code FROM rl_user_dept_sites
              WHERE operating_facility_id = :facilityId
                AND user_id = USER
                AND section_code = :sectionCode
            )
            AND NVL(perform_site_code, '!') = NVL(:performSiteCode, NVL(perform_site_code, '!'))
          UNION
          SELECT specimen_no FROM rl_normal_review
          WHERE operating_facility_id = :facilityId
            AND section_code = :sectionCode
            AND :locationAccessType = 'AA'
            AND NVL(perform_site_code, '!') = NVL(:performSiteCode, NVL(perform_site_code, '!'))
      )
      AND NVL(r.CANCELLED_YN, 'N') <> 'Y'
    GROUP BY COALESCE(r.URGENT_INDICATOR, 'DEFAULT')
    """, nativeQuery = true)
	List<Object[]> getSecondLevelReviewUrgentIndicatorCounts(
			@Param("facilityId") String facilityId,
			@Param("sectionCode") String sectionCode,
			@Param("priority") String priority,
			@Param("searchKeyword") String searchKeyword,
			@Param("workGroupCode") String workGroupCode,
			@Param("locationAccessType") String locationAccessType,
			@Param("performSiteCode") String performSiteCode
	);

	@Query(value = """
    SELECT
        COALESCE(r.URGENT_INDICATOR, 'DEFAULT') AS urgentIndicator,
        COUNT(*) AS count
    FROM RL_REQUEST_HEADER r
    LEFT JOIN MP_PATIENT_MAST pm ON r.PATIENT_ID = pm.PATIENT_ID
    WHERE r.OPERATING_FACILITY_ID = :facilityId
      AND r.SECTION_CODE = :sectionCode
      AND (:priority IS NULL OR :priority IN ('A') OR r.URGENT_INDICATOR = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', r.URGENT_INDICATOR))
      AND (
           :searchKeyword IS NULL
        OR r.PATIENT_ID LIKE '%' || :searchKeyword || '%'
        OR EXISTS (
            SELECT 1 FROM BD_LAB_SCREEN_GROUP_DTL b
            WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
              AND UPPER(b.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
              AND b.PERFORMING_FACILITY_ID = :facilityId
        )
        OR EXISTS (
            SELECT 1 FROM BT_LAB_SCREEN_GROUP_DTL bt
            WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
              AND UPPER(bt.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
              AND bt.PERFORMING_FACILITY_ID = :facilityId
        )
      )
      AND (
          :workGroupCode IS NULL
          OR r.SPECIMEN_NO IN (
              SELECT a.SPECIMEN_NO
              FROM RL_TEST_RESULT a
              JOIN RL_OUTST_WORK_GROUP_DTL b
                ON a.TEST_CODE = b.TEST_CODE AND a.OPERATING_FACILITY_ID = b.OPERATING_FACILITY_ID
              WHERE a.PATIENT_ID = r.PATIENT_ID
                AND a.SPECIMEN_NO = r.SPECIMEN_NO
                AND NVL(a.CANCELLED_YN, 'N') <> 'Y'
                AND a.OPERATING_FACILITY_ID = :facilityId
                AND b.OUTST_WORK_GROUP_CODE = :workGroupCode
          )
      )
      AND (:locationAccessType NOT IN ('SA', 'SS') OR NVL(r.PERFORM_SITE_CODE, '!!!!') = :performSiteCode)
      AND (
          (:performSiteCode IS NULL)
          OR (:performSiteCode IS NOT NULL AND r.PERFORM_SITE_CODE = :performSiteCode)
      )
      AND r.SPECIMEN_NO IN (
          SELECT specimen_no FROM rl_technician_review
          WHERE OPERATING_FACILITY_ID = :facilityId
            AND SECTION_CODE = :sectionCode
            AND (
                (:locationAccessType IN ('SA', 'SS') AND NVL(perform_site_code, '!!!!') = :performSiteCode)
                OR (:locationAccessType = 'AS' AND NVL(perform_site_code, '!!!!') IN (
                        SELECT SITE_CODE FROM RL_USER_DEPT_SITES
                        WHERE OPERATING_FACILITY_ID = :facilityId
                          AND USER_ID = USER
                          AND SECTION_CODE = :sectionCode
                        UNION SELECT '!!!!' FROM DUAL))
                OR (:locationAccessType = 'AA' AND NVL(perform_site_code, '!') = NVL(:performSiteCode, NVL(perform_site_code, '!')))
            )
      )
    GROUP BY COALESCE(r.URGENT_INDICATOR, 'DEFAULT')
    """, nativeQuery = true)
	List<Object[]> getUrgentIndicatorCountsForFirstReview(
			@Param("facilityId") String facilityId,
			@Param("sectionCode") String sectionCode,
			@Param("priority") String priority,
			@Param("searchKeyword") String searchKeyword,
			@Param("workGroupCode") String workGroupCode,
			@Param("locationAccessType") String locationAccessType,
			@Param("performSiteCode") String performSiteCode
	);


	@Query(value = """
			SELECT * FROM (
			    SELECT
			        r.SPECIMEN_NO,
			        r.SPEC_REGD_DATE_TIME,
			        r.PATIENT_ID,
			        r.EPISODE_TYPE,
			        r.SOURCE_CODE,
			        r.URGENT_INDICATOR,
			        r.CATEGORY_CODE,
			        r.CATEGORY_YEAR,
			        r.CATEGORY_NUMBER,
			        pm.SHORT_NAME AS ND_LONG_NAME,
			        CASE
			            WHEN pm.SEX = 'F' THEN 'Female'
			            WHEN pm.SEX = 'M' THEN 'Male'
			            ELSE 'UNKNOWN'
			        END AS ND_SEX,
			        NVL(
			            (SELECT MAX(UNIT_NO)
			             FROM BD_LAB_SCREEN_GROUP_DTL b
			             WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
			               AND b.PERFORMING_FACILITY_ID = :facilityId),
			            (SELECT MAX(UNIT_NO)
			             FROM BT_LAB_SCREEN_GROUP_DTL bt
			             WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
			               AND bt.PERFORMING_FACILITY_ID = :facilityId)
			        ) AS ND_UNIT_NO
			    FROM RL_REQUEST_HEADER r
			    LEFT JOIN MP_PATIENT_MAST pm
			      ON r.PATIENT_ID = pm.PATIENT_ID
			    WHERE r.OPERATING_FACILITY_ID = :facilityId
			      AND r.SECTION_CODE = :sectionCode
			      AND (:priority IS NULL OR :priority IN ('A') OR r.URGENT_INDICATOR = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', r.URGENT_INDICATOR))
			      AND (:searchKeyword IS NULL
			           OR r.PATIENT_ID LIKE '%' || :searchKeyword || '%'
			           OR pm.SHORT_NAME LIKE '%' || :searchKeyword || '%'
			           OR EXISTS (
			               SELECT 1
			               FROM BD_LAB_SCREEN_GROUP_DTL b
			               WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND b.UNIT_NO = :searchKeyword
			                 AND b.PERFORMING_FACILITY_ID = :facilityId
			           )
			           OR EXISTS (
			               SELECT 1
			               FROM BT_LAB_SCREEN_GROUP_DTL bt
			               WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND bt.UNIT_NO = :searchKeyword
			                 AND bt.PERFORMING_FACILITY_ID = :facilityId
			           ))
			      AND (:workGroupCode IS NULL
			           OR r.SPECIMEN_NO IN (
			               SELECT a.SPECIMEN_NO
			               FROM RL_TEST_RESULT a
			               JOIN RL_OUTST_WORK_GROUP_DTL b
			                 ON a.TEST_CODE = b.TEST_CODE
			                AND a.OPERATING_FACILITY_ID = b.OPERATING_FACILITY_ID
			               WHERE a.PATIENT_ID = r.PATIENT_ID
			                 AND a.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND NVL(a.CANCELLED_YN, 'N') <> 'Y'
			                 AND a.OPERATING_FACILITY_ID = :facilityId
			                 AND b.OUTST_WORK_GROUP_CODE = :workGroupCode
			           ))
			      AND (:locationAccessType NOT IN ('SA', 'SS') OR NVL(r.PERFORM_SITE_CODE, '!!!!') = :performSiteCode)
			      AND (
			           (:performSiteCode IS NULL)
			           OR (:performSiteCode IS NOT NULL AND r.PERFORM_SITE_CODE = :performSiteCode)
			      )
			      AND r.SPECIMEN_NO IN (
			          SELECT SPECIMEN_NO
			          FROM RL_OUTSTANDING_WORK
			          WHERE OPERATING_FACILITY_ID = :facilityId
			            AND SECTION_CODE = :sectionCode
			            AND SPECIMEN_NO NOT IN (
			                SELECT SPECIMEN_NO FROM RL_TECHNICIAN_REVIEW WHERE OPERATING_FACILITY_ID = :facilityId
			                UNION
			                SELECT SPECIMEN_NO FROM RL_ABNORMAL_REVIEW WHERE OPERATING_FACILITY_ID = :facilityId
			                UNION
			                SELECT SPECIMEN_NO FROM RL_NORMAL_REVIEW WHERE OPERATING_FACILITY_ID = :facilityId
			            )
			      )
			)
			""", nativeQuery = true, countQuery = """
			SELECT COUNT(*) FROM (
			    SELECT
			        r.SPECIMEN_NO,
			        r.SPEC_REGD_DATE_TIME,
			        r.PATIENT_ID,
			        r.EPISODE_TYPE,
			        r.SOURCE_CODE,
			        r.URGENT_INDICATOR,
			        r.CATEGORY_CODE,
			        r.CATEGORY_YEAR,
			        r.CATEGORY_NUMBER,
			        pm.SHORT_NAME AS ND_LONG_NAME,
			        CASE
			            WHEN pm.SEX = 'F' THEN 'Female'
			            WHEN pm.SEX = 'M' THEN 'Male'
			            ELSE 'UNKNOWN'
			        END AS ND_SEX,
			        NVL(
			            (SELECT MAX(UNIT_NO)
			             FROM BD_LAB_SCREEN_GROUP_DTL b
			             WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
			               AND b.PERFORMING_FACILITY_ID = :facilityId),
			            (SELECT MAX(UNIT_NO)
			             FROM BT_LAB_SCREEN_GROUP_DTL bt
			             WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
			               AND bt.PERFORMING_FACILITY_ID = :facilityId)
			        ) AS ND_UNIT_NO
			    FROM RL_REQUEST_HEADER r
			    LEFT JOIN MP_PATIENT_MAST pm
			      ON r.PATIENT_ID = pm.PATIENT_ID
			    WHERE r.OPERATING_FACILITY_ID = :facilityId
			      AND r.SECTION_CODE = :sectionCode
			      AND (:priority IS NULL OR :priority IN ('A') OR r.URGENT_INDICATOR = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', r.URGENT_INDICATOR))
			      AND (:searchKeyword IS NULL
			           OR r.PATIENT_ID = :searchKeyword
			           OR pm.SHORT_NAME = :searchKeyword
			           OR EXISTS (
			               SELECT 1
			               FROM BD_LAB_SCREEN_GROUP_DTL b
			               WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND b.UNIT_NO = :searchKeyword
			                 AND b.PERFORMING_FACILITY_ID = :facilityId
			           )
			           OR EXISTS (
			               SELECT 1
			               FROM BT_LAB_SCREEN_GROUP_DTL bt
			               WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND bt.UNIT_NO = :searchKeyword
			                 AND bt.PERFORMING_FACILITY_ID = :facilityId
			           ))
			      AND (:workGroupCode IS NULL
			           OR r.SPECIMEN_NO IN (
			               SELECT a.SPECIMEN_NO
			               FROM RL_TEST_RESULT a
			               JOIN RL_OUTST_WORK_GROUP_DTL b
			                 ON a.TEST_CODE = b.TEST_CODE
			                AND a.OPERATING_FACILITY_ID = b.OPERATING_FACILITY_ID
			               WHERE a.PATIENT_ID = r.PATIENT_ID
			                 AND a.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND NVL(a.CANCELLED_YN, 'N') <> 'Y'
			                 AND a.OPERATING_FACILITY_ID = :facilityId
			                 AND b.OUTST_WORK_GROUP_CODE = :workGroupCode
			           ))
			      AND (:locationAccessType NOT IN ('SA', 'SS') OR NVL(r.PERFORM_SITE_CODE, '!!!!') = :performSiteCode)
			      AND (
			           (:performSiteCode IS NULL)
			           OR (:performSiteCode IS NOT NULL AND r.PERFORM_SITE_CODE = :performSiteCode)
			      )
			      AND r.SPECIMEN_NO IN (
			          SELECT SPECIMEN_NO
			          FROM RL_OUTSTANDING_WORK
			          WHERE OPERATING_FACILITY_ID = :facilityId
			            AND SECTION_CODE = :sectionCode
			            AND SPECIMEN_NO NOT IN (
			                SELECT SPECIMEN_NO FROM RL_TECHNICIAN_REVIEW WHERE OPERATING_FACILITY_ID = :facilityId
			                UNION
			                SELECT SPECIMEN_NO FROM RL_ABNORMAL_REVIEW WHERE OPERATING_FACILITY_ID = :facilityId
			                UNION
			                SELECT SPECIMEN_NO FROM RL_NORMAL_REVIEW WHERE OPERATING_FACILITY_ID = :facilityId
			            )
			      )
			)
			""")
	Page<Object[]> getListOfSpecimenResultsBasedOnColumn(@Param("facilityId") String facilityId,
														 @Param("sectionCode") String sectionCode, @Param("priority") String priority,
														 @Param("searchKeyword") String searchKeyword, @Param("workGroupCode") String workGroupCode,
														 @Param("locationAccessType") String locationAccessType, @Param("performSiteCode") String performSiteCode,
														 Pageable pageable);

	@Query(value = """
    SELECT * FROM (
        SELECT
            r.SPECIMEN_NO,
            r.SPEC_REGD_DATE_TIME,
            r.PATIENT_ID,
            r.EPISODE_TYPE,
            r.SOURCE_CODE,
            r.URGENT_INDICATOR,
            r.CATEGORY_CODE,
            r.CATEGORY_YEAR,
            r.CATEGORY_NUMBER,
            pm.SHORT_NAME AS ND_LONG_NAME,
            CASE
                WHEN pm.SEX = 'F' THEN 'Female'
                WHEN pm.SEX = 'M' THEN 'Male'
                ELSE 'UNKNOWN'
            END AS ND_SEX,
            NVL(
                (SELECT MAX(UNIT_NO)
                 FROM BD_LAB_SCREEN_GROUP_DTL b
                 WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
                   AND b.PERFORMING_FACILITY_ID = :facilityId),
                (SELECT MAX(UNIT_NO)
                 FROM BT_LAB_SCREEN_GROUP_DTL bt
                 WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
                   AND bt.PERFORMING_FACILITY_ID = :facilityId)
            ) AS ND_UNIT_NO
        FROM RL_REQUEST_HEADER r
        LEFT JOIN MP_PATIENT_MAST pm ON r.PATIENT_ID = pm.PATIENT_ID
        WHERE r.OPERATING_FACILITY_ID = :facilityId
          AND r.SECTION_CODE = :sectionCode
          AND (:priority IS NULL OR :priority = 'A' OR r.URGENT_INDICATOR = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', r.URGENT_INDICATOR))
          AND (
            :searchKeyword IS NULL
            OR r.PATIENT_ID LIKE '%' || :searchKeyword || '%'
            OR EXISTS (
                SELECT 1
                FROM BD_LAB_SCREEN_GROUP_DTL b
                WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
                  AND UPPER(b.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
                  AND b.PERFORMING_FACILITY_ID = :facilityId
            )
            OR EXISTS (
                SELECT 1
                FROM BT_LAB_SCREEN_GROUP_DTL bt
                WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
                  AND UPPER(bt.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
                  AND bt.PERFORMING_FACILITY_ID = :facilityId
            )
          )
          AND (
            :workGroupCode IS NULL 
            OR r.SPECIMEN_NO IN (
                SELECT a.specimen_no
                FROM rl_test_result a
                JOIN rl_outst_work_group_dtl b
                  ON b.test_code = a.test_code
                  AND a.operating_facility_id = b.operating_facility_id
                WHERE NVL(a.CANCELLED_YN, 'N') <> 'Y'
                  AND a.operating_facility_id = :facilityId
                  AND b.outst_work_group_code = :workGroupCode
            )
          )
          AND r.SPECIMEN_NO IN (
            SELECT specimen_no FROM rl_normal_review
            WHERE operating_facility_id = :facilityId
              AND section_code = :sectionCode
              AND NVL(perform_site_code, '!!!!') = DECODE(:locationAccessType, 'SA', '', 'SS', '', 'AA', :performSiteCode)
            UNION
            SELECT specimen_no FROM rl_normal_review
            WHERE operating_facility_id = :facilityId
              AND section_code = :sectionCode
              AND :locationAccessType = 'AS'
              AND NVL(perform_site_code, '!!!!') IN (
                SELECT site_code FROM rl_user_dept_sites
                WHERE operating_facility_id = :facilityId
                  AND user_id = USER
                  AND section_code = :sectionCode
              )
              AND NVL(perform_site_code, '!') = NVL(:performSiteCode, NVL(perform_site_code, '!'))
            UNION
            SELECT specimen_no FROM rl_normal_review
            WHERE operating_facility_id = :facilityId
              AND section_code = :sectionCode
              AND :locationAccessType = 'AA'
              AND NVL(perform_site_code, '!') = NVL(:performSiteCode, NVL(perform_site_code, '!'))
        )
        AND NVL(r.CANCELLED_YN, 'N') <> 'Y'
    ) sorted_result 
    ORDER BY
        CASE
            WHEN sorted_result.URGENT_INDICATOR IS NULL OR sorted_result.URGENT_INDICATOR = '' THEN 4
            WHEN sorted_result.URGENT_INDICATOR = 'S' THEN 1
            WHEN sorted_result.URGENT_INDICATOR = 'U' THEN 2
            WHEN sorted_result.URGENT_INDICATOR = 'R' THEN 3
            ELSE 4
        END ASC
    """,
			nativeQuery = true,
			countQuery = """
    SELECT COUNT(*) FROM (
          SELECT
            r.SPECIMEN_NO,
            r.SPEC_REGD_DATE_TIME,
            r.PATIENT_ID,
            r.EPISODE_TYPE,
            r.SOURCE_CODE,
            r.URGENT_INDICATOR,
            r.CATEGORY_CODE,
            r.CATEGORY_YEAR,
            r.CATEGORY_NUMBER,
            pm.SHORT_NAME AS ND_LONG_NAME,
            CASE
                WHEN pm.SEX = 'F' THEN 'Female'
                WHEN pm.SEX = 'M' THEN 'Male'
                ELSE 'UNKNOWN'
            END AS ND_SEX,
            NVL(
                (SELECT MAX(UNIT_NO)
                 FROM BD_LAB_SCREEN_GROUP_DTL b
                 WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
                   AND b.PERFORMING_FACILITY_ID = :facilityId),
                (SELECT MAX(UNIT_NO)
                 FROM BT_LAB_SCREEN_GROUP_DTL bt
                 WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
                   AND bt.PERFORMING_FACILITY_ID = :facilityId)
            ) AS ND_UNIT_NO
        FROM RL_REQUEST_HEADER r
        LEFT JOIN MP_PATIENT_MAST pm ON r.PATIENT_ID = pm.PATIENT_ID
        WHERE r.OPERATING_FACILITY_ID = :facilityId
          AND r.SECTION_CODE = :sectionCode
          AND (:priority IS NULL OR :priority = 'A' OR r.URGENT_INDICATOR = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', r.URGENT_INDICATOR))
          AND (
            :searchKeyword IS NULL
            OR r.PATIENT_ID LIKE '%' || :searchKeyword || '%'
            OR EXISTS (
                SELECT 1
                FROM BD_LAB_SCREEN_GROUP_DTL b
                WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
                  AND UPPER(b.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
                  AND b.PERFORMING_FACILITY_ID = :facilityId
            )
            OR EXISTS (
                SELECT 1
                FROM BT_LAB_SCREEN_GROUP_DTL bt
                WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
                  AND UPPER(bt.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
                  AND bt.PERFORMING_FACILITY_ID = :facilityId
            )
          )
          AND (
            :workGroupCode IS NULL 
            OR r.SPECIMEN_NO IN (
                SELECT a.specimen_no
                FROM rl_test_result a
                JOIN rl_outst_work_group_dtl b
                  ON b.test_code = a.test_code
                  AND a.operating_facility_id = b.operating_facility_id
                WHERE NVL(a.CANCELLED_YN, 'N') <> 'Y'
                  AND a.operating_facility_id = :facilityId
                  AND b.outst_work_group_code = :workGroupCode
            )
          )
          AND r.SPECIMEN_NO IN (
            SELECT specimen_no FROM rl_normal_review
            WHERE operating_facility_id = :facilityId
              AND section_code = :sectionCode
              AND NVL(perform_site_code, '!!!!') = DECODE(:locationAccessType, 'SA', '', 'SS', '', 'AA', :performSiteCode)
            UNION
            SELECT specimen_no FROM rl_normal_review
            WHERE operating_facility_id = :facilityId
              AND section_code = :sectionCode
              AND :locationAccessType = 'AS'
              AND NVL(perform_site_code, '!!!!') IN (
                SELECT site_code FROM rl_user_dept_sites
                WHERE operating_facility_id = :facilityId
                  AND user_id = USER
                  AND section_code = :sectionCode
              )
              AND NVL(perform_site_code, '!') = NVL(:performSiteCode, NVL(perform_site_code, '!'))
            UNION
            SELECT specimen_no FROM rl_normal_review
            WHERE operating_facility_id = :facilityId
              AND section_code = :sectionCode
              AND :locationAccessType = 'AA'
              AND NVL(perform_site_code, '!') = NVL(:performSiteCode, NVL(perform_site_code, '!'))
        )
        AND NVL(r.CANCELLED_YN, 'N') <> 'Y'
    )
    """)
	Page<Object[]> getSecondLevelReviewListOfSpecimenResults (
			@Param("facilityId") String facilityId,
			@Param("sectionCode") String sectionCode,
			@Param("priority") String priority,
			@Param("searchKeyword") String searchKeyword,
			@Param("workGroupCode") String workGroupCode,
			@Param("locationAccessType") String locationAccessType,
			@Param("performSiteCode") String performSiteCode,
			Pageable pageable);

	@Query(value = """
    SELECT * FROM (
        SELECT
            r.SPECIMEN_NO,
            r.SPEC_REGD_DATE_TIME,
            r.PATIENT_ID,
            r.EPISODE_TYPE,
            r.SOURCE_CODE,
            r.URGENT_INDICATOR,
            r.CATEGORY_CODE,
            r.CATEGORY_YEAR,
            r.CATEGORY_NUMBER,
            pm.SHORT_NAME AS ND_LONG_NAME,
            CASE
                WHEN pm.SEX = 'F' THEN 'Female'
                WHEN pm.SEX = 'M' THEN 'Male'
                ELSE 'UNKNOWN'
            END AS ND_SEX,
            NVL(
                (SELECT MAX(UNIT_NO)
                 FROM BD_LAB_SCREEN_GROUP_DTL b
                 WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
                   AND b.PERFORMING_FACILITY_ID = :facilityId),
                (SELECT MAX(UNIT_NO)
                 FROM BT_LAB_SCREEN_GROUP_DTL bt
                 WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
                   AND bt.PERFORMING_FACILITY_ID = :facilityId)
            ) AS ND_UNIT_NO
        FROM RL_REQUEST_HEADER r
        LEFT JOIN MP_PATIENT_MAST pm ON r.PATIENT_ID = pm.PATIENT_ID
        WHERE r.OPERATING_FACILITY_ID = :facilityId
          AND r.SECTION_CODE = :sectionCode
          AND (:priority IS NULL OR :priority = 'A' OR r.URGENT_INDICATOR = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', r.URGENT_INDICATOR))
          AND (
            :searchKeyword IS NULL
            OR r.PATIENT_ID LIKE '%' || :searchKeyword || '%'
            OR EXISTS (
                SELECT 1
                FROM BD_LAB_SCREEN_GROUP_DTL b
                WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
                  AND UPPER(b.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
                  AND b.PERFORMING_FACILITY_ID = :facilityId
            )
            OR EXISTS (
                SELECT 1
                FROM BT_LAB_SCREEN_GROUP_DTL bt
                WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
                  AND UPPER(bt.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
                  AND bt.PERFORMING_FACILITY_ID = :facilityId
            )
          )
          AND (
            :workGroupCode IS NULL 
            OR r.SPECIMEN_NO IN (
                SELECT a.specimen_no
                FROM rl_test_result a
                JOIN rl_outst_work_group_dtl b
                  ON b.test_code = a.test_code
                  AND a.operating_facility_id = b.operating_facility_id
                WHERE NVL(a.CANCELLED_YN, 'N') <> 'Y'
                  AND a.operating_facility_id = :facilityId
                  AND b.outst_work_group_code = :workGroupCode
            )
          )
          AND r.SPECIMEN_NO IN (
            SELECT specimen_no FROM rl_normal_review
            WHERE operating_facility_id = :facilityId
              AND section_code = :sectionCode
              AND NVL(perform_site_code, '!!!!') = DECODE(:locationAccessType, 'SA', '', 'SS', '', 'AA', :performSiteCode)
            UNION
            SELECT specimen_no FROM rl_normal_review
            WHERE operating_facility_id = :facilityId
              AND section_code = :sectionCode
              AND :locationAccessType = 'AS'
              AND NVL(perform_site_code, '!!!!') IN (
                SELECT site_code FROM rl_user_dept_sites
                WHERE operating_facility_id = :facilityId
                  AND user_id = USER
                  AND section_code = :sectionCode
              )
              AND NVL(perform_site_code, '!') = NVL(:performSiteCode, NVL(perform_site_code, '!'))
            UNION
            SELECT specimen_no FROM rl_normal_review
            WHERE operating_facility_id = :facilityId
              AND section_code = :sectionCode
              AND :locationAccessType = 'AA'
              AND NVL(perform_site_code, '!') = NVL(:performSiteCode, NVL(perform_site_code, '!'))
        )
        AND NVL(r.CANCELLED_YN, 'N') <> 'Y'
    )
    """,
			nativeQuery = true,
			countQuery = """
    SELECT COUNT(*) FROM (
          SELECT
            r.SPECIMEN_NO,
            r.SPEC_REGD_DATE_TIME,
            r.PATIENT_ID,
            r.EPISODE_TYPE,
            r.SOURCE_CODE,
            r.URGENT_INDICATOR,
            r.CATEGORY_CODE,
            r.CATEGORY_YEAR,
            r.CATEGORY_NUMBER,
            pm.SHORT_NAME AS ND_LONG_NAME,
            CASE
                WHEN pm.SEX = 'F' THEN 'Female'
                WHEN pm.SEX = 'M' THEN 'Male'
                ELSE 'UNKNOWN'
            END AS ND_SEX,
            NVL(
                (SELECT MAX(UNIT_NO)
                 FROM BD_LAB_SCREEN_GROUP_DTL b
                 WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
                   AND b.PERFORMING_FACILITY_ID = :facilityId),
                (SELECT MAX(UNIT_NO)
                 FROM BT_LAB_SCREEN_GROUP_DTL bt
                 WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
                   AND bt.PERFORMING_FACILITY_ID = :facilityId)
            ) AS ND_UNIT_NO
        FROM RL_REQUEST_HEADER r
        LEFT JOIN MP_PATIENT_MAST pm ON r.PATIENT_ID = pm.PATIENT_ID
        WHERE r.OPERATING_FACILITY_ID = :facilityId
          AND r.SECTION_CODE = :sectionCode
          AND (:priority IS NULL OR :priority = 'A' OR r.URGENT_INDICATOR = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', r.URGENT_INDICATOR))
          AND (
            :searchKeyword IS NULL
            OR r.PATIENT_ID LIKE '%' || :searchKeyword || '%'
            OR EXISTS (
                SELECT 1
                FROM BD_LAB_SCREEN_GROUP_DTL b
                WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
                  AND UPPER(b.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
                  AND b.PERFORMING_FACILITY_ID = :facilityId
            )
            OR EXISTS (
                SELECT 1
                FROM BT_LAB_SCREEN_GROUP_DTL bt
                WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
                  AND UPPER(bt.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
                  AND bt.PERFORMING_FACILITY_ID = :facilityId
            )
          )
          AND (
            :workGroupCode IS NULL 
            OR r.SPECIMEN_NO IN (
                SELECT a.specimen_no
                FROM rl_test_result a
                JOIN rl_outst_work_group_dtl b
                  ON b.test_code = a.test_code
                  AND a.operating_facility_id = b.operating_facility_id
                WHERE NVL(a.CANCELLED_YN, 'N') <> 'Y'
                  AND a.operating_facility_id = :facilityId
                  AND b.outst_work_group_code = :workGroupCode
            )
          )
          AND r.SPECIMEN_NO IN (
            SELECT specimen_no FROM rl_normal_review
            WHERE operating_facility_id = :facilityId
              AND section_code = :sectionCode
              AND NVL(perform_site_code, '!!!!') = DECODE(:locationAccessType, 'SA', '', 'SS', '', 'AA', :performSiteCode)
            UNION
            SELECT specimen_no FROM rl_normal_review
            WHERE operating_facility_id = :facilityId
              AND section_code = :sectionCode
              AND :locationAccessType = 'AS'
              AND NVL(perform_site_code, '!!!!') IN (
                SELECT site_code FROM rl_user_dept_sites
                WHERE operating_facility_id = :facilityId
                  AND user_id = USER
                  AND section_code = :sectionCode
              )
              AND NVL(perform_site_code, '!') = NVL(:performSiteCode, NVL(perform_site_code, '!'))
            UNION
            SELECT specimen_no FROM rl_normal_review
            WHERE operating_facility_id = :facilityId
              AND section_code = :sectionCode
              AND :locationAccessType = 'AA'
              AND NVL(perform_site_code, '!') = NVL(:performSiteCode, NVL(perform_site_code, '!'))
        )
        AND NVL(r.CANCELLED_YN, 'N') <> 'Y'
    )
    """)
	Page<Object[]> getSecondLevelReviewListOfSpecimenResultsBasedOnColumn(
			@Param("facilityId") String facilityId,
			@Param("sectionCode") String sectionCode,
			@Param("priority") String priority,
			@Param("searchKeyword") String searchKeyword,
			@Param("workGroupCode") String workGroupCode,
			@Param("locationAccessType") String locationAccessType,
			@Param("performSiteCode") String performSiteCode,
			Pageable pageable);
	@Query(value = """
			    SELECT
			        r.URGENT_INDICATOR,
			        COUNT(*) AS count
			    FROM RL_REQUEST_HEADER r
			    LEFT JOIN MP_PATIENT_MAST pm ON r.PATIENT_ID = pm.PATIENT_ID
			    WHERE r.OPERATING_FACILITY_ID = :facilityId
			      AND r.SECTION_CODE = :sectionCode
			      AND (:searchKeyword IS NULL
			           OR r.PATIENT_ID = :searchKeyword
			           OR EXISTS (
			               SELECT 1 FROM BD_LAB_SCREEN_GROUP_DTL b
			               WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND b.UNIT_NO = :searchKeyword
			                 AND b.PERFORMING_FACILITY_ID = :facilityId
			           )
			           OR EXISTS (
			               SELECT 1 FROM BT_LAB_SCREEN_GROUP_DTL bt
			               WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND bt.UNIT_NO = :searchKeyword
			                 AND bt.PERFORMING_FACILITY_ID = :facilityId
			           ))
			      AND (:workGroupCode IS NULL
			           OR r.SPECIMEN_NO IN (
			               SELECT a.SPECIMEN_NO
			               FROM RL_TEST_RESULT a
			               JOIN RL_OUTST_WORK_GROUP_DTL b
			                 ON a.TEST_CODE = b.TEST_CODE
			                AND a.OPERATING_FACILITY_ID = b.OPERATING_FACILITY_ID
			               WHERE a.PATIENT_ID = r.PATIENT_ID
			                 AND a.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND NVL(a.CANCELLED_YN, 'N') <> 'Y'
			                 AND a.OPERATING_FACILITY_ID = :facilityId
			                 AND b.OUTST_WORK_GROUP_CODE = :workGroupCode
			           ))
			      AND (:locationAccessType NOT IN ('SA', 'SS') OR NVL(r.PERFORM_SITE_CODE, '!!!!') = :performSiteCode)
			      AND ((:performSiteCode IS NULL) OR (:performSiteCode IS NOT NULL AND r.PERFORM_SITE_CODE = :performSiteCode))
			      AND r.SPECIMEN_NO IN (
			          SELECT SPECIMEN_NO
			          FROM RL_OUTSTANDING_WORK
			          WHERE OPERATING_FACILITY_ID = :facilityId
			            AND SECTION_CODE = :sectionCode
			            AND SPECIMEN_NO NOT IN (
			                SELECT SPECIMEN_NO FROM RL_TECHNICIAN_REVIEW WHERE OPERATING_FACILITY_ID = :facilityId
			                UNION
			                SELECT SPECIMEN_NO FROM RL_ABNORMAL_REVIEW WHERE OPERATING_FACILITY_ID = :facilityId
			                UNION
			                SELECT SPECIMEN_NO FROM RL_NORMAL_REVIEW WHERE OPERATING_FACILITY_ID = :facilityId
			            )
			      )
			    GROUP BY r.URGENT_INDICATOR
			""", nativeQuery = true)
	List<Object[]> getStatusCounts(@Param("facilityId") String facilityId,
								   @Param("sectionCode") String sectionCode,
								   @Param("searchKeyword") String searchKeyword,
								   @Param("workGroupCode") String workGroupCode,
								   @Param("locationAccessType") String locationAccessType,
								   @Param("performSiteCode") String performSiteCode);

	@Query(value = "SELECT DISTINCT UNIT_NO FROM BD_LAB_SCREEN_GROUP_DTL b WHERE b.SPECIMEN_NO = :specimenNo AND b.PERFORMING_FACILITY_ID = :facilityId", nativeQuery = true)
	Optional<String> getUnitNo(@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId);

	@Query(value = "SELECT " + "    pm.TEST_CODE, " + "    pm.RESULT_COMMENT_DESC1 AS commentResult, "
			+ "    pm.TEST_RESULT AS NumResult," + "    pm.NUMERIC_PREFIX AS NumericPrefix,"
			+ "    lang.SHORT_DESC AS description," + "    pat.SHORT_NAME AS patientName, " + "    CASE "
			+ "        WHEN pat.SEX = 'F' THEN 'Female' " + "        WHEN pat.SEX = 'M' THEN 'Male' "
			+ "        ELSE 'UNKNOWN' " + "    END AS gender " + "FROM RL_PATIENT_MARKERS pm "
			+ "JOIN MP_PATIENT_MAST pat " + "    ON pm.PATIENT_ID = pat.PATIENT_ID "
			+ " LEFT JOIN RL_TEST_CODE_LANG_vw lang ON pm.TEST_CODE = lang.TEST_CODE "
			+ "WHERE pm.PATIENT_ID = :patientId", nativeQuery = true)
	List<Object[]> findPatientMarkersByPatientId(@Param("patientId") String patientId);

	@Query(value = """
			SELECT COUNT(*) as V_CNT FROM RL_REFERRED_SPECIMENS
			WHERE OPERATING_FACILITY_ID= :facilityId
			AND SPECIMEN_NO= :specimenNo
			AND PATIENT_ID = :patientId
			AND TEST_CODE=DECODE(NVL(GROUP_TEST_YN,'N'),'N',:testCode, :groupTestCode)
			AND SENT_DATE IS NOT NULL 
			""", nativeQuery = true)
	int countReferredSpecimens(@Param("specimenNo") String specimenNo, @Param("patientId") String patientId,
							   @Param("testCode") String testCode, @Param("facilityId") String facilityId,
							   @Param("groupTestCode")String groupTestCode );

	@Query(value = """
			    SELECT
			        DECODE(:pLanguageId, 'en', short_name, NVL(short_name_loc_lang, short_name)) AS long_name,
			        SEX AS sex,
			        NVL(ACTUAL_DOB_YN, 'N') AS actual_dob_yn,
			        DATE_OF_BIRTH AS date_of_birth
			    FROM MP_PATIENT_MAST
			    WHERE PATIENT_ID = :patientId
			""", nativeQuery = true)
	List<Object[]> fetchInOutPatientDetails(@Param("patientId") String patientId,
											@Param("pLanguageId") String languageId);

	@Query(value = """
			SELECT SHORT_NAME AS longName,
			       SEX AS sex,
			       NVL(ACTUAL_DOB_YN, 'N') AS actualDobYn,
			       DATE_OF_BIRTH AS dateOfBirth
			FROM RL_PATIENT_MAST
			WHERE PATIENT_ID = :patientId
			""", nativeQuery = true)
	List<Object[]> fetchReferralPatientDetails(@Param("patientId") String patientId);

	@Query(value = """
			SELECT LONG_DESC AS longDesc,
			       TEST_UNITS AS testUnits
			FROM RL_TEST_CODE_LANG_VW
			WHERE TEST_CODE = :testCode
			  AND SECTION_CODE = :sectionCode
			  AND LANGUAGE_ID = :languageId
			""", nativeQuery = true)
	List<Object[]> fetchTestCodeDescription(@Param("testCode") String testCode,
											@Param("sectionCode") String sectionCode, @Param("languageId") String languageId);

	@Query(value = """
			SELECT SHORT_DESC
			FROM SY_UOM_LANG_VW
			WHERE UOM_CODE = :testUnits
			  AND LANGUAGE_ID = :languageId
			""", nativeQuery = true)
	String fetchTestUnitsDescription(@Param("testUnits") String testUnits, @Param("languageId") String languageId);

	@Query(value = "SELECT ORDERED_FACILITY_ID " + "    FROM RL_REQUEST_HEADER" + "    WHERE PATIENT_ID = :patientId"
			+ "    AND SPECIMEN_NO = :specimenNumber "
			+ "    AND OPERATING_FACILITY_ID = :facilityId ", nativeQuery = true)
	String findOrderedFacilityId(@Param("patientId") String patientId, @Param("specimenNumber") String specimenNumber,
								 @Param("facilityId") String facilityId);

	@Query(value = "SELECT MAX(MODIFIED_DATE) FROM RL_SPECIMEN_IMAGE_DTLS WHERE SPECIMEN_NO = :specimenNo "
			+ "AND TEST_CODE = :testCode AND OPERATING_FACILITY_ID = :facilityId", nativeQuery = true)
	Optional<String> findMaxModifiedDate(@Param("specimenNo") Long specimenNo, @Param("testCode") String testCode,
										 @Param("facilityId") String facilityId);

	@Query(value = "SELECT RL_MODIFY_LOG_SEQUENCE_NO.NEXTVAL FROM DUAL", nativeQuery = true)
	Long getNextModifyLogSequenceNo();

	@Query(value = "SELECT COALESCE(MODIFY_RESULT_YN, 'N') " + "FROM RL_USER_DEPT u "
			+ "WHERE u.OPERATING_FACILITY_ID = :facilityId " + "AND u.USER_ID = :userId "
			+ "AND u.SECTION_CODE = :sectionCode", nativeQuery = true)
	String findModifyResultYn(@Param("facilityId") String facilityId, @Param("userId") String userId,
							  @Param("sectionCode") String sectionCode);

	@Query(value = "SELECT COALESCE(fc.VALUE_1, 'N') " + "FROM SM_FUNCTION_CONTROL fc, SM_SITE_PARAM sp "
			+ "WHERE fc.SITE_ID = sp.CUSTOMER_ID " + "AND fc.MODULE_ID = 'RL' "
			+ "AND fc.FUNCTIONALITY_ID = 'RL_HIDE_DONOR_DETAILS'", nativeQuery = true)
	String findHideDonorDetailsValue();

	@Query(value = "SELECT DECODE(COUNT(*), 0, 'N', 'Y') FROM DUAL", nativeQuery = true)
	String checkRhPhenoTypeTestStatus();

	@Query(value = "SELECT COUNT(1) FROM RL_RESULT_ORGANISM_DTL WHERE patient_id = :patientId AND specimen_no = :specimenNo AND operating_facility_id = :facilityId AND group_test_code = :groupTestCode AND test_code = :testCode AND ROWNUM < 2", nativeQuery = true)
	boolean existsInOrganismDtl(@Param("patientId") String patientId,
								@Param("specimenNo") String specimenNo,
								@Param("facilityId") String facilityId,
								@Param("groupTestCode") String groupTestCode,
								@Param("testCode") String testCode);

	@Query(value = "SELECT COUNT(1) FROM RL_RESULT_TEXT WHERE patient_id = :patientId AND specimen_no = :specimenNo AND operating_facility_id = :facilityId AND group_test_code = :groupTestCode AND test_code = :testCode AND ROWNUM < 2", nativeQuery = true)
	boolean existsInTextResult(@Param("patientId") String patientId,
							   @Param("specimenNo") String specimenNo,
							   @Param("facilityId") String facilityId,
							   @Param("groupTestCode") String groupTestCode,
							   @Param("testCode") String testCode);

	@Query(value = "SELECT COUNT(1) FROM RL_OLE_RESULT_TEXT WHERE patient_id = :patientId AND specimen_no = :specimenNo AND operating_facility_id = :facilityId AND group_test_code = :groupTestCode AND test_code = :testCode AND ROWNUM < 2", nativeQuery = true)
	boolean existsInOleResultText(@Param("patientId") String patientId,
								  @Param("specimenNo") String specimenNo,
								  @Param("facilityId") String facilityId,
								  @Param("groupTestCode") String groupTestCode,
								  @Param("testCode") String testCode);

	@Query(value = "SELECT COUNT(1) FROM RL_RESULT_SNOMED WHERE patient_id = :patientId AND specimen_no = :specimenNo AND operating_facility_id = :facilityId AND group_test_code = :groupTestCode AND test_code = :testCode AND ROWNUM < 2", nativeQuery = true)
	boolean existsInSnomed(@Param("patientId") String patientId,
						   @Param("specimenNo") String specimenNo,
						   @Param("facilityId") String facilityId,
						   @Param("groupTestCode") String groupTestCode,
						   @Param("testCode") String testCode);

	@Query(value = "SELECT NVL(r.ORDERED_FACILITY_ID, r.OPERATING_FACILITY_ID) " +
			"FROM RL_REQUEST_HEADER r " +
			"WHERE r.PATIENT_ID = :patientId " +
			"AND r.SPECIMEN_NO = :specimenNo " +
			"AND r.OPERATING_FACILITY_ID = :operatingFacilityId",
			nativeQuery = true)
	String findOrderedOrOperatingFacilityId(@Param("patientId") String patientId,
											@Param("specimenNo") String specimenNo,
											@Param("operatingFacilityId") String operatingFacilityId);

	@Query(value = "SELECT s.ACC_ENTITY_NAME " +
			"FROM SY_ACC_ENTITY_LANG_VW s " +
			"WHERE s.ACC_ENTITY_ID = :facilityId " +
			"AND s.LANGUAGE_ID = :languageId",
			nativeQuery = true)
	String findAccEntityNameByIdAndLanguage(@Param("facilityId") String facilityId,
											@Param("languageId") String languageId);



	@Query(value = "SELECT actual_patient_id " +
			"    FROM RL_PATIENT_MAST " +
			"    WHERE patient_id = :patientId ", nativeQuery = true)
	String getActualPatientId(@Param("patientId") String patientId);

	@Query(value = "SELECT SHORT_NAME, NVL(STATUS, 'Y'), SPECIMEN_PREFIX, NVL(SECTION_IND, '!') " +
			"FROM RL_SECTION_CODE WHERE SECTION_CODE = :sectionCode", nativeQuery = true)
	Object[] getSectionBasicDetails(@Param("sectionCode") String sectionCode);

	@Query(value = """
        SELECT 
            CASE WHEN :languageId = 'en' THEN SHORT_NAME ELSE NVL(SHORT_NAME_LOC_LANG, SHORT_NAME) END AS SHORT_NAME,
            SEX,
            NATIONALITY_CODE,
            REF_SOURCE_CODE,
            DATE_OF_BIRTH
        FROM RL_PATIENT_MAST
        WHERE PATIENT_ID = :patientId
    """, nativeQuery = true)
	Object[] getRefPatientDetails(@Param("patientId") String patientId, @Param("languageId") String languageId);

	@Query(value = "SELECT " +
			"DECODE(:languageId, 'en', SHORT_NAME, NVL(SHORT_NAME_LOC_LANG, SHORT_NAME)) AS SHORT_NAME, " +
			"SEX, NATIONALITY_CODE, DATE_OF_BIRTH " +
			"FROM MP_PATIENT_MAST WHERE PATIENT_ID = :patientId",
			nativeQuery = true)
	Object[] getPatientDetails(@Param("patientId") String patientId, @Param("languageId") String languageId);

	@Query(value = "SELECT LONG_DESC, EFF_STATUS " +
			"FROM MP_COUNTRY_LANG_VW " +
			"WHERE COUNTRY_CODE = :nationalityCode " +
			"AND LANGUAGE_ID = :languageId", nativeQuery = true)
	Object[] getNationalityDesc(@Param("nationalityCode") String nationalityCode,
								@Param("languageId") String languageId);

	@Query(value = """
			    SELECT SEX, DATE_OF_BIRTH, NATIONALITY_CODE, RACE_CODE
			    FROM MP_PATIENT_MAST
			    WHERE PATIENT_ID = :patientId
			""", nativeQuery = true)
	List<Object[]> findPatientDetailsByPatientId(@Param("patientId") String patientId);

	@Query(value = """
			    SELECT SEX, DATE_OF_BIRTH, NVL(actual_dob_yn, 'N'),
			           nationality_code, race_code, actual_patient_id,
			           location, ref_source_code
			    FROM RL_PATIENT_MAST
			    WHERE PATIENT_ID = :patientId
			""", nativeQuery = true)
	List<Object[]> findReferralPatientDetailsByPatientId(@Param("patientId") String patientId);

	@Query(value = "SELECT long_desc FROM RL_REFERRAL_LANG_VW "
			+ "WHERE referral_code = :refSourceCode AND language_id = :languageId", nativeQuery = true)
	String findReferralDescription(@Param("refSourceCode") String refSourceCode,
								   @Param("languageId") String languageId);

	@Query(value = "SELECT SHORT_NAME as shortNameFROM FROM MP_COUNTRY_LANG_VW " + "WHERE country_code = :countryCode "
			+ "AND language_id = :languageId", nativeQuery = true)
	String findNationalityDescription(@Param("countryCode") String countryCode, @Param("languageId") String languageId);

	@Query(value = "SELECT short_desc FROM MP_RACE_LANG_VW " + "WHERE race_code = :raceCode "
			+ "AND language_id = :languageId", nativeQuery = true)
	String findRaceDescription(@Param("raceCode") String raceCode, @Param("languageId") String languageId);

	@Query(value = "SELECT long_desc FROM RL_REFERRAL_LANG_VW "
			+ "WHERE referral_code = :code AND language_id = :languageId", nativeQuery = true)
	String findReferralSourceDescription(@Param("code") String code, @Param("languageId") String languageId);

	@Query(value = "SELECT long_desc FROM OP_CLINIC_LANG_VW "
			+ "WHERE facility_id = :facilityId AND clinic_code = :code AND language_id = :languageId", nativeQuery = true)
	String findClinicSourceDescription(@Param("facilityId") String facilityId, @Param("code") String code,
									   @Param("languageId") String languageId);

	@Query(value = "SELECT long_desc FROM IP_NURSING_UNIT_LANG_VW "
			+ "WHERE facility_id = :facilityId AND nursing_unit_code = :code AND language_id = :languageId", nativeQuery = true)
	String findWardSourceDescription(@Param("facilityId") String facilityId, @Param("code") String code,
									 @Param("languageId") String languageId);

	@Query(value = "SELECT facility_name " + "FROM SM_FACILITY_PARAM_LANG_VW " + "WHERE facility_id = :facilityId "
			+ "AND language_id = :languageId", nativeQuery = true)
	String findFacilityNameByFacilityIdAndLanguageId(@Param("facilityId") String facilityId,
													 @Param("languageId") String languageId);

	@Query(value = "SELECT COUNT(1) AS total FROM BT_ANTIBODY_CODE_MAST WHERE antibody_code = :antibodyCode", nativeQuery = true)
	long countByAntibodyCode(@Param("antibodyCode") String antibodyCode);

	@Query(value = "SELECT " + "pm.TEST_CODE, " + "pm.RESULT_COMMENT_DESC1 AS commentResult, "
			+ "pm.TEST_RESULT AS NumResult, " + "pm.NUMERIC_PREFIX AS NumericPrefix, "
			+ "(SELECT lang.SHORT_DESC FROM RL_TEST_CODE_LANG_vw lang WHERE lang.TEST_CODE = pm.TEST_CODE AND ROWNUM = 1) AS description "
			+ "FROM RL_PATIENT_MARKERS pm " + "WHERE pm.PATIENT_ID = :patientId", nativeQuery = true)
	List<Object[]> findPatientMarkerData(@Param("patientId") String patientId);

	@Query(value = "SELECT MODULE_ID FROM SM_FUNCTION WHERE FUNCTION_ID = :functionId", nativeQuery = true)
	String  findByFunctionId(@Param("functionId") String functionId);

	@Query("SELECT r.encounterId FROM RequestHeader r " +
			"WHERE r.patientId = :patientId " +
			"AND r.specimenNo = :specimenNo " +
			"AND r.operatingFacilityId = :facilityId")
	String findEncounterIdByPatientIdAndSpecimenNoAndFacilityId(
			@Param("patientId") String patientId,
			@Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId);

	@Query(
			value = "SELECT NVL(SCAN_REQUIRED_YN, 'N'), " +
					"NVL(ALERT_REQUIRED_YN, 'N'), " +
					"NVL(REMARKS_REQUIRED_YN, 'N') " +
					"FROM PR_BARCODE_SCAN_SETUP " +
					"WHERE FUNCTION_ID = 'RL_RESULT_ENT_SPEC' " +
					"AND PATIENT_CLASS = :patientClass",
			nativeQuery = true
	)
	Object[] findScanAlertRemarksByPatientClass(@Param("patientClass") String patientClass);

	@Query(
			value = "SELECT COUNT(*) " +
					"FROM SM_FUNCTION_CONTROL f, SM_SITE_PARAM s " +
					"WHERE f.SITE_ID = s.CUSTOMER_ID " +
					"AND f.MODULE_ID = 'RL' " +
					"AND f.FUNCTIONALITY_ID = 'SMS_NOTIF_DEP_FACILTY'",
			nativeQuery = true
	)
	int countSmsNotifDepFaci();

	@Query(value = """
            SELECT COUNT(*) 
            FROM SM_FUNCTION_CONTROL fc
            WHERE fc.FUNCTIONALITY_ID = 'RL_SPECIMEN_TAT_CUTOFF'
            """, nativeQuery = true)
	int countByFunctionalId();


	@Query(value =
			"SELECT COUNT(*) " +
					"  FROM sm_function_control fc " +
					"  JOIN sm_site_param      sp ON fc.site_id = sp.customer_id " +
					" WHERE fc.module_id        = 'RL' " +
					"   AND fc.functionality_id ='RL_ORG_MULTISTAGE'",
			nativeQuery = true
	)
	int countOrgMultiStage();


	@Query(value = "SELECT short_desc FROM SY_UOM WHERE uom_code = :testUnits", nativeQuery = true)
	String findShortDescByUomCode(String testUnits);


	@Query(value = """
			SELECT * FROM (
			    SELECT
			        r.SPECIMEN_NO,
			        r.SPEC_REGD_DATE_TIME,
			        r.PATIENT_ID,
			        r.EPISODE_TYPE,
			        r.SOURCE_CODE,
			        r.URGENT_INDICATOR,
			        r.CATEGORY_CODE,
			        r.CATEGORY_YEAR,
			        r.CATEGORY_NUMBER,
			        pm.SHORT_NAME AS ND_LONG_NAME,
			        CASE
			            WHEN pm.SEX = 'F' THEN 'Female'
			            WHEN pm.SEX = 'M' THEN 'Male'
			            ELSE 'UNKNOWN'
			        END AS ND_SEX,
			        NVL(
			            (SELECT MAX(UNIT_NO)
			             FROM BD_LAB_SCREEN_GROUP_DTL b
			             WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
			               AND b.PERFORMING_FACILITY_ID = :facilityId),
			            (SELECT MAX(UNIT_NO)
			             FROM BT_LAB_SCREEN_GROUP_DTL bt
			             WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
			               AND bt.PERFORMING_FACILITY_ID = :facilityId)
			        ) AS ND_UNIT_NO
			    FROM RL_REQUEST_HEADER r
			    LEFT JOIN MP_PATIENT_MAST pm
			      ON r.PATIENT_ID = pm.PATIENT_ID
			    WHERE r.OPERATING_FACILITY_ID = :facilityId
			      AND r.SECTION_CODE = :sectionCode
			      AND (:priority IS NULL OR :priority IN ('A') OR r.URGENT_INDICATOR = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', r.URGENT_INDICATOR))
			      AND (:searchKeyword IS NULL
			           OR r.PATIENT_ID LIKE '%' || :searchKeyword || '%'
			           OR EXISTS (
			               SELECT 1
			               FROM BD_LAB_SCREEN_GROUP_DTL b
			               WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND UPPER(b.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
			                 AND b.PERFORMING_FACILITY_ID = :facilityId
			           )
			           OR EXISTS (
			               SELECT 1
			               FROM BT_LAB_SCREEN_GROUP_DTL bt
			               WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND UPPER(bt.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
			                 AND bt.PERFORMING_FACILITY_ID = :facilityId
			           ))
			      AND (:workGroupCode IS NULL
			           OR r.SPECIMEN_NO IN (
			               SELECT a.SPECIMEN_NO
			               FROM RL_TEST_RESULT a
			               JOIN RL_OUTST_WORK_GROUP_DTL b
			                 ON a.TEST_CODE = b.TEST_CODE
			                AND a.OPERATING_FACILITY_ID = b.OPERATING_FACILITY_ID
			               WHERE a.PATIENT_ID = r.PATIENT_ID
			                 AND a.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND NVL(a.CANCELLED_YN, 'N') <> 'Y'
			                 AND a.OPERATING_FACILITY_ID = :facilityId
			                 AND b.OUTST_WORK_GROUP_CODE = :workGroupCode
			           ))
			      AND (:locationAccessType NOT IN ('SA', 'SS') OR NVL(r.PERFORM_SITE_CODE, '!!!!') = :performSiteCode)
			      AND (
			           (:performSiteCode IS NULL)
			           OR (:performSiteCode IS NOT NULL AND r.PERFORM_SITE_CODE = :performSiteCode)
			      )
			      AND r.SPECIMEN_NO IN (
			
			                        SELECT specimen_no FROM rl_technician_review
			                        WHERE OPERATING_FACILITY_ID = :facilityId
			                          AND SECTION_CODE = :sectionCode
			                          AND (
			                              (:locationAccessType IN ('SA', 'SS') AND NVL(perform_site_code, '!!!!') = :performSiteCode)
			                              OR (:locationAccessType = 'AS' AND NVL(perform_site_code, '!!!!') IN (
			                                      SELECT SITE_CODE FROM RL_USER_DEPT_SITES
			                                      WHERE OPERATING_FACILITY_ID = :facilityId
			                                        AND USER_ID = USER
			                                        AND SECTION_CODE = :sectionCode
			                                      UNION SELECT '!!!!' FROM DUAL))
			                              OR (:locationAccessType = 'AA' AND NVL(perform_site_code, '!') = NVL(:performSiteCode, NVL(perform_site_code, '!')))
			
			            )
			      )
			) sorted_result
			ORDER BY
			    CASE
			      WHEN sorted_result.URGENT_INDICATOR IS NULL OR sorted_result.URGENT_INDICATOR = '' THEN 4
			      WHEN sorted_result.URGENT_INDICATOR = 'S' THEN 1
			      WHEN sorted_result.URGENT_INDICATOR = 'U' THEN 2
			      WHEN sorted_result.URGENT_INDICATOR = 'R' THEN 3
			      ELSE 4
			    END ASC
			""", nativeQuery = true, countQuery = """
			SELECT COUNT(*) FROM (
			    SELECT
			        r.SPECIMEN_NO,
			        r.SPEC_REGD_DATE_TIME,
			        r.PATIENT_ID,
			        r.EPISODE_TYPE,
			        r.SOURCE_CODE,
			        r.URGENT_INDICATOR,
			        r.CATEGORY_CODE,
			        r.CATEGORY_YEAR,
			        r.CATEGORY_NUMBER,
			        pm.SHORT_NAME AS ND_LONG_NAME,
			        CASE
			            WHEN pm.SEX = 'F' THEN 'Female'
			            WHEN pm.SEX = 'M' THEN 'Male'
			            ELSE 'UNKNOWN'
			        END AS ND_SEX,
			        NVL(
			            (SELECT MAX(UNIT_NO)
			             FROM BD_LAB_SCREEN_GROUP_DTL b
			             WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
			               AND b.PERFORMING_FACILITY_ID = :facilityId),
			            (SELECT MAX(UNIT_NO)
			             FROM BT_LAB_SCREEN_GROUP_DTL bt
			             WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
			               AND bt.PERFORMING_FACILITY_ID = :facilityId)
			        ) AS ND_UNIT_NO
			    FROM RL_REQUEST_HEADER r
			    LEFT JOIN MP_PATIENT_MAST pm
			      ON r.PATIENT_ID = pm.PATIENT_ID
			    WHERE r.OPERATING_FACILITY_ID = :facilityId
			      AND r.SECTION_CODE = :sectionCode
			      AND (:priority IS NULL OR :priority IN ('A') OR r.URGENT_INDICATOR = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', r.URGENT_INDICATOR))
			      AND (:searchKeyword IS NULL
			           OR r.PATIENT_ID LIKE '%' || :searchKeyword || '%'
			           OR EXISTS (
			               SELECT 1
			               FROM BD_LAB_SCREEN_GROUP_DTL b
			               WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND UPPER(b.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
			                 AND b.PERFORMING_FACILITY_ID = :facilityId
			           )
			           OR EXISTS (
			               SELECT 1
			               FROM BT_LAB_SCREEN_GROUP_DTL bt
			               WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND UPPER(bt.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
			                 AND bt.PERFORMING_FACILITY_ID = :facilityId
			           ))
			      AND (:workGroupCode IS NULL
			           OR r.SPECIMEN_NO IN (
			               SELECT a.SPECIMEN_NO
			               FROM RL_TEST_RESULT a
			               JOIN RL_OUTST_WORK_GROUP_DTL b
			                 ON a.TEST_CODE = b.TEST_CODE
			                AND a.OPERATING_FACILITY_ID = b.OPERATING_FACILITY_ID
			               WHERE a.PATIENT_ID = r.PATIENT_ID
			                 AND a.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND NVL(a.CANCELLED_YN, 'N') <> 'Y'
			                 AND a.OPERATING_FACILITY_ID = :facilityId
			                 AND b.OUTST_WORK_GROUP_CODE = :workGroupCode
			           ))
			      AND (:locationAccessType NOT IN ('SA', 'SS') OR NVL(r.PERFORM_SITE_CODE, '!!!!') = :performSiteCode)
			      AND (
			           (:performSiteCode IS NULL)
			           OR (:performSiteCode IS NOT NULL AND r.PERFORM_SITE_CODE = :performSiteCode)
			      )
			      AND r.SPECIMEN_NO IN (
			
			                        SELECT specimen_no FROM rl_technician_review
			                        WHERE OPERATING_FACILITY_ID = :facilityId
			                          AND SECTION_CODE = :sectionCode
			                          AND (
			                              (:locationAccessType IN ('SA', 'SS') AND NVL(perform_site_code, '!!!!') = :performSiteCode)
			                              OR (:locationAccessType = 'AS' AND NVL(perform_site_code, '!!!!') IN (
			                                      SELECT SITE_CODE FROM RL_USER_DEPT_SITES
			                                      WHERE OPERATING_FACILITY_ID = :facilityId
			                                        AND USER_ID = USER
			                                        AND SECTION_CODE = :sectionCode
			                                      UNION SELECT '!!!!' FROM DUAL))
			                              OR (:locationAccessType = 'AA' AND NVL(perform_site_code, '!') = NVL(:performSiteCode, NVL(perform_site_code, '!')))
			
			            )
			      )
			)
			""")
	Page<Object[]> getListOfSpecimenResultsfForFirstReview(@Param("facilityId") String facilityId,
														   @Param("sectionCode") String sectionCode, @Param("priority") String priority,
														   @Param("searchKeyword") String searchKeyword, @Param("workGroupCode") String workGroupCode,
														   @Param("locationAccessType") String locationAccessType, @Param("performSiteCode") String performSiteCode,
														   Pageable pageable);





	@Query(value = """
			SELECT * FROM (
			    SELECT
			        r.SPECIMEN_NO,
			        r.SPEC_REGD_DATE_TIME,
			        r.PATIENT_ID,
			        r.EPISODE_TYPE,
			        r.SOURCE_CODE,
			        r.URGENT_INDICATOR,
			        r.CATEGORY_CODE,
			        r.CATEGORY_YEAR,
			        r.CATEGORY_NUMBER,
			        pm.SHORT_NAME AS ND_LONG_NAME,
			        CASE
			            WHEN pm.SEX = 'F' THEN 'Female'
			            WHEN pm.SEX = 'M' THEN 'Male'
			            ELSE 'UNKNOWN'
			        END AS ND_SEX,
			        NVL(
			            (SELECT MAX(UNIT_NO)
			             FROM BD_LAB_SCREEN_GROUP_DTL b
			             WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
			               AND b.PERFORMING_FACILITY_ID = :facilityId),
			            (SELECT MAX(UNIT_NO)
			             FROM BT_LAB_SCREEN_GROUP_DTL bt
			             WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
			               AND bt.PERFORMING_FACILITY_ID = :facilityId)
			        ) AS ND_UNIT_NO
			    FROM RL_REQUEST_HEADER r
			    LEFT JOIN MP_PATIENT_MAST pm
			      ON r.PATIENT_ID = pm.PATIENT_ID
			    WHERE r.OPERATING_FACILITY_ID = :facilityId
			      AND r.SECTION_CODE = :sectionCode
			      AND (:priority IS NULL OR :priority IN ('A') OR r.URGENT_INDICATOR = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', r.URGENT_INDICATOR))
			      AND (:searchKeyword IS NULL
			           OR r.PATIENT_ID LIKE '%' || :searchKeyword || '%'
			           OR UPPER(pm.SHORT_NAME) LIKE '%' || UPPER(:searchKeyword) || '%'
			           OR EXISTS (
			               SELECT 1
			               FROM BD_LAB_SCREEN_GROUP_DTL b
			               WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND UPPER(b.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
			                 AND b.PERFORMING_FACILITY_ID = :facilityId
			           )
			           OR EXISTS (
			               SELECT 1
			               FROM BT_LAB_SCREEN_GROUP_DTL bt
			               WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND UPPER(bt.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
			                 AND bt.PERFORMING_FACILITY_ID = :facilityId
			           ))
			      AND (:workGroupCode IS NULL
			           OR r.SPECIMEN_NO IN (
			               SELECT a.SPECIMEN_NO
			               FROM RL_TEST_RESULT a
			               JOIN RL_OUTST_WORK_GROUP_DTL b
			                 ON a.TEST_CODE = b.TEST_CODE
			                AND a.OPERATING_FACILITY_ID = b.OPERATING_FACILITY_ID
			               WHERE a.PATIENT_ID = r.PATIENT_ID
			                 AND a.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND NVL(a.CANCELLED_YN, 'N') <> 'Y'
			                 AND a.OPERATING_FACILITY_ID = :facilityId
			                 AND b.OUTST_WORK_GROUP_CODE = :workGroupCode
			           ))
			      AND (:locationAccessType NOT IN ('SA', 'SS') OR NVL(r.PERFORM_SITE_CODE, '!!!!') = :performSiteCode)
			      AND (
			           (:performSiteCode IS NULL)
			           OR (:performSiteCode IS NOT NULL AND r.PERFORM_SITE_CODE = :performSiteCode)
			      )
			      AND r.SPECIMEN_NO IN (
			
			                        SELECT specimen_no FROM rl_technician_review
			                        WHERE OPERATING_FACILITY_ID = :facilityId
			                          AND SECTION_CODE = :sectionCode
			                          AND (
			                              (:locationAccessType IN ('SA', 'SS') AND NVL(perform_site_code, '!!!!') = :performSiteCode)
			                              OR (:locationAccessType = 'AS' AND NVL(perform_site_code, '!!!!') IN (
			                                      SELECT SITE_CODE FROM RL_USER_DEPT_SITES
			                                      WHERE OPERATING_FACILITY_ID = :facilityId
			                                        AND USER_ID = USER
			                                        AND SECTION_CODE = :sectionCode
			                                      UNION SELECT '!!!!' FROM DUAL))
			                              OR (:locationAccessType = 'AA' AND NVL(perform_site_code, '!') = NVL(:performSiteCode, NVL(perform_site_code, '!')))
			
			            )
			      )
			) sorted_result
			""", nativeQuery = true, countQuery = """
			SELECT COUNT(*) FROM (
			    SELECT
			        r.SPECIMEN_NO,
			        r.SPEC_REGD_DATE_TIME,
			        r.PATIENT_ID,
			        r.EPISODE_TYPE,
			        r.SOURCE_CODE,
			        r.URGENT_INDICATOR,
			        r.CATEGORY_CODE,
			        r.CATEGORY_YEAR,
			        r.CATEGORY_NUMBER,
			        pm.SHORT_NAME AS ND_LONG_NAME,
			        CASE
			            WHEN pm.SEX = 'F' THEN 'Female'
			            WHEN pm.SEX = 'M' THEN 'Male'
			            ELSE 'UNKNOWN'
			        END AS ND_SEX,
			        NVL(
			            (SELECT MAX(UNIT_NO)
			             FROM BD_LAB_SCREEN_GROUP_DTL b
			             WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
			               AND b.PERFORMING_FACILITY_ID = :facilityId),
			            (SELECT MAX(UNIT_NO)
			             FROM BT_LAB_SCREEN_GROUP_DTL bt
			             WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
			               AND bt.PERFORMING_FACILITY_ID = :facilityId)
			        ) AS ND_UNIT_NO
			    FROM RL_REQUEST_HEADER r
			    LEFT JOIN MP_PATIENT_MAST pm
			      ON r.PATIENT_ID = pm.PATIENT_ID
			    WHERE r.OPERATING_FACILITY_ID = :facilityId
			      AND r.SECTION_CODE = :sectionCode
			      AND (:priority IS NULL OR :priority IN ('A') OR r.URGENT_INDICATOR = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', r.URGENT_INDICATOR))
			      AND (:searchKeyword IS NULL
			           OR r.PATIENT_ID LIKE '%' || :searchKeyword || '%'
			           OR UPPER(pm.SHORT_NAME) LIKE '%' || UPPER(:searchKeyword) || '%'
			           OR EXISTS (
			               SELECT 1
			               FROM BD_LAB_SCREEN_GROUP_DTL b
			               WHERE b.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND UPPER(b.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
			                 AND b.PERFORMING_FACILITY_ID = :facilityId
			           )
			           OR EXISTS (
			               SELECT 1
			               FROM BT_LAB_SCREEN_GROUP_DTL bt
			               WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND UPPER(bt.UNIT_NO) LIKE '%' || UPPER(:searchKeyword) || '%'
			                 AND bt.PERFORMING_FACILITY_ID = :facilityId
			           ))
			      AND (:workGroupCode IS NULL
			           OR r.SPECIMEN_NO IN (
			               SELECT a.SPECIMEN_NO
			               FROM RL_TEST_RESULT a
			               JOIN RL_OUTST_WORK_GROUP_DTL b
			                 ON a.TEST_CODE = b.TEST_CODE
			                AND a.OPERATING_FACILITY_ID = b.OPERATING_FACILITY_ID
			               WHERE a.PATIENT_ID = r.PATIENT_ID
			                 AND a.SPECIMEN_NO = r.SPECIMEN_NO
			                 AND NVL(a.CANCELLED_YN, 'N') <> 'Y'
			                 AND a.OPERATING_FACILITY_ID = :facilityId
			                 AND b.OUTST_WORK_GROUP_CODE = :workGroupCode
			           ))
			      AND (:locationAccessType NOT IN ('SA', 'SS') OR NVL(r.PERFORM_SITE_CODE, '!!!!') = :performSiteCode)
			      AND (
			           (:performSiteCode IS NULL)
			           OR (:performSiteCode IS NOT NULL AND r.PERFORM_SITE_CODE = :performSiteCode)
			      )
			      AND r.SPECIMEN_NO IN (
			
			                        SELECT specimen_no FROM rl_technician_review
			                        WHERE OPERATING_FACILITY_ID = :facilityId
			                          AND SECTION_CODE = :sectionCode
			                          AND (
			                              (:locationAccessType IN ('SA', 'SS') AND NVL(perform_site_code, '!!!!') = :performSiteCode)
			                              OR (:locationAccessType = 'AS' AND NVL(perform_site_code, '!!!!') IN (
			                                      SELECT SITE_CODE FROM RL_USER_DEPT_SITES
			                                      WHERE OPERATING_FACILITY_ID = :facilityId
			                                        AND USER_ID = USER
			                                        AND SECTION_CODE = :sectionCode
			                                      UNION SELECT '!!!!' FROM DUAL))
			                              OR (:locationAccessType = 'AA' AND NVL(perform_site_code, '!') = NVL(:performSiteCode, NVL(perform_site_code, '!')))
			
			            )
			      )
			)
			""")
	Page<Object[]> getListOfSpecimenResultsBasedOnColumnForFirstReview(@Param("facilityId") String facilityId,
																	   @Param("sectionCode") String sectionCode, @Param("priority") String priority,
																	   @Param("searchKeyword") String searchKeyword, @Param("workGroupCode") String workGroupCode,
																	   @Param("locationAccessType") String locationAccessType, @Param("performSiteCode") String performSiteCode,
																	   Pageable pageable);

	@Query(value = """
				SELECT NVL(VALUE_1,'N')       
	            FROM SM_FUNCTION_CONTROL,SM_SITE_PARAM
	            WHERE SM_FUNCTION_CONTROL.SITE_ID=SM_SITE_PARAM.CUSTOMER_ID
	            AND MODULE_ID='RL'
	            AND FUNCTIONALITY_ID = 'RL_ASSIGN_TO_USERS'
			""", nativeQuery = true)
	String getParamAssignTo();

	@Query(value = "SELECT REMARK_TEXT " +
			"FROM RL_RESULT_MODIFY_REASON " +
			"WHERE SPECIMEN_NO = :specimenNo " +
			"ORDER BY RELEASED_DATE DESC " +
			"FETCH FIRST 1 ROWS ONLY",
			nativeQuery = true)
	Object[] findLatestRemarkBySpecimenNo(@Param("specimenNo") String specimenNo);

}