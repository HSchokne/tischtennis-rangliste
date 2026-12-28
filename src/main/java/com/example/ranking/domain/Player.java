package com.example.ranking.domain;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "players")
public class Player {

  private static final int INITIAL_RATING = 1000;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 200)
  private String name;

  @Column(nullable = false)
  private int rating;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  protected Player() {}

  public Player(String name, Instant createdAt) {
    this.name = name;
    this.createdAt = createdAt;
    this.rating = INITIAL_RATING;
  }

  public void changeRating(int change) {
    rating += change;
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public int getRating() {
    return rating;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
