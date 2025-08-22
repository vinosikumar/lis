package com.result.repository;

import com.result.model.RlReqCommentForTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RlReqCommentForTestRepository extends JpaRepository<RlReqCommentForTest, String> {

    @Query("SELECT COUNT(r) FROM RlReqCommentForTest r WHERE r.testCode = :testCode AND r.requestCommentCode IN :requestCommentCodes")
    int countByTestCodeAndRequestCommentCodeIn(@Param("testCode") String testCode,
                                               @Param("requestCommentCodes") List<String> requestCommentCodes);
}
