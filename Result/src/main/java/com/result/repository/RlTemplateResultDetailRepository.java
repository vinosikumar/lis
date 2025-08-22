package com.result.repository;

import com.result.model.RlTemplateResultDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.*;

@Repository
public interface RlTemplateResultDetailRepository extends JpaRepository<RlTemplateResultDetail, Long> {



    @Query("select r.id.dataItemCode as dataItemCode,  r.dataItemText as dataItemText from RlTemplateResultDetail r where r.id.testCode = :testCode and r.id.specimenNo= :specimenNo ORDER BY r.id.dataItemSeq ASC")
    List<Map<String, Object>> findDataItemCodeByTestCode(@Param("testCode") String testCode, @Param("specimenNo") Long specimenNo);


    @Query(
            value = "SELECT COUNT(*) " +
                    "FROM rl_template_result_detail " +
                    "WHERE specimen_no = :specimenNo " +
                    "AND test_code = :testCode",
            nativeQuery = true
    )
    long countBySpecimenNoAndTestCodeNative(@Param("specimenNo") Long specimenNo,
                                            @Param("testCode") String testCode);

    @Modifying
    @Query(value = """
    UPDATE RL_TEMPLATE_RESULT_DETAIL rtrd
    SET rtrd.MODIFIED_AT_WS_NO = :wsNo,
        rtrd.MODIFIED_BY_ID = :userId,
        rtrd.DATA_ITEM_TEXT = :dataText,
        rtrd.MODIFIED_DATE = :modifiedDate
    WHERE rtrd.SPECIMEN_NO = :specimenNo
      AND rtrd.TEST_CODE = :testCode
      AND rtrd.DATA_ITEM_CODE = :dataItemCode
""", nativeQuery = true)
    int updateTemplateResultDetail(@Param("wsNo") String wsNo,
                                   @Param("userId") String userId,
                                   @Param("dataText") String dataText,
                                   @Param("modifiedDate") Date modifiedDate,
                                   @Param("specimenNo") Long specimenNo,
                                   @Param("testCode") String testCode,
                                   @Param("dataItemCode") String dataItemCode);


    List<RlTemplateResultDetail> findAllByIdSpecimenNoAndIdTestCode(@NotNull(message = "Specimen number is required") Long specimenNo, @NotBlank(message = "Test Code is required") String testCode);
}
