package com.patient.repository;

import com.patient.model.MPEthnicGroupLang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for performing CRUD operations on the MP_ETHNIC_GROUP_LANG_VW table.
 */

@Repository
public interface MPEthnicGroupLangRepository extends JpaRepository<MPEthnicGroupLang, String> {

    @Query(value = "SELECT ETHNIC_GROUP_CODE, SHORT_DESC " +
        "FROM MP_ETHNIC_GROUP_LANG_VW " +
        "WHERE COALESCE(EFF_STATUS, 'D') = 'E' " +
        "AND LANGUAGE_ID = :languageId " +
        "ORDER BY 2", nativeQuery = true)
    List<Object[]> findEthnicCode(@Param("languageId") String languageId);

}
