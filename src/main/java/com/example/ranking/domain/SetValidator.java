package com.example.ranking.domain;

public class SetValidator {

  public boolean isValidSet(int pointsA, int pointsB) {
    int winner = Math.max(pointsA, pointsB);
    int loser = Math.min(pointsA, pointsB);

    if (loser < 0) {
      return false;
    }
    if (winner == 11 && loser <= 9) {
      return true;
    }
    return winner > 11 && winner - loser == 2;
  }
}
