package com.webapp.moviereviews.dto;

import com.webapp.moviereviews.entity.Movie;
import java.util.List;

/**
 * Movie data returned by the API.
 *
 * @param id the movie id
 * @param title the movie title
 * @param releaseYear the year the movie was released
 * @param rating the rating between 0.0 and 10.0
 * @param actors the actors of the movie
 */
public record MovieResponse(
    Long id, String title, Integer releaseYear, Double rating, List<String> actors) {

  /**
   * Converts a movie entity to its API representation.
   *
   * @param movie the movie entity
   * @return the response for the movie
   */
  public static MovieResponse from(Movie movie) {
    return new MovieResponse(movie.getId(), movie.getTitle(), movie.getReleaseYear(),
        movie.getRating(), List.copyOf(movie.getActors()));
  }
}
