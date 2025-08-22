package com.testbase.repository;


import com.testbase.model.RlIntervalTestDesc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface RlIntervalTestDescRepository extends JpaRepository<RlIntervalTestDesc, String> {

    @Query("SELECT r.description " +
            "FROM RlIntervalTestDesc r " +
            "WHERE r.testCode = :testCode " +
            "AND r.seqNo = :seqNo " +
            "ORDER BY r.seqNo")
    String findIntervalTestDescription(String testCode, Integer seqNo);
}

