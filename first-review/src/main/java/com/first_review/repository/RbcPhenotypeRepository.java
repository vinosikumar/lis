package com.first_review.repository;

import com.emlis.common.model.RbcPhenotype;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RbcPhenotypeRepository extends JpaRepository<RbcPhenotype, String> {
    @Query("SELECT COUNT(b) FROM RbcPhenotype b WHERE b.rbcPhenotypeCode = :rbcPhenotypeCode")
    long countByRbcPhenotypeCode(@Param("rbcPhenotypeCode") String rbcPhenotypeCode);
}
