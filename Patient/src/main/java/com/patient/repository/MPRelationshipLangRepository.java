package com.patient.repository;

import com.patient.model.MPRelationshipLang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for performing CRUD operations on the MP_RELATIONSHIP_LANG_VW table.
 */

@Repository
public interface MPRelationshipLangRepository extends JpaRepository<MPRelationshipLang, String> {

    @Query(value = "SELECT RELATIONSHIP_CODE, SHORT_DESC " +
        "FROM MP_RELATIONSHIP_LANG_VW " +
        "WHERE COALESCE(EFF_STATUS, 'D') = 'E' " +
        "AND LANGUAGE_ID = :languageId " +
        "ORDER BY 2", nativeQuery = true)
    List<Object[]> findRelationshipCode(@Param("languageId") String languageId);
}
