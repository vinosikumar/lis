package com.result.service.impl;

import com.emlis.common.repository.TestCodeRepository;
import com.emlis.common.service.HelperService;
import com.result.constant.Variables;
import com.result.dto.ImageData;
import com.result.dto.TestCodeImageResponseDTO;
import com.result.dto.GetTestCodeAndStatusDTO;
import com.result.exception.BusinessException;
import com.result.model.SpecimenImageDetails;
import com.result.repository.RlRequestHeaderRepository;
import com.result.repository.RlSectionCtlRepository;
import com.result.repository.RlTestCodeRepository;
import com.result.repository.SpecimenImgDetailsRepository;
import com.result.service.ResultEntryImageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResultEntryImageServiceImpl implements ResultEntryImageService {

    private static final Set<String> ALLOWED_TYPES = Set.of("jpg", "gif", "png", "pdf", "tif");
    private final TestCodeRepository testCodeRepository;
    private final SpecimenImgDetailsRepository rlSpecimenImageDtlsRepository;
    private final RlSectionCtlRepository rlSectionCtlRepository;
    private final HelperService helperService;
    private final RlRequestHeaderRepository rlRequestHeaderRepository;
    private final RlTestCodeRepository rlTestCodeRepository;

    /**
     * Uploads an image file associated with a specific test code and specimen.
     *
     * @param fileMap     a map containing test codes as keys and lists of corresponding image files as values
     * @param specimenNo  the specimen number linked to the image
     * @param facilityId  the facility ID where the image is being uploaded
     * @param userId      the ID of the user uploading the image
     * @throws IOException if an I/O error occurs during file processing
     */
    @Override
    public void uploadImage(MultiValueMap<String, MultipartFile> fileMap, String specimenNo, String facilityId, String userId, String workStationNo) throws IOException {
        if(fileMap != null && !fileMap.isEmpty()){
            for (Map.Entry<String, List<MultipartFile>> entry : fileMap.entrySet()) {
                String testCode = entry.getKey();
                List<MultipartFile> files = entry.getValue();
                for (MultipartFile file : files) {
                    String fileName = file.getOriginalFilename();
                    if(fileName != null && !fileName.isEmpty()){
                        String fileExtension = getFileExtension(file);
                        boolean isAllowedFileType = isAllowedFileType(fileExtension);
                        if(!isAllowedFileType) {
                            // Custom Exception need to modify after getting MessageContainer.jsp
                            throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), "Upload Only this format "+ String.join(",", ALLOWED_TYPES));
                        }

                        String sectionCode = testCodeRepository.findSectionCodeByTestCode(testCode);
                        String filePath = getUploadDirectory(facilityId, sectionCode);
                        filePath = filePath.replace("\\", "/");
                        Long imagePathCheck = rlSpecimenImageDtlsRepository.getImagePathCheck();
                        Long seqNumber = rlSpecimenImageDtlsRepository.getImageSeq();

                        String interfaceFileId = facilityId + "_" + specimenNo + "_" + seqNumber + "." + fileExtension;

                        Path fullPath = Paths.get(filePath, interfaceFileId);
                        File directory = fullPath.getParent().toFile();
                        try {
                            directory.mkdirs();
                        } catch (Exception e) {
                            log.error("***Error Message : " + e);
                            throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), e.getMessage());
                        }
                        File testFile = new File(directory, System.currentTimeMillis() + ".tmp");
                        try {
                            if (testFile.createNewFile()) {
                                testFile.delete(); // Clean up test file
                            } else {
                                throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), "No Write Access");
                            }
                        } catch (Exception ex) {
                            log.error("***Error Message : " + ex);
                            throw new BusinessException(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), ex.getMessage());
                        }

                        file.transferTo(fullPath.toFile());


                        SpecimenImageDetails specimenImageDetails = SpecimenImageDetails.builder()
                                .operatingFacilityId(facilityId)
                                .specimenNo(specimenNo)
                                .testCode(testCode)
                                .sampleId(null)
                                .anatomySiteCode(null)
                                .interfaceFileId(interfaceFileId)
                                .tissueDescCode(null)
                                .addedById(userId)
                                .addedFacilityId(facilityId)
                                .addedAtWsNo(workStationNo)
                                .modifiedById(userId)
                                .modifiedFacilityId(facilityId)
                                .modifiedAtWsNo(workStationNo)
                                .addedDate(LocalDateTime.now())
                                .modifiedDate(LocalDateTime.now())
                                .build();
                        rlSpecimenImageDtlsRepository.save(specimenImageDetails);
                    }
                    else {
                        throw new BusinessException(String.valueOf(HttpStatus.NOT_FOUND.value()), "Upload an image for the selected test code.");
                    }
                }
            }
        }
    }

    /**
     * Checks whether the provided file extension is allowed for upload.
     *
     * @param fileExtension the extension of the file (e.g., "jpg", "png", "pdf")
     * @return {@code true} if the file type is allowed; {@code false} otherwise
     */
    boolean isAllowedFileType(String fileExtension) {
        if (fileExtension == null) return false;
        return !ALLOWED_TYPES.contains(fileExtension.toUpperCase());
    }

    /**
     * Extracts the file extension from the given {@link MultipartFile}.
     *
     * @param file the uploaded file from which to extract the extension
     * @return the file extension as a {@code String}, or an empty string if none is found
     */
    String getFileExtension(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            return ""; // or return null depending on your use case
        }
        return originalFilename.substring(originalFilename.lastIndexOf('.') + 1).toLowerCase();
    }

    /**
     * Constructs the directory path for uploading files based on the operating facility ID and section code.
     *
     * @param operatingFacilityId the ID of the facility where the upload is taking place
     * @param sectionCode         the section code (e.g., department or module identifier)
     * @return the upload directory path as a {@code String}
     */
    String getUploadDirectory(String operatingFacilityId, String sectionCode) {
        return rlSectionCtlRepository.getFilePath(operatingFacilityId,sectionCode);
    }

    /**
     * Retrieves image data for a given file name, facility, and section.
     *
     * @param fileNameId   the name or identifier of the image file to retrieve
     * @param facilityId   the ID of the facility where the image is stored
     * @param sectionCode  the section code related to the image
     * @return an {@link ImageData} object containing the image bytes and content type or {@code null} if the file does not exist
     * @throws IOException if an error occurs while reading the image file
     */
    @Override
    public ImageData viewImage (String fileNameId, String facilityId, String sectionCode) throws IOException {
        log.debug("Entering viewImage() with fileNameId: {}, facilityId: {}, sectionCode: {}", fileNameId, facilityId, sectionCode);
        String filePath = getUploadDirectory(facilityId, sectionCode) + Variables.ROOT_PATH + fileNameId;
        File imageFile = new File(filePath);
        if (!imageFile.exists()) {
            log.warn("Image file does not exist at path: {}", filePath);
            return null;
        }
        byte[] imageBytes = Files.readAllBytes(imageFile.toPath());
        log.debug("Successfully read {} bytes from image file", imageBytes.length);
        String contentType = Files.probeContentType(imageFile.toPath());
        if (contentType == null) {
            contentType = "application/octet-stream";
            log.debug("Content type could not be determined. Defaulting to: {}", contentType);
        }
        log.debug("Exiting viewImage() with valid image data");
        return new ImageData(imageBytes, contentType);
    }

    /**
     * Deletes an image file from the file system based on the given file name, facility ID, and section code.
     *
     * @param fileNameId   the name or identifier of the image file to be deleted
     * @param facilityId   the ID of the facility where the image is stored
     * @param sectionCode  the section code indicating the image's location
     * @throws DataAccessException if an error occurs while accessing the file system or related resources
     */
    @Override
    public void deleteImage(String fileNameId, String facilityId, String sectionCode) throws DataAccessException {
        log.debug("Entering deleteImage() with fileNameId: {}, facilityId: {}, sectionCode: {}", fileNameId, facilityId, sectionCode);
        String filePath = getUploadDirectory(facilityId, sectionCode) + Variables.ROOT_PATH + fileNameId;
        log.debug("Constructed file path for deletion: {}", filePath);
        File imageFile = new File(filePath);
        if (imageFile.exists()) {
            log.debug("Image file exists. Attempting to delete...");
            boolean deleted = imageFile.delete();
            if (deleted) {
                log.debug("Image file successfully deleted from filesystem.");
                boolean existsByInterfaceFileId = rlSpecimenImageDtlsRepository.existsByInterfaceFileId(fileNameId);
                if (existsByInterfaceFileId) {
                    rlSpecimenImageDtlsRepository.deleteBySpecimenNoAndFileName(fileNameId);
                    log.debug("Deleted DB entry for fileNameId: {}", fileNameId);
                }
            }
        }
        log.debug("Exiting deleteImage()");
    }

    @Override
    public List<TestCodeImageResponseDTO> getImages(String specimenNo, String facilityId, String patientId, String sectionCode, boolean modifyKeyIsEnable) {
        log.debug("Getting images for specimenNo: {}, facilityId: {}, patientId: {}, sectionCode: {}", specimenNo, facilityId, patientId, sectionCode);
        Map<String, TestCodeImageResponseDTO> resultMap = new LinkedHashMap<>();
        List<Object[]> specimenImages = rlSpecimenImageDtlsRepository.getImageNamesForTestCodes(specimenNo, facilityId, patientId, sectionCode);
        log.debug("Specimen images: {}", specimenImages.size());
        List<GetTestCodeAndStatusDTO> testCodesAndStatus = rlRequestHeaderRepository.findTestCodesAndStatusBySpecimenNoAndFacilityId(specimenNo, facilityId, patientId);
        Map<String, GetTestCodeAndStatusDTO> testCodeStatusMap = testCodesAndStatus.stream().collect(Collectors.toMap(GetTestCodeAndStatusDTO::getTestCode, dto -> dto));
        Map<String, String> testCodeDescCache = new HashMap<>();
        for (Object[] image : specimenImages) {
            String testCode = image[0] != null ? image[0].toString() : "";
            String interfaceFileId = image[1] != null ? image[1].toString() : "";
            GetTestCodeAndStatusDTO result = testCodeStatusMap.get(testCode);
            if (result != null && (modifyKeyIsEnable || !Variables.R.equals(result.getStatus()))) {
                String testCodeDesc = testCodeDescCache.computeIfAbsent(testCode, rlTestCodeRepository::findShortDescByTestCode);
                resultMap.computeIfAbsent(testCode, k -> new TestCodeImageResponseDTO(testCode, testCodeDesc, new ArrayList<>()))
                        .getInterfaceFileIds().add(interfaceFileId);
            }
        }
        List<String> testCodesBySpecimenNo = modifyKeyIsEnable
                ? rlRequestHeaderRepository.findTestCodesBySpecimenNoAndFacilityIdWhenModifyKeyIsEnable(specimenNo, facilityId, patientId)
                : rlRequestHeaderRepository.findTestCodesBySpecimenNoAndFacilityId(specimenNo, facilityId, patientId);
        if(testCodesBySpecimenNo != null && !testCodesBySpecimenNo.isEmpty()){
            for (String testCode : testCodesBySpecimenNo) {
                resultMap.computeIfAbsent(testCode, code -> {
                    String desc = testCodeDescCache.computeIfAbsent(code, rlTestCodeRepository::findShortDescByTestCode);
                    return new TestCodeImageResponseDTO(code, desc, new ArrayList<>());
                });
            }
        }
        return new ArrayList<>(resultMap.values());
    }
}