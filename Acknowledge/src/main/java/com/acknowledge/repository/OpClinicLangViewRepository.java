package com.acknowledge.repository;

import com.acknowledge.model.OpClinicLangView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OpClinicLangViewRepository extends JpaRepository<OpClinicLangView, String> {
    @Query(value = "SELECT LONG_DESC FROM OP_CLINIC_LANG_VW " +
            "WHERE FACILITY_ID = :facilityId " +
            "AND CLINIC_CODE = :sourceCode " +
            "AND LANGUAGE_ID = :languageId",
            nativeQuery = true)
    String findClinicDescription(@Param("facilityId") String facilityId,
                                 @Param("sourceCode") String sourceCode,
                                 @Param("languageId") String languageId);
}
