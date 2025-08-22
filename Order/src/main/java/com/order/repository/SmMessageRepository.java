package com.order.repository;

import com.order.model.SmMessage;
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

    @Query(value = "SELECT SCREEN_DONOR_ID FROM BD_PARAM", nativeQuery = true)
    String findScreenDonorId();

    @Query(value = "SELECT COUNT(1) FROM SM_MODULE WHERE module_id = 'BL' AND NVL(install_yn, 'N') = 'Y'", nativeQuery = true)
    int getBillingInstallCount();
}