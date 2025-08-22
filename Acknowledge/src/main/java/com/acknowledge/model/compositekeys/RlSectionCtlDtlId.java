package com.acknowledge.model.compositekeys;

import jakarta.persistence.Column;

import java.util.Objects;

public class RlSectionCtlDtlId {

    private static final long serialVersionUID = 1L;

    @Column(name = "OPERATING_FACILITY_ID")
    private String operatingFacilityId;

    @Column(name = "SECTION_CODE")
    private String sectionCode;

    @Column(name = "SITE_CODE")
    private String siteCode;


    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        RlSectionCtlDtlId that = (RlSectionCtlDtlId) o;
        return Objects.equals(operatingFacilityId, that.operatingFacilityId) && Objects.equals(sectionCode, that.sectionCode)  && Objects.equals(siteCode, that.siteCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(operatingFacilityId, sectionCode, siteCode);
    }
}
