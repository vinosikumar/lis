package com.registration.repository;


import com.registration.model.RequestHeader;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.LockModeType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface RlRequestHeaderRepository extends JpaRepository<RequestHeader, Long> {


	@Query(value = """
            SELECT SPECIMEN_NO, PATIENT_ID, TO_CHAR(SPEC_REGD_DATE_TIME, 'DD/MM/YYYY HH24:MI') AS SPEC_REGD_DATE_TIME, EPISODE_TYPE 
            FROM RL_REQUEST_HEADER
            WHERE SPECIMEN_NO IN (
                SELECT SPECIMEN_NO
                FROM RL_SPECIMENS_FOR_VERIFY
                WHERE OPERATING_FACILITY_ID = :facilityId
                AND SECTION_CODE = :sectionCode
            )
            AND OPERATING_FACILITY_ID = :facilityId
            AND NVL(CANCELLED_YN, 'N') <> 'Y'
            AND :locAccessType = 'AA'
            AND NVL(PERFORM_SITE_CODE, '!') = NVL(:performSiteCode, NVL(PERFORM_SITE_CODE, '!'))
            ORDER BY SPECIMEN_NO
            """, nativeQuery = true)
	List<Object[]> fetchRequestHeaders(@Param("sectionCode") String sectionCode,
			@Param("facilityId") String facilityId,
			@Param("locAccessType") String locAccessType,
			@Param("performSiteCode") String performSiteCode,
			Pageable pageable);

	@Query(value = """
        SELECT SPECIMEN_NO, 
               PATIENT_ID, 
               EPISODE_TYPE, 
               TO_CHAR(SPEC_REGD_DATE_TIME, 'DD/MM/YYYY HH24:MI') AS SPEC_REGD_DATE_TIME
        FROM RL_REQUEST_HEADER
        WHERE SPECIMEN_NO IN (
            SELECT SPECIMEN_NO
            FROM RL_SPECIMENS_FOR_VERIFY
            WHERE OPERATING_FACILITY_ID = :facilityId
              AND SECTION_CODE = :sectionCode
        )
          AND OPERATING_FACILITY_ID = :facilityId
          AND NVL(CANCELLED_YN, 'N') <> 'Y'
          AND NVL(PERFORM_SITE_CODE, '!!!!') = DECODE(
              :locAccessType,
              'SA', :performSiteCode,
              'SS', :performSiteCode
          )
        ORDER BY SPECIMEN_NO
        """, nativeQuery = true)
	List<Object[]> fetchSpecimenListForSAAndSS(@Param("facilityId") String facilityId,
			@Param("sectionCode") String sectionCode,
			@Param("locAccessType") String locAccessType,
			@Param("performSiteCode") String performSiteCode);


	@Query(value = """
        SELECT SPECIMEN_NO, 
               PATIENT_ID, 
               EPISODE_TYPE, 
               TO_CHAR(SPEC_REGD_DATE_TIME, 'DD/MM/YYYY HH24:MI') AS SPEC_REGD_DATE_TIME
        FROM RL_REQUEST_HEADER
        WHERE SPECIMEN_NO IN (
            SELECT SPECIMEN_NO
            FROM RL_SPECIMENS_FOR_VERIFY
            WHERE OPERATING_FACILITY_ID = :facilityId
              AND SECTION_CODE = :sectionCode
        )
          AND OPERATING_FACILITY_ID = :facilityId
          AND NVL(CANCELLED_YN, 'N') <> 'Y'
          AND :locAccessType = 'AS'
          AND PERFORM_SITE_CODE IN (
              SELECT SITE_CODE
              FROM RL_USER_DEPT_SITES
              WHERE OPERATING_FACILITY_ID = :facilityId
                AND USER_ID = :userId
                AND SECTION_CODE = :sectionCode
          )
          AND NVL(PERFORM_SITE_CODE, '!') = NVL(:performSiteCode, NVL(PERFORM_SITE_CODE, '!'))
        ORDER BY SPECIMEN_NO
        """, nativeQuery = true)
	List<Object[]> fetchSpecimenListForAS(@Param("facilityId") String facilityId,
			@Param("sectionCode") String sectionCode,
			@Param("locAccessType") String locAccessType,
			@Param("performSiteCode") String performSiteCode,
			@Param("userId") String userId);

	/**
	 * Retrieves the reference specimen number and the name of the ordering doctor from the RequestHeader table
	 * based on the provided specimen number and operating facility ID.
	 *
	 * @param specimenNo the specimen number for which the reference and doctor information is to be retrieved
	 * @param facilityId the ID of the operating facility associated with the request
	 * @return a list of objects where each object contains the reference specimen number and the ordering doctor's name
	 */
	@Query("SELECT r.refSpecimenNo, r.orderingDoctorName FROM RequestHeader r WHERE r.specimenNo = :specimenNo AND r.operatingFacilityId = :facilityId")
	List<Object> getRefSpecNoAndOrderingDoctorName(@Param("specimenNo") Long specimenNo, @Param("facilityId") String facilityId);

	@Query("SELECT COUNT(r) FROM RequestHeader r WHERE r.specimenNo = :specimenNo AND r.operatingFacilityId = :facilityId")
	long countBySpecimenNoAndFacilityId(@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId);

	@Query("SELECT 'Y' " +
			"FROM RequestHeader r " +
			"WHERE r.operatingFacilityId = :facilityId " +
			"AND r.specimenNo = :specimenNo")
	String findIfSpecimenExists(@Param("facilityId") String facilityId,
			@Param("specimenNo") Long specimenNo);

	@Query("SELECT COUNT(r) FROM RequestHeader r WHERE r.specimenNo = :specimenNo")
	int countSpecimen(@Param("specimenNo") String specimenNo);

	@Query("SELECT rrh FROM RequestHeader rrh " +
			"WHERE rrh.patientId = :patientId " +
			"AND rrh.specimenNo <> :specimenNo " +
			"AND rrh.operatingFacilityId = :facilityId " +
			"AND rrh.sectionCode = :sectionCode " +
			"AND rrh.specRegdDateTime < :specRegdDateTime " +
			"AND COALESCE(rrh.status, 'O') IN ('R', 'P') " +
			"AND COALESCE(rrh.cancelled, 'N') <> 'Y' " +
			"ORDER BY rrh.specRegdDateTime DESC")
	List<RequestHeader> findPreviousResults(
			@Param("patientId") String patientId,
			@Param("specimenNo") Long specimenNo,
			@Param("facilityId") String facilityId,
			@Param("sectionCode") String sectionCode,
			@Param("specRegdDateTime") LocalDateTime specRegdDateTime);

	RequestHeader findBySpecimenNo(@Param("specimenNo") Long specimenNo);

  @Query(value = """
          SELECT r FROM RequestHeader r
          WHERE r.specimenNo = :specimenNo
          AND r.operatingFacilityId = :facilityId
      """)
  RequestHeader findSpecimenDetails(@Param("specimenNo") Long specimenNo,
      @Param("facilityId") String facilityId);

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

	@Query(value = " SELECT COUNT(*) " + "      FROM RL_REQUEST_HEADER "
			+ "     WHERE PATIENT_ID = :patientId"
			+ "       AND SPECIMEN_NO != :specimenNumber" + "       AND SECTION_CODE IN ('P','C') "
			+ "       AND OPERATING_FACILITY_ID = :facilityId"
			+ "       AND :sectionCode IN ('P','C') ", nativeQuery = true)
	Integer previousSpecimen(@Param("patientId") String patientId,
			@Param("specimenNumber") String specimenNumber,
			@Param("facilityId") String facilityId, @Param("sectionCode") String sectionCode);


	@Transactional
    @Modifying
    @Query(value = "UPDATE RL_REQUEST_HEADER "+
    "SET    MAX_DTL_LINE_NO = :detailLineNo " +
    "WHERE  SPECIMEN_NO = :specimenNo " +
    "AND    OPERATING_FACILITY_ID = :facilityId ", nativeQuery = true)
    void updateMaxDtlLineNo(@Param("specimenNo") String specimenNo, @Param("detailLineNo") Integer detailLineNo, @Param("facilityId") String facilityId);

    /**
     * Updates the request header with cancellation details.
     *
     * @param specimenNo The specimen number to update
     * @param cancelCode The cancellation code
     * @param cancelReason The reason for cancellation
     * @param facilityId The facility ID
     * @return The number of rows updated
     */
    @Modifying
    @Transactional
    @Query(value = """
        UPDATE RL_REQUEST_HEADER
        SET CANCELLED_YN = 'Y',
            CANCEL_CODE = :cancelCode,
            CANCELLED_REASON = :cancelReason,
            STATUS = 'R'
        WHERE SPECIMEN_NO = :specimenNo
        AND OPERATING_FACILITY_ID = :facilityId
    """, nativeQuery = true)
    int updateHeaderForCancellation(
        @Param("specimenNo") String specimenNo,
        @Param("cancelCode") String cancelCode,
        @Param("cancelReason") String cancelReason,
        @Param("facilityId") String facilityId
    );

    @Query(value = "SELECT COALESCE(next_trans_seq_no, 1) FROM RL_REQUEST_HEADER " +
            "WHERE SPECIMEN_NO = :specimenNo " +
            "AND OPERATING_FACILITY_ID = :facilityId " +
            "FOR UPDATE OF next_trans_seq_no", nativeQuery = true)
    Long getTransactionSeq(@Param("specimenNo") Long specimenNo,
                              @Param("facilityId") String facilityId);

	@Modifying
    @Query("UPDATE RequestHeader r SET r.nextTransSeqNo = :seqNo WHERE r.specimenNo = :specimenNo AND r.operatingFacilityId = :facilityId")
	void updateNextTransSeq(@Param("specimenNo") String specimenNo,
                           @Param("seqNo") long seqNo,
                           @Param("facilityId") String facilityId);

	@Query(value = "SELECT DONOR_SPECIMEN_YN  FROM RL_REQUEST_HEADER WHERE SPECIMEN_NO = :specimenNo ", nativeQuery = true)
	String getDonorSpecimenValue(@Param("specimenNo") String specimenNo);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM RequestHeader r WHERE r.specimenNo = ?1 AND r.operatingFacilityId = ?2")
    Optional<RequestHeader> findRequestHeaderForUpdate(Long specimenNo, String operatingFacilityId);

	@Query(value = """
       SELECT A.TEST_CODE, 
              B.PROMPT_RESULT_YN, 
              B.RESULT_NAME_TEXT, 
              B.ERROR_WARNING_FLAG
       FROM RL_GROUP_TEST_DETAIL A
       JOIN RL_TEST_CODE B ON A.TEST_CODE = B.TEST_CODE
       WHERE A.GROUP_TEST_CODE = :groupTestCode
       ORDER BY B.SEQ_NO
       """, nativeQuery = true)
	List<Object[]> findTestDetailsByGroupTestCode(@Param("groupTestCode") String groupTestCode);

	@Query(value = "SELECT CONSULTANT_CODE FROM RL_REQUEST_HEADER WHERE SPECIMEN_NO = :specimenNo", nativeQuery = true)
	String getPerfPhysicianId(@Param("specimenNo")String specimenNo);

	@Query("SELECT COUNT(r) FROM RequestHeader r " +
			"WHERE r.categoryNumber = :categoryNumber " +
			"AND r.categoryYear = :categoryYear " +
			"AND r.categoryCode = :categoryCode " +
			"AND r.operatingFacilityId = :facilityId")
	Long countByCategoryAndFacility(
			@Param("categoryNumber") String categoryNumber,
			@Param("categoryYear") String categoryYear,
			@Param("categoryCode") String categoryCode,
			@Param("facilityId") String facilityId
	);

	@Query(value = """
			SELECT *
			 FROM RL_REQUEST_HEADER RH
			 WHERE EXISTS (
				 SELECT 1
				 FROM RL_TEST_RESULT RTR1
				 WHERE RH.patient_id = RTR1.PATIENT_ID
				   AND RH.specimen_no = RTR1.SPECIMEN_NO
				   AND RTR1.test_code IN (
					   SELECT RTR2.test_code
					   FROM RL_TEST_RESULT RTR2
					   WHERE RTR2.patient_id = :patientId
						 AND RTR2.specimen_no = :specimenNo
				   )
				   AND NVL(RTR1.status, 'O') IN ('R', 'P')
			 )
			 AND RH.patient_id = :patientId
			 AND RH.specimen_no != :specimenNo
			 AND RH.section_code = :ndSectionCode
			 AND RH.spec_regd_date_time < :dateTime
			 AND NVL(RH.cancelled_yn, 'N') <> 'Y'
			 ORDER BY RH.SPEC_REGD_DATE_TIME DESC
	""", nativeQuery = true)
	List<Map<String, Object>> findRequestHeadersWithTestResults(
			@Param("patientId") String patientId,
			@Param("specimenNo") String specimenNo,
			@Param("ndSectionCode") String ndSectionCode,
			@Param("dateTime") LocalDateTime dateTime);


}

