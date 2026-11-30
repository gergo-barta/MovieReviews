package com.webapp.moviereviews.controller;

import com.webapp.moviereviews.dto.MovieRequest;
import com.webapp.moviereviews.dto.MovieResponse;
import com.webapp.moviereviews.dto.ReviewResponse;
import com.webapp.moviereviews.service.MovieService;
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
 * REST endpoints for managing movies under {@code /api/movies}.
 */
@RestController
@RequestMapping("/api/movies")
public class MovieController {

  private final MovieService movieService;
  private final ReviewService reviewService;

  /**
   * Creates the controller with the services it delegates to.
   *
   * @param movieService service handling movie operations
   * @param reviewService service handling review operations
   */
  public MovieController(MovieService movieService, ReviewService reviewService) {
    this.movieService = movieService;
    this.reviewService = reviewService;
  }

  /**
   * Lists movies, optionally only those with at least the given rating.
   *
   * @param minRating minimum rating to filter by, or {@code null} for all movies
   * @return the matching movies
   */
  @GetMapping
  public List<MovieResponse> list(@RequestParam(required = false) Double minRating) {
    return movieService.findAll(minRating);
  }

  /**
   * Returns a single movie.
   *
   * @param id the movie id
   * @return the movie
   */
  @GetMapping("/{id}")
  public MovieResponse get(@PathVariable Long id) {
    return movieService.findById(id);
  }

  /**
   * Lists all reviews of a movie.
   *
   * @param id the movie id
   * @return the reviews of the movie
   */
  @GetMapping("/{id}/reviews")
  public List<ReviewResponse> reviews(@PathVariable Long id) {
    return reviewService.findByMovie(id);
  }

  /**
   * Creates a new movie.
   *
   * @param request the movie data
   * @return the created movie
   */
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public MovieResponse create(@Valid @RequestBody MovieRequest request) {
    return movieService.create(request);
  }

  /**
   * Replaces the data of an existing movie.
   *
   * @param id the movie id
   * @param request the new movie data
   * @return the updated movie
   */
  @PutMapping("/{id}")
  public MovieResponse update(@PathVariable Long id, @Valid @RequestBody MovieRequest request) {
    return movieService.update(id, request);
  }

  /**
   * Deletes a movie together with its reviews.
   *
   * @param id the movie id
   */
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    movieService.delete(id);
  }
}
