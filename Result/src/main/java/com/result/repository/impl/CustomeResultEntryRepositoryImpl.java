package com.result.repository.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import com.result.repository.CustomeResultEntryRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;

@Repository
public class CustomeResultEntryRepositoryImpl implements CustomeResultEntryRepository {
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
    public Page<Object[]> getListOfSpecimenResults(String facilityId, String sectionCode, String priority,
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
                SELECT r.SPECIMEN_NO,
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
                LEFT JOIN ( SELECT PATIENT_ID, SHORT_NAME, SEX FROM RL_PATIENT_MAST UNION SELECT PATIENT_ID, SHORT_NAME, SEX FROM MP_PATIENT_MAST ) pm
               ON r.PATIENT_ID = pm.PATIENT_ID
                WHERE r.OPERATING_FACILITY_ID = :facilityId
                  AND r.SECTION_CODE = :sectionCode
            """);

        if (StringUtils.hasText(priority)) {
            sql.append(" AND (:priority = 'A' OR r.URGENT_INDICATOR = DECODE(:priority, 'R', 'R', 'S', 'S', 'U', 'U', 'A', r.URGENT_INDICATOR)) ");
        }

        if (StringUtils.hasText(searchKeyword)) {
            sql.append("""
                        AND (
                            UPPER(r.PATIENT_ID) LIKE '%' || UPPER(:searchKeyword) || '%'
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
                    """);
        }

        if (StringUtils.hasText(workGroupCode)) {
            sql.append("""
                        AND r.SPECIMEN_NO IN (
                            SELECT a.SPECIMEN_NO
                            FROM RL_TEST_RESULT a
                            JOIN RL_OUTST_WORK_GROUP_DTL b ON a.TEST_CODE = b.TEST_CODE
                                AND a.OPERATING_FACILITY_ID = b.OPERATING_FACILITY_ID
                            WHERE a.PATIENT_ID = r.PATIENT_ID
                              AND a.SPECIMEN_NO = r.SPECIMEN_NO
                              AND NVL(a.CANCELLED_YN, 'N') <> 'Y'
                              AND a.OPERATING_FACILITY_ID = :facilityId
                              AND b.OUTST_WORK_GROUP_CODE = :workGroupCode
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
                    ))select * from RankedResults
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

        int start = (int) pageable.getOffset() + 1;
        int end = start + pageable.getPageSize() - 1;
        query.setParameter("start", start);
        query.setParameter("end", end);

        @SuppressWarnings("unchecked")
        List<Object[]> results = query.getResultList();
        String countSql = """
                WITH filtered_specimens AS (
                    SELECT SPECIMEN_NO
                      FROM RL_OUTSTANDING_WORK
                     WHERE OPERATING_FACILITY_ID = :facilityId
                       AND SECTION_CODE           = :sectionCode
                       AND SPECIMEN_NO NOT IN (
                           SELECT SPECIMEN_NO FROM RL_TECHNICIAN_REVIEW WHERE OPERATING_FACILITY_ID = :facilityId
                           UNION
                           SELECT SPECIMEN_NO FROM RL_ABNORMAL_REVIEW   WHERE OPERATING_FACILITY_ID = :facilityId
                           UNION
                           SELECT SPECIMEN_NO FROM RL_NORMAL_REVIEW     WHERE OPERATING_FACILITY_ID = :facilityId
                       )
                )
                SELECT COUNT(DISTINCT r.SPECIMEN_NO)
                  FROM RL_REQUEST_HEADER r
                  LEFT JOIN ( SELECT PATIENT_ID, SHORT_NAME, SEX FROM RL_PATIENT_MAST UNION SELECT PATIENT_ID, SHORT_NAME, SEX FROM MP_PATIENT_MAST ) pm
                    ON r.PATIENT_ID = pm.PATIENT_ID
                  INNER JOIN filtered_specimens fs
                    ON r.SPECIMEN_NO = fs.SPECIMEN_NO
                 WHERE r.OPERATING_FACILITY_ID = :facilityId
                   AND r.SECTION_CODE           = :sectionCode
                   AND (
                       :priority      IS NULL
                    OR :priority IN ('A')
                    OR r.URGENT_INDICATOR = DECODE(
                         :priority,
                         'R','R',
                         'S','S',
                         'U','U',
                         'A', r.URGENT_INDICATOR
                      )
                   )
                   AND (
                       :searchKeyword IS NULL
                    OR UPPER(r.PATIENT_ID)   LIKE '%' || UPPER(:searchKeyword) || '%'
                    OR UPPER(pm.SHORT_NAME)  LIKE '%' || UPPER(:searchKeyword) || '%'
                    OR EXISTS (
                         SELECT 1
                           FROM BD_LAB_SCREEN_GROUP_DTL b
                          WHERE b.SPECIMEN_NO                = r.SPECIMEN_NO
                            AND b.UNIT_NO                   = :searchKeyword
                            AND b.PERFORMING_FACILITY_ID    = :facilityId
                       )
                    OR EXISTS (
                         SELECT 1
                           FROM BT_LAB_SCREEN_GROUP_DTL bt
                          WHERE bt.SPECIMEN_NO               = r.SPECIMEN_NO
                            AND bt.UNIT_NO                  = :searchKeyword
                            AND bt.PERFORMING_FACILITY_ID   = :facilityId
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
                          WHERE a.PATIENT_ID               = r.PATIENT_ID
                            AND a.SPECIMEN_NO              = r.SPECIMEN_NO
                            AND NVL(a.CANCELLED_YN,'N')   <> 'Y'
                            AND a.OPERATING_FACILITY_ID    = :facilityId
                            AND b.OUTST_WORK_GROUP_CODE    = :workGroupCode
                       )
                   )
                   AND (
                       :locationAccessType NOT IN ('SA','SS')
                    OR NVL(r.PERFORM_SITE_CODE,'!!!!') = :performSiteCode
                   )
                   AND (
                       :performSiteCode IS NULL
                    OR r.PERFORM_SITE_CODE = :performSiteCode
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
