package com.user.service;

import com.user.dto.ChangePasswordRequestDto;
import com.user.model.ApplUser;
import com.user.repository.ApplUserRepository;
import com.user.repository.FunctionControlRepository;
import com.user.service.impl.ChangepasswordImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

class ChangepasswordServiceImplTest {

    @Mock private ApplUserRepository applUserRepository;
    @Mock private KeycloakService keycloakService;
    @Mock private FunctionControlRepository functionControlRepository;
    @Mock private JdbcTemplate jdbcTemplate;
    @Mock private Connection mockConnection;
    @Mock private CallableStatement mockCallableStatement;

    @InjectMocks
    private ChangepasswordImpl changepassword;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void changePasswordSuccess(){
        String token = "token";
        List<Object[]> dummyData = new ArrayList<>();
        dummyData.add(new Object[] {"Y", "!@#$%", "Y", 8, 16});
        ReflectionTestUtils.setField(changepassword, "encryptionKey", "7aa:qER[PP=00a0+");
        ChangePasswordRequestDto dummyDto = new ChangePasswordRequestDto();
        dummyDto.setUserId("user123");
        dummyDto.setOldPassword("H\u07FB\\");
        dummyDto.setNewPassword("NewPass456");
        dummyDto.setReEnterNewPassword("NewPass456");
        when(functionControlRepository.getSmSiteParam()).thenReturn(dummyData);
        ApplUser applUser = new ApplUser();
        applUser.setUserPassword("456456456");
        when(applUserRepository.findById(any())).thenReturn(Optional.of(applUser));
        ResponseEntity<Map<String, String>> mapResponseEntity = changepassword.changePassword(dummyDto, token);
        Map<String, String> responseEntityBody = mapResponseEntity.getBody();
        assertNotNull(responseEntityBody);
        assertEquals("Password changed successfully.", responseEntityBody.get("message"));
    }

    @Test
    void changePasswordFailureWhenOldPasswordIsNull(){
        String token = "token";
        ChangePasswordRequestDto dummyDto = new ChangePasswordRequestDto();
        dummyDto.setUserId("user123");
        dummyDto.setNewPassword("NewPass456");
        dummyDto.setReEnterNewPassword("NewPass456");
        ResponseEntity<Map<String, String>> mapResponseEntity = changepassword.changePassword(dummyDto, token);
        Map<String, String> responseEntityBody = mapResponseEntity.getBody();
        assertNotNull(responseEntityBody);
        assertEquals("Old password cannot be blank.", responseEntityBody.get("message"));
    }

    @Test
    void changePasswordFailureWhenNewPasswordIsNull(){
        String token = "token";
        ChangePasswordRequestDto dummyDto = new ChangePasswordRequestDto();
        dummyDto.setUserId("user123");
        dummyDto.setOldPassword("oldPass");
        dummyDto.setReEnterNewPassword("NewPass456");
        ResponseEntity<Map<String, String>> mapResponseEntity = changepassword.changePassword(dummyDto, token);
        Map<String, String> responseEntityBody = mapResponseEntity.getBody();
        assertNotNull(responseEntityBody);
        assertEquals("New password or re-enter password cannot be blank.", responseEntityBody.get("message"));
    }

    @Test
    void changePasswordFailureWhenNewPasswordIsNotEqualToReEnterPassword(){
        String token = "token";
        ChangePasswordRequestDto dummyDto = new ChangePasswordRequestDto();
        dummyDto.setUserId("user123");
        dummyDto.setOldPassword("oldPass");
        dummyDto.setNewPassword("NewPass456");
        dummyDto.setReEnterNewPassword("NewPass");
        ResponseEntity<Map<String, String>> mapResponseEntity = changepassword.changePassword(dummyDto, token);
        Map<String, String> responseEntityBody = mapResponseEntity.getBody();
        assertNotNull(responseEntityBody);
        assertEquals("New password and re-entered password do not match.", responseEntityBody.get("message"));
    }

    @Test
    void changePasswordFailureWhenPasswordInMinimumLength(){
        String token = "token";
        List<Object[]> dummyData = new ArrayList<>();
        dummyData.add(new Object[] {"Y", "!@#$%", "Y", 8, 16});
        ReflectionTestUtils.setField(changepassword, "encryptionKey", "7aa:qER[PP=00a0+");
        ChangePasswordRequestDto dummyDto = new ChangePasswordRequestDto();
        dummyDto.setUserId("user123");
        dummyDto.setOldPassword("H\u07FB\\");
        dummyDto.setNewPassword("NewPass");
        dummyDto.setReEnterNewPassword("NewPass");
        when(functionControlRepository.getSmSiteParam()).thenReturn(dummyData);
        ApplUser applUser = new ApplUser();
        applUser.setUserPassword("456456456");
        when(applUserRepository.findById(any())).thenReturn(Optional.of(applUser));
        ResponseEntity<Map<String, String>> mapResponseEntity = changepassword.changePassword(dummyDto, token);
        Map<String, String> responseEntityBody = mapResponseEntity.getBody();
        assertNotNull(responseEntityBody);
        assertEquals("Password should be of minimum " + Integer.parseInt(dummyData.get(0)[3].toString()) + " characters long.", responseEntityBody.get("message"));
    }

    @Test
    void changePasswordFailureWhenPasswordInMaximumLength(){
        String token = "token";
        List<Object[]> dummyData = new ArrayList<>();
        dummyData.add(new Object[] {"Y", "!@#$%", "Y", 8, 16});
        ReflectionTestUtils.setField(changepassword, "encryptionKey", "7aa:qER[PP=00a0+");
        ChangePasswordRequestDto dummyDto = new ChangePasswordRequestDto();
        dummyDto.setUserId("user123");
        dummyDto.setOldPassword("H\u07FB\\");
        dummyDto.setNewPassword("NewPass456NewPass456NewPass456");
        dummyDto.setReEnterNewPassword("NewPass456NewPass456NewPass456");
        when(functionControlRepository.getSmSiteParam()).thenReturn(dummyData);
        ApplUser applUser = new ApplUser();
        applUser.setUserPassword("456456456");
        when(applUserRepository.findById(any())).thenReturn(Optional.of(applUser));
        ResponseEntity<Map<String, String>> mapResponseEntity = changepassword.changePassword(dummyDto, token);
        Map<String, String> responseEntityBody = mapResponseEntity.getBody();
        assertNotNull(responseEntityBody);
        assertEquals("Password should be of maximum " + Integer.parseInt(dummyData.get(0)[4].toString()) + " characters.", responseEntityBody.get("message"));
    }

    @Test
    void changePasswordFailureWhenSpecialCharacterFlagIsEqualToN(){
        String token = "token";
        List<Object[]> dummyData = new ArrayList<>();
        dummyData.add(new Object[] {"Y", "!@#$%", "Y", 8, 16});
        ReflectionTestUtils.setField(changepassword, "encryptionKey", "7aa:qER[PP=00a0+");
        ChangePasswordRequestDto dummyDto = new ChangePasswordRequestDto();
        dummyDto.setUserId("user123");
        dummyDto.setOldPassword("H\u07FB\\");
        dummyDto.setNewPassword("NewPassPass");
        dummyDto.setReEnterNewPassword("NewPassPass");
        when(functionControlRepository.getSmSiteParam()).thenReturn(dummyData);
        ApplUser applUser = new ApplUser();
        applUser.setUserPassword("456456456");
        when(applUserRepository.findById(any())).thenReturn(Optional.of(applUser));
        ResponseEntity<Map<String, String>> mapResponseEntity = changepassword.changePassword(dummyDto, token);
        Map<String, String> responseEntityBody = mapResponseEntity.getBody();
        assertNotNull(responseEntityBody);
        assertEquals("Password should start with Alphabet and followed either by numeric values or " + dummyData.get(0)[1].toString(), responseEntityBody.get("message"));
    }

    @Test
    void changePasswordFailureWhenSpecialCharacterFlagIsEqualToS(){
        String token = "token";
        List<Object[]> dummyData = new ArrayList<>();
        dummyData.add(new Object[] {"Y", "!@#$%", "Y", 8, 16});
        ReflectionTestUtils.setField(changepassword, "encryptionKey", "7aa:qER[PP=00a0+");
        ChangePasswordRequestDto dummyDto = new ChangePasswordRequestDto();
        dummyDto.setUserId("user123");
        dummyDto.setOldPassword("H\u07FB\\");
        dummyDto.setNewPassword("NewPass@@456");
        dummyDto.setReEnterNewPassword("NewPass@@456");
        when(functionControlRepository.getSmSiteParam()).thenReturn(dummyData);
        ApplUser applUser = new ApplUser();
        applUser.setUserPassword("456456456");
        when(applUserRepository.findById(any())).thenReturn(Optional.of(applUser));
        ResponseEntity<Map<String, String>> mapResponseEntity = changepassword.changePassword(dummyDto, token);
        Map<String, String> responseEntityBody = mapResponseEntity.getBody();
        assertNotNull(responseEntityBody);
        assertEquals("Allowed special characters are " + dummyData.get(0)[1].toString(), responseEntityBody.get("message"));
    }

    @Test
    void changePasswordFailureWhenPasswordIsNotStartWIthAlphabet(){
        String token = "token";
        List<Object[]> dummyData = new ArrayList<>();
        dummyData.add(new Object[] {"Y", "!@#$%", "Y", 8, 16});
        ReflectionTestUtils.setField(changepassword, "encryptionKey", "7aa:qER[PP=00a0+");
        ChangePasswordRequestDto dummyDto = new ChangePasswordRequestDto();
        dummyDto.setUserId("user123");
        dummyDto.setOldPassword("H\u07FB\\");
        dummyDto.setNewPassword("12NewPass456");
        dummyDto.setReEnterNewPassword("12NewPass456");
        when(functionControlRepository.getSmSiteParam()).thenReturn(dummyData);
        ApplUser applUser = new ApplUser();
        applUser.setUserPassword("456456456");
        when(applUserRepository.findById(any())).thenReturn(Optional.of(applUser));
        ResponseEntity<Map<String, String>> mapResponseEntity = changepassword.changePassword(dummyDto, token);
        Map<String, String> responseEntityBody = mapResponseEntity.getBody();
        assertNotNull(responseEntityBody);
        assertEquals("Password should start with an alphabet", responseEntityBody.get("message"));
    }

    @Test
    void changePasswordFailureWhenErrorCodeIsSM2402() throws SQLException {
        String token = "token";
        String expectedCode = "SM2402";
        List<Object[]> dummyData = new ArrayList<>();
        dummyData.add(new Object[] {"Y", "!@#$%", "Y", 8, 16});
        ReflectionTestUtils.setField(changepassword, "encryptionKey", "7aa:qER[PP=00a0+");
        ChangePasswordRequestDto dummyDto = new ChangePasswordRequestDto();
        dummyDto.setUserId("user123");
        dummyDto.setOldPassword("H\u07FB\\");
        dummyDto.setNewPassword("NewPass456");
        dummyDto.setReEnterNewPassword("NewPass456");
        when(functionControlRepository.getSmSiteParam()).thenReturn(dummyData);
        ApplUser applUser = new ApplUser();
        applUser.setUserPassword("456456456");
        when(applUserRepository.findById(any())).thenReturn(Optional.of(applUser));
        when(mockConnection.prepareCall("{ ? = call SM_validate_user.pass_valid_check(?,?) }")).thenReturn(mockCallableStatement);
        doNothing().when(mockCallableStatement).registerOutParameter(1, Types.VARCHAR);
        doNothing().when(mockCallableStatement).setString(2, dummyDto.getUserId());
        doNothing().when(mockCallableStatement).setString(3, dummyDto.getNewPassword());
        when(mockCallableStatement.getString(1)).thenReturn(expectedCode);
        when(jdbcTemplate.execute(any(ConnectionCallback.class)))
                .thenAnswer(invocation -> {
                    ConnectionCallback<String> callback = invocation.getArgument(0);
                    return callback.doInConnection(mockConnection);
                });
        ResponseEntity<Map<String, String>> mapResponseEntity = changepassword.changePassword(dummyDto, token);
        Map<String, String> responseEntityBody = mapResponseEntity.getBody();
        assertEquals("This password cannot be reused now", responseEntityBody.get("message"));
    }

    @Test
    void changePasswordFailureWhenUserIsNotFound(){
        String token = "token";
        List<Object[]> dummyData = new ArrayList<>();
        dummyData.add(new Object[] {"Y", "!@#$%", "Y", 8, 16});
        ReflectionTestUtils.setField(changepassword, "encryptionKey", "7aa:qER[PP=00a0+");
        ChangePasswordRequestDto dummyDto = new ChangePasswordRequestDto();
        dummyDto.setUserId("user123");
        dummyDto.setOldPassword("H\u07FB\\");
        dummyDto.setNewPassword("NewPass456");
        dummyDto.setReEnterNewPassword("NewPass456");
        when(functionControlRepository.getSmSiteParam()).thenReturn(dummyData);
        ApplUser applUser = new ApplUser();
        applUser.setUserPassword("456456456");
        when(applUserRepository.findById(any())).thenReturn(Optional.empty());
        ResponseEntity<Map<String, String>> mapResponseEntity = changepassword.changePassword(dummyDto, token);
        Map<String, String> responseEntityBody = mapResponseEntity.getBody();
        assertNotNull(responseEntityBody);
        assertEquals("User not found.", responseEntityBody.get("message"));
    }

    @Test
    void changePasswordFailureWhenOldPasswordIsIncorrect(){
        String token = "token";
        List<Object[]> dummyData = new ArrayList<>();
        dummyData.add(new Object[] {"Y", "!@#$%", "Y", 8, 16});
        ReflectionTestUtils.setField(changepassword, "encryptionKey", "7aa:qER[PP=00a0+");
        ChangePasswordRequestDto dummyDto = new ChangePasswordRequestDto();
        dummyDto.setUserId("user123");
        dummyDto.setOldPassword("OldPass456");
        dummyDto.setNewPassword("NewPass456");
        dummyDto.setReEnterNewPassword("NewPass456");
        when(functionControlRepository.getSmSiteParam()).thenReturn(dummyData);
        ApplUser applUser = new ApplUser();
        applUser.setUserPassword("456456456");
        when(applUserRepository.findById(any())).thenReturn(Optional.of(applUser));
        ResponseEntity<Map<String, String>> mapResponseEntity = changepassword.changePassword(dummyDto, token);
        Map<String, String> responseEntityBody = mapResponseEntity.getBody();
        assertNotNull(responseEntityBody);
        assertEquals("Old password is incorrect.", responseEntityBody.get("message"));
    }

}
