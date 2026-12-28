package com.example.ranking.service;

import com.example.ranking.domain.Player;
import com.example.ranking.dto.CreatePlayerRequest;
import com.example.ranking.dto.PlayerResponse;
import com.example.ranking.repository.PlayerRepository;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class PlayerService {

  private static final Sort BEST_FIRST = Sort.by("rating").descending().and(Sort.by("name"));

  private final PlayerRepository playerRepository;

  public PlayerService(PlayerRepository playerRepository) {
    this.playerRepository = playerRepository;
  }

  @Transactional
  public PlayerResponse create(CreatePlayerRequest request) {
    String name = request.name().strip();
    if (playerRepository.existsByName(name)) {
      throw new DuplicatePlayerNameException(name);
    }
    Player player = playerRepository.save(new Player(name, Instant.now()));
    return PlayerResponse.from(player);
  }

  @Transactional(readOnly = true)
  public PlayerResponse get(Long id) {
    return playerRepository
        .findById(id)
        .map(PlayerResponse::from)
        .orElseThrow(() -> new PlayerNotFoundException(id));
  }

  @Transactional(readOnly = true)
  public List<PlayerResponse> getRankings() {
    return playerRepository.findAll(BEST_FIRST).stream().map(PlayerResponse::from).toList();
  }
}
