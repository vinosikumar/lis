package com.registration.repository;

import com.registration.model.RlReferral;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface RlReferralRepository extends JpaRepository<RlReferral, String> {

    Optional<RlReferral> findByReferralCode(String referralCode);
    
    @Query("SELECT r.referralCode FROM RlReferral r WHERE r.referralPrefix = :refPrefix")
    Optional<String> findReferralCodeByPrefix(@Param("refPrefix") String refPrefix);
}
