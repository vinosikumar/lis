package com.patient.repository;

import com.patient.model.ReferralDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * Repository interface for performing CRUD operations on the ReferralDetail
 */

@Repository
public interface ReferralRepository extends JpaRepository<ReferralDetail, String> {

    @Query(nativeQuery = true, value =
        "SELECT REFERRAL_CODE, LONG_DESC, SOURCE_EXT_PAT_PREFIX AS PREFIX, EXT_PAT_SER_GRP_CODE " +
            "FROM AM_REFERRAL_LANG_VW " +
            "WHERE NVL(SOURCE_USE_AT_LB_ORD_YN, 'N') = 'Y' " +
            "AND NVL(EFF_STATUS, 'D') = 'E' " +
            "AND LANGUAGE_ID = :languageId " +
            "AND :moduleId = 'RL' " +
            "UNION " +
            "SELECT REFERRAL_CODE, SHORT_DESC, SOURCE_EXT_PAT_PREFIX AS PREFIX, EXT_PAT_SER_GRP_CODE " +
            "FROM AM_REFERRAL " +
            "WHERE NVL(SOURCE_USE_AT_RD_ORD_YN, 'N') = 'Y' " +
            "AND NVL(EFF_STATUS, 'D') = 'E' " +
            "AND NVL(:moduleId, 'RD') = 'RD' " +
            "UNION " +
            "SELECT REFERRAL_CODE, SHORT_DESC, SOURCE_DONOR_PREFIX AS PREFIX, DONOR_SER_GRP_CODE " +
            "FROM AM_REFERRAL " +
            "WHERE NVL(APPLICABILITY_FOR_TISSUE_COLL, 'N') = 'T' " +
            "AND NVL(EFF_STATUS, 'D') = 'E' " +
            "AND :moduleId = 'BD' " +
            "ORDER BY 2")
    List<Map<String, Object>> getReferralList(
        @Param("languageId") String languageId,
        @Param("moduleId") String moduleId
    );
}
