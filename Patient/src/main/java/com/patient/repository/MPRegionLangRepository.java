package com.patient.repository;

import com.patient.model.MPRegionLang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for performing CRUD operations on the MP_REGION_LANG_VW table.
 */

@Repository
public interface MPRegionLangRepository extends JpaRepository<MPRegionLang, String> {

    @Query(value = "SELECT REGION_CODE, SHORT_DESC " +
        "FROM MP_REGION_LANG_VW " +
        "WHERE COALESCE(EFF_STATUS, 'D') = 'E' " +
        "AND LANGUAGE_ID = :languageId " +
        "ORDER BY 2", nativeQuery = true)
    List<Object[]> findRegionCode(@Param("languageId") String languageId);
}
