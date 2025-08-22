package com.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.order.model.RlAnatomySiteCodeLangVw;
import java.util.Optional;

@Repository
public interface RlAnatomySiteCodeLangVwRepository extends JpaRepository<RlAnatomySiteCodeLangVw, String> {

	@Query("SELECT a.longDesc FROM RlAnatomySiteCodeLangVw a WHERE a.anatomySiteCode = :anatomySiteCode AND a.languageId = :languageId")
	Optional<String> findAnatomySiteDescription(@Param("anatomySiteCode") String anatomySiteCode,
			@Param("languageId") String languageId);

	@Query(value = "SELECT LONG_DESC " + "FROM RL_TISSUE_DESC_TYPE_LANG_VW "
			+ "WHERE TISSUE_DESC_CODE = :tissueDescCode " + "AND NVL(STATUS, '!') <> 'S' "
			+ "AND LANGUAGE_ID = :languageId", nativeQuery = true)
	Optional<String> findTissueDescription(@Param("tissueDescCode") String tissueDescCode,
			@Param("languageId") String languageId);
	
	@Query(value = "SELECT long_desc FROM rl_fixative_code WHERE fixative_code = :fixativeCode", nativeQuery = true)
	Optional<String> findFixativeDescription(@Param("fixativeCode") String fixativeCode);
}
