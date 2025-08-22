package com.order.repository;

import com.order.model.RlReferral;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RlReferralRepository extends JpaRepository<RlReferral, String> {

    Optional<RlReferral> findByReferralCode(String referralCode);
}
