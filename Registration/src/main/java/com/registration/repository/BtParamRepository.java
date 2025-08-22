package com.registration.repository;

import com.registration.model.BtParam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BtParamRepository extends JpaRepository<BtParam, Long> {

	@Query("SELECT b.timePerForSpecInHrs FROM BtParam b")
	Optional<Integer> findTimePerForSpecInHrs();

}
