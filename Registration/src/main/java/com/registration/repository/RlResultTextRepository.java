package com.registration.repository;

import com.registration.dto.CSpecRsTxtDTO;
import com.registration.model.RlResultText;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RlResultTextRepository extends JpaRepository<RlResultText, Long> {


	@Query("SELECT new com.registration.dto.CSpecRsTxtDTO(a.resultTextCode, COALESCE(a.serialNo, 0)) " +
			"FROM RlResultText a " +
			"WHERE a.patientId = :patientId " +
			"AND a.specimenNo = :specimenNo " +
			"AND a.operatingFacilityId = :operatingFacilityId " +
			"AND a.groupTestCode = :groupTestCode " +
			"AND a.testCode = :testCode")
	List<CSpecRsTxtDTO> findResultTextByFilters(
			@Param("patientId") String patientId,
			@Param("specimenNo") String specimenNo,
			@Param("operatingFacilityId") String operatingFacilityId,
			@Param("groupTestCode") String groupTestCode,
			@Param("testCode") String testCode);


}
