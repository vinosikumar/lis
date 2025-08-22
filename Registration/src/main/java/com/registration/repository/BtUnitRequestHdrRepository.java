package com.registration.repository;

import com.registration.model.BtUnitRequestHdr;
import com.registration.model.compositekeys.BtUnitRequestHdrId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BtUnitRequestHdrRepository extends JpaRepository<BtUnitRequestHdr, BtUnitRequestHdrId> {
}
