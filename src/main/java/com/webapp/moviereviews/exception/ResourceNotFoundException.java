package com.webapp.moviereviews.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a requested resource does not exist; results in HTTP 404.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

  /**
   * Creates the exception with a description of the missing resource.
   *
   * @param message description of the missing resource
   */
  public ResourceNotFoundException(String message) {
    super(message);
  }
}
