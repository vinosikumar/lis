package com.registration.repository;

import com.registration.model.BtCategoryMast;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BtCategoryMastRepository extends JpaRepository<BtCategoryMast, String> {

    @Query("SELECT COUNT(b) FROM BtCategoryMast b WHERE b.categoryCode = :categoryCode " +
            "AND (b.status IS NULL OR b.status != :status)")
    long countByCategoryCodeAndStatusNot(
            @Param("categoryCode") String categoryCode,
            @Param("status") String status);

}
