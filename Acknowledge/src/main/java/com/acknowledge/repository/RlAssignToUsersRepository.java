package com.acknowledge.repository;

import com.acknowledge.model.RlAssignToUsers;
import com.acknowledge.model.compositekeys.RlAssignToUsersId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RlAssignToUsersRepository extends JpaRepository<RlAssignToUsers, RlAssignToUsersId> {

    @Query("SELECT r.id.userId " +
            "FROM RlAssignToUsers r " +
            "WHERE r.id.specimenNo = :specimenNo " +
            "AND r.sectionCode = :sectionCode " +
            "AND r.id.operatingFacilityId = :facilityId " +
            "AND COALESCE(r.defaultYn, 'N') = 'Y'")
    List<String> findDefaultUserId(@Param("specimenNo") String specimenNo,
                                  @Param("sectionCode") String sectionCode,
                                  @Param("facilityId") String facilityId);

}
