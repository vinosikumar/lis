package com.result.repository;

import com.result.dto.WorkGroupStatusDto;
import com.result.model.RlUserWorkGroups;
import com.result.model.compositekeys.RlUserWorkGroupsId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RlUserWorkGroupsRepository extends JpaRepository<RlUserWorkGroups, RlUserWorkGroupsId> {

    @Query("SELECT new com.result.dto.WorkGroupStatusDto(r.id.outstWorkGroupCode, r.status) " +
            "FROM RlUserWorkGroups r " +
            "WHERE r.id.operatingFacilityId = :facilityId " +
            "AND r.id.userId = :userId " +
            "AND r.id.outstWorkGroupCode = :workGroupCode " +
            "AND r.id.sectionCode = :sectionCode")
    WorkGroupStatusDto findWorkGroupStatus(
            @Param("facilityId") String facilityId,
            @Param("userId") String userId,
            @Param("workGroupCode") String workGroupCode,
            @Param("sectionCode") String sectionCode);
}
