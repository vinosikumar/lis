package com.order.repository;


import com.order.model.RlScreenUnitsOutstand;
import com.order.model.compositekeys.RlScreenUnitsOutstandId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RlScreenUnitsOutstandRepository extends JpaRepository<RlScreenUnitsOutstand, RlScreenUnitsOutstandId> {

    @Query(value = """
        SELECT A.OPERATING_FACILITY_ID, A.UNIT_NO, A.PRODUCT_CODE, A.PAT_DONOR_ID, 
               A.BT_BD_INDICATOR, A.SAMPLE_TYPE, A.ADDED_BY_ID, A.MODIFIED_BY_ID, 
               A.ADDED_DATE, A.MODIFIED_DATE, A.ADDED_AT_WS_NO, A.MODIFIED_AT_WS_NO, 
               A.ADDED_FACILITY_ID, A.MODIFIED_FACILITY_ID 
        FROM rl_screen_units_outstand A 
        WHERE A.unit_no = :ndSpecimenNo
          AND (A.UNIT_NO, A.PRODUCT_CODE) IN (
              (SELECT C.UNIT_NO, C.PRODUCT_CODE 
               FROM BD_LAB_SCREEN_GROUP_DTL C
               WHERE C.UNIT_NO = A.UNIT_NO 
                 AND C.PRODUCT_CODE = A.PRODUCT_CODE 
                 AND C.OPERATING_FACILITY_ID = A.OPERATING_FACILITY_ID 
                 AND C.performing_facility_id = :pFacilityId
                 AND NVL(C.STATUS, 'RO') = 'RO')
              UNION 
              (SELECT D.UNIT_NO, D.PRODUCT_CODE 
               FROM BT_LAB_SCREEN_GROUP_DTL D
               WHERE D.UNIT_NO = A.UNIT_NO 
                 AND D.PRODUCT_CODE = A.PRODUCT_CODE 
                 AND D.OPERATING_FACILITY_ID = A.OPERATING_FACILITY_ID 
                 AND D.performing_facility_id = :pFacilityId
                 AND NVL(D.STATUS, 'RO') = 'RO')
          )
        """, nativeQuery = true)
    List<RlScreenUnitsOutstand> findByUnitNoAndFacilityId(
            @Param("ndSpecimenNo") String ndSpecimenNo,
            @Param("pFacilityId") String pFacilityId
    );

}
