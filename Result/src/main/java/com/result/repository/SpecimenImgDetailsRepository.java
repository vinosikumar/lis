package com.result.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Modifying;

import com.result.model.SpecimenImageDetails;

import java.util.List;


@Repository
public interface SpecimenImgDetailsRepository extends JpaRepository<SpecimenImageDetails, Long> {
	@Query("SELECT to_char(max(modifiedDate)) FROM SpecimenImageDetails WHERE specimenNo = :specimenNo AND testCode = :testCode AND operatingFacilityId = :facilityId")
	String getImageDateBySpecimenNumber(@Param("specimenNo")String specimenNo,@Param("testCode") String testCode,@Param("facilityId")String facilityId);

	@Query(value = "SELECT RL_SPEC_IMAGE_SEQ.NEXTVAL from dual", nativeQuery = true)
	Long getImageSeq();

	@Query(value = "select NVL (count(*), 0) from SM_FUNCTION_CONTROL a ,sm_site_param b where a.site_id=b.customer_id and a.FUNCTIONALITY_ID='RL_SLASH_WITH_IMG_FILE_NAME'", nativeQuery = true)
	Long getImagePathCheck();

	@Query("SELECT COUNT(r) > 0 FROM SpecimenImageDetails r WHERE r.interfaceFileId = :interfaceFileId")
	boolean existsByInterfaceFileId(@Param("interfaceFileId") String interfaceFileId);

	@Modifying
	@Transactional
	@Query("DELETE FROM SpecimenImageDetails r WHERE r.interfaceFileId = :fileName")
	void deleteBySpecimenNoAndFileName(@Param("fileName") String fileName);

	@Query(value = """
        SELECT img.TEST_CODE, img.INTERFACE_FILE_ID 
        FROM RL_SPECIMEN_IMAGE_DTLS img
        WHERE img.OPERATING_FACILITY_ID = :facilityId 
          AND img.SPECIMEN_NO = :specimenNo
          AND img.TEST_CODE IN (
              SELECT DISTINCT test.TEST_CODE
              FROM RL_TEST_RESULT test
              WHERE test.SPECIMEN_NO = :specimenNo 
                AND test.OPERATING_FACILITY_ID = :facilityId 
                AND test.PATIENT_ID = :patientId 
                AND test.SECTION_CODE = :sectionCode
          )
        """, nativeQuery = true)
	List<Object[]> getImageNamesForTestCodes(@Param("specimenNo") String specimenNo,
											 @Param("facilityId") String facilityId,
											 @Param("patientId") String patientId,
											 @Param("sectionCode") String sectionCode);

}
