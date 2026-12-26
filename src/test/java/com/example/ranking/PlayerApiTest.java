package com.example.ranking;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PlayerApiTest {

  private final MockMvc mockMvc;

  @Autowired
  PlayerApiTest(MockMvc mockMvc) {
    this.mockMvc = mockMvc;
  }

  @Test
  void createsPlayerWithInitialRating() throws Exception {
    createPlayer("Alice")
        .andExpect(status().isCreated())
        .andExpect(header().exists("Location"))
        .andExpect(jsonPath("$.name").value("Alice"))
        .andExpect(jsonPath("$.rating").value(1000));
  }

  private ResultActions createPlayer(String name) throws Exception {
    return mockMvc.perform(
        post("/api/players")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"%s\"}".formatted(name)));
  }

  @Test
  void rejectsBlankName() throws Exception {
    createPlayer(" ").andExpect(status().isBadRequest());
  }

  @Test
  void rejectsDuplicateName() throws Exception {
    createPlayer("Alice").andExpect(status().isCreated());
    createPlayer("Alice").andExpect(status().isConflict());
  }

  @Test
  void returnsPlayerById() throws Exception {
    String location = createPlayer("Alice").andReturn().getResponse().getHeader("Location");

    mockMvc
        .perform(get(location))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Alice"));
  }

  @Test
  void returnsNotFoundForUnknownPlayer() throws Exception {
    mockMvc.perform(get("/api/players/99999")).andExpect(status().isNotFound());
  }
}
