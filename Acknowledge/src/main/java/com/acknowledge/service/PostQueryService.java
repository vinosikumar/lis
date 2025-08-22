package com.acknowledge.service;

import java.io.IOException;
import java.util.Map;

import com.acknowledge.dto.SpecimenDto;

public interface PostQueryService {

	/**
	 * Process pre-query validation and checks
	 * 
	 * @param specimenDto The specimen data transfer object containing all necessary information
	 * @return Map containing validation results and information
	 */
	Map<String, Object> preQuery(SpecimenDto specimenDto);
	
	/**
	 * Process post query operations for a specimen and collect all related information
	 * 
	 * @param specimenDto The specimen data transfer object containing all necessary information
	 * @return Map containing all collected information from various sub-procedures
	 */
	Map<String, Object> processPostQuery(SpecimenDto specimenDto) throws IOException, InterruptedException;
	
	/**
	 * Handles the complete workflow when specimen button is pressed
	 * Calls both preQuery and postQuery operations in sequence
	 * 
	 * @param specimenDto The specimen data transfer object containing all necessary information
	 * @return Map containing combined results from both preQuery and postQuery operations
	 */
	Map<String, Object> whenSpecimenButtonPressed(SpecimenDto specimenDto) throws IOException, InterruptedException;
}
