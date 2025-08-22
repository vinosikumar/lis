package com.facility.repository;

import com.facility.dto.SiteLangDetailsDTO;
import com.facility.model.RlSitesLangVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Map;

/**
 * Repository interface for accessing and performing CRUD operations on the RlSitesLangVw entity.
 * Extends {@link JpaRepository} to provide basic persistence operations.
 * <p>
 * This repository contains a custom query method to retrieve site language details from the RlSitesLangVw view.
 */
@Repository
public interface RlSitesLangVwRepository extends JpaRepository<RlSitesLangVw, String> {

    /**
     * Retrieves site language details for a specific facility, site, and language.
     * The result is returned as a {@link SiteLangDetailsDTO} containing the long description and status.
     *
     * @param facilityId the ID of the facility
     * @param siteCode   the code of the site
     * @param languageId the ID of the language
     * @return a {@link SiteLangDetailsDTO} containing the site long description and status
     */
    @Query("SELECT new com.facility.dto.SiteLangDetailsDTO(r.longDesc, COALESCE(r.status, '!')) " +
        "FROM RlSitesLangVw r " +
        "WHERE r.facilityId = :facilityId " +
        "AND r.siteCode = :siteCode " +
        "AND r.languageId = :languageId")
    SiteLangDetailsDTO findSiteLangDetails(@Param("facilityId") String facilityId,
                                           @Param("siteCode") String siteCode,
                                           @Param("languageId") String languageId);

    @Query(value =
        "SELECT LONG_DESC AS longDesc " +
            "FROM RL_SITES_LANG_VW " +
            "WHERE FACILITY_ID = :facilityId " +
            "AND SITE_CODE = :siteCode " +
            "AND LANGUAGE_ID = :languageId",
        nativeQuery = true)
    Map<String, Object> findSiteDescription(@Param("facilityId") String facilityId,
                                            @Param("siteCode") String siteCode,
                                            @Param("languageId") String languageId);

}
