package com.example.ranking;

import com.example.ranking.domain.Match;
import com.example.ranking.domain.Player;
import com.example.ranking.domain.SetScore;
import com.example.ranking.repository.MatchRepository;
import com.example.ranking.repository.PlayerRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class MatchRepositoryTest {

  private final MatchRepository matchRepository;
  private final PlayerRepository playerRepository;
  private final EntityManager entityManager;

  @Autowired
  MatchRepositoryTest(
      MatchRepository matchRepository,
      PlayerRepository playerRepository,
      EntityManager entityManager) {
    this.matchRepository = matchRepository;
    this.playerRepository = playerRepository;
    this.entityManager = entityManager;
  }

  @Test
  void savesMatchesWithSets() {
    Player alice = playerRepository.save(new Player("Alice", Instant.now()));
    Player bob = playerRepository.save(new Player("Bob", Instant.now()));
    Match match = new Match(alice, bob, alice, Instant.now());
    match.addSet(new SetScore(11, 5));
    match.addSet(new SetScore(11, 2));
    match.addSet(new SetScore(12, 10));

    matchRepository.save(match);
    entityManager.flush();
    entityManager.clear();

    Match loaded = matchRepository.findById(match.getId()).orElseThrow();

    assertEquals("Alice", loaded.getWinner().getName());
    assertEquals(3, loaded.getSets().getLast().getSetNumber());
    assertEquals(12, loaded.getSets().get(2).getPointsA());
  }
}
