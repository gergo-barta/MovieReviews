package com.webapp.moviereviews.service;

import com.webapp.moviereviews.dto.ReviewRequest;
import com.webapp.moviereviews.dto.ReviewResponse;
import com.webapp.moviereviews.exception.ResourceNotFoundException;
import com.webapp.moviereviews.entity.Review;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.webapp.moviereviews.repo.ReviewRepository;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final MovieService movieService;

    public ReviewService(ReviewRepository reviewRepository, MovieService movieService) {
        this.reviewRepository = reviewRepository;
        this.movieService = movieService;
    }

    public List<ReviewResponse> findAll(Long movieId) {
        List<Review> reviews = movieId == null
                ? reviewRepository.findAll()
                : reviewRepository.findByMovieId(movieId);
        return reviews.stream().map(ReviewResponse::from).toList();
    }

    public List<ReviewResponse> findByMovie(Long movieId) {
        movieService.getMovie(movieId);
        return reviewRepository.findByMovieId(movieId).stream().map(ReviewResponse::from).toList();
    }

    public ReviewResponse findById(Long id) {
        return ReviewResponse.from(getReview(id));
    }

    public ReviewResponse create(ReviewRequest request) {
        return ReviewResponse.from(reviewRepository.save(apply(new Review(), request)));
    }

    public ReviewResponse update(Long id, ReviewRequest request) {
        Review review = getReview(id);
        if (!review.getMovie().getId().equals(request.movieId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "A review cannot be moved to another movie");
        }
        return ReviewResponse.from(apply(review, request));
    }

    public void delete(Long id) {
        reviewRepository.delete(getReview(id));
    }

    private Review getReview(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review " + id + " not found"));
    }

    private Review apply(Review review, ReviewRequest request) {
        review.setMovie(movieService.getMovie(request.movieId()));
        review.setAuthorName(request.authorName());
        review.setText(request.text());
        return review;
    }

}
