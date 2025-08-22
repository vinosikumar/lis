package com.acknowledge.repository;

import com.acknowledge.model.RlParam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Map;

/**
 * The interface Rl param repository.
 */
public interface RlParamRepository extends JpaRepository<RlParam, String> {

    /**
     * Gets nd hmc yn value.
     *
     * @return the nd hmc yn value
     */
    @Query(value = " SELECT NVL(HMC_YN,'N') FROM RL_PARAM", nativeQuery = true)
    String getNdHmcYNValue();

    @Query(value = "SELECT NVL(label_print_foregnd_yn, 'N') FROM RL_PARAM_FOR_FACILITY WHERE operating_facility_id = :facilityId", nativeQuery = true)
    String getLabelPrintForegroundYn(@Param("facilityId") String facilityId);

    @Query(value = "SELECT XMATCH_TEST_CODE, NVL(HMC_YN,'N') as hmc_yn, " +
            "NVL(SPECNO_UNIQUE_IN_ENTPR_YN,'N') as specno_unique_in_entpr_yn " +
            "FROM RL_PARAM", nativeQuery = true)
    Map<String, Object> findXmTestCodeAndFlags();


}