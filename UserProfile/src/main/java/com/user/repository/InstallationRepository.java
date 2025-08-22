package com.user.repository;

import com.user.model.Installation;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface InstallationRepository extends JpaRepository<Installation, String> {

    @Query(value = "SELECT 'Y' FROM sm_installation", nativeQuery = true)
    String getInstallationStatus();
}
