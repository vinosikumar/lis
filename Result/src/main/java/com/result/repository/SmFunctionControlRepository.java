package com.result.repository;


import com.result.model.SmFunctionControl;
import com.result.model.compositekeys.SmFunctionControlId;
import java.util.Optional;

import com.result.model.compositekeys.SmFunctionControlId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * The interface Sm function control repository.
 */
public interface SmFunctionControlRepository extends JpaRepository<SmFunctionControl, SmFunctionControlId> {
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
    
	@Query(value = """
			SELECT NVL(VALUE_1, 'N')
			FROM SM_FUNCTION_CONTROL fc, SM_SITE_PARAM sp
			WHERE fc.SITE_ID = sp.CUSTOMER_ID
			AND MODULE_ID = 'RL'
			AND FUNCTIONALITY_ID = 'RL_HIDE_CRITICAL_STR'
			""", nativeQuery = true)
	Optional<String> getStopCriticalStr();
	
	 
	@Query(value = " SELECT COUNT(*) " +
	            "       FROM SM_FUNCTION_CONTROL, SM_SITE_PARAM " +
	            "       WHERE SM_FUNCTION_CONTROL.SITE_ID=SM_SITE_PARAM.CUSTOMER_ID " +
	            "       AND MODULE_ID = 'RL' " +
	            "       AND FUNCTIONALITY_ID = 'RL_SAVE_REPORT_PDF'", nativeQuery = true)
		Long countSaveReportPdf(); 
	
	@Query(value = " SELECT NVL(VALUE_1,'N') AS P_HAAD_COLOR " +
            "            FROM SM_FUNCTION_CONTROL, SM_SITE_PARAM " +
            "            WHERE SM_FUNCTION_CONTROL.SITE_ID=SM_SITE_PARAM.CUSTOMER_ID " +
            "          AND MODULE_ID='RL' " +
            "            AND FUNCTIONALITY_ID = 'RL_HAAD_COLOR' ", nativeQuery = true)
    String getpHaadColourYn();
    @Query(value = "SELECT NVL(VALUE_1,'N') " +
            "              FROM SM_FUNCTION_CONTROL,SM_SITE_PARAM " +
            "              WHERE SM_FUNCTION_CONTROL.SITE_ID=SM_SITE_PARAM.CUSTOMER_ID " +
            "              AND MODULE_ID='RL' " +
            "              AND FUNCTIONALITY_ID='RL_PREVIEW_RES_REP' ", nativeQuery = true)
    Optional<String> getReviewReportValue();

    @Query(value = " SELECT count(*)   " +
            "       FROM SM_FUNCTION_CONTROL,sm_site_param " +
            "    WHERE SM_FUNCTION_CONTROL.site_id=sm_site_param.customer_id " +
            "     AND FUNCTIONALITY_ID='RL_LAB_REP_DRAFT_PDF' ", nativeQuery = true)
    Long getViewDraftInPdf();

    @Query(value = " SELECT COUNT(*)" +
            "     FROM sm_function_control, sm_site_param " +
            "    WHERE sm_function_control.site_id = sm_site_param.customer_id " +
            "      AND module_id = 'RL' " +
            "      AND functionality_id = 'RL_INHIBIT_TEST_IN_REPORT' ", nativeQuery = true)
    Long getInhibitTestInReport();
    
    /**
     * get hideDonor details Y or N
     * @return hideDonor details Yes or no
     */
    @Query(value = " SELECT NVL(VALUE_1,'N') " +
            "            FROM SM_FUNCTION_CONTROL, SM_SITE_PARAM " +
            "            WHERE SM_FUNCTION_CONTROL.SITE_ID=SM_SITE_PARAM.CUSTOMER_ID " +
            "            AND MODULE_ID='RL' " +
            "            AND FUNCTIONALITY_ID = 'RL_HIDE_DONOR_DETAILS' ", nativeQuery = true)
    String getHideDonorDetails();
    @Query(value = " SELECT COUNT(*)" +
            "     FROM sm_function_control, sm_site_param " +
            "    WHERE sm_function_control.site_id = sm_site_param.customer_id " +
            "      AND module_id = 'RL' " +
            "      AND functionality_id = 'RL_ORG_MULTISTAGE' ", nativeQuery = true)
    Long getOrgMultiStage();

    @Query(value = "SELECT count(*)  " +
            "       FROM SM_FUNCTION_CONTROL,sm_site_param " +
            "    WHERE SM_FUNCTION_CONTROL.site_id = sm_site_param.customer_id " +
            "     AND FUNCTIONALITY_ID='RL_SPECIMEN_TAT_CUTOFF' ", nativeQuery = true)
    Long getTatCount();

    @Query(value = """
        SELECT NVL(fc.VALUE_2, 'N') 
        FROM SM_FUNCTION_CONTROL fc
        JOIN SM_SITE_PARAM sp ON fc.SITE_ID = sp.CUSTOMER_ID
        WHERE fc.MODULE_ID = 'RL' 
          AND fc.FUNCTIONALITY_ID = 'RL_TEST_CODES_CRITICAL'
        FETCH FIRST 1 ROWS ONLY
    """, nativeQuery = true)
    Optional<String> findCriticalValueChk();

    @Query(value = """
        SELECT COUNT(*)
        FROM SM_SITE_PARAM A
        JOIN SM_FUNCTION_CONTROL B ON A.CUSTOMER_ID = B.SITE_ID
        WHERE B.MODULE_ID = 'RL'
          AND B.FUNCTIONALITY_ID = 'RL_AGE_SEX_RANGE_FACI'
    """, nativeQuery = true)
    int getAgeSexRangeFunctionalityCount();
    
	@Query("""
			    SELECT COUNT(fc)
			    FROM SmFunctionControl fc
			    JOIN SmSiteParam sp ON fc.id.siteId = sp.customerId
			    WHERE fc.id.moduleId = 'BT'
			      AND fc.id.functionalityId = 'BT_RBC_PHENO_TYPE'
			""")
	int countBtRbcPhenotypeFunctionality();
    /**
     * Get compute validate value (Y/N)
     * @return The value of RL_COMPUTE_VALIDATE functionality, defaults to 'N' if not found
     */
    @Query(value = """
        SELECT NVL(VALUE_1, 'N')
        FROM SM_FUNCTION_CONTROL, SM_SITE_PARAM
        WHERE SM_FUNCTION_CONTROL.SITE_ID = SM_SITE_PARAM.CUSTOMER_ID
          AND MODULE_ID = 'RL'
          AND FUNCTIONALITY_ID = 'RL_COMPUTE_VALIDATE'
    """, nativeQuery = true)
    String getComputeValidate();
}