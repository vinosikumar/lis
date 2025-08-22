package com.result.repository;

import com.result.model.OleResultText;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OleResultTextRepository extends JpaRepository<OleResultText, Long> {

    @Query("SELECT COUNT(r) FROM OleResultText r " +
            "WHERE r.patientId = :patientId " +
            "AND r.specimenNo = :specimenNo " +
            "AND r.operatingFacilityId = :facilityId " +
            "AND r.groupTestCode = :groupTestCode " +
            "AND r.testCode = :testCode")
    int countByCriteria(@Param("patientId") String patientId,
                         @Param("specimenNo") String specimenNo,
                         @Param("facilityId") String facilityId,
                         @Param("groupTestCode") String groupTestCode,
                         @Param("testCode") String testCode);

    @Query(value = """
        SELECT 
            LIST_SRL_NO,
            LIST_ELMT_LABEL,
            LIST_ELMT_VALUE,
            LIST_REF,
            SUBSTR(LIST_REF, INSTR(LIST_REF, '#') + 1, (INSTR(LIST_REF, '#', 1, 2) - INSTR(LIST_REF, '#') - 1)) AS BLK,
            ITEM
        FROM SM_LIST_ITEM_LANG_VW
        WHERE LIST_REF LIKE :functionId || '%'
          AND LANGUAGE_ID = :languageId
          AND SUBSTR(LIST_REF, 1, INSTR(LIST_REF, '#') - 1) = :functionId
        ORDER BY LIST_REF, LIST_SRL_NO
    """, nativeQuery = true)
    List<Object[]> findListItemsNative(@Param("functionId") String functionId, @Param("languageId") String languageId);

    @Query("SELECT COUNT(r) FROM OleResultText r " +
            "WHERE r.patientId = :patientId " +
            "AND r.specimenNo = :specimenNo " +
            "AND r.operatingFacilityId = :facilityId")
    int countByPatientIdAndSpecimenNoAndFacilityId(@Param("patientId") String patientId,
                                                    @Param("specimenNo") String specimenNo,
                                                    @Param("facilityId") String facilityId);


    @Query("SELECT COUNT(r) FROM RlOleResultText r WHERE r.patientId = :patientId AND r.specimenNo = :specimenNo AND r.operatingFacilityId = :facilityId AND r.groupTestCode = :groupTestCode AND r.testCode = :testCode")
    int countByPatientAndSpecimenAndFacilityAndGroupTestAndTestCode(
            @Param("patientId") String patientId,
            @Param("specimenNo") String specimenNo,
            @Param("facilityId") String facilityId,
            @Param("groupTestCode") String groupTestCode,
            @Param("testCode") String testCode
    );

    Optional<String> findTemplateNameBySpecimenNo(Long specimenNo);

}
