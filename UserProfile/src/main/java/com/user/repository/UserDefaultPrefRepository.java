package com.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.user.model.UserDefaultPref;

import java.util.List;

@Repository
public interface UserDefaultPrefRepository extends JpaRepository<UserDefaultPref, String> {

    /**
     * Checks if a user exists in the SM_USER_DFLT_PREF table.
     *
     * @param userId the unique identifier of the user.
     * @return true if the user exists, otherwise false.
     */
    boolean existsByUserId(String userId);

    /**
     * Updates the user default preferences in the SM_USER_DFLT_PREF table for a given user ID.
     *
     * @param userId    the unique identifier of the user.
     * @param respId    the responsibility ID associated with the user.
     * @param facilityId the facility ID associated with the user.
     * @param languageId the language ID preference of the user.
     * @param moduleId   the module ID preference of the user.
     * @param functionId the function ID preference of the user.
     * @return the number of rows affected by the update operation.
     */
    @Modifying
    @Transactional
    @Query(value = """
    UPDATE SM_USER_DFLT_PREF
    SET RESP_ID = :respId,
        FACILITY_ID = :facilityId,
        LANGUAGE_ID = :languageId,
        MODULE_ID = :moduleId,
        FUNCTION_ID = :functionId
    WHERE APPL_USER_ID = :userId
    """, nativeQuery = true)
    int updateUserDefaultPref(
            @Param("userId") String userId,
            @Param("respId") String respId,
            @Param("facilityId") String facilityId,
            @Param("languageId") String languageId,
            @Param("moduleId") String moduleId,
            @Param("functionId") String functionId
    );

    /**
     * Checks if the user has existing default preferences in the SM_USER_DFLT_PREF table.
     *
     * This query verifies whether there is an entry in the SM_USER_DFLT_PREF table that matches
     * the user's assigned responsibilities, facilities, and function access. The query retrieves
     * distinct user IDs, facility IDs, responsibility IDs, and function IDs associated with
     * the user. If a matching record is found in the SM_USER_DFLT_PREF table, it returns 1; otherwise, 0.
     *
     * @param userId the unique identifier of the user.
     * @return 1 if a matching default preference exists, otherwise 0.
     */
    @Query(value = """
    SELECT CASE 
        WHEN EXISTS (
            SELECT 1 
            FROM (
                SELECT DISTINCT 
                    U.APPL_USER_ID AS userId,
                    smfu.FACILITY_ID AS facilityId,
                    resp_user.resp_id AS respId,
                    COALESCE(
                        CASE 
                            WHEN MD.SUBMENU_ID IS NULL THEN MD.FUNCTION_ID  
                            WHEN MD2.SUBMENU_ID IS NULL THEN MD2.FUNCTION_ID  
                            ELSE MD3.FUNCTION_ID  
                        END, 
                        ''
                    ) AS functionId
                FROM 
                    SM_APPL_USER U
                JOIN sm_facility_for_user smfu 
                    ON smfu.APPL_USER_ID = U.APPL_USER_ID
                JOIN sm_resp_for_user resp_user 
                    ON U.APPL_USER_ID = resp_user.appl_user_id
                LEFT JOIN SM_RESP_HIS_VW H 
                    ON H.RESP_ID = resp_user.resp_id
                LEFT JOIN SM_MENU_DTL MD 
                    ON MD.MENU_ID = H.MENU_ID
                LEFT JOIN SM_MENU_DTL MD2 
                    ON MD2.MENU_ID = MD.SUBMENU_ID
                LEFT JOIN SM_MENU_DTL MD3 
                    ON MD3.MENU_ID = MD2.SUBMENU_ID
                WHERE smfu.appl_user_id = :userId
            ) details
            WHERE EXISTS (
                SELECT 1 FROM SM_USER_DFLT_PREF sudp 
                WHERE sudp.APPL_USER_ID = details.userId
                AND sudp.FACILITY_ID = details.facilityId
                AND sudp.RESP_ID = details.respId
                AND sudp.FUNCTION_ID = details.functionId
            )
        ) 
        THEN 1 
        ELSE 0 
    END AS isMatched
    FROM DUAL
    """, nativeQuery = true)
    Integer checkDefaultPrefExists(@Param("userId") String userId);

    @Query(value = "SELECT SYS_CONTEXT('USERENV', 'HOST') FROM DUAL", nativeQuery = true)
    String getSysHostName();
}
