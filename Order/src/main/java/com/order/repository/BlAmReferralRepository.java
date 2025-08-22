package com.order.repository;

import com.order.model.BlAmReferral;
import com.order.model.compositekeys.BlAmReferralId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Map;

@Repository
public interface BlAmReferralRepository extends JpaRepository<BlAmReferral, BlAmReferralId> {

    @Query(value = """
		      SELECT NVL(CHARGE_POSTING_MODE,'X') as chargePostingMode, LINKED_PATIENT_ID as linkedPatientId, BLNG_GRP_ID as billingGroupId, 
		      BLNG_CLASS_CODE as billingClassCode, CUST_CODE  as custCode
			                                       FROM   BL_AM_REFERRAL
			                                       WHERE  REFERRAL_CODE = :referralCode 
		""", nativeQuery = true)
    Map<String, Object> findChargePostingMode(@Param("referralCode") String referralCode);
}

