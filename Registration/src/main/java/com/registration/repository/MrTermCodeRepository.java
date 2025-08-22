package com.registration.repository;

import com.registration.model.MrTermCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MrTermCodeRepository extends JpaRepository<MrTermCode, String> {
    Optional<MrTermCode> findByTermSetIdAndTermCode(String termSetId, String termCode);
}
