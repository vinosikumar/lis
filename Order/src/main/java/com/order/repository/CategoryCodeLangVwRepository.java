package com.order.repository;

import com.order.model.CategoryCodeLangVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * The interface Category code lang vw repository.
 */
public interface CategoryCodeLangVwRepository extends JpaRepository<CategoryCodeLangVw, String> {

    /**
     * Find filtered categories list.
     *
     * @param facilityId  the facility id
     * @param sectionCode the section code
     * @param languageId  the language id
     * @return the list
     */
    @Query(value = """
           SELECT category_code, short_desc 
           FROM rl_category_code_lang_vw 
           WHERE operating_facility_id = :facilityId 
           AND section_code = :sectionCode 
           AND language_id = :languageId 
           AND NVL(status, '!') <> 'S' 
           ORDER BY short_desc
           """, nativeQuery = true)
    List<Object[]> findFilteredCategories(
            @Param("facilityId") String facilityId,
            @Param("sectionCode") String sectionCode,
            @Param("languageId") String languageId
    );
}