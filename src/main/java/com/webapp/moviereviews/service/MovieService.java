package com.webapp.moviereviews.service;

import com.webapp.moviereviews.dto.MovieRequest;
import com.webapp.moviereviews.dto.MovieResponse;
import com.webapp.moviereviews.entity.Movie;
import com.webapp.moviereviews.exception.ResourceNotFoundException;
import com.webapp.moviereviews.repo.MovieRepository;
import com.webapp.moviereviews.repo.ReviewRepository;
import java.time.Year;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Business logic for movies.
 */
@Service
@Transactional
public class MovieService {

  private final MovieRepository movieRepository;
  private final ReviewRepository reviewRepository;

  /**
   * Creates the service with the repositories it uses.
   *
   * @param movieRepository repository for movies
   * @param reviewRepository repository for reviews
   */
  public MovieService(MovieRepository movieRepository, ReviewRepository reviewRepository) {
    this.movieRepository = movieRepository;
    this.reviewRepository = reviewRepository;
  }

  /**
   * Returns all movies, or only those rated at least {@code minRating}.
   *
   * @param minRating minimum rating to filter by, or {@code null} for all movies
   * @return the matching movies
   */
  public List<MovieResponse> findAll(Double minRating) {
    List<Movie> movies = minRating == null
        ? movieRepository.findAll()
        : movieRepository.findByRatingGreaterThanEqual(minRating);
    return movies.stream().map(MovieResponse::from).toList();
  }

  /**
   * Returns a single movie.
   *
   * @param id the movie id
   * @return the movie
   * @throws ResourceNotFoundException if no movie has the given id
   */
  public MovieResponse findById(Long id) {
    return MovieResponse.from(getMovie(id));
  }

  /**
   * Creates a new movie.
   *
   * @param request the movie data
   * @return the created movie
   */
  public MovieResponse create(MovieRequest request) {
    return MovieResponse.from(movieRepository.save(apply(new Movie(), request)));
  }

  /**
   * Replaces the data of an existing movie.
   *
   * @param id the movie id
   * @param request the new movie data
   * @return the updated movie
   * @throws ResourceNotFoundException if no movie has the given id
   */
  public MovieResponse update(Long id, MovieRequest request) {
    return MovieResponse.from(apply(getMovie(id), request));
  }

  /**
   * Deletes a movie together with its reviews.
   *
   * @param id the movie id
   * @throws ResourceNotFoundException if no movie has the given id
   */
  public void delete(Long id) {
    Movie movie = getMovie(id);
    reviewRepository.deleteByMovieId(id);
    movieRepository.delete(movie);
  }

  Movie getMovie(Long id) {
    return movieRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Movie " + id + " not found"));
  }

  private static Movie apply(Movie movie, MovieRequest request) {
    if (request.releaseYear() > Year.now().getValue()) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Year cannot be in the future");
    }
    movie.setTitle(request.title());
    movie.setReleaseYear(request.releaseYear());
    movie.setRating(request.rating());
    movie.setActors(request.actors());
    return movie;
  }
}
