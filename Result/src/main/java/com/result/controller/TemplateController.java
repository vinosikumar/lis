package com.result.controller;

import com.result.dto.RlOleResultTextDTO;
import com.result.dto.TemplateCreationRequestDTO;
import com.result.dto.TemplateDataItemDTO;
import com.result.dto.TemplateHeaderDTO;
import com.result.service.TemplateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller for managing template headers and details.
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/templates")
public class TemplateController {

    private final TemplateService templateService;

    /**
     * Inserts a new template header and its details.
     *
     * @param templateCreationRequestDTO The request containing header and detail information.
     * @return ResponseEntity with status message.
     */
    @PostMapping("/insert")
    public ResponseEntity<Map<String, String>> createOrUpdateTemplate(
            @RequestBody TemplateCreationRequestDTO templateCreationRequestDTO) {

        log.debug("Inserting template with header: {}", templateCreationRequestDTO);
        templateService.createOrUpdateTemplate(templateCreationRequestDTO);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Template Header and Details inserted successfully.");
        return ResponseEntity.ok(response);
    }


    /**
     * Deletes the template header and all related details by template code.
     *
     * @param templateCode The template code to delete.
     * @return ResponseEntity with status message.
     */
    @DeleteMapping("/deleteTemplateByCode")
    public ResponseEntity<Map<String, String>> deleteTemplateByCode(@RequestParam String templateCode) {
        log.debug("Deleting template with code: {}", templateCode);
        templateService.deleteTemplateByCode(templateCode);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Template deleted successfully.");
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves the template header and its associated detail records for the given template code.
     *
     * @param templateCode The unique code of the template to retrieve.
     * @return A {@link ResponseEntity} containing the populated {@link TemplateCreationRequestDTO}
     * if found, or a 404 error if the template does not exist.
     */
    @GetMapping("/getTemplateByCode")
    public ResponseEntity<TemplateCreationRequestDTO> getTemplateByCode(@RequestParam String templateCode) {
        TemplateCreationRequestDTO dto = templateService.getTemplateByCode(templateCode);
        return ResponseEntity.ok(dto);
    }
    
    /**
    * REST endpoint to retrieve all templates along with their details.
    * 
    * <p>This method fetches all {@link TemplateHeader} records from the database,
    * and for each template header, retrieves the associated {@link TemplateDetail} entries.
    * The results are mapped into {@link TemplateCreationRequestDTO} objects, which include
    * both the template header data and its related detail items.</p>
    * 
    * @return {@link ResponseEntity} containing a list of {@link TemplateCreationRequestDTO} objects
    *         and HTTP status 200 (OK) if successful.
    */
    @GetMapping("/templates")
    public ResponseEntity<List<TemplateCreationRequestDTO>> getAllTemplates() {
        List<TemplateCreationRequestDTO> templates = templateService.getAllTemplates();
        return ResponseEntity.ok(templates);
    }

    /**
     * Retrieves a list of all available data item codes.
     *
     * <p>This endpoint is used to fetch all distinct data item codes
     * from the underlying data source via the {@code TemplateService}.
     *
     * @return ResponseEntity containing the list of data item codes with HTTP 200 (OK) status,
     *         or HTTP 500 (Internal Server Error) if a database access error occurs.
     */
    @GetMapping("/data-item-codes")
    public List<TemplateDataItemDTO> getAllTemplateDataItems() {
        return templateService.getAllTemplateDataItems();
    }

    @PostMapping("/save-template")
    public ResponseEntity<Map<String, String>> saveResultText(@Valid @RequestBody RlOleResultTextDTO rlOleResultTextDTO) {
        templateService.saveRlOleResultTextData(rlOleResultTextDTO);
        return ResponseEntity.ok(Map.of("value", "Data saved successfully"));
    }

    @GetMapping("/display-text-editor")
    public ResponseEntity<List<Map<String, Object>>> displayTextEditor(@RequestParam String testCode, @RequestParam String specimenNo) {
        return ResponseEntity.ok(templateService.displayTextEditor(testCode, specimenNo));
    }

    /**
     * API endpoint to validate whether a given template code already exists.
     * <p>
     * This endpoint calls the service layer to check if the specified template code
     * is already present in the system. If the code exists, a {@link BusinessException}
     * will be thrown; otherwise, the request will complete without errors.
     * </p>
     *
     * @param templateCode the template code to be validated (must not be null or empty)
     * @throws BusinessException   if the template code already exists
     * @throws DataAccessException if there is an issue accessing the data repository
     */
    @GetMapping("/validate-templateCode")
    public void validateTemplateCode(@RequestParam String templateCode){
        templateService.validateTemplateCode(templateCode);
    }

    /**
     * API endpoint to update the effective status of one or more templates.
     * <p>
     * Accepts a list of {@link TemplateHeaderDTO} objects, groups them by status,
     * and updates the corresponding templates in bulk. If no data is provided,
     * the request completes without performing any updates.
     * </p>
     *
     * @param templateHeaderDTOList list of templates with updated status and their codes
     */
    @PostMapping("/save-status")
    public ResponseEntity<Map<String, String>> saveTemplateStatus(@RequestBody List<TemplateHeaderDTO> templateHeaderDTOList) {
        log.debug("Received request to update template statuses for {} records",
                templateHeaderDTOList != null ? templateHeaderDTOList.size() : 0);
        templateService.saveTemplateStatus(templateHeaderDTOList);
        log.debug("Template status update request completed successfully.");
        return ResponseEntity.ok(Map.of("value","Template status updated successfully"));
    }

}
