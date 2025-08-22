package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "OR_ORDER_CATALOG_PROC_LINK")
public class OrOrderCatalogProcLink {
    @Id
    @Column(name = "ORDER_CATALOG_CODE", nullable = false, length = 20)
    private String orderCatalogCode;

    @Column(name = "PROC_CODING_SCHEME", nullable = false, length = 20)
    private String procCodingScheme;

    @Column(name = "PROC_CODE", nullable = false, length = 30)
    private String procCode;

    @Column(name = "DEFAULT_YN", nullable = false, length = 1)
    private String defaultYn;

    // Additional fields as needed
    // Getters and setters
}

