package com.example.ranking.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class EloCalculatorTest {

  private final EloCalculator eloCalculator = new EloCalculator();

  @ParameterizedTest
  @CsvSource({
    "1000, 1000, true, 16",
    "1200, 1000, true, 8",
    "1200, 1000, false, -24",
    "1000, 1200, true, 24"
  })
  void calculatesRatingChange(int ratingA, int ratingB, boolean aWins, int changeA) {
    assertEquals(changeA, eloCalculator.ratingChangeA(ratingA, ratingB, aWins));
  }
}
