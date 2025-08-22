package com.acknowledge.repository;

import com.acknowledge.model.SmMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * The interface Sm message repository.
 */
@Repository
public interface SmMessageRepository extends JpaRepository<SmMessage, String> {

    /**
     * Gets error message by message id.
     *
     * @param messageId the message id
     * @return the error message by message id
     */
    @Query(value = "SELECT MESSAGE_TEXT_SYSDEF FROM SM_MESSAGE WHERE  MESSAGE_REF = :messageId ", nativeQuery = true)
    String getErrorMessageByMessageId(String messageId);
}