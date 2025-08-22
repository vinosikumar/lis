package com.result.service;

import com.result.dto.FlPreQueryDto;
import com.result.dto.SpecimenDetailsDTO;

import java.io.IOException;
import java.util.Map;

public interface FirstLevelReviewTriggerService {

    void preQuery(FlPreQueryDto flPreQueryDto, Map<String,Object> result, String requestFlag) throws IOException, InterruptedException;
    SpecimenDetailsDTO postQuery(FlPreQueryDto flPreQueryDto, Map<String,Object> result) throws IOException, InterruptedException;
}
