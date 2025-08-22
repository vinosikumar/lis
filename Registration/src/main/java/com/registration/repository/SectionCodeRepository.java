package com.registration.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Map;
import java.util.Optional;

import com.registration.model.SectionCode;

@Repository
public interface SectionCodeRepository extends JpaRepository<SectionCode, String> {

    @Query("SELECT s.specimenPrefix FROM SectionCode s " +
            "WHERE s.sectionCode = :vSectionCode")
    Optional<Long> findSpecimenPrefix(@Param("vSectionCode") String vSectionCode);

    @Query("SELECT CAST(s.specimenPrefix AS STRING) || RPAD(SUBSTR(TO_CHAR(SYSDATE, 'YYYY'), 3, 2), :vSpecimenLength - LENGTH(CAST(s.specimenPrefix AS STRING)), '0') " +
           "FROM SectionCode s " +
            "WHERE s.sectionCode = :vSectionCode")
    Optional<String> findSpecimenNo(@Param("vSpecimenLength") Long vSpecimenLength,
                                                                             @Param("vSectionCode") String vSectionCode);
    @Query("""
            SELECT new map(
                s.shortName as shortName,
                s.specimenPrefix as specimenPrefix,
                s.status as status,
                s.orderTypeCode as orderTypeCode,
                COALESCE(s.useSampleAnatomyInd, '!!') as useSampleAnatomyInd,
                COALESCE(s.sectionInd, '!!!!') as sectionInd
            )
            FROM SectionCode s
            WHERE s.sectionCode = :sectionCode
            """)
    Optional<Map<String,Object>> findSectionCodeDetails(@Param("sectionCode") String sectionCode);

    @Query("SELECT sc.specimenPrefix FROM SectionCode sc WHERE sc.sectionInd = :sectionInd")
    List<Integer> findSpecimenPrefixForSectionInd(@Param("sectionInd") String sectionInd);
}
