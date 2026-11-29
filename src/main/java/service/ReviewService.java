package service;

import dto.ReviewRequest;
import dto.ReviewResponse;
import exception.ResourceNotFoundException;
import entity.Review;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repo.ReviewRepository;
import java.util.List;

@Service
@Transactional
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final MovieService movieService;

    public ReviewService(ReviewRepository reviewRepository, MovieService movieService) {
        this.reviewRepository = reviewRepository;
        this.movieService = movieService;
    }

    public List<ReviewResponse> findAll() {
        return reviewRepository.findAll().stream().map(ReviewResponse::from).toList();
    }

    public List<ReviewResponse> findByMovie(Long movieId) {
        movieService.getMovie(movieId);
        return reviewRepository.findByMovieId(movieId).stream().map(ReviewResponse::from).toList();
    }

    public ReviewResponse findById(Long id) {
        return ReviewResponse.from(getReview(id));
    }

    public ReviewResponse create(ReviewRequest request) {
        return ReviewResponse.from(reviewRepository.save(apply(new Review(), request)));
    }

    public ReviewResponse update(Long id, ReviewRequest request) {
        return ReviewResponse.from(apply(getReview(id), request));
    }

    public void delete(Long id) {
        reviewRepository.delete(getReview(id));
    }

    private Review getReview(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review " + id + " not found"));
    }

    private Review apply(Review review, ReviewRequest request) {
        review.setMovie(movieService.getMovie(request.movieId()));
        review.setAuthorName(request.authorName());
        review.setText(request.text());
        return review;
    }

}
