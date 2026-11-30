package com.webapp.moviereviews.dto;

import com.webapp.moviereviews.entity.Review;

/**
 * Review data returned by the API.
 *
 * @param reviewId the review id
 * @param movieId the id of the reviewed movie
 * @param authorName the name of the review's author
 * @param text the review text
 */
public record ReviewResponse(Long reviewId, Long movieId, String authorName, String text) {

  /**
   * Converts a review entity to its API representation.
   *
   * @param review the review entity
   * @return the response for the review
   */
  public static ReviewResponse from(Review review) {
    return new ReviewResponse(review.getReviewId(), review.getMovie().getId(),
        review.getAuthorName(), review.getText());
  }
}
