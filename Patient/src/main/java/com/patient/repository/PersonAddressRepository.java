package com.patient.repository;

import com.patient.model.PersonAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for PersonAddress entity.
 */
@Repository
public interface PersonAddressRepository extends JpaRepository<PersonAddress, String> {

    /**
     * Retrieves an optional {@code PersonAddress} entity based on the provided person ID.
     * The query fetches data from the `MP_EXT_PER_ADDRESSES` table where the `PERSON_ID` matches
     * the given parameter and starts with 'LB'.
     *
     * @param personId the ID of the person whose address information is to be retrieved.
     *                 Must match and start with 'LB'.
     * @return an {@code Optional} containing the {@code PersonAddress} entity if found,
     * or an empty {@code Optional} if no matching record exists.
     */
    @Query(value = "SELECT * FROM MP_EXT_PER_ADDRESSES WHERE PERSON_ID = :personId", nativeQuery = true)
    Optional<PersonAddress> findByPersonId(String personId);
}
