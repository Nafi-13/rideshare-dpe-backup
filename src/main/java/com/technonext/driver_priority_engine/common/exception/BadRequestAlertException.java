package com.technonext.driver_priority_engine.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class BadRequestAlertException extends RuntimeException {
  private final String errorKey;
  private final String entityName;
  private final HttpStatus status;

  public BadRequestAlertException(String message, String entityName, String errorKey) {
    super(message);
    this.entityName = entityName;
    this.errorKey = errorKey;
    this.status = HttpStatus.BAD_REQUEST;
  }

  public BadRequestAlertException(String message, String entityName, String errorKey, HttpStatus status) {
    super(message);
    this.entityName = entityName;
    this.errorKey = errorKey;
    this.status = status;
  }
}