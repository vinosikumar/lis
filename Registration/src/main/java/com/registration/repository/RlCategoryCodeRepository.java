package com.registration.repository;

import com.registration.model.RlCategoryCode;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RlCategoryCodeRepository extends JpaRepository<RlCategoryCode, String> {

    @Query(value = "SELECT 'x' " +
            "FROM RL_CATEGORY_CODE " +
            "WHERE OPERATING_FACILITY_ID = :facilityId " +
            "AND category_code = :categoryCode " +
            "AND section_code = :sectionCode " +
            "FOR UPDATE OF next_category_number NOWAIT",
            nativeQuery = true)
    String lockCategoryCode(@Param("facilityId") String facilityId,
                            @Param("categoryCode") String categoryCode,
                            @Param("sectionCode") String sectionCode);

    @Modifying
    @Transactional
    @Query(value = "UPDATE RL_CATEGORY_CODE " +
            "SET next_category_number = :nextCategoryNumber " +
            "WHERE OPERATING_FACILITY_ID = :facilityId " +
            "AND category_code = :categoryCode " +
            "AND section_code = :sectionCode",
            nativeQuery = true)
    int updateNextCategoryNumber(@Param("nextCategoryNumber") Long nextCategoryNumber,
                                 @Param("facilityId") String facilityId,
                                 @Param("categoryCode") String categoryCode,
                                 @Param("sectionCode") String sectionCode);
}
