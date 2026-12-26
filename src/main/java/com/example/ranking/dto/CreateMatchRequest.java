package com.example.ranking.dto;

import com.example.ranking.domain.SetScore;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.Instant;
import java.util.List;

public record CreateMatchRequest(
        @NotNull Long playerAId,
        @NotNull Long playerBId,
        @NotNull @PastOrPresent Instant playedAt,
        @NotEmpty List<@NotNull SetScore> sets
        ) {}
