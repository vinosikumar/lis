package com.result.service;

import com.result.dto.RlOleResultTextDTO;
import com.result.dto.TemplateCreationRequestDTO;
import com.result.dto.TemplateDataItemDTO;
import com.result.dto.TemplateHeaderDTO;
import org.springframework.dao.DataAccessException;

import java.util.List;
import java.util.Map;

/**
 * Service interface for managing Template Header and Template Details.
 */
public interface TemplateService {

    /**
     * Inserts a new Template Header along with its associated Template Detail records.
     *
     * @param templateCreationRequestDTO the {@link TemplateCreationRequestDTO} containing header and detail data.
     */
    void createOrUpdateTemplate(TemplateCreationRequestDTO templateCreationRequestDTO);

    /**
     * Deletes the Template Header and all related Template Detail records by the given template code.
     *
     * @param templateCode the unique identifier of the template to be deleted.
     */
    void deleteTemplateByCode(String templateCode);

    /**
     * Retrieves a template by its unique template code, including both the header and detail records.
     *
     * @param templateCode The unique identifier for the template.
     * @return A {@link TemplateCreationRequestDTO} object containing header and detail information.
     */
    TemplateCreationRequestDTO getTemplateByCode(String templateCode);

    /**
     * Saves a new record into the RL_OLE_RESULT_TEXT table by copying properties
     * from the provided DTO to the entity object. Sets default values for
     * serial number and modify log sequence number before persisting.
     *
     * @param rlOleResultTextDTO the data transfer object containing the result text details
     * @throws DataAccessException if a data access error occurs while saving the record
     */
    void saveRlOleResultTextData(RlOleResultTextDTO rlOleResultTextDTO) throws DataAccessException;

    List<TemplateCreationRequestDTO> getAllTemplates();

    List<Map<String, Object>> displayTextEditor(String testCode, String specimenNo);

    List<TemplateDataItemDTO> getAllTemplateDataItems();

    void validateTemplateCode(String templateCode) throws DataAccessException;

    void saveTemplateStatus(List<TemplateHeaderDTO> templateHeaderDTOList) throws DataAccessException;

}
