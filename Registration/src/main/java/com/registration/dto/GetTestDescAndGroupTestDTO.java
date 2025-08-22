package com.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetTestDescAndGroupTestDTO {

    private String groupTestYn;
    private String testDesc;
    private String inhibitYn;

}
