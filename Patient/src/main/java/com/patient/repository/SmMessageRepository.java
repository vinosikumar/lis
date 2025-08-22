package com.patient.repository;

import com.patient.model.SmMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


/**
 * Repository interface for performing CRUD operations on the SM_MESSAGE table
 */

@Repository
public interface SmMessageRepository extends JpaRepository<SmMessage, String> {

    @Query(value = "SELECT MESSAGE_TEXT_SYSDEF FROM SM_MESSAGE WHERE  MESSAGE_REF = :messageId ", nativeQuery = true)
    String getErrorMessageByMessageId(String messageId);
}

