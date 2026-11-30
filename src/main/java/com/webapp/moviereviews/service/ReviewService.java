package com.webapp.moviereviews.service;

import com.webapp.moviereviews.dto.ReviewRequest;
import com.webapp.moviereviews.dto.ReviewResponse;
import com.webapp.moviereviews.entity.Review;
import com.webapp.moviereviews.exception.ResourceNotFoundException;
import com.webapp.moviereviews.repo.ReviewRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Business logic for reviews.
 */
@Service
@Transactional
public class ReviewService {

  private final ReviewRepository reviewRepository;
  private final MovieService movieService;

  /**
   * Creates the service with its dependencies.
   *
   * @param reviewRepository repository for reviews
   * @param movieService service used to look up the reviewed movies
   */
  public ReviewService(ReviewRepository reviewRepository, MovieService movieService) {
    this.reviewRepository = reviewRepository;
    this.movieService = movieService;
  }

  /**
   * Returns all reviews, or only those of the given movie.
   *
   * @param movieId movie id to filter by, or {@code null} for all reviews
   * @return the matching reviews
   */
  public List<ReviewResponse> findAll(Long movieId) {
    List<Review> reviews = movieId == null
        ? reviewRepository.findAll()
        : reviewRepository.findByMovieId(movieId);
    return reviews.stream().map(ReviewResponse::from).toList();
  }

  /**
   * Returns all reviews of a movie.
   *
   * @param movieId the movie id
   * @return the reviews of the movie
   * @throws ResourceNotFoundException if no movie has the given id
   */
  public List<ReviewResponse> findByMovie(Long movieId) {
    movieService.getMovie(movieId);
    return reviewRepository.findByMovieId(movieId).stream().map(ReviewResponse::from).toList();
  }

  /**
   * Returns a single review.
   *
   * @param id the review id
   * @return the review
   * @throws ResourceNotFoundException if no review has the given id
   */
  public ReviewResponse findById(Long id) {
    return ReviewResponse.from(getReview(id));
  }

  /**
   * Creates a new review.
   *
   * @param request the review data
   * @return the created review
   * @throws ResourceNotFoundException if the reviewed movie does not exist
   */
  public ReviewResponse create(ReviewRequest request) {
    return ReviewResponse.from(reviewRepository.save(apply(new Review(), request)));
  }

  /**
   * Replaces the data of an existing review; the review must stay on the same movie.
   *
   * @param id the review id
   * @param request the new review data
   * @return the updated review
   * @throws ResourceNotFoundException if no review has the given id
   * @throws ResponseStatusException with 400 if the request names a different movie
   */
  public ReviewResponse update(Long id, ReviewRequest request) {
    Review review = getReview(id);
    if (!review.getMovie().getId().equals(request.movieId())) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "A review cannot be moved to another movie");
    }
    return ReviewResponse.from(apply(review, request));
  }

  /**
   * Deletes a review.
   *
   * @param id the review id
   * @throws ResourceNotFoundException if no review has the given id
   */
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
