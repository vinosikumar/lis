package com.patient.repository;

import com.patient.model.PatCategoryLang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for performing CRUD operations on the MP_PAT_CATEGORY_LANG_VW table.
 */

@Repository
public interface PatCategoryLangRepository extends JpaRepository<PatCategoryLang, String> {

    @Query(value = "SELECT PAT_CAT_CODE, SHORT_DESC " +
        "FROM MP_PAT_CATEGORY_LANG_VW " +
        "WHERE COALESCE(EFF_STATUS, 'D') = 'E' " +
        "AND LANGUAGE_ID = :languageId " +
        "ORDER BY 2", nativeQuery = true)
    List<Object[]> findCategoryCode(@Param("languageId") String languageId);
}
