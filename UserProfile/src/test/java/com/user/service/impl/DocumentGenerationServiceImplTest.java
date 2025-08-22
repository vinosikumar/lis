package com.user.service.impl;

import com.user.exception.BusinessException;
import com.user.model.SyPrintDriver;
import com.user.repository.SyPrintDriverRepository;
import com.user.service.RunOracleReportService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;
import oracle.jdbc.OracleConnection;
import oracle.sql.ARRAY;
import oracle.sql.ArrayDescriptor;
import oracle.sql.STRUCT;
import oracle.sql.StructDescriptor;
import org.hibernate.Session;
import org.hibernate.engine.spi.SessionDelegatorBaseImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.io.IOException;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class DocumentGenerationServiceImplTest {
    @Mock
    private DataSource dataSource;

    @Mock
    private EntityManager entityManager;

    @Mock
    private RunOracleReportService runOracleReportService;

    @Mock
    private StoredProcedureQuery storedProcedureQuery;

    @Spy
    @InjectMocks
    private DocumentGenerationServiceImpl documentGenerationServiceImpl;

    @Mock
    private SyPrintDriverRepository syPrintDriverRepository;

    @Mock
    private Connection connection;
    @Mock
    private OracleConnection oracleConnection;
    @Mock
    private StructDescriptor structDescriptor;
    @Mock
    private ArrayDescriptor arrayDescriptor;
    @Mock
    private STRUCT struct;
    @Mock
    private ARRAY array;
    @Mock
    private CallableStatement callableStatement;

    private static final String FACILITY_BASED_YN = "P_FACILITY_BASED_YN";
    private static final String P_EXECUTABLE_NAME = "P_EXECUTABLE_NAME";
    private static final String P_ONLINE_PRINTER_NAME = "P_ONLINE_PRINTER_NAME";
    private static final String P_PRINTER_IDS = "P_PRINTER_IDS";
    private static final String P_PRINTER_NAMES = "P_PRINTER_NAMES";
    private static final String P_PRINTER_TYPES = "P_PRINTER_TYPES";
    private static final String P_QUEUE_NAMES = "P_QUEUE_NAMES";
    private static final String P_NO_OF_COPIES = "P_NO_OF_COPIES";
    private static final String P_ERROR_TEXT = "P_ERROR_TEXT";
    private static final String P_FACILITY_ID = "P_FACILITY_ID";
    private static final String P_MODULE_ID = "P_MODULE_ID";
    private static final String P_REPORT_ID = "P_REPORT_ID";
    private static final String P_DFLT_REPORT_MODE = "P_DFLT_REPORT_MODE";
    private static final String P_REPORT_CLASS = "P_REPORT_CLASS";
    private static final String P_REPORT_TOOL = "P_REPORT_TOOL";
    private static final String P_DFLT_FILE_FORMAT = "P_DFLT_FILE_FORMAT";
    private static final String P_EXECUTION_MODE = "P_EXECUTION_MODE";
    private static final String P_ONLINE_REPORT_YN = "P_ONLINE_REPORT_YN";
    private static final String P_TRANSACTION_BASED_YN = "P_TRANSACTION_BASED_YN";
    private static final String P_REPORT_GROUP_ID = "P_REPORT_GROUP_ID";
    private static final String P_ONLINE_PRINT_FILE_NAME = "P_ONLINE_PRINT_FILE_NAME";
    private static final String P_WS_NO = "P_WS_NO";
    private static final String P_DOCUMENT_ID = "P_DOCUMENT_ID";
    private static final String P_LOCATION_VARRAY = "P_LOCATION_VARRAY";


    /**
     * Test {@link DocumentGenerationServiceImpl#generateDocument(String, String, String, String, String, String, String, String, String, Object[], String, int, Map)}.
     * <ul>
     *   <li>Given {@link EntityManager}.</li>
     *   <li>When empty string.</li>
     * </ul>
     * <p>
     * Method under test: {@link DocumentGenerationServiceImpl#generateDocument(String, String, String, String, String, String, String, String, String, Object[], String, int, Map)}
     */
    @Test
    @DisplayName("Test generateDocument(String, String, String, String, String, String, String, String, String, Object[], String, int, Map); given EntityManager; when empty string")
    @Tag("MaintainedByDiffblue")
    void testGenerateDocument_givenEntityManager_whenEmptyString() throws IOException, InterruptedException {
        // Arrange, Act and Assert
        assertThrows(BusinessException.class,
                () -> documentGenerationServiceImpl.generateDocument("Ws No", null, "42", "", "janedoe", "Section Code", "42",
                        "en", "Destination Type", new Object[]{"Location Array"}, "42", 1, new HashMap<>()));
    }

    /**
     * Test {@link DocumentGenerationServiceImpl#generateDocument(String, String, String, String, String, String, String, String, String, Object[], String, int, Map)}.
     * <ul>
     *   <li>Given {@link EntityManager}.</li>
     *   <li>When {@code null}.</li>
     *   <li>Then throw {@link BusinessException}.</li>
     * </ul>
     * <p>
     * Method under test: {@link DocumentGenerationServiceImpl#generateDocument(String, String, String, String, String, String, String, String, String, Object[], String, int, Map)}
     */
    @Test
    @DisplayName("Test generateDocument(String, String, String, String, String, String, String, String, String, Object[], String, int, Map); given EntityManager; when 'null'; then throw BusinessException")
    @Tag("MaintainedByDiffblue")
    void testGenerateDocument_givenEntityManager_whenNull_thenThrowBusinessException()
            throws IOException, InterruptedException {
        assertThrows(BusinessException.class,
                () -> documentGenerationServiceImpl.generateDocument("Ws No", null, "42", null, "janedoe", "Section Code", "42",
                        "en", "Destination Type", new Object[]{"Location Array"}, "42", 1, new HashMap<>()));
    }

    /**
     * Test {@link DocumentGenerationServiceImpl#generateDocument(String, String, String, String, String, String, String, String, String, Object[], String, int, Map)}.
     * <ul>
     *   <li>Then calls {@link EntityManager#createStoredProcedureQuery(String)}.</li>
     * </ul>
     * <p>
     * Method under test: {@link DocumentGenerationServiceImpl#generateDocument(String, String, String, String, String, String, String, String, String, Object[], String, int, Map)}
     */
    @Test
    @DisplayName("Should throw BusinessException when getReportProperties2T fails")
    void testGenerateDocument_whenGetReportProperties2TFails() throws IOException, InterruptedException {
        String wsNo = "Ws No";
        String pFacilityId = "FAC001";
        String pModuleId = "MOD001";
        String pDocumentId = "DOC001";
        String userName = "janedoe";
        String sectionCode = "SectionA";
        String specimenNumber = "SPEC001";
        String languageId = "en";
        String destinationType = "D";
        Object[] locationArray = new Object[]{"location"};
        String sessionId = "SID001";
        int lNoOfCopies = 1;
        Map<String, Object> additionalParams = new HashMap<>();

        doThrow(new BusinessException("ERR_CODE", "Simulated failure"))
                .when(documentGenerationServiceImpl)
                .getReportProperties2T(anyString(), anyString(), anyString());

        assertThrows(BusinessException.class, () ->
                documentGenerationServiceImpl.generateDocument(
                        wsNo, pFacilityId, pModuleId, pDocumentId,
                        userName, sectionCode, specimenNumber, languageId,
                        destinationType, locationArray, sessionId, lNoOfCopies, additionalParams
                )
        );
    }

    /**
     * Test {@link DocumentGenerationServiceImpl#getReportProperties2T(String, String, String)}.
     * <ul>
     * </ul>
     * <p>
     * Method under test: {@link DocumentGenerationServiceImpl#getReportProperties2T(String, String, String)}
     */
    @Test
    @DisplayName("Test getReportProperties2T returns output from stored procedure")
    void testGetReportProperties2T_returnsExpectedValues() {
        String facilityId = "FAC001";
        String moduleId = "MOD001";
        String reportId = "REP001";

        when(entityManager.createStoredProcedureQuery("AppPrint.GET_REPORT_PROPERTIES_2T"))
                .thenReturn(storedProcedureQuery);

        when(storedProcedureQuery.registerStoredProcedureParameter(anyString(), any(), any()))
                .thenReturn(storedProcedureQuery);

        when(storedProcedureQuery.setParameter(anyString(), any()))
                .thenReturn(storedProcedureQuery);

        when(storedProcedureQuery.execute()).thenReturn(true);

        when(storedProcedureQuery.getOutputParameterValue("P_DFLT_REPORT_MODE")).thenReturn("RPT_MODE");
        when(storedProcedureQuery.getOutputParameterValue("P_REPORT_CLASS")).thenReturn("CLASS");
        when(storedProcedureQuery.getOutputParameterValue("P_REPORT_TOOL")).thenReturn("TOOL");
        when(storedProcedureQuery.getOutputParameterValue("P_EXECUTABLE_NAME")).thenReturn("EXEC_NAME");
        when(storedProcedureQuery.getOutputParameterValue("P_DFLT_FILE_FORMAT")).thenReturn("PDF");
        when(storedProcedureQuery.getOutputParameterValue("P_EXECUTION_MODE")).thenReturn("AUTO");
        when(storedProcedureQuery.getOutputParameterValue("P_ONLINE_REPORT_YN")).thenReturn("Y");
        when(storedProcedureQuery.getOutputParameterValue("P_FACILITY_BASED_YN")).thenReturn("Y"); // <-- fixed key
        when(storedProcedureQuery.getOutputParameterValue("P_TRANSACTION_BASED_YN")).thenReturn("N");
        when(storedProcedureQuery.getOutputParameterValue("P_REPORT_GROUP_ID")).thenReturn("GRP123");
        when(storedProcedureQuery.getOutputParameterValue("P_ONLINE_PRINT_FILE_NAME")).thenReturn("file.prn");
        when(storedProcedureQuery.getOutputParameterValue("P_ONLINE_PRINTER_NAME")).thenReturn("PRINTER_01");

        Map<String, Object> result = documentGenerationServiceImpl.getReportProperties2T(facilityId, moduleId, reportId);

        assertEquals("Y", result.get("P_FACILITY_BASED_YN"));
        assertEquals("EXEC_NAME", result.get("P_EXECUTABLE_NAME"));
        assertEquals(12, result.size());
    }


    /**
     * Test {@link DocumentGenerationServiceImpl#getRoutingPrinterProperty(String, String, String, String, String, String, String, Object[])}.
     * <p>
     * Method under test: {@link DocumentGenerationServiceImpl#getRoutingPrinterProperty(String, String, String, String, String, String, String, Object[])}
     */
    @Test
    @DisplayName("Test getRoutingPrinterProperty(String, String, String, String, String, String, String, Object[])")
    @Tag("MaintainedByDiffblue")
    void testGetRoutingPrinterProperty() throws SQLException {
        OracleConnection oracleConnection = mock(OracleConnection.class);
        when(oracleConnection.unwrap()).thenThrow(new NumberFormatException("APPPRINT.LOCATION_REC_TYPE"));
        OracleConnection oracleConnection2 = mock(OracleConnection.class);
        when(oracleConnection2.unwrap()).thenReturn(oracleConnection);
        OracleConnection oracleConnection3 = mock(OracleConnection.class);
        when(oracleConnection3.unwrap()).thenReturn(oracleConnection2);
        OracleConnection oracleConnection4 = mock(OracleConnection.class);
        when(oracleConnection4.unwrap()).thenReturn(oracleConnection3);
        OracleConnection oracleConnection5 = mock(OracleConnection.class);
        when(oracleConnection5.unwrap()).thenReturn(oracleConnection4);
        OracleConnection oracleConnection6 = mock(OracleConnection.class);
        when(oracleConnection6.unwrap()).thenReturn(oracleConnection5);
        OracleConnection oracleConnection7 = mock(OracleConnection.class);
        when(oracleConnection7.unwrap()).thenReturn(oracleConnection6);
        OracleConnection oracleConnection8 = mock(OracleConnection.class);
        when(oracleConnection8.unwrap()).thenReturn(oracleConnection7);
        OracleConnection oracleConnection9 = mock(OracleConnection.class);
        when(oracleConnection9.unwrap()).thenReturn(oracleConnection8);
        OracleConnection oracleConnection10 = mock(OracleConnection.class);
        when(oracleConnection10.unwrap()).thenReturn(oracleConnection9);
        OracleConnection oracleConnection11 = mock(OracleConnection.class);
        when(oracleConnection11.unwrap()).thenReturn(oracleConnection10);
        OracleConnection oracleConnection12 = mock(OracleConnection.class);
        when(oracleConnection12.unwrap()).thenReturn(oracleConnection11);
        OracleConnection oracleConnection13 = mock(OracleConnection.class);
        when(oracleConnection13.unwrap()).thenReturn(oracleConnection12);
        OracleConnection oracleConnection14 = mock(OracleConnection.class);
        when(oracleConnection14.unwrap()).thenReturn(oracleConnection13);
        OracleConnection oracleConnection15 = mock(OracleConnection.class);
        when(oracleConnection15.unwrap()).thenReturn(oracleConnection14);
        OracleConnection oracleConnection16 = mock(OracleConnection.class);
        when(oracleConnection16.unwrap()).thenReturn(oracleConnection15);
        OracleConnection oracleConnection17 = mock(OracleConnection.class);
        when(oracleConnection17.unwrap()).thenReturn(oracleConnection16);
        OracleConnection oracleConnection18 = mock(OracleConnection.class);
        when(oracleConnection18.unwrap()).thenReturn(oracleConnection17);
        OracleConnection oracleConnection19 = mock(OracleConnection.class);
        when(oracleConnection19.unwrap()).thenReturn(oracleConnection18);
        OracleConnection oracleConnection20 = mock(OracleConnection.class);
        when(oracleConnection20.unwrap()).thenReturn(oracleConnection19);
        OracleConnection oracleConnection21 = mock(OracleConnection.class);
        when(oracleConnection21.unwrap()).thenReturn(oracleConnection20);
        OracleConnection oracleConnection22 = mock(OracleConnection.class);
        when(oracleConnection22.unwrap()).thenReturn(oracleConnection21);
        OracleConnection oracleConnection23 = mock(OracleConnection.class);
        when(oracleConnection23.unwrap()).thenReturn(oracleConnection22);
        OracleConnection oracleConnection24 = mock(OracleConnection.class);
        when(oracleConnection24.unwrap()).thenReturn(oracleConnection23);
        OracleConnection oracleConnection25 = mock(OracleConnection.class);
        when(oracleConnection25.unwrap()).thenReturn(oracleConnection24);
        OracleConnection oracleConnection26 = mock(OracleConnection.class);
        when(oracleConnection26.unwrap()).thenReturn(oracleConnection25);
        OracleConnection oracleConnection27 = mock(OracleConnection.class);
        when(oracleConnection27.unwrap()).thenReturn(oracleConnection26);
        OracleConnection oracleConnection28 = mock(OracleConnection.class);
        when(oracleConnection28.unwrap()).thenReturn(oracleConnection27);
        OracleConnection oracleConnection29 = mock(OracleConnection.class);
        when(oracleConnection29.unwrap()).thenReturn(oracleConnection28);
        OracleConnection oracleConnection30 = mock(OracleConnection.class);
        when(oracleConnection30.unwrap()).thenReturn(oracleConnection29);
        OracleConnection oracleConnection31 = mock(OracleConnection.class);
        when(oracleConnection31.unwrap()).thenReturn(oracleConnection30);
        OracleConnection oracleConnection32 = mock(OracleConnection.class);
        when(oracleConnection32.unwrap()).thenReturn(oracleConnection31);
        OracleConnection oracleConnection33 = mock(OracleConnection.class);
        when(oracleConnection33.unwrap()).thenReturn(oracleConnection32);
        OracleConnection oracleConnection34 = mock(OracleConnection.class);
        when(oracleConnection34.unwrap()).thenReturn(oracleConnection33);
        OracleConnection oracleConnection35 = mock(OracleConnection.class);
        when(oracleConnection35.unwrap()).thenReturn(oracleConnection34);
        OracleConnection oracleConnection36 = mock(OracleConnection.class);
        when(oracleConnection36.unwrap()).thenReturn(oracleConnection35);
        OracleConnection oracleConnection37 = mock(OracleConnection.class);
        when(oracleConnection37.unwrap()).thenReturn(oracleConnection36);
        OracleConnection oracleConnection38 = mock(OracleConnection.class);
        when(oracleConnection38.unwrap()).thenReturn(oracleConnection37);
        OracleConnection oracleConnection39 = mock(OracleConnection.class);
        when(oracleConnection39.unwrap()).thenReturn(oracleConnection38);
        OracleConnection oracleConnection40 = mock(OracleConnection.class);
        when(oracleConnection40.unwrap()).thenReturn(oracleConnection39);
        OracleConnection oracleConnection41 = mock(OracleConnection.class);
        when(oracleConnection41.unwrap()).thenReturn(oracleConnection40);
        OracleConnection oracleConnection42 = mock(OracleConnection.class);
        when(oracleConnection42.unwrap()).thenReturn(oracleConnection41);
        OracleConnection oracleConnection43 = mock(OracleConnection.class);
        when(oracleConnection43.unwrap()).thenReturn(oracleConnection42);
        OracleConnection oracleConnection44 = mock(OracleConnection.class);
        when(oracleConnection44.unwrap()).thenReturn(oracleConnection43);
        OracleConnection oracleConnection45 = mock(OracleConnection.class);
        when(oracleConnection45.unwrap()).thenReturn(oracleConnection44);
        OracleConnection oracleConnection46 = mock(OracleConnection.class);
        when(oracleConnection46.unwrap()).thenReturn(oracleConnection45);
        OracleConnection oracleConnection47 = mock(OracleConnection.class);
        when(oracleConnection47.unwrap()).thenReturn(oracleConnection46);
        OracleConnection oracleConnection48 = mock(OracleConnection.class);
        when(oracleConnection48.unwrap()).thenReturn(oracleConnection47);
        OracleConnection oracleConnection49 = mock(OracleConnection.class);
        when(oracleConnection49.unwrap()).thenReturn(oracleConnection48);
        OracleConnection oracleConnection50 = mock(OracleConnection.class);
        when(oracleConnection50.unwrap()).thenReturn(oracleConnection49);
        OracleConnection oracleConnection51 = mock(OracleConnection.class);
        when(oracleConnection51.unwrap()).thenReturn(oracleConnection50);
        OracleConnection oracleConnection52 = mock(OracleConnection.class);
        when(oracleConnection52.unwrap()).thenReturn(oracleConnection51);
        OracleConnection oracleConnection53 = mock(OracleConnection.class);
        when(oracleConnection53.unwrap()).thenReturn(oracleConnection52);
        OracleConnection oracleConnection54 = mock(OracleConnection.class);
        when(oracleConnection54.unwrap()).thenReturn(oracleConnection53);
        OracleConnection oracleConnection55 = mock(OracleConnection.class);
        when(oracleConnection55.unwrap()).thenReturn(oracleConnection54);
        OracleConnection oracleConnection56 = mock(OracleConnection.class);
        when(oracleConnection56.unwrap()).thenReturn(oracleConnection55);
        OracleConnection oracleConnection57 = mock(OracleConnection.class);
        when(oracleConnection57.unwrap()).thenReturn(oracleConnection56);
        OracleConnection oracleConnection58 = mock(OracleConnection.class);
        when(oracleConnection58.unwrap()).thenReturn(oracleConnection57);
        OracleConnection oracleConnection59 = mock(OracleConnection.class);
        when(oracleConnection59.unwrap()).thenReturn(oracleConnection58);
        OracleConnection oracleConnection60 = mock(OracleConnection.class);
        when(oracleConnection60.unwrap()).thenReturn(oracleConnection59);
        OracleConnection oracleConnection61 = mock(OracleConnection.class);
        when(oracleConnection61.unwrap()).thenReturn(oracleConnection60);
        OracleConnection oracleConnection62 = mock(OracleConnection.class);
        when(oracleConnection62.unwrap()).thenReturn(oracleConnection61);
        OracleConnection oracleConnection63 = mock(OracleConnection.class);
        when(oracleConnection63.unwrap()).thenReturn(oracleConnection62);
        OracleConnection oracleConnection64 = mock(OracleConnection.class);
        when(oracleConnection64.unwrap()).thenReturn(oracleConnection63);
        OracleConnection oracleConnection65 = mock(OracleConnection.class);
        when(oracleConnection65.unwrap()).thenReturn(oracleConnection64);
        OracleConnection oracleConnection66 = mock(OracleConnection.class);
        when(oracleConnection66.unwrap()).thenReturn(oracleConnection65);
        OracleConnection oracleConnection67 = mock(OracleConnection.class);
        when(oracleConnection67.unwrap()).thenReturn(oracleConnection66);
        OracleConnection oracleConnection68 = mock(OracleConnection.class);
        when(oracleConnection68.unwrap()).thenReturn(oracleConnection67);
        OracleConnection oracleConnection69 = mock(OracleConnection.class);
        when(oracleConnection69.unwrap()).thenReturn(oracleConnection68);
        OracleConnection oracleConnection70 = mock(OracleConnection.class);
        when(oracleConnection70.unwrap()).thenReturn(oracleConnection69);
        OracleConnection oracleConnection71 = mock(OracleConnection.class);
        when(oracleConnection71.unwrap()).thenReturn(oracleConnection70);
        OracleConnection oracleConnection72 = mock(OracleConnection.class);
        when(oracleConnection72.unwrap()).thenReturn(oracleConnection71);
        OracleConnection oracleConnection73 = mock(OracleConnection.class);
        when(oracleConnection73.unwrap()).thenReturn(oracleConnection72);
        OracleConnection oracleConnection74 = mock(OracleConnection.class);
        when(oracleConnection74.unwrap()).thenReturn(oracleConnection73);
        OracleConnection oracleConnection75 = mock(OracleConnection.class);
        when(oracleConnection75.unwrap()).thenReturn(oracleConnection74);
        OracleConnection oracleConnection76 = mock(OracleConnection.class);
        when(oracleConnection76.unwrap()).thenReturn(oracleConnection75);
        OracleConnection oracleConnection77 = mock(OracleConnection.class);
        when(oracleConnection77.unwrap()).thenReturn(oracleConnection76);
        OracleConnection oracleConnection78 = mock(OracleConnection.class);
        when(oracleConnection78.unwrap()).thenReturn(oracleConnection77);
        OracleConnection oracleConnection79 = mock(OracleConnection.class);
        when(oracleConnection79.unwrap()).thenReturn(oracleConnection78);
        OracleConnection oracleConnection80 = mock(OracleConnection.class);
        when(oracleConnection80.unwrap()).thenReturn(oracleConnection79);
        OracleConnection oracleConnection81 = mock(OracleConnection.class);
        when(oracleConnection81.unwrap()).thenReturn(oracleConnection80);
        OracleConnection oracleConnection82 = mock(OracleConnection.class);
        when(oracleConnection82.unwrap()).thenReturn(oracleConnection81);
        OracleConnection oracleConnection83 = mock(OracleConnection.class);
        when(oracleConnection83.unwrap()).thenReturn(oracleConnection82);
        OracleConnection oracleConnection84 = mock(OracleConnection.class);
        when(oracleConnection84.unwrap()).thenReturn(oracleConnection83);
        OracleConnection oracleConnection85 = mock(OracleConnection.class);
        when(oracleConnection85.unwrap()).thenReturn(oracleConnection84);
        OracleConnection oracleConnection86 = mock(OracleConnection.class);
        when(oracleConnection86.unwrap()).thenReturn(oracleConnection85);
        OracleConnection oracleConnection87 = mock(OracleConnection.class);
        when(oracleConnection87.unwrap()).thenReturn(oracleConnection86);
        OracleConnection oracleConnection88 = mock(OracleConnection.class);
        when(oracleConnection88.unwrap()).thenReturn(oracleConnection87);
        OracleConnection oracleConnection89 = mock(OracleConnection.class);
        when(oracleConnection89.unwrap()).thenReturn(oracleConnection88);
        OracleConnection oracleConnection90 = mock(OracleConnection.class);
        when(oracleConnection90.unwrap()).thenReturn(oracleConnection89);
        OracleConnection oracleConnection91 = mock(OracleConnection.class);
        when(oracleConnection91.unwrap()).thenReturn(oracleConnection90);
        OracleConnection oracleConnection92 = mock(OracleConnection.class);
        when(oracleConnection92.unwrap()).thenReturn(oracleConnection91);
        OracleConnection oracleConnection93 = mock(OracleConnection.class);
        when(oracleConnection93.unwrap()).thenReturn(oracleConnection92);
        OracleConnection oracleConnection94 = mock(OracleConnection.class);
        when(oracleConnection94.unwrap()).thenReturn(oracleConnection93);
        OracleConnection oracleConnection95 = mock(OracleConnection.class);
        when(oracleConnection95.unwrap()).thenReturn(oracleConnection94);
        Connection connection = mock(Connection.class);
        when(connection.unwrap(Mockito.<Class<OracleConnection>>any())).thenReturn(oracleConnection95);
        doNothing().when(connection).close();
        when(dataSource.getConnection()).thenReturn(connection);

        assertThrows(BusinessException.class, () -> documentGenerationServiceImpl.getRoutingPrinterProperty("Ws No", "42",
                "42", "42", "42", "Facility Based Yn", "Transaction Based Yn", new Object[]{"Location Array"}));
        verify(connection).close();
        verify(connection).unwrap(isA(Class.class));
        verify(dataSource).getConnection();
        verify(oracleConnection).unwrap();
        verify(oracleConnection95, atLeast(1)).unwrap();
        verify(oracleConnection94, atLeast(1)).unwrap();
        verify(oracleConnection93, atLeast(1)).unwrap();
        verify(oracleConnection92, atLeast(1)).unwrap();
        verify(oracleConnection91, atLeast(1)).unwrap();
        verify(oracleConnection90, atLeast(1)).unwrap();
        verify(oracleConnection89, atLeast(1)).unwrap();
        verify(oracleConnection88, atLeast(1)).unwrap();
        verify(oracleConnection87, atLeast(1)).unwrap();
        verify(oracleConnection86, atLeast(1)).unwrap();
        verify(oracleConnection85, atLeast(1)).unwrap();
        verify(oracleConnection84, atLeast(1)).unwrap();
        verify(oracleConnection83, atLeast(1)).unwrap();
        verify(oracleConnection82, atLeast(1)).unwrap();
        verify(oracleConnection81, atLeast(1)).unwrap();
        verify(oracleConnection80, atLeast(1)).unwrap();
        verify(oracleConnection79, atLeast(1)).unwrap();
        verify(oracleConnection78, atLeast(1)).unwrap();
        verify(oracleConnection77, atLeast(1)).unwrap();
        verify(oracleConnection76, atLeast(1)).unwrap();
        verify(oracleConnection75, atLeast(1)).unwrap();
        verify(oracleConnection74, atLeast(1)).unwrap();
        verify(oracleConnection73, atLeast(1)).unwrap();
        verify(oracleConnection72, atLeast(1)).unwrap();
        verify(oracleConnection71, atLeast(1)).unwrap();
        verify(oracleConnection70, atLeast(1)).unwrap();
        verify(oracleConnection69, atLeast(1)).unwrap();
        verify(oracleConnection68, atLeast(1)).unwrap();
        verify(oracleConnection67, atLeast(1)).unwrap();
        verify(oracleConnection66, atLeast(1)).unwrap();
        verify(oracleConnection65, atLeast(1)).unwrap();
        verify(oracleConnection64, atLeast(1)).unwrap();
        verify(oracleConnection63, atLeast(1)).unwrap();
        verify(oracleConnection62, atLeast(1)).unwrap();
        verify(oracleConnection61, atLeast(1)).unwrap();
        verify(oracleConnection60, atLeast(1)).unwrap();
        verify(oracleConnection59, atLeast(1)).unwrap();
        verify(oracleConnection58, atLeast(1)).unwrap();
        verify(oracleConnection57, atLeast(1)).unwrap();
        verify(oracleConnection56, atLeast(1)).unwrap();
        verify(oracleConnection55, atLeast(1)).unwrap();
        verify(oracleConnection54, atLeast(1)).unwrap();
        verify(oracleConnection53, atLeast(1)).unwrap();
        verify(oracleConnection52, atLeast(1)).unwrap();
        verify(oracleConnection51, atLeast(1)).unwrap();
        verify(oracleConnection50, atLeast(1)).unwrap();
        verify(oracleConnection49, atLeast(1)).unwrap();
        verify(oracleConnection48, atLeast(1)).unwrap();
        verify(oracleConnection47, atLeast(1)).unwrap();
        verify(oracleConnection46, atLeast(1)).unwrap();
        verify(oracleConnection45, atLeast(1)).unwrap();
        verify(oracleConnection44, atLeast(1)).unwrap();
        verify(oracleConnection43, atLeast(1)).unwrap();
        verify(oracleConnection42, atLeast(1)).unwrap();
        verify(oracleConnection41, atLeast(1)).unwrap();
        verify(oracleConnection40, atLeast(1)).unwrap();
        verify(oracleConnection39, atLeast(1)).unwrap();
        verify(oracleConnection38, atLeast(1)).unwrap();
        verify(oracleConnection37, atLeast(1)).unwrap();
        verify(oracleConnection36, atLeast(1)).unwrap();
        verify(oracleConnection35, atLeast(1)).unwrap();
        verify(oracleConnection34, atLeast(1)).unwrap();
        verify(oracleConnection33, atLeast(1)).unwrap();
        verify(oracleConnection32, atLeast(1)).unwrap();
        verify(oracleConnection31, atLeast(1)).unwrap();
        verify(oracleConnection30, atLeast(1)).unwrap();
        verify(oracleConnection29, atLeast(1)).unwrap();
        verify(oracleConnection28, atLeast(1)).unwrap();
        verify(oracleConnection27, atLeast(1)).unwrap();
        verify(oracleConnection26, atLeast(1)).unwrap();
        verify(oracleConnection25, atLeast(1)).unwrap();
        verify(oracleConnection24, atLeast(1)).unwrap();
        verify(oracleConnection23, atLeast(1)).unwrap();
        verify(oracleConnection22, atLeast(1)).unwrap();
        verify(oracleConnection21, atLeast(1)).unwrap();
        verify(oracleConnection20, atLeast(1)).unwrap();
        verify(oracleConnection19, atLeast(1)).unwrap();
        verify(oracleConnection18, atLeast(1)).unwrap();
        verify(oracleConnection17, atLeast(1)).unwrap();
        verify(oracleConnection16, atLeast(1)).unwrap();
        verify(oracleConnection15, atLeast(1)).unwrap();
        verify(oracleConnection14, atLeast(1)).unwrap();
        verify(oracleConnection13, atLeast(1)).unwrap();
        verify(oracleConnection12, atLeast(1)).unwrap();
        verify(oracleConnection11, atLeast(1)).unwrap();
        verify(oracleConnection10, atLeast(1)).unwrap();
        verify(oracleConnection9, atLeast(1)).unwrap();
        verify(oracleConnection8, atLeast(1)).unwrap();
        verify(oracleConnection7, atLeast(1)).unwrap();
        verify(oracleConnection6, atLeast(1)).unwrap();
        verify(oracleConnection5, atLeast(1)).unwrap();
        verify(oracleConnection4, atLeast(1)).unwrap();
        verify(oracleConnection3, atLeast(1)).unwrap();
        verify(oracleConnection2, atLeast(1)).unwrap();
    }

    /**
     * Test {@link DocumentGenerationServiceImpl#validateAndProcessPrinter(String, String, String, String, String, String, String, String, String, String, StringBuilder)}.
     * <ul>
     *   <li>Then calls {@link EntityManager#createStoredProcedureQuery(String)}.</li>
     * </ul>
     * <p>
     * Method under test: {@link DocumentGenerationServiceImpl#validateAndProcessPrinter(String, String, String, String, String, String, String, String, String, String, StringBuilder)}
     */
    @Test
    @DisplayName("Test validateAndProcessPrinter(String, String, String, String, String, String, String, String, String, String, StringBuilder); then calls createStoredProcedureQuery(String)")
    @Tag("MaintainedByDiffblue")
    void testValidateAndProcessPrinter_thenCallsCreateStoredProcedureQuery() {
        SyPrintDriver syPrintDriver = new SyPrintDriver();
        syPrintDriver.setAddDateTime("2020-03-01");
        syPrintDriver.setDestPortName("Dest Port Name");
        syPrintDriver.setErrorText("An error occurred");
        syPrintDriver.setNumOfPages(10);
        syPrintDriver.setPrinterDriver("Printer Driver");
        syPrintDriver.setPrinterName("Printer Name");
        syPrintDriver.setSessionId("42");

        SyPrintDriver syPrintDriver2 = new SyPrintDriver();
        syPrintDriver2.setAddDateTime("2020-03-01");
        syPrintDriver2.setDestPortName("Dest Port Name");
        syPrintDriver2.setErrorText("An error occurred");
        syPrintDriver2.setNumOfPages(10);
        syPrintDriver2.setPrinterDriver("Printer Driver");
        syPrintDriver2.setPrinterName("Printer Name");
        syPrintDriver2.setSessionId("42");
        Optional<SyPrintDriver> ofResult = Optional.of(syPrintDriver2);
        when(syPrintDriverRepository.save(Mockito.<SyPrintDriver>any())).thenReturn(syPrintDriver);
        when(syPrintDriverRepository.findById(Mockito.<String>any())).thenReturn(ofResult);
        when(entityManager.createStoredProcedureQuery(Mockito.<String>any()))
                .thenThrow(new BusinessException("An error occurred", "An error occurred"));

        assertThrows(BusinessException.class,
                () -> documentGenerationServiceImpl.validateAndProcessPrinter("42", "2020-03-01", "Printer Name", "Queue Name",
                        "42", "42", "Ws No", "42", "42", "janedoe", new StringBuilder("foo")));
        verify(entityManager).createStoredProcedureQuery(eq("Appprint.REGISTER_ERROR"));
        verify(syPrintDriverRepository).findById(eq("42"));
        verify(syPrintDriverRepository).save(isA(SyPrintDriver.class));
    }

    /**
     * Test {@link DocumentGenerationServiceImpl#validateAndProcessPrinter(String, String, String, String, String, String, String, String, String, String, StringBuilder)}.
     * <ul>
     *   <li>Then calls {@link SyPrintDriver#getAddDateTime()}.</li>
     * </ul>
     * <p>
     * Method under test: {@link DocumentGenerationServiceImpl#validateAndProcessPrinter(String, String, String, String, String, String, String, String, String, String, StringBuilder)}
     */
    @Test
    @DisplayName("Test validateAndProcessPrinter(String, String, String, String, String, String, String, String, String, String, StringBuilder); then calls getAddDateTime()")
    @Tag("MaintainedByDiffblue")
    void testValidateAndProcessPrinter_thenCallsGetAddDateTime() {
        SyPrintDriver syPrintDriver = new SyPrintDriver();
        syPrintDriver.setAddDateTime("2020-03-01");
        syPrintDriver.setDestPortName("Dest Port Name");
        syPrintDriver.setErrorText("An error occurred");
        syPrintDriver.setNumOfPages(10);
        syPrintDriver.setPrinterDriver("Printer Driver");
        syPrintDriver.setPrinterName("Printer Name");
        syPrintDriver.setSessionId("42");
        SyPrintDriver syPrintDriver2 = mock(SyPrintDriver.class);
        when(syPrintDriver2.getNumOfPages()).thenThrow(new BusinessException("An error occurred", "An error occurred"));
        when(syPrintDriver2.getAddDateTime()).thenReturn("2020-03-01");
        doNothing().when(syPrintDriver2).setAddDateTime(Mockito.<String>any());
        doNothing().when(syPrintDriver2).setDestPortName(Mockito.<String>any());
        doNothing().when(syPrintDriver2).setErrorText(Mockito.<String>any());
        doNothing().when(syPrintDriver2).setNumOfPages(Mockito.<Integer>any());
        doNothing().when(syPrintDriver2).setPrinterDriver(Mockito.<String>any());
        doNothing().when(syPrintDriver2).setPrinterName(Mockito.<String>any());
        doNothing().when(syPrintDriver2).setSessionId(Mockito.<String>any());
        syPrintDriver2.setAddDateTime("2020-03-01");
        syPrintDriver2.setDestPortName("Dest Port Name");
        syPrintDriver2.setErrorText("An error occurred");
        syPrintDriver2.setNumOfPages(10);
        syPrintDriver2.setPrinterDriver("Printer Driver");
        syPrintDriver2.setPrinterName("Printer Name");
        syPrintDriver2.setSessionId("42");
        Optional<SyPrintDriver> ofResult = Optional.of(syPrintDriver2);
        SyPrintDriverRepository syPrintDriverRepository = mock(SyPrintDriverRepository.class);
        when(syPrintDriverRepository.save(Mockito.<SyPrintDriver>any())).thenReturn(syPrintDriver);
        when(syPrintDriverRepository.findById(Mockito.<String>any())).thenReturn(ofResult);
        RunOracleReportService runOracleReportService = mock(RunOracleReportService.class);
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        DocumentGenerationServiceImpl documentGenerationServiceImpl = new DocumentGenerationServiceImpl(
                runOracleReportService, syPrintDriverRepository, jdbcTemplate, new SessionDelegatorBaseImpl(null),
                mock(DataSource.class));

        assertThrows(BusinessException.class,
                () -> documentGenerationServiceImpl.validateAndProcessPrinter("42", "2020-03-01", "Printer Name", "Queue Name",
                        "42", "42", "Ws No", "42", "42", "janedoe", new StringBuilder("foo")));
        verify(syPrintDriver2).getAddDateTime();
        verify(syPrintDriver2).getNumOfPages();
        verify(syPrintDriver2).setAddDateTime(eq("2020-03-01"));
        verify(syPrintDriver2).setDestPortName(eq("Dest Port Name"));
        verify(syPrintDriver2).setErrorText(eq("An error occurred"));
        verify(syPrintDriver2).setNumOfPages(eq(10));
        verify(syPrintDriver2).setPrinterDriver(eq("Printer Driver"));
        verify(syPrintDriver2).setPrinterName(eq("Printer Name"));
        verify(syPrintDriver2).setSessionId(eq("42"));
        verify(syPrintDriverRepository).findById(eq("42"));
        verify(syPrintDriverRepository).save(isA(SyPrintDriver.class));
    }

    /**
     * Test {@link DocumentGenerationServiceImpl#validateAndProcessPrinter(String, String, String, String, String, String, String, String, String, String, StringBuilder)}.
     * <ul>
     *   <li>When {@code \\}.</li>
     *   <li>Then calls {@link SyPrintDriver#getAddDateTime()}.</li>
     * </ul>
     * <p>
     * Method under test: {@link DocumentGenerationServiceImpl#validateAndProcessPrinter(String, String, String, String, String, String, String, String, String, String, StringBuilder)}
     */
    @Test
    @DisplayName("Test validateAndProcessPrinter(String, String, String, String, String, String, String, String, String, String, StringBuilder); when '\\\\'; then calls getAddDateTime()")
    @Tag("MaintainedByDiffblue")
    void testValidateAndProcessPrinter_whenBackslashBackslash_thenCallsGetAddDateTime() {
        SyPrintDriver syPrintDriver = new SyPrintDriver();
        syPrintDriver.setAddDateTime("2020-03-01");
        syPrintDriver.setDestPortName("Dest Port Name");
        syPrintDriver.setErrorText("An error occurred");
        syPrintDriver.setNumOfPages(10);
        syPrintDriver.setPrinterDriver("Printer Driver");
        syPrintDriver.setPrinterName("Printer Name");
        syPrintDriver.setSessionId("42");
        SyPrintDriver syPrintDriver2 = mock(SyPrintDriver.class);
        when(syPrintDriver2.getNumOfPages()).thenThrow(new BusinessException("An error occurred", "An error occurred"));
        when(syPrintDriver2.getAddDateTime()).thenReturn("2020-03-01");
        doNothing().when(syPrintDriver2).setAddDateTime(Mockito.<String>any());
        doNothing().when(syPrintDriver2).setDestPortName(Mockito.<String>any());
        doNothing().when(syPrintDriver2).setErrorText(Mockito.<String>any());
        doNothing().when(syPrintDriver2).setNumOfPages(Mockito.<Integer>any());
        doNothing().when(syPrintDriver2).setPrinterDriver(Mockito.<String>any());
        doNothing().when(syPrintDriver2).setPrinterName(Mockito.<String>any());
        doNothing().when(syPrintDriver2).setSessionId(Mockito.<String>any());
        syPrintDriver2.setAddDateTime("2020-03-01");
        syPrintDriver2.setDestPortName("Dest Port Name");
        syPrintDriver2.setErrorText("An error occurred");
        syPrintDriver2.setNumOfPages(10);
        syPrintDriver2.setPrinterDriver("Printer Driver");
        syPrintDriver2.setPrinterName("Printer Name");
        syPrintDriver2.setSessionId("42");
        Optional<SyPrintDriver> ofResult = Optional.of(syPrintDriver2);
        SyPrintDriverRepository syPrintDriverRepository = mock(SyPrintDriverRepository.class);
        when(syPrintDriverRepository.save(Mockito.<SyPrintDriver>any())).thenReturn(syPrintDriver);
        when(syPrintDriverRepository.findById(Mockito.<String>any())).thenReturn(ofResult);
        RunOracleReportService runOracleReportService = mock(RunOracleReportService.class);
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        DocumentGenerationServiceImpl documentGenerationServiceImpl = new DocumentGenerationServiceImpl(
                runOracleReportService, syPrintDriverRepository, jdbcTemplate, new SessionDelegatorBaseImpl(null),
                mock(DataSource.class));

        assertThrows(BusinessException.class, () -> documentGenerationServiceImpl.validateAndProcessPrinter("42",
                "2020-03-01", "Printer Name", "\\\\", "42", "42", "Ws No", "42", "42", "janedoe", new StringBuilder("foo")));
        verify(syPrintDriver2).getAddDateTime();
        verify(syPrintDriver2).getNumOfPages();
        verify(syPrintDriver2).setAddDateTime(eq("2020-03-01"));
        verify(syPrintDriver2).setDestPortName(eq("Dest Port Name"));
        verify(syPrintDriver2).setErrorText(eq("An error occurred"));
        verify(syPrintDriver2).setNumOfPages(eq(10));
        verify(syPrintDriver2).setPrinterDriver(eq("Printer Driver"));
        verify(syPrintDriver2).setPrinterName(eq("Printer Name"));
        verify(syPrintDriver2).setSessionId(eq("42"));
        verify(syPrintDriverRepository).findById(eq("42"));
        verify(syPrintDriverRepository).save(isA(SyPrintDriver.class));
    }

    /**
     * Test {@link DocumentGenerationServiceImpl#validateAndProcessPrinter(String, String, String, String, String, String, String, String, String, String, StringBuilder)}.
     * <ul>
     *   <li>When {@code ,}.</li>
     *   <li>Then calls {@link EntityManager#createStoredProcedureQuery(String)}.</li>
     * </ul>
     * <p>
     * Method under test: {@link DocumentGenerationServiceImpl#validateAndProcessPrinter(String, String, String, String, String, String, String, String, String, String, StringBuilder)}
     */
    @Test
    @DisplayName("Test validateAndProcessPrinter(String, String, String, String, String, String, String, String, String, String, StringBuilder); when ','; then calls createStoredProcedureQuery(String)")
    @Tag("MaintainedByDiffblue")
    void testValidateAndProcessPrinter_whenComma_thenCallsCreateStoredProcedureQuery() {
        SyPrintDriver syPrintDriver = new SyPrintDriver();
        syPrintDriver.setAddDateTime("2020-03-01");
        syPrintDriver.setDestPortName("Dest Port Name");
        syPrintDriver.setErrorText("An error occurred");
        syPrintDriver.setNumOfPages(10);
        syPrintDriver.setPrinterDriver("Printer Driver");
        syPrintDriver.setPrinterName("Printer Name");
        syPrintDriver.setSessionId("42");

        SyPrintDriver syPrintDriver2 = new SyPrintDriver();
        syPrintDriver2.setAddDateTime("2020-03-01");
        syPrintDriver2.setDestPortName("Dest Port Name");
        syPrintDriver2.setErrorText("An error occurred");
        syPrintDriver2.setNumOfPages(10);
        syPrintDriver2.setPrinterDriver("Printer Driver");
        syPrintDriver2.setPrinterName("Printer Name");
        syPrintDriver2.setSessionId("42");
        Optional<SyPrintDriver> ofResult = Optional.of(syPrintDriver2);
        when(syPrintDriverRepository.save(Mockito.<SyPrintDriver>any())).thenReturn(syPrintDriver);
        when(syPrintDriverRepository.findById(Mockito.<String>any())).thenReturn(ofResult);
        when(entityManager.createStoredProcedureQuery(Mockito.<String>any()))
                .thenThrow(new BusinessException("An error occurred", "An error occurred"));

        assertThrows(BusinessException.class, () -> documentGenerationServiceImpl.validateAndProcessPrinter("42",
                "2020-03-01", "Printer Name", ",", "42", "42", "Ws No", "42", "42", "janedoe", new StringBuilder("foo")));
        verify(entityManager).createStoredProcedureQuery(eq("Appprint.REGISTER_ERROR"));
        verify(syPrintDriverRepository).findById(eq("42"));
        verify(syPrintDriverRepository).save(isA(SyPrintDriver.class));
    }

    @Test
    void testParseSingleValue_withNullInput_returnsNull() {
        assertNull(documentGenerationServiceImpl.parseSingleValue(null));
    }

    @Test
    void testParseSingleValue_withNoComma_returnsSameString() {
        String input = "SingleValue";
        String result = documentGenerationServiceImpl.parseSingleValue(input);
        assertEquals("SingleValue", result);
    }

    @Test
    void testParseSingleValue_withComma_returnsSubstringBeforeComma() {
        String input = "Value1,Value2,Value3";
        String result = documentGenerationServiceImpl.parseSingleValue(input);
        assertEquals("Value1", result);
    }

    @Test
    void testParseNumberOfCopies_validNumber_returnsParsedValue() {
        int result = documentGenerationServiceImpl.parseNumberOfCopies("5");
        assertEquals(5, result);
    }

    @Test
    void testParseNumberOfCopies_invalidNumber_returnsDefault() {
        int result = documentGenerationServiceImpl.parseNumberOfCopies("abc");
        assertEquals(1, result); // fallback when parsing fails
    }

    @Test
    void testParseNumberOfCopies_nullInput_returnsDefault() {
        int result = documentGenerationServiceImpl.parseNumberOfCopies(null);
        assertEquals(1, result); // default for null input
    }

    @Test
    void testValidateAndProcessPrinter_whenPrinterNameOrQueueNameIsNull_doesNothing() {
        String sessionId = "SID001";
        String programDateTime = "2024-01-01 10:00:00";
        String facilityId = "FAC123";
        String moduleId = "MOD123";
        String wsNo = "WS123";
        String reportId = "REP001";
        String documentId = "DOC001";
        String userName = "john.doe";
        StringBuilder validPrinterNamesBuilder = new StringBuilder();

        documentGenerationServiceImpl.validateAndProcessPrinter(sessionId, programDateTime,
                null, "SomeQueue", facilityId, moduleId, wsNo,
                reportId, documentId, userName, validPrinterNamesBuilder);

        documentGenerationServiceImpl.validateAndProcessPrinter(sessionId, programDateTime,
                "SomePrinter", null, facilityId, moduleId, wsNo,
                reportId, documentId, userName, validPrinterNamesBuilder);

        verifyNoInteractions(syPrintDriverRepository);
    }

    @Test
    void testValidateAndProcessPrinter_noOfPagesNotOne_callsRegisterError() {
        DocumentGenerationServiceImpl service = spy(new DocumentGenerationServiceImpl(null, syPrintDriverRepository, null, null, null));
        doReturn(0).when(service).validatePrinter(anyString(), anyString());
        doReturn(new SyPrintDriver()).when(service).createPrinterDriver(any(), any(), any(), any());
        doNothing().when(service).registerError(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

        StringBuilder builder = new StringBuilder();

        service.validateAndProcessPrinter("SID", "TIME", "PRINTER", "QUEUE", "FAC", "MOD", "WS", "REP", "DOC", "USER", builder);

        verify(service).registerError(eq("SID"), eq("TIME"), eq("Invalid Printer"),
                eq("FAC"), eq("MOD"), eq("WS"), eq("REP"), eq("DOC"), eq("E"),
                eq("0"), eq("0"), eq("USER"), eq("0"));
        verify(service, never()).addToValidPrinterNames(any(), any(), any());
    }

    @Test
    void testValidateAndProcessPrinter_noOfPagesIsOne_callsAddToValidPrinterNames() {
        DocumentGenerationServiceImpl service = spy(new DocumentGenerationServiceImpl(null, syPrintDriverRepository, null, null, null));
        doReturn(1).when(service).validatePrinter(anyString(), anyString());
        doReturn(new SyPrintDriver()).when(service).createPrinterDriver(any(), any(), any(), any());
        doNothing().when(service).addToValidPrinterNames(any(), any(), any());

        StringBuilder builder = new StringBuilder();

        service.validateAndProcessPrinter("SID", "TIME", "PRINTER", "QUEUE", "FAC", "MOD", "WS", "REP", "DOC", "USER", builder);

        verify(service).addToValidPrinterNames(any(), eq("PRINTER"), eq("QUEUE"));
        verify(service, never()).registerError(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void testAddToValidPrinterNames_queueNameStartsWithBackslash_andBuilderEmpty() {
        StringBuilder builder = new StringBuilder();
        String printerName = "PRINTER01";
        String queueName = "\\\\QUEUE01";

        documentGenerationServiceImpl.addToValidPrinterNames(builder, printerName, queueName);

        assertEquals("\\\\QUEUE01", builder.toString());
    }

    @Test
    void testAddToValidPrinterNames_queueNameDoesNotStartWithBackslash_andBuilderNotEmpty() {
        StringBuilder builder = new StringBuilder("EXISTING");
        String printerName = "PRINTER01";
        String queueName = "QUEUE01";

        documentGenerationServiceImpl.addToValidPrinterNames(builder, printerName, queueName);

        assertEquals("EXISTING,PRINTER01", builder.toString());
    }

    @Test
    @DisplayName("Test registerError calls stored procedure with all parameters")
    void testRegisterError_callsStoredProcedureCorrectly() {
        String sessionId = "SESS001";
        String programDateTime = "2023-01-01 12:00:00";
        String errorText = "Test error";
        String facilityId = "FAC001";
        String moduleId = "MOD001";
        String wsNo = "WS001";
        String reportId = "REP001";
        String reportFileName = "report.pdf";
        String locnType = "TYPE1";
        String locnCode = "LOC001";
        String printerId = "PRINT001";
        String printerName = "Printer1";
        String queueName = "QUEUE1";

        when(entityManager.createStoredProcedureQuery("Appprint.REGISTER_ERROR"))
                .thenReturn(storedProcedureQuery);

        when(storedProcedureQuery.registerStoredProcedureParameter(anyString(), eq(String.class), any(ParameterMode.class)))
                .thenReturn(storedProcedureQuery);

        documentGenerationServiceImpl.registerError(
                sessionId, programDateTime, errorText, facilityId, moduleId,
                wsNo, reportId, reportFileName, locnType, locnCode,
                printerId, printerName, queueName
        );

        verify(storedProcedureQuery).registerStoredProcedureParameter("P_SESSION_ID", String.class, ParameterMode.IN);
        verify(storedProcedureQuery).registerStoredProcedureParameter("P_PROGRAM_DATE_TIME", String.class, ParameterMode.IN);
        verify(storedProcedureQuery).registerStoredProcedureParameter(P_ERROR_TEXT, String.class, ParameterMode.IN);
        verify(storedProcedureQuery).registerStoredProcedureParameter(P_FACILITY_ID, String.class, ParameterMode.IN);
        verify(storedProcedureQuery).registerStoredProcedureParameter(P_MODULE_ID, String.class, ParameterMode.IN);
        verify(storedProcedureQuery).registerStoredProcedureParameter(P_WS_NO, String.class, ParameterMode.IN);
        verify(storedProcedureQuery).registerStoredProcedureParameter(P_REPORT_ID, String.class, ParameterMode.IN);
        verify(storedProcedureQuery).registerStoredProcedureParameter("P_REPORT_FILE_NAME", String.class, ParameterMode.IN);
        verify(storedProcedureQuery).registerStoredProcedureParameter("P_LOCN_TYPE", String.class, ParameterMode.IN);
        verify(storedProcedureQuery).registerStoredProcedureParameter("P_LOCN_CODE", String.class, ParameterMode.IN);
        verify(storedProcedureQuery).registerStoredProcedureParameter("P_PRINTER_ID", String.class, ParameterMode.IN);
        verify(storedProcedureQuery).registerStoredProcedureParameter("P_PRINTER_NAME", String.class, ParameterMode.IN);
        verify(storedProcedureQuery).registerStoredProcedureParameter("P_QUEUE_NAME", String.class, ParameterMode.IN);

        verify(storedProcedureQuery).setParameter("P_SESSION_ID", sessionId);
        verify(storedProcedureQuery).setParameter("P_PROGRAM_DATE_TIME", programDateTime);
        verify(storedProcedureQuery).setParameter(P_ERROR_TEXT, errorText);
        verify(storedProcedureQuery).setParameter(P_FACILITY_ID, facilityId);
        verify(storedProcedureQuery).setParameter(P_MODULE_ID, moduleId);
        verify(storedProcedureQuery).setParameter(P_WS_NO, wsNo);
        verify(storedProcedureQuery).setParameter(P_REPORT_ID, reportId);
        verify(storedProcedureQuery).setParameter("P_REPORT_FILE_NAME", reportFileName);
        verify(storedProcedureQuery).setParameter("P_LOCN_TYPE", locnType);
        verify(storedProcedureQuery).setParameter("P_LOCN_CODE", locnCode);
        verify(storedProcedureQuery).setParameter("P_PRINTER_ID", printerId);
        verify(storedProcedureQuery).setParameter("P_PRINTER_NAME", printerName);
        verify(storedProcedureQuery).setParameter("P_QUEUE_NAME", queueName);

        verify(storedProcedureQuery).execute();
    }

    @Test
    @DisplayName("Should extract complete printer info from valid properties")
    void testExtractPrinterInfo_withCompleteProperties() {
        Map<String, Object> properties = new HashMap<>();
        properties.put(P_PRINTER_NAMES, "Printer1");
        properties.put(P_PRINTER_IDS, "PID001");
        properties.put(P_QUEUE_NAMES, "Queue1");
        properties.put(P_NO_OF_COPIES, "3");

        DocumentGenerationServiceImpl.PrinterInfo result = documentGenerationServiceImpl.extractPrinterInfo(properties);

        assertNotNull(result);
        assertEquals("PID001", result.printerId);
        assertEquals("Printer1", result.printerName);
        assertEquals("Queue1", result.queueName);
        assertEquals(3, result.noCopies);
    }

    @Test
    @DisplayName("Should handle null printer names")
    void testExtractPrinterInfo_withNullPrinterNames() {
        Map<String, Object> properties = new HashMap<>();
        properties.put(P_PRINTER_NAMES, null);

        DocumentGenerationServiceImpl.PrinterInfo result =
                documentGenerationServiceImpl.extractPrinterInfo(properties);

        assertNotNull(result);
        assertNull(result.printerId);
        assertNull(result.printerName);
        assertNull(result.queueName);
        assertEquals(0, result.noCopies);
    }

    @Test
    @DisplayName("Test splitCommaSeparatedString with normal input")
    void testSplitCommaSeparatedString_normalInput() {
        String input = "a,b,c";

        String[] result = documentGenerationServiceImpl.splitCommaSeparatedString(input);

        assertArrayEquals(new String[]{"a", "b", "c"}, result);
    }

    @Test
    @DisplayName("Test splitCommaSeparatedString with empty input")
    void testSplitCommaSeparatedString_emptyInput() {
        String[] result = documentGenerationServiceImpl.splitCommaSeparatedString("");

        assertEquals(0, result.length);
    }

    @Test
    @DisplayName("Test splitCommaSeparatedString with null input")
    void testSplitCommaSeparatedString_nullInput() {
        String[] result = documentGenerationServiceImpl.splitCommaSeparatedString(null);

        assertEquals(0, result.length);
    }

    @Test
    void testPrinterInfoConstructorAssignsFieldsCorrectly() throws Exception {
        Class<?> printerInfoClass = Class.forName("com.user.service.impl.DocumentGenerationServiceImpl$PrinterInfo");

        var constructor = printerInfoClass.getDeclaredConstructor(
                DocumentGenerationServiceImpl.class,
                String.class, String.class, String.class, int.class
        );
        constructor.setAccessible(true);

        Object printerInfo = constructor.newInstance(documentGenerationServiceImpl, "P123", "HP_Printer", "QMain", 2);

        var printerIdField = printerInfoClass.getDeclaredField("printerId");
        var printerNameField = printerInfoClass.getDeclaredField("printerName");
        var queueNameField = printerInfoClass.getDeclaredField("queueName");
        var noCopiesField = printerInfoClass.getDeclaredField("noCopies");

        printerIdField.setAccessible(true);
        printerNameField.setAccessible(true);
        queueNameField.setAccessible(true);
        noCopiesField.setAccessible(true);

        assertEquals("P123", printerIdField.get(printerInfo));
        assertEquals("HP_Printer", printerNameField.get(printerInfo));
        assertEquals("QMain", queueNameField.get(printerInfo));
        assertEquals(2, noCopiesField.get(printerInfo));
    }

    @Test
    void testGetValidPrinters_whenPrinterNamesIsNull_returnsEmptyMap() {
        DocumentGenerationServiceImpl service = new DocumentGenerationServiceImpl(null, null, null, null, null);

        Map<String, String> result = service.getValidPrinters(
                "SID001", "20240620", null, "QueueA",
                "FAC001", "MOD001", "WS01", "REP01", "DOC01", "janedoe"
        );

        assertEquals(0, result.size());
    }

    @Test
    void testGetValidPrinters_withValidPrinterNames_callsProcessPrintersAndReturnsExpectedMap() {
        DocumentGenerationServiceImpl service = Mockito.spy(
                new DocumentGenerationServiceImpl(null, null, null, null, null)
        );

        doAnswer(invocation -> {
            StringBuilder validPrinterNamesBuilder = invocation.getArgument(10);
            validPrinterNamesBuilder.append("HP_Printer");
            return null;
        }).when(service).processPrinters(
                anyString(), anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString(), anyString(), anyString(), any(StringBuilder.class)
        );

        Map<String, String> result = service.getValidPrinters(
                "SID002", "20240620", "HP_Printer", "QMain",
                "FAC002", "MOD002", "WS02", "REP02", "DOC02", "janedoe"
        );

        assertEquals(1, result.size());
        assertEquals("HP_Printer", result.get("validPrinterNames"));

        verify(service).processPrinters(
                eq("SID002"), eq("20240620"), eq("HP_Printer"), eq("QMain"),
                eq("FAC002"), eq("MOD002"), eq("WS02"), eq("REP02"),
                eq("DOC02"), eq("janedoe"), any(StringBuilder.class)
        );
    }

    @Test
    void testProcessPrinters_shouldCallValidateAndProcessPrinterForEachPair() throws Exception {
        RunOracleReportService mockReportService = mock(RunOracleReportService.class);
        SyPrintDriverRepository mockRepository = mock(SyPrintDriverRepository.class);
        JdbcTemplate mockJdbcTemplate = mock(JdbcTemplate.class);
        Session mockSession = mock(Session.class);
        DataSource mockDataSource = mock(DataSource.class);

        DocumentGenerationServiceImpl service = new DocumentGenerationServiceImpl(
                mockReportService, mockRepository, mockJdbcTemplate, mockSession, mockDataSource
        );

        DocumentGenerationServiceImpl spyService = spy(service);

        doNothing().when(spyService).validateAndProcessPrinter(
                anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString(), anyString(),
                anyString(), anyString(), any(StringBuilder.class)
        );

        String sessionId = "SID001";
        String programDateTime = "20240620";
        String printerNames = "Printer1,Printer2";
        String queueNames = "Queue1,Queue2";
        String facilityId = "FAC001";
        String moduleId = "MOD001";
        String wsNo = "WS001";
        String reportId = "REP001";
        String documentId = "DOC001";
        String userName = "janedoe";
        StringBuilder validPrinterNamesBuilder = new StringBuilder();

        spyService.processPrinters(sessionId, programDateTime, printerNames, queueNames,
                facilityId, moduleId, wsNo, reportId, documentId, userName, validPrinterNamesBuilder);

        verify(spyService, times(2)).validateAndProcessPrinter(
                eq(sessionId),
                eq(programDateTime),
                anyString(),
                anyString(),
                eq(facilityId),
                eq(moduleId),
                eq(wsNo),
                eq(reportId),
                eq(documentId),
                eq(userName),
                eq(validPrinterNamesBuilder)
        );
    }

    @Test
    void testProcessValidPrinters_whenValidPrinterNamesExists_shouldCallRunOracleReport() throws Exception {
        RunOracleReportService runOracleReportService = mock(RunOracleReportService.class);
        DocumentGenerationServiceImpl service = new DocumentGenerationServiceImpl(
                runOracleReportService, null, null, null, null); // pass null for unused deps

        DocumentGenerationServiceImpl.PrinterInfo printerInfo = service.new PrinterInfo("PID001", "PrinterA", "QueueA", 2);

        String sessionId = "SID001";
        String programDateTime = "2024-06-01 10:00:00";
        String facilityId = "FAC001";
        String moduleId = "MOD001";
        String wsNo = "WS001";
        String reportId = "REP001";
        String documentId = "DOC001";
        String userName = "john.doe";
        String destinationType = "P";
        String sectionCode = "A";
        String specimenNumber = "SPEC123";
        String languageId = "en";
        String lExecutableName = "ReportExec";
        Map<String, Object> additionalParams = new HashMap<>();

        DocumentGenerationServiceImpl spyService = Mockito.spy(service);
        Map<String, String> validPrinters = new HashMap<>();
        validPrinters.put("validPrinterNames", "PrinterA");
        doReturn(validPrinters).when(spyService).getValidPrinters(any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

        spyService.processValidPrinters(
                printerInfo, sessionId, programDateTime, facilityId,
                moduleId, wsNo, reportId, documentId, userName,
                destinationType, sectionCode, specimenNumber,
                languageId, lExecutableName, additionalParams);

        verify(runOracleReportService).runOracleReport(
                eq(facilityId), eq(moduleId), eq(documentId), eq(lExecutableName),
                eq(reportId), eq(userName), eq(destinationType), eq(sectionCode),
                eq(specimenNumber), eq(printerInfo.queueName), eq(printerInfo.printerName),
                eq(languageId), eq(printerInfo.printerId), eq(printerInfo.noCopies),
                eq(additionalParams)
        );
    }

    @Test
    void testPrinterNameAndQueueName_shouldCallProcessValidPrinters_whenPrinterNameIsValid() throws Exception {
        DocumentGenerationServiceImpl service = Mockito.spy(
                new DocumentGenerationServiceImpl(mock(RunOracleReportService.class), null, null, null, null)
        );

        Map<String, Object> routingPrinterProperty = new HashMap<>();
        routingPrinterProperty.put("P_PRINTER_NAMES", "PrinterX");
        routingPrinterProperty.put("P_PRINTER_IDS", "PID123");
        routingPrinterProperty.put("P_QUEUE_NAMES", "QueueX");
        routingPrinterProperty.put("P_NO_OF_COPIES", "1");

        Map<String, Object> additionalParams = new HashMap<>();
        additionalParams.put("PGM_DATE", "2024-06-01 12:00:00");
        additionalParams.put("P_PGM_ID", "Report123");
        additionalParams.put("DOCUMENT_ID", "Doc456");

        String userName = "testUser";
        String destinationType = "P";
        String sectionCode = "A";
        String specimenNumber = "SPEC001";
        String languageId = "en";
        String lExecutableName = "Executable";
        String moduleId = "MOD123";
        String wsNo = "WS001";
        String facilityId = "FAC789";
        String sessionId = "SID999";

        DocumentGenerationServiceImpl.PrinterInfo printerInfo = service.new PrinterInfo("PID123", "PrinterX", "QueueX", 1);
        doReturn(printerInfo).when(service).extractPrinterInfo(any());

        doNothing().when(service).processValidPrinters(any(), any(), any(), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(), any(), any());

        service.printerNameAndQueueName(routingPrinterProperty, additionalParams, userName,
                destinationType, sectionCode, specimenNumber, languageId,
                lExecutableName, moduleId, wsNo, facilityId, sessionId);

        verify(service).processValidPrinters(eq(printerInfo), eq(sessionId), eq("2024-06-01 12:00:00"),
                eq(facilityId), eq(moduleId), eq(wsNo), eq("Report123"), eq("Doc456"),
                eq(userName), eq(destinationType), eq(sectionCode), eq(specimenNumber),
                eq(languageId), eq(lExecutableName), eq(additionalParams));
    }

    @Test
    void testGenerateDocument_shouldFetchReportPropertiesAndCallRunOracleReport() throws Exception {
        RunOracleReportService reportServiceMock = mock(RunOracleReportService.class);
        DocumentGenerationServiceImpl service = Mockito.spy(
                new DocumentGenerationServiceImpl(reportServiceMock, null, null, null, null)
        );

        String wsNo = "WS001";
        String pFacilityId = "FAC001";
        String pModuleId = "MOD001";
        String pDocumentId = "DOC001";
        String userName = "tester";
        String sectionCode = "SC001";
        String specimenNumber = "SPEC123";
        String languageId = "en";
        String destinationType = "P";
        Object[] locationArray = new Object[]{"LOC001", "WARD01"};
        String sessionId = "SID123";
        int noOfCopies = 1;
        Map<String, Object> additionalParams = new HashMap<>();

        Map<String, Object> reportProps = new HashMap<>();
        reportProps.put("FACILITY_BASED_YN", "Y");
        reportProps.put("P_EXECUTABLE_NAME", "EXEC_NAME");
        reportProps.put("P_ONLINE_PRINTER_NAME", "PRN001");
        reportProps.put("P_REPORT_GROUP_ID", "GRP001");
        reportProps.put("P_TRANSACTION_BASED_YN", "T");
        doReturn(reportProps).when(service).getReportProperties2T(any(), any(), any());

        Map<String, Object> routingPrinterProp = new HashMap<>();
        routingPrinterProp.put("P_QUEUE_NAMES", "QNAME001");
        routingPrinterProp.put("P_PRINTER_NAMES", "PRINTER001");
        doReturn(routingPrinterProp).when(service).getRoutingPrinterProperty(
                any(), any(), any(), any(), any(), any(), any(), any()
        );

        doNothing().when(service).printerNameAndQueueName(
                any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()
        );

        String expectedUrl = "http://example.com/report.pdf";
        doReturn(expectedUrl).when(reportServiceMock).runOracleReport(
                any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(),
                any(), any(), any(), anyInt(), any()
        );

        String result = service.generateDocument(wsNo, pFacilityId, pModuleId, pDocumentId,
                userName, sectionCode, specimenNumber, languageId,
                destinationType, locationArray, sessionId, noOfCopies, additionalParams);

        assertEquals(expectedUrl, result);
        verify(service).getReportProperties2T(any(), any(), any());
        verify(service).getRoutingPrinterProperty(any(), any(), any(), any(), any(), any(), any(), any());
        verify(service).printerNameAndQueueName(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
        verify(reportServiceMock).runOracleReport(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), eq(noOfCopies), eq(additionalParams));
    }

    @Test
    @DisplayName("Should throw exception when facilityId is null for facility-based report")
    void testFacilityBasedValidation_NullFacilityId() {
        String pFacilityId = null;
        String pModuleId = "MOD001";
        String pDocumentId = "DOC001";

        Map<String, Object> mockReportProperties = new HashMap<>();
        mockReportProperties.put(FACILITY_BASED_YN, "Y");
        mockReportProperties.put(P_EXECUTABLE_NAME, "report.exe");
        mockReportProperties.put(P_ONLINE_PRINTER_NAME, "printer1");
        mockReportProperties.put(P_REPORT_GROUP_ID, "GROUP1");
        mockReportProperties.put(P_TRANSACTION_BASED_YN, "N");

        when(entityManager.createStoredProcedureQuery(anyString())).thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.registerStoredProcedureParameter(anyString(), any(), any()))
                .thenReturn(storedProcedureQuery);
        when(documentGenerationServiceImpl.getReportProperties2T(pFacilityId, pModuleId, pDocumentId))
                .thenReturn(mockReportProperties);

        BusinessException exception = assertThrows(BusinessException.class, () ->
                documentGenerationServiceImpl.generateDocument(
                        "WS001", pFacilityId, pModuleId, pDocumentId,
                        "user1", "SEC001", "SPEC001", "en", "P",
                        new Object[]{}, "SESS001", 1, new HashMap<>()
                )
        );

        assertEquals(HttpStatus.NOT_FOUND.value() + "", exception.getErrorCode());
    }

    @Test
    void testGetRoutingPrinterProperty_shouldCoverAllLogicBranches() throws Exception {
        // Arrange
        Connection connection = mock(Connection.class);
        OracleConnection oracleConnection = mock(OracleConnection.class);
        StructDescriptor structDescriptor = mock(StructDescriptor.class);
        ArrayDescriptor arrayDescriptor = mock(ArrayDescriptor.class);
        CallableStatement callableStatement = mock(CallableStatement.class);
        STRUCT structWithValues = mock(STRUCT.class);
        STRUCT structWithNulls = mock(STRUCT.class);
        ARRAY array = mock(ARRAY.class);

        // Mock static methods
        try (MockedStatic<StructDescriptor> structDescMock = Mockito.mockStatic(StructDescriptor.class);
             MockedStatic<ArrayDescriptor> arrayDescMock = Mockito.mockStatic(ArrayDescriptor.class)) {

            structDescMock.when(() -> StructDescriptor.createDescriptor(anyString(), any()))
                .thenReturn(structDescriptor);
            arrayDescMock.when(() -> ArrayDescriptor.createDescriptor(anyString(), any()))
                .thenReturn(arrayDescriptor);

            // Mock connection handling
            when(dataSource.getConnection()).thenReturn(connection);
            when(connection.unwrap(OracleConnection.class)).thenReturn(oracleConnection);
            when(connection.prepareCall(anyString())).thenReturn(callableStatement);

            // Mock new STRUCT construction
            try (MockedConstruction<STRUCT> structConstruction = mockConstruction(
                STRUCT.class,
                (mock, context) -> {
                    Object[] expectedArgs = new Object[] { structDescriptor, oracleConnection, new Object[] { "LOC1", "LOC2" } };
                    Object[] actualArgs = context.arguments().toArray();

                    if (Arrays.equals(actualArgs, expectedArgs)) {
                        when(mock.getSQLTypeName()).thenReturn("STRUCT_WITH_VALUES");
                    } else {
                        when(mock.getSQLTypeName()).thenReturn("STRUCT_WITH_NULLS");
                    }

                }
            )) {
                // Mock ARRAY constructor
                try (MockedConstruction<ARRAY> arrayConstruction = mockConstruction(
                    ARRAY.class,
                    (mock, context) -> when(mock.getSQLTypeName()).thenReturn("ARRAY_LOC")
                )) {
                    // Mock parameter output values
                    when(callableStatement.getString(6)).thenReturn("Y");
                    when(callableStatement.getString(8)).thenReturn("G1");
                    when(callableStatement.getString(9)).thenReturn("P123");
                    when(callableStatement.getString(10)).thenReturn("HP LaserJet");
                    when(callableStatement.getString(11)).thenReturn("Thermal");
                    when(callableStatement.getString(12)).thenReturn("MainQueue");
                    when(callableStatement.getString(13)).thenReturn("2");
                    when(callableStatement.getString(14)).thenReturn(null);

                    // Act
                    Object[] locationArray = new Object[]{"LOC1", "LOC2"};
                    Map<String, Object> response = documentGenerationServiceImpl.getRoutingPrinterProperty(
                        "WS1", "FAC1", "MOD1", "DOC1", "G1", "Y", "N", locationArray
                    );

                    // Assert
                    assertEquals("Y", response.get("P_FACILITY_BASED_YN"));
                    assertEquals("G1", response.get("P_REPORT_GROUP_ID"));
                    assertEquals("P123", response.get("P_PRINTER_IDS"));
                    assertEquals("HP LaserJet", response.get("P_PRINTER_NAMES"));
                    assertEquals("Thermal", response.get("P_PRINTER_TYPES"));
                    assertEquals("MainQueue", response.get("P_QUEUE_NAMES"));
                    assertEquals("2", response.get("P_NO_OF_COPIES"));
                    assertNull(response.get("P_ERROR_TEXT"));
                }
            }
        }
    }

    @Test
    void testGenerateDocument_success_shouldCoverFormVersionAndRoutingPrinterCall() throws Exception {
        // Arrange
        Map<String, Object> reportProps = new HashMap<>();
        reportProps.put(FACILITY_BASED_YN, "N");
        reportProps.put(P_EXECUTABLE_NAME, "EXEC");
        reportProps.put(P_ONLINE_PRINTER_NAME, "PRINTER1");
        reportProps.put(P_REPORT_GROUP_ID, "G1");
        reportProps.put(P_TRANSACTION_BASED_YN, "N");

        doReturn(reportProps).when(documentGenerationServiceImpl).getReportProperties2T(any(), any(), any());

        Map<String, Object> routingProps = new HashMap<>();
        routingProps.put(P_QUEUE_NAMES, "QUEUE1");
        routingProps.put(P_PRINTER_NAMES, "PRINTERNAME");

        doReturn(routingProps).when(documentGenerationServiceImpl).getRoutingPrinterProperty(any(), any(), any(), any(), any(), any(), any(), any());
        doNothing().when(documentGenerationServiceImpl).printerNameAndQueueName(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());

        when(runOracleReportService.runOracleReport(any(), any(), any(), any(), any(), any(), any(),
            any(), any(), any(), any(), any(), any(), anyInt(), any())).thenReturn("http://url.com");

        // Act
        String result = documentGenerationServiceImpl.generateDocument("WS1", "FAC1", "MOD1", "DOC1", "USER1", "SEC1", "SPEC1",
            "EN", "P", new Object[]{"LOC1", "LOC2"}, "SESS1", 1, new HashMap<>());

        // Assert
        assertEquals("http://url.com", result);
    }

    @Test
    void testGenerateDocument_shouldThrow_whenFacilityIdMissingForFacilityBasedReport() {
        // Arrange
        Map<String, Object> reportProps = new HashMap<>();
        reportProps.put(FACILITY_BASED_YN, "Y");

        doReturn(reportProps).when(documentGenerationServiceImpl).getReportProperties2T(any(), any(), any());

        // Act & Assert
        BusinessException ex = assertThrows(BusinessException.class, () -> {
            documentGenerationServiceImpl.generateDocument("WS1", null, "MOD1", "DOC1", "USER1", "SEC1", "SPEC1",
                "EN", "P", new Object[]{"LOC1", "LOC2"}, "SESS1", 1, new HashMap<>());
        });

        assertTrue(ex.getExceptionMessage().contains("Facility Id cannot be null or empty"));
    }

    @Test
    void testPrinterNameAndQueueNameshouldCallProcessValidPrinterswhenPrinterNameIsValid() throws Exception {
        // Arrange
        Map<String, Object> routingPrinterProperty = new HashMap<>();
        Map<String, Object> additionalParams = new HashMap<>();
        additionalParams.put("PGM_DATE", "2025-07-17");
        additionalParams.put("P_PGM_ID", "RPT123");
        additionalParams.put("DOCUMENT_ID", "DOC456");


        DocumentGenerationServiceImpl.PrinterInfo printerInfo = documentGenerationServiceImpl.new PrinterInfo("PID123", "HP-Printer", "QueueX", 1);

        doReturn(printerInfo).when(documentGenerationServiceImpl).extractPrinterInfo(anyMap());

        // Also spy the internal method so it's not really executed
        doNothing().when(documentGenerationServiceImpl).processValidPrinters(any(), any(), any(), any(), any(), any(),
            any(), any(), any(), any(), any(), any(), any(), any(), any());

        // Act
        documentGenerationServiceImpl.printerNameAndQueueName(
            routingPrinterProperty,
            additionalParams,
            "testUser",
            "PDF",
            "BIO",
            "SPEC123",
            "EN",
            "executable",
            "module01",
            "ws01",
            "FAC001",
            "SESSION01"
        );

        // Assert - verify processValidPrinters is called once
        verify(documentGenerationServiceImpl, times(1)).processValidPrinters(
            eq(printerInfo), any(), any(), any(), any(), any(),
            any(), any(), any(), any(), any(), any(), any(), any(), any()
        );
    }

    @Test
    void testProcessValidPrinters_whenValidPrinterNamesNotNull_shouldRunReport() throws Exception {
        // Arrange
        DocumentGenerationServiceImpl.PrinterInfo printerInfo = documentGenerationServiceImpl.new PrinterInfo("PR123", "Printer1r", "Queue1", 2);

        String sessionId = "SESSION1";
        String programDateTime = "2025-07-17 10:00:00";
        String facilityId = "FAC123";
        String moduleId = "MOD001";
        String wsNo = "WS01";
        String reportId = "RPT123";
        String documentId = "DOC456";
        String userName = "user1";
        String destinationType = "PRINTER";
        String sectionCode = "SEC001";
        String specimenNumber = "SPEC789";
        String languageId = "EN";
        String lExecutableName = "ReportExec";

        Map<String, Object> additionalParams = new HashMap<>();

        Map<String, String> validPrinters = new HashMap<>();
        validPrinters.put("validPrinterNames", "Printer1");

        // Mock getValidPrinters to return a non-null map
        Mockito.doReturn(validPrinters).when(documentGenerationServiceImpl).getValidPrinters(
            sessionId, programDateTime, printerInfo.printerName, printerInfo.queueName,
            facilityId, moduleId, wsNo, reportId, documentId, userName);

        // Act
        documentGenerationServiceImpl.processValidPrinters(printerInfo, sessionId, programDateTime, facilityId,
            moduleId, wsNo, reportId, documentId, userName, destinationType,
            sectionCode, specimenNumber, languageId, lExecutableName, additionalParams);

        // Assert
        verify(runOracleReportService).runOracleReport(eq(facilityId), eq(moduleId), eq(documentId),
            eq(lExecutableName), eq(reportId), eq(userName), eq(destinationType),
            eq(sectionCode), eq(specimenNumber), eq(printerInfo.queueName),
            eq(printerInfo.printerName), eq(languageId), eq(printerInfo.printerId),
            eq(printerInfo.noCopies), eq(additionalParams));
    }

    @Test
    void testGetValidPrinters_whenBuilderHasLength_shouldReturnValidName() {
        // Arrange
        doAnswer(invocation -> {
            StringBuilder builder = invocation.getArgument(10);
            builder.append("HP_Printer_01");
            return null;
        }).when(documentGenerationServiceImpl).processPrinters(
            anyString(), anyString(), anyString(), anyString(),
            anyString(), anyString(), anyString(), anyString(),
            anyString(), anyString(), any(StringBuilder.class));

        // Act
        Map<String, String> result = documentGenerationServiceImpl.getValidPrinters(
            "s1", "2025-07-17T10:00", "HP_Printer_01", "Queue01",
            "FAC001", "MOD01", "WS01", "REP01", "DOC01", "admin"
        );

        // Assert
        assertEquals("HP_Printer_01", result.get("validPrinterNames"));
    }

    @Test
    void testGetValidPrinters_whenBuilderIsEmpty_shouldReturnNull() {
        // Arrange
        doNothing().when(documentGenerationServiceImpl).processPrinters(
            anyString(), anyString(), anyString(), anyString(),
            anyString(), anyString(), anyString(), anyString(),
            anyString(), anyString(), any(StringBuilder.class));

        // Act
        Map<String, String> result = documentGenerationServiceImpl.getValidPrinters(
            "s1", "2025-07-17T10:00", "PrinterX", "QueueX",
            "FAC001", "MOD01", "WS01", "REP01", "DOC01", "admin"
        );

        // Assert
        assertNull(result.get("validPrinterNames"));
    }

    @Test
    void testProcessPrinters_shouldInvokeValidateAndProcessPrinter_forMatchingPrinterAndQueueNames() {
        // Arrange

        String sessionId = "session123";
        String programDateTime = "2025-07-17 10:00:00";
        String printerNames = "Printer1,Printer2";
        String queueNames = "Queue1,Queue2";
        String facilityId = "FAC001";
        String moduleId = "MOD001";
        String wsNo = "WS001";
        String reportId = "RPT001";
        String documentId = "DOC001";
        String userName = "user1";
        StringBuilder validPrinterNamesBuilder = new StringBuilder();

        // Spy validateAndProcessPrinter to prevent actual logic
        doNothing().when(documentGenerationServiceImpl).validateAndProcessPrinter(
            anyString(), anyString(), anyString(), anyString(),
            anyString(), anyString(), anyString(), anyString(),
            anyString(), anyString(), any(StringBuilder.class));

        // Act
        documentGenerationServiceImpl.processPrinters(sessionId, programDateTime, printerNames, queueNames,
            facilityId, moduleId, wsNo, reportId, documentId, userName, validPrinterNamesBuilder);

        // Assert
        verify(documentGenerationServiceImpl, times(2)).validateAndProcessPrinter(
            anyString(), anyString(), anyString(), anyString(),
            anyString(), anyString(), anyString(), anyString(),
            anyString(), anyString(), any(StringBuilder.class));
    }

    @Test
    void testAddToValidPrinterNames_whenQueueNameStartsWithBackslashes_shouldUseQueueName() {
        // Arrange
        StringBuilder builder = new StringBuilder();
        String printerName = "Printer1";
        String queueName = "\\\\NetworkQueue";

        // Act
        documentGenerationServiceImpl.addToValidPrinterNames(builder, printerName, queueName);

        // Assert
        assertEquals("\\\\NetworkQueue", builder.toString());
    }

    @Test
    void testAddToValidPrinterNames_whenQueueNameDoesNotStartWithBackslashes_shouldUsePrinterName() {
        // Arrange
        StringBuilder builder = new StringBuilder();
        String printerName = "Printer2";
        String queueName = "LocalQueue";

        // Act
        documentGenerationServiceImpl.addToValidPrinterNames(builder, printerName, queueName);

        // Assert
        assertEquals("Printer2", builder.toString());
    }

}
