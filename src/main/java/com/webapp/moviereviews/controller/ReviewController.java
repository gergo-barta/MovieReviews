package com.webapp.moviereviews.controller;

import com.webapp.moviereviews.dto.ReviewRequest;
import com.webapp.moviereviews.dto.ReviewResponse;
import com.webapp.moviereviews.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public List<ReviewResponse> list(@RequestParam(required = false) Long movieId){
        return reviewService.findAll(movieId);
    }

    @GetMapping("/{id}")
    public ReviewResponse get(@PathVariable Long id){
        return reviewService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse create(@Valid @RequestBody ReviewRequest request){
        return reviewService.create(request);
    }

    @PutMapping("/{id}")
    public ReviewResponse update(@PathVariable Long id, @Valid @RequestBody ReviewRequest request){
        return reviewService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id){
        reviewService.delete(id);
    }
}
