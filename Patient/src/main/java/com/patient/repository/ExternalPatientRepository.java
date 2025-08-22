package com.patient.repository;

import com.patient.model.ExternalPatient;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing ExternalPatient entities. This interface provides
 * methods to interact with the MP_EXT_PERSON table and related data through custom queries.
 * It extends JpaRepository and JpaSpecificationExecutor to provide basic CRUD operations
 * and specification-based querying capabilities.
 * <p>
 * The following queries are defined:
 * - Fetch detailed information for external patients.
 * - Search for external patients based on multiple criteria.
 * - Retrieve descriptions based on referral source codes and language.
 * - Fetch a specific patient using their PERSON_ID.
 */
@Repository
public interface ExternalPatientRepository extends JpaRepository<ExternalPatient, String>, JpaSpecificationExecutor<ExternalPatient> {

    /**
     * Retrieves a list of external patient details based on specified criteria.
     * This query is executed as a native SQL query and allows filtering for
     * active, suspended, and deceased patient statuses, among other filters.
     *
     * @param languageId the language identifier to retrieve descriptions in a specific language.
     *                   If null, the default language is used.
     * @param inActive   specifies if the retrieved patients should be active or not.
     *                   Can be null to ignore this filter.
     * @param suspended  specifies if the retrieved patients should be suspended or not.
     *                   Can be null to ignore this filter.
     * @param deceased   specifies if the retrieved patients should be deceased or not.
     *                   Can be null to ignore this filter.
     * @param pageable 
     * @return a list of Object arrays containing the external patient details.
     */
	@Query(value = """
            SELECT PERSON_ID as extPatientId,
                   PERSON_NAME as patientName,
                   PERSON_NAME_LOC_LANG as locPatientName,
                   SEX as gender,
                   DATE_OF_BIRTH as dateOfBirth,
                   REF_SOURCE_CODE as source,
                   SOURCE_PER_PREFIX as prefix,
                   SOURCE_PERSON_ID as sourcePatientId,
                   (SELECT LONG_DESC
                    FROM AM_REFERRAL_LANG_VW
                    WHERE REFERRAL_CODE = MP_EXT_PERSON.REF_SOURCE_CODE
                      AND (LANGUAGE_ID = :languageId OR :languageId IS NULL)
                    AND ROWNUM = 1) as description,
                   NATIONAL_ID_NO as nationalIdNo,
                   ACTIVE_YN as inActive,
                   SUSPEND_YN as suspended,
                   DECEASED_YN as deceased
            FROM MP_EXT_PERSON
            WHERE PERSON_ID LIKE 'LB%'
                  AND (
                    (:inActive IS NULL AND :suspended IS NULL AND :deceased IS NULL) OR
                    (ACTIVE_YN = :inActive AND :inActive IS NOT NULL) OR
                    (SUSPEND_YN = :suspended AND :suspended IS NOT NULL) OR
                    (DECEASED_YN = :deceased AND :deceased IS NOT NULL)
                  )
        """, nativeQuery = true)
List<Object[]> findAllDetails(@Param("languageId") String languageId,
                                             @Param("inActive") String inActive,
                                             @Param("suspended") String suspended,
                                             @Param("deceased") String deceased);



    /**
     * Searches for external patient details based on the provided criteria. This method
     * executes a native SQL query to retrieve information such as patient ID, name,
     * gender, date of birth, source, and additional patient status information.
     * Filters like inactive, suspended, and deceased statuses, among others, are
     * included in the query.
     *
     * @param personId   the unique identifier of the person. Can be null to ignore this filter.
     * @param contactNo  the contact number of the person. Can be null to ignore this filter.
     * @param personName the name of the person. Can be null to ignore this filter.
     * @param languageId the language identifier to retrieve descriptions in a specific language.
     *                   If null, the default language is used.
     * @param inActive   specifies if the retrieved patients should be active or not.
     *                   Can be null to ignore this filter.
     * @param suspended  specifies if the retrieved patients should be suspended or not.
     *                   Can be null to ignore this filter.
     * @param deceased   specifies if the retrieved patients should be deceased or not.
     *                   Can be null to ignore this filter.
     * @return a list of Object arrays, where each array contains the details of an external patient
     * that matches the specified criteria.
     */
    @Query(value = """
        SELECT PERSON_ID as extPatientId,
               PERSON_NAME as patientName,
               PERSON_NAME_LOC_LANG as locPatientName,
               SEX as gender,
               DATE_OF_BIRTH as dateOfBirth,
               REF_SOURCE_CODE as source,
               SOURCE_PER_PREFIX as prefix,
               SOURCE_PERSON_ID as sourcePatientId,
               (SELECT LONG_DESC
                FROM AM_REFERRAL_LANG_VW
                WHERE REFERRAL_CODE = MP_EXT_PERSON.REF_SOURCE_CODE
                  AND (LANGUAGE_ID = :languageId OR :languageId IS NULL)
                FETCH FIRST 1 ROWS ONLY) as description,
               NATIONAL_ID_NO as nationalIdNo,
               ACTIVE_YN as inActive,
               SUSPEND_YN as suspended,
               DECEASED_YN as deceased
        FROM MP_EXT_PERSON
        WHERE PERSON_ID LIKE 'LB%'
          AND (:personId IS NULL OR PERSON_ID LIKE %:personId%)
          AND (:contactNo IS NULL OR ALT_ID2_NO LIKE %:contactNo%)
          AND (:personName IS NULL OR PERSON_NAME LIKE %:personName%)
          AND (
                (:inActive IS NULL AND :suspended IS NULL AND :deceased IS NULL) OR
                (ACTIVE_YN = :inActive AND :inActive IS NOT NULL) OR
                (SUSPEND_YN = :suspended AND :suspended IS NOT NULL) OR
                (DECEASED_YN = :deceased AND :deceased IS NOT NULL)
              )
        """, nativeQuery = true)
    List<Object[]> searchByCriteria(
        @Param("personId") String personId,
        @Param("contactNo") String contactNo,
        @Param("personName") String personName,
        @Param("languageId") String languageId,
        @Param("inActive") String inActive,
        @Param("suspended") String suspended,
        @Param("deceased") String deceased);


    /**
     * Retrieves the description associated with a referral source code for the specified language.
     * The query fetches the first matching description from the AM_REFERRAL_LANG_VW view.
     *
     * @param refSourceCode the referral source code used to identify the description. Must not be null.
     * @param languageId    the language identifier to fetch the description in a specific language.
     *                      If null, the query will not filter based on language.
     * @return an Optional containing the description if found, or an empty Optional if no match is found.
     */
    @Query(value = """
            SELECT LONG_DESC
            FROM AM_REFERRAL_LANG_VW
            WHERE REFERRAL_CODE = :refSourceCode
              AND (LANGUAGE_ID = :languageId OR :languageId IS NULL)
            FETCH FIRST 1 ROWS ONLY
        """, nativeQuery = true)
    Optional<String> findDescriptionByRefSourceCodeAndLanguage(@Param("refSourceCode") String refSourceCode,
                                                               @Param("languageId") String languageId);

    /**
     * Retrieves an external patient by their unique person ID.
     * This method executes a native SQL query to fetch the details of a person
     * from the MP_EXT_PERSON table based on the given person ID. Returns an
     * Optional that may contain the ExternalPatient if found.
     *
     * @param personId the unique identifier of the person to retrieve.
     *                 Must not be null.
     * @return an Optional containing the ExternalPatient if a corresponding
     * record is found; otherwise, an empty Optional.
     */
    @Query(value = "SELECT * FROM MP_EXT_PERSON WHERE PERSON_ID = :personId", nativeQuery = true)
    Optional<ExternalPatient> findByPersonId(String personId);

    @Query(value = """
		    SELECT PERSON_ID as extPatientId,
		           PERSON_NAME as patientName,
		           PERSON_NAME_LOC_LANG as locPatientName,
		           SEX as gender,
		           DATE_OF_BIRTH as dateOfBirth,
		           REF_SOURCE_CODE as source,
		           SOURCE_PER_PREFIX as prefix,
		           SOURCE_PERSON_ID as sourcePatientId,
		           (SELECT LONG_DESC
		            FROM AM_REFERRAL_LANG_VW
		            WHERE REFERRAL_CODE = MP_EXT_PERSON.REF_SOURCE_CODE
		              AND (LANGUAGE_ID = :languageId OR :languageId IS NULL)
		            FETCH FIRST 1 ROWS ONLY) as description,
		            NATIONAL_ID_NO as nationalIdNo,
		            ACTIVE_YN as inActive,
		            SUSPEND_YN as suspended,
		            DECEASED_YN as deceased
		    FROM MP_EXT_PERSON
		    WHERE PERSON_ID LIKE 'LB%'
		    AND
		     (:searchFilter IS NULL OR (
			        UPPER(PERSON_ID) LIKE UPPER('%' || :searchFilter || '%') OR
                    UPPER(ALT_ID4_NO) LIKE UPPER('%' || :searchFilter || '%') OR
                    UPPER(PERSON_NAME) LIKE UPPER('%' || :searchFilter || '%')
			       ))
		          AND (
		            (:inActive IS NULL AND :suspended IS NULL AND :deceased IS NULL) OR
		            (ACTIVE_YN = :inActive AND :inActive IS NOT NULL) OR
		            (SUSPEND_YN = :suspended AND :suspended IS NOT NULL) OR
		            (DECEASED_YN = :deceased AND :deceased IS NOT NULL)
		          )
		    ORDER BY
		    CASE WHEN :sortDirection = 'ASC' THEN
		        CASE :sortBy
		            WHEN 'personId' THEN PERSON_ID
		            WHEN 'personName' THEN LOWER(REPLACE(PERSON_NAME, ' ', ''))
		            WHEN 'sex' THEN SEX
		            WHEN 'locPatientName' THEN PERSON_NAME_LOC_LANG
		            WHEN 'dateOfBirth' THEN TO_CHAR(DATE_OF_BIRTH, 'YYYY-MM-DD')
		            WHEN 'source' THEN REF_SOURCE_CODE
		            WHEN 'prefix' THEN SOURCE_PER_PREFIX
		            WHEN 'sourcePersonId' THEN SOURCE_PERSON_ID
		            WHEN 'nationalIdNo' THEN NATIONAL_ID_NO
		            ELSE PERSON_ID
		        END
		    END ASC,
		    CASE WHEN :sortDirection = 'DESC' THEN
		        CASE :sortBy
		            WHEN 'personId' THEN PERSON_ID
		            WHEN 'personName' THEN LOWER(REPLACE(PERSON_NAME, ' ', ''))
		            WHEN 'sex' THEN SEX
		            WHEN 'locPatientName' THEN PERSON_NAME_LOC_LANG
		            WHEN 'dateOfBirth' THEN TO_CHAR(DATE_OF_BIRTH, 'YYYY-MM-DD')
		            WHEN 'source' THEN REF_SOURCE_CODE
		            WHEN 'prefix' THEN SOURCE_PER_PREFIX
		            WHEN 'sourcePersonId' THEN SOURCE_PERSON_ID
		            WHEN 'nationalIdNo' THEN NATIONAL_ID_NO
		            ELSE PERSON_ID
		        END
		    END DESC
		    OFFSET :offset ROWS FETCH NEXT :limit ROWS ONLY
		""", nativeQuery = true)
	List<Object[]> searchByCriteria(
			@Param("searchFilter") String searchFilter,
			@Param("languageId") String languageId,
			@Param("inActive") String inActive,
			@Param("suspended") String suspended,
			@Param("deceased") String deceased,
			@Param("sortBy") String sortBy,
			@Param("sortDirection") String sortDirection,
			@Param("offset") int offset,
			@Param("limit") int limit);

	/**
	 * Retrieves a paginated list of external patients based on filtering and sorting criteria.
	 *
	 * @param languageId    The language ID for filtering (nullable).
	 * @param inActive      Filter for inactive patients. Pass null to ignore.
	 * @param suspended     Filter for suspended patients. Pass null to ignore.
	 * @param deceased      Filter for deceased patients. Pass null to ignore.
	 * @param sortBy        The column name to sort the results by (e.g., 'extPatientId', 'patientName').
	 * @param sortDirection The sorting direction: 'ASC' for ascending or 'DESC' for descending.
	 * @param offset        The starting index of the records to fetch.
	 * @param limit         The maximum number of records to fetch.
	 * @return A list of Object arrays where each array represents a patient record.
	 */
	@Query(value = """
			    SELECT PERSON_ID as extPatientId,
			           PERSON_NAME as patientName,
			           PERSON_NAME_LOC_LANG as locPatientName,
			           SEX as gender,
			           DATE_OF_BIRTH as dateOfBirth,
			           REF_SOURCE_CODE as source,
			           SOURCE_PER_PREFIX as prefix,
			           SOURCE_PERSON_ID as sourcePatientId,
			           (SELECT LONG_DESC
			            FROM AM_REFERRAL_LANG_VW
			            WHERE REFERRAL_CODE = MP_EXT_PERSON.REF_SOURCE_CODE
			              AND (LANGUAGE_ID = :languageId OR :languageId IS NULL)
			            FETCH FIRST 1 ROWS ONLY) as description,
			            NATIONAL_ID_NO as nationalIdNo,
			            ACTIVE_YN as inActive,
			            SUSPEND_YN as suspended,
			            DECEASED_YN as deceased
			    FROM MP_EXT_PERSON
			    WHERE PERSON_ID LIKE 'LB%'
			          AND (
			            (:inActive IS NULL AND :suspended IS NULL AND :deceased IS NULL) OR
			            (ACTIVE_YN = :inActive AND :inActive IS NOT NULL) OR
			            (SUSPEND_YN = :suspended AND :suspended IS NOT NULL) OR
			            (DECEASED_YN = :deceased AND :deceased IS NOT NULL)
			          )
			    ORDER BY
			    CASE WHEN :sortDirection = 'ASC' THEN
			        CASE :sortBy
			            WHEN 'personId' THEN PERSON_ID
		                WHEN 'personName' THEN LOWER(REPLACE(PERSON_NAME, ' ', ''))
                        WHEN 'sex' THEN SEX
			            WHEN 'locPatientName' THEN PERSON_NAME_LOC_LANG
			            WHEN 'dateOfBirth' THEN TO_CHAR(DATE_OF_BIRTH, 'YYYY-MM-DD')
			            WHEN 'source' THEN REF_SOURCE_CODE
			            WHEN 'prefix' THEN SOURCE_PER_PREFIX
			            WHEN 'sourcePersonId' THEN SOURCE_PERSON_ID
		                WHEN 'nationalIdNo' THEN NATIONAL_ID_NO
			            ELSE PERSON_ID
			        END
			    END ASC,
			    CASE WHEN :sortDirection = 'DESC' THEN
			        CASE :sortBy
			            WHEN 'personId' THEN PERSON_ID
			            WHEN 'personName' THEN LOWER(REPLACE(PERSON_NAME, ' ', ''))
			            WHEN 'sex' THEN SEX
			            WHEN 'locPatientName' THEN PERSON_NAME_LOC_LANG
			            WHEN 'dateOfBirth' THEN TO_CHAR(DATE_OF_BIRTH, 'YYYY-MM-DD')
			            WHEN 'source' THEN REF_SOURCE_CODE
			            WHEN 'prefix' THEN SOURCE_PER_PREFIX
			            WHEN 'sourcePersonId' THEN SOURCE_PERSON_ID
		                WHEN 'nationalIdNo' THEN NATIONAL_ID_NO
			            ELSE PERSON_ID
			        END
			    END DESC
			    OFFSET :offset ROWS FETCH NEXT :limit ROWS ONLY
			""", nativeQuery = true)

	List<Object[]> findAllDetailsWithSortingAndPagination(
			@Param("languageId") String languageId,
			@Param("inActive") String inActive,
			@Param("suspended") String suspended,
			@Param("deceased") String deceased,
			@Param("sortBy") String sortBy,
			@Param("sortDirection") String sortDirection,
			@Param("offset") int offset,
			@Param("limit") int limit);

	/**
	 * Counts the number of external patients in the database based on the given filters.
	 *
	 * @param inActive  Filters patients who are inactive. Pass null to ignore this filter.
	 * @param suspended Filters patients who are suspended. Pass null to ignore this filter.
	 * @param deceased  Filters patients who are deceased. Pass null to ignore this filter.
	 * @return The total number of patients matching the given criteria.
	 */
	@Query(value = """
			    SELECT COUNT(1)
			    FROM MP_EXT_PERSON
			    WHERE PERSON_ID LIKE 'LB%'
			          AND (
			            (:inActive IS NULL AND :suspended IS NULL AND :deceased IS NULL) OR
			            (ACTIVE_YN = :inActive AND :inActive IS NOT NULL) OR
			            (SUSPEND_YN = :suspended AND :suspended IS NOT NULL) OR
			            (DECEASED_YN = :deceased AND :deceased IS NOT NULL)
			          )
			""", nativeQuery = true)
	long countExternalPatients(
			@Param("inActive") String inActive,
			@Param("suspended") String suspended,
			@Param("deceased") String deceased);
	/**
	 * Counts the number of external patients in the database based on the given filters.
	 *
	 * @param searchFilter Filter patient who are the values contains
	 * @param inActive  Filters patients who are inactive. Pass null to ignore this filter.
	 * @param suspended Filters patients who are suspended. Pass null to ignore this filter.
	 * @param deceased  Filters patients who are deceased. Pass null to ignore this filter.
	 * @return The total number of patients matching the given criteria.
	 */
	@Query(value = """
			    SELECT COUNT(1)
			    FROM MP_EXT_PERSON
			    WHERE PERSON_ID LIKE 'LB%'
			     AND
			     (:searchFilter IS NULL OR (
				        UPPER(PERSON_ID) LIKE UPPER('%' || :searchFilter || '%') OR
                        UPPER(ALT_ID4_NO) LIKE UPPER('%' || :searchFilter || '%') OR
                        UPPER(PERSON_NAME) LIKE UPPER('%' || :searchFilter || '%')
				       ))
			          AND (
			            (:inActive IS NULL AND :suspended IS NULL AND :deceased IS NULL) OR
			            (ACTIVE_YN = :inActive AND :inActive IS NOT NULL) OR
			            (SUSPEND_YN = :suspended AND :suspended IS NOT NULL) OR
			            (DECEASED_YN = :deceased AND :deceased IS NOT NULL)
			          )
			""", nativeQuery = true)
	long countExternalPatientsForFilter(
			@Param("searchFilter") String searchFilter,
			@Param("inActive") String inActive,
			@Param("suspended") String suspended,
			@Param("deceased") String deceased);

	/**
	 * Counts the number of external persons with the same national ID based on the function ID.
	 *
	 * @param nationalIdNo The national ID number to check
	 * @param functionId The function ID to determine person type filter
	 * @return The count of matching external persons
	 */
	@Query(value = """
			SELECT COUNT(*)
			FROM MP_EXT_PERSON
			WHERE NATIONAL_ID_NO = :nationalIdNo
			AND COALESCE(PERSON_TYPE, 'X') = CASE WHEN :functionId = 'BD_DONOR_REGISTRATION' THEN 'D' ELSE 'X' END
			""", nativeQuery = true)
	long countExternalPersonsByNationalId(
			@Param("nationalIdNo") String nationalIdNo,
			@Param("functionId") String functionId);
}
