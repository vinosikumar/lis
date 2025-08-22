package com.result.repository;

import com.result.model.TemplateHeader;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


import java.util.List;


@Repository
public interface TemplateHeaderRepository extends JpaRepository<TemplateHeader, String> {

    @Query("SELECT a.templateName FROM TemplateHeader a WHERE a.templateCode = :templateCode")
    String findTemplateNameByCode(@Param("templateCode") String templateCode);


    @Modifying
    @Query(value = "UPDATE AM_TEMPLATE_HDR " +
            "SET EFF_STATUS = :status " +
            "WHERE TEMPLATE_CODE IN (:templateCodes)", nativeQuery = true)
    void updateStatusBulk(@Param("status") String status,
                          @Param("templateCodes") List<String> templateCodes);



}
