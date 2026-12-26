package com.example.ranking.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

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

  @Test
  void acceptsMatchWonInThreeSets() {
    List<SetScore> sets = List.of(new SetScore(11, 5), new SetScore(11, 9), new SetScore(11, 4));

    assertTrue(validator.isValidMatch(sets));
  }

  @Test
  void acceptsMatchWonInFiveSets() {
    List<SetScore> sets =
        List.of(
            new SetScore(13, 15),
            new SetScore(5, 11),
            new SetScore(11, 1),
            new SetScore(11, 8),
            new SetScore(11, 7));

    assertTrue(validator.isValidMatch(sets));
  }

  @Test
  void acceptsMatchWonByB() {
    List<SetScore> sets =
        List.of(
            new SetScore(5, 11), new SetScore(11, 9), new SetScore(7, 11), new SetScore(11, 13));

    assertTrue(validator.isValidMatch(sets));
  }

  @Test
  void rejectsMatchTwoSets() {
    List<SetScore> sets = List.of(new SetScore(11, 5), new SetScore(11, 9));

    assertFalse(validator.isValidMatch(sets));
  }

  @Test
  void rejectsEmptyMatch() {
    List<SetScore> sets = List.of();

    assertFalse(validator.isValidMatch(sets));
  }

  @Test
  void rejectsMatchFourSetsWon() {
    List<SetScore> sets =
        List.of(new SetScore(11, 5), new SetScore(11, 9), new SetScore(11, 1), new SetScore(11, 7));

    assertFalse(validator.isValidMatch(sets));
  }

  @Test
  void rejectsMatchNoWinner() {
    List<SetScore> sets =
        List.of(
            new SetScore(11, 5), new SetScore(11, 9), new SetScore(11, 13), new SetScore(5, 11));

    assertFalse(validator.isValidMatch(sets));
  }

  @Test
  void rejectsMatchInvalidSet() {
    List<SetScore> sets =
        List.of(
            new SetScore(11, 5), new SetScore(11, 9), new SetScore(11, 11), new SetScore(11, 2));

    assertFalse(validator.isValidMatch(sets));
  }

  @Test
  void rejectsMatchSetPlayedAfterWin() {
    List<SetScore> sets =
        List.of(new SetScore(11, 5), new SetScore(11, 9), new SetScore(11, 1), new SetScore(5, 11));

    assertFalse(validator.isValidMatch(sets));
  }
}
