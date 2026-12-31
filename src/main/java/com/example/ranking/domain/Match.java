package com.example.ranking.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

@Entity
@Table(name = "matches")
public class Match {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "player_a_id")
  private Player playerA;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "player_b_id")
  private Player playerB;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "winner_id")
  private Player winner;

  @Column(nullable = false)
  private Instant playedAt;

  @Column(name = "rating_change_a", nullable = false)
  private int ratingChangeA;

  @OneToMany(mappedBy = "match", cascade = CascadeType.ALL)
  @OrderBy("setNumber")
  private List<MatchSet> sets = new ArrayList<>();

  protected Match() {}

  public Match(Player playerA, Player playerB, Player winner, Instant playedAt) {
    this.playerA = playerA;
    this.playerB = playerB;
    this.winner = winner;
    this.playedAt = playedAt;
  }

  public void addSet(SetScore score) {
    sets.add(new MatchSet(this, sets.size() + 1, score));
  }

  public void setRatingChangeA(int ratingChangeA) {
    this.ratingChangeA = ratingChangeA;
  }

  public List<MatchSet> getSets() {
    return List.copyOf(sets);
  }

  public Long getId() {
    return id;
  }

  public Player getPlayerA() {
    return playerA;
  }

  public Player getPlayerB() {
    return playerB;
  }

  public Player getWinner() {
    return winner;
  }

  public Instant getPlayedAt() {
    return playedAt;
  }

  public int getRatingChangeA() {
    return ratingChangeA;
  }
}
