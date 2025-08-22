package com.user.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * The type Business exception.
 */
@Getter
@RequiredArgsConstructor
public class BusinessException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  private final String errorCode;
  private final String exceptionMessage;

}