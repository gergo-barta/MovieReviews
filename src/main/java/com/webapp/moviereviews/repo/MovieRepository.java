package com.webapp.moviereviews.repo;

import com.webapp.moviereviews.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovieRepository extends JpaRepository<Movie, Long> {
}
