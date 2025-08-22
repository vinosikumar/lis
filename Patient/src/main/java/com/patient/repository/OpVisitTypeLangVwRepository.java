package com.patient.repository;

import com.patient.model.OpVisitTypeLangVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OpVisitTypeLangVwRepository extends JpaRepository<OpVisitTypeLangVw, String> {

    @Query("SELECT o.shortDesc FROM OpVisitTypeLangVw o " +
            "WHERE o.facilityId = :facilityId " +
            "AND o.visitTypeCode = :visitTypeCode " +
            "AND o.languageId = :languageId")
    String findVisitDesc(@Param("facilityId") String facilityId,
                         @Param("visitTypeCode") String visitTypeCode,
                         @Param("languageId") String languageId);
}
