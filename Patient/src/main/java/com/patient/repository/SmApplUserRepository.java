package com.patient.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.patient.model.SmApplUser;

@Repository
public interface SmApplUserRepository extends JpaRepository<SmApplUser, String> {
	Optional<SmApplUser> findByApplUserId(String loginUser);
}
