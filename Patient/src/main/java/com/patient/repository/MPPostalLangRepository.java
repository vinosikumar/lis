package com.patient.repository;

import com.patient.model.MPPostalLang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for performing CRUD operations on the MP_POSTAL_CODE_LANG_VW table.
 */

@Repository
public interface MPPostalLangRepository extends JpaRepository<MPPostalLang, String> {

    @Query(value = "SELECT POSTAL_CODE, SHORT_DESC " +
        "FROM MP_POSTAL_CODE_LANG_VW " +
        "WHERE COALESCE(EFF_STATUS, 'D') = 'E' " +
        "AND LANGUAGE_ID = :languageId " +
        "ORDER BY 2", nativeQuery = true)
    List<Object[]> findPostalCode(@Param("languageId") String languageId);

    @Query("SELECT m.shortDesc " +
        "FROM MPPostalLang m " +
        "WHERE m.postalCode = :postal3Code " +
        "AND m.languageId = :languageId")
    String findPostal3Desc(@Param("postal3Code") String postal3Code,
                           @Param("languageId") String languageId);
}
