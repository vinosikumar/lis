package com.result.repository;

import com.result.model.TemplateDataItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;

public interface TemplateDataItemRepository extends JpaRepository<TemplateDataItem, String> {

    @Query(value = "SELECT DATA_ITEM_CODE FROM AM_TEMPLATE_DATA_ITEM", nativeQuery = true)
    List<String> findAllDataItemCodes();

    @Query("SELECT t.dataItemDescription as description, t.dataItemCode as dataItemCode FROM TemplateDataItem t WHERE t.dataItemCode IN :dataItemCodes")
    List<Map<String, Object>> findDataItemDescriptionsByDataItemCodeIn(@Param("dataItemCodes") List<String> dataItemCodes);

    @Query(value = "  SELECT DATA_ITEM_CODE  FROM  AM_TEMPLATE_DATA_ITEM WHERE DATA_ITEM_DESC = :dataItemDesc ", nativeQuery = true)
    String getDataItemCodeByDataItemDesc(@Param("dataItemDesc") String dataItemDesc);

    @Query(value = "  SELECT DATA_ITEM_DESC  FROM  AM_TEMPLATE_DATA_ITEM WHERE DATA_ITEM_CODE = :dataItemCode ", nativeQuery = true)
    String getDataItemDescByDataItemCode(@Param("dataItemCode") String dataItemCode);

    @Query("SELECT t FROM TemplateDataItem t ORDER BY LOWER(t.dataItemCode)")
    List<TemplateDataItem> findAllSortedByDataItemCodeIgnoreCase();

    @Query("SELECT new map(t.dataItemDescription as dataItemName, t.dataItemCode as dataItemCode) " +
            "FROM TemplateDataItem t " +
            "WHERE t.dataItemDescription IN :dataItemNames")
    List<Map<String, Object>> findCodesByDataItemNames(@Param("dataItemNames") List<String> dataItemNames);

}
