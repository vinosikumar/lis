package com.user.service;

import java.util.Map;

/**
 * Interface for version-related operations.
 */
public interface VersionService {

    /**
     * Retrieves the version by its ID.
     *
     * @return the version string.
     */

    Map<String, String> getVersionAndCopyright();

}