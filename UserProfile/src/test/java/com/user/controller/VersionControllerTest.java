package com.user.controller;

import com.user.service.VersionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VersionControllerTest {

    @Mock
    private VersionService versionService;

    @InjectMocks
    private VersionController versionController;

    @Test
    void getVersionAndCopyright_ShouldReturnVersionInfo() {
        // Arrange
        Map<String, String> expectedResponse = Map.of(
                "version", "1.2.3",
                "copyright", "© 2023 My Company",
                "buildDate", "2023-11-15"
        );
        when(versionService.getVersionAndCopyright()).thenReturn(expectedResponse);

        // Act
        Map<String, String> actualResponse = versionController.getVersionAndCopyright();

        // Assert
        assertNotNull(actualResponse);
        assertEquals(expectedResponse, actualResponse);
        assertEquals("1.2.3", actualResponse.get("version"));
        assertEquals("© 2023 My Company", actualResponse.get("copyright"));
    }

    @Test
    void getVersionAndCopyright_ShouldReturnEmptyMap_WhenServiceReturnsEmpty() {
        // Arrange
        when(versionService.getVersionAndCopyright()).thenReturn(Map.of());

        // Act
        Map<String, String> actualResponse = versionController.getVersionAndCopyright();

        // Assert
        assertNotNull(actualResponse);
        assertEquals(0, actualResponse.size());
    }

    @Test
    void getVersionAndCopyright_ShouldCallServiceExactlyOnce() {
        // Arrange
        when(versionService.getVersionAndCopyright()).thenReturn(Map.of("test", "value"));

        // Act
        versionController.getVersionAndCopyright();

        // Assert
        Mockito.verify(versionService, times(1)).getVersionAndCopyright();
    }
}