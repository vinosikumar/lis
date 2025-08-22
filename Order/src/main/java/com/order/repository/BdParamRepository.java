package com.order.repository;

import com.order.dto.BdParamDTO;
import com.order.model.BdParam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface BdParamRepository extends JpaRepository<BdParam, Long> {

    Optional<String> findTopByOrderByReferralNextNumAsc();

    @Modifying
    @Query("UPDATE BdParam b SET b.referralNextNum = :referralNextNum")
    void updateReferralNextNum(@Param("referralNextNum") int referralNextNum);

    @Query("SELECT new com.order.dto.BdParamDTO(b.defaultConsCode, b.defaultSrcCode) FROM BdParam b")
    BdParamDTO findDefaultConsultantAndSourceCode();

}
