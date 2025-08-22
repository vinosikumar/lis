package com.patient.repository;

import com.patient.model.ReferralDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Map;

/**
 * Repository for ReferralDetail entity.
 */
@Repository
public interface ReferralDetailRepository extends JpaRepository<ReferralDetail, String> {

    @Query("SELECT new map(r.longDesc as description, r.sourceExtPatPrefix as prefix, r.extPatSerGrpCode as groupCode) " +
        "FROM ReferralDetail r " +
        "WHERE r.sourceUseAtLbOrdYn = 'Y' AND COALESCE(r.effStatus, 'D') = 'E' " +
        "AND r.languageId = :languageId")
    Map<String, Object> findDefaultReferralDetails(@Param("languageId") String languageId);


    @Query("SELECT new map(r.longDesc as description, r.sourceExtPatPrefix as prefix, r.extPatSerGrpCode as groupCode) " +
        "FROM ReferralDetail r " +
        "WHERE r.sourceUseAtLbOrdYn = 'Y' AND COALESCE(r.effStatus, 'D') = 'E' " +
        "AND r.referralCode = :referralCode AND r.languageId = :languageId")
    Map<String, Object> findReferralDetailsForRL(@Param("referralCode") String referralCode,
                                                 @Param("languageId") String languageId);

    @Query("SELECT new map(r.longDesc as description, r.sourceExtPatPrefix as prefix, r.extPatSerGrpCode as groupCode) " +
        "FROM ReferralDetail r " +
        "WHERE r.sourceUseAtRdOrdYn = 'Y' AND COALESCE(r.effStatus, 'D') = 'E' " +
        "AND r.referralCode = :referralCode AND r.languageId = :languageId")
    Map<String, Object> findReferralDetailsForRD(@Param("referralCode") String referralCode,
                                                 @Param("languageId") String languageId);

    @Query("SELECT new map(r.longDesc as description, r.sourceDonorPrefix as prefix, r.donorSerGrpCode as groupCode) " +
        "FROM ReferralDetail r " +
        "WHERE r.applicabilityForTissueColl = 'T' AND COALESCE(r.effStatus, 'D') = 'E' " +
        "AND r.referralCode = :referralCode AND r.languageId = :languageId")
    Map<String, Object> findReferralDetailsForBD(@Param("referralCode") String referralCode,
                                                 @Param("languageId") String languageId);


}
