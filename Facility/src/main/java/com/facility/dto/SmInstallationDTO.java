package com.facility.dto;

import lombok.Data;

import java.util.Date;

/**
 * Data Transfer Object (DTO) for the SM_INSTALLATION entity.
 * <p>
 * This DTO is used to transfer installation data between layers, providing a simplified version
 * of the entity data for client-side interaction.
 * </p>
 */
@Data
public class SmInstallationDTO {

    private String productId;
    private String versionNo;
    private String multipleSitesYn;
    private String multiLangSupportYn;
    private String siteType;
    private String masterDbName;
    private String refreshInterval;
    private String addedById;
    private Date addedDate;
    private String modifiedById;
    private Date modifiedDate;
    private String copyrightInfo;
    private String productName;
    private String copyrightsDetails;
    private String productDescription;
    private String emailApplYn;

}
