package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.result.model.RLSmsNotiCres;

public interface RLSmsNotiCresRepository extends JpaRepository<RLSmsNotiCres, Long>{
	
	@Query(value="""
			SELECT COUNT (*), MAX (RELEASED_DATE_TIME)
           INTO V_COUNT, V_RELEASED_DATE
           FROM RL_SMS_NOTI_CRES
          WHERE OPERATING_FACILITY_ID = :facilityId
           AND TEST_CODE = :testCode
            AND ENCOUNTER_ID = :encounterId
            AND PATIENT_ID = :patientId;
			""", nativeQuery = true)
	Object[] getCountAndReleasedDateTimeFromNotify(String facilityId, String testCode, String encounterId, String patientId);

}
