package com.webapp.moviereviews.repo;

import com.webapp.moviereviews.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByMovieId(Long movieId);

    void deleteByMovieId(Long movieId);
}
