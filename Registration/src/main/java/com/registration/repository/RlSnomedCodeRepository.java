package com.registration.repository;

import com.registration.model.RlSnomedCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RlSnomedCodeRepository extends JpaRepository<RlSnomedCode, String> {

    @Query("SELECT c.snomedMarkerCode FROM RlSnomedCode c WHERE c.snomedCode = :snomedCode")
    String findSnomedMarkerCodeBySnomedCode(@Param("snomedCode") String snomedCode);


}
