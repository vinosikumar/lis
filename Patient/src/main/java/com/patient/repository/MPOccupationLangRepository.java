package com.patient.repository;

import com.patient.model.MPOccupationLang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Repository interface for performing CRUD operations on the MP_OCCUPATION_LANG_VW table.
 */

public interface MPOccupationLangRepository extends JpaRepository<MPOccupationLang, String> {

    @Query(value = "SELECT OCPN_CODE, long_DESC " +
        "FROM MP_OCCUPATION_LANG_VW " +
        "WHERE COALESCE(EFF_STATUS, 'D') = 'E' " +
        "AND LANGUAGE_ID = :languageId " +
        "ORDER BY 2", nativeQuery = true)
    List<Object[]> findOccupationCode(@Param("languageId") String languageId);
}
