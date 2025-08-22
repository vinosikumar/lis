package com.acknowledge.repository.impl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.acknowledge.repository.CustomAcknowledgeVerifyRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;

@Repository
public class CustomAcknowledgeVerifyRepositoryImpl implements CustomAcknowledgeVerifyRepository {
	@PersistenceContext
	private EntityManager entityManager;
	public static final String SPECIMEN_NO = "SPECIMEN_NO";
	public static final String PATIENT_ID = "PATIENT_ID";
	public static final String PATIENT_NAME = "PATIENT_NAME";
	public static final String SPEC_COLLTD_DATE_TIME = "SPEC_COLLTD_DATE_TIME";
	public static final String SPEC_REGD_DATE_TIME = "SPEC_REGD_DATE_TIME";

	/**
	 * query for AA
	 * @param sectionCode
	 * @param facilityId
	 * @param locAccessType
	 * @param performSiteCode
	 * @param pageable
	 * @return
	 */
	@Override
	public Page<Object[]> fetchRequestHeadersCustom(String sectionCode, String facilityId, String locAccessType,
			String performSiteCode, Pageable pageable) throws IOException,InterruptedException {
		// Define the mapping for sort properties to actual database columns
		String orderByClause;
		String innerOrderByClause;
		
		if (pageable.getSort().isSorted()) {
			// Process the sort information from pageable
			List<String> outerSortItems = new ArrayList<>();
			List<String> innerSortItems = new ArrayList<>();
			
			pageable.getSort().forEach(order -> {
				String outerProperty;
				String innerProperty;
				
				switch (order.getProperty()) {
					case SPECIMEN_NO:
						outerProperty = SPECIMEN_NO;
						innerProperty = "RH.SPECIMEN_NO";
						break;
					case PATIENT_ID:
						outerProperty = PATIENT_ID;
						innerProperty = "RH.PATIENT_ID";
						break;
					case PATIENT_NAME:
						outerProperty = PATIENT_NAME;
						innerProperty = "COALESCE(RP.SHORT_NAME, MP.SHORT_NAME)";
						break;
					case SPEC_COLLTD_DATE_TIME:
						outerProperty = "TO_DATE(SPEC_COLLTD_DATE_TIME, 'DD/MM/YYYY HH24:MI')";
						innerProperty = "RH.SPEC_COLLTD_DATE_TIME";
						break;
					case SPEC_REGD_DATE_TIME:
					default:
						outerProperty = "TO_DATE(SPEC_REGD_DATE_TIME, 'DD/MM/YYYY HH24:MI')";
						innerProperty = "RH.SPEC_REGD_DATE_TIME";
						break;
				}
				
				outerSortItems.add(outerProperty + " " + order.getDirection());
				innerSortItems.add(innerProperty + " " + order.getDirection());
			});
			
			orderByClause = String.join(", ", outerSortItems);
			innerOrderByClause = String.join(", ", innerSortItems);
		} else {
			// Default sort order if no sort is specified
			orderByClause = "TO_DATE(SPEC_REGD_DATE_TIME, 'DD/MM/YYYY HH24:MI') DESC";
			innerOrderByClause = "RH.SPEC_REGD_DATE_TIME DESC";
		}

		String baseSelect = """
				SELECT * FROM (
				    SELECT
				            RH.SPECIMEN_NO,
				            RH.PATIENT_ID,
				            TO_CHAR(RH.SPEC_REGD_DATE_TIME, 'DD/MM/YYYY HH24:MI') AS SPEC_REGD_DATE_TIME,
				            RH.EPISODE_TYPE,
				            TO_CHAR(RH.SPEC_COLLTD_DATE_TIME, 'DD/MM/YYYY HH24:MI') AS SPEC_COLLTD_DATE_TIME,
				            COALESCE(RP.SHORT_NAME, MP.SHORT_NAME) AS PATIENT_NAME,
				            ROW_NUMBER() OVER (PARTITION BY RH.SPECIMEN_NO ORDER BY %s) AS RN
				        FROM
				            RL_REQUEST_HEADER RH
				        LEFT JOIN RL_PATIENT_MAST RP ON RP.PATIENT_ID = RH.PATIENT_ID
				        LEFT JOIN MP_PATIENT_MAST MP ON MP.PATIENT_ID = RH.PATIENT_ID
				        WHERE
				            RH.SPECIMEN_NO IN (
				                SELECT SPECIMEN_NO
				                FROM RL_SPECIMENS_FOR_VERIFY
				                WHERE OPERATING_FACILITY_ID = :facilityId
				                  AND SECTION_CODE = :sectionCode
				            )
				            AND RH.OPERATING_FACILITY_ID = :facilityId
				            AND NVL(RH.CANCELLED_YN, 'N') <> 'Y'
				            AND :locAccessType = 'AA'
				            AND NVL(RH.PERFORM_SITE_CODE, '!') = NVL(:performSiteCode, NVL(RH.PERFORM_SITE_CODE, '!'))
				) WHERE RN = 1 ORDER BY %s
				""";

		// Format the query with both the row_number ordering and the final result ordering
		String finalQuery = String.format(baseSelect, innerOrderByClause, orderByClause);
		Query query = entityManager.createNativeQuery(finalQuery);
		query.setParameter("sectionCode", sectionCode);
		query.setParameter("facilityId", facilityId);
		query.setParameter("locAccessType", locAccessType);
		query.setParameter("performSiteCode", performSiteCode);
		query.setFirstResult((int) pageable.getOffset());
		query.setMaxResults(pageable.getPageSize());

		@SuppressWarnings("unchecked")
		List<Object[]> resultList = query.getResultList();

		// Count query
		String countQueryStr = """
				SELECT COUNT(*)
				FROM (
				    SELECT RH.SPECIMEN_NO
				    FROM RL_REQUEST_HEADER RH
				    WHERE RH.SPECIMEN_NO IN (
				        SELECT SPECIMEN_NO
				        FROM RL_SPECIMENS_FOR_VERIFY
				        WHERE OPERATING_FACILITY_ID = :facilityId
				          AND SECTION_CODE = :sectionCode
				    )
				    AND RH.OPERATING_FACILITY_ID = :facilityId
				    AND NVL(RH.CANCELLED_YN, 'N') <> 'Y'
				    AND :locAccessType = 'AA'
				    AND NVL(RH.PERFORM_SITE_CODE, '!') = NVL(:performSiteCode, NVL(RH.PERFORM_SITE_CODE, '!'))
				    GROUP BY RH.SPECIMEN_NO
				)
				""";

		Query countQuery = entityManager.createNativeQuery(countQueryStr);
		countQuery.setParameter("sectionCode", sectionCode);
		countQuery.setParameter("facilityId", facilityId);
		countQuery.setParameter("locAccessType", locAccessType);
		countQuery.setParameter("performSiteCode", performSiteCode);

		Number totalCount = ((Number) countQuery.getSingleResult());

		return new PageImpl<>(resultList, pageable, totalCount.longValue());
	}
	/**
	 * query for SA and SS
	 * @param facilityId
	 * @param sectionCode
	 * @param locAccessType
	 * @param performSiteCode
	 * @param pageable
	 * @return
	 */
	@Override
	public Page<Object[]> fetchSpecimenListForSAAndSS(String facilityId, String sectionCode, String locAccessType,
			String performSiteCode, Pageable pageable) throws IOException,InterruptedException {
				String orderByClause;
				String innerOrderByClause;
				
				if (pageable.getSort().isSorted()) {
					// Process the sort information from pageable
					List<String> outerSortItems = new ArrayList<>();
					List<String> innerSortItems = new ArrayList<>();
					
					pageable.getSort().forEach(order -> {
						String outerProperty;
						String innerProperty;
						
						switch (order.getProperty()) {
							case SPECIMEN_NO:
								outerProperty = SPECIMEN_NO;
								innerProperty = "RH.SPECIMEN_NO";
								break;
							case PATIENT_ID:
								outerProperty = PATIENT_ID;
								innerProperty = "RH.PATIENT_ID";
								break;
							case PATIENT_NAME:
								outerProperty = PATIENT_NAME;
								innerProperty = "COALESCE(RP.SHORT_NAME, MP.SHORT_NAME)";
								break;
							case SPEC_COLLTD_DATE_TIME:
								outerProperty = SPEC_COLLTD_DATE_TIME;
								innerProperty = "RH.SPEC_COLLTD_DATE_TIME";
								break;
							case SPEC_REGD_DATE_TIME:
							default:
								outerProperty = "TO_DATE(SPEC_REGD_DATE_TIME, 'DD/MM/YYYY HH24:MI')";
								innerProperty = "RH.SPEC_REGD_DATE_TIME";
								break;
						}
						
						outerSortItems.add(outerProperty + " " + order.getDirection());
						innerSortItems.add(innerProperty + " " + order.getDirection());
					});
					
					orderByClause = String.join(", ", outerSortItems);
					innerOrderByClause = String.join(", ", innerSortItems);
				} else {
					// Default sort order if no sort is specified
					orderByClause = "TO_DATE(SPEC_REGD_DATE_TIME, 'DD/MM/YYYY HH24:MI') DESC";
					innerOrderByClause = "RH.SPEC_REGD_DATE_TIME DESC";
				}
				String baseQuery = """
						SELECT * FROM (
						    SELECT
						            RH.SPECIMEN_NO,
						            RH.PATIENT_ID,
						            TO_CHAR(RH.SPEC_REGD_DATE_TIME, 'DD/MM/YYYY HH24:MI') AS SPEC_REGD_DATE_TIME,
						            RH.EPISODE_TYPE,
						            TO_CHAR(RH.SPEC_COLLTD_DATE_TIME, 'DD/MM/YYYY HH24:MI') AS SPEC_COLLTD_DATE_TIME,
						            COALESCE(RP.SHORT_NAME, MP.SHORT_NAME) AS PATIENT_NAME,
						            ROW_NUMBER() OVER (PARTITION BY RH.SPECIMEN_NO ORDER BY %s) AS RN
						        FROM
						            RL_REQUEST_HEADER RH
						        LEFT JOIN RL_PATIENT_MAST RP ON RP.PATIENT_ID = RH.PATIENT_ID
						        LEFT JOIN MP_PATIENT_MAST MP ON MP.PATIENT_ID = RH.PATIENT_ID
						        WHERE
						            RH.SPECIMEN_NO IN (
						                SELECT SPECIMEN_NO
						                FROM RL_SPECIMENS_FOR_VERIFY
						                WHERE OPERATING_FACILITY_ID = :facilityId
						                  AND SECTION_CODE = :sectionCode
						            )
						            AND RH.OPERATING_FACILITY_ID = :facilityId
						            AND NVL(RH.CANCELLED_YN, 'N') <> 'Y'
						            AND :locAccessType IN ('SA', 'SS')
						            AND NVL(RH.PERFORM_SITE_CODE, '!') = NVL(:performSiteCode, NVL(RH.PERFORM_SITE_CODE, '!'))
						) WHERE RN = 1 ORDER BY %s
						""";
		// Create the query
		String finalQuery = String.format(baseQuery, innerOrderByClause, orderByClause);
		Query query = entityManager.createNativeQuery(finalQuery);
		query.setParameter("facilityId", facilityId);
		query.setParameter("sectionCode", sectionCode);
		query.setParameter("locAccessType", locAccessType);
		query.setParameter("performSiteCode", performSiteCode);
		query.setFirstResult((int) pageable.getOffset());
		query.setMaxResults(pageable.getPageSize());
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultList = query.getResultList();
		
		// Count query for pagination
		String countQueryStr = """
				SELECT COUNT(*)
				FROM RL_REQUEST_HEADER RH
				WHERE RH.SPECIMEN_NO IN (
				    SELECT SPECIMEN_NO
				    FROM RL_SPECIMENS_FOR_VERIFY
				    WHERE OPERATING_FACILITY_ID = :facilityId
				      AND SECTION_CODE = :sectionCode
				)
				  AND RH.OPERATING_FACILITY_ID = :facilityId
				  AND NVL(CANCELLED_YN, 'N') <> 'Y'
				  AND NVL(PERFORM_SITE_CODE, '!!!!') = DECODE(
				      :locAccessType,
				      'SA', :performSiteCode,
				      'SS', :performSiteCode
				  )
				""";
		
		Query countQuery = entityManager.createNativeQuery(countQueryStr);
		countQuery.setParameter("facilityId", facilityId);
		countQuery.setParameter("sectionCode", sectionCode);
		countQuery.setParameter("locAccessType", locAccessType);
		countQuery.setParameter("performSiteCode", performSiteCode);
		
		Number totalCount = ((Number) countQuery.getSingleResult());
		
		return new PageImpl<>(resultList, pageable, totalCount.longValue());
	}
	/**
	 * query for AS
	 * @param facilityId
	 * @param sectionCode
	 * @param pageable
	 * @return
	 */
	@Override
	public Page<Object[]> fetchSpecimenListForAS(String facilityId, String sectionCode, String locAccessType,
			String performSiteCode, String userId, Pageable pageable) throws IOException,InterruptedException{
		// Define the mapping for sort properties to actual database columns
		String orderByClause;
		String innerOrderByClause;
		
		if (pageable.getSort().isSorted()) {
			// Process the sort information from pageable
			List<String> outerSortItems = new ArrayList<>();
			List<String> innerSortItems = new ArrayList<>();
			
			pageable.getSort().forEach(order -> {
				String outerProperty;
				String innerProperty;
				
				switch (order.getProperty()) {
					case SPECIMEN_NO:
						outerProperty = SPECIMEN_NO;
						innerProperty = "RH.SPECIMEN_NO";
						break;
					case PATIENT_ID:
						outerProperty = PATIENT_ID;
						innerProperty = "RH.PATIENT_ID";
						break;
					case PATIENT_NAME:
						outerProperty = PATIENT_NAME;
						innerProperty = "COALESCE(RP.SHORT_NAME, MP.SHORT_NAME)";
						break;
					case SPEC_COLLTD_DATE_TIME:
						outerProperty = SPEC_COLLTD_DATE_TIME;
						innerProperty = "RH.SPEC_COLLTD_DATE_TIME";
						break;
					case SPEC_REGD_DATE_TIME:
					default:
						outerProperty = "TO_DATE(SPEC_REGD_DATE_TIME, 'DD/MM/YYYY HH24:MI')";
						innerProperty = "RH.SPEC_REGD_DATE_TIME";
						break;
				}
				
				outerSortItems.add(outerProperty + " " + order.getDirection());
				innerSortItems.add(innerProperty + " " + order.getDirection());
			});
			
			orderByClause = String.join(", ", outerSortItems);
			innerOrderByClause = String.join(", ", innerSortItems);
		} else {
			// Default sorting if none specified
			orderByClause = "SPECIMEN_NO ASC";
			innerOrderByClause = "RH.SPECIMEN_NO ASC";
		}
		
		// Base query
		String baseQuery = """
				SELECT * FROM (
				    SELECT
				            RH.SPECIMEN_NO,
				            RH.PATIENT_ID,
				            TO_CHAR(RH.SPEC_REGD_DATE_TIME, 'DD/MM/YYYY HH24:MI') AS SPEC_REGD_DATE_TIME,
				            RH.EPISODE_TYPE,
				            TO_CHAR(RH.SPEC_COLLTD_DATE_TIME, 'DD/MM/YYYY HH24:MI') AS SPEC_COLLTD_DATE_TIME,
				            COALESCE(RP.SHORT_NAME, MP.SHORT_NAME) AS PATIENT_NAME,
				            ROW_NUMBER() OVER (PARTITION BY RH.SPECIMEN_NO ORDER BY %s) AS RN
				        FROM
				            RL_REQUEST_HEADER RH
				        LEFT JOIN RL_PATIENT_MAST RP ON RP.PATIENT_ID = RH.PATIENT_ID
				        LEFT JOIN MP_PATIENT_MAST MP ON MP.PATIENT_ID = RH.PATIENT_ID
				        WHERE
				            RH.SPECIMEN_NO IN (
				                SELECT SPECIMEN_NO
				                FROM RL_SPECIMENS_FOR_VERIFY
				                WHERE OPERATING_FACILITY_ID = :facilityId
				                  AND SECTION_CODE = :sectionCode
				            )
				            AND RH.OPERATING_FACILITY_ID = :facilityId
				            AND NVL(RH.CANCELLED_YN, 'N') <> 'Y'
				            AND :locAccessType ='AS'
				            AND NVL(RH.PERFORM_SITE_CODE, '!') = NVL(:performSiteCode, NVL(RH.PERFORM_SITE_CODE, '!'))
				) WHERE RN = 1 ORDER BY %s
				""";
		// Create the query
		String finalQuery = String.format(baseQuery, innerOrderByClause, orderByClause);
		Query query = entityManager.createNativeQuery(finalQuery);
		query.setParameter("facilityId", facilityId);
		query.setParameter("sectionCode", sectionCode);
		query.setParameter("locAccessType", locAccessType);
		query.setParameter("performSiteCode", performSiteCode);
		query.setFirstResult((int) pageable.getOffset());
		query.setMaxResults(pageable.getPageSize());
		
		@SuppressWarnings("unchecked")
		List<Object[]> resultList = query.getResultList();
		
		// Count query for pagination
		String countQueryStr = """
				SELECT COUNT(*)
				FROM RL_REQUEST_HEADER RH
				WHERE RH.SPECIMEN_NO IN (
				    SELECT SPECIMEN_NO
				    FROM RL_SPECIMENS_FOR_VERIFY
				    WHERE OPERATING_FACILITY_ID = :facilityId
				      AND SECTION_CODE = :sectionCode
				)
				  AND RH.OPERATING_FACILITY_ID = :facilityId
				  AND NVL(CANCELLED_YN, 'N') <> 'Y'
				""";
		
		Query countQuery = entityManager.createNativeQuery(countQueryStr);
		countQuery.setParameter("facilityId", facilityId);
		countQuery.setParameter("sectionCode", sectionCode);
		Number totalCount = ((Number) countQuery.getSingleResult());
		
		return new PageImpl<>(resultList, pageable, totalCount.longValue());
	}
}
