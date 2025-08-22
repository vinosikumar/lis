package com.acknowledge.repository;


import com.acknowledge.model.SmFunctionControl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * The interface Sm function control repository.
 */
public interface SmFunctionControlRepository extends JpaRepository<SmFunctionControl, String> {
    /**
     * Gets assign to value.
     *
     * @return the assign to value
     */
    @Query(value = " SELECT NVL(VALUE_1,'N') AS ASSIGNTO " +
            "            FROM SM_FUNCTION_CONTROL, SM_SITE_PARAM " +
            "            WHERE SM_FUNCTION_CONTROL.SITE_ID=SM_SITE_PARAM.CUSTOMER_ID " +
            "          AND MODULE_ID='RL' " +
            "            AND FUNCTIONALITY_ID = 'RL_ASSIGN_TO_USERS' ", nativeQuery = true)
    String getAssignToValue();


    /**
     * Gets duplicate test count.
     *
     * @return the duplicate test count
     */
    @Query(value = " SELECT COUNT(*) " +
            "            FROM SM_FUNCTION_CONTROL, SM_SITE_PARAM " +
            "            WHERE SM_FUNCTION_CONTROL.SITE_ID=SM_SITE_PARAM.CUSTOMER_ID " +
            "          AND MODULE_ID = 'RL' " +
            "            AND FUNCTIONALITY_ID = 'RL_DUPLICATE_TEST'", nativeQuery = true)
    Integer getDuplicateTestCount();

    /**
     * Gets p category number.
     *
     * @return the p category number
     */
    @Query(value = " SELECT NVL(VALUE_1,'N') " +
            "            FROM SM_FUNCTION_CONTROL, SM_SITE_PARAM " +
            "            WHERE SM_FUNCTION_CONTROL.SITE_ID=SM_SITE_PARAM.CUSTOMER_ID " +
            "            AND MODULE_ID='RL' " +
            "            AND FUNCTIONALITY_ID = 'CATEGORY_NUM_GEN' ", nativeQuery = true)
    String getPCategoryNumber();

    @Query(value = "SELECT NVL(fc.VALUE_1, 'N') " +
            "FROM SM_FUNCTION_CONTROL fc, SM_SITE_PARAM sp " +
            "WHERE fc.SITE_ID = sp.CUSTOMER_ID " +
            "AND fc.MODULE_ID = 'RL' " +
            "AND fc.FUNCTIONALITY_ID = 'RL_ASSIGN_TO_USERS'",
            nativeQuery = true)
    String getAssignToParameter();

}