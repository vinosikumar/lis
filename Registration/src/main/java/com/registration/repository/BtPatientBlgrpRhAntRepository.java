package com.registration.repository;

import com.registration.model.BtPatientBlgrpRhAnt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BtPatientBlgrpRhAntRepository extends JpaRepository<BtPatientBlgrpRhAnt, String> {

    @Query("SELECT b FROM BtPatientBlgrpRhAnt b WHERE b.patientId = :patientId")
    Optional<BtPatientBlgrpRhAnt> findBloodGroupAndRhesusByPatientId(@Param("patientId") String patientId);

}
