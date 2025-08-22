package com.emlis.common.repository;

import com.emlis.common.model.RlSectionDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RlSectionDetailRepository extends JpaRepository<RlSectionDetail, String> {

    @Query("SELECT COALESCE(r.sectionInd, 'X') FROM RlSectionDetail r WHERE r.sectionCode = :sectionCode")
    String findSectionIndOrDefault(@Param("sectionCode") String sectionCode);
}
