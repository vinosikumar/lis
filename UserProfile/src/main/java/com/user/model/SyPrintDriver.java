package com.user.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "SY_PRINT_DRIVERS")
@Data
public class SyPrintDriver {
    @Id
    @Column(name = "SESSION_ID", length = 15)
    private String sessionId;
    @Column(name = "ADD_DATE_TIME", length = 30)
    private String addDateTime;
    @Column(name = "PRINTER_DRIVER", length = 60)
    private String printerDriver;
    @Column(name = "PRINTER_NAME", length = 60)
    private String printerName;
    @Column(name = "DEST_PORT_NAME", length = 60)
    private String destPortName;
    @Column(name = "NUM_OF_PAGES")
    private Integer numOfPages;
    @Column(name = "ERROR_TEXT", length = 500)
    private String errorText;
}
