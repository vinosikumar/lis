package com.patient.repository;

import com.patient.model.IpAdmissionTypeLangVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IpAdmissionTypeLangVwRepository extends JpaRepository<IpAdmissionTypeLangVw, String> {

    @Query("SELECT i.shortDesc FROM IpAdmissionTypeLangVw i " +
            "WHERE i.admissionTypeCode = :admissionTypeCode " +
            "AND i.languageId = :languageId")
    String findAdmissionTypeDesc(@Param("admissionTypeCode") String admissionTypeCode,
                                 @Param("languageId") String languageId);
}

