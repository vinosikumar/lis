package com.first_review.repository;


import com.first_review.model.SmMessageLangVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SmMessageViewRepository extends JpaRepository<SmMessageLangVw, String> {
    @Query(value = "SELECT MESSAGE_TEXT_SYSDEF FROM SM_MESSAGE_LANG_VW WHERE MESSAGE_REF = :messageId AND LANGUAGE_ID = :languageId", nativeQuery = true)
    String getErrorMessage(String messageId, String languageId);
}

