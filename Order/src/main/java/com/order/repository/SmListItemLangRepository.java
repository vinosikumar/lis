package com.order.repository;

import com.order.model.SmListItemLang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for accessing the {@link SmListItemLang} entity.
 * Provides methods to query and retrieve list element labels for a specific function, language, item, and list element value.
 */
@Repository
public interface SmListItemLangRepository extends JpaRepository<SmListItemLang, String> {

  /**
   * Retrieves the list element label for a given function ID, language ID, item, and list element value.
   * The query filters the {@link SmListItemLang} records based on the function ID, language ID, item, and list element value,
   * and ensures that the list reference starts with the provided function ID before extracting the label.
   *
   * @param functionId       the function ID to filter the records by.
   * @param languageId       the language ID to filter the records by.
   * @param item             the item to filter the records by.
   * @param listElementValue the list element value to filter the records by.
   * @return the list element label corresponding to the provided parameters.
   */
  @Query("""
    SELECT s.listElmtLabel
    FROM SmListItemLang s
    WHERE s.listRef LIKE CONCAT(:functionId, '%')
      AND s.languageId = :languageId
      AND s.item = :item
      AND s.listElmtValue = :listElementValue
      AND SUBSTRING(s.listRef, 1, LOCATE('#', s.listRef) - 1) = :functionId
    ORDER BY s.listRef, s.listSrlNo
    """)
  String getListElementLabel(@Param("functionId") String functionId, @Param("languageId") String languageId, @Param("item") String item, @Param("listElementValue") String listElementValue);

}