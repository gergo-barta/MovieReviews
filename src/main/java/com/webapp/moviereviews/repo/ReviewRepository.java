package com.webapp.moviereviews.repo;

import com.webapp.moviereviews.entity.Review;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Data access for {@link Review} entities.
 */
public interface ReviewRepository extends JpaRepository<Review, Long> {

  /**
   * Finds all reviews of a movie.
   *
   * @param movieId the movie id
   * @return the reviews of the movie
   */
  List<Review> findByMovieId(Long movieId);

  /**
   * Deletes all reviews of a movie.
   *
   * @param movieId the movie id
   */
  void deleteByMovieId(Long movieId);
}
