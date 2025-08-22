package com.patient.repository;

import com.patient.model.MPOccupationClassLang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for performing CRUD operations on the MP_OCCUPATION_CLASS_LANG_VW table.
 */

@Repository
public interface MPOccupationClassLangRepository extends JpaRepository<MPOccupationClassLang, String> {

    @Query(value = "SELECT OCPN_CLASS_CODE, LONG_DESC " +
        "FROM MP_OCCUPATION_CLASS_LANG_VW " +
        "WHERE COALESCE(EFF_STATUS, 'D') = 'E' " +
        "AND LANGUAGE_ID = :languageId " +
        "ORDER BY 2", nativeQuery = true)
    List<Object[]> findOccupationClassCode(@Param("languageId") String languageId);
}



