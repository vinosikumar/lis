package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import com.result.model.SyUser;

@Repository
public interface SyUserRepository extends JpaRepository<SyUser, String> {
	@Query(value = """
			    SELECT FUNC_ROLE_ID
			    FROM SY_USER
			    WHERE FACILITY_ID = :facilityId
			    AND USER_ID = :userId
			""", nativeQuery = true)
	String findPractitionerId(@Param("facilityId") String facilityId, @Param("userId") String userId);
}
