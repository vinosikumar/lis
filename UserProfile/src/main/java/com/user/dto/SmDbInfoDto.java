package com.user.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SmDbInfoDto {

    private String userId;
    private String password;
    private String connectString;
    private String dbDriver;
    private String ejbConnectString;
    private String reportConnectString;
    private String reportServer;
    private String reportBaseDir;
    private String dirPathSeparator;
    private String patPhotoFtpPath;
    private String patPhotoHttpPath;
    private String patPhotoOsPath;
    private String connectionPoolYn;
    private String reportServer3f;
    private String reportSslYn;
    private String reportDir;
}
