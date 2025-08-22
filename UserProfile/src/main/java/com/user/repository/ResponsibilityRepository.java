package com.user.repository;

import com.user.model.Responsibility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for `Responsibility`.
 */
@Repository
public interface ResponsibilityRepository extends JpaRepository<Responsibility, String> {
    /**
     * Retrieves the MENU_ID associated with a given RESP_ID.
     *
     * @param respId the responsibility ID
     * @return the menu ID
     */
    @Query(value = "SELECT MENU_ID FROM SM_RESP_HIS_VW WHERE RESP_ID = :responsibilityId", nativeQuery = true)
    String findMenuIdByResponsibilityId(@Param("responsibilityId") String respId);
}

