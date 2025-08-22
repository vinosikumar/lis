package com.patient.repository;

import com.patient.model.BdDonorQPHdr;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;

@Repository
public interface BdDonorQPHdrRepository  extends JpaRepository<BdDonorQPHdr, Long> {

    @Query(value = "SELECT donation_date " +
            "       FROM BD_DONOR_Q_P_HDR " +
            "       WHERE unit_no =  :unitNumber" +
            "       AND product_code = :productCode " +
            "       AND operating_facility_id = :facilityId " +
            "       AND donor_id = :donorId ", nativeQuery = true)
    Date getDonationDate(@Param("unitNumber")String unitNumber,
                         @Param("productCode") String productCode,
                         @Param("facilityId") String facilityId,
                         @Param("donorId") String donorId);

    @Query(value = "SELECT blood_group, rhesus_code" +
            "                                     FROM BD_D ONOR_Q_P_HDR " +
            "                                     WHERE donor_id = :donorId " +
            "                                     AND donation_date = :donationDate " +
            "                                     AND operating_facility_id = :facilityId ", nativeQuery = true)
    Object[] getBloodGroupRelatedData(@Param("donorId")String donorId,
                                      @Param("donationDate") Date donationDate,
                                      @Param("facilityId") String facilityId);

}
