package com.example.ranking.service;

public class InvalidMatchException extends RuntimeException {

  public InvalidMatchException(String message) {
    super("Invalid Match: " + message);
  }
}
