package com.first_review.repository;


import java.util.List;
import java.util.Map;

import com.first_review.dto.ModificationReasonDetailsDTO;
import com.first_review.model.RlReasonCodeLangVW;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface RlReasonCodeLangVWRepository extends JpaRepository<RlReasonCodeLangVW, String> {

    @Query("""
			    SELECT new com.first_review.dto.ModificationReasonDetailsDTO(
			        r.longDesc,
			        r.reasonCode,
			        COALESCE(r.printYn, 'N')
			    )
			    FROM RlReasonCodeLangVW r
			    WHERE r.languageId = :languageId
			      AND COALESCE(r.reasonType, '!!') IN ('RM', '*')
			      AND COALESCE(r.status, '!') <> 'S'
			    ORDER BY r.longDesc
			""")
    List<ModificationReasonDetailsDTO> getModificationDetails(@Param("languageId") String languageId);

    @Query(value = "SELECT LONG_DESC FROM RL_REFERRAL WHERE REFERRAL_CODE = :referralCode", nativeQuery = true)
    String findByReferralCodeNative(@Param("referralCode") String referralCode);


    @Query(value = """
			SELECT LONG_DESC
			FROM   RL_REASON_CODE_LANG_VW
			WHERE  REASON_CODE = :reasonCode
			AND    nvl(REASON_TYPE,'!!') IN ('RM','*')
			AND    language_id = :languageId
			""", nativeQuery = true)
    String findRemarkText(@Param("reasonCode") String reasonCode, @Param("languageId") String languageId);

    @Query(value = "SELECT LONG_DESC as \"remarkText\", STATUS as \"status\" " +
            "FROM RL_REASON_CODE_LANG_VW " +
            "WHERE REASON_CODE = :remarkCode " +
            "AND NVL(REASON_TYPE,'!!') IN ('RM','*') " +
            "AND language_id = :languageId",
            nativeQuery = true)
    Map<String, Object> findModifyReasonDescription(
            @Param("remarkCode") String remarkCode,
            @Param("languageId") String languageId);

    @Query("""
        SELECT new com.first_review.dto.ModificationReasonDetailsDTO(
            r.longDesc,
            r.reasonCode,
            COALESCE(r.printYn, 'N')
        )
        FROM RlReasonCodeLangVW r
        WHERE r.languageId = :languageId
          AND COALESCE(r.reasonType, '!!') IN ('RM', '*')
          AND COALESCE(r.status, '!') <> 'S'
          AND (r.reasonCode LIKE :searchKey
               OR UPPER(r.longDesc) LIKE UPPER(:searchKey))
        ORDER BY r.longDesc
    """)
    List<ModificationReasonDetailsDTO> searchModificationDetails(
            @Param("languageId") String languageId,
            @Param("searchKey") String searchKey);
}
