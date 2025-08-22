package com.registration.service;

import java.io.IOException;

public interface PreinsertService {
    /**
     * Retrieves the copy-to-print legend based on episode type and facility.
     *
     * @param episodeType The type of episode from EpisodeType enum
     * @param facilityId The ID of the facility
     * @return The legend if conditions are met, null otherwise
     */
    String getCopyToPrintYn(String episodeType, String facilityId);

    /**
     * Checks flexibility settings for a test based on order type, test code, and mode.
     *
     * @param orderTypeCode The code representing the type of order
     * @param testCode The code of the test to check
     * @param mode The mode of operation ('AT' for tissue description or other for fixative)
     * @return "Y" if flexible fields are available, "N" otherwise
     * @throws IOException If there's an error in I/O operations
     * @throws InterruptedException If the operation is interrupted
     */
    String checkFlexForTest(String orderTypeCode, String testCode, String mode)
            throws IOException, InterruptedException;
}
