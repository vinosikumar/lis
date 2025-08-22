package com.registration.repository;

import com.registration.model.BtProductMast;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BtProductMastRepository extends JpaRepository<BtProductMast, String> {

    @Query("SELECT p FROM BtProductMast p WHERE p.productCode = :productCode")
    Optional<BtProductMast> findByProductCode(@Param("productCode") String productCode);

    @Query("SELECT p.bypassBldConfYn FROM BtProductMast p WHERE p.productCode = :productCode")
    Optional<String> findBypassBldConfYnByProductCode(@Param("productCode") String productCode);

}
