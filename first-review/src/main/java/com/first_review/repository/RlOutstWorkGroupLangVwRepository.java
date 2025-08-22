package com.first_review.repository;

import com.first_review.model.RlOutstWorkGroupLangVw;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface RlOutstWorkGroupLangVwRepository extends JpaRepository<RlOutstWorkGroupLangVw,String> {

    @Query(value = """
SELECT short_desc as description, user_marker_code as userMarkerCode
FROM rl_user_marker_lang_vw
		    WHERE operating_facility_id = :facilityId
		      AND    NVL(status, 'X') <> 'S'
		      AND language_id = :languageId
		""", nativeQuery = true)
    List<Map<String, Object>> getListOfUserMarker(@Param("facilityId") String facilityId,
                                                  @Param("languageId") String languageId);
}
