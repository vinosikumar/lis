package com.result.repository;

import com.result.model.TemplateDetail;
import com.result.model.compositekeys.TemplateDetailId;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Repository
public interface TemplateDetailRepository extends JpaRepository<TemplateDetail, TemplateDetailId> {

    List<TemplateDetail> findAllByIdTemplateCode(String templateCode);

    @Query("SELECT d.id.dataItemCode as dataItemCode FROM TemplateDetail d WHERE d.id.templateCode = :templateCode and d.effStatus = 'E' ORDER BY d.id.dataItemSeq ASC")
    List<Map<String, Object>> findDataItemCodesByTemplateCode(@Param("templateCode") String templateCode);
}