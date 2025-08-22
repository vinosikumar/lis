package com.patient.service.impl;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.boot.autoconfigure.couchbase.CouchbaseProperties.Io;
import org.springframework.stereotype.Service;

import com.patient.dto.PatientIdRequest;
import com.patient.exception.BusinessException;
import com.patient.exception.ErrorCodes;
import com.patient.model.ExternalPatient;
import com.patient.model.MpParam;
import com.patient.model.PersonAddress;
import com.patient.model.PersonContact;
import com.patient.repository.ExternalPatientRepository;
import com.patient.repository.MPResTownLangRepository;
import com.patient.repository.MpParamRepository;
import com.patient.repository.PersonAddressRepository;
import com.patient.repository.PersonContactRepository;
import com.patient.service.ExternalPatientTriggersService;
import com.patient.service.PatientService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class ExternalPatientTriggersServiceImpl implements ExternalPatientTriggersService{
  private final ExternalPatientRepository externalPatientRepository;
  private final MpParamRepository mpParamRepository;
  private final MPResTownLangRepository mpResTownLangRepository;
  private final PersonAddressRepository personAddressRepository;
  private final PersonContactRepository personContactRepository;
  private final PatientService patientService;
  private static final String RL_MODULE = "RL";
  private static final String RD_MODULE = "RD";
  /**
   * Object: MP_EXT_PERSON
   * This method is used to pre-insert a new external patient record. It checks if the patient
   * already exists by national ID number and function ID. If the patient exists, it throws a
   * BusinessException. Otherwise, it creates a new ExternalPatient object and sets its properties.
   *
   * @param nationalIdNo The national ID number of the patient.
   * @param functionId The function ID of the patient.
   * @param moduleId The module ID of the patient.
   * @param languageId The language ID of the patient.
   */
  @Override
  public void preInsertForMpExtPerson(
      String facilityId,
      String patientId,
      String nationalIdNo,
      String functionId,
      String moduleId,
      String languageId) throws IOException,InterruptedException{
    log.info("preInsertForMpExtPerson");
    
    validateExternalPerson(nationalIdNo, functionId, languageId);
    
    ExternalPatient externalPatient = createExternalPatient(patientId, functionId);
    setPersonType(externalPatient, moduleId);
    setPersonNames(externalPatient);
    setAltIdTypes(externalPatient);
    setContactModes(externalPatient);
    setLocationInfo(externalPatient, languageId);
    setPersonIdAndSave(externalPatient, facilityId);
  }
  
  private void validateExternalPerson(String nationalIdNo, String functionId, String languageId) {
    long count = externalPatientRepository.countExternalPersonsByNationalId(nationalIdNo, functionId);
    if (count > 0) {
      throw new BusinessException(
          ErrorCodes.ERROR_MP0300, ErrorCodes.ERROR_MP0300 + "- " + patientService.getErrorMessageByErrorCode(ErrorCodes.ERROR_MP0300, languageId));
    }
  }
  
  private ExternalPatient createExternalPatient(String patientId, String functionId) {
    ExternalPatient externalPatient = new ExternalPatient();
    externalPatient.setActiveYn("Y");
    externalPatient.setSuspendYn("N");
    externalPatient.setDeceasedYn("N");
    externalPatient.setRegnFacilityId(functionId);
    externalPatient.setRegnDate(new java.util.Date());
    externalPatient.setSourcePerPrefix(patientId);
    
    if (externalPatient.getPerSerGrpCode() == null) {
      externalPatient.setPerSerGrpCode(externalPatient.getSourcePerPrefix());
    }
    
    return externalPatient;
  }
  
  private void setPersonType(ExternalPatient externalPatient, String moduleId) {
    if (RD_MODULE.equals(moduleId) || RL_MODULE.equals(moduleId)) {
      externalPatient.setPersonType("X");
    } else if ("BD".equals(moduleId)) {
      externalPatient.setPersonType("D");
    }
  }
  
  private void setPersonNames(ExternalPatient externalPatient) {
    MpParam mpParam = mpParamRepository.findById("MP").orElse(null);
    if (mpParam == null) {
      return;
    }
    
    String name = null;
    
    // First name check
    if (externalPatient.getFirstName() == null
        && "Y".equals(mpParam.getFirstNameAcceptYn())
        && "Y".equals(mpParam.getFirstNameReqdYn())) {
      externalPatient.setFirstName(mpParam.getDfltPatientName());
      name = getPersonName();
      externalPatient.setPersonName(name);
    }
    
    // Second name check
    if (externalPatient.getSecondName() == null
        && "Y".equals(mpParam.getSecondNameAcceptYn())
        && "Y".equals(mpParam.getSecondNameReqdYn())) {
      externalPatient.setSecondName(mpParam.getDfltPatientName());
      name = getPersonName();
      externalPatient.setPersonName(name);
    }
    
    // Third name check
    if (externalPatient.getThirdName() == null
        && "Y".equals(mpParam.getThirdNameAcceptYn())
        && "Y".equals(mpParam.getThirdNameReqdYn())) {
      externalPatient.setThirdName(mpParam.getDfltPatientName());
      name = getPersonName();
      externalPatient.setPersonName(name);
    }
    
    // Family name check
    if (externalPatient.getFamilyName() == null
        && "Y".equals(mpParam.getFamilyNameAcceptYn())
        && "Y".equals(mpParam.getFamilyNameReqdYn())) {
      externalPatient.setFamilyName(mpParam.getDfltPatientName());
      name = getPersonName();
      externalPatient.setPersonName(name);
    }
  }
  
  private void setAltIdTypes(ExternalPatient externalPatient) {
    MpParam mpParam = mpParamRepository.findById("MP").orElse(null);
    if (mpParam == null) {
      return;
    }
    
    if (externalPatient.getAltId1No() != null && externalPatient.getAltId1Type() == null) {
      externalPatient.setAltId1Type(mpParam.getAltId1Type());
    }

    if (externalPatient.getAltId2No() != null && externalPatient.getAltId2Type() == null) {
      externalPatient.setAltId2Type(mpParam.getAltId2Type());
    }

    if (externalPatient.getAltId3No() != null && externalPatient.getAltId3Type() == null) {
      externalPatient.setAltId3Type(mpParam.getAltId3Type());
    }

    if (externalPatient.getAltId4No() != null && externalPatient.getAltId4Type() == null) {
      externalPatient.setAltId4Type(mpParam.getAltId4Type());
    }
  }
  
  private void setContactModes(ExternalPatient externalPatient) {
    MpParam mpParam = mpParamRepository.findById("MP").orElse(null);
    if (mpParam != null) {
      externalPatient.setContact1Mode(mpParam.getDfltContactMode1());
      externalPatient.setContact2Mode(mpParam.getDfltContactMode2());
    }
  }
  
  private void setLocationInfo(ExternalPatient externalPatient, String languageId) {
    List<Object[]> resTownCode = mpResTownLangRepository.findResTownCode(languageId);
    if (resTownCode == null || resTownCode.isEmpty() || resTownCode.get(0) == null) {
      return;
    }
    
    String townCode = resTownCode.get(0).toString();
    externalPatient.setResTownCode(townCode);
    
    Object[] resTownCodeAndAreaCode = mpResTownLangRepository.findTownDescriptionAndAreaCode(
        townCode, languageId);
    
    if (resTownCodeAndAreaCode == null || resTownCodeAndAreaCode.length <= 1 
        || resTownCodeAndAreaCode[1] == null) {
      return;
    }
    
    String areaCode = resTownCodeAndAreaCode[1].toString();
    externalPatient.setResAreaCode(areaCode);
    
    Object[] externalPatientAddresses = mpResTownLangRepository.findAreaDescriptionAndRegionCode(
        areaCode, languageId);
    
    if (externalPatientAddresses != null && externalPatientAddresses.length > 1 
        && externalPatientAddresses[1] != null) {
      externalPatient.setRegionCode(externalPatientAddresses[1].toString());
    }
    
    // Set residence town description to null
    externalPatient.setResTownDesc(null);
  }
  
  private void setPersonIdAndSave(ExternalPatient externalPatient, String facilityId) {
    if (externalPatient.getPerSerGrpCode() != null && externalPatient.getPersonId() == null) {
      String getSiteorfacilityId = patientService.getSiteOrFacility(
          externalPatient.getPerSerGrpCode(), facilityId);
      
      PatientIdRequest patientIdRequest = new PatientIdRequest(
          externalPatient.getPerSerGrpCode(),
          getSiteorfacilityId,
          externalPatient.getAltId1No(),
          null,
          null);
          
      externalPatient.setPersonId(patientService.generatePatientId(patientIdRequest));
    }
    
    if (externalPatient.getPersonId() != null) {
      externalPatientRepository.save(externalPatient);
    }
  }

  /**
   * Procedure: GET_PERSON_NAME This method is used to get the person name. It returns the person
   * name based on the name derivation logic.
   *
   * @return The person name.
   */
  public String getPersonName() {
    ExternalPatient externalPatient = new ExternalPatient();
    MpParam mpParam = mpParamRepository.findById("MP").orElse(null);
    if (mpParam == null) {
      return null;
    }

    String nameDervnLogic = mpParam.getNameDervnLogic();
    if (nameDervnLogic == null || nameDervnLogic.isEmpty()) {
      return null;
    }

    StringBuilder nameBuilder = processNameComponents(externalPatient, nameDervnLogic);
    return formatFinalName(nameBuilder);
  }
  
  /**
   * Process the different name components according to the name derivation logic
   */
  private StringBuilder processNameComponents(ExternalPatient externalPatient, String nameDervnLogic) {
    StringBuilder nameBuilder = new StringBuilder();
    String xSign = "";
    String currentLogic = nameDervnLogic;
    
    while (currentLogic != null && !currentLogic.isEmpty()) {
      // Process the current name component
      nameBuilder = appendNameComponent(nameBuilder, currentLogic, externalPatient, xSign);
      
      // Check if we need to continue processing more components
      NameLogicResult result = extractNextLogic(currentLogic);
      if (result == null) {
        break;
      }
      
      xSign = result.separator;
      currentLogic = result.remainingLogic;
    }
    
    return nameBuilder;
  }
  
  /**
   * Append the appropriate name component based on the derivation logic
   */
  StringBuilder appendNameComponent(StringBuilder nameBuilder, String logic,
                                           ExternalPatient externalPatient, String separator) {
    String nameCode = logic.substring(0, 2);
    String nameValue = null;
    
    if ("PR".equals(nameCode) && externalPatient.getNamePrefix() != null) {
      nameValue = externalPatient.getNamePrefix();
    } else if ("1N".equals(nameCode) && externalPatient.getFirstName() != null) {
      nameValue = externalPatient.getFirstName();
    } else if ("2N".equals(nameCode) && externalPatient.getSecondName() != null) {
      nameValue = externalPatient.getSecondName();
    } else if ("3N".equals(nameCode) && externalPatient.getThirdName() != null) {
      nameValue = externalPatient.getThirdName();
    } else if ("FN".equals(nameCode) && externalPatient.getFamilyName() != null) {
      nameValue = externalPatient.getFamilyName();
    }
    
    if (nameValue != null) {
      if (nameBuilder.length() == 0) {
        nameBuilder.append(nameValue);
      } else {
        nameBuilder.append(separator).append(nameValue);
      }
    }
    
    return nameBuilder;
  }
  
  /**
   * Extract the separator and remaining logic for the next name component
   */
  private NameLogicResult extractNextLogic(String logic) {
    if (logic.indexOf("+", logic.indexOf("+") + 1) == -1) {
      return null;
    }
    
    int startIndex = logic.indexOf("<") + 1;
    int endIndex = logic.indexOf(">");
    
    if (startIndex <= 0 || endIndex <= 0 || startIndex >= endIndex) {
      return null;
    }
    
    String separator = logic.substring(startIndex, endIndex);
    String remainingLogic = logic.substring(logic.indexOf("+", logic.indexOf("+") + 1) + 1);
    
    return new NameLogicResult(separator, remainingLogic);
  }
  
  /**
   * Format the final name, applying length limits and removing trailing commas
   */
  String formatFinalName(StringBuilder nameBuilder) {
    if (nameBuilder.length() == 0) {
      return null;
    }
    
    String name = nameBuilder.toString();
    name = name.substring(0, Math.min(name.length(), 80)).trim();
    
    if (name.endsWith(",")) {
      name = name.substring(0, name.length() - 1);
    }
    
    return name;
  }
  
  /**
   * Helper class to store name logic parsing results
   */
  private static class NameLogicResult {
    final String separator;
    final String remainingLogic;
    
    NameLogicResult(String separator, String remainingLogic) {
      this.separator = separator;
      this.remainingLogic = remainingLogic;
    }
  }

  /**
   * Object: MP_EXT_PRE_ADDRESSES This method is used to pre-insert a new external patient address
   * record. It checks if the address already exists by patient ID and address type. If the address
   * exists, it throws a BusinessException. Otherwise, it creates a new ExternalPatientAddress
   * object and sets its properties.
   *
   * @param patientId The patient ID of the patient.
   * @param addressType The address type of the patient.
   */
  @Override
  public void preInsertForMpExtAddresses(String personId, String user, String facilityId, String workStationNo) throws IOException,InterruptedException {
    if (personId == null) {
      return;
    }
    
    PersonAddress personAddress = initializePersonAddress(personId);
    boolean personExists = checkIfPersonExists(personId);
    
    if (!personExists) {
      setAddedInfo(personAddress, user, facilityId, workStationNo);
    } else {
      updateExistingPersonAddress(personAddress, personId, user, facilityId, workStationNo);
    }
    
    updateExternalPatientWithAddressInfo(personAddress);
    log.info("personAddress: " + personAddress);
    personAddressRepository.save(personAddress);
  }
  
  private PersonAddress initializePersonAddress(String personId) {
    PersonAddress personAddress = new PersonAddress();
    personAddress.setPersonId(personId);
    
    // Set default address types from MP_PARAM
    MpParam mpParam = mpParamRepository.findById("MP").orElse(null);
    if (mpParam != null) {
      personAddress.setAddr1Type(mpParam.getDfltAddrType1());
      personAddress.setAddr2Type(mpParam.getDfltAddrType2());
    }
    
    return personAddress;
  }
  
  private boolean checkIfPersonExists(String personId) {
    return personId != null && !personId.isEmpty() && 
           personAddressRepository.existsById(personId);
  }
  
  private void setAddedInfo(PersonAddress personAddress, String user, String facilityId,  String workStationNo) {
    personAddress.setAddedById(user);
    personAddress.setAddedDate(LocalDateTime.now());
    personAddress.setAddedAtWsNo(workStationNo);
    personAddress.setAddedFacilityId(facilityId);
    setModifiedInfo(personAddress, user, facilityId, workStationNo);
  }
  
  private void setModifiedInfo(PersonAddress personAddress, String user, String facilityId, String workStationNo) {
    personAddress.setModifiedById(user);
    personAddress.setModifiedDate(LocalDateTime.now());
    personAddress.setModifiedAtWsNo(workStationNo);
    personAddress.setModifiedFacilityId(facilityId);
  }
  
  private void updateExistingPersonAddress(PersonAddress personAddress, String personId, 
                                         String user, String facilityId, String workStationNo) {
    Optional<PersonAddress> existingAddress = personAddressRepository.findById(personId);
    if (existingAddress.isPresent()) {
      personAddress = existingAddress.get();
    }
    setModifiedInfo(personAddress, user, facilityId, workStationNo);
  }
  
  private void updateExternalPatientWithAddressInfo(PersonAddress personAddress) {
    if (personAddress.getResArea2Code() != null) {
      ExternalPatient externalPatient = new ExternalPatient();
      externalPatient.setResAreaCode(personAddress.getResArea2Code());
      externalPatient.setResTownCode(personAddress.getResTown2Code());
      externalPatient.setResTownDesc(null);
      externalPatient.setRegionCode(personAddress.getRegion2Code());
    }
  }

  /**
   * Object: MP_EXT_PER_REL_CONTACTS This method is used to pre-insert a new external patient
   * relationship contact record. It sets the default values for the record insert.
   *
   * @param externalPatient The external patient object.
   */
  @Override
  public void preInsertForMpExtRelContacts(String personId, String user, String facilityId, String workStationNo) throws IOException,InterruptedException {
    if (personId == null) {
      return;
    }
    
    PersonContact personContact = initializePersonContact(personId);
    setAltIdTypes(personContact);
    
    boolean personExists = checkIfPersonExists(personId);
    if (!personExists) {
      setAddedInfo(personContact, user, facilityId, workStationNo);
    } else {
      updateExistingPersonContact(personContact, personId, user, facilityId, workStationNo);
    }
    log.info("personContact: " + personContact);
    personContactRepository.save(personContact);
  }
  
  private PersonContact initializePersonContact(String personId) {
    PersonContact personContact = new PersonContact();
    personContact.setPersonId(personId);
    personContact.setContact1Role("MGR");
    personContact.setContact2Role("MGR");
    return personContact;
  }
  
  private void setAltIdTypes(PersonContact personContact) {
    MpParam mpParam = mpParamRepository.findById("MP").orElse(null);
    if (mpParam == null) {
      return;
    }
    
    if (personContact.getContact1AltId1No() != null) {
      personContact.setContact1AltId1Type(mpParam.getAltId1Type());
    }

    if (personContact.getContact1AltId2No() != null) {
      personContact.setContact1AltId2Type(mpParam.getAltId2Type());
    }

    if (personContact.getContact1AltId3No() != null) {
      personContact.setContact1AltId3Type(mpParam.getAltId3Type());
    }

    if (personContact.getContact1AltId4No() != null) {
      personContact.setContact1AltId4Type(mpParam.getAltId4Type());
    }
  }
  
  private void setAddedInfo(PersonContact personContact, String user, String facilityId, String workStationNo) {
    personContact.setAddedById(user);
    personContact.setAddedDate(LocalDateTime.now());
    personContact.setAddedAtWsNo(workStationNo);
    personContact.setAddedFacilityId(facilityId);
    setModifiedInfo(personContact, user, facilityId, workStationNo);
  }
  
  private void setModifiedInfo(PersonContact personContact, String user, String facilityId, String workStationNo) {
    personContact.setModifiedById(user);
    personContact.setModifiedDate(LocalDateTime.now());
    personContact.setModifiedAtWsNo(workStationNo);
    personContact.setModifiedFacilityId(facilityId);
  }
  
  private void updateExistingPersonContact(PersonContact personContact, String personId, 
                                         String user, String facilityId, String workStationNo) {
    Optional<PersonContact> existingContact = personContactRepository.findById(personId);
    if (existingContact.isPresent()) {
      personContact = existingContact.get();
    }
    setModifiedInfo(personContact, user, facilityId, workStationNo);
  }

}
