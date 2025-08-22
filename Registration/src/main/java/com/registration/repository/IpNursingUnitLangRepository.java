package com.registration.repository;

import com.registration.model.IpNursingUnitLang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * The interface Ip nursing unit lang repository.
 */
@Repository
public interface IpNursingUnitLangRepository extends JpaRepository<IpNursingUnitLang, String> {

  /**
   * Ip nursing unit lang when source equals w ip nursing unit lang.
   *
   * @param facilityId the facility id
   * @param sourceCode the source code
   * @param languageId the language id
   * @return the ip nursing unit lang
   */
  @Query("SELECT i " +
      "FROM IpNursingUnitLang i " +
      "WHERE i.facilityId = :parameterFacilityId " +
      "AND i.nursingUnitCode = :sourceCode " +
      "AND i.languageId = :languageId")
  IpNursingUnitLang ipNursingUnitLangWhenSourceEqualsW(@Param("parameterFacilityId")String facilityId,
                                                       @Param("sourceCode") String sourceCode,
                                                       @Param("languageId") String languageId);
}