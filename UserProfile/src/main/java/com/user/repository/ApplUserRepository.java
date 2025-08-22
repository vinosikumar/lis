package com.user.repository;

import com.user.model.ApplUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository for interacting with ApplUser data.
 * Provides methods to perform CRUD operations on the sm_appl_user table.
 */
@Repository
public interface ApplUserRepository extends JpaRepository<ApplUser, String> {
    @Query(value = "SELECT APPL_USER_PASSWORD FROM SM_APPL_USER  WHERE APPL_USER_ID = :userName ", nativeQuery = true)
    String findPasswordByUsername(@Param("userName") String username);

}
