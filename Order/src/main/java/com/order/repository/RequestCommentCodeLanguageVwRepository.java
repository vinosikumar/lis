package com.order.repository;

import com.order.model.RequestCommentCodeLanguageVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The interface Request comment code language vw repository.
 */
@Repository
public interface RequestCommentCodeLanguageVwRepository extends JpaRepository<RequestCommentCodeLanguageVw, String> {

    /**
     * Gets comments by section and language.
     *
     * @param sectionCode the section code
     * @param languageId  the language id
     * @return the comments by section and language
     */
    @Query(value = "SELECT request_comment_code AS key, request_comment AS value " +
            "FROM rl_reqst_comment_code_lang_vw " +
            "WHERE section_code = :sectionCode " +
            "AND status IS NULL " +
            "AND language_id = :languageId " +
            "ORDER BY 2", nativeQuery = true)
    List<Object[]> getCommentsBySectionAndLanguage(String sectionCode, String languageId);


    @Query("SELECT rc.requestComment " +
        "FROM RequestCommentCodeLanguageVw rc " +
        "WHERE rc.sectionCode = :sectionCode " +
        "AND rc.requestCommentCode = :requestCommentCode " +
        "AND rc.languageId = :languageId")
    String findRequestCommentAndStatus(@Param("sectionCode") String sectionCode,
                              @Param("requestCommentCode") String requestCommentCode,
                              @Param("languageId") String languageId);

  @Query(value = "SELECT r.requestComment, r.status FROM RequestCommentCodeLanguageVw r "
      + "WHERE r.sectionCode = :sectionCode " + "AND r.requestCommentCode = :requestCommentCode "
      + "AND r.languageId = :languageId")
  List<Object[]> findRequestCommentDesc(@Param("sectionCode") String sectionCode,
      @Param("requestCommentCode") String requestCommentCode,
      @Param("languageId") String languageId);

    @Query("SELECT r.status FROM RequestCommentCodeLanguageVw r " +
            "WHERE r.requestCommentCode = :requestCommentCode " +
            "AND r.sectionCode = :sectionCode " +
            "AND r.languageId = :languageId")
    List<String> getRequestCodeStatus(@Param("requestCommentCode") String requestCommentCode,
                                      @Param("sectionCode") String sectionCode,
                                      @Param("languageId") String languageId);

}

