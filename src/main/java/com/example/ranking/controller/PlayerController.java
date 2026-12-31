package com.example.ranking.controller;

import com.example.ranking.dto.CreatePlayerRequest;
import com.example.ranking.dto.HeadToHeadResponse;
import com.example.ranking.dto.PlayerResponse;
import com.example.ranking.service.MatchService;
import com.example.ranking.service.PlayerService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/players")
public class PlayerController {

  private final PlayerService playerService;
  private final MatchService matchService;

  public PlayerController(PlayerService playerService, MatchService matchService) {
    this.playerService = playerService;
    this.matchService = matchService;
  }

  @PostMapping
  public ResponseEntity<PlayerResponse> create(@Valid @RequestBody CreatePlayerRequest request) {
    PlayerResponse player = playerService.create(request);
    return ResponseEntity.created(URI.create("/api/players/" + player.id())).body(player);
  }

  @GetMapping("/{id}")
  public PlayerResponse get(@PathVariable Long id) {
    return playerService.get(id);
  }

  @GetMapping("/{id}/head-to-head/{opponentId}")
  public HeadToHeadResponse getHeadToHead(@PathVariable Long id, @PathVariable Long opponentId) {
    return matchService.headToHead(id, opponentId);
  }
}
