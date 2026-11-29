package com.webapp.moviereviews.dto;

import com.webapp.moviereviews.entity.Review;

public record ReviewResponse(Long reviewId, Long movieId, String authorName, String text) {

    public static ReviewResponse from(Review review){
        return new ReviewResponse(review.getReviewId(), review.getMovie().getId(), review.getAuthorName(),
                review.getText());
    }
}
