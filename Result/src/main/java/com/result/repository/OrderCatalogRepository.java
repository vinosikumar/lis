package com.result.repository;

import java.util.List;
import java.util.Optional;

import com.result.dto.TurnAroundTimeDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.dto.OrderCatalogDTO;
import com.result.model.OrOrderCatalog;
import com.result.model.OrderCatalog;

@Repository
public interface OrderCatalogRepository extends JpaRepository<OrOrderCatalog, String> {

    /**
     * Gets order catalog code.
     *
     * @param testCode the test code
     * @return the order catalog code
     */
    @Query(value = """
            SELECT order_catalog_code
            FROM OR_ORDER_CATALOG
            WHERE contr_msr_panel_id = :testCode
            AND order_category = 'LB'
            AND contr_mod_id = 'RL'
            """, nativeQuery = true)
    String findOrderCatalogCodeByTestCode(@Param("testCode") String testCode);

	@Query("SELECT new com.result.dto.OrderCatalogDTO( " + "a.orderCatalogCode, b.shortDesc, orderCatalogNature, "
			+ "apptReqdYn, resultApplicableYn, b.resultAuthReqdYn, "
			+ "COALESCE(groupTestYn, 'N'), COALESCE(inhibitReportYn, 'N'), COALESCE(b.deptOnlyYn, 'N') ) "
			+ "FROM RlTestCode a " + "JOIN OrOrderCatalog b ON a.testCode = b.contrMsrPanelId "
			+ "WHERE b.contrModId = 'RL' " + "AND b.orderCategory = 'LB' " + "AND a.testCode = :pItemCode")
	OrderCatalogDTO findOrderCatalogDetails(@Param("pItemCode") String itemCode);

	@Query(value = """
                SELECT order_catalog_code
                FROM OR_ORDER_CATALOG
                WHERE contr_msr_panel_id = :vTestCode
                  AND order_category = 'LB'
                  AND contr_mod_id = 'RL'
            """, nativeQuery = true)
	String findOrderCatalogCode(@Param("vTestCode") String vTestCode);

	@Query(value = """
            SELECT NVL(dept_only_yn, 'N') 
            FROM OR_ORDER_CATALOG 
            WHERE order_catalog_code = :orderCatalogCode
        """, nativeQuery = true)
	String findDeptOnlyYn(@Param("orderCatalogCode") String orderCatalogCode);

	@Query(value = "SELECT order_catalog_code, proc_link_applicable, term_set_id, term_code " +
			"FROM or_order_catalog " +
			"WHERE contr_mod_id = 'RL' " +
			"AND contr_msr_panel_id = :testCode " +
			"AND order_category = 'LB'",
			nativeQuery = true)
	List<Object[]> findOrderCatalogDetailsByTestCode(@Param("testCode") String testCode);

	@Query(value = "SELECT A.proc_coding_scheme, A.proc_code " +
			"FROM or_order_catalog_proc_link A, mr_term_code B " +
			"WHERE A.order_catalog_code = :orderCatalogCode " +
			"AND A.proc_coding_scheme = B.term_set_id " +
			"AND A.proc_code = B.term_code " +
			"AND NVL(A.default_yn, 'Y') <> 'N'",
			nativeQuery = true)
	List<Object[]> findTermSetAndCode(@Param("orderCatalogCode") String orderCatalogCode);

	@Query("SELECT o FROM OrderCatalog o WHERE o.contrMsrPanelId = :testCode " +
			"AND o.orderCategory = 'LB' AND o.contrModId = 'RL'")
	Optional<OrderCatalog> findCatalogByTestCode(@Param("testCode") String testCode);

	@Query("SELECT new com.result.dto.TurnAroundTimeDTO( " +
			"o.statWarnTurnAroundTime, " +
			"o.statWarnTurnAroundType, " +
			"o.urgeWarnTurnAroundTime, " +
			"o.urgeWarnTurnAroundType, " +
			"o.routWarnTurnAroundTime, " +
			"o.routWarnTurnAroundType, " +
			"o.statTurnAroundTime, " +
			"o.statTurnAroundType, " +
			"o.urgentTurnAroundTime, " +
			"o.urgentTurnAroundType, " +
			"o.routineTurnAroundTime, " +
			"o.routineTurnAroundType) " +
			"FROM OrOrderCatalog o " +
			"WHERE o.contrMsrPanelId = :testCode")
	TurnAroundTimeDTO findTurnAroundTimesByTestCode(@Param("testCode") String testCode);
}


