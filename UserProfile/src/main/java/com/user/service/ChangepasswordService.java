package com.user.service;

import java.util.Map;

import org.springframework.http.ResponseEntity;

import com.user.dto.ChangePasswordRequestDto;

public interface ChangepasswordService {

	public ResponseEntity<Map<String, String>> changePassword(ChangePasswordRequestDto requestDto, String token);
}
