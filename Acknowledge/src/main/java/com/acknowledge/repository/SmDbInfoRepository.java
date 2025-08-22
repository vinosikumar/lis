package com.acknowledge.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.acknowledge.model.SmDbInfo;
import org.springframework.stereotype.Repository;

@Repository
public interface SmDbInfoRepository extends JpaRepository<SmDbInfo, String> {

    SmDbInfo findTopByOrderByUserIdAsc();
}