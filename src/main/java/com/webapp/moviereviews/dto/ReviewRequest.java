package com.webapp.moviereviews.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewRequest(
        @NotNull
        Long movieId,
        @NotBlank
        String authorName,
        @NotBlank
        @Size(max = 600)
        String text) {
}
