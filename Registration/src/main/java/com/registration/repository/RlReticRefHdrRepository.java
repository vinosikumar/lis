package com.registration.repository;

import com.registration.model.RlReticRefHdr;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RlReticRefHdrRepository extends JpaRepository<RlReticRefHdr, String> {

    @Query("SELECT 'T' FROM RlReticRefHdr r WHERE r.reticTestCode = :testCode")
    Optional<String> findRetiRequestByTestCode(@Param("testCode") String testCode);

    @Query("SELECT 'T' FROM RlReticRefHdr r WHERE r.reticTestCode IN :testCodes")
    Optional<String> findRetiRequestByGroupTestCodes(@Param("testCodes") List<String> testCodes);
}