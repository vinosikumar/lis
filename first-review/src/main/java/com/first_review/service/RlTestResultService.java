package com.first_review.service;

import java.util.Map;

public interface RlTestResultService {

    Map<String, Object> getTestDetailsForComments(String specimenNo, String testCode);
}
