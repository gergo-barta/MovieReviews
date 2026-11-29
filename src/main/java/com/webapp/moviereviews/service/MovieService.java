package com.webapp.moviereviews.service;

import com.webapp.moviereviews.dto.MovieRequest;
import com.webapp.moviereviews.dto.MovieResponse;
import com.webapp.moviereviews.exception.ResourceNotFoundException;
import com.webapp.moviereviews.entity.Movie;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.webapp.moviereviews.repo.MovieRepository;
import com.webapp.moviereviews.repo.ReviewRepository;
import org.springframework.web.server.ResponseStatusException;

import java.time.Year;
import java.util.List;

@Service
@Transactional
public class MovieService {

    private final MovieRepository movieRepository;
    private final ReviewRepository reviewRepository;

    public MovieService(MovieRepository movieRepository, ReviewRepository reviewRepository) {
        this.movieRepository = movieRepository;
        this.reviewRepository = reviewRepository;
    }

    public List<MovieResponse> findAll(Double minRating) {
        List<Movie> movies = minRating == null
                ? movieRepository.findAll()
                : movieRepository.findByRatingGreaterThanEqual(minRating);
        return movies.stream().map(MovieResponse::from).toList();
    }

    public MovieResponse findById(Long id) {
        return MovieResponse.from(getMovie(id));
    }

    public MovieResponse create(MovieRequest request) {
        return MovieResponse.from(movieRepository.save(apply(new Movie(), request)));
    }

    public MovieResponse update(Long id, MovieRequest request) {
        return MovieResponse.from(apply(getMovie(id), request));
    }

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
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Year cannot be in the future");
        }
        movie.setTitle(request.title());
        movie.setReleaseYear(request.releaseYear());
        movie.setRating(request.rating());
        movie.setActors(request.actors());
        return movie;
    }
}

