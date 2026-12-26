package com.example.ranking.controller;

import com.example.ranking.dto.CreatePlayerRequest;
import com.example.ranking.dto.PlayerResponse;
import com.example.ranking.service.PlayerService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/players")
public class PlayerController {

  private final PlayerService playerService;

  public PlayerController(PlayerService playerService) {
    this.playerService = playerService;
  }

  @PostMapping
  public ResponseEntity<PlayerResponse> create(@Valid @RequestBody CreatePlayerRequest request) {
    PlayerResponse player = playerService.create(request);
    return ResponseEntity.created(URI.create("/api/players/" + player.id())).body(player);
  }
}
