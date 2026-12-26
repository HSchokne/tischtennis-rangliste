package com.example.ranking.domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SetValidatorTest {

  private final SetValidator validator = new SetValidator();

  @ParameterizedTest
  @CsvSource({"11, 0", "0, 11", "11, 9", "12, 10", "13, 11", "13, 15", "21, 23"})
  void acceptsValidSets(int pointsA, int pointsB) {
    assertTrue(validator.isValidSet(pointsA, pointsB));
  }

  @ParameterizedTest
  @CsvSource({"-3, 11", "10, 8", "11, 10", "-11, -11", "11, 11", "12, 9", "10, 13"})
  void rejectsInvalidSets(int pointsA, int pointsB) {
    assertFalse(validator.isValidSet(pointsA, pointsB));
  }
}
