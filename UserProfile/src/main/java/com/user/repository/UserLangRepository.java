package com.user.repository;

import com.user.model.UserInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserLangRepository extends JpaRepository<UserInfo, Long> {

    @Query(value = "SELECT COUNT(*) FROM SY_USER_LANG_VW WHERE FACILITY_ID = :facilityId " +
        "AND COALESCE(STATUS, '!') != 'D' " +
        "AND LANGUAGE_ID = :languageId " +
        "AND USER_ID = :userId", nativeQuery = true)
    int countValidUser(@Param("facilityId") String facilityId,
                       @Param("languageId") String languageId,
                       @Param("userId") String userId);
}
