package com.example.ranking.domain;

import java.util.List;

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

  public boolean isValidMatch(List<SetScore> sets) {
    int setsWonA = 0, setsWonB = 0;

    for (SetScore curSet : sets) {
      if (setsWonA == 3 || setsWonB == 3) {
        return false;
      }
      if (!isValidSet(curSet.pointsA(), curSet.pointsB())) {
        return false;
      }
      if (curSet.pointsA() > curSet.pointsB()) {
        setsWonA++;
      } else {
        setsWonB++;
      }
    }
    return setsWonA == 3 || setsWonB == 3;
  }
}
