package com.order.repository.impl;

import com.order.model.OrderHistoryEntity;
import com.order.repository.CustomOrderHistoryRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of the CustomOrderHistoryRepository interface.
 * This class provides custom query execution with dynamic sorting and pagination
 * to ensure consistent results across different pages.
 */
@Repository
public class CustomOrderHistoryRepositoryImpl implements CustomOrderHistoryRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<OrderHistoryEntity> getHospitalOrdersWithDynamicSort(
            String orderTypeCode,
            String facilityId,
            String regPossBeforeCollYn,
            String applicationVersion,
            String regPossBeforeDispYn,
            String priority,
            String[] orderStatusTypes,
            String performSiteCode,
            String searchKeyword,
            Pageable pageable) {

        // Build the base query
        StringBuilder queryBuilder = new StringBuilder();
        queryBuilder.append("SELECT DISTINCT OHV.ORDER_ID AS OHV_ORDER_ID, OHV.* ")
                .append("FROM OR_ORDER_HIS_VW OHV ")
                .append("LEFT JOIN OR_ORDER_LINE_HIS_VW OLV ON OHV.ORDER_ID = OLV.ORDER_ID ")
                .append("WHERE OHV.ORDER_TYPE_CODE = :orderTypeCode ");

        // Add search conditions
        queryBuilder.append("AND ( ")
                .append(":searchKeyword IS NULL ")
                .append("OR OHV.PATIENT_ID LIKE  :searchKeyword ")
                .append("OR OHV.PATIENT_ID LIKE CONCAT('%', :searchKeyword) ")
                .append(") ");

        // Add subquery for order filtering
        queryBuilder.append("AND OHV.ORDER_ID IN ( ")
                .append("    SELECT DISTINCT B.ORDER_ID ")
                .append("    FROM RL_ORDER_OUTSTAND A, OR_ORDER_LINE_LB B ")
                .append("    WHERE B.ORDER_ID = A.ORDER_ID ")
                .append("    AND A.ORDER_TYPE_CODE = :orderTypeCode ")
                .append("    AND B.ORDER_LINE_NUM = 1 ")
                .append("    AND A.START_DATE_TIME < CURRENT_DATE + INTERVAL '1' DAY ")
                .append("    AND COALESCE(A.PERFORMING_FACILITY_ID, A.ORDERING_FACILITY_ID) = :facilityId ")
                .append("    AND ( ")
                .append("        (COALESCE(B.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X') AND :regPossBeforeCollYn = 'N') ")
                .append("        OR (COALESCE(B.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X', 'P') AND :regPossBeforeCollYn = 'Y') ")
                .append("    ) ")
                .append("    AND ( ")
                .append("        :regPossBeforeCollYn = 'Y' ")
                .append("        OR (COALESCE(B.COLL_REQD_YN, 'N') = 'N' AND :applicationVersion = '4.1') ")
                .append("        OR ( ")
                .append("            (:applicationVersion = '4.1' AND COALESCE(B.COLL_REQD_YN, 'N') = 'Y' AND COALESCE(B.SPECIMEN_COLLECT_YN, 'N') = 'Y') ")
                .append("            OR (:applicationVersion = '2.1' AND COALESCE(B.SPECIMEN_COLLECT_YN, 'N') = 'Y') ")
                .append("        ) ")
                .append("    ) ")
                .append("    AND ( ")
                .append("        :regPossBeforeDispYn = 'Y' ")
                .append("        OR COALESCE(B.DISPATCH_REQD_YN, 'N') = 'N' ")
                .append("        OR (COALESCE(B.DISPATCH_REQD_YN, 'N') = 'Y' AND COALESCE(B.SPECIMEN_DISPATCH_YN, 'N') = 'Y') ")
                .append("    ) ")
                .append("    AND COALESCE(A.PERFORMING_FACILITY_ID, A.ORDERING_FACILITY_ID) = :facilityId ")
                .append(") ");

        // Add order status filter - Handle array parameter for Oracle
        queryBuilder.append("AND OHV.ORDER_STATUS IN ( ")
                .append("    SELECT DISTINCT ORDER_STATUS_CODE ")
                .append("    FROM OR_ORDER_STATUS_CODE ")
                .append("    WHERE ORDER_STATUS_TYPE IN (");

        // Create dynamic IN clause for orderStatusTypes
        for (int i = 0; i < orderStatusTypes.length; i++) {
            if (i > 0) {
                queryBuilder.append(", ");
            }
            queryBuilder.append(":orderStatusType").append(i);
        }
        queryBuilder.append(") ");
        queryBuilder.append(") ");

        // Add priority filter
        queryBuilder.append("AND OHV.PRIORITY = ")
                .append("CASE :priority ")
                .append("    WHEN 'R' THEN 'R' ")
                .append("    WHEN 'S' THEN 'S' ")
                .append("    WHEN 'U' THEN 'U' ")
                .append("    WHEN 'A' THEN OHV.PRIORITY ")
                .append("END ");

        // Add performing site code filter
        queryBuilder.append("AND NVL(OHV.PERFORMING_DEPTLOC_CODE, '!') = NVL(:performSiteCode, NVL(OHV.PERFORMING_DEPTLOC_CODE, '!')) ");

        // Add dynamic sorting
        if (pageable.getSort().isSorted()) {
            queryBuilder.append("ORDER BY ");
            List<String> sortClauses = new ArrayList<>();

            for (Sort.Order order : pageable.getSort()) {
                String property = order.getProperty();
                String direction = order.getDirection().name();
                if (property.equalsIgnoreCase("PATIENT_CLASS")) {
                    sortClauses.add("(CASE " +
                            "WHEN OHV.PATIENT_CLASS = 'IP' THEN 1 " +  // Inpatient first
                            "WHEN OHV.PATIENT_CLASS IN ('OP', 'EM', 'DC') THEN 2 " +  // Outpatient next
                            "WHEN OHV.PATIENT_CLASS = 'XT' THEN 3 " +  // Referral last
                            "ELSE 4 END) " + direction); // Apply dynamic ASC/DESC
				} else if (property.equalsIgnoreCase("SOURCE_TYPE")) {
					sortClauses.add("(CASE " + "WHEN OHV.SOURCE_TYPE = 'C' THEN 1 " + // Clinical first
							"WHEN OHV.SOURCE_TYPE IN ('R', 'W', 'C') THEN 2 " + // Reffera next
							"WHEN OHV.SOURCE_TYPE = 'W' THEN 3 " + // Ward last
							"ELSE 4 END) " + direction); // Apply dynamic ASC/DESC
				}
                else {
                    // Map the property to the actual column name if needed
                    String columnName = mapPropertyToColumnName(property);
                    sortClauses.add(columnName + " " + direction);
                }
            }

            queryBuilder.append(String.join(", ", sortClauses));

            // Add ORDER_ID as secondary sort to ensure consistent ordering
            queryBuilder.append(", OHV.ORDER_ID ASC");
        } else {
            // Default sort by ORDER_ID to ensure consistent ordering
            queryBuilder.append("ORDER BY OHV.ORDER_ID ASC");
        }

        // Create the query
        Query query = entityManager.createNativeQuery(queryBuilder.toString(), OrderHistoryEntity.class);

        // Set parameters
        query.setParameter("orderTypeCode", orderTypeCode);
        query.setParameter("facilityId", facilityId);
        query.setParameter("regPossBeforeCollYn", regPossBeforeCollYn);
        query.setParameter("applicationVersion", applicationVersion);
        query.setParameter("regPossBeforeDispYn", regPossBeforeDispYn);
        query.setParameter("priority", priority);
        // Set individual parameters for orderStatusTypes
        for (int i = 0; i < orderStatusTypes.length; i++) {
            query.setParameter("orderStatusType" + i, orderStatusTypes[i]);
        }
        query.setParameter("performSiteCode", performSiteCode);

        String searchKeywordLike = (searchKeyword != null) ? searchKeyword + "%" : null;
        query.setParameter("searchKeyword", searchKeywordLike);

        // Set pagination
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());

        // Execute query
        List<OrderHistoryEntity> results = query.getResultList();

        // Count total elements using the same approach for orderStatusTypes
        String countQueryStr = buildCountQuery(orderStatusTypes.length);
        Query countQuery = entityManager.createNativeQuery(countQueryStr);
        countQuery.setParameter("orderTypeCode", orderTypeCode);
        countQuery.setParameter("facilityId", facilityId);
        countQuery.setParameter("regPossBeforeCollYn", regPossBeforeCollYn);
        countQuery.setParameter("applicationVersion", applicationVersion);
        countQuery.setParameter("regPossBeforeDispYn", regPossBeforeDispYn);
        countQuery.setParameter("priority", priority);
        // Set individual parameters for orderStatusTypes
        for (int i = 0; i < orderStatusTypes.length; i++) {
            countQuery.setParameter("orderStatusType" + i, orderStatusTypes[i]);
        }
        countQuery.setParameter("performSiteCode", performSiteCode);
        countQuery.setParameter("searchKeyword", searchKeywordLike);

        Long totalElements = ((Number) countQuery.getSingleResult()).longValue();

        // Create page
        return new PageImpl<>(results, pageable, totalElements);
    }

    /**
     * Maps the property name from the pageable to the actual column name in the database.
     *
     * @param property the property name from the pageable
     * @return the corresponding column name in the database
     */
    private String mapPropertyToColumnName(String property) {
        return switch (property.toUpperCase()) {
            case "ORDERID" -> "OHV.ORDER_ID";
            case "PATIENTID" -> "OHV.PATIENT_ID";
            case "EPISODEID" -> "OHV.EPISODE_ID";
            case "ORDDATETIME" -> "OHV.ORD_DATE_TIME";
            case "SOURCETYPE" -> "OHV.SOURCE_TYPE";
            case "SOURCECODE" -> "OHV.SOURCE_CODE";
            case "DOCTORNAME", "ORD_PRACT_ID" -> "OHV.ORD_PRACT_ID";
            case "PRIORITY" -> "OHV.PRIORITY";
            case "ORDERSTATUS" -> "OHV.ORDER_STATUS";
            case "PERFORMSITECODE" -> "OHV.PERFORMING_DEPTLOC_CODE";
            case "SPECIMENNUMBER" -> "OLV.ACCESSION_NUM";
            default -> "OHV." + property;
        };
    }

    /**
     * Builds the count query for pagination.
     *
     * @param orderStatusTypesCount the number of orderStatusTypes elements
     * @return the count query string
     */
    private String buildCountQuery(int orderStatusTypesCount) {
        StringBuilder countQueryBuilder = new StringBuilder();
        countQueryBuilder.append("SELECT COUNT(DISTINCT OHV.ORDER_ID) ")
                .append("FROM OR_ORDER_HIS_VW OHV ")
                .append("LEFT JOIN OR_ORDER_LINE_HIS_VW OLV ON OHV.ORDER_ID = OLV.ORDER_ID ")
                .append("WHERE OHV.ORDER_TYPE_CODE = :orderTypeCode ")
                .append("AND ( ")
                .append("    :searchKeyword IS NULL ")
                .append("    OR OHV.PATIENT_ID LIKE :searchKeyword ")
                .append("    OR OHV.PATIENT_ID LIKE CONCAT('%', :searchKeyword) ")
                .append(") ")
                .append("AND OHV.ORDER_ID IN ( ")
                .append("    SELECT DISTINCT B.ORDER_ID ")
                .append("    FROM RL_ORDER_OUTSTAND A, OR_ORDER_LINE_LB B ")
                .append("    WHERE B.ORDER_ID = A.ORDER_ID ")
                .append("    AND A.ORDER_TYPE_CODE = :orderTypeCode ")
                .append("    AND B.ORDER_LINE_NUM = 1 ")
                .append("    AND A.START_DATE_TIME < CURRENT_DATE + INTERVAL '1' DAY ")
                .append("    AND COALESCE(A.PERFORMING_FACILITY_ID, A.ORDERING_FACILITY_ID) = :facilityId ")
                .append("    AND ( ")
                .append("        (COALESCE(B.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X') AND :regPossBeforeCollYn = 'N') ")
                .append("        OR (COALESCE(B.COLL_LABEL_GEN_RULE, 'X') IN ('G', 'X', 'P') AND :regPossBeforeCollYn = 'Y') ")
                .append("    ) ")
                .append("    AND ( ")
                .append("        :regPossBeforeCollYn = 'Y' ")
                .append("        OR (COALESCE(B.COLL_REQD_YN, 'N') = 'N' AND :applicationVersion = '4.1') ")
                .append("        OR ( ")
                .append("            (:applicationVersion = '4.1' AND COALESCE(B.COLL_REQD_YN, 'N') = 'Y' AND COALESCE(B.SPECIMEN_COLLECT_YN, 'N') = 'Y') ")
                .append("            OR (:applicationVersion = '2.1' AND COALESCE(B.SPECIMEN_COLLECT_YN, 'N') = 'Y') ")
                .append("        ) ")
                .append("    ) ")
                .append("    AND ( ")
                .append("        :regPossBeforeDispYn = 'Y' ")
                .append("        OR COALESCE(B.DISPATCH_REQD_YN, 'N') = 'N' ")
                .append("        OR (COALESCE(B.DISPATCH_REQD_YN, 'N') = 'Y' AND COALESCE(B.SPECIMEN_DISPATCH_YN, 'N') = 'Y') ")
                .append("    ) ")
                .append("    AND COALESCE(A.PERFORMING_FACILITY_ID, A.ORDERING_FACILITY_ID) = :facilityId ")
                .append(") ")
                .append("AND OHV.ORDER_STATUS IN ( ")
                .append("    SELECT DISTINCT ORDER_STATUS_CODE ")
                .append("    FROM OR_ORDER_STATUS_CODE ")
                .append("    WHERE ORDER_STATUS_TYPE IN (");

        // Create dynamic IN clause for orderStatusTypes
        for (int i = 0; i < orderStatusTypesCount; i++) {
            if (i > 0) {
                countQueryBuilder.append(", ");
            }
            countQueryBuilder.append(":orderStatusType").append(i);
        }
        countQueryBuilder.append(") ")
                .append(") ")
                .append("AND OHV.PRIORITY = ")
                .append("    CASE :priority ")
                .append("        WHEN 'R' THEN 'R' ")
                .append("        WHEN 'S' THEN 'S' ")
                .append("        WHEN 'U' THEN 'U' ")
                .append("        WHEN 'A' THEN OHV.PRIORITY ")
                .append("    END ")
                .append("AND NVL(OHV.PERFORMING_DEPTLOC_CODE, '!') = NVL(:performSiteCode, NVL(OHV.PERFORMING_DEPTLOC_CODE, '!'))");

        return countQueryBuilder.toString();
    }
}