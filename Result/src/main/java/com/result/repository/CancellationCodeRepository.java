package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.result.model.CancellationCode;
import java.util.List;

/**
 * Repository for the CancellationCode entity.
 */
@Repository
public interface CancellationCodeRepository extends JpaRepository<CancellationCode, String> {

	/**
	 * Find cancellation codes list.
	 *
	 * @return the list
	 */
	@Query("SELECT c.cancelCode, c.longDesc " + "FROM CancellationCode c "
			+ "WHERE (CASE WHEN c.reasonForOrdDiscCanInd IS NULL THEN '!' ELSE c.reasonForOrdDiscCanInd END) = 'S' "
			+ "AND (CASE WHEN c.status IS NULL THEN '!' ELSE c.status END) <> 'S'")
	List<Object[]> findCancellationCodes();

	@Query(value = """
			SELECT CANCEL_CODE, LONG_DESC, 'Y'
			FROM RL_CANCELLATION_CODE
			WHERE NVL(REASON_FOR_ORD_DISC_CAN_IND, '!') = 'S'
			AND NVL(STATUS, '!') <> 'S'
			""", nativeQuery = true)
	List<Object[]> findCancellationCodesWithStatus();
}