package com.patient.service.impl;

import com.emlis.common.constant.CommonVariables;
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
import com.patient.service.PatientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class ExternalPatientTriggersServiceImplTest {

    @InjectMocks
    private ExternalPatientTriggersServiceImpl service;

    @Mock
    private ExternalPatientRepository externalPatientRepository;
    @Mock
    private MpParamRepository mpParamRepository;
    @Mock
    private MPResTownLangRepository mpResTownLangRepository;
    @Mock
    private PersonAddressRepository personAddressRepository;
    @Mock
    private PersonContactRepository personContactRepository;
    @Mock
    private PatientService patientService;

    @Mock
    private ExternalPatient externalPatient;

    private MpParam mockMpParam;

    @BeforeEach
    void setUp() {
        mockMpParam = new MpParam();
        mockMpParam.setModuleId("MP");
        mockMpParam.setFirstNameAcceptYn("Y");
        mockMpParam.setFirstNameReqdYn("Y");
        mockMpParam.setSecondNameAcceptYn("Y");
        mockMpParam.setSecondNameReqdYn("Y");
        mockMpParam.setThirdNameAcceptYn("Y");
        mockMpParam.setThirdNameReqdYn("Y");
        mockMpParam.setFamilyNameAcceptYn("Y");
        mockMpParam.setFamilyNameReqdYn("Y");
        mockMpParam.setDfltPatientName("Default Name");
        mockMpParam.setAltId1Type("PASSPORT");
        mockMpParam.setAltId2Type("DRIVING_LICENSE");
        mockMpParam.setAltId3Type("PAN_CARD");
        mockMpParam.setAltId4Type("AADHAR");
        mockMpParam.setDfltContactMode1("MOBILE");
        mockMpParam.setDfltContactMode2("EMAIL");
        mockMpParam.setNameDervnLogic("1N+< >+2N+< >+FN");
    }

    @Test
    void testPreInsertForMpExtPerson() throws IOException, InterruptedException {
        String facilityId = "FACILITY001";
        String patientId = "PATIENT123";
        String nationalIdNo = "NATIONAL456";
        String functionId = "FUNCTION789";
        String moduleId = "MP";
        String languageId = "EN";

        List<Object[]> townList = new ArrayList<>();
        townList.add(new Object[]{"TOWN001"});

        when(externalPatientRepository.countExternalPersonsByNationalId(nationalIdNo, functionId)).thenReturn(0L);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(patientService.getSiteOrFacility(patientId, facilityId)).thenReturn("SITE001");
        when(patientService.generatePatientId(any())).thenReturn("GENERATED_PERSON_ID");
        when(mpResTownLangRepository.findResTownCode(languageId)).thenReturn(townList);

        when(mpResTownLangRepository.findTownDescriptionAndAreaCode(anyString(), eq(languageId)))
                .thenReturn(new Object[]{"Town Description", "AREA001"});
        when(mpResTownLangRepository.findAreaDescriptionAndRegionCode("AREA001", languageId))
                .thenReturn(new Object[]{"Area Description", "REGION001"});

        service.preInsertForMpExtPerson(facilityId, patientId, nationalIdNo, functionId, moduleId, languageId);

        verify(externalPatientRepository).save(any(ExternalPatient.class));

        reset(externalPatientRepository);
        when(externalPatientRepository.countExternalPersonsByNationalId(nationalIdNo, functionId)).thenReturn(1L);
        when(patientService.getErrorMessageByErrorCode(ErrorCodes.ERROR_MP0300, languageId)).thenReturn("Patient already exists");

        assertThrows(BusinessException.class, () -> {
            service.preInsertForMpExtPerson(facilityId, patientId, nationalIdNo, functionId, moduleId, languageId);
        });

        reset(externalPatientRepository);
        when(externalPatientRepository.countExternalPersonsByNationalId(nationalIdNo, functionId)).thenReturn(0L);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(patientService.getSiteOrFacility(patientId, facilityId)).thenReturn("SITE001");
        when(patientService.generatePatientId(any())).thenReturn("GENERATED_PERSON_ID");
        when(mpResTownLangRepository.findResTownCode(languageId)).thenReturn(townList);
        when(mpResTownLangRepository.findTownDescriptionAndAreaCode(anyString(), eq(languageId)))
                .thenReturn(new Object[]{"Town Description", "AREA001"});
        when(mpResTownLangRepository.findAreaDescriptionAndRegionCode("AREA001", languageId))
                .thenReturn(new Object[]{"Area Description", "REGION001"});

        ArgumentCaptor<ExternalPatient> patientCaptor = ArgumentCaptor.forClass(ExternalPatient.class);
        service.preInsertForMpExtPerson(facilityId, patientId, nationalIdNo, functionId, "RD", languageId);

        verify(externalPatientRepository).save(patientCaptor.capture());
        ExternalPatient savedPatient = patientCaptor.getValue();
        assertEquals("X", savedPatient.getPersonType());

        reset(externalPatientRepository);
        when(externalPatientRepository.countExternalPersonsByNationalId(nationalIdNo, functionId)).thenReturn(0L);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(patientService.getSiteOrFacility(patientId, facilityId)).thenReturn("SITE001");
        when(patientService.generatePatientId(any())).thenReturn("GENERATED_PERSON_ID");
        when(mpResTownLangRepository.findResTownCode(languageId)).thenReturn(townList);
        when(mpResTownLangRepository.findTownDescriptionAndAreaCode(anyString(), eq(languageId)))
                .thenReturn(new Object[]{"Town Description", "AREA001"});
        when(mpResTownLangRepository.findAreaDescriptionAndRegionCode("AREA001", languageId))
                .thenReturn(new Object[]{"Area Description", "REGION001"});

        service.preInsertForMpExtPerson(facilityId, patientId, nationalIdNo, functionId, "RL", languageId);

        verify(externalPatientRepository).save(patientCaptor.capture());
        savedPatient = patientCaptor.getValue();
        assertEquals("X", savedPatient.getPersonType());

        reset(externalPatientRepository);
        when(externalPatientRepository.countExternalPersonsByNationalId(nationalIdNo, functionId)).thenReturn(0L);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(patientService.getSiteOrFacility(patientId, facilityId)).thenReturn("SITE001");
        when(patientService.generatePatientId(any())).thenReturn("GENERATED_PERSON_ID");
        when(mpResTownLangRepository.findResTownCode(languageId)).thenReturn(townList);
        when(mpResTownLangRepository.findTownDescriptionAndAreaCode(anyString(), eq(languageId)))
                .thenReturn(new Object[]{"Town Description", "AREA001"});
        when(mpResTownLangRepository.findAreaDescriptionAndRegionCode("AREA001", languageId))
                .thenReturn(new Object[]{"Area Description", "REGION001"});

        service.preInsertForMpExtPerson(facilityId, patientId, nationalIdNo, functionId, "BD", languageId);

        verify(externalPatientRepository).save(patientCaptor.capture());
        savedPatient = patientCaptor.getValue();
        assertEquals("D", savedPatient.getPersonType());

        reset(externalPatientRepository);
        when(externalPatientRepository.countExternalPersonsByNationalId(nationalIdNo, functionId)).thenReturn(0L);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(patientService.getSiteOrFacility(patientId, facilityId)).thenReturn("SITE001");
        when(patientService.generatePatientId(any())).thenReturn("GENERATED_PERSON_ID");
        when(mpResTownLangRepository.findResTownCode(languageId)).thenReturn(townList);
        when(mpResTownLangRepository.findTownDescriptionAndAreaCode(anyString(), eq(languageId)))
                .thenReturn(new Object[]{"Town Description", "AREA001"});
        when(mpResTownLangRepository.findAreaDescriptionAndRegionCode("AREA001", languageId))
                .thenReturn(new Object[]{"Area Description", "REGION001"});

        service.preInsertForMpExtPerson(facilityId, patientId, nationalIdNo, functionId, "UNKNOWN", languageId);

        verify(externalPatientRepository).save(patientCaptor.capture());
        savedPatient = patientCaptor.getValue();
        assertNull(savedPatient.getPersonType());

        reset(externalPatientRepository);
        when(externalPatientRepository.countExternalPersonsByNationalId(nationalIdNo, functionId)).thenReturn(0L);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.empty());
        when(patientService.getSiteOrFacility(patientId, facilityId)).thenReturn("SITE001");
        when(patientService.generatePatientId(any())).thenReturn("GENERATED_PERSON_ID");
        when(mpResTownLangRepository.findResTownCode(languageId)).thenReturn(townList);
        when(mpResTownLangRepository.findTownDescriptionAndAreaCode(anyString(), eq(languageId)))
                .thenReturn(new Object[]{"Town Description", "AREA001"});
        when(mpResTownLangRepository.findAreaDescriptionAndRegionCode("AREA001", languageId))
                .thenReturn(new Object[]{"Area Description", "REGION001"});

        service.preInsertForMpExtPerson(facilityId, patientId, nationalIdNo, functionId, moduleId, languageId);

        verify(externalPatientRepository).save(any(ExternalPatient.class));

        reset(externalPatientRepository);
        when(externalPatientRepository.countExternalPersonsByNationalId(nationalIdNo, functionId)).thenReturn(0L);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(patientService.getSiteOrFacility(patientId, facilityId)).thenReturn("SITE001");
        when(patientService.generatePatientId(any())).thenReturn("GENERATED_PERSON_ID");
        when(mpResTownLangRepository.findResTownCode(languageId)).thenReturn(null);

        service.preInsertForMpExtPerson(facilityId, patientId, nationalIdNo, functionId, moduleId, languageId);

        verify(externalPatientRepository).save(any(ExternalPatient.class));

        reset(externalPatientRepository);
        when(externalPatientRepository.countExternalPersonsByNationalId(nationalIdNo, functionId)).thenReturn(0L);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(patientService.getSiteOrFacility(patientId, facilityId)).thenReturn("SITE001");
        when(patientService.generatePatientId(any())).thenReturn(null);
        when(mpResTownLangRepository.findResTownCode(languageId)).thenReturn(townList);
        when(mpResTownLangRepository.findTownDescriptionAndAreaCode(anyString(), eq(languageId)))
                .thenReturn(new Object[]{"Town Description", "AREA001"});
        when(mpResTownLangRepository.findAreaDescriptionAndRegionCode("AREA001", languageId))
                .thenReturn(new Object[]{"Area Description", "REGION001"});

        service.preInsertForMpExtPerson(facilityId, patientId, nationalIdNo, functionId, moduleId, languageId);

        verify(externalPatientRepository, never()).save(any(ExternalPatient.class));

        reset(externalPatientRepository);
        when(externalPatientRepository.countExternalPersonsByNationalId(nationalIdNo, functionId)).thenReturn(0L);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(patientService.getSiteOrFacility(patientId, facilityId)).thenReturn("SITE001");
        when(patientService.generatePatientId(any())).thenReturn("GENERATED_PERSON_ID");
        when(mpResTownLangRepository.findResTownCode(languageId)).thenReturn(townList);
        when(mpResTownLangRepository.findTownDescriptionAndAreaCode(anyString(), eq(languageId)))
                .thenReturn(new Object[]{"Town Description", "AREA001"});
        when(mpResTownLangRepository.findAreaDescriptionAndRegionCode("AREA001", languageId))
                .thenReturn(new Object[]{"Area Description", "REGION001"});
        when(externalPatientRepository.save(any(ExternalPatient.class))).thenThrow(new RuntimeException("Database error"));

        assertThrows(RuntimeException.class, () -> {
            service.preInsertForMpExtPerson(facilityId, patientId, nationalIdNo, functionId, moduleId, languageId);
        });
    }

    @Test
    void testGetPersonName() {
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        mockMpParam.setNameDervnLogic("1N+< >+2N+< >+FN");

        String result1 = service.getPersonName();
        assertNull(result1);

        when(mpParamRepository.findById("MP")).thenReturn(Optional.empty());
        String result2 = service.getPersonName();
        assertNull(result2);

        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        mockMpParam.setNameDervnLogic(null);
        String result3 = service.getPersonName();
        assertNull(result3);

        mockMpParam.setNameDervnLogic("");
        String result4 = service.getPersonName();
        assertNull(result4);

        mockMpParam.setNameDervnLogic("PR+< >+1N+<, >+2N+< >+FN");
        String result5 = service.getPersonName();
        assertNull(result5);

        mockMpParam.setNameDervnLogic("1N");
        String result6 = service.getPersonName();
        assertNull(result6);

        mockMpParam.setNameDervnLogic("< >+<, >");
        String result7 = service.getPersonName();
        assertNull(result7);

        mockMpParam.setNameDervnLogic("1N+< >+2N");
        String result8 = service.getPersonName();
        assertNull(result8);
    }

    @Test
    void testAppendNameComponent() {

        when(externalPatient.getNamePrefix()).thenReturn("Dr");
        StringBuilder builder1 = new StringBuilder();
        assertEquals("Dr", service.appendNameComponent(builder1, "PRabc", externalPatient, " ").toString());

        when(externalPatient.getFirstName()).thenReturn("John");
        StringBuilder builder2 = new StringBuilder("Dr");
        assertEquals("Dr John", service.appendNameComponent(builder2, "1Nabc", externalPatient, " ").toString());

        when(externalPatient.getSecondName()).thenReturn(null);
        StringBuilder builder3 = new StringBuilder();
        assertEquals("", service.appendNameComponent(builder3, "2Nabc", externalPatient, " ").toString());

        when(externalPatient.getThirdName()).thenReturn("III");
        StringBuilder builder4 = new StringBuilder("Dr John");
        assertEquals("Dr John-III", service.appendNameComponent(builder4, "3Nabc", externalPatient, "-").toString());

        when(externalPatient.getFamilyName()).thenReturn("Smith");
        StringBuilder builder5 = new StringBuilder();
        assertEquals("Smith", service.appendNameComponent(builder5, "FNabc", externalPatient, " ").toString());

        StringBuilder builder6 = new StringBuilder();
        assertEquals("", service.appendNameComponent(builder6, "XXabc", externalPatient, " ").toString());

        when(externalPatient.getNamePrefix()).thenReturn(null);
        StringBuilder builder7 = new StringBuilder("Dr");
        assertEquals("Dr", service.appendNameComponent(builder7, "PRabc", externalPatient, " ").toString());
    }

    @Test
    void testFormatFinalName() {
        StringBuilder builder1 = new StringBuilder();
        assertNull(service.formatFinalName(builder1));

        StringBuilder builder2 = new StringBuilder("John Smith");
        assertEquals("John Smith", service.formatFinalName(builder2));

        String longName = "A".repeat(85) + "B";
        StringBuilder builder3 = new StringBuilder(longName);
        assertEquals("A".repeat(80), service.formatFinalName(builder3));

        StringBuilder builder4 = new StringBuilder("Smith,");
        assertEquals("Smith", service.formatFinalName(builder4));

        String longCommaName = "A".repeat(79) + ",,";
        StringBuilder builder5 = new StringBuilder(longCommaName);
        assertEquals("A".repeat(79), service.formatFinalName(builder5));

        StringBuilder builder6 = new StringBuilder("  John Smith  ");
        assertEquals("John Smith", service.formatFinalName(builder6));
    }

    @Test
    void testPreInsertForMpExtAddresses() throws IOException, InterruptedException {
        service.preInsertForMpExtAddresses(null, "user1", "facility1", CommonVariables.DEFAULT_WS_NO);
        verify(personAddressRepository, never()).save(any(PersonAddress.class));

        String personId = "PERSON123";
        String user = "user1";
        String facilityId = "FACILITY001";

        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(personAddressRepository.existsById(personId)).thenReturn(false);
        when(personAddressRepository.save(any(PersonAddress.class))).thenReturn(new PersonAddress());

        service.preInsertForMpExtAddresses(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);

        ArgumentCaptor<PersonAddress> addressCaptor = ArgumentCaptor.forClass(PersonAddress.class);
        verify(personAddressRepository).save(addressCaptor.capture());
        PersonAddress savedAddress = addressCaptor.getValue();

        assertEquals(personId, savedAddress.getPersonId());
        assertEquals(user, savedAddress.getAddedById());
        assertEquals(facilityId, savedAddress.getAddedFacilityId());
        assertEquals(user, savedAddress.getModifiedById());
        assertEquals(facilityId, savedAddress.getModifiedFacilityId());
        assertNotNull(savedAddress.getAddedDate());
        assertNotNull(savedAddress.getModifiedDate());

        reset(personAddressRepository);
        PersonAddress existingAddress = new PersonAddress();
        existingAddress.setPersonId(personId);
        existingAddress.setAddr1Type("HOME");
        existingAddress.setAddr2Type("WORK");

        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(personAddressRepository.existsById(personId)).thenReturn(true);
        when(personAddressRepository.findById(personId)).thenReturn(Optional.of(existingAddress));
        when(personAddressRepository.save(any(PersonAddress.class))).thenReturn(existingAddress);

        service.preInsertForMpExtAddresses(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);

        verify(personAddressRepository).save(any(PersonAddress.class));

        reset(personAddressRepository);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.empty());
        when(personAddressRepository.existsById(personId)).thenReturn(false);
        when(personAddressRepository.save(any(PersonAddress.class))).thenReturn(new PersonAddress());

        service.preInsertForMpExtAddresses(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);

        verify(personAddressRepository).save(any(PersonAddress.class));

        reset(personAddressRepository);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(personAddressRepository.existsById(personId)).thenReturn(true);
        when(personAddressRepository.findById(personId)).thenReturn(Optional.empty());
        when(personAddressRepository.save(any(PersonAddress.class))).thenReturn(new PersonAddress());

        service.preInsertForMpExtAddresses(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);

        verify(personAddressRepository).save(any(PersonAddress.class));

        reset(personAddressRepository);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(personAddressRepository.existsById("")).thenReturn(false);
        when(personAddressRepository.save(any(PersonAddress.class))).thenReturn(new PersonAddress());

        service.preInsertForMpExtAddresses("", user, facilityId, CommonVariables.DEFAULT_WS_NO);

        verify(personAddressRepository).save(any(PersonAddress.class));

        reset(personAddressRepository);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(personAddressRepository.existsById(personId)).thenReturn(false);
        when(personAddressRepository.save(any(PersonAddress.class))).thenThrow(new RuntimeException("Database error"));

        assertThrows(RuntimeException.class, () -> {
            service.preInsertForMpExtAddresses(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);
        });

        reset(personAddressRepository);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(personAddressRepository.existsById(personId)).thenReturn(false);
        when(personAddressRepository.save(any(PersonAddress.class))).thenReturn(new PersonAddress());

        service.preInsertForMpExtAddresses(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);

        verify(personAddressRepository).save(addressCaptor.capture());
        savedAddress = addressCaptor.getValue();

        assertNotNull(savedAddress.getAddedAtWsNo());
        assertNotNull(savedAddress.getModifiedAtWsNo());

        reset(personAddressRepository);
        mockMpParam.setDfltAddrType1("HOME");
        mockMpParam.setDfltAddrType2("WORK");

        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(personAddressRepository.existsById(personId)).thenReturn(false);
        when(personAddressRepository.save(any(PersonAddress.class))).thenReturn(new PersonAddress());

        service.preInsertForMpExtAddresses(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);

        verify(personAddressRepository).save(addressCaptor.capture());
        savedAddress = addressCaptor.getValue();

        assertEquals("HOME", savedAddress.getAddr1Type());
        assertEquals("WORK", savedAddress.getAddr2Type());

        reset(personAddressRepository);
        reset(externalPatientRepository);

        PersonAddress addressWithAreaInfo = new PersonAddress();
        addressWithAreaInfo.setPersonId(personId);
        addressWithAreaInfo.setResArea2Code("AREA001");
        addressWithAreaInfo.setResTown2Code("TOWN001");
        addressWithAreaInfo.setRegion2Code("REGION001");

        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(personAddressRepository.existsById(personId)).thenReturn(false);
        when(personAddressRepository.save(any(PersonAddress.class))).thenReturn(addressWithAreaInfo);

        service.preInsertForMpExtAddresses(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);

        verify(personAddressRepository).save(any(PersonAddress.class));

        reset(personAddressRepository);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(personAddressRepository.existsById(personId)).thenReturn(false);
        when(personAddressRepository.save(any(PersonAddress.class))).thenReturn(new PersonAddress());

        service.preInsertForMpExtAddresses(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);

        verify(personAddressRepository).save(any(PersonAddress.class));

        reset(personAddressRepository);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(personAddressRepository.existsById(personId)).thenReturn(true);
        when(personAddressRepository.findById(personId)).thenReturn(Optional.of(existingAddress));
        when(personAddressRepository.save(any(PersonAddress.class))).thenReturn(existingAddress);

        service.preInsertForMpExtAddresses(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);
        service.preInsertForMpExtAddresses(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);

        verify(personAddressRepository, times(2)).save(any(PersonAddress.class));
    }

    @Test
    void testPreInsertForMpExtRelContacts() throws IOException, InterruptedException {
        service.preInsertForMpExtRelContacts(null, "user1", "facility1", CommonVariables.DEFAULT_WS_NO);
        verify(personContactRepository, never()).save(any(PersonContact.class));

        String personId = "PERSON123";
        String user = "user1";
        String facilityId = "FACILITY001";

        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(personAddressRepository.existsById(personId)).thenReturn(false);
        when(personContactRepository.save(any(PersonContact.class))).thenReturn(new PersonContact());

        service.preInsertForMpExtRelContacts(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);

        ArgumentCaptor<PersonContact> contactCaptor = ArgumentCaptor.forClass(PersonContact.class);
        verify(personContactRepository).save(contactCaptor.capture());
        PersonContact savedContact = contactCaptor.getValue();

        assertEquals(personId, savedContact.getPersonId());
        assertEquals("MGR", savedContact.getContact1Role());
        assertEquals("MGR", savedContact.getContact2Role());
        assertEquals(user, savedContact.getAddedById());
        assertEquals(facilityId, savedContact.getAddedFacilityId());
        assertEquals(user, savedContact.getModifiedById());
        assertEquals(facilityId, savedContact.getModifiedFacilityId());
        assertNotNull(savedContact.getAddedDate());
        assertNotNull(savedContact.getModifiedDate());

        reset(personContactRepository);
        PersonContact existingContact = new PersonContact();
        existingContact.setPersonId(personId);
        existingContact.setContact1Role("MGR");
        existingContact.setContact2Role("MGR");

        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(personAddressRepository.existsById(personId)).thenReturn(true);
        when(personContactRepository.findById(personId)).thenReturn(Optional.of(existingContact));
        when(personContactRepository.save(any(PersonContact.class))).thenReturn(existingContact);

        service.preInsertForMpExtRelContacts(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);

        verify(personContactRepository).save(any(PersonContact.class));

        reset(personContactRepository);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.empty());
        when(personAddressRepository.existsById(personId)).thenReturn(false);
        when(personContactRepository.save(any(PersonContact.class))).thenReturn(new PersonContact());

        service.preInsertForMpExtRelContacts(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);

        verify(personContactRepository).save(any(PersonContact.class));

        reset(personContactRepository);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(personAddressRepository.existsById(personId)).thenReturn(true);
        when(personContactRepository.findById(personId)).thenReturn(Optional.empty());
        when(personContactRepository.save(any(PersonContact.class))).thenReturn(new PersonContact());

        service.preInsertForMpExtRelContacts(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);

        verify(personContactRepository).save(any(PersonContact.class));

        reset(personContactRepository);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(personContactRepository.save(any(PersonContact.class))).thenReturn(new PersonContact());

        service.preInsertForMpExtRelContacts("", user, facilityId, CommonVariables.DEFAULT_WS_NO);

        verify(personContactRepository).save(any(PersonContact.class));

        reset(personContactRepository);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(personAddressRepository.existsById(personId)).thenReturn(false);
        when(personContactRepository.save(any(PersonContact.class))).thenThrow(new RuntimeException("Database error"));

        assertThrows(RuntimeException.class, () -> {
            service.preInsertForMpExtRelContacts(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);
        });

        reset(personContactRepository);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(personAddressRepository.existsById(personId)).thenReturn(false);
        when(personContactRepository.save(any(PersonContact.class))).thenReturn(new PersonContact());

        service.preInsertForMpExtRelContacts(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);

        verify(personContactRepository).save(contactCaptor.capture());
        savedContact = contactCaptor.getValue();

        assertNotNull(savedContact.getAddedAtWsNo());
        assertNotNull(savedContact.getModifiedAtWsNo());

        reset(personContactRepository);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(personAddressRepository.existsById(personId)).thenReturn(false);
        when(personContactRepository.save(any(PersonContact.class))).thenReturn(new PersonContact());

        service.preInsertForMpExtRelContacts(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);

        verify(personContactRepository).save(contactCaptor.capture());
        savedContact = contactCaptor.getValue();

        assertNull(savedContact.getContact1AltId1Type());
        assertNull(savedContact.getContact1AltId2Type());
        assertNull(savedContact.getContact1AltId3Type());
        assertNull(savedContact.getContact1AltId4Type());

        reset(personContactRepository);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(personAddressRepository.existsById(personId)).thenReturn(true);
        when(personContactRepository.findById(personId)).thenReturn(Optional.of(existingContact));
        when(personContactRepository.save(any(PersonContact.class))).thenReturn(existingContact);

        service.preInsertForMpExtRelContacts(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);

        verify(personContactRepository).save(any(PersonContact.class));

        reset(personContactRepository);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(personAddressRepository.existsById(personId)).thenReturn(false);
        when(personContactRepository.save(any(PersonContact.class))).thenReturn(new PersonContact());

        service.preInsertForMpExtRelContacts(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);

        verify(personContactRepository).save(any(PersonContact.class));

        reset(personContactRepository);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(personAddressRepository.existsById(personId)).thenReturn(true);
        when(personContactRepository.findById(personId)).thenReturn(Optional.of(existingContact));
        when(personContactRepository.save(any(PersonContact.class))).thenReturn(existingContact);

        service.preInsertForMpExtRelContacts(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);
        service.preInsertForMpExtRelContacts(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);

        verify(personContactRepository, times(2)).save(any(PersonContact.class));

        reset(personContactRepository);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(personAddressRepository.existsById(personId)).thenReturn(true);
        when(personContactRepository.findById(personId)).thenReturn(Optional.of(existingContact));
        when(personContactRepository.save(any(PersonContact.class))).thenReturn(existingContact);

        service.preInsertForMpExtRelContacts(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);

        verify(personContactRepository).save(any(PersonContact.class));

        reset(personContactRepository);
        when(mpParamRepository.findById("MP")).thenReturn(Optional.of(mockMpParam));
        when(personAddressRepository.existsById(personId)).thenReturn(false);
        when(personContactRepository.save(any(PersonContact.class))).thenReturn(new PersonContact());

        service.preInsertForMpExtRelContacts(personId, user, facilityId, CommonVariables.DEFAULT_WS_NO);

        verify(personContactRepository).save(contactCaptor.capture());
        savedContact = contactCaptor.getValue();

        assertNull(savedContact.getContact1AltId1Type());
        assertNull(savedContact.getContact1AltId2Type());
        assertNull(savedContact.getContact1AltId3Type());
        assertNull(savedContact.getContact1AltId4Type());
    }



}