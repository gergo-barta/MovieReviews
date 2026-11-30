package com.webapp.moviereviews.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.webapp.moviereviews.dto.ReviewRequest;
import com.webapp.moviereviews.dto.ReviewResponse;
import com.webapp.moviereviews.entity.Movie;
import com.webapp.moviereviews.entity.Review;
import com.webapp.moviereviews.exception.ResourceNotFoundException;
import com.webapp.moviereviews.repo.ReviewRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

  @Mock
  private ReviewRepository reviewRepository;

  @Mock
  private MovieService movieService;

  private ReviewService reviewService;

  @BeforeEach
  void setUp() {
    reviewService = new ReviewService(reviewRepository, movieService);
  }

  @Test
  void findAllWithoutMovieIdReturnsEveryReview() {
    Movie movie = movie(1L);
    when(reviewRepository.findAll())
        .thenReturn(List.of(review(10L, movie, "First"), review(11L, movie, "Second")));

    List<ReviewResponse> result = reviewService.findAll(null);

    assertThat(result).extracting(ReviewResponse::reviewId).containsExactly(10L, 11L);
    verify(reviewRepository, never()).findByMovieId(any());
  }

  @Test
  void findAllWithMovieIdUsesFilteredQuery() {
    when(reviewRepository.findByMovieId(1L))
        .thenReturn(List.of(review(10L, movie(1L), "Only review")));

    List<ReviewResponse> result = reviewService.findAll(1L);

    assertThat(result).extracting(ReviewResponse::text).containsExactly("Only review");
    verify(reviewRepository, never()).findAll();
  }

  @Test
  void findByMovieChecksMovieExistsAndReturnsItsReviews() {
    Movie movie = movie(1L);
    when(movieService.getMovie(1L)).thenReturn(movie);
    when(reviewRepository.findByMovieId(1L)).thenReturn(List.of(review(10L, movie, "Nice")));

    List<ReviewResponse> result = reviewService.findByMovie(1L);

    assertThat(result).extracting(ReviewResponse::movieId).containsExactly(1L);
  }

  @Test
  void findByMovieThrowsWhenMovieIsMissing() {
    when(movieService.getMovie(99L)).thenThrow(new ResourceNotFoundException("Movie 99 not found"));

    assertThatThrownBy(() -> reviewService.findByMovie(99L))
        .isInstanceOf(ResourceNotFoundException.class);
    verify(reviewRepository, never()).findByMovieId(any());
  }

  @Test
  void findByIdReturnsReview() {
    when(reviewRepository.findById(10L))
        .thenReturn(Optional.of(review(10L, movie(1L), "Great movie!")));

    ReviewResponse result = reviewService.findById(10L);

    assertThat(result).isEqualTo(new ReviewResponse(10L, 1L, "Alice", "Great movie!"));
  }

  @Test
  void findByIdThrowsWhenReviewIsMissing() {
    when(reviewRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> reviewService.findById(99L))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("Review 99 not found");
  }

  @Test
  void createAttachesMovieAndSaves() {
    when(movieService.getMovie(1L)).thenReturn(movie(1L));
    when(reviewRepository.save(any(Review.class))).thenAnswer(invocation -> {
      Review saved = invocation.getArgument(0);
      saved.setReviewId(20L);
      return saved;
    });

    ReviewResponse result = reviewService.create(new ReviewRequest(1L, "Alice", "Great movie!"));

    assertThat(result).isEqualTo(new ReviewResponse(20L, 1L, "Alice", "Great movie!"));
  }

  @Test
  void createThrowsWhenMovieIsMissing() {
    when(movieService.getMovie(99L)).thenThrow(new ResourceNotFoundException("Movie 99 not found"));

    assertThatThrownBy(() -> reviewService.create(new ReviewRequest(99L, "Alice", "Text")))
        .isInstanceOf(ResourceNotFoundException.class);
    verify(reviewRepository, never()).save(any());
  }

  @Test
  void updateChangesTextOfReviewOnSameMovie() {
    Movie movie = movie(1L);
    Review existing = review(10L, movie, "Old text");
    when(reviewRepository.findById(10L)).thenReturn(Optional.of(existing));
    when(movieService.getMovie(1L)).thenReturn(movie);

    ReviewResponse result = reviewService.update(10L, new ReviewRequest(1L, "Bob", "New text"));

    assertThat(result).isEqualTo(new ReviewResponse(10L, 1L, "Bob", "New text"));
    assertThat(existing.getText()).isEqualTo("New text");
  }

  @Test
  void updateRejectsMovingReviewToAnotherMovie() {
    Review existing = review(10L, movie(1L), "Old text");
    when(reviewRepository.findById(10L)).thenReturn(Optional.of(existing));

    assertThatThrownBy(() -> reviewService.update(10L, new ReviewRequest(2L, "Alice", "Text")))
        .isInstanceOfSatisfying(ResponseStatusException.class,
            e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
    assertThat(existing.getText()).isEqualTo("Old text");
  }

  @Test
  void updateThrowsWhenReviewIsMissing() {
    when(reviewRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> reviewService.update(99L, new ReviewRequest(1L, "Alice", "Text")))
        .isInstanceOf(ResourceNotFoundException.class);
  }

  @Test
  void deleteRemovesExistingReview() {
    Review existing = review(10L, movie(1L), "Text");
    when(reviewRepository.findById(10L)).thenReturn(Optional.of(existing));

    reviewService.delete(10L);

    verify(reviewRepository).delete(existing);
  }

  @Test
  void deleteThrowsWhenReviewIsMissing() {
    when(reviewRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> reviewService.delete(99L))
        .isInstanceOf(ResourceNotFoundException.class);
    verify(reviewRepository, never()).delete(any());
  }

  private static Movie movie(Long id) {
    Movie movie = new Movie();
    movie.setId(id);
    movie.setTitle("Inception");
    movie.setReleaseYear(2010);
    movie.setRating(8.8);
    movie.setActors(List.of("Leonardo DiCaprio"));
    return movie;
  }

  private static Review review(Long id, Movie movie, String text) {
    Review review = new Review();
    review.setReviewId(id);
    review.setMovie(movie);
    review.setAuthorName("Alice");
    review.setText(text);
    return review;
  }
}
