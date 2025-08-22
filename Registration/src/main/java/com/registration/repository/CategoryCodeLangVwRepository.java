package com.registration.repository;

import com.registration.dto.CategoryCodeInfoDTO;
import com.registration.model.CategoryCodeLangVw;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryCodeLangVwRepository extends JpaRepository<CategoryCodeLangVw, String> {

//    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT new com.registration.dto.CategoryCodeInfoDTO( " +
            "c.nextCategoryNumber, " +
            "COALESCE(c.defCategoryNumber, 1), " +
            "c.resetNumInterval) " +
            "FROM CategoryCodeLangVw c " +
            "WHERE c.operatingFacilityId = :facilityId " +
            "AND c.languageId = :languageId " +
            "AND c.categoryCode = :categoryCode " +
            "AND c.sectionCode = :sectionCode")
    CategoryCodeInfoDTO findCategoryCodeInfoForUpdate(@Param("facilityId") String facilityId,
                                                      @Param("languageId") String languageId,
                                                      @Param("categoryCode") String categoryCode,
                                                      @Param("sectionCode") String sectionCode);

    @Query("SELECT COUNT(rh) " +
            "FROM RequestHeader rh, CategoryCodeLangVw cl " +
            "WHERE rh.categoryCode = :categoryCode " +
            "AND cl.categoryCode = rh.categoryCode " +
            "AND cl.resetNumInterval = :resetNumInterval " +
            "AND (" +
            "     (cl.resetNumInterval = 'DD' AND rh.categoryYear = :todayMMYY AND SUBSTRING(rh.categoryNumber, 1, 2) = :todayDD) " +
            "  OR (cl.resetNumInterval = 'MM' AND rh.categoryYear = :todayMMYY) " +
            "  OR (cl.resetNumInterval = 'YY' AND rh.categoryYear = :todayYY) " +
            ")")
    Long countCategoryRequests(@Param("categoryCode") String categoryCode,
                               @Param("resetNumInterval") String resetNumInterval,
                               @Param("todayMMYY") String todayMMYY,
                               @Param("todayYY") String todayYY,
                               @Param("todayDD") String todayDD);


}