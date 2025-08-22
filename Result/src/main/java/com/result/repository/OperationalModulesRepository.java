package com.result.repository;

import com.result.model.SyAccEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OperationalModulesRepository extends JpaRepository<SyAccEntity, Long> {

    @Procedure(procedureName = "GET_OPERATIONAL_MODULES")
    String getOperationalModulesProcedure(@Param("P_facility_id") String facilityId);
}