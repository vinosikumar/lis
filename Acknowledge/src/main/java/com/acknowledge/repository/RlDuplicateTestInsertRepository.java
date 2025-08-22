package com.acknowledge.repository;

import com.acknowledge.model.RlDuplicateTestInsert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * The interface Rl duplicate test insert repository.
 */
public interface RlDuplicateTestInsertRepository extends JpaRepository<RlDuplicateTestInsert, Long> {

    /**
     * Count duplicate tests long.
     *
     * @param groupTestCode the group test code
     * @param specimenNo    the specimen no
     * @param testCode      the test code
     * @param patientId     the patient id
     * @param facilityId    the facility id
     * @return the long
     */
    @Query(value ="SELECT COUNT(*)  " +
            "                                        FROM RL_DUP_TEST_INSERT " +
            "                                        WHERE GROUP_TEST_CODE= :groupTestCode " +
            "                                        AND SPECIMEN_NO=:specimenNo " +
            "                                        AND TEST_CODE= :testCode " +
            "                                        AND PATIENT_ID= :patientId " +
            "                                        AND OPERATING_FACILITY_ID= :facilityId", nativeQuery = true )

    Long countDuplicateTests(@Param("groupTestCode") String groupTestCode,
                             @Param("specimenNo") String specimenNo,
                             @Param("testCode") String testCode,
                             @Param("patientId") String patientId,
                             @Param("facilityId") String facilityId);
}