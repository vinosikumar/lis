package com.acknowledge.repository;

import com.acknowledge.model.RlReferralLangVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RlReferralLangVwRepository extends JpaRepository<RlReferralLangVw, String> {

    @Query(value = "SELECT LONG_DESC FROM RL_REFERRAL_LANG_VW " +
            "WHERE REFERRAL_CODE = :sourceCode AND LANGUAGE_ID = :languageId",
            nativeQuery = true)
    String findReferralDescription(@Param("sourceCode") String sourceCode,
                                   @Param("languageId") String languageId);
}
