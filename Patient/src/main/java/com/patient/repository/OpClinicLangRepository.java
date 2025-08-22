package com.patient.repository;

import com.patient.model.OpClinicLangView;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface OpClinicLangRepository extends JpaRepository<OpClinicLangView, Long> {

    @Query( "SELECT o.longDesc " +
            "FROM OpClinicLangView o " +
            "WHERE o.facilityId = :facilityId " +
            "AND o.clinicCode = :sourceCode " +
            "AND o.languageId = :languageId")
    String findSourceDescription(@Param("facilityId") String facilityId,
                                    @Param("sourceCode") String sourceCode,
                                    @Param("languageId") String languageId);
}

