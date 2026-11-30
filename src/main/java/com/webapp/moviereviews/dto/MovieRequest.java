package com.webapp.moviereviews.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Incoming data for creating or updating a movie.
 *
 * @param title the movie title
 * @param releaseYear the year the movie was released
 * @param rating the rating between 0.0 and 10.0
 * @param actors the actors of the movie
 */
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
