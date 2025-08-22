package com.result.controller;

import com.result.constant.Variables;
import com.result.dto.*;
import com.result.exception.ResourceNotFoundException;
import com.result.service.LevelOneReviewService;
import com.result.service.ValidationAndReflexTests;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.text.ParseException;

import javax.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/level-one-review")
//@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@Slf4j
@RequiredArgsConstructor
public class LevelOneReviewController {
	private final LevelOneReviewService levelOneReviewService;
}