package com.facility.repository;

import com.facility.model.UserFacility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for accessing facility-related data.
 */
@Repository
public interface FacilityRepository extends JpaRepository<UserFacility, String> { // Replace `Object` and `Long` with your entity and its primary key type.

    /**
     * Finds facility IDs for a given user ID and responsibility ID.
     *
     * @param respId     the responsibility ID
     * @param applUserId the application user ID
     * @return list of facility IDs
     */
    @Query(value = """
        SELECT A.FACILITY_ID
        FROM SM_FACILITY_FOR_RESP_VW A,
             SM_FACILITY_FOR_USER_VW B
        WHERE A.FACILITY_ID = B.FACILITY_ID
          AND A.RESP_ID = :respId
          AND B.APPL_USER_ID = :applUserId
        """, nativeQuery = true)
    List<String> findFacilityIdsByUserIdAndResponsibility(@Param("respId") String respId,
                                                          @Param("applUserId") String applUserId);
}
