package com.registration.repository;

import com.registration.model.RlSpecimenTypeForTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RlSpecimenTypeForTestRepository extends JpaRepository<RlSpecimenTypeForTest, Long> {

    @Query("SELECT s.specimenTypeCode FROM RlSpecimenTypeForTest s WHERE s.testCode = :testCode AND ROWNUM < 2")
    String findFirstSpecimenTypeCodeByTestCode(@Param("testCode") String testCode);
} 