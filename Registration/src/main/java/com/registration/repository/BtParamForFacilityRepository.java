package com.registration.repository;

import com.registration.model.BtParamForFacility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BtParamForFacilityRepository extends JpaRepository<BtParamForFacility, Long> {

    @Query("SELECT b.blInterfaceYn FROM BtParamForFacility b WHERE b.operatingFacilityId = :facilityId")
    String findBlInterfaceYnByFacilityId(@Param("facilityId") String facilityId);

}
