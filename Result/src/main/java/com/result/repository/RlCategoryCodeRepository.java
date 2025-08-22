package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.model.RlCategoryCode;
import com.result.model.compositekeys.RlCategoryCodeId;
@Repository
public interface RlCategoryCodeRepository extends JpaRepository<RlCategoryCode, RlCategoryCodeId> {
    /**
     * Find the status of a category code, returning a default value if status is null
     * 
     * @param facilityId the operating facility ID
     * @param categoryCode the category code
     * @param sectionCode the section code
     * @return the status if not null, otherwise '!'
     */
    @Query("SELECT COALESCE(r.status, '!') FROM RlCategoryCode r " +
           "WHERE r.id.operatingFacilityId = :facilityId " +
           "AND r.id.categoryCode = :categoryCode " +
           "AND r.id.sectionCode = :sectionCode")
    String findStatusByFacilityAndCategoryAndSection(
            @Param("facilityId") String facilityId,
            @Param("categoryCode") String categoryCode,
            @Param("sectionCode") String sectionCode);
}
