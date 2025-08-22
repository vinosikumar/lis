package com.acknowledge.repository;

import com.acknowledge.model.RlResultText;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * The interface Rl result text repository.
 */
public interface RlResultTextRepository extends JpaRepository<RlResultText, Long> {

    /**
     * Gets c specimen result cursor.
     *
     * @param patientId     the patient id
     * @param specimenNo    the specimen no
     * @param facilityId    the facility id
     * @param groupTestCode the group test code
     * @param testCode      the test code
     * @return the c specimen result cursor
     */
    @Query(value = " SELECT A.* " +
            "         FROM   rl_result_text A " +
            "         WHERE  A.patient_id = :patientId " +
            "         AND    A.specimen_no = :specimenNo " +
            "         AND    A.operating_facility_id = :facilityId " +
            "         AND    A.group_test_code = :groupTestCode " +
            "         AND    A.test_code = :testCode ", nativeQuery = true)
    List<RlResultText> getCSpecimenResultCursor(@Param("patientId") String patientId,
                                            @Param("specimenNo") String specimenNo,
                                            @Param("facilityId") String facilityId,
                                            @Param("groupTestCode") String groupTestCode,
                                            @Param("testCode") String testCode);
}