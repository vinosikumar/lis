package com.patient.repository;

import com.patient.model.BirthPlaceLang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for performing CRUD operations on the MP_BIRTH_PLACE_LANG_VW table.
 */

@Repository
public interface BirthPlaceLangRepository extends JpaRepository<BirthPlaceLang, String> {

    @Query("SELECT b.birthPlaceCode, b.shortDesc FROM BirthPlaceLang b " +
        "WHERE COALESCE(CAST(b.effStatus AS string), 'D') = 'E' AND b.languageId = :languageId " +
        "ORDER BY b.shortDesc")
    List<Object[]> findBirthPlaceDetails(@Param("languageId") String languageId);

}
