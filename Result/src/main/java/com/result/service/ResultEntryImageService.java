package com.result.service;

import com.result.dto.ImageData;
import com.result.dto.TestCodeImageResponseDTO;
import org.springframework.dao.DataAccessException;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ResultEntryImageService {

    void uploadImage(MultiValueMap<String, MultipartFile> fileMap, String specimenNo, String facilityId, String userId, String workStationNo) throws IOException;
    ImageData viewImage(String fileNameId, String facilityId, String sectionCode) throws IOException;
    void deleteImage(String fileNameId, String facilityId, String sectionCode) throws DataAccessException;
    List<TestCodeImageResponseDTO> getImages(String specimenNo, String facilityId, String patientId, String sectionCode, boolean modifyKeyIsEnable) throws IOException;
}