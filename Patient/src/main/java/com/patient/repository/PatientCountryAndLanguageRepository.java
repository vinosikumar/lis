package com.patient.repository;

import com.patient.model.PatientCountryAndLanguage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for MP_COUNTRY_LANG_VW.
 */
@Repository
public interface PatientCountryAndLanguageRepository extends JpaRepository<PatientCountryAndLanguage, String> {

    @Query("SELECT m.longDesc FROM PatientCountryAndLanguage m WHERE m.countryCode = :countryCode AND m.languageId = :languageId")
    String findLongDescriptionByCountryCodeAndLanguageId(@Param("countryCode") String countryCode,
                                                         @Param("languageId") String languageId);

    @Query(value = "SELECT COUNTRY_CODE, LONG_DESC " +
        "FROM MP_COUNTRY_LANG_VW " +
        "WHERE COALESCE(EFF_STATUS, 'D') = 'E' " +
        "AND LANGUAGE_ID = :languageId " +
        "ORDER BY 2", nativeQuery = true)
    List<Object[]> findCountryCode(@Param("languageId") String languageId);

    @Query("SELECT m.longName " +
        "FROM PatientCountryAndLanguage m " +
        "WHERE m.countryCode = :country3Code " +
        "AND m.languageId = :languageId")
    String findCountry3Desc(@Param("country3Code") String country3Code,
                            @Param("languageId") String languageId);

}

