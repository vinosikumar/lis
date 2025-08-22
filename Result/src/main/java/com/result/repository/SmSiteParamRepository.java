package com.result.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.result.model.SmSiteParam;

public interface SmSiteParamRepository extends JpaRepository<SmSiteParam, String> {
	@Query("SELECT s FROM SmSiteParam s")
	Optional<SmSiteParam> findFirst();

	@Query("SELECT s.customerId FROM SmSiteParam s")
	String findCustomerId();

}
