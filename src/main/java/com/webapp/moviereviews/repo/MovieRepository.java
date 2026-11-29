package com.webapp.moviereviews.repo;

import com.webapp.moviereviews.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findByRatingGreaterThanEqual(Double minRating);
}
