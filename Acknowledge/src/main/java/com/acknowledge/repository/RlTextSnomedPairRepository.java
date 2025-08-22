package com.acknowledge.repository;

import com.acknowledge.model.RlTextSnomedPair;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * The interface Rl text snomed pair repository.
 */
public interface RlTextSnomedPairRepository extends JpaRepository<RlTextSnomedPair, String> {

    /**
     * Cursor rl text snomed pair list.
     *
     * @param resultTextCode the result text code
     * @param sectionCode    the section code
     * @return the list
     */
    @Query(value = "         SELECT A.snomed_code_1, A.snomed_code_2 " +
            "         FROM   rl_text_snomed_pair A " +
            "         WHERE  A.result_text_code = :resultTextCode " +
            "         AND    A.section_code = :sectionCode  ", nativeQuery = true )
    List<Object[]> cursorRlTextSnomedPair(@Param("resultTextCode") String resultTextCode,
                                          @Param("sectionCode") String sectionCode);
}