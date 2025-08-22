package com.patient.repository;

import com.patient.model.SmFunctionControl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SmFunctionControlRepository extends JpaRepository<SmFunctionControl, String> {
    @Query(value = """
            SELECT NVL(VALUE_1, 'N')
            FROM SM_FUNCTION_CONTROL smfc, SM_SITE_PARAM ssp
            WHERE smfc.SITE_ID = ssp.CUSTOMER_ID
              AND smfc.MODULE_ID = 'RL'
              AND smfc.FUNCTIONALITY_ID = 'RL_SCE_SPEC_EXT_ENABLE'
        """, nativeQuery = true)
    String findSourceExt();
}
