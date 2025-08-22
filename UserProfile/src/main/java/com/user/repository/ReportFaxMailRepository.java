package com.user.repository;

import com.user.model.SyOnlinePrint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReportFaxMailRepository extends JpaRepository<SyOnlinePrint, Long> {




@Query(value = " SELECT *  " +
        "          FROM SY_ONLINE_PRINT_ID " +
        "         WHERE (MODULE_ID = LTRIM (RTRIM (:moduleId)) OR MODULE_ID IS NULL) " +
        "           AND ONLINE_PRINT_NAME = LTRIM (RTRIM (:reportId)) ", nativeQuery = true)
    Optional<SyOnlinePrint> findByModuleIdAndReportId(@Param("moduleId") String moduleId,
                                                      @Param("reportId") String reportId);

}
