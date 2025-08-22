package com.registration.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  private final String errorCode;
  private final String exceptionMessage;

  public BusinessException(String errorCode, String exceptionMessage) {
    this.errorCode = errorCode;
    this.exceptionMessage = exceptionMessage;
  }

}