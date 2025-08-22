package com.patient.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
public class ExternalPatientSearchDTO {
    @JsonProperty("extPatientId")
    private String extPatientId;

    @JsonProperty("patientName")
    private String patientName;

    @JsonProperty("locPatientName")
    private String locPatientName;

    @JsonProperty("gender")
    private String gender;

    @JsonProperty("dateOfBirth")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
    private Date dateOfBirth;

    @JsonProperty("source")
    private String source;

    @JsonProperty("prefix")
    private String prefix;

    @JsonProperty("sourcePatientId")
    private String sourcePatientId;

    @JsonProperty("description")
    private String description;

    @JsonProperty("idNo")
    private String idNo;

    @JsonProperty("inActive")
    private String inActive;

    @JsonProperty("suspended")
    private String suspended;

    @JsonProperty("deceased")
    private String deceased;

    public ExternalPatientSearchDTO() {

    }

}
