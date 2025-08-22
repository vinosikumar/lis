package com.patient.repository;

import com.patient.model.MaritalStatusLang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for performing CRUD operations on the MP_MARITAL_STATUS_LANG_VW table.
 */

@Repository
public interface MaritalStatusLangRepository extends JpaRepository<MaritalStatusLang, String> {


    @Query(value = "SELECT MAR_STATUS_CODE, SHORT_DESC " +
        "FROM MP_MARITAL_STATUS_LANG_VW " +
        "WHERE COALESCE(EFF_STATUS, 'D') = 'E' " +
        "AND LANGUAGE_ID = :languageId " +
        "ORDER BY SHORT_DESC", nativeQuery = true)
    List<Object[]> findMartialStatusDetails(@Param("languageId") String languageId);

}
