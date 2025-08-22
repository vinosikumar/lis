package com.result.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.model.SmApplUser;

@Repository
public interface SmApplUserRepository extends JpaRepository<SmApplUser, String> {
	Optional<SmApplUser> findByApplUserId(String loginUser);

	@Query(value = "SELECT appl_user_password FROM SM_APPL_USER WHERE appl_user_id = :userId", nativeQuery = true)
	String findUserPassword(@Param("userId") String userId);
}
