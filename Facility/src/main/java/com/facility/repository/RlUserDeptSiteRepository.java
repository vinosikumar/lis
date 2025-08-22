package com.facility.repository;

import com.facility.dto.SiteLangDetailsDTO;
import com.facility.model.RlUserDeptSite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for accessing and performing CRUD operations on the RlUserDeptSite entity.
 * Extends {@link JpaRepository} to provide basic persistence operations.
 * <p>
 * This repository contains a custom query method to retrieve the description and status of a site
 * for a specific user, facility, section, and language. The result is returned as a {@link SiteLangDetailsDTO}.
 */
@Repository
public interface RlUserDeptSiteRepository extends JpaRepository<RlUserDeptSite, String> {

    /**
     * Retrieves the description and status of a site for a specific user, facility, section, and language.
     * The result is returned as a {@link SiteLangDetailsDTO} containing the long description and status.
     *
     * @param facilityId  the ID of the facility
     * @param sectionCode the code of the section
     * @param siteCode    the code of the site
     * @param languageId  the ID of the language
     * @param userId      the ID of the user
     * @return a {@link SiteLangDetailsDTO} containing the site description and status
     */
    @Query("SELECT new com.facility.dto.SiteLangDetailsDTO(b.longDesc, COALESCE(b.status, '!')) " +
        "FROM RlUserDeptSite a " +
        "JOIN RlSitesLangVw b ON a.operatingFacilityId = b.facilityId " +
        "AND a.siteCode = b.siteCode " +
        "WHERE a.operatingFacilityId = :facilityId " +
        "AND a.userId = :userId " +
        "AND a.sectionCode = :sectionCode " +
        "AND a.siteCode = :siteCode " +
        "AND b.languageId = :languageId")
    SiteLangDetailsDTO findDescriptionAndStatus(@Param("facilityId") String facilityId,
                                                @Param("sectionCode") String sectionCode,
                                                @Param("siteCode") String siteCode,
                                                @Param("languageId") String languageId,
                                                @Param("userId") String userId);
}
