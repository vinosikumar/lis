package com.registration.repository;

import com.registration.model.SpecimensForVerify;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface SpecimensForVerifyRepository extends JpaRepository<SpecimensForVerify, Long> {
  @Query(
      "SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END FROM SpecimensForVerify s WHERE s.specimenNo = :specimenNo")
  boolean existsBySpecimenNo(@Param("specimenNo") Long specimenNo);
 
  boolean existsByOperatingFacilityIdAndSectionCodeAndSpecimenNo(
		    String operatingFacilityId, String sectionCode, Long specimenNo
		);

    @Transactional
    @Modifying
    @Query(value = "UPDATE RL_SPECIMENS_FOR_VERIFY SET ADDED_BY_ID = :userId WHERE SPECIMEN_NO = :specimenNo", nativeQuery = true)
    void updateFields(@Param("userId") String userId,
                      @Param("specimenNo") Long specimenNo);

}
