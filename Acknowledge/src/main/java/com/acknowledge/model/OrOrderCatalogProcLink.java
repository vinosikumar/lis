package com.acknowledge.model;
import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

/**
 * Entity class representing the OR_ORDER_CATALOG_PROC_LINK table.
 */
@Data
@Entity
@Table(name = "OR_ORDER_CATALOG_PROC_LINK")
public class OrOrderCatalogProcLink {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "PROC_OR_GROUP")
    private String procOrGroup;

    @Column(name = "DEFAULT_YN")
    private String defaultYn;

    @Column(name = "ADDED_BY_ID")
    private String addedById;

    @Column(name = "ADDED_DATE")
    private Date addedDate;

    @Column(name = "ADDED_AT_WS_NO")
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID")
    private String addedFacilityId;

    @Column(name = "MODIFIED_BY_ID")
    private String modifiedById;

    @Column(name = "MODIFIED_DATE")
    private Date modifiedDate;

    @Column(name = "MODIFIED_AT_WS_NO")
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID")
    private String modifiedFacilityId;

    @Column(name = "ORDER_CATALOG_CODE")
    private String orderCatalogCode;

    @Column(name = "PROC_CODING_SCHEME")
    private String procCodingScheme;

    @Column(name = "PROC_CODE")
    private String procCode;
}

