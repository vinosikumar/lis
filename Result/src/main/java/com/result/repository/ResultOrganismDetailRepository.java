package com.result.repository;

import com.result.dto.DeltaReviewOrganism;
import com.result.dto.ResultOrganismDetailDTO;
import com.result.model.ResultOrganismDetail;
import com.result.model.compositekeys.ResultOrganismDetailId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResultOrganismDetailRepository extends JpaRepository<ResultOrganismDetail, ResultOrganismDetailId> {
	@Query(value = """
			    SELECT COUNT(1)
			    FROM RL_RESULT_ORGANISM_DTL A, RL_REQUEST_DETAIL B
			    WHERE A.patient_id  = :patientId
			    AND A.specimen_no = :specimenNo
			    AND A.operating_facility_id = :facilityId
			    AND A.patient_id = B.patient_id
			    AND A.specimen_no = B.specimen_no
			    AND A.group_test_code = B.test_code
			    AND B.patient_id = :patientId
			    AND B.specimen_no = :specimenNo
			    AND B.operating_facility_id = :facilityId
			    AND NVL(B.result_status, 'O') IN ('R', 'P')
			""", nativeQuery = true)
	int getInfectionCount(@Param("patientId") String patientId, @Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId);
	
    @Query(value = """
            SELECT A.group_test_code AS groupTestCode, A.test_code AS testCode,
                   A.specimen_no AS specimenNo, A.patient_id AS patientId, 
                   A.antibiotic_code AS antibioticCode, A.sensitivity_ind AS sensitivityInd
            FROM RL_RESULT_ORGANISM_DTL A
            JOIN RL_REQUEST_DETAIL B
            ON A.patient_id = B.patient_id
            AND A.specimen_no = B.specimen_no
            AND A.group_test_code = B.test_code
            AND A.operating_facility_id = B.operating_facility_id
            WHERE A.patient_id = :patientId
            AND A.specimen_no = :specimenNo
            AND A.operating_facility_id = :facilityId
            AND A.organism_code = :organismCode
            AND A.antibiotic_code = COALESCE(:antibioticCode, A.antibiotic_code, '`')
            AND A.sensitivity_ind = COALESCE(:sensitivityInd, A.sensitivity_ind, '`')
            AND COALESCE(B.result_status, 'O') IN ('R', 'P')
            """, nativeQuery = true)
	List<ResultOrganismDetailDTO> getResultOrganismDetails(@Param("patientId") String patientId,
			@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId,
			@Param("organismCode") String organismCode, @Param("antibioticCode") String antibioticCode,
			@Param("sensitivityInd") String sensitivityInd);

	@Query("SELECT COUNT(r) FROM ResultOrganismDetail r " +
			"WHERE r.id.patientId = :patientId " +
			"AND r.id.specimenNo = :specimenNo " +
			"AND r.id.operatingFacilityId = :facilityId " +
			"AND r.id.groupTestCode = :groupTestCode " +
			"AND r.id.testCode = :testCode")
	int countByCriteria(@Param("patientId") String patientId,
						@Param("specimenNo") String specimenNo,
						@Param("facilityId") String facilityId,
						@Param("groupTestCode") String groupTestCode,
						@Param("testCode") String testCode);

	@Query("SELECT r.id.organismCode AS organismCode, " +
			"r.id.antibioticCode AS antibioticCode, " +
			"r.sensitivityInd AS sensitivityInd, " +
			"r.id.groupTestCode AS groupTestCode, " +
			"r.id.testCode AS testCode " +
			"FROM ResultOrganismDetail r " +
			"WHERE r.id.patientId = :patientId " +
			"AND r.id.specimenNo = :specimenNo " +
			"AND r.id.operatingFacilityId = :facilityId " +
			"AND r.id.groupTestCode = :groupTestCode " +
			"AND r.id.testCode = :testCode")
	List<DeltaReviewOrganism> findByCriteria(
			@Param("patientId") String patientId,
			@Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId,
			@Param("groupTestCode") String groupTestCode,
			@Param("testCode") String testCode);
}