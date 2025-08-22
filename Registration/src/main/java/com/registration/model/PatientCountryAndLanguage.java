package com.registration.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Entity class representing the MP_COUNTRY_LANG_VW view.
 * <p>
 * This view is used to get the nationality by passing the nationality code
 * from the MP_PATIENT_MAST table.
 * </p>
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "MP_COUNTRY_LANG_VW")
public class PatientCountryAndLanguage {

    @Id
    @Column(name = "COUNTRY_CODE")
    private String countryCode;

    @Column(name = "LANGUAGE_ID")
    private String languageId;

    @Column(name = "ORDBY")
    private Long orderBy;

    @Column(name = "LONG_NAME")
    private String longName;

    @Column(name = "SHORT_NAME")
    private String shortName;

    @Column(name = "LONG_DESC")
    private String longDesc;

    @Column(name = "EFF_DATE_FROM")
    private Date effectiveDateFrom;

    @Column(name = "EFF_DATE_TO")
    private Date effectiveDateTo;

    @Column(name = "EFF_STATUS")
    private String effectiveStatus;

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
}

