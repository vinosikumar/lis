package com.acknowledge.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "sm_db_info")
public class SmDbInfo {

    @Id
    @Column(name = "USER_ID", nullable = false)
    private String userId;

    @Column(name = "PASSWORD")
    private String password;

    @Column(name = "CONNECT_STRING")
    private String connectString;

    @Column(name = "DB_DRIVER")
    private String dbDriver;

    @Column(name = "EJB_CONNECT_STRING")
    private String ejbConnectString;

    @Column(name = "REPORT_CONNECT_STRING")
    private String reportConnectString;

    @Column(name = "REPORT_SERVER")
    private String reportServer;

    @Column(name = "REPORT_BASE_DIR")
    private String reportBaseDir;

    @Column(name = "DIR_PATH_SEPARATOR")
    private String dirPathSeparator;

    @Column(name = "PAT_PHOTO_FTP_PATH")
    private String patPhotoFtpPath;

    @Column(name = "PAT_PHOTO_HTTP_PATH")
    private String patPhotoHttpPath;

    @Column(name = "PAT_PHOTO_OS_PATH")
    private String patPhotoOsPath;

    @Column(name = "CONNECTION_POOL_YN")
    private String connectionPoolYn;

    @Column(name = "REPORT_SERVER_3F")
    private String reportServer3f;

    @Column(name = "REPORT_SSL_YN")
    private String reportSslYn;

    @Column(name = "REPORT_DIR")
    private String reportDir;
}