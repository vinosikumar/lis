package com.result.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Index;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity class for BT_PATIENT_RBC_PHENOTYPE table.
 * Represents patient RBC phenotype information.
 */
@Entity
@Table(name = "BT_PATIENT_RBC_PHENOTYPE",
       indexes = {
           @Index(name = "IDX_BT_PATIENT_RBC_PHENOTYPE", 
                  columnList = "PATIENT_ID,RBC_PHENOTYPE_CODE,SPECIMEN_NO", 
                  unique = true)
       })
@IdClass(BtPatientRbcPhenotype.BtPatientRbcPhenotypeId.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BtPatientRbcPhenotype {

    /**
     * Composite primary key class for BtPatientRbcPhenotype
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BtPatientRbcPhenotypeId implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private String patientId;
        private String rbcPhenotypeCode;
        private Long specimenNo;
        
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            BtPatientRbcPhenotypeId that = (BtPatientRbcPhenotypeId) o;
            return Objects.equals(patientId, that.patientId) &&
                   Objects.equals(rbcPhenotypeCode, that.rbcPhenotypeCode) &&
                   Objects.equals(specimenNo, that.specimenNo);
        }
        
        @Override
        public int hashCode() {
            return Objects.hash(patientId, rbcPhenotypeCode, specimenNo);
        }
    }
    
    @Id
    @Column(name = "PATIENT_ID", nullable = false, length = 20)
    private String patientId;
    
    @Id
    @Column(name = "RBC_PHENOTYPE_CODE", nullable = false, length = 4)
    private String rbcPhenotypeCode;
    
    @Id
    @Column(name = "SPECIMEN_NO", nullable = false)
    private Long specimenNo;
    
    @Column(name = "DONOR_ID", length = 20)
    private String donorId;
    
    @Column(name = "LAST_REPORTED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date lastReportedDate;
    
    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;
    
    @Column(name = "ADDED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date addedDate;
    
    @Column(name = "ADDED_AT_WS_NO", length = 30)
    private String addedAtWsNo;
    
    @Column(name = "ADDED_FACILITY_ID", length = 2)
    private String addedFacilityId;
    
    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;
    
    @Column(name = "MODIFIED_DATE")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;
    
    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;
    
    @Column(name = "MODIFIED_FACILITY_ID", length = 2)
    private String modifiedFacilityId;
    
    @Column(name = "DATA_LIFE_CYCLE_FLAG", length = 1)
    private String dataLifeCycleFlag;
}