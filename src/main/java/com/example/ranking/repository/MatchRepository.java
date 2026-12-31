package com.example.ranking.repository;

import com.example.ranking.domain.Match;
import com.example.ranking.domain.Player;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MatchRepository extends JpaRepository<Match, Long> {

  List<Match> findByPlayerAOrPlayerB(Player playerA, Player playerB, Sort sort);

  List<Match> findByPlayedAtAfter(Instant playedAt, Sort sort);

  List<Match> findByPlayerAAndPlayerBOrPlayerAAndPlayerB(
      Player playerA1, Player playerB1, Player playerA2, Player playerB2);
}
