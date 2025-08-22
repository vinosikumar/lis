package com.patient.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.patient.model.CaExtIntParam;

@Repository
public interface CaExtIntParamRepository extends JpaRepository<CaExtIntParam, String> {

	Optional<CaExtIntParam> findByFacilityId(String facilityId);
}
