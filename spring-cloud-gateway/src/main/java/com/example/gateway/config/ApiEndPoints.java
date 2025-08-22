package com.example.gateway.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Class to hold various service URLs loaded from the property files.
 */

@Component
@Getter
@Setter
public class ApiEndPoints {
	
    @Value("${gateway.url}")
    private String gateway;

    @Value("${facility.url}")
    private String facility;

    @Value("${order.url}")
    private String order;

    @Value("${patient.url}")
    private String patient;

    @Value("${registration.url}")
    private String registration;

    @Value("${testbase.url}")
    private String testbase;

    @Value("${userprofile.url}")
    private String userprofile;

    @Value("${acknowledge.url}")
    private String acknowledge;

    @Value("${result.url}")
    private String result;
}
