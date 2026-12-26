package com.example.ranking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreatePlayerRequest(@NotBlank @Size(max = 200) String name) {}
