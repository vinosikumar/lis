package com.user.repository;

import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.user.model.ApplUser;

/**
 * Repository interface for managing queries and interactions with the Keycloak-specific view or entity.
 * Extends {@link JpaRepository} to leverage CRUD operations for the {@code ApplUser} entity.
 * Provides a custom query to fetch user details along with specific roles based on certain criteria.
 */
@Repository
public interface KeycloakRepository extends JpaRepository<ApplUser, String> {

    /**
     * Retrieves the details and roles of a user based on the specified username.
     * The query filters the response based on active roles, language, and specific tool and menu conditions.
     *
     * @param username the unique identifier of the user for whom details and roles are fetched
     * @return a list of maps where each map contains the user details (`username`, `password`) and associated role (`role`)
     */

    @Query(value = """
                SELECT DISTINCT
                    U.APPL_USER_ID AS username,
                    U.APPL_USER_PASSWORD AS password,
                    B.RESP_NAME AS role,
                    B.RESP_ID AS respId,
                    F.FACILITY_ID AS facilityId,
                    F.FACILITY_NAME AS facilityName
                FROM 
                    SM_APPL_USER U
                JOIN 
                    SM_RESP_FOR_USER_VW A ON U.APPL_USER_ID = A.APPL_USER_ID
                JOIN 
                    SM_RESP_FOR_USER_VW B ON A.RESP_ID = B.RESP_ID
                JOIN 
                    SM_FACILITY_FOR_RESP_VW F ON F.RESP_ID = B.RESP_ID
                JOIN 
                    SM_FACILITY_FOR_USER_VW FU ON FU.FACILITY_ID = F.FACILITY_ID
                JOIN
                    SM_FACILITY_FOR_USER_VW FU2 ON FU2.FACILITY_NAME = F.FACILITY_NAME
                WHERE 
                    B.RESP_NAME IN (
                        'Laboratory',
                        'Laboratory (All)',
                        'Laboratory Master Data',
                        'Laboratory Technician'
                    )
                    AND U.APPL_USER_ID = :username
                    AND FU.APPL_USER_ID = :username
                    AND EXISTS (
                        SELECT 1 
                        FROM SM_FACILITY_FOR_USER_VW FU2
                        WHERE FU2.FACILITY_ID = F.FACILITY_ID
                        AND FU2.APPL_USER_ID = :username
                    )
                ORDER BY 
                    B.RESP_NAME
            """, nativeQuery = true)
    List<Map<String, Object>> findUserDetailsAndRoles(@Param("username") String username);

    /**
     * Validates the given username by retrieving the user details from the database.
     *
     * @param userName the username to be validated.
     * @return a map containing the user's ID and password if found, otherwise null.
     */
    @Query(value = """
    SELECT DISTINCT U.APPL_USER_ID AS userName,
    U.APPL_USER_PASSWORD AS password,
    U.FIRST_LOGIN_YN AS firstLogin,
    U.EFF_STATUS AS effStatus,
    U.EFF_DATE_FROM AS effDateFrom,
    U.EFF_DATE_TO AS effDateTo
    FROM SM_APPL_USER U
    WHERE U.APPL_USER_ID = :userName
    """, nativeQuery = true)
    Map<String, Object> validateUserName(@Param("userName") String userName);
}