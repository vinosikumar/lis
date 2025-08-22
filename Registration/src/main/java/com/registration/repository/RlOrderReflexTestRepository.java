package com.registration.repository;

import com.registration.dto.ReflexTestDTO;
import com.registration.model.RlOrderReflexTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RlOrderReflexTestRepository extends JpaRepository<RlOrderReflexTest, String> {

  @Query("SELECT r.reflexTestCode FROM RlOrderReflexTest r WHERE r.testCode = :testCode")
  List<String> findReflexTestCodeByTestCode(@Param("testCode") String testCode);

  @Query("SELECT new com.registration.dto.ReflexTestDTO(r.reflexTestCode, COALESCE(r.billYn, 'N')) " +
          "FROM RlOrderReflexTest r " +
          "WHERE r.testCode = :groupTestCode")
  List<ReflexTestDTO> findReflexTestsByGroupTestCode(@Param("groupTestCode") String groupTestCode);


}
