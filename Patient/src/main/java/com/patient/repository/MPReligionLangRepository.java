package com.patient.repository;

import com.patient.model.MPReligionLang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for performing CRUD operations on the MP_RELIGION_LANG_VW table.
 */

@Repository
public interface MPReligionLangRepository extends JpaRepository<MPReligionLang, String> {

    @Query(value = "SELECT RELGN_CODE, SHORT_DESC " +
        "FROM MP_RELIGION_LANG_VW " +
        "WHERE COALESCE(EFF_STATUS, 'D') = 'E' " +
        "AND LANGUAGE_ID = :languageId " +
        "ORDER BY 2", nativeQuery = true)
    List<Object[]> findReligionCode(@Param("languageId") String languageId);

	@Query(value = """
			SELECT long_desc, status
			FROM MP_RELIGION_LANG_VW
			WHERE RELGN_CODE = :code
			  AND LANGUAGE_ID = :languageId
			""", nativeQuery = true)
	Optional<Object[]> findReligionDescriptionAndStatus(@Param("code") String code,
			@Param("languageId") String languageId);
}
