package com.acknowledge.repository;

import com.acknowledge.model.RlTestResult;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

/**
 * The interface Rl test result repository.
 */
public interface RlTestResultRepository extends JpaRepository<RlTestResult, Long> {

    /**
     * Update proc code.
     *
     * @param pTermSetId   the p term set id
     * @param pTermCode    the p term code
     * @param bnSpecimenNo the bn specimen no
     * @param bvFacilityId the bv facility id
     * @param bvTestCode   the bv test code
     */
    @Modifying
    @Transactional
    @Query(value = "UPDATE rl_test_result " +
            "SET Proc_code_scheme = :pTermSetId, " +
            "    Proc_code_resulted = :pTermCode " +
            "WHERE Specimen_no = :bnSpecimenNo " +
            "AND operating_facility_id = :bvFacilityId " +
            "AND Test_code = :bvTestCode " +
            "AND Proc_code_scheme IS NULL " +
            "AND Proc_code_resulted IS NULL", nativeQuery = true)
    void updateProcCode(@Param("pTermSetId") String pTermSetId,
                        @Param("pTermCode") String pTermCode,
                        @Param("bnSpecimenNo") String bnSpecimenNo,
                        @Param("bvFacilityId") String bvFacilityId,
                        @Param("bvTestCode") String bvTestCode);


}