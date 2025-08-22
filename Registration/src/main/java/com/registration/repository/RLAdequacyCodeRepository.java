package com.registration.repository;

import com.registration.model.RLAdequacyCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface RLAdequacyCodeRepository extends JpaRepository<RLAdequacyCode, String> {

    @Query(value = "SELECT ADEQUACY_CODE FROM RL_ADEQUACY_CODE WHERE NVL(DEFAULT_YN,'N')='Y'",
            nativeQuery = true)
    Optional<String> findDefaultAdequacyCode();
}
