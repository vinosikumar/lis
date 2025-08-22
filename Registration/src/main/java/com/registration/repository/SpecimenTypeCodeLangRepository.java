package com.registration.repository;

import com.registration.model.SpecimenTypeCodeLang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository interface for managing SpecimenTypeCodeLang entities.
 * Provides methods for interacting with the RL_SPECIMEN_TYPE_CODE_LANG_VW table.
 * Extends JpaRepository for standard CRUD operations and provides a custom query method.
 */
public interface SpecimenTypeCodeLangRepository extends JpaRepository<SpecimenTypeCodeLang, String> {

    /**
     * Retrieves the description of a specimen based on its type code and language ID.
     *
     * @param specimenTypeCode the unique identifier of the specimen type
     * @param languageId the identifier of the language for which the description is needed
     * @return the description of the specimen matching the provided type code and language ID, or null if no match is found
     */
    @Query("SELECT stcl.specimenDesc " +
            "FROM SpecimenTypeCodeLang stcl " +
            "WHERE stcl.specimenTypeCode = :specimenTypeCode " +
            "AND stcl.languageId = :languageId")
    String findSpecimenDescriptionByTypeCodeAndLanguageId(@Param("specimenTypeCode") String specimenTypeCode,
                                                          @Param("languageId") String languageId);
}