package com.registration.repository;

import com.registration.model.SampleTaskHdr;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repository interface for {@link SampleTaskHdr} entity.
 * Provides database operations for the RL_SAMPLE_TASK_HDR table.
 * Used by the insert_sample_task_hdr procedure implementation.
 */
@Repository
public interface SampleTaskHdrRepository extends JpaRepository<SampleTaskHdr, Long> {
    
    /**
     * Find all sample task headers by specimen number.
     * 
     * @param specimenNo the specimen number
     * @return list of matching SampleTaskHdr entities
     */
    List<SampleTaskHdr> findBySpecimenNo(Long specimenNo);
    
    /**
     * Find all sample task headers by sample ID.
     * 
     * @param sampleId the sample ID
     * @return list of matching SampleTaskHdr entities
     */
    List<SampleTaskHdr> findBySampleId(String sampleId);
    
    /**
     * Find all sample task headers by specimen number and sample ID.
     * 
     * @param specimenNo the specimen number
     * @param sampleId the sample ID
     * @return list of matching SampleTaskHdr entities
     */
    List<SampleTaskHdr> findBySpecimenNoAndSampleId(Long specimenNo, String sampleId);
    
    /**
     * Find all sample task headers by specimen number, sample ID, and task code.
     * 
     * @param specimenNo the specimen number
     * @param sampleId the sample ID
     * @param groupTaskCode the group task code
     * @return list of matching SampleTaskHdr entities
     */
    List<SampleTaskHdr> findBySpecimenNoAndSampleIdAndGroupTaskCode(
            Long specimenNo, String sampleId, String groupTaskCode);
    
    /**
     * Find all sample task headers by specimen number, sample ID, task code, and block sequence number.
     * 
     * @param specimenNo the specimen number
     * @param sampleId the sample ID
     * @param groupTaskCode the group task code
     * @param blockSeqNo the block sequence number
     * @return list of matching SampleTaskHdr entities
     */
    List<SampleTaskHdr> findBySpecimenNoAndSampleIdAndGroupTaskCodeAndBlockSeqNo(
            Long specimenNo, String sampleId, String groupTaskCode, Integer blockSeqNo);
    
    /**
     * Find all non-deleted sample task headers for a specimen.
     * 
     * @param specimenNo the specimen number
     * @return list of matching SampleTaskHdr entities
     */
    @Query("SELECT sth FROM SampleTaskHdr sth WHERE sth.specimenNo = :specimenNo AND (sth.deletedYn IS NULL OR sth.deletedYn <> 'Y')")
    List<SampleTaskHdr> findActiveBySpecimenNo(@Param("specimenNo") Long specimenNo);
    
    /**
     * Find the maximum group task sequence number for a given sample ID.
     * Used by the gen_task_seqno procedure implementation.
     * 
     * @param sampleId the sample ID
     * @return the maximum group task sequence number or 0 if none found
     */
//    @Query("SELECT COALESCE(MAX(sth.groupTaskSeqNo), 0) FROM SampleTaskHdr sth WHERE sth.sampleId = :sampleId")
//    Integer findMaxGroupTaskSeqNoBySampleId(@Param("sampleId") String sampleId);
	@Query("SELECT COALESCE(MAX(sth.groupTaskSeqNo), 0) + 1 " + "FROM SampleTaskHdr sth "
			+ "WHERE sth.specimenNo = :specimenNo " + "AND sth.operatingFacilityId = :facilityId "
			+ "AND sth.sampleId = :sampleId")
	Integer findMaxGroupTaskSeqNoBySampleId(@Param("specimenNo") String specimenNo,
			@Param("facilityId") String facilityId, @Param("sampleId") String sampleId);
} 