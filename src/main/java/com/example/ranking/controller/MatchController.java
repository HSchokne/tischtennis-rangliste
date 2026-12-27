package com.example.ranking.controller;

import com.example.ranking.dto.CreateMatchRequest;
import com.example.ranking.dto.MatchResponse;
import com.example.ranking.service.MatchService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

  private final MatchService matchService;

  public MatchController(MatchService matchService) {
    this.matchService = matchService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public MatchResponse create(@Valid @RequestBody CreateMatchRequest request) {
    return matchService.create(request);
  }

  @GetMapping
  public List<MatchResponse> list(@RequestParam(required = false) Long playerId) {
    return matchService.list(playerId);
  }
}
