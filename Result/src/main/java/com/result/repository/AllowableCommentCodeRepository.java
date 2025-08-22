package com.result.repository;

import com.result.dto.FetchTestCommentsDto;
import com.result.model.AllowableCommentCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface AllowableCommentCodeRepository extends JpaRepository<AllowableCommentCode, String> {

    @Query("SELECT COUNT(a) FROM AllowableCommentCode a " +
            "WHERE a.testCode = :testCode " +
            "AND a.allowableCommentCode = :commentCode " +
            "AND COALESCE(a.reviewYn, 'N') = 'Y'")
    int countAllowableCommentCode(@Param("testCode") String testCode,
                                   @Param("commentCode") String commentCode);

    @Query("SELECT new com.result.dto.FetchTestCommentsDto(a.allowableCommentCode, r.resultComment) " +
            "FROM AllowableCommentCode a JOIN RlResultCommentCode r " +
            "ON a.allowableCommentCode = r.id.resultCommentCode " +
            "WHERE a.testCode = :testCode " +
            "AND a.promptCommentYn = 'Y' " +
            "AND r.id.sectionCode = :sectionCode " +
            "ORDER BY a.serialNo")
    List<FetchTestCommentsDto> fetchTestComments(
            @Param("testCode") String testCode,
            @Param("sectionCode") String sectionCode);

    @Query(value = "SELECT A.RESULT_COMMENT as \"comment\", A.STATUS as \"status\" " +
            "FROM RL_RESULT_COMMENT_CODE_LANG_VW A, RL_ALLOWABLE_COMMENT_CODE B " +
            "WHERE B.TEST_CODE = :testCode " +
            "AND B.ALLOWABLE_COMMENT_CODE = :commentCode " +
            "AND A.SECTION_CODE = :sectionCode " +
            "AND A.language_id = :languageId " +
            "AND A.RESULT_COMMENT_CODE = B.ALLOWABLE_COMMENT_CODE",
            nativeQuery = true)
    Map<String, Object> findResultCommentDescription(
            @Param("testCode") String testCode,
            @Param("commentCode") String commentCode,
            @Param("sectionCode") String sectionCode,
            @Param("languageId") String languageId);


    @Query("SELECT COALESCE(a.notifyYn, 'N') FROM AllowableCommentCode a " +
            "WHERE a.testCode = :testCode AND a.allowableCommentCode = :commentCode")
    String findNotifyYnOrDefault(@Param("testCode") String testCode,
                                 @Param("commentCode") String commentCode);

    @Query(value = "   SELECT NVL(NOTIFY_YN,'N') as l_notify_yn " +
            "        FROM RL_ALLOWABLE_COMMENT_CODE " +
            "        WHERE TEST_CODE= :testCode " +
            "        AND ALLOWABLE_COMMENT_CODE= :resultCommentCode ", nativeQuery = true)
    String getNotifyValue(@Param("testCode") String testCode,
                          @Param("resultCommentCode") String resultCommentCode);

	@Query("SELECT a.mdroYn FROM AllowableCommentCode a "
			+ "WHERE a.allowableCommentCode = :commentCode AND a.testCode = :testCode")
	Optional<String> findMdroYnByCommentCodeAndTestCode(@Param("commentCode") String commentCode,
			@Param("testCode") String testCode);

    @Query("SELECT a.reflexTextCode FROM AllowableCommentCode a " +
            "WHERE a.testCode = :testCode " +
            "AND a.allowableCommentCode IN (:commentCode1, :commentCode2, :commentCode3, :commentCode4)")
    List<String> findReflexTextCodesByTestCodeAndCommentCodes(
            @Param("testCode") String testCode,
            @Param("commentCode1") String commentCode1,
            @Param("commentCode2") String commentCode2,
            @Param("commentCode3") String commentCode3,@Param("commentCode4") String commentCode4);

    @Query("SELECT a.reflexTextCode FROM AllowableCommentCode a " +
            "WHERE a.testCode = :testCode " +
            "AND a.allowableCommentCode IN :commentCodes")
    List<String> findReflexTextCodesByTestCodeAndCommentCodesIn(@Param("testCode") String testCode, Collection<String > commentCodes);

    @Query(value = "SELECT RESULT_COMMENT FROM RL_RESULT_COMMENT_CODE_LANG_VW " +
            "WHERE RESULT_COMMENT_CODE = :resultCommentCode " +
            "AND SECTION_CODE = :sectionCode " +
            "AND LANGUAGE_ID = :languageId",
            nativeQuery = true)
    String findResultCommentByCodes(
            @Param("resultCommentCode") String resultCommentCode,
            @Param("sectionCode") String sectionCode,
            @Param("languageId") String languageId
    );

    @Query("SELECT r.mdroYn FROM AllowableCommentCode r WHERE r.allowableCommentCode = :code AND r.testCode = :testCode")
    String findMdroYnByAllowableCommentCodeAndTestCode(@Param("code") String code, @Param("testCode") String testCode);



}
