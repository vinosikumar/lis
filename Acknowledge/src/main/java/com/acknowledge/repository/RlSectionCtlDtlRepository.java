package com.acknowledge.repository;

import com.acknowledge.model.RlSectionCtlDtl;
import com.acknowledge.model.compositekeys.RlSectionCtlDtlId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Map;

public interface RlSectionCtlDtlRepository extends JpaRepository<RlSectionCtlDtl, RlSectionCtlDtlId> {

    @Query(value = "SELECT " +
            "specimen_prefix AS specimenPrefix, " +
            "NVL(label_gen_direct_regn_yn, 'N') AS labelGenDirectRegnYn " +
            "FROM RL_SECTION_CTL_DTL " +
            "WHERE operating_facility_id = :facilityId " +
            "AND section_code = :sectionCode",
            nativeQuery = true)
    Map<String, Object> findSpecimenPrefixAndLabelGenYn(@Param("facilityId") String facilityId,
                                                        @Param("sectionCode") String sectionCode);



}
