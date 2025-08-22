package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.result.model.AmReferral;

import java.util.List;

@Repository
public interface AmReferralRepository extends JpaRepository<AmReferral, String> {

	String findEmailByReferralCode(String referralCode);
}
