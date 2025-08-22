package com.result.repository;

import com.result.model.PrBarcodeScanDetails;
import com.result.model.compositekeys.PrBarcodeScanDetailsId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PrBarcodeScanDetailsRepository extends JpaRepository<PrBarcodeScanDetails, PrBarcodeScanDetailsId> {

}
