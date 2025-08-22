package com.registration.repository;

import com.registration.dto.FetchTestCommentsDto;
import com.registration.model.AllowableCommentCode;
import com.registration.model.compositekeys.AllowableCommentCodeId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AllowableCommentCodeRepository extends JpaRepository<AllowableCommentCode, AllowableCommentCodeId> {

    @Query("SELECT new com.registration.dto.FetchTestCommentsDto(a.id.allowableCommentCode, r.resultComment) " +
            "FROM AllowableCommentCode a JOIN RlResultCommentCode r " +
            "ON a.id.allowableCommentCode = r.id.resultCommentCode " +
            "WHERE a.id.testCode = :testCode " +
            "AND a.promptCommentYn = 'Y' " +
            "AND r.id.sectionCode = :sectionCode " +
            "ORDER BY a.serialNo")
    List<FetchTestCommentsDto> fetchTestComments(
            @Param("testCode") String testCode,
            @Param("sectionCode") String sectionCode);


}
