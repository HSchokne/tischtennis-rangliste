package com.example.ranking;

import com.example.ranking.domain.Player;
import com.example.ranking.repository.PlayerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RankingApiTest {

  private final MockMvc mockMvc;
  private final PlayerRepository playerRepository;

  @Autowired
  RankingApiTest(MockMvc mockMvc, PlayerRepository playerRepository) {
    this.mockMvc = mockMvc;
    this.playerRepository = playerRepository;
  }

  private void savePlayer(String name, int ratingChange) {
    Player player = new Player(name, Instant.now());
    player.changeRating(ratingChange);
    playerRepository.save(player);
  }

  @Test
  void listsPlayersByRatingThenName() throws Exception {
    savePlayer("Bob", 0);
    savePlayer("Carol", 16);
    savePlayer("Alice", 0);

    mockMvc
        .perform(get("/api/rankings"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(3))
        .andExpect(jsonPath("$[0].name").value("Carol"))
        .andExpect(jsonPath("$[1].name").value("Alice"))
        .andExpect(jsonPath("$[2].name").value("Bob"));
  }
}
