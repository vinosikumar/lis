package com.acknowledge.repository;

import com.acknowledge.model.SmListItemLang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SmListItemLangRepository extends JpaRepository<SmListItemLang, String> {

    @Query(value = "SELECT LIST_ELMT_LABEL FROM SM_LIST_ITEM_LANG_VW " +
            "WHERE LIST_ELMT_VALUE = :value AND ITEM = 'URGENT_INDICATOR' AND ROWNUM = 1",
            nativeQuery = true)
    String findUrgentIndicatorLabel(@Param("value") String value);

    @Query(value = "SELECT LIST_ELMT_LABEL FROM SM_LIST_ITEM_LANG_VW " +
            "WHERE LIST_ELMT_VALUE = :value AND ITEM = 'ND_SOURCE_TYPE' AND ROWNUM = 1",
            nativeQuery = true)
    String findNdSourceTypeLabel(@Param("value") String value);

}
