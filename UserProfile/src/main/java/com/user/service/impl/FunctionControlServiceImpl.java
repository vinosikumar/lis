package com.user.service.impl;

import com.user.constant.Variables;
import com.user.dto.FunctionControlDTO;
import com.user.exception.ErrorCodeException;
import com.user.exception.ErrorCodes;
import com.user.model.FunctionControl;
import com.user.repository.FunctionControlRepository;
import com.user.repository.RLUserDeptRepository;
import com.user.repository.SmMessageViewRepository;
import com.user.repository.UserLangRepository;
import com.user.service.FunctionControlService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;

/**
 * Service implementation for managing FunctionControl.
 * <p>
 * This class provides the business logic for performing CRUD operations on
 * the FunctionControl entity, including creating, updating, retrieving, and deleting records.
 * </p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FunctionControlServiceImpl implements FunctionControlService {

    private final FunctionControlRepository functionControlRepository;
    private final UserLangRepository userLangRepository;
    private final SmMessageViewRepository smMessageViewRepository;
    private final RLUserDeptRepository rlUserDeptRepository;

    /**
     * Creates a new FunctionControl.
     * <p>
     * This method takes a FunctionControlDTO, copies its properties to a new FunctionControl entity,
     * saves it to the database, and returns the saved entity as a FunctionControlDTO.
     * </p>
     *
     * @param functionControlDTO the DTO containing the data to create a new FunctionControl
     * @return the created FunctionControlDTO
     */
    @Override
    public FunctionControlDTO createFunctionControl(FunctionControlDTO functionControlDTO) {
        FunctionControl functionControl = new FunctionControl();
        BeanUtils.copyProperties(functionControlDTO, functionControl);
        FunctionControl savedEntity = functionControlRepository.save(functionControl);
        FunctionControlDTO result = new FunctionControlDTO();
        BeanUtils.copyProperties(savedEntity, result);
        return result;
    }

    /**
     * Updates an existing FunctionControl.
     * <p>
     * This method updates an existing FunctionControl by fetching it using the provided siteId.
     * It then copies the updated properties from the FunctionControlDTO and saves the updated entity.
     * </p>
     *
     * @param functionControlDTO the DTO containing the updated data for the FunctionControl
     * @return the updated FunctionControlDTO
     * @throws EntityNotFoundException if no FunctionControl is found with the provided siteId
     */
    @Override
    public FunctionControlDTO updateFunctionControl(FunctionControlDTO functionControlDTO) {
        FunctionControl functionControl = functionControlRepository.findById(functionControlDTO.getSiteId())
                .orElseThrow(() -> new EntityNotFoundException("FunctionControl not found with siteId: " + functionControlDTO.getSiteId()));
        BeanUtils.copyProperties(functionControlDTO, functionControl);
        FunctionControl updatedEntity = functionControlRepository.save(functionControl);
        FunctionControlDTO result = new FunctionControlDTO();
        BeanUtils.copyProperties(updatedEntity, result);
        return result;
    }

    /**
     * Deletes a FunctionControl by its siteId.
     * <p>
     * This method deletes the FunctionControl entity with the provided siteId.
     * If no FunctionControl is found with the given siteId, it throws an EntityNotFoundException.
     * </p>
     *
     * @param siteId the unique identifier of the FunctionControl to delete
     * @throws EntityNotFoundException if no FunctionControl is found with the provided siteId
     */
    @Override
    public void deleteFunctionControl(String siteId) {
        FunctionControl functionControl = functionControlRepository.findById(siteId)
                .orElseThrow(() -> new EntityNotFoundException("FunctionControl not found with siteId: " + siteId));
        functionControlRepository.delete(functionControl);
    }

    /**
     * Retrieves a FunctionControl by its siteId.
     * <p>
     * This method fetches the FunctionControl entity with the specified siteId and returns it as a DTO.
     * If no entity is found with the provided siteId, an EntityNotFoundException is thrown.
     * </p>
     *
     * @param siteId the unique identifier of the FunctionControl to retrieve
     * @return the FunctionControlDTO of the retrieved FunctionControl
     * @throws EntityNotFoundException if no FunctionControl is found with the provided siteId
     */
    @Override
    public FunctionControlDTO getFunctionControlById(String siteId) {
        FunctionControl functionControl = functionControlRepository.findById(siteId)
                .orElseThrow(() -> new EntityNotFoundException("FunctionControl not found with siteId: " + siteId));
        FunctionControlDTO result = new FunctionControlDTO();
        BeanUtils.copyProperties(functionControl, result);
        return result;
    }

    /**
     * Retrieves all FunctionControls.
     * <p>
     * This method fetches all FunctionControl entities from the database and returns them as a list of DTOs.
     * </p>
     *
     * @return a list of FunctionControlDTOs representing all FunctionControls in the database
     */
    @Override
    public List<FunctionControlDTO> getAllFunctionControls() {
        return functionControlRepository.findAll().stream()
                .map(functionControl -> {
                    FunctionControlDTO dto = new FunctionControlDTO();
                    BeanUtils.copyProperties(functionControl, dto);
                    return dto;
                }).collect(Collectors.toList());
    }


    public String checkUserAssignment(String userId, String facilityId,String sectionCode, String languageId, String version) {
        if (userId != null) {
            String assignto = functionControlRepository.findAssignToParam();
            String resultAssignTo = (assignto != null) ? assignto : Variables.VAR_N;
            if (Variables.VAR_N.equals(resultAssignTo)) {
                int vCount = rlUserDeptRepository.countValidSections(facilityId, userId, sectionCode);
                int lCount = rlUserDeptRepository.countValidSectionsWithPhysician(facilityId, userId, sectionCode, facilityId, version);
                int userExists = userLangRepository.countValidUser(facilityId, languageId, userId);
                if (userExists == 0) {
                    handleException(ErrorCodes.ERROR_SY0229, languageId);
                }
                if (vCount == 0) {
                    handleException(ErrorCodes.ERROR_RL0000, languageId);
                }
                if (lCount == 0) {
                    handleException(ErrorCodes.ERROR_RL1021, languageId);
                }
            }
        }
        return userId;
    }

    private void handleException(String errorCode, String languageId) {
        String errorMessage = getErrorMessageByErrorCode(errorCode, languageId);
        log.error("{}: {}", errorCode, errorMessage);
        throw new ErrorCodeException(HttpStatus.NOT_FOUND.toString(), errorCode + "- " + errorMessage);
    }

    String getErrorMessageByErrorCode(String errorCode,String languageId) {
        String errorMessage;
        try {
            errorMessage = smMessageViewRepository.getErrorMessage(errorCode,languageId);
        } catch (Exception e) {
            log.error(
                "Failed to retrieve error message from repository for code {}. Falling back to default message.", errorCode, e
            );
            errorMessage = "An unexpected error occurred while processing the request.";
        }
        return errorMessage;
    }
}
