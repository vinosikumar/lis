package com.patient.repository;

import com.patient.model.ExternalPatient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Interface DescriptionRepository provides methods to fetch descriptive details
 * for various entities such as referral, patient category, race, religion,
 * ethnic group, marital status, language, relationship, area, town, region,
 * postal code, and country using their respective codes and language identifiers.
 * All queries are executed using native SQL.
 */
@Repository
public interface DescriptionRepository extends JpaRepository<ExternalPatient, String> {

    /**
     * Retrieves the long description for a referral based on the given referral code
     * and language identifier.
     *
     * @param code       the unique code identifying the referral
     * @param languageId the identifier for the language in which the description is required
     * @return the long description for the specified referral code and language, or null
     * if no matching record is found
     */
    @Query(value = "SELECT l.LONG_DESC FROM AM_REFERRAL_LANG_VW l WHERE l.REFERRAL_CODE = :code AND l.LANGUAGE_ID = :languageId", nativeQuery = true)
    String findReferralDescription(@Param("code") String code, @Param("languageId") String languageId);

    /**
     * Retrieves the short description of a patient category based on the given
     * patient category code and language identifier.
     *
     * @param code       the unique code identifying the patient category
     * @param languageId the identifier for the language in which the description is required
     * @return the short description for the specified patient category and language, or null
     * if no matching record is found
     */
    @Query(value = "SELECT l.SHORT_DESC FROM MP_PAT_CATEGORY_LANG_VW l WHERE l.PAT_CAT_CODE = :code AND l.LANGUAGE_ID = :languageId", nativeQuery = true)
    String findPatientCategoryDescription(@Param("code") String code, @Param("languageId") String languageId);

    /**
     * Retrieves the short description of a race based on the given race code
     * and language identifier.
     *
     * @param code       the unique code identifying the race
     * @param languageId the identifier for the language in which the description is required
     * @return the short description for the specified race code and language, or null
     * if no matching record is found
     */
    @Query(value = "SELECT l.SHORT_DESC FROM MP_RACE_LANG_VW l WHERE l.RACE_CODE = :code AND l.LANGUAGE_ID = :languageId", nativeQuery = true)
    String findRaceDescription(@Param("code") String code, @Param("languageId") String languageId);

    /**
     * Retrieves the short description of a religion based on the given religion code
     * and language identifier.
     *
     * @param code       the unique code identifying the religion
     * @param languageId the identifier for the language in which the description is required
     * @return the short description for the specified religion code and language, or null
     * if no matching record is found
     */
    @Query(value = "SELECT l.SHORT_DESC FROM MP_RELIGION_LANG_VW l WHERE l.RELGN_CODE = :code AND l.LANGUAGE_ID = :languageId", nativeQuery = true)
    String findReligionDescription(@Param("code") String code, @Param("languageId") String languageId);

    /**
     * Retrieves the short description of an ethnic group based on the given ethnic group code
     * and language identifier.
     *
     * @param code       the unique code identifying the ethnic group
     * @param languageId the identifier for the language in which the description is required
     * @return the short description for the specified ethnic group code and language, or null
     * if no matching record is found
     */
    @Query(value = "SELECT l.SHORT_DESC FROM MP_ETHNIC_GROUP_LANG_VW l WHERE l.ETHNIC_GROUP_CODE = :code AND l.LANGUAGE_ID = :languageId", nativeQuery = true)
    String findEthinicGroupDescription(@Param("code") String code, @Param("languageId") String languageId);

    /**
     * Retrieves the short description of a marital status based on the given marital status code
     * and language identifier.
     *
     * @param code       the unique code identifying the marital status
     * @param languageId the identifier for the language in which the description is required
     * @return the short description for the specified marital status code and language,
     * or null if no matching record is found
     */
    @Query(value = "SELECT l.SHORT_DESC FROM MP_MARITAL_STATUS_LANG_VW l WHERE l.MAR_STATUS_CODE= :code AND l.LANGUAGE_ID = :languageId", nativeQuery = true)
    String findMaritalStatusDescription(@Param("code") String code, @Param("languageId") String languageId);

    /**
     * Retrieves the long description of a language based on the given language code
     * and language identifier.
     *
     * @param code       the unique code identifying the language
     * @param languageId the identifier for the language in which the description is required
     * @return the long description for the specified language code and language,
     * or null if no matching record is found
     */
    @Query(value = "SELECT l.LONG_DESC FROM MP_LANGUAGE_LANG_VW l WHERE l.MP_LANGUAGE_ID = :code AND l.LANGUAGE_ID = :languageId", nativeQuery = true)
    String findLanguageDescription(@Param("code") String code, @Param("languageId") String languageId);

    /**
     * Retrieves the short description of a relationship based on the provided relationship code
     * and language identifier.
     *
     * @param code       the unique code identifying the relationship
     * @param languageId the identifier for the language in which the description is required
     * @return the short description for the specified relationship code and language, or null
     * if no matching record is found
     */
    @Query(value = "SELECT l.SHORT_DESC FROM MP_RELATIONSHIP_LANG_VW l WHERE l.RELATIONSHIP_CODE = :code AND l.LANGUAGE_ID = :languageId", nativeQuery = true)
    String findRelationDescription(@Param("code") String code, @Param("languageId") String languageId);

    /**
     * Retrieves the long description for a specific area based on the provided area code and language identifier.
     *
     * @param code       the unique code identifying the area
     * @param languageId the identifier for the language in which the description is required
     * @return the long description for the specified area code and language, or null if no matching record is found
     */
    @Query(value = "SELECT l.LONG_DESC FROM MP_RES_AREA_LANG_VW l WHERE l.RES_AREA_CODE = :code AND l.LANGUAGE_ID = :languageId", nativeQuery = true)
    String findAreaDescription(@Param("code") String code, @Param("languageId") String languageId);

    /**
     * Retrieves the long description of a town based on the given town code
     * and language identifier.
     *
     * @param code       the unique code identifying the town
     * @param languageId the identifier for the language in which the description is required
     * @return the long description for the specified town code and language, or null
     * if no matching record is found
     */
    @Query(value = "SELECT l.LONG_DESC FROM MP_RES_TOWN_LANG_VW l WHERE l.RES_TOWN_CODE = :code AND l.LANGUAGE_ID = :languageId", nativeQuery = true)
    String findTownDescription(@Param("code") String code, @Param("languageId") String languageId);

    /**
     * Retrieves the short description of a region based on the given region code
     * and language identifier.
     *
     * @param code       the unique code identifying the region
     * @param languageId the identifier for the language in which the description is required
     * @return the short description for the specified region code and language, or null
     * if no matching record is found
     */
    @Query(value = "SELECT l.SHORT_DESC FROM MP_REGION_LANG_VW l WHERE l.REGION_CODE = :code AND l.LANGUAGE_ID = :languageId", nativeQuery = true)
    String findRegionDescription(@Param("code") String code, @Param("languageId") String languageId);

    /**
     * Retrieves the short description for a postal code based on the given postal code
     * and language identifier.
     *
     * @param code       the unique postal code for which the description is to be retrieved
     * @param languageId the identifier for the language in which the description is required
     * @return the short description for the specified postal code and language, or null
     * if no matching record is found
     */
    @Query(value = "SELECT l.SHORT_DESC FROM MP_POSTAL_CODE_LANG_VW l WHERE l.POSTAL_CODE = :code AND l.LANGUAGE_ID = :languageId", nativeQuery = true)
    String findPostalDescription(@Param("code") String code, @Param("languageId") String languageId);

    /**
     * Retrieves the long description of a country based on the provided country code
     * and language identifier.
     *
     * @param code       the unique code identifying the country
     * @param languageId the identifier for the language in which the description is required
     * @return the long description for the specified country code and language, or null
     * if no matching record is found
     */
    @Query(value = "SELECT l.LONG_DESC FROM MP_COUNTRY_LANG_VW l WHERE l.COUNTRY_CODE = :code AND l.LANGUAGE_ID = :languageId", nativeQuery = true)
    String findCountryDescription(@Param("code") String code, @Param("languageId") String languageId);


}
