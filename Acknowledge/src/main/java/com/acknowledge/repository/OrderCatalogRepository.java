package com.acknowledge.repository;

import com.acknowledge.model.OrderCatalog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * The interface Order catalog repository.
 */
public interface OrderCatalogRepository extends JpaRepository<OrderCatalog, String> {

    /**
     * Gets order catalog values.
     *
     * @param testCode the test code
     * @return the order catalog values
     */
    @Query(value = "SELECT order_catalog_code, proc_link_applicable, term_set_id, term_code " +
            "                                            FROM   or_order_catalog " +
            "                                            WHERE  contr_mod_id = 'RL' " +
            "                                            AND    contr_msr_panel_id = :testCode " +
            "                                            AND    order_category = 'LB' ", nativeQuery = true)
    Object[] getOrderCatalogValues(@Param("testCode")String testCode);

    /**
     * Gets order catalog code.
     *
     * @param testCode the test code
     * @return the order catalog code
     */
    @Query(value = " SELECT order_catalog_code " +
            "    FROM OR_ORDER_CATALOG " +
            "    WHERE contr_msr_panel_id = :testCode " +
            "   AND order_category = 'LB' " +
            "   AND contr_mod_id = 'RL' ", nativeQuery = true)
    String getOrderCatalogCode(@Param("testCode") String testCode);
}