package com.user.service;

import com.user.exception.VersionNotFoundException;
import com.user.repository.SmInstallationRepository;
import com.user.service.impl.VersionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


import static org.mockito.Mockito.when;

class VersionServiceImplTest {

    @Mock
    private SmInstallationRepository smInstallationRepository;

    @InjectMocks
    private VersionServiceImpl versionService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }


    @Test
    void getVersionAndCopyrightSuccess(){
        Object[] versionData = new Object[] { "v1.0.3", "© 2025 Acme Corp" };
        Object[] result = new Object[] { versionData };
        when(smInstallationRepository.findVersionAndCopyrightInfo()).thenReturn(result);
        Map<String, String> response = versionService.getVersionAndCopyright();
        assertEquals("v1.0.3", response.get("version"));
        assertEquals("© 2025 Acme Corp", response.get("copyright"));
    }

    @Test
    void getVersionAndCopyrightFailure(){
        when(smInstallationRepository.findVersionAndCopyrightInfo()).thenReturn(new Object[]{});
        assertThrows(VersionNotFoundException.class, () -> {
            versionService.getVersionAndCopyright();
        });
    }
}
