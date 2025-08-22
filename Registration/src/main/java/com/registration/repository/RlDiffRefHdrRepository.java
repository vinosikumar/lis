package com.registration.repository;

import com.registration.model.RlDiffRefHdr;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RlDiffRefHdrRepository extends JpaRepository<RlDiffRefHdr, String> {

    @Query("SELECT r FROM RlDiffRefHdr r WHERE r.diffTestCode = :testCode")
    Optional<RlDiffRefHdr> findByDiffTestCode(@Param("testCode") String testCode);

}