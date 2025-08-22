package com.result.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.io.Serializable;

/**
 * The type Business exception.
 */
@Getter
@RequiredArgsConstructor
public class BusinessException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  private final String errorCode;
  private final String exceptionMessage;

  public BusinessException(String exceptionMessage) {
    super(exceptionMessage);
    this.errorCode = "UNKNOWN";
    this.exceptionMessage = exceptionMessage;
  }

}