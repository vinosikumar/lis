package com.result.repository;

import com.result.model.RlResultNotifyCodeLangVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface RlResultNotifyCodeLangVwRepository extends JpaRepository<RlResultNotifyCodeLangVw, String> {

    @Query(value = """
            SELECT SHORT_DESC, RESULT_NOTIFY_CODE, NOTIFY_TEXT
            FROM   RL_RESULT_NOTIFY_CODE_LANG_VW
            WHERE  NVL(STATUS,'!') <> 'S'
            AND    SECTION_CODE = :sectionCode
            AND    NVL(NOTIFY_YN,'N') = 'Y'
            AND    NVL(STATUS, '!') <> 'S'
            AND    LANGUAGE_ID = :languageId
            ORDER BY 2
            """, nativeQuery = true)
    List<Map<String, Object>> notifyTextCode(@Param("sectionCode") String sectionCode, @Param("languageId") String languageId);


    @Query(value = "SELECT * FROM RL_RESULT_NOTIFY_CODE_LANG_VW WHERE SECTION_CODE = :sectionCode AND RESULT_NOTIFY_CODE = :resultNotifyCode AND LANGUAGE_ID = :languageId", nativeQuery = true)
    Optional<RlResultNotifyCodeLangVw> findBySectionCodeAndResultNotifyCodeAndLanguageId(
            @Param("sectionCode") String sectionCode,
            @Param("resultNotifyCode") String resultNotifyCode,
            @Param("languageId") String languageId
    );

    @Query(value = """
    SELECT long_desc
    FROM rl_user_marker_lang_vw
    WHERE operating_facility_id = :facilityId
      AND user_marker_code = :userMarkerCode
      AND language_id = :languageId
    """, nativeQuery = true)
    String findLongDescByFacilityCodeAndMarkerCode(
            @Param("facilityId") String facilityId,
            @Param("userMarkerCode") String userMarkerCode,
            @Param("languageId") String languageId
    );

}
