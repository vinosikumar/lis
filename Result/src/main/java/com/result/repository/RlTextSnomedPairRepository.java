package com.result.repository;

import java.util.List;

import com.result.dto.CSnomedPairDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.result.model.RlTextSnomedPair;
import org.springframework.stereotype.Repository;

@Repository
public interface RlTextSnomedPairRepository extends JpaRepository<RlTextSnomedPair, String> {
	@Query("SELECT t FROM RlTextSnomedPair t WHERE t.resultTextCode = :resultTextCode "
			+ "AND t.sectionCode = :sectionCode " + "AND COALESCE(t.status, '!') <> 'S'")
	List<RlTextSnomedPair> findByResultTextCodeAndSectionCode(@Param("resultTextCode") String resultTextCode,
			@Param("sectionCode") String sectionCode);

	@Query("SELECT new com.result.dto.CSnomedPairDTO(a.snomedCode1, a.snomedCode2) " +
			"FROM RlTextSnomedPair a " +
			"WHERE a.resultTextCode = :resultTextCode " +
			"AND a.sectionCode = :sectionCode")
	List<CSnomedPairDTO> findSnomedCodesByResultTextCodeAndSectionCode(
			@Param("resultTextCode") String resultTextCode,
			@Param("sectionCode") String sectionCode);

}
