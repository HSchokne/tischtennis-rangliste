package com.example.ranking.dto;

import com.example.ranking.domain.Match;
import com.example.ranking.domain.SetScore;

import java.time.Instant;
import java.util.List;

public record MatchResponse(
    Long id,
    Long playerAId,
    Long playerBId,
    Long winnerId,
    Instant playedAt,
    int ratingChangeA,
    int ratingChangeB,
    List<SetScore> sets) {

  public static MatchResponse from(Match match) {
    return new MatchResponse(
        match.getId(),
        match.getPlayerA().getId(),
        match.getPlayerB().getId(),
        match.getWinner().getId(),
        match.getPlayedAt(),
        match.getRatingChangeA(),
        -match.getRatingChangeA(),
        match.getSets().stream()
            .map(set -> new SetScore(set.getPointsA(), set.getPointsB()))
            .toList());
  }
}
