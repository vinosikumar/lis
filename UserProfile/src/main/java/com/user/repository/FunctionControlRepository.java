package com.user.repository;

import com.user.model.FunctionControl;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Repository for accessing the SM_FUNCTION_CONTROL table.
 * <p>
 * This interface extends JpaRepository, providing CRUD operations for the
 * FunctionControl entity.
 * </p>
 */
@Repository
public interface FunctionControlRepository extends JpaRepository<FunctionControl, String> {

	@Query(value = "SELECT NVL(fc.VALUE_1, 'N') " + "FROM SM_FUNCTION_CONTROL fc "
			+ "JOIN SM_SITE_PARAM sp ON fc.SITE_ID = sp.CUSTOMER_ID " + "WHERE fc.MODULE_ID = 'RL' "
			+ "AND fc.FUNCTIONALITY_ID = 'RL_ASSIGN_TO_USERS' ", nativeQuery = true)
	String findAssignToParam();

	@Query(value = "select ENFORCE_PASSWORD_POLICY_YN, ALLOWED_SPL_CHAR_IN_PASSWORD ,CASE_SENSITIVE_PASSWORD_YN,"
			+ "PASSWORD_LENGTH_MIN, PASSWORD_LENGTH_MAX from sm_site_param", nativeQuery = true)
	List<Object[]> getSmSiteParam();

}
