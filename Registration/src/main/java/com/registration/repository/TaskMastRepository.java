package com.registration.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.registration.model.TaskMast;
import java.util.Optional;

@Repository
public interface TaskMastRepository extends JpaRepository<TaskMast, Long> {
    Optional<TaskMast> findByTaskCodeAndSectionCode(String taskCode, String sectionCode);
}