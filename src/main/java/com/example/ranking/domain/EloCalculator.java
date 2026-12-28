package com.example.ranking.domain;

public class EloCalculator {

  private static final int K_FACTOR = 32;

  public int ratingChangeA(int ratingA, int ratingB, boolean aWins) {

    int win = aWins ? 1 : 0;

    double expectedScoreA = 1 / (1 + Math.pow(10, ((ratingB - ratingA) / 400.0)));

    return Math.toIntExact(Math.round(K_FACTOR * (win - expectedScoreA)));
  }
}
