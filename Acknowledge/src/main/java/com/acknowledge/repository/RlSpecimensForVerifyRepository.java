package com.acknowledge.repository;

import com.acknowledge.model.RlSpecimensForVerify;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RlSpecimensForVerifyRepository extends JpaRepository<RlSpecimensForVerify, Long> {

    @Modifying
    @Transactional
    @Query("DELETE FROM RlSpecimensForVerify r WHERE r.specimenNo = :specimenNo")
    void deleteBySpecimenNo(@Param("specimenNo") Long specimenNo);

	@Query("select a.specimenNo from RlSpecimensForVerify a where a.operatingFacilityId=:facilityId and a.sectionCode=:sectionCode ")
	String getSpecimenNoByFacIdAndSecCode(@Param("facilityId") String facilityId, @Param("sectionCode") String sectionCode);
    @Query("SELECT COUNT(r) FROM RlSpecimensForVerify r " +
            "WHERE r.operatingFacilityId = :facilityId " +
            "AND r.sectionCode = :sectionCode")
    Long countByFacilityAndSection(@Param("facilityId") String facilityId,
                                  @Param("sectionCode") String sectionCode);

    @Query("SELECT COUNT(r) FROM RlSpecimensForVerify r WHERE r.operatingFacilityId = :facilityId AND r.sectionCode = :sectionCode")
    Long countByFacilityIdAndSectionCode(@Param("facilityId") String facilityId, @Param("sectionCode") String sectionCode);

}
