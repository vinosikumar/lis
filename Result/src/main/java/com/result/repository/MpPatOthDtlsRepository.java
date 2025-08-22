package com.result.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.result.model.MpPatOthDtls;

public interface MpPatOthDtlsRepository extends JpaRepository<MpPatOthDtls, String> {
	@Query("SELECT m FROM MpPatOthDtls m WHERE m.patientId = :patientId")
	Optional<MpPatOthDtls> findByPatientIdForUpdate(@Param("patientId") String patientId);
}
