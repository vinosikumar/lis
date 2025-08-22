package com.order.repository;

import com.order.model.RlParam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RlParamRepository extends JpaRepository<RlParam, String> {

    @Query("SELECT r.genReflPatIdYn, r.nextReferralPatId, r.refrlPatSeries, r.patientIdLength FROM RlParam r")
    Object[] findRlParamValues();

    @Modifying
    @Query("UPDATE RlParam r SET r.nextReferralPatId = :nextReferralPatId")
    void updateNextReferralPatId(@Param("nextReferralPatId") int nextReferralPatId);
}
