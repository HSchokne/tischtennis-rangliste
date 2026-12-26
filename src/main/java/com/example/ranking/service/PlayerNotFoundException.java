package com.example.ranking.service;

public class PlayerNotFoundException extends RuntimeException {
  public PlayerNotFoundException(Long id) {
    super("Player not found: " + id);
  }
}
