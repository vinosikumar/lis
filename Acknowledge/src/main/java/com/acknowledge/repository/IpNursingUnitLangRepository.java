package com.acknowledge.repository;

import com.acknowledge.model.IpNursingUnitLang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IpNursingUnitLangRepository extends JpaRepository<IpNursingUnitLang, String> {
    @Query(value = "SELECT LONG_DESC FROM IP_NURSING_UNIT_LANG_VW " +
            "WHERE FACILITY_ID = :facilityId " +
            "AND NURSING_UNIT_CODE = :sourceCode " +
            "AND LANGUAGE_ID = :languageId",
            nativeQuery = true)
    String findWardDescription(@Param("facilityId") String facilityId,
                               @Param("sourceCode") String sourceCode,
                               @Param("languageId") String languageId);
}
