package com.registration.repository;

import com.registration.model.BdUnitTestDtl;
import com.registration.model.compositekeys.BdUnitTestDtlId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BdUnitTestDtlRepository extends JpaRepository<BdUnitTestDtl, BdUnitTestDtlId> {
    
    /**
     * Checks if a blood donor test is already ordered for a specific unit/product
     * 
     * @param unitNo The blood unit number
     * @param productCode The blood product code
     * @param testCode The test code to check
     * @return Count of matching tests
     */
    @Query("SELECT COUNT(b) FROM BdUnitTestDtl b " +
           "WHERE b.id.unitNo = :unitNo " +
           "AND b.id.productCode = :productCode " +
           "AND b.id.testCode = :testCode " +
           "AND COALESCE(b.cancelledYn, 'N') != 'Y'")
    int countOrderedTests(@Param("unitNo") String unitNo, 
                          @Param("productCode") String productCode, 
                          @Param("testCode") String testCode);

}