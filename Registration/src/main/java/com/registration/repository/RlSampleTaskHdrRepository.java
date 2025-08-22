package com.registration.repository;

import com.registration.model.RlSampleTaskHdr;
import com.registration.model.compositekeys.RlSampleTaskHdrId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for handling sample task header operations.
 */
@Repository
public interface RlSampleTaskHdrRepository extends JpaRepository<RlSampleTaskHdr, RlSampleTaskHdrId> {

	// @Query("SELECT COALESCE(MAX(r.groupTaskSeqNo), 0) + 1 FROM RlSampleTaskHdr r WHERE r.specimenNo = :specimenNo AND r.operatingFacilityId = :facilityId AND r.sampleId = :sampleId")
	// int getNextGroupTaskSeqNo(@Param("specimenNo") String specimenNo, @Param("facilityId") String facilityId,
	// 						  @Param("sampleId") String sampleId);

	/**
	 * Finds the maximum group task sequence number for a given sample.
	 *
	 * @param specimenNo the specimen number
	 * @param facilityId the facility ID
	 * @param sampleId   the sample ID
	 * @return the maximum group task sequence number
	 */
	@Query("SELECT MAX(h.groupTaskSeqNo) FROM RlSampleTaskHdr h " + "WHERE h.specimenNo = :specimenNo "
			+ "AND h.operatingFacilityId = :facilityId " + "AND h.sampleId = :sampleId")
	Integer findMaxGroupTaskSeqNoBySampleId(@Param("specimenNo") String specimenNo,
											@Param("facilityId") String facilityId, @Param("sampleId") String sampleId);

    @Query("SELECT COALESCE(MAX(r.groupTaskSeqNo), 0) + 1 FROM RlSampleTaskHdr r WHERE r.specimenNo = :specimenNo AND r.operatingFacilityId = :facilityId AND r.sampleId = :sampleId")
    int getNextGroupTaskSeqNo(@Param("specimenNo") String specimenNo,
                              @Param("facilityId") String facilityId,
                              @Param("sampleId") String sampleId);
}
