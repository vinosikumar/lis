package com.result.repository;

import java.util.Map;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.model.BlAmReferral;
import com.result.model.compositekeys.BlAmReferralId;

@Repository
public interface BlAmReferralRepository extends JpaRepository<BlAmReferral, BlAmReferralId> {
	
	@Query(value = """
		    SELECT CHARGE_POSTING_MODE as pChgPostMode ,LINKED_PATIENT_ID as linkedpatId
		    FROM BL_AM_REFERRAL 
		    WHERE OPERATING_FACILITY_ID = :facilityId 
		    AND REFERRAL_CODE = :referralCode
		""", nativeQuery = true)
	Map<String, Object> findChargePostingMode(@Param("facilityId") String facilityId);

	@Query(value = """
			SELECT CHARGE_POSTING_MODE, LINKED_PATIENT_ID,BLNG_GRP_ID,BLNG_CLASS_CODE,CUST_CODE
					FROM BL_AM_REFERRAL
					WHERE REFERRAL_CODE = :referalCode
			""", nativeQuery = true)
	Map<String, Object> getBlReferalDtls(@Param("referalCode") String referalCode);
}
