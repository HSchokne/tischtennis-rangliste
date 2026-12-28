package com.example.ranking.controller;

import com.example.ranking.dto.PlayerResponse;
import com.example.ranking.service.PlayerService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rankings")
public class RankingController {

  private final PlayerService playerService;

  public RankingController(PlayerService playerService) {
    this.playerService = playerService;
  }

  @GetMapping
  public List<PlayerResponse> list() {
    return playerService.getRankings();
  }
}
