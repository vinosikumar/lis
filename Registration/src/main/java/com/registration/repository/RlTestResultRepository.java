package com.registration.repository;

import com.registration.model.compositekeys.RlTestResultId;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.registration.model.RlTestResult;

import java.util.List;
import java.util.Optional;


@Repository
public interface RlTestResultRepository extends CrudRepository<RlTestResult, RlTestResultId> {

    @Query("SELECT r.numericResult FROM RlTestResult r " +
            "WHERE r.id.patientId = :patientId AND " +
            "r.id.specimenNo = :specimenNo AND " +
            "r.id.operatingFacilityId = :facilityId AND " +
            "r.id.groupTestCode = :testCode AND " +
            "r.id.testCode = :testCode")
    String findNumericResult(@Param("patientId") String patientId,
                                 @Param("specimenNo") String specimenNo,
                                 @Param("facilityId") String facilityId,
                                 @Param("testCode") String testCode);


    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM RlTestResult r " +
            "WHERE r.id.specimenNo = :specimenNo " +
            "AND (r.id.groupTestCode = :groupTestCode OR r.id.testCode = :testCode)")
    boolean existsBySpecimenNoAndGroupOrTest(@Param("specimenNo") String specimenNo,
                                             @Param("groupTestCode") String groupTestCode,
                                             @Param("testCode") String testCode);

}