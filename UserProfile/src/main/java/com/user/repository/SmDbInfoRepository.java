package com.user.repository;

import com.user.model.SmDbInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SmDbInfoRepository extends JpaRepository<SmDbInfo,String> {


    @Query(value = "select REPORT_SERVER_3f||'?','%'||REPLACE(SUBSTR(DUMP (:l_conn_string, 16), INSTR (DUMP (:l_conn_string, 16), ': ') + 2), ',', '%'), NVL(REPORT_SSL_YN,'N') " +
            " from sm_db_info ", nativeQuery = true)

    Object[] findReportServerInfo( @Param("l_conn_string") String l_conn_string);


}
