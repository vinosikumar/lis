package com.acknowledge.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.acknowledge.model.SectionCode;


@Repository
public interface SectionCodeRepository extends JpaRepository<SectionCode, String> {

  /**
   * Retrieves the section code for a given specimen prefix.
   * The query searches for a matching section code based on the provided specimen prefix.
   *
   * @param specimenPrefix the specimen prefix to filter records by.
   * @return the section code corresponding to the given specimen prefix.
   */
  @Query("SELECT sectionCode FROM SectionCode s WHERE s.specimenPrefix = :specimenPrefix")
  String getSectionCode(@Param("specimenPrefix") String specimenPrefix);

}
