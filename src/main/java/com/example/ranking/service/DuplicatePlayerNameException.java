package com.example.ranking.service;

public class DuplicatePlayerNameException extends RuntimeException {

  public DuplicatePlayerNameException(String name) {
    super("Player name already exists: " + name);
  }
}
