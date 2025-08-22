package com.order.repository;

import com.order.dto.BtParamDTO;
import com.order.model.BtParam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface BtParamRepository extends JpaRepository<BtParam, Long>{

    @Query("SELECT new com.order.dto.BtParamDTO(b.sourceCode, b.consultantCode) FROM BtParam b")
    BtParamDTO findSourceAndConsultantCode();

}