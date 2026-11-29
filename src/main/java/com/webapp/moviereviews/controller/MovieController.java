package com.webapp.moviereviews.controller;

import com.webapp.moviereviews.dto.MovieRequest;
import com.webapp.moviereviews.dto.MovieResponse;
import com.webapp.moviereviews.dto.ReviewResponse;
import com.webapp.moviereviews.service.MovieService;
import com.webapp.moviereviews.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieService movieService;
    private final ReviewService reviewService;

    public MovieController(MovieService movieService, ReviewService reviewService) {
        this.movieService = movieService;
        this.reviewService = reviewService;
    }

    @GetMapping
    public List<MovieResponse> list(@RequestParam(required = false) Double minRating) {
        return movieService.findAll(minRating);
    }

    @GetMapping("/{id}")
    public MovieResponse get(@PathVariable Long id){
        return movieService.findById(id);
    }

    @GetMapping("/{id}/reviews")
    public List<ReviewResponse> reviews(@PathVariable Long id){
        return reviewService.findByMovie(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovieResponse create(@Valid @RequestBody MovieRequest request){
        return movieService.create(request);
    }

    @PutMapping("/{id}")
    public MovieResponse update(@PathVariable Long id, @Valid @RequestBody MovieRequest request){
        return  movieService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id){
        movieService.delete(id);
    }
}
