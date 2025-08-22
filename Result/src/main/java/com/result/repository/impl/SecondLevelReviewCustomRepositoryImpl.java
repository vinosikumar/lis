package com.result.repository.impl;

import com.result.repository.SecondLevelReviewCustomRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Repository
public class SecondLevelReviewCustomRepositoryImpl implements SecondLevelReviewCustomRepository {


    @PersistenceContext
    private EntityManager entityManager;

    private static final String SPECIMEN_NO = "SPECIMEN_NO";
    private static final String PATIENT_ID = "PATIENT_ID";
    private static final String PATIENT_NAME = "PATIENT_NAME";
    private static final String SPEC_COLLTD_DATE_TIME = "SPEC_COLLTD_DATE_TIME";
    private static final String SPEC_REGD_DATE_TIME = "SPEC_REGD_DATE_TIME";
    private static final String ND_SEX = "ND_SEX";
    private static final String SOURCE_CODE = "SOURCE_CODE";
    private static final String ND_UNIT_NO = "ND_UNIT_NO";
    private static final String CATEGORY_CODE = "CATEGORY_CODE";
    private static final String CATEGORY_YEAR = "CATEGORY_YEAR";
    private static final String CATEGORY_NUMBER = "CATEGORY_NUMBER";
    private static final String ND_LONG_NAME = "ND_LONG_NAME";

    @Override
    public Page<Object[]> getListOfSpecimenResultsForSecondLevel(String facilityId, String sectionCode, String priority,
                                                   String searchKeyword, String workGroupCode, String locationAccessType, String performSiteCode,
                                                   Pageable pageable) {

        StringBuilder orderByClause = new StringBuilder("ORDER BY ");
        if (pageable.getSort().isSorted()) {
            List<String> sortItems = new ArrayList<>();
            pageable.getSort().forEach(order -> {
                String sortItem;
                switch (order.getProperty()) {
                    case ND_SEX:
                        sortItem = "CASE WHEN pm.SEX = 'F' THEN 'Female' WHEN pm.SEX = 'M' THEN 'Male' ELSE 'UNKNOWN' END " + order.getDirection().name();
                        break;
                    case ND_UNIT_NO:
                        sortItem = "COALESCE( (SELECT MAX(UNIT_NO) FROM BD_LAB_SCREEN_GROUP_DTL b WHERE b.SPECIMEN_NO = r.SPECIMEN_NO AND b.PERFORMING_FACILITY_ID = :facilityId), (SELECT MAX(UNIT_NO) FROM BT_LAB_SCREEN_GROUP_DTL bt WHERE bt.SPECIMEN_NO = r.SPECIMEN_NO AND bt.PERFORMING_FACILITY_ID = :facilityId) ) " + order.getDirection().name();
                        break;
                    case ND_LONG_NAME:
                        sortItem = "pm.SHORT_NAME " + order.getDirection().name();
                        break;
                    default:
                        sortItem = "r." + order.getProperty() + " " + order.getDirection().name();
                }
                sortItems.add(sortItem);
            });
            orderByClause.append(String.join(", ", sortItems));
        } else {
            orderByClause.append("SPEC_REGD_DATE_TIME DESC");
        }

        StringBuilder sql = new StringBuilder();

        sql.append("""
            WITH RankedResults AS (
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
            ) AS ND_UNIT_NO,
                       ROW_NUMBER() OVER ("""
                + orderByClause +
                """
                , r.SPECIMEN_NO ASC
                ) as row_num
 FROM RL_REQUEST_HEADER r
 LEFT JOIN MP_PATIENT_MAST pm ON r.PATIENT_ID = pm.PATIENT_ID
        WHERE r.OPERATING_FACILITY_ID = :facilityId
          AND r.SECTION_CODE = :sectionCode
""");

        if (StringUtils.hasText(priority)) {
            sql.append(" AND (:priority IS NULL OR :priority = 'A' OR r.URGENT_INDICATOR = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', r.URGENT_INDICATOR))   ");
        }

        if (StringUtils.hasText(searchKeyword)) {
            sql.append("""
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
                    """);
        }

        if (StringUtils.hasText(workGroupCode)) {
            sql.append("""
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
                    """);
        }

        if (StringUtils.hasText(locationAccessType) && (locationAccessType.equals("SA") || locationAccessType.equals("SS"))) {
            sql.append(" AND NVL(r.PERFORM_SITE_CODE, '!!!!') = :performSiteCode ");
        }

        if (StringUtils.hasText(performSiteCode)) {
            sql.append(" AND r.PERFORM_SITE_CODE = :performSiteCode ");
        }

        sql.append("""
                  AND r.SPECIMEN_NO IN (
            SELECT specimen_no FROM rl_normal_review
            WHERE operating_facility_id = :facilityId
              AND section_code = :sectionCode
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
            UNION
            SELECT specimen_no FROM rl_normal_review
            WHERE operating_facility_id = :facilityId
              AND section_code = :sectionCode
              AND :locationAccessType = 'AA'
        )
        AND NVL(r.CANCELLED_YN, 'N') <> 'Y'
                    )) select * from RankedResults
                    where row_num BETWEEN :start AND :end
                """);

        Query query = entityManager.createNativeQuery(sql.toString());
        query.setParameter("facilityId", facilityId);
        query.setParameter("sectionCode", sectionCode);
        if (StringUtils.hasText(priority))
            query.setParameter("priority", priority);
        if (StringUtils.hasText(searchKeyword))
            query.setParameter("searchKeyword", searchKeyword);
        if (StringUtils.hasText(workGroupCode))
            query.setParameter("workGroupCode", workGroupCode);
        if (StringUtils.hasText(performSiteCode))
            query.setParameter("performSiteCode", performSiteCode);
        if(StringUtils.hasText(locationAccessType)){
            query.setParameter("locationAccessType", locationAccessType);
        }

        int start = (int) pageable.getOffset() + 1;
        int end = start + pageable.getPageSize() - 1;
        query.setParameter("start", start);
        query.setParameter("end", end);

        @SuppressWarnings("unchecked")
        List<Object[]> results = query.getResultList();
        String countSql = """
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
    """;

        Query countQuery = entityManager.createNativeQuery(countSql);
        countQuery.setParameter("facilityId", facilityId);
        countQuery.setParameter("sectionCode", sectionCode);
        countQuery.setParameter("priority", priority);
        countQuery.setParameter("searchKeyword", searchKeyword);
        countQuery.setParameter("workGroupCode", workGroupCode);
        countQuery.setParameter("performSiteCode", performSiteCode);
        countQuery.setParameter("locationAccessType", locationAccessType);
        Long total = ((Number) countQuery.getSingleResult()).longValue();
        return new PageImpl<>(results, pageable, total);
    }

}
