package com.example.ranking.service;

import java.util.List;
import com.example.ranking.domain.EloCalculator;
import com.example.ranking.domain.Match;
import com.example.ranking.domain.Player;
import com.example.ranking.domain.SetScore;
import com.example.ranking.domain.SetValidator;
import com.example.ranking.dto.CreateMatchRequest;
import com.example.ranking.dto.HeadToHeadResponse;
import com.example.ranking.dto.MatchResponse;
import com.example.ranking.repository.MatchRepository;
import com.example.ranking.repository.PlayerRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MatchService {

  private static final Sort OLDEST_FIRST = Sort.by("playedAt", "id");
  private static final Sort NEWEST_FIRST = Sort.by("playedAt", "id").descending();

  private final MatchRepository matchRepository;
  private final PlayerRepository playerRepository;
  private final SetValidator setValidator = new SetValidator();
  private final EloCalculator eloCalculator = new EloCalculator();

  public MatchService(MatchRepository matchRepository, PlayerRepository playerRepository) {
    this.matchRepository = matchRepository;
    this.playerRepository = playerRepository;
  }

  @Transactional
  public MatchResponse create(CreateMatchRequest request) {
    if (request.playerAId().equals(request.playerBId())) {
      throw new InvalidMatchException("A player cannot play against themselves");
    }
    if (!setValidator.isValidMatch(request.sets())) {
      throw new InvalidMatchException("Set scores do not form a valid match");
    }

    Player playerA = findPlayer(request.playerAId());
    Player playerB = findPlayer(request.playerBId());
    Player winner = findWinner(playerA, playerB, request.sets());

    Match match = new Match(playerA, playerB, winner, request.playedAt());
    request.sets().forEach(match::addSet);

    matchRepository.save(match);

    List<Match> laterMatches =
        matchRepository.findByPlayedAtAfter(match.getPlayedAt(), OLDEST_FIRST);
    laterMatches.forEach(this::undoRatingChange);
    applyRatingChange(match);
    laterMatches.forEach(this::applyRatingChange);

    return MatchResponse.from(match);
  }

  private void undoRatingChange(Match match) {
    match.getPlayerA().changeRating(-match.getRatingChangeA());
    match.getPlayerB().changeRating(match.getRatingChangeA());
  }

  private void applyRatingChange(Match match) {
    Player playerA = match.getPlayerA();
    Player playerB = match.getPlayerB();
    boolean aWins = match.getWinner().getId().equals(playerA.getId());
    int ratingChangeA =
        eloCalculator.ratingChangeA(playerA.getRating(), playerB.getRating(), aWins);
    match.setRatingChangeA(ratingChangeA);
    playerA.changeRating(ratingChangeA);
    playerB.changeRating(-ratingChangeA);
  }

  private Player findPlayer(Long id) {
    return playerRepository.findById(id).orElseThrow(() -> new PlayerNotFoundException(id));
  }

  private Player findWinner(Player playerA, Player playerB, List<SetScore> sets) {
    if (sets.getLast().pointsA() > sets.getLast().pointsB()) {
      return playerA;
    } else {
      return playerB;
    }
  }

  @Transactional(readOnly = true)
  public List<MatchResponse> list(Long playerId) {
    List<Match> matches;
    if (playerId == null) {
      matches = matchRepository.findAll(NEWEST_FIRST);
    } else {
      Player player = findPlayer(playerId);
      matches = matchRepository.findByPlayerAOrPlayerB(player, player, NEWEST_FIRST);
    }
    return matches.stream().map(MatchResponse::from).toList();
  }

  @Transactional(readOnly = true)
  public HeadToHeadResponse headToHead(Long playerId, Long opponentId) {
    Player player = findPlayer(playerId);
    Player opponent = findPlayer(opponentId);
    List<Match> matches =
        matchRepository.findByPlayerAAndPlayerBOrPlayerAAndPlayerB(
            player, opponent, opponent, player);
    long wins =
        matches.stream().filter(match -> match.getWinner().getId().equals(playerId)).count();
    return new HeadToHeadResponse(playerId, opponentId, wins, matches.size() - wins);
  }
}
