package com.user.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.util.Date;

@Entity
@Table(name = "SM_INSTALLATION")
@NoArgsConstructor
@AllArgsConstructor
public class Installation {

    @Id
    @Column(name = "PRODUCT_ID")
    private String productId;

    @Column(name = "VERSION_NO")
    private String versionNo;

    @Column(name = "MULTIPLE_SITES_YN")
    private String multipleSitesYn;

    @Column(name = "MULTI_LANG_SUPPORT_YN")
    private String multiLangSupportYn;

    @Column(name = "SITE_TYPE")
    private String siteType;

    @Column(name = "MASTER_DB_NAME")
    private String masterDbName;

    @Column(name = "REFRESH_INTERVAL")
    private String refreshInterval;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Temporal(TemporalType.DATE)
    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Temporal(TemporalType.DATE)
    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "COPYRIGHT_INFO")
    private String copyrightInfo;

    @Column(name = "PRODUCT_NAME")
    private String productName;

    @Column(name = "PRODUCT_DESCRIPTION")
    private String productDescription;

    @Column(name = "EMAIL_APPL_YN")
    private String emailApplYn;

    @Column(name = "PREV_APPL_RELEASE")
    private String prevApplRelease;

    @Column(name = "CURR_APPL_RELEASE")
    private String currApplRelease;

    @Column(name = "NEW_INSTALLATION_RELEASE")
    private String newInstallationRelease;

    @Column(name = "COPYRIGHTS_DTLS")
    private String copyrightsDtls;
}
