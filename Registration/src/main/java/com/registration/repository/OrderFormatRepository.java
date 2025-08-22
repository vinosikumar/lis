package com.registration.repository;

import com.registration.model.OrderFormatHdr;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderFormatRepository extends JpaRepository<OrderFormatHdr,String> {

    @Query(value = "SELECT COUNT(d.FORMAT_DTL_ID) " +
            "FROM OR_ORDER_FORMAT_HDR h " +
            "INNER JOIN OR_ORDER_FORMAT_DTL d ON h.FORMAT_ID = d.FORMAT_ID " +
            "WHERE h.ORDER_TYPE_CODE = :orderTypeCode " +
            "AND h.FORMAT_LEVEL = 'L' " +
            "AND h.ORDER_CATALOG_CODE IN ('*ALL', :orderCatalog) " +
            "AND d.FIELD_OR_TEMPLATE_MNEMONIC IN (:field1, :field2, :field3)",
            nativeQuery = true)
    int countFlexFields(@Param("orderTypeCode") String orderTypeCode,
                        @Param("orderCatalog") String orderCatalog,
                        @Param("field1") String field1,
                        @Param("field2") String field2,
                        @Param("field3") String field3);
}