package com.result.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.result.model.RlRuleOrganismDtl;

public interface RuleOrganismDtlRepository extends JpaRepository<RlRuleOrganismDtl, Long> {
	@Query(value = "SELECT organism_code, antibiotic_group_code, operator_1 FROM RL_RULE_ORGANISM_DTL WHERE rule_code = ?1 AND test_code = ?2 ORDER BY seq_no", nativeQuery = true)
	List<Object[]> findRuleOrganisms(String ruleCode, String testCode);

	@Query(value = "SELECT LONG_DESC,ANTIBIOTIC_GROUP_CODE,STATUS " + "FROM RL_ORGANISM_CODE_LANG_VW "
			+ "WHERE ORGANISM_CODE= :organismCode " + " AND language_id= :languageId", nativeQuery = true)
	List<Object[]> findOrganismDesc(@Param("organismCode") String organismCode, @Param("languageId") String languageId);

	@Query(value = "SELECT LONG_DESC,STATUS" + " FROM RL_ANTIBIOTIC_GRP_CODE_LANG_VW"
			+ " WHERE ANTIBIOTIC_GROUP_CODE = :antiCode" + " AND language_id = :languageId", nativeQuery = true)
	List<Object[]> findAntiBioticDec(@Param("antiCode") String antiCode, @Param("languageId") String languageId);

	@Query(value = "SELECT LONG_DESC,STATUS" + " FROM RL_ANATOMY_SITE_CODE_LANG_VW"
			+ " WHERE ANATOMY_SITE_CODE = :anatomyCode" + " AND language_id = :languageId", nativeQuery = true)
	List<Object[]> findAnatomySiteDesc(@Param("anatomyCode") String anatomyCode,
			@Param("languageId") String languageId);

	@Query(value = "SELECT DESCRIPTION_1, SNOMED_MARKER_CODE " + " FROM RL_SNOMED_CODE_LANG_VW"
			+ " WHERE SNOMED_CODE = :snomdCode" + " AND language_id = :languageId", nativeQuery = true)
	List<Object[]> findSnomdDescAndUserMarkerCode(@Param("snomdCode") String snomdCode,
			@Param("languageId") String languageId);
}
