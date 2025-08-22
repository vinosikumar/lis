package com.registration.service;

import java.util.Map;

/**
 * Service interface for handling header block pre-insert operations.
 */
public interface HeaderBlockPreInsertService {
    
    /**
     * Handles the pre-insert operations for header block.
     * This method implements the logic from trigger_HEADERBLK_PRE-INSERT trigger.
     *
     * @param headerBlock the header block data
     * @param parameters the system parameters
     * @return Map containing the processed data
     */
    Map<String, Object> handlePreInsert(Map<String, Object> headerBlock, Map<String, Object> parameters);
} 