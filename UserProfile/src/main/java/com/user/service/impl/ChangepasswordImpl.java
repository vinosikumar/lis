package com.user.service.impl;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.Types;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.user.config.PasswordEncryptionAndDecryption;
import com.user.constant.Variables;
import com.user.dto.ChangePasswordRequestDto;
import com.user.model.ApplUser;
import com.user.repository.ApplUserRepository;
import com.user.repository.FunctionControlRepository;
import com.user.service.ChangepasswordService;
import com.user.service.KeycloakService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service implementation for handling the change of user passwords.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChangepasswordImpl implements ChangepasswordService {

	@Value("${decrypt.key}")
	private String encryptionKey;

	private final ApplUserRepository applUserRepository;
	private final KeycloakService keycloakService;
	private final FunctionControlRepository functionControlRepository;
	private final JdbcTemplate jdbcTemplate;

	/**
	 * Changes the password of a user based on the provided
	 * {@link ChangePasswordRequestDto}.
	 *
	 * @param requestDto The {@link ChangePasswordRequestDto} containing user
	 *                   details and passwords.
	 * @param token      The authorization token for updating the password in
	 *                   Keycloak.
	 * @return A message indicating the success or failure of the password change
	 *         process.
	 */
	@Override
	public ResponseEntity<Map<String, String>> changePassword(ChangePasswordRequestDto requestDto, String token) {
		String userId = requestDto.getUserId().toUpperCase();
		log.info("Starting password change process for user: {}", userId);

		Map<String, String> response = new HashMap<>();

		if (requestDto.getOldPassword() == null || requestDto.getOldPassword().trim().isEmpty()) {
			response.put("message", "Old password cannot be blank.");
			return ResponseEntity.badRequest().body(response);
		}

		if (requestDto.getNewPassword() == null || requestDto.getReEnterNewPassword() == null) {
			response.put("message", "New password or re-enter password cannot be blank.");
			return ResponseEntity.badRequest().body(response);
		}

		if (!requestDto.getNewPassword().equals(requestDto.getReEnterNewPassword())) {
			response.put("message", "New password and re-entered password do not match.");
			return ResponseEntity.badRequest().body(response);
		}

		List<Object[]> obj = functionControlRepository.getSmSiteParam();
		Object[] objArr = obj.get(0);

		Integer passMinLength = Integer.parseInt(objArr[3].toString());
		if (requestDto.getNewPassword().length() < passMinLength) {
			response.put("message", "Password should be of minimum " + passMinLength + " characters long.");
			return ResponseEntity.badRequest().body(response);
		}

		Integer passMaxLength = Integer.parseInt(objArr[4].toString());
		if (requestDto.getNewPassword().length() > passMaxLength) {
			response.put("message", "Password should be of maximum " + passMaxLength + " characters.");
			return ResponseEntity.badRequest().body(response);
		}

		var specialCharPassFlag = objArr[0].toString();
		var allowedSpecialChars = objArr[1].toString();

		String specialCharFlag = checkSpecialCharExists(requestDto.getNewPassword(), specialCharPassFlag,
				allowedSpecialChars);
		if (Variables.N.equalsIgnoreCase(specialCharFlag)) {
			response.put("message", "Password should start with Alphabet and followed either by numeric values or "
					+ allowedSpecialChars);
			return ResponseEntity.badRequest().body(response);
		} else if (Variables.S.equalsIgnoreCase(specialCharFlag)) {
			response.put("message", "Allowed special characters are " + allowedSpecialChars);
			return ResponseEntity.badRequest().body(response);
		}

		if (!Character.isLetter(requestDto.getNewPassword().charAt(0))) {
			response.put("message", "Password should start with an alphabet");
			return ResponseEntity.badRequest().body(response);
		}

		var casePassYn = objArr[2].toString();
		var codeRes = casePassYn.equalsIgnoreCase(Variables.Y)
				? passwordValidCheck(userId, requestDto.getReEnterNewPassword())
				: passwordValidCheck(userId, requestDto.getReEnterNewPassword().toUpperCase());

		if (Variables.SM2402.equals(codeRes)) {
			response.put("message", "This password cannot be reused now");
			return ResponseEntity.badRequest().body(response);
		}

		log.info("Retrieving user details for user: {}", userId);
		ApplUser user = applUserRepository.findById(userId).orElse(null);
		if (user == null) {
			response.put("message", "User not found.");
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
		}

		log.info("Validating old password for user: {}", userId);
		String currentPassword = PasswordEncryptionAndDecryption.decrypt(user.getUserPassword(), encryptionKey);
		String oldPassword = requestDto.getOldPassword().toUpperCase();
		if (!oldPassword.equals(currentPassword)) {
			response.put("message", "Old password is incorrect.");
			return ResponseEntity.badRequest().body(response);
		}

		log.info("Encrypting and updating new password for user: {}", userId);
		String encryptedNewPassword = casePassYn.equalsIgnoreCase(Variables.N)
				? PasswordEncryptionAndDecryption.encrypt(requestDto.getReEnterNewPassword().toUpperCase())
				: PasswordEncryptionAndDecryption.encrypt(requestDto.getReEnterNewPassword());

		user.setUserPassword(encryptedNewPassword);
		user.setFirstLogin(Variables.N);
		user.setModifiedDate(new Date(System.currentTimeMillis()));

		try {
			applUserRepository.save(user);
				String alterUserSql = "ALTER USER " + userId + " IDENTIFIED BY \"" + requestDto.getReEnterNewPassword() + "\"";
				jdbcTemplate.execute(alterUserSql);
				log.info("Executed ALTER USER for {}", userId);
		} catch (Exception ex) {
			log.error("Failed to update user password for user: {}", userId, ex);
			response.put("message", "Failed to change password.");
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}

		log.info("Password changed successfully for user: {}", userId);
		response.put("message", "Password changed successfully.");
		return ResponseEntity.ok(response);
	}

	// --- Helper Methods ---

	public String checkSpecialCharExists(String newPassword, String specialCharPassFlag,
			String allowedSpecialCharsParam) {
		// Default specialCharPassFlag to Variables.N if it is null (simulating NVL in
		// Oracle)
		if (specialCharPassFlag == null) {
			specialCharPassFlag = Variables.N;
		}

		// Initialize the flag to Variables.N.
		String foundSpecialCharFlag = Variables.N;

		// Define the hard-coded special characters set.
		Set<Character> hardcodedSpecialChars = new HashSet<>(Arrays.asList('!', '@', '#', '%', '&', '(', ')', '{', '}',
				':', ';', '"', '\'', '<', '>', '/', '+', '=', '|', '.'));

		if (Variables.Y.equalsIgnoreCase(specialCharPassFlag)) {
			String allowedSpecialChars = allowedSpecialCharsParam;

			// Loop over each character in the allowed special characters.
			for (int i = 0; i < allowedSpecialChars.length(); i++) {
				var currentAllowedSpecialChar = allowedSpecialChars.charAt(i);
				// If the new password contains the allowed special character, update flag to
				// Variables.Y.
				if (newPassword.indexOf(currentAllowedSpecialChar) >= 0) {
					foundSpecialCharFlag = Variables.Y;
				}
			}

			// If flag remains Variables.N, then check each character in the new password
			// for numeric digits.
			if (Variables.N.equals(foundSpecialCharFlag)) {
				for (int i = 0; i < newPassword.length(); i++) {
					char ch = newPassword.charAt(i);
					if (Character.isDigit(ch)) {
						foundSpecialCharFlag = Variables.Y;
						break;
					}
				}
			}

			// Check the new password against the hard-coded special character list.
			for (int i = 0; i < newPassword.length(); i++) {
				char ch = newPassword.charAt(i);
				if (hardcodedSpecialChars.contains(ch)) {
					foundSpecialCharFlag = Variables.S;
					break;
				}
			}
		} else {
			// When specialCharPassFlag is not "Y".
			for (int i = 0; i < newPassword.length(); i++) {
				char ch = newPassword.charAt(i);
				if (hardcodedSpecialChars.contains(ch)) {
					foundSpecialCharFlag = Variables.S;
					break;
				}
			}
			// If the result is not "S", default flag to Variables.Y.
			if (!Variables.S.equalsIgnoreCase(foundSpecialCharFlag)) {
				foundSpecialCharFlag = Variables.Y;
			}
		}

		return foundSpecialCharFlag;
	}

	public String passwordValidCheck(String userId, String password) {
		return jdbcTemplate.execute((Connection connection) -> {
			// Prepare the call to the stored function.
			try (CallableStatement callableStatement = connection
					.prepareCall("{ ? = call SM_validate_user.pass_valid_check(?,?) }")) {
				callableStatement.registerOutParameter(1, Types.VARCHAR);
				callableStatement.setString(2, userId);
				callableStatement.setString(3, password);
				callableStatement.execute();
				return callableStatement.getString(1);
			}
		});
	}

}
