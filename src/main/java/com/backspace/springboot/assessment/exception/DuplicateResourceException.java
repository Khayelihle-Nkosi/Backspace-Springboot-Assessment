package com.backspace.springboot.assessment.exception;

public class DuplicateResourceException extends RuntimeException {
  public DuplicateResourceException() { super(); }
  public DuplicateResourceException(String message) { super(message); }
}
