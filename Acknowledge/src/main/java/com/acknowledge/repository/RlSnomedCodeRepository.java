package com.acknowledge.repository;

import com.acknowledge.model.RlSnomedCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * The interface Rl snomed code repository.
 */
public interface RlSnomedCodeRepository extends JpaRepository<RlSnomedCode, String> {

    /**
     * Gets snomed marker code.
     *
     * @param snomedCode the snomed code
     * @return the snomed marker code
     */
    @Query(value = " SELECT C.snomed_marker_code " +
            "    FROM   rl_snomed_code C " +
            "    WHERE  C.snomed_code = :snomedCode", nativeQuery = true)
    String getSnomedMarkerCode(@Param("snomedCode")String snomedCode);
}