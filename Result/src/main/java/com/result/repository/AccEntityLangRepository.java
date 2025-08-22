package com.result.repository;

import com.result.model.AccEntityLanguage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccEntityLangRepository extends JpaRepository<AccEntityLanguage, String> {

    @Query("SELECT a.accEntityName FROM AccEntityLanguage a WHERE a.accEntityId = :facilityId AND a.languageId = :languageId")
    String findAccEntityNameByFacilityIdAndLanguageId(@Param("facilityId") String facilityId,
                                                      @Param("languageId") String languageId);

    Optional<AccEntityLanguage> findByAccEntityIdAndLanguageId(String accEntityId, String languageId);

    @Query(value = "SELECT RL_MODIFY_LOG_SEQUENCE_NO.NEXTVAL   FROM DUAL ", nativeQuery = true)
    Long getSequenceNumber();

}

