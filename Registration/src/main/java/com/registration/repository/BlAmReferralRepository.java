package com.registration.repository;

import java.util.Map;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.registration.model.BlAmReferral;
import com.registration.model.compositekeys.BlAmReferralId;

@Repository
public interface BlAmReferralRepository extends JpaRepository<BlAmReferral, BlAmReferralId> {

  @Query(value = """
          SELECT CHARGE_POSTING_MODE as pChgPostMode ,LINKED_PATIENT_ID as linkedpatId
          FROM BL_AM_REFERRAL 
          WHERE OPERATING_FACILITY_ID = :facilityId 
          AND REFERRAL_CODE = :facilityId
      """, nativeQuery = true)
  Map<String, Object> findChargePostingMode(@Param("facilityId") String facilityId);

  @Query("SELECT new map('Y' as foundYn, r.id.referralCode as referralCode) FROM BlAmReferral r WHERE r.linkedPatientId = :patientId")
  Map<String, Object> findReferralDetailsByLinkedPatientId(@Param("patientId") String patientId);
  
  @Query(value = "SELECT COUNT(*) FROM RL_REFERRAL WHERE REFERRAL_PREFIX = :referralPrefix", nativeQuery = true)
  int countByReferralPrefix(@Param("referralPrefix") String referralPrefix);
}
