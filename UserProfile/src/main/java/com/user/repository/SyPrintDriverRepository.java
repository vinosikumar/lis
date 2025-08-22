package com.user.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;

import com.user.model.SyPrintDriver;

public interface SyPrintDriverRepository extends JpaRepository<SyPrintDriver, String> {
    @Modifying
    @Query(value="DELETE FROM SY_PRINT_DRIVERS WHERE session_ID=:sessionId AND ADD_DATE_TIME=:addDateTime",nativeQuery = true)
    void deleteBySessionIdAndAddDateTime(@Param("sessionId") String sessionId, @Param("addDateTime") String addDateTime);
    
}
