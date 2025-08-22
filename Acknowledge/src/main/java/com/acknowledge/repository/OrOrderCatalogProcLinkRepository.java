package com.acknowledge.repository;

import com.acknowledge.model.OrOrderCatalogProcLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * The interface Or order catalog proc link repository.
 */
public interface OrOrderCatalogProcLinkRepository extends JpaRepository<OrOrderCatalogProcLink, Long> {

    /**
     * Getalernative order catalog details object [ ].
     *
     * @param orderCatalogCode the order catalog code
     * @return the object [ ]
     */
    @Query(value = "  SELECT A.proc_coding_scheme, A.proc_code  " +
            "      FROM  or_order_catalog_proc_link A, mr_term_code B  " +
            "     WHERE  A.order_catalog_code = :orderCatalogCode " +
            "    AND    A.proc_coding_scheme = B.term_set_id  " +
            "    AND    A.proc_code = B.term_code " +
            "       AND    NVL(A.default_yn, 'Y') <> 'N' ", nativeQuery = true)
    Object[] getalernativeOrderCatalogDetails(@Param("orderCatalogCode")String orderCatalogCode);
}