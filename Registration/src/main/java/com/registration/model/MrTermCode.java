package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "MR_TERM_CODE")
public class MrTermCode {
    @Id
    @Column(name = "TERM_SET_ID", nullable = false, length = 20)
    private String termSetId;

    @Column(name = "TERM_CODE", nullable = false, length = 30)
    private String termCode;

    // Additional fields as needed
    // Getters and setters
}

