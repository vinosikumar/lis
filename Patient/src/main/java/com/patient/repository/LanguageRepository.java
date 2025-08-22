package com.patient.repository;

import com.patient.model.Language;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;


/**
 * Repository interface for performing CRUD operations on the MP_LANGUAGE table.
 */
@Repository
public interface LanguageRepository extends JpaRepository<Language, String> {

    @Query(value = "SELECT LANG_ID AS code, LONG_NAME AS description " +
        "FROM MP_LANGUAGE " +
        "WHERE EFF_STATUS = 'E' " +
        "ORDER BY 2", nativeQuery = true)
    List<Object[]> getAllActiveLanguages();
}
