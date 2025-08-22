package com.order.repository;

import com.order.model.BdDonorMast;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface BdDonorMastRepository extends JpaRepository<BdDonorMast, String> {

    Optional<BdDonorMast> findByDonorId(String donorId);

}
