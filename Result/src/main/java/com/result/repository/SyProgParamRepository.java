package com.result.repository;

import com.result.model.compositekeys.SyProgParamId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.result.model.SyProgParam;
import jakarta.transaction.Transactional;


public interface SyProgParamRepository extends JpaRepository<SyProgParam, SyProgParamId> {

	@Modifying
	@Transactional
    @Query("INSERT INTO SyProgParam (id.operatingFacilityId, id.pgmId, id.sessionId, pgmDate, param1, param2, param3, param4, param5, param6) "
			+ "VALUES (:facilityId, :pgmId, :sessionId, :pgmDate, :param1, :param2, :param3, :param4, :param5, :param6)")
    void insertData(String facilityId, String pgmId, String sessionId, String pgmDate, String param1, String param2,
                    String param3, String param4, String param5, String param6);


	@Modifying
	@Transactional
	@Query(value = "INSERT INTO SY_PROG_PARAM " + "(OPERATING_FACILITY_ID, PGM_ID, SESSION_ID, PGM_DATE, "
			+ "PARAM1, PARAM2, PARAM3, PARAM4, PARAM5, PARAM6, PARAM25) "
			+ "VALUES (:facilityId, 'RLRRSENQ', :sessionId, TO_CHAR(SYSDATE + (2/86400), 'DDMMYYHH24MISS'), "
			+ ":patientId, TO_CHAR(:specimenNo), :printDestn, " + ":user, :sectionCode, 'N', 'R')", nativeQuery = true)
	void insertSyProgParam(String facilityId, String sessionId, String patientId, String specimenNo, String printDestn,
			String user, String sectionCode);
	

    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO SY_PROG_PARAM 
            (OPERATING_FACILITY_ID, PGM_ID, SESSION_ID, PGM_DATE,
             PARAM1, PARAM2, PARAM3, PARAM4, PARAM5, PARAM6, PARAM12, PARAM16) 
            VALUES 
            (:facilityId, 'RLRRSENQ', :sessionId, TO_CHAR(:pgmDate, 'DDMMYYHH24MISS'),
             :patientId, TO_CHAR(:specimenNo), :printDestn, :user, :sectionCode, 'N', 'Y', :email)
            """, nativeQuery = true)
	void insertSyProgParam(@Param("facilityId") String facilityId, @Param("sessionId") String sessionId,
			@Param("pgmDate") String pgmDate, @Param("patientId") String patientId,
			@Param("specimenNo") String specimenNo, @Param("printDestn") String printDestn, @Param("user") String user,
			@Param("sectionCode") String sectionCode, @Param("email") String email);
    

    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO SY_PROG_PARAM 
            (OPERATING_FACILITY_ID, PGM_ID, SESSION_ID, PGM_DATE,
             PARAM1, PARAM2, PARAM3, PARAM4, PARAM5, PARAM6) 
            VALUES 
            (:facilityId, 'RLRRSENQ', :sessionId, TO_CHAR(:pgmDate, 'DDMMYYHH24MISS'),
             :patientId, TO_CHAR(:specimenNo), :printDestn, :user, :sectionCode, 'N')
            """, nativeQuery = true)
	void insertSyProgParam(@Param("facilityId") String facilityId, @Param("sessionId") String sessionId,
			@Param("pgmDate") String pgmDate, @Param("patientId") String patientId,
			@Param("specimenNo") String specimenNo, @Param("printDestn") String printDestn, @Param("user") String user,
			@Param("sectionCode") String sectionCode);


	@Modifying
	@Transactional
	@Query(value = """
        INSERT INTO SY_PROG_PARAM (
            OPERATING_FACILITY_ID, PGM_ID, SESSION_ID, PGM_DATE,
            PARAM1, PARAM2, PARAM3, PARAM4, PARAM5, PARAM6, PARAM7, PARAM25
        )
        SELECT :facilityId, :pgmId, :sessionId, :pgmDate,
               :param1, :param2, :param3, :param4, :param5, :param6, :param7, :param25
        FROM DUAL
        WHERE NOT EXISTS (
            SELECT 1 FROM SY_PROG_PARAM
            WHERE OPERATING_FACILITY_ID = :facilityId
              AND PGM_ID = :pgmId
              AND SESSION_ID = :sessionId
        )
        """, nativeQuery = true)
	int insertIfNotExists(
			@Param("facilityId") String facilityId,
			@Param("pgmId") String pgmId,
			@Param("sessionId") Long sessionId,
			@Param("pgmDate") String pgmDate,
			@Param("param1") String param1,
			@Param("param2") String param2,
			@Param("param3") String param3,
			@Param("param4") String param4,
			@Param("param5") String param5,
			@Param("param6") String param6,
			@Param("param7") String param7,
			@Param("param25") String param25
	);


}
