package com.result.service.impl;

import com.emlis.common.model.TestCode;
import com.emlis.common.repository.TestCodeRepository;
import com.emlis.common.service.HelperService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.result.dto.*;
import com.result.exception.BusinessException;
import com.result.exception.ResourceNotFoundException;
import com.result.model.*;
import com.result.model.compositekeys.RlTemplateResultDetailId;
import com.result.model.compositekeys.TemplateDetailId;
import com.result.repository.*;
import com.result.service.TemplateService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service implementation for handling Template operations such as
 * insert, update, and delete for Template Header and Template Detail.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TemplateServiceImpl implements TemplateService {

    private final TemplateHeaderRepository headerRepo;
    private final TemplateDetailRepository detailRepo;
    private final TemplateDataItemRepository dataItemRepo;
    private final ObjectMapper objectMapper;
    private final RlOleResultTextRepository rlOleResultTextRepository;
    private final TestCodeRepository testCodeRepository;
    private final RlTemplateResultDetailRepository rlTemplateResultDetailRepository;
    private final HelperService helperService;

    /**
     * Inserts or updates a template header and its associated details.
     * - If the template code already exists, updates the header and each detail.
     * - If the template code does not exist, inserts the header and new details.
     * <p>
     * Validation:
     * - Template code must not be null or longer than 10 characters.
     * - Template name must not be null or longer than 30 characters.
     * - Detail entries must refer to valid data item codes.
     *
     * @param templateCreationRequestDTO The DTO containing header and detail information
     * @throws IllegalArgumentException If validations fail
     * @throws RuntimeException         For unexpected errors
     */
    @Override
    @Transactional
    public void createOrUpdateTemplate(@Valid TemplateCreationRequestDTO templateCreationRequestDTO) {
        TemplateHeaderDTO headerDTO = templateCreationRequestDTO.getHeader();
        String templateCode = headerDTO.getTemplateCode();
        String templateName = headerDTO.getTemplateName();
        Optional<TemplateHeader> existingHeaderOpt = validateTemplate(templateCreationRequestDTO, templateCode, templateName);
        TemplateHeader templateHeader;

        List<String> validItemCodes = dataItemRepo.findAllDataItemCodes();

        if (existingHeaderOpt.isPresent()) {
            templateHeader = existingHeaderOpt.get();
            log.debug("Template found. Updating header: {}", templateCode);

            templateHeader.setTemplateName(headerDTO.getTemplateName());
            templateHeader.setEffStatus(headerDTO.getEffStatus());
            templateHeader.setModifiedById(headerDTO.getModifiedById());
            templateHeader.setModifiedDate(headerDTO.getModifiedDate());
            templateHeader.setModifiedAtWsNo(headerDTO.getModifiedAtWsNo());
            templateHeader.setModifiedFacilityId(headerDTO.getModifiedFacilityId());

            templateHeader.getTemplateDetails().clear();
        } else {
            log.debug("Inserting new template header: {}", templateCode);
            templateHeader = objectMapper.convertValue(headerDTO, TemplateHeader.class);
        }


        if (templateCreationRequestDTO.getDetails() != null && !templateCreationRequestDTO.getDetails().isEmpty()) {
            for (TemplateDetailDTO detailDTO : templateCreationRequestDTO.getDetails()) {
                if (detailDTO.isItemsSelected()) {
                    templateHeader.getTemplateDetails().add(
                            buildTemplateDetail(detailDTO, templateCode, validItemCodes, templateHeader)
                    );
                }
            }
        }

        headerRepo.save(templateHeader);
    }

    /**
     * Validates a template creation/update request.
     * <p>
     * Checks required fields (template code, template name) and enforces
     * business rules for create vs. update:
     * <ul>
     *   <li>Create: Requires both data item and sequence number or neither.</li>
     *   <li>Update: Requires at least one data item and a sequence number.</li>
     * </ul>
     *
     * @param templateCreationRequestDTO request payload containing header and details
     * @param templateCode template code from the header
     * @param templateName template name from the header
     * @throws BusinessException if any validation rule is violated
     */
    private Optional<TemplateHeader> validateTemplate(TemplateCreationRequestDTO templateCreationRequestDTO, String templateCode, String templateName) {
        if ((templateCode == null || templateCode.trim().isEmpty()) && (templateName == null || templateName.trim().isEmpty())) {
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Template Code and Template Name cannot be empty.");
        }
        if (templateCode == null || templateCode.trim().isEmpty()) {
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Template Code cannot be empty.");
        }
        if (templateName == null || templateName.trim().isEmpty()) {
            throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Template Name cannot be empty.");
        }
        Optional<TemplateHeader> existingHeaderOpt = headerRepo.findById(templateCode);
        boolean isCreate = existingHeaderOpt.isEmpty();
        List<TemplateDetailDTO> details = templateCreationRequestDTO.getDetails();
        boolean hasDataItem = details != null && details.stream()
                .anyMatch(d -> d.getTemplateDataItemCode() != null && !d.getTemplateDataItemCode().trim().isEmpty());
        boolean hasSequence = details != null && details.stream()
                .anyMatch(d -> d.getTemplateSeq() != null);
        checkTemplateCreation(isCreate, hasDataItem, hasSequence);
        if (templateCreationRequestDTO.getDetails() != null && !templateCreationRequestDTO.getDetails().isEmpty()) {
            long isItemsSelectedDisable = templateCreationRequestDTO.getDetails().stream()
                    .filter(detailDTO -> !detailDTO.isItemsSelected())
                    .count();
            if (isItemsSelectedDisable == templateCreationRequestDTO.getDetails().size()) {
                throw new BusinessException(
                        String.valueOf(HttpStatus.NOT_FOUND.value()),
                        "Please select at least one Include option before saving"
                );
            }
        }
        return existingHeaderOpt;
    }

    /**
     * Applies creation/update-specific validation rules for data items and sequence numbers.
     *
     * @param isCreate whether the operation is a creation
     * @param hasDataItem true if at least one data item is selected
     * @param hasSequence true if at least one sequence number is provided
     * @throws BusinessException if rules are violated
     */
    private static void checkTemplateCreation(boolean isCreate, boolean hasDataItem, boolean hasSequence) {
        if (isCreate) {
            if (hasDataItem && !hasSequence) {
                throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Please enter a Sequence Number before creating.");
            }
            if (!hasDataItem && hasSequence) {
                throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Please select a Data Item before creating.");
            }
            if (!hasDataItem) {
                throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Please select a Data Item and enter a Sequence Number before creating.");
            }
        } else {
            if (!hasDataItem) {
                throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Please select a Data Item before updating.");
            }
            if (!hasSequence) {
                throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Please enter a Sequence Number before updating.");
            }
        }
    }


    /**
     * Deletes template header and all related details by template code.
     *
     * @param templateCode Template code for deletion
     */
    @Override
    @Transactional
    public void deleteTemplateByCode(String templateCode) {
        log.info("Deleting template with details for code: {}", templateCode);

        TemplateHeader header = headerRepo.findById(templateCode)
                .orElseThrow(() -> new ResourceNotFoundException(
                        HttpStatus.NOT_FOUND.toString(),
                        "Template code '" + templateCode + "' not found."
                ));

        headerRepo.delete(header);

        log.info("Deletion complete for template code: {}", templateCode);
    }

    /**
     * Retrieves a template by its template code, including both the header and its associated detail records.
     *
     * @param templateCode The template code to search for.
     * @return A {@link TemplateCreationRequestDTO} containing the header and detail DTOs.
     * @throws RuntimeException if no header is found for the given template code.
     */
    @Override
    public TemplateCreationRequestDTO getTemplateByCode(String templateCode) {
        Optional<TemplateHeader> headerOpt = headerRepo.findById(templateCode);
        if (headerOpt.isEmpty()) {
            throw new RuntimeException("Template not found with code: " + templateCode);
        }

        TemplateHeader header = headerOpt.get();
        List<TemplateDetail> detailList = detailRepo.findAllByIdTemplateCode(templateCode);

        // Convert to DTOs
        TemplateHeaderDTO headerDTO = new TemplateHeaderDTO();
        BeanUtils.copyProperties(header, headerDTO);

        List<TemplateDetailDTO> detailDTOList = detailList.stream().map(detail -> {
            TemplateDetailDTO dto = new TemplateDetailDTO();
            if (detail.getId() != null) {
                dto.setTemplateCode(detail.getId().getTemplateCode());
                dto.setTemplateSeq(detail.getId().getDataItemSeq());
                dto.setTemplateDataItemCode(detail.getId().getDataItemCode());
            }
            BeanUtils.copyProperties(detail, dto);
            dto.setItemsSelected("E".equalsIgnoreCase(detail.getEffStatus()));
            return dto;
        }).collect(Collectors.toList());

        return new TemplateCreationRequestDTO(headerDTO, detailDTOList);
    }


    /**
     * Processes a template detail insert or update based on the composite key.
     *
     * @param dto            The detail DTO
     * @param templateCode   The associated template code
     * @param validItemCodes List of valid data item codes
     */
    private TemplateDetail buildTemplateDetail(
            TemplateDetailDTO dto,
            String templateCode,
            List<String> validItemCodes,
            TemplateHeader parentHeader
    ) {
        if (!validItemCodes.contains(dto.getTemplateDataItemCode())) {
            throw new ResourceNotFoundException(
                    HttpStatus.BAD_REQUEST.toString(),
                    "Invalid TEMPLATE_DATA_ITEM_CODE: " + dto.getTemplateDataItemCode());
        }

        TemplateDetailId id = TemplateDetailId.builder()
                .templateCode(templateCode)
                .dataItemSeq(dto.getTemplateSeq())
                .dataItemCode(dto.getTemplateDataItemCode())
                .build();

        log.debug("Creating TemplateDetail with ID: {}", id);

        return TemplateDetail.builder()
                .id(id)
                .templateHeader(parentHeader)
                .addedById(dto.getAddedById())
                .addedDate(dto.getAddedDate())
                .addedAtWsNo(dto.getAddedAtWsNo())
                .addedFacilityId(dto.getAddedFacilityId())
                .modifiedById(dto.getModifiedById())
                .modifiedDate(dto.getModifiedDate())
                .modifiedAtWsNo(dto.getModifiedAtWsNo())
                .modifiedFacilityId(dto.getModifiedFacilityId())
                .effStatus(dto.isItemsSelected() ? "E" : "D")
                .build();
    }

    /**
     * Converts a detail DTO into a TemplateDetail entity.
     *
     * @param detailDTO        Detail data transfer object
     * @param templateDetailId Composite ID for the detail
     * @return Populated TemplateDetail entity
     */
    private static TemplateDetail getTemplateDetail(TemplateDetailDTO detailDTO, TemplateDetailId templateDetailId) {
        return TemplateDetail.builder()
                .id(templateDetailId)
                .addedById(detailDTO.getAddedById())
                .addedDate(detailDTO.getAddedDate())
                .addedAtWsNo(detailDTO.getAddedAtWsNo())
                .addedFacilityId(detailDTO.getAddedFacilityId())
                .modifiedById(detailDTO.getModifiedById())
                .modifiedDate(detailDTO.getModifiedDate())
                .modifiedAtWsNo(detailDTO.getModifiedAtWsNo())
                .modifiedFacilityId(detailDTO.getModifiedFacilityId())
                .effStatus(detailDTO.isItemsSelected() ? "E" : "D")
                .build();
    }

    /**
     * Saves a new record into the RL_OLE_RESULT_TEXT table by copying properties
     * from the provided DTO to the entity object. Sets default values for
     * serial number and modify log sequence number before persisting.
     *
     * @param rlOleResultTextDTO the data transfer object containing the result text details
     * @throws DataAccessException if a data access error occurs while saving the record
     */

    @Override
    @Transactional
    public void saveRlOleResultTextData(RlOleResultTextDTO rlOleResultTextDTO) throws DataAccessException {
        log.debug("Entering saveRlOleResultTextData for specimenNo={}, testCode={}",
                rlOleResultTextDTO.getSpecimenNo(), rlOleResultTextDTO.getTestCode());

        // Save into RL_OLE_RESULT_TEXT first
        RlOleResultText insertRlOleResultTextData = RlOleResultText.builder()
                .operatingFacilityId(rlOleResultTextDTO.getOperatingFacilityId())
                .specimenNo(rlOleResultTextDTO.getSpecimenNo())
                .patientId(rlOleResultTextDTO.getPatientId())
                .groupTestCode(rlOleResultTextDTO.getGroupTestCode())
                .testCode(rlOleResultTextDTO.getTestCode())
                .serialNo(1)
                .templateName(getTemplateNameOfTestCode(rlOleResultTextDTO.getTestCode()))
                .modifyLogSeqNo(1L)
                .resultDataHtml(rlOleResultTextDTO.getResultDataHtml())
                .addedById(rlOleResultTextDTO.getAddedById())
                .modifiedById(rlOleResultTextDTO.getModifiedById())
                .addedDate(rlOleResultTextDTO.getAddedDate())
                .modifiedDate(rlOleResultTextDTO.getModifiedDate())
                .addedAtWsNo(rlOleResultTextDTO.getAddedAtWsNo())
                .addedFacilityId(rlOleResultTextDTO.getAddedFacilityId())
                .modifiedAtWsNo(rlOleResultTextDTO.getModifiedAtWsNo())
                .modifiedFacilityId(rlOleResultTextDTO.getModifiedFacilityId())
                .build();

        rlOleResultTextRepository.save(insertRlOleResultTextData);
        log.debug("Saved RL_OLE_RESULT_TEXT for specimenNo={}", rlOleResultTextDTO.getSpecimenNo());

        List<ResultTextDTO> resultTextList = rlOleResultTextDTO.getResultTextDTOList();
        if (resultTextList == null || resultTextList.isEmpty()) {
            log.debug("No ResultTextDTO entries provided for specimenNo={}", rlOleResultTextDTO.getSpecimenNo());
            return;
        }

        log.debug("Processing {} ResultTextDTO entries for specimenNo={}", resultTextList.size(), rlOleResultTextDTO.getSpecimenNo());

        List<String> dataItemNames = resultTextList.stream()
                .map(ResultTextDTO::getDataItemName)
                .toList();

        Map<String, String> nameToCode = dataItemRepo.findCodesByDataItemNames(dataItemNames)
                .stream()
                .collect(Collectors.toMap(
                        m -> m.get("dataItemName").toString(),
                        m -> m.get("dataItemCode").toString()
                ));

        List<RlTemplateResultDetail> existingRecords =
                rlTemplateResultDetailRepository.findAllByIdSpecimenNoAndIdTestCode(
                        rlOleResultTextDTO.getSpecimenNo(), rlOleResultTextDTO.getTestCode()
                );

        Map<String, RlTemplateResultDetail> codeToDetail = existingRecords.stream()
                .collect(Collectors.toMap(e -> e.getId().getDataItemCode(), e -> e));

        String templateCode = getTemplateCodeByTestCode(rlOleResultTextDTO.getTestCode());

        List<RlTemplateResultDetail> newEntities = new ArrayList<>();

        for (int i = 0; i < resultTextList.size(); i++) {
            ResultTextDTO resultTextDTO = resultTextList.get(i);
            String dataItemCode = nameToCode.get(resultTextDTO.getDataItemName());

            if (dataItemCode == null) {
                log.error("No dataItemCode found for dataItemName={} in specimenNo={}",
                        resultTextDTO.getDataItemName(), rlOleResultTextDTO.getSpecimenNo());
                continue;
            }

            RlTemplateResultDetail existing = codeToDetail.get(dataItemCode);

            if (existing != null) {
                if (!Objects.equals(existing.getDataItemText(), resultTextDTO.getResultDesc())) {
                    log.debug("Updating record for dataItemCode={} with new resultDesc", dataItemCode);
                    rlTemplateResultDetailRepository.updateTemplateResultDetail(
                            rlOleResultTextDTO.getModifiedAtWsNo(),
                            rlOleResultTextDTO.getModifiedById(),
                            resultTextDTO.getResultDesc(),
                            rlOleResultTextDTO.getModifiedDate(),
                            rlOleResultTextDTO.getSpecimenNo(),
                            rlOleResultTextDTO.getTestCode(),
                            dataItemCode
                    );
                } else {
                    log.debug("No change detected for dataItemCode={}, skipping update", dataItemCode);
                }
            } else {
                log.debug("No existing record, inserting new detail for specimenNo={}, dataItemCode={}",
                        rlOleResultTextDTO.getSpecimenNo(), dataItemCode);

                RlTemplateResultDetailId rlTemplateResultDetailId = new RlTemplateResultDetailId();
                rlTemplateResultDetailId.setSpecimenNo(rlOleResultTextDTO.getSpecimenNo());
                rlTemplateResultDetailId.setPatientId(rlOleResultTextDTO.getPatientId());
                rlTemplateResultDetailId.setTestCode(rlOleResultTextDTO.getTestCode());
                rlTemplateResultDetailId.setGroupTestCode(rlOleResultTextDTO.getGroupTestCode());
                rlTemplateResultDetailId.setDataItemSeq(i + 1);
                rlTemplateResultDetailId.setDataItemCode(dataItemCode);
                rlTemplateResultDetailId.setTemplateCode(templateCode);

                RlTemplateResultDetail entityToSave = RlTemplateResultDetail.builder()
                        .id(rlTemplateResultDetailId)
                        .dataItemText(resultTextDTO.getResultDesc())
                        .modifiedById(rlOleResultTextDTO.getModifiedById())
                        .addedDate(rlOleResultTextDTO.getAddedDate())
                        .modifiedDate(rlOleResultTextDTO.getModifiedDate())
                        .addedAtWsNo(rlOleResultTextDTO.getAddedAtWsNo())
                        .addedById(rlOleResultTextDTO.getAddedById())
                        .addedFacilityId(rlOleResultTextDTO.getAddedFacilityId())
                        .modifiedFacilityId(rlOleResultTextDTO.getModifiedFacilityId())
                        .modifiedAtWsNo(rlOleResultTextDTO.getModifiedAtWsNo())
                        .build();

                newEntities.add(entityToSave);
            }
        }

        if (!newEntities.isEmpty()) {
            rlTemplateResultDetailRepository.saveAll(newEntities);
            log.debug("Inserted {} new RlTemplateResultDetail records for specimenNo={}",
                    newEntities.size(), rlOleResultTextDTO.getSpecimenNo());
        }

        log.debug("Exiting saveRlOleResultTextData for specimenNo={}, testCode={}",
                rlOleResultTextDTO.getSpecimenNo(), rlOleResultTextDTO.getTestCode());
    }


    /**
     * Retrieves the template name associated with a given test code.
     *
     * <p>This method first looks up a {@link TestCode} entity using the provided test code.
     * If found, it extracts the associated template code and uses it to fetch the
     * corresponding template name from the header repository.</p>
     *
     * @param testCode the unique identifier for the test
     * @return the template name if available; otherwise, {@code null}
     */
    private String getTemplateNameOfTestCode(String testCode) throws DataAccessException {
        return Optional.ofNullable(testCodeRepository.findByTestCode(testCode))
                .map(TestCode::getTemplateCode)
                .map(headerRepo::findTemplateNameByCode)
                .orElse(null);
    }

    String getTemplateCodeByTestCode(String testCode){
        return Optional.ofNullable(testCodeRepository.findByTestCode(testCode))
                .map(TestCode::getTemplateCode)
                .orElse(null);
    }

    /*
    * Retrieves all templates along with their associated detail items.
    *
    * <p>This method fetches all records from the {@code TemplateHeader} table and, for each header,
    * retrieves the corresponding {@code TemplateDetail} records using the template code. Both header
    * and detail data are then mapped to their respective DTOs {@code TemplateHeaderDTO} and
    * {@code TemplateDetailDTO}, and returned as a list of {@code TemplateCreationRequestDTO} objects.</p>
    *
    * @return a list of {@link TemplateCreationRequestDTO} objects containing header and detail data
    */
    @Override
    public List<TemplateCreationRequestDTO> getAllTemplates() {
        List<TemplateHeader> headers = headerRepo.findAll();

        headers.sort(Comparator.comparing(
                        (TemplateHeader h) -> {
                            if (h.getModifiedDate() != null) return h.getModifiedDate();
                            if (h.getAddedDate() != null) return h.getAddedDate();
                            return LocalDateTime.MIN;
                        },
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .reversed()
        );

        return headers.stream().map(header -> {
            TemplateHeaderDTO headerDTO = new TemplateHeaderDTO();
            BeanUtils.copyProperties(header, headerDTO);
            List<TemplateDetailDTO> detailDTOList = header.getTemplateDetails().stream().map(detail -> {
                TemplateDetailDTO dto = new TemplateDetailDTO();
                if (detail.getId() != null) {
                    dto.setTemplateCode(detail.getId().getTemplateCode());
                    dto.setTemplateSeq(detail.getId().getDataItemSeq());
                    dto.setTemplateDataItemCode(detail.getId().getDataItemCode());
                }
                BeanUtils.copyProperties(detail, dto);
                dto.setItemsSelected("E".equalsIgnoreCase(detail.getEffStatus()));
                return dto;
            }).collect(Collectors.toList());

            return new TemplateCreationRequestDTO(headerDTO, detailDTOList);
        }).collect(Collectors.toList());
    }



    /**
     * Service method to fetch and prepare descriptions for display in a text editor
     * based on the given test code and specimen number.
     *
     * <p>
     * Steps performed:
     * <ul>
     *   <li>Fetch the {@link TestCode} entity for the given test code.</li>
     *   <li>Validate that a template code exists for this test.</li>
     *   <li>Determine whether there are already results for the specimen and
     *       fetch data item codes accordingly.</li>
     *   <li>Fetch all data item descriptions in a single batch (avoiding N+1 queries).</li>
     *   <li>Build and return a list of maps containing {@code dataItemCode},
     *       {@code description}, and {@code resultText} for each item.</li>
     * </ul>
     *
     * @param testCode   the test code identifier
     * @param specimenNo the specimen number
     * @return a list of maps, each containing {@code dataItemCode}, {@code description}, and {@code resultText}.
     *         Returns an empty list if no valid data is found.
     */
    @Override
    public List<Map<String, Object>> displayTextEditor(String testCode, String specimenNo) throws DataAccessException {

        TestCode testCodeEntity = testCodeRepository.findByTestCode(testCode);
        if (testCodeEntity == null) {
            log.debug("No TestCode found for testCode={}", testCode);
            return Collections.emptyList();
        }

        Long specimenNumber = helperService.convertStringToLong(specimenNo);

        String templateCode = testCodeEntity.getTemplateCode();
        if (templateCode == null || templateCode.isBlank()) {
            log.debug("No templateCode associated with testCode={}", testCode);
            return Collections.emptyList();
        }

        long count = rlTemplateResultDetailRepository.countBySpecimenNoAndTestCodeNative(specimenNumber, testCode);
        log.debug("Found {} results for specimenNo={} and testCode={}", count, specimenNo, testCode);

        List<Map<String, Object>> dataItemCodes;
        if (count == 0) {
            dataItemCodes = detailRepo.findDataItemCodesByTemplateCode(templateCode);
            log.debug("Fetched {} dataItemCodes from detailRepo for templateCode={}",
                    dataItemCodes != null ? dataItemCodes.size() : 0, templateCode);
        } else {
            dataItemCodes = rlTemplateResultDetailRepository.findDataItemCodeByTestCode(testCode, specimenNumber);
            log.debug("Fetched {} dataItemCodes from rlTemplateResultDetailRepository for testCode={} and specimenNo={}",
                    dataItemCodes != null ? dataItemCodes.size() : 0, testCode, specimenNo);
        }

        if (dataItemCodes == null || dataItemCodes.isEmpty()) {
            log.debug("No dataItemCodes found for testCode={} and specimenNo={}", testCode, specimenNo);
            return Collections.emptyList();
        }

        List<String> codes = dataItemCodes.stream()
                .map(m -> m.get("dataItemCode"))
                .filter(Objects::nonNull)
                .map(Object::toString)
                .toList();

        Map<String, String> codeToDesc = dataItemRepo.findDataItemDescriptionsByDataItemCodeIn(codes)
                .stream()
                .collect(Collectors.toMap(
                        m -> m.get("dataItemCode").toString(),
                        m -> m.get("description").toString()
                ));


        List<Map<String, Object>> orderedDescriptions = new ArrayList<>();
        for (Map<String, Object> code : dataItemCodes) {
            String codeStr = code.get("dataItemCode") != null ? code.get("dataItemCode").toString() : null;
            if (codeStr != null) {
                String desc = codeToDesc.get(codeStr);
                if (desc != null && !desc.isBlank()) {
                    Map<String, Object> descMap = new HashMap<>();
                    descMap.put("dataItemCode", codeStr);
                    descMap.put("description", desc);
                    descMap.put("resultText", code.get("dataItemText"));
                    orderedDescriptions.add(descMap);
                    log.debug("Added description for dataItemCode={} with resultText={}", codeStr, code.get("dataItemText"));
                }
            }
        }

        log.debug("Returning {} orderedDescriptions", orderedDescriptions.size());
        return orderedDescriptions;
    }



    /**
         * Retrieves all available data item codes from the repository.
         *
         * <p>This method delegates the call to {@code dataItemRepo.findAllDataItemCodes()} to fetch
         * a list of data item codes. If the result is {@code null} or empty, it returns an empty list
         * instead of {@code null} to avoid potential {@link NullPointerException}.
         *
         * @return a non-null {@link List} of data item codes; an empty list if none are found.
         * @throws DataAccessException if a data access error occurs during repository interaction.
         */
        @Override
        public List<TemplateDataItemDTO> getAllTemplateDataItems() {
            List<TemplateDataItem> items = dataItemRepo.findAllSortedByDataItemCodeIgnoreCase();

            return items.stream()
                    .map(item -> new TemplateDataItemDTO(
                            item.getDataItemCode(),
                            item.getDataItemDescription()
                    ))
                    .collect(Collectors.toList());
        }


    /**
     * Validates whether the given template code already exists in the system.
     * <p>
     * This method checks the {@link TemplateHeader} repository for the provided template code.
     * If a template with the given code already exists, a {@link BusinessException} is thrown.
     * </p>
     *
     * @param templateCode the unique identifier of the template to be validated
     * @throws DataAccessException if there is any issue accessing the repository
     * @throws BusinessException   if the provided template code already exists
     */
    public void validateTemplateCode(String templateCode) throws DataAccessException {
        log.debug("Validating template code: {}", templateCode);
        if (headerRepo.existsById(templateCode)) {
            log.error("Validation failed - Template code '{}' already exists.", templateCode);
            throw new BusinessException(
                    HttpStatus.NOT_FOUND.value() + "",
                    "Template code already exists"
            );
        }

        log.debug("Template code '{}' is valid and does not exist in the system.", templateCode);
    }

    /**
     * Updates the effective status of one or more templates in bulk.
     * <p>
     * This method accepts a list of {@link TemplateHeaderDTO} objects, where each DTO
     * contains a template code and its target effective status. The method groups
     * template codes by their status and performs bulk database updates for each group.
     * </p>
     *
     * <p>
     * If the provided list is {@code null} or empty, no updates are performed.
     * </p>
     *
     * @param templateHeaderDTOList the list of template headers containing status and template codes to be updated
     * @throws DataAccessException if there is any issue accessing or updating the data repository
     */
    @Transactional
    public void saveTemplateStatus(List<TemplateHeaderDTO> templateHeaderDTOList) throws DataAccessException{
        if (templateHeaderDTOList == null || templateHeaderDTOList.isEmpty()) {
            log.debug("No template header data provided to update status.");
            return;
        }

        Map<String, List<String>> statusToCodesMap = templateHeaderDTOList.stream()
                .collect(Collectors.groupingBy(
                        TemplateHeaderDTO::getEffStatus,
                        Collectors.mapping(TemplateHeaderDTO::getTemplateCode, Collectors.toList())
                ));

        statusToCodesMap.forEach((status, codes) -> {
            log.debug("Bulk updating {} templates to status '{}'", codes.size(), status);
            headerRepo.updateStatusBulk(status, codes);
        });
    }

}