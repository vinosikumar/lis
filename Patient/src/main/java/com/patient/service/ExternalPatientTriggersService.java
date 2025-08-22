package com.patient.service;

import java.io.IOException;

public interface ExternalPatientTriggersService {
	void preInsertForMpExtPerson(
		      String facilityId,
		      String patientId,
		      String nationalIdNo,
		      String functionId,
		      String moduleId,
		      String languageId) throws IOException,InterruptedException;
	
	void preInsertForMpExtAddresses(String personId,String user,String facilityId, String workStationNo) throws IOException,InterruptedException;
	void preInsertForMpExtRelContacts(String personId,String user,String facilityId, String workStationNo) throws IOException,InterruptedException;
}
