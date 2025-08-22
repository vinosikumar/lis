package com.order.repository;

import com.order.model.SiteParam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SiteParamRepository extends JpaRepository<SiteParam, String> {

    @Query(value = "SELECT COALESCE(sfc.VALUE1, 'N') " +
            "FROM SM_FUNCTION_CONTROL sfc, SM_SITE_PARAM ssp " +
            "WHERE sfc.SITE_ID = ssp.CUSTOMER_ID " +
            "AND sfc.MODULE_ID = 'RL' " +
            "AND sfc.FUNCTIONALITY_ID = 'RL_HAAD_COLOR'",
            nativeQuery = true)
    String findHaadColor();
}
