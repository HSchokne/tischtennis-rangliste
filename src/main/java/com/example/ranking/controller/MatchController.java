package com.example.ranking.controller;

import com.example.ranking.dto.CreateMatchRequest;
import com.example.ranking.dto.MatchResponse;
import com.example.ranking.service.MatchService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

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
