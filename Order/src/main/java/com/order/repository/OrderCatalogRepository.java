package com.order.repository;

import com.order.dto.OrderCatalogForTestCodeDescriptionDTO;
import com.order.model.OrderCatalog;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * The interface Order catalog repository.
 */
@Repository
public interface OrderCatalogRepository extends JpaRepository<OrderCatalog, String> {

    /**
     * Find test code by order catalog code and category string.
     *
     * @param orderCatalogCode the order catalog code
     * @return the string
     */
    @Query(value = "SELECT contr_msr_panel_id AS v_test_code " +
            "FROM OR_ORDER_CATALOG " +
            "WHERE order_catalog_code = :orderCatalogCode " +
            "AND order_category =  'LB' " +
            "AND contr_mod_id = 'RL' ", nativeQuery = true)
    String findTestCodeByOrderCatalogCodeAndCategory( @Param("orderCatalogCode") String orderCatalogCode);

    /**
     * Find by order catalog code order catalog.
     *
     * @param orderCatalogCode the order catalog code
     * @return the order catalog
     */
    OrderCatalog findByOrderCatalogCode(String orderCatalogCode);

    /**
     * Find test code by catalog code and category and mod id string.
     *
     * @param orderCatalogCode the order catalog code
     * @param orderCategory    the order category
     * @param contrModId       the contr mod id
     * @return the string
     */
    @Query("SELECT oc.contrMsrPanelId FROM OrderCatalog oc " +
        "WHERE oc.orderCatalogCode = :orderCatalogCode " +
        "AND oc.orderCategory = :orderCategory " +
        "AND oc.contrModId = :contrModId")
    String findTestCodeByCatalogCodeAndCategoryAndModId(
        @Param("orderCatalogCode") String orderCatalogCode,
        @Param("orderCategory") String orderCategory,
        @Param("contrModId") String contrModId);

    @Query("SELECT oc.orderCatalogCode FROM OrderCatalog oc WHERE oc.contrMsrPanelId = :testCode AND oc.orderCategory = 'LB' AND oc.contrModId = 'RL'")
    String findOrderCatalogCodeByTestCode(@Param("testCode") String testCode);

    @Query(value = """
                SELECT order_catalog_code
                FROM OR_ORDER_CATALOG
                WHERE contr_msr_panel_id = :vTestCode
                  AND order_category = 'LB'
                  AND contr_mod_id = 'RL'
            """, nativeQuery = true)
    String findOrderCatalogCode(@Param("vTestCode") String vTestCode);
    
	@Query(value = """
			    SELECT
			        chk_for_dupl_behind_period,
			        chk_for_dupl_behind_unit,
			        chk_for_dupl_behind_action,
			        NVL(dept_only_yn, 'N'),
			        NVL(bill_yn, 'N')
			    FROM OR_ORDER_CATALOG
			    WHERE order_catalog_code = :orderCatalog
			""", nativeQuery = true)
	Optional<Object[]> findOrderCatalogDetails(@Param("orderCatalog") String orderCatalog);
	
	@Query(value = """
			    SELECT
			        chk_for_dupl_behind_period,
			        chk_for_dupl_behind_unit,
			        chk_for_dupl_behind_action,
			        NVL(dept_only_yn, 'N'),
			        'Y'
			    FROM OR_ORDER_CATALOG
			    WHERE order_catalog_code = :orderCatalog
			""", nativeQuery = true)
	Optional<Object[]> findOrderCatalogDetailsY(@Param("orderCatalog") String orderCatalog);
	
	@Query(value = """
			    SELECT NVL(BL_INTERFACE_YN, 'N')
			    FROM RL_PARAM_FOR_FACILITY
			    WHERE OPERATING_FACILITY_ID = facilityId
			""", nativeQuery = true)
	Optional<String> findBlInterfaceYn(@Param("facilityId") String facilityId);

    @Query("SELECT new com.order.dto.OrderCatalogForTestCodeDescriptionDTO(" +
            "oc.chkForDuplBehindPeriod, " +
            "oc.chkForDuplBehindUnit, " +
            "oc.chkForDuplBehindAction, " +
            "COALESCE(oc.deptOnly, 'N'), " +
            "COALESCE(oc.bill, 'N')) " +
            "FROM OrderCatalog oc " +
            "WHERE oc.orderCatalogCode = :orderCatalogCode")
	OrderCatalogForTestCodeDescriptionDTO findOrderCatalogByCode(@Param("orderCatalogCode") String orderCatalogCode);

    @Query("SELECT new com.order.dto.OrderCatalogForTestCodeDescriptionDTO(" +
            "oc.chkForDuplBehindPeriod, " +
            "oc.chkForDuplBehindUnit, " +
            "oc.chkForDuplBehindAction, " +
            "COALESCE(oc.deptOnly, 'N'), " +
            "'Y') " +
            "FROM OrderCatalog oc " +
            "WHERE oc.orderCatalogCode = :orderCatalogCode")
	OrderCatalogForTestCodeDescriptionDTO findOrderCatalogByCodeWithoutBillYn(@Param("orderCatalogCode") String orderCatalogCode);

    @Query("SELECT o.orderCatalogCode " +
            "FROM OrderCatalog o " +
            "WHERE o.contrMsrPanelId = :testCode " +
            "AND o.contrModId = 'RL' " +
            "AND o.orderCategory = 'LB'")
    String findOrderCatalog(@Param("testCode") String testCode);

}
