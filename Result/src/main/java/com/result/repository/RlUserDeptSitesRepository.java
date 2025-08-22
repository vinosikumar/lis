package com.result.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.result.dto.SiteCodeDescriptionDTO;
import com.result.model.RlUserDeptSites;

/**
 * Repository for RL_USER_DEPT_SITES table.
 */
@Repository
public interface RlUserDeptSitesRepository extends JpaRepository<RlUserDeptSites, Long> {
    
    /**
     * Find site code and description for a user with single site access.
     * Used for the DEFAULT_IF_ONE_SITE_CODE procedure implementation.
     *
     * @param facilityId The facility ID
     * @param sectionCode The section code
     * @param userId The user ID
     * @return Site code and description if found, empty otherwise
     */
    @Query("SELECT new com.result.dto.SiteCodeDescriptionDTO(b.siteCode, b.longDesc) " +
           "FROM RlUserDeptSites a, RlSites b " +
           "WHERE a.operatingFacilityId = :facilityId " +
           "AND a.userId = :userId " +
           "AND a.sectionCode = :sectionCode " +
           "AND a.operatingFacilityId = b.facilityId " +
           "AND a.siteCode = b.siteCode " +
           "AND (b.status IS NULL OR b.status <> 'S')")
    Optional<SiteCodeDescriptionDTO> findDefaultSiteCode(
        @Param("facilityId") String facilityId,
        @Param("sectionCode") String sectionCode,
        @Param("userId") String userId
    );
} 