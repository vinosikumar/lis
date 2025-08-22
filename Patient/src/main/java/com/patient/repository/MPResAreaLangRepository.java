package com.patient.repository;

import com.patient.model.MPResAreaLang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for performing CRUD operations on the MP_RES_AREA_LANG_VW table.
 */

@Repository
public interface MPResAreaLangRepository extends JpaRepository<MPResAreaLang, String> {

    @Query(value = "SELECT RES_AREA_CODE, LONG_DESC " +
        "FROM MP_RES_AREA_LANG_VW " +
        "WHERE COALESCE(EFF_STATUS, 'D') = 'E' " +
        "AND LANGUAGE_ID = :languageId " +
        "ORDER BY 2", nativeQuery = true)
    List<Object[]> findResAreaCode(@Param("languageId") String languageId);

    @Query("SELECT m.longDesc " +
        "FROM MPResAreaLang m " +
        "WHERE m.resAreaCode = :contact3ResAreaCode " +
        "AND m.languageId = :languageId")
    String findContact3ResAreaDesc(@Param("contact3ResAreaCode") String contact3ResAreaCode,
                                   @Param("languageId") String languageId);


    @Query("SELECT m.shortDesc " +
        "FROM MPResAreaLang m " +
        "WHERE m.regionCode = :contact3ResRegionCode " +
        "AND m.languageId = :languageId")
    String findContact3ResRegionDesc(@Param("contact3ResRegionCode") String contact3ResRegionCode,
                                     @Param("languageId") String languageId);


}
