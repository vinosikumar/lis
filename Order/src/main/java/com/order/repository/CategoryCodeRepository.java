package com.order.repository;

import com.order.model.CategoryCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * The interface Category code repository.
 */
@Repository
public interface CategoryCodeRepository extends JpaRepository<CategoryCode, String> {

    /**
     * Find reset num interval string.
     *
     * @param categoryCode        the category code
     * @param sectionCode         the section code
     * @param operatingFacilityId the operating facility id
     * @return the string
     */
    @Query("SELECT rcc.resetNumInterval FROM CategoryCode rcc WHERE rcc.categoryCode = :categoryCode AND rcc.sectionCode = :sectionCode AND rcc.operatingFacilityId = :operatingFacilityId")
    String findResetNumInterval(@Param("categoryCode") String categoryCode,
                                @Param("sectionCode") String sectionCode,
                                @Param("operatingFacilityId") String operatingFacilityId);
}