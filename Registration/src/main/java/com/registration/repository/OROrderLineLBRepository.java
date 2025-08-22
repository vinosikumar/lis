package com.registration.repository;

import com.registration.model.OrOrderLineLb;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OROrderLineLBRepository extends JpaRepository<OrOrderLineLb, String> {

    @Query(value = "SELECT * FROM OR_ORDER_LINE_LB WHERE ORDER_ID = :orderId", nativeQuery = true)
    List<OrOrderLineLb> findByOrderId(String orderId);

    @Modifying
    @Transactional
    @Query(value = "UPDATE OR_ORDER_LINE_LB SET SPECIMEN_COLLECT_DATE_TIME = " +
            "DECODE(SPECIMEN_COLLECT_DATE_TIME, NULL, TO_DATE(:specCollnDatetime, 'DD/MM/YYYY HH24:MI:SS'), SPECIMEN_COLLECT_DATE_TIME), " +
            "SPECIMEN_COLLECT_YN = DECODE(SPECIMEN_COLLECT_YN, 'N', 'Y', SPECIMEN_COLLECT_YN) WHERE ORDER_ID = :orderId", nativeQuery = true)
    void updateSpecimenCollection(String orderId, String specCollnDatetime);

    @Query("SELECT o FROM OrOrderLineLb o WHERE o.orderId = :orderId")
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<OrOrderLineLb> findByOrderIdForUpdate(@Param("orderId") String orderId);
    
	@Query(value = "SELECT COALESCE(COLL_LABEL_GEN_RULE,'X') " + "FROM OR_ORDER_LINE_LB "
			+ "WHERE ORDER_ID = :V_ORDER_ID " + "AND ORDER_LINE_NUM = 1", nativeQuery = true)
	String getGenRuleByOrderId(@Param("V_ORDER_ID") String orderId);

}
