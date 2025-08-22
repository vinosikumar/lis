package com.first_review.repository;

import com.first_review.model.AccEntityLanguage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;


@Repository
public interface AccEntityLangRepository extends JpaRepository<AccEntityLanguage, String> {

    @Query(value = "SELECT RL_MODIFY_LOG_SEQUENCE_NO.NEXTVAL   FROM DUAL ", nativeQuery = true)
    Long getSequenceNumber();

}

