package com.result.repository;

import com.result.model.SmApplUserLangVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface SmApplUserLangVwRepository extends JpaRepository<SmApplUserLangVw, String> {

    @Query(value = """             
            SELECT APPL_USER_ID , APPL_USER_NAME
            FROM SM_APPL_USER_LANG_VW
            WHERE LANGUAGE_ID = :languageId
            AND NVL(EFF_STATUS,'!') <> 'D'
            ORDER BY APPL_USER_ID
            """, nativeQuery = true)
    List<Map<String, Object>> findNotifyToUser(@Param("languageId") String languageId);
    @Query(value = "SELECT * FROM SM_APPL_USER_LANG_VW WHERE APPL_USER_ID = :applUserId AND LANGUAGE_ID = :languageId", nativeQuery = true)
    Optional<SmApplUserLangVw> findByApplUserIdAndLanguageId(
            @Param("applUserId") String applUserId,
            @Param("languageId") String languageId
    );
}