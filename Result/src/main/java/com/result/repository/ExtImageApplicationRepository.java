package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.result.model.ExtImageApplication;

public interface ExtImageApplicationRepository extends JpaRepository<ExtImageApplication, String> {
	
	String findBaseUrlByExtImageApplId(@Param("applId") String applId);
}
