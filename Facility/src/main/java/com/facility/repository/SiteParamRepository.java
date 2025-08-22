package com.facility.repository;

import com.facility.model.SiteParam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

/**
 * Repository interface for accessing the SM_SITE_PARAM data in the database.
 * <p>
 * This interface extends JpaRepository, allowing for CRUD operations on the SM_SITE_PARAM table.
 * </p>
 */
public interface SiteParamRepository extends JpaRepository<SiteParam, String> {

    /**
     * Find a SiteParam by its siteId.
     *
     * @param siteId the unique identifier for the site
     * @return an Optional containing the SiteParam if found, otherwise empty
     */
    Optional<SiteParam> findBySiteId(String siteId);

    @Query(value = "SELECT COUNT (*) " +
            "     FROM SM_SITE_PARAM A, SM_FUNCTION_CONTROL B " +
            "    WHERE A.CUSTOMER_ID = B.SITE_ID " +
            "      AND B.MODULE_ID = 'RL' " +
            "      AND B.FUNCTIONALITY_ID = 'RL_AGE_SEX_RANGE_FACI' ", nativeQuery = true)
    Integer getNewAgeSexRangeFun();

    @Query(value = " SELECT NVL(VALUE_2,'N')   " +
            "          FROM SM_FUNCTION_CONTROL,SM_SITE_PARAM " +
            "            WHERE SM_FUNCTION_CONTROL.SITE_ID=SM_SITE_PARAM.CUSTOMER_ID " +
            "            AND MODULE_ID='RL' " +
            "            AND FUNCTIONALITY_ID='RL_TEST_CODES_CRITICAL' ", nativeQuery = true)
    String getCriticalValueCheck();

}

