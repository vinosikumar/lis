package com.registration.repository;

import com.registration.model.Referral;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReferralLanguageRepository extends JpaRepository<Referral, String> {

  @Query(value = "SELECT LONG_DESC " + "      FROM RL_REFERRAL_LANG_VW "
      + "     WHERE REFERRAL_CODE = :sourceCode  AND LANGUAGE_ID= :languageId", nativeQuery = true)
  String getSourceDescriptionForReferral(@Param("sourceCode") String sourceCode,
      @Param("languageId") String languageId);

  /**
   * Gets by referral code.
   *
   * @param sourceCode the source code
   * @param facilityId the facility id
   * @param languageId the language id
   * @return the by referral code
   */
  @Query("SELECT r FROM Referral r "
      + "WHERE r.referralCode = :sourceCode AND r.entityId = :facilityId AND "
      + "COALESCE(r.applicableToRefExtBoth, 'B') IN ('R', 'B') AND r.languageId = :languageId")
  Referral getByReferralCode(@Param("sourceCode") String sourceCode,
      @Param("facilityId") String facilityId,
      @Param("languageId") String languageId);

  /**
   * Gets referral when episode type equals h.
   *
   * @param sourceCode the source code
   * @param facilityId the facility id
   * @param languageId the language id
   * @return the referral when episode type equals h
   */
  @Query("SELECT r FROM Referral r "
      + "WHERE r.referralCode = :sourceCode AND r.entityId = :facilityId AND "
      + "COALESCE(r.applicableToRefExtBoth, 'B') IN ('R', 'B') AND r.languageId = :languageId")
  Referral getReferralWhenEpisodeTypeEqualsH(@Param("sourceCode") String sourceCode,
      @Param("facilityId") String facilityId, @Param("languageId") String languageId);

  /**
   * Gets referral when episode type equals r.
   *
   * @param sourceCode the source code
   * @param languageId the language id
   * @return the referral when episode type equals r
   */
  @Query("SELECT r " + "FROM Referral r " + "WHERE r.referralCode = :sourceCode "
      + "AND (r.entityId IS NULL OR COALESCE(r.applicableToRefExtBoth, 'B') IN ('E', 'B')) "
      + "AND r.languageId = :languageId")
  Referral getReferralWhenEpisodeTypeEqualsR(@Param("sourceCode") String sourceCode,
      @Param("languageId") String languageId);

  /**
   * Gets referral when episode type equals h.
   *
   * @param sourceCode the source code
   * @param languageId the language id
   * @return the referral when episode type equals h
   */
  @Query("SELECT r FROM Referral r WHERE r.referralCode = :sourceCode AND r.languageId = :languageId")
  Referral getReferralWhenEpisodeTypeEqualsH(@Param("sourceCode") String sourceCode,
      @Param("languageId") String languageId);
}
