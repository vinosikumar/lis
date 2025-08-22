package com.result.service.impl;

import com.emlis.common.repository.TestCodeRepository;
import com.emlis.common.service.HelperService;
import com.result.dto.GetTestCodeAndStatusDTO;
import com.result.dto.ImageData;
import com.result.dto.TestCodeImageResponseDTO;
import com.result.exception.BusinessException;
import com.result.repository.RlRequestHeaderRepository;
import com.result.repository.RlSectionCtlRepository;
import com.result.repository.RlTestCodeRepository;
import com.result.repository.SpecimenImgDetailsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.assertThat;

class ResultEntryImageServiceImplTest {

    @InjectMocks
    @Spy
    private ResultEntryImageServiceImpl service;

    @Mock private TestCodeRepository testCodeRepository;
    @Mock private SpecimenImgDetailsRepository rlSpecimenImageDtlsRepository;
    @Mock private RlSectionCtlRepository rlSectionCtlRepository;
    @Mock private HelperService helperService;
    @Mock private RlRequestHeaderRepository rlRequestHeaderRepository;
    @Mock private RlTestCodeRepository rlTestCodeRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void WHEN_viewImageCalledAndExists_THEN_returnsImageData() throws Exception {
        File tempFile = File.createTempFile("img", ".jpg");
        Files.write(tempFile.toPath(), "test".getBytes());

        when(rlSectionCtlRepository.getFilePath("F001", "SC01")).thenReturn(tempFile.getParent());

        ImageData result = service.viewImage(tempFile.getName(), "F001", "SC01");

        assertNotNull(result);
        assertNotNull(result.getData());
        assertNotNull(result.getContentType());
    }

    @Test
    void WHEN_viewImageNotExists_THEN_returnsNull() {
        when(rlSectionCtlRepository.getFilePath("F001", "SC01")).thenReturn("/nonexistent");

        ImageData result = assertDoesNotThrow(() -> service.viewImage("nonexist.jpg", "F001", "SC01"));
        assertNull(result);
    }

    @Test
    void WHEN_deleteImageCalled_THEN_deletesSuccessfully() throws Exception {
        File tempFile = File.createTempFile("img", ".jpg");
        Files.write(tempFile.toPath(), "data".getBytes());

        when(rlSectionCtlRepository.getFilePath("F001", "SC01")).thenReturn(tempFile.getParent());
        when(rlSpecimenImageDtlsRepository.existsByInterfaceFileId(tempFile.getName())).thenReturn(true);

        doNothing().when(rlSpecimenImageDtlsRepository).deleteBySpecimenNoAndFileName(tempFile.getName());

        service.deleteImage(tempFile.getName(), "F001", "SC01");

        verify(rlSpecimenImageDtlsRepository).deleteBySpecimenNoAndFileName(tempFile.getName());
    }

    @Test
    void GIVEN_fileWithExtension_WHEN_getFileExtension_THEN_returnsExtension() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "image.JPG", "image/jpeg", new byte[]{});
        Method method = ResultEntryImageServiceImpl.class.getDeclaredMethod("getFileExtension", MultipartFile.class);
        method.setAccessible(true);

        String result = (String) method.invoke(service, file);
        assertEquals("jpg", result);
    }

    @Test
    void GIVEN_fileWithoutExtension_WHEN_getFileExtension_THEN_returnsEmptyString() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "filewithoutdot", "text/plain", new byte[]{});
        Method method = ResultEntryImageServiceImpl.class.getDeclaredMethod("getFileExtension", MultipartFile.class);
        method.setAccessible(true);

        String result = (String) method.invoke(service, file);
        assertEquals("", result);
    }

    @Test
    void GIVEN_nullFilename_WHEN_getFileExtension_THEN_returnsEmptyString() throws Exception {
        MultipartFile file = new MockMultipartFile("file", null, "text/plain", new byte[]{});
        Method method = ResultEntryImageServiceImpl.class.getDeclaredMethod("getFileExtension", MultipartFile.class);
        method.setAccessible(true);

        String result = (String) method.invoke(service, file);
        assertEquals("", result);
    }

    @Test
    void GIVEN_fileWithMultipleDots_WHEN_getFileExtension_THEN_returnsLastSegment() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "archive.tar.gz", "application/gzip", new byte[]{});
        Method method = ResultEntryImageServiceImpl.class.getDeclaredMethod("getFileExtension", MultipartFile.class);
        method.setAccessible(true);

        String result = (String) method.invoke(service, file);
        assertEquals("gz", result);
    }

    @Test
    void GIVEN_fileWithUnknownContentType_WHEN_viewImage_THEN_returnOctetStream() throws Exception {
        // Create a temporary file with unknown extension
        File tempFile = File.createTempFile("imgfile", ".unknown");
        Files.write(tempFile.toPath(), "mockdata".getBytes());

        // Ensure the path is stubbed properly
        when(rlSectionCtlRepository.getFilePath("F001", "SC01")).thenReturn(tempFile.getParent());

        ImageData imageData = service.viewImage(tempFile.getName(), "F001", "SC01");

        assertNotNull(imageData);
        assertEquals("application/octet-stream", imageData.getContentType());
        assertArrayEquals("mockdata".getBytes(), imageData.getData());

        // Cleanup
        tempFile.delete();
    }

    @Test
    void GIVEN_fileWithVariousNames_WHEN_getFileExtensionInvoked_THEN_correctExtensionExtracted() throws Exception {
        Method method = ResultEntryImageServiceImpl.class.getDeclaredMethod("getFileExtension", MultipartFile.class);
        method.setAccessible(true);

        MultipartFile nullName = new MockMultipartFile("file", null, "image/jpeg", new byte[0]);
        MultipartFile noDot = new MockMultipartFile("file", "filename", "image/jpeg", new byte[0]);
        MultipartFile withExt = new MockMultipartFile("file", "image.png", "image/png", new byte[0]);
        MultipartFile upperExt = new MockMultipartFile("file", "IMAGE.JPG", "image/jpeg", new byte[0]);

        assertEquals("", method.invoke(service, nullName));      // case: null filename
        assertEquals("", method.invoke(service, noDot));         // case: no dot
        assertEquals("png", method.invoke(service, withExt));    // case: lowercase
        assertEquals("jpg", method.invoke(service, upperExt));   // case: uppercase
    }

    @Test
    void GIVEN_validImage_WHEN_uploadImage_THEN_shouldSaveAndPersist() throws Exception {
        // Prepare
        MockMultipartFile mpf = new MockMultipartFile("test", "img.png",
                "image/png", "dummy-image-content".getBytes());
        MultiValueMap<String, MultipartFile> map = new LinkedMultiValueMap<>();
        map.put("TCODE1", List.of(mpf));

        when(testCodeRepository.findSectionCodeByTestCode("TCODE1")).thenReturn("SEC1");
        when(rlSpecimenImageDtlsRepository.getImagePathCheck()).thenReturn(10L);
        when(rlSpecimenImageDtlsRepository.getImageSeq()).thenReturn(20L);
        doReturn("/tmp/uploads").when(service).getUploadDirectory("FAC1", "SEC1");
        // WHEN
        service.uploadImage(map, "SP123", "FAC1", "USER1", "WS01");

        // THEN
        verify(rlSpecimenImageDtlsRepository).save(any());
    }


    @Test
    void GIVEN_invalidExtension_WHEN_uploadImage_THEN_shouldThrowBusinessException() {
        // GIVEN
        MockMultipartFile mpf = new MockMultipartFile("test", "img.exe",
                "application/octet-stream", new byte[]{0x1});
        MultiValueMap<String, MultipartFile> map = new LinkedMultiValueMap<>();
        map.put("TCODE1", List.of(mpf));

        // Stubs
        when(testCodeRepository.findSectionCodeByTestCode("TCODE1")).thenReturn("SEC1");
        doReturn("/tmp/uploads").when(service).getUploadDirectory("FAC", "SEC1");
        doReturn("exe").when(service).getFileExtension(mpf);
        doReturn(false).when(service).isAllowedFileType("exe");

        // WHEN + THEN
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.uploadImage(map, "SP", "FAC", "USER", "WS01"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), Integer.parseInt(ex.getErrorCode()));
        assertTrue(ex.getExceptionMessage().contains("Upload Only this format"));
    }


    @Test
    void GIVEN_emptyFilename_WHEN_uploadImage_THEN_shouldThrowBusinessException() {
        MockMultipartFile mpf = new MockMultipartFile("test", "", "image/png", new byte[]{1});
        MultiValueMap<String, MultipartFile> map = new LinkedMultiValueMap<>();
        map.put("TCODE1", List.of(mpf));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.uploadImage(map, "SP", "FAC", "USER", "WS01"));
        assertEquals(HttpStatus.NOT_FOUND.value(), Integer.parseInt(ex.getErrorCode()));
        assertTrue(ex.getExceptionMessage().contains("Upload an image for the selected test code"));
    }


    @Test
    void GIVEN_directoryCreationFails_WHEN_uploadImage_THEN_shouldThrowBusinessException() throws Exception {
        // GIVEN
        MockMultipartFile mpf = new MockMultipartFile("test", "img.png", "image/png", "data".getBytes());
        MultiValueMap<String, MultipartFile> map = new LinkedMultiValueMap<>();
        map.put("TCODE2", List.of(mpf));

        when(testCodeRepository.findSectionCodeByTestCode("TCODE2")).thenReturn("SEC2");
        when(rlSpecimenImageDtlsRepository.getImagePathCheck()).thenReturn(1L);
        when(rlSpecimenImageDtlsRepository.getImageSeq()).thenReturn(1L);
        doReturn("/mock/path").when(service).getUploadDirectory("FACX", "SEC2");

        // Build fake path & file
        Path mockPath = mock(Path.class);
        Path mockParentPath = mock(Path.class);
        File mockFile = mock(File.class);

        // Static mocking of Paths.get(...)
        try (MockedStatic<Paths> mockedPaths = mockStatic(Paths.class)) {
            mockedPaths.when(() -> Paths.get(anyString(), anyString())).thenReturn(mockPath);
            when(mockPath.getParent()).thenReturn(mockParentPath);
            when(mockParentPath.toFile()).thenReturn(mockFile);
            when(mockFile.mkdirs()).thenThrow(new RuntimeException("mkdir fails"));

            // WHEN + THEN
            BusinessException ex = assertThrows(BusinessException.class,
                    () -> service.uploadImage(map, "SP", "FACX", "USERX", "WS01"));
            assertTrue(ex.getExceptionMessage().contains("mkdir fails"));
        }
    }

    @Test
    void GIVEN_images_and_testCodes_WHEN_modifyEnabled_TRUE_THEN_allReturned() {
        // GIVEN
        String sp = "SP1", fac = "FAC1", pat = "PT1", section = "SEC1";
        boolean modify = true;

        List<Object[]> images = Arrays.asList(new Object[][]{{"T1", "img1"}});

        when(rlSpecimenImageDtlsRepository.getImageNamesForTestCodes(sp, fac, pat, section)).thenReturn(images);
        when(rlRequestHeaderRepository.findTestCodesAndStatusBySpecimenNoAndFacilityId(sp, fac, pat))
                .thenReturn(List.of(new GetTestCodeAndStatusDTO("T1", "R")));
        when(rlRequestHeaderRepository.findTestCodesBySpecimenNoAndFacilityIdWhenModifyKeyIsEnable(sp, fac, pat))
                .thenReturn(List.of("T1", "T2"));
        when(rlTestCodeRepository.findShortDescByTestCode("T1")).thenReturn("Desc1");
        when(rlTestCodeRepository.findShortDescByTestCode("T2")).thenReturn("Desc2");

        // WHEN
        List<TestCodeImageResponseDTO> result = service.getImages(sp, fac, pat, section, modify);

        // THEN
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getTestCode()).isEqualTo("T1");
        assertThat(result.get(0).getInterfaceFileIds()).contains("img1");
        assertThat(result.get(1).getTestCode()).isEqualTo("T2");
        assertThat(result.get(1).getInterfaceFileIds()).isEmpty();
    }


    @Test
    void GIVEN_rejectedTestCode_WHEN_modifyDisabled_THEN_imageExcluded() {
        String sp = "SP2", fac = "FAC2", pat = "PT2", section = "SEC2";
        boolean modify = false;

        when(rlSpecimenImageDtlsRepository.getImageNamesForTestCodes(sp, fac, pat, section))
                .thenReturn(List.of(new Object[]{"T1", "img1"}, new Object[]{"T2", "img2"}));
        when(rlRequestHeaderRepository.findTestCodesAndStatusBySpecimenNoAndFacilityId(sp, fac, pat))
                .thenReturn(List.of(
                        new GetTestCodeAndStatusDTO("T1", "R"),
                        new GetTestCodeAndStatusDTO("T2", "S")
                ));
        when(rlRequestHeaderRepository.findTestCodesBySpecimenNoAndFacilityId(sp, fac, pat))
                .thenReturn(List.of("T1", "T2", "T3"));
        when(rlTestCodeRepository.findShortDescByTestCode(anyString())).thenAnswer(inv -> "D-" + inv.getArgument(0));

        List<TestCodeImageResponseDTO> result = service.getImages(sp, fac, pat, section, modify);

        assertThat(result).hasSize(3);
        assertThat(result).anyMatch(dto -> dto.getTestCode().equals("T1") && dto.getInterfaceFileIds().isEmpty());
        assertThat(result).anyMatch(dto -> dto.getTestCode().equals("T2") && dto.getInterfaceFileIds().contains("img2"));
        assertThat(result).anyMatch(dto -> dto.getTestCode().equals("T3") && dto.getInterfaceFileIds().isEmpty());
    }

    @Test
    void GIVEN_emptyInputs_WHEN_getImages_THEN_returnEmpty() {
        when(rlSpecimenImageDtlsRepository.getImageNamesForTestCodes(any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(rlRequestHeaderRepository.findTestCodesAndStatusBySpecimenNoAndFacilityId(any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(rlRequestHeaderRepository.findTestCodesBySpecimenNoAndFacilityId(any(), any(), any()))
                .thenReturn(Collections.emptyList());

        List<TestCodeImageResponseDTO> result = service.getImages("s", "f", "p", "sec", false);

        assertThat(result).isEmpty();
    }

    @Test
    void GIVEN_nullImageValues_WHEN_getImages_THEN_handleGracefully() {
        when(rlSpecimenImageDtlsRepository.getImageNamesForTestCodes(any(), any(), any(), any()))
                .thenReturn(List.of(
                        new Object[]{null, "img1"},
                        new Object[]{"T1", null},
                        new Object[]{null, null}
                ));
        when(rlRequestHeaderRepository.findTestCodesAndStatusBySpecimenNoAndFacilityId(any(), any(), any()))
                .thenReturn(List.of(new GetTestCodeAndStatusDTO("T1", "S")));
        when(rlRequestHeaderRepository.findTestCodesBySpecimenNoAndFacilityId(any(), any(), any()))
                .thenReturn(List.of("T1"));
        when(rlTestCodeRepository.findShortDescByTestCode("T1")).thenReturn("Desc1");

        List<TestCodeImageResponseDTO> result = service.getImages("a", "b", "c", "d", false);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTestCode()).isEqualTo("T1");
    }

}