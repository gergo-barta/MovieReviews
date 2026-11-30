package com.webapp.moviereviews.controller;

import com.webapp.moviereviews.dto.ReviewRequest;
import com.webapp.moviereviews.dto.ReviewResponse;
import com.webapp.moviereviews.service.ReviewService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for managing reviews under {@code /api/reviews}.
 */
@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

  private final ReviewService reviewService;

  /**
   * Creates the controller with the service it delegates to.
   *
   * @param reviewService service handling review operations
   */
  public ReviewController(ReviewService reviewService) {
    this.reviewService = reviewService;
  }

  /**
   * Lists reviews, optionally only those of the given movie.
   *
   * @param movieId movie id to filter by, or {@code null} for all reviews
   * @return the matching reviews
   */
  @GetMapping
  public List<ReviewResponse> list(@RequestParam(required = false) Long movieId) {
    return reviewService.findAll(movieId);
  }

  /**
   * Returns a single review.
   *
   * @param id the review id
   * @return the review
   */
  @GetMapping("/{id}")
  public ReviewResponse get(@PathVariable Long id) {
    return reviewService.findById(id);
  }

  /**
   * Creates a new review.
   *
   * @param request the review data
   * @return the created review
   */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public ReviewResponse create(@Valid @RequestBody ReviewRequest request) {
    return reviewService.create(request);
  }

  /**
   * Replaces the data of an existing review.
   *
   * @param id the review id
   * @param request the new review data
   * @return the updated review
   */
  @PutMapping("/{id}")
  public ReviewResponse update(@PathVariable Long id, @Valid @RequestBody ReviewRequest request) {
    return reviewService.update(id, request);
  }

  /**
   * Deletes a review.
   *
   * @param id the review id
   */
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    reviewService.delete(id);
  }
}
