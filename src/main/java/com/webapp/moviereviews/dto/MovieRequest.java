package com.webapp.moviereviews.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record MovieRequest(
        @NotBlank
        String title,
        @NotNull
        Integer releaseYear,
        @NotNull
        @DecimalMin("0.0")
        @DecimalMax("10.0")
        Double rating,
        @NotNull
        List<String> actors) {
}
