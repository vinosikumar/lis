package com.user.controller;

import com.user.service.VersionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST controller for managing version-related information.
 *
 * Provides an endpoint to retrieve the current version of the system.
 */
@RestController
@RequestMapping("/api")
public class VersionController {

    private final VersionService versionService;
    /**
     * Constructs a VersionController with the specified VersionService.
     *
     * @param versionService the service to manage version-related operations
     */
    @Autowired
    public VersionController(VersionService versionService) {
        this.versionService = versionService;
    }

    @GetMapping("/system/version")
    public Map<String, String> getVersionAndCopyright() {
        return versionService.getVersionAndCopyright();
    }
}