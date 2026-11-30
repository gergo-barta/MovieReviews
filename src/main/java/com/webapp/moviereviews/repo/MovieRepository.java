package com.webapp.moviereviews.repo;

import com.webapp.moviereviews.entity.Movie;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Data access for {@link Movie} entities.
 */
public interface MovieRepository extends JpaRepository<Movie, Long> {

  /**
   * Finds movies whose rating is at least the given value.
   *
   * @param minRating the minimum rating
   * @return the matching movies
   */
  List<Movie> findByRatingGreaterThanEqual(Double minRating);
}
