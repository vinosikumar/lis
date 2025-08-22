package com.acknowledge.repository;

import com.acknowledge.model.SyUserLangVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SyUserLangVwRepository extends JpaRepository<SyUserLangVw, String> {

    @Query("SELECT COUNT(u) " +
            "FROM SyUserLangVw u " +
            "WHERE u.facilityId = :facilityId " +
            "AND COALESCE(u.status, '!') <> 'D' " +
            "AND u.languageId = :languageId " +
            "AND u.userId = :assignTo")
    int countValidUserLang(@Param("facilityId") String facilityId,
                            @Param("languageId") String languageId,
                            @Param("assignTo") String assignTo);

}