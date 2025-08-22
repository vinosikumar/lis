package com.registration.repository;

import com.registration.model.InstrumentLabelPrint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InstrumentLabelPrintRepository extends JpaRepository<InstrumentLabelPrint, String> {

  @Query(value = """
        SELECT RL_ONLINE_INSTRUMENT.instrument_code
        FROM RL_INSTRUMENT_LABEL_PRINT, RL_ONLINE_INSTRUMENT 
        WHERE RL_INSTRUMENT_LABEL_PRINT.operating_facility_id = :facilityId
        AND RL_INSTRUMENT_LABEL_PRINT.ws_no = :wsNo
        AND RL_ONLINE_INSTRUMENT.SECTION_CODE = :sectionCode
        AND RL_INSTRUMENT_LABEL_PRINT.instrument_code = RL_ONLINE_INSTRUMENT.instrument_code
        AND RL_INSTRUMENT_LABEL_PRINT.operating_facility_id = RL_ONLINE_INSTRUMENT.operating_facility_id
        AND NVL(RL_ONLINE_INSTRUMENT.download_yn, 'N') = 'Y'
        AND (
            (:moduleId = 'OR' AND NVL(RL_INSTRUMENT_LABEL_PRINT.coll_label_yn, 'N') = 'Y') 
            OR 
            (:moduleId = 'RL' AND NVL(RL_INSTRUMENT_LABEL_PRINT.spec_label_yn, 'N') = 'Y')
        )
        """, nativeQuery = true)
  List<String> findInstrumentCodes(
      @Param("facilityId") String facilityId,
      @Param("wsNo") String wsNo,
      @Param("sectionCode") String sectionCode,
      @Param("moduleId") String moduleId
  );
  
  @Query(value = """
          SELECT COUNT(*)
          FROM RL_TEST_CODE
          WHERE NVL(SLIDE_LABEL_YN,'N') = 'Y'
          AND TEST_CODE IN (SELECT TEST_CODE 
                          FROM RL_REQUEST_DETAIL
                          WHERE SPECIMEN_NO = :specimenNo
                          AND OPERATING_FACILITY_ID = :facilityId)
          """, nativeQuery = true)
  Long countTestCodesWithSlideLabel(
                  @Param("specimenNo") String specimenNo,
                  @Param("facilityId") String facilityId);

  @Query(value = """
                  SELECT NVL(reg_possible_before_coll_yn, 'N'),
                      NVL(reflex_susp_test_yn, 'Y'),
                      NVL(reflex_non_perfm_test_yn, 'Y'),
                      NVL(label_print_foregnd_yn, 'N'),
                      NVL(direct_registration_yn, 'N'),
                      NVL(reg_possible_before_disp_yn, 'N'),
                      NVL(MAX_PERIOD_AHEAD_REGN_OP,0),
                      NVL(MAX_PERIOD_AHEAD_REGN_AE,0),
                      NVL(PREV_IP_ENCOUNTER_ALLOWED,0),
                      NVL(bl_sample_task_yn, 'N'),
                      NVL(ALLOW_REGN_IF_DISCH_BILL_GENTD,'N')
                  FROM RL_PARAM_FOR_FACILITY
                  WHERE operating_facility_id = :facilityId
                  """, nativeQuery = true)
  List<Object[]> findFacilityParameters(@Param("facilityId") String facilityId);
  
  @Query(value = """
          SELECT COUNT(*)
          FROM RL_TEST_CODE
          WHERE NVL(ALIQUOT_LABEL_YN,'N') = 'Y'
          AND TEST_CODE IN (SELECT TEST_CODE 
                          FROM RL_REQUEST_DETAIL
                          WHERE SPECIMEN_NO = :specimenNo
                          AND OPERATING_FACILITY_ID = :facilityId)
          """, nativeQuery = true)
  Long countTestCodesWithAliquotLabel(
          @Param("specimenNo") String specimenNo,
          @Param("facilityId") String facilityId);
  
  @Query(value = """
          SELECT RL_ONLINE_INSTRUMENT.instrument_code,
          NVL(RL_INSTRUMENT_LABEL_PRINT.spec_label_yn, 'N') AS spec_label_yn,
          NVL(RL_INSTRUMENT_LABEL_PRINT.aliquot_label_yn, 'N') AS aliquot_label_yn,
          NVL(RL_INSTRUMENT_LABEL_PRINT.slide_label_yn, 'N') AS slide_label_yn
          FROM RL_INSTRUMENT_LABEL_PRINT, RL_ONLINE_INSTRUMENT
          WHERE RL_INSTRUMENT_LABEL_PRINT.operating_facility_id = :facilityId
          AND RL_INSTRUMENT_LABEL_PRINT.ws_no = :wsNo
          AND RL_INSTRUMENT_LABEL_PRINT.instrument_code = RL_ONLINE_INSTRUMENT.instrument_code
          AND RL_INSTRUMENT_LABEL_PRINT.operating_facility_id = RL_ONLINE_INSTRUMENT.operating_facility_id
          AND NVL(RL_ONLINE_INSTRUMENT.download_yn, 'N') = 'Y'
          """, nativeQuery = true)
  List<Object[]> findInstrumentLabelDetails(
          @Param("facilityId") String facilityId,
          @Param("wsNo") String wsNo);
  
  @Query(value = """
          SELECT NVL(printer_type, '1')
          FROM SY_ONLINE_PRINT_ID
          WHERE module_id = 'RL'
          AND online_print_name = :printName
          """, nativeQuery = true)
  String findPrinterType(@Param("printName")String printName);
  
  @Query(value = """
          SELECT NVL(TRANSACTION_BASED_YN, 'N') AS transaction_based_yn,
          NVL(FACILITY_BASED_YN, 'N') AS facility_based_yn
          FROM sy_online_print_id
          WHERE MODULE_ID = 'RL'
          AND ONLINE_PRINT_NAME = :programId
          """, nativeQuery = true)
  List<Object[]> findTransactionAndFacilityBasedYn(@Param("programId") String programId);
  
  @Query(value = """
          SELECT NVL(NUM_OF_COPIES, 1)
          FROM SY_ONLINE_PRINT_ROUTING
          WHERE ONLINE_PRINT_NAME = 'RLRSPCLB'
          AND WS_NO = :wsNo
          AND FACILITY_ID = :facilityId
          AND ((DEST_LOCN_TYPE = 'O' AND DEST_LOCN_CODE = :sectionCode)
          OR (DEST_LOCN_TYPE = :sourceType AND DEST_LOCN_CODE = :sourceCode))
          """, nativeQuery = true)
  Integer findNumberOfCopies(
          @Param("wsNo") String wsNo,
          @Param("facilityId") String facilityId,
          @Param("sectionCode") String sectionCode,
          @Param("sourceType") String sourceType,
          @Param("sourceCode") String sourceCode);
  
  @Query(value = """
          SELECT NVL(NUM_OF_COPIES, 1)
          FROM SY_ONLINE_PRINT_ROUTING
          WHERE ONLINE_PRINT_NAME = 'RLRSPCHS'
          AND WS_NO = :wsNo
          AND FACILITY_ID = :facilityId
          AND ((DEST_LOCN_TYPE = 'O' AND DEST_LOCN_CODE = :sectionCode)
          OR (DEST_LOCN_TYPE = :sourceType AND DEST_LOCN_CODE = :sourceCode))
          """, nativeQuery = true)
  Integer findNumberOfCopiesForRLRSPCHS(
          @Param("wsNo") String wsNo,
          @Param("facilityId") String facilityId,
          @Param("sectionCode") String sectionCode,
          @Param("sourceType") String sourceType,
          @Param("sourceCode") String sourceCode);

  @Query(value = """
          SELECT COUNT(1)
          FROM SM_FUNCTION_CONTROL
          WHERE FUNCTIONALITY_ID = 'HISTOLABEL_PRT'
          """, nativeQuery = true)
  Integer findHistoLabelCount();

  @Query(value = "SELECT COUNT(*) " +
          "            FROM SM_FUNCTION_CONTROL,SM_SITE_PARAM " +
          "            WHERE SM_FUNCTION_CONTROL.SITE_ID=SM_SITE_PARAM.CUSTOMER_ID " +
          "          AND MODULE_ID='RL' " +
          "            AND FUNCTIONALITY_ID = 'RL_DUPLICATE_TEST' ", nativeQuery = true
         )
  Long getDuplicateTests();

  @Query(value = """
        SELECT NVL(VALUE_1, 'N')
        FROM SM_FUNCTION_CONTROL, SM_SITE_PARAM
        WHERE SM_FUNCTION_CONTROL.SITE_ID = SM_SITE_PARAM.CUSTOMER_ID
          AND MODULE_ID = 'RL'
          AND FUNCTIONALITY_ID = 'CATEGORY_NUM_GEN'
        """, nativeQuery = true)
  String getCategoryNo();
}