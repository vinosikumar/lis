package com.registration.repository;

import com.registration.model.RlOnlineInstrument;
import com.registration.model.compositekeys.RlOnlineInstrumentId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RlOnlineInstrumentRepository extends JpaRepository<RlOnlineInstrument, RlOnlineInstrumentId> {

    @Query("SELECT r.id.instrumentCode FROM RlOnlineInstrument r WHERE r.id.operatingFacilityId = :facilityId AND r.procedureName IN ('RLR_BACTALERT_1')")
    List<String> findInstrumentCodesByFacilityId(@Param("facilityId") String facilityId);

    @Query("SELECT i.id.instrumentCode FROM RlOnlineInstrument i " +
            "WHERE i.id.operatingFacilityId = :facilityId " +
            "AND i.procedureName IN ('RLR_BACTALERT_1')")
    List<String> findInstrumentCodesForBactalert(@Param("facilityId") String facilityId);

}
