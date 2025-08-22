package com.patient.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.patient.model.MpParam;

public interface MpParamRepository extends JpaRepository<MpParam, String> {}
