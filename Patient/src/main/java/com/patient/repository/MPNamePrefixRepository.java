package com.patient.repository;

import com.patient.model.MPNamePrefix;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for performing CRUD operations on the MP_NAME_PREFIX table.
 */

@Repository
public interface MPNamePrefixRepository extends JpaRepository<MPNamePrefix, String> {

    @Query(value = "SELECT NAME_PREFIX, NAME_PREFIX_LOC_LANG ,PREFIX_SEX " +
        "FROM MP_NAME_PREFIX " +
        "WHERE COALESCE(EFF_STATUS, 'D') = 'E' " +
        "ORDER BY 1", nativeQuery = true)
    List<Object[]> getNamePrefix();
}
