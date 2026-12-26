package com.example.ranking.dto;

import com.example.ranking.domain.Player;

import java.time.Instant;

public record PlayerResponse(Long id, String name, int rating, Instant createdAt) {

  public static PlayerResponse from(Player player) {
    return new PlayerResponse(
        player.getId(), player.getName(), player.getRating(), player.getCreatedAt());
  }
}
