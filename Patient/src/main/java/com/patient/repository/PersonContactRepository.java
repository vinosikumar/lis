package com.patient.repository;

import com.patient.model.PersonContact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for PersonContact.
 */
@Repository
public interface PersonContactRepository extends JpaRepository<PersonContact, String> {

    /**
     * Retrieves a PersonContact entity by the given person ID.
     *
     * @param personId the ID of the person for which the contact information is to be retrieved.
     * @return an Optional containing the PersonContact entity if found, or an empty Optional if no matching entity exists.
     */
    @Query(value = "SELECT * FROM MP_EXT_PER_REL_CONTACTS WHERE PERSON_ID = :personId", nativeQuery = true)
    Optional<PersonContact> findByPersonId(String personId);
}
