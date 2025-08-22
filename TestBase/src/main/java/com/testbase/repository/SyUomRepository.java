package com.testbase.repository;

import com.testbase.model.SyUom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SyUomRepository extends JpaRepository<SyUom, String> {

    SyUom findByUomCode(String uomCode);

    @Query(value = "SELECT SHORT_DESC FROM SY_UOM WHERE UOM_CODE = :uomCode", nativeQuery = true)
    String findShortDescByUomCode(@Param("uomCode") String uomCode);
}
