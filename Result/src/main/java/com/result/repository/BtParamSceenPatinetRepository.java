package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.result.model.ScreenPatientIdBtParam;

import java.util.Map;
import java.util.Optional;

public interface BtParamSceenPatinetRepository extends JpaRepository<ScreenPatientIdBtParam, Long> {

	@Query("SELECT  NVL(screenPatientId, '~') FROM ScreenPatientIdBtParam")
	String findScreenPatientId();

	@Query("SELECT COALESCE(b.screenPatientId, '~') FROM ScreenPatientIdBtParam b")
	Optional<String> findScreenPatientIdOrDefault();

	@Query(value = "SELECT NVL(conf_blood_type_req_yn, 'N'), NVL(screen_patient_id, '~') FROM BT_PARAM", nativeQuery = true)
	Object[] getScreenPatientId();
}
