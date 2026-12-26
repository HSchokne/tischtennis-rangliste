package com.example.ranking;

import com.example.ranking.domain.Player;
import com.example.ranking.repository.PlayerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MatchApiTest {

  private static final String PLAYED_AT = "2026-12-20T18:00:00Z";
  private static final String PLAYED_AT_FUTURE = "3026-12-20T18:00:00Z";
  private static final String VALID_SETS =
      """
            [{"pointsA": 11, "pointsB": 5}, {"pointsA": 11, "pointsB": 9}, {"pointsA": 12, "pointsB": 10}]
            """;
  private static final String INVALID_SETS =
      """
                  [{"pointsA": 11, "pointsB": 5}, {"pointsA": 13, "pointsB": 9}, {"pointsA": 12, "pointsB": 10}]
                  """;

  private final MockMvc mockMvc;
  private final PlayerRepository playerRepository;
  private Long aliceId;
  private Long bobId;

  @Autowired
  MatchApiTest(MockMvc mockMvc, PlayerRepository playerRepository) {
    this.mockMvc = mockMvc;
    this.playerRepository = playerRepository;
  }

  @BeforeEach
  void createPlayers() {
    aliceId = playerRepository.save(new Player("Alice", Instant.now())).getId();
    bobId = playerRepository.save(new Player("Bob", Instant.now())).getId();
  }

  @Test
  void createsMatchAndDeterminesWinner() throws Exception {
    createMatch(aliceId, bobId, PLAYED_AT, VALID_SETS)
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.winnerId").value(aliceId))
        .andExpect(jsonPath("$.sets.length()").value(3));
  }

  private ResultActions createMatch(Long playerAId, Long playerBId, String playedAt, String sets)
      throws Exception {
    String body =
        """
                {"playerAId": %s, "playerBId": %s, "playedAt": "%s", "sets": %s}
                """
            .formatted(playerAId, playerBId, playedAt, sets);
    return mockMvc.perform(
        post("/api/matches").contentType(MediaType.APPLICATION_JSON).content(body));
  }

  @Test
  void rejectsInvalidSets() throws Exception {
    createMatch(aliceId, bobId, PLAYED_AT, INVALID_SETS).andExpect(status().isBadRequest());
  }

  @Test
  void rejectsPlayerPlaysHimself() throws Exception {
    createMatch(aliceId, aliceId, PLAYED_AT, VALID_SETS).andExpect(status().isBadRequest());
  }

  @Test
  void rejectsUnknownOpponent() throws Exception {
    createMatch(aliceId, 99999L, PLAYED_AT, VALID_SETS)
        .andExpect(status().isNotFound());
  }

  @Test
  void rejectsFutureDate() throws Exception {
    createMatch(aliceId, bobId, PLAYED_AT_FUTURE, VALID_SETS).andExpect(status().isBadRequest());
  }
}
