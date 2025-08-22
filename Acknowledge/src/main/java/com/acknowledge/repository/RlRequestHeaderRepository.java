package com.acknowledge.repository;



import com.acknowledge.dto.DetailHeaderDTO;
import com.acknowledge.dto.SiteDescriptionDTO;
import com.acknowledge.model.RequestHeader;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The interface Rl request header repository.
 */
public interface RlRequestHeaderRepository extends JpaRepository<RequestHeader, String> {

    /**
     * Gets specimen details for ack and verify.
     *
     * @return the specimen details for ack and verify
     */
    @Query("SELECT new com.acknowledge.dto.DetailHeaderDTO(" +
            "    d.id.specimenNo, " +
            "    d.id.patientId, " +
            "    d.id.testCode, " +
            "    h.episodeType, " +
            "    h.specRegdDateTime, " +
            "    h.orderId, " +
            "    h.urgentIndicator, " +
            "    h.sourceType, " +
            "    h.requestCheck, " +
            "    h.categoryCode, " +
            "    h.categoryYear, " +
            "    h.categoryNumber, " +
            "    h.sourceCode, " +
            "    h.orderTypeCode, " +
            "    h.cancelled, " +
            "    h.specColltdDateTime, " +
			"    d.groupTestYn" +
            ") " +
            "FROM RlRequestDetail d " +
            "JOIN RequestHeader h " +
            "ON d.id.patientId = h.patientId " +
            "   AND d.id.specimenNo = h.specimenNo " +
            "   AND d.id.operatingFacilityId = h.operatingFacilityId " +
            "WHERE EXISTS (" +
            "    SELECT 1 " +
            "    FROM RlSpecimensForVerify s " +
            "    WHERE s.specimenNo = h.specimenNo " +
            "      AND s.operatingFacilityId = h.operatingFacilityId " +
            "      AND s.operatingFacilityId = :operatingFacilityId " +
            "      AND s.sectionCode = :sectionCode" +
            ") " +
            "  AND h.operatingFacilityId = :operatingFacilityId " +
            "  AND COALESCE(h.cancelled, 'N') <> 'Y' " +
            "  AND COALESCE(d.cancelledYn, 'N') <> 'Y' " +
            "ORDER BY d.id.specimenNo")
    List<DetailHeaderDTO> findSpecimenDetailsForAckAndVerify(
            @Param("operatingFacilityId") String operatingFacilityId,
            @Param("sectionCode") String sectionCode
    );

    /**
     * Gets episode type.
     *
     * @param specimenNumber the specimen number
     * @return the episode type
     */
    @Query(value ="SELECT EPISODE_TYPE FROM RL_REQUEST_HEADER WHERE SPECIMEN_NO = :specimenNumber", nativeQuery = true)
    String getEpisodeType(@Param("specimenNumber") String specimenNumber);

    /**
     * Gets source code.
     *
     * @param specimenNumber the specimen number
     * @return the source code
     */
    @Query(value = "SELECT SOURCE_CODE FROM RL_REQUEST_HEADER WHERE SPECIMEN_NO = :specimenNumber", nativeQuery = true)
    String getSourceCode(@Param("specimenNumber") String specimenNumber);

    @Query("SELECT COUNT(r) > 0 FROM RequestHeader r WHERE r.specimenNo = :specimenNo")
    boolean existsBySpecimenNo(@Param("specimenNo") String specimenNo);

	@Query(value = "SELECT SECTION_LOC_ACCESS_TYPE"
    		+ " FROM   RL_USER_DEPT"
    		+ " WHERE  OPERATING_FACILITY_ID = :facilityId"
    		+ " AND USER_ID = :userId"
    		+ " AND SECTION_CODE = :sectionCode", nativeQuery = true)
    String getLocationAccessType(@Param("facilityId") String facilityId, @Param("sectionCode") String sectionCode, @Param("userId") String userId);

    @Query("SELECT COUNT(r) FROM RequestHeader r WHERE r.categoryNumber = :categoryNumber " +
            "AND r.categoryCode = :categoryCode " +
            "AND r.operatingFacilityId = :operatingFacilityId")
    int countByCategoryAndFacility(@Param("categoryNumber") String categoryNumber,
                                   @Param("categoryCode") String categoryCode,
                                   @Param("operatingFacilityId") String operatingFacilityId);

    @Query(value = "SELECT SECTION_LOC_ACCESS_TYPE FROM RL_USER_DEPT WHERE  OPERATING_FACILITY_ID = :facilityId AND USER_ID = :user AND SECTION_CODE = :sectionCode", nativeQuery = true)
    String findLocationAccessBySectionCodeAndUser(@Param("facilityId") String facilityId,
                                                  @Param("user") String user, @Param("sectionCode") String sectionCode);

    @Query(value = "SELECT b.long_desc, b.site_code " +
            "FROM RL_USER_DEPT_SITES A " +
            "JOIN RL_SITES_lang_vw B " +
            "ON A.OPERATING_FACILITY_ID = B.FACILITY_ID " +
            "AND A.SITE_CODE = B.SITE_CODE " +
            "WHERE A.OPERATING_FACILITY_ID = :pFacilityId " +
            "AND B.language_id = :pLanguageId " +
            "AND A.USER_ID = USER " +
            "AND A.SECTION_CODE = :ndSectionCode " +
            "AND NVL(B.status, '!') <> 'S'", nativeQuery = true)
    List<SiteDescriptionDTO> findSiteDescriptionAndCode(@Param("pFacilityId") String facilityId,
                                                  @Param("pLanguageId") String languageId,
                                                  @Param("ndSectionCode") String sectionCode);
    @Query("SELECT r.priority FROM RequestHeader r WHERE r.specimenNo = :specimenNo")
    String findPriorityBySpecimenNo(@Param("specimenNo") Long specimenNo);

    @Query(value = "SELECT CATEGORY_CODE as categoryCode, CATEGORY_YEAR as categoryYear, CATEGORY_NUMBER as categoryNumber " +
            "FROM RL_REQUEST_HEADER " +
            "WHERE SPECIMEN_NO = :specimenNo " +
            "AND OPERATING_FACILITY_ID = :facilityId",
            nativeQuery = true)
    Optional<Map<String, String>> findCategoryDetails(Long specimenNo, String facilityId);
    RequestHeader findBySpecimenNo(@Param("specimenNo") Long specimenNo);
    @Query(value = "SELECT ASSIGN_TO FROM RL_REQUEST_HEADER WHERE SPECIMEN_NO = :specimenNumber", nativeQuery = true)
    Optional<String> getAssignTo(String specimenNumber);

    @Query("SELECT r FROM RequestHeader r WHERE r.specimenNo = :specimenNo")
    RequestHeader getSpecimenRegistrationDetails(@Param("specimenNo") String specimenNo);

    @Query(value = """
        SELECT 
            rrh.ADDED_AT_WS_NO as addedAtWsNo, 
            rrh.ADDED_BY_ID as addedById, 
            rrh.MODIFIED_AT_WS_NO as modifiedAtWsNo, 
            rrh.MODIFIED_BY_ID as modifiedById, 
            rrh.ADDED_DATE as addedDate, 
            rrh.MODIFIED_DATE as modifiedDate, 
            rrh.DONOR_SPECIMEN_YN as donorSpecimenYn 
        FROM RL_REQUEST_HEADER rrh 
        WHERE rrh.SPECIMEN_NO = :specimenNo
        """, nativeQuery = true)
    Map<String, Object> findSelectedFieldsBySpecimenNo(@Param("specimenNo") Long specimenNo);

    @Query(value = """
            SELECT
                RH.SPECIMEN_NO,
                RH.PATIENT_ID,
                TO_CHAR(RH.SPEC_REGD_DATE_TIME, 'DD/MM/YYYY HH24:MI') AS SPEC_REGD_DATE_TIME,
                RH.EPISODE_TYPE,
                TO_CHAR(RH.SPEC_COLLTD_DATE_TIME, 'DD/MM/YYYY HH24:MI') AS SPEC_COLLTD_DATE_TIME,
                COALESCE(RP.SHORT_NAME, MP.SHORT_NAME) AS PATIENT_NAME
            FROM
                RL_REQUEST_HEADER RH
            LEFT JOIN RL_PATIENT_MAST RP
                ON  RP.PATIENT_ID= RH.PATIENT_ID
            LEFT JOIN MP_PATIENT_MAST MP
                ON MP.PATIENT_ID = RH.PATIENT_ID
            WHERE
                RH.SPECIMEN_NO IN (
                    SELECT SPECIMEN_NO
                    FROM RL_SPECIMENS_FOR_VERIFY
                    WHERE OPERATING_FACILITY_ID = :facilityId
                      AND SECTION_CODE = :sectionCode
                )
                AND RH.OPERATING_FACILITY_ID = :facilityId
                AND NVL(RH.CANCELLED_YN, 'N') <> 'Y'
                AND RH.SPECIMEN_NO =:specimenNo
            """, nativeQuery = true)
    List<Object[]> fetchRequestHeaders(String sectionCode, String facilityId, String specimenNo);

	@Query(value = """
	        SELECT RH.SPECIMEN_NO,
	               RH.PATIENT_ID,
	               TO_CHAR(RH.SPEC_REGD_DATE_TIME, 'DD/MM/YYYY HH24:MI') AS SPEC_REGD_DATE_TIME,
	               RH.EPISODE_TYPE,
	               TO_CHAR(RH.SPEC_COLLTD_DATE_TIME, 'DD/MM/YYYY HH24:MI') AS SPEC_COLLTD_DATE_TIME,
	               COALESCE(RP.SHORT_NAME, MP.SHORT_NAME) AS PATIENT_NAME
	        FROM RL_REQUEST_HEADER RH
	        LEFT JOIN RL_PATIENT_MAST RP
	        ON  RP.PATIENT_ID= RH.PATIENT_ID
	        LEFT JOIN MP_PATIENT_MAST MP
	        ON MP.PATIENT_ID = RH.PATIENT_ID
	        WHERE RH.SPECIMEN_NO IN (
	            SELECT SPECIMEN_NO
	            FROM RL_SPECIMENS_FOR_VERIFY
	            WHERE OPERATING_FACILITY_ID = :facilityId
	              AND SECTION_CODE = :sectionCode
	        )
	          AND RH.OPERATING_FACILITY_ID = :facilityId
	          AND NVL(CANCELLED_YN, 'N') <> 'Y'
	          AND NVL(PERFORM_SITE_CODE, '!!!!') = DECODE(
	              :locationAccessType,
	              'SA', :performSiteCode,
	              'SS', :performSiteCode
	          )
	          AND RH.SPECIMEN_NO =:specimenNo
	        """, nativeQuery = true)
	List<Object[]> fetchSpecimenListForSAAndSS(String facilityId, String sectionCode, String locationAccessType,
			String performSiteCode, String specimenNo);

	@Query(value = """
	        SELECT RH.SPECIMEN_NO,
	               RH.PATIENT_ID,
	               TO_CHAR(SPEC_REGD_DATE_TIME, 'DD/MM/YYYY HH24:MI') AS SPEC_REGD_DATE_TIME,
	               RH.EPISODE_TYPE,
	               TO_CHAR(RH.SPEC_COLLTD_DATE_TIME, 'DD/MM/YYYY HH24:MI') AS SPEC_COLLTD_DATE_TIME,
	               COALESCE(RP.SHORT_NAME, MP.SHORT_NAME) AS PATIENT_NAME
	        FROM RL_REQUEST_HEADER RH
	        LEFT JOIN RL_PATIENT_MAST RP
	        ON  RP.PATIENT_ID= RH.PATIENT_ID
	        LEFT JOIN MP_PATIENT_MAST MP
	        ON MP.PATIENT_ID = RH.PATIENT_ID
	        WHERE RH.SPECIMEN_NO IN (
	            SELECT SPECIMEN_NO
	            FROM RL_SPECIMENS_FOR_VERIFY
	            WHERE OPERATING_FACILITY_ID = :facilityId
	              AND SECTION_CODE = :sectionCode
	        )
	          AND RH.OPERATING_FACILITY_ID = :facilityId
	          AND NVL(CANCELLED_YN, 'N') <> 'Y'
	          AND RH.SPECIMEN_NO =:specimenNo
	        """, nativeQuery = true)
	List<Object[]> fetchSpecimenListForAS(String facilityId, String sectionCode, String specimenNo);
}

