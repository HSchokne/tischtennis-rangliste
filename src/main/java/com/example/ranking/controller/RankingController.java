package com.example.ranking.controller;

import com.example.ranking.dto.PlayerResponse;
import com.example.ranking.service.PlayerService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
