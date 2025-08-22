package com.result.repository;

import com.result.model.PrEncounter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.dto.PractitionerDto;
import com.result.model.PrEncounter;
import com.result.model.compositekeys.PrEncounterId;

import java.util.List;
import java.util.Optional;

@Repository
public interface PrEncounterRepository extends JpaRepository<PrEncounter, PrEncounterId> {

	@Query("SELECT new com.result.dto.PractitionerDto(e.attendPractitionerId, e.admitPractitionerId) "
			+ "FROM PrEncounter e " + "WHERE e.patientId = :patientId " + "  AND e.id.encounterId = :encounterId "
			+ "  AND e.id.facilityId = :facilityId " + "  AND e.visitStatus < '07'")
	Optional<PractitionerDto> findByPatientIdEncounterIdFacilityIdAndVisitStatusLessThan(
			@Param("patientId") String patientId, @Param("encounterId") Long encounterId,
			@Param("facilityId") String facilityId);

	@Query("SELECT new com.result.dto.PractitionerDto(e.attendPractitionerId, e.admitPractitionerId) "
			+ "FROM PrEncounter e " + "WHERE e.patientId = :patientId " + "  AND e.id.encounterId = :encounterId "
			+ "  AND e.id.facilityId = :facilityId")
	Optional<PractitionerDto> findByPatientIdEncounterIdFacilityId(@Param("patientId") String patientId,
																   @Param("encounterId") Long encounterId, @Param("facilityId") String facilityId);
    @Query(value = "SELECT * FROM PR_ENCOUNTER " +
            "WHERE PATIENT_ID = :patientId " +
            "AND ENCOUNTER_ID = :encounterId " +
            "AND FACILITY_ID = :facilityId " +
            "AND VISIT_STATUS < '07'", nativeQuery = true)
    PrEncounter findByPatientIdAndEncounterIdAndFacilityIdWithVisitStatus(
            @Param("patientId") String patientId,
            @Param("encounterId") String encounterId,
            @Param("facilityId") String facilityId);

    @Query(value = "SELECT * FROM PR_ENCOUNTER " +
            "WHERE PATIENT_ID = :patientId " +
            "AND ENCOUNTER_ID = :encounterId " +
            "AND FACILITY_ID = :facilityId", nativeQuery = true)
    PrEncounter findByPatientIdAndEncounterIdAndFacilityIdWithoutVisitStatus(
            @Param("patientId") String patientId,
            @Param("encounterId") String encounterId,
            @Param("facilityId") String facilityId);

	@Query("SELECT p.specialtyCode, p.patientClass " +
			"FROM PrEncounter p " +
			"WHERE p.patientId = :patientId " +
			"AND p.id.encounterId = :encounterId " +
			"AND p.id.facilityId = :facilityId")
	Object[] findSpecialtyAndClassByPatientAndEncounterAndFacility(@Param("patientId") String patientId,
																   @Param("encounterId") String encounterId,
																   @Param("facilityId") String facilityId);

	@Query("SELECT e.specialtyCode, e.dischargeDateTime FROM PrEncounter e WHERE e.patientId = :patientId AND e.id.encounterId = :encounterId AND e.id.facilityId = :facilityId")
	List<Object[]> findSpecialtyCodeAndDischargeDateTime(@Param("patientId") String patientId, @Param("encounterId") String encounterId, @Param("facilityId") String facilityId);

	@Query(value = "SELECT SHORT_DESC FROM AM_SPECIALITY WHERE SPECIALITY_CODE = :specialtyCode", nativeQuery = true)
	String findShortDescBySpecialtyCode(@Param("specialtyCode") String specialtyCode);



}
