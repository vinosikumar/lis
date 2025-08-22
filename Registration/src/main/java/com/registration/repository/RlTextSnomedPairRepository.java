package com.registration.repository;

import java.util.List;

import com.registration.dto.CSnomedPairDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.registration.model.RlTextSnomedPair;
import org.springframework.stereotype.Repository;

@Repository
public interface RlTextSnomedPairRepository extends JpaRepository<RlTextSnomedPair, Long> {


	@Query("SELECT new com.registration.dto.CSnomedPairDTO(a.snomedCode1, a.snomedCode2) " +
			"FROM RlTextSnomedPair a " +
			"WHERE a.resultTextCode = :resultTextCode " +
			"AND a.sectionCode = :sectionCode")
	List<CSnomedPairDTO> findSnomedCodesByResultTextCodeAndSectionCode(
			@Param("resultTextCode") String resultTextCode,
			@Param("sectionCode") String sectionCode);

}
