package com.registration.repository;

import com.registration.model.SyProcMsg;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SyProcMsgRepository extends JpaRepository<SyProcMsg, String> {
	
}
