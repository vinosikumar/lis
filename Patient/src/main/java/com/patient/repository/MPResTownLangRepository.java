package com.patient.repository;

import com.patient.model.MPResTownLang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for performing CRUD operations on the MP_RES_TOWN_LANG_VW table.
 */

@Repository
public interface MPResTownLangRepository extends JpaRepository<MPResTownLang, String> {

    @Query(value = "SELECT RES_TOWN_CODE, LONG_DESC " +
        "FROM MP_RES_TOWN_LANG_VW " +
        "WHERE COALESCE(EFF_STATUS, 'D') = 'E' " +
        "AND LANGUAGE_ID = :languageId " +
        "ORDER BY 2", nativeQuery = true)
    List<Object[]> findResTownCode(@Param("languageId") String languageId);

    @Query("SELECT m.longDesc " +
        "FROM MPResTownLang m " +
        "WHERE m.resTownCode = :contact3ResTownCode " +
        "AND m.languageId = :languageId")
    String findContact3ResTownDesc(@Param("contact3ResTownCode") String contact3ResTownCode,
                                   @Param("languageId") String languageId);

  @Query(
      value =
          "SELECT LONG_DESC, RES_AREA_CODE "
              + "FROM MP_RES_TOWN_LANG_VW "
              + "WHERE COALESCE(EFF_STATUS, 'D') = 'E' "
              + "AND RES_TOWN_CODE = :resTownCode "
              + "AND LANGUAGE_ID = :languageId",
      nativeQuery = true)
  Object[] findTownDescriptionAndAreaCode(
      @Param("resTownCode") String resTownCode, @Param("languageId") String languageId);

  @Query(
      value =
          "SELECT LONG_DESC, REGION_CODE "
              + "FROM MP_RES_AREA_LANG_VW "
              + "WHERE RES_AREA_CODE = :resAreaCode "
              + "AND COALESCE(EFF_STATUS, 'D') = 'E' "
              + "AND LANGUAGE_ID = :languageId",
      nativeQuery = true)
  Object[] findAreaDescriptionAndRegionCode(
      @Param("resAreaCode") String resAreaCode, @Param("languageId") String languageId);
}
