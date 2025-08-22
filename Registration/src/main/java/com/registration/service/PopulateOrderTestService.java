package com.registration.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface PopulateOrderTestService {

  List<Map<String, Object>> populateOrderTests(String orderId, String orderTypeCode,
      String sectionCode, String languageId, String facilityId, String applicationVersion,
      String testCode) throws IOException, InterruptedException;


   String getCatalogFromTests(String vTestCode) throws IOException, InterruptedException;
  Map<String, String> checkInReferOutForVStat(String vTestCode, String facilityId);
    String getOrderCatalogFromTest(String vTestCode);

  void updateOrderLineStatusReq(String specimenNo, String orderId, String orderTypeCode, String testCode, String mordStatus, String cancelReason, String userId, String workStationNumber);
}
