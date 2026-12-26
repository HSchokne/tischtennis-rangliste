package com.example.ranking.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "match_sets")
public class MatchSet {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "match_id")
  private Match match;

  @Column(nullable = false)
  private int setNumber;

  @Column(name = "points_a", nullable = false)
  private int pointsA;

  @Column(name = "points_b", nullable = false)
  private int pointsB;

  protected MatchSet() {}

  protected MatchSet(Match match, int setNumber, SetScore score) {
    this.match = match;
    this.setNumber = setNumber;
    this.pointsA = score.pointsA();
    this.pointsB = score.pointsB();
  }

  public Long getId() {
    return id;
  }

  public Match getMatch() {
    return match;
  }

  public int getSetNumber() {
    return setNumber;
  }

  public int getPointsA() {
    return pointsA;
  }

  public int getPointsB() {
    return pointsB;
  }
}
