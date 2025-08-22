package com.result.repository;

import com.result.model.compositekeys.OnlineReportsId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.result.model.OnlineReports;

import java.util.List;

public interface OnlineReportsRepository extends JpaRepository<OnlineReports, OnlineReportsId> {

    @Query("SELECT o.printReqdYn FROM OnlineReports o WHERE o.id.operatingFacilityId IN (:facilityId, '*A') "
            + "AND o.id.sourceType = :printDestnType AND o.id.sourceCode = '*A'")
    String findPrintReqdYn(@Param("facilityId") String facilityId, @Param("printDestnType") String printDestnType);

   

    @Query(value = "SELECT PRINT_REQD_YN " +
            "              FROM RL_ONLINE_REPORTS " +
            "             WHERE OPERATING_FACILITY_ID = :facilityId " +
            "               AND SOURCE_TYPE = :printDestinationType " +
            "               AND SOURCE_CODE = :sourceCode", nativeQuery = true)
    String getMPrintRequiredYn(@Param("facilityId") String facilityId, @Param("printDestinationType") String printDestinationType,
                            @Param("sourceCode") String sourceCode);


//     String findPrintReqdYnByIdOperatingFacilityIdInAndIdSourceTypeAndIdSourceCode(List<String> operatingFacilityIds,
//                                                                                   String sourceType, String sourceCode);
//
//      String findPrintReqdYnByIdOperatingFacilityIdAndIdSourceTypeAndIdSourceCode(String facilityId, String sourceType,
//			String sourceCode);
	
	// Fetch `PRINT_REQD_YN` for a specific facility, source type, and source code
	@Query("SELECT r.printReqdYn FROM OnlineReports r WHERE r.id.operatingFacilityId = :facilityId "
			+ "AND r.id.sourceType = :printDestType AND r.id.sourceCode = :sourceCode")
	String findPrintReqdYn(@Param("facilityId") String facilityId, @Param("printDestType") String printDestType,
			@Param("sourceCode") String sourceCode);

	// Fetch `PRINT_REQD_YN` when facility ID is either the given one or '*A'
	@Query(value = "SELECT PRINT_REQD_YN FROM RL_ONLINE_REPORTS "
			+ "WHERE OPERATING_FACILITY_ID IN (:facilityId, '*A') "
			+ "AND SOURCE_TYPE = :printDestType AND SOURCE_CODE = '*A'", nativeQuery = true)
	String findAllPrintReqdYn(@Param("facilityId") String facilityId, @Param("printDestType") String printDestType);

	// Fetch `PRINT_REQD_YN` for multiple facility IDs
	@Query("SELECT r.printReqdYn FROM OnlineReports r WHERE r.id.operatingFacilityId IN :facilityIds "
			+ "AND r.id.sourceType = :printDestType AND r.id.sourceCode = :sourceCode")
	String findPrintReqdYnByFacilityIds(@Param("facilityIds") List<String> facilityIds,
			@Param("printDestType") String printDestType, @Param("sourceCode") String sourceCode);
}
