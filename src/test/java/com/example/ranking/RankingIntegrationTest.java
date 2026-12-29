package com.example.ranking;

import com.example.ranking.repository.MatchRepository;
import com.example.ranking.repository.PlayerRepository;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
public class RankingIntegrationTest {

  private final MockMvc mockMvc;
  private final PlayerRepository playerRepository;
  private final MatchRepository matchRepository;

  @Autowired
  RankingIntegrationTest(
      MockMvc mockMvc, PlayerRepository playerRepository, MatchRepository matchRepository) {
    this.mockMvc = mockMvc;
    this.playerRepository = playerRepository;
    this.matchRepository = matchRepository;
  }

  @AfterEach
  void deleteData() {
    matchRepository.deleteAll();
    playerRepository.deleteAll();
  }

  private int createPlayer(String name) throws Exception {
    String response =
        mockMvc
            .perform(
                post("/api/players")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"name\": \"%s\"}".formatted(name)))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();
    return JsonPath.read(response, "$.id");
  }

  private void createMatch(int playerAId, int playerBId, String playedAt) throws Exception {
    String body =
        """
                {"playerAId": %s, "playerBId": %s, "playedAt": "%s",
                 "sets": [{"pointsA": 11, "pointsB": 5}, {"pointsA": 11, "pointsB": 9}, {"pointsA": 12, "pointsB": 10}]}
                """
            .formatted(playerAId, playerBId, playedAt);
    mockMvc
        .perform(post("/api/matches").contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isCreated());
  }

  @Test
  void updatesRankingAfterMatches() throws Exception {
    int aliceId = createPlayer("Alice");
    int bobId = createPlayer("Bob");
    createMatch(aliceId, bobId, "2026-12-22T18:00:00Z");
    createMatch(bobId, aliceId, "2026-12-20T18:00:00Z");

    mockMvc
        .perform(get("/api/rankings"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].rating").value(1001))
        .andExpect(jsonPath("$[0].name").value("Alice"))
        .andExpect(jsonPath("$[1].rating").value(999))
        .andExpect(jsonPath("$[1].name").value("Bob"));

    mockMvc
        .perform(get("/api/matches"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].sets.length()").value(3));
  }
}
