package com.acknowledge.repository;

import com.acknowledge.model.RlResultSnomed;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * The interface Rl result snomed repository.
 */
public interface RlResultSnomedRepository extends JpaRepository<RlResultSnomed, Long> {

    /**
     * Find snomed code by patient id and specimen no and facility id and group test code and test code list.
     *
     * @param patientId      the patient id
     * @param specimenNumber the specimen number
     * @param facilityId     the facility id
     * @param groupTestCode  the group test code
     * @param testCode       the test code
     * @return the list
     */
    @Query(value = " SELECT A.snomed_code, A.snomed_code_2, NVL(A.serial_no, 0) serial_no " +
            "         FROM   rl_result_snomed A " +
            "         WHERE  A.patient_id = :patientId " +
            "         AND    A.specimen_no = :specimenNumber " +
            "         AND    A.operating_facility_id = :facilityId " +
            "         AND    A.group_test_code = :groupTestCode " +
            "         AND    A.test_code = :testCode", nativeQuery = true)
    List<RlResultSnomed> findSnomedCodeByPatientIdAndSpecimenNoAndFacilityIdAndGroupTestCodeAndTestCode(@Param("patientId") String patientId,
                                                                                                       @Param("specimenNumber") String specimenNumber,
                                                                                                       @Param("facilityId") String facilityId,
                                                                                                       @Param("groupTestCode") String groupTestCode,
                                                                                                       @Param("testCode") String testCode);
}