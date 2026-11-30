package com.webapp.moviereviews.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Incoming data for creating or updating a review.
 *
 * @param movieId the id of the reviewed movie
 * @param authorName the name of the review's author
 * @param text the review text, at most 600 characters
 */
public record ReviewRequest(
    @NotNull
    Long movieId,
    @NotBlank
    String authorName,
    @NotBlank
    @Size(max = 600)
    String text) {
}
