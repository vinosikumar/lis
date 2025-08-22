package com.patient.repository;


import com.patient.model.Referral;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReferralLanguageRepository extends JpaRepository<Referral, String> {
    @Query(value = "SELECT LONG_DESC " +
            "      FROM RL_REFERRAL_LANG_VW " +
            "     WHERE REFERRAL_CODE = :sourceCode  AND LANGUAGE_ID= :languageId", nativeQuery = true)
    String getSourceDescriptionForReferral(@Param("sourceCode") String sourceCode, @Param("languageId") String languageId);
}
