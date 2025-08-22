package com.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.order.model.SyAccEntity;

import java.util.Map;

@Repository
public interface OperationalModulesRepository extends JpaRepository<SyAccEntity, Long> {

    @Procedure(procedureName = "GET_OPERATIONAL_MODULES")
    String getOperationalModulesProcedure(@Param("P_facility_id") String facilityId);

    @Query(value = """
        SELECT 
            ACC_ENTITY_ID AS entityId, 
            ACC_ENTITY_NAME AS entityName, 
            TEL_NUM AS telephoneNumber, 
            FAX_NUM AS faxNumber
        FROM SY_ACC_ENTITY_LANG_VW
        WHERE ACC_ENTITY_ID = :facilityId
        AND LANGUAGE_ID = :languageId
        """, nativeQuery = true)
    Map<String, String> getEntityDetails(@Param("facilityId") String facilityId,
                                         @Param("languageId") String languageId);
}