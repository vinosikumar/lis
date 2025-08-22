package com.emlis.common.repository;

import com.emlis.common.model.SmListItemLang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SmListItemLangRepository extends JpaRepository<SmListItemLang, String> {

    List<SmListItemLang> findByListRefLikeAndLanguageId(String listRefPrefix, String languageId);
    
	@Query(value = """
			SELECT
			    LIST_SRL_NO as listSrlNo,
			    LIST_ELMT_LABEL as listElmtLabel,
			    LIST_ELMT_VALUE as listElmtValue,
			    LIST_REF as listRef,
			    SUBSTR(LIST_REF, INSTR(LIST_REF, '#') + 1, (INSTR(LIST_REF, '#', 1, 2) - INSTR(LIST_REF, '#') - 1)) as blk,
			    ITEM as item
			FROM
			    SM_LIST_ITEM_LANG_VW
			WHERE
			    LIST_REF LIKE CONCAT(:functionId, '%')
			    AND LANGUAGE_ID = :languageId
			    AND SUBSTR(LIST_REF, 1, INSTR(LIST_REF, '#')-1) = :functionId
			ORDER BY
			    LIST_REF, LIST_SRL_NO
			""", nativeQuery = true)
	List<Object[]> findListItemsByFunctionIdAndLanguageId(@Param("functionId") String functionId,
			@Param("languageId") String languageId);
}
