package com.user.repository;

import com.user.model.ApplUser;
import com.user.model.UserDefaultPref;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
/**
 * Repository for managing user login operations.
 * Includes custom query methods for login validation.
 */
@Repository
public interface UserLoginRepository extends JpaRepository<ApplUser,String> {
    /**
     * Validates the user's credentials in the database by matching the user ID and password.
     *
     * @param userId the unique identifier of the user
     * @param password the password of the user
     * @return the number of matching user records; a value greater than 0 indicates valid credentials
     */
    @Query(value = """
            SELECT COUNT(*)
            FROM SM_APPL_USER
            WHERE APPL_USER_ID = :userId AND APPL_USER_PASSWORD = :password
            """, nativeQuery = true)
    long validateUser(@Param("userId") String userId, @Param("password") String password);


    /**
     * Retrieves a list of unique responsibility IDs (`RESP_ID`) based on the specified responsibility name
     * and the unique identifier of a user.
     *
     * @param respName the name of the responsibility to filter by
     * @param username the unique identifier of the user to filter by
     * @return a list of responsibility IDs that match the specified criteria
     */
    @Query(value = """
                SELECT DISTINCT b.RESP_ID AS respId
                FROM sm_appl_user u
                JOIN SM_RESP_FOR_USER_VW A ON U.APPL_USER_ID = A.APPL_USER_ID
                JOIN SM_RESP_FOR_USER_VW B ON A.RESP_ID = B.RESP_ID
                JOIN SM_FACILITY_FOR_RESP_VW F ON F.RESP_ID = B.RESP_ID
                JOIN SM_FACILITY_FOR_USER_VW FU ON FU.FACILITY_ID = F.FACILITY_ID
                WHERE B.RESP_NAME = :respName
                AND U.APPL_USER_ID = :username
                ORDER BY B.RESP_NAME
            """, nativeQuery = true)
    List<String> findRespIdsByRespNameAndUserId(@Param("respName") String respName, @Param("username") String username);

    @Query(value = """
    SELECT DISTINCT
        U.APPL_USER_ID AS userId,
        smfu.FACILITY_ID AS facilityId,
        smp.FACILITY_NAME AS facilityName,
        resp_user.resp_id AS respId,
        resp.resp_name AS respName,
        H.MENU_ID AS menuId,
        MD.SUBMENU_ID AS subMenuId,
        COALESCE(MD2.SUBMENU_ID, '') AS subMenuIdLevel2,
        COALESCE(
            CASE 
                WHEN MD.SUBMENU_ID IS NULL THEN MD.MODULE_ID  
                WHEN MD2.SUBMENU_ID IS NULL THEN MD2.MODULE_ID  
                ELSE MD3.MODULE_ID  
            END, 
            ''
        ) AS moduleId,
        M.MODULE_NAME AS moduleName,
        COALESCE(
            CASE 
                WHEN MD.SUBMENU_ID IS NULL THEN MD.FUNCTION_ID  
                WHEN MD2.SUBMENU_ID IS NULL THEN MD2.FUNCTION_ID  
                ELSE MD3.FUNCTION_ID  
            END, 
            ''
        ) AS functionId,
        COALESCE(
            CASE 
                WHEN MD.SUBMENU_ID IS NULL THEN MD.OPTION_DESCRIPTOR  
                WHEN MD2.SUBMENU_ID IS NULL THEN MD2.OPTION_DESCRIPTOR  
                ELSE MD3.OPTION_DESCRIPTOR  
            END, 
            ''
        ) AS optionDescriptor
    FROM 
        SM_APPL_USER U
    JOIN 
        sm_facility_for_user smfu 
        ON smfu.APPL_USER_ID = U.APPL_USER_ID
    JOIN 
        sm_facility_param_lang_vw smp 
        ON smfu.facility_id = smp.facility_id
    JOIN 
        sm_resp_for_user resp_user 
        ON U.APPL_USER_ID = resp_user.appl_user_id
    JOIN 
        sm_resp_lang_vw resp 
        ON resp.resp_id = resp_user.resp_id
    LEFT JOIN
        SM_RESP_HIS_VW H ON H.RESP_ID = resp_user.resp_id
    LEFT JOIN
        SM_MENU_DTL MD ON MD.MENU_ID = H.MENU_ID
    LEFT JOIN
        SM_MENU_DTL MD2 ON MD2.MENU_ID = MD.SUBMENU_ID
    LEFT JOIN
        SM_MENU_DTL MD3 ON MD3.MENU_ID = MD2.SUBMENU_ID
    LEFT JOIN
        SM_MODULE M ON M.MODULE_ID = COALESCE(
            CASE 
                WHEN MD.SUBMENU_ID IS NULL THEN MD.MODULE_ID  
                WHEN MD2.SUBMENU_ID IS NULL THEN MD2.MODULE_ID  
                ELSE MD3.MODULE_ID  
            END, 
            ''
        )
    WHERE 
        smfu.appl_user_id = :userId 
        AND smp.language_id = 'en'
        AND (
            (smfu.ACCESS_EFF_DATE_FROM <= TRUNC(SYSDATE) AND smfu.ACCESS_EFF_DATE_TO >= TRUNC(SYSDATE))
            OR (smfu.ACCESS_EFF_DATE_FROM <= TRUNC(SYSDATE) AND smfu.ACCESS_EFF_DATE_TO IS NULL)
            OR (smfu.ACCESS_EFF_DATE_TO >= TRUNC(SYSDATE) AND smfu.ACCESS_EFF_DATE_FROM IS NULL)
            OR (smfu.ACCESS_EFF_DATE_FROM IS NULL AND smfu.ACCESS_EFF_DATE_TO IS NULL)
        )
        AND (
            (resp_user.eff_date_from <= TRUNC(SYSDATE) AND resp_user.eff_date_to >= TRUNC(SYSDATE))
            OR (resp_user.eff_date_from <= TRUNC(SYSDATE) AND resp_user.eff_date_to IS NULL)
            OR (resp_user.eff_date_to >= TRUNC(SYSDATE) AND resp_user.eff_date_from IS NULL)
            OR (resp_user.eff_date_from IS NULL AND resp_user.eff_date_to IS NULL)
        ) 
        AND (
            (resp.eff_date_from <= TRUNC(SYSDATE) AND resp.eff_date_to >= TRUNC(SYSDATE))
            OR (resp.eff_date_from <= TRUNC(SYSDATE) AND resp.eff_date_to IS NULL)
            OR (resp.eff_date_to >= TRUNC(SYSDATE) AND resp.eff_date_from IS NULL)
            OR (resp.eff_date_from IS NULL AND resp.eff_date_to IS NULL)
        ) 
        AND resp.eff_status = 'E'
        AND EXISTS (
             SELECT 1
                FROM SM_NXTGEN_FUNCTION F
                WHERE F.IS_ENABLED_YN = 'Y'
                AND (
                    MD.FUNCTION_ID = F.FUNCTION_ID
                    OR MD2.FUNCTION_ID = F.FUNCTION_ID
                    OR MD3.FUNCTION_ID = F.FUNCTION_ID
                )
                AND (
                    MD.MODULE_ID = F.MODULE_ID
                    OR MD2.MODULE_ID = F.MODULE_ID
                    OR MD3.MODULE_ID = F.MODULE_ID
                )
            )
        AND (smfu.facility_id IS NOT NULL AND smfu.facility_id NOT IN ('DF'))
    ORDER BY 
        userId, facilityId, facilityName, respId, respName, menuId, subMenuId, subMenuIdLevel2, functionId, optionDescriptor
    """, nativeQuery = true)
    List<Object[]> fetchUserAccessDetails(@Param("userId") String userId);

    /**
     * Retrieves the default preferences of a user by user ID.
     *
     * @param userId the unique identifier of the user.
     * @return the UserDefaultPref entity containing the user's default preferences.
     */
    @Query("SELECT u FROM UserDefaultPref u WHERE u.userId = :userId")
    UserDefaultPref getUserDefaultSettingsById(@Param("userId") String userId);

    /**
     * Retrieves user-related details such as facility name, responsibility name, language name, and module name
     * based on provided IDs.
     *
     * @param respId    the responsibility ID.
     * @param facilityId the facility ID.
     * @param languageId the language ID.
     * @param moduleId   the module ID.
     * @return an objects containing facility name, responsibility name, language long name, and module name.
     */
    @Query(value = """
        SELECT
            FN.FACILITY_NAME,
            RN.RESP_NAME,
            LN.LONG_NAME,
            MN.MODULE_NAME
        FROM SM_FACILITY_PARAM FN
        LEFT JOIN SM_RESP RN ON RN.RESP_ID = :respId
        LEFT JOIN SM_LANGUAGE LN ON LN.LANGUAGE_ID = :languageId
        LEFT JOIN SM_MODULE MN ON MN.MODULE_ID = :moduleId
        WHERE FN.FACILITY_ID = :facilityId
    """, nativeQuery = true)
    List<Object[]> getUserDetailsNamesByID(@Param("respId") String respId,
                                           @Param("facilityId") String facilityId,
                                           @Param("languageId") String languageId,
                                           @Param("moduleId") String moduleId);
}