package com.user.service.impl;

import com.user.exception.VersionNotFoundException;
import com.user.repository.SmInstallationRepository;
import com.user.service.VersionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Service implementation for handling version-related operations.
 */
@Service
public class VersionServiceImpl implements VersionService {

    private final SmInstallationRepository smInstallationRepository;

    /**
     * Constructor for VersionServiceImpl.
     *
     * @param smInstallationRepository the repository used to fetch version information.
     */
    @Autowired
    public VersionServiceImpl(SmInstallationRepository  smInstallationRepository) {
        this. smInstallationRepository =  smInstallationRepository;
    }

    /**
     * Retrieves the version by its ID from the database.
     *
     * @return the version string.
     * @throws VersionNotFoundException if the version is not found or an error occurs during retrieval.
     */
    @Override
    public Map<String, String> getVersionAndCopyright() {

        Object[] result = smInstallationRepository.findVersionAndCopyrightInfo();


        if (result != null && result.length > 0) {
            Object[] data = (Object[]) result[0];

            String version = data != null ? data[0].toString() : "Version not found";
            String copyright = data != null ? data[1].toString() : "Copyright not found";

            Map<String, String> responseMap = new HashMap<>();
            responseMap.put("version", version);
            responseMap.put("copyright", copyright);

            return responseMap;
        } else {
            throw new VersionNotFoundException("Version or copyright information not found");
        }
    }




}
