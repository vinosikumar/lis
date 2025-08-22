package com.user.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity class for SM_USER_DFLT_PREF.
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "SM_USER_DFLT_PREF")
public class UserDefaultPref {

    @Id
    @Column(name = "APPL_USER_ID")
    private String userId;

    @Column(name = "RESP_ID")
    private String respId;

    @Column(name = "FACILITY_ID")
    private String facilityId;

    @Column(name = "LANGUAGE_ID")
    private String languageId;

    @Column(name = "MODULE_ID")
    private String moduleId;

    @Column(name = "FUNCTION_ID")
    private String functionId;
}
