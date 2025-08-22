package com.patient.service.impl;

import com.patient.exception.BusinessException;
import com.patient.model.ExternalPatient;
import jakarta.persistence.criteria.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExternalPatientSpecificationTest {

    private Root<ExternalPatient> root;
    private CriteriaQuery<?> query;
    private CriteriaBuilder criteriaBuilder;

    @BeforeEach
    void setUp() {
        root = mock(Root.class);
        query = mock(CriteriaQuery.class);
        criteriaBuilder = mock(CriteriaBuilder.class);
    }

    private <T> Path<T> mockPath(String fieldName) {
        Path<T> path = mock(Path.class);
        when(root.get(fieldName)).thenReturn((Path<Object>) path);
        return path;
    }

    @Test
    void coverPrivateConstructor() throws Exception {
        Constructor<ExternalPatientSpecification> constructor = ExternalPatientSpecification.class.getDeclaredConstructor();
        constructor.setAccessible(true);
        constructor.newInstance();
    }


    @Test
    void testBuildSpecificationWithNoCriteria() {
        Map<String, Object> searchCriteria = new HashMap<>();
        Specification<ExternalPatient> specification = ExternalPatientSpecification.buildSpecification(searchCriteria);

        CriteriaBuilder criteriaBuilder = mock(CriteriaBuilder.class);
        CriteriaQuery<ExternalPatient> criteriaQuery = mock(CriteriaQuery.class);
        Root<ExternalPatient> root = mock(Root.class);

        when(criteriaBuilder.conjunction()).thenReturn(mock(Predicate.class));

        Predicate predicate = specification.toPredicate(root, criteriaQuery, criteriaBuilder);

        assertNotNull(predicate);
        verify(criteriaBuilder, times(1)).conjunction();
    }

    @Test
    void testBuildSpecificationWithNumberBooleanDateCriteria() {
        Map<String, Object> searchCriteria = new HashMap<>();
        searchCriteria.put("age", 45);
        searchCriteria.put("active", true);
        searchCriteria.put("createdDate", new Date());

        Path<Object> agePath = mock(Path.class);
        Path<Object> activePath = mock(Path.class);
        Path<Object> datePath = mock(Path.class);
        Path<Object> personIdPath = mock(Path.class);

        when(root.get("age")).thenReturn(agePath);
        when(root.get("active")).thenReturn(activePath);
        when(root.get("createdDate")).thenReturn(datePath);
        when(root.get("personId")).thenReturn(personIdPath);

        Predicate defaultLike = mock(Predicate.class);
        Predicate equalPredicate = mock(Predicate.class);

        when(criteriaBuilder.like(any(), anyString())).thenReturn(defaultLike);
        when(criteriaBuilder.equal(agePath, 45)).thenReturn(equalPredicate);
        when(criteriaBuilder.equal(activePath, true)).thenReturn(equalPredicate);
        when(criteriaBuilder.equal(eq(datePath), any(Date.class))).thenReturn(equalPredicate);

        when(criteriaBuilder.and(any(Predicate[].class))).thenReturn(mock(Predicate.class));

        Specification<ExternalPatient> specification = ExternalPatientSpecification.buildSpecification(searchCriteria);

        Predicate predicate = specification.toPredicate(root, query, criteriaBuilder);

        assertNotNull(predicate);

        verify(criteriaBuilder).equal(agePath, 45);
        verify(criteriaBuilder).equal(activePath, true);
        verify(criteriaBuilder).equal(eq(datePath), any(Date.class));
    }

    @Test
    void testBuildSpecificationWithFutureDateOfBirthThrowsException() {
        Map<String, Object> criteria = new HashMap<>();
        criteria.put("dateOfBirth", "31-12-2099");

        mockPath("personId");
        when(criteriaBuilder.like(any(), anyString())).thenReturn(mock(Predicate.class));

        assertThrows(BusinessException.class, () -> {
            ExternalPatientSpecification.buildSpecification(criteria).toPredicate(root, query, criteriaBuilder);
        });
    }


    @Test
    void testBuildSpecificationWithMultipleConditions() {
        Map<String, Object> criteria = new HashMap<>();
        criteria.put("firstName", "Jane");
        criteria.put("activeYn", "Y");
        criteria.put("suspendYn", "N");

        mockPath("firstName");
        mockPath("activeYn");
        mockPath("suspendYn");
        mockPath("personId");

        when(criteriaBuilder.lower(any())).thenReturn(mock(Expression.class));
        when(criteriaBuilder.like(any(), anyString())).thenReturn(mock(Predicate.class));
        when(criteriaBuilder.equal(any(), any())).thenReturn(mock(Predicate.class));
        when(criteriaBuilder.or(any(Predicate[].class))).thenReturn(mock(Predicate.class));
        when(criteriaBuilder.and(any(Predicate[].class))).thenReturn(mock(Predicate.class));

        Specification<ExternalPatient> specification = ExternalPatientSpecification.buildSpecification(criteria);
        Predicate predicate = specification.toPredicate(root, query, criteriaBuilder);

        assertNotNull(predicate);
    }


    private static final String[] VALID_DATE_STRINGS = {
            "2024-06-16", "16-06-2024", "06/16/2024", "2024/06/16", "16.06.2024"
    };

    private static final String INVALID_DATE_STRING = "not-a-date";

    @Test
    void testIsDateString_ValidFormat() throws Exception {
        Method method = ExternalPatientSpecification.class.getDeclaredMethod("isDateString", String.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(null, "16-06-2024");
        assertTrue(result);
    }

    @Test
    void testIsDateString_InvalidFormat() throws Exception {
        Method method = ExternalPatientSpecification.class.getDeclaredMethod("isDateString", String.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(null, "invalid-date");
        assertFalse(result);
    }

    @Test
    void testParseDate_ValidDate() throws Exception {
        Method method = ExternalPatientSpecification.class.getDeclaredMethod("parseDate", String.class);
        method.setAccessible(true);
        Date result = (Date) method.invoke(null, "16-06-2024");
        assertNotNull(result);
    }

    @Test
    void testParseDate_InvalidDate() throws Exception {
        Method method = ExternalPatientSpecification.class.getDeclaredMethod("parseDate", String.class);
        method.setAccessible(true);
        Date result = (Date) method.invoke(null, "xyz");
        assertNull(result);
    }

    @Test
    void testTryParseDate_ValidFormat() throws Exception {
        Method method = ExternalPatientSpecification.class.getDeclaredMethod("tryParseDate", String.class, String.class);
        method.setAccessible(true);
        Date result = (Date) method.invoke(null, "16-06-2024", "dd-MM-yyyy");
        assertNotNull(result);
    }

    @Test
    void testTryParseDate_InvalidFormat() throws Exception {
        Method method = ExternalPatientSpecification.class.getDeclaredMethod("tryParseDate", String.class, String.class);
        method.setAccessible(true);
        Date result = (Date) method.invoke(null, "16/06/2024", "yyyy-MM-dd");
        assertNull(result);
    }

    @Test
    void testConvertStringToDate_Valid() throws Exception {
        Method method = ExternalPatientSpecification.class.getDeclaredMethod("convertStringToDate", String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(null, "16-06-2024");
        assertEquals("2024-06-16", result);
    }

    @Test
    void testConvertStringToDate_Invalid() throws Exception {
        Method method = ExternalPatientSpecification.class.getDeclaredMethod("convertStringToDate", String.class);
        method.setAccessible(true);
        String result = (String) method.invoke(null, "invalid-date");
        assertNull(result);
    }

    @Test
    void testTryParseDate_withNullValue_shouldReturnNull() throws Exception {
        Method method = ExternalPatientSpecification.class.getDeclaredMethod("tryParseDate", String.class, String.class);
        method.setAccessible(true);
        Date result = (Date) method.invoke(null, null, "dd/MM/yyyy"); // Pass null as 'value'
        assertNull(result, "Expected null when value is null");
    }

    @Test
    void testTryParseDate_withNullFormat_shouldReturnNull() throws Exception {
        Method method = ExternalPatientSpecification.class.getDeclaredMethod("tryParseDate", String.class, String.class);
        method.setAccessible(true);
        Date result = (Date) method.invoke(null, "01/01/2024", null); // Pass null as 'format'
        assertNull(result, "Expected null when format is null");
    }

    @Test
    void testParseDate_withNullValue_shouldReturnNull() throws Exception {
        Method method = ExternalPatientSpecification.class.getDeclaredMethod("parseDate", String.class);
        method.setAccessible(true);

        Date result = (Date) method.invoke(null, (String) null);  // Passing null
        assertNull(result, "Expected null when input value is null");
    }

    @Test
    void testParseDate_withEmptyString_shouldReturnNull() throws Exception {
        Method method = ExternalPatientSpecification.class.getDeclaredMethod("parseDate", String.class);
        method.setAccessible(true);

        Date result = (Date) method.invoke(null, "   ");  // Passing empty string with spaces
        assertNull(result, "Expected null when input value is empty or whitespace");
    }

    @Test
    void testBuildSpecification_withValidDate_shouldAddDatePredicate() {
        Map<String, Object> searchCriteria = new HashMap<>();
        searchCriteria.put("dateOfBirth", "2023-05-01");

        Path<Object> dateOfBirthPath = mock(Path.class);
        Path<String> personIdPath = (Path<String>) mock(Path.class);
        Expression<String> toCharExpr = mock(Expression.class);
        Expression<String> literalExpr = mock(Expression.class);
        Predicate likePredicate = mock(Predicate.class);
        Predicate andPredicate = mock(Predicate.class);

        when(root.get("personId")).thenReturn((Path) personIdPath);
        when(root.get("dateOfBirth")).thenReturn(dateOfBirthPath);
        when(criteriaBuilder.literal("YYYY-MM-DD")).thenReturn(literalExpr);
        when(criteriaBuilder.function("TO_CHAR", String.class, dateOfBirthPath, literalExpr)).thenReturn(toCharExpr);
        when(criteriaBuilder.like(toCharExpr, "%2023-05-01%")).thenReturn(likePredicate);
        when(criteriaBuilder.like(personIdPath, "LB%")).thenReturn(mock(Predicate.class));
        when(criteriaBuilder.and(any(Predicate[].class))).thenReturn(andPredicate);

        Specification<ExternalPatient> spec = ExternalPatientSpecification.buildSpecification(searchCriteria);
        Predicate result = spec.toPredicate(root, query, criteriaBuilder);

        assertNotNull(result);
    }

    @Test
    void testIsDateString_withNullOrEmpty_shouldReturnFalse() throws Exception {
        Method method = ExternalPatientSpecification.class.getDeclaredMethod("isDateString", String.class);
        method.setAccessible(true);

        boolean resultNull = (boolean) method.invoke(null, (Object) null);
        assertFalse(resultNull, "Expected false when value is null");

        boolean resultEmpty = (boolean) method.invoke(null, "");
        assertFalse(resultEmpty, "Expected false when value is empty string");

        boolean resultWhitespace = (boolean) method.invoke(null, "   ");
        assertFalse(resultWhitespace, "Expected false when value is only whitespace");
    }

    @Test
    void testBuildSpecification_withInvalidDateFormat_shouldLogWarnings() {
        // Arrange
        Map<String, Object> searchCriteria = new HashMap<>();
        searchCriteria.put("dateOfBirth", "invalid-date");

        Path<String> personIdPath = (Path<String>) mock(Path.class);
        Expression<String> lowerExpr = mock(Expression.class);
        Predicate mockPredicate = mock(Predicate.class);

        when(root.get("personId")).thenReturn((Path) personIdPath);
        when(criteriaBuilder.like(personIdPath, "LB%")).thenReturn(mockPredicate);
        when(criteriaBuilder.lower(any())).thenReturn(lowerExpr);
        when(criteriaBuilder.like(any(Expression.class), anyString())).thenReturn(mockPredicate);

        when(criteriaBuilder.equal(any(), any())).thenReturn(mockPredicate);
        when(criteriaBuilder.and(any(Predicate[].class))).thenReturn(mockPredicate);

        Specification<ExternalPatient> spec = ExternalPatientSpecification.buildSpecification(searchCriteria);
        Predicate result = spec.toPredicate(root, query, criteriaBuilder);

        assertNotNull(result);
    }



}