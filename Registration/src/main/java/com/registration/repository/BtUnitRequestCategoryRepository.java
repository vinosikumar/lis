package com.registration.repository;

import com.registration.model.BtUnitRequestCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BtUnitRequestCategoryRepository extends JpaRepository<BtUnitRequestCategory, Long> {

    @Query("SELECT COUNT(b) FROM BtUnitRequestCategory b WHERE b.specimenNo = :specimenNo " +
            "AND b.operatingFacilityId = :operatingFacilityId AND b.categoryCode = :categoryCode")
    long countBySpecimenNoAndFacilityIdAndCategoryCode(
            @Param("specimenNo") String specimenNo,
            @Param("operatingFacilityId") String operatingFacilityId,
            @Param("categoryCode") String categoryCode);

    @Query("SELECT COUNT(b) FROM BtUnitRequestCategory b WHERE b.specimenNo = :specimenNo " +
            "AND b.operatingFacilityId = :operatingFacilityId AND b.categoryCode = :categoryCode " +
            "AND b.productCode = :productCode")
    long countBySpecimenNoAndFacilityIdAndCategoryCodeAndProductCode(
            @Param("specimenNo") String specimenNo,
            @Param("operatingFacilityId") String operatingFacilityId,
            @Param("categoryCode") String categoryCode,
            @Param("productCode") String productCode);

}
