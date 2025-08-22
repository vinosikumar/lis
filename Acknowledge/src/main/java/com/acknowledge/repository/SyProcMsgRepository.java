package com.acknowledge.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.acknowledge.model.SyProcMsg;

@Repository
public interface SyProcMsgRepository extends JpaRepository<SyProcMsg, String> {
	
}
